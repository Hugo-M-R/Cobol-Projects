package com.converted.cobol.mainframe.zos.ecbap;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.OptionalInt;
import java.util.stream.IntStream;

/**
 * Convertido de: TABLENA
 * Description: Program to test loading and processing tables.
 */
public class Tablena {

    // COBOL: 01 WS-1D-HOLD.
    private static final String WS_1D_HOLD = "ST-A1ST-A2ST-A3ST-A4ST-A5";

    // COBOL: 01 WS-1DN-HOLD.
    private static final String WS_1DN_HOLD = "0001000040000500002000030";

    // COBOL: 01 WS-St-Crs-HOLD.
    private static final String WS_ST_CRS_HOLD =
        "ROBERT K KAHN       " + "ANTH101BCALC687ASOCS200CALGB12BAPHYS002AFLUT140C" +
        "LISA CRUDUP         " + "BIOL201ATRIG551DSHAK213APSYC23ABBIOL002CDRUM310C" +
        "RICHARD HILDEBRAND  " + "POLY555CGEOM231ARLIT560DBIOL13DBMECH002AACCO140B" +
        "LORETTA PANTOLINE   " + "TUBA567ASTAT043CSHOP980ACHEM534HASTR002BVIOL610B" +
        "SALLY HARRIS        " + "MEDC522CPIAN003BSPAN760AEART164BRUSS002BPIAN170A";

    // COBOL: 01 WS-2D-HOLD.
    private static final String WS_2D_HOLD =
        "DT-A1DTL11DTL12DTL13DTL14DTL15" +
        "DT-A2DTL21DTL22DTL23DTL24DTL25" +
        "DT-A3DTL31DTL32DTL33DTL34DTL35" +
        "DT-A4DTL41DTL42DTL43DTL44DTL45" +
        "DT-A5DTL51DTL52DTL53DTL54DTL55";

    // COBOL: 01 WS-2DN-HOLD. (Note: COBOL has S999V99, but data is integer. Assuming it's loaded as integer values)
    // This data seems incorrect for S999V99. Treating as PIC 9(5) for conversion.
    private static final String WS_2DN_HOLD =
        "DT-A10100004000000000000000000" +
        "DT-A20120004000000000000000000" +
        "DT-A30150003000000000000000000" +
        "DT-A40100002000000000000000000" +
        "DT-A50120002000000000000000000";

    // COBOL: 01 WS-3DS-HOLD.
    private static final String WS_3DS_HOLD =
        "TT-A1" + "A1LB1B1LC1B1LC2B1LC3B1LC4B1LC5" + "A1LB2B2LC1B2LC2B2LC3B2LC4B2LC5" + "A1LB3B3LC1B3LC2B3LC3B3LC4B3LC5" + "A1LB4B4LC1B4LC2B4LC3B4LC4B4LC5" + "A1LB5B5LC1B5LC2B5LC3B5LC4B5LC5" +
        "TT-A2" + "A2LB1B1LC1B1LC2B1LC3B1LC4B1LC5" + "A2LB2B2LC1B2LC2B2LC3B2LC4B2LC5" + "A2LB3B3LC1B3LC2B3LC3B3LC4B3LC5" + "A2LB4B4LC1B4LC2B4LC3B4LC4B4LC5" + "A2LB5B5LC1B5LC2B5LC3B5LC4B5LC5" +
        "TT-A3" + "A3LB1B1LC1B1LC2B1LC3B1LC4B1LC5" + "A3LB2B2LC1B2LC2B2LC3B2LC4B2LC5" + "A3LB3B3LC1B3LC2B3LC3B3LC4B3LC5" + "A3LB4B4LC1B4LC2B4LC3B4LC4B4LC5" + "A3LB5B5LC1B5LC2B5LC3B5LC4B5LC5" +
        "TT-A4" + "A4LB1B1LC1B1LC2B1LC3B1LC4B1LC5" + "A4LB2B2LC1B2LC2B2LC3B2LC4B2LC5" + "A4LB3B3LC1B3LC2B3LC3B3LC4B3LC5" + "A4LB4B4LC1B4LC2B4LC3B4LC4B4LC5" + "A4LB5B5LC1B5LC2B5LC3B5LC4B5LC5" +
        "TT-A5" + "A5LB1B1LC1B1LC2B1LC3B1LC4B1LC5" + "A5LB2B2LC1B2LC2B2LC3B2LC4B2LC5" +
        "A5LB3B3LC1B3LC2B3LC3B3LC4B3LC5" + "A5LB4B4LC1B4LC2B4LC3B4LC4B4LC5" + "A5LB5B5LC1B5LC2B5LC3B5LC4B5LC5";

    // COBOL: 01 WS-3DI-HOLD.
    private static final String WS_3DI_HOLD =
        "3D-A1" + "A1LB1" + "00100001000010000100" + "A1LB2" + "00200002000020000200" + "A1LB3" + "00300003000030000300" + "A1LB4" + "00400004000040000400" + "A1LB5" + "00500005000050000500" +
        "3D-A2" + "A2LB1" + "00100001000010000100" + "A2LB2" + "00200002000020000200" + "A2LB3" + "00300003000030000300" + "A2LB4" + "00400004000040000400" + "A2LB5" + "00500005000050000500" +
        "3D-A3" + "A3LB1" + "00100001000010000100" + "A3LB2" + "00200002000020000200" + "A3LB3" + "00300003000030000300" + "A3LB4" + "00400004000040000400" + "A3LB5" + "00500005000050000500" +
        "3D-A4" + "A4LB1" + "00100001000010000100" + "A4LB2" + "00200002000020000200" + "A4LB3" + "00300003000030000300" + "A4LB4" + "00400004000040000400" + "A4LB5" + "00500005000050000500" +
        "3D-A5" + "A5LB1" + "00100001000010000100" + "A5LB2" + "00200002000020000200" + "A5LB3" + "00300003000030000300" + "A5LB4" + "00400004000040000400" + "A5LB5" + "00500005000050000500";

