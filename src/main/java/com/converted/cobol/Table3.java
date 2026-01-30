package com.converted.cobol;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Convertido de: TABLE3
 * Description: Program to test loading and processing tables.
 * This version will focus on SEARCH.
 */
public class Table3 {

    // Helper class for parsing COBOL data
    private static class CobolParser {
        public static String parseString(String source, int length) {
            return String.format("%-" + length + "s", source).substring(0, length);
        }

        public static int parseInt(String source) {
            return Integer.parseInt(source.trim());
        }

        public static BigDecimal parseS999v99(String source) {
            // PIC S999v99 is a 5-digit number with 2 decimal places
            return new BigDecimal(source).movePointLeft(2);
        }
    }

    //<editor-fold desc="Data Structures from WORKING-STORAGE SECTION">

    // COBOL: 01 WS-Function-Storage.
    private BigDecimal maxSalary;
    private BigDecimal iOrdMax;
    private BigDecimal avgSalary;
    private BigDecimal salaryRange;
    private BigDecimal totalPayroll;

    // COBOL: 01 WS-Simple-Table-Storage.
    private int wsStSub;
    private final WsStTableSetup wsStTableSetup = new WsStTableSetup();

    static class WsStTableSetup {
        // OCCURS 5 TIMES
        String[] wsStA = new String[5];
    }

    // COBOL: 01 WS-Simple-Num-Table-Storage.
    private int wsStnSub;
    private final WsStnTableSetup wsStnTableSetup = new WsStnTableSetup();

    static class WsStnTableSetup {
        // OCCURS 5 TIMES
        int[] wsStnA = new int[5];
    }

    // COBOL: 01 WS-SNF-Table-Storage.
    private int wsStfSub;
    // COBOL: 01 WS-STF-A-TAB.
    private final WsStfATab wsStfATab = new WsStfATab();

    static class WsStfATab {
        // OCCURS 5 TIMES
        int[] wsStfA = new int[5];
    }

    // COBOL: 01 WS-Two-Dim-Table-Storage.
    private int wsDtSub1;
    private int wsDtSub2;
    private final WsDtTableSetup wsDtTableSetup = new WsDtTableSetup();

    static class WsDtTableEntry {
        String wsDtA;
        // OCCURS 5 TIMES
        String[] wsDtL2B = new String[5];
    }

    static class WsDtTableSetup {
        // OCCURS 5 TIMES
        WsDtTableEntry[] wsDtTable = new WsDtTableEntry[5];
        public WsDtTableSetup() {
            for (int i = 0; i < 5; i++) {
                wsDtTable[i] = new WsDtTableEntry();
            }
        }
    }

    // COBOL: 01 WS-Two-Dim-Num-Table-Storage.
    private int wsDtnSub1;
    private int wsDtnSub2;
    private final WsDtnTableSetup wsDtnTableSetup = new WsDtnTableSetup();

    static class WsDtnTableEntry {
        String wsDtnA;
        // OCCURS 5 TIMES
        BigDecimal[] wsDtnL2B = new BigDecimal[5];
    }

    static class WsDtnTableSetup {
        // OCCURS 5 TIMES
        WsDtnTableEntry[] wsDtnTable = new WsDtnTableEntry[5];
        public WsDtnTableSetup() {
            for (int i = 0; i < 5; i++) {
                wsDtnTable[i] = new WsDtnTableEntry();
            }
        }
    }

    // COBOL: 01 WS-Two-Dim-HNum-Table-Storage.
    private int wsDthnSub1;
    private int wsDthnSub2;
    private final WsDthnTableSetup wsDthnTableSetup = new WsDthnTableSetup();

    static class WsDthnTableEntry {
        String wsDthnA;
        // OCCURS 5 TIMES
        int[] wsDthnL2B = new int[5];
    }

    static class WsDthnTableSetup {
        // OCCURS 5 TIMES
        WsDthnTableEntry[] wsDthnTable = new WsDthnTableEntry[5];
        public WsDthnTableSetup() {
            for (int i = 0; i < 5; i++) {
                wsDthnTable[i] = new WsDthnTableEntry();
            }
        }
    }

