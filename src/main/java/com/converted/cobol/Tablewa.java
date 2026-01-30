package com.converted.cobol;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * Converted from: TABLEWA
 * Description: Program to test loading and processing tables.
 */
public class Tablewa {

    // COBOL: DEBUGGING MODE is controlled by compiler options.
    // In Java, we can use a static final boolean. Set to true to see debug output.
    private static final boolean DEBUG_MODE = false;

    //<editor-fold desc="Data Structures (from COBOL tables)">

    // Represents WS-1D-Table
    private String[] ws1dTable;

    // Represents WS-1DN-Table
    private int[] ws1dnTable;

    // Represents WS-2D-Table-Setup
    private record Ws2dTableEntry(String ws2dA, String[] ws2dL2B) {}
    private Ws2dTableEntry[] ws2dTable;

    // Represents WS-2DN-Table-Setup
    private record Ws2dnTableEntry(String ws2dnA, BigDecimal[] ws2dnL2B) {}
    private Ws2dnTableEntry[] ws2dnTable;

    // Represents WS-Std-Crs-Table-Setup
    private record Course(String courseName, String courseGrade) {}
    private record Student(String studentName, Course[] courses) {}
    private Student[] wsScStudentTable;

    // Represents WS-3DS-Table-Setup
    private record Ws3dsL2(String ws3dsL2B, String[] ws3dsL3C) {}
    private record Ws3dsTableEntry(String ws3dsA, Ws3dsL2[] ws3dsL2) {}
    private Ws3dsTableEntry[] ws3dsTable;

    // Represents WS-3DI-Table-Setup
    private record Ws3diL2(String ws3diL2B, int[] ws3diL3C) {}
    private record Ws3diTableEntry(String ws3diA, Ws3diL2[] ws3diL2) {}
    private Ws3diTableEntry[] ws3diTable;

    // Represents WS-State-Table-Setup
    private record State(String fullName, String abbrevName, String abbrev) {}
    private State[] wsStateTable;

    //</editor-fold>

    //<editor-fold desc="Working Storage Variables">

    // From WS-Student-Course-Storage
    private boolean wsStudentFound;

    // From WS-Company-Storage
    private long wsRegionTotal;
    private long wsDivisionTotal;
    private long wsCompanyTotal;

    // From WS-Function-Storage
    private BigDecimal wsShowNumber;

    //</editor-fold>

    //<editor-fold desc="Constants for HOLD data">

