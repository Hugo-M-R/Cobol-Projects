package com.converted.cobol.mainframe.zos.ecbap;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Classe convertida do programa COBOL: HOSPEDIT
 * 
 * Arquivo original: WS162E.cbl
 * 
 * ⚠️ Conversão via regras - revisar manualmente
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-20
 */
public class Hospedit {

    // ========== Campos ==========

    /** Origem COBOL: WS-FILE-STATUS */
    private Object wsFileStatus;
    /** Origem COBOL: WS-INFile-Valid-Status
    PIC: X(1) */
    private String wsInfileValidStatus;
    /** Origem COBOL: WS-INFile-Valid */
    private Object wsInfileValid;
    /** Origem COBOL: WS-INFile-InValid */
    private Object wsInfileInvalid;
    /** Origem COBOL: WS-File-Counters */
    private Object wsFileCounters;
    /** Origem COBOL: FD-INFile-Record-Cnt
    PIC: S9(4) */
    private int fdInfileRecordCnt;
    /** Origem COBOL: FD-HRpt-Record-Cnt
    PIC: S9(4) */
    private int fdHrptRecordCnt;
    /** Origem COBOL: FD-OutFile-Record-Cnt
    PIC: S9(4) */
    private int fdOutfileRecordCnt;
    /** Origem COBOL: FD-ErrFile-Record-Cnt
    PIC: S9(4) */
    private int fdErrfileRecordCnt;
    /** Origem COBOL: FD-InsType-Record-Cnt
    PIC: S9(4) */
    private int fdInstypeRecordCnt;
    /** Origem COBOL: WS-Program-Storage */
    private Object wsProgramStorage;
    /** Origem COBOL: WS-Ins-Coverage-Perc
    PIC: 9(3) */
    private int wsInsCoveragePerc;
    /** Origem COBOL: WS-In-Patient-Cnt
    PIC: S9(4) */
    private int wsInPatientCnt;
    /** Origem COBOL: WS-Out-Patient-Cnt
    PIC: S9(4) */
    private int wsOutPatientCnt;
    /** Origem COBOL: WS-Daily-Amt
    PIC: S9(5)V99 */
    private BigDecimal wsDailyAmt;
    /** Origem COBOL: WS-Daily-Co-Pay
    PIC: S9(5)V99 */
    private BigDecimal wsDailyCoPay;
    /** Origem COBOL: WS-Gross-Total-Cnt
    PIC: S9(8)V99 */
    private BigDecimal wsGrossTotalCnt;
    /** Origem COBOL: WS-Type-Table-Storage */
    private Object wsTypeTableStorage;
    /** Origem COBOL: WS-Type-Max-Element-Counter
    PIC: S9(4) */
    private int wsTypeMaxElementCounter;
    /** Origem COBOL: WS-Type-Occurs-Dep-Counter
    PIC: S9(4) */
    private int wsTypeOccursDepCounter;
    /** Origem COBOL: WS-Type-Table */
    private Object wsTypeTable;
    /** Origem COBOL: WS-Type
    PIC: X(3) */
    private String wsType;
    /** Origem COBOL: INS-HMO */
    private Object insHmo;
    /** Origem COBOL: INS-PRIVATE */
    private Object insPrivate;
    /** Origem COBOL: INS-PPO */
    private Object insPpo;
    /** Origem COBOL: INS-AFFORDABLE */
    private Object insAffordable;
    /** Origem COBOL: INS-MEDICARE */
    private Object insMedicare;
    /** Origem COBOL: WS-Type-Counter
    PIC: S9(4) */
    private int wsTypeCounter;
    /** Origem COBOL: WS-OutFile-Record */
    private Object wsOutfileRecord;
    /** Origem COBOL: WS-OutFile-Patient-Num
    PIC: 9(5) */
    private int wsOutfilePatientNum;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(2) */
    private String filler3436;
    /** Origem COBOL: WS-OutFile-Patient-NAME
    PIC: X(20) */
    private String wsOutfilePatientName;
    /** Origem COBOL: WS-OutFile-Patient-Phone
    PIC: X(10) */
    private String wsOutfilePatientPhone;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(2) */
    private String filler3437;
    /** Origem COBOL: WS-OutFile-Patient-Type
    PIC: X(2) */
    private String wsOutfilePatientType;
    /** Origem COBOL: WS-OutFile-Patient-Bed-Id
    PIC: ZZZ9 */
    private String wsOutfilePatientBedId;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(2) */
    private String filler3438;
    /** Origem COBOL: WS-OutFile-Curr-Date
    PIC: X(8) */
    private String wsOutfileCurrDate;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(2) */
    private String filler3439;
    /** Origem COBOL: WS-OutFile-Patient-Amt-PDay
    PIC: $$$,$$9 */
    private String wsOutfilePatientAmtPday;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(2) */
    private String filler3440;
    /** Origem COBOL: WS-OutFile-Ins-Cov-Percent
    PIC: 999 */
    private int wsOutfileInsCovPercent;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(2) */
    private String filler3441;
    /** Origem COBOL: WS-OutFile-Patient-Ins-Type
    PIC: X(4) */
    private String wsOutfilePatientInsType;
    /** Origem COBOL: WS-OutFile-Patient-Stay-LTH
    PIC: 999 */
    private int wsOutfilePatientStayLth;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(4) */
    private String filler3442;
    /** Origem COBOL: CURRENT-DATE-AND-TIME */
    private Object currentDateAndTime;
    /** Origem COBOL: R1-Counters */
    private Object r1Counters;
    /** Origem COBOL: R1-Max-Lines
    PIC: S9(4) */
    private int r1MaxLines;
    /** Origem COBOL: R1-Line-Count
    PIC: S9(4) */
    private int r1LineCount;
    /** Origem COBOL: R1-Line-Advance
    PIC: S9(4) */
    private int r1LineAdvance;
    /** Origem COBOL: R1-Page-Count
    PIC: S9(4) */
    private int r1PageCount;
    /** Origem COBOL: R1-Lines-Written
    PIC: S9(4) */
    private int r1LinesWritten;
    /** Origem COBOL: R1-Page-Header */
    private Object r1PageHeader;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(006) */
    private String filler3443;
    /** Origem COBOL: R1-HDR-DATE */
    private Object r1HdrDate;
    /** Origem COBOL: R1-HDR-YY
    PIC: 9(4) */
    private int r1HdrYy;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(1) */
    private String filler3444;
    /** Origem COBOL: R1-HDR-MM
    PIC: 9(2) */
    private int r1HdrMm;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(1) */
    private String filler3445;
    /** Origem COBOL: R1-HDR-DD
    PIC: 9(2) */
    private int r1HdrDd;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(021) */
    private String filler3446;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(034) */
    private String filler3447;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(049) */
    private String filler3448;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(005) */
    private String filler3449;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(001) */
    private String filler3450;
    /** Origem COBOL: R1-HDR-Page-Count
    PIC: ZZ9 */
    private String r1HdrPageCount;
    /** Origem COBOL: R1-Column-Header1 */
    private Object r1ColumnHeader1;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(007) */
    private String filler3451;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(037) */
    private String filler3452;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(003) */
    private String filler3453;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(001) */
    private String filler3454;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(003) */
    private String filler3455;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(004) */
    private String filler3456;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(005) */
    private String filler3457;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(010) */
    private String filler3458;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(005) */
    private String filler3459;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(002) */
    private String filler3460;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(004) */
    private String filler3461;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(001) */
    private String filler3462;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(003) */
    private String filler3463;
    /** Origem COBOL: R1-Column-Header2 */
    private Object r1ColumnHeader2;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(006) */
    private String filler3464;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(002) */
    private String filler3465;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(012) */
    private String filler3466;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(008) */
    private String filler3467;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(012) */
    private String filler3468;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(004) */
    private String filler3469;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(004) */
    private String filler3470;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(001) */
    private String filler3471;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(003) */
    private String filler3472;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(004) */
    private String filler3473;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(004) */
    private String filler3474;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(009) */
    private String filler3475;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(006) */
    private String filler3476;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(002) */
    private String filler3477;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(004) */
    private String filler3478;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(001) */
    private String filler3479;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(003) */
    private String filler3480;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(001) */
    private String filler3481;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(004) */
    private String filler3482;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(001) */
    private String filler3483;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(007) */
    private String filler3484;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(001) */
    private String filler3485;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(006) */
    private String filler3486;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(002) */
    private String filler3487;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(006) */
    private String filler3488;
    /** Origem COBOL: R1-Column-Header3 */
    private Object r1ColumnHeader3;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(005) */
    private String filler3489;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(001) */
    private String filler3490;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(021) */
    private String filler3491;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(001) */
    private String filler3492;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(014) */
    private String filler3493;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(002) */
    private String filler3494;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(003) */
    private String filler3495;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(001) */
    private String filler3496;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(004) */
    private String filler3497;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(001) */
    private String filler3498;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(010) */
    private String filler3499;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(002) */
    private String filler3500;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(010) */
    private String filler3501;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(003) */
    private String filler3502;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(003) */
    private String filler3503;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(001) */
    private String filler3504;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(003) */
    private String filler3505;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(001) */
    private String filler3506;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(004) */
    private String filler3507;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(001) */
    private String filler3508;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(007) */
    private String filler3509;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(003) */
    private String filler3510;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(004) */
    private String filler3511;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(002) */
    private String filler3512;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(006) */
    private String filler3513;
    /** Origem COBOL: R1-Detail-Line */
    private Object r1DetailLine;
    /** Origem COBOL: R1-Patient-Num
    PIC: X(005) */
    private String r1PatientNum;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(001) */
    private String filler3514;
    /** Origem COBOL: R1-Patient-FName
    PIC: X(010) */
    private String r1PatientFname;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(001) */
    private String filler3515;
    /** Origem COBOL: R1-Patient-LName
    PIC: X(010) */
    private String r1PatientLname;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(001) */
    private String filler3516;
    /** Origem COBOL: R1-Patient-Phone
    PIC: X(015) */
    private String r1PatientPhone;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(001) */
    private String filler3517;
    /** Origem COBOL: R1-Patient-Type
    PIC: X(003) */
    private String r1PatientType;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(001) */
    private String filler3518;
    /** Origem COBOL: R1-Patient-Bed-Id
    PIC: ZZZ9 */
    private String r1PatientBedId;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(001) */
    private String filler3519;
    /** Origem COBOL: R1-Patient-Date-Admit
    PIC: X(010) */
    private String r1PatientDateAdmit;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(003) */
    private String filler3520;
    /** Origem COBOL: R1-Patient-Amt-PDay
    PIC: $$,$$9 */
    private String r1PatientAmtPday;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(003) */
    private String filler3521;
    /** Origem COBOL: R1-Patient-Diag-Code
    PIC: ZZ9 */
    private String r1PatientDiagCode;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(001) */
    private String filler3522;
    /** Origem COBOL: R1-Patient-Ins-Type
    PIC: X(003) */
    private String r1PatientInsType;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(002) */
    private String filler3523;
    /** Origem COBOL: R1-Patient-Stay-LTH
    PIC: ZZ9 */
    private String r1PatientStayLth;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(001) */
    private String filler3524;
    /** Origem COBOL: R1-Patient-In-Out-Net
    PIC: XXX */
    private String r1PatientInOutNet;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(006) */
    private String filler3525;
    /** Origem COBOL: R1-Patient-CoPay
    PIC: $$$$9 */
    private String r1PatientCopay;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(002) */
    private String filler3526;
    /** Origem COBOL: R1-Patient-Deduct
    PIC: $$,$$$ */
    private String r1PatientDeduct;
    /** Origem COBOL: R1-Footer1 */
    private Object r1Footer1;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(031) */
    private String filler3527;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X */
    private String filler3528;
    /** Origem COBOL: R1-Total-Recs-Read
    PIC: ZZ9 */
    private String r1TotalRecsRead;
    /** Origem COBOL: R1-Footer2 */
    private Object r1Footer2;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(031) */
    private String filler3529;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X */
    private String filler3530;
    /** Origem COBOL: R1-Total-Valid-Records
    PIC: ZZ9 */
    private String r1TotalValidRecords;
    /** Origem COBOL: R1-Footer3 */
    private Object r1Footer3;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(031) */
    private String filler3531;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X */
    private String filler3532;
    /** Origem COBOL: R1-Total-Invalid-Records
    PIC: ZZ9 */
    private String r1TotalInvalidRecords;
    /** Origem COBOL: R1-Footer4 */
    private Object r1Footer4;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(031) */
    private String filler3533;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X */
    private String filler3534;
    /** Origem COBOL: R1-In-Patient-Cnt
    PIC: ZZ9 */
    private String r1InPatientCnt;
    /** Origem COBOL: R1-Footer5 */
    private Object r1Footer5;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(031) */
    private String filler3535;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X */
    private String filler3536;
    /** Origem COBOL: R1-Out-Patient-Cnt
    PIC: ZZ9 */
    private String r1OutPatientCnt;
    /** Origem COBOL: R1-Footer6 */
    private Object r1Footer6;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(031) */
    private String filler3537;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X */
    private String filler3538;
    /** Origem COBOL: R1-Total-Gross-Total
    PIC: $$,$$$,$$9 */
    private String r1TotalGrossTotal;
    /** Origem COBOL: R1-Footer-Type-Print-Line */
    private Object r1FooterTypePrintLine;
    /** Origem COBOL: R1-Footer-Print-Message */
    private Object r1FooterPrintMessage;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(19) */
    private String filler3539;
    /** Origem COBOL: R1-Footer-Type
    PIC: X(10) */
    private String r1FooterType;
    /** Origem COBOL: R1-Footer-End
    PIC: X(02) */
    private String r1FooterEnd;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X */
    private String filler3540;
    /** Origem COBOL: R1-Footer-Print-Number
    PIC: ZZ9 */
    private String r1FooterPrintNumber;
    /** Origem COBOL: EOJ-Display-Messages */
    private Object eojDisplayMessages;
    /** Origem COBOL: EOJ-End-Message
    PIC: X(040) */
    private String eojEndMessage;
    /** Origem COBOL: EOJ-Print-Message
    PIC: X(40) */
    private String eojPrintMessage;
    /** Origem COBOL: EOJ-Print-Number
    PIC: ZZ,ZZ9 */
    private String eojPrintNumber;
    /** Origem COBOL: EOJ-Print-Money
    PIC: $$,$$9 */
    private String eojPrintMoney;

