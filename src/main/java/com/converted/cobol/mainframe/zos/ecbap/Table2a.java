package com.converted.cobol.mainframe.zos.ecbap;

import java.math.BigDecimal;
import java.util.Arrays;

/**
 * Convertido de: TABLE2A
 * Description: Program to test loading and processing 3D tables.
 */
public class Table2a {

    // COBOL: WORKING-STORAGE SECTION

    // region WS-Function-Storage
    // These variables are defined in COBOL but not used in the procedure.
    // Declared here for fidelity.
    private BigDecimal maxSalary;
    private BigDecimal iOrdMax;
    private BigDecimal avgSalary;
    private BigDecimal salaryRange;
    private BigDecimal totalPayroll;
    // endregion

    // region WS-3D-HOLD
    // This constant represents the hardcoded data used to load the table.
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
    // endregion

    // region Data Structures for 3D Table
    // Corresponds to WS-3D-Table OCCURS 5 TIMES
    static class Ws3dTable {
        String ws3dA; // PIC X(05)
        Ws3dL2[] ws3dL2 = new Ws3dL2[5];
    }

    // Corresponds to WS-3D-L2 OCCURS 5 TIMES
    static class Ws3dL2 {
        String ws3dL2B; // PIC X(05)
        BigDecimal[] ws3dL3C = new BigDecimal[5]; // PIC 9(05)
    }

    // Array for the 3D table
    private Ws3dTable[] ws3dTable = new Ws3dTable[5];
    // endregion

    // region WS-Company-Storage
    private BigDecimal wsRegionTotal;
    private BigDecimal wsDivisionTotal;
    private BigDecimal wsCompanyTotal;
    // endregion

    /**
     * Ponto de entrada do programa.
     * @param args Argumentos da linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        new Table2a().run();
    }

    /**
     * Método principal que executa a lógica do programa COBOL.
     * COBOL: 0000-Mainline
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
     * COBOL: 1000-Begin-Job
     */
    private void beginJob() {
        // COBOL: PERFORM 1100-Load-Other-Tables
        loadOtherTables();
    }

    /**
     * Carrega os dados hardcoded na estrutura da tabela 3D.
     * COBOL: 1100-Load-Other-Tables
     */
    private void loadOtherTables() {
        // COBOL: MOVE WS-3D-HOLD TO WS-3D-Table-Setup.
        int offset = 0;
        for (int i = 0; i < 5; i++) { // Division loop (WS-3D1-IDX)
            ws3dTable[i] = new Ws3dTable();
            ws3dTable[i].ws3dA = WS_3D_HOLD.substring(offset, offset + 5);
            offset += 5;
            for (int j = 0; j < 5; j++) { // Region loop (WS-3D2-IDX)
                ws3dTable[i].ws3dL2[j] = new Ws3dL2();
                ws3dTable[i].ws3dL2[j].ws3dL2B = WS_3D_HOLD.substring(offset, offset + 5);
                offset += 5;
                String salesData = WS_3D_HOLD.substring(offset, offset + 25);
                offset += 25;
                for (int k = 0; k < 5; k++) { // Sales data loop (WS-3D3-IDX)
                    String salesValueStr = salesData.substring(k * 5, (k * 5) + 5);
                    ws3dTable[i].ws3dL2[j].ws3dL3C[k] = new BigDecimal(salesValueStr);
                }
            }
        }
    }

