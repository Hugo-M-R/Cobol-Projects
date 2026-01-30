package com.converted.cobol;

import java.math.BigDecimal;
import java.util.Arrays;

/**
 * Convertido de: TABLE2A
 * Description: Program to test loading and processing tables.
 * This version is just going to focus on 3D table processing.
 */
public class Table2a {

    // WORKING-STORAGE SECTION

    // 01 WS-Function-Storage.
    private BigDecimal maxSalary;
    private BigDecimal iOrdMax;
    private BigDecimal avgSalary;
    private BigDecimal salaryRange;
    private BigDecimal totalPayroll;

    // 01 WS-3D-HOLD.
    private static final String WS_3D_HOLD =
            // 12 WS-HOLD-3D-1.
            "3D-A1" + "A1LB1" + "0010000100001000010000000" +
            "A1LB2" + "0020000200002000020000000" +
            "A1LB3" + "0030000300003000030000000" +
            "A1LB4" + "0040000400004000040000000" +
            "A1LB5" + "0050000500005000050000000" +
            // 12 WS-HOLD-3D-2.
            "3D-A2" + "A2LB1" + "0010000100001000010000000" +
            "A2LB2" + "0020000200002000020000000" +
            "A2LB3" + "0030000300003000030000000" +
            "A2LB4" + "0040000400004000040000000" +
            "A2LB5" + "0050000500005000050000000" +
            // 12 WS-HOLD-3D-3.
            "3D-A3" + "A3LB1" + "0010000100001000010000000" +
            "A3LB2" + "0020000200002000020000000" +
            "A3LB3" + "0030000300003000030000000" +
            "A3LB4" + "0040000400004000040000000" +
            "A3LB5" + "0050000500005000050000000" +
cv            // 12 WS-HOLD-3D-4.
            "3D-A4" + "A4LB1" + "0010000100001000010000000" +
            "A4LB2" + "0020000200002000020000000" +
            "A4LB3" + "0030000300003000030000000" +
            "A4LB4" + "0040000400004000040000000" +
            "A4LB5" + "0050000500005000050000000" +
            // 12 WS-HOLD-3D-5.
            "3D-A5" + "A5LB1" + "0010000100001000010000000" +
            "A5LB2" + "0020000200002000020000000" +
            "A5LB3" + "0030000300003000030000000" +
            "A5LB4" + "0040000400004000040000000" +
            "A5LB5" + "0050000500005000050000000";

    // Classes internas para representar a estrutura da tabela COBOL
    // 15 WS-3D-Table OCCURS 5 TIMES
    static class Ws3dTable {
        // 18 WS-3D-A PIC X(05).
        String ws3dA;
        // 18 WS-3D-L2 OCCURS 5 TIMES
        Ws3dL2[] ws3dL2 = new Ws3dL2[5];
    }

    // 18 WS-3D-L2 OCCURS 5 TIMES
    static class Ws3dL2 {
        // 21 WS-3D-L2-B PIC X(05).
        String ws3dL2B;
        // 21 WS-3D-L3 OCCURS 5 TIMES
        // 24 WS-3D-L3-C PIC 9(05).
        int[] ws3dL3C = new int[5];
    }

    // 01 WS-3D-Index-Table-Storage.
    private Ws3dTable[] ws3dTable = new Ws3dTable[5];

    // 01 WS-Company-Storage.
    private BigDecimal wsRegionTotal;
    private BigDecimal wsDivisionTotal;
    private BigDecimal wsCompanyTotal;

    /**
     * Construtor: Inicializa as estruturas de dados.
     */
    public Table2a() {
        for (int i = 0; i < 5; i++) {
            ws3dTable[i] = new Ws3dTable();
            for (int j = 0; j < 5; j++) {
                ws3dTable[i].ws3dL2[j] = new Ws3dL2();
            }
        }
        initializeCompanyStorage();
        initializeFunctionStorage();
    }

    private void initializeCompanyStorage() {
        // Corresponde a INITIALIZE em COBOL
        wsRegionTotal = BigDecimal.ZERO;
        wsDivisionTotal = BigDecimal.ZERO;
        wsCompanyTotal = BigDecimal.ZERO;
    }

    private void initializeFunctionStorage() {
        maxSalary = BigDecimal.ZERO;
        iOrdMax = BigDecimal.ZERO;
        avgSalary = BigDecimal.ZERO;
        salaryRange = BigDecimal.ZERO;
        totalPayroll = BigDecimal.ZERO;
    }

    /**
     * Ponto de entrada principal da aplicação.
     * @param args Argumentos da linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        new Table2a().run();
    }

    /**
     * Executa a lógica principal do programa.
     * Corresponde a 0000-Mainline.
     */
    public void run() {
        beginJob();
        process();
        endJob();
        // GOBACK em COBOL
    }

