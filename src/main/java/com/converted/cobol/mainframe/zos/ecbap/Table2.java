package com.converted.cobol.mainframe.zos.ecbap;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Arrays;
import java.util.Comparator;
import java.util.OptionalDouble;
import java.util.stream.IntStream;

/**
 * Converted from: TABLE2
 * Description: Program to test loading and processing tables.
 */
public class Table2 {

    // COBOL: WS-Function-Storage
    private BigDecimal maxSalary;
    private BigDecimal iOrdMax;
    private BigDecimal avgSalary;
    private BigDecimal salaryRange;
    private BigDecimal totalPayroll;

    // COBOL: WS-ST-HOLD
    private static final String WS_ST_HOLD = "ST-A1ST-A2ST-A3ST-A4ST-A5";

    // COBOL: WS-Simple-Table-Storage
    private WsStTableSetup wsStTableSetup;

    // COBOL: WS-STN-HOLD
    private static final String WS_STN_HOLD = "0001000020000300004000050";

    // COBOL: WS-Simple-Num-Table-Storage
    private WsStnTableSetup wsStnTableSetup;

    // COBOL: WS-STF-A-TAB
    private int[] wsStfATab;

    // COBOL: WS-DT-HOLD
    private static final String[] WS_DT_HOLD = {
        "DT-A1DTL11DTL12DTL13DTL14DTL15",
        "DT-A2DTL21DTL22DTL23DTL24DTL25",
        "DT-A3DTL31DTL32DTL33DTL34DTL35",
        "DT-A4DTL41DTL42DTL43DTL44DTL45",
        "DT-A5DTL51DTL52DTL53DTL54DTL55"
    };

    // COBOL: WS-Two-Dim-Table-Storage
    private WsDtTableSetup wsDtTableSetup;

    // COBOL: WS-DTN-HOLD
    private static final String[] WS_DTN_HOLD = {
        "DT-A10100004000000000000000000",
        "DT-A20120004000000000000000000",
        "DT-A30150003000000000000000000",
        "DT-A40100002000000000000000000",
        "DT-A50120002000000000000000000"
    };

    // COBOL: WS-Two-Dim-Num-Table-Storage
    private WsDtnTableSetup wsDtnTableSetup;

    // COBOL: WS-DTHN-HOLD
    private static final String[] WS_DTHN_HOLD = {
        "DT-H10010000100001000010000000",
        "DT-H20020000000003000010000000",
        "DT-H30050000500005000050000000",
        "DT-H40025000210002300027000000",
        "DT-H50011000120001300014000000"
    };

    // COBOL: WS-Two-Dim-HNum-Table-Storage
    private WsDthnTableSetup wsDthnTableSetup;

    // COBOL: WS-3D-HOLD
    private static final String[] WS_3D_HOLD = {
        "3D-A1A1LB10010000100001000010000000A1LB20020000200002000020000000A1LB30030000300003000030000000A1LB40040000400004000040000000A1LB50050000500005000050000000",
        "3D-A2A2LB10010000100001000010000000A2LB20020000200002000020000000A2LB30030000300003000030000000A2LB40040000400004000040000000A2LB50050000500005000050000000",
        "3D-A3A3LB10010000100001000010000000A3LB20020000200002000020000000A3LB30030000300003000030000000A3LB40040000400004000040000000A3LB50050000500005000050000000",
        "3D-A4A4LB10010000100001000010000000A4LB20020000200002000020000000A4LB30030000300003000030000000A4LB40040000400004000040000000A4LB50050000500005000050000000",
        "3D-A5A5LB10010000100001000010000000A5LB20020000200002000020000000A5LB30030000300003000030000000A5LB40040000400004000040000000A5LB50050000500005000050000000"
    };

