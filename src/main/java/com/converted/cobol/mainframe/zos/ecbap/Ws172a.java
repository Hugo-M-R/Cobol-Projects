package com.converted.cobol.mainframe.zos.ecbap;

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
import java.util.Arrays;
import java.util.Set;

/**
 * Convertido de: WS172A
 * Description: Program to print Student Course Records.
 */
public class Ws172a {

    // --- File Configuration ---
    private static final String STCOURS_FILENAME = "STCOURS.dat";
    private static final String ERRFILE_FILENAME = "ERRFILE.dat";
    private static final String RPTFILE_FILENAME = "student-grade-report.rpt";

    // --- Data Structures for File Records ---

    /**
     * Represents a course record from the input file.
     * Corresponds to FD-Student-Course-Table OCCURS 6 TIMES.
     */
    private static class FdStudentCourse {
        String fdCourseNbr = ""; // PIC X(7)
        String fdCourseGrade = ""; // PIC X(1)
    }

    /**
     * Represents a full student record from the STCOURS file.
     * Corresponds to 01 FD-Student-Record.
     */
    private static class FdStudentRecord {
        String fdStudentName = ""; // PIC X(20)
        FdStudentCourse[] fdStudentCourses = new FdStudentCourse[6];
        String filler1 = ""; // PIC X(12)

        public FdStudentRecord() {
            for (int i = 0; i < 6; i++) {
                fdStudentCourses[i] = new FdStudentCourse();
            }
        }

        public static FdStudentRecord fromString(String line) {
            FdStudentRecord rec = new FdStudentRecord();
            if (line.length() >= 80) {
                rec.fdStudentName = line.substring(0, 20);
                for (int i = 0; i < 6; i++) {
                    int base = 20 + (i * 8);
                    rec.fdStudentCourses[i].fdCourseNbr = line.substring(base, base + 7);
                    rec.fdStudentCourses[i].fdCourseGrade = line.substring(base + 7, base + 8);
                }
                rec.filler1 = line.substring(68, 80);
            }
            return rec;
        }
    }

    // --- Data Structures for Working-Storage ---

    /**
     * Corresponds to WS-Student-Course-Table OCCURS 6 TIMES (nested).
     */
    private static class WsStudentCourse {
        String wsCourseNbr = ""; // PIC X(7)
        String wsCourseGrade = ""; // PIC X(1)
    }

    /**
     * Corresponds to WS-Stdt-Course-Table OCCURS 5 TIMES.
     */
    private static class WsStdtCourseTable {
        String wsStudentName = ""; // PIC X(20)
        WsStudentCourse[] wsStudentCourses = new WsStudentCourse[6];

        public WsStdtCourseTable() {
            for (int i = 0; i < 6; i++) {
                wsStudentCourses[i] = new WsStudentCourse();
            }
        }
    }

    /**
     * Corresponds to WS-Stdt-Course-Counters OCCURS 5 TIMES.
     */
    private static class WsStdtCourseCounters {
        int wsStdtCourseCnt = 0; // PIC S9(4) COMP
        int wsStdtGradeTot = 0; // PIC S9(4) COMP
    }

    // --- Working-Storage Variables ---

    // WS-FILE-STATUS
    private boolean wsStcoursEof = false;

    // WS-File-Counters
    private int fdStcoursRecordCnt = 0;
    private int fdErrfileRecordCnt = 0;
    // private int fdReportRecordCnt = 0; // Not used in logic

    // WS-Program-Storage
    private int wsTotalCoursesCnt = 0;
    private int wsTotalGradesCnt = 0;
    private BigDecimal wsHoldQpa = BigDecimal.ZERO;
    private BigDecimal wsHighestQpa = BigDecimal.ZERO;
    private String wsHighName = "";
    private BigDecimal wsLowestQpa = new BigDecimal("9.99");
    private String wsLowName = "";

