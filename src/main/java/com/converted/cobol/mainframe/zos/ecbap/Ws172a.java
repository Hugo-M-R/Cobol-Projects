package com.converted.cobol.mainframe.zos.ecbap;

import java.io.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Set;

/**
 * Converted from: WS172A
 * Description: Program to print Student Course Records.
 */
public class Ws172a {

    // File paths - adjust as needed
    private static final String STCOURS_FILE_PATH = "STCOURS.dat";
    private static final String ERRFILE_FILE_PATH = "ERRFILE.dat";
    private static final String RPTFILE_FILE_PATH = "student-grade-report.rpt";

    // --- FILE SECTION Records ---

    /**
     * Represents FD-Student-Course-Table OCCURS 6 TIMES
     */
    private static class FdStudentCourse {
        String fdCourseNbr; // PIC X(7)
        String fdCourseGrade; // PIC X(1)
    }

    /**
     * Represents FD-Student-Record in STCOURS file
     */
    private static class FdStudentRecord {
        String fdStudentName; // PIC X(20)
        FdStudentCourse[] fdStudentCourses = new FdStudentCourse[6]; // OCCURS 6 TIMES
        String filler1; // PIC X(12)

        public FdStudentRecord() {
            for (int i = 0; i < 6; i++) {
                fdStudentCourses[i] = new FdStudentCourse();
            }
        }

        public static FdStudentRecord fromString(String line) {
            FdStudentRecord record = new FdStudentRecord();
            record.fdStudentName = line.substring(0, 20);
            int offset = 20;
            for (int i = 0; i < 6; i++) {
                record.fdStudentCourses[i].fdCourseNbr = line.substring(offset, offset + 7);
                record.fdStudentCourses[i].fdCourseGrade = line.substring(offset + 7, offset + 8);
                offset += 8;
            }
            record.filler1 = line.substring(offset, offset + 12);
            return record;
        }
    }

    // --- WORKING-STORAGE SECTION ---

    // 01 WS-FILE-STATUS
    private String wsStcoursStatus = "00";
    private String wsErrfileStatus = "00";
    private String wsReportStatus = "00";
    private boolean wsStcoursEof = false;

    // 01 WS-File-Counters
    private int fdStcoursRecordCnt = 0;
    private int fdErrfileRecordCnt = 0;
    private int fdReportRecordCnt = 0;

    // 01 WS-Program-Storage
    private int wsTotalCoursesCnt = 0;
    private int wsTotalGradesCnt = 0;
    private BigDecimal wsHoldQpa = BigDecimal.ZERO.setScale(2);
    private BigDecimal wsHighestQpa = BigDecimal.ZERO.setScale(2);
    private String wsHighName = "";
    private BigDecimal wsLowestQpa = new BigDecimal("9.99");
    private String wsLowName = "";

    /**
     * Represents the combined structure of WS-Stdt-Course-Counters and WS-Stdt-Course-Table
     */
    private static class StudentData {
        // from WS-Stdt-Course-Counters
        int wsStdtCourseCnt = 0;
        int wsStdtGradeTot = 0;

        // from WS-Stdt-Course-Table
        String wsStudentName = "";
        WsStudentCourse[] wsStudentCourses = new WsStudentCourse[6];

        public StudentData() {
            for (int i = 0; i < 6; i++) {
                wsStudentCourses[i] = new WsStudentCourse();
            }
        }
    }

    /**
     * Represents WS-Student-Course-Table OCCURS 6 TIMES (nested)
     */
    private static class WsStudentCourse {
        String wsCourseNbr = "";
        String wsCourseGrade = "";
    }

    // 01 WS-Stdt-Course-Table-Storage
    private StudentData[] studentDataTable = new StudentData[5];

    // 01 R1-Counters
    private static final int R1_MAX_LINES = 60;
    private int r1LineCount = 0;
    private int r1PageCount = 0;
    private int r1LinesWritten = 0;

    // Formatting constants
    private static final DecimalFormat PAGE_COUNT_FORMAT = new DecimalFormat("000");
    private static final DecimalFormat QPA_FORMAT = new DecimalFormat("0.00");
    private static final DecimalFormat TOTAL_RECS_FORMAT = new DecimalFormat("000");
    private static final Set<String> VALID_GRADES = Set.of("A", "B", "C", "D", "F");

    // Current record being processed
    private FdStudentRecord fdStudentRecord;

    /**
     * Constructor to initialize data structures.
     */
    public Ws172a() {
        for (int i = 0; i < 5; i++) {
            studentDataTable[i] = new StudentData();
        }
    }

