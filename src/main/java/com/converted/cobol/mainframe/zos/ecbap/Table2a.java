package com.converted.cobol.mainframe.zos.ecbap;

import java.math.BigDecimal;
import java.util.Arrays;

/**
 * Convertido de: TABLE2A
 * Description: Program to test loading and processing 3D tables.
 */
public class Table2a {

    //<editor-fold desc="Data Structures for COBOL Tables">
    /**
     * Represents the structure of WS-3D-Table OCCURS 5 TIMES.
     * Corresponds to a single Division.
     */
    static class Division {
        // 18 WS-3D-A PIC X(05).
        String ws3dA;
        // 18 WS-3D-L2 OCCURS 5 TIMES.
        Region[] regions = new Region[5];

        public Division() {
            for (int i = 0; i < 5; i++) {
                regions[i] = new Region();
            }
        }
    }

    /**
     * Represents the structure of WS-3D-L2 OCCURS 5 TIMES.
     * Corresponds to a single Region.
     */
    static class Region {
        // 21 WS-3D-L2-B PIC X(05).
        String ws3dL2B;
        // 21 WS-3D-L3 OCCURS 5 TIMES.
        // 24 WS-3D-L3-C PIC 9(05).
        int[] sales = new int[5];
    }
    //</editor-fold>

    //<editor-fold desc="WORKING-STORAGE SECTION">
    // 01 WS-Function-Storage (declared in COBOL but not used)
    private BigDecimal maxSalary;
    private BigDecimal iOrdMax;
    private BigDecimal avgSalary;
    private BigDecimal salaryRange;
    private BigDecimal totalPayroll;

    // 01 WS-3D-HOLD - Hardcoded data for table loading
    private static final String WS_3D_HOLD =
            "3D-A1" + "A1LB1" + "0010000100001000010000000" +
            "A1LB2" + "0020000200002000020000000" +
            "A1LB3" + "0030000300003000030000000" +
            "A1LB4" + "0040000400004000040000000" +
            "A1LB5" + "0050000500005000050000000" +
            "3D-A2" + "A2LB1" + "0010000100001000010000000" +
            "A2LB2" + "0020000200002000020000000" +
            "A2LB3" + "0030000300003000030000000" +
            "A2LB4" + "0040000400004000040000000" +
            "A2LB5" + "0050000500005000050000000" +
            "3D-A3" + "A3LB1" + "0010000100001000010000000" +
            "A3LB2" + "0020000200002000020000000" +
            "A3LB3" + "0030000300003000030000000" +
            "A3LB4" + "0040000400004000040000000" +
            "A3LB5" + "0050000500005000050000000" +
            "3D-A4" + "A4LB1" + "0010000100001000010000000" +
            "A4LB2" + "0020000200002000020000000" +
            "A4LB3" + "0030000300003000030000000" +
            "A4LB4" + "0040000400004000040000000" +
            "A4LB5" + "0050000500005000050000000" +
            "3D-A5" + "A5LB1" + "0010000100001000010000000" +
            "A5LB2" + "0020000200002000020000000" +
            "A5LB3" + "0030000300003000030000000" +
            "A5LB4" + "0040000400004000040000000" +
            "A5LB5" + "0050000500005000050000000";

    // 01 WS-3D-Index-Table-Storage
    private Division[] ws3dTable = new Division[5];

    // 01 WS-Company-Storage
    private BigDecimal wsRegionTotal;
    private BigDecimal wsDivisionTotal;
    private BigDecimal wsCompanyTotal;
    //</editor-fold>

    /**
     * Constructor to initialize data structures.
     */
    public Table2a() {
        for (int i = 0; i < 5; i++) {
            ws3dTable[i] = new Division();
        }
        initializeCompanyStorage();
    }

    /**
     * Initializes company storage variables to zero.
     * COBOL: INITIALIZE WS-Region-Total, WS-Division-Total, WS-Company-Total.
     */
    private void initializeCompanyStorage() {
        wsRegionTotal = BigDecimal.ZERO;
        wsDivisionTotal = BigDecimal.ZERO;
        wsCompanyTotal = BigDecimal.ZERO;
    }

    /**
     * Main entry point for the program logic.
     * COBOL: 0000-Mainline.
     */
    public void run() {
        beginJob();
        process();
        endJob();
    }

    /**
     * Performs startup tasks.
     * COBOL: 1000-Begin-Job.
     */
    private void beginJob() {
        loadOtherTables();
    }