    // COBOL: 01 WS-Three-Dim-Table-Storage.
    private int wsTtSub1;
    private int wsTtSub2;
    private int wsTtSub3;
    private final WsTtTableSetup wsTtTableSetup = new WsTtTableSetup();

    static class WsTtL3Entry {
        String wsTtL3C;
    }

    static class WsTtL2Entry {
        String wsTtL2B;
        // OCCURS 5 TIMES
        WsTtL3Entry[] wsTtL3 = new WsTtL3Entry[5];
        public WsTtL2Entry() {
            for (int i = 0; i < 5; i++) {
                wsTtL3[i] = new WsTtL3Entry();
            }
        }
    }

    static class WsTtTableEntry {
        String wsTtA;
        // OCCURS 5 TIMES
        WsTtL2Entry[] wsTtL2 = new WsTtL2Entry[5];
        public WsTtTableEntry() {
            for (int i = 0; i < 5; i++) {
                wsTtL2[i] = new WsTtL2Entry();
            }
        }
    }

    static class WsTtTableSetup {
        // OCCURS 5 TIMES
        WsTtTableEntry[] wsTtTable = new WsTtTableEntry[5];
        public WsTtTableSetup() {
            for (int i = 0; i < 5; i++) {
                wsTtTable[i] = new WsTtTableEntry();
            }
        }
    }

    // COBOL: 01 WS-3D-Index-Table-Storage.
    private final Ws3dTableSetup ws3dTableSetup = new Ws3dTableSetup();

    static class Ws3dL3Entry {
        int ws3dL3C;
    }

    static class Ws3dL2Entry {
        String ws3dL2B;
        // OCCURS 5 TIMES
        Ws3dL3Entry[] ws3dL3 = new Ws3dL3Entry[5];
        public Ws3dL2Entry() {
            for (int i = 0; i < 5; i++) {
                ws3dL3[i] = new Ws3dL3Entry();
            }
        }
    }

    static class Ws3dTableEntry {
        String ws3dA;
        // OCCURS 5 TIMES
        Ws3dL2Entry[] ws3dL2 = new Ws3dL2Entry[5];
        public Ws3dTableEntry() {
            for (int i = 0; i < 5; i++) {
                ws3dL2[i] = new Ws3dL2Entry();
            }
        }
    }

    static class Ws3dTableSetup {
        // OCCURS 5 TIMES
        Ws3dTableEntry[] ws3dTable = new Ws3dTableEntry[5];
        public Ws3dTableSetup() {
            for (int i = 0; i < 5; i++) {
                ws3dTable[i] = new Ws3dTableEntry();
            }
        }
    }

    // COBOL: 01 WS-Company-Storage.
    private long wsRegionTotal;
    private long wsDivisionTotal;
    private long wsCompanyTotal;

    //</editor-fold>

    /**
     * Main business logic method, equivalent to PROCEDURE DIVISION.
     */
    public void run() {
        // COBOL: 0000-Mainline.
        beginJob();
        process();
        endJob();
        // COBOL: GOBACK.
    }

    /**
     * COBOL: 1000-Begin-Job.
     */
    private void beginJob() {
        loadOtherTables();
    }