    /**
     * Main entry point for the program logic, equivalent to 0000-Mainline.
     */
    public void run() {
        try (
            BufferedReader stcoursReader = new BufferedReader(new FileReader(STCOURS_FILE_PATH, StandardCharsets.UTF_8));
            BufferedWriter errfileWriter = new BufferedWriter(new FileWriter(ERRFILE_FILE_PATH, StandardCharsets.UTF_8));
            BufferedWriter rptfileWriter = new BufferedWriter(new FileWriter(RPTFILE_FILE_PATH, StandardCharsets.UTF_8))
        ) {
            beginJob(stcoursReader, rptfileWriter);
            process(stcoursReader, rptfileWriter, errfileWriter);
            endJob(rptfileWriter);
        } catch (IOException e) {
            System.err.println("An I/O error occurred: " + e.getMessage());
            e.printStackTrace();
        }
        displayEojMessages();
    }

    /**
     * Corresponds to 1000-Begin-Job.
     */
    private void beginJob(BufferedReader stcoursReader, BufferedWriter rptfileWriter) throws IOException {
        setupR1AndWritePageHeader(rptfileWriter);
        readStcours(stcoursReader);
    }

    /**
     * Corresponds to 2000-Process.
     */
    private void process(BufferedReader stcoursReader, BufferedWriter rptfileWriter, BufferedWriter errfileWriter) throws IOException {
        // PERFORM 2100-Process-STCOURS-Records VARYING WS-Student-Sub FROM 1 BY 1 UNTIL WS-STCOURS-EOF OR WS-Student-Sub > 5
        for (int wsStudentSubIdx = 0; wsStudentSubIdx < 5 && !wsStcoursEof; wsStudentSubIdx++) {
            processStcoursRecords(wsStudentSubIdx, stcoursReader, rptfileWriter, errfileWriter);
        }
    }

    /**
     * Corresponds to 2100-Process-STCOURS-Records.
     */
    private void processStcoursRecords(int wsStudentSubIdx, BufferedReader stcoursReader, BufferedWriter rptfileWriter, BufferedWriter errfileWriter) throws IOException {
        // INITIALIZE WS-Stdt-Course-Table(WS-Student-Sub) - handled by new StudentData()
        
        // MOVE FD-Student-Record TO WS-Stdt-Course-Table(WS-Student-Sub)
        studentDataTable[wsStudentSubIdx].wsStudentName = fdStudentRecord.fdStudentName;
        for (int i = 0; i < 6; i++) {
            studentDataTable[wsStudentSubIdx].wsStudentCourses[i].wsCourseNbr = fdStudentRecord.fdStudentCourses[i].fdCourseNbr;
            studentDataTable[wsStudentSubIdx].wsStudentCourses[i].wsCourseGrade = fdStudentRecord.fdStudentCourses[i].fdCourseGrade;
        }

        printStdtDetailReport(wsStudentSubIdx, stcoursReader, rptfileWriter, errfileWriter);
        printStdtTotalReport(wsStudentSubIdx, rptfileWriter);
    }

    /**
     * Corresponds to 2110-Print-Stdt-Detail-Report.
     */
    private void printStdtDetailReport(int wsStudentSubIdx, BufferedReader stcoursReader, BufferedWriter rptfileWriter, BufferedWriter errfileWriter) throws IOException {
        String r1StudentName = studentDataTable[wsStudentSubIdx].wsStudentName;
        String r1DetailLine1 = String.format("Student Name: %-20s%46s", r1StudentName, "");
        writeR1(rptfileWriter, r1DetailLine1, 1);

        // PERFORM VARYING WS-Courses-Sub FROM 1 BY 1 UNTIL WS-Courses-Sub > 6
        for (int wsCoursesSubIdx = 0; wsCoursesSubIdx < 6; wsCoursesSubIdx++) {
            String courseNbr = studentDataTable[wsStudentSubIdx].wsStudentCourses[wsCoursesSubIdx].wsCourseNbr;
            if (courseNbr != null && !courseNbr.trim().isEmpty()) {
                String courseGrade = studentDataTable[wsStudentSubIdx].wsStudentCourses[wsCoursesSubIdx].wsCourseGrade;
                String r1GradeValid;

                if (VALID_GRADES.contains(courseGrade)) {
                    r1GradeValid = " ";
                    calculateGrades(wsStudentSubIdx, wsCoursesSubIdx);
                } else {
                    r1GradeValid = "*";
                    System.out.println("There was an incorrect grade assigned.");
                    System.out.println("Please check the report for the *.");
                    System.out.println("And the ERRFILE for the actual record.");
                    writeErrfile(errfileWriter, "INVALID GRADE");
                    // Reconstruct the original record line for the error file
                    String originalRecordLine = reconstructRecordString(fdStudentRecord);
                    writeErrfile(errfileWriter, originalRecordLine);
                }
                String r1DetailLine2 = String.format("      Course: %-7s     Grade: %s%s", courseNbr, courseGrade, r1GradeValid);
                writeR1(rptfileWriter, r1DetailLine2, 1);
            } else {
                // Equivalent to MOVE 7 TO WS-Courses-Sub to exit loop
                break;
            }
        }
        readStcours(stcoursReader);
    }