    /**
     * Corresponde a 1000-Begin-Job.
     */
    private void beginJob() {
        loadOtherTables();
    }

    /**
     * Carrega os dados hardcoded na estrutura da tabela.
     * Corresponde a 1100-Load-Other-Tables.
     * MOVE WS-3D-HOLD TO WS-3D-Table-Setup.
     */
    private void loadOtherTables() {
        int offset = 0;
        for (int i = 0; i < 5; i++) { // Division loop (WS-3D1-IDX)
            ws3dTable[i].ws3dA = WS_3D_HOLD.substring(offset, offset + 5);
            offset += 5;
            for (int j = 0; j < 5; j++) { // Region loop (WS-3D2-IDX)
                ws3dTable[i].ws3dL2[j].ws3dL2B = WS_3D_HOLD.substring(offset, offset + 5);
                offset += 5;
                String salesData = WS_3D_HOLD.substring(offset, offset + 25);
                offset += 25;
                int salesOffset = 0;
                for (int k = 0; k < 5; k++) { // Sales data loop (WS-3D3-IDX)
                    String numStr = salesData.substring(salesOffset, salesOffset + 5);
                    ws3dTable[i].ws3dL2[j].ws3dL3C[k] = Integer.parseInt(numStr);
                    salesOffset += 5;
                }
            }
        }
    }

