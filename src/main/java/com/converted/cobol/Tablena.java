package com.converted.cobol;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.OptionalInt;
import java.util.stream.IntStream;

/**
 * Converted from: TABLENA
 * Description: Program to test loading and processing tables.
 */
public class Tablena {

    // COBOL: WITH DEBUGGING MODE
    private static final boolean DEBUG_MODE = false;

    //<editor-fold desc="Data Structures (from DATA DIVISION)">

    // From WS-1D-Table-Storage
    private static final int WS_1D_ELEMENT_CNT = 5;
    private String[] ws1dTable = new String[WS_1D_ELEMENT_CNT];

    // From WS-1DN-Table-Storage
    private static final int WS_1DN_ELEMENT_CNT = 5;
    private int[] ws1dnTable = new int[WS_1DN_ELEMENT_CNT];

    // From WS-2D-Table-Storage
    private static final int WS_2D_ELEMENT1_CNT = 5;
    private static final int WS_2D_ELEMENT2_CNT = 5;
    static class Ws2dTableEntry {
        String ws2dA;
        String[] ws2dL2 = new String[WS_2D_ELEMENT2_CNT];
    }
    private Ws2dTableEntry[] ws2dTable = new Ws2dTableEntry[WS_2D_ELEMENT1_CNT];

    // From WS-2DN-Table-Storage (Not used in PROCEDURE DIVISION, but defined for completeness)
    // private static final int WS_2DN_ELEMENT1_CNT = 5;
    // private static final int WS_2DN_ELEMENT2_CNT = 5;
    // static class Ws2dnTableEntry {
    //     String ws2dnA;
    //     BigDecimal[] ws2dnL2 = new BigDecimal[WS_2DN_ELEMENT2_CNT];
    // }
    // private Ws2dnTableEntry[] ws2dnTable = new Ws2dnTableEntry[WS_2DN_ELEMENT1_CNT];

    // From WS-Std-Crs-Table-Storage
    private static final int WS_SC_ELEMENT1_CNT = 5;
    private static final int WS_SC_ELEMENT2_CNT = 6;
    static record Course(String courseName, String courseGrade) {}
    static record Student(String studentName, Course[] courses) {}
    private Student[] wsScStudentTable = new Student[WS_SC_ELEMENT1_CNT];

    // From WS-3DS-Table-Storage
    private static final int WS_3DS_ELEMENT1_CNT = 5;
    private static final int WS_3DS_ELEMENT2_CNT = 5;
    private static final int WS_3DS_ELEMENT3_CNT = 5;
    static class Ws3dsL2 {
        String ws3dsL2B;
        String[] ws3dsL3C = new String[WS_3DS_ELEMENT3_CNT];
    }
    static class Ws3dsTableEntry {
        String ws3dsA;
        Ws3dsL2[] ws3dsL2 = new Ws3dsL2[WS_3DS_ELEMENT2_CNT];
    }
    private Ws3dsTableEntry[] ws3dsTable = new Ws3dsTableEntry[WS_3DS_ELEMENT1_CNT];

    // From WS-3DI-Table-Storage
    private static final int WS_3DI_ELEMENT1_CNT = 5;
    private static final int WS_3DI_ELEMENT2_CNT = 5;
    private static final int WS_3DI_ELEMENT3_CNT = 4;
    static class Ws3diL2 {
        String ws3diL2B;
        int[] ws3diL3C = new int[WS_3DI_ELEMENT3_CNT];
    }
    static class Ws3diTableEntry {
        String ws3diA;
        Ws3diL2[] ws3diL2 = new Ws3diL2[WS_3DI_ELEMENT2_CNT];
    }
    private Ws3diTableEntry[] ws3diTable = new Ws3diTableEntry[WS_3DI_ELEMENT1_CNT];

    // From WS-State-Table-Storage
    private static final int WS_STATE_ELEMENT_CNT = 51;
    static record State(String stateFullName, String stateAbbrevName, String stateAbbrev) {}
    private State[] wsStateTable = new State[WS_STATE_ELEMENT_CNT];

    // From WS-Student-Course-Storage
    private boolean wsStudentFound;

    // From WS-Company-Storage
    private BigDecimal wsRegionTotal = BigDecimal.ZERO;
    private BigDecimal wsDivisionTotal = BigDecimal.ZERO;
    private BigDecimal wsCompanyTotal = BigDecimal.ZERO;
    private int wsRegionCounter = 0;
    private int wsDivisionCounter = 0;
    private int wsCompanyCounter = 0;

    // From WS-Function-Storage
    private BigDecimal wsShowNumber;
    private int wsHoldCounter = 0;
    private int wsHoldValue = 0;
    private int wsHoldHighValue = 0;
    private int wsHoldLowValue = 9999;

