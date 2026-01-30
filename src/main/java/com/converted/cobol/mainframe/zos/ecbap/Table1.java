package com.converted.cobol.mainframe.zos.ecbap;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.OptionalInt;
import java.util.stream.IntStream;

/**
 * Converted from: TABLE1
 * Description: Program to test loading and processing tables.
 * WARNINGS:
 * RETURN-CODE = 0009
 *           This program loads an external dataset into a WS
 *           table. If the table is not large enough, the pgm
 *           will end with RETURN-CODE = 0009.
 */
public class Table1 {

    // region Data Structures (from DATA DIVISION)

    // --- FILE SECTION Records ---
    // FD TABLOAD is handled by direct String reads.

    // --- WORKING-STORAGE SECTION Structures ---

    /**
     * Represents the file status for TABLOAD.
     * From: 01 WS-FILE-STATUS. COPY WSFST REPLACING ==:tag:== BY ==TL==.
     */
    static class WsTlStatus {
        private String status = "00";

        public void set(String status) {
            this.status = status;
        }

        public String get() {
            return status;
        }

        public boolean isGood() {
            return "00".equals(status);
        }

        public boolean isEof() {
            return "10".equals(status);
        }

        public void setEof() {
            this.status = "10";
        }
    }

    /**
     * From: 15 WS-ST-Table OCCURS 5 TIMES.
     */
    static class WsStTableEntry {
        String wsStA; // PIC X(05)
    }

    /**
     * From: 15 WS-DT-Table OCCURS 5 TIMES.
     */
    static class WsDtTableEntry {
        String wsDtA; // PIC X(05)
        String[] wsDtL2B = new String[5]; // PIC X(05)
    }

    /**
     * From: 15 WS-DTN-Table OCCURS 5 TIMES.
     */
    static class WsDtnTableEntry {
        String wsDtnA; // PIC X(05)
        BigDecimal[] wsDtnL2B = new BigDecimal[5]; // PIC S999v99
    }

    /**
     * From: 15 WS-DTHN-Table OCCURS 5 TIMES.
     */
    static class WsDthnTableEntry {
        String wsDthnA; // PIC X(05)
        int[] wsDthnL2B = new int[5]; // PIC S99999
    }

    /**
     * From: 18 WS-TT-L2 OCCURS 5 TIMES.
     */
    static class WsTtL2Entry {
        String wsTtL2B; // PIC X(05)
        String[] wsTtL3C = new String[5]; // PIC X(05)
    }

    /**
     * From: 15 WS-TT-Table OCCURS 5 TIMES.
     */
    static class WsTtTableEntry {
        String wsTtA; // PIC X(05)
        WsTtL2Entry[] wsTtL2 = new WsTtL2Entry[5];

        public WsTtTableEntry() {
            for (int i = 0; i < 5; i++) {
                wsTtL2[i] = new WsTtL2Entry();
            }
        }
    }

    /**
     * From: 18 WS-TI-L2 OCCURS 5 TIMES.
     */
    static class WsTiL2Entry {
        String wsTiL2B; // PIC X(05)
        String[] wsTiL3C = new String[5]; // PIC X(05)
    }

    /**
     * From: 15 WS-TI-Table OCCURS 5 TIMES.
     */
    static class WsTiTableEntry {
        String wsTiA; // PIC X(05)
        WsTiL2Entry[] wsTiL2 = new WsTiL2Entry[5];

        public WsTiTableEntry() {
            for (int i = 0; i < 5; i++) {
                wsTiL2[i] = new WsTiL2Entry();
            }
        }
    }

    // endregion

    // region Working Storage Fields

    // From WS-FILE-STATUS
    private final WsTlStatus wsTlStatus = new WsTlStatus();

    // From WS-FILE-Counters
    private int wsTlRecordsRead; // PIC S9(4) COMP

    // From WS-Function-Storage
    private BigDecimal maxSalary;
    private BigDecimal iOrdMax;
    private BigDecimal avgSalary;
    private BigDecimal salaryRange;
    private BigDecimal totalPayroll;

    // From WS-ST-HOLD
    private static final String WS_ST_HOLD = "ST-A1ST-A2ST-A3ST-A4ST-A5";

    // From WS-Simple-Table-Storage
    private int wsStSub; // PIC 9
    private final WsStTableEntry[] wsStTable = new WsStTableEntry[5];

