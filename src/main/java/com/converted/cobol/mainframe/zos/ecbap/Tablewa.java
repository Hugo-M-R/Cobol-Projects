package com.converted.cobol.mainframe.zos.ecbap;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.OptionalInt;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * Convertido de: TABLEWA
 * Description: Program to test loading and processing tables.
 */
public class Tablewa {

    // Set to true to enable the output from 2900-Display-The-Tables
    private static final boolean DEBUG_MODE = false;

    //<editor-fold desc="Data Structures for COBOL Tables">

    // COBOL: WS-1D-Table-Storage -> WS-1D-Table
    private String[] ws1dTable = new String[5];

    // COBOL: WS-1DN-Table-Storage -> WS-1DN-Table
    private int[] ws1dnTable = new int[5];

    // COBOL: WS-2D-Table-Storage
    static class Ws2dTableRecord {
        String ws2dA;
        String[] ws2dL2B = new String[5];
    }
    private Ws2dTableRecord[] ws2dTable = new Ws2dTableRecord[5];

    // COBOL: WS-Std-Crs-Table-Storage
    static class CourseRecord {
        String wsScCourseName;
        char wsScCourseGrade;
    }

    static class StudentRecord {
        String wsScStudentName;
        CourseRecord[] wsScCourseTable = new CourseRecord[6];
    }
    private StudentRecord[] wsScStudentTable = new StudentRecord[5];

    // COBOL: WS-3DS-Table-Storage
    static class Ws3dsL2Record {
        String ws3dsL2B;
        String[] ws3dsL3C = new String[5];
    }

    static class Ws3dsTableRecord {
        String ws3dsA;
        Ws3dsL2Record[] ws3dsL2 = new Ws3dsL2Record[5];
    }
    private Ws3dsTableRecord[] ws3dsTable = new Ws3dsTableRecord[5];

    // COBOL: WS-3DI-Table-Storage
    static class Ws3diL2Record {
        String ws3diL2B;
        int[] ws3diL3C = new int[4];
    }

    static class Ws3diTableRecord {
        String ws3diA;
        Ws3diL2Record[] ws3diL2 = new Ws3diL2Record[5];
    }
    private Ws3diTableRecord[] ws3diTable = new Ws3diTableRecord[5];

    // COBOL: WS-State-Table-Storage
    static class StateRecord {
        String wsStateFullName;
        String wsStateAbbrevName;
        String wsStateAbbrev;
    }
    private StateRecord[] wsStateTable = new StateRecord[51];

    //</editor-fold>

    //<editor-fold desc="Working Storage Variables">

    // COBOL: WS-Student-Course-Storage
    private boolean wsStudentFoundFlag;

    // COBOL: WS-Company-Storage
    private int wsRegionTotal;
    private int wsDivisionTotal;
    private long wsCompanyTotal;

    // COBOL: WS-Function-Storage
    private BigDecimal wsShowNumber;

    //</editor-fold>

    //<editor-fold desc="Constants for HOLD areas">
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
    private static final DecimalFormat SHOW_NUMBER_FORMAT = new DecimalFormat("######0.00");
    private static final DecimalFormat AVERAGE_DISPLAY_FORMAT = new DecimalFormat("######0.00");
    //</editor-fold>

    /**
     * Main program entry point.
     * COBOL: 0000-Mainline
     */
    public void run() {
        beginJob();
        process();
        endJob();
    }

    /**
     * COBOL: 1000-Begin-Job
     */
    private void beginJob() {
        loadWsTables();
    }

