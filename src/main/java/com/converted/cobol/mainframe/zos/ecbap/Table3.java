package com.converted.cobol.mainframe.zos.ecbap;

import java.math.BigDecimal;

/**
 * Convertido de: TABLE3
 * Description: Program to test loading and processing tables.
 * This version will focus on SEARCH (although no SEARCH is implemented in the provided COBOL).
 */
public class Table3 {

    //<editor-fold desc="Data Division - Working Storage">

    // 01 WS-Function-Storage
    private BigDecimal maxSalary;
    private BigDecimal iOrdMax;
    private BigDecimal avgSalary;
    private BigDecimal salaryRange;
    private BigDecimal totalPayroll;

    // 01 WS-ST-HOLD
    private static final String WS_ST_HOLD = "ST-A1ST-A2ST-A3ST-A4ST-A5";

    // 01 WS-Simple-Table-Storage
    private int wsStSub;
    // WS-ST-Table-Setup
    private String[] wsStTable = new String[5]; // OCCURS 5 TIMES, PIC X(05)

    // 01 WS-STN-HOLD
    private static final String WS_STN_HOLD = "00010" + "00020" + "00030" + "00040" + "00050";

    // 01 WS-Simple-Num-Table-Storage
    private int wsStnSub;
    // WS-STN-Table-Setup
    private int[] wsStnTable = new int[5]; // OCCURS 5 TIMES, PIC 9(05)

    // 01 WS-SNF-Table-Storage & 01 WS-STF-A-TAB
    private int wsStfSub;
    private int[] wsStfA = new int[5]; // OCCURS 5 TIMES, PIC 9(05)

    // 01 WS-DT-HOLD
    private static final String WS_DT_HOLD =
            "DT-A1DTL11DTL12DTL13DTL14DTL15" +
            "DT-A2DTL21DTL22DTL23DTL24DTL25" +
            "DT-A3DTL31DTL32DTL33DTL34DTL35" +
            "DT-A4DTL41DTL42DTL43DTL44DTL45" +
            "DT-A5DTL51DTL52DTL53DTL54DTL55";

    // 01 WS-Two-Dim-Table-Storage
    static class WsDtTableEntry {
        String wsDtA; // PIC X(05)
        String[] wsDtL2 = new String[5]; // OCCURS 5 TIMES, PIC X(05)
    }
    private int wsDtSub1;
    private int wsDtSub2;
    private WsDtTableEntry[] wsDtTable = new WsDtTableEntry[5]; // OCCURS 5 TIMES

    // 01 WS-DTN-HOLD
    private static final String WS_DTN_HOLD =
            "DT-A10100004000000000000000000" +
            "DT-A20120004000000000000000000" +
            "DT-A30150003000000000000000000" +
            "DT-A40100002000000000000000000" +
            "DT-A50120002000000000000000000";

    // 01 WS-Two-Dim-Num-Table-Storage
    static class WsDtnTableEntry {
        String wsDtnA; // PIC X(05)
        BigDecimal[] wsDtnL2 = new BigDecimal[5]; // OCCURS 5 TIMES, PIC S999v99
    }
    private int wsDtnSub1;
    private int wsDtnSub2;
    private WsDtnTableEntry[] wsDtnTable = new WsDtnTableEntry[5]; // OCCURS 5 TIMES

    // 01 WS-DTHN-HOLD
    private static final String WS_DTHN_HOLD =
            "DT-H10010000100001000010000000" +
            "DT-H20020000000003000010000000" +
            "DT-H30050000500005000050000000" +
            "DT-H40025000210002300027000000" +
            "DT-H50011000120001300014000000";

    // 01 WS-Two-Dim-HNum-Table-Storage
    static class WsDthnTableEntry {
        String wsDthnA; // PIC X(05)
        int[] wsDthnL2 = new int[5]; // OCCURS 5 TIMES, PIC S99999
    }
    private int wsDthnSub1;
    private int wsDthnSub2;
    private WsDthnTableEntry[] wsDthnTable = new WsDthnTableEntry[5]; // OCCURS 5 TIMES

