package com.converted.cobol;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Set;

/**
 * Convertido de: WS172A
 * Description: Program to print Student Course Records.
 */
public class Ws172a {

    // COBOL: FILE-CONTROL
    private static final String STCOURS_PATH = "STCOURS.dat";
    private static final String ERRFILE_PATH = "ERRFILE.dat";
    private static final String RPTFILE_PATH = "student-grade-report.rpt";

    // --- FILE SECTION Records ---

    /**
     * Represents a course entry in the input file record.
     * COBOL: 15 FD-Student-Course-Table
     */
    private record FdStudentCourse(String courseNbr, String courseGrade) {}

    /**
     * Represents a record from the STCOURS file.
     * COBOL: 01 FD-Student-Record
     */
    private record FdStudentRecord(String studentName, FdStudentCourse[] studentCourses, String filler1) {
        public static FdStudentRecord fromString(String line) {
            if (line == null || line.length() < 80) {
                // Pad line to avoid StringIndexOutOfBoundsException on short lines
                line = String.format("%-80s", line == null ? "" : line);
            }
            String studentName = line.substring(0, 20);
            FdStudentCourse[] courses = new FdStudentCourse[6];
            int offset = 20;
            for (int i = 0; i < 6; i++) {
                String courseNbr = line.substring(offset, offset + 7);
                String courseGrade = line.substring(offset + 7, offset + 8);
                courses[i] = new FdStudentCourse(courseNbr, courseGrade);
                offset += 8;
            }
            String filler1 = line.substring(68, 80);
            return new FdStudentRecord(studentName, courses, filler1);
        }
    }

    // --- WORKING-STORAGE SECTION ---

    // COBOL: 01 WS-FILE-STATUS
    private String wsStcoursStatus = "00";
    private String wsErrfileStatus = "00";
    private String wsReportStatus = "00";
    private boolean wsStcoursEof = false;

    // COBOL: 01 WS-File-Counters
    private int fdStcoursRecordCnt = 0;
    private int fdErrfileRecordCnt = 0;
    // private int fdReportRecordCnt = 0; // Not used in COBOL logic

    // COBOL: 01 WS-Program-Storage
    private int wsTotalCoursesCnt = 0;
    private int wsTotalGradesCnt = 0;
    private BigDecimal wsHoldQpa = BigDecimal.ZERO;
    private BigDecimal wsHighestQpa = new BigDecimal("0.00");
    private String wsHighName = "";
    private BigDecimal wsLowestQpa = new BigDecimal("9.99");
    private String wsLowName = "";

    /**
     * Represents a course entry in the working storage table.
     * COBOL: 18 WS-Student-Course-Table
     */
    private record WsStudentCourse(String courseNbr, String courseGrade) {}

    /**
     * Represents a student's data in the working storage table.
     * COBOL: 12 WS-Stdt-Course-Table
     */
    private static class WsStudentData {
        int stdtCourseCnt = 0;
        int stdtGradeTot = 0;
        String studentName = "";
        WsStudentCourse[] studentCourses = new WsStudentCourse[6];

        WsStudentData() {
            // Initialize the nested table
            for (int i = 0; i < 6; i++) {
                studentCourses[i] = new WsStudentCourse("", "");
            }
        }
    }

    // COBOL: 01 WS-Stdt-Course-Table-Storage
    private int wsStudentSub = 0;
    private int wsCoursesSub = 0;
    private WsStudentData[] wsStudentDataTable = new WsStudentData[5];

    // COBOL: 88 WS-Valid-Grade
    private static final Set<String> VALID_GRADES = Set.of("A", "B", "C", "D", "F");

    // COBOL: 01 R1-Counters
    private final int r1MaxLines = 60;
    private int r1LineCount = 0;
    private int r1PageCount = 0;
    private int r1LinesWritten = 0;

    // --- Helper variables ---
    private FdStudentRecord fdStudentRecord;
    private BufferedReader stcoursReader;
    private BufferedWriter errfileWriter;
    private BufferedWriter rptfileWriter;

