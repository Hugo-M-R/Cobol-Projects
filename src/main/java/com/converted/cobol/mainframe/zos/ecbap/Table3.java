package com.converted.cobol.mainframe.zos.ecbap;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Convertido de: TABLE3
 * Description: Program to test loading and processing tables.
 */
public class Table3 {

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
    private String[] wsStTable = new String[5]; // OCCURS 5 TIMES

    // 01 WS-STN-HOLD.
    private static final String WS_STN_HOLD = "0001000020000300004000050";

    // 01 WS-Simple-Num-Table-Storage.
    private int[] wsStnTable = new int[5]; // OCCURS 5 TIMES

    // 01 WS-STF-A-TAB.
    private int[] wsStfA = new int[5]; // OCCURS 5 TIMES

    // 01 WS-DT-HOLD.
    private static final String[] WS_DT_HOLD = {
        "DT-A1DTL11DTL12DTL13DTL14DTL15",
        "DT-A2DTL21DTL22DTL23DTL24DTL25",
        "DT-A3DTL31DTL32DTL33DTL34DTL35",
        "DT-A4DTL41DTL42DTL43DTL44DTL45",
        "DT-A5DTL51DTL52DTL53DTL54DTL55"
    };

    // 01 WS-Two-Dim-Table-Storage.
    static class WsDtTableEntry {
        // 18 WS-DT-A PIC X(05).
        String wsDtA;
        // 18 WS-DT-L2 OCCURS 5 TIMES.
        // 21 WS-DT-L2-B PIC X(05).
        String[] wsDtL2B = new String[5];
    }
    private WsDtTableEntry[] wsDtTable = new WsDtTableEntry[5]; // OCCURS 5 TIMES

    // 01 WS-DTN-HOLD.
    private static final String[] WS_DTN_HOLD = {
        "DT-A10100004000000000000000000",
        "DT-A20120004000000000000000000",
        "DT-A30150003000000000000000000",
        "DT-A40100002000000000000000000",
        "DT-A50120002000000000000000000"
    };

    // 01 WS-Two-Dim-Num-Table-Storage.
    static class WsDtnTableEntry {
        // 18 WS-DTN-A PIC X(05).
        String wsDtnA;
        // 18 WS-DTN-L2 OCCURS 5 TIMES.
        // 21 WS-DTN-L2-B PIC S999v99.
        BigDecimal[] wsDtnL2B = new BigDecimal[5];
    }
    private WsDtnTableEntry[] wsDtnTable = new WsDtnTableEntry[5]; // OCCURS 5 TIMES

    // 01 WS-DTHN-HOLD.
    private static final String[] WS_DTHN_HOLD = {
        "DT-H10010000100001000010000000",
        "DT-H20020000000003000010000000",
        "DT-H30050000500005000050000000",
        "DT-H40025000210002300027000000",
        "DT-H50011000120001300014000000"
    };

    // 01 WS-Two-Dim-HNum-Table-Storage.
    static class WsDthnTableEntry {
        // 18 WS-DTHN-A PIC X(05).
        String wsDthnA;
        // 18 WS-DTHN-L2 OCCURS 5 TIMES.
        // 21 WS-DTHN-L2-B PIC S99999.
        int[] wsDthnL2B = new int[5];
    }
    private WsDthnTableEntry[] wsDthnTable = new WsDthnTableEntry[5]; // OCCURS 5 TIMES

    // 01 WS-3D-HOLD.
    private static final String[][] WS_3D_HOLD = {
        { // WS-HOLD-3D-1
            "3D-A1", "A1LB1", "0010000100001000010000000", "A1LB2", "0020000200002000020000000",
            "A1LB3", "0030000300003000030000000", "A1LB4", "0040000400004000040000000",
            "A1LB5", "0050000500005000050000000"
        },
        { // WS-HOLD-3D-2
            "3D-A2", "A2LB1", "0010000100001000010000000", "A2LB2", "0020000200002000020000000",
            "A2LB3", "0030000300003000030000000", "A2LB4", "0040000400004000040000000",
            "A2LB5", "0050000500005000050000000"
        },
        { // WS-HOLD-3D-3
            "3D-A3", "A3LB1", "0010000100001000010000000", "A3LB2", "0020000200002000020000000",
            "A3LB3", "0030000300003000030000000", "A3LB4", "0040000400004000040000000",
            "A3LB5", "0050000500005000050000000"
        },
        { // WS-HOLD-3D-4
            "3D-A4", "A4LB1", "0010000100001000010000000", "A4LB2", "0020000200002000020000000",
            "A4LB3", "0030000300003000030000000", "A4LB4", "0040000400004000040000000",
            "A4LB5", "0050000500005000050000000"
        },
        { // WS-HOLD-3D-5
            "3D-A5", "A5LB1", "0010000100001000010000000", "A5LB2", "0020000200002000020000000",
            "A5LB3", "0030000300003000030000000", "A5LB4", "0040000400004000040000000",
            "A5LB5", "0050000500005000050000000"
        }
    };