    /**
     * Corresponds to 2120-Calculate-Grades.
     */
    private void calculateGrades(int wsStudentSubIdx, int wsCoursesSubIdx) {
        String grade = studentDataTable[wsStudentSubIdx].wsStudentCourses[wsCoursesSubIdx].wsCourseGrade;
        int gradeValue = 0;
        boolean validCourse = true;

        switch (grade) {
            case "A": gradeValue = 4; break;
            case "B": gradeValue = 3; break;
            case "C": gradeValue = 2; break;
            case "D": gradeValue = 1; break;
            case "F": gradeValue = 0; break;
            default: validCourse = false; break;
        }

        if (validCourse) {
            wsTotalGradesCnt += gradeValue;
            studentDataTable[wsStudentSubIdx].wsStdtGradeTot += gradeValue;
            wsTotalCoursesCnt++;
            studentDataTable[wsStudentSubIdx].wsStdtCourseCnt++;
        }
    }

    /**
     * Corresponds to 2110-Print-Stdt-Total-Report.
     */
    private void printStdtTotalReport(int wsStudentSubIdx, BufferedWriter rptfileWriter) throws IOException {
        int stdtGradeTot = studentDataTable[wsStudentSubIdx].wsStdtGradeTot;
        int stdtCourseCnt = studentDataTable[wsStudentSubIdx].wsStdtCourseCnt;

        if (stdtCourseCnt > 0) {
            // COMPUTE WS-Hold-QPA ROUNDED = WS-Stdt-Grade-Tot / WS-Stdt-Course-Cnt
            wsHoldQpa = new BigDecimal(stdtGradeTot)
                .divide(new BigDecimal(stdtCourseCnt), 2, RoundingMode.HALF_UP);
        } else {
            wsHoldQpa = BigDecimal.ZERO.setScale(2);
        }

        String r1StdtAvgQpa = QPA_FORMAT.format(wsHoldQpa);
        String r1DetailLine3 = String.format("                Student's QPA:  %s", r1StdtAvgQpa);
        writeR1(rptfileWriter, r1DetailLine3, 1);
        writeR1(rptfileWriter, "", 1); // Blank line

        if (wsHoldQpa.compareTo(wsHighestQpa) > 0) {
            wsHighestQpa = wsHoldQpa;
            wsHighName = studentDataTable[wsStudentSubIdx].wsStudentName;
        }

        if (wsHoldQpa.compareTo(wsLowestQpa) < 0) {
            wsLowestQpa = wsHoldQpa;
            wsLowName = studentDataTable[wsStudentSubIdx].wsStudentName;
        }
    }

    /**
     * Corresponds to 3000-End-Job.
     */
    private void endJob(BufferedWriter rptfileWriter) throws IOException {
        String r1StdtHighQpa = wsHighName;
        String r1StdtLowQpa = wsLowName;
        BigDecimal r1AvgQpa = BigDecimal.ZERO.setScale(2);

        if (wsTotalCoursesCnt > 0) {
            // COMPUTE R1-Avg-QPA ROUNDED = WS-Total-Grades-Cnt / WS-Total-Courses-Cnt
            r1AvgQpa = new BigDecimal(wsTotalGradesCnt)
                .divide(new BigDecimal(wsTotalCoursesCnt), 2, RoundingMode.HALF_UP);
        }

        writeR1Footer(rptfileWriter, r1StdtHighQpa, r1StdtLowQpa, r1AvgQpa);
        // CLOSE statements are handled by try-with-resources
    }

    /**
     * Corresponds to 5000-Read-STCOURS.
     */
    private void readStcours(BufferedReader reader) throws IOException {
        String line = reader.readLine();
        if (line == null) {
            wsStcoursEof = true;
            wsStcoursStatus = "10"; // Standard EOF status
        } else {
            // Pad line to 80 characters if it's shorter
            line = String.format("%-80s", line);
            fdStudentRecord = FdStudentRecord.fromString(line);
            fdStcoursRecordCnt++;
            wsStcoursStatus = "00";
        }
    }

    /**
     * Corresponds to 6100-Write-R1.
     */
    private void writeR1(BufferedWriter writer, String line, int lineAdvance) throws IOException {
        if (r1LineCount + lineAdvance > R1_MAX_LINES) {
            setupR1AndWritePageHeader(writer);
        }
        writeR1Detail(writer, line, lineAdvance);
    }