    // WS-Stdt-Course-Table-Storage
    private int wsStudentSub; // Loop counter (1-based)
    private int wsCoursesSub; // Loop counter (1-based)
    private final WsStdtCourseCounters[] wsStdtCourseCounters = new WsStdtCourseCounters[5];
    private final WsStdtCourseTable[] wsStdtCourseTable = new WsStdtCourseTable[5];

    // CURRENT-DATE-AND-TIME
    private LocalDate currentDate;

    // R1-Counters
    private static final int R1_MAX_LINES = 60;
    private int r1LineCount = 0;
    private int r1PageCount = 0;
    // private int r1LinesWritten = 0; // Not used in logic

    // 88 level condition for WS-Valid-Grade
    private static final Set<String> VALID_GRADES = Set.of("A", "B", "C", "D", "F");

    // Parsed record from input file
    private FdStudentRecord fdStudentRecord;

    // --- Formatters for Edited PIC clauses ---
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DecimalFormat PAGE_FORMAT = new DecimalFormat("##0");
    private static final DecimalFormat QPA_FORMAT = new DecimalFormat("0.00");
    private static final DecimalFormat TOTAL_RECS_FORMAT = new DecimalFormat("##0");

    /**
     * Constructor to initialize arrays.
     */
    public Ws172a() {
        for (int i = 0; i < 5; i++) {
            wsStdtCourseCounters[i] = new WsStdtCourseCounters();
            wsStdtCourseTable[i] = new WsStdtCourseTable();
        }
    }

    /**
     * Main execution logic, equivalent to PROCEDURE DIVISION.
     */
    public void run() {
        try (BufferedReader stcoursReader = new BufferedReader(new FileReader(STCOURS_FILENAME));
             BufferedWriter errfileWriter = new BufferedWriter(new FileWriter(ERRFILE_FILENAME));
             BufferedWriter rptfileWriter = new BufferedWriter(new FileWriter(RPTFILE_FILENAME))) {

            // Corresponds to 0000-Mainline
            perform1000BeginJob(rptfileWriter);
            perform2000Process(stcoursReader, errfileWriter, rptfileWriter);
            perform3000EndJob(rptfileWriter);

        } catch (IOException e) {
            System.err.println("Error during file processing: " + e.getMessage());
            e.printStackTrace();
        }
        // Corresponds to GOBACK
        System.out.println("*** Program WS172A - End of Run ***");
    }

    /**
     * Corresponds to 1000-Begin-Job.
     */
    private void perform1000BeginJob(BufferedWriter rptfileWriter) throws IOException {
        // OPEN statements are handled by try-with-resources
        perform6101SetupR1();
        perform6110WriteR1PageHeader(rptfileWriter);
        perform5000ReadStcours(stcoursReader);
    }

    /**
     * Corresponds to 2000-Process.
     */
    private void perform2000Process(BufferedReader stcoursReader, BufferedWriter errfileWriter, BufferedWriter rptfileWriter) throws IOException {
        // PERFORM 2100-Process-STCOURS-Records VARYING WS-Student-Sub FROM 1 BY 1 UNTIL WS-STCOURS-EOF OR WS-Student-Sub > 5
        for (wsStudentSub = 1; wsStudentSub <= 5 && !wsStcoursEof; wsStudentSub++) {
            perform2100ProcessStcoursRecords(stcoursReader, errfileWriter, rptfileWriter);
        }
    }

    /**
     * Corresponds to 2100-Process-STCOURS-Records.
     */
    private void perform2100ProcessStcoursRecords(BufferedReader stcoursReader, BufferedWriter errfileWriter, BufferedWriter rptfileWriter) throws IOException {
        // INITIALIZE WS-Stdt-Course-Table(WS-Student-Sub)
        int studentIdx = wsStudentSub - 1;
        wsStdtCourseTable[studentIdx] = new WsStdtCourseTable();
        wsStdtCourseCounters[studentIdx] = new WsStdtCourseCounters();

        // MOVE FD-Student-Record TO WS-Stdt-Course-Table(WS-Student-Sub)
        wsStdtCourseTable[studentIdx].wsStudentName = fdStudentRecord.fdStudentName;
        for (int i = 0; i < 6; i++) {
            wsStdtCourseTable[studentIdx].wsStudentCourses[i].wsCourseNbr = fdStudentRecord.fdStudentCourses[i].fdCourseNbr;
            wsStdtCourseTable[studentIdx].wsStudentCourses[i].wsCourseGrade = fdStudentRecord.fdStudentCourses[i].fdCourseGrade;
        }

        perform2110PrintStdtDetailReport(stcoursReader, errfileWriter, rptfileWriter);
        perform2110PrintStdtTotalReport(rptfileWriter);
    }

