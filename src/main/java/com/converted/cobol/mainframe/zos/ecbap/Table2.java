package com.converted.cobol.mainframe.zos.ecbap;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Objects;
import java.util.stream.IntStream;

/**
 * Convertido de: TABLE2
 * Description: Program to test loading and processing tables.
 */
public class Table2 {

    //region WORKING-STORAGE SECTION

    // 01 WS-Function-Storage.
    private BigDecimal maxSalary;
    private BigDecimal iOrdMax;
    private BigDecimal avgSalary;
    private BigDecimal salaryRange;
    private BigDecimal totalPayroll;

    // 01 WS-ST-HOLD.
    private static final String WS_ST_HOLD = "ST-A1ST-A2ST-A3ST-A4ST-A5";

    // 01 WS-Simple-Table-Storage.
    private WsStTableSetup wsStTableSetup = new WsStTableSetup();

    static class WsStTableSetup {
        // 15 WS-ST-Table OCCURS 5 TIMES.
        // 18 WS-ST-A PIC X(05).
        String[] wsStTable = new String[5];
    }

    // 01 WS-STN-HOLD.
    private static final String WS_STN_HOLD = "00010" + "00020" + "00030" + "00040" + "00050";

    // 01 WS-Simple-Num-Table-Storage.
    private WsStnTableSetup wsStnTableSetup = new WsStnTableSetup();

    static class WsStnTableSetup {
        // 15 WS-STN-Table OCCURS 5 TIMES.
        // 18 WS-STN-A PIC 9(05).
        BigDecimal[] wsStnA = new BigDecimal[5];
    }

    // 01 WS-STF-A-TAB.
    private WsStfATab wsStfATab = new WsStfATab();

    static class WsStfATab {
        // 12 WS-STF-A OCCURS 5 TIMES PIC 9(05).
        BigDecimal[] wsStfA = new BigDecimal[5];
    }

    // 01 WS-DT-HOLD.
    private static final String[] WS_DT_HOLD = {
        "DT-A1DTL11DTL12DTL13DTL14DTL15",
        "DT-A2DTL21DTL22DTL23DTL24DTL25",
        "DT-A3DTL31DTL32DTL33DTL34DTL35",
        "DT-A4DTL41DTL42DTL43DTL44DTL45",
        "DT-A5DTL51DTL52DTL53DTL54DTL55"
    };

    // 01 WS-Two-Dim-Table-Storage.
    private WsDtTableSetup wsDtTableSetup = new WsDtTableSetup();

    static class WsDtTable {
        // 18 WS-DT-A PIC X(05).
        String wsDtA;
        // 18 WS-DT-L2 OCCURS 5 TIMES.
        // 21 WS-DT-L2-B PIC X(05).
        String[] wsDtL2B = new String[5];
    }

    static class WsDtTableSetup {
        // 15 WS-DT-Table OCCURS 5 TIMES.
        WsDtTable[] wsDtTable = initializeArray(WsDtTable.class, 5);
    }

    // 01 WS-DTN-HOLD.
    private static final String[] WS_DTN_HOLD = {
        "DT-A10100004000000000000000000",
        "DT-A20120004000000000000000000",
        "DT-A30150003000000000000000000",
        "DT-A40100002000000000000000000",
        "DT-A50120002000000000000000000"
    };

    // 01 WS-Two-Dim-Num-Table-Storage.
    private WsDtnTableSetup wsDtnTableSetup = new WsDtnTableSetup();

    static class WsDtnTable {
        // 18 WS-DTN-A PIC X(05).
        String wsDtnA;
        // 18 WS-DTN-L2 OCCURS 5 TIMES.
        // 21 WS-DTN-L2-B PIC S999v99.
        BigDecimal[] wsDtnL2B = new BigDecimal[5];
    }

    static class WsDtnTableSetup {
        // 15 WS-DTN-Table OCCURS 5 TIMES.
        WsDtnTable[] wsDtnTable = initializeArray(WsDtnTable.class, 5);
    }