    /**
     * COBOL: 1100-Load-Other-Tables.
     * This method initializes all table structures from hardcoded values.
     */
    private void loadOtherTables() {
        // COBOL: MOVE WS-ST-HOLD TO WS-ST-Table-Setup.
        final String WS_ST_HOLD = "ST-A1ST-A2ST-A3ST-A4ST-A5";
        for (int i = 0; i < 5; i++) {
            wsStTableSetup.wsStA[i] = WS_ST_HOLD.substring(i * 5, (i + 1) * 5);
        }

        // COBOL: MOVE WS-DT-HOLD TO WS-DT-Table-Setup.
        final String[] WS_DT_HOLD = {
            "DT-A1DTL11DTL12DTL13DTL14DTL15",
            "DT-A2DTL21DTL22DTL23DTL24DTL25",
            "DT-A3DTL31DTL32DTL33DTL34DTL35",
            "DT-A4DTL41DTL42DTL43DTL44DTL45",
            "DT-A5DTL51DTL52DTL53DTL54DTL55"
        };
        for (int i = 0; i < 5; i++) {
            String record = WS_DT_HOLD[i];
            wsDtTableSetup.wsDtTable[i].wsDtA = record.substring(0, 5);
            for (int j = 0; j < 5; j++) {
                wsDtTableSetup.wsDtTable[i].wsDtL2B[j] = record.substring(5 + (j * 5), 5 + ((j + 1) * 5));
            }
        }

        // COBOL: MOVE WS-TT-HOLD TO WS-TT-Table-Setup.
        final String[][] WS_TT_HOLD = {
            {"TT-A1", "A1LB1B1LC1B1LC2B1LC3B1LC4B1LC5", "A1LB2B2LC1B2LC2B2LC3B2LC4B2LC5", "A1LB3B3LC1B3LC2B3LC3B3LC4B3LC5", "A1LB4B4LC1B4LC2B4LC3B4LC4B4LC5", "A1LB5B5LC1B5LC2B5LC3B5LC4B5LC5"},
            {"TT-A2", "A2LB1B1LC1B1LC2B1LC3B1LC4B1LC5", "A2LB2B2LC1B2LC2B2LC3B2LC4B2LC5", "A2LB3B3LC1B3LC2B3LC3B3LC4B3LC5", "A2LB4B4LC1B4LC2B4LC3B4LC4B4LC5", "A2LB5B5LC1B5LC2B5LC3B5LC4B5LC5"},
            {"TT-A3", "A3LB1B1LC1B1LC2B1LC3B1LC4B1LC5", "A3LB2B2LC1B2LC2B2LC3B2LC4B2LC5", "A3LB3B3LC1B3LC2B3LC3B3LC4B3LC5", "A3LB4B4LC1B4LC2B4LC3B4LC4B4LC5", "A3LB5B5LC1B5LC2B5LC3B5LC4B5LC5"},
            {"TT-A4", "A4LB1B1LC1B1LC2B1LC3B1LC4B1LC5", "A4LB2B2LC1B2LC2B2LC3B2LC4B2LC5", "A4LB3B3LC1B3LC2B3LC3B3LC4B3LC5", "A4LB4B4LC1B4LC2B4LC3B4LC4B4LC5", "A4LB5B5LC1B5LC2B5LC3B5LC4B5LC5"},
            {"TT-A5", "A5LB1B1LC1B1LC2B1LC3B1LC4B1LC5", "A5LB2B2LC1B2LC2B2LC3B2LC4B2LC5", "A5LB3B3LC1B3LC2B3LC3B3LC4B3LC5", "A5LB4B4LC1B4LC2B4LC3B4LC4B4LC5", "A5LB5B5LC1B5LC2B5LC3B5LC4B5LC5"}
        };
        for (int i = 0; i < 5; i++) {
            wsTtTableSetup.wsTtTable[i].wsTtA = WS_TT_HOLD[i][0];
            for (int j = 0; j < 5; j++) {
                String record = WS_TT_HOLD[i][j + 1];
                wsTtTableSetup.wsTtTable[i].wsTtL2[j].wsTtL2B = record.substring(0, 5);
                for (int k = 0; k < 5; k++) {
                    wsTtTableSetup.wsTtTable[i].wsTtL2[j].wsTtL3[k].wsTtL3C = record.substring(5 + (k * 5), 5 + ((k + 1) * 5));
                }
            }
        }

        // COBOL: MOVE WS-3D-HOLD TO WS-3D-Table-Setup.
        final String[][] WS_3D_HOLD = {
            {"3D-A1", "A1LB1", "0010000100001000010000000", "A1LB2", "0020000200002000020000000", "A1LB3", "0030000300003000030000000", "A1LB4", "0040000400004000040000000", "A1LB5", "0050000500005000050000000"},
            {"3D-A2", "A2LB1", "0010000100001000010000000", "A2LB2", "0020000200002000020000000", "A2LB3", "0030000300003000030000000", "A2LB4", "0040000400004000040000000", "A2LB5", "0050000500005000050000000"},
            {"3D-A3", "A3LB1", "0010000100001000010000000", "A3LB2", "0020000200002000020000000", "A3LB3", "0030000300003000030000000", "A3LB4", "0040000400004000040000000", "A3LB5", "0050000500005000050000000"},
            {"3D-A4", "A4LB1", "0010000100001000010000000", "A4LB2", "0020000200002000020000000", "A4LB3", "0030000300003000030000000", "A4LB4", "0040000400004000040000000", "A4LB5", "0050000500005000050000000"},
            {"3D-A5", "A5LB1", "0010000100001000010000000", "A5LB2", "0020000200002000020000000", "A5LB3", "0030000300003000030000000", "A5LB4", "0040000400004000040000000", "A5LB5", "0050000500005000050000000"}
        };
        for (int i = 0; i < 5; i++) {
            ws3dTableSetup.ws3dTable[i].ws3dA = WS_3D_HOLD[i][0];
            for (int j = 0; j < 5; j++) {
                ws3dTableSetup.ws3dTable[i].ws3dL2[j].ws3dL2B = WS_3D_HOLD[i][1 + (j * 2)];
                String salesData = WS_3D_HOLD[i][2 + (j * 2)];
                for (int k = 0; k < 5; k++) {
                    String sale = salesData.substring(k * 5, (k + 1) * 5);
                    ws3dTableSetup.ws3dTable[i].ws3dL2[j].ws3dL3[k].ws3dL3C = CobolParser.parseInt(sale);
                }
            }
        }

        // COBOL: MOVE WS-STN-HOLD TO WS-STN-Table-Setup.
        // COBOL: MOVE WS-STN-HOLD TO WS-STF-A-TAB.
        final int[] WS_STN_HOLD = {10, 20, 30, 40, 50};
        System.arraycopy(WS_STN_HOLD, 0, wsStnTableSetup.wsStnA, 0, 5);
        System.arraycopy(WS_STN_HOLD, 0, wsStfATab.wsStfA, 0, 5);

        // COBOL: MOVE WS-DTN-HOLD TO WS-DTN-Table-Setup.
        final String[] WS_DTN_HOLD = {
            "DT-A10100004000000000000000000",
            "DT-A20120004000000000000000000",
            "DT-A30150003000000000000000000",
            "DT-A40100002000000000000000000",
            "DT-A50120002000000000000000000"
        };
        for (int i = 0; i < 5; i++) {
            String record = WS_DTN_HOLD[i];
            wsDtnTableSetup.wsDtnTable[i].wsDtnA = record.substring(0, 5);
            for (int j = 0; j < 5; j++) {
                String numStr = record.substring(5 + (j * 5), 5 + ((j + 1) * 5));
                wsDtnTableSetup.wsDtnTable[i].wsDtnL2B[j] = CobolParser.parseS999v99(numStr);
            }
        }

        // COBOL: MOVE WS-DTHN-HOLD TO WS-DTHN-Table-Setup.
        final String[] WS_DTHN_HOLD = {
            "DT-H10010000100001000010000000",
            "DT-H20020000000003000010000000",
            "DT-H30050000500005000050000000",
            "DT-H40025000210002300027000000",
            "DT-H50011000120001300014000000"
        };
        for (int i = 0; i < 5; i++) {
            String record = WS_DTHN_HOLD[i];
            wsDthnTableSetup.wsDthnTable[i].wsDthnA = record.substring(0, 5);
            for (int j = 0; j < 5; j++) {
                String numStr = record.substring(5 + (j * 5), 5 + ((j + 1) * 5));
                wsDthnTableSetup.wsDthnTable[i].wsDthnL2B[j] = CobolParser.parseInt(numStr);
            }
        }
    }

    /**
     * COBOL: 2000-Process.
     */
    private void process() {
        // COBOL: DISPLAY SPACES.
        System.out.println();
        System.out.println();
        System.out.println();
    }

    /**
     * COBOL: 3000-End-Job.
     */
    private void endJob() {
        // COBOL: DISPLAY "3000-EOJ: ".
        System.out.println("3000-EOJ: ");
        // COBOL: DISPLAY "Normally, I would have something to do here".
        System.out.println("Normally, I would have something to do here");
    }

    /**
     * Entry point for the application.
     * @param args Command line arguments (not used).
     */
    public static void main(String[] args) {
        new Table3().run();
    }
}