    private static final String WS_1D_HOLD = "ST-A1ST-A2ST-A3ST-A4ST-A5";
    private static final String WS_1DN_HOLD = "0001000040000500002000030";
    private static final String WS_ST_CRS_HOLD =
        "ROBERT K KAHN       " + "ANTH101BCALC687ASOCS200CALGB12BAPHYS002AFLUT140C" +
        "LISA CRUDUP         " + "BIOL201ATRIG551DSHAK213APSYC23ABBIOL002CDRUM310C" +
        "RICHARD HILDEBRAND  " + "POLY555CGEOM231ARLIT560DBIOL13DBMECH002AACCO140B" +
        "LORETTA PANTOLINE   " + "TUBA567ASTAT043CSHOP980ACHEM534HASTR002BVIOL610B" +
        "SALLY HARRIS        " + "MEDC522CPIAN003BSPAN760AEART164BRUSS002BPIAN170A";
    private static final String WS_2D_HOLD =
        "DT-A1DTL11DTL12DTL13DTL14DTL15" +
        "DT-A2DTL21DTL22DTL23DTL24DTL25" +
        "DT-A3DTL31DTL32DTL33DTL34DTL35" +
        "DT-A4DTL41DTL42DTL43DTL44DTL45" +
        "DT-A5DTL51DTL52DTL53DTL54DTL55";
    private static final String WS_2DN_HOLD =
        "DT-A10100004000000000000000000" +
        "DT-A20120004000000000000000000" +
        "DT-A30150003000000000000000000" +
        "DT-A40100002000000000000000000" +
        "DT-A50120002000000000000000000";
    private static final String WS_3DS_HOLD =
        "TT-A1" + "A1LB1B1LC1B1LC2B1LC3B1LC4B1LC5" + "A1LB2B2LC1B2LC2B2LC3B2LC4B2LC5" + "A1LB3B3LC1B3LC2B3LC3B3LC4B3LC5" + "A1LB4B4LC1B4LC2B4LC3B4LC4B4LC5" + "A1LB5B5LC1B5LC2B5LC3B5LC4B5LC5" +
        "TT-A2" + "A2LB1B1LC1B1LC2B1LC3B1LC4B1LC5" + "A2LB2B2LC1B2LC2B2LC3B2LC4B2LC5" + "A2LB3B3LC1B3LC2B3LC3B3LC4B3LC5" + "A2LB4B4LC1B4LC2B4LC3B4LC4B4LC5" + "A2LB5B5LC1B5LC2B5LC3B5LC4B5LC5" +
        "TT-A3" + "A3LB1B1LC1B1LC2B1LC3B1LC4B1LC5" + "A3LB2B2LC1B2LC2B2LC3B2LC4B2LC5" + "A3LB3B3LC1B3LC2B3LC3B3LC4B3LC5" + "A3LB4B4LC1B4LC2B4LC3B4LC4B4LC5" + "A3LB5B5LC1B5LC2B5LC3B5LC4B5LC5" +
        "TT-A4" + "A4LB1B1LC1B1LC2B1LC3B1LC4B1LC5" + "A4LB2B2LC1B2LC2B2LC3B2LC4B2LC5" + "A4LB3B3LC1B3LC2B3LC3B3LC4B3LC5" + "A4LB4B4LC1B4LC2B4LC3B4LC4B4LC5" + "A4LB5B5LC1B5LC2B5LC3B5LC4B5LC5" +
        "TT-A5" + "A5LB1B1LC1B1LC2B1LC3B1LC4B1LC5" + "A5LB2B2LC1B2LC2B2LC3B2LC4B2LC5" + "A5LB3B3LC1B3LC2B3LC3B3LC4B3LC5" + "A5LB4B4LC1B4LC2B4LC3B4LC4B4LC5" + "A5LB5B5LC1B5LC2B5LC3B5LC4B5LC5";
    private static final String WS_3DI_HOLD =
        "3D-A1" + "A1LB1" + "00100001000010000100" + "A1LB2" + "00200002000020000200" + "A1LB3" + "00300003000030000300" + "A1LB4" + "00400004000040000400" + "A1LB5" + "00500005000050000500" +
        "3D-A2" + "A2LB1" + "00100001000010000100" + "A2LB2" + "00200002000020000200" + "A2LB3" + "00300003000030000300" + "A2LB4" + "00400004000040000400" + "A2LB5" + "00500005000050000500" +
        "3D-A3" + "A3LB1" + "00100001000010000100" + "A3LB2" + "00200002000020000200" + "A3LB3" + "00300003000030000300" + "A3LB4" + "00400004000040000400" + "A3LB5" + "00500005000050000500" +
        "3D-A4" + "A4LB1" + "00100001000010000100" + "A4LB2" + "00200002000020000200" + "A4LB3" + "00300003000030000300" + "A4LB4" + "00400004000040000400" + "A4LB5" + "00500005000050000500" +
        "3D-A5" + "A5LB1" + "00100001000010000100" + "A5LB2" + "00200002000020000200" + "A5LB3" + "00300003000030000300" + "A5LB4" + "00400004000040000400" + "A5LB5" + "00500005000050000500";
    private static final String WS_STATE_HOLD =
        "Alaska               Alaska AK" + "Alabama              Ala.   AL" + "Arkansas             Ark.   AR" +
        "Arizona              Ariz.  AZ" + "California           Calif. CA" + "Colorado             Colo.  CO" +
        "Connecticut          Conn.  CT" + "District of Columbia D.C.   DC" + "Delaware             Del.   DE" +
        "Florida              Fla.   FL" + "Georgia              Ga.    GA" + "Hawaii               Hawaii HI" +
        "Iowa                 Iowa   IA" + "Idaho                Idaho  ID" + "Illinois             Ill.   IL" +
        "Indiana              Ind.   IN" + "Kansas               Kans.  KS" + "Kentucky             Ky.    KY" +
        "Louisiana            La.    LA" + "Massachusetts        Mass.  MA" + "Maryland             Md.    MD" +
        "Maine                Maine  ME" + "Michigan             Mich.  MI" + "Minnesota            Minn.  MN" +
        "Missouri             Mo.    MO" + "Mississippi          Miss.  MS" + "Montana              Mont.  MT" +
        "North Carolina       N.C.   NC" + "North Dakota         N.D.   ND" + "Nebraska             Nebr.  NE" +
        "New Hampshire        N.H.   NH" + "New Jersey           N.J.   NJ" + "New Mexico           N.M.   NM" +
        "Nevada               Nev.   NV" + "New York             N.Y.   NY" + "Ohio                 Ohio   OH" +
        "Oklahoma             Okla.  OK" + "Oregon               Ore.   OR" + "Pennsylvania         Pa.    PA" +
        "Rhode Island         R.I.   RI" + "South Carolina       S.C.   SC" + "South Dakota         S.D.   SD" +
        "Tennessee            Tenn.  TN" + "Texas                Tex.   TX" + "Utah                 Utah   UT" +
        "Virginia             Va.    VA" + "Vermont              Vt.    VT" + "Washington           Wash.  WA" +
        "Wisconsin            Wis.   WI" + "West Virginia        W.Va.  WV" + "Wyoming              Wyo.   WY";

