package com.converted.cobol.mainframe.zos.ecbap;

import java.math.BigDecimal;
import java.util.Arrays;

/**
 * Classe convertida do programa COBOL: TABLE3
 * 
 * Arquivo original: TABLE3.cbl
 * 
 * ⚠️ Conversão via regras - revisar manualmente
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-11
 */
public class Table3 {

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
    private String filler147;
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
    private int filler148;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: 9(5) */
    private int filler149;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: 9(5) */
    private int filler150;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: 9(5) */
    private int filler151;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: 9(5) */
    private int filler152;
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
    private String filler153;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler154;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler155;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler156;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler157;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler158;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler159;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler160;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler161;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler162;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler163;
    /** Origem COBOL: WS-HOLD-3D-2 */
    private Object wsHold3d2;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler164;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler165;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler166;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler167;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler168;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler169;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler170;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler171;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler172;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler173;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler174;
    /** Origem COBOL: WS-HOLD-3D-3 */
    private Object wsHold3d3;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler175;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler176;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler177;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler178;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler179;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler180;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler181;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler182;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler183;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler184;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler185;
    /** Origem COBOL: WS-HOLD-3D-4 */
    private Object wsHold3d4;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler186;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler187;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler188;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler189;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler190;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler191;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler192;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler193;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler194;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler195;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler196;
    /** Origem COBOL: WS-HOLD-3D-5 */
    private Object wsHold3d5;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler197;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler198;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler199;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler200;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler201;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler202;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler203;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler204;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler205;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler206;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler207;
    /** Origem COBOL: WS-TT-HOLD */
    private Object wsTtHold;
    /** Origem COBOL: WS-HOLD-TT-1 */
    private Object wsHoldTt1;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler208;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler209;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler210;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler211;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler212;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler213;
    /** Origem COBOL: WS-HOLD-TT-2 */
    private Object wsHoldTt2;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler214;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler215;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler216;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler217;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler218;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler219;
    /** Origem COBOL: WS-HOLD-TT-3 */
    private Object wsHoldTt3;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler220;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler221;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler222;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler223;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler224;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler225;
    /** Origem COBOL: WS-HOLD-TT-4 */
    private Object wsHoldTt4;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler226;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler227;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler228;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler229;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler230;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler231;
    /** Origem COBOL: WS-HOLD-TT-5 */
    private Object wsHoldTt5;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler232;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler233;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler234;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler235;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler236;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler237;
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