    /**
     * COBOL: 1100-Load-WS-Tables
     */
    private void loadWsTables() {
        // MOVE WS-1D-HOLD TO WS-1D-Table-Setup
        for (int i = 0; i < 5; i++) {
            ws1dTable[i] = WS_1D_HOLD.substring(i * 5, (i + 1) * 5);
        }

        // MOVE WS-1DN-HOLD TO WS-1DN-Table-Setup
        for (int i = 0; i < 5; i++) {
            ws1dnTable[i] = Integer.parseInt(WS_1DN_HOLD.substring(i * 5, (i + 1) * 5));
        }

        // MOVE WS-2D-HOLD TO WS-2D-Table-Setup
        for (int i = 0; i < 5; i++) {
            ws2dTable[i] = new Ws2dTableRecord();
            int base = i * 30;
            ws2dTable[i].ws2dA = WS_2D_HOLD.substring(base, base + 5);
            for (int j = 0; j < 5; j++) {
                ws2dTable[i].ws2dL2B[j] = WS_2D_HOLD.substring(base + 5 + (j * 5), base + 5 + ((j + 1) * 5));
            }
        }

        // MOVE WS-St-Crs-HOLD TO WS-SC-Table-Setup
        for (int i = 0; i < 5; i++) {
            wsScStudentTable[i] = new StudentRecord();
            int studentBase = i * 68;
            wsScStudentTable[i].wsScStudentName = WS_ST_CRS_HOLD.substring(studentBase, studentBase + 20);
            int courseBase = studentBase + 20;
            for (int j = 0; j < 6; j++) {
                wsScStudentTable[i].wsScCourseTable[j] = new CourseRecord();
                int currentCoursePos = courseBase + (j * 8);
                wsScStudentTable[i].wsScCourseTable[j].wsScCourseName = WS_ST_CRS_HOLD.substring(currentCoursePos, currentCoursePos + 7);
                wsScStudentTable[i].wsScCourseTable[j].wsScCourseGrade = WS_ST_CRS_HOLD.charAt(currentCoursePos + 7);
            }
        }

        // MOVE WS-3DS-HOLD TO WS-3DS-Table-Setup
        for (int i1 = 0; i1 < 5; i1++) {
            ws3dsTable[i1] = new Ws3dsTableRecord();
            int base1 = i1 * 155;
            ws3dsTable[i1].ws3dsA = WS_3DS_HOLD.substring(base1, base1 + 5);
            for (int i2 = 0; i2 < 5; i2++) {
                ws3dsTable[i1].ws3dsL2[i2] = new Ws3dsL2Record();
                int base2 = base1 + 5 + (i2 * 30);
                ws3dsTable[i1].ws3dsL2[i2].ws3dsL2B = WS_3DS_HOLD.substring(base2, base2 + 5);
                for (int i3 = 0; i3 < 5; i3++) {
                    int base3 = base2 + 5 + (i3 * 5);
                    ws3dsTable[i1].ws3dsL2[i2].ws3dsL3C[i3] = WS_3DS_HOLD.substring(base3, base3 + 5);
                }
            }
        }

        // MOVE WS-3DI-HOLD TO WS-3DI-Table-Setup
        for (int i1 = 0; i1 < 5; i1++) {
            ws3diTable[i1] = new Ws3diTableRecord();
            int base1 = i1 * 130;
            ws3diTable[i1].ws3diA = WS_3DI_HOLD.substring(base1, base1 + 5);
            for (int i2 = 0; i2 < 5; i2++) {
                ws3diTable[i1].ws3diL2[i2] = new Ws3diL2Record();
                int base2 = base1 + 5 + (i2 * 25);
                ws3diTable[i1].ws3diL2[i2].ws3diL2B = WS_3DI_HOLD.substring(base2, base2 + 5);
                String salesData = WS_3DI_HOLD.substring(base2 + 5, base2 + 25);
                for (int i3 = 0; i3 < 4; i3++) {
                    ws3diTable[i1].ws3diL2[i2].ws3diL3C[i3] = Integer.parseInt(salesData.substring(i3 * 5, (i3 + 1) * 5));
                }
            }
        }

        // MOVE WS-State-HOLD TO WS-State-Table-Setup
        for (int i = 0; i < 51; i++) {
            wsStateTable[i] = new StateRecord();
            String line = WS_STATE_HOLD.substring(i * 30, (i + 1) * 30);
            wsStateTable[i].wsStateFullName = line.substring(0, 21);
            wsStateTable[i].wsStateAbbrevName = line.substring(21, 28);
            wsStateTable[i].wsStateAbbrev = line.substring(28, 30);
        }
        // Sort the table for SEARCH ALL (binary search)
        Arrays.sort(wsStateTable, Comparator.comparing(s -> s.wsStateAbbrev));
    }

