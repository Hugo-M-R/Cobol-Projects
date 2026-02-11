package com.converted.cobol.mainframe.zos.ecbap;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Arrays;

/**
 * Classe convertida do programa COBOL: TABLENA
 * 
 * Arquivo original: TABLENA.cbl
 * 
 * ⚠️ Conversão via regras - revisar manualmente
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-11
 */
public class Tablena {

    // ========== Campos ==========

    /** Origem COBOL: WS-1D-HOLD */
    private Object ws1dHold;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler238;
    /** Origem COBOL: WS-1DN-HOLD */
    private Object ws1dnHold;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: 9(5) */
    private int filler239;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: 9(5) */
    private int filler240;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: 9(5) */
    private int filler241;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: 9(5) */
    private int filler242;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: 9(5) */
    private int filler243;
    /** Origem COBOL: WS-1D-Table-Storage */
    private Object ws1dTableStorage;
    /** Origem COBOL: WS-1D-Element-Cnt
    PIC: 9 */
    private int ws1dElementCnt;
    /** Origem COBOL: WS-1D-SUB
    PIC: 9 */
    private int ws1dSub;
    /** Origem COBOL: WS-1D-Table-Setup */
    private Object ws1dTableSetup;
    /** Origem COBOL: WS-1D-Table
    OCCURS 5 TIMES */
    private Object[] ws1dTable;
    /** Origem COBOL: WS-1D-A
    PIC: X(05) */
    private String ws1dA;
    /** Origem COBOL: WS-1DN-Table-Storage */
    private Object ws1dnTableStorage;
    /** Origem COBOL: WS-1DN-Element-Cnt
    PIC: 9 */
    private int ws1dnElementCnt;
    /** Origem COBOL: WS-1DN-SUB
    PIC: 9 */
    private int ws1dnSub;
    /** Origem COBOL: WS-1DN-Table-Setup */
    private Object ws1dnTableSetup;
    /** Origem COBOL: WS-1DN-Table
    OCCURS 5 TIMES */
    private Object[] ws1dnTable;
    /** Origem COBOL: WS-1DN-A
    PIC: 9(05) */
    private int ws1dnA;
    /** Origem COBOL: WS-St-Crs-HOLD */
    private Object wsStCrsHold;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(20) */
    private String filler244;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(48) */
    private String filler245;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(20) */
    private String filler246;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(48) */
    private String filler247;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(20) */
    private String filler248;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(48) */
    private String filler249;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(20) */
    private String filler250;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(48) */
    private String filler251;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(20) */
    private String filler252;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(48) */
    private String filler253;
    /** Origem COBOL: WS-2D-HOLD */
    private Object ws2dHold;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler254;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler255;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler256;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler257;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler258;
    /** Origem COBOL: WS-2DN-HOLD */
    private Object ws2dnHold;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler259;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler260;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler261;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler262;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler263;
    /** Origem COBOL: WS-2D-Table-Storage */
    private Object ws2dTableStorage;
    /** Origem COBOL: WS-2D-Element1-Cnt
    PIC: 9 */
    private int ws2dElement1Cnt;
    /** Origem COBOL: WS-2D-Element2-Cnt
    PIC: 9 */
    private int ws2dElement2Cnt;
    /** Origem COBOL: WS-2D-SUB1
    PIC: 9 */
    private int ws2dSub1;
    /** Origem COBOL: WS-2D-SUB2
    PIC: 9 */
    private int ws2dSub2;
    /** Origem COBOL: WS-2D-Table-Setup */
    private Object ws2dTableSetup;
    /** Origem COBOL: WS-2D-Table
    OCCURS 5 TIMES */
    private Object[] ws2dTable;
    /** Origem COBOL: WS-2D-A
    PIC: X(05) */
    private String ws2dA;
    /** Origem COBOL: WS-2D-L2
    OCCURS 5 TIMES */
    private Object[] ws2dL2;
    /** Origem COBOL: WS-2D-L2-B
    PIC: X(05) */
    private String ws2dL2B;
    /** Origem COBOL: WS-2DN-Table-Storage */
    private Object ws2dnTableStorage;
    /** Origem COBOL: WS-2DN-Element1-Cnt
    PIC: 9 */
    private int ws2dnElement1Cnt;
    /** Origem COBOL: WS-2DN-Element2-Cnt
    PIC: 9 */
    private int ws2dnElement2Cnt;
    /** Origem COBOL: WS-2DN-SUB1
    PIC: 9 */
    private int ws2dnSub1;
    /** Origem COBOL: WS-2DN-SUB2
    PIC: 9 */
    private int ws2dnSub2;
    /** Origem COBOL: WS-2DN-Table-Setup */
    private Object ws2dnTableSetup;
    /** Origem COBOL: WS-2DN-Table
    OCCURS 5 TIMES */
    private Object[] ws2dnTable;
    /** Origem COBOL: WS-2DN-A
    PIC: X(05) */
    private String ws2dnA;
    /** Origem COBOL: WS-2DN-L2
    OCCURS 5 TIMES */
    private Object[] ws2dnL2;
    /** Origem COBOL: WS-2DN-L2-B
    PIC: S999v99 */
    private BigDecimal ws2dnL2B;
    /** Origem COBOL: WS-Std-Crs-Table-Storage */
    private Object wsStdCrsTableStorage;
    /** Origem COBOL: WS-SC-Element1-Cnt
    PIC: 9 */
    private int wsScElement1Cnt;
    /** Origem COBOL: WS-SC-Element2-Cnt
    PIC: 9 */
    private int wsScElement2Cnt;
    /** Origem COBOL: WS-SC-Table-Setup */
    private Object wsScTableSetup;
    /** Origem COBOL: WS-SC-Student-Table */
    private Object wsScStudentTable;
    /** Origem COBOL: WS-SC-Student-Name
    PIC: X(20) */
    private String wsScStudentName;
    /** Origem COBOL: WS-SC-Course-Table */
    private Object wsScCourseTable;
    /** Origem COBOL: WS-SC-Course-Name
    PIC: X(07) */
    private String wsScCourseName;
    /** Origem COBOL: WS-SC-Course-Grade
    PIC: X(01) */
    private String wsScCourseGrade;
    /** Origem COBOL: WS-SC-Valid-Grade */
    private Object wsScValidGrade;
    /** Origem COBOL: WS-3DS-HOLD */
    private Object ws3dsHold;
    /** Origem COBOL: WS-HOLD-3DS-1 */
    private Object wsHold3ds1;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler264;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler265;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler266;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler267;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler268;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler269;
    /** Origem COBOL: WS-HOLD-3DS-2 */
    private Object wsHold3ds2;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler270;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler271;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler272;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler273;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler274;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler275;
    /** Origem COBOL: WS-HOLD-3DS-3 */
    private Object wsHold3ds3;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler276;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler277;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler278;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler279;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler280;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler281;
    /** Origem COBOL: WS-HOLD-3DS-4 */
    private Object wsHold3ds4;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler282;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler283;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler284;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler285;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler286;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler287;
    /** Origem COBOL: WS-HOLD-3DS-5 */
    private Object wsHold3ds5;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler288;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler289;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler290;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler291;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler292;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler293;
    /** Origem COBOL: WS-3DI-HOLD */
    private Object ws3diHold;
    /** Origem COBOL: WS-HOLD-3DI-1 */
    private Object wsHold3di1;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler294;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler295;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(20) */
    private String filler296;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler297;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(20) */
    private String filler298;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler299;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(20) */
    private String filler300;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler301;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(20) */
    private String filler302;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler303;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(20) */
    private String filler304;
    /** Origem COBOL: WS-HOLD-3DI-2 */
    private Object wsHold3di2;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler305;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler306;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(20) */
    private String filler307;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler308;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(20) */
    private String filler309;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler310;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(20) */
    private String filler311;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler312;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(20) */
    private String filler313;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler314;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(20) */
    private String filler315;
    /** Origem COBOL: WS-HOLD-3DI-3 */
    private Object wsHold3di3;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler316;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler317;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(20) */
    private String filler318;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler319;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(20) */
    private String filler320;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler321;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(20) */
    private String filler322;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler323;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(20) */
    private String filler324;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler325;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(20) */
    private String filler326;
    /** Origem COBOL: WS-HOLD-3DI-4 */
    private Object wsHold3di4;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler327;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler328;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(20) */
    private String filler329;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler330;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(20) */
    private String filler331;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler332;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(20) */
    private String filler333;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler334;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(20) */
    private String filler335;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler336;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(20) */
    private String filler337;
    /** Origem COBOL: WS-HOLD-3DI-5 */
    private Object wsHold3di5;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler338;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler339;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(20) */
    private String filler340;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler341;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(20) */
    private String filler342;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler343;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(20) */
    private String filler344;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler345;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(20) */
    private String filler346;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler347;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(20) */
    private String filler348;
    /** Origem COBOL: WS-3DS-Table-Storage */
    private Object ws3dsTableStorage;
    /** Origem COBOL: WS-3DS-Element1-Cnt
    PIC: 9 */
    private int ws3dsElement1Cnt;
    /** Origem COBOL: WS-3DS-Element2-Cnt
    PIC: 9 */
    private int ws3dsElement2Cnt;
    /** Origem COBOL: WS-3DS-Element3-Cnt
    PIC: 9 */
    private int ws3dsElement3Cnt;
    /** Origem COBOL: WS-3DS-SUB1
    PIC: 9 */
    private int ws3dsSub1;
    /** Origem COBOL: WS-3DS-SUB2
    PIC: 9 */
    private int ws3dsSub2;
    /** Origem COBOL: WS-3DS-SUB3
    PIC: 9 */
    private int ws3dsSub3;
    /** Origem COBOL: WS-3DS-Table-Setup */
    private Object ws3dsTableSetup;
    /** Origem COBOL: WS-3DS-Table
    OCCURS 5 TIMES */
    private Object[] ws3dsTable;
    /** Origem COBOL: WS-3DS-A
    PIC: X(05) */
    private String ws3dsA;
    /** Origem COBOL: WS-3DS-L2
    OCCURS 5 TIMES */
    private Object[] ws3dsL2;
    /** Origem COBOL: WS-3DS-L2-B
    PIC: X(05) */
    private String ws3dsL2B;
    /** Origem COBOL: WS-3DS-L3
    OCCURS 5 TIMES */
    private Object[] ws3dsL3;
    /** Origem COBOL: WS-3DS-L3-C
    PIC: X(05) */
    private String ws3dsL3C;
    /** Origem COBOL: WS-3DI-Table-Storage */
    private Object ws3diTableStorage;
    /** Origem COBOL: WS-3DI-Element1-Cnt
    PIC: 9 */
    private int ws3diElement1Cnt;
    /** Origem COBOL: WS-3DI-Element2-Cnt
    PIC: 9 */
    private int ws3diElement2Cnt;
    /** Origem COBOL: WS-3DI-Element3-Cnt
    PIC: 9 */
    private int ws3diElement3Cnt;
    /** Origem COBOL: WS-3DI-Table-Setup */
    private Object ws3diTableSetup;
    /** Origem COBOL: WS-3DI-Table
    OCCURS 5 TIMES
    INDEXED BY WS-3DI1-IDX */
    private Object[] ws3diTable;
    /** Origem COBOL: WS-3DI-A
    PIC: X(05) */
    private String ws3diA;
    /** Origem COBOL: WS-3DI-L2
    OCCURS 5 TIMES
    INDEXED BY WS-3DI2-IDX */
    private Object[] ws3diL2;
    /** Origem COBOL: WS-3DI-L2-B
    PIC: X(05) */
    private String ws3diL2B;
    /** Origem COBOL: WS-3DI-L3
    OCCURS 4 TIMES
    INDEXED BY WS-3DI3-IDX */
    private Object[] ws3diL3;
    /** Origem COBOL: WS-3DI-L3-C
    PIC: 9(05) */
    private int ws3diL3C;
    /** Origem COBOL: WS-State-HOLD */
    private Object wsStateHold;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler349;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler350;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler351;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler352;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler353;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler354;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler355;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler356;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler357;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler358;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler359;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler360;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler361;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler362;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler363;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler364;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler365;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler366;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler367;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler368;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler369;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler370;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler371;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler372;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler373;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler374;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler375;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler376;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler377;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler378;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler379;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler380;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler381;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler382;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler383;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler384;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler385;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler386;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler387;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler388;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler389;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler390;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler391;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler392;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler393;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler394;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler395;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler396;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler397;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler398;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(30) */
    private String filler399;
    /** Origem COBOL: WS-State-Table-Storage */
    private Object wsStateTableStorage;
    /** Origem COBOL: WS-State-Element-Cnt
    PIC: 99 */
    private int wsStateElementCnt;
    /** Origem COBOL: WS-State-Table-Setup */
    private Object wsStateTableSetup;
    /** Origem COBOL: WS-State-Table
    OCCURS 51 TIMES */
    private Object[] wsStateTable;
    /** Origem COBOL: WS-State-Full-Name
    PIC: X(21) */
    private String wsStateFullName;
    /** Origem COBOL: WS-State-Abbrev-Name
    PIC: X(7) */
    private String wsStateAbbrevName;
    /** Origem COBOL: WS-State-Abbrev
    PIC: X(2) */
    private String wsStateAbbrev;
    /** Origem COBOL: WS-Student-Course-Storage */
    private Object wsStudentCourseStorage;
    /** Origem COBOL: WS-Student-Found-Flag
    PIC: X */
    private String wsStudentFoundFlag;
    /** Origem COBOL: WS-Student-Found */
    private Object wsStudentFound;
    /** Origem COBOL: WS-Student-Not-Found */
    private Object wsStudentNotFound;
    /** Origem COBOL: WS-Company-Storage */
    private Object wsCompanyStorage;
    /** Origem COBOL: WS-Region-Total
    PIC: S9(4) */
    private int wsRegionTotal;
    /** Origem COBOL: WS-Division-Total
    PIC: S9(4) */
    private int wsDivisionTotal;
    /** Origem COBOL: WS-Company-Total
    PIC: S9(8) */
    private int wsCompanyTotal;
    /** Origem COBOL: WS-Region-Counter
    PIC: S9(4) */
    private int wsRegionCounter;
    /** Origem COBOL: WS-Division-Counter
    PIC: S9(4) */
    private int wsDivisionCounter;
    /** Origem COBOL: WS-Company-Counter
    PIC: S9(4) */
    private int wsCompanyCounter;
    /** Origem COBOL: WS-Average-Display
    PIC: ZZZZZ9 */
    private String wsAverageDisplay;
    /** Origem COBOL: WS-Function-Storage */
    private Object wsFunctionStorage;
    /** Origem COBOL: WS-Show-Number
    PIC: 999999 */
    private int wsShowNumber;
    /** Origem COBOL: WS-Hold-Counter
    PIC: S9(4) */
    private int wsHoldCounter;
    /** Origem COBOL: WS-Hold-Value
    PIC: S9(4) */
    private int wsHoldValue;
    /** Origem COBOL: WS-Hold-High-Value
    PIC: S9(4) */
    private int wsHoldHighValue;
    /** Origem COBOL: WS-Hold-Low-Value
    PIC: S9(4) */
    private int wsHoldLowValue;