    public Table3() {
        // Inicialização padrão
        this.wsStSub = 0;
        this.wsStTable = new Object[5];
        this.filler148 = 00010;
        this.filler149 = 00020;
        this.filler150 = 00030;
        this.filler151 = 00040;
        this.filler152 = 00050;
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
        this.filler153 = "3D-A1";
        this.filler154 = "A1LB1";
        this.filler156 = "A1LB2";
        this.filler158 = "A1LB3";
        this.filler160 = "A1LB4";
        this.filler162 = "A1LB5";
        this.filler164 = "3D-A2";
        this.filler165 = "A2LB1";
        this.filler167 = "A2LB2";
        this.filler169 = "A2LB3";
        this.filler171 = "A2LB4";
        this.filler173 = "A2LB5";
        this.filler175 = "3D-A3";
        this.filler176 = "A3LB1";
        this.filler178 = "A3LB2";
        this.filler180 = "A3LB3";
        this.filler182 = "A3LB4";
        this.filler184 = "A3LB5";
        this.filler186 = "3D-A4";
        this.filler187 = "A4LB1";
        this.filler189 = "A4LB2";
        this.filler191 = "A4LB3";
        this.filler193 = "A4LB4";
        this.filler195 = "A4LB5";
        this.filler197 = "3D-A5";
        this.filler198 = "A5LB1";
        this.filler200 = "A5LB2";
        this.filler202 = "A5LB3";
        this.filler204 = "A5LB4";
        this.filler206 = "A5LB5";
        this.filler208 = "TT-A1";
        this.filler214 = "TT-A2";
        this.filler220 = "TT-A3";
        this.filler226 = "TT-A4";
        this.filler232 = "TT-A5";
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
                // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: * Now, let's play with SEARCHing Tables
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                System.out.println(spaces);
                System.out.println(spaces);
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
        new Table3().goback();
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

    public String getFiller147() {
        return this.filler147;
    }
    
    public void setFiller147(String filler147) {
        this.filler147 = filler147;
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

    public int getFiller148() {
        return this.filler148;
    }
    
    public void setFiller148(int filler148) {
        this.filler148 = filler148;
    }

    public int getFiller149() {
        return this.filler149;
    }
    
    public void setFiller149(int filler149) {
        this.filler149 = filler149;
    }

    public int getFiller150() {
        return this.filler150;
    }
    
    public void setFiller150(int filler150) {
        this.filler150 = filler150;
    }

    public int getFiller151() {
        return this.filler151;
    }
    
    public void setFiller151(int filler151) {
        this.filler151 = filler151;
    }

    public int getFiller152() {
        return this.filler152;
    }
    
    public void setFiller152(int filler152) {
        this.filler152 = filler152;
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

    public String getFiller153() {
        return this.filler153;
    }
    
    public void setFiller153(String filler153) {
        this.filler153 = filler153;
    }

    public String getFiller154() {
        return this.filler154;
    }
    
    public void setFiller154(String filler154) {
        this.filler154 = filler154;
    }

    public String getFiller155() {
        return this.filler155;
    }
    
    public void setFiller155(String filler155) {
        this.filler155 = filler155;
    }

    public String getFiller156() {
        return this.filler156;
    }
    
    public void setFiller156(String filler156) {
        this.filler156 = filler156;
    }

    public String getFiller157() {
        return this.filler157;
    }
    
    public void setFiller157(String filler157) {
        this.filler157 = filler157;
    }

    public String getFiller158() {
        return this.filler158;
    }
    
    public void setFiller158(String filler158) {
        this.filler158 = filler158;
    }

    public String getFiller159() {
        return this.filler159;
    }
    
    public void setFiller159(String filler159) {
        this.filler159 = filler159;
    }

    public String getFiller160() {
        return this.filler160;
    }
    
    public void setFiller160(String filler160) {
        this.filler160 = filler160;
    }

    public String getFiller161() {
        return this.filler161;
    }
    
    public void setFiller161(String filler161) {
        this.filler161 = filler161;
    }

    public String getFiller162() {
        return this.filler162;
    }
    
    public void setFiller162(String filler162) {
        this.filler162 = filler162;
    }

    public String getFiller163() {
        return this.filler163;
    }
    
    public void setFiller163(String filler163) {
        this.filler163 = filler163;
    }

    public Object getWsHold3d2() {
        return this.wsHold3d2;
    }
    
    public void setWsHold3d2(Object wsHold3d2) {
        this.wsHold3d2 = wsHold3d2;
    }

    public String getFiller164() {
        return this.filler164;
    }
    
    public void setFiller164(String filler164) {
        this.filler164 = filler164;
    }

    public String getFiller165() {
        return this.filler165;
    }
    
    public void setFiller165(String filler165) {
        this.filler165 = filler165;
    }

    public String getFiller166() {
        return this.filler166;
    }
    
    public void setFiller166(String filler166) {
        this.filler166 = filler166;
    }

    public String getFiller167() {
        return this.filler167;
    }
    
    public void setFiller167(String filler167) {
        this.filler167 = filler167;
    }

    public String getFiller168() {
        return this.filler168;
    }
    
    public void setFiller168(String filler168) {
        this.filler168 = filler168;
    }

    public String getFiller169() {
        return this.filler169;
    }
    
    public void setFiller169(String filler169) {
        this.filler169 = filler169;
    }

    public String getFiller170() {
        return this.filler170;
    }
    
    public void setFiller170(String filler170) {
        this.filler170 = filler170;
    }

    public String getFiller171() {
        return this.filler171;
    }
    
    public void setFiller171(String filler171) {
        this.filler171 = filler171;
    }

    public String getFiller172() {
        return this.filler172;
    }
    
    public void setFiller172(String filler172) {
        this.filler172 = filler172;
    }

    public String getFiller173() {
        return this.filler173;
    }
    
    public void setFiller173(String filler173) {
        this.filler173 = filler173;
    }

    public String getFiller174() {
        return this.filler174;
    }
    
    public void setFiller174(String filler174) {
        this.filler174 = filler174;
    }

    public Object getWsHold3d3() {
        return this.wsHold3d3;
    }
    
    public void setWsHold3d3(Object wsHold3d3) {
        this.wsHold3d3 = wsHold3d3;
    }

    public String getFiller175() {
        return this.filler175;
    }
    
    public void setFiller175(String filler175) {
        this.filler175 = filler175;
    }

    public String getFiller176() {
        return this.filler176;
    }
    
    public void setFiller176(String filler176) {
        this.filler176 = filler176;
    }

    public String getFiller177() {
        return this.filler177;
    }
    
    public void setFiller177(String filler177) {
        this.filler177 = filler177;
    }

    public String getFiller178() {
        return this.filler178;
    }
    
    public void setFiller178(String filler178) {
        this.filler178 = filler178;
    }

    public String getFiller179() {
        return this.filler179;
    }
    
    public void setFiller179(String filler179) {
        this.filler179 = filler179;
    }

    public String getFiller180() {
        return this.filler180;
    }
    
    public void setFiller180(String filler180) {
        this.filler180 = filler180;
    }

    public String getFiller181() {
        return this.filler181;
    }
    
    public void setFiller181(String filler181) {
        this.filler181 = filler181;
    }

    public String getFiller182() {
        return this.filler182;
    }
    
    public void setFiller182(String filler182) {
        this.filler182 = filler182;
    }

    public String getFiller183() {
        return this.filler183;
    }
    
    public void setFiller183(String filler183) {
        this.filler183 = filler183;
    }

    public String getFiller184() {
        return this.filler184;
    }
    
    public void setFiller184(String filler184) {
        this.filler184 = filler184;
    }

    public String getFiller185() {
        return this.filler185;
    }
    
    public void setFiller185(String filler185) {
        this.filler185 = filler185;
    }

    public Object getWsHold3d4() {
        return this.wsHold3d4;
    }
    
    public void setWsHold3d4(Object wsHold3d4) {
        this.wsHold3d4 = wsHold3d4;
    }

    public String getFiller186() {
        return this.filler186;
    }
    
    public void setFiller186(String filler186) {
        this.filler186 = filler186;
    }

    public String getFiller187() {
        return this.filler187;
    }
    
    public void setFiller187(String filler187) {
        this.filler187 = filler187;
    }

    public String getFiller188() {
        return this.filler188;
    }
    
    public void setFiller188(String filler188) {
        this.filler188 = filler188;
    }

    public String getFiller189() {
        return this.filler189;
    }
    
    public void setFiller189(String filler189) {
        this.filler189 = filler189;
    }

    public String getFiller190() {
        return this.filler190;
    }
    
    public void setFiller190(String filler190) {
        this.filler190 = filler190;
    }

    public String getFiller191() {
        return this.filler191;
    }
    
    public void setFiller191(String filler191) {
        this.filler191 = filler191;
    }

    public String getFiller192() {
        return this.filler192;
    }
    
    public void setFiller192(String filler192) {
        this.filler192 = filler192;
    }

    public String getFiller193() {
        return this.filler193;
    }
    
    public void setFiller193(String filler193) {
        this.filler193 = filler193;
    }

    public String getFiller194() {
        return this.filler194;
    }
    
    public void setFiller194(String filler194) {
        this.filler194 = filler194;
    }

    public String getFiller195() {
        return this.filler195;
    }
    
    public void setFiller195(String filler195) {
        this.filler195 = filler195;
    }

    public String getFiller196() {
        return this.filler196;
    }
    
    public void setFiller196(String filler196) {
        this.filler196 = filler196;
    }

    public Object getWsHold3d5() {
        return this.wsHold3d5;
    }
    
    public void setWsHold3d5(Object wsHold3d5) {
        this.wsHold3d5 = wsHold3d5;
    }

    public String getFiller197() {
        return this.filler197;
    }
    
    public void setFiller197(String filler197) {
        this.filler197 = filler197;
    }

    public String getFiller198() {
        return this.filler198;
    }
    
    public void setFiller198(String filler198) {
        this.filler198 = filler198;
    }

    public String getFiller199() {
        return this.filler199;
    }
    
    public void setFiller199(String filler199) {
        this.filler199 = filler199;
    }

    public String getFiller200() {
        return this.filler200;
    }
    
    public void setFiller200(String filler200) {
        this.filler200 = filler200;
    }

    public String getFiller201() {
        return this.filler201;
    }
    
    public void setFiller201(String filler201) {
        this.filler201 = filler201;
    }

    public String getFiller202() {
        return this.filler202;
    }
    
    public void setFiller202(String filler202) {
        this.filler202 = filler202;
    }

    public String getFiller203() {
        return this.filler203;
    }
    
    public void setFiller203(String filler203) {
        this.filler203 = filler203;
    }

    public String getFiller204() {
        return this.filler204;
    }
    
    public void setFiller204(String filler204) {
        this.filler204 = filler204;
    }

    public String getFiller205() {
        return this.filler205;
    }
    
    public void setFiller205(String filler205) {
        this.filler205 = filler205;
    }

    public String getFiller206() {
        return this.filler206;
    }
    
    public void setFiller206(String filler206) {
        this.filler206 = filler206;
    }

    public String getFiller207() {
        return this.filler207;
    }
    
    public void setFiller207(String filler207) {
        this.filler207 = filler207;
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

    public String getFiller208() {
        return this.filler208;
    }
    
    public void setFiller208(String filler208) {
        this.filler208 = filler208;
    }

    public String getFiller209() {
        return this.filler209;
    }
    
    public void setFiller209(String filler209) {
        this.filler209 = filler209;
    }

    public String getFiller210() {
        return this.filler210;
    }
    
    public void setFiller210(String filler210) {
        this.filler210 = filler210;
    }

    public String getFiller211() {
        return this.filler211;
    }
    
    public void setFiller211(String filler211) {
        this.filler211 = filler211;
    }

    public String getFiller212() {
        return this.filler212;
    }
    
    public void setFiller212(String filler212) {
        this.filler212 = filler212;
    }

    public String getFiller213() {
        return this.filler213;
    }
    
    public void setFiller213(String filler213) {
        this.filler213 = filler213;
    }

    public Object getWsHoldTt2() {
        return this.wsHoldTt2;
    }
    
    public void setWsHoldTt2(Object wsHoldTt2) {
        this.wsHoldTt2 = wsHoldTt2;
    }

    public String getFiller214() {
        return this.filler214;
    }
    
    public void setFiller214(String filler214) {
        this.filler214 = filler214;
    }

    public String getFiller215() {
        return this.filler215;
    }
    
    public void setFiller215(String filler215) {
        this.filler215 = filler215;
    }

    public String getFiller216() {
        return this.filler216;
    }
    
    public void setFiller216(String filler216) {
        this.filler216 = filler216;
    }

    public String getFiller217() {
        return this.filler217;
    }
    
    public void setFiller217(String filler217) {
        this.filler217 = filler217;
    }

    public String getFiller218() {
        return this.filler218;
    }
    
    public void setFiller218(String filler218) {
        this.filler218 = filler218;
    }

    public String getFiller219() {
        return this.filler219;
    }
    
    public void setFiller219(String filler219) {
        this.filler219 = filler219;
    }

    public Object getWsHoldTt3() {
        return this.wsHoldTt3;
    }
    
    public void setWsHoldTt3(Object wsHoldTt3) {
        this.wsHoldTt3 = wsHoldTt3;
    }

    public String getFiller220() {
        return this.filler220;
    }
    
    public void setFiller220(String filler220) {
        this.filler220 = filler220;
    }

    public String getFiller221() {
        return this.filler221;
    }
    
    public void setFiller221(String filler221) {
        this.filler221 = filler221;
    }

    public String getFiller222() {
        return this.filler222;
    }
    
    public void setFiller222(String filler222) {
        this.filler222 = filler222;
    }

    public String getFiller223() {
        return this.filler223;
    }
    
    public void setFiller223(String filler223) {
        this.filler223 = filler223;
    }

    public String getFiller224() {
        return this.filler224;
    }
    
    public void setFiller224(String filler224) {
        this.filler224 = filler224;
    }

    public String getFiller225() {
        return this.filler225;
    }
    
    public void setFiller225(String filler225) {
        this.filler225 = filler225;
    }

    public Object getWsHoldTt4() {
        return this.wsHoldTt4;
    }
    
    public void setWsHoldTt4(Object wsHoldTt4) {
        this.wsHoldTt4 = wsHoldTt4;
    }

    public String getFiller226() {
        return this.filler226;
    }
    
    public void setFiller226(String filler226) {
        this.filler226 = filler226;
    }

    public String getFiller227() {
        return this.filler227;
    }
    
    public void setFiller227(String filler227) {
        this.filler227 = filler227;
    }

    public String getFiller228() {
        return this.filler228;
    }
    
    public void setFiller228(String filler228) {
        this.filler228 = filler228;
    }

    public String getFiller229() {
        return this.filler229;
    }
    
    public void setFiller229(String filler229) {
        this.filler229 = filler229;
    }

    public String getFiller230() {
        return this.filler230;
    }
    
    public void setFiller230(String filler230) {
        this.filler230 = filler230;
    }

    public String getFiller231() {
        return this.filler231;
    }
    
    public void setFiller231(String filler231) {
        this.filler231 = filler231;
    }

    public Object getWsHoldTt5() {
        return this.wsHoldTt5;
    }
    
    public void setWsHoldTt5(Object wsHoldTt5) {
        this.wsHoldTt5 = wsHoldTt5;
    }

    public String getFiller232() {
        return this.filler232;
    }
    
    public void setFiller232(String filler232) {
        this.filler232 = filler232;
    }

    public String getFiller233() {
        return this.filler233;
    }
    
    public void setFiller233(String filler233) {
        this.filler233 = filler233;
    }

    public String getFiller234() {
        return this.filler234;
    }
    
    public void setFiller234(String filler234) {
        this.filler234 = filler234;
    }

    public String getFiller235() {
        return this.filler235;
    }
    
    public void setFiller235(String filler235) {
        this.filler235 = filler235;
    }

    public String getFiller236() {
        return this.filler236;
    }
    
    public void setFiller236(String filler236) {
        this.filler236 = filler236;
    }

    public String getFiller237() {
        return this.filler237;
    }
    
    public void setFiller237(String filler237) {
        this.filler237 = filler237;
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