    /**
     * Corresponds to 6101-Setup-R1 and 6110-Write-R1-Page-Header.
     */
    private void setupR1AndWritePageHeader(BufferedWriter writer) throws IOException {
        // 6101-Setup-R1
        LocalDate today = LocalDate.now();
        String r1HdrDate = today.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));

        // 6110-Write-R1-Page-Header
        r1PageCount++;
        String r1HdrPageCount = PAGE_COUNT_FORMAT.format(r1PageCount);

        String pageHeader = String.format("Date: %-10s              Student Courses Breakout                Page: %s",
            r1HdrDate, r1HdrPageCount);
        
        // AFTER ADVANCING PAGE is simulated by a form feed character
        writer.write("\f" + pageHeader);
        writer.newLine();
        
        // R1-Column-Header1 is just spaces
        writer.write("");
        writer.newLine();
        
        r1LineCount = 2;
    }

    /**
     * Corresponds to 6120-Write-R1-Detail.
     */
    private void writeR1Detail(BufferedWriter writer, String line, int lineAdvance) throws IOException {
        for (int i = 1; i < lineAdvance; i++) {
            writer.newLine();
        }
        writer.write(line);
        writer.newLine();
        r1LineCount += lineAdvance;
        r1LinesWritten++;
    }

    /**
     * Corresponds to 6130-Write-R1-Footer.
     */
    private void writeR1Footer(BufferedWriter writer, String highQpaName, String lowQpaName, BigDecimal avgQpa) throws IOException {
        if (r1LineCount + 5 > R1_MAX_LINES) {
            setupR1AndWritePageHeader(writer);
        }

        String r1TotalRecsRead = TOTAL_RECS_FORMAT.format(fdStcoursRecordCnt);
        String footer1 = String.format(" Number of Input Records Read:  %s", r1TotalRecsRead);
        String footer2 = String.format("     Student with highest QPA:  %-20s", highQpaName);
        String footer3 = String.format("      Student with lowest QPA:  %-20s", lowQpaName);
        String footer4 = String.format(" Average QPA for all students:  %s", QPA_FORMAT.format(avgQpa));

        writeR1Detail(writer, "", 2); // Advance 2 lines
        writeR1Detail(writer, footer1, 0); // writeR1Detail adds 1, so 0 here
        writeR1Detail(writer, footer2, 1);
        writeR1Detail(writer, footer3, 1);
        writeR1Detail(writer, footer4, 1);
    }

    /**
     * Corresponds to 6140-Display-EOJ-Messages.
     */
    private void displayEojMessages() {
        System.out.println("*** Program WS172A - End of Run ***");
    }

    /**
     * Corresponds to 6200-Write-ERRFILE.
     */
    private void writeErrfile(BufferedWriter writer, String line) {
        try {
            writer.write(line);
            writer.newLine();
            fdErrfileRecordCnt++;
            wsErrfileStatus = "00";
        } catch (IOException e) {
            System.err.println("** ERROR **");
            System.err.println("WRITE ERRFILE Failed.");
            wsErrfileStatus = "99"; // Generic error status
            System.err.println("File Status: " + wsErrfileStatus);
            // In COBOL this would GOBACK, here we might throw a RuntimeException
            throw new RuntimeException("Failed to write to ERRFILE", e);
        }
    }

    /**
     * Helper to reconstruct the original fixed-width string from a record object.
     */
    private String reconstructRecordString(FdStudentRecord record) {
        StringBuilder sb = new StringBuilder(80);
        sb.append(String.format("%-20s", record.fdStudentName));
        for (FdStudentCourse course : record.fdStudentCourses) {
            sb.append(String.format("%-7s", course.fdCourseNbr));
            sb.append(String.format("%-1s", course.fdCourseGrade));
        }
        sb.append(String.format("%-12s", record.filler1));
        return sb.toString();
    }

    /**
     * Main method to run the conversion.
     */
    public static void main(String[] args) {
        // Create dummy input files if they don't exist for a test run
        createDummyFiles();
        
        new Ws172a().run();
    }

    /**
     * Helper method to create dummy input files for testing purposes.
     */
    private static void createDummyFiles() {
        File stcours = new File(STCOURS_FILE_PATH);
        if (!stcours.exists()) {
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(stcours))) {
                writer.write(String.format("%-80s", "John Doe            CIS101 AENG202 BMAT150 CPHY110 A                "));
                writer.newLine();
                writer.write(String.format("%-80s", "Jane Smith          CIS101 BENG202 AMAT150 F                        "));
                writer.newLine();
                writer.write(String.format("%-80s", "Peter Jones         CIS101 CENG202 DMAT150 CPHY110 B                "));
                writer.newLine();
                writer.write(String.format("%-80s", "Mary Williams       CIS101 X                                        ")); // Invalid grade
                writer.newLine();
                writer.write(String.format("%-80s", "David Brown         ART100 AHIS200 B                                "));
                writer.newLine();
            } catch (IOException e) {
                System.err.println("Could not create dummy STCOURS file: " + e.getMessage());
            }
        }
    }
}