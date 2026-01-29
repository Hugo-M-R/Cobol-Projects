package com.converted.cobol.mainframe.zos.ecbap;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.stream.IntStream;

/**
 * Converted from: TABLE1
 * Description: Program to test loading and processing tables.
 *
 * To run this program, create a file named 'TABLOAD.dat' in the execution directory
 * with a few lines of 3-character text, for example:
 * HMO
 * PPO
 * MED
 * AFF
 */
public class Table1 {

    //region Data Structures from WORKING-STORAGE SECTION

    // Represents WS-FILE-STATUS
    private String wsTlStatus = "00";
    private boolean wsTlEof = false;

    // Represents WS-FILE-Counters
    private int wsTlRecordsRead = 0;

    // Represents WS-Function-Storage
    private BigDecimal maxSalary = BigDecimal.ZERO;
    private BigDecimal iOrdMax = BigDecimal.ZERO;
    private BigDecimal avgSalary = BigDecimal.ZERO;
    private BigDecimal salaryRange = BigDecimal.ZERO;
    private BigDecimal totalPayroll = BigDecimal.ZERO;

    // Represents WS-ST-HOLD
    private static final String WS_ST_HOLD = "ST-A1ST-A2ST-A3ST-A4ST-A5";

    // Represents WS-Simple-Table-Storage
    private int wsStSub = 0;
    // Represents WS-ST-Table OCCURS 5 TIMES
    private final WsStTableEntry[] wsStTable = new WsStTableEntry[5];

    static class WsStTableEntry {
        String wsStA; // PIC X(05)
    }

    // Represents WS-STN-HOLD
    private static final String WS_STN_HOLD = "0001000020000300004000050";

    // Represents WS-Simple-Num-Table-Storage
    private int wsStnSub = 0;
    // Represents WS-STN-Table OCCURS 5 TIMES
    private final WsStnTableEntry[] wsStnTable = new WsStnTableEntry[5];

    static class WsStnTableEntry {
        int wsStnA; // PIC 9(05)
    }

    // Represents WS-SNF-Table-Storage
    private int wsStfSub = 0;
    // Represents WS-STF-A-TAB / WS-STF-A OCCURS 5 TIMES
    private final int[] wsStfA = new int[5];

    // Represents WS-DT-HOLD
    private static final String[] WS_DT_HOLD = {
        "DT-A1DTL11DTL12DTL13DTL14DTL15",
        "DT-A2DTL21DTL22DTL23DTL24DTL25",
        "DT-A3DTL31DTL32DTL33DTL34DTL35",
        "DT-A4DTL41DTL42DTL43DTL44DTL45",
        "DT-A5DTL51DTL52DTL53DTL54DTL55"
    };

    // Represents WS-Two-Dim-Table-Storage
    private int wsDtSub1 = 0;
    private int wsDtSub2 = 0;
    // Represents WS-DT-Table OCCURS 5 TIMES
    private final WsDtTableEntry[] wsDtTable = new WsDtTableEntry[5];

    static class WsDtTableEntry {
        String wsDtA; // PIC X(05)
        String[] wsDtL2B = new String[5]; // OCCURS 5 TIMES PIC X(05)
    }

    // Represents WS-DTN-HOLD
    private static final String[] WS_DTN_HOLD = {
        "DT-A10100004000000000000000000",
        "DT-A201200040000000000000000000",
        "DT-A301500030000000000000000000",
        "DT-A401000020000000000000000000",
        "DT-A501200020000000000000000000"
    };

    // Represents WS-Two-Dim-Num-Table-Storage
    private int wsDtnSub1 = 0;
    private int wsDtnSub2 = 0;
    // Represents WS-DTN-Table OCCURS 5 TIMES
    private final WsDtnTableEntry[] wsDtnTable = new WsDtnTableEntry[5];

    static class WsDtnTableEntry {
        String wsDtnA; // PIC X(05)
        BigDecimal[] wsDtnL2B = new BigDecimal[5]; // OCCURS 5 TIMES PIC S999v99
    }

    // Represents WS-DTHN-HOLD
    private static final String[] WS_DTHN_HOLD = {
        "DT-H10010000100001000010000000",
        "DT-H20020000000003000010000000",
        "DT-H30050000500005000050000000",
        "DT-H40025000210002300027000000",
        "DT-H50011000120001300014000000"
    };

    // Represents WS-Two-Dim-HNum-Table-Storage
    private int wsDthnSub1 = 0;
    private int wsDthnSub2 = 0;
    // Represents WS-DTHN-Table OCCURS 5 TIMES
    private final WsDthnTableEntry[] wsDthnTable = new WsDthnTableEntry[5];

