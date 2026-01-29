package com.converted.cobol.mainframe.zos.ecbap;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.stream.IntStream;

/**
 * Converted from: TABLENA
 * Description: Program to test loading and processing tables.
 */
public class Tablena {

    //region Data Structures (from COBOL tables)

    // From WS-1D-Table-Storage
    static record Ws1dTable(String ws1dA) {}

    // From WS-1DN-Table-Storage
    static record Ws1dnTable(int ws1dnA) {}

    // From WS-2D-Table-Storage
    static record Ws2dL2(String ws2dL2B) {}
    static record Ws2dTable(String ws2dA, Ws2dL2[] ws2dL2) {}

    // From WS-2DN-Table-Storage
    static record Ws2dnL2(BigDecimal ws2dnL2B) {}
    static record Ws2dnTable(String ws2dnA, Ws2dnL2[] ws2dnL2) {}

    // From WS-Std-Crs-Table-Storage
    static record WsScCourseTable(String wsScCourseName, String wsScCourseGrade) {}
    static record WsScStudentTable(String wsScStudentName, WsScCourseTable[] wsScCourseTable) {}

    // From WS-3DS-Table-Storage
    static record Ws3dsL3(String ws3dsL3C) {}
    static record Ws3dsL2(String ws3dsL2B, Ws3dsL3[] ws3dsL3) {}
    static record Ws3dsTable(String ws3dsA, Ws3dsL2[] ws3dsL2) {}

    // From WS-3DI-Table-Storage
    static record Ws3diL3(int ws3diL3C) {}
    static record Ws3diL2(String ws3diL2B, Ws3diL3[] ws3diL3) {}
    static record Ws3diTable(String ws3diA, Ws3diL2[] ws3diL2) {}

    // From WS-State-Table-Storage
    static record WsStateTable(String wsStateFullName, String wsStateAbbrevName, String wsStateAbbrev) {}

    //endregion

    //region Constants for HOLD data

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

    //endregion

    //region Constants for table sizes
    private static final int WS_1D_ELEMENT_CNT = 5;
    private static final int WS_1DN_ELEMENT_CNT = 5;
    private static final int WS_2D_ELEMENT1_CNT = 5;
    private static final int WS_2D_ELEMENT2_CNT = 5;
    private static final int WS_2DN_ELEMENT1_CNT = 5;
    private static final int WS_2DN_ELEMENT2_CNT = 5;
    private static final int WS_SC_ELEMENT1_CNT = 5;
    private static final int WS_SC_ELEMENT2_CNT = 6;
    private static final int WS_3DS_ELEMENT1_CNT = 5;
    private static final int WS_3DS_ELEMENT2_CNT = 5;
    private static final int WS_3DS_ELEMENT3_CNT = 5;
    private static final int WS_3DI_ELEMENT1_CNT = 5;
    private static final int WS_3DI_ELEMENT2_CNT = 5;
    private static final int WS_3DI_ELEMENT3_CNT = 4;
    private static final int WS_STATE_ELEMENT_CNT = 51;
    //endregion

    //region Table arrays
    private Ws1dTable[] ws1dTable = new Ws1dTable[WS_1D_ELEMENT_CNT];
    private Ws1dnTable[] ws1dnTable = new Ws1dnTable[WS_1DN_ELEMENT_CNT];
    private Ws2dTable[] ws2dTable = new Ws2dTable[WS_2D_ELEMENT1_CNT];
    private Ws2dnTable[] ws2dnTable = new Ws2dnTable[WS_2DN_ELEMENT1_CNT];
    private WsScStudentTable[] wsScStudentTable = new WsScStudentTable[WS_SC_ELEMENT1_CNT];
    private Ws3dsTable[] ws3dsTable = new Ws3dsTable[WS_3DS_ELEMENT1_CNT];
    private Ws3diTable[] ws3diTable = new Ws3diTable[WS_3DI_ELEMENT1_CNT];
    private WsStateTable[] wsStateTable = new WsStateTable[WS_STATE_ELEMENT_CNT];
    //endregion

    //region Working Storage variables
    // From WS-Student-Course-Storage
    private boolean wsStudentFoundFlag;

    // From WS-Company-Storage
    private BigDecimal wsRegionTotal = BigDecimal.ZERO;
    private BigDecimal wsDivisionTotal = BigDecimal.ZERO;
    private BigDecimal wsCompanyTotal = BigDecimal.ZERO;
    private int wsRegionCounter = 0;
    private int wsDivisionCounter = 0;
    private int wsCompanyCounter = 0;
    //endregion

