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
 * @since 2026-02-20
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
    private String filler2941;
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
    private int filler2942;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: 9(5) */
    private int filler2943;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: 9(5) */
    private int filler2944;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: 9(5) */
    private int filler2945;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: 9(5) */
    private int filler2946;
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
    private String filler2947;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler2948;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler2949;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler2950;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler2951;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler2952;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler2953;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler2954;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler2955;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler2956;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler2957;
    /** Origem COBOL: WS-HOLD-3D-2 */
    private Object wsHold3d2;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler2958;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler2959;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler2960;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler2961;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler2962;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler2963;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler2964;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler2965;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler2966;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler2967;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler2968;
    /** Origem COBOL: WS-HOLD-3D-3 */
    private Object wsHold3d3;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler2969;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler2970;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler2971;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler2972;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler2973;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler2974;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler2975;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler2976;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler2977;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler2978;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler2979;
    /** Origem COBOL: WS-HOLD-3D-4 */
    private Object wsHold3d4;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler2980;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler2981;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler2982;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler2983;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler2984;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler2985;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler2986;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler2987;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler2988;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler2989;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler2990;
    /** Origem COBOL: WS-HOLD-3D-5 */
    private Object wsHold3d5;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler2991;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler2992;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler2993;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler2994;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler2995;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler2996;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler2997;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler2998;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler2999;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler3000;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler3001;
    /** Origem COBOL: WS-TT-HOLD */
    private Object wsTtHold;
    /** Origem COBOL: WS-HOLD-TT-1 */
    private Object wsHoldTt1;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler3002;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler3003;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler3004;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler3005;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler3006;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler3007;
    /** Origem COBOL: WS-HOLD-TT-2 */
    private Object wsHoldTt2;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler3008;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler3009;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler3010;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler3011;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler3012;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler3013;
    /** Origem COBOL: WS-HOLD-TT-3 */
    private Object wsHoldTt3;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler3014;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler3015;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler3016;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler3017;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler3018;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler3019;
    /** Origem COBOL: WS-HOLD-TT-4 */
    private Object wsHoldTt4;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler3020;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler3021;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler3022;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler3023;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler3024;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler3025;
    /** Origem COBOL: WS-HOLD-TT-5 */
    private Object wsHoldTt5;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler3026;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler3027;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler3028;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler3029;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler3030;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler3031;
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
        this.filler2942 = 00010;
        this.filler2943 = 00020;
        this.filler2944 = 00030;
        this.filler2945 = 00040;
        this.filler2946 = 00050;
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
        this.filler2947 = "3D-A1";
        this.filler2948 = "A1LB1";
        this.filler2950 = "A1LB2";
        this.filler2952 = "A1LB3";
        this.filler2954 = "A1LB4";
        this.filler2956 = "A1LB5";
        this.filler2958 = "3D-A2";
        this.filler2959 = "A2LB1";
        this.filler2961 = "A2LB2";
        this.filler2963 = "A2LB3";
        this.filler2965 = "A2LB4";
        this.filler2967 = "A2LB5";
        this.filler2969 = "3D-A3";
        this.filler2970 = "A3LB1";
        this.filler2972 = "A3LB2";
        this.filler2974 = "A3LB3";
        this.filler2976 = "A3LB4";
        this.filler2978 = "A3LB5";
        this.filler2980 = "3D-A4";
        this.filler2981 = "A4LB1";
        this.filler2983 = "A4LB2";
        this.filler2985 = "A4LB3";
        this.filler2987 = "A4LB4";
        this.filler2989 = "A4LB5";
        this.filler2991 = "3D-A5";
        this.filler2992 = "A5LB1";
        this.filler2994 = "A5LB2";
        this.filler2996 = "A5LB3";
        this.filler2998 = "A5LB4";
        this.filler3000 = "A5LB5";
        this.filler3002 = "TT-A1";
        this.filler3008 = "TT-A2";
        this.filler3014 = "TT-A3";
        this.filler3020 = "TT-A4";
        this.filler3026 = "TT-A5";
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

    public String getFiller2941() {
        return this.filler2941;
    }
    
    public void setFiller2941(String filler2941) {
        this.filler2941 = filler2941;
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

    public int getFiller2942() {
        return this.filler2942;
    }
    
    public void setFiller2942(int filler2942) {
        this.filler2942 = filler2942;
    }

    public int getFiller2943() {
        return this.filler2943;
    }
    
    public void setFiller2943(int filler2943) {
        this.filler2943 = filler2943;
    }

    public int getFiller2944() {
        return this.filler2944;
    }
    
    public void setFiller2944(int filler2944) {
        this.filler2944 = filler2944;
    }

    public int getFiller2945() {
        return this.filler2945;
    }
    
    public void setFiller2945(int filler2945) {
        this.filler2945 = filler2945;
    }

    public int getFiller2946() {
        return this.filler2946;
    }
    
    public void setFiller2946(int filler2946) {
        this.filler2946 = filler2946;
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

    public String getFiller2947() {
        return this.filler2947;
    }
    
    public void setFiller2947(String filler2947) {
        this.filler2947 = filler2947;
    }

    public String getFiller2948() {
        return this.filler2948;
    }
    
    public void setFiller2948(String filler2948) {
        this.filler2948 = filler2948;
    }

    public String getFiller2949() {
        return this.filler2949;
    }
    
    public void setFiller2949(String filler2949) {
        this.filler2949 = filler2949;
    }

    public String getFiller2950() {
        return this.filler2950;
    }
    
    public void setFiller2950(String filler2950) {
        this.filler2950 = filler2950;
    }

    public String getFiller2951() {
        return this.filler2951;
    }
    
    public void setFiller2951(String filler2951) {
        this.filler2951 = filler2951;
    }

    public String getFiller2952() {
        return this.filler2952;
    }
    
    public void setFiller2952(String filler2952) {
        this.filler2952 = filler2952;
    }

    public String getFiller2953() {
        return this.filler2953;
    }
    
    public void setFiller2953(String filler2953) {
        this.filler2953 = filler2953;
    }

    public String getFiller2954() {
        return this.filler2954;
    }
    
    public void setFiller2954(String filler2954) {
        this.filler2954 = filler2954;
    }

    public String getFiller2955() {
        return this.filler2955;
    }
    
    public void setFiller2955(String filler2955) {
        this.filler2955 = filler2955;
    }

    public String getFiller2956() {
        return this.filler2956;
    }
    
    public void setFiller2956(String filler2956) {
        this.filler2956 = filler2956;
    }

    public String getFiller2957() {
        return this.filler2957;
    }
    
    public void setFiller2957(String filler2957) {
        this.filler2957 = filler2957;
    }

    public Object getWsHold3d2() {
        return this.wsHold3d2;
    }
    
    public void setWsHold3d2(Object wsHold3d2) {
        this.wsHold3d2 = wsHold3d2;
    }

    public String getFiller2958() {
        return this.filler2958;
    }
    
    public void setFiller2958(String filler2958) {
        this.filler2958 = filler2958;
    }

    public String getFiller2959() {
        return this.filler2959;
    }
    
    public void setFiller2959(String filler2959) {
        this.filler2959 = filler2959;
    }

    public String getFiller2960() {
        return this.filler2960;
    }
    
    public void setFiller2960(String filler2960) {
        this.filler2960 = filler2960;
    }

    public String getFiller2961() {
        return this.filler2961;
    }
    
    public void setFiller2961(String filler2961) {
        this.filler2961 = filler2961;
    }

    public String getFiller2962() {
        return this.filler2962;
    }
    
    public void setFiller2962(String filler2962) {
        this.filler2962 = filler2962;
    }

    public String getFiller2963() {
        return this.filler2963;
    }
    
    public void setFiller2963(String filler2963) {
        this.filler2963 = filler2963;
    }

    public String getFiller2964() {
        return this.filler2964;
    }
    
    public void setFiller2964(String filler2964) {
        this.filler2964 = filler2964;
    }

    public String getFiller2965() {
        return this.filler2965;
    }
    
    public void setFiller2965(String filler2965) {
        this.filler2965 = filler2965;
    }

    public String getFiller2966() {
        return this.filler2966;
    }
    
    public void setFiller2966(String filler2966) {
        this.filler2966 = filler2966;
    }

    public String getFiller2967() {
        return this.filler2967;
    }
    
    public void setFiller2967(String filler2967) {
        this.filler2967 = filler2967;
    }

    public String getFiller2968() {
        return this.filler2968;
    }
    
    public void setFiller2968(String filler2968) {
        this.filler2968 = filler2968;
    }

    public Object getWsHold3d3() {
        return this.wsHold3d3;
    }
    
    public void setWsHold3d3(Object wsHold3d3) {
        this.wsHold3d3 = wsHold3d3;
    }

    public String getFiller2969() {
        return this.filler2969;
    }
    
    public void setFiller2969(String filler2969) {
        this.filler2969 = filler2969;
    }

    public String getFiller2970() {
        return this.filler2970;
    }
    
    public void setFiller2970(String filler2970) {
        this.filler2970 = filler2970;
    }

    public String getFiller2971() {
        return this.filler2971;
    }
    
    public void setFiller2971(String filler2971) {
        this.filler2971 = filler2971;
    }

    public String getFiller2972() {
        return this.filler2972;
    }
    
    public void setFiller2972(String filler2972) {
        this.filler2972 = filler2972;
    }

    public String getFiller2973() {
        return this.filler2973;
    }
    
    public void setFiller2973(String filler2973) {
        this.filler2973 = filler2973;
    }

    public String getFiller2974() {
        return this.filler2974;
    }
    
    public void setFiller2974(String filler2974) {
        this.filler2974 = filler2974;
    }

    public String getFiller2975() {
        return this.filler2975;
    }
    
    public void setFiller2975(String filler2975) {
        this.filler2975 = filler2975;
    }

    public String getFiller2976() {
        return this.filler2976;
    }
    
    public void setFiller2976(String filler2976) {
        this.filler2976 = filler2976;
    }

    public String getFiller2977() {
        return this.filler2977;
    }
    
    public void setFiller2977(String filler2977) {
        this.filler2977 = filler2977;
    }

    public String getFiller2978() {
        return this.filler2978;
    }
    
    public void setFiller2978(String filler2978) {
        this.filler2978 = filler2978;
    }

    public String getFiller2979() {
        return this.filler2979;
    }
    
    public void setFiller2979(String filler2979) {
        this.filler2979 = filler2979;
    }

    public Object getWsHold3d4() {
        return this.wsHold3d4;
    }
    
    public void setWsHold3d4(Object wsHold3d4) {
        this.wsHold3d4 = wsHold3d4;
    }

    public String getFiller2980() {
        return this.filler2980;
    }
    
    public void setFiller2980(String filler2980) {
        this.filler2980 = filler2980;
    }

    public String getFiller2981() {
        return this.filler2981;
    }
    
    public void setFiller2981(String filler2981) {
        this.filler2981 = filler2981;
    }

    public String getFiller2982() {
        return this.filler2982;
    }
    
    public void setFiller2982(String filler2982) {
        this.filler2982 = filler2982;
    }

    public String getFiller2983() {
        return this.filler2983;
    }
    
    public void setFiller2983(String filler2983) {
        this.filler2983 = filler2983;
    }

    public String getFiller2984() {
        return this.filler2984;
    }
    
    public void setFiller2984(String filler2984) {
        this.filler2984 = filler2984;
    }

    public String getFiller2985() {
        return this.filler2985;
    }
    
    public void setFiller2985(String filler2985) {
        this.filler2985 = filler2985;
    }

    public String getFiller2986() {
        return this.filler2986;
    }
    
    public void setFiller2986(String filler2986) {
        this.filler2986 = filler2986;
    }

    public String getFiller2987() {
        return this.filler2987;
    }
    
    public void setFiller2987(String filler2987) {
        this.filler2987 = filler2987;
    }

    public String getFiller2988() {
        return this.filler2988;
    }
    
    public void setFiller2988(String filler2988) {
        this.filler2988 = filler2988;
    }

    public String getFiller2989() {
        return this.filler2989;
    }
    
    public void setFiller2989(String filler2989) {
        this.filler2989 = filler2989;
    }

    public String getFiller2990() {
        return this.filler2990;
    }
    
    public void setFiller2990(String filler2990) {
        this.filler2990 = filler2990;
    }

    public Object getWsHold3d5() {
        return this.wsHold3d5;
    }
    
    public void setWsHold3d5(Object wsHold3d5) {
        this.wsHold3d5 = wsHold3d5;
    }

    public String getFiller2991() {
        return this.filler2991;
    }
    
    public void setFiller2991(String filler2991) {
        this.filler2991 = filler2991;
    }

    public String getFiller2992() {
        return this.filler2992;
    }
    
    public void setFiller2992(String filler2992) {
        this.filler2992 = filler2992;
    }

    public String getFiller2993() {
        return this.filler2993;
    }
    
    public void setFiller2993(String filler2993) {
        this.filler2993 = filler2993;
    }

    public String getFiller2994() {
        return this.filler2994;
    }
    
    public void setFiller2994(String filler2994) {
        this.filler2994 = filler2994;
    }

    public String getFiller2995() {
        return this.filler2995;
    }
    
    public void setFiller2995(String filler2995) {
        this.filler2995 = filler2995;
    }

    public String getFiller2996() {
        return this.filler2996;
    }
    
    public void setFiller2996(String filler2996) {
        this.filler2996 = filler2996;
    }

    public String getFiller2997() {
        return this.filler2997;
    }
    
    public void setFiller2997(String filler2997) {
        this.filler2997 = filler2997;
    }

    public String getFiller2998() {
        return this.filler2998;
    }
    
    public void setFiller2998(String filler2998) {
        this.filler2998 = filler2998;
    }

    public String getFiller2999() {
        return this.filler2999;
    }
    
    public void setFiller2999(String filler2999) {
        this.filler2999 = filler2999;
    }

    public String getFiller3000() {
        return this.filler3000;
    }
    
    public void setFiller3000(String filler3000) {
        this.filler3000 = filler3000;
    }

    public String getFiller3001() {
        return this.filler3001;
    }
    
    public void setFiller3001(String filler3001) {
        this.filler3001 = filler3001;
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

    public String getFiller3002() {
        return this.filler3002;
    }
    
    public void setFiller3002(String filler3002) {
        this.filler3002 = filler3002;
    }

    public String getFiller3003() {
        return this.filler3003;
    }
    
    public void setFiller3003(String filler3003) {
        this.filler3003 = filler3003;
    }

    public String getFiller3004() {
        return this.filler3004;
    }
    
    public void setFiller3004(String filler3004) {
        this.filler3004 = filler3004;
    }

    public String getFiller3005() {
        return this.filler3005;
    }
    
    public void setFiller3005(String filler3005) {
        this.filler3005 = filler3005;
    }

    public String getFiller3006() {
        return this.filler3006;
    }
    
    public void setFiller3006(String filler3006) {
        this.filler3006 = filler3006;
    }

    public String getFiller3007() {
        return this.filler3007;
    }
    
    public void setFiller3007(String filler3007) {
        this.filler3007 = filler3007;
    }

    public Object getWsHoldTt2() {
        return this.wsHoldTt2;
    }
    
    public void setWsHoldTt2(Object wsHoldTt2) {
        this.wsHoldTt2 = wsHoldTt2;
    }

    public String getFiller3008() {
        return this.filler3008;
    }
    
    public void setFiller3008(String filler3008) {
        this.filler3008 = filler3008;
    }

    public String getFiller3009() {
        return this.filler3009;
    }
    
    public void setFiller3009(String filler3009) {
        this.filler3009 = filler3009;
    }

    public String getFiller3010() {
        return this.filler3010;
    }
    
    public void setFiller3010(String filler3010) {
        this.filler3010 = filler3010;
    }

    public String getFiller3011() {
        return this.filler3011;
    }
    
    public void setFiller3011(String filler3011) {
        this.filler3011 = filler3011;
    }

    public String getFiller3012() {
        return this.filler3012;
    }
    
    public void setFiller3012(String filler3012) {
        this.filler3012 = filler3012;
    }

    public String getFiller3013() {
        return this.filler3013;
    }
    
    public void setFiller3013(String filler3013) {
        this.filler3013 = filler3013;
    }

    public Object getWsHoldTt3() {
        return this.wsHoldTt3;
    }
    
    public void setWsHoldTt3(Object wsHoldTt3) {
        this.wsHoldTt3 = wsHoldTt3;
    }

    public String getFiller3014() {
        return this.filler3014;
    }
    
    public void setFiller3014(String filler3014) {
        this.filler3014 = filler3014;
    }

    public String getFiller3015() {
        return this.filler3015;
    }
    
    public void setFiller3015(String filler3015) {
        this.filler3015 = filler3015;
    }

    public String getFiller3016() {
        return this.filler3016;
    }
    
    public void setFiller3016(String filler3016) {
        this.filler3016 = filler3016;
    }

    public String getFiller3017() {
        return this.filler3017;
    }
    
    public void setFiller3017(String filler3017) {
        this.filler3017 = filler3017;
    }

    public String getFiller3018() {
        return this.filler3018;
    }
    
    public void setFiller3018(String filler3018) {
        this.filler3018 = filler3018;
    }

    public String getFiller3019() {
        return this.filler3019;
    }
    
    public void setFiller3019(String filler3019) {
        this.filler3019 = filler3019;
    }

    public Object getWsHoldTt4() {
        return this.wsHoldTt4;
    }
    
    public void setWsHoldTt4(Object wsHoldTt4) {
        this.wsHoldTt4 = wsHoldTt4;
    }

    public String getFiller3020() {
        return this.filler3020;
    }
    
    public void setFiller3020(String filler3020) {
        this.filler3020 = filler3020;
    }

    public String getFiller3021() {
        return this.filler3021;
    }
    
    public void setFiller3021(String filler3021) {
        this.filler3021 = filler3021;
    }

    public String getFiller3022() {
        return this.filler3022;
    }
    
    public void setFiller3022(String filler3022) {
        this.filler3022 = filler3022;
    }

    public String getFiller3023() {
        return this.filler3023;
    }
    
    public void setFiller3023(String filler3023) {
        this.filler3023 = filler3023;
    }

    public String getFiller3024() {
        return this.filler3024;
    }
    
    public void setFiller3024(String filler3024) {
        this.filler3024 = filler3024;
    }

    public String getFiller3025() {
        return this.filler3025;
    }
    
    public void setFiller3025(String filler3025) {
        this.filler3025 = filler3025;
    }

    public Object getWsHoldTt5() {
        return this.wsHoldTt5;
    }
    
    public void setWsHoldTt5(Object wsHoldTt5) {
        this.wsHoldTt5 = wsHoldTt5;
    }

    public String getFiller3026() {
        return this.filler3026;
    }
    
    public void setFiller3026(String filler3026) {
        this.filler3026 = filler3026;
    }

    public String getFiller3027() {
        return this.filler3027;
    }
    
    public void setFiller3027(String filler3027) {
        this.filler3027 = filler3027;
    }

    public String getFiller3028() {
        return this.filler3028;
    }
    
    public void setFiller3028(String filler3028) {
        this.filler3028 = filler3028;
    }

    public String getFiller3029() {
        return this.filler3029;
    }
    
    public void setFiller3029(String filler3029) {
        this.filler3029 = filler3029;
    }

    public String getFiller3030() {
        return this.filler3030;
    }
    
    public void setFiller3030(String filler3030) {
        this.filler3030 = filler3030;
    }

    public String getFiller3031() {
        return this.filler3031;
    }
    
    public void setFiller3031(String filler3031) {
        this.filler3031 = filler3031;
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