    // ========== Construtor ==========

    public Hospedit() {
        // Inicialização padrão
        this.wsInfileValid = V;
        this.wsInfileInvalid = I;
        this.fdInfileRecordCnt = 0;
        this.fdHrptRecordCnt = 0;
        this.fdOutfileRecordCnt = 0;
        this.fdErrfileRecordCnt = 0;
        this.fdInstypeRecordCnt = 0;
        this.wsInsCoveragePerc = 10;
        this.wsInPatientCnt = 0;
        this.wsOutPatientCnt = 0;
        this.wsDailyAmt = BigDecimal.ZERO;
        this.wsDailyCoPay = BigDecimal.ZERO;
        this.wsGrossTotalCnt = BigDecimal.ZERO;
        this.wsTypeMaxElementCounter = +10;
        this.wsTypeOccursDepCounter = 0;
        this.insHmo = HMO;
        this.insPrivate = PRI;
        this.insPpo = PPO;
        this.insAffordable = AFF;
        this.insMedicare = MED;
        this.filler3436 = "";
        this.filler3437 = "";
        this.filler3438 = "";
        this.filler3439 = "";
        this.filler3440 = "";
        this.filler3441 = "";
        this.filler3442 = "";
        this.r1MaxLines = 60;
        this.r1LineCount = 0;
        this.r1LineAdvance = 0;
        this.r1PageCount = 0;
        this.r1LinesWritten = 0;
        this.filler3443 = "Date:";
        this.filler3444 = "-";
        this.filler3445 = "-";
        this.filler3446 = "";
        this.filler3448 = "";
        this.filler3449 = "Page:";
        this.filler3450 = "";
        this.filler3451 = "Account";
        this.filler3452 = "";
        this.filler3453 = "I/O";
        this.filler3454 = "";
        this.filler3455 = "Bed";
        this.filler3456 = "";
        this.filler3457 = "Admit";
        this.filler3458 = "";
        this.filler3459 = "Daily";
        this.filler3460 = "";
        this.filler3461 = "Diag";
        this.filler3462 = "";
        this.filler3463 = "Ins";
        this.filler3464 = "Number";
        this.filler3465 = "";
        this.filler3466 = "Patient";
        this.filler3467 = "";
        this.filler3468 = "Phone";
        this.filler3469 = "";
        this.filler3470 = "Pat";
        this.filler3471 = "";
        this.filler3472 = "No";
        this.filler3473 = "";
        this.filler3474 = "Date";
        this.filler3475 = "";
        this.filler3476 = "Amount";
        this.filler3477 = "";
        this.filler3478 = "Code";
        this.filler3479 = "";
        this.filler3480 = "Typ";
        this.filler3481 = "";
        this.filler3482 = "Stay";
        this.filler3483 = "";
        this.filler3484 = "Network";
        this.filler3485 = "";
        this.filler3486 = "Co-Pay";
        this.filler3487 = "";
        this.filler3488 = "Deduct";
        this.filler3489 = "ALL "="";
        this.filler3490 = "ALL";
        this.filler3491 = "ALL "="";
        this.filler3492 = "ALL";
        this.filler3493 = "ALL "="";
        this.filler3494 = "ALL";
        this.filler3495 = "ALL "="";
        this.filler3496 = "ALL";
        this.filler3497 = "ALL "="";
        this.filler3498 = "ALL";
        this.filler3499 = "ALL "="";
        this.filler3500 = "ALL";
        this.filler3501 = "ALL "="";
        this.filler3502 = "ALL";
        this.filler3503 = "ALL "="";
        this.filler3504 = "ALL";
        this.filler3505 = "ALL "="";
        this.filler3506 = "ALL";
        this.filler3507 = "ALL "="";
        this.filler3508 = "ALL";
        this.filler3509 = "ALL "="";
        this.filler3510 = "ALL";
        this.filler3511 = "ALL "="";
        this.filler3512 = "ALL";
        this.filler3513 = "ALL "="";
        this.filler3514 = "";
        this.filler3515 = "";
        this.filler3516 = "";
        this.filler3517 = "";
        this.filler3518 = "";
        this.filler3519 = "";
        this.filler3520 = "";
        this.filler3521 = "";
        this.filler3522 = "";
        this.filler3523 = "";
        this.filler3524 = "";
        this.filler3525 = "";
        this.filler3526 = "";
        this.filler3528 = "";
        this.filler3530 = "";
        this.filler3532 = "";
        this.filler3534 = "";
        this.filler3536 = "";
        this.filler3538 = "";
        this.filler3539 = "";
        this.filler3540 = "";
        this.r1FooterPrintNumber = "ZERO";
        this.eojPrintMessage = "";
        this.eojPrintNumber = "ZERO";
        this.eojPrintMoney = "ZERO";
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
                // OPEN INPUT INFILE
        try {
            infileReader = new BufferedReader(new FileReader("infile.txt"));
            infileStatus = "00";
        } catch (IOException e) {
            infileStatus = "35"; // Arquivo não encontrado
            throw new RuntimeException("Erro ao abrir arquivo: " + e.getMessage());
        }
                // OPEN OUTPUT OUTFILE
        try {
            outfileWriter = new BufferedWriter(new FileWriter("outfile.txt"));
            outfileStatus = "00";
        } catch (IOException e) {
            outfileStatus = "35";
            throw new RuntimeException("Erro ao criar arquivo: " + e.getMessage());
        }
    }