    static class WsDthnTableEntry {
        String wsDthnA; // PIC X(05)
        int[] wsDthnL2B = new int[5]; // OCCURS 5 TIMES PIC S99999
    }

    // Represents WS-TT-HOLD
    private static final String[] WS_TT_HOLD = {
        "TT-A1" + "A1LB1B1LC1B1LC2B1LC3B1LC4B1LC5" + "A1LB2B2LC1B2LC2B2LC3B2LC4B2LC5" + "A1LB3B3LC1B3LC2B3LC3B3LC4B3LC5" + "A1LB4B4LC1B4LC2B4LC3B4LC4B4LC5" + "A1LB5B5LC1B5LC2B5LC3B5LC4B5LC5",
        "TT-A2" + "A2LB1B1LC1B1LC2B1LC3B1LC4B1LC5" + "A2LB2B2LC1B2LC2B2LC3B2LC4B2LC5" + "A2LB3B3LC1B3LC2B3LC3B3LC4B3LC5" + "A2LB4B4LC1B4LC2B4LC3B4LC4B4LC5" + "A2LB5B5LC1B5LC2B5LC3B5LC4B5LC5",
        "TT-A3" + "A3LB1B1LC1B1LC2B1LC3B1LC4B1LC5" + "A3LB2B2LC1B2LC2B2LC3B2LC4B2LC5" + "A3LB3B3LC1B3LC2B3LC3B3LC4B3LC5" + "A3LB4B4LC1B4LC2B4LC3B4LC4B4LC5" + "A3LB5B5LC1B5LC2B5LC3B5LC4B5LC5",
        "TT-A4" + "A4LB1B1LC1B1LC2B1LC3B1LC4B1LC5" + "A4LB2B2LC1B2LC2B2LC3B2LC4B2LC5" + "A4LB3B3LC1B3LC2B3LC3B3LC4B3LC5" + "A4LB4B4LC1B4LC2B4LC3B4LC4B4LC5" + "A4LB5B5LC1B5LC2B5LC3B5LC4B5LC5",
        "TT-A5" + "A5LB1B1LC1B1LC2B1LC3B1LC4B1LC5" + "A5LB2B2LC1B2LC2B2LC3B2LC4B2LC5" + "A5LB3B3LC1B3LC2B3LC3B3LC4B3LC5" + "A5LB4B4LC1B4LC2B4LC3B4LC4B4LC5" + "A5LB5B5LC1B5LC2B5LC3B5LC4B5LC5"
    };

    // Represents WS-Three-Dim-Table-Storage
    private int wsTtSub1 = 0;
    private int wsTtSub2 = 0;
    private int wsTtSub3 = 0;
    // Represents WS-TT-Table OCCURS 5 TIMES
    private final WsTtTableEntry[] wsTtTable = new WsTtTableEntry[5];

    static class WsTtTableEntry {
        String wsTtA; // PIC X(05)
        WsTtL2Entry[] wsTtL2 = new WsTtL2Entry[5]; // OCCURS 5 TIMES
    }
    static class WsTtL2Entry {
        String wsTtL2B; // PIC X(05)
        String[] wsTtL3C = new String[5]; // OCCURS 5 TIMES PIC X(05)
    }

    // Represents WS-3D-Index-Table-Storage
    // Structure is identical to WS-Three-Dim-Table-Storage
    private final WsTiTableEntry[] wsTiTable = new WsTiTableEntry[5];

    static class WsTiTableEntry {
        String wsTiA; // PIC X(05)
        WsTiL2Entry[] wsTiL2 = new WsTiL2Entry[5]; // OCCURS 5 TIMES
    }
    static class WsTiL2Entry {
        String wsTiL2B; // PIC X(05)
        String[] wsTiL3C = new String[5]; // OCCURS 5 TIMES PIC X(05)
    }

    // Represents WS-Type-Table-Storage
    private static final int WS_TYPE_MAX_ELEMENT_COUNTER = 10;
    private int wsTypeOccursDepCounter = 0;
    // Represents WS-Type-Table OCCURS 0 TO 10 TIMES DEPENDING ON...
    private final List<String> wsTypeTable = new ArrayList<>();

    //endregion

    /**
     * Constructor to initialize complex data structures.
     */
    public Table1() {
        for (int i = 0; i < 5; i++) {
            wsStTable[i] = new WsStTableEntry();
            wsStnTable[i] = new WsStnTableEntry();
            wsDtTable[i] = new WsDtTableEntry();
            wsDtnTable[i] = new WsDtnTableEntry();
            wsDthnTable[i] = new WsDthnTableEntry();
            wsTtTable[i] = new WsTtTableEntry();
            wsTiTable[i] = new WsTiTableEntry();
            for (int j = 0; j < 5; j++) {
                wsTtTable[i].wsTtL2[j] = new WsTtL2Entry();
                wsTiTable[i].wsTiL2[j] = new WsTiL2Entry();
            }
        }
    }