    // 01 WS-3D-HOLD
    private static final String WS_3D_HOLD =
            "3D-A1" + "A1LB1" + "0010000100001000010000000" + "A1LB2" + "0020000200002000020000000" + "A1LB3" + "0030000300003000030000000" + "A1LB4" + "0040000400004000040000000" + "A1LB5" + "0050000500005000050000000" +
            "3D-A2" + "A2LB1" + "0010000100001000010000000" + "A2LB2" + "0020000200002000020000000" + "A2LB3" + "0030000300003000030000000" + "A2LB4" + "0040000400004000040000000" + "A2LB5" + "0050000500005000050000000" +
            "3D-A3" + "A3LB1" + "0010000100001000010000000" + "A3LB2" + "0020000200002000020000000" + "A3LB3" + "0030000300003000030000000" + "A3LB4" + "0040000400004000040000000" + "A3LB5" + "0050000500005000050000000" +
            "3D-A4" + "A4LB1" + "0010000100001000010000000" + "A4LB2" + "0020000200002000020000000" + "A4LB3" + "0030000300003000030000000" + "A4LB4" + "0040000400004000040000000" + "A4LB5" + "0050000500005000050000000" +
            "3D-A5" + "A5LB1" + "0010000100001000010000000" + "A5LB2" + "0020000200002000020000000" + "A5LB3" + "0030000300003000030000000" + "A5LB4" + "0040000400004000040000000" + "A5LB5" + "0050000500005000050000000";

    // 01 WS-TT-HOLD
    private static final String WS_TT_HOLD =
            "TT-A1" + "A1LB1B1LC1B1LC2B1LC3B1LC4B1LC5" + "A1LB2B2LC1B2LC2B2LC3B2LC4B2LC5" + "A1LB3B3LC1B3LC2B3LC3B3LC4B3LC5" + "A1LB4B4LC1B4LC2B4LC3B4LC4B4LC5" + "A1LB5B5LC1B5LC2B5LC3B5LC4B5LC5" +
            "TT-A2" + "A2LB1B1LC1B1LC2B1LC3B1LC4B1LC5" + "A2LB2B2LC1B2LC2B2LC3B2LC4B2LC5" + "A2LB3B3LC1B3LC2B3LC3B3LC4B3LC5" + "A2LB4B4LC1B4LC2B4LC3B4LC4B4LC5" + "A2LB5B5LC1B5LC2B5LC3B5LC4B5LC5" +
            "TT-A3" + "A3LB1B1LC1B1LC2B1LC3B1LC4B1LC5" + "A3LB2B2LC1B2LC2B2LC3B2LC4B2LC5" + "A3LB3B3LC1B3LC2B3LC3B3LC4B3LC5" + "A3LB4B4LC1B4LC2B4LC3B4LC4B4LC5" + "A3LB5B5LC1B5LC2B5LC3B5LC4B5LC5" +
            "TT-A4" + "A4LB1B1LC1B1LC2B1LC3B1LC4B1LC5" + "A4LB2B2LC1B2LC2B2LC3B2LC4B2LC5" + "A4LB3B3LC1B3LC2B3LC3B3LC4B3LC5" + "A4LB4B4LC1B4LC2B4LC3B4LC4B4LC5" + "A4LB5B5LC1B5LC2B5LC3B5LC4B5LC5" +
            "TT-A5" + "A5LB1B1LC1B1LC2B1LC3B1LC4B1LC5" + "A5LB2B2LC1B2LC2B2LC3B2LC4B2LC5" + "A5LB3B3LC1B3LC2B3LC3B3LC4B3LC5" + "A5LB4B4LC1B4LC2B4LC3B4LC4B4LC5" + "A5LB5B5LC1B5LC2B5LC3B5LC4B5LC5";

    // 01 WS-Three-Dim-Table-Storage
    static class WsTtL2Entry {
        String wsTtL2B; // PIC X(05)
        String[] wsTtL3 = new String[5]; // OCCURS 5 TIMES, PIC X(05)
    }
    static class WsTtTableEntry {
        String wsTtA; // PIC X(05)
        WsTtL2Entry[] wsTtL2 = new WsTtL2Entry[5]; // OCCURS 5 TIMES
    }
    private int wsTtSub1;
    private int wsTtSub2;
    private int wsTtSub3;
    private WsTtTableEntry[] wsTtTable = new WsTtTableEntry[5]; // OCCURS 5 TIMES