    /**
     * COBOL: 2000-Process
     */
    private void process() {
        displayTheTables();
        doSomeCalculating();
        doSomeSearching();
        doSomeSearchingAll();
    }

    /**
     * COBOL: 2100-Do-Some-Calculating
     */
    private void doSomeCalculating() {
        // Find the MAX value in 1D Number table
        System.out.println("Find the Max Number: ");
        wsShowNumber = new BigDecimal(Arrays.stream(ws1dnTable).max().orElse(0));
        System.out.println("Function - Max Number - 1D table is: " + SHOW_NUMBER_FORMAT.format(wsShowNumber));
        System.out.println("Function - Max Number - 1D table is: " + SHOW_NUMBER_FORMAT.format(wsShowNumber)); // Simulating ALL subscript

        // SUM the values in 1D Number table
        System.out.println("Total the values: ");
        wsShowNumber = new BigDecimal(Arrays.stream(ws1dnTable).sum());
        System.out.println("Function - Total - 1D table is: " + SHOW_NUMBER_FORMAT.format(wsShowNumber));
        System.out.println("Total the values: ");
        System.out.println("Function - Total - 1D table is: " + SHOW_NUMBER_FORMAT.format(wsShowNumber)); // Simulating ALL subscript

        // Average the values in 1D Number table
        System.out.println("Average(MEAN) the values: ");
        wsShowNumber = BigDecimal.valueOf(Arrays.stream(ws1dnTable).average().orElse(0.0));
        System.out.println("Function - Average of Values - 1D table is: " + SHOW_NUMBER_FORMAT.format(wsShowNumber));
        System.out.println("Average(MEAN) the values: ");
        System.out.println("Function - Average of Values - 1D table is: " + SHOW_NUMBER_FORMAT.format(wsShowNumber)); // Simulating ALL subscript

        System.out.println();
        System.out.println("On to 2D tables!!!");
        System.out.println();

        // Print Student-Course-Grade table
        for (int i1 = 0; i1 < wsScStudentTable.length; i1++) {
            System.out.println();
            System.out.println(wsScStudentTable[i1].wsScStudentName);
            for (int i2 = 0; i2 < wsScStudentTable[i1].wsScCourseTable.length; i2++) {
                System.out.println("Course: " + wsScStudentTable[i1].wsScCourseTable[i2].wsScCourseName +
                        "  Grade: " + wsScStudentTable[i1].wsScCourseTable[i2].wsScCourseGrade);
            }
        }

        System.out.println();
        System.out.println("On to 3D tables!!!");
        System.out.println();

        // Calculate Company Total
        wsCompanyTotal = Arrays.stream(ws3diTable)
                .flatMap(div -> Arrays.stream(div.ws3diL2))
                .flatMapToInt(reg -> IntStream.of(reg.ws3diL3C))
                .sum();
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
        for (int i1 = 0; i1 < ws3diTable.length; i1++) {
            for (int i2 = 0; i2 < ws3diTable[i1].ws3diL2.length; i2++) {
                wsRegionTotal = IntStream.of(ws3diTable[i1].ws3diL2[i2].ws3diL3C).sum();
                System.out.println("Total for Region: " + ws3diTable[i1].ws3diL2[i2].ws3diL2B + " is " + wsRegionTotal);
            }
            wsDivisionTotal = Arrays.stream(ws3diTable[i1].ws3diL2)
                    .flatMapToInt(reg -> IntStream.of(reg.ws3diL3C))
                    .sum();
            System.out.println("     Total for Division: " + ws3diTable[i1].ws3diA + " is " + wsDivisionTotal);
            System.out.println();
        }
        wsCompanyTotal = Arrays.stream(ws3diTable)
                .flatMap(div -> Arrays.stream(div.ws3diL2))
                .flatMapToInt(reg -> IntStream.of(reg.ws3diL3C))
                .sum();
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
        for (int i1 = 0; i1 < ws3diTable.length; i1++) {
            for (int i2 = 0; i2 < ws3diTable[i1].ws3diL2.length; i2++) {
                wsRegionTotal = ws3diTable[i1].ws3diL2[i2].ws3diL3C[3]; // 4th element is index 3
                System.out.println("Total for Region: " + ws3diTable[i1].ws3diL2[i2].ws3diL2B + " is " + wsRegionTotal);
            }
            wsDivisionTotal = Arrays.stream(ws3diTable[i1].ws3diL2)
                    .mapToInt(reg -> reg.ws3diL3C[3])
                    .sum();
            System.out.println("     Total for Division: " + ws3diTable[i1].ws3diA + " is " + wsDivisionTotal);
            System.out.println();
        }
        wsCompanyTotal = Arrays.stream(ws3diTable)
                .flatMap(div -> Arrays.stream(div.ws3diL2))
                .mapToInt(reg -> reg.ws3diL3C[3])
                .sum();
        System.out.println();
        System.out.println("          Total for Company is: " + wsCompanyTotal);

        // Report the Average for each region and division
        System.out.println("<<< Using SUM ALL >>>");
        System.out.println();
        System.out.println("Company Totals Report - By Region");
        System.out.println("Average per Region and Division");
        System.out.println();
        for (int i1 = 0; i1 < ws3diTable.length; i1++) {
            for (int i2 = 0; i2 < ws3diTable[i1].ws3diL2.length; i2++) {
                double regionAvg = IntStream.of(ws3diTable[i1].ws3diL2[i2].ws3diL3C).average().orElse(0.0);
                System.out.println("Average for Region: " + ws3diTable[i1].ws3diL2[i2].ws3diL2B + " is " + AVERAGE_DISPLAY_FORMAT.format(regionAvg));
            }
            double divisionAvg = Arrays.stream(ws3diTable[i1].ws3diL2)
                    .flatMapToInt(reg -> IntStream.of(reg.ws3diL3C))
                    .average().orElse(0.0);
            System.out.println("     Average for Division: " + ws3diTable[i1].ws3diA + " is " + AVERAGE_DISPLAY_FORMAT.format(divisionAvg));
            System.out.println();
        }
        double companyAvg = Arrays.stream(ws3diTable)
                .flatMap(div -> Arrays.stream(div.ws3diL2))
                .flatMapToInt(reg -> IntStream.of(reg.ws3diL3C))
                .average().orElse(0.0);
        System.out.println();
        System.out.println("          Average for Region/Division/Company is: " + AVERAGE_DISPLAY_FORMAT.format(companyAvg));
    }