    // --- Formatters for PIC editados ---
    private static final DecimalFormat PAGE_COUNT_FORMAT = new DecimalFormat("000");
    private static final DecimalFormat QPA_FORMAT = new DecimalFormat("0.00");
    private static final DecimalFormat TOTAL_RECS_FORMAT = new DecimalFormat("000");

    /**
     * Constructor to initialize data structures.
     */
    public Ws172a() {
        // Initialize the main student data table
        for (int i = 0; i < 5; i++) {
            wsStudentDataTable[i] = new WsStudentData();
        }
    }

    /**
     * Main execution method, equivalent to COBOL's main procedure.
     */
    public void run() {
        try (
            BufferedReader stcours = new BufferedReader(new FileReader(STCOURS_PATH));
            BufferedWriter errfile = new BufferedWriter(new FileWriter(ERRFILE_PATH));
            BufferedWriter rptfile = new BufferedWriter(new FileWriter(RPTFILE_PATH))
        ) {
            this.stcoursReader = stcours;
            this.errfileWriter = errfile;
            this.rptfileWriter = rptfile;

            // COBOL: 0000-Mainline
            perform1000BeginJob();
            perform2000Process();
            perform3000EndJob();

        } catch (IOException e) {
            System.err.println("An I/O error occurred: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * COBOL: 1000-Begin-Job
     */
    private void perform1000BeginJob() throws IOException {
        // OPEN statements are handled by try-with-resources
        perform6101SetupR1();
        perform6110WriteR1PageHeader();
        perform5000ReadStcours();
    }

    /**
     * COBOL: 2000-Process
     */
    private void perform2000Process() throws IOException {
        // PERFORM 2100-Process-STCOURS-Records VARYING...
        for (wsStudentSub = 1; wsStudentSub <= 5 && !wsStcoursEof; wsStudentSub++) {
            perform2100ProcessStcoursRecords();
        }
    }

    /**
     * COBOL: 2100-Process-STCOURS-Records
     */
    private void perform2100ProcessStcoursRecords() throws IOException {
        // INITIALIZE is handled by creating new objects or resetting fields
        wsStudentDataTable[wsStudentSub - 1] = new WsStudentData();

        // MOVE FD-Student-Record TO WS-Stdt-Course-Table
        WsStudentData currentStudent = wsStudentDataTable[wsStudentSub - 1];
        currentStudent.studentName = fdStudentRecord.studentName();
        for (int i = 0; i < 6; i++) {
            currentStudent.studentCourses[i] = new WsStudentCourse(
                fdStudentRecord.studentCourses()[i].courseNbr(),
                fdStudentRecord.studentCourses()[i].courseGrade()
            );
        }

        perform2110PrintStdtDetailReport();
        perform2110PrintStdtTotalReport();
    }

    /**
     * COBOL: 2110-Print-Stdt-Detail-Report
     */
    private void perform2110PrintStdtDetailReport() throws IOException {
        String studentName = wsStudentDataTable[wsStudentSub - 1].studentName;
        String detailLine1 = String.format("Student Name: %-20s", studentName);
        writeReportLine(detailLine1, 1);

        // PERFORM VARYING WS-Courses-Sub FROM 1 BY 1 UNTIL WS-Courses-Sub > 6
        for (wsCoursesSub = 1; wsCoursesSub <= 6; wsCoursesSub++) {
            WsStudentCourse course = wsStudentDataTable[wsStudentSub - 1].studentCourses[wsCoursesSub - 1];
            
            if (course.courseNbr() != null && !course.courseNbr().isBlank()) {
                String gradeValidIndicator;
                if (VALID_GRADES.contains(course.courseGrade())) {
                    gradeValidIndicator = " ";
                    perform2120CalculateGrades();
                } else {
                    gradeValidIndicator = "*";
                    System.out.println("There was an incorrect grade assigned.");
                    System.out.println("Please check the report for the *.");
                    System.out.println("And the ERRFILE for the actual record.");
                    perform6200WriteErrfile("INVALID GRADE");
                    // Reconstruct the original record string for the error file
                    StringBuilder recordStr = new StringBuilder(fdStudentRecord.studentName());
                    for(FdStudentCourse c : fdStudentRecord.studentCourses()) {
                        recordStr.append(String.format("%-7s%-1s", c.courseNbr(), c.courseGrade()));
                    }
                    recordStr.append(fdStudentRecord.filler1());
                    perform6200WriteErrfile(recordStr.toString());
                }
                String detailLine2 = String.format("      Course: %-7s     Grade: %-1s%s",
                    course.courseNbr(), course.courseGrade(), gradeValidIndicator);
                writeReportLine(detailLine2, 1);
            } else {
                // Equivalent to MOVE 7 TO WS-Courses-Sub
                break;
            }
        }
        perform5000ReadStcours();
    }

    /**
     * COBOL: 2120-Calculate-Grades
     */
    private void perform2120CalculateGrades() {
        WsStudentData currentStudent = wsStudentDataTable[wsStudentSub - 1];
        String grade = currentStudent.studentCourses[wsCoursesSub - 1].courseGrade();
        int gradePoints = 0;

        switch (grade) {
            case "A": gradePoints = 4; break;
            case "B": gradePoints = 3; break;
            case "C": gradePoints = 2; break;
            case "D": gradePoints = 1; break;
            case "F": gradePoints = 0; break;
            default: return; // WHEN OTHER CONTINUE
        }

        wsTotalGradesCnt += gradePoints;
        currentStudent.stdtGradeTot += gradePoints;
        wsTotalCoursesCnt++;
        currentStudent.stdtCourseCnt++;
    }

    /**
     * COBOL: 2110-Print-Stdt-Total-Report
     */
    private void perform2110PrintStdtTotalReport() throws IOException {
        WsStudentData currentStudent = wsStudentDataTable[wsStudentSub - 1];

        if (currentStudent.stdtCourseCnt > 0) {
            // COMPUTE WS-Hold-QPA ROUNDED = ...
            BigDecimal gradeTot = new BigDecimal(currentStudent.stdtGradeTot);
            BigDecimal courseCnt = new BigDecimal(currentStudent.stdtCourseCnt);
            wsHoldQpa = gradeTot.divide(courseCnt, 2, RoundingMode.HALF_UP);
        } else {
            wsHoldQpa = BigDecimal.ZERO;
        }

        String detailLine3 = String.format("                Student's QPA:  %s", QPA_FORMAT.format(wsHoldQpa));
        writeReportLine(detailLine3, 1);
        writeReportLine("", 1); // Blank line

        if (wsHoldQpa.compareTo(wsHighestQpa) > 0) {
            wsHighestQpa = wsHoldQpa;
            wsHighName = currentStudent.studentName;
        }

        if (wsHoldQpa.compareTo(wsLowestQpa) < 0) {
            wsLowestQpa = wsHoldQpa;
            wsLowName = currentStudent.studentName;
        }
    }

    /**
     * COBOL: 3000-End-Job
     */
    private void perform3000EndJob() throws IOException {
        BigDecimal avgQpa = BigDecimal.ZERO;
        if (wsTotalCoursesCnt > 0) {
            // COMPUTE R1-Avg-QPA ROUNDED = ...
            BigDecimal totalGrades = new BigDecimal(wsTotalGradesCnt);
            BigDecimal totalCourses = new BigDecimal(wsTotalCoursesCnt);
            avgQpa = totalGrades.divide(totalCourses, 2, RoundingMode.HALF_UP);
        }

        perform6130WriteR1Footer(wsHighName, wsLowName, avgQpa);
        // CLOSE statements are handled by try-with-resources
    }

    /**
     * COBOL: 5000-Read-STCOURS
     */
    private void perform5000ReadStcours() throws IOException {
        String line = stcoursReader.readLine();
        if (line == null) {
            wsStcoursEof = true;
            wsStcoursStatus = "10"; // Standard EOF status
        } else {
            fdStcoursRecordCnt++;
            wsStcoursStatus = "00";
            fdStudentRecord = FdStudentRecord.fromString(line);
        }
    }

    /**
     * Helper method to write a report line, handling page breaks.
     * Combines logic from 6100-Write-R1 and 6120-Write-R1-Detail.
     * @param line The line to write.
     * @param advance The number of lines to advance before writing.
     */
    private void writeReportLine(String line, int advance) throws IOException {
        if (r1LineCount + advance > r1MaxLines) {
            perform6110WriteR1PageHeader();
        }
        for (int i = 0; i < advance; i++) {
            rptfileWriter.newLine();
        }
        rptfileWriter.write(String.format("%-80s", line));
        r1LineCount += advance;
        r1LinesWritten++;
    }

    /**
     * COBOL: 6101-Setup-R1
     * This method is not needed as date formatting is done directly in writeR1PageHeader.
     */
    private void perform6101SetupR1() {
        // Logic moved to where it's used.
    }

    /**
     * COBOL: 6110-Write-R1-Page-Header
     */
    private void perform6110WriteR1PageHeader() throws IOException {
        r1PageCount++;
        
        // MOVE FUNCTION CURRENT-DATE...
        LocalDate today = LocalDate.now();
        String formattedDate = today.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        
        String pageHeader = String.format("Date: %-10s              Student Courses Breakout                Page: %3s",
            formattedDate, PAGE_COUNT_FORMAT.format(r1PageCount));

        if (r1PageCount > 1) {
            rptfileWriter.write('\f'); // Form feed for new page
        }
        rptfileWriter.write(String.format("%-80s", pageHeader));
        rptfileWriter.newLine();
        rptfileWriter.write(String.format("%-80s", "")); // Column Header is blank
        
        r1LineCount = 2;
    }

    /**
     * COBOL: 6130-Write-R1-Footer
     */
    private void perform6130WriteR1Footer(String highQpaName, String lowQpaName, BigDecimal avgQpa) throws IOException {
        // Check if footer fits on the current page
        if (r1LineCount + 5 > r1MaxLines) {
            perform6110WriteR1PageHeader();
        }

        String footer1 = String.format(" Number of Input Records Read:  %3s", TOTAL_RECS_FORMAT.format(fdStcoursRecordCnt));
        writeReportLine(footer1, 2);

        String footer2 = String.format("     Student with highest QPA:  %-20s", highQpaName);
        writeReportLine(footer2, 1);

        String footer3 = String.format("      Student with lowest QPA:  %-20s", lowQpaName);
        writeReportLine(footer3, 1);

        String footer4 = String.format(" Average QPA for all students:  %s", QPA_FORMAT.format(avgQpa));
        writeReportLine(footer4, 1);

        perform6140DisplayEojMessages();
    }

    /**
     * COBOL: 6140-Display-EOJ-Messages
     */
    private void perform6140DisplayEojMessages() {
        System.out.println("*** Program WS172A - End of Run ***");
    }

    /**
     * COBOL: 6200-Write-ERRFILE
     */
    private void perform6200WriteErrfile(String record) throws IOException {
        try {
            errfileWriter.write(String.format("%-80s", record));
            errfileWriter.newLine();
            fdErrfileRecordCnt++;
            wsErrfileStatus = "00";
        } catch (IOException e) {
            wsErrfileStatus = "30"; // I/O Error status
            System.err.println("** ERROR **");
            System.err.println("WRITE ERRFILE Failed.");
            System.err.println("File Status: " + wsErrfileStatus);
            throw e; // Propagate exception to stop the program
        }
    }

    /**
     * Entry point for the application.
     * @param args Command line arguments (not used).
     */
    public static void main(String[] args) {
        System.out.println("Starting COBOL program WS172A conversion...");
        new Ws172a().run();
        System.out.println("...program finished.");
    }
}