    //</editor-fold>

    //<editor-fold desc="Formatting Constants">

    // For WS-Show-Number PIC 999999.99+
    private static final DecimalFormat SHOW_NUMBER_FORMAT = new DecimalFormat("000000.00");
    // For WS-Average-Display PIC ZZZZZ9.99
    private static final DecimalFormat AVERAGE_DISPLAY_FORMAT = new DecimalFormat("#####0.00");

    //</editor-fold>

    /**
     * Main entry point for the logic, equivalent to 0000-Mainline.
     */
    public void run() {
        beginJob();
        process();
        endJob();
    }

    /**
     * Equivalent to 1000-Begin-Job.
     */
    private void beginJob() {
        loadWsTables();
    }

    /**
     * Equivalent to 1100-Load-WS-Tables.
     * Parses the hardcoded HOLD strings into structured Java arrays and objects.
     */
    private void loadWsTables() {
        // MOVE WS-1D-HOLD TO WS-1D-Table-Setup
        ws1dTable = new String[5];
        for (int i = 0; i < 5; i++) {
            ws1dTable[i] = WS_1D_HOLD.substring(i * 5, (i + 1) * 5);
        }

        // MOVE WS-1DN-HOLD TO WS-1DN-Table-Setup
        ws1dnTable = new int[5];
        for (int i = 0; i < 5; i++) {
            ws1dnTable[i] = Integer.parseInt(WS_1DN_HOLD.substring(i * 5, (i + 1) * 5));
        }

        // MOVE WS-2D-HOLD TO WS-2D-Table-Setup
        ws2dTable = new Ws2dTableEntry[5];
        for (int i = 0; i < 5; i++) {
            int offset = i * 30;
            String ws2dA = WS_2D_HOLD.substring(offset, offset + 5);
            String[] ws2dL2B = new String[5];
            for (int j = 0; j < 5; j++) {
                ws2dL2B[j] = WS_2D_HOLD.substring(offset + 5 + (j * 5), offset + 5 + ((j + 1) * 5));
            }
            ws2dTable[i] = new Ws2dTableEntry(ws2dA, ws2dL2B);
        }

        // MOVE WS-St-Crs-HOLD TO WS-SC-Table-Setup
        wsScStudentTable = new Student[5];
        int studentRecordSize = 68;
        for (int i = 0; i < 5; i++) {
            int studentOffset = i * studentRecordSize;
            String studentName = WS_ST_CRS_HOLD.substring(studentOffset, studentOffset + 20);
            Course[] courses = new Course[6];
            int courseDataOffset = studentOffset + 20;
            for (int j = 0; j < 6; j++) {
                int courseOffset = courseDataOffset + (j * 8);
                String courseName = WS_ST_CRS_HOLD.substring(courseOffset, courseOffset + 7);
                String courseGrade = WS_ST_CRS_HOLD.substring(courseOffset + 7, courseOffset + 8);
                courses[j] = new Course(courseName, courseGrade);
            }
            wsScStudentTable[i] = new Student(studentName, courses);
        }

        // MOVE WS-3DS-HOLD TO WS-3DS-Table-Setup
        ws3dsTable = new Ws3dsTableEntry[5];
        int division3dsSize = 155; // 5 + 5 * 30
        for (int i = 0; i < 5; i++) {
            int divOffset = i * division3dsSize;
            String ws3dsA = WS_3DS_HOLD.substring(divOffset, divOffset + 5);
            Ws3dsL2[] l2Array = new Ws3dsL2[5];
            for (int j = 0; j < 5; j++) {
                int l2Offset = divOffset + 5 + (j * 30);
                String ws3dsL2B = WS_3DS_HOLD.substring(l2Offset, l2Offset + 5);
                String[] l3Array = new String[5];
                for (int k = 0; k < 5; k++) {
                    l3Array[k] = WS_3DS_HOLD.substring(l2Offset + 5 + (k * 5), l2Offset + 5 + ((k + 1) * 5));
                }
                l2Array[j] = new Ws3dsL2(ws3dsL2B, l3Array);
            }
            ws3dsTable[i] = new Ws3dsTableEntry(ws3dsA, l2Array);
        }

        // MOVE WS-3DI-HOLD TO WS-3DI-Table-Setup
        ws3diTable = new Ws3diTableEntry[5];
        int division3diSize = 130; // 5 + 5 * (5 + 20)
        for (int i = 0; i < 5; i++) {
            int divOffset = i * division3diSize;
            String ws3diA = WS_3DI_HOLD.substring(divOffset, divOffset + 5);
            Ws3diL2[] l2Array = new Ws3diL2[5];
            for (int j = 0; j < 5; j++) {
                int regionOffset = divOffset + 5 + (j * 25);
                String ws3diL2B = WS_3DI_HOLD.substring(regionOffset, regionOffset + 5);
                String salesData = WS_3DI_HOLD.substring(regionOffset + 5, regionOffset + 25);
                int[] l3Array = new int[4];
                for (int k = 0; k < 4; k++) {
                    l3Array[k] = Integer.parseInt(salesData.substring(k * 5, (k + 1) * 5));
                }
                l2Array[j] = new Ws3diL2(ws3diL2B, l3Array);
            }
            ws3diTable[i] = new Ws3diTableEntry(ws3diA, l2Array);
        }

        // MOVE WS-State-HOLD TO WS-State-Table-Setup
        wsStateTable = new State[51];
        int stateRecordSize = 30;
        for (int i = 0; i < 51; i++) {
            int offset = i * stateRecordSize;
            String fullName = WS_STATE_HOLD.substring(offset, offset + 21);
            String abbrevName = WS_STATE_HOLD.substring(offset + 21, offset + 28);
            String abbrev = WS_STATE_HOLD.substring(offset + 28, offset + 30);
            wsStateTable[i] = new State(fullName, abbrevName, abbrev);
        }
        // Sort the table for SEARCH ALL (binary search)
        Arrays.sort(wsStateTable, Comparator.comparing(State::abbrev));
    }

