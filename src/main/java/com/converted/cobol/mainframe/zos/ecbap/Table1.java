package com.converted.cobol.mainframe.zos.ecbap;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.Arrays;

/**
 * Classe convertida do programa COBOL: TABLE1
 * 
 * Arquivo original: TABLE1.cbl
 * 
 * ⚠️ Conversão via regras - revisar manualmente
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-11
 */
public class Table1 {

    // ========== Campos ==========

    /** Origem COBOL: WS-FILE-STATUS */
    private Object wsFileStatus;
    /** Origem COBOL: WS-FILE-Counters */
    private Object wsFileCounters;
    /** Origem COBOL: WS-TL-Records-Read
    PIC: S9(4) */
    private int wsTlRecordsRead;
    /** Origem COBOL: WS-Function-Storage */
    private Object wsFunctionStorage;
    /** Origem COBOL: Max-Salary
    PIC: 999999 */
    private int maxSalary;
    /** Origem COBOL: I-Ord-Max
    PIC: 999999 */
    private int iOrdMax;
    /** Origem COBOL: Avg-Salary
    PIC: 999999 */
    private int avgSalary;
    /** Origem COBOL: Salary-Range
    PIC: 999999 */
    private int salaryRange;
    /** Origem COBOL: Total-Payroll
    PIC: 999999 */
    private int totalPayroll;
    /** Origem COBOL: WS-ST-HOLD */
    private Object wsStHold;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler400;
    /** Origem COBOL: WS-Simple-Table-Storage */
    private Object wsSimpleTableStorage;
    /** Origem COBOL: WS-ST-SUB
    PIC: 9 */
    private int wsStSub;
    /** Origem COBOL: WS-ST-Table-Setup */
    private Object wsStTableSetup;
    /** Origem COBOL: WS-ST-Table
    OCCURS 5 TIMES */
    private Object[] wsStTable;
    /** Origem COBOL: WS-ST-A
    PIC: X(05) */
    private String wsStA;
    /** Origem COBOL: WS-STN-HOLD */
    private Object wsStnHold;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: 9(5) */
    private int filler401;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: 9(5) */
    private int filler402;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: 9(5) */
    private int filler403;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: 9(5) */
    private int filler404;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: 9(5) */
    private int filler405;
    /** Origem COBOL: WS-Simple-Num-Table-Storage */
    private Object wsSimpleNumTableStorage;
    /** Origem COBOL: WS-STN-SUB
    PIC: 9 */
    private int wsStnSub;
    /** Origem COBOL: WS-STN-Table-Setup */
    private Object wsStnTableSetup;
    /** Origem COBOL: WS-STN-Table
    OCCURS 5 TIMES */
    private Object[] wsStnTable;
    /** Origem COBOL: WS-STN-A
    PIC: 9(05) */
    private int wsStnA;
    /** Origem COBOL: WS-SNF-Table-Storage */
    private Object wsSnfTableStorage;
    /** Origem COBOL: WS-STF-SUB
    PIC: 9 */
    private int wsStfSub;
    /** Origem COBOL: WS-STF-A-TAB */
    private Object wsStfATab;
    /** Origem COBOL: WS-STF-A
    PIC: 9(05)
    OCCURS 5 TIMES */
    private int[] wsStfA;
    /** Origem COBOL: WS-DT-HOLD */
    private Object wsDtHold;
    /** Origem COBOL: WS-HOLD-DT-1
    PIC: X(30) */
    private String wsHoldDt1;
    /** Origem COBOL: WS-HOLD-DT-2
    PIC: X(30) */
    private String wsHoldDt2;
    /** Origem COBOL: WS-HOLD-DT-3
    PIC: X(30) */
    private String wsHoldDt3;
    /** Origem COBOL: WS-HOLD-DT-4
    PIC: X(30) */
    private String wsHoldDt4;
    /** Origem COBOL: WS-HOLD-DT-5
    PIC: X(30) */
    private String wsHoldDt5;
    /** Origem COBOL: WS-Two-Dim-Table-Storage */
    private Object wsTwoDimTableStorage;
    /** Origem COBOL: WS-DT-SUB1
    PIC: 9 */
    private int wsDtSub1;
    /** Origem COBOL: WS-DT-SUB2
    PIC: 9 */
    private int wsDtSub2;
    /** Origem COBOL: WS-DT-Table-Setup */
    private Object wsDtTableSetup;
    /** Origem COBOL: WS-DT-Table
    OCCURS 5 TIMES */
    private Object[] wsDtTable;
    /** Origem COBOL: WS-DT-A
    PIC: X(05) */
    private String wsDtA;
    /** Origem COBOL: WS-DT-L2
    OCCURS 5 TIMES */
    private Object[] wsDtL2;
    /** Origem COBOL: WS-DT-L2-B
    PIC: X(05) */
    private String wsDtL2B;
    /** Origem COBOL: WS-DTN-HOLD */
    private Object wsDtnHold;
    /** Origem COBOL: WS-HOLD-DT-1
    PIC: X(30) */
    private String wsHoldDt1;
    /** Origem COBOL: WS-HOLD-DT-2
    PIC: X(30) */
    private String wsHoldDt2;
    /** Origem COBOL: WS-HOLD-DT-3
    PIC: X(30) */
    private String wsHoldDt3;
    /** Origem COBOL: WS-HOLD-DT-4
    PIC: X(30) */
    private String wsHoldDt4;
    /** Origem COBOL: WS-HOLD-DT-5
    PIC: X(30) */
    private String wsHoldDt5;
    /** Origem COBOL: WS-Two-Dim-Num-Table-Storage */
    private Object wsTwoDimNumTableStorage;
    /** Origem COBOL: WS-DTN-SUB1
    PIC: 9 */
    private int wsDtnSub1;
    /** Origem COBOL: WS-DTN-SUB2
    PIC: 9 */
    private int wsDtnSub2;
    /** Origem COBOL: WS-DTN-Table-Setup */
    private Object wsDtnTableSetup;
    /** Origem COBOL: WS-DTN-Table
    OCCURS 5 TIMES */
    private Object[] wsDtnTable;
    /** Origem COBOL: WS-DTN-A
    PIC: X(05) */
    private String wsDtnA;
    /** Origem COBOL: WS-DTN-L2
    OCCURS 5 TIMES */
    private Object[] wsDtnL2;
    /** Origem COBOL: WS-DTN-L2-B
    PIC: S999v99 */
    private BigDecimal wsDtnL2B;
    /** Origem COBOL: WS-DTHN-HOLD */
    private Object wsDthnHold;
    /** Origem COBOL: WS-HOLD-DT-1
    PIC: X(30) */
    private String wsHoldDt1;
    /** Origem COBOL: WS-HOLD-DT-2
    PIC: X(30) */
    private String wsHoldDt2;
    /** Origem COBOL: WS-HOLD-DT-3
    PIC: X(30) */
    private String wsHoldDt3;
    /** Origem COBOL: WS-HOLD-DT-4
    PIC: X(30) */
    private String wsHoldDt4;
    /** Origem COBOL: WS-HOLD-DT-5
    PIC: X(30) */
    private String wsHoldDt5;
    /** Origem COBOL: WS-Two-Dim-HNum-Table-Storage */
    private Object wsTwoDimHnumTableStorage;
    /** Origem COBOL: WS-DTHN-SUB1
    PIC: 9 */
    private int wsDthnSub1;
    /** Origem COBOL: WS-DTHN-SUB2
    PIC: 9 */
    private int wsDthnSub2;
    /** Origem COBOL: WS-DTHN-Table-Setup */
    private Object wsDthnTableSetup;
    /** Origem COBOL: WS-DTHN-Table
    OCCURS 5 TIMES */
    private Object[] wsDthnTable;
    /** Origem COBOL: WS-DTHN-A
    PIC: X(05) */
    private String wsDthnA;
    /** Origem COBOL: WS-DTHN-L2
    OCCURS 5 TIMES */
    private Object[] wsDthnL2;
    /** Origem COBOL: WS-DTHN-L2-B
    PIC: S99999 */
    private int wsDthnL2B;
    /** Origem COBOL: WS-TT-HOLD */
    private Object wsTtHold;
    /** Origem COBOL: WS-HOLD-TT-1 */
    private Object wsHoldTt1;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler406;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler407;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler408;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler409;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler410;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler411;
    /** Origem COBOL: WS-HOLD-TT-2 */
    private Object wsHoldTt2;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler412;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler413;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler414;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler415;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler416;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler417;
    /** Origem COBOL: WS-HOLD-TT-3 */
    private Object wsHoldTt3;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler418;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler419;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler420;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler421;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler422;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler423;
    /** Origem COBOL: WS-HOLD-TT-4 */
    private Object wsHoldTt4;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler424;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler425;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler426;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler427;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler428;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler429;
    /** Origem COBOL: WS-HOLD-TT-5 */
    private Object wsHoldTt5;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler430;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler431;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler432;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler433;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler434;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler435;
    /** Origem COBOL: WS-Three-Dim-Table-Storage */
    private Object wsThreeDimTableStorage;
    /** Origem COBOL: WS-TT-SUB1
    PIC: 9 */
    private int wsTtSub1;
    /** Origem COBOL: WS-TT-SUB2
    PIC: 9 */
    private int wsTtSub2;
    /** Origem COBOL: WS-TT-SUB3
    PIC: 9 */
    private int wsTtSub3;
    /** Origem COBOL: WS-TT-Table-Setup */
    private Object wsTtTableSetup;
    /** Origem COBOL: WS-TT-Table
    OCCURS 5 TIMES */
    private Object[] wsTtTable;
    /** Origem COBOL: WS-TT-A
    PIC: X(05) */
    private String wsTtA;
    /** Origem COBOL: WS-TT-L2
    OCCURS 5 TIMES */
    private Object[] wsTtL2;
    /** Origem COBOL: WS-TT-L2-B
    PIC: X(05) */
    private String wsTtL2B;
    /** Origem COBOL: WS-TT-L3
    OCCURS 5 TIMES */
    private Object[] wsTtL3;
    /** Origem COBOL: WS-TT-L3-C
    PIC: X(05) */
    private String wsTtL3C;
    /** Origem COBOL: WS-3D-Index-Table-Storage */
    private Object ws3dIndexTableStorage;
    /** Origem COBOL: WS-TI-Table-Setup */
    private Object wsTiTableSetup;
    /** Origem COBOL: WS-TI-Table
    OCCURS 5 TIMES
    INDEXED BY WS-TI1-IDX */
    private Object[] wsTiTable;
    /** Origem COBOL: WS-TI-A
    PIC: X(05) */
    private String wsTiA;
    /** Origem COBOL: WS-TI-L2
    OCCURS 5 TIMES
    INDEXED BY WS-TI2-IDX */
    private Object[] wsTiL2;
    /** Origem COBOL: WS-TI-L2-B
    PIC: X(05) */
    private String wsTiL2B;
    /** Origem COBOL: WS-TI-L3
    OCCURS 5 TIMES
    INDEXED BY WS-TI3-IDX */
    private Object[] wsTiL3;
    /** Origem COBOL: WS-TI-L3-C
    PIC: X(05) */
    private String wsTiL3C;
    /** Origem COBOL: WS-Type-Table-Storage */
    private Object wsTypeTableStorage;
    /** Origem COBOL: WS-Type-Max-Element-Counter
    PIC: S9(4) */
    private int wsTypeMaxElementCounter;
    /** Origem COBOL: WS-Type-Occurs-Dep-Counter
    PIC: S99 */
    private int wsTypeOccursDepCounter;
    /** Origem COBOL: WS-Type-Table */
    private Object wsTypeTable;
    /** Origem COBOL: WS-Type
    PIC: X(3) */
    private String wsType;
    /** Origem COBOL: HMO */
    private Object hmo;
    /** Origem COBOL: I-PRIVATE */
    private Object iPrivate;
    /** Origem COBOL: PPO */
    private Object ppo;
    /** Origem COBOL: AFFORDABLE */
    private Object affordable;
    /** Origem COBOL: MEDICARE */
    private Object medicare;

