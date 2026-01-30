package com.converted.cobol;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Arrays;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.stream.IntStream;

/**
 * Converted from: TABLE2
 * Description: Program to test loading and processing tables.
 */
public class Table2 {

    // CÓDIGO COBOL: 01 WS-Function-Storage.
    private BigDecimal maxSalary;
    private BigDecimal iOrdMax;
    private BigDecimal avgSalary;
    private BigDecimal salaryRange;
    private BigDecimal totalPayroll;

    // CÓDIGO COBOL: 01 WS-ST-HOLD.
    private static final String WS_ST_HOLD = "ST-A1ST-A2ST-A3ST-A4ST-A5";

    // CÓDIGO COBOL: 01 WS-Simple-Table-Storage.
    private String[] wsStTable = new String[5];

    // CÓDIGO COBOL: 01 WS-STN-HOLD.
    private static final String WS_STN_HOLD = "0001000020000300004000050";

    // CÓDIGO COBOL: 01 WS-Simple-Num-Table-Storage.
    private int[] wsStnA = new int[5];

    // CÓDIGO COBOL: 01 WS-STF-A-TAB.
    private int[] wsStfA = new int[5];

    // CÓDIGO COBOL: 01 WS-DT-HOLD.
    private static final String WS_DT_HOLD =
            "DT-A1DTL11DTL12DTL13DTL14DTL15" +
            "DT-A2DTL21DTL22DTL23DTL24DTL25" +
            "DT-A3DTL31DTL32DTL33DTL34DTL35" +
            "DT-A4DTL41DTL42DTL43DTL44DTL45" +
            "DT-A5DTL51DTL52DTL53DTL54DTL55";

    // CÓDIGO COBOL: 01 WS-Two-Dim-Table-Storage.
    static class WsDtTableEntry {
        String wsDtA; // PIC X(05)
        String[] wsDtL2B = new String[5]; // PIC X(05) OCCURS 5
    }
    private WsDtTableEntry[] wsDtTable = new WsDtTableEntry[5];

    // CÓDIGO COBOL: 01 WS-DTN-HOLD.
    private static final String WS_DTN_HOLD =
            "DT-A10100004000000000000000000" +
            "DT-A20120004000000000000000000" +
            "DT-A30150003000000000000000000" +
            "DT-A40100002000000000000000000" +
            "DT-A50120002000000000000000000";

    // CÓDIGO COBOL: 01 WS-Two-Dim-Num-Table-Storage.
    static class WsDtnTableEntry {
        String wsDtnA; // PIC X(05)
        BigDecimal[] wsDtnL2B = new BigDecimal[5]; // PIC S999v99 OCCURS 5
    }
    private WsDtnTableEntry[] wsDtnTable = new WsDtnTableEntry[5];

    // CÓDIGO COBOL: 01 WS-DTHN-HOLD.
    private static final String WS_DTHN_HOLD =
            "DT-H10010000100001000010000000" +
            "DT-H20020000000003000010000000" +
            "DT-H30050000500005000050000000" +
            "DT-H40025000210002300027000000" +
            "DT-H50011000120001300014000000";

    // CÓDIGO COBOL: 01 WS-Two-Dim-HNum-Table-Storage.
    static class WsDthnTableEntry {
        String wsDthnA; // PIC X(05)
        int[] wsDthnL2B = new int[5]; // PIC S99999 OCCURS 5
    }
    private WsDthnTableEntry[] wsDthnTable = new WsDthnTableEntry[5];

    // CÓDIGO COBOL: 01 WS-3D-HOLD.
    private static final String WS_3D_HOLD =
            "3D-A1A1LB10010000100001000010000000A1LB20020000200002000020000000A1LB30030000300003000030000000A1LB40040000400004000040000000A1LB50050000500005000050000000" +
            "3D-A2A2LB10010000100001000010000000A2LB20020000200002000020000000A2LB30030000300003000030000000A2LB40040000400004000040000000A2LB50050000500005000050000000" +
            "3D-A3A3LB10010000100001000010000000A3LB20020000200002000020000000A3LB30030000300003000030000000A3LB40040000400004000040000000A3LB50050000500005000050000000" +
            "3D-A4A4LB10010000100001000010000000A4LB20020000200002000020000000A4LB30030000300003000030000000A4LB40040000400004000040000000A4LB50050000500005000050000000" +
            "3D-A5A5LB10010000100001000010000000A5LB20020000200002000020000000A5LB30030000300003000030000000A5LB40040000400004000040000000A5LB50050000500005000050000000";

