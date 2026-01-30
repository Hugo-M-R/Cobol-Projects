package com.converted.cobol;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Arrays;
import java.util.Comparator;
import java.util.OptionalInt;
import java.util.stream.IntStream;

/**
 * Convertido de: TABLE1
 * Description: Program to test loading and processing tables.
 */
public class Table1 {

    //region Estruturas de Dados (WORKING-STORAGE)

    // Classes internas para estruturas de dados aninhadas
    // 01 WS-Simple-Table-Storage.
    static class WsStTableEntry {
        String wsStA; // 18 WS-ST-A PIC X(05).
    }

    // 01 WS-Simple-Num-Table-Storage.
    static class WsStnTableEntry {
        int wsStnA; // 18 WS-STN-A PIC 9(05).
    }

    // 01 WS-Two-Dim-Table-Storage.
    static class WsDtTableEntry {
        String wsDtA; // 18 WS-DT-A PIC X(05).
        String[] wsDtL2B = new String[5]; // 18 WS-DT-L2 OCCURS 5 TIMES. 21 WS-DT-L2-B PIC X(05).
    }

    // 01 WS-Two-Dim-Num-Table-Storage.
    static class WsDtnTableEntry {
        String wsDtnA; // 18 WS-DTN-A PIC X(05).
        BigDecimal[] wsDtnL2B = new BigDecimal[5]; // 18 WS-DTN-L2 OCCURS 5 TIMES. 21 WS-DTN-L2-B PIC S999v99.
    }

    // 01 WS-Two-Dim-HNum-Table-Storage.
    static class WsDthnTableEntry {
        String wsDthnA; // 18 WS-DTHN-A PIC X(05).
        int[] wsDthnL2B = new int[5]; // 18 WS-DTHN-L2 OCCURS 5 TIMES. 21 WS-DTHN-L2-B PIC S99999.
    }

    // 01 WS-Three-Dim-Table-Storage.
    static class WsTtL2Entry {
        String wsTtL2B; // 21 WS-TT-L2-B PIC X(05).
        String[] wsTtL3C = new String[5]; // 21 WS-TT-L3 OCCURS 5 TIMES. 24 WS-TT-L3-C PIC X(05).
    }
    static class WsTtTableEntry {
        String wsTtA; // 18 WS-TT-A PIC X(05).
        WsTtL2Entry[] wsTtL2 = new WsTtL2Entry[5]; // 18 WS-TT-L2 OCCURS 5 TIMES.
    }

    // 01 WS-3D-Index-Table-Storage.
    static class WsTiL2Entry {
        String wsTiL2B; // 21 WS-TI-L2-B PIC X(05).
        String[] wsTiL3C = new String[5]; // 21 WS-TI-L3 OCCURS 5 TIMES. 24 WS-TI-L3-C PIC X(05).
    }
    static class WsTiTableEntry {
        String wsTiA; // 18 WS-TI-A PIC X(05).
        WsTiL2Entry[] wsTiL2 = new WsTiL2Entry[5]; // 18 WS-TI-L2 OCCURS 5 TIMES.
    }