    // ========== Construtor ==========

    public Table1() {
        // Inicialização padrão
        this.wsStSub = 0;
        this.wsStTable = new Object[5];
        this.filler401 = 00010;
        this.filler402 = 00020;
        this.filler403 = 00030;
        this.filler404 = 00040;
        this.filler405 = 00050;
        this.wsStnSub = 0;
        this.wsStnTable = new Object[5];
        this.wsStfSub = 0;
        this.wsStfA = new int[5];
        this.wsDtSub1 = 0;
        this.wsDtSub2 = 0;
        this.wsDtTable = new Object[5];
        this.wsDtL2 = new Object[5];
        this.wsDtnSub1 = 0;
        this.wsDtnSub2 = 0;
        this.wsDtnTable = new Object[5];
        this.wsDtnL2 = new Object[5];
        this.wsDthnSub1 = 0;
        this.wsDthnSub2 = 0;
        this.wsDthnTable = new Object[5];
        this.wsDthnL2 = new Object[5];
        this.filler406 = "TT-A1";
        this.filler412 = "TT-A2";
        this.filler418 = "TT-A3";
        this.filler424 = "TT-A4";
        this.filler430 = "TT-A5";
        this.wsTtSub1 = 0;
        this.wsTtSub2 = 0;
        this.wsTtSub3 = 0;
        this.wsTtTable = new Object[5];
        this.wsTtL2 = new Object[5];
        this.wsTtL3 = new Object[5];
        this.wsTiTable = new Object[5];
        this.wsTiL2 = new Object[5];
        this.wsTiL3 = new Object[5];
        this.wsTypeMaxElementCounter = 10;
        this.hmo = HMO;
        this.iPrivate = PRI;
        this.ppo = PPO;
        this.affordable = AFF;
        this.medicare = MED;
    }

    // ========== Métodos ==========