    /**
     * Executa o processamento principal da tabela.
     * Corresponde a 2000-Process.
     */
    private void process() {
        // DISPLAY "This is the 3D Indexed Table:"
        System.out.println("This is the 3D Indexed Table:");
        System.out.println("Index-Varying:");
        // PERFORM VARYING WS-3D1-IDX FROM 1 BY 1 UNTIL WS-3D1-IDX > 5
        for (int i = 0; i < 5; i++) {
            System.out.println("WS-3D-Table Entry: " + ws3dTable[i].ws3dA);
            // PERFORM VARYING WS-3D2-IDX FROM 1 BY 1 UNTIL WS-3D2-IDX > 5
            for (int j = 0; j < 5; j++) {
                System.out.println("      WS-3D-SUB Entry: " + ws3dTable[i].ws3dL2[j].ws3dL2B);
                // PERFORM VARYING WS-3D3-IDX FROM 1 BY 1 UNTIL WS-3D3-IDX > 5
                for (int k = 0; k < 5; k++) {
                    System.out.println("           WS-3D-SUB-SUB Entry: " + ws3dTable[i].ws3dL2[j].ws3dL3C[k]);
                }
            }
        }
        System.out.println();

        // Step 1: Sum the 4 numbers from each region and put that total in spot 5.
        // PERFORM VARYING WS-3D1-IDX FROM 1 BY 1 UNTIL WS-3D1-IDX > 5
        for (int i = 0; i < 5; i++) {
            // PERFORM VARYING WS-3D2-IDX FROM 1 BY 1 UNTIL WS-3D2-IDX > 5
            for (int j = 0; j < 5; j++) {
                // COMPUTE WS-3D-L3-C(i, j, 5) = FUNCTION SUM(WS-3D-L3-C(i, j, ALL))
                int[] currentRegionData = ws3dTable[i].ws3dL2[j].ws3dL3C;
                int regionSum = Arrays.stream(currentRegionData).sum();
                currentRegionData[4] = regionSum;
                System.out.println("Region within Division Total: " + currentRegionData[4]);
            }
        }

        // Calculating for Division
        // PERFORM VARYING WS-3D1-IDX FROM 1 BY 1 UNTIL WS-3D1-IDX > 5
        for (int i = 0; i < 5; i++) {
            // COMPUTE WS-Division-Total = FUNCTION SUM(WS-3D-L3-C(i, ALL, 5))
            BigDecimal divisionTotal = BigDecimal.ZERO;
            for (int j = 0; j < 5; j++) {
                divisionTotal = divisionTotal.add(BigDecimal.valueOf(ws3dTable[i].ws3dL2[j].ws3dL3C[4]));
            }
            this.wsDivisionTotal = divisionTotal;
            System.out.println("Division within Company Total: " + this.wsDivisionTotal);
        }
        System.out.println();

        // Calculate for company
        // COMPUTE WS-Company-Total = FUNCTION SUM(WS-3D-L3-C(ALL, ALL, 5))
        BigDecimal companyTotal = BigDecimal.ZERO;
        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 5; j++) {
                companyTotal = companyTotal.add(BigDecimal.valueOf(ws3dTable[i].ws3dL2[j].ws3dL3C[4]));
            }
        }
        this.wsCompanyTotal = companyTotal;
        System.out.println("Company Total: " + this.wsCompanyTotal);

        // Now, can we calculate and print subtotals in one go.
        System.out.println();
        System.out.println();
        System.out.println();

        // Start from scratch:
        // MOVE WS-3D-HOLD TO WS-3D-Table-Setup.
        loadOtherTables();
        // INITIALIZE WS-Region-Total, WS-Division-Total, WS-Company-Total.
        initializeCompanyStorage();

        // PERFORM VARYING WS-3D1-IDX FROM 1 BY 1 UNTIL WS-3D1-IDX > 5
        for (int i = 0; i < 5; i++) {
            // PERFORM VARYING WS-3D2-IDX FROM 1 BY 1 UNTIL WS-3D2-IDX > 5
            for (int j = 0; j < 5; j++) {
                // COMPUTE WS-3D-L3-C(i, j, 5) = FUNCTION SUM(WS-3D-L3-C(i, j, ALL))
                int[] currentRegionData = ws3dTable[i].ws3dL2[j].ws3dL3C;
                int regionSum = Arrays.stream(currentRegionData).sum();
                currentRegionData[4] = regionSum;
                System.out.println("Total for Region: " + ws3dTable[i].ws3dL2[j].ws3dL2B + " is " + currentRegionData[4]);
            }
            // COMPUTE WS-Division-Total = FUNCTION SUM(WS-3D-L3-C(i, ALL, 5))
            BigDecimal divisionTotal = BigDecimal.ZERO;
            for (int j = 0; j < 5; j++) {
                divisionTotal = divisionTotal.add(BigDecimal.valueOf(ws3dTable[i].ws3dL2[j].ws3dL3C[4]));
            }
            this.wsDivisionTotal = divisionTotal;
            System.out.println("Total for Division: " + ws3dTable[i].ws3dA + " is " + this.wsDivisionTotal);
            System.out.println();
        }

        // COMPUTE WS-Company-Total = FUNCTION SUM(WS-3D-L3-C(ALL, ALL, 5))
        companyTotal = BigDecimal.ZERO;
        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 5; j++) {
                companyTotal = companyTotal.add(BigDecimal.valueOf(ws3dTable[i].ws3dL2[j].ws3dL3C[4]));
            }
        }
        this.wsCompanyTotal = companyTotal;
        System.out.println();
        System.out.println("Company Total: " + this.wsCompanyTotal);

        // Show me the numbers for each region for the 4th term.
        System.out.println();
        System.out.println();
        System.out.println();

        // PERFORM VARYING WS-3D1-IDX FROM 1 BY 1 UNTIL WS-3D1-IDX > 5
        for (int i = 0; i < 5; i++) {
            // PERFORM VARYING WS-3D2-IDX FROM 1 BY 1 UNTIL WS-3D2-IDX > 5
            for (int j = 0; j < 5; j++) {
                System.out.println("Region " + ws3dTable[i].ws3dL2[j].ws3dL2B +
                        " Total for the 4th Qtr is: " + ws3dTable[i].ws3dL2[j].ws3dL3C[3]);
            }
            // COMPUTE WS-Division-Total = FUNCTION SUM(WS-3D-L3-C(i, ALL, 4))
            BigDecimal divisionTotal4thQtr = BigDecimal.ZERO;
            for (int j = 0; j < 5; j++) {
                divisionTotal4thQtr = divisionTotal4thQtr.add(BigDecimal.valueOf(ws3dTable[i].ws3dL2[j].ws3dL3C[3]));
            }
            this.wsDivisionTotal = divisionTotal4thQtr;
            System.out.println("Division " + ws3dTable[i].ws3dA +
                    " Total for 4th Qtr is: " + this.wsDivisionTotal);
            System.out.println();
        }

        // COMPUTE WS-Company-Total = FUNCTION SUM(WS-3D-L3-C(ALL, ALL, 4))
        BigDecimal companyTotal4thQtr = BigDecimal.ZERO;
        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 5; j++) {
                companyTotal4thQtr = companyTotal4thQtr.add(BigDecimal.valueOf(ws3dTable[i].ws3dL2[j].ws3dL3C[3]));
            }
        }
        this.wsCompanyTotal = companyTotal4thQtr;
        System.out.println();
        System.out.println("Company Total for 4th Qtr is: " + this.wsCompanyTotal);
    }

    /**
     * Finaliza o job.
     * Corresponde a 3000-End-Job.
     */
    private void endJob() {
        System.out.println("3000-EOJ: ");
        System.out.println("Normally, I would have something to do here");
    }
}