    // CÓDIGO COBOL: 01 WS-TT-HOLD.
    private static final String WS_TT_HOLD =
            "TT-A1A1LB1B1LC1B1LC2B1LC3B1LC4B1LC5A1LB2B2LC1B2LC2B2LC3B2LC4B2LC5A1LB3B3LC1B3LC2B3LC3B3LC4B3LC5A1LB4B4LC1B4LC2B4LC3B4LC4B4LC5A1LB5B5LC1B5LC2B5LC3B5LC4B5LC5" +
            "TT-A2A2LB1B1LC1B1LC2B1LC3B1LC4B1LC5A2LB2B2LC1B2LC2B2LC3B2LC4B2LC5A2LB3B3LC1B3LC2B3LC3B3LC4B3LC5A2LB4B4LC1B4LC2B4LC3B4LC4B4LC5A2LB5B5LC1B5LC2B5LC3B5LC4B5LC5" +
            "TT-A3A3LB1B1LC1B1LC2B1LC3B1LC4B1LC5A3LB2B2LC1B2LC2B2LC3B2LC4B2LC5A3LB3B3LC1B3LC2B3LC3B3LC4B3LC5A3LB4B4LC1B4LC2B4LC3B4LC4B4LC5A3LB5B5LC1B5LC2B5LC3B5LC4B5LC5" +
            "TT-A4A4LB1B1LC1B1LC2B1LC3B1LC4B1LC5A4LB2B2LC1B2LC2B2B2LC3B2LC4B2LC5A4LB3B3LC1B3LC2B3LC3B3LC4B3LC5A4LB4B4LC1B4LC2B4LC3B4LC4B4LC5A4LB5B5LC1B5LC2B5LC3B5LC4B5LC5" +
            "TT-A5A5LB1B1LC1B1LC2B1LC3B1LC4B1LC5A5LB2B2LC1B2LC2B2LC3B2LC4B2LC5A5LB3B3LC1B3LC2B3LC3B3LC4B3LC5A5LB4B4LC1B4LC2B4LC3B4LC4B4LC5A5LB5B5LC1B5LC2B5LC3B5LC4B5LC5";

    // CÓDIGO COBOL: 01 WS-Three-Dim-Table-Storage.
    static class WsTtTableEntry {
        String wsTtA; // PIC X(05)
        WsTtL2Entry[] wsTtL2 = new WsTtL2Entry[5];
    }
    static class WsTtL2Entry {
        String wsTtL2B; // PIC X(05)
        String[] wsTtL3C = new String[5]; // PIC X(05) OCCURS 5
    }
    private WsTtTableEntry[] wsTtTable = new WsTtTableEntry[5];

    // CÓDIGO COBOL: 01 WS-3D-Index-Table-Storage.
    static class Ws3dTableEntry {
        String ws3dA; // PIC X(05)
        Ws3dL2Entry[] ws3dL2 = new Ws3dL2Entry[5];
    }
    static class Ws3dL2Entry {
        String ws3dL2B; // PIC X(05)
        int[] ws3dL3C = new int[5]; // PIC 9(05) OCCURS 5
    }
    private Ws3dTableEntry[] ws3dTable = new Ws3dTableEntry[5];

    // CÓDIGO COBOL: 01 WS-Company-Storage.
    private long wsRegionTotal;
    private long wsDivisionTotal;
    private long wsCompanyTotal;

    public Table2() {
        // Initialize arrays of objects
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
        loadOtherTables();
    }