    /**
     * COBOL: 2200-Do-Some-Searching
     */
    private void doSomeSearching() {
        System.out.println();
        System.out.println("Searching Tables!!!");
        System.out.println();

        // Search for PIAN003 with grade B
        wsStudentFoundFlag = false;
        studentSearch1:
        for (int i1 = 0; i1 < wsScStudentTable.length; i1++) {
            for (int i2 = 0; i2 < wsScStudentTable[i1].wsScCourseTable.length; i2++) {
                if (wsScStudentTable[i1].wsScCourseTable[i2].wsScCourseName.equals("PIAN003") &&
                    wsScStudentTable[i1].wsScCourseTable[i2].wsScCourseGrade == 'B') {
                    System.out.println("*** Musician Found ***");
                    System.out.println(wsScStudentTable[i1].wsScStudentName + " got an B in PIAN003.");
                    wsStudentFoundFlag = true;
                    break studentSearch1;
                }
            }
        }

        System.out.println();
        System.out.println("Searching Again!");
        System.out.println();

        // Search for TUBA567 with grade A
        wsStudentFoundFlag = false;
        studentSearch2:
        for (int i1 = 0; i1 < wsScStudentTable.length; i1++) {
            for (int i2 = 0; i2 < wsScStudentTable[i1].wsScCourseTable.length; i2++) {
                if (wsScStudentTable[i1].wsScCourseTable[i2].wsScCourseName.equals("TUBA567") &&
                    wsScStudentTable[i1].wsScCourseTable[i2].wsScCourseGrade == 'A') {
                    System.out.println("*** Musician Found ***");
                    System.out.println(wsScStudentTable[i1].wsScStudentName + " got an A in TUBA567.");
                    wsStudentFoundFlag = true;
                    break studentSearch2;
                }
            }
        }

        System.out.println();
        System.out.println("Searching Again!");
        System.out.println();

        // Is SALLY HARRIS taking EART164?
        wsStudentFoundFlag = false;
        studentSearch3:
        for (int i1 = 0; i1 < wsScStudentTable.length; i1++) {
            if (wsScStudentTable[i1].wsScStudentName.trim().equals("SALLY HARRIS")) {
                for (int i2 = 0; i2 < wsScStudentTable[i1].wsScCourseTable.length; i2++) {
                    if (wsScStudentTable[i1].wsScCourseTable[i2].wsScCourseName.equals("EART164")) {
                        System.out.println("*** Student Found ***");
                        System.out.println(wsScStudentTable[i1].wsScStudentName + " has taken EART164.");
                        wsStudentFoundFlag = true;
                        break studentSearch3;
                    }
                }
            }
        }

        System.out.println();
        System.out.println("Searching Again!");
        System.out.println();

        // Find ANYONE who's studied TRIG551 or DRUM310
        wsStudentFoundFlag = false;
        studentSearch4:
        for (int i1 = 0; i1 < wsScStudentTable.length; i1++) {
            for (int i2 = 0; i2 < wsScStudentTable[i1].wsScCourseTable.length; i2++) {
                String courseName = wsScStudentTable[i1].wsScCourseTable[i2].wsScCourseName;
                if (courseName.equals("TRIG551") || courseName.equals("DRUM310")) {
                    System.out.println("*** Student Found ***");
                    System.out.println(wsScStudentTable[i1].wsScStudentName + " has taken " + courseName + ".");
                    wsStudentFoundFlag = true;
                    break studentSearch4;
                }
            }
        }

        System.out.println();
        System.out.println("Searching Again!");
        System.out.println();

        // Find EVERYBODY who's studied BIOL (first occurrence per student)
        for (int i1 = 0; i1 < wsScStudentTable.length; i1++) {
            for (int i2 = 0; i2 < wsScStudentTable[i1].wsScCourseTable.length; i2++) {
                String courseName = wsScStudentTable[i1].wsScCourseTable[i2].wsScCourseName;
                if (courseName.startsWith("BIOL")) {
                    System.out.println("*** Student Found ***");
                    System.out.println(wsScStudentTable[i1].wsScStudentName + " has taken " + courseName + ".");
                    break; // Found one for this student, move to the next
                }
            }
        }

        System.out.println();
        System.out.println("Searching Again!");
        System.out.println();

        // Find EVERYBODY who's studied BIOL (all occurrences)
        for (int i1 = 0; i1 < wsScStudentTable.length; i1++) {
            for (int i2 = 0; i2 < wsScStudentTable[i1].wsScCourseTable.length; i2++) {
                String courseName = wsScStudentTable[i1].wsScCourseTable[i2].wsScCourseName;
                if (courseName.startsWith("BIOL")) {
                    System.out.println("*** Student Found ***");
                    System.out.println(wsScStudentTable[i1].wsScStudentName + " has taken " + courseName + ".");
                }
            }
        }

        System.out.println();
        System.out.println("Searching Again!");
        System.out.println();

        // What did LISA CRUDUP get in PSYCH23A?
        wsStudentFoundFlag = false;
        studentSearch5:
        for (int i1 = 0; i1 < wsScStudentTable.length; i1++) {
            if (wsScStudentTable[i1].wsScStudentName.trim().equals("LISA CRUDUP")) {
                for (int i2 = 0; i2 < wsScStudentTable[i1].wsScCourseTable.length; i2++) {
                    if (wsScStudentTable[i1].wsScCourseTable[i2].wsScCourseName.equals("PSYC23A")) {
                        System.out.println("*** Student Found ***");
                        System.out.println(wsScStudentTable[i1].wsScStudentName + " has taken " +
                                wsScStudentTable[i1].wsScCourseTable[i2].wsScCourseName + " and recieved a " +
                                wsScStudentTable[i1].wsScCourseTable[i2].wsScCourseGrade + ".");
                        wsStudentFoundFlag = true;
                        break studentSearch5;
                    }
                }
            }
        }
        if (!wsStudentFoundFlag) {
            System.out.println("<<< Student Not Found >>>");
        }

        System.out.println();
        System.out.println("Searching Again!");
        System.out.println();

        // Are there any records with invalid grades?
        wsStudentFoundFlag = false; // Re-using flag to mean "bad grade found"
        boolean badGradeFound = false;
        for (int i1 = 0; i1 < wsScStudentTable.length; i1++) {
            for (int i2 = 0; i2 < wsScStudentTable[i1].wsScCourseTable.length; i2++) {
                if (!isWsScValidGrade(wsScStudentTable[i1].wsScCourseTable[i2].wsScCourseGrade)) {
                    System.out.println("*** Bad Grade Found ***");
                    System.out.println(wsScStudentTable[i1].wsScStudentName + " has taken " +
                            wsScStudentTable[i1].wsScCourseTable[i2].wsScCourseName + " and recieved a " +
                            wsScStudentTable[i1].wsScCourseTable[i2].wsScCourseGrade + ".");
                    badGradeFound = true;
                }
            }
        }
        if (!badGradeFound) {
            System.out.println("<<< No Bad Grades were found. >>>");
        }

        System.out.println();
        System.out.println("Done Searching Tables!!!");
        System.out.println();
    }