    /**
     * Equivalent to 2000-Process.
     */
    private void process() {
        displayTheTables();
        doSomeCalculating();
        doSomeSearching();
        doSomeSearchingAll();
    }

    /**
     * Equivalent to 2100-Do-Some-Calculating.
     */
    private void doSomeCalculating() {
        // Find the MAX value in the 1D Number table
        System.out.println("Find the Max Number: ");
        wsShowNumber = new BigDecimal(Arrays.stream(ws1dnTable).max().orElse(0));
        System.out.println("Function - Max Number - 1D table is: " + SHOW_NUMBER_FORMAT.format(wsShowNumber));
        System.out.println("Function - Max Number - 1D table is: " + SHOW_NUMBER_FORMAT.format(wsShowNumber)); // Simulating ALL subscript

        // SUM the values in the 1D Number table
        System.out.println("Total the values: ");
        wsShowNumber = new BigDecimal(Arrays.stream(ws1dnTable).sum());
        System.out.println("Function - Total - 1D table is: " + SHOW_NUMBER_FORMAT.format(wsShowNumber));
        System.out.println("Total the values: ");
        System.out.println("Function - Total - 1D table is: " + SHOW_NUMBER_FORMAT.format(wsShowNumber)); // Simulating ALL subscript

        // Find the AVG of the 1D Number table
        System.out.println("Average(MEAN) the values: ");
        wsShowNumber = BigDecimal.valueOf(Arrays.stream(ws1dnTable).average().orElse(0.0));
        System.out.println("Function - Average of Values - 1D table is: " + SHOW_NUMBER_FORMAT.format(wsShowNumber));
        System.out.println("Average(MEAN) the values: ");
        System.out.println("Function - Average of Values - 1D table is: " + SHOW_NUMBER_FORMAT.format(wsShowNumber)); // Simulating ALL subscript

        System.out.println();
        System.out.println("On to 2D tables!!!");
        System.out.println();

        // Student-Course-Grade table report
        for (Student student : wsScStudentTable) {
            System.out.println();
            System.out.println(student.studentName());
            for (Course course : student.courses()) {
                System.out.println("Course: " + course.courseName() + "  Grade: " + course.courseGrade());
            }
        }

        System.out.println();
        System.out.println("On to 3D tables!!!");
        System.out.println();

        // Calculate Company Total
        wsCompanyTotal = calculateSum3di(-1, -1, -1);
        System.out.println();
        System.out.println("Company Total: " + wsCompanyTotal);
        System.out.println();

        // Calculate and print subtotals
        System.out.println("<<< Using SUM ALL >>>");
        System.out.println("Company Totals Report - By Region");
        System.out.println();
        wsRegionTotal = 0;
        wsDivisionTotal = 0;
        wsCompanyTotal = 0;
        for (int i = 0; i < ws3diTable.length; i++) {
            for (int j = 0; j < ws3diTable[i].ws3diL2().length; j++) {
                wsRegionTotal = calculateSum3di(i, j, -1);
                System.out.println("Total for Region: " + ws3diTable[i].ws3diL2()[j].ws3diL2B() + " is " + wsRegionTotal);
            }
            wsDivisionTotal = calculateSum3di(i, -1, -1);
            System.out.println("     Total for Division: " + ws3diTable[i].ws3diA() + " is " + wsDivisionTotal);
            System.out.println();
        }
        wsCompanyTotal = calculateSum3di(-1, -1, -1);
        System.out.println();
        System.out.println("          Total for Company is: " + wsCompanyTotal);

        // Report for 4th quarter only
        System.out.println("<<< Using SUM ALL >>>");
        System.out.println();
        System.out.println("Company Totals Report");
        System.out.println("By Region - 4th Quarter Only");
        System.out.println();
        wsRegionTotal = 0;
        wsDivisionTotal = 0;
        wsCompanyTotal = 0;
        for (int i = 0; i < ws3diTable.length; i++) {
            for (int j = 0; j < ws3diTable[i].ws3diL2().length; j++) {
                wsRegionTotal = calculateSum3di(i, j, 3); // 4th quarter is index 3
                System.out.println("Total for Region: " + ws3diTable[i].ws3diL2()[j].ws3diL2B() + " is " + wsRegionTotal);
            }
            wsDivisionTotal = calculateSum3di(i, -1, 3);
            System.out.println("     Total for Division: " + ws3diTable[i].ws3diA() + " is " + wsDivisionTotal);
            System.out.println();
        }
        wsCompanyTotal = calculateSum3di(-1, -1, 3);
        System.out.println();
        System.out.println("          Total for Company is: " + wsCompanyTotal);

        // Report the Average for each region and division
        System.out.println("<<< Using SUM ALL >>>");
        System.out.println();
        System.out.println("Company Totals Report - By Region");
        System.out.println("Average per Region and Division");
        System.out.println();
        for (int i = 0; i < ws3diTable.length; i++) {
            for (int j = 0; j < ws3diTable[i].ws3diL2().length; j++) {
                BigDecimal regionAvg = calculateMean3di(i, j, -1);
                System.out.println("Average for Region: " + ws3diTable[i].ws3diL2()[j].ws3diL2B() + " is " + AVERAGE_DISPLAY_FORMAT.format(regionAvg));
            }
            BigDecimal divisionAvg = calculateMean3di(i, -1, -1);
            System.out.println("     Average for Division: " + ws3diTable[i].ws3diA() + " is " + AVERAGE_DISPLAY_FORMAT.format(divisionAvg));
            System.out.println();
        }
        BigDecimal companyAvg = calculateMean3di(-1, -1, -1);
        System.out.println();
        System.out.println("          Average for Region/Division/Company is: " + AVERAGE_DISPLAY_FORMAT.format(companyAvg));
    }