    // 01 WS-DTHN-HOLD.
    private static final String[] WS_DTHN_HOLD = {
        "DT-H10010000100001000010000000",
        "DT-H20020000000003000010000000",
        "DT-H30050000500005000050000000",
        "DT-H40025000210002300027000000",
        "DT-H50011000120001300014000000"
    };

    // 01 WS-Two-Dim-HNum-Table-Storage.
    private WsDthnTableSetup wsDthnTableSetup = new WsDthnTableSetup();

    static class WsDthnTable {
        // 18 WS-DTHN-A PIC X(05).
        String wsDthnA;
        // 18 WS-DTHN-L2 OCCURS 5 TIMES.
        // 21 WS-DTHN-L2-B PIC S99999.
        BigDecimal[] wsDthnL2B = new BigDecimal[5];
    }

    static class WsDthnTableSetup {
        // 15 WS-DTHN-Table OCCURS 5 TIMES.
        WsDthnTable[] wsDthnTable = initializeArray(WsDthnTable.class, 5);
    }

    // 01 WS-3D-HOLD.
    private static final String[] WS_3D_HOLD = {
        "3D-A1" + "A1LB1" + "0010000100001000010000000" + "A1LB2" + "0020000200002000020000000" + "A1LB3" + "0030000300003000030000000" + "A1LB4" + "0040000400004000040000000" + "A1LB5" + "0050000500005000050000000",
        "3D-A2" + "A2LB1" + "0010000100001000010000000" + "A2LB2" + "0020000200002000020000000" + "A2LB3" + "0030000300003000030000000" + "A2LB4" + "0040000400004000040000000" + "A2LB5" + "0050000500005000050000000",
        "3D-A3" + "A3LB1" + "0010000100001000010000000" + "A3LB2" + "0020000200002000020000000" + "A3LB3" + "0030000300003000030000000" + "A3LB4" + "0040000400004000040000000" + "A3LB5" + "0050000500005000050000000",
        "3D-A4" + "A4LB1" + "0010000100001000010000000" + "A4LB2" + "0020000200002000020000000" + "A4LB3" + "0030000300003000030000000" + "A4LB4" + "0040000400004000040000000" + "A4LB5" + "0050000500005000050000000",
        "3D-A5" + "A5LB1" + "0010000100001000010000000" + "A5LB2" + "0020000200002000020000000" + "A5LB3" + "0030000300003000030000000" + "A5LB4" + "0040000400004000040000000" + "A5LB5" + "0050000500005000050000000"
    };

    // 01 WS-TT-HOLD.
    private static final String[] WS_TT_HOLD = {
        "TT-A1" + "A1LB1B1LC1B1LC2B1LC3B1LC4B1LC5" + "A1LB2B2LC1B2LC2B2LC3B2LC4B2LC5" + "A1LB3B3LC1B3LC2B3LC3B3LC4B3LC5" + "A1LB4B4LC1B4LC2B4LC3B4LC4B4LC5" + "A1LB5B5LC1B5LC2B5LC3B5LC4B5LC5",
        "TT-A2" + "A2LB1B1LC1B1LC2B1LC3B1LC4B1LC5" + "A2LB2B2LC1B2LC2B2LC3B2LC4B2LC5" + "A2LB3B3LC1B3LC2B3LC3B3LC4B3LC5" + "A2LB4B4LC1B4LC2B4LC3B4LC4B4LC5" + "A2LB5B5LC1B5LC2B5LC3B5LC4B5LC5",
        "TT-A3" + "A3LB1B1LC1B1LC2B1LC3B1LC4B1LC5" + "A3LB2B2LC1B2LC2B2LC3B2LC4B2LC5" + "A3LB3B3LC1B3LC2B3LC3B3LC4B3LC5" + "A3LB4B4LC1B4LC2B4LC3B4LC4B4LC5" + "A3LB5B5LC1B5LC2B5LC3B5LC4B5LC5",
        "TT-A4" + "A4LB1B1LC1B1LC2B1LC3B1LC4B1LC5" + "A4LB2B2LC1B2LC2B2LC3B2LC4B2LC5" + "A4LB3B3LC1B3LC2B3LC3B3LC4B3LC5" + "A4LB4B4LC1B4LC2B4LC3B4LC4B4LC5" + "A4LB5B5LC1B5LC2B5LC3B5LC4B5LC5",
        "TT-A5" + "A5LB1B1LC1B1LC2B1LC3B1LC4B1LC5" + "A5LB2B2LC1B2LC2B2LC3B2LC4B2LC5" + "A5LB3B3LC1B3LC2B3LC3B3LC4B3LC5" + "A5LB4B4LC1B4LC2B4LC3B4LC4B4LC5" + "A5LB5B5LC1B5LC2B5LC3B5LC4B5LC5"
    };