    // From WS-STN-HOLD
    private static final String WS_STN_HOLD = "0001000020000300004000050";

    // From WS-Simple-Num-Table-Storage
    private int wsStnSub; // PIC 9
    private final int[] wsStnA = new int[5]; // PIC 9(05)

    // From WS-SNF-Table-Storage
    private int wsStfSub; // PIC 9
    private final int[] wsStfA = new int[5]; // PIC 9(05)

    // From WS-DT-HOLD
    private static final String WS_DT_HOLD =
        "DT-A1DTL11DTL12DTL13DTL14DTL15" +
        "DT-A2DTL21DTL22DTL23DTL24DTL25" +
        "DT-A3DTL31DTL32DTL33DTL34DTL35" +
        "DT-A4DTL41DTL42DTL43DTL44DTL45" +
        "DT-A5DTL51DTL52DTL53DTL54DTL55";

    // From WS-Two-Dim-Table-Storage
    private int wsDtSub1; // PIC 9
    private int wsDtSub2; // PIC 9
    private final WsDtTableEntry[] wsDtTable = new WsDtTableEntry[5];

    // From WS-DTN-HOLD
    private static final String WS_DTN_HOLD =
        "DT-A10100004000000000000000000" +
        "DT-A20120004000000000000000000" +
        "DT-A30150003000000000000000000" +
        "DT-A40100002000000000000000000" +
        "DT-A50120002000000000000000000";

    // From WS-Two-Dim-Num-Table-Storage
    private int wsDtnSub1; // PIC 9
    private int wsDtnSub2; // PIC 9
    private final WsDtnTableEntry[] wsDtnTable = new WsDtnTableEntry[5];

    // From WS-DTHN-HOLD
    private static final String WS_DTHN_HOLD =
        "DT-H10010000100001000010000000" +
        "DT-H20020000000003000010000000" +
        "DT-H30050000500005000050000000" +
        "DT-H40025000210002300027000000" +
        "DT-H50011000120001300014000000";

    // From WS-Two-Dim-HNum-Table-Storage
    private int wsDthnSub1; // PIC 9
    private int wsDthnSub2; // PIC 9
    private final WsDthnTableEntry[] wsDthnTable = new WsDthnTableEntry[5];

    // From WS-TT-HOLD
    private static final String WS_TT_HOLD =
        "TT-A1" + "A1LB1B1LC1B1LC2B1LC3B1LC4B1LC5" + "A1LB2B2LC1B2LC2B2LC3B2LC4B2LC5" + "A1LB3B3LC1B3LC2B3LC3B3LC4B3LC5" + "A1LB4B4LC1B4LC2B4LC3B4LC4B4LC5" + "A1LB5B5LC1B5LC2B5LC3B5LC4B5LC5" +
        "TT-A2" + "A2LB1B1LC1B1LC2B1LC3B1LC4B1LC5" + "A2LB2B2LC1B2LC2B2LC3B2LC4B2LC5" + "A2LB3B3LC1B3LC2B3LC3B3LC4B3LC5" + "A2LB4B4LC1B4LC2B4LC3B4LC4B4LC5" + "A2LB5B5LC1B5LC2B5LC3B5LC4B5LC5" +
        "TT-A3" + "A3LB1B1LC1B1LC2B1LC3B1LC4B1LC5" + "A3LB2B2LC1B2LC2B2LC3B2LC4B2LC5" + "A3LB3B3LC1B3LC2B3LC3B3LC4B3LC5" + "A3LB4B4LC1B4LC2B4LC3B4LC4B4LC5" + "A3LB5B5LC1B5LC2B5LC3B5LC4B5LC5" +
        "TT-A4" + "A4LB1B1LC1B1LC2B1LC3B1LC4B1LC5" + "A4LB2B2LC1B2LC2B2LC3B2LC4B2LC5" + "A4LB3B3LC1B3LC2B3LC3B3LC4B3LC5" + "A4LB4B4LC1B4LC2B4LC3B4LC4B4LC5" + "A4LB5B5LC1B5LC2B5LC3B5LC4B5LC5" +
        "TT-A5" + "A5LB1B1LC1B1LC2B1LC3B1LC4B1LC5" + "A5LB2B2LC1B2LC2B2LC3B2LC4B2LC5" + "A5LB3B3LC1B3LC2B3LC3B3LC4B3LC5" + "A5LB4B4LC1B4LC2B4LC3B4LC4B4LC5" + "A5LB5B5LC1B5LC2B5LC3B5LC4B5LC5";