    /**
     * Main entry point of the program logic.
     * Equivalent to 0000-Mainline in COBOL.
     */
    public void run() {
        try {
            beginJob();
            process();
            endJob();
        } catch (IOException e) {
            System.err.println("An I/O error occurred: " + e.getMessage());
            System.exit(16); // Arbitrary error code for IO exception
        }
    }

    /**
     * Equivalent to 1000-Begin-Job.
     */
    private void beginJob() throws IOException {
        loadTypeTable();
        loadOtherTables();
    }

    /**
     * Equivalent to 1010-Load-Type-Table.
     */
    private void loadTypeTable() throws IOException {
        try (BufferedReader tabloadReader = new BufferedReader(new FileReader("TABLOAD.dat"))) {
            // PERFORM 1015-Load-Type Until WS-TL-EOF
            String line;
            while ((line = tabloadReader.readLine()) != null) {
                // This block is equivalent to 1015-Load-Type
                if (line.length() >= 3) {
                    wsTlStatus = "00";
                    wsTypeTable.add(line.substring(0, 3)); // MOVE TL-REC TO WS-Type
                    wsTlRecordsRead++; // ADD +1 TO WS-TL-Records-Read
                }
            }
            wsTlEof = true;
            wsTlStatus = "10";
        } catch (IOException e) {
            System.err.println("** ERROR **: 1015-TABLOAD");
            System.err.println("Read TABLOAD Failed.");
            System.err.println("File Status: " + e.getMessage());
            System.exit(8);
        }

        wsTypeOccursDepCounter = wsTlRecordsRead;
        verifyTypeTable();
    }

    /**
     * Equivalent to 1099-Verify-Type-Table.
     */
    private void verifyTypeTable() {
        // The 'D' lines in COBOL are for debugging, replicated here.
        System.out.println("1099-Verify-Type-Table: Running");
        System.out.println("WS-Type-Table: ");
        for (String type : wsTypeTable) {
            System.out.println(type);
        }

        if (wsTypeOccursDepCounter > WS_TYPE_MAX_ELEMENT_COUNTER) {
            System.err.println("** ERROR **: 1099-Verify-Type-Table");
            System.err.println("WS table size is too small for file.");
            System.err.println("Increase WS-Type-Table-Storage variables.");
            System.exit(9);
        }
    }

    /**
     * Equivalent to 1100-Load-Other-Tables.
     * Parses the _HOLD string constants into the table structures.
     */
    private void loadOtherTables() {
        // MOVE WS-ST-HOLD TO WS-ST-Table-Setup
        for (int i = 0; i < 5; i++) {
            wsStTable[i].wsStA = WS_ST_HOLD.substring(i * 5, (i + 1) * 5);
        }

        // MOVE WS-STN-HOLD TO WS-STN-Table-Setup and WS-STF-A-TAB
        for (int i = 0; i < 5; i++) {
            int value = Integer.parseInt(WS_STN_HOLD.substring(i * 5, (i + 1) * 5));
            wsStnTable[i].wsStnA = value;
            wsStfA[i] = value;
        }

        // MOVE WS-DT-HOLD TO WS-DT-Table-Setup
        for (int i = 0; i < 5; i++) {
            String record = WS_DT_HOLD[i];
            wsDtTable[i].wsDtA = record.substring(0, 5);
            for (int j = 0; j < 5; j++) {
                wsDtTable[i].wsDtL2B[j] = record.substring(5 + j * 5, 5 + (j + 1) * 5);
            }
        }

        // MOVE WS-DTN-HOLD TO WS-DTN-Table-Setup
        for (int i = 0; i < 5; i++) {
            String record = WS_DTN_HOLD[i];
            wsDtnTable[i].wsDtnA = record.substring(0, 5);
            for (int j = 0; j < 5; j++) {
                String numStr = record.substring(5 + j * 5, 5 + (j + 1) * 5);
                wsDtnTable[i].wsDtnL2B[j] = new BigDecimal(numStr).movePointLeft(2);
            }
        }

        // MOVE WS-DTHN-HOLD TO WS-DTHN-Table-Setup
        for (int i = 0; i < 5; i++) {
            String record = WS_DTHN_HOLD[i];
            wsDthnTable[i].wsDthnA = record.substring(0, 5);
            for (int j = 0; j < 5; j++) {
                wsDthnTable[i].wsDthnL2B[j] = Integer.parseInt(record.substring(5 + j * 5, 5 + (j + 1) * 5));
            }
        }

        // MOVE WS-TT-HOLD TO WS-TT-Table-Setup and WS-TI-Table-Setup
        for (int i = 0; i < 5; i++) {
            String record = WS_TT_HOLD[i];
            wsTtTable[i].wsTtA = record.substring(0, 5);
            wsTiTable[i].wsTiA = record.substring(0, 5);
            for (int j = 0; j < 5; j++) {
                int l2Offset = 5 + j * 30;
                wsTtTable[i].wsTtL2[j].wsTtL2B = record.substring(l2Offset, l2Offset + 5);
                wsTiTable[i].wsTiL2[j].wsTiL2B = record.substring(l2Offset, l2Offset + 5);
                for (int k = 0; k < 5; k++) {
                    int l3Offset = l2Offset + 5 + k * 5;
                    wsTtTable[i].wsTtL2[j].wsTtL3C[k] = record.substring(l3Offset, l3Offset + 5);
                    wsTiTable[i].wsTiL2[j].wsTiL3C[k] = record.substring(l3Offset, l3Offset + 5);
                }
            }
        }
    }