    //</editor-fold>

    //<editor-fold desc="Hardcoded Data (from VALUE clauses)">

    private static final String WS_1D_HOLD = "ST-A1ST-A2ST-A3ST-A4ST-A5";
    private static final String WS_1DN_HOLD = "0001000040000500002000030";
    private static final String WS_ST_CRS_HOLD = """
            ROBERT K KAHN       ANTH101BCALC687ASOCS200CALGB12BAPHYS002AFLUT140C\
            LISA CRUDUP         BIOL201ATRIG551DSHAK213APSYC23ABBIOL002CDRUM310C\
            RICHARD HILDEBRAND  POLY555CGEOM231ARLIT560DBIOL13DBMECH002AACCO140B\
            LORETTA PANTOLINE   TUBA567ASTAT043CSHOP980ACHEM534HASTR002BVIOL610B\
            SALLY HARRIS        MEDC522CPIAN003BSPAN760AEART164BRUSS002BPIAN170A""";
    private static final String WS_2D_HOLD = """
            DT-A1DTL11DTL12DTL13DTL14DTL15\
            DT-A2DTL21DTL22DTL23DTL24DTL25\
            DT-A3DTL31DTL32DTL33DTL34DTL35\
            DT-A4DTL41DTL42DTL43DTL44DTL45\
            DT-A5DTL51DTL52DTL53DTL54DTL55""";
    private static final String WS_3DS_HOLD = """
            TT-A1A1LB1B1LC1B1LC2B1LC3B1LC4B1LC5A1LB2B2LC1B2LC2B2LC3B2LC4B2LC5A1LB3B3LC1B3LC2B3LC3B3LC4B3LC5A1LB4B4LC1B4LC2B4LC3B4LC4B4LC5A1LB5B5LC1B5LC2B5LC3B5LC4B5LC5\
            TT-A2A2LB1B1LC1B1LC2B1LC3B1LC4B1LC5A2LB2B2LC1B2LC2B2LC3B2LC4B2LC5A2LB3B3LC1B3LC2B3LC3B3LC4B3LC5A2LB4B4LC1B4LC2B4LC3B4LC4B4LC5A2LB5B5LC1B5LC2B5LC3B5LC4B5LC5\
            TT-A3A3LB1B1LC1B1LC2B1LC3B1LC4B1LC5A3LB2B2LC1B2LC2B2LC3B2LC4B2LC5A3LB3B3LC1B3LC2B3LC3B3LC4B3LC5A3LB4B4LC1B4LC2B4LC3B4LC4B4LC5A3LB5B5LC1B5LC2B5LC3B5LC4B5LC5\
            TT-A4A4LB1B1LC1B1LC2B1LC3B1LC4B1LC5A4LB2B2LC1B2LC2B2LC3B2LC4B2LC5A4LB3B3LC1B3LC2B3LC3B3LC4B3LC5A4LB4B4LC1B4LC2B4LC3B4LC4B4LC5A4LB5B5LC1B5LC2B5LC3B5LC4B5LC5\
            TT-A5A5LB1B1LC1B1LC2B1LC3B1LC4B1LC5A5LB2B2LC1B2LC2B2LC3B2LC4B2LC5A5LB3B3LC1B3LC2B3LC3B3LC4B3LC5A5LB4B4LC1B4LC2B4LC3B4LC4B4LC5A5LB5B5LC1B5LC2B5LC3B5LC4B5LC5""";
    private static final String WS_3DI_HOLD = """
            3D-A1A1LB100100001000010000100A1LB200200002000020000200A1LB300300003000030000300A1LB400400004000040000400A1LB500500005000050000500\
            3D-A2A2LB100100001000010000100A2LB200200002000020000200A2LB300300003000030000300A2LB400400004000040000400A2LB500500005000050000500\
            3D-A3A3LB100100001000010000100A3LB200200002000020000200A3LB300300003000030000300A3LB400400004000040000400A3LB500500005000050000500\
            3D-A4A4LB100100001000010000100A4LB200200002000020000200A4LB300300003000030000300A4LB400400004000040000400A4LB500500005000050000500\
            3D-A5A5LB100100001000010000100A5LB200200002000020000200A5LB300300003000030000300A5LB400400004000040000400A5LB500500005000050000500""";
    private static final String WS_STATE_HOLD = """
            Alaska               Alaska AK\
            Alabama              Ala.   AL\
            Arkansas             Ark.   AR\
            Arizona              Ariz.  AZ\
            California           Calif. CA\
            Colorado             Colo.  CO\
            Connecticut          Conn.  CT\
            District of Columbia D.C.   DC\
            Delaware             Del.   DE\
            Florida              Fla.   FL\
            Georgia              Ga.    GA\
            Hawaii               Hawaii HI\
            Iowa                 Iowa   IA\
            Idaho                Idaho  ID\
            Illinois             Ill.   IL\
            Indiana              Ind.   IN\
            Kansas               Kans.  KS\
            Kentucky             Ky.    KY\
            Louisiana            La.    LA\
            Massachusetts        Mass.  MA\
            Maryland             Md.    MD\
            Maine                Maine  ME\
            Michigan             Mich.  MI\
            Minnesota            Minn.  MN\
            Missouri             Mo.    MO\
            Mississippi          Miss.  MS\
            Montana              Mont.  MT\
            North Carolina       N.C.   NC\
            North Dakota         N.D.   ND\
            Nebraska             Nebr.  NE\
            New Hampshire        N.H.   NH\
            New Jersey           N.J.   NJ\
            New Mexico           N.M.   NM\
            Nevada               Nev.   NV\
            New York             N.Y.   NY\
            Ohio                 Ohio   OH\
            Oklahoma             Okla.  OK\
            Oregon               Ore.   OR\
            Pennsylvania         Pa.    PA\
            Rhode Island         R.I.   RI\
            South Carolina       S.C.   SC\
            South Dakota         S.D.   SD\
            Tennessee            Tenn.  TN\
            Texas                Tex.   TX\
            Utah                 Utah   UT\
            Virginia             Va.    VA\
            Vermont              Vt.    VT\
            Washington           Wash.  WA\
            Wisconsin            Wis.   WI\
            West Virginia        W.Va.  WV\
            Wyoming              Wyo.   WY""";