    /**
     * Corresponds to 2110-Print-Stdt-Detail-Report.
     */
    private void perform2110PrintStdtDetailReport(BufferedReader stcoursReader, BufferedWriter errfileWriter, BufferedWriter rptfileWriter) throws IOException {
        int studentIdx = wsStudentSub - 1;

        // Format and write R1-Detail-Line1
        String studentName = wsStdtCourseTable[studentIdx].wsStudentName;
        String detailLine1 = String.format("%-13s %-20s%46s", "Student Name:", studentName, "");
        perform6100WriteR1(rptfileWriter, detailLine1, 1);

        // PERFORM VARYING WS-Courses-Sub FROM 1 BY 1 UNTIL WS-Courses-Sub > 6
        for (wsCoursesSub = 1; wsCoursesSub <= 6; wsCoursesSub++) {
            int courseIdx = wsCoursesSub - 1;
            String courseNbr = wsStdtCourseTable[studentIdx].wsStudentCourses[courseIdx].wsCourseNbr;

            if (!courseNbr.isBlank()) {
                String courseGrade = wsStdtCourseTable[studentIdx].wsStudentCourses[courseIdx].wsCourseGrade;
                String gradeValidMarker = " ";

                if (VALID_GRADES.contains(courseGrade)) {
                    perform2120CalculateGrades();
                } else {
                    gradeValidMarker = "*";
                    System.out.println("There was an incorrect grade assigned.");
                    System.out.println("Please check the report for the *.");
                    System.out.println("And the ERRFILE for the actual record.");
                    perform6200WriteErrfile(errfileWriter, "INVALID GRADE");
                    // Reconstruct the original record string to write to the error file
                    StringBuilder originalRecord = new StringBuilder(80);
                    originalRecord.append(String.format("%-20s", fdStudentRecord.fdStudentName));
                    for(FdStudentCourse course : fdStudentRecord.fdStudentCourses) {
                        originalRecord.append(String.format("%-7s", course.fdCourseNbr));
                        originalRecord.append(String.format("%-1s", course.fdCourseGrade));
                    }
                    originalRecord.append(String.format("%-12s", fdStudentRecord.filler1));
                    perform6200WriteErrfile(errfileWriter, originalRecord.toString());
                }
                // Format and write R1-Detail-Line2
                String detailLine2 = String.format("%6s%-7s %-7s%5s%-6s %-1s%s",
                        "", "Course:", courseNbr, "", "Grade:", courseGrade, gradeValidMarker);
                perform6100WriteR1(rptfileWriter, detailLine2, 1);
            } else {
                // MOVE 7 TO WS-Courses-Sub (Breaks the loop)
                break;
            }
        }
        perform5000ReadStcours(stcoursReader);
    }