    /**
     * Equivalent to 2200-Do-Some-Searching.
     */
    private void doSomeSearching() {
        System.out.println();
        System.out.println("Searching Tables!!!");
        System.out.println();

        // Search for PIAN003 with grade B
        wsStudentFound = false;
        studentSearchLoop:
        for (Student student : wsScStudentTable) {
            for (Course course : student.courses()) {
                if ("PIAN003".equals(course.courseName()) && "B".equals(course.courseGrade())) {
                    System.out.println("*** Musician Found ***");
                    System.out.println(student.studentName() + " got an B in PIAN003.");
                    wsStudentFound = true;
                    break studentSearchLoop;
                }
            }
        }

        System.out.println();
        System.out.println("Searching Again!");
        System.out.println();

        // Search for TUBA567 with grade A
        wsStudentFound = false;
        studentSearchLoop:
        for (Student student : wsScStudentTable) {
            for (Course course : student.courses()) {
                if ("TUBA567".equals(course.courseName()) && "A".equals(course.courseGrade())) {
                    System.out.println("*** Musician Found ***");
                    System.out.println(student.studentName() + " got an A in TUBA567.");
                    wsStudentFound = true;
                    break studentSearchLoop;
                }
            }
        }

        System.out.println();
        System.out.println("Searching Again!");
        System.out.println();

        // Is SALLY HARRIS taking EART164?
        wsStudentFound = false;
        studentSearchLoop:
        for (Student student : wsScStudentTable) {
            if ("SALLY HARRIS        ".equals(student.studentName())) {
                for (Course course : student.courses()) {
                    if ("EART164".equals(course.courseName())) {
                        System.out.println("*** Student Found ***");
                        System.out.println(student.studentName() + " has taken EART164.");
                        wsStudentFound = true;
                        break studentSearchLoop;
                    }
                }
            }
        }

        System.out.println();
        System.out.println("Searching Again!");
        System.out.println();

        // Find ANYONE who's studied TRIG551 or DRUM310
        wsStudentFound = false;
        studentSearchLoop:
        for (Student student : wsScStudentTable) {
            for (Course course : student.courses()) {
                if ("TRIG551".equals(course.courseName()) || "DRUM310".equals(course.courseName())) {
                    System.out.println("*** Student Found ***");
                    System.out.println(student.studentName() + " has taken " + course.courseName() + ".");
                    wsStudentFound = true;
                    break studentSearchLoop;
                }
            }
        }

        System.out.println();
        System.out.println("Searching Again!");
        System.out.println();

        // Find EVERYBODY who's studied BIOL (first match per student)
        for (Student student : wsScStudentTable) {
            for (Course course : student.courses()) {
                if (course.courseName().startsWith("BIOL")) {
                    System.out.println("*** Student Found ***");
                    System.out.println(student.studentName() + " has taken " + course.courseName() + ".");
                    break; // COBOL SEARCH stops at first match
                }
            }
        }

        System.out.println();
        System.out.println("Searching Again!");
        System.out.println();

        // Find EVERYBODY who's studied BIOL (all matches)
        for (Student student : wsScStudentTable) {
            for (Course course : student.courses()) {
                if (course.courseName().startsWith("BIOL")) {
                    System.out.println("*** Student Found ***");
                    System.out.println(student.studentName() + " has taken " + course.courseName() + ".");
                }
            }
        }

        System.out.println();
        System.out.println("Searching Again!");
        System.out.println();

        // What did LISA CRUDUP get in PSYCH23A?
        wsStudentFound = false;
        studentSearchLoop:
        for (Student student : wsScStudentTable) {
            if ("LISA CRUDUP         ".equals(student.studentName())) {
                for (Course course : student.courses()) {
                    if ("PSYC23A".equals(course.courseName())) {
                        System.out.println("*** Student Found ***");
                        System.out.println(student.studentName() + " has taken " + course.courseName() + " and recieved a " + course.courseGrade() + ".");
                        wsStudentFound = true;
                        break studentSearchLoop;
                    }
                }
            }
        }
        if (!wsStudentFound) {
            System.out.println("<<< Student Not Found >>>");
        }

        System.out.println();
        System.out.println("Searching Again!");
        System.out.println();

        // Are there any records with invalid grades?
        wsStudentFound = false; // Re-using flag to check if any bad grades were found
        for (Student student : wsScStudentTable) {
            for (Course course : student.courses()) {
                if (!isValidGrade(course.courseGrade())) {
                    System.out.println("*** Bad Grade Found ***");
                    System.out.println(student.studentName() + " has taken " + course.courseName() + " and recieved a " + course.courseGrade() + ".");
                    wsStudentFound = true;
                }
            }
        }
        if (!wsStudentFound) {
            System.out.println("<<< No Bad Grades were found. >>>");
        }

        System.out.println();
        System.out.println("Done Searching Tables!!!");
        System.out.println();
    }