    // Constantes para dados embutidos (HOLD areas)
    private static final String WS_ST_HOLD = "ST-A1ST-A2ST-A3ST-A4ST-A5";
    private static final String WS_STN_HOLD = "0001000020000300004000050";
    private static final String WS_DT_HOLD =
            "DT-A1DTL11DTL12DTL13DTL14DTL15" +
            "DT-A2DTL21DTL22DTL23DTL24DTL25" +
            "DT-A3DTL31DTL32DTL33DTL34DTL35" +
            "DT-A4DTL41DTL42DTL43DTL44DTL45" +
            "DT-A5DTL51DTL52DTL53DTL54DTL55";
    private static final String WS_DTN_HOLD =
            "DT-A10100004000000000000000000" +
            "DT-A20120004000000000000000000" +
            "DT-A30150003000000000000000000" +
            "DT-A40100002000000000000000000" +
            "DT-A50120002000000000000000000";
    private static final String WS_DTHN_HOLD =
            "DT-H10010000100001000010000000" +
            "DT-H20020000000003000010000000" +
            "DT-H30050000500005000050000000" +
            "DT-H40025000210002300027000000" +
            "DT-H50011000120001300014000000";
    private static final String WS_TT_HOLD =
            "TT-A1" + "A1LB1B1LC1B1LC2B1LC3B1LC4B1LC5" + "A1LB2B2LC1B2LC2B2LC3B2LC4B2LC5" + "A1LB3B3LC1B3LC2B3LC3B3LC4B3LC5" + "A1LB4B4LC1B4LC2B4LC3B4LC4B4LC5" + "A1LB5B5LC1B5LC2B5LC3B5LC4B5LC5" +
            "TT-A2" + "A2LB1B1LC1B1LC2B1LC3B1LC4B1LC5" + "A2LB2B2LC1B2LC2B2LC3B2LC4B2LC5" + "A2LB3B3LC1B3LC2B3LC3B3LC4B3LC5" + "A2LB4B4LC1B4LC2B4LC3B4LC4B4LC5" + "A2LB5B5LC1B5LC2B5LC3B5LC4B5LC5" +
            "TT-A3" + "A3LB1B1LC1B1LC2B1LC3B1LC4B1LC5" + "A3LB2B2LC1B2LC2B2LC3B2LC4B2LC5" + "A3LB3B3LC1B3LC2B3LC3B3LC4B3LC5" + "A3LB4B4LC1B4LC2B4LC3B4LC4B4LC5" + "A3LB5B5LC1B5LC2B5LC3B5LC4B5LC5" +
            "TT-A4" + "A4LB1B1LC1B1LC2B1LC3B1LC4B1LC5" + "A4LB2B2LC1B2LC2B2LC3B2LC4B2LC5" + "A4LB3B3LC1B3LC2B3LC3B3LC4B3LC5" + "A4LB4B4LC1B4LC2B4LC3B4LC4B4LC5" + "A4LB5B5LC1B5LC2B5LC3B5LC4B5LC5" +
            "TT-A5" + "A5LB1B1LC1B1LC2B1LC3B1LC4B1LC5" + "A5LB2B2LC1B2LC2B2LC3B2LC4B2LC5" + "A5LB3B3LC1B3LC2B3LC3B3LC4B3LC5" + "A5LB4B4LC1B4LC2B4LC3B4LC4B4LC5" + "A5LB5B5LC1B5LC2B5LC3B5LC4B5LC5";

    // Variáveis de status de arquivo
    private String wsTlStatus;
    private boolean wsTlEof;
    private int wsTlRecordsRead;

    // Variáveis para funções
    private BigDecimal maxSalary;
    private BigDecimal iOrdMax;
    private BigDecimal avgSalary;
    private BigDecimal salaryRange;
    private BigDecimal totalPayroll;

    // Tabelas e subscritos
    private int wsStSub;
    private WsStTableEntry[] wsStTable = new WsStTableEntry[5];

    private int wsStnSub;
    private WsStnTableEntry[] wsStnTable = new WsStnTableEntry[5];

    private int wsStfSub;
    private int[] wsStfA = new int[5];

    private int wsDtSub1;
    private int wsDtSub2;
    private WsDtTableEntry[] wsDtTable = new WsDtTableEntry[5];

    private int wsDtnSub1;
    private int wsDtnSub2;
    private WsDtnTableEntry[] wsDtnTable = new WsDtnTableEntry[5];

    private int wsDthnSub1;
    private int wsDthnSub2;
    private WsDthnTableEntry[] wsDthnTable = new WsDthnTableEntry[5];

    private int wsTtSub1;
    private int wsTtSub2;
    private int wsTtSub3;
    private WsTtTableEntry[] wsTtTable = new WsTtTableEntry[5];

    private WsTiTableEntry[] wsTiTable = new WsTiTableEntry[5];