    // COBOL: 01 WS-State-HOLD.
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

    // Debug flag to control output from 2900-Display-The-Tables
    private static final boolean DEBUG_MODE = false;

    // --- Data Structures for COBOL Tables ---

    // COBOL: 15 WS-1D-Table OCCURS 5 TIMES.
    static record Ws1dTable(String ws1dA) {}

    // COBOL: 15 WS-1DN-Table OCCURS 5 TIMES.
    static record Ws1dnTable(int ws1dnA) {}

    // COBOL: 15 WS-2D-Table OCCURS 5 TIMES.
    static record Ws2dL2(String ws2dL2B) {}
    static record Ws2dTable(String ws2dA, Ws2dL2[] ws2dL2) {}

    // COBOL: 15 WS-2DN-Table OCCURS 5 TIMES.
    static record Ws2dnL2(BigDecimal ws2dnL2B) {}
    static record Ws2dnTable(String ws2dnA, Ws2dnL2[] ws2dnL2) {}

    // COBOL: 15 WS-SC-Student-Table OCCURS 5 TIMES.
    static record WsScCourseTable(String wsScCourseName, String wsScCourseGrade) {}
    static record WsScStudentTable(String wsScStudentName, WsScCourseTable[] wsScCourseTable) {}

    // COBOL: 15 WS-3DS-Table OCCURS 5 TIMES.
    static record Ws3dsL3(String ws3dsL3C) {}
    static record Ws3dsL2(String ws3dsL2B, Ws3dsL3[] ws3dsL3) {}
    static record Ws3dsTable(String ws3dsA, Ws3dsL2[] ws3dsL2) {}

    // COBOL: 15 WS-3DI-Table OCCURS 5 TIMES.
    static record Ws3diL3(int ws3diL3C) {}
    static record Ws3diL2(String ws3diL2B, Ws3diL3[] ws3diL3) {}
    static record Ws3diTable(String ws3diA, Ws3diL2[] ws3diL2) {}

    // COBOL: 15 WS-State-Table OCCURS 51 TIMES.
    static record WsStateTable(String wsStateFullName, String wsStateAbbrevName, String wsStateAbbrev) {}

    // --- Table Storage and Constants ---

    // COBOL: WS-1D-Table-Storage
    private static final int WS_1D_ELEMENT_CNT = 5;
    private Ws1dTable[] ws1dTableSetup = new Ws1dTable[WS_1D_ELEMENT_CNT];

    // COBOL: WS-1DN-Table-Storage
    private static final int WS_1DN_ELEMENT_CNT = 5;
    private Ws1dnTable[] ws1dnTableSetup = new Ws1dnTable[WS_1DN_ELEMENT_CNT];

    // COBOL: WS-2D-Table-Storage
    private static final int WS_2D_ELEMENT1_CNT = 5;
    private static final int WS_2D_ELEMENT2_CNT = 5;
    private Ws2dTable[] ws2dTableSetup = new Ws2dTable[WS_2D_ELEMENT1_CNT];

    // COBOL: WS-2DN-Table-Storage
    private static final int WS_2DN_ELEMENT1_CNT = 5;
    private static final int WS_2DN_ELEMENT2_CNT = 5;
    private Ws2dnTable[] ws2dnTableSetup = new Ws2dnTable[WS_2DN_ELEMENT1_CNT];

    // COBOL: WS-Std-Crs-Table-Storage
    private static final int WS_SC_ELEMENT1_CNT = 5;
    private static final int WS_SC_ELEMENT2_CNT = 6;
    private WsScStudentTable[] wsScTableSetup = new WsScStudentTable[WS_SC_ELEMENT1_CNT];

    // COBOL: WS-3DS-Table-Storage
    private static final int WS_3DS_ELEMENT1_CNT = 5;
    private static final int WS_3DS_ELEMENT2_CNT = 5;
    private static final int WS_3DS_ELEMENT3_CNT = 5;
    private Ws3dsTable[] ws3dsTableSetup = new Ws3dsTable[WS_3DS_ELEMENT1_CNT];

    // COBOL: WS-3DI-Table-Storage
    private static final int WS_3DI_ELEMENT1_CNT = 5;
    private static final int WS_3DI_ELEMENT2_CNT = 5;
    private static final int WS_3DI_ELEMENT3_CNT = 4;
    private Ws3diTable[] ws3diTableSetup = new Ws3diTable[WS_3DI_ELEMENT1_CNT];

    // COBOL: WS-State-Table-Storage
    private static final int WS_STATE_ELEMENT_CNT = 51;
    private WsStateTable[] wsStateTableSetup = new WsStateTable[WS_STATE_ELEMENT_CNT];

    // COBOL: WS-Student-Course-Storage
    private boolean wsStudentFoundFlag;