    // 01 WS-3D-Index-Table-Storage
    static class Ws3dL2Entry {
        String ws3dL2B; // PIC X(05)
        int[] ws3dL3 = new int[5]; // OCCURS 5 TIMES, PIC 9(05)
    }
    static class Ws3dTableEntry {
        String ws3dA; // PIC X(05)
        Ws3dL2Entry[] ws3dL2 = new Ws3dL2Entry[5]; // OCCURS 5 TIMES
    }
    private Ws3dTableEntry[] ws3dTable = new Ws3dTableEntry[5]; // OCCURS 5 TIMES

    // 01 WS-Company-Storage
    private long wsRegionTotal;
    private long wsDivisionTotal;
    private long wsCompanyTotal;

    //</editor-fold>

    /**
     * Constructor to initialize data structures.
     */
    public Table3() {
        // Initialize variables to their COBOL default values
        maxSalary = BigDecimal.ZERO;
        iOrdMax = BigDecimal.ZERO;
        avgSalary = BigDecimal.ZERO;
        salaryRange = BigDecimal.ZERO;
        totalPayroll = BigDecimal.ZERO;

        wsStSub = 0;
        wsStnSub = 0;
        wsStfSub = 0;
        wsDtSub1 = 0;
        wsDtSub2 = 0;
        wsDtnSub1 = 0;
        wsDtnSub2 = 0;
        wsDthnSub1 = 0;
        wsDthnSub2 = 0;
        wsTtSub1 = 0;
        wsTtSub2 = 0;
        wsTtSub3 = 0;

        wsRegionTotal = 0;
        wsDivisionTotal = 0;
        wsCompanyTotal = 0;

        // Initialize complex array structures
        for (int i = 0; i < 5; i++) {
            wsDtTable[i] = new WsDtTableEntry();
            wsDtnTable[i] = new WsDtnTableEntry();
            wsDthnTable[i] = new WsDthnTableEntry();
            wsTtTable[i] = new WsTtTableEntry();
            ws3dTable[i] = new Ws3dTableEntry();
            for (int j = 0; j < 5; j++) {
                wsTtTable[i].wsTtL2[j] = new WsTtL2Entry();
                ws3dTable[i].ws3dL2[j] = new Ws3dL2Entry();
            }
        }
    }

    /**
     * Main entry point for execution.
     * @param args Command line arguments (not used).
     */
    public static void main(String[] args) {
        new Table3().run();
    }

    /**
     * Main execution logic, equivalent to 0000-Mainline.
     */
    public void run() {
        beginJob();
        process();
        endJob();
    }

    /**
     * Corresponds to 1000-Begin-Job.
     */
    private void beginJob() {
        loadOtherTables();
    }