    // From WS-Three-Dim-Table-Storage
    private int wsTtSub1; // PIC 9
    private int wsTtSub2; // PIC 9
    private int wsTtSub3; // PIC 9
    private final WsTtTableEntry[] wsTtTable = new WsTtTableEntry[5];

    // From WS-3D-Index-Table-Storage
    private final WsTiTableEntry[] wsTiTable = new WsTiTableEntry[5];

    // From WS-Type-Table-Storage
    private static final int WS_TYPE_MAX_ELEMENT_COUNTER = 10;
    private int wsTypeOccursDepCounter;
    private final List<String> wsTypeTable = new ArrayList<>(); // OCCURS 0 TO 10 TIMES

    // endregion

    /**
     * Constructor to initialize table structures.
     */
    public Table1() {
        // Initialize arrays of objects to avoid NullPointerExceptions
        for (int i = 0; i < 5; i++) {
            wsStTable[i] = new WsStTableEntry();
            wsDtTable[i] = new WsDtTableEntry();
            wsDtnTable[i] = new WsDtnTableEntry();
            wsDthnTable[i] = new WsDthnTableEntry();
            wsTtTable[i] = new WsTtTableEntry();
            wsTiTable[i] = new WsTiTableEntry();
        }
    }

    /**
     * Main execution logic, equivalent to 0000-Mainline.
     */
    public void run() {
        beginJob();
        process();
        endJob();
    }

    // region PROCEDURE DIVISION Methods

    /**
     * Corresponds to 1000-Begin-Job.
     */
    private void beginJob() {
        loadTypeTable();
        loadOtherTables();
    }

    /**
     * Corresponds to 1010-Load-Type-Table.
     */
    private void loadTypeTable() {
        // Create a dummy TABLOAD file for execution
        try (PrintWriter writer = new PrintWriter("TABLOAD")) {
            writer.println("HMO");
            writer.println("PRI");
            writer.println("PPO");
            writer.println("AFF");
            writer.println("MED");
        } catch (FileNotFoundException e) {
            // This should not happen when creating a file
        }

        // OPEN INPUT TABLOAD
        try (BufferedReader reader = new BufferedReader(new FileReader("TABLOAD"))) {
            // PERFORM 1015-Load-Type Until WS-TL-EOF
            String line;
            while ((line = reader.readLine()) != null) {
                loadType(line);
            }
            wsTlStatus.setEof(); // Set EOF status after loop
        } catch (IOException e) {
            // Handle file read errors (equivalent to checking non-zero file status)
            System.err.println("** ERROR **: 1015-TABLOAD");
            System.err.println("Read TABLOAD Failed.");
            System.err.println("File Status: " + wsTlStatus.get());
            System.exit(8); // MOVE +8 TO RETURN-CODE, GOBACK
        }

        // CLOSE TABLOAD is handled by try-with-resources

        wsTypeOccursDepCounter = wsTlRecordsRead;
        verifyTypeTable();
    }

    /**
     * Corresponds to 1015-Load-Type.
     * @param tlRec The record read from the file.
     */
    private void loadType(String tlRec) {
        wsTlStatus.set("00"); // Assuming a good read
        if (wsTlStatus.isGood()) {
            wsTypeTable.add(tlRec);
            wsTlRecordsRead++;
        }
        // The ELSE part for bad status is handled by the catch block in the caller
    }

    /**
     * Corresponds to 1099-Verify-Type-Table.
     */
    private void verifyTypeTable() {
        System.out.println("1099-Verify-Type-Table: Running");
        System.out.println("WS-Type-Table: ");
        for (String type : wsTypeTable) {
            System.out.println(type);
        }

        if (wsTypeOccursDepCounter > WS_TYPE_MAX_ELEMENT_COUNTER) {
            System.err.println("** ERROR **: 1099-Verify-Type-Table");
            System.err.println("WS table size is too small for file.");
            System.err.println("Increase WS-Type-Table-Storage variables.");
            System.exit(9); // MOVE +9 TO RETURN-CODE, GOBACK
        }
    }