    /**
     * Corresponds to 2120-Calculate-Grades.
     */
    private void perform2120CalculateGrades() {
        int studentIdx = wsStudentSub - 1;
        int courseIdx = wsCoursesSub - 1;
        String grade = wsStdtCourseTable[studentIdx].wsStudentCourses[courseIdx].wsCourseGrade;

        switch (grade) {
            case "A":
                wsTotalGradesCnt += 4;
                wsStdtCourseCounters[studentIdx].wsStdtGradeTot += 4;
                wsTotalCoursesCnt++;
                wsStdtCourseCounters[studentIdx].wsStdtCourseCnt++;
                break;
            case "B":
                wsTotalGradesCnt += 3;
                wsStdtCourseCounters[studentIdx].wsStdtGradeTot += 3;
                wsTotalCoursesCnt++;
                wsStdtCourseCounters[studentIdx].wsStdtCourseCnt++;
                break;
            case "C":
                wsTotalGradesCnt += 2;
                wsStdtCourseCounters[studentIdx].wsStdtGradeTot += 2;
                wsTotalCoursesCnt++;
                wsStdtCourseCounters[studentIdx].wsStdtCourseCnt++;
                break;
            case "D":
                wsTotalGradesCnt += 1;
                wsStdtCourseCounters[studentIdx].wsStdtGradeTot += 1;
                wsTotalCoursesCnt++;
                wsStdtCourseCounters[studentIdx].wsStdtCourseCnt++;
                break;
            case "F":
                wsTotalCoursesCnt++;
                wsStdtCourseCounters[studentIdx].wsStdtCourseCnt++;
                break;
            default:
                // CONTINUE
                break;
        }
    }

    /**
     * Corresponds to 2110-Print-Stdt-Total-Report.
     */
    private void perform2110PrintStdtTotalReport(BufferedWriter rptfileWriter) throws IOException {
        int studentIdx = wsStudentSub - 1;
        int gradeTot = wsStdtCourseCounters[studentIdx].wsStdtGradeTot;
        int courseCnt = wsStdtCourseCounters[studentIdx].wsStdtCourseCnt;

        // COMPUTE WS-Hold-QPA
        if (courseCnt > 0) {
            wsHoldQpa = new BigDecimal(gradeTot)
                    .divide(new BigDecimal(courseCnt), 2, RoundingMode.HALF_UP);
        } else {
            wsHoldQpa = BigDecimal.ZERO;
        }

        // Format and write R1-Detail-Line3
        String detailLine3 = String.format("%31s %s", "Student's QPA:", QPA_FORMAT.format(wsHoldQpa));
        perform6100WriteR1(rptfileWriter, detailLine3, 1);
        perform6100WriteR1(rptfileWriter, "", 1); // Blank line

        // Check for highest QPA
        if (wsHoldQpa.compareTo(wsHighestQpa) > 0) {
            wsHighestQpa = wsHoldQpa;
            wsHighName = wsStdtCourseTable[studentIdx].wsStudentName;
        }

        // Check for lowest QPA
        if (wsHoldQpa.compareTo(wsLowestQpa) < 0) {
            wsLowestQpa = wsHoldQpa;
            wsLowName = wsStdtCourseTable[studentIdx].wsStudentName;
        }
    }

    /**
     * Corresponds to 3000-End-Job.
     */
    private void perform3000EndJob(BufferedWriter rptfileWriter) throws IOException {
        BigDecimal avgQpa;
        if (wsTotalCoursesCnt > 0) {
            avgQpa = new BigDecimal(wsTotalGradesCnt)
                    .divide(new BigDecimal(wsTotalCoursesCnt), 2, RoundingMode.HALF_UP);
        } else {
            avgQpa = BigDecimal.ZERO;
        }

        perform6130WriteR1Footer(rptfileWriter, avgQpa);
        // CLOSE statements are handled by try-with-resources
    }

    /**
     * Corresponds to 5000-Read-STCOURS.
     */
    private void perform5000ReadStcours(BufferedReader stcoursReader) throws IOException {
        String line = stcoursReader.readLine();
        if (line == null) {
            wsStcoursEof = true;
        } else {
            fdStcoursRecordCnt++;
            fdStudentRecord = FdStudentRecord.fromString(line);
        }
    }

    /**
     * Corresponds to 6100-Write-R1.
     */
    private void perform6100WriteR1(BufferedWriter writer, String line, int advance) throws IOException {
        if (r1LineCount + advance > R1_MAX_LINES) {
            perform6110WriteR1PageHeader(writer);
        }
        perform6120WriteR1Detail(writer, line, advance);
    }

    /**
     * Corresponds to 6101-Setup-R1.
     */
    private void perform6101SetupR1() {
        currentDate = LocalDate.now();
    }