    // COBOL: WS-Company-Storage
    private BigDecimal wsRegionTotal = BigDecimal.ZERO;
    private BigDecimal wsDivisionTotal = BigDecimal.ZERO;
    private BigDecimal wsCompanyTotal = BigDecimal.ZERO;
    private int wsRegionCounter = 0;
    private int wsDivisionCounter = 0;
    private int wsCompanyCounter = 0;

    // --- Formatting Constants ---
    private static final DecimalFormat SHOW_NUMBER_FORMAT = new DecimalFormat("######0.00");
    private static final DecimalFormat AVERAGE_DISPLAY_FORMAT = new DecimalFormat("#####0.00");

    /**
     * Ponto de entrada do programa.
     */
    public static void main(String[] args) {
        new Tablena().run();
    }

    /**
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
        // MOVE WS-1D-HOLD TO WS-1D-Table-Setup.
        for (int i = 0; i < WS_1D_ELEMENT_CNT; i++) {
            ws1dTableSetup[i] = new Ws1dTable(WS_1D_HOLD.substring(i * 5, i * 5 + 5));
        }

        // MOVE WS-1DN-HOLD TO WS-1DN-Table-Setup.
        for (int i = 0; i < WS_1DN_ELEMENT_CNT; i++) {
            ws1dnTableSetup[i] = new Ws1dnTable(Integer.parseInt(WS_1DN_HOLD.substring(i * 5, i * 5 + 5)));
        }

        // MOVE WS-2D-HOLD TO WS-2D-Table-Setup.
        int pos2d = 0;
        for (int i = 0; i < WS_2D_ELEMENT1_CNT; i++) {
            String ws2dA = WS_2D_HOLD.substring(pos2d, pos2d + 5);
            pos2d += 5;
            Ws2dL2[] l2Array = new Ws2dL2[WS_2D_ELEMENT2_CNT];
            for (int j = 0; j < WS_2D_ELEMENT2_CNT; j++) {
                l2Array[j] = new Ws2dL2(WS_2D_HOLD.substring(pos2d, pos2d + 5));
                pos2d += 5;
            }
            ws2dTableSetup[i] = new Ws2dTable(ws2dA, l2Array);
        }
        
        // MOVE WS-2DN-HOLD TO WS-2DN-Table-Setup.
        // The COBOL PIC is S999V99, but the data looks like PIC 9(5).
        // Assuming integer values for this conversion based on data.
        int pos2dn = 0;
        for (int i = 0; i < WS_2DN_ELEMENT1_CNT; i++) {
            String ws2dnA = WS_2DN_HOLD.substring(pos2dn, pos2dn + 5);
            pos2dn += 5;
            Ws2dnL2[] l2Array = new Ws2dnL2[WS_2DN_ELEMENT2_CNT];
            for (int j = 0; j < WS_2DN_ELEMENT2_CNT; j++) {
                BigDecimal val = new BigDecimal(WS_2DN_HOLD.substring(pos2dn, pos2dn + 5));
                l2Array[j] = new Ws2dnL2(val); // Not dividing by 100 as data is integer
                pos2dn += 5;
            }
            ws2dnTableSetup[i] = new Ws2dnTable(ws2dnA, l2Array);
        }

        // MOVE WS-St-Crs-HOLD TO WS-SC-Table-Setup.
        int posSc = 0;
        for (int i = 0; i < WS_SC_ELEMENT1_CNT; i++) {
            String studentName = WS_ST_CRS_HOLD.substring(posSc, posSc + 20);
            posSc += 20;
            WsScCourseTable[] courses = new WsScCourseTable[WS_SC_ELEMENT2_CNT];
            for (int j = 0; j < WS_SC_ELEMENT2_CNT; j++) {
                String courseName = WS_ST_CRS_HOLD.substring(posSc, posSc + 7);
                String courseGrade = WS_ST_CRS_HOLD.substring(posSc + 7, posSc + 8);
                courses[j] = new WsScCourseTable(courseName, courseGrade);
                posSc += 8;
            }
            wsScTableSetup[i] = new WsScStudentTable(studentName, courses);
        }

        // MOVE WS-3DS-HOLD TO WS-3DS-Table-Setup.
        int pos3ds = 0;
        for (int i = 0; i < WS_3DS_ELEMENT1_CNT; i++) {
            String ws3dsA = WS_3DS_HOLD.substring(pos3ds, pos3ds + 5);
            pos3ds += 5;
            Ws3dsL2[] l2Array = new Ws3dsL2[WS_3DS_ELEMENT2_CNT];
            for (int j = 0; j < WS_3DS_ELEMENT2_CNT; j++) {
                String ws3dsL2B = WS_3DS_HOLD.substring(pos3ds, pos3ds + 5);
                pos3ds += 5;
                Ws3dsL3[] l3Array = new Ws3dsL3[WS_3DS_ELEMENT3_CNT];
                for (int k = 0; k < WS_3DS_ELEMENT3_CNT; k++) {
                    l3Array[k] = new Ws3dsL3(WS_3DS_HOLD.substring(pos3ds, pos3ds + 5));
                    pos3ds += 5;
                }
                l2Array[j] = new Ws3dsL2(ws3dsL2B, l3Array);
            }
            ws3dsTableSetup[i] = new Ws3dsTable(ws3dsA, l2Array);
        }

        // MOVE WS-3DI-HOLD TO WS-3DI-Table-Setup.
        int pos3di = 0;
        for (int i = 0; i < WS_3DI_ELEMENT1_CNT; i++) {
            String ws3diA = WS_3DI_HOLD.substring(pos3di, pos3di + 5);
            pos3di += 5;
            Ws3diL2[] l2Array = new Ws3diL2[WS_3DI_ELEMENT2_CNT];
            for (int j = 0; j < WS_3DI_ELEMENT2_CNT; j++) {
                String ws3diL2B = WS_3DI_HOLD.substring(pos3di, pos3di + 5);
                pos3di += 5;
                Ws3diL3[] l3Array = new Ws3diL3[WS_3DI_ELEMENT3_CNT];
                for (int k = 0; k < WS_3DI_ELEMENT3_CNT; k++) {
                    l3Array[k] = new Ws3diL3(Integer.parseInt(WS_3DI_HOLD.substring(pos3di, pos3di + 5)));
                    pos3di += 5;
                }
                l2Array[j] = new Ws3diL2(ws3diL2B, l3Array);
            }
            ws3diTableSetup[i] = new Ws3diTable(ws3diA, l2Array);
        }

        // MOVE WS-State-HOLD TO WS-State-Table-Setup.
        int posState = 0;
        for (int i = 0; i < WS_STATE_ELEMENT_CNT; i++) {
            String fullName = WS_STATE_HOLD.substring(posState, posState + 21);
            String abbrevName = WS_STATE_HOLD.substring(posState + 21, posState + 28);
            String abbrev = WS_STATE_HOLD.substring(posState + 28, posState + 30);
            wsStateTableSetup[i] = new WsStateTable(fullName, abbrevName, abbrev);
            posState += 30;
        }
        // Sort the table for SEARCH ALL
        Arrays.sort(wsStateTableSetup, Comparator.comparing(WsStateTable::wsStateAbbrev));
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
        BigDecimal wsShowNumber;

        // Find the MAX value using FUNCTION MAX
        System.out.println("Find the Max Number: ");
        OptionalInt maxOpt = Arrays.stream(ws1dnTableSetup).mapToInt(Ws1dnTable::ws1dnA).max();
        wsShowNumber = new BigDecimal(maxOpt.orElse(0));
        System.out.println("Function - Max Number - 1D table is: " + SHOW_NUMBER_FORMAT.format(wsShowNumber));

        // Find the MAX value using PERFORM VARYING
        int wsHoldHighValue = 0;
        for (int ws1dnSub = 1; ws1dnSub <= WS_1DN_ELEMENT_CNT; ws1dnSub++) {
            if (ws1dnTableSetup[ws1dnSub - 1].ws1dnA() > wsHoldHighValue) {
                wsHoldHighValue = ws1dnTableSetup[ws1dnSub - 1].ws1dnA();
            }
        }
        wsShowNumber = new BigDecimal(wsHoldHighValue);
        System.out.println(" Perform - Max Number - 1D table is: " + SHOW_NUMBER_FORMAT.format(wsShowNumber));

        // SUM the values using FUNCTION SUM
        System.out.println("Total the values: ");
        int sum = Arrays.stream(ws1dnTableSetup).mapToInt(Ws1dnTable::ws1dnA).sum();
        wsShowNumber = new BigDecimal(sum);
        System.out.println("Function - Total - 1D table is: " + SHOW_NUMBER_FORMAT.format(wsShowNumber));

        // SUM the values using PERFORM VARYING
        wsHoldHighValue = 0;
        for (int ws1dnSub = 1; ws1dnSub <= WS_1DN_ELEMENT_CNT; ws1dnSub++) {
            wsHoldHighValue += ws1dnTableSetup[ws1dnSub - 1].ws1dnA();
        }
        wsShowNumber = new BigDecimal(wsHoldHighValue);
        System.out.println(" Perform - Total - 1D table is: " + SHOW_NUMBER_FORMAT.format(wsShowNumber));

        // Average the values using FUNCTION MEAN
        System.out.println("Average(MEAN) the values: ");
        double mean = Arrays.stream(ws1dnTableSetup).mapToInt(Ws1dnTable::ws1dnA).average().orElse(0.0);
        wsShowNumber = BigDecimal.valueOf(mean);
        System.out.println("Function - Average of Values - 1D table is: " + SHOW_NUMBER_FORMAT.format(wsShowNumber));

        // Average the values using PERFORM VARYING
        int wsHoldValue = 0;
        int wsHoldCounter = 0;
        for (int ws1dnSub = 1; ws1dnSub <= WS_1DN_ELEMENT_CNT; ws1dnSub++) {
            wsHoldCounter++;
            wsHoldValue += ws1dnTableSetup[ws1dnSub - 1].ws1dnA();
        }
        wsShowNumber = new BigDecimal(wsHoldValue).divide(new BigDecimal(wsHoldCounter), 2, RoundingMode.HALF_UP);
        System.out.println(" Perform - Average of Values - 1D table is: " + SHOW_NUMBER_FORMAT.format(wsShowNumber));

        System.out.println();
        System.out.println("On to 2D tables!!!");
        System.out.println();

        // 2D table report
        for (int wsScStIdx = 1; wsScStIdx <= WS_SC_ELEMENT1_CNT; wsScStIdx++) {
            System.out.println();
            System.out.println(wsScTableSetup[wsScStIdx - 1].wsScStudentName());
            for (int wsScCrsIdx = 1; wsScCrsIdx <= WS_SC_ELEMENT2_CNT; wsScCrsIdx++) {
                System.out.println("Course: " +
                    wsScTableSetup[wsScStIdx - 1].wsScCourseTable()[wsScCrsIdx - 1].wsScCourseName() +
                    "  Grade: " +
                    wsScTableSetup[wsScStIdx - 1].wsScCourseTable()[wsScCrsIdx - 1].wsScCourseGrade());
            }
        }

        System.out.println();
        System.out.println("On to 3D tables!!!");
        System.out.println();

        // 3D table - Company Total
        wsCompanyTotal = BigDecimal.ZERO;
        for (int i = 1; i <= WS_3DI_ELEMENT1_CNT; i++) {
            for (int j = 1; j <= WS_3DI_ELEMENT2_CNT; j++) {
                for (int k = 1; k <= WS_3DI_ELEMENT3_CNT; k++) {
                    int value = ws3diTableSetup[i - 1].ws3diL2()[j - 1].ws3diL3()[k - 1].ws3diL3C();
                    wsCompanyTotal = wsCompanyTotal.add(BigDecimal.valueOf(value));
                }
            }
        }
        System.out.println();
        System.out.println("Company Total: " + wsCompanyTotal);
        System.out.println();

        // 3D table - Company Totals Report - By Region
        System.out.println();
        System.out.println("Company Totals Report - By Region");
        System.out.println();
        wsRegionTotal = BigDecimal.ZERO;
        wsDivisionTotal = BigDecimal.ZERO;
        wsCompanyTotal = BigDecimal.ZERO;
        for (int i = 1; i <= WS_3DI_ELEMENT1_CNT; i++) {
            for (int j = 1; j <= WS_3DI_ELEMENT2_CNT; j++) {
                for (int k = 1; k <= WS_3DI_ELEMENT3_CNT; k++) {
                    int value = ws3diTableSetup[i - 1].ws3diL2()[j - 1].ws3diL3()[k - 1].ws3diL3C();
                    wsRegionTotal = wsRegionTotal.add(BigDecimal.valueOf(value));
                }
                System.out.println("Total for Region: " +
                    ws3diTableSetup[i - 1].ws3diL2()[j - 1].ws3diL2B() +
                    " is " + wsRegionTotal);
                wsDivisionTotal = wsDivisionTotal.add(wsRegionTotal);
                wsRegionTotal = BigDecimal.ZERO;
            }
            System.out.println("     Total for Division: " +
                ws3diTableSetup[i - 1].ws3diA() +
                " is " + wsDivisionTotal);
            System.out.println();
            wsCompanyTotal = wsCompanyTotal.add(wsDivisionTotal);
            wsDivisionTotal = BigDecimal.ZERO;
        }
        System.out.println();
        System.out.println("          Total for Company is: " + wsCompanyTotal);

        // 3D table - 4th Quarter Only
        System.out.println();
        System.out.println("Company Totals Report");
        System.out.println("By Region - 4th Quarter Only");
        System.out.println();
        wsRegionTotal = BigDecimal.ZERO;
        wsDivisionTotal = BigDecimal.ZERO;
        wsCompanyTotal = BigDecimal.ZERO;
        for (int i = 1; i <= WS_3DI_ELEMENT1_CNT; i++) {
            for (int j = 1; j <= WS_3DI_ELEMENT2_CNT; j++) {
                int value = ws3diTableSetup[i - 1].ws3diL2()[j - 1].ws3diL3()[4 - 1].ws3diL3C();
                wsRegionTotal = BigDecimal.valueOf(value);
                System.out.println("Total for Region: " +
                    ws3diTableSetup[i - 1].ws3diL2()[j - 1].ws3diL2B() +
                    " is " + wsRegionTotal);
                wsDivisionTotal = wsDivisionTotal.add(wsRegionTotal);
                wsRegionTotal = BigDecimal.ZERO;
            }
            System.out.println("     Total for Division: " +
                ws3diTableSetup[i - 1].ws3diA() +
                " is " + wsDivisionTotal);
            System.out.println();
            wsCompanyTotal = wsCompanyTotal.add(wsDivisionTotal);
            wsDivisionTotal = BigDecimal.ZERO;
        }
        System.out.println();
        System.out.println("          Total for Company is: " + wsCompanyTotal);

        // 3D table - Averages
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
        for (int i = 1; i <= WS_3DI_ELEMENT1_CNT; i++) {
            for (int j = 1; j <= WS_3DI_ELEMENT2_CNT; j++) {
                for (int k = 1; k <= WS_3DI_ELEMENT3_CNT; k++) {
                    int value = ws3diTableSetup[i - 1].ws3diL2()[j - 1].ws3diL3()[k - 1].ws3diL3C();
                    wsRegionTotal = wsRegionTotal.add(BigDecimal.valueOf(value));
                    wsRegionCounter++;
                }
                try {
                    BigDecimal average = wsRegionTotal.divide(BigDecimal.valueOf(wsRegionCounter), 2, RoundingMode.HALF_UP);
                    System.out.println("Average for Region: " +
                        ws3diTableSetup[i - 1].ws3diL2()[j - 1].ws3diL2B() +
                        " is " + AVERAGE_DISPLAY_FORMAT.format(average));
                } catch (ArithmeticException e) {
                    System.out.println("There was a problem with divide.");
                }
                wsDivisionTotal = wsDivisionTotal.add(wsRegionTotal);
                wsDivisionCounter += wsRegionCounter;
                wsRegionTotal = BigDecimal.ZERO;
                wsRegionCounter = 0;
            }
            BigDecimal divAverage = wsDivisionTotal.divide(BigDecimal.valueOf(wsDivisionCounter), 2, RoundingMode.HALF_UP);
            System.out.println("     Average for Division: " +
                ws3diTableSetup[i - 1].ws3diA() +
                " is " + AVERAGE_DISPLAY_FORMAT.format(divAverage));
            System.out.println();
            wsCompanyTotal = wsCompanyTotal.add(wsDivisionTotal);
            wsCompanyCounter += wsDivisionCounter;
            wsDivisionTotal = BigDecimal.ZERO;
            wsDivisionCounter = 0;
        }
        System.out.println();
        try {
            BigDecimal compAverage = wsCompanyTotal.divide(BigDecimal.valueOf(wsCompanyCounter), 2, RoundingMode.HALF_UP);
            System.out.println("          Average for Region/Division/Company is: " + AVERAGE_DISPLAY_FORMAT.format(compAverage));
        } catch (ArithmeticException e) {
            System.out.println("There was a problem with divide.");
        }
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
        studentLoop1:
        for (int wsScStIdx = 1; wsScStIdx <= WS_SC_ELEMENT1_CNT; wsScStIdx++) {
            for (int wsScCrsIdx = 1; wsScCrsIdx <= WS_SC_ELEMENT2_CNT; wsScCrsIdx++) {
                WsScStudentTable student = wsScTableSetup[wsScStIdx - 1];
                WsScCourseTable course = student.wsScCourseTable()[wsScCrsIdx - 1];
                if (course.wsScCourseName().equals("PIAN003") && course.wsScCourseGrade().equals("B")) {
                    System.out.println("*** Musician Found ***");
                    System.out.println(student.wsScStudentName() + " got an B in PIAN003.");
                    wsStudentFoundFlag = true;
                    break studentLoop1;
                }
            }
        }

        System.out.println();
        System.out.println("Searching Again!");
        System.out.println();

        // Search for TUBA567 with grade A
        wsStudentFoundFlag = false;
        studentLoop2:
        for (int wsScStIdx = 1; wsScStIdx <= WS_SC_ELEMENT1_CNT; wsScStIdx++) {
            for (int wsScCrsIdx = 1; wsScCrsIdx <= WS_SC_ELEMENT2_CNT; wsScCrsIdx++) {
                WsScStudentTable student = wsScTableSetup[wsScStIdx - 1];
                WsScCourseTable course = student.wsScCourseTable()[wsScCrsIdx - 1];
                if (course.wsScCourseName().equals("TUBA567") && course.wsScCourseGrade().equals("A")) {
                    System.out.println("*** Musician Found ***");
                    System.out.println(student.wsScStudentName() + " got an A in TUBA567.");
                    wsStudentFoundFlag = true;
                    break studentLoop2;
                }
            }
        }

        System.out.println();
        System.out.println("Searching Again!");
        System.out.println();

        // Is SALLY HARRIS taking EART164?
        wsStudentFoundFlag = false;
        studentLoop3:
        for (int wsScStIdx = 1; wsScStIdx <= WS_SC_ELEMENT1_CNT; wsScStIdx++) {
            for (int wsScCrsIdx = 1; wsScCrsIdx <= WS_SC_ELEMENT2_CNT; wsScCrsIdx++) {
                WsScStudentTable student = wsScTableSetup[wsScStIdx - 1];
                WsScCourseTable course = student.wsScCourseTable()[wsScCrsIdx - 1];
                if (course.wsScCourseName().equals("EART164") && student.wsScStudentName().trim().equals("SALLY HARRIS")) {
                    System.out.println("*** Student Found ***");
                    System.out.println(student.wsScStudentName() + " has taken EART164.");
                    wsStudentFoundFlag = true;
                    break studentLoop3;
                }
            }
        }

        System.out.println();
        System.out.println("Searching Again!");
        System.out.println();

        // Find ANYONE who's studied TRIG551 or DRUM310
        wsStudentFoundFlag = false;
        studentLoop4:
        for (int wsScStIdx = 1; wsScStIdx <= WS_SC_ELEMENT1_CNT; wsScStIdx++) {
            for (int wsScCrsIdx = 1; wsScCrsIdx <= WS_SC_ELEMENT2_CNT; wsScCrsIdx++) {
                WsScStudentTable student = wsScTableSetup[wsScStIdx - 1];
                WsScCourseTable course = student.wsScCourseTable()[wsScCrsIdx - 1];
                if (course.wsScCourseName().equals("TRIG551") || course.wsScCourseName().equals("DRUM310")) {
                    System.out.println("*** Student Found ***");
                    System.out.println(student.wsScStudentName() + " has taken " + course.wsScCourseName() + ".");
                    wsStudentFoundFlag = true;
                    break studentLoop4;
                }
            }
        }

        System.out.println();
        System.out.println("Searching Again!");
        System.out.println();

        // Find EVERYBODY who's studied BIOL (first instance per student)
        for (int wsScStIdx = 1; wsScStIdx <= WS_SC_ELEMENT1_CNT; wsScStIdx++) {
            for (int wsScCrsIdx = 1; wsScCrsIdx <= WS_SC_ELEMENT2_CNT; wsScCrsIdx++) {
                WsScStudentTable student = wsScTableSetup[wsScStIdx - 1];
                WsScCourseTable course = student.wsScCourseTable()[wsScCrsIdx - 1];
                if (course.wsScCourseName().substring(0, 4).equals("BIOL")) {
                    System.out.println("*** Student Found ***");
                    System.out.println(student.wsScStudentName() + " has taken " + course.wsScCourseName() + ".");
                    break; // Found one for this student, move to next
                }
            }
        }

        System.out.println();
        System.out.println("Searching Again!");
        System.out.println();

        // Find EVERYBODY who's studied BIOL (all instances)
        for (int wsScStIdx = 1; wsScStIdx <= WS_SC_ELEMENT1_CNT; wsScStIdx++) {
            for (int wsScCrsIdx = 1; wsScCrsIdx <= WS_SC_ELEMENT2_CNT; wsScCrsIdx++) {
                WsScStudentTable student = wsScTableSetup[wsScStIdx - 1];
                WsScCourseTable course = student.wsScCourseTable()[wsScCrsIdx - 1];
                if (course.wsScCourseName().substring(0, 4).equals("BIOL")) {
                    System.out.println("*** Student Found ***");
                    System.out.println(student.wsScStudentName() + " has taken " + course.wsScCourseName() + ".");
                }
            }
        }

        System.out.println();
        System.out.println("Searching Again!");
        System.out.println();

        // What did LISA CRUDUP get in PSYCH23A?
        wsStudentFoundFlag = false;
        studentLoop5:
        for (int wsScStIdx = 1; wsScStIdx <= WS_SC_ELEMENT1_CNT; wsScStIdx++) {
            for (int wsScCrsIdx = 1; wsScCrsIdx <= WS_SC_ELEMENT2_CNT; wsScCrsIdx++) {
                WsScStudentTable student = wsScTableSetup[wsScStIdx - 1];
                WsScCourseTable course = student.wsScCourseTable()[wsScCrsIdx - 1];
                if (course.wsScCourseName().equals("PSYC23A") && student.wsScStudentName().trim().equals("LISA CRUDUP")) {
                    System.out.println("*** Student Found ***");
                    System.out.println(student.wsScStudentName() + " has taken " + course.wsScCourseName() +
                        " and recieved a " + course.wsScCourseGrade() + ".");
                    wsStudentFoundFlag = true;
                    break studentLoop5;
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
        for (int wsScStIdx = 1; wsScStIdx <= WS_SC_ELEMENT1_CNT; wsScStIdx++) {
            for (int wsScCrsIdx = 1; wsScCrsIdx <= WS_SC_ELEMENT2_CNT; wsScCrsIdx++) {
                WsScStudentTable student = wsScTableSetup[wsScStIdx - 1];
                WsScCourseTable course = student.wsScCourseTable()[wsScCrsIdx - 1];
                if (!isWsScValidGrade(course.wsScCourseGrade())) {
                    System.out.println("*** Bad Grade Found ***");
                    System.out.println(student.wsScStudentName() + " has taken " + course.wsScCourseName() +
                        " and recieved a " + course.wsScCourseGrade() + ".");
                    wsStudentFoundFlag = true;
                }
            }
        }
        if (!wsStudentFoundFlag) {
            System.out.println("<<< No Bad Grades were found. >>>");
        }

        System.out.println();
        System.out.println("Done Searching Tables!!!");
        System.out.println();
    }

    /**
     * COBOL: 88 WS-SC-Valid-Grade VALUES "A", "B", "C", "D", "F".
     */
    private boolean isWsScValidGrade(String grade) {
        return List.of("A", "B", "C", "D", "F").contains(grade);
    }