    // 01 WS-TT-HOLD.
    private static final String[][] WS_TT_HOLD = {
        { // WS-HOLD-TT-1
            "TT-A1", "A1LB1B1LC1B1LC2B1LC3B1LC4B1LC5", "A1LB2B2LC1B2LC2B2LC3B2LC4B2LC5",
            "A1LB3B3LC1B3LC2B3LC3B3LC4B3LC5", "A1LB4B4LC1B4LC2B4LC3B4LC4B4LC5",
            "A1LB5B5LC1B5LC2B5LC3B5LC4B5LC5"
        },
        { // WS-HOLD-TT-2
            "TT-A2", "A2LB1B1LC1B1LC2B1LC3B1LC4B1LC5", "A2LB2B2LC1B2LC2B2LC3B2LC4B2LC5",
            "A2LB3B3LC1B3LC2B3LC3B3LC4B3LC5", "A2LB4B4LC1B4LC2B4LC3B4LC4B4LC5",
            "A2LB5B5LC1B5LC2B5LC3B5LC4B5LC5"
        },
        { // WS-HOLD-TT-3
            "TT-A3", "A3LB1B1LC1B1LC2B1LC3B1LC4B1LC5", "A3LB2B2LC1B2LC2B2LC3B2LC4B2LC5",
            "A3LB3B3LC1B3LC2B3LC3B3LC4B3LC5", "A3LB4B4LC1B4LC2B4LC3B4LC4B4LC5",
            "A3LB5B5LC1B5LC2B5LC3B5LC4B5LC5"
        },
        { // WS-HOLD-TT-4
            "TT-A4", "A4LB1B1LC1B1LC2B1LC3B1LC4B1LC5", "A4LB2B2LC1B2LC2B2LC3B2LC4B2LC5",
            "A4LB3B3LC1B3LC2B3LC3B3LC4B3LC5", "A4LB4B4LC1B4LC2B4LC3B4LC4B4LC5",
            "A4LB5B5LC1B5LC2B5LC3B5LC4B5LC5"
        },
        { // WS-HOLD-TT-5
            "TT-A5", "A5LB1B1LC1B1LC2B1LC3B1LC4B1LC5", "A5LB2B2LC1B2LC2B2LC3B2LC4B2LC5",
            "A5LB3B3LC1B3LC2B3LC3B3LC4B3LC5", "A5LB4B4LC1B4LC2B4LC3B4LC4B4LC5",
            "A5LB5B5LC1B5LC2B5LC3B5LC4B5LC5"
        }
    };

    // 01 WS-Three-Dim-Table-Storage.
    static class WsTtL3Entry {
        // 24 WS-TT-L3-C PIC X(05).
        String wsTtL3C;
    }
    static class WsTtL2Entry {
        // 21 WS-TT-L2-B PIC X(05).
        String wsTtL2B;
        // 21 WS-TT-L3 OCCURS 5 TIMES.
        String[] wsTtL3C = new String[5];
    }
    static class WsTtTableEntry {
        // 18 WS-TT-A PIC X(05).
        String wsTtA;
        // 18 WS-TT-L2 OCCURS 5 TIMES.
        WsTtL2Entry[] wsTtL2 = new WsTtL2Entry[5];
    }
    private WsTtTableEntry[] wsTtTable = new WsTtTableEntry[5]; // OCCURS 5 TIMES

    // 01 WS-3D-Index-Table-Storage.
    static class Ws3dL2Entry {
        // 21 WS-3D-L2-B PIC X(05).
        String ws3dL2B;
        // 21 WS-3D-L3 OCCURS 5 TIMES.
        // 24 WS-3D-L3-C PIC 9(05).
        int[] ws3dL3C = new int[5];
    }
    static class Ws3dTableEntry {
        // 18 WS-3D-A PIC X(05).
        String ws3dA;
        // 18 WS-3D-L2 OCCURS 5 TIMES.
        Ws3dL2Entry[] ws3dL2 = new Ws3dL2Entry[5];
    }
    private Ws3dTableEntry[] ws3dTable = new Ws3dTableEntry[5]; // OCCURS 5 TIMES

    // 01 WS-Company-Storage.
    private long wsRegionTotal = 0;
    private long wsDivisionTotal = 0;
    private long wsCompanyTotal = 0;

    //endregion

    /**
     * Ponto de entrada do programa.
     * @param args Argumentos da linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        new Table3().run();
    }

    /**
     * Equivalente ao parágrafo 0000-Mainline do COBOL.
     */
    public void run() {
        beginJob();
        process();
        endJob();
    }