    //</editor-fold>

    //<editor-fold desc="Formatting Constants and Methods">

    private static final DecimalFormat SHOW_NUMBER_FORMAT = new DecimalFormat("######0.00");
    private static final DecimalFormat AVERAGE_DISPLAY_FORMAT = new DecimalFormat("#####0.00");

    private String formatShowNumber(BigDecimal value) {
        return SHOW_NUMBER_FORMAT.format(value);
    }

    private String formatAverageDisplay(BigDecimal value) {
        return AVERAGE_DISPLAY_FORMAT.format(value);
    }

    //</editor-fold>

    /**
     * Main entry point, equivalent to 0000-Mainline in COBOL.
     */
    public void run() {
        beginJob();
        process();
        endJob();
    }

    /**
     * COBOL Paragraph: 1000-Begin-Job
     */
    private void beginJob() {
        loadWsTables();
    }

    /**
     * COBOL Paragraph: 1100-Load-WS-Tables
     * Parses the hardcoded strings and populates the table arrays.
     */
    private void loadWsTables() {
        // MOVE WS-1D-HOLD TO WS-1D-Table-Setup
        for (int i = 0; i < WS_1D_ELEMENT_CNT; i++) {
            ws1dTable[i] = WS_1D_HOLD.substring(i * 5, (i + 1) * 5);
        }

        // MOVE WS-1DN-HOLD TO WS-1DN-Table-Setup
        for (int i = 0; i < WS_1DN_ELEMENT_CNT; i++) {
            ws1dnTable[i] = Integer.parseInt(WS_1DN_HOLD.substring(i * 5, (i + 1) * 5));
        }

        // MOVE WS-2D-HOLD TO WS-2D-Table-Setup
        for (int i = 0; i < WS_2D_ELEMENT1_CNT; i++) {
            ws2dTable[i] = new Ws2dTableEntry();
            int base = i * 30;
            ws2dTable[i].ws2dA = WS_2D_HOLD.substring(base, base + 5);
            for (int j = 0; j < WS_2D_ELEMENT2_CNT; j++) {
                ws2dTable[i].ws2dL2[j] = WS_2D_HOLD.substring(base + 5 + (j * 5), base + 5 + ((j + 1) * 5));
            }
        }

        // MOVE WS-St-Crs-HOLD TO WS-SC-Table-Setup
        for (int i = 0; i < WS_SC_ELEMENT1_CNT; i++) {
            int base = i * 68;
            String studentName = WS_ST_CRS_HOLD.substring(base, base + 20);
            Course[] courses = new Course[WS_SC_ELEMENT2_CNT];
            for (int j = 0; j < WS_SC_ELEMENT2_CNT; j++) {
                int courseBase = base + 20 + (j * 8);
                String courseName = WS_ST_CRS_HOLD.substring(courseBase, courseBase + 7);
                String courseGrade = WS_ST_CRS_HOLD.substring(courseBase + 7, courseBase + 8);
                courses[j] = new Course(courseName, courseGrade);
            }
            wsScStudentTable[i] = new Student(studentName, courses);
        }

        // MOVE WS-3DS-HOLD TO WS-3DS-Table-Setup
        for (int i = 0; i < WS_3DS_ELEMENT1_CNT; i++) {
            ws3dsTable[i] = new Ws3dsTableEntry();
            int base = i * 155;
            ws3dsTable[i].ws3dsA = WS_3DS_HOLD.substring(base, base + 5);
            for (int j = 0; j < WS_3DS_ELEMENT2_CNT; j++) {
                ws3dsTable[i].ws3dsL2[j] = new Ws3dsL2();
                int l2Base = base + 5 + (j * 30);
                ws3dsTable[i].ws3dsL2[j].ws3dsL2B = WS_3DS_HOLD.substring(l2Base, l2Base + 5);
                for (int k = 0; k < WS_3DS_ELEMENT3_CNT; k++) {
                    ws3dsTable[i].ws3dsL2[j].ws3dsL3C[k] = WS_3DS_HOLD.substring(l2Base + 5 + (k * 5), l2Base + 5 + ((k + 1) * 5));
                }
            }
        }

        // MOVE WS-3DI-HOLD TO WS-3DI-Table-Setup
        for (int i = 0; i < WS_3DI_ELEMENT1_CNT; i++) {
            ws3diTable[i] = new Ws3diTableEntry();
            int base = i * 130;
            ws3diTable[i].ws3diA = WS_3DI_HOLD.substring(base, base + 5);
            for (int j = 0; j < WS_3DI_ELEMENT2_CNT; j++) {
                ws3diTable[i].ws3diL2[j] = new Ws3diL2();
                int l2Base = base + 5 + (j * 25);
                ws3diTable[i].ws3diL2[j].ws3diL2B = WS_3DI_HOLD.substring(l2Base, l2Base + 5);
                for (int k = 0; k < WS_3DI_ELEMENT3_CNT; k++) {
                    ws3diTable[i].ws3diL2[j].ws3diL3C[k] = Integer.parseInt(WS_3DI_HOLD.substring(l2Base + 5 + (k * 5), l2Base + 5 + ((k + 1) * 5)));
                }
            }
        }

        // MOVE WS-State-HOLD TO WS-State-Table-Setup
        for (int i = 0; i < WS_STATE_ELEMENT_CNT; i++) {
            int base = i * 30;
            String fullName = WS_STATE_HOLD.substring(base, base + 21);
            String abbrevName = WS_STATE_HOLD.substring(base + 21, base + 28);
            String abbrev = WS_STATE_HOLD.substring(base + 28, base + 30);
            wsStateTable[i] = new State(fullName, abbrevName, abbrev);
        }
    }