    /**
     * Origem COBOL: RPTFILE
     */
    public void rptfile() {
        var6101SetupR1();
                var6110WriteR1PageHeader();
                var5000ReadInfile();
                // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: 1010-Load-Type-Table
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                // OPEN INPUT INSTYPE
        try {
            instypeReader = new BufferedReader(new FileReader("instype.txt"));
            instypeStatus = "00";
        } catch (IOException e) {
            instypeStatus = "35"; // Arquivo não encontrado
            throw new RuntimeException("Erro ao abrir arquivo: " + e.getMessage());
        }
                wsTypeIdx = +1;
                while (!(wsInstypeEof)) { var1015LoadType(); }
                // CLOSE INSTYPE
        try {
            if (instypeReader != null) { instypeReader.close(); instypeReader = null; }
            if (instypeWriter != null) { instypeWriter.close(); instypeWriter = null; }
            instypeStatus = "00";
        } catch (IOException e) {
            instypeStatus = "30";
        }
                var1019VerifyTypeTable();
                // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: 1015-Load-Type
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                // READ INSTYPE
        try {
            String instypeRecordLine = instypeReader.readLine();
            if (instypeRecordLine == null) {
                instypeStatus = "10"; // End of file
                instypeEof = true;
                // AT END
            } else {
                instypeStatus = "00";
                instypeRecord = instypeRecordLine;
            }
        } catch (IOException e) {
            instypeStatus = "30";
            throw new RuntimeException("Erro ao ler arquivo: " + e.getMessage());
        }
                wsInstypeEof = true;
    }