    // 01 WS-Three-Dim-Table-Storage.
    private WsTtTableSetup wsTtTableSetup = new WsTtTableSetup();

    static class WsTtL3 {
        // 24 WS-TT-L3-C PIC X(05).
        String[] wsTtL3C = new String[5];
    }

    static class WsTtL2 {
        // 21 WS-TT-L2-B PIC X(05).
        String wsTtL2B;
        // 21 WS-TT-L3 OCCURS 5 TIMES.
        WsTtL3 wsTtL3 = new WsTtL3();
    }

    static class WsTtTable {
        // 18 WS-TT-A PIC X(05).
        String wsTtA;
        // 18 WS-TT-L2 OCCURS 5 TIMES.
        WsTtL2[] wsTtL2 = initializeArray(WsTtL2.class, 5);
    }


    static class WsTtTableSetup {
        // 15 WS-TT-Table OCCURS 5 TIMES.
        WsTtTable[] wsTtTable = initializeArray(WsTtTable.class, 5);
    }

    // 01 WS-3D-Index-Table-Storage.
    private Ws3dTableSetup ws3dTableSetup = new Ws3dTableSetup();

    static class Ws3dL2 {
        // 21 WS-3D-L2-B PIC X(05).
        String ws3dL2B;
        // 21 WS-3D-L3 OCCURS 5 TIMES.
        // 24 WS-3D-L3-C PIC 9(05).
        BigDecimal[] ws3dL3C = new BigDecimal[5];
    }

    static class Ws3dTable {
        // 18 WS-3D-A PIC X(05).
        String ws3dA;
        // 18 WS-3D-L2 OCCURS 5 TIMES.
        Ws3dL2[] ws3dL2 = initializeArray(Ws3dL2.class, 5);
    }

    static class Ws3dTableSetup {
        // 15 WS-3D-Table OCCURS 5 TIMES.
        Ws3dTable[] ws3dTable = initializeArray(Ws3dTable.class, 5);
    }

    // 01 WS-Company-Storage.
    private BigDecimal wsRegionTotal = BigDecimal.ZERO;
    private BigDecimal wsDivisionTotal = BigDecimal.ZERO;
    private BigDecimal wsCompanyTotal = BigDecimal.ZERO;

    //endregion

    //region PROCEDURE DIVISION
    /**
     * Ponto de entrada principal, equivalente ao 0000-Mainline.
     */
    public void run() {
        beginJob();
        process();
        endJob();
    }

    /**
     * Convertido de: 1000-Begin-Job
     */
    private void beginJob() {
        loadOtherTables();
    }