    // Tabela de tamanho variável
    private static final int WS_TYPE_MAX_ELEMENT_COUNTER = 10;
    private int wsTypeOccursDepCounter;
    private String[] wsTypeTable = new String[WS_TYPE_MAX_ELEMENT_COUNTER];

    //endregion

    /**
     * Construtor: Inicializa as estruturas de dados.
     */
    public Table1() {
        initializeDataStructures();
    }

    /**
     * Inicializa todas as arrays e seus elementos para evitar NullPointerExceptions.
     */
    private void initializeDataStructures() {
        for (int i = 0; i < 5; i++) {
            wsStTable[i] = new WsStTableEntry();
            wsStnTable[i] = new WsStnTableEntry();
            wsDtTable[i] = new WsDtTableEntry();
            wsDtnTable[i] = new WsDtnTableEntry();
            for (int j = 0; j < 5; j++) {
                wsDtnTable[i].wsDtnL2B[j] = BigDecimal.ZERO;
            }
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
     * Ponto de entrada principal da lógica do programa.
     * Corresponde a 0000-Mainline.
     */
    public void run() {
        beginJob();
        process();
        endJob();
    }

    /**
     * Corresponde a 1000-Begin-Job.
     */
    private void beginJob() {
        loadTypeTable();
        loadOtherTables();
    }

    /**
     * Corresponde a 1010-Load-Type-Table.
     * Lê o arquivo TABLOAD e popula a tabela wsTypeTable.
     */
    private void loadTypeTable() {
        try (BufferedReader tabloadReader = new BufferedReader(new FileReader("TABLOAD"))) {
            int wsTypeIdx = 1; // COBOL index is 1-based
            while (!wsTlEof) {
                // Corresponde a 1015-Load-Type
                String tlRec = tabloadReader.readLine();
                if (tlRec == null) {
                    wsTlEof = true;
                    wsTlStatus = "10";
                } else {
                    wsTlStatus = "00";
                }

                if ("00".equals(wsTlStatus)) {
                    if (wsTypeIdx > WS_TYPE_MAX_ELEMENT_COUNTER) {
                        System.err.println("** ERROR **: Table overflow during load. Increase WS-Type-Table-Storage.");
                        System.exit(9);
                    }
                    wsTypeTable[wsTypeIdx - 1] = tlRec.substring(0, Math.min(tlRec.length(), 3));
                    wsTypeIdx++;
                    wsTlRecordsRead++;
                } else if (!wsTlEof) {
                    System.err.println("** ERROR **: 1015-TABLOAD");
                    System.err.println("Read TABLOAD Failed.");
                    System.err.println("File Status: " + wsTlStatus);
                    System.exit(8);
                }
            }
        } catch (FileNotFoundException e) {
            System.err.println("** ERROR **: 1015-TABLOAD");
            System.err.println("Read TABLOAD Failed. File not found: TABLOAD");
            System.err.println("File Status: 35");
            System.exit(8);
        } catch (IOException e) {
            System.err.println("** ERROR **: 1015-TABLOAD");
            System.err.println("Read TABLOAD Failed.");
            System.err.println("File Status: 30");
            System.exit(8);
        }

        wsTypeOccursDepCounter = wsTlRecordsRead;
        verifyTypeTable();
    }

    /**
     * Corresponde a 1099-Verify-Type-Table.
     */
    private void verifyTypeTable() {
        System.out.println("1099-Verify-Type-Table: Running");
        System.out.print("WS-Type-Table: ");
        for (int i = 0; i < wsTypeOccursDepCounter; i++) {
            System.out.print(wsTypeTable[i] + " ");
        }
        System.out.println();

        if (wsTypeOccursDepCounter > WS_TYPE_MAX_ELEMENT_COUNTER) {
            System.err.println("** ERROR **: 1099-Verify-Type-Table");
            System.err.println("WS table size is too small for file.");
            System.err.println("Increase WS-Type-Table-Storage variables.");
            System.exit(9);
        }
    }

    /**
     * Corresponde a 1100-Load-Other-Tables.
     * Popula as tabelas da Working-Storage a partir das constantes HOLD.
     */
    private void loadOtherTables() {
        // MOVE WS-ST-HOLD TO WS-ST-Table-Setup.
        for (int i = 0; i < 5; i++) {
            wsStTable[i].wsStA = WS_ST_HOLD.substring(i * 5, (i + 1) * 5);
        }

        // MOVE WS-STN-HOLD TO WS-STN-Table-Setup.
        // MOVE WS-STN-HOLD TO WS-STF-A-TAB.
        for (int i = 0; i < 5; i++) {
            int val = Integer.parseInt(WS_STN_HOLD.substring(i * 5, (i + 1) * 5));
            wsStnTable[i].wsStnA = val;
            wsStfA[i] = val;
        }

        // MOVE WS-DT-HOLD TO WS-DT-Table-Setup.
        for (int i = 0; i < 5; i++) {
            int baseOffset = i * 30;
            wsDtTable[i].wsDtA = WS_DT_HOLD.substring(baseOffset, baseOffset + 5);
            for (int j = 0; j < 5; j++) {
                int l2Offset = baseOffset + 5 + (j * 5);
                wsDtTable[i].wsDtL2B[j] = WS_DT_HOLD.substring(l2Offset, l2Offset + 5);
            }
        }

        // MOVE WS-DTN-HOLD TO WS-DTN-Table-Setup.
        for (int i = 0; i < 5; i++) {
            int baseOffset = i * 30;
            wsDtnTable[i].wsDtnA = WS_DTN_HOLD.substring(baseOffset, baseOffset + 5);
            for (int j = 0; j < 5; j++) {
                int l2Offset = baseOffset + 5 + (j * 5);
                String numStr = WS_DTN_HOLD.substring(l2Offset, l2Offset + 5);
                wsDtnTable[i].wsDtnL2B[j] = new BigDecimal(numStr).movePointLeft(2);
            }
        }

        // MOVE WS-DTHN-HOLD TO WS-DTHN-Table-Setup.
        for (int i = 0; i < 5; i++) {
            int baseOffset = i * 30;
            wsDthnTable[i].wsDthnA = WS_DTHN_HOLD.substring(baseOffset, baseOffset + 5);
            for (int j = 0; j < 5; j++) {
                int l2Offset = baseOffset + 5 + (j * 5);
                wsDthnTable[i].wsDthnL2B[j] = Integer.parseInt(WS_DTHN_HOLD.substring(l2Offset, l2Offset + 5));
            }
        }

        // MOVE WS-TT-HOLD TO WS-TT-Table-Setup.
        // MOVE WS-TT-HOLD TO WS-TI-Table-Setup.
        for (int i = 0; i < 5; i++) {
            int baseOffset = i * 155; // 5 + 5*30
            wsTtTable[i].wsTtA = WS_TT_HOLD.substring(baseOffset, baseOffset + 5);
            wsTiTable[i].wsTiA = WS_TT_HOLD.substring(baseOffset, baseOffset + 5);
            for (int j = 0; j < 5; j++) {
                int l2Offset = baseOffset + 5 + (j * 30);
                wsTtTable[i].wsTtL2[j].wsTtL2B = WS_TT_HOLD.substring(l2Offset, l2Offset + 5);
                wsTiTable[i].wsTiL2[j].wsTiL2B = WS_TT_HOLD.substring(l2Offset, l2Offset + 5);
                for (int k = 0; k < 5; k++) {
                    int l3Offset = l2Offset + 5 + (k * 5);
                    wsTtTable[i].wsTtL2[j].wsTtL3C[k] = WS_TT_HOLD.substring(l3Offset, l3Offset + 5);
                    wsTiTable[i].wsTiL2[j].wsTiL3C[k] = WS_TT_HOLD.substring(l3Offset, l3Offset + 5);
                }
            }
        }
    }

    /**
     * Corresponde a 2000-Process.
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
        for (int i = 0; i < 5; i++) {
            System.out.println("WS-STN-Table - " + (i + 1) + ": " + wsStnTable[i].wsStnA);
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
        int[] simpleNumArray = Arrays.stream(wsStnTable).mapToInt(e -> e.wsStnA).toArray();
        maxSalary = new BigDecimal(Arrays.stream(simpleNumArray).max().orElse(0));
        OptionalInt maxIndexOpt = IntStream.range(0, simpleNumArray.length).reduce((i, j) -> simpleNumArray[i] > simpleNumArray[j] ? i : j);
        iOrdMax = new BigDecimal(maxIndexOpt.orElse(-1) + 1); // +1 for 1-based index
        avgSalary = BigDecimal.valueOf(Arrays.stream(simpleNumArray).average().orElse(0.0)).setScale(2, RoundingMode.HALF_UP);
        salaryRange = new BigDecimal(Arrays.stream(simpleNumArray).max().orElse(0) - Arrays.stream(simpleNumArray).min().orElse(0));
        totalPayroll = new BigDecimal(Arrays.stream(simpleNumArray).sum());

        System.out.println(" Max-Salary    = " + maxSalary);
        System.out.println(" I             = " + iOrdMax);
        System.out.println(" Avg-Salary    = " + avgSalary);
        System.out.println(" Salary-Range  = " + salaryRange);
        System.out.println(" Total-Payroll = " + totalPayroll);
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

        maxSalary = sumColumn(wsDtnTable, 0);
        iOrdMax = sumColumn(wsDtnTable, 1);
        avgSalary = sumColumn(wsDtnTable, 2);
        salaryRange = sumColumn(wsDtnTable, 3);
        totalPayroll = sumColumn(wsDtnTable, 4);

        System.out.println(" Sum of Rate    = " + maxSalary);
        System.out.println(" Sum of Hours   = " + iOrdMax);
        System.out.println(" Sum of GPay    = " + avgSalary);
        System.out.println(" Deductions     = " + salaryRange);
        System.out.println(" Net Payroll    = " + totalPayroll);
        System.out.println();

        System.out.println("Two Dim Table - Horizontal Numbers:");
        System.out.println();
        for (wsDthnSub1 = 1; wsDthnSub1 <= 5; wsDthnSub1++) {
            int[] row = wsDthnTable[wsDthnSub1 - 1].wsDthnL2B;
            // FUNCTION SUM(WS-DTHN-L2-B(WS-DTHN-SUB1, ALL))
            // Note: COBOL SUM would sum all 5 elements. We are storing the result in the 5th element.
            // To avoid summing the result itself, we sum the first 4.
            int sumOfBonuses = row[0] + row[1] + row[2] + row[3];
            wsDthnTable[wsDthnSub1 - 1].wsDthnL2B[4] = sumOfBonuses;
            maxSalary = new BigDecimal(sumOfBonuses);
            System.out.println("Total Emp Bonus =: " + maxSalary);
        }
        
        totalPayroll = Arrays.stream(wsDthnTable)
                             .map(row -> new BigDecimal(row.wsDthnL2B[4]))
                             .reduce(BigDecimal.ZERO, BigDecimal::add);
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
     * Helper para simular FUNCTION SUM(TABLE(ALL, colIdx)).
     */
    private BigDecimal sumColumn(WsDtnTableEntry[] table, int colIdx) {
        return Arrays.stream(table)
                     .map(row -> row.wsDtnL2B[colIdx])
                     .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Corresponde a 3000-End-Job.
     */
    private void endJob() {
        System.out.println("3000-EOJ: ");
        System.out.println("Normally, I would have something to do here");
    }

    /**
     * Ponto de entrada da aplicação Java.
     * Cria uma instância da classe e executa a lógica principal.
     * @param args Argumentos da linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        System.out.println("Para executar corretamente, crie um arquivo 'TABLOAD' no diretório de execução com dados como:");
        System.out.println("HMO\nPRI\nPPO\nAFF\nMED");
        System.out.println("----------------------------------------------------");
        new Table1().run();
    }
}