    /**
     * Origem COBOL: END-READ
     */
    public void endRead() {
        if (wsInstypeGood) {
                fdInstypeRecordCnt = fdInstypeRecordCnt + +1; // ou fdInstypeRecordCnt.add(+1) para BigDecimal
                wsType(wsTypeIdx) = instypeRecord;
                wsTypeCounter(wsTypeIdx) = 0;
                // TODO: SET não reconhecido: SET WS-Type-IDX UP BY +1
                } else {
                if (wsInstypeEof next sentence) {
                } else {
                System.out.println("** ERROR **: 1015-Load-Type");
                System.out.println("Read INSTYPE Failed);
                System.out.println("File Status: " WS-InsType-Status);
                returnCode = +8;
                return; // GOBACK
    }

    /**
     * Origem COBOL: END-IF
     */
    public void endIf() {
        // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: 1019-Verify-Type-Table
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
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
                // Original: 2000-Process
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                while (!(wsInfileEof)) { var2100ProcessInfileRecords(); }
                // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: 2100-Process-INFile-Records
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                wsInfileValid = true;
                var2180ValidateInfileRecord();
                if (wsInfileValid) {
                var2110MoveStaticFields();
                var2111MoveDynamicFields();
                var2120UpdateR1Counters();
                var2130CalculateTotals();
                r1LineAdvance = var1;
                var6100WriteR1();
                fdOutfileRecord = wsOutfileRecord;
                var6000WriteOutfile();
                } else {
                System.out.println("*** Warning *** Invalid Patient Record);
                System.out.println("* This record was not processed);
                System.out.println(fdErrfilePatientRecord);
                System.out.println(spaces);
                fdErrfilePatientRecord = fdInfilePatientRecord;
                var6200WriteErrfile();
    }

    /**
     * Origem COBOL: END-IF
     */
    public void endIf() {
        var5000ReadInfile();
                // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: 2110-Move-Static-Fields
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                r1PatientNum, = fdInfilePatientNum;
        wsOutfilePatientNum = fdInfilePatientNum;
                // MOVE sem operandos suficientes
    }

    /**
     * Origem COBOL: WS-OutFile-Patient-NAME
     */
    public void wsOutfilePatientName() {
        r1PatientFname = fdInfilePatientFname;
                r1PatientLname = fdInfilePatientLname;
                wsOutfilePatientPhone = fdInfilePatientPhone;
                // STRING ... INTO r1PatientPhone
        StringBuilder sb = new StringBuilder();
        r1PatientPhone = sb.toString();
    }

    /**
     * Origem COBOL: END-STRING
     */
    public void endString() {
        wsOutfilePatientType = fdInfilePatientType;
                if (fdInfilePatientType == "i") {
                r1PatientType = "In";
                } else {
                r1PatientType = "Out";
    }

    /**
     * Origem COBOL: END-IF
     */
    public void endIf() {
        r1PatientBedId, = fdInfilePatientBedId;
        wsOutfilePatientBedId = fdInfilePatientBedId;
                r1PatientDateAdmit = fdInfilePatientDateAdmit;
                r1PatientAmtPday = fdInfilePatientAmtPday;
                r1PatientDiagCode = fdInfilePatientDiagCode;
                r1PatientInsType, = fdInfilePatientInsType;
        wsOutfilePatientInsType = fdInfilePatientInsType;
                r1PatientStayLth = fdInfilePatientStayLth;
                if (fdInfilePatientInOutNet == "n") {
                r1PatientInOutNet = "Net";
                } else {
                r1PatientInOutNet = "Out";
    }

    /**
     * Origem COBOL: END-IF
     */
    public void endIf() {
        r1PatientCopay = fdInfilePatientCopay;
                r1PatientDeduct = fdInfilePatientDeduct;
                // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: 2111-Move-Dynamic-Fields
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                wsOutfileCurrDate = cdtFullDate;
                fdInfilePatientStayLth = fdInfilePatientStayLth + +1; // ou fdInfilePatientStayLth.add(+1) para BigDecimal
    }

    /**
     * Origem COBOL: WS-OutFile-Patient-Stay-LTH
     */
    public void wsOutfilePatientStayLth() {
        // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: 2120-Update-R1-Counters
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                wsTypeCounter(wsTypeIdx) = wsTypeCounter(wsTypeIdx) + +1; // ou wsTypeCounter(wsTypeIdx).add(+1) para BigDecimal
                if (fdInfilePatientInNet) {
                wsInPatientCnt = wsInPatientCnt + +1; // ou wsInPatientCnt.add(+1) para BigDecimal
                } else {
                wsOutPatientCnt = wsOutPatientCnt + +1; // ou wsOutPatientCnt.add(+1) para BigDecimal
    }

    /**
     * Origem COBOL: END-IF
     */
    public void endIf() {
        // Convertido via LLM (comandos não suportados: 1)
        {
            // TODO: A variável 'FD-INFile-Patient-Amt-PDay' do COBOL não foi encontrada na lista de variáveis da classe.
            // Assumindo que seja um BigDecimal chamado 'fdInfilePatientAmtPday' acessível neste escopo.
            // O código abaixo usa um valor placeholder para demonstração.
            BigDecimal fdInfilePatientAmtPday = BigDecimal.ZERO;
        
            BigDecimal hundred = new BigDecimal("100");
            BigDecimal coveragePercent = new BigDecimal(this.wsInsCoveragePerc);
        
            // Lógica: COMPUTE WS-Daily-Amt = (FD-INFile-Patient-Amt-PDay * (100 - WS-Ins-Coverage-Perc) / 100)
            this.wsDailyAmt = fdInfilePatientAmtPday
                    .multiply(hundred.subtract(coveragePercent))
                    .divide(hundred, 2, java.math.RoundingMode.HALF_UP);
        }
    }

    /**
     * Origem COBOL: END-COMPUTE
     */
    public void endCompute() {
        wsDailyCoPay = fdInfilePatientAmtPday - wsDailyAmt;
    }

    /**
     * Origem COBOL: END-COMPUTE
     */
    public void endCompute() {
        r1PatientAmtPday = wsDailyAmt;
                r1PatientCopay = wsDailyCoPay;
                wsGrossTotalCnt = wsGrossTotalCnt + wsDailyAmt;
    }

    /**
     * Origem COBOL: END-COMPUTE
     */
    public void endCompute() {
        wsOutfilePatientAmtPday = fdInfilePatientTotAmt + fdInfilePatientAmtPday;
    }

    /**
     * Origem COBOL: END-COMPUTE
     */
    public void endCompute() {
        // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: 2180-Validate-INFile-Record
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                var2181ValidateInsType();
                var2182ValidatePatientType();
                var2183ValidateNetwork();
                // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: 2181-Validate-INS-Type
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                wsTypeIdx = var1;
                wsInfileInvalid = true;
                System.out.println("Insurance Type not found);
                case WS-Type(WS-Type-IDX) = FD-INFile-Patient-Ins-Type NEXT SENTENCE:
    }

    /**
     * Origem COBOL: END-SEARCH
     */
    public void endSearch() {
        // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: 2182-Validate-Patient-Type
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                if (fdInfilePatientVType next sentence) {
                } else {
                wsInfileInvalid = true;
                System.out.println("Patient Type was not valid: " FD-INFile-Patient-Type);
    }

    /**
     * Origem COBOL: END-IF
     */
    public void endIf() {
        // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: 2183-Validate-Network
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                if (fdInfilePatientInNet || fdInfilePatientOutNet next sentence) {
                } else {
                wsInfileInvalid = true;
                System.out.println("Patient Network was not valid: " FD-INFile-Patient-In-Out-Net);
    }

    /**
     * Origem COBOL: END-IF
     */
    public void endIf() {
        // Convertido via LLM (comandos não suportados: 1)
        {
            // Original COBOL paragraph: 3000-End-Job
        
            // Corresponds to: PERFORM 6130-Write-R1-Footer
            this.writeR1Footer();
        
            // Corresponds to: CLOSE INFILE OUTFILE ERRFILE
            // TODO: Implement the closing logic for file resources (INFILE, OUTFILE, ERRFILE).
            // In Java, this is typically handled with a try-with-resources statement
            // or by explicitly calling .close() on each file stream/reader/writer
            // within a finally block.
        }
    }

    /**
     * Origem COBOL: RPTFILE
     */
    public void rptfile() {
        // Convertido via LLM (comandos não suportados: 1)
        {
            // TODO: Assumes a reader object (e.g., BufferedReader) named 'infileReader'
    }

    /**
     * Origem COBOL: END-READ
     */
    public void endRead() {
        if (wsInfileGood) {
                fdInfileRecordCnt = fdInfileRecordCnt + +1; // ou fdInfileRecordCnt.add(+1) para BigDecimal
                } else {
                if (wsInfileEof next sentence) {
                } else {
                System.out.println("** ERROR **: 5000-Read-INFILE");
                System.out.println("Read INFILE Failed);
                System.out.println("File Status: " WS-INFile-Status);
                return; // GOBACK
    }

    /**
     * Origem COBOL: END-IF
     */
    public void endIf() {
        // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: 6000-Write-OutFile
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                // WRITE FD-OutFile-Record
        try {
            fdOutfileRecordWriter.write(fdOutfileRecord.toString());
            fdOutfileRecordWriter.newLine();
            fdOutfileRecordStatus = "00";
        } catch (IOException e) {
            fdOutfileRecordStatus = "30";
            throw new RuntimeException("Erro ao escrever arquivo: " + e.getMessage());
        }
                if (wsOutfileGood) {
                fdOutfileRecordCnt = fdOutfileRecordCnt + +1; // ou fdOutfileRecordCnt.add(+1) para BigDecimal
                } else {
                System.out.println("** ERROR **");
                System.out.println("WRITE OutFile Failed);
                System.out.println("File Status: " WS-OutFile-Status GOBACK);
    }

    /**
     * Origem COBOL: END-IF
     */
    public void endIf() {
        // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: 6100-Write-R1
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                if (r1LineCount + r1LineAdvance > r1MaxLines) {
                var6110WriteR1PageHeader();
                var6120WriteR1Detail();
                } else {
                var6120WriteR1Detail();
    }

    /**
     * Origem COBOL: END-IF
     */
    public void endIf() {
        // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: 6101-Setup-R1
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                currentDateAndTime = function currentDate;
                r1HdrYy = cdtYear;
                r1HdrMm = cdtMonth;
                r1HdrDd = cdtDay;
                // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: 6110-Write-R1-Page-Header
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                r1PageCount = r1PageCount + +1; // ou r1PageCount.add(+1) para BigDecimal
                r1HdrPageCount = r1PageCount;
                // WRITE R1-Print-Line
        try {
            r1PrintLineWriter.write(r1PageHeader.toString());
            r1PrintLineWriter.newLine();
            r1PrintLineStatus = "00";
        } catch (IOException e) {
            r1PrintLineStatus = "30";
            throw new RuntimeException("Erro ao escrever arquivo: " + e.getMessage());
        }
                // WRITE R1-Print-Line
        try {
            r1PrintLineWriter.write(r1ColumnHeader1.toString());
            r1PrintLineWriter.newLine();
            r1PrintLineStatus = "00";
        } catch (IOException e) {
            r1PrintLineStatus = "30";
            throw new RuntimeException("Erro ao escrever arquivo: " + e.getMessage());
        }
                // WRITE R1-Print-Line
        try {
            r1PrintLineWriter.write(r1ColumnHeader2.toString());
            r1PrintLineWriter.newLine();
            r1PrintLineStatus = "00";
        } catch (IOException e) {
            r1PrintLineStatus = "30";
            throw new RuntimeException("Erro ao escrever arquivo: " + e.getMessage());
        }
                // WRITE R1-Print-Line
        try {
            r1PrintLineWriter.write(r1ColumnHeader3.toString());
            r1PrintLineWriter.newLine();
            r1PrintLineStatus = "00";
        } catch (IOException e) {
            r1PrintLineStatus = "30";
            throw new RuntimeException("Erro ao escrever arquivo: " + e.getMessage());
        }
                // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: * Remember to double-check this number
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                r1LineCount = var5;
                // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: 6120-Write-R1-Detail
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                r1PrintLine = r1DetailLine;
                // WRITE R1-Print-Line
        try {
            r1PrintLineWriter.write(r1PrintLine.toString());
            r1PrintLineWriter.newLine();
            r1PrintLineStatus = "00";
        } catch (IOException e) {
            r1PrintLineStatus = "30";
            throw new RuntimeException("Erro ao escrever arquivo: " + e.getMessage());
        }
                r1LineCount = r1LineCount + r1LineAdvance; // ou r1LineCount.add(r1LineAdvance) para BigDecimal
                r1LinesWritten = r1LinesWritten + +1; // ou r1LinesWritten.add(+1) para BigDecimal
                // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: 6130-Write-R1-Footer
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                r1TotalRecsRead = fdInfileRecordCnt;
                r1TotalValidRecords = fdOutfileRecordCnt;
                r1TotalInvalidRecords = fdErrfileRecordCnt;
                r1InPatientCnt = wsInPatientCnt;
                r1OutPatientCnt = wsOutPatientCnt;
                r1TotalGrossTotal = wsGrossTotalCnt;
                // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: * Remember to double-check this number
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: * With table load, might still be off
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                if (r1LineCount + var15 > r1MaxLines) {
                var6110WriteR1PageHeader();
    }

    /**
     * Origem COBOL: END-IF
     */
    public void endIf() {
        r1PrintLine = r1Footer1;
                // WRITE R1-Print-Line
        try {
            r1PrintLineWriter.write(r1PrintLine.toString());
            for (int i = 0; i < 2; i++) r1PrintLineWriter.newLine();
            r1PrintLineStatus = "00";
        } catch (IOException e) {
            r1PrintLineStatus = "30";
            throw new RuntimeException("Erro ao escrever arquivo: " + e.getMessage());
        }
                r1PrintLine = r1Footer2;
                // WRITE R1-Print-Line
        try {
            r1PrintLineWriter.write(r1PrintLine.toString());
            for (int i = 0; i < 1; i++) r1PrintLineWriter.newLine();
            r1PrintLineStatus = "00";
        } catch (IOException e) {
            r1PrintLineStatus = "30";
            throw new RuntimeException("Erro ao escrever arquivo: " + e.getMessage());
        }
                r1PrintLine = r1Footer3;
                // WRITE R1-Print-Line
        try {
            r1PrintLineWriter.write(r1PrintLine.toString());
            for (int i = 0; i < 1; i++) r1PrintLineWriter.newLine();
            r1PrintLineStatus = "00";
        } catch (IOException e) {
            r1PrintLineStatus = "30";
            throw new RuntimeException("Erro ao escrever arquivo: " + e.getMessage());
        }
                r1FooterPrintMessage = "Network In/Out Patients: ";
                r1PrintLine = r1FooterPrintMessage;
                // WRITE R1-Print-Line
        try {
            r1PrintLineWriter.write(r1PrintLine.toString());
            for (int i = 0; i < 1; i++) r1PrintLineWriter.newLine();
            r1PrintLineStatus = "00";
        } catch (IOException e) {
            r1PrintLineStatus = "30";
            throw new RuntimeException("Erro ao escrever arquivo: " + e.getMessage());
        }
                r1PrintLine = r1Footer4;
                // WRITE R1-Print-Line
        try {
            r1PrintLineWriter.write(r1PrintLine.toString());
            for (int i = 0; i < 1; i++) r1PrintLineWriter.newLine();
            r1PrintLineStatus = "00";
        } catch (IOException e) {
            r1PrintLineStatus = "30";
            throw new RuntimeException("Erro ao escrever arquivo: " + e.getMessage());
        }
                r1PrintLine = r1Footer5;
                // WRITE R1-Print-Line
        try {
            r1PrintLineWriter.write(r1PrintLine.toString());
            for (int i = 0; i < 1; i++) r1PrintLineWriter.newLine();
            r1PrintLineStatus = "00";
        } catch (IOException e) {
            r1PrintLineStatus = "30";
            throw new RuntimeException("Erro ao escrever arquivo: " + e.getMessage());
        }
                r1FooterPrintMessage = "Number of Insurance Types: ";
                r1PrintLine = r1FooterPrintMessage;
                // WRITE R1-Print-Line
        try {
            r1PrintLineWriter.write(r1PrintLine.toString());
            for (int i = 0; i < 1; i++) r1PrintLineWriter.newLine();
            r1PrintLineStatus = "00";
        } catch (IOException e) {
            r1PrintLineStatus = "30";
            throw new RuntimeException("Erro ao escrever arquivo: " + e.getMessage());
        }
                r1FooterTypePrintLine = "";
                var6135DisplayInsTypeMessages();
                r1PrintLine = r1Footer6;
                // WRITE R1-Print-Line
        try {
            r1PrintLineWriter.write(r1PrintLine.toString());
            for (int i = 0; i < 2; i++) r1PrintLineWriter.newLine();
            r1PrintLineStatus = "00";
        } catch (IOException e) {
            r1PrintLineStatus = "30";
            throw new RuntimeException("Erro ao escrever arquivo: " + e.getMessage());
        }
                var6140DisplayEojMessages();
                // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: 6135-Display-Ins-Type-Messages
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                varying();
                switch (true) {
                case INS-HMO(WS-Type-IDX):
                r1FooterType = " HMO";
                case INS-PRIVATE(WS-Type-IDX):
                r1FooterType = " Private";
                case INS-PPO(WS-Type-IDX):
                r1FooterType = " PPO";
                case INS-AFFORDABLE(WS-Type-IDX):
                r1FooterType = "Affordable";
                case INS-MEDICARE(WS-Type-IDX):
                r1FooterType = " Medicare";
                }
                r1FooterEnd = ": ";
                r1FooterPrintNumber = wsTypeCounter(wsTypeIdx);
                r1PrintLine = r1FooterTypePrintLine;
                // WRITE R1-Print-Line
        try {
            r1PrintLineWriter.write(r1PrintLine.toString());
            for (int i = 0; i < 1; i++) r1PrintLineWriter.newLine();
            r1PrintLineStatus = "00";
        } catch (IOException e) {
            r1PrintLineStatus = "30";
            throw new RuntimeException("Erro ao escrever arquivo: " + e.getMessage());
        }
    }

    /**
     * Origem COBOL: END-PERFORM
     */
    public void endPerform() {
        // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: 6140-Display-EOJ-Messages
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                System.out.println(eojEndMessage);
                // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: 6200-Write-ErrFile
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                // WRITE FD-ErrFile-Patient-Record
        try {
            fdErrfilePatientRecordWriter.write(fdErrfilePatientRecord.toString());
            fdErrfilePatientRecordWriter.newLine();
            fdErrfilePatientRecordStatus = "00";
        } catch (IOException e) {
            fdErrfilePatientRecordStatus = "30";
            throw new RuntimeException("Erro ao escrever arquivo: " + e.getMessage());
        }
                if (wsErrfileGood) {
                fdErrfileRecordCnt = fdErrfileRecordCnt + +1; // ou fdErrfileRecordCnt.add(+1) para BigDecimal
                } else {
                System.out.println("** ERROR **");
                System.out.println("WRITE ErrFile Failed);
                System.out.println("File Status: " WS-ErrFile-Status GOBACK);
    }

    /**
     * Origem COBOL: END-IF
     */
    public void endIf() {
        // Parágrafo vazio
    }

    /**
     * Ponto de entrada do programa
     */
    public static void main(String[] args) {
        new Hospedit().goback();
    }

    // ========== Getters e Setters ==========

    public Object getWsFileStatus() {
        return this.wsFileStatus;
    }
    
    public void setWsFileStatus(Object wsFileStatus) {
        this.wsFileStatus = wsFileStatus;
    }

    public String getWsInfileValidStatus() {
        return this.wsInfileValidStatus;
    }
    
    public void setWsInfileValidStatus(String wsInfileValidStatus) {
        this.wsInfileValidStatus = wsInfileValidStatus;
    }

    public Object getWsInfileValid() {
        return this.wsInfileValid;
    }
    
    public void setWsInfileValid(Object wsInfileValid) {
        this.wsInfileValid = wsInfileValid;
    }

    public Object getWsInfileInvalid() {
        return this.wsInfileInvalid;
    }
    
    public void setWsInfileInvalid(Object wsInfileInvalid) {
        this.wsInfileInvalid = wsInfileInvalid;
    }

    public Object getWsFileCounters() {
        return this.wsFileCounters;
    }
    
    public void setWsFileCounters(Object wsFileCounters) {
        this.wsFileCounters = wsFileCounters;
    }

    public int getFdInfileRecordCnt() {
        return this.fdInfileRecordCnt;
    }
    
    public void setFdInfileRecordCnt(int fdInfileRecordCnt) {
        this.fdInfileRecordCnt = fdInfileRecordCnt;
    }

    public int getFdHrptRecordCnt() {
        return this.fdHrptRecordCnt;
    }
    
    public void setFdHrptRecordCnt(int fdHrptRecordCnt) {
        this.fdHrptRecordCnt = fdHrptRecordCnt;
    }

    public int getFdOutfileRecordCnt() {
        return this.fdOutfileRecordCnt;
    }
    
    public void setFdOutfileRecordCnt(int fdOutfileRecordCnt) {
        this.fdOutfileRecordCnt = fdOutfileRecordCnt;
    }

    public int getFdErrfileRecordCnt() {
        return this.fdErrfileRecordCnt;
    }
    
    public void setFdErrfileRecordCnt(int fdErrfileRecordCnt) {
        this.fdErrfileRecordCnt = fdErrfileRecordCnt;
    }

    public int getFdInstypeRecordCnt() {
        return this.fdInstypeRecordCnt;
    }
    
    public void setFdInstypeRecordCnt(int fdInstypeRecordCnt) {
        this.fdInstypeRecordCnt = fdInstypeRecordCnt;
    }

    public Object getWsProgramStorage() {
        return this.wsProgramStorage;
    }
    
    public void setWsProgramStorage(Object wsProgramStorage) {
        this.wsProgramStorage = wsProgramStorage;
    }

    public int getWsInsCoveragePerc() {
        return this.wsInsCoveragePerc;
    }
    
    public void setWsInsCoveragePerc(int wsInsCoveragePerc) {
        this.wsInsCoveragePerc = wsInsCoveragePerc;
    }

    public int getWsInPatientCnt() {
        return this.wsInPatientCnt;
    }
    
    public void setWsInPatientCnt(int wsInPatientCnt) {
        this.wsInPatientCnt = wsInPatientCnt;
    }

    public int getWsOutPatientCnt() {
        return this.wsOutPatientCnt;
    }
    
    public void setWsOutPatientCnt(int wsOutPatientCnt) {
        this.wsOutPatientCnt = wsOutPatientCnt;
    }

    public BigDecimal getWsDailyAmt() {
        return this.wsDailyAmt;
    }
    
    public void setWsDailyAmt(BigDecimal wsDailyAmt) {
        this.wsDailyAmt = wsDailyAmt;
    }

    public BigDecimal getWsDailyCoPay() {
        return this.wsDailyCoPay;
    }
    
    public void setWsDailyCoPay(BigDecimal wsDailyCoPay) {
        this.wsDailyCoPay = wsDailyCoPay;
    }

    public BigDecimal getWsGrossTotalCnt() {
        return this.wsGrossTotalCnt;
    }
    
    public void setWsGrossTotalCnt(BigDecimal wsGrossTotalCnt) {
        this.wsGrossTotalCnt = wsGrossTotalCnt;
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

    public Object getInsHmo() {
        return this.insHmo;
    }
    
    public void setInsHmo(Object insHmo) {
        this.insHmo = insHmo;
    }

    public Object getInsPrivate() {
        return this.insPrivate;
    }
    
    public void setInsPrivate(Object insPrivate) {
        this.insPrivate = insPrivate;
    }

    public Object getInsPpo() {
        return this.insPpo;
    }
    
    public void setInsPpo(Object insPpo) {
        this.insPpo = insPpo;
    }

    public Object getInsAffordable() {
        return this.insAffordable;
    }
    
    public void setInsAffordable(Object insAffordable) {
        this.insAffordable = insAffordable;
    }

    public Object getInsMedicare() {
        return this.insMedicare;
    }
    
    public void setInsMedicare(Object insMedicare) {
        this.insMedicare = insMedicare;
    }

    public int getWsTypeCounter() {
        return this.wsTypeCounter;
    }
    
    public void setWsTypeCounter(int wsTypeCounter) {
        this.wsTypeCounter = wsTypeCounter;
    }

    public Object getWsOutfileRecord() {
        return this.wsOutfileRecord;
    }
    
    public void setWsOutfileRecord(Object wsOutfileRecord) {
        this.wsOutfileRecord = wsOutfileRecord;
    }

    public int getWsOutfilePatientNum() {
        return this.wsOutfilePatientNum;
    }
    
    public void setWsOutfilePatientNum(int wsOutfilePatientNum) {
        this.wsOutfilePatientNum = wsOutfilePatientNum;
    }

    public String getFiller3436() {
        return this.filler3436;
    }
    
    public void setFiller3436(String filler3436) {
        this.filler3436 = filler3436;
    }

    public String getWsOutfilePatientName() {
        return this.wsOutfilePatientName;
    }
    
    public void setWsOutfilePatientName(String wsOutfilePatientName) {
        this.wsOutfilePatientName = wsOutfilePatientName;
    }

    public String getWsOutfilePatientPhone() {
        return this.wsOutfilePatientPhone;
    }
    
    public void setWsOutfilePatientPhone(String wsOutfilePatientPhone) {
        this.wsOutfilePatientPhone = wsOutfilePatientPhone;
    }

    public String getFiller3437() {
        return this.filler3437;
    }
    
    public void setFiller3437(String filler3437) {
        this.filler3437 = filler3437;
    }

    public String getWsOutfilePatientType() {
        return this.wsOutfilePatientType;
    }
    
    public void setWsOutfilePatientType(String wsOutfilePatientType) {
        this.wsOutfilePatientType = wsOutfilePatientType;
    }

    public String getWsOutfilePatientBedId() {
        return this.wsOutfilePatientBedId;
    }
    
    public void setWsOutfilePatientBedId(String wsOutfilePatientBedId) {
        this.wsOutfilePatientBedId = wsOutfilePatientBedId;
    }

    public String getFiller3438() {
        return this.filler3438;
    }
    
    public void setFiller3438(String filler3438) {
        this.filler3438 = filler3438;
    }

    public String getWsOutfileCurrDate() {
        return this.wsOutfileCurrDate;
    }
    
    public void setWsOutfileCurrDate(String wsOutfileCurrDate) {
        this.wsOutfileCurrDate = wsOutfileCurrDate;
    }

    public String getFiller3439() {
        return this.filler3439;
    }
    
    public void setFiller3439(String filler3439) {
        this.filler3439 = filler3439;
    }

    public String getWsOutfilePatientAmtPday() {
        return this.wsOutfilePatientAmtPday;
    }
    
    public void setWsOutfilePatientAmtPday(String wsOutfilePatientAmtPday) {
        this.wsOutfilePatientAmtPday = wsOutfilePatientAmtPday;
    }

    public String getFiller3440() {
        return this.filler3440;
    }
    
    public void setFiller3440(String filler3440) {
        this.filler3440 = filler3440;
    }

    public int getWsOutfileInsCovPercent() {
        return this.wsOutfileInsCovPercent;
    }
    
    public void setWsOutfileInsCovPercent(int wsOutfileInsCovPercent) {
        this.wsOutfileInsCovPercent = wsOutfileInsCovPercent;
    }

    public String getFiller3441() {
        return this.filler3441;
    }
    
    public void setFiller3441(String filler3441) {
        this.filler3441 = filler3441;
    }

    public String getWsOutfilePatientInsType() {
        return this.wsOutfilePatientInsType;
    }
    
    public void setWsOutfilePatientInsType(String wsOutfilePatientInsType) {
        this.wsOutfilePatientInsType = wsOutfilePatientInsType;
    }

    public int getWsOutfilePatientStayLth() {
        return this.wsOutfilePatientStayLth;
    }
    
    public void setWsOutfilePatientStayLth(int wsOutfilePatientStayLth) {
        this.wsOutfilePatientStayLth = wsOutfilePatientStayLth;
    }

    public String getFiller3442() {
        return this.filler3442;
    }
    
    public void setFiller3442(String filler3442) {
        this.filler3442 = filler3442;
    }

    public Object getCurrentDateAndTime() {
        return this.currentDateAndTime;
    }
    
    public void setCurrentDateAndTime(Object currentDateAndTime) {
        this.currentDateAndTime = currentDateAndTime;
    }

    public Object getR1Counters() {
        return this.r1Counters;
    }
    
    public void setR1Counters(Object r1Counters) {
        this.r1Counters = r1Counters;
    }

    public int getR1MaxLines() {
        return this.r1MaxLines;
    }
    
    public void setR1MaxLines(int r1MaxLines) {
        this.r1MaxLines = r1MaxLines;
    }

    public int getR1LineCount() {
        return this.r1LineCount;
    }
    
    public void setR1LineCount(int r1LineCount) {
        this.r1LineCount = r1LineCount;
    }

    public int getR1LineAdvance() {
        return this.r1LineAdvance;
    }
    
    public void setR1LineAdvance(int r1LineAdvance) {
        this.r1LineAdvance = r1LineAdvance;
    }

    public int getR1PageCount() {
        return this.r1PageCount;
    }
    
    public void setR1PageCount(int r1PageCount) {
        this.r1PageCount = r1PageCount;
    }

    public int getR1LinesWritten() {
        return this.r1LinesWritten;
    }
    
    public void setR1LinesWritten(int r1LinesWritten) {
        this.r1LinesWritten = r1LinesWritten;
    }

    public Object getR1PageHeader() {
        return this.r1PageHeader;
    }
    
    public void setR1PageHeader(Object r1PageHeader) {
        this.r1PageHeader = r1PageHeader;
    }

    public String getFiller3443() {
        return this.filler3443;
    }
    
    public void setFiller3443(String filler3443) {
        this.filler3443 = filler3443;
    }

    public Object getR1HdrDate() {
        return this.r1HdrDate;
    }
    
    public void setR1HdrDate(Object r1HdrDate) {
        this.r1HdrDate = r1HdrDate;
    }

    public int getR1HdrYy() {
        return this.r1HdrYy;
    }
    
    public void setR1HdrYy(int r1HdrYy) {
        this.r1HdrYy = r1HdrYy;
    }

    public String getFiller3444() {
        return this.filler3444;
    }
    
    public void setFiller3444(String filler3444) {
        this.filler3444 = filler3444;
    }

    public int getR1HdrMm() {
        return this.r1HdrMm;
    }
    
    public void setR1HdrMm(int r1HdrMm) {
        this.r1HdrMm = r1HdrMm;
    }

    public String getFiller3445() {
        return this.filler3445;
    }
    
    public void setFiller3445(String filler3445) {
        this.filler3445 = filler3445;
    }

    public int getR1HdrDd() {
        return this.r1HdrDd;
    }
    
    public void setR1HdrDd(int r1HdrDd) {
        this.r1HdrDd = r1HdrDd;
    }

    public String getFiller3446() {
        return this.filler3446;
    }
    
    public void setFiller3446(String filler3446) {
        this.filler3446 = filler3446;
    }

    public String getFiller3447() {
        return this.filler3447;
    }
    
    public void setFiller3447(String filler3447) {
        this.filler3447 = filler3447;
    }

    public String getFiller3448() {
        return this.filler3448;
    }
    
    public void setFiller3448(String filler3448) {
        this.filler3448 = filler3448;
    }

    public String getFiller3449() {
        return this.filler3449;
    }
    
    public void setFiller3449(String filler3449) {
        this.filler3449 = filler3449;
    }

    public String getFiller3450() {
        return this.filler3450;
    }
    
    public void setFiller3450(String filler3450) {
        this.filler3450 = filler3450;
    }

    public String getR1HdrPageCount() {
        return this.r1HdrPageCount;
    }
    
    public void setR1HdrPageCount(String r1HdrPageCount) {
        this.r1HdrPageCount = r1HdrPageCount;
    }

    public Object getR1ColumnHeader1() {
        return this.r1ColumnHeader1;
    }
    
    public void setR1ColumnHeader1(Object r1ColumnHeader1) {
        this.r1ColumnHeader1 = r1ColumnHeader1;
    }

    public String getFiller3451() {
        return this.filler3451;
    }
    
    public void setFiller3451(String filler3451) {
        this.filler3451 = filler3451;
    }

    public String getFiller3452() {
        return this.filler3452;
    }
    
    public void setFiller3452(String filler3452) {
        this.filler3452 = filler3452;
    }

    public String getFiller3453() {
        return this.filler3453;
    }
    
    public void setFiller3453(String filler3453) {
        this.filler3453 = filler3453;
    }

    public String getFiller3454() {
        return this.filler3454;
    }
    
    public void setFiller3454(String filler3454) {
        this.filler3454 = filler3454;
    }

    public String getFiller3455() {
        return this.filler3455;
    }
    
    public void setFiller3455(String filler3455) {
        this.filler3455 = filler3455;
    }

    public String getFiller3456() {
        return this.filler3456;
    }
    
    public void setFiller3456(String filler3456) {
        this.filler3456 = filler3456;
    }

    public String getFiller3457() {
        return this.filler3457;
    }
    
    public void setFiller3457(String filler3457) {
        this.filler3457 = filler3457;
    }

    public String getFiller3458() {
        return this.filler3458;
    }
    
    public void setFiller3458(String filler3458) {
        this.filler3458 = filler3458;
    }

    public String getFiller3459() {
        return this.filler3459;
    }
    
    public void setFiller3459(String filler3459) {
        this.filler3459 = filler3459;
    }

    public String getFiller3460() {
        return this.filler3460;
    }
    
    public void setFiller3460(String filler3460) {
        this.filler3460 = filler3460;
    }

    public String getFiller3461() {
        return this.filler3461;
    }
    
    public void setFiller3461(String filler3461) {
        this.filler3461 = filler3461;
    }

    public String getFiller3462() {
        return this.filler3462;
    }
    
    public void setFiller3462(String filler3462) {
        this.filler3462 = filler3462;
    }

    public String getFiller3463() {
        return this.filler3463;
    }
    
    public void setFiller3463(String filler3463) {
        this.filler3463 = filler3463;
    }

    public Object getR1ColumnHeader2() {
        return this.r1ColumnHeader2;
    }
    
    public void setR1ColumnHeader2(Object r1ColumnHeader2) {
        this.r1ColumnHeader2 = r1ColumnHeader2;
    }

    public String getFiller3464() {
        return this.filler3464;
    }
    
    public void setFiller3464(String filler3464) {
        this.filler3464 = filler3464;
    }

    public String getFiller3465() {
        return this.filler3465;
    }
    
    public void setFiller3465(String filler3465) {
        this.filler3465 = filler3465;
    }

    public String getFiller3466() {
        return this.filler3466;
    }
    
    public void setFiller3466(String filler3466) {
        this.filler3466 = filler3466;
    }

    public String getFiller3467() {
        return this.filler3467;
    }
    
    public void setFiller3467(String filler3467) {
        this.filler3467 = filler3467;
    }

    public String getFiller3468() {
        return this.filler3468;
    }
    
    public void setFiller3468(String filler3468) {
        this.filler3468 = filler3468;
    }

    public String getFiller3469() {
        return this.filler3469;
    }
    
    public void setFiller3469(String filler3469) {
        this.filler3469 = filler3469;
    }

    public String getFiller3470() {
        return this.filler3470;
    }
    
    public void setFiller3470(String filler3470) {
        this.filler3470 = filler3470;
    }

    public String getFiller3471() {
        return this.filler3471;
    }
    
    public void setFiller3471(String filler3471) {
        this.filler3471 = filler3471;
    }

    public String getFiller3472() {
        return this.filler3472;
    }
    
    public void setFiller3472(String filler3472) {
        this.filler3472 = filler3472;
    }

    public String getFiller3473() {
        return this.filler3473;
    }
    
    public void setFiller3473(String filler3473) {
        this.filler3473 = filler3473;
    }

    public String getFiller3474() {
        return this.filler3474;
    }
    
    public void setFiller3474(String filler3474) {
        this.filler3474 = filler3474;
    }

    public String getFiller3475() {
        return this.filler3475;
    }
    
    public void setFiller3475(String filler3475) {
        this.filler3475 = filler3475;
    }

    public String getFiller3476() {
        return this.filler3476;
    }
    
    public void setFiller3476(String filler3476) {
        this.filler3476 = filler3476;
    }

    public String getFiller3477() {
        return this.filler3477;
    }
    
    public void setFiller3477(String filler3477) {
        this.filler3477 = filler3477;
    }

    public String getFiller3478() {
        return this.filler3478;
    }
    
    public void setFiller3478(String filler3478) {
        this.filler3478 = filler3478;
    }

    public String getFiller3479() {
        return this.filler3479;
    }
    
    public void setFiller3479(String filler3479) {
        this.filler3479 = filler3479;
    }

    public String getFiller3480() {
        return this.filler3480;
    }
    
    public void setFiller3480(String filler3480) {
        this.filler3480 = filler3480;
    }

    public String getFiller3481() {
        return this.filler3481;
    }
    
    public void setFiller3481(String filler3481) {
        this.filler3481 = filler3481;
    }

    public String getFiller3482() {
        return this.filler3482;
    }
    
    public void setFiller3482(String filler3482) {
        this.filler3482 = filler3482;
    }

    public String getFiller3483() {
        return this.filler3483;
    }
    
    public void setFiller3483(String filler3483) {
        this.filler3483 = filler3483;
    }

    public String getFiller3484() {
        return this.filler3484;
    }
    
    public void setFiller3484(String filler3484) {
        this.filler3484 = filler3484;
    }

    public String getFiller3485() {
        return this.filler3485;
    }
    
    public void setFiller3485(String filler3485) {
        this.filler3485 = filler3485;
    }

    public String getFiller3486() {
        return this.filler3486;
    }
    
    public void setFiller3486(String filler3486) {
        this.filler3486 = filler3486;
    }

    public String getFiller3487() {
        return this.filler3487;
    }
    
    public void setFiller3487(String filler3487) {
        this.filler3487 = filler3487;
    }

    public String getFiller3488() {
        return this.filler3488;
    }
    
    public void setFiller3488(String filler3488) {
        this.filler3488 = filler3488;
    }

    public Object getR1ColumnHeader3() {
        return this.r1ColumnHeader3;
    }
    
    public void setR1ColumnHeader3(Object r1ColumnHeader3) {
        this.r1ColumnHeader3 = r1ColumnHeader3;
    }

    public String getFiller3489() {
        return this.filler3489;
    }
    
    public void setFiller3489(String filler3489) {
        this.filler3489 = filler3489;
    }

    public String getFiller3490() {
        return this.filler3490;
    }
    
    public void setFiller3490(String filler3490) {
        this.filler3490 = filler3490;
    }

    public String getFiller3491() {
        return this.filler3491;
    }
    
    public void setFiller3491(String filler3491) {
        this.filler3491 = filler3491;
    }

    public String getFiller3492() {
        return this.filler3492;
    }
    
    public void setFiller3492(String filler3492) {
        this.filler3492 = filler3492;
    }

    public String getFiller3493() {
        return this.filler3493;
    }
    
    public void setFiller3493(String filler3493) {
        this.filler3493 = filler3493;
    }

    public String getFiller3494() {
        return this.filler3494;
    }
    
    public void setFiller3494(String filler3494) {
        this.filler3494 = filler3494;
    }

    public String getFiller3495() {
        return this.filler3495;
    }
    
    public void setFiller3495(String filler3495) {
        this.filler3495 = filler3495;
    }

    public String getFiller3496() {
        return this.filler3496;
    }
    
    public void setFiller3496(String filler3496) {
        this.filler3496 = filler3496;
    }

    public String getFiller3497() {
        return this.filler3497;
    }
    
    public void setFiller3497(String filler3497) {
        this.filler3497 = filler3497;
    }

    public String getFiller3498() {
        return this.filler3498;
    }
    
    public void setFiller3498(String filler3498) {
        this.filler3498 = filler3498;
    }

    public String getFiller3499() {
        return this.filler3499;
    }
    
    public void setFiller3499(String filler3499) {
        this.filler3499 = filler3499;
    }

    public String getFiller3500() {
        return this.filler3500;
    }
    
    public void setFiller3500(String filler3500) {
        this.filler3500 = filler3500;
    }

    public String getFiller3501() {
        return this.filler3501;
    }
    
    public void setFiller3501(String filler3501) {
        this.filler3501 = filler3501;
    }

    public String getFiller3502() {
        return this.filler3502;
    }
    
    public void setFiller3502(String filler3502) {
        this.filler3502 = filler3502;
    }

    public String getFiller3503() {
        return this.filler3503;
    }
    
    public void setFiller3503(String filler3503) {
        this.filler3503 = filler3503;
    }

    public String getFiller3504() {
        return this.filler3504;
    }
    
    public void setFiller3504(String filler3504) {
        this.filler3504 = filler3504;
    }

    public String getFiller3505() {
        return this.filler3505;
    }
    
    public void setFiller3505(String filler3505) {
        this.filler3505 = filler3505;
    }

    public String getFiller3506() {
        return this.filler3506;
    }
    
    public void setFiller3506(String filler3506) {
        this.filler3506 = filler3506;
    }

    public String getFiller3507() {
        return this.filler3507;
    }
    
    public void setFiller3507(String filler3507) {
        this.filler3507 = filler3507;
    }

    public String getFiller3508() {
        return this.filler3508;
    }
    
    public void setFiller3508(String filler3508) {
        this.filler3508 = filler3508;
    }

    public String getFiller3509() {
        return this.filler3509;
    }
    
    public void setFiller3509(String filler3509) {
        this.filler3509 = filler3509;
    }

    public String getFiller3510() {
        return this.filler3510;
    }
    
    public void setFiller3510(String filler3510) {
        this.filler3510 = filler3510;
    }

    public String getFiller3511() {
        return this.filler3511;
    }
    
    public void setFiller3511(String filler3511) {
        this.filler3511 = filler3511;
    }

    public String getFiller3512() {
        return this.filler3512;
    }
    
    public void setFiller3512(String filler3512) {
        this.filler3512 = filler3512;
    }

    public String getFiller3513() {
        return this.filler3513;
    }
    
    public void setFiller3513(String filler3513) {
        this.filler3513 = filler3513;
    }

    public Object getR1DetailLine() {
        return this.r1DetailLine;
    }
    
    public void setR1DetailLine(Object r1DetailLine) {
        this.r1DetailLine = r1DetailLine;
    }

    public String getR1PatientNum() {
        return this.r1PatientNum;
    }
    
    public void setR1PatientNum(String r1PatientNum) {
        this.r1PatientNum = r1PatientNum;
    }

    public String getFiller3514() {
        return this.filler3514;
    }
    
    public void setFiller3514(String filler3514) {
        this.filler3514 = filler3514;
    }

    public String getR1PatientFname() {
        return this.r1PatientFname;
    }
    
    public void setR1PatientFname(String r1PatientFname) {
        this.r1PatientFname = r1PatientFname;
    }

    public String getFiller3515() {
        return this.filler3515;
    }
    
    public void setFiller3515(String filler3515) {
        this.filler3515 = filler3515;
    }

    public String getR1PatientLname() {
        return this.r1PatientLname;
    }
    
    public void setR1PatientLname(String r1PatientLname) {
        this.r1PatientLname = r1PatientLname;
    }

    public String getFiller3516() {
        return this.filler3516;
    }
    
    public void setFiller3516(String filler3516) {
        this.filler3516 = filler3516;
    }

    public String getR1PatientPhone() {
        return this.r1PatientPhone;
    }
    
    public void setR1PatientPhone(String r1PatientPhone) {
        this.r1PatientPhone = r1PatientPhone;
    }

    public String getFiller3517() {
        return this.filler3517;
    }
    
    public void setFiller3517(String filler3517) {
        this.filler3517 = filler3517;
    }

    public String getR1PatientType() {
        return this.r1PatientType;
    }
    
    public void setR1PatientType(String r1PatientType) {
        this.r1PatientType = r1PatientType;
    }

    public String getFiller3518() {
        return this.filler3518;
    }
    
    public void setFiller3518(String filler3518) {
        this.filler3518 = filler3518;
    }

    public String getR1PatientBedId() {
        return this.r1PatientBedId;
    }
    
    public void setR1PatientBedId(String r1PatientBedId) {
        this.r1PatientBedId = r1PatientBedId;
    }

    public String getFiller3519() {
        return this.filler3519;
    }
    
    public void setFiller3519(String filler3519) {
        this.filler3519 = filler3519;
    }

    public String getR1PatientDateAdmit() {
        return this.r1PatientDateAdmit;
    }
    
    public void setR1PatientDateAdmit(String r1PatientDateAdmit) {
        this.r1PatientDateAdmit = r1PatientDateAdmit;
    }

    public String getFiller3520() {
        return this.filler3520;
    }
    
    public void setFiller3520(String filler3520) {
        this.filler3520 = filler3520;
    }

    public String getR1PatientAmtPday() {
        return this.r1PatientAmtPday;
    }
    
    public void setR1PatientAmtPday(String r1PatientAmtPday) {
        this.r1PatientAmtPday = r1PatientAmtPday;
    }

    public String getFiller3521() {
        return this.filler3521;
    }
    
    public void setFiller3521(String filler3521) {
        this.filler3521 = filler3521;
    }

    public String getR1PatientDiagCode() {
        return this.r1PatientDiagCode;
    }
    
    public void setR1PatientDiagCode(String r1PatientDiagCode) {
        this.r1PatientDiagCode = r1PatientDiagCode;
    }

    public String getFiller3522() {
        return this.filler3522;
    }
    
    public void setFiller3522(String filler3522) {
        this.filler3522 = filler3522;
    }

    public String getR1PatientInsType() {
        return this.r1PatientInsType;
    }
    
    public void setR1PatientInsType(String r1PatientInsType) {
        this.r1PatientInsType = r1PatientInsType;
    }

    public String getFiller3523() {
        return this.filler3523;
    }
    
    public void setFiller3523(String filler3523) {
        this.filler3523 = filler3523;
    }

    public String getR1PatientStayLth() {
        return this.r1PatientStayLth;
    }
    
    public void setR1PatientStayLth(String r1PatientStayLth) {
        this.r1PatientStayLth = r1PatientStayLth;
    }

    public String getFiller3524() {
        return this.filler3524;
    }
    
    public void setFiller3524(String filler3524) {
        this.filler3524 = filler3524;
    }

    public String getR1PatientInOutNet() {
        return this.r1PatientInOutNet;
    }
    
    public void setR1PatientInOutNet(String r1PatientInOutNet) {
        this.r1PatientInOutNet = r1PatientInOutNet;
    }

    public String getFiller3525() {
        return this.filler3525;
    }
    
    public void setFiller3525(String filler3525) {
        this.filler3525 = filler3525;
    }

    public String getR1PatientCopay() {
        return this.r1PatientCopay;
    }
    
    public void setR1PatientCopay(String r1PatientCopay) {
        this.r1PatientCopay = r1PatientCopay;
    }

    public String getFiller3526() {
        return this.filler3526;
    }
    
    public void setFiller3526(String filler3526) {
        this.filler3526 = filler3526;
    }

    public String getR1PatientDeduct() {
        return this.r1PatientDeduct;
    }
    
    public void setR1PatientDeduct(String r1PatientDeduct) {
        this.r1PatientDeduct = r1PatientDeduct;
    }

    public Object getR1Footer1() {
        return this.r1Footer1;
    }
    
    public void setR1Footer1(Object r1Footer1) {
        this.r1Footer1 = r1Footer1;
    }

    public String getFiller3527() {
        return this.filler3527;
    }
    
    public void setFiller3527(String filler3527) {
        this.filler3527 = filler3527;
    }

    public String getFiller3528() {
        return this.filler3528;
    }
    
    public void setFiller3528(String filler3528) {
        this.filler3528 = filler3528;
    }

    public String getR1TotalRecsRead() {
        return this.r1TotalRecsRead;
    }
    
    public void setR1TotalRecsRead(String r1TotalRecsRead) {
        this.r1TotalRecsRead = r1TotalRecsRead;
    }

    public Object getR1Footer2() {
        return this.r1Footer2;
    }
    
    public void setR1Footer2(Object r1Footer2) {
        this.r1Footer2 = r1Footer2;
    }

    public String getFiller3529() {
        return this.filler3529;
    }
    
    public void setFiller3529(String filler3529) {
        this.filler3529 = filler3529;
    }

    public String getFiller3530() {
        return this.filler3530;
    }
    
    public void setFiller3530(String filler3530) {
        this.filler3530 = filler3530;
    }

    public String getR1TotalValidRecords() {
        return this.r1TotalValidRecords;
    }
    
    public void setR1TotalValidRecords(String r1TotalValidRecords) {
        this.r1TotalValidRecords = r1TotalValidRecords;
    }

    public Object getR1Footer3() {
        return this.r1Footer3;
    }
    
    public void setR1Footer3(Object r1Footer3) {
        this.r1Footer3 = r1Footer3;
    }

    public String getFiller3531() {
        return this.filler3531;
    }
    
    public void setFiller3531(String filler3531) {
        this.filler3531 = filler3531;
    }

    public String getFiller3532() {
        return this.filler3532;
    }
    
    public void setFiller3532(String filler3532) {
        this.filler3532 = filler3532;
    }

    public String getR1TotalInvalidRecords() {
        return this.r1TotalInvalidRecords;
    }
    
    public void setR1TotalInvalidRecords(String r1TotalInvalidRecords) {
        this.r1TotalInvalidRecords = r1TotalInvalidRecords;
    }

    public Object getR1Footer4() {
        return this.r1Footer4;
    }
    
    public void setR1Footer4(Object r1Footer4) {
        this.r1Footer4 = r1Footer4;
    }

    public String getFiller3533() {
        return this.filler3533;
    }
    
    public void setFiller3533(String filler3533) {
        this.filler3533 = filler3533;
    }

    public String getFiller3534() {
        return this.filler3534;
    }
    
    public void setFiller3534(String filler3534) {
        this.filler3534 = filler3534;
    }

    public String getR1InPatientCnt() {
        return this.r1InPatientCnt;
    }
    
    public void setR1InPatientCnt(String r1InPatientCnt) {
        this.r1InPatientCnt = r1InPatientCnt;
    }

    public Object getR1Footer5() {
        return this.r1Footer5;
    }
    
    public void setR1Footer5(Object r1Footer5) {
        this.r1Footer5 = r1Footer5;
    }

    public String getFiller3535() {
        return this.filler3535;
    }
    
    public void setFiller3535(String filler3535) {
        this.filler3535 = filler3535;
    }

    public String getFiller3536() {
        return this.filler3536;
    }
    
    public void setFiller3536(String filler3536) {
        this.filler3536 = filler3536;
    }

    public String getR1OutPatientCnt() {
        return this.r1OutPatientCnt;
    }
    
    public void setR1OutPatientCnt(String r1OutPatientCnt) {
        this.r1OutPatientCnt = r1OutPatientCnt;
    }

    public Object getR1Footer6() {
        return this.r1Footer6;
    }
    
    public void setR1Footer6(Object r1Footer6) {
        this.r1Footer6 = r1Footer6;
    }

    public String getFiller3537() {
        return this.filler3537;
    }
    
    public void setFiller3537(String filler3537) {
        this.filler3537 = filler3537;
    }

    public String getFiller3538() {
        return this.filler3538;
    }
    
    public void setFiller3538(String filler3538) {
        this.filler3538 = filler3538;
    }

    public String getR1TotalGrossTotal() {
        return this.r1TotalGrossTotal;
    }
    
    public void setR1TotalGrossTotal(String r1TotalGrossTotal) {
        this.r1TotalGrossTotal = r1TotalGrossTotal;
    }

    public Object getR1FooterTypePrintLine() {
        return this.r1FooterTypePrintLine;
    }
    
    public void setR1FooterTypePrintLine(Object r1FooterTypePrintLine) {
        this.r1FooterTypePrintLine = r1FooterTypePrintLine;
    }

    public Object getR1FooterPrintMessage() {
        return this.r1FooterPrintMessage;
    }
    
    public void setR1FooterPrintMessage(Object r1FooterPrintMessage) {
        this.r1FooterPrintMessage = r1FooterPrintMessage;
    }

    public String getFiller3539() {
        return this.filler3539;
    }
    
    public void setFiller3539(String filler3539) {
        this.filler3539 = filler3539;
    }

    public String getR1FooterType() {
        return this.r1FooterType;
    }
    
    public void setR1FooterType(String r1FooterType) {
        this.r1FooterType = r1FooterType;
    }

    public String getR1FooterEnd() {
        return this.r1FooterEnd;
    }
    
    public void setR1FooterEnd(String r1FooterEnd) {
        this.r1FooterEnd = r1FooterEnd;
    }

    public String getFiller3540() {
        return this.filler3540;
    }
    
    public void setFiller3540(String filler3540) {
        this.filler3540 = filler3540;
    }

    public String getR1FooterPrintNumber() {
        return this.r1FooterPrintNumber;
    }
    
    public void setR1FooterPrintNumber(String r1FooterPrintNumber) {
        this.r1FooterPrintNumber = r1FooterPrintNumber;
    }

    public Object getEojDisplayMessages() {
        return this.eojDisplayMessages;
    }
    
    public void setEojDisplayMessages(Object eojDisplayMessages) {
        this.eojDisplayMessages = eojDisplayMessages;
    }

    public String getEojEndMessage() {
        return this.eojEndMessage;
    }
    
    public void setEojEndMessage(String eojEndMessage) {
        this.eojEndMessage = eojEndMessage;
    }

    public String getEojPrintMessage() {
        return this.eojPrintMessage;
    }
    
    public void setEojPrintMessage(String eojPrintMessage) {
        this.eojPrintMessage = eojPrintMessage;
    }

    public String getEojPrintNumber() {
        return this.eojPrintNumber;
    }
    
    public void setEojPrintNumber(String eojPrintNumber) {
        this.eojPrintNumber = eojPrintNumber;
    }

    public String getEojPrintMoney() {
        return this.eojPrintMoney;
    }
    
    public void setEojPrintMoney(String eojPrintMoney) {
        this.eojPrintMoney = eojPrintMoney;
    }

}