    /**
     * Origem COBOL: GOBACK
     */
    public void goback() {
        // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: 1000-Begin-Job
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                var1010LoadTypeTable();
                var1100LoadOtherTables();
                // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: 1010-Load-Type-Table
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                // OPEN INPUT TABLOAD
        try {
            tabloadReader = new BufferedReader(new FileReader("tabload.txt"));
            tabloadStatus = "00";
        } catch (IOException e) {
            tabloadStatus = "35"; // Arquivo não encontrado
            throw new RuntimeException("Erro ao abrir arquivo: " + e.getMessage());
        }
                wsTypeIdx = +1;
                while (!(wsTlEof)) { var1015LoadType(); }
                // CLOSE TABLOAD
        try {
            if (tabloadReader != null) { tabloadReader.close(); tabloadReader = null; }
            if (tabloadWriter != null) { tabloadWriter.close(); tabloadWriter = null; }
            tabloadStatus = "00";
        } catch (IOException e) {
            tabloadStatus = "30";
        }
                wsTypeOccursDepCounter = wsTlRecordsRead;
                var1099VerifyTypeTable();
                // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: 1015-Load-Type
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                // READ TABLOAD
        try {
            String tabloadRecordLine = tabloadReader.readLine();
            if (tabloadRecordLine == null) {
                tabloadStatus = "10"; // End of file
                tabloadEof = true;
                // AT END
            } else {
                tabloadStatus = "00";
                tabloadRecord = tabloadRecordLine;
            }
        } catch (IOException e) {
            tabloadStatus = "30";
            throw new RuntimeException("Erro ao ler arquivo: " + e.getMessage());
        }
                wsTlEof = true;
    }