    // COBOL: WS-TT-HOLD
    private static final String[] WS_TT_HOLD = {
        "TT-A1A1LB1B1LC1B1LC2B1LC3B1LC4B1LC5A1LB2B2LC1B2LC2B2LC3B2LC4B2LC5A1LB3B3LC1B3LC2B3LC3B3LC4B3LC5A1LB4B4LC1B4LC2B4LC3B4LC4B4LC5A1LB5B5LC1B5LC2B5LC3B5LC4B5LC5",
        "TT-A2A2LB1B1LC1B1LC2B1LC3B1LC4B1LC5A2LB2B2LC1B2LC2B2LC3B2LC4B2LC5A2LB3B3LC1B3LC2B3LC3B3LC4B3LC5A2LB4B4LC1B4LC2B4LC3B4LC4B4LC5A2LB5B5LC1B5LC2B5LC3B5LC4B5LC5",
        "TT-A3A3LB1B1LC1B1LC2B1LC3B1LC4B1LC5A3LB2B2LC1B2LC2B2LC3B2LC4B2LC5A3LB3B3LC1B3LC2B3LC3B3LC4B3LC5A3LB4B4LC1B4LC2B4LC3B4LC4B4LC5A3LB5B5LC1B5LC2B5LC3B5LC4B5LC5",
        "TT-A4A4LB1B1LC1B1LC2B1LC3B1LC4B1LC5A4LB2B2LC1B2LC2B2LC3B2LC4B2LC5A4LB3B3LC1B3LC2B3LC3B3LC4B3LC5A4LB4B4LC1B4LC2B4LC3B4LC4B4LC5A4LB5B5LC1B5LC2B5LC3B5LC4B5LC5",
        "TT-A5A5LB1B1LC1B1LC2B1LC3B1LC4B1LC5A5LB2B2LC1B2LC2B2LC3B2LC4B2LC5A5LB3B3LC1B3LC2B3LC3B3LC4B3LC5A5LB4B4LC1B4LC2B4LC3B4LC4B4LC5A5LB5B5LC1B5LC2B5LC3B5LC4B5LC5"
    };

    // COBOL: WS-Three-Dim-Table-Storage
    private WsTtTableSetup wsTtTableSetup;

    // COBOL: WS-3D-Index-Table-Storage
    private Ws3dTableSetup ws3dTableSetup;

    // COBOL: WS-Company-Storage
    private long wsRegionTotal;
    private long wsDivisionTotal;
    private long wsCompanyTotal;

    // Data Structures
    // COBOL: WS-ST-Table-Setup
    static class WsStTableSetup {
        String[] wsStTable = new String[5];
    }

    // COBOL: WS-STN-Table-Setup
    static class WsStnTableSetup {
        int[] wsStnTable = new int[5];
    }

    // COBOL: WS-DT-Table-Setup
    static class WsDtTableSetup {
        WsDtTable[] wsDtTable = new WsDtTable[5];
        public WsDtTableSetup() {
            for (int i = 0; i < 5; i++) wsDtTable[i] = new WsDtTable();
        }
    }
    static class WsDtTable {
        String wsDtA;
        String[] wsDtL2 = new String[5];
    }

    // COBOL: WS-DTN-Table-Setup
    static class WsDtnTableSetup {
        WsDtnTable[] wsDtnTable = new WsDtnTable[5];
        public WsDtnTableSetup() {
            for (int i = 0; i < 5; i++) wsDtnTable[i] = new WsDtnTable();
        }
    }
    static class WsDtnTable {
        String wsDtnA;
        BigDecimal[] wsDtnL2 = new BigDecimal[5];
    }

    // COBOL: WS-DTHN-Table-Setup
    static class WsDthnTableSetup {
        WsDthnTable[] wsDthnTable = new WsDthnTable[5];
        public WsDthnTableSetup() {
            for (int i = 0; i < 5; i++) wsDthnTable[i] = new WsDthnTable();
        }
    }
    static class WsDthnTable {
        String wsDthnA;
        int[] wsDthnL2 = new int[5];
    }