    /**
     * Helper for 88 level WS-SC-Valid-Grade
     */
    private boolean isWsScValidGrade(char grade) {
        return "ABCDF".indexOf(grade) != -1;
    }

    /**
     * COBOL: 2300-Do-Some-Searching-All
     */
    private void doSomeSearchingAll() {
        System.out.println();
        System.out.println("Searching Tables using ALL");
        System.out.println();

        // Create a dummy record for searching
        StateRecord key = new StateRecord();
        key.wsStateAbbrev = "TN";

        int index = Arrays.binarySearch(wsStateTable, key, Comparator.comparing(s -> s.wsStateAbbrev));

        if (index >= 0) {
            StateRecord foundRecord = wsStateTable[index];
            System.out.println(foundRecord.wsStateAbbrev + " is also known as " +
                    foundRecord.wsStateAbbrevName + " and it's full name is " +
                    foundRecord.wsStateFullName + ".");
        } else {
            System.out.println("RECORD NOT FOUND");
        }

        System.out.println();
        System.out.println("Done Searching Tables with ALL!!!");
        System.out.println();
    }

    /**
     * COBOL: 2900-Display-The-Tables
     */
    private void displayTheTables() {
        System.out.println("If DEBUG MODE is on, A bunch of tables will show.");
        if (!DEBUG_MODE) {
            return;
        }

        // Simple Table with Alphanumeric data
        System.out.println("This is the Simple 1D Table:");
        System.out.println("Using numbers as subscripts:");
        for (int i = 0; i < 5; i++) {
            System.out.println("WS-1D-Table - " + (i + 1) + ": " + ws1dTable[i]);
        }
        System.out.println();

        System.out.println("This is the Simple 1D Table:");
        System.out.println("Using subscript addition:");
        for (int i = 0; i < 5; i++) {
            System.out.println("WS-1D-Table Entry: " + ws1dTable[i]);
        }
        System.out.println();

        System.out.println("This is the Simple 1D Table:");
        System.out.println("Using subscript varying:");
        for (int i = 0; i < 5; i++) {
            System.out.println("WS-1D-Table Entry: " + ws1dTable[i]);
        }
        System.out.println();

        // Simple Table with Numbers
        System.out.println("This is the Simple 1D Number Table:");
        System.out.println("Using numbers as subscripts:");
        for (int i = 0; i < 5; i++) {
            System.out.println("WS-1DN-Table - " + (i + 1) + ": " + ws1dnTable[i]);
        }
        System.out.println();

        System.out.println("This is the Simple 1D Number Table:");
        System.out.println("Using subscript addition:");
        for (int i = 0; i < 5; i++) {
            System.out.println("WS-1DN-Table Entry: " + ws1dnTable[i]);
        }
        System.out.println();

        System.out.println("This is the Simple 1D Number Table:");
        System.out.println("Using subscript varying:");
        for (int i = 0; i < 5; i++) {
            System.out.println("WS-1DN-Table Entry: " + ws1dnTable[i]);
        }
        System.out.println();

        // 2D Table
        System.out.println("This is the 2D Table:");
        System.out.println("Using numbers as subscripts:");
        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 5; j++) {
                System.out.println("WS-2D-Table " + (i + 1) + "-Level " + (j + 1) + ": " + ws2dTable[i].ws2dA + "-" + ws2dTable[i].ws2dL2B[j]);
            }
            System.out.println();
        }

        System.out.println("This is the Two Dim Table:");
        System.out.println("Using subscript varying:");
        for (int i1 = 0; i1 < 5; i1++) {
            System.out.println("WS-2D-Table Entry: " + ws2dTable[i1].ws2dA);
            for (int i2 = 0; i2 < 5; i2++) {
                System.out.println("      WS-2D-SUB Entry: " + ws2dTable[i1].ws2dL2B[i2]);
            }
        }
        System.out.println();

        // 3DS Table
        System.out.println("This is the 3DS Subscripted Table:");
        System.out.println("Using subscript varying:");
        for (int i1 = 0; i1 < 5; i1++) {
            System.out.println("WS-3DS-Table Entry: " + ws3dsTable[i1].ws3dsA);
            for (int i2 = 0; i2 < 5; i2++) {
                System.out.println("      WS-3DS-SUB Entry: " + ws3dsTable[i1].ws3dsL2[i2].ws3dsL2B);
                for (int i3 = 0; i3 < 5; i3++) {
                    System.out.println("           WS-3DS-SUB-SUB Entry: " + ws3dsTable[i1].ws3dsL2[i2].ws3dsL3C[i3]);
                }
            }
        }
        System.out.println();

        // 3DI Table
        System.out.println("This is the Indexed Table:");
        System.out.println("Using index varying:");
        for (int i1 = 0; i1 < 5; i1++) {
            System.out.println("WS-3DI-Table Entry: " + ws3diTable[i1].ws3diA);
            for (int i2 = 0; i2 < 5; i2++) {
                System.out.println("      WS-3DI-SUB Entry: " + ws3diTable[i1].ws3diL2[i2].ws3diL2B);
                for (int i3 = 0; i3 < 4; i3++) {
                    System.out.println("           WS-3DI-SUB-SUB Entry: " + ws3diTable[i1].ws3diL2[i2].ws3diL3C[i3]);
                }
            }
        }
        System.out.println();

        // State Table
        System.out.println("This is the State 1D Table:");
        System.out.println("Using index varying:");
        // Note: The Java array is sorted, so output may differ from original COBOL debug output if it wasn't sorted there.
        for (int i = 0; i < wsStateTable.length; i++) {
            System.out.println("State: " + wsStateTable[i].wsStateAbbrev + " " + wsStateTable[i].wsStateAbbrevName + " " + wsStateTable[i].wsStateFullName);
        }
        System.out.println();
    }

    /**
     * COBOL: 3000-End-Job
     */
    private void endJob() {
        System.out.println("3000-EOJ: ");
        System.out.println("Normally, I would have something to do here");
    }

    /**
     * Ponto de entrada
     */
    public static void main(String[] args) {
        new Tablewa().run();
    }
}