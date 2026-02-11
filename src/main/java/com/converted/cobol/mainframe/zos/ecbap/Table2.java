package com.converted.cobol.mainframe.zos.ecbap;

import java.math.BigDecimal;
import java.util.Arrays;

/**
 * Classe convertida do programa COBOL: TABLE2
 * 
 * Arquivo original: TABLE2.cbl
 * 
 * ⚠️ Conversão via regras - revisar manualmente
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-11
 */
public class Table2 {

    // ========== Campos ==========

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
    private String filler56;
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
    private int filler57;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: 9(5) */
    private int filler58;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: 9(5) */
    private int filler59;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: 9(5) */
    private int filler60;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: 9(5) */
    private int filler61;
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
    /** Origem COBOL: WS-3D-HOLD */
    private Object ws3dHold;
    /** Origem COBOL: WS-HOLD-3D-1 */
    private Object wsHold3d1;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler62;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler63;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler64;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler65;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler66;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler67;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler68;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler69;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler70;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler71;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler72;
    /** Origem COBOL: WS-HOLD-3D-2 */
    private Object wsHold3d2;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler73;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler74;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler75;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler76;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler77;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler78;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler79;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler80;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler81;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler82;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler83;
    /** Origem COBOL: WS-HOLD-3D-3 */
    private Object wsHold3d3;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler84;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler85;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler86;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler87;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler88;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler89;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler90;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler91;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler92;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler93;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler94;
    /** Origem COBOL: WS-HOLD-3D-4 */
    private Object wsHold3d4;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler95;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler96;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler97;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler98;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler99;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler100;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler101;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler102;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler103;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler104;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler105;
    /** Origem COBOL: WS-HOLD-3D-5 */
    private Object wsHold3d5;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler106;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler107;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler108;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler109;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler110;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler111;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler112;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler113;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler114;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler115;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler116;
    /** Origem COBOL: WS-TT-HOLD */
    private Object wsTtHold;
    /** Origem COBOL: WS-HOLD-TT-1 */
    private Object wsHoldTt1;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler117;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler118;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler119;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler120;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler121;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler122;
    /** Origem COBOL: WS-HOLD-TT-2 */
    private Object wsHoldTt2;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler123;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler124;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler125;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler126;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler127;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler128;
    /** Origem COBOL: WS-HOLD-TT-3 */
    private Object wsHoldTt3;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler129;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler130;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler131;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler132;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler133;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler134;
    /** Origem COBOL: WS-HOLD-TT-4 */
    private Object wsHoldTt4;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler135;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler136;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler137;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler138;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler139;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler140;
    /** Origem COBOL: WS-HOLD-TT-5 */
    private Object wsHoldTt5;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler141;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler142;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler143;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler144;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler145;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler146;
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
    /** Origem COBOL: WS-3D-Table-Setup */
    private Object ws3dTableSetup;
    /** Origem COBOL: WS-3D-Table
    OCCURS 5 TIMES
    INDEXED BY WS-3D1-IDX */
    private Object[] ws3dTable;
    /** Origem COBOL: WS-3D-A
    PIC: X(05) */
    private String ws3dA;
    /** Origem COBOL: WS-3D-L2
    OCCURS 5 TIMES
    INDEXED BY WS-3D2-IDX */
    private Object[] ws3dL2;
    /** Origem COBOL: WS-3D-L2-B
    PIC: X(05) */
    private String ws3dL2B;
    /** Origem COBOL: WS-3D-L3
    OCCURS 5 TIMES
    INDEXED BY WS-3D3-IDX */
    private Object[] ws3dL3;
    /** Origem COBOL: WS-3D-L3-C
    PIC: 9(05) */
    private int ws3dL3C;
    /** Origem COBOL: WS-Company-Storage */
    private Object wsCompanyStorage;
    /** Origem COBOL: WS-Region-Total
    PIC: 9(8) */
    private int wsRegionTotal;
    /** Origem COBOL: WS-Division-Total
    PIC: 9(8) */
    private int wsDivisionTotal;
    /** Origem COBOL: WS-Company-Total
    PIC: 9(8) */
    private int wsCompanyTotal;