    /**
     * Equivalent to 1100-Load-Other-Tables.
     */
    private void loadOtherTables() {
        // MOVE WS-ST-HOLD TO WS-ST-Table-Setup.
        for (int i = 0; i < 5; i++) {
            wsStTable[i] = WS_ST_HOLD.substring(i * 5, (i + 1) * 5);
        }

        // MOVE WS-DT-HOLD TO WS-DT-Table-Setup.
        int offset = 0;
        for (int i = 0; i < 5; i++) {
            wsDtTable[i].wsDtA = WS_DT_HOLD.substring(offset, offset + 5);
            offset += 5;
            for (int j = 0; j < 5; j++) {
                wsDtTable[i].wsDtL2B[j] = WS_DT_HOLD.substring(offset, offset + 5);
                offset += 5;
            }
        }

        // MOVE WS-TT-HOLD TO WS-TT-Table-Setup.
        offset = 0;
        for (int i = 0; i < 5; i++) {
            wsTtTable[i].wsTtA = WS_TT_HOLD.substring(offset, offset + 5);
            offset += 5;
            for (int j = 0; j < 5; j++) {
                wsTtTable[i].wsTtL2[j].wsTtL2B = WS_TT_HOLD.substring(offset, offset + 5);
                offset += 5;
                for (int k = 0; k < 5; k++) {
                    wsTtTable[i].wsTtL2[j].wsTtL3C[k] = WS_TT_HOLD.substring(offset, offset + 5);
                    offset += 5;
                }
            }
        }

        // MOVE WS-3D-HOLD TO WS-3D-Table-Setup.
        load3dTable();

        // MOVE WS-STN-HOLD TO WS-STN-Table-Setup.
        for (int i = 0; i < 5; i++) {
            wsStnA[i] = Integer.parseInt(WS_STN_HOLD.substring(i * 5, (i + 1) * 5));
        }

        // MOVE WS-STN-HOLD TO WS-STF-A-TAB.
        for (int i = 0; i < 5; i++) {
            wsStfA[i] = Integer.parseInt(WS_STN_HOLD.substring(i * 5, (i + 1) * 5));
        }

        // MOVE WS-DTN-HOLD TO WS-DTN-Table-Setup.
        offset = 0;
        for (int i = 0; i < 5; i++) {
            wsDtnTable[i].wsDtnA = WS_DTN_HOLD.substring(offset, offset + 5);
            offset += 5;
            for (int j = 0; j < 5; j++) {
                String numStr = WS_DTN_HOLD.substring(offset, offset + 5);
                wsDtnTable[i].wsDtnL2B[j] = new BigDecimal(numStr).movePointLeft(2);
                offset += 5;
            }
        }

        // MOVE WS-DTHN-HOLD TO WS-DTHN-Table-Setup.
        offset = 0;
        for (int i = 0; i < 5; i++) {
            wsDthnTable[i].wsDthnA = WS_DTHN_HOLD.substring(offset, offset + 5);
            offset += 5;
            for (int j = 0; j < 5; j++) {
                wsDthnTable[i].wsDthnL2B[j] = Integer.parseInt(WS_DTHN_HOLD.substring(offset, offset + 5));
                offset += 5;
            }
        }
    }

    /**
     * Helper to load the 3D table, used by loadOtherTables and process.
     */
    private void load3dTable() {
        int offset = 0;
        for (int i = 0; i < 5; i++) { // Division
            ws3dTable[i].ws3dA = WS_3D_HOLD.substring(offset, offset + 5);
            offset += 5;
            for (int j = 0; j < 5; j++) { // Region
                ws3dTable[i].ws3dL2[j].ws3dL2B = WS_3D_HOLD.substring(offset, offset + 5);
                offset += 5;
                String salesData = WS_3D_HOLD.substring(offset, offset + 25);
                offset += 25;
                for (int k = 0; k < 5; k++) { // Sales numbers
                    ws3dTable[i].ws3dL2[j].ws3dL3C[k] = Integer.parseInt(salesData.substring(k * 5, (k + 1) * 5));
                }
            }
        }
    }