    /**
     * Equivalente ao parágrafo 1000-Begin-Job.
     */
    private void beginJob() {
        loadOtherTables();
    }

    /**
     * Equivalente ao parágrafo 1100-Load-Other-Tables.
     * Carrega os dados das constantes 'HOLD' para as estruturas de tabela.
     */
    private void loadOtherTables() {
        // MOVE WS-ST-HOLD TO WS-ST-Table-Setup.
        for (int i = 0; i < 5; i++) {
            wsStTable[i] = WS_ST_HOLD.substring(i * 5, (i + 1) * 5);
        }

        // MOVE WS-DT-HOLD TO WS-DT-Table-Setup.
        for (int i = 0; i < 5; i++) {
            wsDtTable[i] = new WsDtTableEntry();
            String row = WS_DT_HOLD[i];
            wsDtTable[i].wsDtA = row.substring(0, 5);
            for (int j = 0; j < 5; j++) {
                wsDtTable[i].wsDtL2B[j] = row.substring(5 + (j * 5), 5 + ((j + 1) * 5));
            }
        }

        // MOVE WS-TT-HOLD TO WS-TT-Table-Setup.
        for (int i = 0; i < 5; i++) {
            wsTtTable[i] = new WsTtTableEntry();
            String[] block = WS_TT_HOLD[i];
            wsTtTable[i].wsTtA = block[0];
            for (int j = 0; j < 5; j++) {
                wsTtTable[i].wsTtL2[j] = new WsTtL2Entry();
                String row = block[j + 1];
                wsTtTable[i].wsTtL2[j].wsTtL2B = row.substring(0, 5);
                for (int k = 0; k < 5; k++) {
                    wsTtTable[i].wsTtL2[j].wsTtL3C[k] = row.substring(5 + (k * 5), 5 + ((k + 1) * 5));
                }
            }
        }

        // MOVE WS-3D-HOLD TO WS-3D-Table-Setup.
        for (int i = 0; i < 5; i++) {
            ws3dTable[i] = new Ws3dTableEntry();
            String[] block = WS_3D_HOLD[i];
            ws3dTable[i].ws3dA = block[0];
            for (int j = 0; j < 5; j++) {
                ws3dTable[i].ws3dL2[j] = new Ws3dL2Entry();
                ws3dTable[i].ws3dL2[j].ws3dL2B = block[1 + (j * 2)];
                String salesData = block[1 + (j * 2) + 1];
                for (int k = 0; k < 5; k++) {
                    String numStr = salesData.substring(k * 5, (k + 1) * 5);
                    ws3dTable[i].ws3dL2[j].ws3dL3C[k] = Integer.parseInt(numStr);
                }
            }
        }

        // MOVE WS-STN-HOLD TO WS-STN-Table-Setup.
        // MOVE WS-STN-HOLD TO WS-STF-A-TAB.
        for (int i = 0; i < 5; i++) {
            int val = Integer.parseInt(WS_STN_HOLD.substring(i * 5, (i + 1) * 5));
            wsStnTable[i] = val;
            wsStfA[i] = val;
        }

        // MOVE WS-DTN-HOLD TO WS-DTN-Table-Setup.
        for (int i = 0; i < 5; i++) {
            wsDtnTable[i] = new WsDtnTableEntry();
            String row = WS_DTN_HOLD[i];
            wsDtnTable[i].wsDtnA = row.substring(0, 5);
            for (int j = 0; j < 5; j++) {
                String numStr = row.substring(5 + (j * 5), 5 + ((j + 1) * 5));
                // PIC S999v99
                wsDtnTable[i].wsDtnL2B[j] = new BigDecimal(numStr).movePointLeft(2);
            }
        }

        // MOVE WS-DTHN-HOLD TO WS-DTHN-Table-Setup.
        for (int i = 0; i < 5; i++) {
            wsDthnTable[i] = new WsDthnTableEntry();
            String row = WS_DTHN_HOLD[i];
            wsDthnTable[i].wsDthnA = row.substring(0, 5);
            for (int j = 0; j < 5; j++) {
                String numStr = row.substring(5 + (j * 5), 5 + ((j + 1) * 5));
                // PIC S99999
                wsDthnTable[i].wsDthnL2B[j] = Integer.parseInt(numStr);
            }
        }
    }

    /**
     * Equivalente ao parágrafo 2000-Process.
     */
    private void process() {
        // Now, let's play with SEARCHing Tables.
        // O programa COBOL original não faz nada aqui além de exibir espaços.
        System.out.println();
        System.out.println();
        System.out.println();
    }

    /**
     * Equivalente ao parágrafo 3000-End-Job.
     */
    private void endJob() {
        System.out.println("3000-EOJ: ");
        System.out.println("Normally, I would have something to do here");
    }
}