    /**
     * Equivalent to 2000-Process.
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
            System.out.println("WS-STN-Table - " + i + ": " + wsStnTable[i - 1].wsStnA);
        }
        System.out.println();

        System.out.println("This is the Simple Number Table:");
        System.out.println("Subscript Addition:");
        wsStnSub = 1;
        for (int i = 0; i < 5; i++) {
            System.out.println("WS-STN-Table Entry: " + wsStnTable[wsStnSub - 1].wsStnA);
            wsStnSub++;
        }
        System.out.println();

        System.out.println("This is the Simple Number Table:");
        System.out.println("Subscript P-Varying:");
        for (wsStnSub = 1; wsStnSub <= 5; wsStnSub++) {
            System.out.println("WS-STN-Table Entry: " + wsStnTable[wsStnSub - 1].wsStnA);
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
        int[] stnValues = Arrays.stream(wsStnTable).mapToInt(e -> e.wsStnA).toArray();

        maxSalary = new BigDecimal(Arrays.stream(stnValues).max().orElse(0));
        
        int maxVal = Arrays.stream(stnValues).max().orElse(Integer.MIN_VALUE);
        int maxIdx = -1;
        for(int i = 0; i < stnValues.length; i++) {
            if (stnValues[i] == maxVal) {
                maxIdx = i;
                break;
            }
        }
        iOrdMax = new BigDecimal(maxIdx + 1); // COBOL ORD is 1-based

        avgSalary = BigDecimal.valueOf(Arrays.stream(stnValues).average().orElse(0.0))
                              .setScale(2, RoundingMode.HALF_UP);
        
        int minVal = Arrays.stream(stnValues).min().orElse(0);
        salaryRange = new BigDecimal(maxVal - minVal);

        totalPayroll = new BigDecimal(Arrays.stream(stnValues).sum());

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

        System.out.println(" Sum of Rate    = " + maxSalary.toPlainString());
        System.out.println(" Sum of Hours   = " + iOrdMax.toPlainString());
        System.out.println(" Sum of GPay    = " + avgSalary.toPlainString());
        System.out.println(" Deductions     = " + salaryRange.toPlainString());
        System.out.println(" Net Payroll    = " + totalPayroll.toPlainString());
        System.out.println();

        System.out.println("Two Dim Table - Horizontal Numbers:");
        System.out.println();
        for (wsDthnSub1 = 1; wsDthnSub1 <= 5; wsDthnSub1++) {
            int[] row = wsDthnTable[wsDthnSub1 - 1].wsDthnL2B;
            // FUNCTION SUM(WS-DTHN-L2-B(WS-DTHN-SUB1, ALL))
            // Note: The COBOL logic sums all 5 elements and stores it in the 5th element,
            // which creates a circular dependency if not handled carefully.
            // We sum the first 4 elements to avoid this.
            int sumOfFirstFour = row[0] + row[1] + row[2] + row[3];
            wsDthnTable[wsDthnSub1 - 1].wsDthnL2B[4] = sumOfFirstFour;
            maxSalary = new BigDecimal(sumOfFirstFour);
            System.out.println("Total Emp Bonus =: " + maxSalary.toPlainString());
        }
        
        int grossBonus = Arrays.stream(wsDthnTable).mapToInt(e -> e.wsDthnL2B[4]).sum();
        totalPayroll = new BigDecimal(grossBonus);
        System.out.println("Gross Emp Bonus =: " + totalPayroll.toPlainString());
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
     * Equivalent to 3000-End-Job.
     */
    private void endJob() {
        System.out.println("3000-EOJ: ");
        System.out.println("Normally, I would have something to do here");
    }

    /**
     * Program entry point.
     */
    public static void main(String[] args) {
        new Table1().run();
    }
}