    // COBOL: WS-TT-Table-Setup
    static class WsTtTableSetup {
        WsTtTable[] wsTtTable = new WsTtTable[5];
        public WsTtTableSetup() {
            for (int i = 0; i < 5; i++) wsTtTable[i] = new WsTtTable();
        }
    }
    static class WsTtTable {
        String wsTtA;
        WsTtL2[] wsTtL2 = new WsTtL2[5];
        public WsTtTable() {
            for (int i = 0; i < 5; i++) wsTtL2[i] = new WsTtL2();
        }
    }
    static class WsTtL2 {
        String wsTtL2B;
        String[] wsTtL3 = new String[5];
    }

    // COBOL: WS-3D-Table-Setup
    static class Ws3dTableSetup {
        Ws3dTable[] ws3dTable = new Ws3dTable[5];
        public Ws3dTableSetup() {
            for (int i = 0; i < 5; i++) ws3dTable[i] = new Ws3dTable();
        }
    }
    static class Ws3dTable {
        String ws3dA;
        Ws3dL2[] ws3dL2 = new Ws3dL2[5];
        public Ws3dTable() {
            for (int i = 0; i < 5; i++) ws3dL2[i] = new Ws3dL2();
        }
    }
    static class Ws3dL2 {
        String ws3dL2B;
        int[] ws3dL3 = new int[5];
    }

    public Table2() {
        // Initialize data structures
        wsStTableSetup = new WsStTableSetup();
        wsStnTableSetup = new WsStnTableSetup();
        wsStfATab = new int[5];
        wsDtTableSetup = new WsDtTableSetup();
        wsDtnTableSetup = new WsDtnTableSetup();
        wsDthnTableSetup = new WsDthnTableSetup();
        wsTtTableSetup = new WsTtTableSetup();
        ws3dTableSetup = new Ws3dTableSetup();
    }

    /**
     * Main execution method, equivalent to COBOL's main procedure.
     */
    public void run() {
        // COBOL: PERFORM 1000-Begin-Job
        beginJob();
        // COBOL: PERFORM 2000-Process
        process();
        // COBOL: PERFORM 3000-End-Job
        endJob();
        // COBOL: GOBACK
    }

    /**
     * Corresponds to 1000-Begin-Job
     */
    private void beginJob() {
        // COBOL: PERFORM 1100-Load-Other-Tables
        loadOtherTables();
    }

    /**
     * Corresponds to 1100-Load-Other-Tables
     */
    private void loadOtherTables() {
        // COBOL: MOVE WS-ST-HOLD TO WS-ST-Table-Setup
        for (int i = 0; i < 5; i++) {
            wsStTableSetup.wsStTable[i] = WS_ST_HOLD.substring(i * 5, (i + 1) * 5);
        }

        // COBOL: MOVE WS-DT-HOLD TO WS-DT-Table-Setup
        for (int i = 0; i < 5; i++) {
            String record = WS_DT_HOLD[i];
            wsDtTableSetup.wsDtTable[i].wsDtA = record.substring(0, 5);
            for (int j = 0; j < 5; j++) {
                wsDtTableSetup.wsDtTable[i].wsDtL2[j] = record.substring(5 + j * 5, 5 + (j + 1) * 5);
            }
        }

        // COBOL: MOVE WS-TT-HOLD TO WS-TT-Table-Setup
        for (int i = 0; i < 5; i++) {
            String record = WS_TT_HOLD[i];
            wsTtTableSetup.wsTtTable[i].wsTtA = record.substring(0, 5);
            int offset = 5;
            for (int j = 0; j < 5; j++) {
                String l2Record = record.substring(offset, offset + 30);
                wsTtTableSetup.wsTtTable[i].wsTtL2[j].wsTtL2B = l2Record.substring(0, 5);
                for (int k = 0; k < 5; k++) {
                    wsTtTableSetup.wsTtTable[i].wsTtL2[j].wsTtL3[k] = l2Record.substring(5 + k * 5, 5 + (k + 1) * 5);
                }
                offset += 30;
            }
        }

        // COBOL: MOVE WS-3D-HOLD TO WS-3D-Table-Setup
        loadWs3dTableSetup();

        // COBOL: MOVE WS-STN-HOLD TO WS-STN-Table-Setup
        for (int i = 0; i < 5; i++) {
            wsStnTableSetup.wsStnTable[i] = Integer.parseInt(WS_STN_HOLD.substring(i * 5, (i + 1) * 5));
        }

        // COBOL: MOVE WS-STN-HOLD TO WS-STF-A-TAB
        for (int i = 0; i < 5; i++) {
            wsStfATab[i] = Integer.parseInt(WS_STN_HOLD.substring(i * 5, (i + 1) * 5));
        }

        // COBOL: MOVE WS-DTN-HOLD TO WS-DTN-Table-Setup
        for (int i = 0; i < 5; i++) {
            String record = WS_DTN_HOLD[i];
            wsDtnTableSetup.wsDtnTable[i].wsDtnA = record.substring(0, 5);
            for (int j = 0; j < 5; j++) {
                String numStr = record.substring(5 + j * 5, 5 + (j + 1) * 5);
                wsDtnTableSetup.wsDtnTable[i].wsDtnL2[j] = new BigDecimal(numStr).movePointLeft(2);
            }
        }

        // COBOL: MOVE WS-DTHN-HOLD TO WS-DTHN-Table-Setup
        for (int i = 0; i < 5; i++) {
            String record = WS_DTHN_HOLD[i];
            wsDthnTableSetup.wsDthnTable[i].wsDthnA = record.substring(0, 5);
            for (int j = 0; j < 5; j++) {
                String numStr = record.substring(5 + j * 5, 5 + (j + 1) * 5);
                wsDthnTableSetup.wsDthnTable[i].wsDthnL2[j] = Integer.parseInt(numStr);
            }
        }
    }