    /**
     * Convertido de: 1100-Load-Other-Tables
     */
    private void loadOtherTables() {
        // MOVE WS-ST-HOLD TO WS-ST-Table-Setup.
        for (int i = 0; i < 5; i++) {
            wsStTableSetup.wsStTable[i] = WS_ST_HOLD.substring(i * 5, (i + 1) * 5);
        }

        // MOVE WS-DT-HOLD TO WS-DT-Table-Setup.
        for (int i = 0; i < 5; i++) {
            String line = WS_DT_HOLD[i];
            wsDtTableSetup.wsDtTable[i].wsDtA = line.substring(0, 5);
            for (int j = 0; j < 5; j++) {
                wsDtTableSetup.wsDtTable[i].wsDtL2B[j] = line.substring(5 + j * 5, 5 + (j + 1) * 5);
            }
        }

        // MOVE WS-TT-HOLD TO WS-TT-Table-Setup.
        for (int i = 0; i < 5; i++) {
            String line = WS_TT_HOLD[i];
            wsTtTableSetup.wsTtTable[i].wsTtA = line.substring(0, 5);
            for (int j = 0; j < 5; j++) {
                String subLine = line.substring(5 + j * 30, 5 + (j + 1) * 30);
                wsTtTableSetup.wsTtTable[i].wsTtL2[j].wsTtL2B = subLine.substring(0, 5);
                for (int k = 0; k < 5; k++) {
                    wsTtTableSetup.wsTtTable[i].wsTtL2[j].wsTtL3.wsTtL3C[k] = subLine.substring(5 + k * 5, 5 + (k + 1) * 5);
                }
            }
        }

        // MOVE WS-3D-HOLD TO WS-3D-Table-Setup.
        load3dTableSetup();

        // MOVE WS-STN-HOLD TO WS-STN-Table-Setup.
        for (int i = 0; i < 5; i++) {
            wsStnTableSetup.wsStnA[i] = new BigDecimal(WS_STN_HOLD.substring(i * 5, (i + 1) * 5));
        }

        // MOVE WS-STN-HOLD TO WS-STF-A-TAB.
        for (int i = 0; i < 5; i++) {
            wsStfATab.wsStfA[i] = new BigDecimal(WS_STN_HOLD.substring(i * 5, (i + 1) * 5));
        }

        // MOVE WS-DTN-HOLD TO WS-DTN-Table-Setup.
        for (int i = 0; i < 5; i++) {
            String line = WS_DTN_HOLD[i];
            wsDtnTableSetup.wsDtnTable[i].wsDtnA = line.substring(0, 5);
            for (int j = 0; j < 5; j++) {
                String numStr = line.substring(5 + j * 5, 5 + (j + 1) * 5);
                // PIC S999v99
                wsDtnTableSetup.wsDtnTable[i].wsDtnL2B[j] = new BigDecimal(numStr).movePointLeft(2);
            }
        }

        // MOVE WS-DTHN-HOLD TO WS-DTHN-Table-Setup.
        for (int i = 0; i < 5; i++) {
            String line = WS_DTHN_HOLD[i];
            wsDthnTableSetup.wsDthnTable[i].wsDthnA = line.substring(0, 5);
            for (int j = 0; j < 5; j++) {
                String numStr = line.substring(5 + j * 5, 5 + (j + 1) * 5);
                // PIC S99999
                wsDthnTableSetup.wsDthnTable[i].wsDthnL2B[j] = new BigDecimal(numStr);
            }
        }
    }

    /**
     * Helper to load data from WS_3D_HOLD into ws3dTableSetup.
     */
    private void load3dTableSetup() {
        for (int i = 0; i < 5; i++) {
            String line = WS_3D_HOLD[i];
            ws3dTableSetup.ws3dTable[i].ws3dA = line.substring(0, 5);
            for (int j = 0; j < 5; j++) {
                int regionOffset = 5 + j * 30;
                ws3dTableSetup.ws3dTable[i].ws3dL2[j].ws3dL2B = line.substring(regionOffset, regionOffset + 5);
                String salesData = line.substring(regionOffset + 5, regionOffset + 30);
                for (int k = 0; k < 5; k++) {
                    String numStr = salesData.substring(k * 5, (k + 1) * 5);
                    ws3dTableSetup.ws3dTable[i].ws3dL2[j].ws3dL3C[k] = new BigDecimal(numStr);
                }
            }
        }
    }