    /**
     * COBOL Paragraph: 2000-Process
     */
    private void process() {
        displayTheTables();
        doSomeCalculating();
        doSomeSearching();
        doSomeSearchingAll();
    }

    /**
     * COBOL Paragraph: 2100-Do-Some-Calculating
     */
    private void doSomeCalculating() {
        // Find the MAX value using FUNCTION MAX
        System.out.println("Find the Max Number: ");
        OptionalInt max = Arrays.stream(ws1dnTable).max();
        wsShowNumber = new BigDecimal(max.orElse(0));
        System.out.println("Function - Max Number - 1D table is: " + formatShowNumber(wsShowNumber));

        // Find the MAX value using PERFORM VARYING
        wsHoldHighValue = 0;
        for (int ws1dnSub = 0; ws1dnSub < WS_1DN_ELEMENT_CNT; ws1dnSub++) {
            if (ws1dnTable[ws1dnSub] > wsHoldHighValue) {
                wsHoldHighValue = ws1dnTable[ws1dnSub];
            }
        }
        wsShowNumber = new BigDecimal(wsHoldHighValue);
        System.out.println(" Perform - Max Number - 1D table is: " + formatShowNumber(wsShowNumber));

        // SUM the values using FUNCTION SUM
        System.out.println("Total the values: ");
        int sum = Arrays.stream(ws1dnTable).sum();
        wsShowNumber = new BigDecimal(sum);
        System.out.println("Function - Total - 1D table is: " + formatShowNumber(wsShowNumber));

        // SUM the values using PERFORM VARYING
        wsHoldHighValue = 0;
        for (int ws1dnSub = 0; ws1dnSub < WS_1DN_ELEMENT_CNT; ws1dnSub++) {
            wsHoldHighValue += ws1dnTable[ws1dnSub];
        }
        wsShowNumber = new BigDecimal(wsHoldHighValue);
        System.out.println(" Perform - Total - 1D table is: " + formatShowNumber(wsShowNumber));

        // Average the values using FUNCTION MEAN
        System.out.println("Average(MEAN) the values: ");
        double average = Arrays.stream(ws1dnTable).average().orElse(0.0);
        wsShowNumber = BigDecimal.valueOf(average);
        System.out.println("Function - Average of Values - 1D table is: " + formatShowNumber(wsShowNumber));

        // Average the values using PERFORM VARYING
        wsHoldValue = 0;
        wsHoldCounter = 0;
        for (int ws1dnSub = 0; ws1dnSub < WS_1DN_ELEMENT_CNT; ws1dnSub++) {
            wsHoldCounter++;
            wsHoldValue += ws1dnTable[ws1dnSub];
        }
        wsShowNumber = new BigDecimal(wsHoldValue).divide(new BigDecimal(wsHoldCounter), 2, RoundingMode.HALF_UP);
        System.out.println(" Perform - Average of Values - 1D table is: " + formatShowNumber(wsShowNumber));

        System.out.println();
        System.out.println("On to 2D tables!!!");
        System.out.println();

        // Display Student-Course-Grade table
        for (int wsScStIdx = 0; wsScStIdx < WS_SC_ELEMENT1_CNT; wsScStIdx++) {
            System.out.println();
            System.out.println(wsScStudentTable[wsScStIdx].studentName());
            for (int wsScCrsIdx = 0; wsScCrsIdx < WS_SC_ELEMENT2_CNT; wsScCrsIdx++) {
                System.out.println("Course: " + wsScStudentTable[wsScStIdx].courses()[wsScCrsIdx].courseName()
                        + "  Grade: " + wsScStudentTable[wsScStIdx].courses()[wsScCrsIdx].courseGrade());
            }
        }

        System.out.println();
        System.out.println("On to 3D tables!!!");
        System.out.println();

        // Calculate Company Total
        wsCompanyTotal = BigDecimal.ZERO;
        for (int i = 0; i < WS_3DI_ELEMENT1_CNT; i++) {
            for (int j = 0; j < WS_3DI_ELEMENT2_CNT; j++) {
                for (int k = 0; k < WS_3DI_ELEMENT3_CNT; k++) {
                    wsCompanyTotal = wsCompanyTotal.add(BigDecimal.valueOf(ws3diTable[i].ws3diL2[j].ws3diL3C[k]));
                }
            }
        }
        System.out.println();
        System.out.println("Company Total: " + wsCompanyTotal);
        System.out.println();

        // Company Totals Report - By Region
        System.out.println();
        System.out.println("Company Totals Report - By Region");
        System.out.println();
        wsRegionTotal = BigDecimal.ZERO;
        wsDivisionTotal = BigDecimal.ZERO;
        wsCompanyTotal = BigDecimal.ZERO;
        for (int i = 0; i < WS_3DI_ELEMENT1_CNT; i++) {
            for (int j = 0; j < WS_3DI_ELEMENT2_CNT; j++) {
                for (int k = 0; k < WS_3DI_ELEMENT3_CNT; k++) {
                    wsRegionTotal = wsRegionTotal.add(BigDecimal.valueOf(ws3diTable[i].ws3diL2[j].ws3diL3C[k]));
                }
                System.out.println("Total for Region: " + ws3diTable[i].ws3diL2[j].ws3diL2B + " is " + wsRegionTotal);
                wsDivisionTotal = wsDivisionTotal.add(wsRegionTotal);
                wsRegionTotal = BigDecimal.ZERO;
            }
            System.out.println("     Total for Division: " + ws3diTable[i].ws3diA + " is " + wsDivisionTotal);
            System.out.println();
            wsCompanyTotal = wsCompanyTotal.add(wsDivisionTotal);
            wsDivisionTotal = BigDecimal.ZERO;
        }
        System.out.println();
        System.out.println("          Total for Company is: " + wsCompanyTotal);

        // Company Totals Report - 4th Quarter Only
        System.out.println();
        System.out.println("Company Totals Report");
        System.out.println("By Region - 4th Quarter Only");
        System.out.println();
        wsRegionTotal = BigDecimal.ZERO;
        wsDivisionTotal = BigDecimal.ZERO;
        wsCompanyTotal = BigDecimal.ZERO;
        for (int i = 0; i < WS_3DI_ELEMENT1_CNT; i++) {
            for (int j = 0; j < WS_3DI_ELEMENT2_CNT; j++) {
                wsRegionTotal = BigDecimal.valueOf(ws3diTable[i].ws3diL2[j].ws3diL3C[3]); // Index 3 is 4th element
                System.out.println("Total for Region: " + ws3diTable[i].ws3diL2[j].ws3diL2B + " is " + wsRegionTotal);
                wsDivisionTotal = wsDivisionTotal.add(wsRegionTotal);
                wsRegionTotal = BigDecimal.ZERO;
            }
            System.out.println("     Total for Division: " + ws3diTable[i].ws3diA + " is " + wsDivisionTotal);
            System.out.println();
            wsCompanyTotal = wsCompanyTotal.add(wsDivisionTotal);
            wsDivisionTotal = BigDecimal.ZERO;
        }
        System.out.println();
        System.out.println("          Total for Company is: " + wsCompanyTotal);

        // Company Totals Report - Average per Region and Division
        System.out.println();
        System.out.println("Company Totals Report - By Region");
        System.out.println("Average per Region and Division");
        System.out.println();
        wsRegionTotal = BigDecimal.ZERO;
        wsDivisionTotal = BigDecimal.ZERO;
        wsCompanyTotal = BigDecimal.ZERO;
        wsRegionCounter = 0;
        wsDivisionCounter = 0;
        wsCompanyCounter = 0;
        for (int i = 0; i < WS_3DI_ELEMENT1_CNT; i++) {
            for (int j = 0; j < WS_3DI_ELEMENT2_CNT; j++) {
                for (int k = 0; k < WS_3DI_ELEMENT3_CNT; k++) {
                    wsRegionTotal = wsRegionTotal.add(BigDecimal.valueOf(ws3diTable[i].ws3diL2[j].ws3diL3C[k]));
                    wsRegionCounter++;
                }
                BigDecimal averageDisplay;
                try {
                    averageDisplay = wsRegionTotal.divide(new BigDecimal(wsRegionCounter), 2, RoundingMode.HALF_UP);
                } catch (ArithmeticException e) {
                    System.out.println("There was a problem with divide.");
                    averageDisplay = BigDecimal.ZERO;
                }
                System.out.println("Average for Region: " + ws3diTable[i].ws3diL2[j].ws3diL2B + " is " + formatAverageDisplay(averageDisplay));
                wsDivisionTotal = wsDivisionTotal.add(wsRegionTotal);
                wsDivisionCounter += wsRegionCounter;
                wsRegionTotal = BigDecimal.ZERO;
                wsRegionCounter = 0;
            }
            BigDecimal averageDisplay = wsDivisionTotal.divide(new BigDecimal(wsDivisionCounter), 2, RoundingMode.HALF_UP);
            System.out.println("     Average for Division: " + ws3diTable[i].ws3diA + " is " + formatAverageDisplay(averageDisplay));
            System.out.println();
            wsCompanyTotal = wsCompanyTotal.add(wsDivisionTotal);
            wsCompanyCounter += wsDivisionCounter;
            wsDivisionTotal = BigDecimal.ZERO;
            wsDivisionCounter = 0;
        }

        System.out.println();
        BigDecimal averageDisplay;
        try {
            averageDisplay = wsCompanyTotal.divide(new BigDecimal(wsCompanyCounter), 2, RoundingMode.HALF_UP);
        } catch (ArithmeticException e) {
            System.out.println("There was a problem with divide.");
            averageDisplay = BigDecimal.ZERO;
        }
        System.out.println("          Average for Region/Division/Company is: " + formatAverageDisplay(averageDisplay));
    }