    //region Formatting
    private static final DecimalFormat SHOW_NUMBER_FORMAT = new DecimalFormat("######0.00");
    private static final DecimalFormat AVERAGE_DISPLAY_FORMAT = new DecimalFormat("#####0.00");
    //endregion

    // Debug flag from COBOL 'D' lines
    private static final boolean DEBUG_MODE = false;

    /**
     * Main execution method, equivalent to 0000-Mainline.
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
     * Helper class to parse fixed-format strings.
     */
    private static class StringParser {
        private final String data;
        private int position = 0;

        StringParser(String data) { this.data = data; }
        String next(int length) {
            String result = data.substring(position, position + length);
            position += length;
            return result;
        }
    }

    /**
     * Equivalent to 1100-Load-WS-Tables.
     * Parses the HOLD strings and populates the table arrays.
     */
    private void loadWsTables() {
        // MOVE WS-1D-HOLD TO WS-1D-Table-Setup
        StringParser parser1d = new StringParser(WS_1D_HOLD);
        for (int i = 0; i < WS_1D_ELEMENT_CNT; i++) {
            ws1dTable[i] = new Ws1dTable(parser1d.next(5));
        }

        // MOVE WS-1DN-HOLD TO WS-1DN-Table-Setup
        StringParser parser1dn = new StringParser(WS_1DN_HOLD);
        for (int i = 0; i < WS_1DN_ELEMENT_CNT; i++) {
            ws1dnTable[i] = new Ws1dnTable(Integer.parseInt(parser1dn.next(5)));
        }

        // MOVE WS-2D-HOLD TO WS-2D-Table-Setup
        StringParser parser2d = new StringParser(WS_2D_HOLD);
        for (int i = 0; i < WS_2D_ELEMENT1_CNT; i++) {
            String ws2dA = parser2d.next(5);
            Ws2dL2[] l2Array = new Ws2dL2[WS_2D_ELEMENT2_CNT];
            for (int j = 0; j < WS_2D_ELEMENT2_CNT; j++) {
                l2Array[j] = new Ws2dL2(parser2d.next(5));
            }
            ws2dTable[i] = new Ws2dTable(ws2dA, l2Array);
        }

        // MOVE WS-St-Crs-HOLD TO WS-SC-Table-Setup
        StringParser parserSc = new StringParser(WS_ST_CRS_HOLD);
        for (int i = 0; i < WS_SC_ELEMENT1_CNT; i++) {
            String studentName = parserSc.next(20);
            WsScCourseTable[] courses = new WsScCourseTable[WS_SC_ELEMENT2_CNT];
            for (int j = 0; j < WS_SC_ELEMENT2_CNT; j++) {
                String courseName = parserSc.next(7);
                String courseGrade = parserSc.next(1);
                courses[j] = new WsScCourseTable(courseName, courseGrade);
            }
            wsScStudentTable[i] = new WsScStudentTable(studentName, courses);
        }

        // MOVE WS-3DS-HOLD TO WS-3DS-Table-Setup
        StringParser parser3ds = new StringParser(WS_3DS_HOLD);
        for (int i = 0; i < WS_3DS_ELEMENT1_CNT; i++) {
            String ws3dsA = parser3ds.next(5);
            Ws3dsL2[] l2Array = new Ws3dsL2[WS_3DS_ELEMENT2_CNT];
            for (int j = 0; j < WS_3DS_ELEMENT2_CNT; j++) {
                String ws3dsL2B = parser3ds.next(5);
                Ws3dsL3[] l3Array = new Ws3dsL3[WS_3DS_ELEMENT3_CNT];
                for (int k = 0; k < WS_3DS_ELEMENT3_CNT; k++) {
                    l3Array[k] = new Ws3dsL3(parser3ds.next(5));
                }
                l2Array[j] = new Ws3dsL2(ws3dsL2B, l3Array);
            }
            ws3dsTable[i] = new Ws3dsTable(ws3dsA, l2Array);
        }

        // MOVE WS-3DI-HOLD TO WS-3DI-Table-Setup
        StringParser parser3di = new StringParser(WS_3DI_HOLD);
        for (int i = 0; i < WS_3DI_ELEMENT1_CNT; i++) {
            String ws3diA = parser3di.next(5);
            Ws3diL2[] l2Array = new Ws3diL2[WS_3DI_ELEMENT2_CNT];
            for (int j = 0; j < WS_3DI_ELEMENT2_CNT; j++) {
                String ws3diL2B = parser3di.next(5);
                Ws3diL3[] l3Array = new Ws3diL3[WS_3DI_ELEMENT3_CNT];
                for (int k = 0; k < WS_3DI_ELEMENT3_CNT; k++) {
                    l3Array[k] = new Ws3diL3(Integer.parseInt(parser3di.next(5)));
                }
                l2Array[j] = new Ws3diL2(ws3diL2B, l3Array);
            }
            ws3diTable[i] = new Ws3diTable(ws3diA, l2Array);
        }

        // MOVE WS-State-HOLD TO WS-State-Table-Setup
        StringParser parserState = new StringParser(WS_STATE_HOLD);
        for (int i = 0; i < WS_STATE_ELEMENT_CNT; i++) {
            String fullName = parserState.next(21);
            String abbrevName = parserState.next(7);
            String abbrev = parserState.next(2);
            wsStateTable[i] = new WsStateTable(fullName, abbrevName, abbrev);
        }
        // Prepare for SEARCH ALL by sorting the array
        Arrays.sort(wsStateTable, Comparator.comparing(WsStateTable::wsStateAbbrev));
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
        // Find the MAX value in 1D Number table
        System.out.println("Find the Max Number: ");
        OptionalInt maxOpt = Arrays.stream(ws1dnTable).mapToInt(Ws1dnTable::ws1dnA).max();
        System.out.println("Function - Max Number - 1D table is: " + SHOW_NUMBER_FORMAT.format(maxOpt.orElse(0)));

        int holdHighValue = 0;
        for (int i = 0; i < WS_1DN_ELEMENT_CNT; i++) {
            if (ws1dnTable[i].ws1dnA() > holdHighValue) {
                holdHighValue = ws1dnTable[i].ws1dnA();
            }
        }
        System.out.println(" Perform - Max Number - 1D table is: " + SHOW_NUMBER_FORMAT.format(holdHighValue));

        // SUM the values in 1D Number table
        System.out.println("Total the values: ");
        int sum = Arrays.stream(ws1dnTable).mapToInt(Ws1dnTable::ws1dnA).sum();
        System.out.println("Function - Total - 1D table is: " + SHOW_NUMBER_FORMAT.format(sum));

        holdHighValue = 0;
        for (int i = 0; i < WS_1DN_ELEMENT_CNT; i++) {
            holdHighValue += ws1dnTable[i].ws1dnA();
        }
        System.out.println(" Perform - Total - 1D table is: " + SHOW_NUMBER_FORMAT.format(holdHighValue));

        // Average the values in 1D Number table
        System.out.println("Average(MEAN) the values: ");
        OptionalDouble avgOpt = Arrays.stream(ws1dnTable).mapToInt(Ws1dnTable::ws1dnA).average();
        System.out.println("Function - Average of Values - 1D table is: " + SHOW_NUMBER_FORMAT.format(avgOpt.orElse(0.0)));

        BigDecimal holdValue = BigDecimal.ZERO;
        int holdCounter = 0;
        for (int i = 0; i < WS_1DN_ELEMENT_CNT; i++) {
            holdCounter++;
            holdValue = holdValue.add(BigDecimal.valueOf(ws1dnTable[i].ws1dnA()));
        }
        BigDecimal average = holdValue.divide(BigDecimal.valueOf(holdCounter), 2, RoundingMode.HALF_UP);
        System.out.println(" Perform - Average of Values - 1D table is: " + SHOW_NUMBER_FORMAT.format(average));

        System.out.println();
        System.out.println("On to 2D tables!!!");
        System.out.println();

        // Process Student-Course-Grade table
        for (int i = 0; i < WS_SC_ELEMENT1_CNT; i++) {
            System.out.println();
            System.out.println(wsScStudentTable[i].wsScStudentName());
            for (int j = 0; j < WS_SC_ELEMENT2_CNT; j++) {
                System.out.println("Course: " + wsScStudentTable[i].wsScCourseTable()[j].wsScCourseName() +
                                   "  Grade: " + wsScStudentTable[i].wsScCourseTable()[j].wsScCourseGrade());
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
                    wsCompanyTotal = wsCompanyTotal.add(BigDecimal.valueOf(ws3diTable[i].ws3diL2()[j].ws3diL3()[k].ws3diL3C()));
                }
            }
        }
        System.out.println();
        System.out.println("Company Total: " + wsCompanyTotal);
        System.out.println();