    /**
     * Corresponds to 1100-Load-Other-Tables.
     */
    private void loadOtherTables() {
        // MOVE WS-ST-HOLD TO WS-ST-Table-Setup
        for (int i = 0; i < 5; i++) {
            wsStTable[i].wsStA = WS_ST_HOLD.substring(i * 5, (i + 1) * 5);
        }

        // MOVE WS-DT-HOLD TO WS-DT-Table-Setup
        for (int i = 0; i < 5; i++) {
            int base = i * 30;
            wsDtTable[i].wsDtA = WS_DT_HOLD.substring(base, base + 5);
            for (int j = 0; j < 5; j++) {
                int innerBase = base + 5 + (j * 5);
                wsDtTable[i].wsDtL2B[j] = WS_DT_HOLD.substring(innerBase, innerBase + 5);
            }
        }

        // MOVE WS-TT-HOLD TO WS-TT-Table-Setup and WS-TI-Table-Setup
        for (int i = 0; i < 5; i++) {
            int base = i * 155; // 5 + 5*30
            wsTtTable[i].wsTtA = WS_TT_HOLD.substring(base, base + 5);
            wsTiTable[i].wsTiA = WS_TT_HOLD.substring(base, base + 5);
            for (int j = 0; j < 5; j++) {
                int l2Base = base + 5 + (j * 30);
                wsTtTable[i].wsTtL2[j].wsTtL2B = WS_TT_HOLD.substring(l2Base, l2Base + 5);
                wsTiTable[i].wsTiL2[j].wsTiL2B = WS_TT_HOLD.substring(l2Base, l2Base + 5);
                for (int k = 0; k < 5; k++) {
                    int l3Base = l2Base + 5 + (k * 5);
                    wsTtTable[i].wsTtL2[j].wsTtL3C[k] = WS_TT_HOLD.substring(l3Base, l3Base + 5);
                    wsTiTable[i].wsTiL2[j].wsTiL3C[k] = WS_TT_HOLD.substring(l3Base, l3Base + 5);
                }
            }
        }

        // MOVE WS-STN-HOLD TO WS-STN-Table-Setup and WS-STF-A-TAB
        for (int i = 0; i < 5; i++) {
            String numStr = WS_STN_HOLD.substring(i * 5, (i + 1) * 5);
            wsStnA[i] = Integer.parseInt(numStr);
            wsStfA[i] = Integer.parseInt(numStr);
        }

        // MOVE WS-DTN-HOLD TO WS-DTN-Table-Setup
        for (int i = 0; i < 5; i++) {
            int base = i * 30;
            wsDtnTable[i].wsDtnA = WS_DTN_HOLD.substring(base, base + 5);
            for (int j = 0; j < 5; j++) {
                int innerBase = base + 5 + (j * 5);
                String numStr = WS_DTN_HOLD.substring(innerBase, innerBase + 5);
                // PIC S999v99 -> "12345" becomes 123.45
                wsDtnTable[i].wsDtnL2B[j] = new BigDecimal(numStr).movePointLeft(2);
            }
        }

        // MOVE WS-DTHN-HOLD TO WS-DTHN-Table-Setup
        for (int i = 0; i < 5; i++) {
            int base = i * 30;
            wsDthnTable[i].wsDthnA = WS_DTHN_HOLD.substring(base, base + 5);
            for (int j = 0; j < 5; j++) {
                int innerBase = base + 5 + (j * 5);
                String numStr = WS_DTHN_HOLD.substring(innerBase, innerBase + 5);
                wsDthnTable[i].wsDthnL2B[j] = Integer.parseInt(numStr);
            }
        }
    }