    /**
     * Loads the 3D table from the hardcoded string.
     * COBOL: 1100-Load-Other-Tables.
     */
    private void loadOtherTables() {
        // COBOL: MOVE WS-3D-HOLD TO WS-3D-Table-Setup.
        int offset = 0;
        final int divisionNameSize = 5;
        final int regionNameSize = 5;
        final int salesDataSize = 25;
        final int salesFieldSize = 5;
        final int regionBlockSize = regionNameSize + salesDataSize;
        final int divisionBlockSize = divisionNameSize + (5 * regionBlockSize);

        for (int i = 0; i < 5; i++) { // Corresponds to WS-3D1-IDX
            int divisionOffset = i * divisionBlockSize;
            ws3dTable[i].ws3dA = WS_3D_HOLD.substring(divisionOffset, divisionOffset + divisionNameSize);

            for (int j = 0; j < 5; j++) { // Corresponds to WS-3D2-IDX
                int regionOffset = divisionOffset + divisionNameSize + (j * regionBlockSize);
                ws3dTable[i].regions[j].ws3dL2B = WS_3D_HOLD.substring(regionOffset, regionOffset + regionNameSize);
                String salesString = WS_3D_HOLD.substring(regionOffset + regionNameSize, regionOffset + regionBlockSize);

                for (int k = 0; k < 5; k++) { // Corresponds to WS-3D3-IDX
                    int salesOffset = k * salesFieldSize;
                    String singleSale = salesString.substring(salesOffset, salesOffset + salesFieldSize);
                    ws3dTable[i].regions[j].sales[k] = Integer.parseInt(singleSale);
                }
            }
        }
    }