    // ========== Construtor ==========

    public Tablena() {
        // Inicialização padrão
        this.filler239 = 00010;
        this.filler240 = 00040;
        this.filler241 = 00050;
        this.filler242 = 00020;
        this.filler243 = 00030;
        this.ws1dElementCnt = 5;
        this.ws1dSub = 0;
        this.ws1dTable = new Object[5];
        this.ws1dnElementCnt = 5;
        this.ws1dnSub = 0;
        this.ws1dnTable = new Object[5];
        this.ws2dElement1Cnt = 5;
        this.ws2dElement2Cnt = 5;
        this.ws2dSub1 = 0;
        this.ws2dSub2 = 0;
        this.ws2dTable = new Object[5];
        this.ws2dL2 = new Object[5];
        this.ws2dnElement1Cnt = 5;
        this.ws2dnElement2Cnt = 5;
        this.ws2dnSub1 = 0;
        this.ws2dnSub2 = 0;
        this.ws2dnTable = new Object[5];
        this.ws2dnL2 = new Object[5];
        this.wsScElement1Cnt = 5;
        this.wsScElement2Cnt = 6;
        this.filler264 = "TT-A1";
        this.filler270 = "TT-A2";
        this.filler276 = "TT-A3";
        this.filler282 = "TT-A4";
        this.filler288 = "TT-A5";
        this.filler294 = "3D-A1";
        this.filler295 = "A1LB1";
        this.filler297 = "A1LB2";
        this.filler299 = "A1LB3";
        this.filler301 = "A1LB4";
        this.filler303 = "A1LB5";
        this.filler305 = "3D-A2";
        this.filler306 = "A2LB1";
        this.filler308 = "A2LB2";
        this.filler310 = "A2LB3";
        this.filler312 = "A2LB4";
        this.filler314 = "A2LB5";
        this.filler316 = "3D-A3";
        this.filler317 = "A3LB1";
        this.filler319 = "A3LB2";
        this.filler321 = "A3LB3";
        this.filler323 = "A3LB4";
        this.filler325 = "A3LB5";
        this.filler327 = "3D-A4";
        this.filler328 = "A4LB1";
        this.filler330 = "A4LB2";
        this.filler332 = "A4LB3";
        this.filler334 = "A4LB4";
        this.filler336 = "A4LB5";
        this.filler338 = "3D-A5";
        this.filler339 = "A5LB1";
        this.filler341 = "A5LB2";
        this.filler343 = "A5LB3";
        this.filler345 = "A5LB4";
        this.filler347 = "A5LB5";
        this.ws3dsElement1Cnt = 5;
        this.ws3dsElement2Cnt = 5;
        this.ws3dsElement3Cnt = 5;
        this.ws3dsSub1 = 0;
        this.ws3dsSub2 = 0;
        this.ws3dsSub3 = 0;
        this.ws3dsTable = new Object[5];
        this.ws3dsL2 = new Object[5];
        this.ws3dsL3 = new Object[5];
        this.ws3diElement1Cnt = 5;
        this.ws3diElement2Cnt = 5;
        this.ws3diElement3Cnt = 4;
        this.ws3diTable = new Object[5];
        this.ws3diL2 = new Object[5];
        this.ws3diL3 = new Object[4];
        this.wsStateElementCnt = 51;
        this.wsStateTable = new Object[51];
        this.wsStudentFound = Y;
        this.wsStudentNotFound = N;
        this.wsRegionTotal = 0;
        this.wsDivisionTotal = 0;
        this.wsCompanyTotal = 0;
        this.wsRegionCounter = 0;
        this.wsDivisionCounter = 0;
        this.wsCompanyCounter = 0;
        this.wsHoldCounter = 0;
        this.wsHoldValue = 0;
        this.wsHoldHighValue = 0000;
        this.wsHoldLowValue = 9999;
    }

    // ========== Métodos ==========