    /**
     * COBOL: 2300-Do-Some-Searching-All
     */
    private void doSomeSearchingAll() {
        System.out.println();
        System.out.println("Searching Tables using ALL");
        System.out.println();

        // SEARCH ALL WS-State-Table for 'TN'
        WsStateTable key = new WsStateTable(null, null, "TN");
        int index = Arrays.binarySearch(wsStateTableSetup, key, Comparator.comparing(WsStateTable::wsStateAbbrev));

        if (index >= 0) {
            WsStateTable found = wsStateTableSetup[index];
            System.out.println(found.wsStateAbbrev() +
                " is also known as " + found.wsStateAbbrevName() +
                " and it's full name is " + found.wsStateFullName() + ".");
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

        // Simple Table with Alphanumeric data.
        System.out.println("This is the Simple 1D Table:");
        System.out.println("Using numbers as subscripts:");
        System.out.println("WS-1D-Table - 1: " + ws1dTableSetup[0].ws1dA());
        System.out.println("WS-1D-Table - 2: " + ws1dTableSetup[1].ws1dA());
        System.out.println("WS-1D-Table - 3: " + ws1dTableSetup[2].ws1dA());
        System.out.println("WS-1D-Table - 4: " + ws1dTableSetup[3].ws1dA());
        System.out.println("WS-1D-Table - 5: " + ws1dTableSetup[4].ws1dA());
        System.out.println();

        System.out.println("This is the Simple 1D Table:");
        System.out.println("Using subscript addition:");
        for (int i = 0; i < 5; i++) {
            System.out.println("WS-1D-Table Entry: " + ws1dTableSetup[i].ws1dA());
        }
        System.out.println();

        System.out.println("This is the Simple 1D Table:");
        System.out.println("Using subscript varying:");
        for (int ws1dSub = 1; ws1dSub <= 5; ws1dSub++) {
            System.out.println("WS-1D-Table Entry: " + ws1dTableSetup[ws1dSub - 1].ws1dA());
        }
        System.out.println();

        // Simple Table with Numbers.
        System.out.println("This is the Simple 1D Number Table:");
        System.out.println("Using numbers as subscripts:");
        System.out.println("WS-1DN-Table - 1: " + ws1dnTableSetup[0].ws1dnA());
        System.out.println("WS-1DN-Table - 2: " + ws1dnTableSetup[1].ws1dnA());
        System.out.println("WS-1DN-Table - 3: " + ws1dnTableSetup[2].ws1dnA());
        System.out.println("WS-1DN-Table - 4: " + ws1dnTableSetup[3].ws1dnA());
        System.out.println("WS-1DN-Table - 5: " + ws1dnTableSetup[4].ws1dnA());
        System.out.println();

        System.out.println("This is the Simple 1D Number Table:");
        System.out.println("Using subscript addition:");
        for (int i = 0; i < 5; i++) {
            System.out.println("WS-1DN-Table Entry: " + ws1dnTableSetup[i].ws1dnA());
        }
        System.out.println();

        System.out.println("This is the Simple 1D Number Table:");
        System.out.println("Using subscript varying:");
        for (int ws1dnSub = 1; ws1dnSub <= 5; ws1dnSub++) {
            System.out.println("WS-1DN-Table Entry: " + ws1dnTableSetup[ws1dnSub - 1].ws1dnA());
        }
        System.out.println();

        // 2D Table
        System.out.println("This is the 2D Table:");
        System.out.println("Using numbers as subscripts:");
        for (int i = 1; i <= 5; i++) {
            for (int j = 1; j <= 5; j++) {
                System.out.println("WS-2D-Table " + i + "-Level " + j + ": " +
                    ws2dTableSetup[i - 1].ws2dA() + "-" + ws2dTableSetup[i - 1].ws2dL2()[j - 1].ws2dL2B());
            }
            System.out.println();
        }

        System.out.println("This is the Two Dim Table:");
        System.out.println("Using subscript varying:");
        for (int ws2dSub1 = 1; ws2dSub1 <= 5; ws2dSub1++) {
            System.out.println("WS-2D-Table Entry: " + ws2dTableSetup[ws2dSub1 - 1].ws2dA());
            for (int ws2dSub2 = 1; ws2dSub2 <= 5; ws2dSub2++) {
                System.out.println("      WS-2D-SUB Entry: " + ws2dTableSetup[ws2dSub1 - 1].ws2dL2()[ws2dSub2 - 1].ws2dL2B());
            }
        }
        System.out.println();

        // 3DS Table
        System.out.println("This is the 3DS Subscripted Table:");
        System.out.println("Using subscript varying:");
        for (int ws3dsSub1 = 1; ws3dsSub1 <= 5; ws3dsSub1++) {
            System.out.println("WS-3DS-Table Entry: " + ws3dsTableSetup[ws3dsSub1 - 1].ws3dsA());
            for (int ws3dsSub2 = 1; ws3dsSub2 <= 5; ws3dsSub2++) {
                System.out.println("      WS-3DS-SUB Entry: " + ws3dsTableSetup[ws3dsSub1 - 1].ws3dsL2()[ws3dsSub2 - 1].ws3dsL2B());
                for (int ws3dsSub3 = 1; ws3dsSub3 <= 5; ws3dsSub3++) {
                    System.out.println("           WS-3DS-SUB-SUB Entry: " + ws3dsTableSetup[ws3dsSub1 - 1].ws3dsL2()[ws3dsSub2 - 1].ws3dsL3()[ws3dsSub3 - 1].ws3dsL3C());
                }
            }
        }
        System.out.println();

        // 3DI Table
        System.out.println("This is the Indexed Table:");
        System.out.println("Using index varying:");
        for (int ws3di1Idx = 1; ws3di1Idx <= 5; ws3di1Idx++) {
            System.out.println("WS-3DI-Table Entry: " + ws3diTableSetup[ws3di1Idx - 1].ws3diA());
            for (int ws3di2Idx = 1; ws3di2Idx <= 5; ws3di2Idx++) {
                System.out.println("      WS-3DI-SUB Entry: " + ws3diTableSetup[ws3di1Idx - 1].ws3diL2()[ws3di2Idx - 1].ws3diL2B());
                for (int ws3di3Idx = 1; ws3di3Idx <= 4; ws3di3Idx++) {
                    System.out.println("           WS-3DI-SUB-SUB Entry: " + ws3diTableSetup[ws3di1Idx - 1].ws3diL2()[ws3di2Idx - 1].ws3diL3()[ws3di3Idx - 1].ws3diL3C());
                }
            }
        }
        System.out.println();

        // State Table
        System.out.println("This is the State 1D Table:");
        System.out.println("Using index varying:");
        // Note: The original COBOL iterates through the unsorted table. We sorted it for SEARCH ALL.
        // To be faithful to the debug output, we would need to keep an unsorted copy.
        // For this conversion, we'll display the sorted version.
        for (int wsStateIdx = 1; wsStateIdx <= WS_STATE_ELEMENT_CNT; wsStateIdx++) {
            WsStateTable state = wsStateTableSetup[wsStateIdx - 1];
            System.out.println("State: " + state.wsStateAbbrev() + " " + state.wsStateAbbrevName() + " " + state.wsStateFullName());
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
}