    /**
     * Convertido de: 2000-Process
     */
    private void process() {
        // Now, let's play with functions
        maxSalary = functionMax(wsStnTableSetup.wsStnA);
        iOrdMax = new BigDecimal(functionOrdMax(wsStnTableSetup.wsStnA));
        avgSalary = functionMean(wsStnTableSetup.wsStnA);
        salaryRange = functionRange(wsStnTableSetup.wsStnA);
        totalPayroll = functionSum(wsStnTableSetup.wsStnA);

        System.out.println(" Max-Salary    = " + formatDecimal(maxSalary, 2));
        System.out.println(" I             = " + iOrdMax.intValue());
        System.out.println(" Avg-Salary    = " + formatDecimal(avgSalary, 2));
        System.out.println(" Salary-Range  = " + formatDecimal(salaryRange, 2));
        System.out.println(" Total-Payroll = " + formatDecimal(totalPayroll, 2));
        System.out.println();

        System.out.println("Two Dim Table - Calc Gross Pay:");
        System.out.println("Subscript P-Varying:");
        // PERFORM VARYING WS-DTN-SUB1 FROM 1 BY 1 UNTIL WS-DTN-SUB1 > 5
        for (int wsDtnSub1 = 0; wsDtnSub1 < 5; wsDtnSub1++) {
            // COMPUTE WS-DTN-L2-B(WS-DTN-SUB1, 3) = WS-DTN-L2-B(WS-DTN-SUB1, 1) * WS-DTN-L2-B(WS-DTN-SUB1, 2)
            BigDecimal rate = wsDtnTableSetup.wsDtnTable[wsDtnSub1].wsDtnL2B[0];
            BigDecimal hours = wsDtnTableSetup.wsDtnTable[wsDtnSub1].wsDtnL2B[1];
            BigDecimal grossPay = rate.multiply(hours);
            wsDtnTableSetup.wsDtnTable[wsDtnSub1].wsDtnL2B[2] = grossPay;
            System.out.println("      Gross Pay =: " + formatDecimal(grossPay, 2));

            // COMPUTE WS-DTN-L2-B(WS-DTN-SUB1, 4) = WS-DTN-L2-B(WS-DTN-SUB1, 3) * .05
            BigDecimal deduction = grossPay.multiply(new BigDecimal("0.05"));
            wsDtnTableSetup.wsDtnTable[wsDtnSub1].wsDtnL2B[3] = deduction;
            System.out.println("      Deduction =: " + formatDecimal(deduction, 2));

            // COMPUTE WS-DTN-L2-B(WS-DTN-SUB1, 5) = WS-DTN-L2-B(WS-DTN-SUB1, 3) - WS-DTN-L2-B(WS-DTN-SUB1, 4)
            BigDecimal netPay = grossPay.subtract(deduction);
            wsDtnTableSetup.wsDtnTable[wsDtnSub1].wsDtnL2B[4] = netPay;
            System.out.println("        Net Pay =: " + formatDecimal(netPay, 2));
        }
        System.out.println();

        maxSalary = functionSumColumn(wsDtnTableSetup.wsDtnTable, 0);
        iOrdMax = functionSumColumn(wsDtnTableSetup.wsDtnTable, 1);
        avgSalary = functionSumColumn(wsDtnTableSetup.wsDtnTable, 2);
        salaryRange = functionSumColumn(wsDtnTableSetup.wsDtnTable, 3);
        totalPayroll = functionSumColumn(wsDtnTableSetup.wsDtnTable, 4);

        System.out.println(" Sum of Rate    = " + formatDecimal(maxSalary, 2));
        System.out.println(" Sum of Hours   = " + formatDecimal(iOrdMax, 2));
        System.out.println(" Sum of GPay    = " + formatDecimal(avgSalary, 2));
        System.out.println(" Deductions     = " + formatDecimal(salaryRange, 2));
        System.out.println(" Net Payroll    = " + formatDecimal(totalPayroll, 2));
        System.out.println();

        System.out.println("Two Dim Table - Horizontal Numbers:");
        System.out.println();
        // PERFORM VARYING WS-DTHN-SUB1 FROM 1 BY 1 UNTIL WS-DTHN-SUB1 > 5
        for (int wsDthnSub1 = 0; wsDthnSub1 < 5; wsDthnSub1++) {
            // COMPUTE WS-DTHN-L2-B(WS-DTHN-SUB1, 5) = FUNCTION SUM(WS-DTHN-L2-B(WS-DTHN-SUB1, ALL))
            BigDecimal rowSum = functionSum(wsDthnTableSetup.wsDthnTable[wsDthnSub1].wsDthnL2B, 4); // Sum first 4 elements
            wsDthnTableSetup.wsDthnTable[wsDthnSub1].wsDthnL2B[4] = rowSum;
            maxSalary = rowSum;
            System.out.println("Total Emp Bonus =: " + formatDecimal(maxSalary, 0));
        }
        // COMPUTE Total-Payroll = FUNCTION SUM(WS-DTHN-L2-B(ALL, 5))
        totalPayroll = functionSumColumn(wsDthnTableSetup.wsDthnTable, 4);
        System.out.println("Gross Emp Bonus =: " + formatDecimal(totalPayroll, 0));
        System.out.println();

        // The 3D table represents a company with 5 Divisions and
        // within those are 5 Regions with data for each region.
        // Step 1: Sum the 4 numbers from each region and put that total in spot 5.
        // PERFORM VARYING WS-3D1-IDX FROM 1 BY 1 UNTIL WS-3D1-IDX > 5
        for (int ws3d1Idx = 0; ws3d1Idx < 5; ws3d1Idx++) {
            // PERFORM VARYING WS-3D2-IDX FROM 1 BY 1 UNTIL WS-3D2-IDX > 5
            for (int ws3d2Idx = 0; ws3d2Idx < 5; ws3d2Idx++) {
                // COMPUTE WS-3D-L3-C(WS-3D1-IDX, WS-3D2-IDX, 5) = FUNCTION SUM (WS-3D-L3-C(WS-3D1-IDX, WS-3D2-IDX, ALL))
                BigDecimal regionSum = functionSum(ws3dTableSetup.ws3dTable[ws3d1Idx].ws3dL2[ws3d2Idx].ws3dL3C, 4);
                ws3dTableSetup.ws3dTable[ws3d1Idx].ws3dL2[ws3d2Idx].ws3dL3C[4] = regionSum;
                System.out.println("Region within Division Total: " + regionSum.intValue());
            }
        }

        // Calculating for Division
        // PERFORM VARYING WS-3D1-IDX FROM 1 BY 1 UNTIL WS-3D1-IDX > 5
        for (int ws3d1Idx = 0; ws3d1Idx < 5; ws3d1Idx++) {
            // COMPUTE WS-Division-Total = FUNCTION SUM (WS-3D-L3-C(WS-3D1-IDX, ALL, 5))
            wsDivisionTotal = functionSum3d(ws3dTableSetup.ws3dTable, ws3d1Idx, -1, 4);
            System.out.println("Division within Company Total: " + wsDivisionTotal.intValue());
        }
        System.out.println();

        // Calculate for company
        // COMPUTE WS-Company-Total = FUNCTION SUM (WS-3D-L3-C(ALL, ALL, 5))
        wsCompanyTotal = functionSum3d(ws3dTableSetup.ws3dTable, -1, -1, 4);
        System.out.println("Company Total: " + wsCompanyTotal.intValue());

        // Okay, Calculating is fine.
        // Now, can we calculate and print subtotals in one go.
        // Start from scratch:
        System.out.println();
        System.out.println();
        System.out.println();

        // MOVE WS-3D-HOLD TO WS-3D-Table-Setup.
        load3dTableSetup();
        // INITIALIZE WS-Region-Total, WS-Division-Total, WS-Company-Total.
        wsRegionTotal = BigDecimal.ZERO;
        wsDivisionTotal = BigDecimal.ZERO;
        wsCompanyTotal = BigDecimal.ZERO;

        // PERFORM VARYING WS-3D1-IDX FROM 1 BY 1 UNTIL WS-3D1-IDX > 5
        for (int ws3d1Idx = 0; ws3d1Idx < 5; ws3d1Idx++) {
            // PERFORM VARYING WS-3D2-IDX FROM 1 BY 1 UNTIL WS-3D2-IDX > 5
            for (int ws3d2Idx = 0; ws3d2Idx < 5; ws3d2Idx++) {
                // COMPUTE WS-3D-L3-C(WS-3D1-IDX, WS-3D2-IDX, 5) = FUNCTION SUM (WS-3D-L3-C(WS-3D1-IDX, WS-3D2-IDX, ALL))
                BigDecimal regionSum = functionSum(ws3dTableSetup.ws3dTable[ws3d1Idx].ws3dL2[ws3d2Idx].ws3dL3C, 4);
                ws3dTableSetup.ws3dTable[ws3d1Idx].ws3dL2[ws3d2Idx].ws3dL3C[4] = regionSum;
                System.out.println("Total for Region: " +
                    ws3dTableSetup.ws3dTable[ws3d1Idx].ws3dL2[ws3d2Idx].ws3dL2B + " is " +
                    regionSum.intValue());
            }
            // COMPUTE WS-Division-Total = FUNCTION SUM (WS-3D-L3-C(WS-3D1-IDX, ALL, 5))
            wsDivisionTotal = functionSum3d(ws3dTableSetup.ws3dTable, ws3d1Idx, -1, 4);
            System.out.println("Total for Division: " +
                ws3dTableSetup.ws3dTable[ws3d1Idx].ws3dA + " is " +
                wsDivisionTotal.intValue());
            System.out.println();
        }

        // COMPUTE WS-Company-Total = FUNCTION SUM (WS-3D-L3-C(ALL, ALL, 5))
        wsCompanyTotal = functionSum3d(ws3dTableSetup.ws3dTable, -1, -1, 4);
        System.out.println();
        System.out.println("Company Total: " + wsCompanyTotal.intValue());

        // Show me the numbers for each region for the 4th term.
        System.out.println();
        System.out.println();
        System.out.println();

        // PERFORM VARYING WS-3D1-IDX FROM 1 BY 1 UNTIL WS-3D1-IDX > 5
        for (int ws3d1Idx = 0; ws3d1Idx < 5; ws3d1Idx++) {
            // PERFORM VARYING WS-3D2-IDX FROM 1 BY 1 UNTIL WS-3D2-IDX > 5
            for (int ws3d2Idx = 0; ws3d2Idx < 5; ws3d2Idx++) {
                System.out.println("Region " +
                    ws3dTableSetup.ws3dTable[ws3d1Idx].ws3dL2[ws3d2Idx].ws3dL2B +
                    " Total for the 4th Qtr is: " +
                    ws3dTableSetup.ws3dTable[ws3d1Idx].ws3dL2[ws3d2Idx].ws3dL3C[3].intValue());
            }
            // COMPUTE WS-Division-Total = FUNCTION SUM (WS-3D-L3-C(WS-3D1-IDX, ALL, 4))
            wsDivisionTotal = functionSum3d(ws3dTableSetup.ws3dTable, ws3d1Idx, -1, 3);
            System.out.println("Division " +
                ws3dTableSetup.ws3dTable[ws3d1Idx].ws3dA +
                " Total for 4th Qtr is: " +
                wsDivisionTotal.intValue());
            System.out.println();
        }

        // COMPUTE WS-Company-Total = FUNCTION SUM (WS-3D-L3-C(ALL, ALL, 4))
        wsCompanyTotal = functionSum3d(ws3dTableSetup.ws3dTable, -1, -1, 3);
        System.out.println();
        System.out.println("Company Total for 4th Qtr is: " + wsCompanyTotal.intValue());
    }