    /**
     * Origem COBOL: GOBACK
     */
    public void goback() {
        // Convertido via LLM (comandos não suportados: 7)
        {
            // Parágrafo: 1100-Load-WS-Tables (executado a partir de 1000-Begin-Job)
            // MOVE WS-1D-HOLD TO WS-1D
    }

    /**
     * Origem COBOL: END-COMPUTE
     */
    public void endCompute() {
        System.out.println("Function - Max Number - 1D table is: ");
    }

    /**
     * Origem COBOL: WS-Show-Number
     */
    public void wsShowNumber() {
        if (you need to walk the table) {
                // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: * Need to setup a Hold variable and compare instead
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                // INITIALIZE sem variável
                varying();
                if ((ws1dnA(ws1dnSub)) > wsHoldHighValue) {
                wsHoldHighValue = ws1dnA(ws1dnSub);
        endIf = ws1dnA(ws1dnSub);
    }

    /**
     * Origem COBOL: END-PERFORM
     */
    public void endPerform() {
        wsShowNumber = wsHoldHighValue;
                System.out.println(");
                ();
    }

    /**
     * Origem COBOL: WS-Show-Number
     */
    public void wsShowNumber() {
        // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: * Use the 1D Number table, SUM the values
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: * Since it is a known number of elements, this will work
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                System.out.println("Total the values: ");
                wsShowNumber = function sum( ws1dnA(1), ws1dnA(2), ws1dnA(3), ws1dnA(4), ws1dnA(5), );
    }

    /**
     * Origem COBOL: END-COMPUTE
     */
    public void endCompute() {
        System.out.println("Function - Total - 1D table is: ");
    }

    /**
     * Origem COBOL: WS-Show-Number
     */
    public void wsShowNumber() {
        if (you need to walk the table) {
                // ADD não parseado
                // INITIALIZE sem variável
                varying();
                wsHoldHighValue = wsHoldHighValue + ws1dnA(ws1dnSub); // ou wsHoldHighValue.add(ws1dnA(ws1dnSub)) para BigDecimal
    }

    /**
     * Origem COBOL: END-PERFORM
     */
    public void endPerform() {
        wsShowNumber = wsHoldHighValue;
                System.out.println(");
                ();
    }

    /**
     * Origem COBOL: WS-Show-Number
     */
    public void wsShowNumber() {
        // Convertido via LLM (comandos não suportados: 2)
        {
            // COBOL: DISPLAY "Average(MEAN) the values: "
            System.out.println("Average(MEAN) the values: ");
        
            // COBOL: COMPUTE WS-Show-Number = FUNCTION MEAN(WS-1DN-A(1)...WS-1DN-A(5))
            // Java: Calcula a média dos 5 primeiros elementos da tabela ws1dnTable.
            // Arrays COBOL são baseados em 1, então WS-1DN-A(1) a (5) corresponde aos índices 0 a 4 em Java.
        
            // TODO: Verifique o tipo de dado real dos elementos em ws1dnTable. Assumindo que são numéricos.
            BigDecimal sum = Arrays.stream(ws1dnTable, 0, 5)
                    .map(element -> new BigDecimal(element.toString()))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
        
            BigDecimal count = new BigDecimal("5");
        
            // TODO: O resultado do cálculo é atribuído a uma variável local 'wsShowNumber'.
            // O COBOL original atribuiu isso a uma variável que pode ser um membro da classe.
            // Atribua este resultado à variável de membro da classe apropriada, se existir.
            BigDecimal wsShowNumber = sum.divide(count, java.math.MathContext.DECIMAL64);
        }
    }

    /**
     * Origem COBOL: END-COMPUTE
     */
    public void endCompute() {
        System.out.println("Function - Average of Values - 1D table is: ");
    }

    /**
     * Origem COBOL: WS-Show-Number
     */
    public void wsShowNumber() {
        if (you need to walk the table) {
                // ADD não parseado
                // INITIALIZE sem variável
                varying();
                wsHoldCounter = wsHoldCounter + +1; // ou wsHoldCounter.add(+1) para BigDecimal
                wsHoldValue = wsHoldValue + ws1dnA(ws1dnSub); // ou wsHoldValue.add(ws1dnA(ws1dnSub)) para BigDecimal
    }

    /**
     * Origem COBOL: END-PERFORM
     */
    public void endPerform() {
        wsShowNumber = wsHoldValue / wsHoldCounter;
                System.out.println(");
                ();
    }

    /**
     * Origem COBOL: WS-Show-Number
     */
    public void wsShowNumber() {
        System.out.println(space);
                System.out.println("On to 2D tables!!!");
                System.out.println(space);
                a = on;
        var2d = on;
        table = on;
        and = on;
        do = on;
        some = on;
        reporting = on;
                // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: * This is the Student-Course-Grade table
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: * Print a line showing the student name, then follow that with * a list of the courses and grades
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                varying();
                System.out.println(space);
                System.out.println(wsScStudentName(wsScStIdx));
                varying();
                System.out.println("Course: " WS-SC-Course-Name (WS-SC-St-IDX, WS-SC-Crs-IDX) " Grade: " WS-SC-Course-Grade (WS-SC-St-IDX, WS-SC-Crs-IDX) END-PERFORM);
    }

    /**
     * Origem COBOL: END-PERFORM
     */
    public void endPerform() {
        System.out.println(space);
                System.out.println("On to 3D tables!!!");
                System.out.println(space);
                // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: * On to 3D tables
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: This is "Company Data"
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: * It breaks down into: * Division: * Region: * 4 Quarterly numbers for each Region
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: * * Calculate for Region Total * Division Total and * Company Total
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: * * Calculating for Company first: * (ALL) is not available for this so have to walk the table
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                varying();
                varying();
                varying();
                wsCompanyTotal = wsCompanyTotal + ws3diL3C(ws3di1Idx, ws3di2Idx, ws3di3Idx) endCompute endPerform endPerform;
    }

    /**
     * Origem COBOL: END-PERFORM
     */
    public void endPerform() {
        System.out.println(space);
                System.out.println("Company Total: " WS-Company-Total);
                System.out.println(space);
                // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: * Okay, Calculating is fine
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: * Calculate and print subtotals in one go
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                System.out.println(space);
                System.out.println("Company Totals Report - By Region");
                System.out.println(space);
                // INITIALIZE sem variável
    }

    /**
     * Origem COBOL: WS-Company-Total
     */
    public void wsCompanyTotal() {
        varying();
                varying();
                varying();
                wsRegionTotal = wsRegionTotal + ws3diL3C(ws3di1Idx, ws3di2Idx, ws3di3Idx) endCompute endPerform;
                System.out.println("Total for Region: " WS-3DI-L2-B(WS-3DI1-IDX, WS-3DI2-IDX) " is " WS-Region-Total);
                wsDivisionTotal = wsDivisionTotal + wsRegionTotal;
                // INITIALIZE sem variável
                System.out.println(" Total for Division: " WS-3DI-A(WS-3DI1-IDX) " is " WS-Division-Total);
                System.out.println(space);
                wsCompanyTotal = wsCompanyTotal + wsDivisionTotal;
                // INITIALIZE sem variável
    }

    /**
     * Origem COBOL: END-PERFORM
     */
    public void endPerform() {
        System.out.println(space);
                System.out.println(" Total for Company is: ");
    }

    /**
     * Origem COBOL: WS-Company-Total
     */
    public void wsCompanyTotal() {
        // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: * Show me the numbers for each region just for the 4th quarter
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                System.out.println(space);
                System.out.println("Company Totals Report");
                System.out.println("By Region - 4th Quarter Only");
                System.out.println(space);
                // INITIALIZE sem variável
    }

    /**
     * Origem COBOL: WS-Company-Total
     */
    public void wsCompanyTotal() {
        varying();
                varying();
                wsRegionTotal = ws3diL3C(ws3di1Idx, ws3di2Idx, 4) endCompute;
                System.out.println("Total for Region: " WS-3DI-L2-B(WS-3DI1-IDX, WS-3DI2-IDX) " is " WS-Region-Total);
                wsDivisionTotal = wsDivisionTotal + wsRegionTotal;
                // INITIALIZE sem variável
                System.out.println(" Total for Division: " WS-3DI-A(WS-3DI1-IDX) " is " WS-Division-Total);
                System.out.println(space);
                wsCompanyTotal = wsCompanyTotal + wsDivisionTotal;
                // INITIALIZE sem variável
    }

    /**
     * Origem COBOL: END-PERFORM
     */
    public void endPerform() {
        System.out.println(space);
                System.out.println(" Total for Company is: ");
    }

    /**
     * Origem COBOL: WS-Company-Total
     */
    public void wsCompanyTotal() {
        // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: * Report the Average for each region and division
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                System.out.println(space);
                System.out.println("Company Totals Report - By Region");
                System.out.println("Average per Region and Division");
                System.out.println(space);
                // INITIALIZE sem variável
    }

    /**
     * Origem COBOL: WS-Company-Counter
     */
    public void wsCompanyCounter() {
        varying();
                varying();
                varying();
                wsRegionTotal = wsRegionTotal + ws3diL3C(ws3di1Idx, ws3di2Idx, ws3di3Idx) endCompute;
                wsRegionCounter = wsRegionCounter + +1; // ou wsRegionCounter.add(+1) para BigDecimal
                wsAverageDisplay = wsRegionTotal / wsRegionCounter; // ou wsRegionTotal.divide(wsRegionCounter, RoundingMode.HALF_UP) para BigDecimal
                System.out.println("There was a problem with divide);
                System.out.println("Average for Region: " WS-3DI-L2-B(WS-3DI1-IDX, WS-3DI2-IDX) " is " WS-Average-Display);
                wsDivisionTotal = wsDivisionTotal + wsRegionTotal;
                wsDivisionCounter = wsDivisionCounter + wsRegionCounter; // ou wsDivisionCounter.add(wsRegionCounter) para BigDecimal
                // INITIALIZE sem variável
                wsAverageDisplay = (wsDivisionTotal / wsDivisionCounter);
                System.out.println(" Average for Division: " WS-3DI-A(WS-3DI1-IDX) " is " WS-Average-Display);
                System.out.println(space);
                wsCompanyTotal = wsCompanyTotal + wsDivisionTotal;
                wsCompanyCounter = wsCompanyCounter + wsDivisionCounter; // ou wsCompanyCounter.add(wsDivisionCounter) para BigDecimal
                // INITIALIZE sem variável
    }

    /**
     * Origem COBOL: END-PERFORM
     */
    public void endPerform() {
        System.out.println(space);
                wsAverageDisplay = wsCompanyTotal / wsCompanyCounter; // ou wsCompanyTotal.divide(wsCompanyCounter, RoundingMode.HALF_UP) para BigDecimal
                System.out.println("There was a problem with divide);
                System.out.println(" Average for Region/Division/Company is: ");
    }

    /**
     * Origem COBOL: WS-Average-Display
     */
    public void wsAverageDisplay() {
        // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: 2200-Do-Some-Searching
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                System.out.println(space);
                System.out.println("Searching Tables!!!");
                System.out.println(space);
                case doing multiple searches using the same * status flag, make sure to:
                it = false;
                // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: no searching
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                wsStudentNotFound = true;
                varying();
                wsScCrsIdx = var1;
                case (WS-SC-Course-Name (WS-SC-St-IDX, WS-SC-Crs-IDX) = 'PIAN003' AND WS-SC-Course-Grade (WS-SC-St-IDX, WS-SC-Crs-IDX) = 'B'):
                System.out.println('*** Musician Found ***' WS-SC-Student-Name(WS-SC-St-IDX) " got an B in PIAN003);
                wsStudentFound = true;
    }

    /**
     * Origem COBOL: END-PERFORM
     */
    public void endPerform() {
        System.out.println(space);
                System.out.println("Searching Again!");
                System.out.println(space);
                wsStudentNotFound = true;
                varying();
                wsScCrsIdx = var1;
                case (WS-SC-Course-Name (WS-SC-St-IDX, WS-SC-Crs-IDX) = 'TUBA567' AND WS-SC-Course-Grade (WS-SC-St-IDX, WS-SC-Crs-IDX) = 'A'):
                System.out.println('*** Musician Found ***');
                System.out.println(wsScStudentName(wsScStIdx) " got an a in tuba567);
                wsStudentFound = true;
    }

    /**
     * Origem COBOL: END-PERFORM
     */
    public void endPerform() {
        System.out.println(space);
                System.out.println("Searching Again!");
                System.out.println(space);
                wsStudentNotFound = true;
                varying();
                wsScCrsIdx = var1;
                case (WS-SC-Course-Name (WS-SC-St-IDX, WS-SC-Crs-IDX) = 'EART164' AND WS-SC-Student-Name (WS-SC-St-IDX) = 'SALLY HARRIS'):
                System.out.println('*** Student Found ***');
                System.out.println(wsScStudentName(wsScStIdx) " has taken eart164);
                wsStudentFound = true;
    }

    /**
     * Origem COBOL: END-PERFORM
     */
    public void endPerform() {
        System.out.println(space);
                System.out.println("Searching Again!");
                System.out.println(space);
                wsStudentNotFound = true;
                varying();
                wsScCrsIdx = var1;
                case (WS-SC-Course-Name (WS-SC-St-IDX, WS-SC-Crs-IDX) = 'TRIG551' OR 'DRUM310'):
                System.out.println('*** Student Found ***');
                System.out.println(wsScStudentName(wsScStIdx) " has taken " wsScCourseName(wsScStIdx, wsScCrsIdx) ");
                wsStudentFound = true;
    }

    /**
     * Origem COBOL: END-PERFORM
     */
    public void endPerform() {
        System.out.println(space);
                System.out.println("Searching Again!");
                System.out.println(space);
                // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: * Find EVERYBODY who's studied BIOL ogy * Use a REF-MOD to filter out all the classes
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: * Note the difference between this search and the next
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: * This one will only show LISA one time even though she * has taken two BIOL classes
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                varying();
                wsScCrsIdx = var1;
                case (WS-SC-Course-Name (WS-SC-St-IDX, WS-SC-Crs-IDX)(1:4) = 'BIOL'):
                System.out.println('*** Student Found ***');
                System.out.println(wsScStudentName(wsScStIdx) " has taken " wsScCourseName(wsScStIdx, wsScCrsIdx) ");
                // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: " END-SEARCH
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
    }

    /**
     * Origem COBOL: END-PERFORM
     */
    public void endPerform() {
        System.out.println(space);
                System.out.println("Searching Again!");
                System.out.println(space);
                // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: * Find EVERYBODY who's studied BIOL ogy * Use a REF-MOD to filter out all the classes
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: * This one will show LISA twice because she has * taken two BIOL classes
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                varying();
                varying();
                case (WS-SC-Course-Name (WS-SC-St-IDX, WS-SC-Crs-IDX)(1:4) = 'BIOL'):
                System.out.println('*** Student Found ***');
                System.out.println(wsScStudentName(wsScStIdx) " has taken " wsScCourseName(wsScStIdx, wsScCrsIdx) ");
                // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: " END-SEARCH END-PERFORM
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
    }

    /**
     * Origem COBOL: END-PERFORM
     */
    public void endPerform() {
        System.out.println(space);
                System.out.println("Searching Again!");
                System.out.println(space);
                wsStudentNotFound = true;
                varying();
                wsScCrsIdx = var1;
                case (WS-SC-Course-Name (WS-SC-St-IDX, WS-SC-Crs-IDX) = 'PSYC23A' AND WS-SC-Student-Name (WS-SC-St-IDX) = 'LISA CRUDUP'):
                System.out.println('*** Student Found ***');
                System.out.println(wsScStudentName(wsScStIdx) " has taken " wsScCourseName(wsScStIdx, wsScCrsIdx) " and recieved a " wsScCourseGrade(wsScStIdx, wsScCrsIdx) ");
                wsStudentFound = true;
    }

    /**
     * Origem COBOL: END-PERFORM
     */
    public void endPerform() {
        if (wsStudentNotFound) {
                System.out.println("<<< Student Not Found >>>");
                }
                System.out.println(space);
                System.out.println("Searching Again!");
                System.out.println(space);
                varying();
                wsScCrsIdx = var1;
                case NOT WS-SC-Valid-Grade (WS-SC-St-IDX, WS-SC-Crs-IDX):
                System.out.println('*** Bad Grade Found ***');
                System.out.println(wsScStudentName(wsScStIdx) " has taken " wsScCourseName(wsScStIdx, wsScCrsIdx) " and recieved a " wsScCourseGrade(wsScStIdx, wsScCrsIdx) ");
                // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: " END-SEARCH
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
    }

    /**
     * Origem COBOL: END-PERFORM
     */
    public void endPerform() {
        if (wsStudentNotFound) {
                System.out.println("<<< No Bad Grades were found);
                }
                System.out.println(space);
                System.out.println("Done Searching Tables!!!");
                System.out.println(space);
                // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: 2300-Do-Some-Searching-All
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                System.out.println(space);
                System.out.println("Searching Tables using ALL");
                System.out.println(space);
                System.out.println('RECORD NOT FOUND');
                case WS-State-Abbrev(WS-State-IDX) = 'TN':
                System.out.println(wsStateAbbrev (wsStateIdx) " is also known as " wsStateAbbrevName(wsStateIdx) " and it's full name is " wsStateFullName (wsStateIdx) ");
                // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: "
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
    }

    /**
     * Origem COBOL: END-SEARCH
     */
    public void endSearch() {
        System.out.println(space);
                System.out.println("Done Searching Tables with ALL!!!");
                System.out.println(space);
                // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: 2900-Display-The-Tables
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                System.out.println("If DEBUG MODE is on, A bunch of tables will show);
                // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: "
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: * Simple Table with Alphanumeric data
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                System.out.println("This is the Simple 1D Table:" D);
                System.out.println("Using numbers as subscripts:" D);
                System.out.println("WS-1D-Table - 1: " WS-1D-A(1));
                System.out.println("WS-1D-Table - 2: " WS-1D-A(2));
                System.out.println("WS-1D-Table - 3: " WS-1D-A(3));
                System.out.println("WS-1D-Table - 4: " WS-1D-A(4));
                System.out.println("WS-1D-Table - 5: " WS-1D-A(5));
                System.out.println(space);
                System.out.println("This is the Simple 1D Table:" D);
                System.out.println("Using subscript addition:" D);
                ws1dSub = var1;
                var5();
                System.out.println("WS-1D-Table Entry: " WS-1D-A(WS-1D-SUB) D);
                ws1dSub = ws1dSub + var1; // ou ws1dSub.add(var1) para BigDecimal
                System.out.println(space);
                System.out.println("This is the Simple 1D Table:" D);
                System.out.println("Using subscript varying:" D);
                varying();
                System.out.println("WS-1D-Table Entry: " WS-1D-A(WS-1D-SUB) D END-PERFORM);
                System.out.println(space);
                // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: * Simple Table with Numbers
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                System.out.println("This is the Simple 1D Number Table:" D);
                System.out.println("Using numbers as subscripts:" D);
                System.out.println("WS-1DN-Table - 1: " WS-1DN-A(1));
                System.out.println("WS-1DN-Table - 2: " WS-1DN-A(2));
                System.out.println("WS-1DN-Table - 3: " WS-1DN-A(3));
                System.out.println("WS-1DN-Table - 4: " WS-1DN-A(4));
                System.out.println("WS-1DN-Table - 5: " WS-1DN-A(5));
                System.out.println(space);
                System.out.println("This is the Simple 1D Number Table:" D);
                System.out.println("Using subscript addition:" D);
                ws1dnSub = var1;
                var5();
                System.out.println("WS-1DN-Table Entry: " WS-1DN-A(WS-1DN-SUB) D);
                ws1dnSub = ws1dnSub + var1; // ou ws1dnSub.add(var1) para BigDecimal
                System.out.println(space);
                System.out.println("This is the Simple 1D Number Table:" D);
                System.out.println("Using subscript varying:" D);
                varying();
                System.out.println("WS-1DN-Table Entry: " WS-1DN-A(WS-1DN-SUB) D END-PERFORM);
                System.out.println(space);
                System.out.println("This is the 2D Table:" D);
                System.out.println("Using numbers as subscripts:" D);
                System.out.println("WS-2D-Table 1-Level 1: " D WS-2D-A(1) "-" WS-2D-L2(1, 1));
                System.out.println("WS-2D-Table 1-Level 2: " D WS-2D-A(1) "-" WS-2D-L2(1, 2));
                System.out.println("WS-2D-Table 1-Level 3: " D WS-2D-A(1) "-" WS-2D-L2(1, 3));
                System.out.println("WS-2D-Table 1-Level 4: " D WS-2D-A(1) "-" WS-2D-L2(1, 4));
                System.out.println("WS-2D-Table 1-Level 5: " D WS-2D-A(1) "-" WS-2D-L2(1, 5));
                System.out.println(space);
                System.out.println("WS-2D-Table 2-Level 1: " D WS-2D-A(2) "-" WS-2D-L2(2, 1));
                System.out.println("WS-2D-Table 2-Level 2: " D WS-2D-A(2) "-" WS-2D-L2(2, 2));
                System.out.println("WS-2D-Table 2-Level 3: " D WS-2D-A(2) "-" WS-2D-L2(2, 3));
                System.out.println("WS-2D-Table 2-Level 4: " D WS-2D-A(2) "-" WS-2D-L2(2, 4));
                System.out.println("WS-2D-Table 2-Level 5: " D WS-2D-A(2) "-" WS-2D-L2(2, 5));
                System.out.println(space);
                System.out.println("WS-2D-Table 3-Level 1: " D WS-2D-A(3) "-" WS-2D-L2(3, 1));
                System.out.println("WS-2D-Table 3-Level 2: " D WS-2D-A(3) "-" WS-2D-L2(3, 2));
                System.out.println("WS-2D-Table 3-Level 3: " D WS-2D-A(3) "-" WS-2D-L2(3, 3));
                System.out.println("WS-2D-Table 3-Level 4: " D WS-2D-A(3) "-" WS-2D-L2(3, 4));
                System.out.println("WS-2D-Table 3-Level 5: " D WS-2D-A(3) "-" WS-2D-L2(3, 5));
                System.out.println(space);
                System.out.println("WS-2D-Table 4-Level 1: " D WS-2D-A(4) "-" WS-2D-L2(4, 1));
                System.out.println("WS-2D-Table 4-Level 2: " D WS-2D-A(4) "-" WS-2D-L2(4, 2));
                System.out.println("WS-2D-Table 4-Level 3: " D WS-2D-A(4) "-" WS-2D-L2(4, 3));
                System.out.println("WS-2D-Table 4-Level 4: " D WS-2D-A(4) "-" WS-2D-L2(4, 4));
                System.out.println("WS-2D-Table 4-Level 5: " D WS-2D-A(4) "-" WS-2D-L2(4, 5));
                System.out.println(space);
                System.out.println("WS-2D-Table 5-Level 1: " D WS-2D-A(5) "-" WS-2D-L2(5, 1));
                System.out.println("WS-2D-Table 5-Level 2: " D WS-2D-A(5) "-" WS-2D-L2(5, 2));
                System.out.println("WS-2D-Table 5-Level 3: " D WS-2D-A(5) "-" WS-2D-L2(5, 3));
                System.out.println("WS-2D-Table 5-Level 4: " D WS-2D-A(5) "-" WS-2D-L2(5, 4));
                System.out.println("WS-2D-Table 5-Level 5: " D WS-2D-A(5) "-" WS-2D-L2(5, 5));
                System.out.println(space);
                System.out.println("This is the Two Dim Table:" D);
                System.out.println("Using subscript addition:" D);
                ws2dSub1 = var1;
                var5();
                System.out.println("WS-2D-Table Entry: " D WS-2D-A(WS-2D-SUB1) D);
                ws2dSub2 = var1;
        d = var1;
                var5();
                System.out.println(" WS-2D-SUB Entry: " D WS-2D-L2(WS-2D-SUB1, WS-2D-SUB2) D);
                ws2dSub2 = ws2dSub2 + var1; // ou ws2dSub2.add(var1) para BigDecimal
                ws2dSub1 = ws2dSub1 + var1; // ou ws2dSub1.add(var1) para BigDecimal
                System.out.println(space);
                System.out.println("This is the Two Dim Table:" D);
                System.out.println("Using subscript varying:" D);
                varying();
                System.out.println("WS-2D-Table Entry: " D WS-2D-A(WS-2D-SUB1) D);
                varying();
                System.out.println(" WS-2D-SUB Entry: " D WS-2D-L2(WS-2D-SUB1, WS-2D-SUB2) D END-PERFORM D END-PERFORM);
                System.out.println(space);
                System.out.println("This is the 3DS Subscripted Table:" D);
                System.out.println("Using subscript varying:" D);
                varying();
                System.out.println("WS-3DS-Table Entry: " D WS-3DS-A(WS-3DS-SUB1) D);
                varying();
                System.out.println(" WS-3DS-SUB Entry: " D WS-3DS-L2-B(WS-3DS-SUB1, WS-3DS-SUB2) D);
                varying();
                System.out.println(" WS-3DS-SUB-SUB Entry: " D WS-3DS-L3-C(WS-3DS-SUB1, WS-3DS-SUB2, WS-3DS-SUB3) D END-PERFORM D END-PERFORM D END-PERFORM);
                System.out.println(space);
                System.out.println("This is the Indexed Table:" D);
                System.out.println("Using index varying:" D);
                varying();
                System.out.println("WS-3DI-Table Entry: " D WS-3DI-A(WS-3DI1-IDX) D);
                varying();
                System.out.println(" WS-3DI-SUB Entry: " D WS-3DI-L2-B(WS-3DI1-IDX, WS-3DI2-IDX) D);
                varying();
                System.out.println(" WS-3DI-SUB-SUB Entry: " D WS-3DI-L3-C(WS-3DI1-IDX, WS-3DI2-IDX, WS-3DI3-IDX) D END-PERFORM D END-PERFORM D END-PERFORM);
                System.out.println(space);
                System.out.println("This is the State 1D Table:" D);
                System.out.println("Using index varying:" D);
                varying();
                System.out.println("State: " D WS-State-Abbrev(WS-State-IDX) " " D WS-State-Abbrev-Name(WS-State-IDX) " " D WS-State-Full-Name(WS-State-IDX) D END-PERFORM);
                System.out.println(space);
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
        new Tablena().goback();
    }

    // ========== Getters e Setters ==========

    public Object getWs1dHold() {
        return this.ws1dHold;
    }
    
    public void setWs1dHold(Object ws1dHold) {
        this.ws1dHold = ws1dHold;
    }

    public String getFiller238() {
        return this.filler238;
    }
    
    public void setFiller238(String filler238) {
        this.filler238 = filler238;
    }

    public Object getWs1dnHold() {
        return this.ws1dnHold;
    }
    
    public void setWs1dnHold(Object ws1dnHold) {
        this.ws1dnHold = ws1dnHold;
    }

    public int getFiller239() {
        return this.filler239;
    }
    
    public void setFiller239(int filler239) {
        this.filler239 = filler239;
    }

    public int getFiller240() {
        return this.filler240;
    }
    
    public void setFiller240(int filler240) {
        this.filler240 = filler240;
    }

    public int getFiller241() {
        return this.filler241;
    }
    
    public void setFiller241(int filler241) {
        this.filler241 = filler241;
    }

    public int getFiller242() {
        return this.filler242;
    }
    
    public void setFiller242(int filler242) {
        this.filler242 = filler242;
    }

    public int getFiller243() {
        return this.filler243;
    }
    
    public void setFiller243(int filler243) {
        this.filler243 = filler243;
    }

    public Object getWs1dTableStorage() {
        return this.ws1dTableStorage;
    }
    
    public void setWs1dTableStorage(Object ws1dTableStorage) {
        this.ws1dTableStorage = ws1dTableStorage;
    }

    public int getWs1dElementCnt() {
        return this.ws1dElementCnt;
    }
    
    public void setWs1dElementCnt(int ws1dElementCnt) {
        this.ws1dElementCnt = ws1dElementCnt;
    }

    public int getWs1dSub() {
        return this.ws1dSub;
    }
    
    public void setWs1dSub(int ws1dSub) {
        this.ws1dSub = ws1dSub;
    }

    public Object getWs1dTableSetup() {
        return this.ws1dTableSetup;
    }
    
    public void setWs1dTableSetup(Object ws1dTableSetup) {
        this.ws1dTableSetup = ws1dTableSetup;
    }

    public Object[] getWs1dTable() {
        return this.ws1dTable;
    }
    
    public void setWs1dTable(Object[] ws1dTable) {
        this.ws1dTable = ws1dTable;
    }

    public String getWs1dA() {
        return this.ws1dA;
    }
    
    public void setWs1dA(String ws1dA) {
        this.ws1dA = ws1dA;
    }

    public Object getWs1dnTableStorage() {
        return this.ws1dnTableStorage;
    }
    
    public void setWs1dnTableStorage(Object ws1dnTableStorage) {
        this.ws1dnTableStorage = ws1dnTableStorage;
    }

    public int getWs1dnElementCnt() {
        return this.ws1dnElementCnt;
    }
    
    public void setWs1dnElementCnt(int ws1dnElementCnt) {
        this.ws1dnElementCnt = ws1dnElementCnt;
    }

    public int getWs1dnSub() {
        return this.ws1dnSub;
    }
    
    public void setWs1dnSub(int ws1dnSub) {
        this.ws1dnSub = ws1dnSub;
    }

    public Object getWs1dnTableSetup() {
        return this.ws1dnTableSetup;
    }
    
    public void setWs1dnTableSetup(Object ws1dnTableSetup) {
        this.ws1dnTableSetup = ws1dnTableSetup;
    }

    public Object[] getWs1dnTable() {
        return this.ws1dnTable;
    }
    
    public void setWs1dnTable(Object[] ws1dnTable) {
        this.ws1dnTable = ws1dnTable;
    }

    public int getWs1dnA() {
        return this.ws1dnA;
    }
    
    public void setWs1dnA(int ws1dnA) {
        this.ws1dnA = ws1dnA;
    }

    public Object getWsStCrsHold() {
        return this.wsStCrsHold;
    }
    
    public void setWsStCrsHold(Object wsStCrsHold) {
        this.wsStCrsHold = wsStCrsHold;
    }

    public String getFiller244() {
        return this.filler244;
    }
    
    public void setFiller244(String filler244) {
        this.filler244 = filler244;
    }

    public String getFiller245() {
        return this.filler245;
    }
    
    public void setFiller245(String filler245) {
        this.filler245 = filler245;
    }

    public String getFiller246() {
        return this.filler246;
    }
    
    public void setFiller246(String filler246) {
        this.filler246 = filler246;
    }

    public String getFiller247() {
        return this.filler247;
    }
    
    public void setFiller247(String filler247) {
        this.filler247 = filler247;
    }

    public String getFiller248() {
        return this.filler248;
    }
    
    public void setFiller248(String filler248) {
        this.filler248 = filler248;
    }

    public String getFiller249() {
        return this.filler249;
    }
    
    public void setFiller249(String filler249) {
        this.filler249 = filler249;
    }

    public String getFiller250() {
        return this.filler250;
    }
    
    public void setFiller250(String filler250) {
        this.filler250 = filler250;
    }

    public String getFiller251() {
        return this.filler251;
    }
    
    public void setFiller251(String filler251) {
        this.filler251 = filler251;
    }

    public String getFiller252() {
        return this.filler252;
    }
    
    public void setFiller252(String filler252) {
        this.filler252 = filler252;
    }

    public String getFiller253() {
        return this.filler253;
    }
    
    public void setFiller253(String filler253) {
        this.filler253 = filler253;
    }

    public Object getWs2dHold() {
        return this.ws2dHold;
    }
    
    public void setWs2dHold(Object ws2dHold) {
        this.ws2dHold = ws2dHold;
    }

    public String getFiller254() {
        return this.filler254;
    }
    
    public void setFiller254(String filler254) {
        this.filler254 = filler254;
    }

    public String getFiller255() {
        return this.filler255;
    }
    
    public void setFiller255(String filler255) {
        this.filler255 = filler255;
    }

    public String getFiller256() {
        return this.filler256;
    }
    
    public void setFiller256(String filler256) {
        this.filler256 = filler256;
    }

    public String getFiller257() {
        return this.filler257;
    }
    
    public void setFiller257(String filler257) {
        this.filler257 = filler257;
    }

    public String getFiller258() {
        return this.filler258;
    }
    
    public void setFiller258(String filler258) {
        this.filler258 = filler258;
    }

    public Object getWs2dnHold() {
        return this.ws2dnHold;
    }
    
    public void setWs2dnHold(Object ws2dnHold) {
        this.ws2dnHold = ws2dnHold;
    }

    public String getFiller259() {
        return this.filler259;
    }
    
    public void setFiller259(String filler259) {
        this.filler259 = filler259;
    }

    public String getFiller260() {
        return this.filler260;
    }
    
    public void setFiller260(String filler260) {
        this.filler260 = filler260;
    }

    public String getFiller261() {
        return this.filler261;
    }
    
    public void setFiller261(String filler261) {
        this.filler261 = filler261;
    }

    public String getFiller262() {
        return this.filler262;
    }
    
    public void setFiller262(String filler262) {
        this.filler262 = filler262;
    }

    public String getFiller263() {
        return this.filler263;
    }
    
    public void setFiller263(String filler263) {
        this.filler263 = filler263;
    }

    public Object getWs2dTableStorage() {
        return this.ws2dTableStorage;
    }
    
    public void setWs2dTableStorage(Object ws2dTableStorage) {
        this.ws2dTableStorage = ws2dTableStorage;
    }

    public int getWs2dElement1Cnt() {
        return this.ws2dElement1Cnt;
    }
    
    public void setWs2dElement1Cnt(int ws2dElement1Cnt) {
        this.ws2dElement1Cnt = ws2dElement1Cnt;
    }

    public int getWs2dElement2Cnt() {
        return this.ws2dElement2Cnt;
    }
    
    public void setWs2dElement2Cnt(int ws2dElement2Cnt) {
        this.ws2dElement2Cnt = ws2dElement2Cnt;
    }

    public int getWs2dSub1() {
        return this.ws2dSub1;
    }
    
    public void setWs2dSub1(int ws2dSub1) {
        this.ws2dSub1 = ws2dSub1;
    }

    public int getWs2dSub2() {
        return this.ws2dSub2;
    }
    
    public void setWs2dSub2(int ws2dSub2) {
        this.ws2dSub2 = ws2dSub2;
    }

    public Object getWs2dTableSetup() {
        return this.ws2dTableSetup;
    }
    
    public void setWs2dTableSetup(Object ws2dTableSetup) {
        this.ws2dTableSetup = ws2dTableSetup;
    }

    public Object[] getWs2dTable() {
        return this.ws2dTable;
    }
    
    public void setWs2dTable(Object[] ws2dTable) {
        this.ws2dTable = ws2dTable;
    }

    public String getWs2dA() {
        return this.ws2dA;
    }
    
    public void setWs2dA(String ws2dA) {
        this.ws2dA = ws2dA;
    }

    public Object[] getWs2dL2() {
        return this.ws2dL2;
    }
    
    public void setWs2dL2(Object[] ws2dL2) {
        this.ws2dL2 = ws2dL2;
    }

    public String getWs2dL2B() {
        return this.ws2dL2B;
    }
    
    public void setWs2dL2B(String ws2dL2B) {
        this.ws2dL2B = ws2dL2B;
    }

    public Object getWs2dnTableStorage() {
        return this.ws2dnTableStorage;
    }
    
    public void setWs2dnTableStorage(Object ws2dnTableStorage) {
        this.ws2dnTableStorage = ws2dnTableStorage;
    }

    public int getWs2dnElement1Cnt() {
        return this.ws2dnElement1Cnt;
    }
    
    public void setWs2dnElement1Cnt(int ws2dnElement1Cnt) {
        this.ws2dnElement1Cnt = ws2dnElement1Cnt;
    }

    public int getWs2dnElement2Cnt() {
        return this.ws2dnElement2Cnt;
    }
    
    public void setWs2dnElement2Cnt(int ws2dnElement2Cnt) {
        this.ws2dnElement2Cnt = ws2dnElement2Cnt;
    }

    public int getWs2dnSub1() {
        return this.ws2dnSub1;
    }
    
    public void setWs2dnSub1(int ws2dnSub1) {
        this.ws2dnSub1 = ws2dnSub1;
    }

    public int getWs2dnSub2() {
        return this.ws2dnSub2;
    }
    
    public void setWs2dnSub2(int ws2dnSub2) {
        this.ws2dnSub2 = ws2dnSub2;
    }

    public Object getWs2dnTableSetup() {
        return this.ws2dnTableSetup;
    }
    
    public void setWs2dnTableSetup(Object ws2dnTableSetup) {
        this.ws2dnTableSetup = ws2dnTableSetup;
    }

    public Object[] getWs2dnTable() {
        return this.ws2dnTable;
    }
    
    public void setWs2dnTable(Object[] ws2dnTable) {
        this.ws2dnTable = ws2dnTable;
    }

    public String getWs2dnA() {
        return this.ws2dnA;
    }
    
    public void setWs2dnA(String ws2dnA) {
        this.ws2dnA = ws2dnA;
    }

    public Object[] getWs2dnL2() {
        return this.ws2dnL2;
    }
    
    public void setWs2dnL2(Object[] ws2dnL2) {
        this.ws2dnL2 = ws2dnL2;
    }

    public BigDecimal getWs2dnL2B() {
        return this.ws2dnL2B;
    }
    
    public void setWs2dnL2B(BigDecimal ws2dnL2B) {
        this.ws2dnL2B = ws2dnL2B;
    }

    public Object getWsStdCrsTableStorage() {
        return this.wsStdCrsTableStorage;
    }
    
    public void setWsStdCrsTableStorage(Object wsStdCrsTableStorage) {
        this.wsStdCrsTableStorage = wsStdCrsTableStorage;
    }

    public int getWsScElement1Cnt() {
        return this.wsScElement1Cnt;
    }
    
    public void setWsScElement1Cnt(int wsScElement1Cnt) {
        this.wsScElement1Cnt = wsScElement1Cnt;
    }

    public int getWsScElement2Cnt() {
        return this.wsScElement2Cnt;
    }
    
    public void setWsScElement2Cnt(int wsScElement2Cnt) {
        this.wsScElement2Cnt = wsScElement2Cnt;
    }

    public Object getWsScTableSetup() {
        return this.wsScTableSetup;
    }
    
    public void setWsScTableSetup(Object wsScTableSetup) {
        this.wsScTableSetup = wsScTableSetup;
    }

    public Object getWsScStudentTable() {
        return this.wsScStudentTable;
    }
    
    public void setWsScStudentTable(Object wsScStudentTable) {
        this.wsScStudentTable = wsScStudentTable;
    }

    public String getWsScStudentName() {
        return this.wsScStudentName;
    }
    
    public void setWsScStudentName(String wsScStudentName) {
        this.wsScStudentName = wsScStudentName;
    }

    public Object getWsScCourseTable() {
        return this.wsScCourseTable;
    }
    
    public void setWsScCourseTable(Object wsScCourseTable) {
        this.wsScCourseTable = wsScCourseTable;
    }

    public String getWsScCourseName() {
        return this.wsScCourseName;
    }
    
    public void setWsScCourseName(String wsScCourseName) {
        this.wsScCourseName = wsScCourseName;
    }

    public String getWsScCourseGrade() {
        return this.wsScCourseGrade;
    }
    
    public void setWsScCourseGrade(String wsScCourseGrade) {
        this.wsScCourseGrade = wsScCourseGrade;
    }

    public Object getWsScValidGrade() {
        return this.wsScValidGrade;
    }
    
    public void setWsScValidGrade(Object wsScValidGrade) {
        this.wsScValidGrade = wsScValidGrade;
    }

    public Object getWs3dsHold() {
        return this.ws3dsHold;
    }
    
    public void setWs3dsHold(Object ws3dsHold) {
        this.ws3dsHold = ws3dsHold;
    }

    public Object getWsHold3ds1() {
        return this.wsHold3ds1;
    }
    
    public void setWsHold3ds1(Object wsHold3ds1) {
        this.wsHold3ds1 = wsHold3ds1;
    }

    public String getFiller264() {
        return this.filler264;
    }
    
    public void setFiller264(String filler264) {
        this.filler264 = filler264;
    }

    public String getFiller265() {
        return this.filler265;
    }
    
    public void setFiller265(String filler265) {
        this.filler265 = filler265;
    }

    public String getFiller266() {
        return this.filler266;
    }
    
    public void setFiller266(String filler266) {
        this.filler266 = filler266;
    }

    public String getFiller267() {
        return this.filler267;
    }
    
    public void setFiller267(String filler267) {
        this.filler267 = filler267;
    }

    public String getFiller268() {
        return this.filler268;
    }
    
    public void setFiller268(String filler268) {
        this.filler268 = filler268;
    }

    public String getFiller269() {
        return this.filler269;
    }
    
    public void setFiller269(String filler269) {
        this.filler269 = filler269;
    }

    public Object getWsHold3ds2() {
        return this.wsHold3ds2;
    }
    
    public void setWsHold3ds2(Object wsHold3ds2) {
        this.wsHold3ds2 = wsHold3ds2;
    }

    public String getFiller270() {
        return this.filler270;
    }
    
    public void setFiller270(String filler270) {
        this.filler270 = filler270;
    }

    public String getFiller271() {
        return this.filler271;
    }
    
    public void setFiller271(String filler271) {
        this.filler271 = filler271;
    }

    public String getFiller272() {
        return this.filler272;
    }
    
    public void setFiller272(String filler272) {
        this.filler272 = filler272;
    }

    public String getFiller273() {
        return this.filler273;
    }
    
    public void setFiller273(String filler273) {
        this.filler273 = filler273;
    }

    public String getFiller274() {
        return this.filler274;
    }
    
    public void setFiller274(String filler274) {
        this.filler274 = filler274;
    }

    public String getFiller275() {
        return this.filler275;
    }
    
    public void setFiller275(String filler275) {
        this.filler275 = filler275;
    }

    public Object getWsHold3ds3() {
        return this.wsHold3ds3;
    }
    
    public void setWsHold3ds3(Object wsHold3ds3) {
        this.wsHold3ds3 = wsHold3ds3;
    }

    public String getFiller276() {
        return this.filler276;
    }
    
    public void setFiller276(String filler276) {
        this.filler276 = filler276;
    }

    public String getFiller277() {
        return this.filler277;
    }
    
    public void setFiller277(String filler277) {
        this.filler277 = filler277;
    }

    public String getFiller278() {
        return this.filler278;
    }
    
    public void setFiller278(String filler278) {
        this.filler278 = filler278;
    }

    public String getFiller279() {
        return this.filler279;
    }
    
    public void setFiller279(String filler279) {
        this.filler279 = filler279;
    }

    public String getFiller280() {
        return this.filler280;
    }
    
    public void setFiller280(String filler280) {
        this.filler280 = filler280;
    }

    public String getFiller281() {
        return this.filler281;
    }
    
    public void setFiller281(String filler281) {
        this.filler281 = filler281;
    }

    public Object getWsHold3ds4() {
        return this.wsHold3ds4;
    }
    
    public void setWsHold3ds4(Object wsHold3ds4) {
        this.wsHold3ds4 = wsHold3ds4;
    }

    public String getFiller282() {
        return this.filler282;
    }
    
    public void setFiller282(String filler282) {
        this.filler282 = filler282;
    }

    public String getFiller283() {
        return this.filler283;
    }
    
    public void setFiller283(String filler283) {
        this.filler283 = filler283;
    }

    public String getFiller284() {
        return this.filler284;
    }
    
    public void setFiller284(String filler284) {
        this.filler284 = filler284;
    }

    public String getFiller285() {
        return this.filler285;
    }
    
    public void setFiller285(String filler285) {
        this.filler285 = filler285;
    }

    public String getFiller286() {
        return this.filler286;
    }
    
    public void setFiller286(String filler286) {
        this.filler286 = filler286;
    }

    public String getFiller287() {
        return this.filler287;
    }
    
    public void setFiller287(String filler287) {
        this.filler287 = filler287;
    }

    public Object getWsHold3ds5() {
        return this.wsHold3ds5;
    }
    
    public void setWsHold3ds5(Object wsHold3ds5) {
        this.wsHold3ds5 = wsHold3ds5;
    }

    public String getFiller288() {
        return this.filler288;
    }
    
    public void setFiller288(String filler288) {
        this.filler288 = filler288;
    }

    public String getFiller289() {
        return this.filler289;
    }
    
    public void setFiller289(String filler289) {
        this.filler289 = filler289;
    }

    public String getFiller290() {
        return this.filler290;
    }
    
    public void setFiller290(String filler290) {
        this.filler290 = filler290;
    }

    public String getFiller291() {
        return this.filler291;
    }
    
    public void setFiller291(String filler291) {
        this.filler291 = filler291;
    }

    public String getFiller292() {
        return this.filler292;
    }
    
    public void setFiller292(String filler292) {
        this.filler292 = filler292;
    }

    public String getFiller293() {
        return this.filler293;
    }
    
    public void setFiller293(String filler293) {
        this.filler293 = filler293;
    }

    public Object getWs3diHold() {
        return this.ws3diHold;
    }
    
    public void setWs3diHold(Object ws3diHold) {
        this.ws3diHold = ws3diHold;
    }

    public Object getWsHold3di1() {
        return this.wsHold3di1;
    }
    
    public void setWsHold3di1(Object wsHold3di1) {
        this.wsHold3di1 = wsHold3di1;
    }

    public String getFiller294() {
        return this.filler294;
    }
    
    public void setFiller294(String filler294) {
        this.filler294 = filler294;
    }

    public String getFiller295() {
        return this.filler295;
    }
    
    public void setFiller295(String filler295) {
        this.filler295 = filler295;
    }

    public String getFiller296() {
        return this.filler296;
    }
    
    public void setFiller296(String filler296) {
        this.filler296 = filler296;
    }

    public String getFiller297() {
        return this.filler297;
    }
    
    public void setFiller297(String filler297) {
        this.filler297 = filler297;
    }

    public String getFiller298() {
        return this.filler298;
    }
    
    public void setFiller298(String filler298) {
        this.filler298 = filler298;
    }

    public String getFiller299() {
        return this.filler299;
    }
    
    public void setFiller299(String filler299) {
        this.filler299 = filler299;
    }

    public String getFiller300() {
        return this.filler300;
    }
    
    public void setFiller300(String filler300) {
        this.filler300 = filler300;
    }

    public String getFiller301() {
        return this.filler301;
    }
    
    public void setFiller301(String filler301) {
        this.filler301 = filler301;
    }

    public String getFiller302() {
        return this.filler302;
    }
    
    public void setFiller302(String filler302) {
        this.filler302 = filler302;
    }

    public String getFiller303() {
        return this.filler303;
    }
    
    public void setFiller303(String filler303) {
        this.filler303 = filler303;
    }

    public String getFiller304() {
        return this.filler304;
    }
    
    public void setFiller304(String filler304) {
        this.filler304 = filler304;
    }

    public Object getWsHold3di2() {
        return this.wsHold3di2;
    }
    
    public void setWsHold3di2(Object wsHold3di2) {
        this.wsHold3di2 = wsHold3di2;
    }

    public String getFiller305() {
        return this.filler305;
    }
    
    public void setFiller305(String filler305) {
        this.filler305 = filler305;
    }

    public String getFiller306() {
        return this.filler306;
    }
    
    public void setFiller306(String filler306) {
        this.filler306 = filler306;
    }

    public String getFiller307() {
        return this.filler307;
    }
    
    public void setFiller307(String filler307) {
        this.filler307 = filler307;
    }

    public String getFiller308() {
        return this.filler308;
    }
    
    public void setFiller308(String filler308) {
        this.filler308 = filler308;
    }

    public String getFiller309() {
        return this.filler309;
    }
    
    public void setFiller309(String filler309) {
        this.filler309 = filler309;
    }

    public String getFiller310() {
        return this.filler310;
    }
    
    public void setFiller310(String filler310) {
        this.filler310 = filler310;
    }

    public String getFiller311() {
        return this.filler311;
    }
    
    public void setFiller311(String filler311) {
        this.filler311 = filler311;
    }

    public String getFiller312() {
        return this.filler312;
    }
    
    public void setFiller312(String filler312) {
        this.filler312 = filler312;
    }

    public String getFiller313() {
        return this.filler313;
    }
    
    public void setFiller313(String filler313) {
        this.filler313 = filler313;
    }

    public String getFiller314() {
        return this.filler314;
    }
    
    public void setFiller314(String filler314) {
        this.filler314 = filler314;
    }

    public String getFiller315() {
        return this.filler315;
    }
    
    public void setFiller315(String filler315) {
        this.filler315 = filler315;
    }

    public Object getWsHold3di3() {
        return this.wsHold3di3;
    }
    
    public void setWsHold3di3(Object wsHold3di3) {
        this.wsHold3di3 = wsHold3di3;
    }

    public String getFiller316() {
        return this.filler316;
    }
    
    public void setFiller316(String filler316) {
        this.filler316 = filler316;
    }

    public String getFiller317() {
        return this.filler317;
    }
    
    public void setFiller317(String filler317) {
        this.filler317 = filler317;
    }

    public String getFiller318() {
        return this.filler318;
    }
    
    public void setFiller318(String filler318) {
        this.filler318 = filler318;
    }

    public String getFiller319() {
        return this.filler319;
    }
    
    public void setFiller319(String filler319) {
        this.filler319 = filler319;
    }

    public String getFiller320() {
        return this.filler320;
    }
    
    public void setFiller320(String filler320) {
        this.filler320 = filler320;
    }

    public String getFiller321() {
        return this.filler321;
    }
    
    public void setFiller321(String filler321) {
        this.filler321 = filler321;
    }

    public String getFiller322() {
        return this.filler322;
    }
    
    public void setFiller322(String filler322) {
        this.filler322 = filler322;
    }

    public String getFiller323() {
        return this.filler323;
    }
    
    public void setFiller323(String filler323) {
        this.filler323 = filler323;
    }

    public String getFiller324() {
        return this.filler324;
    }
    
    public void setFiller324(String filler324) {
        this.filler324 = filler324;
    }

    public String getFiller325() {
        return this.filler325;
    }
    
    public void setFiller325(String filler325) {
        this.filler325 = filler325;
    }

    public String getFiller326() {
        return this.filler326;
    }
    
    public void setFiller326(String filler326) {
        this.filler326 = filler326;
    }

    public Object getWsHold3di4() {
        return this.wsHold3di4;
    }
    
    public void setWsHold3di4(Object wsHold3di4) {
        this.wsHold3di4 = wsHold3di4;
    }

    public String getFiller327() {
        return this.filler327;
    }
    
    public void setFiller327(String filler327) {
        this.filler327 = filler327;
    }

    public String getFiller328() {
        return this.filler328;
    }
    
    public void setFiller328(String filler328) {
        this.filler328 = filler328;
    }

    public String getFiller329() {
        return this.filler329;
    }
    
    public void setFiller329(String filler329) {
        this.filler329 = filler329;
    }

    public String getFiller330() {
        return this.filler330;
    }
    
    public void setFiller330(String filler330) {
        this.filler330 = filler330;
    }

    public String getFiller331() {
        return this.filler331;
    }
    
    public void setFiller331(String filler331) {
        this.filler331 = filler331;
    }

    public String getFiller332() {
        return this.filler332;
    }
    
    public void setFiller332(String filler332) {
        this.filler332 = filler332;
    }

    public String getFiller333() {
        return this.filler333;
    }
    
    public void setFiller333(String filler333) {
        this.filler333 = filler333;
    }

    public String getFiller334() {
        return this.filler334;
    }
    
    public void setFiller334(String filler334) {
        this.filler334 = filler334;
    }

    public String getFiller335() {
        return this.filler335;
    }
    
    public void setFiller335(String filler335) {
        this.filler335 = filler335;
    }

    public String getFiller336() {
        return this.filler336;
    }
    
    public void setFiller336(String filler336) {
        this.filler336 = filler336;
    }

    public String getFiller337() {
        return this.filler337;
    }
    
    public void setFiller337(String filler337) {
        this.filler337 = filler337;
    }

    public Object getWsHold3di5() {
        return this.wsHold3di5;
    }
    
    public void setWsHold3di5(Object wsHold3di5) {
        this.wsHold3di5 = wsHold3di5;
    }

    public String getFiller338() {
        return this.filler338;
    }
    
    public void setFiller338(String filler338) {
        this.filler338 = filler338;
    }

    public String getFiller339() {
        return this.filler339;
    }
    
    public void setFiller339(String filler339) {
        this.filler339 = filler339;
    }

    public String getFiller340() {
        return this.filler340;
    }
    
    public void setFiller340(String filler340) {
        this.filler340 = filler340;
    }

    public String getFiller341() {
        return this.filler341;
    }
    
    public void setFiller341(String filler341) {
        this.filler341 = filler341;
    }

    public String getFiller342() {
        return this.filler342;
    }
    
    public void setFiller342(String filler342) {
        this.filler342 = filler342;
    }

    public String getFiller343() {
        return this.filler343;
    }
    
    public void setFiller343(String filler343) {
        this.filler343 = filler343;
    }

    public String getFiller344() {
        return this.filler344;
    }
    
    public void setFiller344(String filler344) {
        this.filler344 = filler344;
    }

    public String getFiller345() {
        return this.filler345;
    }
    
    public void setFiller345(String filler345) {
        this.filler345 = filler345;
    }

    public String getFiller346() {
        return this.filler346;
    }
    
    public void setFiller346(String filler346) {
        this.filler346 = filler346;
    }

    public String getFiller347() {
        return this.filler347;
    }
    
    public void setFiller347(String filler347) {
        this.filler347 = filler347;
    }

    public String getFiller348() {
        return this.filler348;
    }
    
    public void setFiller348(String filler348) {
        this.filler348 = filler348;
    }

    public Object getWs3dsTableStorage() {
        return this.ws3dsTableStorage;
    }
    
    public void setWs3dsTableStorage(Object ws3dsTableStorage) {
        this.ws3dsTableStorage = ws3dsTableStorage;
    }

    public int getWs3dsElement1Cnt() {
        return this.ws3dsElement1Cnt;
    }
    
    public void setWs3dsElement1Cnt(int ws3dsElement1Cnt) {
        this.ws3dsElement1Cnt = ws3dsElement1Cnt;
    }

    public int getWs3dsElement2Cnt() {
        return this.ws3dsElement2Cnt;
    }
    
    public void setWs3dsElement2Cnt(int ws3dsElement2Cnt) {
        this.ws3dsElement2Cnt = ws3dsElement2Cnt;
    }

    public int getWs3dsElement3Cnt() {
        return this.ws3dsElement3Cnt;
    }
    
    public void setWs3dsElement3Cnt(int ws3dsElement3Cnt) {
        this.ws3dsElement3Cnt = ws3dsElement3Cnt;
    }

    public int getWs3dsSub1() {
        return this.ws3dsSub1;
    }
    
    public void setWs3dsSub1(int ws3dsSub1) {
        this.ws3dsSub1 = ws3dsSub1;
    }

    public int getWs3dsSub2() {
        return this.ws3dsSub2;
    }
    
    public void setWs3dsSub2(int ws3dsSub2) {
        this.ws3dsSub2 = ws3dsSub2;
    }

    public int getWs3dsSub3() {
        return this.ws3dsSub3;
    }
    
    public void setWs3dsSub3(int ws3dsSub3) {
        this.ws3dsSub3 = ws3dsSub3;
    }

    public Object getWs3dsTableSetup() {
        return this.ws3dsTableSetup;
    }
    
    public void setWs3dsTableSetup(Object ws3dsTableSetup) {
        this.ws3dsTableSetup = ws3dsTableSetup;
    }

    public Object[] getWs3dsTable() {
        return this.ws3dsTable;
    }
    
    public void setWs3dsTable(Object[] ws3dsTable) {
        this.ws3dsTable = ws3dsTable;
    }

    public String getWs3dsA() {
        return this.ws3dsA;
    }
    
    public void setWs3dsA(String ws3dsA) {
        this.ws3dsA = ws3dsA;
    }

    public Object[] getWs3dsL2() {
        return this.ws3dsL2;
    }
    
    public void setWs3dsL2(Object[] ws3dsL2) {
        this.ws3dsL2 = ws3dsL2;
    }

    public String getWs3dsL2B() {
        return this.ws3dsL2B;
    }
    
    public void setWs3dsL2B(String ws3dsL2B) {
        this.ws3dsL2B = ws3dsL2B;
    }

    public Object[] getWs3dsL3() {
        return this.ws3dsL3;
    }
    
    public void setWs3dsL3(Object[] ws3dsL3) {
        this.ws3dsL3 = ws3dsL3;
    }

    public String getWs3dsL3C() {
        return this.ws3dsL3C;
    }
    
    public void setWs3dsL3C(String ws3dsL3C) {
        this.ws3dsL3C = ws3dsL3C;
    }

    public Object getWs3diTableStorage() {
        return this.ws3diTableStorage;
    }
    
    public void setWs3diTableStorage(Object ws3diTableStorage) {
        this.ws3diTableStorage = ws3diTableStorage;
    }

    public int getWs3diElement1Cnt() {
        return this.ws3diElement1Cnt;
    }
    
    public void setWs3diElement1Cnt(int ws3diElement1Cnt) {
        this.ws3diElement1Cnt = ws3diElement1Cnt;
    }

    public int getWs3diElement2Cnt() {
        return this.ws3diElement2Cnt;
    }
    
    public void setWs3diElement2Cnt(int ws3diElement2Cnt) {
        this.ws3diElement2Cnt = ws3diElement2Cnt;
    }

    public int getWs3diElement3Cnt() {
        return this.ws3diElement3Cnt;
    }
    
    public void setWs3diElement3Cnt(int ws3diElement3Cnt) {
        this.ws3diElement3Cnt = ws3diElement3Cnt;
    }

    public Object getWs3diTableSetup() {
        return this.ws3diTableSetup;
    }
    
    public void setWs3diTableSetup(Object ws3diTableSetup) {
        this.ws3diTableSetup = ws3diTableSetup;
    }

    public Object[] getWs3diTable() {
        return this.ws3diTable;
    }
    
    public void setWs3diTable(Object[] ws3diTable) {
        this.ws3diTable = ws3diTable;
    }

    public String getWs3diA() {
        return this.ws3diA;
    }
    
    public void setWs3diA(String ws3diA) {
        this.ws3diA = ws3diA;
    }

    public Object[] getWs3diL2() {
        return this.ws3diL2;
    }
    
    public void setWs3diL2(Object[] ws3diL2) {
        this.ws3diL2 = ws3diL2;
    }

    public String getWs3diL2B() {
        return this.ws3diL2B;
    }
    
    public void setWs3diL2B(String ws3diL2B) {
        this.ws3diL2B = ws3diL2B;
    }

    public Object[] getWs3diL3() {
        return this.ws3diL3;
    }
    
    public void setWs3diL3(Object[] ws3diL3) {
        this.ws3diL3 = ws3diL3;
    }

    public int getWs3diL3C() {
        return this.ws3diL3C;
    }
    
    public void setWs3diL3C(int ws3diL3C) {
        this.ws3diL3C = ws3diL3C;
    }

    public Object getWsStateHold() {
        return this.wsStateHold;
    }
    
    public void setWsStateHold(Object wsStateHold) {
        this.wsStateHold = wsStateHold;
    }

    public String getFiller349() {
        return this.filler349;
    }
    
    public void setFiller349(String filler349) {
        this.filler349 = filler349;
    }

    public String getFiller350() {
        return this.filler350;
    }
    
    public void setFiller350(String filler350) {
        this.filler350 = filler350;
    }

    public String getFiller351() {
        return this.filler351;
    }
    
    public void setFiller351(String filler351) {
        this.filler351 = filler351;
    }

    public String getFiller352() {
        return this.filler352;
    }
    
    public void setFiller352(String filler352) {
        this.filler352 = filler352;
    }

    public String getFiller353() {
        return this.filler353;
    }
    
    public void setFiller353(String filler353) {
        this.filler353 = filler353;
    }

    public String getFiller354() {
        return this.filler354;
    }
    
    public void setFiller354(String filler354) {
        this.filler354 = filler354;
    }

    public String getFiller355() {
        return this.filler355;
    }
    
    public void setFiller355(String filler355) {
        this.filler355 = filler355;
    }

    public String getFiller356() {
        return this.filler356;
    }
    
    public void setFiller356(String filler356) {
        this.filler356 = filler356;
    }

    public String getFiller357() {
        return this.filler357;
    }
    
    public void setFiller357(String filler357) {
        this.filler357 = filler357;
    }

    public String getFiller358() {
        return this.filler358;
    }
    
    public void setFiller358(String filler358) {
        this.filler358 = filler358;
    }

    public String getFiller359() {
        return this.filler359;
    }
    
    public void setFiller359(String filler359) {
        this.filler359 = filler359;
    }

    public String getFiller360() {
        return this.filler360;
    }
    
    public void setFiller360(String filler360) {
        this.filler360 = filler360;
    }

    public String getFiller361() {
        return this.filler361;
    }
    
    public void setFiller361(String filler361) {
        this.filler361 = filler361;
    }

    public String getFiller362() {
        return this.filler362;
    }
    
    public void setFiller362(String filler362) {
        this.filler362 = filler362;
    }

    public String getFiller363() {
        return this.filler363;
    }
    
    public void setFiller363(String filler363) {
        this.filler363 = filler363;
    }

    public String getFiller364() {
        return this.filler364;
    }
    
    public void setFiller364(String filler364) {
        this.filler364 = filler364;
    }

    public String getFiller365() {
        return this.filler365;
    }
    
    public void setFiller365(String filler365) {
        this.filler365 = filler365;
    }

    public String getFiller366() {
        return this.filler366;
    }
    
    public void setFiller366(String filler366) {
        this.filler366 = filler366;
    }

    public String getFiller367() {
        return this.filler367;
    }
    
    public void setFiller367(String filler367) {
        this.filler367 = filler367;
    }

    public String getFiller368() {
        return this.filler368;
    }
    
    public void setFiller368(String filler368) {
        this.filler368 = filler368;
    }

    public String getFiller369() {
        return this.filler369;
    }
    
    public void setFiller369(String filler369) {
        this.filler369 = filler369;
    }

    public String getFiller370() {
        return this.filler370;
    }
    
    public void setFiller370(String filler370) {
        this.filler370 = filler370;
    }

    public String getFiller371() {
        return this.filler371;
    }
    
    public void setFiller371(String filler371) {
        this.filler371 = filler371;
    }

    public String getFiller372() {
        return this.filler372;
    }
    
    public void setFiller372(String filler372) {
        this.filler372 = filler372;
    }

    public String getFiller373() {
        return this.filler373;
    }
    
    public void setFiller373(String filler373) {
        this.filler373 = filler373;
    }

    public String getFiller374() {
        return this.filler374;
    }
    
    public void setFiller374(String filler374) {
        this.filler374 = filler374;
    }

    public String getFiller375() {
        return this.filler375;
    }
    
    public void setFiller375(String filler375) {
        this.filler375 = filler375;
    }

    public String getFiller376() {
        return this.filler376;
    }
    
    public void setFiller376(String filler376) {
        this.filler376 = filler376;
    }

    public String getFiller377() {
        return this.filler377;
    }
    
    public void setFiller377(String filler377) {
        this.filler377 = filler377;
    }

    public String getFiller378() {
        return this.filler378;
    }
    
    public void setFiller378(String filler378) {
        this.filler378 = filler378;
    }

    public String getFiller379() {
        return this.filler379;
    }
    
    public void setFiller379(String filler379) {
        this.filler379 = filler379;
    }

    public String getFiller380() {
        return this.filler380;
    }
    
    public void setFiller380(String filler380) {
        this.filler380 = filler380;
    }

    public String getFiller381() {
        return this.filler381;
    }
    
    public void setFiller381(String filler381) {
        this.filler381 = filler381;
    }

    public String getFiller382() {
        return this.filler382;
    }
    
    public void setFiller382(String filler382) {
        this.filler382 = filler382;
    }

    public String getFiller383() {
        return this.filler383;
    }
    
    public void setFiller383(String filler383) {
        this.filler383 = filler383;
    }

    public String getFiller384() {
        return this.filler384;
    }
    
    public void setFiller384(String filler384) {
        this.filler384 = filler384;
    }

    public String getFiller385() {
        return this.filler385;
    }
    
    public void setFiller385(String filler385) {
        this.filler385 = filler385;
    }

    public String getFiller386() {
        return this.filler386;
    }
    
    public void setFiller386(String filler386) {
        this.filler386 = filler386;
    }

    public String getFiller387() {
        return this.filler387;
    }
    
    public void setFiller387(String filler387) {
        this.filler387 = filler387;
    }

    public String getFiller388() {
        return this.filler388;
    }
    
    public void setFiller388(String filler388) {
        this.filler388 = filler388;
    }

    public String getFiller389() {
        return this.filler389;
    }
    
    public void setFiller389(String filler389) {
        this.filler389 = filler389;
    }

    public String getFiller390() {
        return this.filler390;
    }
    
    public void setFiller390(String filler390) {
        this.filler390 = filler390;
    }

    public String getFiller391() {
        return this.filler391;
    }
    
    public void setFiller391(String filler391) {
        this.filler391 = filler391;
    }

    public String getFiller392() {
        return this.filler392;
    }
    
    public void setFiller392(String filler392) {
        this.filler392 = filler392;
    }

    public String getFiller393() {
        return this.filler393;
    }
    
    public void setFiller393(String filler393) {
        this.filler393 = filler393;
    }

    public String getFiller394() {
        return this.filler394;
    }
    
    public void setFiller394(String filler394) {
        this.filler394 = filler394;
    }

    public String getFiller395() {
        return this.filler395;
    }
    
    public void setFiller395(String filler395) {
        this.filler395 = filler395;
    }

    public String getFiller396() {
        return this.filler396;
    }
    
    public void setFiller396(String filler396) {
        this.filler396 = filler396;
    }

    public String getFiller397() {
        return this.filler397;
    }
    
    public void setFiller397(String filler397) {
        this.filler397 = filler397;
    }

    public String getFiller398() {
        return this.filler398;
    }
    
    public void setFiller398(String filler398) {
        this.filler398 = filler398;
    }

    public String getFiller399() {
        return this.filler399;
    }
    
    public void setFiller399(String filler399) {
        this.filler399 = filler399;
    }

    public Object getWsStateTableStorage() {
        return this.wsStateTableStorage;
    }
    
    public void setWsStateTableStorage(Object wsStateTableStorage) {
        this.wsStateTableStorage = wsStateTableStorage;
    }

    public int getWsStateElementCnt() {
        return this.wsStateElementCnt;
    }
    
    public void setWsStateElementCnt(int wsStateElementCnt) {
        this.wsStateElementCnt = wsStateElementCnt;
    }

    public Object getWsStateTableSetup() {
        return this.wsStateTableSetup;
    }
    
    public void setWsStateTableSetup(Object wsStateTableSetup) {
        this.wsStateTableSetup = wsStateTableSetup;
    }

    public Object[] getWsStateTable() {
        return this.wsStateTable;
    }
    
    public void setWsStateTable(Object[] wsStateTable) {
        this.wsStateTable = wsStateTable;
    }

    public String getWsStateFullName() {
        return this.wsStateFullName;
    }
    
    public void setWsStateFullName(String wsStateFullName) {
        this.wsStateFullName = wsStateFullName;
    }

    public String getWsStateAbbrevName() {
        return this.wsStateAbbrevName;
    }
    
    public void setWsStateAbbrevName(String wsStateAbbrevName) {
        this.wsStateAbbrevName = wsStateAbbrevName;
    }

    public String getWsStateAbbrev() {
        return this.wsStateAbbrev;
    }
    
    public void setWsStateAbbrev(String wsStateAbbrev) {
        this.wsStateAbbrev = wsStateAbbrev;
    }

    public Object getWsStudentCourseStorage() {
        return this.wsStudentCourseStorage;
    }
    
    public void setWsStudentCourseStorage(Object wsStudentCourseStorage) {
        this.wsStudentCourseStorage = wsStudentCourseStorage;
    }

    public String getWsStudentFoundFlag() {
        return this.wsStudentFoundFlag;
    }
    
    public void setWsStudentFoundFlag(String wsStudentFoundFlag) {
        this.wsStudentFoundFlag = wsStudentFoundFlag;
    }

    public Object getWsStudentFound() {
        return this.wsStudentFound;
    }
    
    public void setWsStudentFound(Object wsStudentFound) {
        this.wsStudentFound = wsStudentFound;
    }

    public Object getWsStudentNotFound() {
        return this.wsStudentNotFound;
    }
    
    public void setWsStudentNotFound(Object wsStudentNotFound) {
        this.wsStudentNotFound = wsStudentNotFound;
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

    public int getWsRegionCounter() {
        return this.wsRegionCounter;
    }
    
    public void setWsRegionCounter(int wsRegionCounter) {
        this.wsRegionCounter = wsRegionCounter;
    }

    public int getWsDivisionCounter() {
        return this.wsDivisionCounter;
    }
    
    public void setWsDivisionCounter(int wsDivisionCounter) {
        this.wsDivisionCounter = wsDivisionCounter;
    }

    public int getWsCompanyCounter() {
        return this.wsCompanyCounter;
    }
    
    public void setWsCompanyCounter(int wsCompanyCounter) {
        this.wsCompanyCounter = wsCompanyCounter;
    }

    public String getWsAverageDisplay() {
        return this.wsAverageDisplay;
    }
    
    public void setWsAverageDisplay(String wsAverageDisplay) {
        this.wsAverageDisplay = wsAverageDisplay;
    }

    public Object getWsFunctionStorage() {
        return this.wsFunctionStorage;
    }
    
    public void setWsFunctionStorage(Object wsFunctionStorage) {
        this.wsFunctionStorage = wsFunctionStorage;
    }

    public int getWsShowNumber() {
        return this.wsShowNumber;
    }
    
    public void setWsShowNumber(int wsShowNumber) {
        this.wsShowNumber = wsShowNumber;
    }

    public int getWsHoldCounter() {
        return this.wsHoldCounter;
    }
    
    public void setWsHoldCounter(int wsHoldCounter) {
        this.wsHoldCounter = wsHoldCounter;
    }

    public int getWsHoldValue() {
        return this.wsHoldValue;
    }
    
    public void setWsHoldValue(int wsHoldValue) {
        this.wsHoldValue = wsHoldValue;
    }

    public int getWsHoldHighValue() {
        return this.wsHoldHighValue;
    }
    
    public void setWsHoldHighValue(int wsHoldHighValue) {
        this.wsHoldHighValue = wsHoldHighValue;
    }

    public int getWsHoldLowValue() {
        return this.wsHoldLowValue;
    }
    
    public void setWsHoldLowValue(int wsHoldLowValue) {
        this.wsHoldLowValue = wsHoldLowValue;
    }

}