    /**
     * Contém a lógica principal de processamento e cálculo.
     * COBOL: 2000-Process
     */
    private void process() {
        // Debug display of the loaded table
        System.out.println("This is the 3D Indexed Table:");
        System.out.println("Index-Varying:");
        for (int i = 0; i < 5; i++) {
            System.out.println("WS-3D-Table Entry: " + ws3dTable[i].ws3dA);
            for (int j = 0; j < 5; j++) {
                System.out.println("      WS-3D-SUB Entry: " + ws3dTable[i].ws3dL2[j].ws3dL2B);
                for (int k = 0; k < 5; k++) {
                    System.out.println("           WS-3D-SUB-SUB Entry: " + ws3dTable[i].ws3dL2[j].ws3dL3C[k]);
                }
            }
        }
        System.out.println();

        // Step 1: Sum the numbers for each region and store the total in the 5th position.
        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 5; j++) {
                // COBOL: COMPUTE WS-3D-L3-C(i, j, 5) = FUNCTION SUM(WS-3D-L3-C(i, j, ALL))
                BigDecimal regionSum = Arrays.stream(ws3dTable[i].ws3dL2[j].ws3dL3C)
                                             .reduce(BigDecimal.ZERO, BigDecimal::add);
                ws3dTable[i].ws3dL2[j].ws3dL3C[4] = regionSum;
                System.out.println("Region within Division Total: " + ws3dTable[i].ws3dL2[j].ws3dL3C[4]);
            }
        }

        // Calculate totals for each Division
        for (int i = 0; i < 5; i++) {
            // COBOL: COMPUTE WS-Division-Total = FUNCTION SUM(WS-3D-L3-C(i, ALL, 5))
            BigDecimal divisionSum = BigDecimal.ZERO;
            for (int j = 0; j < 5; j++) {
                divisionSum = divisionSum.add(ws3dTable[i].ws3dL2[j].ws3dL3C[4]);
            }
            wsDivisionTotal = divisionSum;
            System.out.println("Division within Company Total: " + wsDivisionTotal);
        }
        System.out.println();

        // Calculate total for the Company
        // COBOL: COMPUTE WS-Company-Total = FUNCTION SUM(WS-3D-L3-C(ALL, ALL, 5))
        BigDecimal companySum = BigDecimal.ZERO;
        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 5; j++) {
                companySum = companySum.add(ws3dTable[i].ws3dL2[j].ws3dL3C[4]);
            }
        }
        wsCompanyTotal = companySum;
        System.out.println("Company Total: " + wsCompanyTotal);

        // --- Start from scratch: Recalculate and print subtotals in one go ---
        System.out.println();
        System.out.println();
        System.out.println();

        // COBOL: MOVE WS-3D-HOLD TO WS-3D-Table-Setup.
        loadOtherTables();
        // COBOL: INITIALIZE WS-Region-Total, WS-Division-Total, WS-Company-Total.
        wsRegionTotal = BigDecimal.ZERO;
        wsDivisionTotal = BigDecimal.ZERO;
        wsCompanyTotal = BigDecimal.ZERO;

        for (int i = 0; i < 5; i++) { // Division loop
            for (int j = 0; j < 5; j++) { // Region loop
                // COBOL: COMPUTE WS-3D-L3-C(i, j, 5) = FUNCTION SUM(WS-3D-L3-C(i, j, ALL))
                BigDecimal regionSum = Arrays.stream(ws3dTable[i].ws3dL2[j].ws3dL3C)
                                             .reduce(BigDecimal.ZERO, BigDecimal::add);
                ws3dTable[i].ws3dL2[j].ws3dL3C[4] = regionSum;
                System.out.println("Total for Region: " + ws3dTable[i].ws3dL2[j].ws3dL2B + " is " + ws3dTable[i].ws3dL2[j].ws3dL3C[4]);
            }
            // COBOL: COMPUTE WS-Division-Total = FUNCTION SUM(WS-3D-L3-C(i, ALL, 5))
            BigDecimal divisionSum = BigDecimal.ZERO;
            for (int j = 0; j < 5; j++) {
                divisionSum = divisionSum.add(ws3dTable[i].ws3dL2[j].ws3dL3C[4]);
            }
            wsDivisionTotal = divisionSum;
            System.out.println("Total for Division: " + ws3dTable[i].ws3dA + " is " + wsDivisionTotal);
            System.out.println();
        }

        // COBOL: COMPUTE WS-Company-Total = FUNCTION SUM(WS-3D-L3-C(ALL, ALL, 5))
        companySum = BigDecimal.ZERO;
        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 5; j++) {
                companySum = companySum.add(ws3dTable[i].ws3dL2[j].ws3dL3C[4]);
            }
        }
        wsCompanyTotal = companySum;
        System.out.println();
        System.out.println("Company Total: " + wsCompanyTotal);

        // --- Show numbers for the 4th term (4th quarter) ---
        System.out.println();
        System.out.println();
        System.out.println();

        for (int i = 0; i < 5; i++) { // Division loop
            for (int j = 0; j < 5; j++) { // Region loop
                // COBOL: DISPLAY ... WS-3D-L3-C(i, j, 4)
                System.out.println("Region " + ws3dTable[i].ws3dL2[j].ws3dL2B + " Total for the 4th Qtr is: " + ws3dTable[i].ws3dL2[j].ws3dL3C[3]);
            }
            // COBOL: COMPUTE WS-Division-Total = FUNCTION SUM(WS-3D-L3-C(i, ALL, 4))
            BigDecimal divisionQtrSum = BigDecimal.ZERO;
            for (int j = 0; j < 5; j++) {
                divisionQtrSum = divisionQtrSum.add(ws3dTable[i].ws3dL2[j].ws3dL3C[3]);
            }
            wsDivisionTotal = divisionQtrSum;
            System.out.println("Division " + ws3dTable[i].ws3dA + " Total for 4th Qtr is: " + wsDivisionTotal);
            System.out.println();
        }

        // COBOL: COMPUTE WS-Company-Total = FUNCTION SUM(WS-3D-L3-C(ALL, ALL, 4))
        BigDecimal companyQtrSum = BigDecimal.ZERO;
        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 5; j++) {
                companyQtrSum = companyQtrSum.add(ws3dTable[i].ws3dL2[j].ws3dL3C[3]);
            }
        }
        wsCompanyTotal = companyQtrSum;
        System.out.println();
        System.out.println("Company Total for 4th Qtr is: " + wsCompanyTotal);
    }

    /**
     * COBOL: 3000-End-Job
     */
    private void endJob() {
        System.out.println("3000-EOJ: ");
        System.out.println("Normally, I would have something to do here");
    }
}