    /**
     * Corresponds to 6110-Write-R1-Page-Header.
     */
    private void perform6110WriteR1PageHeader(BufferedWriter writer) throws IOException {
        r1PageCount++;
        String formattedDate = DATE_FORMAT.format(currentDate);
        String formattedPage = PAGE_FORMAT.format(r1PageCount);

        // R1-Page-Header
        String header = String.format("Date: %-10s%14s%-24s%16sPage: %3s",
                formattedDate, "", "Student Courses Breakout", "", formattedPage);

        // WRITE AFTER ADVANCING PAGE
        if (r1PageCount > 1) {
            writer.write("\f");
        }
        writer.write(header);
        writer.newLine();

        // R1-Column-Header1 (blank)
        writer.newLine(); // AFTER ADVANCING 1

        r1LineCount = 2;
    }

    /**
     * Corresponds to 6120-Write-R1-Detail.
     */
    private void perform6120WriteR1Detail(BufferedWriter writer, String line, int advance) throws IOException {
        for (int i = 0; i < advance - 1; i++) {
            writer.newLine();
        }
        writer.write(line);
        writer.newLine();
        r1LineCount += advance;
    }

    /**
     * Corresponds to 6130-Write-R1-Footer.
     */
    private void perform6130WriteR1Footer(BufferedWriter writer, BigDecimal avgQpa) throws IOException {
        if (r1LineCount + 5 > R1_MAX_LINES) {
            perform6110WriteR1PageHeader(writer);
        }

        // R1-Footer1
        String footer1 = String.format("%31s %s", "Number of Input Records Read:", TOTAL_RECS_FORMAT.format(fdStcoursRecordCnt));
        perform6120WriteR1Detail(writer, footer1, 2);

        // R1-Footer2
        String footer2 = String.format("%31s %-20s", "Student with highest QPA:", wsHighName);
        perform6120WriteR1Detail(writer, footer2, 1);

        // R1-Footer3
        String footer3 = String.format("%31s %-20s", "Student with lowest QPA:", wsLowName);
        perform6120WriteR1Detail(writer, footer3, 1);

        // R1-Footer4
        String footer4 = String.format("%31s %s", "Average QPA for all students:", QPA_FORMAT.format(avgQpa));
        perform6120WriteR1Detail(writer, footer4, 1);

        // perform6140DisplayEojMessages(); // This is now handled in the main run() method's exit
    }

    /**
     * Corresponds to 6200-Write-ERRFILE.
     */
    private void perform6200WriteErrfile(BufferedWriter writer, String line) {
        try {
            writer.write(line);
            writer.newLine();
            fdErrfileRecordCnt++;
        } catch (IOException e) {
            System.err.println("** ERROR **");
            System.err.println("WRITE ERRFILE Failed.");
            System.err.println("Exception: " + e.getMessage());
            // In COBOL this was a GOBACK, here we'll throw a runtime exception to stop execution
            throw new RuntimeException("Failed to write to ERRFILE", e);
        }
    }

    /**
     * Entry point for the application.
     */
    public static void main(String[] args) {
        // Create dummy input file for testing if it doesn't exist
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(STCOURS_FILENAME, false))) {
            writer.write(String.format("%-80s", "SMITH, JOHN         CPSC101AENGL101BPSYC201AMATH101C"));
            writer.newLine();
            writer.write(String.format("%-80s", "DOE, JANE           CPSC202BCPSC301AENGL202CMATH202D"));
            writer.newLine();
            writer.write(String.format("%-80s", "PETERSON, MIKE      HIST101AENGL101AART 101AMUSC101A"));
            writer.newLine();
            writer.write(String.format("%-80s", "WILLIAMS, SARA      CPSC404FCPSC450F"));
            writer.newLine();
            writer.write(String.format("%-80s", "INVALID, GRADE      CPSC101Z")); // Invalid grade record
            writer.newLine();
        } catch (IOException e) {
            System.err.println("Could not create dummy input file: " + e.getMessage());
        }

        new Ws172a().run();
    }
}