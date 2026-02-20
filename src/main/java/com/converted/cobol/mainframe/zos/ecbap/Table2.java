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
 * @since 2026-02-20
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
    private String filler2795;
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
    private int filler2796;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: 9(5) */
    private int filler2797;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: 9(5) */
    private int filler2798;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: 9(5) */
    private int filler2799;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: 9(5) */
    private int filler2800;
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
    private String filler2801;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler2802;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler2803;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler2804;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler2805;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler2806;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler2807;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler2808;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler2809;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler2810;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler2811;
    /** Origem COBOL: WS-HOLD-3D-2 */
    private Object wsHold3d2;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler2812;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler2813;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler2814;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler2815;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler2816;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler2817;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler2818;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler2819;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler2820;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler2821;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler2822;
    /** Origem COBOL: WS-HOLD-3D-3 */
    private Object wsHold3d3;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler2823;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler2824;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler2825;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler2826;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler2827;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler2828;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler2829;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler2830;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler2831;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler2832;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler2833;
    /** Origem COBOL: WS-HOLD-3D-4 */
    private Object wsHold3d4;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler2834;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler2835;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler2836;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler2837;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler2838;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler2839;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler2840;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler2841;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler2842;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler2843;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler2844;
    /** Origem COBOL: WS-HOLD-3D-5 */
    private Object wsHold3d5;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler2845;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler2846;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler2847;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler2848;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler2849;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler2850;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler2851;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler2852;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler2853;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler2854;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler2855;
    /** Origem COBOL: WS-TT-HOLD */
    private Object wsTtHold;
    /** Origem COBOL: WS-HOLD-TT-1 */
    private Object wsHoldTt1;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler2856;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler2857;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler2858;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler2859;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler2860;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler2861;
    /** Origem COBOL: WS-HOLD-TT-2 */
    private Object wsHoldTt2;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler2862;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler2863;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler2864;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler2865;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler2866;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler2867;
    /** Origem COBOL: WS-HOLD-TT-3 */
    private Object wsHoldTt3;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler2868;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler2869;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler2870;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler2871;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler2872;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler2873;
    /** Origem COBOL: WS-HOLD-TT-4 */
    private Object wsHoldTt4;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler2874;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler2875;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler2876;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler2877;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler2878;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler2879;
    /** Origem COBOL: WS-HOLD-TT-5 */
    private Object wsHoldTt5;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler2880;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler2881;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler2882;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler2883;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler2884;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler2885;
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
        this.filler2796 = 00010;
        this.filler2797 = 00020;
        this.filler2798 = 00030;
        this.filler2799 = 00040;
        this.filler2800 = 00050;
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
        this.filler2801 = "3D-A1";
        this.filler2802 = "A1LB1";
        this.filler2804 = "A1LB2";
        this.filler2806 = "A1LB3";
        this.filler2808 = "A1LB4";
        this.filler2810 = "A1LB5";
        this.filler2812 = "3D-A2";
        this.filler2813 = "A2LB1";
        this.filler2815 = "A2LB2";
        this.filler2817 = "A2LB3";
        this.filler2819 = "A2LB4";
        this.filler2821 = "A2LB5";
        this.filler2823 = "3D-A3";
        this.filler2824 = "A3LB1";
        this.filler2826 = "A3LB2";
        this.filler2828 = "A3LB3";
        this.filler2830 = "A3LB4";
        this.filler2832 = "A3LB5";
        this.filler2834 = "3D-A4";
        this.filler2835 = "A4LB1";
        this.filler2837 = "A4LB2";
        this.filler2839 = "A4LB3";
        this.filler2841 = "A4LB4";
        this.filler2843 = "A4LB5";
        this.filler2845 = "3D-A5";
        this.filler2846 = "A5LB1";
        this.filler2848 = "A5LB2";
        this.filler2850 = "A5LB3";
        this.filler2852 = "A5LB4";
        this.filler2854 = "A5LB5";
        this.filler2856 = "TT-A1";
        this.filler2862 = "TT-A2";
        this.filler2868 = "TT-A3";
        this.filler2874 = "TT-A4";
        this.filler2880 = "TT-A5";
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
        // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: * 12 WS-Region-Total PIC 9(8) VALUE 0
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: * 12 WS-Division-Total PIC 9(8) VALUE 0
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: * 12 WS-Company-Total PIC 9(8) VALUE 0
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                varying();
                wsDivisionTotal = function sum (ws3dL3C(ws3d1Idx, all, 5)) endCompute;
                System.out.println("Division within Company Total: " WS-Division-Total);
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
            // TODO: O parágrafo COBOL original '3000-End-Job' era um placeholder.
            // O nome do método 'wsCompanyTotal' sugere que os cálculos de totais da empresa deveriam ser implementados aqui.
            // Em uma aplicação moderna, a saída direta para o console deve ser substituída por um framework de logging (ex: SLF4J, Log4j).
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

    public String getFiller2795() {
        return this.filler2795;
    }
    
    public void setFiller2795(String filler2795) {
        this.filler2795 = filler2795;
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

    public int getFiller2796() {
        return this.filler2796;
    }
    
    public void setFiller2796(int filler2796) {
        this.filler2796 = filler2796;
    }

    public int getFiller2797() {
        return this.filler2797;
    }
    
    public void setFiller2797(int filler2797) {
        this.filler2797 = filler2797;
    }

    public int getFiller2798() {
        return this.filler2798;
    }
    
    public void setFiller2798(int filler2798) {
        this.filler2798 = filler2798;
    }

    public int getFiller2799() {
        return this.filler2799;
    }
    
    public void setFiller2799(int filler2799) {
        this.filler2799 = filler2799;
    }

    public int getFiller2800() {
        return this.filler2800;
    }
    
    public void setFiller2800(int filler2800) {
        this.filler2800 = filler2800;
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

    public String getFiller2801() {
        return this.filler2801;
    }
    
    public void setFiller2801(String filler2801) {
        this.filler2801 = filler2801;
    }

    public String getFiller2802() {
        return this.filler2802;
    }
    
    public void setFiller2802(String filler2802) {
        this.filler2802 = filler2802;
    }

    public String getFiller2803() {
        return this.filler2803;
    }
    
    public void setFiller2803(String filler2803) {
        this.filler2803 = filler2803;
    }

    public String getFiller2804() {
        return this.filler2804;
    }
    
    public void setFiller2804(String filler2804) {
        this.filler2804 = filler2804;
    }

    public String getFiller2805() {
        return this.filler2805;
    }
    
    public void setFiller2805(String filler2805) {
        this.filler2805 = filler2805;
    }

    public String getFiller2806() {
        return this.filler2806;
    }
    
    public void setFiller2806(String filler2806) {
        this.filler2806 = filler2806;
    }

    public String getFiller2807() {
        return this.filler2807;
    }
    
    public void setFiller2807(String filler2807) {
        this.filler2807 = filler2807;
    }

    public String getFiller2808() {
        return this.filler2808;
    }
    
    public void setFiller2808(String filler2808) {
        this.filler2808 = filler2808;
    }

    public String getFiller2809() {
        return this.filler2809;
    }
    
    public void setFiller2809(String filler2809) {
        this.filler2809 = filler2809;
    }

    public String getFiller2810() {
        return this.filler2810;
    }
    
    public void setFiller2810(String filler2810) {
        this.filler2810 = filler2810;
    }

    public String getFiller2811() {
        return this.filler2811;
    }
    
    public void setFiller2811(String filler2811) {
        this.filler2811 = filler2811;
    }

    public Object getWsHold3d2() {
        return this.wsHold3d2;
    }
    
    public void setWsHold3d2(Object wsHold3d2) {
        this.wsHold3d2 = wsHold3d2;
    }

    public String getFiller2812() {
        return this.filler2812;
    }
    
    public void setFiller2812(String filler2812) {
        this.filler2812 = filler2812;
    }

    public String getFiller2813() {
        return this.filler2813;
    }
    
    public void setFiller2813(String filler2813) {
        this.filler2813 = filler2813;
    }

    public String getFiller2814() {
        return this.filler2814;
    }
    
    public void setFiller2814(String filler2814) {
        this.filler2814 = filler2814;
    }

    public String getFiller2815() {
        return this.filler2815;
    }
    
    public void setFiller2815(String filler2815) {
        this.filler2815 = filler2815;
    }

    public String getFiller2816() {
        return this.filler2816;
    }
    
    public void setFiller2816(String filler2816) {
        this.filler2816 = filler2816;
    }

    public String getFiller2817() {
        return this.filler2817;
    }
    
    public void setFiller2817(String filler2817) {
        this.filler2817 = filler2817;
    }

    public String getFiller2818() {
        return this.filler2818;
    }
    
    public void setFiller2818(String filler2818) {
        this.filler2818 = filler2818;
    }

    public String getFiller2819() {
        return this.filler2819;
    }
    
    public void setFiller2819(String filler2819) {
        this.filler2819 = filler2819;
    }

    public String getFiller2820() {
        return this.filler2820;
    }
    
    public void setFiller2820(String filler2820) {
        this.filler2820 = filler2820;
    }

    public String getFiller2821() {
        return this.filler2821;
    }
    
    public void setFiller2821(String filler2821) {
        this.filler2821 = filler2821;
    }

    public String getFiller2822() {
        return this.filler2822;
    }
    
    public void setFiller2822(String filler2822) {
        this.filler2822 = filler2822;
    }

    public Object getWsHold3d3() {
        return this.wsHold3d3;
    }
    
    public void setWsHold3d3(Object wsHold3d3) {
        this.wsHold3d3 = wsHold3d3;
    }

    public String getFiller2823() {
        return this.filler2823;
    }
    
    public void setFiller2823(String filler2823) {
        this.filler2823 = filler2823;
    }

    public String getFiller2824() {
        return this.filler2824;
    }
    
    public void setFiller2824(String filler2824) {
        this.filler2824 = filler2824;
    }

    public String getFiller2825() {
        return this.filler2825;
    }
    
    public void setFiller2825(String filler2825) {
        this.filler2825 = filler2825;
    }

    public String getFiller2826() {
        return this.filler2826;
    }
    
    public void setFiller2826(String filler2826) {
        this.filler2826 = filler2826;
    }

    public String getFiller2827() {
        return this.filler2827;
    }
    
    public void setFiller2827(String filler2827) {
        this.filler2827 = filler2827;
    }

    public String getFiller2828() {
        return this.filler2828;
    }
    
    public void setFiller2828(String filler2828) {
        this.filler2828 = filler2828;
    }

    public String getFiller2829() {
        return this.filler2829;
    }
    
    public void setFiller2829(String filler2829) {
        this.filler2829 = filler2829;
    }

    public String getFiller2830() {
        return this.filler2830;
    }
    
    public void setFiller2830(String filler2830) {
        this.filler2830 = filler2830;
    }

    public String getFiller2831() {
        return this.filler2831;
    }
    
    public void setFiller2831(String filler2831) {
        this.filler2831 = filler2831;
    }

    public String getFiller2832() {
        return this.filler2832;
    }
    
    public void setFiller2832(String filler2832) {
        this.filler2832 = filler2832;
    }

    public String getFiller2833() {
        return this.filler2833;
    }
    
    public void setFiller2833(String filler2833) {
        this.filler2833 = filler2833;
    }

    public Object getWsHold3d4() {
        return this.wsHold3d4;
    }
    
    public void setWsHold3d4(Object wsHold3d4) {
        this.wsHold3d4 = wsHold3d4;
    }

    public String getFiller2834() {
        return this.filler2834;
    }
    
    public void setFiller2834(String filler2834) {
        this.filler2834 = filler2834;
    }

    public String getFiller2835() {
        return this.filler2835;
    }
    
    public void setFiller2835(String filler2835) {
        this.filler2835 = filler2835;
    }

    public String getFiller2836() {
        return this.filler2836;
    }
    
    public void setFiller2836(String filler2836) {
        this.filler2836 = filler2836;
    }

    public String getFiller2837() {
        return this.filler2837;
    }
    
    public void setFiller2837(String filler2837) {
        this.filler2837 = filler2837;
    }

    public String getFiller2838() {
        return this.filler2838;
    }
    
    public void setFiller2838(String filler2838) {
        this.filler2838 = filler2838;
    }

    public String getFiller2839() {
        return this.filler2839;
    }
    
    public void setFiller2839(String filler2839) {
        this.filler2839 = filler2839;
    }

    public String getFiller2840() {
        return this.filler2840;
    }
    
    public void setFiller2840(String filler2840) {
        this.filler2840 = filler2840;
    }

    public String getFiller2841() {
        return this.filler2841;
    }
    
    public void setFiller2841(String filler2841) {
        this.filler2841 = filler2841;
    }

    public String getFiller2842() {
        return this.filler2842;
    }
    
    public void setFiller2842(String filler2842) {
        this.filler2842 = filler2842;
    }

    public String getFiller2843() {
        return this.filler2843;
    }
    
    public void setFiller2843(String filler2843) {
        this.filler2843 = filler2843;
    }

    public String getFiller2844() {
        return this.filler2844;
    }
    
    public void setFiller2844(String filler2844) {
        this.filler2844 = filler2844;
    }

    public Object getWsHold3d5() {
        return this.wsHold3d5;
    }
    
    public void setWsHold3d5(Object wsHold3d5) {
        this.wsHold3d5 = wsHold3d5;
    }

    public String getFiller2845() {
        return this.filler2845;
    }
    
    public void setFiller2845(String filler2845) {
        this.filler2845 = filler2845;
    }

    public String getFiller2846() {
        return this.filler2846;
    }
    
    public void setFiller2846(String filler2846) {
        this.filler2846 = filler2846;
    }

    public String getFiller2847() {
        return this.filler2847;
    }
    
    public void setFiller2847(String filler2847) {
        this.filler2847 = filler2847;
    }

    public String getFiller2848() {
        return this.filler2848;
    }
    
    public void setFiller2848(String filler2848) {
        this.filler2848 = filler2848;
    }

    public String getFiller2849() {
        return this.filler2849;
    }
    
    public void setFiller2849(String filler2849) {
        this.filler2849 = filler2849;
    }

    public String getFiller2850() {
        return this.filler2850;
    }
    
    public void setFiller2850(String filler2850) {
        this.filler2850 = filler2850;
    }

    public String getFiller2851() {
        return this.filler2851;
    }
    
    public void setFiller2851(String filler2851) {
        this.filler2851 = filler2851;
    }

    public String getFiller2852() {
        return this.filler2852;
    }
    
    public void setFiller2852(String filler2852) {
        this.filler2852 = filler2852;
    }

    public String getFiller2853() {
        return this.filler2853;
    }
    
    public void setFiller2853(String filler2853) {
        this.filler2853 = filler2853;
    }

    public String getFiller2854() {
        return this.filler2854;
    }
    
    public void setFiller2854(String filler2854) {
        this.filler2854 = filler2854;
    }

    public String getFiller2855() {
        return this.filler2855;
    }
    
    public void setFiller2855(String filler2855) {
        this.filler2855 = filler2855;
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

    public String getFiller2856() {
        return this.filler2856;
    }
    
    public void setFiller2856(String filler2856) {
        this.filler2856 = filler2856;
    }

    public String getFiller2857() {
        return this.filler2857;
    }
    
    public void setFiller2857(String filler2857) {
        this.filler2857 = filler2857;
    }

    public String getFiller2858() {
        return this.filler2858;
    }
    
    public void setFiller2858(String filler2858) {
        this.filler2858 = filler2858;
    }

    public String getFiller2859() {
        return this.filler2859;
    }
    
    public void setFiller2859(String filler2859) {
        this.filler2859 = filler2859;
    }

    public String getFiller2860() {
        return this.filler2860;
    }
    
    public void setFiller2860(String filler2860) {
        this.filler2860 = filler2860;
    }

    public String getFiller2861() {
        return this.filler2861;
    }
    
    public void setFiller2861(String filler2861) {
        this.filler2861 = filler2861;
    }

    public Object getWsHoldTt2() {
        return this.wsHoldTt2;
    }
    
    public void setWsHoldTt2(Object wsHoldTt2) {
        this.wsHoldTt2 = wsHoldTt2;
    }

    public String getFiller2862() {
        return this.filler2862;
    }
    
    public void setFiller2862(String filler2862) {
        this.filler2862 = filler2862;
    }

    public String getFiller2863() {
        return this.filler2863;
    }
    
    public void setFiller2863(String filler2863) {
        this.filler2863 = filler2863;
    }

    public String getFiller2864() {
        return this.filler2864;
    }
    
    public void setFiller2864(String filler2864) {
        this.filler2864 = filler2864;
    }

    public String getFiller2865() {
        return this.filler2865;
    }
    
    public void setFiller2865(String filler2865) {
        this.filler2865 = filler2865;
    }

    public String getFiller2866() {
        return this.filler2866;
    }
    
    public void setFiller2866(String filler2866) {
        this.filler2866 = filler2866;
    }

    public String getFiller2867() {
        return this.filler2867;
    }
    
    public void setFiller2867(String filler2867) {
        this.filler2867 = filler2867;
    }

    public Object getWsHoldTt3() {
        return this.wsHoldTt3;
    }
    
    public void setWsHoldTt3(Object wsHoldTt3) {
        this.wsHoldTt3 = wsHoldTt3;
    }

    public String getFiller2868() {
        return this.filler2868;
    }
    
    public void setFiller2868(String filler2868) {
        this.filler2868 = filler2868;
    }

    public String getFiller2869() {
        return this.filler2869;
    }
    
    public void setFiller2869(String filler2869) {
        this.filler2869 = filler2869;
    }

    public String getFiller2870() {
        return this.filler2870;
    }
    
    public void setFiller2870(String filler2870) {
        this.filler2870 = filler2870;
    }

    public String getFiller2871() {
        return this.filler2871;
    }
    
    public void setFiller2871(String filler2871) {
        this.filler2871 = filler2871;
    }

    public String getFiller2872() {
        return this.filler2872;
    }
    
    public void setFiller2872(String filler2872) {
        this.filler2872 = filler2872;
    }

    public String getFiller2873() {
        return this.filler2873;
    }
    
    public void setFiller2873(String filler2873) {
        this.filler2873 = filler2873;
    }

    public Object getWsHoldTt4() {
        return this.wsHoldTt4;
    }
    
    public void setWsHoldTt4(Object wsHoldTt4) {
        this.wsHoldTt4 = wsHoldTt4;
    }

    public String getFiller2874() {
        return this.filler2874;
    }
    
    public void setFiller2874(String filler2874) {
        this.filler2874 = filler2874;
    }

    public String getFiller2875() {
        return this.filler2875;
    }
    
    public void setFiller2875(String filler2875) {
        this.filler2875 = filler2875;
    }

    public String getFiller2876() {
        return this.filler2876;
    }
    
    public void setFiller2876(String filler2876) {
        this.filler2876 = filler2876;
    }

    public String getFiller2877() {
        return this.filler2877;
    }
    
    public void setFiller2877(String filler2877) {
        this.filler2877 = filler2877;
    }

    public String getFiller2878() {
        return this.filler2878;
    }
    
    public void setFiller2878(String filler2878) {
        this.filler2878 = filler2878;
    }

    public String getFiller2879() {
        return this.filler2879;
    }
    
    public void setFiller2879(String filler2879) {
        this.filler2879 = filler2879;
    }

    public Object getWsHoldTt5() {
        return this.wsHoldTt5;
    }
    
    public void setWsHoldTt5(Object wsHoldTt5) {
        this.wsHoldTt5 = wsHoldTt5;
    }

    public String getFiller2880() {
        return this.filler2880;
    }
    
    public void setFiller2880(String filler2880) {
        this.filler2880 = filler2880;
    }

    public String getFiller2881() {
        return this.filler2881;
    }
    
    public void setFiller2881(String filler2881) {
        this.filler2881 = filler2881;
    }

    public String getFiller2882() {
        return this.filler2882;
    }
    
    public void setFiller2882(String filler2882) {
        this.filler2882 = filler2882;
    }

    public String getFiller2883() {
        return this.filler2883;
    }
    
    public void setFiller2883(String filler2883) {
        this.filler2883 = filler2883;
    }

    public String getFiller2884() {
        return this.filler2884;
    }
    
    public void setFiller2884(String filler2884) {
        this.filler2884 = filler2884;
    }

    public String getFiller2885() {
        return this.filler2885;
    }
    
    public void setFiller2885(String filler2885) {
        this.filler2885 = filler2885;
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