    private void loadWs3dTableSetup() {
        for (int i = 0; i < 5; i++) {
            String record = WS_3D_HOLD[i];
            ws3dTableSetup.ws3dTable[i].ws3dA = record.substring(0, 5);
            int offset = 5;
            for (int j = 0; j < 5; j++) {
                ws3dTableSetup.ws3dTable[i].ws3dL2[j].ws3dL2B = record.substring(offset, offset + 5);
                offset += 5;
                for (int k = 0; k < 5; k++) {
                    String numStr = record.substring(offset, offset + 5);
                    ws3dTableSetup.ws3dTable[i].ws3dL2[j].ws3dL3[k] = Integer.parseInt(numStr);
                    offset += 5;
                }
            }
        }
    }

    /**
     * Corresponds to 2000-Process
     */
    private void process() {
        // COBOL: Compute Max-Salary = Function Max(WS-STN-A(ALL))
        maxSalary = new BigDecimal(Arrays.stream(wsStnTableSetup.wsStnTable).max().orElse(0));
        // COBOL: Compute I-Ord-Max = Function Ord-Max(WS-STN-A(ALL))
        iOrdMax = new BigDecimal(findOrdMax(wsStnTableSetup.wsStnTable));
        // COBOL: Compute Avg-Salary = Function Mean(WS-STN-A(ALL))
        OptionalDouble avg = Arrays.stream(wsStnTableSetup.wsStnTable).average();
        avgSalary = BigDecimal.valueOf(avg.orElse(0.0)).setScale(2, RoundingMode.HALF_UP);
        // COBOL: Compute Salary-Range = Function Range(WS-STN-A(ALL))
        int minVal = Arrays.stream(wsStnTableSetup.wsStnTable).min().orElse(0);
        int maxVal = Arrays.stream(wsStnTableSetup.wsStnTable).max().orElse(0);
        salaryRange = new BigDecimal(maxVal - minVal);
        // COBOL: Compute Total-Payroll = Function Sum(WS-STN-A(ALL))
        totalPayroll = new BigDecimal(Arrays.stream(wsStnTableSetup.wsStnTable).sum());

        System.out.println(" Max-Salary    = " + maxSalary);
        System.out.println(" I             = " + iOrdMax);
        System.out.println(" Avg-Salary    = " + avgSalary);
        System.out.println(" Salary-Range  = " + salaryRange);
        System.out.println(" Total-Payroll = " + totalPayroll);
        System.out.println();

        System.out.println("Two Dim Table - Calc Gross Pay:");
        System.out.println("Subscript P-Varying:");
        // COBOL: PERFORM VARYING WS-DTN-SUB1 FROM 1 BY 1 UNTIL WS-DTN-SUB1 > 5
        for (int wsDtnSub1 = 0; wsDtnSub1 < 5; wsDtnSub1++) {
            BigDecimal rate = wsDtnTableSetup.wsDtnTable[wsDtnSub1].wsDtnL2[0];
            BigDecimal hours = wsDtnTableSetup.wsDtnTable[wsDtnSub1].wsDtnL2[1];
            
            // COBOL: COMPUTE WS-DTN-L2-B(WS-DTN-SUB1, 3) = ...
            BigDecimal grossPay = rate.multiply(hours).setScale(2, RoundingMode.HALF_UP);
            wsDtnTableSetup.wsDtnTable[wsDtnSub1].wsDtnL2[2] = grossPay;
            System.out.println("      Gross Pay =: " + grossPay);

            // COBOL: COMPUTE WS-DTN-L2-B(WS-DTN-SUB1, 4) = ...
            BigDecimal deduction = grossPay.multiply(new BigDecimal("0.05")).setScale(2, RoundingMode.HALF_UP);
            wsDtnTableSetup.wsDtnTable[wsDtnSub1].wsDtnL2[3] = deduction;
            System.out.println("      Deduction =: " + deduction);

            // COBOL: COMPUTE WS-DTN-L2-B(WS-DTN-SUB1, 5) = ...
            BigDecimal netPay = grossPay.subtract(deduction);
            wsDtnTableSetup.wsDtnTable[wsDtnSub1].wsDtnL2[4] = netPay;
            System.out.println("        Net Pay =: " + netPay);
        }
        System.out.println();

        // COBOL: Compute Max-Salary = Function Sum(WS-DTN-L2-B(ALL, 1))
        maxSalary = Arrays.stream(wsDtnTableSetup.wsDtnTable).map(t -> t.wsDtnL2[0]).reduce(BigDecimal.ZERO, BigDecimal::add);
        // COBOL: Compute I-Ord-Max = Function Sum(WS-DTN-L2-B(ALL, 2))
        iOrdMax = Arrays.stream(wsDtnTableSetup.wsDtnTable).map(t -> t.wsDtnL2[1]).reduce(BigDecimal.ZERO, BigDecimal::add);
        // COBOL: Compute Avg-Salary = Function Sum(WS-DTN-L2-B(ALL, 3))
        avgSalary = Arrays.stream(wsDtnTableSetup.wsDtnTable).map(t -> t.wsDtnL2[2]).reduce(BigDecimal.ZERO, BigDecimal::add);
        // COBOL: Compute Salary-Range = Function Sum(WS-DTN-L2-B(ALL, 4))
        salaryRange = Arrays.stream(wsDtnTableSetup.wsDtnTable).map(t -> t.wsDtnL2[3]).reduce(BigDecimal.ZERO, BigDecimal::add);
        // COBOL: Compute Total-Payroll = Function Sum(WS-DTN-L2-B(ALL, 5))
        totalPayroll = Arrays.stream(wsDtnTableSetup.wsDtnTable).map(t -> t.wsDtnL2[4]).reduce(BigDecimal.ZERO, BigDecimal::add);

        System.out.println(" Sum of Rate    = " + maxSalary);
        System.out.println(" Sum of Hours   = " + iOrdMax);
        System.out.println(" Sum of GPay    = " + avgSalary);
        System.out.println(" Deductions     = " + salaryRange);
        System.out.println(" Net Payroll    = " + totalPayroll);
        System.out.println();

        System.out.println("Two Dim Table - Horizontal Numbers:");
        System.out.println();
        // COBOL: PERFORM VARYING WS-DTHN-SUB1 FROM 1 BY 1 UNTIL WS-DTHN-SUB1 > 5
        for (int wsDthnSub1 = 0; wsDthnSub1 < 5; wsDthnSub1++) {
            // COBOL: COMPUTE WS-DTHN-L2-B(WS-DTHN-SUB1, 5) = FUNCTION SUM(WS-DTHN-L2-B(WS-DTHN-SUB1, ALL))
            int sum = Arrays.stream(wsDthnTableSetup.wsDthnTable[wsDthnSub1].wsDthnL2).sum();
            wsDthnTableSetup.wsDthnTable[wsDthnSub1].wsDthnL2[4] = sum;
            maxSalary = new BigDecimal(sum);
            System.out.println("Total Emp Bonus =: " + maxSalary);
        }
        // COBOL: COMPUTE Total-Payroll = FUNCTION SUM(WS-DTHN-L2-B(ALL, 5))
        long grossBonus = Arrays.stream(wsDthnTableSetup.wsDthnTable).mapToLong(t -> t.wsDthnL2[4]).sum();
        totalPayroll = new BigDecimal(grossBonus);
        System.out.println("Gross Emp Bonus =: " + totalPayroll);
        System.out.println();

        // COBOL: PERFORM VARYING WS-3D1-IDX FROM 1 BY 1 UNTIL WS-3D1-IDX > 5
        for (int ws3d1Idx = 0; ws3d1Idx < 5; ws3d1Idx++) {
            // COBOL: PERFORM VARYING WS-3D2-IDX FROM 1 BY 1 UNTIL WS-3D2-IDX > 5
            for (int ws3d2Idx = 0; ws3d2Idx < 5; ws3d2Idx++) {
                // COBOL: COMPUTE WS-3D-L3-C(WS-3D1-IDX, WS-3D2-IDX, 5) = FUNCTION SUM(...)
                int sum = Arrays.stream(ws3dTableSetup.ws3dTable[ws3d1Idx].ws3dL2[ws3d2Idx].ws3dL3).sum();
                ws3dTableSetup.ws3dTable[ws3d1Idx].ws3dL2[ws3d2Idx].ws3dL3[4] = sum;
                System.out.println("Region within Division Total: " + sum);
            }
        }

        // COBOL: PERFORM VARYING WS-3D1-IDX FROM 1 BY 1 UNTIL WS-3D1-IDX > 5
        for (int ws3d1Idx = 0; ws3d1Idx < 5; ws3d1Idx++) {
            // COBOL: COMPUTE WS-Division-Total = FUNCTION SUM(...)
            wsDivisionTotal = Arrays.stream(ws3dTableSetup.ws3dTable[ws3d1Idx].ws3dL2)
                                    .mapToLong(l2 -> l2.ws3dL3[4])
                                    .sum();
            System.out.println("Division within Company Total: " + wsDivisionTotal);
        }
        System.out.println();

        // COBOL: COMPUTE WS-Company-Total = FUNCTION SUM(...)
        wsCompanyTotal = Arrays.stream(ws3dTableSetup.ws3dTable)
                               .flatMap(t -> Arrays.stream(t.ws3dL2))
                               .mapToLong(l2 -> l2.ws3dL3[4])
                               .sum();
        System.out.println("Company Total: " + wsCompanyTotal);

        System.out.println();
        System.out.println();
        System.out.println();

        // COBOL: MOVE WS-3D-HOLD TO WS-3D-Table-Setup
        loadWs3dTableSetup();
        // COBOL: INITIALIZE WS-Region-Total, WS-Division-Total, WS-Company-Total
        wsRegionTotal = 0;
        wsDivisionTotal = 0;
        wsCompanyTotal = 0;

        // COBOL: PERFORM VARYING WS-3D1-IDX FROM 1 BY 1 UNTIL WS-3D1-IDX > 5
        for (int ws3d1Idx = 0; ws3d1Idx < 5; ws3d1Idx++) {
            // COBOL: PERFORM VARYING WS-3D2-IDX FROM 1 BY 1 UNTIL WS-3D2-IDX > 5
            for (int ws3d2Idx = 0; ws3d2Idx < 5; ws3d2Idx++) {
                int sum = Arrays.stream(ws3dTableSetup.ws3dTable[ws3d1Idx].ws3dL2[ws3d2Idx].ws3dL3).sum();
                ws3dTableSetup.ws3dTable[ws3d1Idx].ws3dL2[ws3d2Idx].ws3dL3[4] = sum;
                System.out.println("Total for Region: " +
                                   ws3dTableSetup.ws3dTable[ws3d1Idx].ws3dL2[ws3d2Idx].ws3dL2B + " is " +
                                   sum);
            }
            wsDivisionTotal = Arrays.stream(ws3dTableSetup.ws3dTable[ws3d1Idx].ws3dL2)
                                    .mapToLong(l2 -> l2.ws3dL3[4])
                                    .sum();
            System.out.println("Total for Division: " +
                               ws3dTableSetup.ws3dTable[ws3d1Idx].ws3dA + " is " +
                               wsDivisionTotal);
            System.out.println();
        }

        wsCompanyTotal = Arrays.stream(ws3dTableSetup.ws3dTable)
                               .flatMap(t -> Arrays.stream(t.ws3dL2))
                               .mapToLong(l2 -> l2.ws3dL3[4])
                               .sum();
        System.out.println();
        System.out.println("Company Total: " + wsCompanyTotal);

        System.out.println();
        System.out.println();
        System.out.println();

        // COBOL: PERFORM VARYING WS-3D1-IDX FROM 1 BY 1 UNTIL WS-3D1-IDX > 5
        for (int ws3d1Idx = 0; ws3d1Idx < 5; ws3d1Idx++) {
            // COBOL: PERFORM VARYING WS-3D2-IDX FROM 1 BY 1 UNTIL WS-3D2-IDX > 5
            for (int ws3d2Idx = 0; ws3d2Idx < 5; ws3d2Idx++) {
                System.out.println("Region " +
                                   ws3dTableSetup.ws3dTable[ws3d1Idx].ws3dL2[ws3d2Idx].ws3dL2B +
                                   " Total for the 4th Qtr is: " +
                                   ws3dTableSetup.ws3dTable[ws3d1Idx].ws3dL2[ws3d2Idx].ws3dL3[3]);
            }
            wsDivisionTotal = Arrays.stream(ws3dTableSetup.ws3dTable[ws3d1Idx].ws3dL2)
                                    .mapToLong(l2 -> l2.ws3dL3[3])
                                    .sum();
            System.out.println("Division " +
                               ws3dTableSetup.ws3dTable[ws3d1Idx].ws3dA +
                               " Total for 4th Qtr is: " +
                               wsDivisionTotal);
            System.out.println();
        }

        wsCompanyTotal = Arrays.stream(ws3dTableSetup.ws3dTable)
                               .flatMap(t -> Arrays.stream(t.ws3dL2))
                               .mapToLong(l2 -> l2.ws3dL3[3])
                               .sum();
        System.out.println();
        System.out.println("Company Total for 4th Qtr is: " + wsCompanyTotal);
    }

    /**
     * Corresponds to 3000-End-Job
     */
    private void endJob() {
        System.out.println("3000-EOJ: ");
        System.out.println("Normally, I would have something to do here");
    }

    /**
     * Helper to find the 1-based index of the maximum value in an array.
     * Corresponds to COBOL's FUNCTION ORD-MAX.
     */
    private int findOrdMax(int[] array) {
        if (array == null || array.length == 0) {
            return 0;
        }
        return IntStream.range(0, array.length)
                        .reduce((i, j) -> array[i] > array[j] ? i : j)
                        .orElse(-1) + 1; // +1 for 1-based index
    }

    /**
     * Entry point for the application.
     */
    public static void main(String[] args) {
        new Table2().run();
    }
}