    /**
     * Equivalent to 2300-Do-Some-Searching-All.
     */
    private void doSomeSearchingAll() {
        System.out.println();
        System.out.println("Searching Tables using ALL");
        System.out.println();

        // SEARCH ALL is a binary search. The table was sorted on load.
        int index = Arrays.binarySearch(wsStateTable, new State(null, null, "TN"), Comparator.comparing(State::abbrev));

        if (index >= 0) {
            State foundState = wsStateTable[index];
            System.out.println(foundState.abbrev() + " is also known as " + foundState.abbrevName() + " and it's full name is " + foundState.fullName() + ".");
        } else {
            System.out.println("RECORD NOT FOUND");
        }

        System.out.println();
        System.out.println("Done Searching Tables with ALL!!!");
        System.out.println();
    }

    /**
     * Equivalent to 2900-Display-The-Tables.
     * This code only runs if DEBUG_MODE is true.
     */
    private void displayTheTables() {
        System.out.println("If DEBUG MODE is on, A bunch of tables will show.");
        if (!DEBUG_MODE) {
            return;
        }

        // Simple Table with Alphanumeric data
        System.out.println("This is the Simple 1D Table:");
        System.out.println("Using numbers as subscripts:");
        for (int i = 0; i < ws1dTable.length; i++) {
            System.out.println("WS-1D-Table - " + (i + 1) + ": " + ws1dTable[i]);
        }
        System.out.println();

        // Simple Table with Numbers
        System.out.println("This is the Simple 1D Number Table:");
        System.out.println("Using numbers as subscripts:");
        for (int i = 0; i < ws1dnTable.length; i++) {
            System.out.println("WS-1DN-Table - " + (i + 1) + ": " + ws1dnTable[i]);
        }
        System.out.println();

        // 2D Table
        System.out.println("This is the 2D Table:");
        System.out.println("Using subscript varying:");
        for (int i = 0; i < ws2dTable.length; i++) {
            System.out.println("WS-2D-Table Entry: " + ws2dTable[i].ws2dA());
            for (int j = 0; j < ws2dTable[i].ws2dL2B().length; j++) {
                System.out.println("      WS-2D-SUB Entry: " + ws2dTable[i].ws2dL2B()[j]);
            }
        }
        System.out.println();

        // 3DS Table
        System.out.println("This is the 3DS Subscripted Table:");
        System.out.println("Using subscript varying:");
        for (Ws3dsTableEntry entry1 : ws3dsTable) {
            System.out.println("WS-3DS-Table Entry: " + entry1.ws3dsA());
            for (Ws3dsL2 entry2 : entry1.ws3dsL2()) {
                System.out.println("      WS-3DS-SUB Entry: " + entry2.ws3dsL2B());
                for (String entry3 : entry2.ws3dsL3C()) {
                    System.out.println("           WS-3DS-SUB-SUB Entry: " + entry3);
                }
            }
        }
        System.out.println();

        // 3DI Table
        System.out.println("This is the Indexed Table:");
        System.out.println("Using index varying:");
        for (Ws3diTableEntry entry1 : ws3diTable) {
            System.out.println("WS-3DI-Table Entry: " + entry1.ws3diA());
            for (Ws3diL2 entry2 : entry1.ws3diL2()) {
                System.out.println("      WS-3DI-SUB Entry: " + entry2.ws3diL2B());
                for (int entry3 : entry2.ws3diL3C()) {
                    System.out.println("           WS-3DI-SUB-SUB Entry: " + entry3);
                }
            }
        }
        System.out.println();

        // State Table
        System.out.println("This is the State 1D Table:");
        System.out.println("Using index varying:");
        // Note: The table is sorted for binary search, so output may differ from original load order.
        for (State state : wsStateTable) {
            System.out.println("State: " + state.abbrev() + " " + state.abbrevName() + " " + state.fullName());
        }
        System.out.println();
    }