    /**
     * Main processing logic.
     * COBOL: 2000-Process.
     */
    private void process() {
        // COBOL: DISPLAY "This is the 3D Indexed Table:"
        System.out.println("This is the 3D Indexed Table:");
        System.out.println("Index-Varying:");
        // COBOL: PERFORM VARYING WS-3D1-IDX FROM 1 BY 1 UNTIL WS-3D1-IDX > 5
        for (int i = 0; i < 5; i++) {
            System.out.println("WS-3D-Table Entry: " + ws3dTable[i].ws3dA);
            // COBOL: PERFORM VARYING WS-3D2-IDX FROM 1 BY 1 UNTIL WS-3D2-IDX > 5
            for (int j = 0; j < 5; j++) {
                System.out.println("      WS-3D-SUB Entry: " + ws3dTable[i].regions[j].ws3dL2B);
                // COBOL: PERFORM VARYING WS-3D3-IDX FROM 1 BY 1 UNTIL WS-3D3-IDX > 5
                for (int k = 0; k < 5; k++) {
                    System.out.println("           WS-3D-SUB-SUB Entry: " + ws3dTable[i].regions[j].sales[k]);
                }
            }
        }
        System.out.println();

        // COBOL: Step 1: Sum the 4 numbers from each region and put that total in spot 5.
        // COBOL: PERFORM VARYING WS-3D1-IDX FROM 1 BY 1 UNTIL WS-3D1-IDX > 5
        for (int i = 0; i < 5; i++) {
            // COBOL: PERFORM VARYING WS-3D2-IDX FROM 1 BY 1 UNTIL WS-3D2-IDX > 5
            for (int j = 0; j < 5; j++) {
                // COBOL: COMPUTE WS-3D-L3-C(i, j, 5) = FUNCTION SUM(WS-3D-L3-C(i, j, ALL))
                // Note: The 5th element is initially 0, so summing all 5 elements is equivalent
                // to summing the first 4.
                int regionSum = Arrays.stream(ws3dTable[i].regions[j].sales).sum();
                ws3dTable[i].regions[j].sales[4] = regionSum; // Store in 5th element (index 4)
                System.out.println("Region within Division Total: " + ws3dTable[i].regions[j].sales[4]);
            }
        }

        // COBOL: Calculating for Division
        // COBOL: PERFORM VARYING WS-3D1-IDX FROM 1 BY 1 UNTIL WS-3D1-IDX > 5
        for (int i = 0; i < 5; i++) {
            // COBOL: COMPUTE WS-Division-Total = FUNCTION SUM(WS-3D-L3-C(i, ALL, 5))
            long divisionSum = 0;
            for (int j = 0; j < 5; j++) {
                divisionSum += ws3dTable[i].regions[j].sales[4]; // Summing the 5th element (total)
            }
            wsDivisionTotal = new BigDecimal(divisionSum);
            System.out.println("Division within Company Total: " + wsDivisionTotal);
        }
        System.out.println();

        // COBOL: Calculate for company
        // COBOL: COMPUTE WS-Company-Total = FUNCTION SUM(WS-3D-L3-C(ALL, ALL, 5))
        long companySum = 0;
        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 5; j++) {
                companySum += ws3dTable[i].regions[j].sales[4];
            }
        }
        wsCompanyTotal = new BigDecimal(companySum);
        System.out.println("Company Total: " + wsCompanyTotal);

        // COBOL: Now, can we calculate and print subtotals in one go. Start from scratch:
        System.out.println();
        System.out.println();
        System.out.println();

        loadOtherTables();
        initializeCompanyStorage();

        // COBOL: PERFORM VARYING WS-3D1-IDX FROM 1 BY 1 UNTIL WS-3D1-IDX > 5
        for (int i = 0; i < 5; i++) {
            // COBOL: PERFORM VARYING WS-3D2-IDX FROM 1 BY 1 UNTIL WS-3D2-IDX > 5
            for (int j = 0; j < 5; j++) {
                // COBOL: COMPUTE WS-3D-L3-C(i, j, 5) = FUNCTION SUM(WS-3D-L3-C(i, j, ALL))
                int regionSum = Arrays.stream(ws3dTable[i].regions[j].sales).sum();
                ws3dTable[i].regions[j].sales[4] = regionSum;
                System.out.println("Total for Region: " + ws3dTable[i].regions[j].ws3dL2B + " is " + ws3dTable[i].regions[j].sales[4]);
            }
            // COBOL: COMPUTE WS-Division-Total = FUNCTION SUM(WS-3D-L3-C(i, ALL, 5))
            long divisionSum = 0;
            for (int j = 0; j < 5; j++) {
                divisionSum += ws3dTable[i].regions[j].sales[4];
            }
            wsDivisionTotal = new BigDecimal(divisionSum);
            System.out.println("Total for Division: " + ws3dTable[i].ws3dA + " is " + wsDivisionTotal);
            System.out.println();
        }

        // COBOL: COMPUTE WS-Company-Total = FUNCTION SUM(WS-3D-L3-C(ALL, ALL, 5))
        companySum = 0;
        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 5; j++) {
                companySum += ws3dTable[i].regions[j].sales[4];
            }
        }
        wsCompanyTotal = new BigDecimal(companySum);
        System.out.println();
        System.out.println("Company Total: " + wsCompanyTotal);

        // COBOL: Show me the numbers for each region for the 4th term.
        System.out.println();
        System.out.println();
        System.out.println();

        // COBOL: PERFORM VARYING WS-3D1-IDX FROM 1 BY 1 UNTIL WS-3D1-IDX > 5
        for (int i = 0; i < 5; i++) {
            // COBOL: PERFORM VARYING WS-3D2-IDX FROM 1 BY 1 UNTIL WS-3D2-IDX > 5
            for (int j = 0; j < 5; j++) {
                System.out.println("Region " + ws3dTable[i].regions[j].ws3dL2B +
                        " Total for the 4th Qtr is: " +
                        ws3dTable[i].regions[j].sales[3]); // 4th element is at index 3
            }
            // COBOL: COMPUTE WS-Division-Total = FUNCTION SUM(WS-3D-L3-C(i, ALL, 4))
            long division4thQtrSum = 0;
            for (int j = 0; j < 5; j++) {
                division4thQtrSum += ws3dTable[i].regions[j].sales[3];
            }
            wsDivisionTotal = new BigDecimal(division4thQtrSum);
            System.out.println("Division " + ws3dTable[i].ws3dA +
                    " Total for 4th Qtr is: " +
                    wsDivisionTotal);
            System.out.println();
        }

        // COBOL: COMPUTE WS-Company-Total = FUNCTION SUM(WS-3D-L3-C(ALL, ALL, 4))
        long company4thQtrSum = 0;
        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 5; j++) {
                company4thQtrSum += ws3dTable[i].regions[j].sales[3];
            }
        }
        wsCompanyTotal = new BigDecimal(company4thQtrSum);
        System.out.println();
        System.out.println("Company Total for 4th Qtr is: " + wsCompanyTotal);
    }

    /**
     * Performs end-of-job tasks.
     * COBOL: 3000-End-Job.
     */
    private void endJob() {
        System.out.println("3000-EOJ: ");
        System.out.println("Normally, I would have something to do here");
    }

    /**
     * The main method, entry point for execution.
     * @param args Command line arguments (not used).
     */
    public static void main(String[] args) {
        new Table2a().run();
    }
}