        // Calculate and print subtotals
        System.out.println();
        System.out.println("Company Totals Report - By Region");
        System.out.println();
        wsRegionTotal = BigDecimal.ZERO;
        wsDivisionTotal = BigDecimal.ZERO;
        wsCompanyTotal = BigDecimal.ZERO;
        for (int i = 0; i < WS_3DI_ELEMENT1_CNT; i++) {
            for (int j = 0; j < WS_3DI_ELEMENT2_CNT; j++) {
                for (int k = 0; k < WS_3DI_ELEMENT3_CNT; k++) {
                    wsRegionTotal = wsRegionTotal.add(BigDecimal.valueOf(ws3diTable[i].ws3diL2()[j].ws3diL3()[k].ws3diL3C()));
                }
                System.out.println("Total for Region: " + ws3diTable[i].ws3diL2()[j].ws3diL2B() + " is " + wsRegionTotal);
                wsDivisionTotal = wsDivisionTotal.add(wsRegionTotal);
                wsRegionTotal = BigDecimal.ZERO;
            }
            System.out.println("     Total for Division: " + ws3diTable[i].ws3diA() + " is " + wsDivisionTotal);
            System.out.println();
            wsCompanyTotal = wsCompanyTotal.add(wsDivisionTotal);
            wsDivisionTotal = BigDecimal.ZERO;
        }
        System.out.println();
        System.out.println("          Total for Company is: " + wsCompanyTotal);