    // ========== Construtor ==========

    public Table2() {
        // Inicialização padrão
        this.wsStSub = 0;
        this.wsStTable = new Object[5];
        this.filler57 = 00010;
        this.filler58 = 00020;
        this.filler59 = 00030;
        this.filler60 = 00040;
        this.filler61 = 00050;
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
        this.filler62 = "3D-A1";
        this.filler63 = "A1LB1";
        this.filler65 = "A1LB2";
        this.filler67 = "A1LB3";
        this.filler69 = "A1LB4";
        this.filler71 = "A1LB5";
        this.filler73 = "3D-A2";
        this.filler74 = "A2LB1";
        this.filler76 = "A2LB2";
        this.filler78 = "A2LB3";
        this.filler80 = "A2LB4";
        this.filler82 = "A2LB5";
        this.filler84 = "3D-A3";
        this.filler85 = "A3LB1";
        this.filler87 = "A3LB2";
        this.filler89 = "A3LB3";
        this.filler91 = "A3LB4";
        this.filler93 = "A3LB5";
        this.filler95 = "3D-A4";
        this.filler96 = "A4LB1";
        this.filler98 = "A4LB2";
        this.filler100 = "A4LB3";
        this.filler102 = "A4LB4";
        this.filler104 = "A4LB5";
        this.filler106 = "3D-A5";
        this.filler107 = "A5LB1";
        this.filler109 = "A5LB2";
        this.filler111 = "A5LB3";
        this.filler113 = "A5LB4";
        this.filler115 = "A5LB5";
        this.filler117 = "TT-A1";
        this.filler123 = "TT-A2";
        this.filler129 = "TT-A3";
        this.filler135 = "TT-A4";
        this.filler141 = "TT-A5";
        this.wsTtSub1 = 0;
        this.wsTtSub2 = 0;
        this.wsTtSub3 = 0;
        this.wsTtTable = new Object[5];
        this.wsTtL2 = new Object[5];
        this.wsTtL3 = new Object[5];
        this.ws3dTable = new Object[5];
        this.ws3dL2 = new Object[5];
        this.ws3dL3 = new Object[5];
        this.wsRegionTotal = 0;
        this.wsDivisionTotal = 0;
        this.wsCompanyTotal = 0;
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
                var1100LoadOtherTables();
                // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: 1100-Load-Other-Tables
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                wsStTableSetup = wsStHold;
                wsDtTableSetup = wsDtHold;
                wsTtTableSetup = wsTtHold;
                ws3dTableSetup = ws3dHold;
                wsStnTableSetup = wsStnHold;
                wsStfATab = wsStnHold;
                wsDtnTableSetup = wsDtnHold;
                wsDthnTableSetup = wsDthnHold;
                // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: 2000-Process
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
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
                System.out.println(spaces);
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
                System.out.println("This is the 3D Indexed Table:" D);
                System.out.println("Index-Varying:" D);
                varying();
                System.out.println("WS-3D-Table Entry: " D WS-3D-A(WS-3D1-IDX) D);
                varying();
                System.out.println(" WS-3D-SUB Entry: " D WS-3D-L2-B(WS-3D1-IDX, WS-3D2-IDX) D);
                varying();
                System.out.println(" WS-3D-SUB-SUB Entry: " D WS-3D-L3-C(WS-3D1-IDX, WS-3D2-IDX, WS-3D3-IDX) D END-PERFORM D END-PERFORM D END-PERFORM);
                System.out.println(spaces);
                // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: * The 3D table represents a company with 5 Divisions and * within those are 5 Regions with data for each region
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: * The table is setup "like" a load where the first 4 values * would be loaded from a file
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: * * Step 1: Sum the 4 numbers from each region and put that total * in spot 5
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: Note: must make sure spot 5 is ZEROES
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                if (not, you will have to break out and) {
                // ADD não parseado
                varying();
                varying();
                // COMPUTE sem operandos suficientes
                System.out.println("Region within Division Total: " WS-3D-L3-C(WS-3D1-IDX, WS-3D2-IDX, 5) END-PERFORM);
    }

    /**
     * Origem COBOL: END-PERFORM
     */
    public void endPerform() {
        // Convertido via LLM (comandos não suportados: 3)
        {
            // TODO: A variável 'WS-3D-L3-C' do COBOL não foi fornecida na lista de
            // variáveis da classe. Assumindo que ela exista como um array 3D de
    }

    /**
     * Origem COBOL: END-PERFORM
     */
    public void endPerform() {
        System.out.println(spaces);
                wsCompanyTotal = function sum (ws3dL3C(all, all, 5));
    }

    /**
     * Origem COBOL: END-COMPUTE
     */
    public void endCompute() {
        System.out.println("Company Total: ");
    }

    /**
     * Origem COBOL: WS-Company-Total
     */
    public void wsCompanyTotal() {
        // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: * Okay, Calculating is fine
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: * Now, can we calculate and print subtotals in one go
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                System.out.println(spaces);
                System.out.println(spaces);
                System.out.println(spaces);
                ws3dTableSetup = ws3dHold;
                // INITIALIZE sem variável
    }

    /**
     * Origem COBOL: WS-Company-Total
     */
    public void wsCompanyTotal() {
        varying();
                varying();
                // COMPUTE sem operandos suficientes
                System.out.println("Total for Region: " WS-3D-L2-B(WS-3D1-IDX, WS-3D2-IDX) " is " WS-3D-L3-C(WS-3D1-IDX, WS-3D2-IDX, 5) END-PERFORM);
                wsDivisionTotal = function sum (ws3dL3C(ws3d1Idx, all, 5)) endCompute;
                System.out.println("Total for Division: " WS-3D-A(WS-3D1-IDX) " is " WS-Division-Total);
                System.out.println(spaces);
    }

    /**
     * Origem COBOL: END-PERFORM
     */
    public void endPerform() {
        wsCompanyTotal = function sum (ws3dL3C(all, all, 5));
    }

    /**
     * Origem COBOL: END-COMPUTE
     */
    public void endCompute() {
        System.out.println(spaces,);
                System.out.println("Company Total: ");
    }

    /**
     * Origem COBOL: WS-Company-Total
     */
    public void wsCompanyTotal() {
        // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: * Show me the numbers for each region for the 4th term
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: * The table is already loaded to I just need to get the right * location
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                System.out.println(spaces);
                System.out.println(spaces);
                System.out.println(spaces);
                varying();
                varying();
                System.out.println("Region " WS-3D-L2-B(WS-3D1-IDX, WS-3D2-IDX) " Total for the 4th Qtr is: " WS-3D-L3-C(WS-3D1-IDX, WS-3D2-IDX, 4) END-PERFORM);
                wsDivisionTotal = function sum (ws3dL3C(ws3d1Idx, all, 4)) endCompute;
                System.out.println("Division " WS-3D-A(WS-3D1-IDX) " Total for 4th Qtr is: " WS-Division-Total);
                System.out.println(spaces);
    }

    /**
     * Origem COBOL: END-PERFORM
     */
    public void endPerform() {
        wsCompanyTotal = function sum (ws3dL3C(all, all, 4));
    }

    /**
     * Origem COBOL: END-COMPUTE
     */
    public void endCompute() {
        System.out.println(spaces,);
                System.out.println("Company Total for 4th Qtr is: ");
    }

    /**
     * Origem COBOL: WS-Company-Total
     */
    public void wsCompanyTotal() {
        // Convertido via LLM (comandos não suportados: 1)
        {
            // TODO: O parágrafo COBOL fornecido (3000-End-Job) é uma rotina de fim de trabalho
            // e não corresponde à lógica de cálculo que o nome do método 'wsCompanyTotal' sugere.
            // A conversão abaixo reflete o código COBOL fornecido literalmente. A lógica de
            // cálculo real para totalPayroll, avgSalary, etc., precisaria ser implementada aqui.
        
            System.out.println("3000-EOJ: ");
            System.out.println("Normally, I would have something to do here");
        }
    }

    /**
     * Ponto de entrada do programa
     */
    public static void main(String[] args) {
        new Table2().goback();
    }

    // ========== Getters e Setters ==========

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

    public String getFiller56() {
        return this.filler56;
    }
    
    public void setFiller56(String filler56) {
        this.filler56 = filler56;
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

    public int getFiller57() {
        return this.filler57;
    }
    
    public void setFiller57(int filler57) {
        this.filler57 = filler57;
    }

    public int getFiller58() {
        return this.filler58;
    }
    
    public void setFiller58(int filler58) {
        this.filler58 = filler58;
    }

    public int getFiller59() {
        return this.filler59;
    }
    
    public void setFiller59(int filler59) {
        this.filler59 = filler59;
    }

    public int getFiller60() {
        return this.filler60;
    }
    
    public void setFiller60(int filler60) {
        this.filler60 = filler60;
    }

    public int getFiller61() {
        return this.filler61;
    }
    
    public void setFiller61(int filler61) {
        this.filler61 = filler61;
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

    public Object getWs3dHold() {
        return this.ws3dHold;
    }
    
    public void setWs3dHold(Object ws3dHold) {
        this.ws3dHold = ws3dHold;
    }

    public Object getWsHold3d1() {
        return this.wsHold3d1;
    }
    
    public void setWsHold3d1(Object wsHold3d1) {
        this.wsHold3d1 = wsHold3d1;
    }

    public String getFiller62() {
        return this.filler62;
    }
    
    public void setFiller62(String filler62) {
        this.filler62 = filler62;
    }

    public String getFiller63() {
        return this.filler63;
    }
    
    public void setFiller63(String filler63) {
        this.filler63 = filler63;
    }

    public String getFiller64() {
        return this.filler64;
    }
    
    public void setFiller64(String filler64) {
        this.filler64 = filler64;
    }

    public String getFiller65() {
        return this.filler65;
    }
    
    public void setFiller65(String filler65) {
        this.filler65 = filler65;
    }

    public String getFiller66() {
        return this.filler66;
    }
    
    public void setFiller66(String filler66) {
        this.filler66 = filler66;
    }

    public String getFiller67() {
        return this.filler67;
    }
    
    public void setFiller67(String filler67) {
        this.filler67 = filler67;
    }

    public String getFiller68() {
        return this.filler68;
    }
    
    public void setFiller68(String filler68) {
        this.filler68 = filler68;
    }

    public String getFiller69() {
        return this.filler69;
    }
    
    public void setFiller69(String filler69) {
        this.filler69 = filler69;
    }

    public String getFiller70() {
        return this.filler70;
    }
    
    public void setFiller70(String filler70) {
        this.filler70 = filler70;
    }

    public String getFiller71() {
        return this.filler71;
    }
    
    public void setFiller71(String filler71) {
        this.filler71 = filler71;
    }

    public String getFiller72() {
        return this.filler72;
    }
    
    public void setFiller72(String filler72) {
        this.filler72 = filler72;
    }

    public Object getWsHold3d2() {
        return this.wsHold3d2;
    }
    
    public void setWsHold3d2(Object wsHold3d2) {
        this.wsHold3d2 = wsHold3d2;
    }

    public String getFiller73() {
        return this.filler73;
    }
    
    public void setFiller73(String filler73) {
        this.filler73 = filler73;
    }

    public String getFiller74() {
        return this.filler74;
    }
    
    public void setFiller74(String filler74) {
        this.filler74 = filler74;
    }

    public String getFiller75() {
        return this.filler75;
    }
    
    public void setFiller75(String filler75) {
        this.filler75 = filler75;
    }

    public String getFiller76() {
        return this.filler76;
    }
    
    public void setFiller76(String filler76) {
        this.filler76 = filler76;
    }

    public String getFiller77() {
        return this.filler77;
    }
    
    public void setFiller77(String filler77) {
        this.filler77 = filler77;
    }

    public String getFiller78() {
        return this.filler78;
    }
    
    public void setFiller78(String filler78) {
        this.filler78 = filler78;
    }

    public String getFiller79() {
        return this.filler79;
    }
    
    public void setFiller79(String filler79) {
        this.filler79 = filler79;
    }

    public String getFiller80() {
        return this.filler80;
    }
    
    public void setFiller80(String filler80) {
        this.filler80 = filler80;
    }

    public String getFiller81() {
        return this.filler81;
    }
    
    public void setFiller81(String filler81) {
        this.filler81 = filler81;
    }

    public String getFiller82() {
        return this.filler82;
    }
    
    public void setFiller82(String filler82) {
        this.filler82 = filler82;
    }

    public String getFiller83() {
        return this.filler83;
    }
    
    public void setFiller83(String filler83) {
        this.filler83 = filler83;
    }

    public Object getWsHold3d3() {
        return this.wsHold3d3;
    }
    
    public void setWsHold3d3(Object wsHold3d3) {
        this.wsHold3d3 = wsHold3d3;
    }

    public String getFiller84() {
        return this.filler84;
    }
    
    public void setFiller84(String filler84) {
        this.filler84 = filler84;
    }

    public String getFiller85() {
        return this.filler85;
    }
    
    public void setFiller85(String filler85) {
        this.filler85 = filler85;
    }

    public String getFiller86() {
        return this.filler86;
    }
    
    public void setFiller86(String filler86) {
        this.filler86 = filler86;
    }

    public String getFiller87() {
        return this.filler87;
    }
    
    public void setFiller87(String filler87) {
        this.filler87 = filler87;
    }

    public String getFiller88() {
        return this.filler88;
    }
    
    public void setFiller88(String filler88) {
        this.filler88 = filler88;
    }

    public String getFiller89() {
        return this.filler89;
    }
    
    public void setFiller89(String filler89) {
        this.filler89 = filler89;
    }

    public String getFiller90() {
        return this.filler90;
    }
    
    public void setFiller90(String filler90) {
        this.filler90 = filler90;
    }

    public String getFiller91() {
        return this.filler91;
    }
    
    public void setFiller91(String filler91) {
        this.filler91 = filler91;
    }

    public String getFiller92() {
        return this.filler92;
    }
    
    public void setFiller92(String filler92) {
        this.filler92 = filler92;
    }

    public String getFiller93() {
        return this.filler93;
    }
    
    public void setFiller93(String filler93) {
        this.filler93 = filler93;
    }

    public String getFiller94() {
        return this.filler94;
    }
    
    public void setFiller94(String filler94) {
        this.filler94 = filler94;
    }

    public Object getWsHold3d4() {
        return this.wsHold3d4;
    }
    
    public void setWsHold3d4(Object wsHold3d4) {
        this.wsHold3d4 = wsHold3d4;
    }

    public String getFiller95() {
        return this.filler95;
    }
    
    public void setFiller95(String filler95) {
        this.filler95 = filler95;
    }

    public String getFiller96() {
        return this.filler96;
    }
    
    public void setFiller96(String filler96) {
        this.filler96 = filler96;
    }

    public String getFiller97() {
        return this.filler97;
    }
    
    public void setFiller97(String filler97) {
        this.filler97 = filler97;
    }

    public String getFiller98() {
        return this.filler98;
    }
    
    public void setFiller98(String filler98) {
        this.filler98 = filler98;
    }

    public String getFiller99() {
        return this.filler99;
    }
    
    public void setFiller99(String filler99) {
        this.filler99 = filler99;
    }

    public String getFiller100() {
        return this.filler100;
    }
    
    public void setFiller100(String filler100) {
        this.filler100 = filler100;
    }

    public String getFiller101() {
        return this.filler101;
    }
    
    public void setFiller101(String filler101) {
        this.filler101 = filler101;
    }

    public String getFiller102() {
        return this.filler102;
    }
    
    public void setFiller102(String filler102) {
        this.filler102 = filler102;
    }

    public String getFiller103() {
        return this.filler103;
    }
    
    public void setFiller103(String filler103) {
        this.filler103 = filler103;
    }

    public String getFiller104() {
        return this.filler104;
    }
    
    public void setFiller104(String filler104) {
        this.filler104 = filler104;
    }

    public String getFiller105() {
        return this.filler105;
    }
    
    public void setFiller105(String filler105) {
        this.filler105 = filler105;
    }

    public Object getWsHold3d5() {
        return this.wsHold3d5;
    }
    
    public void setWsHold3d5(Object wsHold3d5) {
        this.wsHold3d5 = wsHold3d5;
    }

    public String getFiller106() {
        return this.filler106;
    }
    
    public void setFiller106(String filler106) {
        this.filler106 = filler106;
    }

    public String getFiller107() {
        return this.filler107;
    }
    
    public void setFiller107(String filler107) {
        this.filler107 = filler107;
    }

    public String getFiller108() {
        return this.filler108;
    }
    
    public void setFiller108(String filler108) {
        this.filler108 = filler108;
    }

    public String getFiller109() {
        return this.filler109;
    }
    
    public void setFiller109(String filler109) {
        this.filler109 = filler109;
    }

    public String getFiller110() {
        return this.filler110;
    }
    
    public void setFiller110(String filler110) {
        this.filler110 = filler110;
    }

    public String getFiller111() {
        return this.filler111;
    }
    
    public void setFiller111(String filler111) {
        this.filler111 = filler111;
    }

    public String getFiller112() {
        return this.filler112;
    }
    
    public void setFiller112(String filler112) {
        this.filler112 = filler112;
    }

    public String getFiller113() {
        return this.filler113;
    }
    
    public void setFiller113(String filler113) {
        this.filler113 = filler113;
    }

    public String getFiller114() {
        return this.filler114;
    }
    
    public void setFiller114(String filler114) {
        this.filler114 = filler114;
    }

    public String getFiller115() {
        return this.filler115;
    }
    
    public void setFiller115(String filler115) {
        this.filler115 = filler115;
    }

    public String getFiller116() {
        return this.filler116;
    }
    
    public void setFiller116(String filler116) {
        this.filler116 = filler116;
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

    public String getFiller117() {
        return this.filler117;
    }
    
    public void setFiller117(String filler117) {
        this.filler117 = filler117;
    }

    public String getFiller118() {
        return this.filler118;
    }
    
    public void setFiller118(String filler118) {
        this.filler118 = filler118;
    }

    public String getFiller119() {
        return this.filler119;
    }
    
    public void setFiller119(String filler119) {
        this.filler119 = filler119;
    }

    public String getFiller120() {
        return this.filler120;
    }
    
    public void setFiller120(String filler120) {
        this.filler120 = filler120;
    }

    public String getFiller121() {
        return this.filler121;
    }
    
    public void setFiller121(String filler121) {
        this.filler121 = filler121;
    }

    public String getFiller122() {
        return this.filler122;
    }
    
    public void setFiller122(String filler122) {
        this.filler122 = filler122;
    }

    public Object getWsHoldTt2() {
        return this.wsHoldTt2;
    }
    
    public void setWsHoldTt2(Object wsHoldTt2) {
        this.wsHoldTt2 = wsHoldTt2;
    }

    public String getFiller123() {
        return this.filler123;
    }
    
    public void setFiller123(String filler123) {
        this.filler123 = filler123;
    }

    public String getFiller124() {
        return this.filler124;
    }
    
    public void setFiller124(String filler124) {
        this.filler124 = filler124;
    }

    public String getFiller125() {
        return this.filler125;
    }
    
    public void setFiller125(String filler125) {
        this.filler125 = filler125;
    }

    public String getFiller126() {
        return this.filler126;
    }
    
    public void setFiller126(String filler126) {
        this.filler126 = filler126;
    }

    public String getFiller127() {
        return this.filler127;
    }
    
    public void setFiller127(String filler127) {
        this.filler127 = filler127;
    }

    public String getFiller128() {
        return this.filler128;
    }
    
    public void setFiller128(String filler128) {
        this.filler128 = filler128;
    }

    public Object getWsHoldTt3() {
        return this.wsHoldTt3;
    }
    
    public void setWsHoldTt3(Object wsHoldTt3) {
        this.wsHoldTt3 = wsHoldTt3;
    }

    public String getFiller129() {
        return this.filler129;
    }
    
    public void setFiller129(String filler129) {
        this.filler129 = filler129;
    }

    public String getFiller130() {
        return this.filler130;
    }
    
    public void setFiller130(String filler130) {
        this.filler130 = filler130;
    }

    public String getFiller131() {
        return this.filler131;
    }
    
    public void setFiller131(String filler131) {
        this.filler131 = filler131;
    }

    public String getFiller132() {
        return this.filler132;
    }
    
    public void setFiller132(String filler132) {
        this.filler132 = filler132;
    }

    public String getFiller133() {
        return this.filler133;
    }
    
    public void setFiller133(String filler133) {
        this.filler133 = filler133;
    }

    public String getFiller134() {
        return this.filler134;
    }
    
    public void setFiller134(String filler134) {
        this.filler134 = filler134;
    }

    public Object getWsHoldTt4() {
        return this.wsHoldTt4;
    }
    
    public void setWsHoldTt4(Object wsHoldTt4) {
        this.wsHoldTt4 = wsHoldTt4;
    }

    public String getFiller135() {
        return this.filler135;
    }
    
    public void setFiller135(String filler135) {
        this.filler135 = filler135;
    }

    public String getFiller136() {
        return this.filler136;
    }
    
    public void setFiller136(String filler136) {
        this.filler136 = filler136;
    }

    public String getFiller137() {
        return this.filler137;
    }
    
    public void setFiller137(String filler137) {
        this.filler137 = filler137;
    }

    public String getFiller138() {
        return this.filler138;
    }
    
    public void setFiller138(String filler138) {
        this.filler138 = filler138;
    }

    public String getFiller139() {
        return this.filler139;
    }
    
    public void setFiller139(String filler139) {
        this.filler139 = filler139;
    }

    public String getFiller140() {
        return this.filler140;
    }
    
    public void setFiller140(String filler140) {
        this.filler140 = filler140;
    }

    public Object getWsHoldTt5() {
        return this.wsHoldTt5;
    }
    
    public void setWsHoldTt5(Object wsHoldTt5) {
        this.wsHoldTt5 = wsHoldTt5;
    }

    public String getFiller141() {
        return this.filler141;
    }
    
    public void setFiller141(String filler141) {
        this.filler141 = filler141;
    }

    public String getFiller142() {
        return this.filler142;
    }
    
    public void setFiller142(String filler142) {
        this.filler142 = filler142;
    }

    public String getFiller143() {
        return this.filler143;
    }
    
    public void setFiller143(String filler143) {
        this.filler143 = filler143;
    }

    public String getFiller144() {
        return this.filler144;
    }
    
    public void setFiller144(String filler144) {
        this.filler144 = filler144;
    }

    public String getFiller145() {
        return this.filler145;
    }
    
    public void setFiller145(String filler145) {
        this.filler145 = filler145;
    }

    public String getFiller146() {
        return this.filler146;
    }
    
    public void setFiller146(String filler146) {
        this.filler146 = filler146;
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

    public Object getWs3dTableSetup() {
        return this.ws3dTableSetup;
    }
    
    public void setWs3dTableSetup(Object ws3dTableSetup) {
        this.ws3dTableSetup = ws3dTableSetup;
    }

    public Object[] getWs3dTable() {
        return this.ws3dTable;
    }
    
    public void setWs3dTable(Object[] ws3dTable) {
        this.ws3dTable = ws3dTable;
    }

    public String getWs3dA() {
        return this.ws3dA;
    }
    
    public void setWs3dA(String ws3dA) {
        this.ws3dA = ws3dA;
    }

    public Object[] getWs3dL2() {
        return this.ws3dL2;
    }
    
    public void setWs3dL2(Object[] ws3dL2) {
        this.ws3dL2 = ws3dL2;
    }

    public String getWs3dL2B() {
        return this.ws3dL2B;
    }
    
    public void setWs3dL2B(String ws3dL2B) {
        this.ws3dL2B = ws3dL2B;
    }

    public Object[] getWs3dL3() {
        return this.ws3dL3;
    }
    
    public void setWs3dL3(Object[] ws3dL3) {
        this.ws3dL3 = ws3dL3;
    }

    public int getWs3dL3C() {
        return this.ws3dL3C;
    }
    
    public void setWs3dL3C(int ws3dL3C) {
        this.ws3dL3C = ws3dL3C;
    }

    public Object getWsCompanyStorage() {
        return this.wsCompanyStorage;
    }
    
    public void setWsCompanyStorage(Object wsCompanyStorage) {
        this.wsCompanyStorage = wsCompanyStorage;
    }

    public int getWsRegionTotal() {
        return this.wsRegionTotal;
    }
    
    public void setWsRegionTotal(int wsRegionTotal) {
        this.wsRegionTotal = wsRegionTotal;
    }

    public int getWsDivisionTotal() {
        return this.wsDivisionTotal;
    }
    
    public void setWsDivisionTotal(int wsDivisionTotal) {
        this.wsDivisionTotal = wsDivisionTotal;
    }

    public int getWsCompanyTotal() {
        return this.wsCompanyTotal;
    }
    
    public void setWsCompanyTotal(int wsCompanyTotal) {
        this.wsCompanyTotal = wsCompanyTotal;
    }

}