    /**
     * COBOL Paragraph: 2200-Do-Some-Searching
     */
    private void doSomeSearching() {
        System.out.println();
        System.out.println("Searching Tables!!!");
        System.out.println();

        // Search for PIAN003 with grade B
        wsStudentFound = false;
        searchLoop1:
        for (int i = 0; i < WS_SC_ELEMENT1_CNT && !wsStudentFound; i++) {
            for (int j = 0; j < WS_SC_ELEMENT2_CNT; j++) {
                if (wsScStudentTable[i].courses()[j].courseName().equals("PIAN003") &&
                    wsScStudentTable[i].courses()[j].courseGrade().equals("B")) {
                    System.out.println("*** Musician Found ***");
                    System.out.println(wsScStudentTable[i].studentName() + " got an B in PIAN003.");
                    wsStudentFound = true;
                    break searchLoop1;
                }
            }
        }

        System.out.println();
        System.out.println("Searching Again!");
        System.out.println();

        // Search for TUBA567 with grade A
        wsStudentFound = false;
        searchLoop2:
        for (int i = 0; i < WS_SC_ELEMENT1_CNT && !wsStudentFound; i++) {
            for (int j = 0; j < WS_SC_ELEMENT2_CNT; j++) {
                if (wsScStudentTable[i].courses()[j].courseName().equals("TUBA567") &&
                    wsScStudentTable[i].courses()[j].courseGrade().equals("A")) {
                    System.out.println("*** Musician Found ***");
                    System.out.println(wsScStudentTable[i].studentName() + " got an A in TUBA567.");
                    wsStudentFound = true;
                    break searchLoop2;
                }
            }
        }

        System.out.println();
        System.out.println("Searching Again!");
        System.out.println();

        // Is SALLY HARRIS taking EART164?
        wsStudentFound = false;
        searchLoop3:
        for (int i = 0; i < WS_SC_ELEMENT1_CNT && !wsStudentFound; i++) {
            for (int j = 0; j < WS_SC_ELEMENT2_CNT; j++) {
                if (wsScStudentTable[i].courses()[j].courseName().equals("EART164") &&
                    wsScStudentTable[i].studentName().trim().equals("SALLY HARRIS")) {
                    System.out.println("*** Student Found ***");
                    System.out.println(wsScStudentTable[i].studentName() + " has taken EART164.");
                    wsStudentFound = true;
                    break searchLoop3;
                }
            }
        }

        System.out.println();
        System.out.println("Searching Again!");
        System.out.println();

        // Find ANYONE who's studied TRIG551 or DRUM310
        wsStudentFound = false;
        searchLoop4:
        for (int i = 0; i < WS_SC_ELEMENT1_CNT && !wsStudentFound; i++) {
            for (int j = 0; j < WS_SC_ELEMENT2_CNT; j++) {
                String courseName = wsScStudentTable[i].courses()[j].courseName();
                if (courseName.equals("TRIG551") || courseName.equals("DRUM310")) {
                    System.out.println("*** Student Found ***");
                    System.out.println(wsScStudentTable[i].studentName() + " has taken " + courseName + ".");
                    wsStudentFound = true;
                    break searchLoop4;
                }
            }
        }

        System.out.println();
        System.out.println("Searching Again!");
        System.out.println();

        // Find EVERYBODY who's studied BIOL (first occurrence per student)
        for (int i = 0; i < WS_SC_ELEMENT1_CNT; i++) {
            for (int j = 0; j < WS_SC_ELEMENT2_CNT; j++) {
                if (wsScStudentTable[i].courses()[j].courseName().startsWith("BIOL")) {
                    System.out.println("*** Student Found ***");
                    System.out.println(wsScStudentTable[i].studentName() + " has taken " + wsScStudentTable[i].courses()[j].courseName() + ".");
                    break; // Found one BIOL class for this student, move to next student
                }
            }
        }

        System.out.println();
        System.out.println("Searching Again!");
        System.out.println();

        // Find EVERYBODY who's studied BIOL (all occurrences)
        for (int i = 0; i < WS_SC_ELEMENT1_CNT; i++) {
            for (int j = 0; j < WS_SC_ELEMENT2_CNT; j++) {
                if (wsScStudentTable[i].courses()[j].courseName().startsWith("BIOL")) {
                    System.out.println("*** Student Found ***");
                    System.out.println(wsScStudentTable[i].studentName() + " has taken " + wsScStudentTable[i].courses()[j].courseName() + ".");
                }
            }
        }

        System.out.println();
        System.out.println("Searching Again!");
        System.out.println();

        // What did LISA CRUDUP get in PSYCH23A?
        wsStudentFound = false;
        searchLoop5:
        for (int i = 0; i < WS_SC_ELEMENT1_CNT && !wsStudentFound; i++) {
            for (int j = 0; j < WS_SC_ELEMENT2_CNT; j++) {
                if (wsScStudentTable[i].courses()[j].courseName().equals("PSYC23A") &&
                    wsScStudentTable[i].studentName().trim().equals("LISA CRUDUP")) {
                    System.out.println("*** Student Found ***");
                    System.out.println(wsScStudentTable[i].studentName() + " has taken " +
                            wsScStudentTable[i].courses()[j].courseName() + " and recieved a " +
                            wsScStudentTable[i].courses()[j].courseGrade() + ".");
                    wsStudentFound = true;
                    break searchLoop5;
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
        wsStudentFound = false; // Re-using flag to mean "bad grade found"
        List<Character> validGrades = List.of('A', 'B', 'C', 'D', 'F');
        for (int i = 0; i < WS_SC_ELEMENT1_CNT; i++) {
            for (int j = 0; j < WS_SC_ELEMENT2_CNT; j++) {
                if (!validGrades.contains(wsScStudentTable[i].courses()[j].courseGrade().charAt(0))) {
                    System.out.println("*** Bad Grade Found ***");
                    System.out.println(wsScStudentTable[i].studentName() + " has taken " +
                            wsScStudentTable[i].courses()[j].courseName() + " and recieved a " +
                            wsScStudentTable[i].courses()[j].courseGrade() + ".");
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
     * COBOL Paragraph: 2300-Do-Some-Searching-All
     */
    private void doSomeSearchingAll() {
        System.out.println();
        System.out.println("Searching Tables using ALL");
        System.out.println();

        // SEARCH ALL WS-State-Table for 'TN'
        State key = new State(null, null, "TN");
        int index = Arrays.binarySearch(wsStateTable, key, Comparator.comparing(State::stateAbbrev));

        if (index >= 0) {
            State foundState = wsStateTable[index];
            System.out.println(foundState.stateAbbrev() + " is also known as " + foundState.stateAbbrevName()
                    + " and it's full name is " + foundState.stateFullName() + ".");
        } else {
            System.out.println("RECORD NOT FOUND");
        }

        System.out.println();
        System.out.println("Done Searching Tables with ALL!!!");
        System.out.println();
    }

    /**
     * COBOL Paragraph: 2900-Display-The-Tables
     * This corresponds to the COBOL debugging lines.
     */
    private void displayTheTables() {
        System.out.println("If DEBUG MODE is on, A bunch of tables will show.");
        if (!DEBUG_MODE) {
            return;
        }

        // Simple Table with Alphanumeric data
        System.out.println("This is the Simple 1D Table:");
        System.out.println("Using numbers as subscripts:");
        System.out.println("WS-1D-Table - 1: " + ws1dTable[0]);
        System.out.println("WS-1D-Table - 2: " + ws1dTable[1]);
        System.out.println("WS-1D-Table - 3: " + ws1dTable[2]);
        System.out.println("WS-1D-Table - 4: " + ws1dTable[3]);
        System.out.println("WS-1D-Table - 5: " + ws1dTable[4]);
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
        System.out.println("WS-1DN-Table - 1: " + ws1dnTable[0]);
        System.out.println("WS-1DN-Table - 2: " + ws1dnTable[1]);
        System.out.println("WS-1DN-Table - 3: " + ws1dnTable[2]);
        System.out.println("WS-1DN-Table - 4: " + ws1dnTable[3]);
        System.out.println("WS-1DN-Table - 5: " + ws1dnTable[4]);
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
                System.out.println("WS-2D-Table " + (i + 1) + "-Level " + (j + 1) + ": " + ws2dTable[i].ws2dA + "-" + ws2dTable[i].ws2dL2[j]);
            }
            System.out.println();
        }

        System.out.println("This is the Two Dim Table:");
        System.out.println("Using subscript varying:");
        for (int i = 0; i < 5; i++) {
            System.out.println("WS-2D-Table Entry: " + ws2dTable[i].ws2dA);
            for (int j = 0; j < 5; j++) {
                System.out.println("      WS-2D-SUB Entry: " + ws2dTable[i].ws2dL2[j]);
            }
        }
        System.out.println();

        // 3DS Table
        System.out.println("This is the 3DS Subscripted Table:");
        System.out.println("Using subscript varying:");
        for (int i = 0; i < 5; i++) {
            System.out.println("WS-3DS-Table Entry: " + ws3dsTable[i].ws3dsA);
            for (int j = 0; j < 5; j++) {
                System.out.println("      WS-3DS-SUB Entry: " + ws3dsTable[i].ws3dsL2[j].ws3dsL2B);
                for (int k = 0; k < 5; k++) {
                    System.out.println("           WS-3DS-SUB-SUB Entry: " + ws3dsTable[i].ws3dsL2[j].ws3dsL3C[k]);
                }
            }
        }
        System.out.println();

        // 3DI Table
        System.out.println("This is the Indexed Table:");
        System.out.println("Using index varying:");
        for (int i = 0; i < 5; i++) {
            System.out.println("WS-3DI-Table Entry: " + ws3diTable[i].ws3diA);
            for (int j = 0; j < 5; j++) {
                System.out.println("      WS-3DI-SUB Entry: " + ws3diTable[i].ws3diL2[j].ws3diL2B);
                for (int k = 0; k < 4; k++) {
                    System.out.println("           WS-3DI-SUB-SUB Entry: " + ws3diTable[i].ws3diL2[j].ws3diL3C[k]);
                }
            }
        }
        System.out.println();

        // State Table
        System.out.println("This is the State 1D Table:");
        System.out.println("Using index varying:");
        for (int i = 0; i < WS_STATE_ELEMENT_CNT; i++) {
            System.out.println("State: " + wsStateTable[i].stateAbbrev() + " " + wsStateTable[i].stateAbbrevName() + " " + wsStateTable[i].stateFullName());
        }
        System.out.println();
    }

    /**
     * COBOL Paragraph: 3000-End-Job
     */
    private void endJob() {
        System.out.println("3000-EOJ: ");
        System.out.println("Normally, I would have something to do here");
    }

    /**
     * Ponto de entrada
     */
    public static void main(String[] args) {
        new Tablena().run();
    }
}