    /**
     * Convertido de: 3000-End-Job
     */
    private void endJob() {
        System.out.println("3000-EOJ: ");
        System.out.println("Normally, I would have something to do here");
    }
    //endregion

    //region Helper Methods
    private static <T> T[] initializeArray(Class<T> clazz, int length) {
        try {
            @SuppressWarnings("unchecked")
            T[] array = (T[]) java.lang.reflect.Array.newInstance(clazz, length);
            for (int i = 0; i < length; i++) {
                array[i] = clazz.getDeclaredConstructor().newInstance();
            }
            return array;
        } catch (Exception e) {
            throw new RuntimeException("Failed to initialize array", e);
        }
    }

    private String formatDecimal(BigDecimal value, int scale) {
        if (value == null) return "null";
        return value.setScale(scale, RoundingMode.HALF_UP).toPlainString();
    }

    // --- COBOL Function Emulations ---

    private BigDecimal functionMax(BigDecimal[] array) {
        return Arrays.stream(array).filter(Objects::nonNull).max(Comparator.naturalOrder()).orElse(BigDecimal.ZERO);
    }

    private int functionOrdMax(BigDecimal[] array) {
        BigDecimal maxVal = functionMax(array);
        for (int i = 0; i < array.length; i++) {
            if (array[i] != null && array[i].compareTo(maxVal) == 0) {
                return i + 1; // 1-based index
            }
        }
        return 0;
    }