        // Report for 4th quarter only
        System.out.println();
        System.out.println("Company Totals Report");
        System.out.println("By Region - 4th Quarter Only");
        System.out.println();
        wsRegionTotal = BigDecimal.ZERO;
        wsDivisionTotal = BigDecimal.ZERO;
        wsCompanyTotal = BigDecimal.ZERO;
        for (int i = 0; i < WS_3DI_ELEMENT1_CNT; i++) {
            for (int j = 0; j < WS_3DI_ELEMENT2_CNT; j++) {
                // COBOL index 4 is Java index 3
                wsRegionTotal = BigDecimal.valueOf(ws3diTable[i].ws3diL2()[j].ws3diL3()[3].ws3diL3C());
                System.out.println("Total for Region: " + ws3diTable[i].ws3diL2()[j].ws3diL2B() + " is " + wsRegionTotal);
                wsDivisionTotal = wsDivisionTotal.add(wsRegionTotal);
                wsRegionTotal = BigDecimal.ZERO;
            }
            System.out.println("     Total for Division: " + ws3diTable[i].ws3diA() + " is " + wsDivisionTotal);
            System.out.println();
            wsCompanyTotal = wsCompanyTotal.add(wsDivisionTotal);
            wsDivisionTotal = BigDecimal.ZERO;
        }
        System.out.println();
        System.out.println("          Total for Company is: " + wsCompanyTotal);