    /**
     * Equivalent to 3000-End-Job.
     */
    private void endJob() {
        System.out.println("3000-EOJ: ");
        System.out.println("Normally, I would have something to do here");
    }

    //<editor-fold desc="Helper Methods">

    /**
     * Checks if a grade is valid ('A', 'B', 'C', 'D', 'F').
     * Equivalent to 88 level WS-SC-Valid-Grade.
     */
    private boolean isValidGrade(String grade) {
        return List.of("A", "B", "C", "D", "F").contains(grade);
    }

    /**
     * Calculates the sum of elements in the 3D integer table.
     * Mimics FUNCTION SUM with ALL subscripts.
     * @param d1 Index for dimension 1, or -1 for ALL.
     * @param d2 Index for dimension 2, or -1 for ALL.
     * @param d3 Index for dimension 3, or -1 for ALL.
     * @return The calculated sum.
     */
    private long calculateSum3di(int d1, int d2, int d3) {
        long total = 0;
        for (int i = 0; i < ws3diTable.length; i++) {
            if (d1 != -1 && d1 != i) continue;
            for (int j = 0; j < ws3diTable[i].ws3diL2().length; j++) {
                if (d2 != -1 && d2 != j) continue;
                for (int k = 0; k < ws3diTable[i].ws3diL2()[j].ws3diL3C().length; k++) {
                    if (d3 != -1 && d3 != k) continue;
                    total += ws3diTable[i].ws3diL2()[j].ws3diL3C()[k];
                }
            }
        }
        return total;
    }