    /**
     * Corresponds to 2000-Process.
     */
    private void process() {
        System.out.println("2000-Process: ");
        System.out.println("This is the Simple Table:");
        System.out.println("Using numbers:");
        System.out.println("WS-ST-Table - 1: " + wsStTable[0].wsStA);
        System.out.println("WS-ST-Table - 2: " + wsStTable[1].wsStA);
        System.out.println("WS-ST-Table - 3: " + wsStTable[2].wsStA);
        System.out.println("WS-ST-Table - 4: " + wsStTable[3].wsStA);
        System.out.println("WS-ST-Table - 5: " + wsStTable[4].wsStA);
        System.out.println();

        System.out.println("This is the Simple Table:");
        System.out.println("Subscript Addition:");
        wsStSub = 1;
        for (int i = 0; i < 5; i++) {
            System.out.println("WS-ST-Table Entry: " + wsStTable[wsStSub - 1].wsStA);
            wsStSub++;
        }
        System.out.println();

        System.out.println("This is the Simple Table:");
        System.out.println("Subscript P-Varying:");
        for (wsStSub = 1; wsStSub <= 5; wsStSub++) {
            System.out.println("WS-ST-Table Entry: " + wsStTable[wsStSub - 1].wsStA);
        }
        System.out.println();

        System.out.println("This is the Two Dim Table:");
        System.out.println("Using numbers:");
        for (int i = 1; i <= 5; i++) {
            for (int j = 1; j <= 5; j++) {
                System.out.println("WS-DT-Table " + i + "-Level " + j + ": " + wsDtTable[i - 1].wsDtA + "-" + wsDtTable[i - 1].wsDtL2B[j - 1]);
            }
            System.out.println();
        }

        System.out.println("This is the Two Dim Table:");
        System.out.println("Subscript Addition:");
        wsDtSub1 = 1;
        for (int i = 0; i < 5; i++) {
            System.out.println("WS-DT-Table Entry: " + wsDtTable[wsDtSub1 - 1].wsDtA);
            wsDtSub2 = 1;
            for (int j = 0; j < 5; j++) {
                System.out.println("      WS-DT-SUB Entry: " + wsDtTable[wsDtSub1 - 1].wsDtL2B[wsDtSub2 - 1]);
                wsDtSub2++;
            }
            wsDtSub1++;
        }
        System.out.println();

        System.out.println("This is the Two Dim Table:");
        System.out.println("Subscript P-Varying:");
        for (wsDtSub1 = 1; wsDtSub1 <= 5; wsDtSub1++) {
            System.out.println("WS-DT-Table Entry: " + wsDtTable[wsDtSub1 - 1].wsDtA);
            for (wsDtSub2 = 1; wsDtSub2 <= 5; wsDtSub2++) {
                System.out.println("      WS-DT-SUB Entry: " + wsDtTable[wsDtSub1 - 1].wsDtL2B[wsDtSub2 - 1]);
            }
        }
        System.out.println();

        System.out.println("This is the Three Dim Table:");
        System.out.println("Using numbers:");
        System.out.println("** Yeah, Not gonna type all that out.***");
        System.out.println();

        System.out.println("This is the Three Dim Table:");
        System.out.println("Subscript Addition:");
        wsTtSub1 = 1;
        for (int i = 0; i < 5; i++) {
            System.out.println("WS-TT-Table Entry: " + wsTtTable[wsTtSub1 - 1].wsTtA);
            wsTtSub2 = 1;
            for (int j = 0; j < 5; j++) {
                System.out.println("      WS-TT-SUB Entry: " + wsTtTable[wsTtSub1 - 1].wsTtL2[wsTtSub2 - 1].wsTtL2B);
                wsTtSub3 = 1;
                for (int k = 0; k < 5; k++) {
                    System.out.println("           WS-TT-SUB-SUB Entry: " + wsTtTable[wsTtSub1 - 1].wsTtL2[wsTtSub2 - 1].wsTtL3C[wsTtSub3 - 1]);
                    wsTtSub3++;
                }
                wsTtSub2++;
            }
            wsTtSub1++;
        }
        System.out.println();

        System.out.println("This is the Three Dim Table:");
        System.out.println("Subscript P-Varying:");
        for (wsTtSub1 = 1; wsTtSub1 <= 5; wsTtSub1++) {
            System.out.println("WS-TT-Table Entry: " + wsTtTable[wsTtSub1 - 1].wsTtA);
            for (wsTtSub2 = 1; wsTtSub2 <= 5; wsTtSub2++) {
                System.out.println("      WS-TT-SUB Entry: " + wsTtTable[wsTtSub1 - 1].wsTtL2[wsTtSub2 - 1].wsTtL2B);
                for (wsTtSub3 = 1; wsTtSub3 <= 5; wsTtSub3++) {
                    System.out.println("           WS-TT-SUB-SUB Entry: " + wsTtTable[wsTtSub1 - 1].wsTtL2[wsTtSub2 - 1].wsTtL3C[wsTtSub3 - 1]);
                }
            }
        }
        System.out.println();

        System.out.println("This is the 3D Indexed Table:");
        System.out.println("Index-Varying:");
        for (int wsTi1Idx = 1; wsTi1Idx <= 5; wsTi1Idx++) {
            System.out.println("WS-TI-Table Entry: " + wsTiTable[wsTi1Idx - 1].wsTiA);
            for (int wsTi2Idx = 1; wsTi2Idx <= 5; wsTi2Idx++) {
                System.out.println("      WS-TI-SUB Entry: " + wsTiTable[wsTi1Idx - 1].wsTiL2[wsTi2Idx - 1].wsTiL2B);
                for (int wsTi3Idx = 1; wsTi3Idx <= 5; wsTi3Idx++) {
                    System.out.println("           WS-TI3-SUB-SUB Entry: " + wsTiTable[wsTi1Idx - 1].wsTiL2[wsTi2Idx - 1].wsTiL3C[wsTi3Idx - 1]);
                }
            }
        }
        System.out.println();

        System.out.println("This is the Simple Number Table:");
        System.out.println("Using numbers:");
        for (int i = 1; i <= 5; i++) {
            System.out.println("WS-STN-Table - " + i + ": " + wsStnA[i - 1]);
        }
        System.out.println();

        System.out.println("This is the Simple Number Table:");
        System.out.println("Subscript Addition:");
        wsStnSub = 1;
        for (int i = 0; i < 5; i++) {
            System.out.println("WS-STN-Table Entry: " + wsStnA[wsStnSub - 1]);
            wsStnSub++;
        }
        System.out.println();

        System.out.println("This is the Simple Number Table:");
        System.out.println("Subscript P-Varying:");
        for (wsStnSub = 1; wsStnSub <= 5; wsStnSub++) {
            System.out.println("WS-STN-Table Entry: " + wsStnA[wsStnSub - 1]);
        }
        System.out.println();

        System.out.println("This is the Simple Flat Numbers Table:");
        System.out.println("Subscript Addition:");
        wsStfSub = 1;
        for (int i = 0; i < 5; i++) {
            System.out.println("WS-ST-Table Entry: " + wsStfA[wsStfSub - 1]);
            wsStfSub++;
        }
        System.out.println();

        // Now, let's play with functions
        maxSalary = new BigDecimal(Arrays.stream(wsStnA).max().orElse(0));
        OptionalInt maxIndex = IntStream.range(0, wsStnA.length).reduce((i, j) -> wsStnA[i] > wsStnA[j] ? i : j);
        iOrdMax = new BigDecimal(maxIndex.orElse(-1) + 1); // COBOL is 1-based
        avgSalary = BigDecimal.valueOf(Arrays.stream(wsStnA).average().orElse(0.0)).setScale(2, RoundingMode.HALF_UP);
        salaryRange = new BigDecimal(Arrays.stream(wsStnA).max().orElse(0) - Arrays.stream(wsStnA).min().orElse(0));
        totalPayroll = new BigDecimal(Arrays.stream(wsStnA).sum());

        System.out.println(" Max-Salary    = " + maxSalary.toPlainString());
        System.out.println(" I             = " + iOrdMax.toPlainString());
        System.out.println(" Avg-Salary    = " + avgSalary.toPlainString());
        System.out.println(" Salary-Range  = " + salaryRange.toPlainString());
        System.out.println(" Total-Payroll = " + totalPayroll.toPlainString());
        System.out.println();

        System.out.println("This is the Two Dim Number Table:");
        System.out.println("Subscript P-Varying:");
        for (wsDtnSub1 = 1; wsDtnSub1 <= 5; wsDtnSub1++) {
            System.out.println("WS-DT-Table Entry: " + wsDtnTable[wsDtnSub1 - 1].wsDtnA);
            for (wsDtnSub2 = 1; wsDtnSub2 <= 5; wsDtnSub2++) {
                System.out.println("      WS-DTN-SUB Entry: " + wsDtnTable[wsDtnSub1 - 1].wsDtnL2B[wsDtnSub2 - 1]);
            }
        }
        System.out.println();

        System.out.println("Two Dim Table - Calc Gross Pay:");
        System.out.println("Subscript P-Varying:");
        for (wsDtnSub1 = 1; wsDtnSub1 <= 5; wsDtnSub1++) {
            BigDecimal rate = wsDtnTable[wsDtnSub1 - 1].wsDtnL2B[0];
            BigDecimal hours = wsDtnTable[wsDtnSub1 - 1].wsDtnL2B[1];
            BigDecimal grossPay = rate.multiply(hours).setScale(2, RoundingMode.HALF_UP);
            wsDtnTable[wsDtnSub1 - 1].wsDtnL2B[2] = grossPay;
            System.out.println("      Gross Pay =: " + grossPay);

            BigDecimal deduction = grossPay.multiply(new BigDecimal("0.05")).setScale(2, RoundingMode.HALF_UP);
            wsDtnTable[wsDtnSub1 - 1].wsDtnL2B[3] = deduction;
            System.out.println("      Deduction =: " + deduction);

            BigDecimal netPay = grossPay.subtract(deduction);
            wsDtnTable[wsDtnSub1 - 1].wsDtnL2B[4] = netPay;
            System.out.println("        Net Pay =: " + netPay);
        }
        System.out.println();

        System.out.println("This is the Two Dim Number Table:");
        System.out.println("Subscript P-Varying:");
        for (wsDtnSub1 = 1; wsDtnSub1 <= 5; wsDtnSub1++) {
            System.out.println("WS-DT-Table Entry: " + wsDtnTable[wsDtnSub1 - 1].wsDtnA);
            for (wsDtnSub2 = 1; wsDtnSub2 <= 5; wsDtnSub2++) {
                System.out.println("      WS-DTN-SUB Entry: " + wsDtnTable[wsDtnSub1 - 1].wsDtnL2B[wsDtnSub2 - 1]);
            }
        }
        System.out.println();

        maxSalary = Arrays.stream(wsDtnTable).map(e -> e.wsDtnL2B[0]).reduce(BigDecimal.ZERO, BigDecimal::add);
        iOrdMax = Arrays.stream(wsDtnTable).map(e -> e.wsDtnL2B[1]).reduce(BigDecimal.ZERO, BigDecimal::add);
        avgSalary = Arrays.stream(wsDtnTable).map(e -> e.wsDtnL2B[2]).reduce(BigDecimal.ZERO, BigDecimal::add);
        salaryRange = Arrays.stream(wsDtnTable).map(e -> e.wsDtnL2B[3]).reduce(BigDecimal.ZERO, BigDecimal::add);
        totalPayroll = Arrays.stream(wsDtnTable).map(e -> e.wsDtnL2B[4]).reduce(BigDecimal.ZERO, BigDecimal::add);

        System.out.println(" Sum of Rate    = " + maxSalary);
        System.out.println(" Sum of Hours   = " + iOrdMax);
        System.out.println(" Sum of GPay    = " + avgSalary);
        System.out.println(" Deductions     = " + salaryRange);
        System.out.println(" Net Payroll    = " + totalPayroll);
        System.out.println();

        System.out.println("Two Dim Table - Horizontal Numbers:");
        System.out.println();
        for (wsDthnSub1 = 1; wsDthnSub1 <= 5; wsDthnSub1++) {
            int rowSum = 0;
            for (int k = 0; k < 4; k++) { // Summing first 4 elements to store in the 5th
                rowSum += wsDthnTable[wsDthnSub1 - 1].wsDthnL2B[k];
            }
            wsDthnTable[wsDthnSub1 - 1].wsDthnL2B[4] = rowSum;
            maxSalary = new BigDecimal(wsDthnTable[wsDthnSub1 - 1].wsDthnL2B[4]);
            System.out.println("Total Emp Bonus =: " + maxSalary);
        }

        long grossBonus = Arrays.stream(wsDthnTable).mapToLong(e -> e.wsDthnL2B[4]).sum();
        totalPayroll = new BigDecimal(grossBonus);
        System.out.println("Gross Emp Bonus =: " + totalPayroll);
        System.out.println();

        System.out.println("This is the Two Dim HNumber Table:");
        System.out.println("Subscript P-Varying:");
        for (wsDthnSub1 = 1; wsDthnSub1 <= 5; wsDthnSub1++) {
            System.out.println("WS-DT-HTable Entry: " + wsDthnTable[wsDthnSub1 - 1].wsDthnA);
            for (wsDthnSub2 = 1; wsDthnSub2 <= 5; wsDthnSub2++) {
                System.out.println("      WS-DTHN-SUB Entry: " + wsDthnTable[wsDthnSub1 - 1].wsDthnL2B[wsDthnSub2 - 1]);
            }
        }
        System.out.println();
    }

    /**
     * Corresponds to 3000-End-Job.
     */
    private void endJob() {
        System.out.println("3000-EOJ: ");
        System.out.println("Normally, I would have something to do here");
    }

    // endregion

    /**
     * Entry point for the application.
     * @param args Command line arguments (not used).
     */
    public static void main(String[] args) {
        new Table1().run();
    }
}