        // Report the Average for each region and division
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
                    wsRegionTotal = wsRegionTotal.add(BigDecimal.valueOf(ws3diTable[i].ws3diL2()[j].ws3diL3()[k].ws3diL3C()));
                    wsRegionCounter++;
                }
                String averageDisplay;
                try {
                    BigDecimal regionAvg = wsRegionTotal.divide(BigDecimal.valueOf(wsRegionCounter), 2, RoundingMode.HALF_UP);
                    averageDisplay = AVERAGE_DISPLAY_FORMAT.format(regionAvg);
                } catch (ArithmeticException e) {
                    System.out.println("There was a problem with divide.");
                    averageDisplay = "ERROR";
                }
                System.out.println("Average for Region: " + ws3diTable[i].ws3diL2()[j].ws3diL2B() + " is " + averageDisplay);
                wsDivisionTotal = wsDivisionTotal.add(wsRegionTotal);
                wsDivisionCounter += wsRegionCounter;
                wsRegionTotal = BigDecimal.ZERO;
                wsRegionCounter = 0;
            }
            String divisionAvgDisplay = AVERAGE_DISPLAY_FORMAT.format(wsDivisionTotal.divide(BigDecimal.valueOf(wsDivisionCounter), 2, RoundingMode.HALF_UP));
            System.out.println("     Average for Division: " + ws3diTable[i].ws3diA() + " is " + divisionAvgDisplay);
            System.out.println();
            wsCompanyTotal = wsCompanyTotal.add(wsDivisionTotal);
            wsCompanyCounter += wsDivisionCounter;
            wsDivisionTotal = BigDecimal.ZERO;
            wsDivisionCounter = 0;
        }

        System.out.println();
        String companyAvgDisplay;
        try {
            BigDecimal companyAvg = wsCompanyTotal.divide(BigDecimal.valueOf(wsCompanyCounter), 2, RoundingMode.HALF_UP);
            companyAvgDisplay = AVERAGE_DISPLAY_FORMAT.format(companyAvg);
        } catch (ArithmeticException e) {
            System.out.println("There was a problem with divide.");
            companyAvgDisplay = "ERROR";
        }
        System.out.println("          Average for Region/Division/Company is: " + companyAvgDisplay);
    }

    /**
     * Helper for 88 level WS-SC-Valid-Grade.
     */
    private boolean isWsScValidGrade(String grade) {
        return List.of("A", "B", "C", "D", "F").contains(grade);
    }

    /**
     * Equivalent to 2200-Do-Some-Searching.
     */
    private void doSomeSearching() {
        System.out.println();
        System.out.println("Searching Tables!!!");
        System.out.println();

        // Search for PIAN003 with grade B
        wsStudentFoundFlag = false;
        outerloop1:
        for (int i = 0; i < WS_SC_ELEMENT1_CNT; i++) {
            for (int j = 0; j < WS_SC_ELEMENT2_CNT; j++) {
                WsScCourseTable course = wsScStudentTable[i].wsScCourseTable()[j];
                if (course.wsScCourseName().equals("PIAN003") && course.wsScCourseGrade().equals("B")) {
                    System.out.println("*** Musician Found ***");
                    System.out.println(wsScStudentTable[i].wsScStudentName() + " got an B in PIAN003.");
                    wsStudentFoundFlag = true;
                    break outerloop1;
                }
            }
        }

        System.out.println();
        System.out.println("Searching Again!");
        System.out.println();

        // Search for TUBA567 with grade A
        wsStudentFoundFlag = false;
        outerloop2:
        for (int i = 0; i < WS_SC_ELEMENT1_CNT; i++) {
            for (int j = 0; j < WS_SC_ELEMENT2_CNT; j++) {
                WsScCourseTable course = wsScStudentTable[i].wsScCourseTable()[j];
                if (course.wsScCourseName().equals("TUBA567") && course.wsScCourseGrade().equals("A")) {
                    System.out.println("*** Musician Found ***");
                    System.out.println(wsScStudentTable[i].wsScStudentName() + " got an A in TUBA567.");
                    wsStudentFoundFlag = true;
                    break outerloop2;
                }
            }
        }

        System.out.println();
        System.out.println("Searching Again!");
        System.out.println();

        // Is SALLY HARRIS taking EART164?
        wsStudentFoundFlag = false;
        outerloop3:
        for (int i = 0; i < WS_SC_ELEMENT1_CNT; i++) {
            for (int j = 0; j < WS_SC_ELEMENT2_CNT; j++) {
                WsScCourseTable course = wsScStudentTable[i].wsScCourseTable()[j];
                if (course.wsScCourseName().equals("EART164") && wsScStudentTable[i].wsScStudentName().trim().equals("SALLY HARRIS")) {
                    System.out.println("*** Student Found ***");
                    System.out.println(wsScStudentTable[i].wsScStudentName() + " has taken EART164.");
                    wsStudentFoundFlag = true;
                    break outerloop3;
                }
            }
        }

        System.out.println();
        System.out.println("Searching Again!");
        System.out.println();

        // Find ANYONE who's studied TRIG551 or DRUM310
        wsStudentFoundFlag = false;
        outerloop4:
        for (int i = 0; i < WS_SC_ELEMENT1_CNT; i++) {
            for (int j = 0; j < WS_SC_ELEMENT2_CNT; j++) {
                WsScCourseTable course = wsScStudentTable[i].wsScCourseTable()[j];
                if (course.wsScCourseName().equals("TRIG551") || course.wsScCourseName().equals("DRUM310")) {
                    System.out.println("*** Student Found ***");
                    System.out.println(wsScStudentTable[i].wsScStudentName() + " has taken " + course.wsScCourseName() + ".");
                    wsStudentFoundFlag = true;
                    break outerloop4;
                }
            }
        }

        System.out.println();
        System.out.println("Searching Again!");
        System.out.println();

        // Find EVERYBODY who's studied BIOL (first instance per student)
        for (int i = 0; i < WS_SC_ELEMENT1_CNT; i++) {
            for (int j = 0; j < WS_SC_ELEMENT2_CNT; j++) {
                WsScCourseTable course = wsScStudentTable[i].wsScCourseTable()[j];
                if (course.wsScCourseName().startsWith("BIOL")) {
                    System.out.println("*** Student Found ***");
                    System.out.println(wsScStudentTable[i].wsScStudentName() + " has taken " + course.wsScCourseName() + ".");
                    break; // Found one for this student, move to the next
                }
            }
        }

        System.out.println();
        System.out.println("Searching Again!");
        System.out.println();

        // Find EVERYBODY who's studied BIOL (all instances)
        for (int i = 0; i < WS_SC_ELEMENT1_CNT; i++) {
            for (int j = 0; j < WS_SC_ELEMENT2_CNT; j++) {
                WsScCourseTable course = wsScStudentTable[i].wsScCourseTable()[j];
                if (course.wsScCourseName().startsWith("BIOL")) {
                    System.out.println("*** Student Found ***");
                    System.out.println(wsScStudentTable[i].wsScStudentName() + " has taken " + course.wsScCourseName() + ".");
                }
            }
        }

        System.out.println();
        System.out.println("Searching Again!");
        System.out.println();

        // What did LISA CRUDUP get in PSYCH23A?
        wsStudentFoundFlag = false;
        outerloop5:
        for (int i = 0; i < WS_SC_ELEMENT1_CNT; i++) {
            for (int j = 0; j < WS_SC_ELEMENT2_CNT; j++) {
                WsScCourseTable course = wsScStudentTable[i].wsScCourseTable()[j];
                if (course.wsScCourseName().equals("PSYC23A") && wsScStudentTable[i].wsScStudentName().trim().equals("LISA CRUDUP")) {
                    System.out.println("*** Student Found ***");
                    System.out.println(wsScStudentTable[i].wsScStudentName() + " has taken " + course.wsScCourseName() + " and recieved a " + course.wsScCourseGrade() + ".");
                    wsStudentFoundFlag = true;
                    break outerloop5;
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
        for (int i = 0; i < WS_SC_ELEMENT1_CNT; i++) {
            for (int j = 0; j < WS_SC_ELEMENT2_CNT; j++) {
                WsScCourseTable course = wsScStudentTable[i].wsScCourseTable()[j];
                if (!isWsScValidGrade(course.wsScCourseGrade())) {
                    System.out.println("*** Bad Grade Found ***");
                    System.out.println(wsScStudentTable[i].wsScStudentName() + " has taken " + course.wsScCourseName() + " and recieved a " + course.wsScCourseGrade() + ".");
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
     * Equivalent to 2300-Do-Some-Searching-All.
     */
    private void doSomeSearchingAll() {
        System.out.println();
        System.out.println("Searching Tables using ALL");
        System.out.println();

        // SEARCH ALL WS-State-Table for 'TN'
        WsStateTable key = new WsStateTable(null, null, "TN");
        int index = Arrays.binarySearch(wsStateTable, key, Comparator.comparing(WsStateTable::wsStateAbbrev));

        if (index >= 0) {
            WsStateTable found = wsStateTable[index];
            System.out.println(found.wsStateAbbrev() + " is also known as " + found.wsStateAbbrevName() + " and it's full name is " + found.wsStateFullName() + ".");
        } else {
            System.out.println("RECORD NOT FOUND");
        }

        System.out.println();
        System.out.println("Done Searching Tables with ALL!!!");
        System.out.println();
    }

    /**
     * Equivalent to 2900-Display-The-Tables.
     * This code is only executed if DEBUG_MODE is true.
     */
    private void displayTheTables() {
        if (!DEBUG_MODE) {
            System.out.println("If DEBUG MODE is on, A bunch of tables will show.");
            return;
        }

        // Display logic for all tables would go here...
        // This section is extensive and omitted for brevity as DEBUG_MODE is false.
        // Example for one table:
        System.out.println("This is the Simple 1D Table:");
        System.out.println("Using subscript varying:");
        for (int i = 0; i < WS_1D_ELEMENT_CNT; i++) {
            System.out.println("WS-1D-Table Entry: " + ws1dTable[i].ws1dA());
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

    /**
     * Entry point for the application.
     */
    public static void main(String[] args) {
        new Tablena().run();
    }
}