    /**
     * Calculates the mean of elements in the 3D integer table.
     * Mimics FUNCTION MEAN with ALL subscripts.
     * @param d1 Index for dimension 1, or -1 for ALL.
     * @param d2 Index for dimension 2, or -1 for ALL.
     * @param d3 Index for dimension 3, or -1 for ALL.
     * @return The calculated mean as a BigDecimal.
     */
    private BigDecimal calculateMean3di(int d1, int d2, int d3) {
        long total = 0;
        long count = 0;
        for (int i = 0; i < ws3diTable.length; i++) {
            if (d1 != -1 && d1 != i) continue;
            for (int j = 0; j < ws3diTable[i].ws3diL2().length; j++) {
                if (d2 != -1 && d2 != j) continue;
                for (int k = 0; k < ws3diTable[i].ws3diL2()[j].ws3diL3C().length; k++) {
                    if (d3 != -1 && d3 != k) continue;
                    total += ws3diTable[i].ws3diL2()[j].ws3diL3C()[k];
                    count++;
                }
            }
        }
        if (count == 0) {
            return BigDecimal.ZERO;
        }
        return BigDecimal.valueOf(total).divide(BigDecimal.valueOf(count), 2, RoundingMode.HALF_UP);
    }

    //</editor-fold>

    /**
     * Main method to run the converted program.
     */
    public static void main(String[] args) {
        new Tablewa().run();
    }
}