    /**
     * Equivalent to 2000-Process.
     */
    private void process() {
        // Now, let's play with functions
        OptionalInt maxVal = Arrays.stream(wsStnA).max();
        maxSalary = maxVal.isPresent() ? new BigDecimal(maxVal.getAsInt()) : BigDecimal.ZERO;

        int maxIndex = IntStream.range(0, wsStnA.length)
                .reduce((i, j) -> wsStnA[i] > wsStnA[j] ? i : j)
                .orElse(-1);
        iOrdMax = new BigDecimal(maxIndex + 1); // COBOL is 1-based

        OptionalDouble avgVal = Arrays.stream(wsStnA).average();
        avgSalary = avgVal.isPresent() ? BigDecimal.valueOf(avgVal.getAsDouble()) : BigDecimal.ZERO;

        OptionalInt minVal = Arrays.stream(wsStnA).min();
        salaryRange = (maxVal.isPresent() && minVal.isPresent()) ? new BigDecimal(maxVal.getAsInt() - minVal.getAsInt()) : BigDecimal.ZERO;

        totalPayroll = new BigDecimal(Arrays.stream(wsStnA).sum());

        System.out.println(" Max-Salary    = " + maxSalary);
        System.out.println(" I             = " + iOrdMax);
        System.out.println(" Avg-Salary    = " + avgSalary.setScale(2, RoundingMode.HALF_UP));
        System.out.println(" Salary-Range  = " + salaryRange);
        System.out.println(" Total-Payroll = " + totalPayroll);
        System.out.println();

        System.out.println("Two Dim Table - Calc Gross Pay:");
        System.out.println("Subscript P-Varying:");
        // PERFORM VARYING WS-DTN-SUB1 FROM 1 BY 1 UNTIL WS-DTN-SUB1 > 5
        for (int i = 0; i < 5; i++) {
            // COMPUTE WS-DTN-L2-B(i, 3) = WS-DTN-L2-B(i, 1) * WS-DTN-L2-B(i, 2)
            wsDtnTable[i].wsDtnL2B[2] = wsDtnTable[i].wsDtnL2B[0].multiply(wsDtnTable[i].wsDtnL2B[1]);
            System.out.println("      Gross Pay =: " + wsDtnTable[i].wsDtnL2B[2]);

            // COMPUTE WS-DTN-L2-B(i, 4) = WS-DTN-L2-B(i, 3) * .05
            wsDtnTable[i].wsDtnL2B[3] = wsDtnTable[i].wsDtnL2B[2].multiply(new BigDecimal("0.05"));
            System.out.println("      Deduction =: " + wsDtnTable[i].wsDtnL2B[3]);

            // COMPUTE WS-DTN-L2-B(i, 5) = WS-DTN-L2-B(i, 3) - WS-DTN-L2-B(i, 4)
            wsDtnTable[i].wsDtnL2B[4] = wsDtnTable[i].wsDtnL2B[2].subtract(wsDtnTable[i].wsDtnL2B[3]);
            System.out.println("        Net Pay =: " + wsDtnTable[i].wsDtnL2B[4]);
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
        // PERFORM VARYING WS-DTHN-SUB1 FROM 1 BY 1 UNTIL WS-DTHN-SUB1 > 5
        for (int i = 0; i < 5; i++) {
            // COMPUTE WS-DTHN-L2-B(i, 5) = FUNCTION SUM(WS-DTHN-L2-B(i, ALL))
            wsDthnTable[i].wsDthnL2B[4] = Arrays.stream(wsDthnTable[i].wsDthnL2B).sum();
            maxSalary = new BigDecimal(wsDthnTable[i].wsDthnL2B[4]);
            System.out.println("Total Emp Bonus =: " + maxSalary);
        }
        totalPayroll = BigDecimal.valueOf(Arrays.stream(wsDthnTable).mapToLong(e -> e.wsDthnL2B[4]).sum());
        System.out.println("Gross Emp Bonus =: " + totalPayroll);
        System.out.println();

        // The 3D table represents a company with 5 Divisions and
        // within those are 5 Regions with data for each region.
        // Step 1: Sum the 4 numbers from each region and put that total in spot 5.
        // PERFORM VARYING WS-3D1-IDX FROM 1 BY 1 UNTIL WS-3D1-IDX > 5
        for (int i = 0; i < 5; i++) {
            // PERFORM VARYING WS-3D2-IDX FROM 1 BY 1 UNTIL WS-3D2-IDX > 5
            for (int j = 0; j < 5; j++) {
                // COMPUTE WS-3D-L3-C(i, j, 5) = FUNCTION SUM(WS-3D-L3-C(i, j, ALL))
                ws3dTable[i].ws3dL2[j].ws3dL3C[4] = Arrays.stream(ws3dTable[i].ws3dL2[j].ws3dL3C).sum();
                System.out.println("Region within Division Total: " + ws3dTable[i].ws3dL2[j].ws3dL3C[4]);
            }
        }

        // Calculating for Division
        // PERFORM VARYING WS-3D1-IDX FROM 1 BY 1 UNTIL WS-3D1-IDX > 5
        for (int i = 0; i < 5; i++) {
            // COMPUTE WS-Division-Total = FUNCTION SUM(WS-3D-L3-C(i, ALL, 5))
            wsDivisionTotal = Arrays.stream(ws3dTable[i].ws3dL2).mapToLong(l2 -> l2.ws3dL3C[4]).sum();
            System.out.println("Division within Company Total: " + wsDivisionTotal);
        }
        System.out.println();

        // Calculate for company
        // COMPUTE WS-Company-Total = FUNCTION SUM(WS-3D-L3-C(ALL, ALL, 5))
        wsCompanyTotal = Arrays.stream(ws3dTable)
                .flatMap(t -> Arrays.stream(t.ws3dL2))
                .mapToLong(l2 -> l2.ws3dL3C[4])
                .sum();
        System.out.println("Company Total: " + wsCompanyTotal);

        // Okay, Calculating is fine.
        // Now, can we calculate and print subtotals in one go.
        // Start from scratch:
        System.out.println();
        System.out.println();
        System.out.println();

        // MOVE WS-3D-HOLD TO WS-3D-Table-Setup.
        load3dTable();
        // INITIALIZE WS-Region-Total, WS-Division-Total, WS-Company-Total.
        wsRegionTotal = 0;
        wsDivisionTotal = 0;
        wsCompanyTotal = 0;

        // PERFORM VARYING WS-3D1-IDX FROM 1 BY 1 UNTIL WS-3D1-IDX > 5
        for (int i = 0; i < 5; i++) {
            // PERFORM VARYING WS-3D2-IDX FROM 1 BY 1 UNTIL WS-3D2-IDX > 5
            for (int j = 0; j < 5; j++) {
                ws3dTable[i].ws3dL2[j].ws3dL3C[4] = Arrays.stream(ws3dTable[i].ws3dL2[j].ws3dL3C).sum();
                System.out.println("Total for Region: " + ws3dTable[i].ws3dL2[j].ws3dL2B + " is " + ws3dTable[i].ws3dL2[j].ws3dL3C[4]);
            }
            wsDivisionTotal = Arrays.stream(ws3dTable[i].ws3dL2).mapToLong(l2 -> l2.ws3dL3C[4]).sum();
            System.out.println("Total for Division: " + ws3dTable[i].ws3dA + " is " + wsDivisionTotal);
            System.out.println();
        }

        wsCompanyTotal = Arrays.stream(ws3dTable)
                .flatMap(t -> Arrays.stream(t.ws3dL2))
                .mapToLong(l2 -> l2.ws3dL3C[4])
                .sum();
        System.out.println();
        System.out.println("Company Total: " + wsCompanyTotal);

        // Show me the numbers for each region for the 4th term.
        System.out.println();
        System.out.println();
        System.out.println();

        // PERFORM VARYING WS-3D1-IDX FROM 1 BY 1 UNTIL WS-3D1-IDX > 5
        for (int i = 0; i < 5; i++) {
            // PERFORM VARYING WS-3D2-IDX FROM 1 BY 1 UNTIL WS-3D2-IDX > 5
            for (int j = 0; j < 5; j++) {
                System.out.println("Region " + ws3dTable[i].ws3dL2[j].ws3dL2B + " Total for the 4th Qtr is: " + ws3dTable[i].ws3dL2[j].ws3dL3C[3]);
            }
            // COMPUTE WS-Division-Total = FUNCTION SUM(WS-3D-L3-C(i, ALL, 4))
            wsDivisionTotal = Arrays.stream(ws3dTable[i].ws3dL2).mapToLong(l2 -> l2.ws3dL3C[3]).sum();
            System.out.println("Division " + ws3dTable[i].ws3dA + " Total for 4th Qtr is: " + wsDivisionTotal);
            System.out.println();
        }

        // COMPUTE WS-Company-Total = FUNCTION SUM(WS-3D-L3-C(ALL, ALL, 4))
        wsCompanyTotal = Arrays.stream(ws3dTable)
                .flatMap(t -> Arrays.stream(t.ws3dL2))
                .mapToLong(l2 -> l2.ws3dL3C[3])
                .sum();
        System.out.println();
        System.out.println("Company Total for 4th Qtr is: " + wsCompanyTotal);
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
     * @param args Command line arguments (not used).
     */
    public static void main(String[] args) {
        new Table2().run();
    }
}