    /**
     * Origem COBOL: END-READ
     */
    public void endRead() {
        if (wsTlGood) {
                wsType(wsTypeIdx) = tlRec;
                // TODO: SET não reconhecido: SET WS-Type-IDX UP BY +1
                wsTlRecordsRead = wsTlRecordsRead + +1; // ou wsTlRecordsRead.add(+1) para BigDecimal
                } else {
                if (wsTlEof next sentence) {
                } else {
                System.out.println("** ERROR **: 1015-TABLOAD");
                System.out.println("Read TABLOAD Failed);
                System.out.println("File Status: " WS-TL-Status);
                returnCode = +8;
                return; // GOBACK
    }

    /**
     * Origem COBOL: END-IF
     */
    public void endIf() {
        // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: 1099-Verify-Type-Table
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                System.out.println("1099-Verify-Type-Table: Running");
                System.out.println("WS-Type-Table: " D);
                varying();
                System.out.println(wsType(wsTypeIdx) d endPerform);
                if (wsTypeOccursDepCounter > wsTypeMaxElementCounter) {
                System.out.println("** ERROR **: 1099-Verify-Type-Table");
                System.out.println("WS table size is too small for file);
                System.out.println("Increase WS-Type-Table-Storage variables);
                returnCode = +9;
        goback = +9;
    }

    /**
     * Origem COBOL: END-IF
     */
    public void endIf() {
        // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: 1100-Load-Other-Tables
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                wsStTableSetup = wsStHold;
                wsDtTableSetup = wsDtHold;
                wsTtTableSetup = wsTtHold;
                wsTiTableSetup = wsTtHold;
                wsStnTableSetup = wsStnHold;
                wsStfA = wsStnHold;
                wsStfATab = wsStnHold;
                wsDtnTableSetup = wsDtnHold;
                wsDthnTableSetup = wsDthnHold;
                // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: 2000-Process
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                System.out.println("2000-Process: ");
                System.out.println("This is the Simple Table:");
                System.out.println("Using numbers:");
                System.out.println("WS-ST-Table - 1: " WS-ST-A(1));
                System.out.println("WS-ST-Table - 2: " WS-ST-A(2));
                System.out.println("WS-ST-Table - 3: " WS-ST-A(3));
                System.out.println("WS-ST-Table - 4: " WS-ST-A(4));
                System.out.println("WS-ST-Table - 5: " WS-ST-A(5));
                System.out.println(spaces);
                System.out.println("This is the Simple Table:");
                System.out.println("Subscript Addition:");
                wsStSub = var1;
                var5();
                System.out.println("WS-ST-Table Entry: " WS-ST-A(WS-ST-SUB));
                wsStSub = wsStSub + var1; // ou wsStSub.add(var1) para BigDecimal
    }

    /**
     * Origem COBOL: END-PERFORM
     */
    public void endPerform() {
        System.out.println(spaces);
                System.out.println("This is the Simple Table:");
                System.out.println("Subscript P-Varying:");
                varying();
                System.out.println("WS-ST-Table Entry: " WS-ST-A(WS-ST-SUB));
    }

    /**
     * Origem COBOL: END-PERFORM
     */
    public void endPerform() {
        System.out.println(spaces);
                System.out.println("This is the Two Dim Table:");
                System.out.println("Using numbers:");
                System.out.println("WS-DT-Table 1-Level 1: " WS-DT-A(1) "-" WS-DT-L2(1, 1));
                System.out.println("WS-DT-Table 1-Level 2: " WS-DT-A(1) "-" WS-DT-L2(1, 2));
                System.out.println("WS-DT-Table 1-Level 3: " WS-DT-A(1) "-" WS-DT-L2(1, 3));
                System.out.println("WS-DT-Table 1-Level 4: " WS-DT-A(1) "-" WS-DT-L2(1, 4));
                System.out.println("WS-DT-Table 1-Level 5: " WS-DT-A(1) "-" WS-DT-L2(1, 5));
                System.out.println(spaces);
                System.out.println("WS-DT-Table 2-Level 1: " WS-DT-A(2) "-" WS-DT-L2(2, 1));
                System.out.println("WS-DT-Table 2-Level 2: " WS-DT-A(2) "-" WS-DT-L2(2, 2));
                System.out.println("WS-DT-Table 2-Level 3: " WS-DT-A(2) "-" WS-DT-L2(2, 3));
                System.out.println("WS-DT-Table 2-Level 4: " WS-DT-A(2) "-" WS-DT-L2(2, 4));
                System.out.println("WS-DT-Table 2-Level 5: " WS-DT-A(2) "-" WS-DT-L2(2, 5));
                System.out.println(spaces);
                System.out.println("WS-DT-Table 3-Level 1: " WS-DT-A(3) "-" WS-DT-L2(3, 1));
                System.out.println("WS-DT-Table 3-Level 2: " WS-DT-A(3) "-" WS-DT-L2(3, 2));
                System.out.println("WS-DT-Table 3-Level 3: " WS-DT-A(3) "-" WS-DT-L2(3, 3));
                System.out.println("WS-DT-Table 3-Level 4: " WS-DT-A(3) "-" WS-DT-L2(3, 4));
                System.out.println("WS-DT-Table 3-Level 5: " WS-DT-A(3) "-" WS-DT-L2(3, 5));
                System.out.println(spaces);
                System.out.println("WS-DT-Table 4-Level 1: " WS-DT-A(4) "-" WS-DT-L2(4, 1));
                System.out.println("WS-DT-Table 4-Level 2: " WS-DT-A(4) "-" WS-DT-L2(4, 2));
                System.out.println("WS-DT-Table 4-Level 3: " WS-DT-A(4) "-" WS-DT-L2(4, 3));
                System.out.println("WS-DT-Table 4-Level 4: " WS-DT-A(4) "-" WS-DT-L2(4, 4));
                System.out.println("WS-DT-Table 4-Level 5: " WS-DT-A(4) "-" WS-DT-L2(4, 5));
                System.out.println(spaces);
                System.out.println("WS-DT-Table 5-Level 1: " WS-DT-A(5) "-" WS-DT-L2(5, 1));
                System.out.println("WS-DT-Table 5-Level 2: " WS-DT-A(5) "-" WS-DT-L2(5, 2));
                System.out.println("WS-DT-Table 5-Level 3: " WS-DT-A(5) "-" WS-DT-L2(5, 3));
                System.out.println("WS-DT-Table 5-Level 4: " WS-DT-A(5) "-" WS-DT-L2(5, 4));
                System.out.println("WS-DT-Table 5-Level 5: " WS-DT-A(5) "-" WS-DT-L2(5, 5));
                System.out.println(spaces);
                System.out.println("This is the Two Dim Table:");
                System.out.println("Subscript Addition:");
                wsDtSub1 = var1;
                var5();
                System.out.println("WS-DT-Table Entry: " WS-DT-A(WS-DT-SUB1));
                wsDtSub2 = var1;
                var5();
                System.out.println(" WS-DT-SUB Entry: " WS-DT-L2(WS-DT-SUB1, WS-DT-SUB2));
                wsDtSub2 = wsDtSub2 + var1; // ou wsDtSub2.add(var1) para BigDecimal
                wsDtSub1 = wsDtSub1 + var1; // ou wsDtSub1.add(var1) para BigDecimal
    }

    /**
     * Origem COBOL: END-PERFORM
     */
    public void endPerform() {
        System.out.println(spaces);
                System.out.println("This is the Two Dim Table:");
                System.out.println("Subscript P-Varying:");
                varying();
                System.out.println("WS-DT-Table Entry: " WS-DT-A(WS-DT-SUB1));
                varying();
                System.out.println(" WS-DT-SUB Entry: " WS-DT-L2(WS-DT-SUB1, WS-DT-SUB2) END-PERFORM);
    }

    /**
     * Origem COBOL: END-PERFORM
     */
    public void endPerform() {
        System.out.println(spaces);
                System.out.println("This is the Three Dim Table:");
                System.out.println("Using numbers:");
                System.out.println("** Yeah, Not gonna type all that out);
                System.out.println(spaces);
                System.out.println("This is the Three Dim Table:");
                System.out.println("Subscript Addition:");
                wsTtSub1 = var1;
                var5();
                System.out.println("WS-TT-Table Entry: " WS-TT-A(WS-TT-SUB1));
                wsTtSub2 = var1;
                var5();
                System.out.println(" WS-TT-SUB Entry: " WS-TT-L2-B(WS-TT-SUB1, WS-TT-SUB2));
                wsTtSub3 = var1;
                var5();
                System.out.println(" WS-TT-SUB-SUB Entry: " WS-TT-L3-C(WS-TT-SUB1, WS-TT-SUB2, WS-TT-SUB3));
                wsTtSub3 = wsTtSub3 + var1; // ou wsTtSub3.add(var1) para BigDecimal
                wsTtSub2 = wsTtSub2 + var1; // ou wsTtSub2.add(var1) para BigDecimal
                wsTtSub1 = wsTtSub1 + var1; // ou wsTtSub1.add(var1) para BigDecimal
    }

    /**
     * Origem COBOL: END-PERFORM
     */
    public void endPerform() {
        System.out.println(spaces);
                System.out.println("This is the Three Dim Table:");
                System.out.println("Subscript P-Varying:");
                varying();
                System.out.println("WS-TT-Table Entry: " WS-TT-A(WS-TT-SUB1));
                varying();
                System.out.println(" WS-TT-SUB Entry: " WS-TT-L2-B(WS-TT-SUB1, WS-TT-SUB2));
                varying();
                System.out.println(" WS-TT-SUB-SUB Entry: " WS-TT-L3-C(WS-TT-SUB1, WS-TT-SUB2, WS-TT-SUB3) END-PERFORM END-PERFORM);
    }

    /**
     * Origem COBOL: END-PERFORM
     */
    public void endPerform() {
        System.out.println(spaces);
                System.out.println("This is the 3D Indexed Table:");
                System.out.println("Index-Varying:");
                varying();
                System.out.println("WS-TI-Table Entry: " WS-TI-A(WS-TI1-IDX));
                varying();
                System.out.println(" WS-TI-SUB Entry: " WS-TI-L2-B(WS-TI1-IDX, WS-TI2-IDX));
                varying();
                System.out.println(" WS-TI3-SUB-SUB Entry: " WS-TI-L3-C(WS-TI1-IDX, WS-TI2-IDX, WS-TI3-IDX) END-PERFORM END-PERFORM);
    }

    /**
     * Origem COBOL: END-PERFORM
     */
    public void endPerform() {
        System.out.println(spaces);
                System.out.println("This is the Simple Number Table:");
                System.out.println("Using numbers:");
                System.out.println("WS-STN-Table - 1: " WS-STN-A(1));
                System.out.println("WS-STN-Table - 2: " WS-STN-A(2));
                System.out.println("WS-STN-Table - 3: " WS-STN-A(3));
                System.out.println("WS-STN-Table - 4: " WS-STN-A(4));
                System.out.println("WS-STN-Table - 5: " WS-STN-A(5));
                System.out.println(spaces);
                System.out.println("This is the Simple Number Table:");
                System.out.println("Subscript Addition:");
                wsStnSub = var1;
                var5();
                System.out.println("WS-STN-Table Entry: " WS-STN-A(WS-STN-SUB));
                wsStnSub = wsStnSub + var1; // ou wsStnSub.add(var1) para BigDecimal
    }

    /**
     * Origem COBOL: END-PERFORM
     */
    public void endPerform() {
        System.out.println(spaces);
                System.out.println("This is the Simple Number Table:");
                System.out.println("Subscript P-Varying:");
                varying();
                System.out.println("WS-STN-Table Entry: " WS-STN-A(WS-STN-SUB));
    }

    /**
     * Origem COBOL: END-PERFORM
     */
    public void endPerform() {
        System.out.println(spaces);
                System.out.println("This is the Simple Flat Numbers Table:");
                System.out.println("Subscript Addition:");
                wsStfSub = var1;
                var5();
                System.out.println("WS-ST-Table Entry: " WS-STF-A(WS-STF-SUB));
                wsStfSub = wsStfSub + var1; // ou wsStfSub.add(var1) para BigDecimal
    }

    /**
     * Origem COBOL: END-PERFORM
     */
    public void endPerform() {
        System.out.println(spaces);
                maxSalary = function max(wsStnA(all));
                iOrdMax = function ordMax(wsStnA(all));
                avgSalary = function mean(wsStnA(all));
                salaryRange = function range(wsStnA(all));
                totalPayroll = function sum(wsStnA(all));
                System.out.println(" Max-Salary = " Max-Salary);
                System.out.println(" I = " I-Ord-Max);
                System.out.println(" Avg-Salary = " Avg-Salary);
                System.out.println(" Salary-Range = " Salary-Range);
                System.out.println(" Total-Payroll = " Total-Payroll);
                System.out.println("This is the Two Dim Number Table:");
                System.out.println("Subscript P-Varying:");
                varying();
                System.out.println("WS-DT-Table Entry: " WS-DTN-A(WS-DTN-SUB1));
                varying();
                System.out.println(" WS-DTN-SUB Entry: " WS-DTN-L2(WS-DTN-SUB1, WS-DTN-SUB2) END-PERFORM);
    }

    /**
     * Origem COBOL: END-PERFORM
     */
    public void endPerform() {
        System.out.println(spaces);
                System.out.println("Two Dim Table - Calc Gross Pay:");
                System.out.println("Subscript P-Varying:");
                varying();
                // COMPUTE sem operandos suficientes
                System.out.println(" Gross Pay =: " WS-DTN-L2-B(WS-DTN-SUB1, 3));
                // COMPUTE sem operandos suficientes
                System.out.println(" Deduction =: " WS-DTN-L2-B(WS-DTN-SUB1, 4));
                // COMPUTE sem operandos suficientes
                System.out.println(" Net Pay =: " WS-DTN-L2-B(WS-DTN-SUB1, 5));
    }

    /**
     * Origem COBOL: END-PERFORM
     */
    public void endPerform() {
        System.out.println(spaces);
                System.out.println("This is the Two Dim Number Table:");
                System.out.println("Subscript P-Varying:");
                varying();
                System.out.println("WS-DT-Table Entry: " WS-DTN-A(WS-DTN-SUB1));
                varying();
                System.out.println(" WS-DTN-SUB Entry: " WS-DTN-L2(WS-DTN-SUB1, WS-DTN-SUB2) END-PERFORM);
    }

    /**
     * Origem COBOL: END-PERFORM
     */
    public void endPerform() {
        System.out.println(spaces);
                maxSalary = function sum(wsDtnL2B(all, 1));
                iOrdMax = function sum(wsDtnL2B(all, 2));
                avgSalary = function sum(wsDtnL2B(all, 3));
                salaryRange = function sum(wsDtnL2B(all, 4));
                totalPayroll = function sum(wsDtnL2B(all, 5));
                System.out.println(" Sum of Rate = " Max-Salary);
                System.out.println(" Sum of Hours = " I-Ord-Max);
                System.out.println(" Sum of GPay = " Avg-Salary);
                System.out.println(" Deductions = " Salary-Range);
                System.out.println(" Net Payroll = " Total-Payroll);
                System.out.println("Two Dim Table - Horizontal Numbers:");
                System.out.println(spaces);
                varying();
                // COMPUTE sem operandos suficientes
                maxSalary = wsDthnL2B(wsDthnSub1, 5);
                System.out.println("Total Emp Bonus =: " Max-Salary);
    }

    /**
     * Origem COBOL: END-PERFORM
     */
    public void endPerform() {
        totalPayroll = function sum(wsDthnL2B(all, 5));
                System.out.println("Gross Emp Bonus =: " Total-Payroll);
                System.out.println(spaces);
                System.out.println("This is the Two Dim HNumber Table:");
                System.out.println("Subscript P-Varying:");
                varying();
                System.out.println("WS-DT-HTable Entry: " WS-DTHN-A(WS-DTHN-SUB1));
                varying();
                System.out.println(" WS-DTHN-SUB Entry: " WS-DTHN-L2(WS-DTHN-SUB1, WS-DTHN-SUB2) END-PERFORM);
    }

    /**
     * Origem COBOL: END-PERFORM
     */
    public void endPerform() {
        System.out.println(spaces);
                // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: 3000-End-Job
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                System.out.println("3000-EOJ: ");
                System.out.println("Normally, I would have something to do here");
    }

    /**
     * Ponto de entrada do programa
     */
    public static void main(String[] args) {
        new Table1().goback();
    }

    // ========== Getters e Setters ==========

    public Object getWsFileStatus() {
        return this.wsFileStatus;
    }
    
    public void setWsFileStatus(Object wsFileStatus) {
        this.wsFileStatus = wsFileStatus;
    }

    public Object getWsFileCounters() {
        return this.wsFileCounters;
    }
    
    public void setWsFileCounters(Object wsFileCounters) {
        this.wsFileCounters = wsFileCounters;
    }

    public int getWsTlRecordsRead() {
        return this.wsTlRecordsRead;
    }
    
    public void setWsTlRecordsRead(int wsTlRecordsRead) {
        this.wsTlRecordsRead = wsTlRecordsRead;
    }

    public Object getWsFunctionStorage() {
        return this.wsFunctionStorage;
    }
    
    public void setWsFunctionStorage(Object wsFunctionStorage) {
        this.wsFunctionStorage = wsFunctionStorage;
    }

    public int getMaxSalary() {
        return this.maxSalary;
    }
    
    public void setMaxSalary(int maxSalary) {
        this.maxSalary = maxSalary;
    }

    public int getIOrdMax() {
        return this.iOrdMax;
    }
    
    public void setIOrdMax(int iOrdMax) {
        this.iOrdMax = iOrdMax;
    }

    public int getAvgSalary() {
        return this.avgSalary;
    }
    
    public void setAvgSalary(int avgSalary) {
        this.avgSalary = avgSalary;
    }

    public int getSalaryRange() {
        return this.salaryRange;
    }
    
    public void setSalaryRange(int salaryRange) {
        this.salaryRange = salaryRange;
    }

    public int getTotalPayroll() {
        return this.totalPayroll;
    }
    
    public void setTotalPayroll(int totalPayroll) {
        this.totalPayroll = totalPayroll;
    }

    public Object getWsStHold() {
        return this.wsStHold;
    }
    
    public void setWsStHold(Object wsStHold) {
        this.wsStHold = wsStHold;
    }

    public String getFiller400() {
        return this.filler400;
    }
    
    public void setFiller400(String filler400) {
        this.filler400 = filler400;
    }

    public Object getWsSimpleTableStorage() {
        return this.wsSimpleTableStorage;
    }
    
    public void setWsSimpleTableStorage(Object wsSimpleTableStorage) {
        this.wsSimpleTableStorage = wsSimpleTableStorage;
    }

    public int getWsStSub() {
        return this.wsStSub;
    }
    
    public void setWsStSub(int wsStSub) {
        this.wsStSub = wsStSub;
    }

    public Object getWsStTableSetup() {
        return this.wsStTableSetup;
    }
    
    public void setWsStTableSetup(Object wsStTableSetup) {
        this.wsStTableSetup = wsStTableSetup;
    }

    public Object[] getWsStTable() {
        return this.wsStTable;
    }
    
    public void setWsStTable(Object[] wsStTable) {
        this.wsStTable = wsStTable;
    }

    public String getWsStA() {
        return this.wsStA;
    }
    
    public void setWsStA(String wsStA) {
        this.wsStA = wsStA;
    }

    public Object getWsStnHold() {
        return this.wsStnHold;
    }
    
    public void setWsStnHold(Object wsStnHold) {
        this.wsStnHold = wsStnHold;
    }

    public int getFiller401() {
        return this.filler401;
    }
    
    public void setFiller401(int filler401) {
        this.filler401 = filler401;
    }

    public int getFiller402() {
        return this.filler402;
    }
    
    public void setFiller402(int filler402) {
        this.filler402 = filler402;
    }

    public int getFiller403() {
        return this.filler403;
    }
    
    public void setFiller403(int filler403) {
        this.filler403 = filler403;
    }

    public int getFiller404() {
        return this.filler404;
    }
    
    public void setFiller404(int filler404) {
        this.filler404 = filler404;
    }

    public int getFiller405() {
        return this.filler405;
    }
    
    public void setFiller405(int filler405) {
        this.filler405 = filler405;
    }

    public Object getWsSimpleNumTableStorage() {
        return this.wsSimpleNumTableStorage;
    }
    
    public void setWsSimpleNumTableStorage(Object wsSimpleNumTableStorage) {
        this.wsSimpleNumTableStorage = wsSimpleNumTableStorage;
    }

    public int getWsStnSub() {
        return this.wsStnSub;
    }
    
    public void setWsStnSub(int wsStnSub) {
        this.wsStnSub = wsStnSub;
    }

    public Object getWsStnTableSetup() {
        return this.wsStnTableSetup;
    }
    
    public void setWsStnTableSetup(Object wsStnTableSetup) {
        this.wsStnTableSetup = wsStnTableSetup;
    }

    public Object[] getWsStnTable() {
        return this.wsStnTable;
    }
    
    public void setWsStnTable(Object[] wsStnTable) {
        this.wsStnTable = wsStnTable;
    }

    public int getWsStnA() {
        return this.wsStnA;
    }
    
    public void setWsStnA(int wsStnA) {
        this.wsStnA = wsStnA;
    }

    public Object getWsSnfTableStorage() {
        return this.wsSnfTableStorage;
    }
    
    public void setWsSnfTableStorage(Object wsSnfTableStorage) {
        this.wsSnfTableStorage = wsSnfTableStorage;
    }

    public int getWsStfSub() {
        return this.wsStfSub;
    }
    
    public void setWsStfSub(int wsStfSub) {
        this.wsStfSub = wsStfSub;
    }

    public Object getWsStfATab() {
        return this.wsStfATab;
    }
    
    public void setWsStfATab(Object wsStfATab) {
        this.wsStfATab = wsStfATab;
    }

    public int[] getWsStfA() {
        return this.wsStfA;
    }
    
    public void setWsStfA(int[] wsStfA) {
        this.wsStfA = wsStfA;
    }

    public Object getWsDtHold() {
        return this.wsDtHold;
    }
    
    public void setWsDtHold(Object wsDtHold) {
        this.wsDtHold = wsDtHold;
    }

    public String getWsHoldDt1() {
        return this.wsHoldDt1;
    }
    
    public void setWsHoldDt1(String wsHoldDt1) {
        this.wsHoldDt1 = wsHoldDt1;
    }

    public String getWsHoldDt2() {
        return this.wsHoldDt2;
    }
    
    public void setWsHoldDt2(String wsHoldDt2) {
        this.wsHoldDt2 = wsHoldDt2;
    }

    public String getWsHoldDt3() {
        return this.wsHoldDt3;
    }
    
    public void setWsHoldDt3(String wsHoldDt3) {
        this.wsHoldDt3 = wsHoldDt3;
    }

    public String getWsHoldDt4() {
        return this.wsHoldDt4;
    }
    
    public void setWsHoldDt4(String wsHoldDt4) {
        this.wsHoldDt4 = wsHoldDt4;
    }

    public String getWsHoldDt5() {
        return this.wsHoldDt5;
    }
    
    public void setWsHoldDt5(String wsHoldDt5) {
        this.wsHoldDt5 = wsHoldDt5;
    }

    public Object getWsTwoDimTableStorage() {
        return this.wsTwoDimTableStorage;
    }
    
    public void setWsTwoDimTableStorage(Object wsTwoDimTableStorage) {
        this.wsTwoDimTableStorage = wsTwoDimTableStorage;
    }

    public int getWsDtSub1() {
        return this.wsDtSub1;
    }
    
    public void setWsDtSub1(int wsDtSub1) {
        this.wsDtSub1 = wsDtSub1;
    }

    public int getWsDtSub2() {
        return this.wsDtSub2;
    }
    
    public void setWsDtSub2(int wsDtSub2) {
        this.wsDtSub2 = wsDtSub2;
    }

    public Object getWsDtTableSetup() {
        return this.wsDtTableSetup;
    }
    
    public void setWsDtTableSetup(Object wsDtTableSetup) {
        this.wsDtTableSetup = wsDtTableSetup;
    }

    public Object[] getWsDtTable() {
        return this.wsDtTable;
    }
    
    public void setWsDtTable(Object[] wsDtTable) {
        this.wsDtTable = wsDtTable;
    }

    public String getWsDtA() {
        return this.wsDtA;
    }
    
    public void setWsDtA(String wsDtA) {
        this.wsDtA = wsDtA;
    }

    public Object[] getWsDtL2() {
        return this.wsDtL2;
    }
    
    public void setWsDtL2(Object[] wsDtL2) {
        this.wsDtL2 = wsDtL2;
    }

    public String getWsDtL2B() {
        return this.wsDtL2B;
    }
    
    public void setWsDtL2B(String wsDtL2B) {
        this.wsDtL2B = wsDtL2B;
    }

    public Object getWsDtnHold() {
        return this.wsDtnHold;
    }
    
    public void setWsDtnHold(Object wsDtnHold) {
        this.wsDtnHold = wsDtnHold;
    }

    public String getWsHoldDt1() {
        return this.wsHoldDt1;
    }
    
    public void setWsHoldDt1(String wsHoldDt1) {
        this.wsHoldDt1 = wsHoldDt1;
    }

    public String getWsHoldDt2() {
        return this.wsHoldDt2;
    }
    
    public void setWsHoldDt2(String wsHoldDt2) {
        this.wsHoldDt2 = wsHoldDt2;
    }

    public String getWsHoldDt3() {
        return this.wsHoldDt3;
    }
    
    public void setWsHoldDt3(String wsHoldDt3) {
        this.wsHoldDt3 = wsHoldDt3;
    }

    public String getWsHoldDt4() {
        return this.wsHoldDt4;
    }
    
    public void setWsHoldDt4(String wsHoldDt4) {
        this.wsHoldDt4 = wsHoldDt4;
    }

    public String getWsHoldDt5() {
        return this.wsHoldDt5;
    }
    
    public void setWsHoldDt5(String wsHoldDt5) {
        this.wsHoldDt5 = wsHoldDt5;
    }

    public Object getWsTwoDimNumTableStorage() {
        return this.wsTwoDimNumTableStorage;
    }
    
    public void setWsTwoDimNumTableStorage(Object wsTwoDimNumTableStorage) {
        this.wsTwoDimNumTableStorage = wsTwoDimNumTableStorage;
    }

    public int getWsDtnSub1() {
        return this.wsDtnSub1;
    }
    
    public void setWsDtnSub1(int wsDtnSub1) {
        this.wsDtnSub1 = wsDtnSub1;
    }

    public int getWsDtnSub2() {
        return this.wsDtnSub2;
    }
    
    public void setWsDtnSub2(int wsDtnSub2) {
        this.wsDtnSub2 = wsDtnSub2;
    }

    public Object getWsDtnTableSetup() {
        return this.wsDtnTableSetup;
    }
    
    public void setWsDtnTableSetup(Object wsDtnTableSetup) {
        this.wsDtnTableSetup = wsDtnTableSetup;
    }

    public Object[] getWsDtnTable() {
        return this.wsDtnTable;
    }
    
    public void setWsDtnTable(Object[] wsDtnTable) {
        this.wsDtnTable = wsDtnTable;
    }

    public String getWsDtnA() {
        return this.wsDtnA;
    }
    
    public void setWsDtnA(String wsDtnA) {
        this.wsDtnA = wsDtnA;
    }

    public Object[] getWsDtnL2() {
        return this.wsDtnL2;
    }
    
    public void setWsDtnL2(Object[] wsDtnL2) {
        this.wsDtnL2 = wsDtnL2;
    }

    public BigDecimal getWsDtnL2B() {
        return this.wsDtnL2B;
    }
    
    public void setWsDtnL2B(BigDecimal wsDtnL2B) {
        this.wsDtnL2B = wsDtnL2B;
    }

    public Object getWsDthnHold() {
        return this.wsDthnHold;
    }
    
    public void setWsDthnHold(Object wsDthnHold) {
        this.wsDthnHold = wsDthnHold;
    }

    public String getWsHoldDt1() {
        return this.wsHoldDt1;
    }
    
    public void setWsHoldDt1(String wsHoldDt1) {
        this.wsHoldDt1 = wsHoldDt1;
    }

    public String getWsHoldDt2() {
        return this.wsHoldDt2;
    }
    
    public void setWsHoldDt2(String wsHoldDt2) {
        this.wsHoldDt2 = wsHoldDt2;
    }

    public String getWsHoldDt3() {
        return this.wsHoldDt3;
    }
    
    public void setWsHoldDt3(String wsHoldDt3) {
        this.wsHoldDt3 = wsHoldDt3;
    }

    public String getWsHoldDt4() {
        return this.wsHoldDt4;
    }
    
    public void setWsHoldDt4(String wsHoldDt4) {
        this.wsHoldDt4 = wsHoldDt4;
    }

    public String getWsHoldDt5() {
        return this.wsHoldDt5;
    }
    
    public void setWsHoldDt5(String wsHoldDt5) {
        this.wsHoldDt5 = wsHoldDt5;
    }

    public Object getWsTwoDimHnumTableStorage() {
        return this.wsTwoDimHnumTableStorage;
    }
    
    public void setWsTwoDimHnumTableStorage(Object wsTwoDimHnumTableStorage) {
        this.wsTwoDimHnumTableStorage = wsTwoDimHnumTableStorage;
    }

    public int getWsDthnSub1() {
        return this.wsDthnSub1;
    }
    
    public void setWsDthnSub1(int wsDthnSub1) {
        this.wsDthnSub1 = wsDthnSub1;
    }

    public int getWsDthnSub2() {
        return this.wsDthnSub2;
    }
    
    public void setWsDthnSub2(int wsDthnSub2) {
        this.wsDthnSub2 = wsDthnSub2;
    }

    public Object getWsDthnTableSetup() {
        return this.wsDthnTableSetup;
    }
    
    public void setWsDthnTableSetup(Object wsDthnTableSetup) {
        this.wsDthnTableSetup = wsDthnTableSetup;
    }

    public Object[] getWsDthnTable() {
        return this.wsDthnTable;
    }
    
    public void setWsDthnTable(Object[] wsDthnTable) {
        this.wsDthnTable = wsDthnTable;
    }

    public String getWsDthnA() {
        return this.wsDthnA;
    }
    
    public void setWsDthnA(String wsDthnA) {
        this.wsDthnA = wsDthnA;
    }

    public Object[] getWsDthnL2() {
        return this.wsDthnL2;
    }
    
    public void setWsDthnL2(Object[] wsDthnL2) {
        this.wsDthnL2 = wsDthnL2;
    }

    public int getWsDthnL2B() {
        return this.wsDthnL2B;
    }
    
    public void setWsDthnL2B(int wsDthnL2B) {
        this.wsDthnL2B = wsDthnL2B;
    }

    public Object getWsTtHold() {
        return this.wsTtHold;
    }
    
    public void setWsTtHold(Object wsTtHold) {
        this.wsTtHold = wsTtHold;
    }

    public Object getWsHoldTt1() {
        return this.wsHoldTt1;
    }
    
    public void setWsHoldTt1(Object wsHoldTt1) {
        this.wsHoldTt1 = wsHoldTt1;
    }

    public String getFiller406() {
        return this.filler406;
    }
    
    public void setFiller406(String filler406) {
        this.filler406 = filler406;
    }

    public String getFiller407() {
        return this.filler407;
    }
    
    public void setFiller407(String filler407) {
        this.filler407 = filler407;
    }

    public String getFiller408() {
        return this.filler408;
    }
    
    public void setFiller408(String filler408) {
        this.filler408 = filler408;
    }

    public String getFiller409() {
        return this.filler409;
    }
    
    public void setFiller409(String filler409) {
        this.filler409 = filler409;
    }

    public String getFiller410() {
        return this.filler410;
    }
    
    public void setFiller410(String filler410) {
        this.filler410 = filler410;
    }

    public String getFiller411() {
        return this.filler411;
    }
    
    public void setFiller411(String filler411) {
        this.filler411 = filler411;
    }

    public Object getWsHoldTt2() {
        return this.wsHoldTt2;
    }
    
    public void setWsHoldTt2(Object wsHoldTt2) {
        this.wsHoldTt2 = wsHoldTt2;
    }

    public String getFiller412() {
        return this.filler412;
    }
    
    public void setFiller412(String filler412) {
        this.filler412 = filler412;
    }

    public String getFiller413() {
        return this.filler413;
    }
    
    public void setFiller413(String filler413) {
        this.filler413 = filler413;
    }

    public String getFiller414() {
        return this.filler414;
    }
    
    public void setFiller414(String filler414) {
        this.filler414 = filler414;
    }

    public String getFiller415() {
        return this.filler415;
    }
    
    public void setFiller415(String filler415) {
        this.filler415 = filler415;
    }

    public String getFiller416() {
        return this.filler416;
    }
    
    public void setFiller416(String filler416) {
        this.filler416 = filler416;
    }

    public String getFiller417() {
        return this.filler417;
    }
    
    public void setFiller417(String filler417) {
        this.filler417 = filler417;
    }

    public Object getWsHoldTt3() {
        return this.wsHoldTt3;
    }
    
    public void setWsHoldTt3(Object wsHoldTt3) {
        this.wsHoldTt3 = wsHoldTt3;
    }

    public String getFiller418() {
        return this.filler418;
    }
    
    public void setFiller418(String filler418) {
        this.filler418 = filler418;
    }

    public String getFiller419() {
        return this.filler419;
    }
    
    public void setFiller419(String filler419) {
        this.filler419 = filler419;
    }

    public String getFiller420() {
        return this.filler420;
    }
    
    public void setFiller420(String filler420) {
        this.filler420 = filler420;
    }

    public String getFiller421() {
        return this.filler421;
    }
    
    public void setFiller421(String filler421) {
        this.filler421 = filler421;
    }

    public String getFiller422() {
        return this.filler422;
    }
    
    public void setFiller422(String filler422) {
        this.filler422 = filler422;
    }

    public String getFiller423() {
        return this.filler423;
    }
    
    public void setFiller423(String filler423) {
        this.filler423 = filler423;
    }

    public Object getWsHoldTt4() {
        return this.wsHoldTt4;
    }
    
    public void setWsHoldTt4(Object wsHoldTt4) {
        this.wsHoldTt4 = wsHoldTt4;
    }

    public String getFiller424() {
        return this.filler424;
    }
    
    public void setFiller424(String filler424) {
        this.filler424 = filler424;
    }

    public String getFiller425() {
        return this.filler425;
    }
    
    public void setFiller425(String filler425) {
        this.filler425 = filler425;
    }

    public String getFiller426() {
        return this.filler426;
    }
    
    public void setFiller426(String filler426) {
        this.filler426 = filler426;
    }

    public String getFiller427() {
        return this.filler427;
    }
    
    public void setFiller427(String filler427) {
        this.filler427 = filler427;
    }

    public String getFiller428() {
        return this.filler428;
    }
    
    public void setFiller428(String filler428) {
        this.filler428 = filler428;
    }

    public String getFiller429() {
        return this.filler429;
    }
    
    public void setFiller429(String filler429) {
        this.filler429 = filler429;
    }

    public Object getWsHoldTt5() {
        return this.wsHoldTt5;
    }
    
    public void setWsHoldTt5(Object wsHoldTt5) {
        this.wsHoldTt5 = wsHoldTt5;
    }

    public String getFiller430() {
        return this.filler430;
    }
    
    public void setFiller430(String filler430) {
        this.filler430 = filler430;
    }

    public String getFiller431() {
        return this.filler431;
    }
    
    public void setFiller431(String filler431) {
        this.filler431 = filler431;
    }

    public String getFiller432() {
        return this.filler432;
    }
    
    public void setFiller432(String filler432) {
        this.filler432 = filler432;
    }

    public String getFiller433() {
        return this.filler433;
    }
    
    public void setFiller433(String filler433) {
        this.filler433 = filler433;
    }

    public String getFiller434() {
        return this.filler434;
    }
    
    public void setFiller434(String filler434) {
        this.filler434 = filler434;
    }

    public String getFiller435() {
        return this.filler435;
    }
    
    public void setFiller435(String filler435) {
        this.filler435 = filler435;
    }

    public Object getWsThreeDimTableStorage() {
        return this.wsThreeDimTableStorage;
    }
    
    public void setWsThreeDimTableStorage(Object wsThreeDimTableStorage) {
        this.wsThreeDimTableStorage = wsThreeDimTableStorage;
    }

    public int getWsTtSub1() {
        return this.wsTtSub1;
    }
    
    public void setWsTtSub1(int wsTtSub1) {
        this.wsTtSub1 = wsTtSub1;
    }

    public int getWsTtSub2() {
        return this.wsTtSub2;
    }
    
    public void setWsTtSub2(int wsTtSub2) {
        this.wsTtSub2 = wsTtSub2;
    }

    public int getWsTtSub3() {
        return this.wsTtSub3;
    }
    
    public void setWsTtSub3(int wsTtSub3) {
        this.wsTtSub3 = wsTtSub3;
    }

    public Object getWsTtTableSetup() {
        return this.wsTtTableSetup;
    }
    
    public void setWsTtTableSetup(Object wsTtTableSetup) {
        this.wsTtTableSetup = wsTtTableSetup;
    }

    public Object[] getWsTtTable() {
        return this.wsTtTable;
    }
    
    public void setWsTtTable(Object[] wsTtTable) {
        this.wsTtTable = wsTtTable;
    }

    public String getWsTtA() {
        return this.wsTtA;
    }
    
    public void setWsTtA(String wsTtA) {
        this.wsTtA = wsTtA;
    }

    public Object[] getWsTtL2() {
        return this.wsTtL2;
    }
    
    public void setWsTtL2(Object[] wsTtL2) {
        this.wsTtL2 = wsTtL2;
    }

    public String getWsTtL2B() {
        return this.wsTtL2B;
    }
    
    public void setWsTtL2B(String wsTtL2B) {
        this.wsTtL2B = wsTtL2B;
    }

    public Object[] getWsTtL3() {
        return this.wsTtL3;
    }
    
    public void setWsTtL3(Object[] wsTtL3) {
        this.wsTtL3 = wsTtL3;
    }

    public String getWsTtL3C() {
        return this.wsTtL3C;
    }
    
    public void setWsTtL3C(String wsTtL3C) {
        this.wsTtL3C = wsTtL3C;
    }

    public Object getWs3dIndexTableStorage() {
        return this.ws3dIndexTableStorage;
    }
    
    public void setWs3dIndexTableStorage(Object ws3dIndexTableStorage) {
        this.ws3dIndexTableStorage = ws3dIndexTableStorage;
    }

    public Object getWsTiTableSetup() {
        return this.wsTiTableSetup;
    }
    
    public void setWsTiTableSetup(Object wsTiTableSetup) {
        this.wsTiTableSetup = wsTiTableSetup;
    }

    public Object[] getWsTiTable() {
        return this.wsTiTable;
    }
    
    public void setWsTiTable(Object[] wsTiTable) {
        this.wsTiTable = wsTiTable;
    }

    public String getWsTiA() {
        return this.wsTiA;
    }
    
    public void setWsTiA(String wsTiA) {
        this.wsTiA = wsTiA;
    }

    public Object[] getWsTiL2() {
        return this.wsTiL2;
    }
    
    public void setWsTiL2(Object[] wsTiL2) {
        this.wsTiL2 = wsTiL2;
    }

    public String getWsTiL2B() {
        return this.wsTiL2B;
    }
    
    public void setWsTiL2B(String wsTiL2B) {
        this.wsTiL2B = wsTiL2B;
    }

    public Object[] getWsTiL3() {
        return this.wsTiL3;
    }
    
    public void setWsTiL3(Object[] wsTiL3) {
        this.wsTiL3 = wsTiL3;
    }

    public String getWsTiL3C() {
        return this.wsTiL3C;
    }
    
    public void setWsTiL3C(String wsTiL3C) {
        this.wsTiL3C = wsTiL3C;
    }

    public Object getWsTypeTableStorage() {
        return this.wsTypeTableStorage;
    }
    
    public void setWsTypeTableStorage(Object wsTypeTableStorage) {
        this.wsTypeTableStorage = wsTypeTableStorage;
    }

    public int getWsTypeMaxElementCounter() {
        return this.wsTypeMaxElementCounter;
    }
    
    public void setWsTypeMaxElementCounter(int wsTypeMaxElementCounter) {
        this.wsTypeMaxElementCounter = wsTypeMaxElementCounter;
    }

    public int getWsTypeOccursDepCounter() {
        return this.wsTypeOccursDepCounter;
    }
    
    public void setWsTypeOccursDepCounter(int wsTypeOccursDepCounter) {
        this.wsTypeOccursDepCounter = wsTypeOccursDepCounter;
    }

    public Object getWsTypeTable() {
        return this.wsTypeTable;
    }
    
    public void setWsTypeTable(Object wsTypeTable) {
        this.wsTypeTable = wsTypeTable;
    }

    public String getWsType() {
        return this.wsType;
    }
    
    public void setWsType(String wsType) {
        this.wsType = wsType;
    }

    public Object getHmo() {
        return this.hmo;
    }
    
    public void setHmo(Object hmo) {
        this.hmo = hmo;
    }

    public Object getIPrivate() {
        return this.iPrivate;
    }
    
    public void setIPrivate(Object iPrivate) {
        this.iPrivate = iPrivate;
    }

    public Object getPpo() {
        return this.ppo;
    }
    
    public void setPpo(Object ppo) {
        this.ppo = ppo;
    }

    public Object getAffordable() {
        return this.affordable;
    }
    
    public void setAffordable(Object affordable) {
        this.affordable = affordable;
    }

    public Object getMedicare() {
        return this.medicare;
    }
    
    public void setMedicare(Object medicare) {
        this.medicare = medicare;
    }

}