    private BigDecimal functionMean(BigDecimal[] array) {
        if (array == null || array.length == 0) return BigDecimal.ZERO;
        BigDecimal sum = functionSum(array);
        return sum.divide(new BigDecimal(array.length), 2, RoundingMode.HALF_UP);
    }

    private BigDecimal functionRange(BigDecimal[] array) {
        BigDecimal max = functionMax(array);
        BigDecimal min = Arrays.stream(array).filter(Objects::nonNull).min(Comparator.naturalOrder()).orElse(BigDecimal.ZERO);
        return max.subtract(min);
    }

    private BigDecimal functionSum(BigDecimal[] array) {
        return Arrays.stream(array).filter(Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal functionSum(BigDecimal[] array, int limit) {
        return IntStream.range(0, limit).mapToObj(i -> array[i]).filter(Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal functionSumColumn(WsDtnTable[] table, int colIndex) {
        return Arrays.stream(table)
            .map(row -> row.wsDtnL2B[colIndex])
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal functionSumColumn(WsDthnTable[] table, int colIndex) {
        return Arrays.stream(table)
            .map(row -> row.wsDthnL2B[colIndex])
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal functionSum3d(Ws3dTable[] table, int dim1, int dim2, int dim3) {
        BigDecimal sum = BigDecimal.ZERO;
        int start1 = (dim1 == -1) ? 0 : dim1;
        int end1 = (dim1 == -1) ? table.length : dim1 + 1;
        int start2 = (dim2 == -1) ? 0 : dim2;
        int end2 = (dim2 == -1) ? table[0].ws3dL2.length : dim2 + 1;
        int start3 = (dim3 == -1) ? 0 : dim3;
        int end3 = (dim3 == -1) ? table[0].ws3dL2[0].ws3dL3C.length : dim3 + 1;

        for (int i = start1; i < end1; i++) {
            for (int j = start2; j < end2; j++) {
                for (int k = start3; k < end3; k++) {
                    if (table[i].ws3dL2[j].ws3dL3C[k] != null) {
                        sum = sum.add(table[i].ws3dL2[j].ws3dL3C[k]);
                    }
                }
            }
        }
        return sum;
    }
    //endregion

    /**
     * Ponto de entrada da aplicação Java.
     */
    public static void main(String[] args) {
        new Table2().run();
    }
}