    /**
     * Corresponds to 1100-Load-Other-Tables.
     * This method parses the constant HOLD strings and populates the table structures.
     */
    private void loadOtherTables() {
        // MOVE WS-ST-HOLD TO WS-ST-Table-Setup
        for (int i = 0; i < 5; i++) {
            wsStTable[i] = WS_ST_HOLD.substring(i * 5, (i + 1) * 5);
        }

        // MOVE WS-DT-HOLD TO WS-DT-Table-Setup
        int offset = 0;
        for (int i = 0; i < 5; i++) { // OCCURS 5 TIMES (WS-DT-Table)
            wsDtTable[i].wsDtA = WS_DT_HOLD.substring(offset, offset + 5);
            offset += 5;
            for (int j = 0; j < 5; j++) { // OCCURS 5 TIMES (WS-DT-L2)
                wsDtTable[i].wsDtL2[j] = WS_DT_HOLD.substring(offset, offset + 5);
                offset += 5;
            }
        }

        // MOVE WS-TT-HOLD TO WS-TT-Table-Setup
        offset = 0;
        for (int i = 0; i < 5; i++) { // OCCURS 5 TIMES (WS-TT-Table)
            wsTtTable[i].wsTtA = WS_TT_HOLD.substring(offset, offset + 5);
            offset += 5;
            for (int j = 0; j < 5; j++) { // OCCURS 5 TIMES (WS-TT-L2)
                wsTtTable[i].wsTtL2[j].wsTtL2B = WS_TT_HOLD.substring(offset, offset + 5);
                offset += 5;
                for (int k = 0; k < 5; k++) { // OCCURS 5 TIMES (WS-TT-L3)
                    wsTtTable[i].wsTtL2[j].wsTtL3[k] = WS_TT_HOLD.substring(offset, offset + 5);
                    offset += 5;
                }
            }
        }

        // MOVE WS-3D-HOLD TO WS-3D-Table-Setup
        offset = 0;
        for (int i = 0; i < 5; i++) { // OCCURS 5 TIMES (WS-3D-Table)
            ws3dTable[i].ws3dA = WS_3D_HOLD.substring(offset, offset + 5);
            offset += 5;
            for (int j = 0; j < 5; j++) { // OCCURS 5 TIMES (WS-3D-L2)
                ws3dTable[i].ws3dL2[j].ws3dL2B = WS_3D_HOLD.substring(offset, offset + 5);
                offset += 5;
                for (int k = 0; k < 5; k++) { // OCCURS 5 TIMES (WS-3D-L3)
                    String numStr = WS_3D_HOLD.substring(offset, offset + 5);
                    ws3dTable[i].ws3dL2[j].ws3dL3[k] = Integer.parseInt(numStr);
                    offset += 5;
                }
            }
        }

        // MOVE WS-STN-HOLD TO WS-STN-Table-Setup
        for (int i = 0; i < 5; i++) {
            String numStr = WS_STN_HOLD.substring(i * 5, (i + 1) * 5);
            wsStnTable[i] = Integer.parseInt(numStr);
        }

        // MOVE WS-STN-HOLD TO WS-STF-A-TAB
        for (int i = 0; i < 5; i++) {
            String numStr = WS_STN_HOLD.substring(i * 5, (i + 1) * 5);
            wsStfA[i] = Integer.parseInt(numStr);
        }

        // MOVE WS-DTN-HOLD TO WS-DTN-Table-Setup
        offset = 0;
        for (int i = 0; i < 5; i++) { // OCCURS 5 TIMES (WS-DTN-Table)
            wsDtnTable[i].wsDtnA = WS_DTN_HOLD.substring(offset, offset + 5);
            offset += 5;
            for (int j = 0; j < 5; j++) { // OCCURS 5 TIMES (WS-DTN-L2)
                String numStr = WS_DTN_HOLD.substring(offset, offset + 5);
                // PIC S999v99 -> 5 digits, 2 decimal places
                wsDtnTable[i].wsDtnL2[j] = new BigDecimal(numStr).scaleByPowerOfTen(-2);
                offset += 5;
            }
        }

        // MOVE WS-DTHN-HOLD TO WS-DTHN-Table-Setup
        offset = 0;
        for (int i = 0; i < 5; i++) { // OCCURS 5 TIMES (WS-DTHN-Table)
            wsDthnTable[i].wsDthnA = WS_DTHN_HOLD.substring(offset, offset + 5);
            offset += 5;
            for (int j = 0; j < 5; j++) { // OCCURS 5 TIMES (WS-DTHN-L2)
                String numStr = WS_DTHN_HOLD.substring(offset, offset + 5);
                // PIC S99999 -> 5 digit integer
                wsDthnTable[i].wsDthnL2[j] = Integer.parseInt(numStr);
                offset += 5;
            }
        }
    }

    /**
     * Corresponds to 2000-Process.
     */
    private void process() {
        // Now, let's play with SEARCHing Tables.
        // (Original COBOL code has no logic here, just displays spaces)
        System.out.println();
        System.out.println();
        System.out.println();
    }

    /**
     * Corresponds to 3000-End-Job.
     */
    private void endJob() {
        System.out.println("3000-EOJ: ");
        System.out.println("Normally, I would have something to do here");
    }
}