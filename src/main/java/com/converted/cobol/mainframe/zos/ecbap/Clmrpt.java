package com.converted.cobol.mainframe.zos.ecbap;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Classe convertida do programa COBOL: CLMRPT
 * 
 * Arquivo original: WS120.cbl
 * 
 * ⚠️ Conversão via regras - revisar manualmente
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-20
 */
public class Clmrpt {

    // ========== Campos ==========

    /** Origem COBOL: WS-FILE-STATUS */
    private Object wsFileStatus;
    /** Origem COBOL: CURRENT-DATE-AND-TIME */
    private Object currentDateAndTime;
    /** Origem COBOL: WS-Counters */
    private Object wsCounters;
    /** Origem COBOL: WS-INSClaim-Record-Cnt
    PIC: 9(4) */
    private int wsInsclaimRecordCnt;
    /** Origem COBOL: WS-Days-Diff
    PIC: S9(7) */
    private int wsDaysDiff;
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
    private String filler3356;
    /** Origem COBOL: R1-HDR-DATE */
    private Object r1HdrDate;
    /** Origem COBOL: R1-HDR-YY
    PIC: 9(4) */
    private int r1HdrYy;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(1) */
    private String filler3357;
    /** Origem COBOL: R1-HDR-MM
    PIC: 9(2) */
    private int r1HdrMm;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(1) */
    private String filler3358;
    /** Origem COBOL: R1-HDR-DD
    PIC: 9(2) */
    private int r1HdrDd;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(021) */
    private String filler3359;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(034) */
    private String filler3360;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(049) */
    private String filler3361;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(005) */
    private String filler3362;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(001) */
    private String filler3363;
    /** Origem COBOL: R1-HDR-Page-Count
    PIC: ZZ9 */
    private String r1HdrPageCount;
    /** Origem COBOL: R1-Page-Header2 */
    private Object r1PageHeader2;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(040) */
    private String filler3364;
    /** Origem COBOL: R1-Column-Header1 */
    private Object r1ColumnHeader1;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(026) */
    private String filler3365;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(006) */
    private String filler3366;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(003) */
    private String filler3367;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(005) */
    private String filler3368;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(006) */
    private String filler3369;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(004) */
    private String filler3370;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(014) */
    private String filler3371;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(005) */
    private String filler3372;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(004) */
    private String filler3373;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(005) */
    private String filler3374;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(005) */
    private String filler3375;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(006) */
    private String filler3376;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(002) */
    private String filler3377;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(005) */
    private String filler3378;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(012) */
    private String filler3379;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(005) */
    private String filler3380;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(011) */
    private String filler3381;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(005) */
    private String filler3382;
    /** Origem COBOL: R1-Column-Header2 */
    private Object r1ColumnHeader2;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(011) */
    private String filler3383;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(015) */
    private String filler3384;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(006) */
    private String filler3385;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(003) */
    private String filler3386;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(004) */
    private String filler3387;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(007) */
    private String filler3388;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(004) */
    private String filler3389;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(015) */
    private String filler3390;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(004) */
    private String filler3391;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(005) */
    private String filler3392;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(003) */
    private String filler3393;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(006) */
    private String filler3394;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(007) */
    private String filler3395;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(001) */
    private String filler3396;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(006) */
    private String filler3397;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(010) */
    private String filler3398;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(006) */
    private String filler3399;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(012) */
    private String filler3400;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(004) */
    private String filler3401;
    /** Origem COBOL: R1-Column-Header3 */
    private Object r1ColumnHeader3;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(023) */
    private String filler3402;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(001) */
    private String filler3403;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(010) */
    private String filler3404;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(001) */
    private String filler3405;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(010) */
    private String filler3406;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(001) */
    private String filler3407;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(015) */
    private String filler3408;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(001) */
    private String filler3409;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(010) */
    private String filler3410;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(001) */
    private String filler3411;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(005) */
    private String filler3412;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(001) */
    private String filler3413;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(011) */
    private String filler3414;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(001) */
    private String filler3415;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(006) */
    private String filler3416;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(001) */
    private String filler3417;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(015) */
    private String filler3418;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(001) */
    private String filler3419;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(015) */
    private String filler3420;
    /** Origem COBOL: R1-Detail-Line */
    private Object r1DetailLine;
    /** Origem COBOL: R1-Policy-Type
    PIC: X(23) */
    private String r1PolicyType;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(001) */
    private String filler3421;
    /** Origem COBOL: R1-Insured-Policy-No
    PIC: XXXXXXXXX */
    private String r1InsuredPolicyNo;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(002) */
    private String filler3422;
    /** Origem COBOL: R1-Insured-First-Name
    PIC: X(10) */
    private String r1InsuredFirstName;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(001) */
    private String filler3423;
    /** Origem COBOL: R1-Insured-Last-Name
    PIC: X(15) */
    private String r1InsuredLastName;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(001) */
    private String filler3424;
    /** Origem COBOL: R1-Policy-Benefit-Date-Num
    PIC: XXXX/XX/XX */
    private String r1PolicyBenefitDateNum;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(003) */
    private String filler3425;
    /** Origem COBOL: R1-Policy-Deductible-Met
    PIC: X */
    private String r1PolicyDeductibleMet;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(003) */
    private String filler3426;
    /** Origem COBOL: R1-Policy-Copay-Amount
    PIC: $$$$,$$9 */
    private String r1PolicyCopayAmount;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(002) */
    private String filler3427;
    /** Origem COBOL: R1-Deductible-Amount
    PIC: $$$$ */
    private String r1DeductibleAmount;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(004) */
    private String filler3428;
    /** Origem COBOL: R1-Claim-Amount
    PIC: $$,$$$,$$9 */
    private String r1ClaimAmount;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(003) */
    private String filler3429;
    /** Origem COBOL: R1-Claim-Amount-Paid
    PIC: $$,$$$,$$9 */
    private String r1ClaimAmountPaid;
    /** Origem COBOL: R1-Footer1 */
    private Object r1Footer1;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(036) */
    private String filler3430;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X */
    private String filler3431;
    /** Origem COBOL: R1-Total-Recs-Read
    PIC: ZZ9 */
    private String r1TotalRecsRead;
    /** Origem COBOL: R1-Footer2 */
    private Object r1Footer2;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(036) */
    private String filler3432;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X */
    private String filler3433;
    /** Origem COBOL: R1-Total-Valid-Records
    PIC: ZZ9 */
    private String r1TotalValidRecords;
    /** Origem COBOL: R1-Footer3 */
    private Object r1Footer3;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(036) */
    private String filler3434;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X */
    private String filler3435;
    /** Origem COBOL: R1-Total-InValid-Records
    PIC: ZZ9 */
    private String r1TotalInvalidRecords;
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
    /** Origem COBOL: WS-Claim-Flags */
    private Object wsClaimFlags;
    /** Origem COBOL: WS-Valid-Claim-Flag
    PIC: X */
    private String wsValidClaimFlag;
    /** Origem COBOL: WS-Valid-Claim */
    private Object wsValidClaim;
    /** Origem COBOL: WS-InValid-Claim */
    private Object wsInvalidClaim;
    /** Origem COBOL: WS-Claim-Counters */
    private Object wsClaimCounters;
    /** Origem COBOL: WS-Claim-Deductible-Amt
    PIC: S9(7)V99 */
    private BigDecimal wsClaimDeductibleAmt;
    /** Origem COBOL: WS-Claim-CoPay-Amt
    PIC: S9(7)V99 */
    private BigDecimal wsClaimCopayAmt;
    /** Origem COBOL: WS-Claim-Paid-Amt
    PIC: S9(7)V99 */
    private BigDecimal wsClaimPaidAmt;
    /** Origem COBOL: WS-Claim-Valid-Claims
    PIC: S9(5) */
    private int wsClaimValidClaims;
    /** Origem COBOL: WS-Claim-InValid-Claims
    PIC: S9(5) */
    private int wsClaimInvalidClaims;

    // ========== Construtor ==========

    public Clmrpt() {
        // Inicialização padrão
        this.r1MaxLines = 60;
        this.r1LineCount = 0;
        this.r1LineAdvance = 0;
        this.r1PageCount = 0;
        this.r1LinesWritten = 0;
        this.filler3356 = "Date:";
        this.filler3357 = "-";
        this.filler3358 = "-";
        this.filler3359 = "";
        this.filler3361 = "";
        this.filler3362 = "Page:";
        this.filler3363 = "";
        this.filler3365 = "";
        this.filler3366 = "Policy";
        this.filler3367 = "";
        this.filler3368 = "First";
        this.filler3369 = "";
        this.filler3370 = "Last";
        this.filler3371 = "";
        this.filler3372 = "Renew";
        this.filler3373 = "";
        this.filler3374 = "Deduc";
        this.filler3375 = "";
        this.filler3376 = "Co-Pay";
        this.filler3377 = "";
        this.filler3378 = "Deduc";
        this.filler3379 = "";
        this.filler3380 = "Claim";
        this.filler3381 = "";
        this.filler3382 = "Claim";
        this.filler3383 = "Policy";
        this.filler3384 = "";
        this.filler3385 = "Number";
        this.filler3386 = "";
        this.filler3387 = "Name";
        this.filler3388 = "";
        this.filler3389 = "Name";
        this.filler3390 = "";
        this.filler3391 = "Date";
        this.filler3392 = "";
        this.filler3393 = "Met";
        this.filler3394 = "";
        this.filler3395 = "Amount";
        this.filler3396 = "";
        this.filler3397 = "Amount";
        this.filler3398 = "";
        this.filler3399 = "Amount";
        this.filler3400 = "";
        this.filler3401 = "Paid";
        this.filler3402 = "ALL "-"";
        this.filler3403 = "ALL";
        this.filler3404 = "ALL "-"";
        this.filler3405 = "ALL";
        this.filler3406 = "ALL "-"";
        this.filler3407 = "ALL";
        this.filler3408 = "ALL "-"";
        this.filler3409 = "ALL";
        this.filler3410 = "ALL "-"";
        this.filler3411 = "ALL";
        this.filler3412 = "ALL "-"";
        this.filler3413 = "ALL";
        this.filler3414 = "ALL "-"";
        this.filler3415 = "ALL";
        this.filler3416 = "ALL "-"";
        this.filler3417 = "ALL";
        this.filler3418 = "ALL "-"";
        this.filler3419 = "ALL";
        this.filler3420 = "ALL "-"";
        this.filler3421 = "ALL";
        this.filler3422 = "ALL";
        this.filler3423 = "ALL";
        this.filler3424 = "ALL";
        this.filler3425 = "ALL";
        this.filler3426 = "ALL";
        this.filler3427 = "ALL";
        this.filler3428 = "ALL";
        this.filler3429 = "ALL";
        this.filler3431 = "";
        this.filler3433 = "";
        this.filler3435 = "";
        this.eojPrintMessage = "";
        this.eojPrintNumber = "ZERO";
        this.eojPrintMoney = "ZERO";
        this.wsValidClaim = V;
        this.wsInvalidClaim = I;
        this.wsClaimValidClaims = 0;
        this.wsClaimInvalidClaims = 0;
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
                // OPEN INPUT INSCLAIM
        try {
            insclaimReader = new BufferedReader(new FileReader("insclaim.txt"));
            insclaimStatus = "00";
        } catch (IOException e) {
            insclaimStatus = "35"; // Arquivo não encontrado
            throw new RuntimeException("Erro ao abrir arquivo: " + e.getMessage());
        }
                // OPEN OUTPUT INSRPT
        try {
            insrptWriter = new BufferedWriter(new FileWriter("insrpt.txt"));
            insrptStatus = "00";
        } catch (IOException e) {
            insrptStatus = "35";
            throw new RuntimeException("Erro ao criar arquivo: " + e.getMessage());
        }
                var6101SetupR1();
                var6110WriteR1PageHeader();
                var5100ReadInsclaim();
                // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: 2000-Process
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                while (!(wsInsclaimEof)) { var2100ProcessClaims(); }
                // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: 2100-Process-Claims
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                wsValidClaim = true;
                var2110DetermineClaimPayment();
                if (wsValidClaim) {
                wsClaimValidClaims = wsClaimValidClaims + +1; // ou wsClaimValidClaims.add(+1) para BigDecimal
                var2120MoveFixedFields();
                r1LineAdvance = var1;
                var6100WriteR1();
                } else {
                wsClaimInvalidClaims = wsClaimInvalidClaims + +1; // ou wsClaimInvalidClaims.add(+1) para BigDecimal
    }

    /**
     * Origem COBOL: END-IF
     */
    public void endIf() {
        var5100ReadInsclaim();
                // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: 2110-Determine-Claim-Payment
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                var2111CheckBenefitDate();
                if (wsValidClaim) {
                var2112CheckDeductible();
    }

    /**
     * Origem COBOL: END-IF
     */
    public void endIf() {
        // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: 2111-Check-Benefit-Date
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                wsDaysDiff = function integerOfDate (policyBenefitDateNum) - function integerOfDate (cdtFullDate);
                if (wsDaysDiff < zero) {
                wsInvalidClaim = true;
                System.out.println("** Invalid Claim **");
                System.out.println("Policy Not in Effect);
                System.out.println("Policy Number: " Insured-Policy-No);
                System.out.println(spaces);
                } else {
                r1PolicyBenefitDateNum = policyBenefitDateNum;
    }

    /**
     * Origem COBOL: END-IF
     */
    public void endIf() {
        // Convertido via LLM (comandos não suportados: 2)
        {
            // TODO: A variável 'wsClaimDeductibleAmt' não estava na lista fornecida. Assumindo que é um membro da classe do tipo BigDecimal.
            // TODO: A variável 'policyAmount' não estava na lista fornecida. Assumindo que está disponível e pode ser convertida para BigDecimal.
            // TODO: Confirme a escala necessária (número de casas decimais) para o resultado. Assumindo 2 para valores monetários.
            // TODO: Confirme se o ROUNDED do COBOL corresponde a RoundingMode.HALF_UP neste contexto.
            BigDecimal policyAmount = new BigDecimal("0"); // Valor de exemplo
        
            // COMPUTE WS-Claim-Deductible-Amt ROUNDED = Policy-Amount * .002
            BigDecimal factor = new BigDecimal("0.002");
            BigDecimal wsClaimDeductibleAmt = policyAmount.multiply(factor)
                                                          .setScale(2, java.math.RoundingMode.HALF_UP);
        }
    }

    /**
     * Origem COBOL: END-COMPUTE
     */
    public void endCompute() {
        if (policyDeductiblePaid > wsClaimDeductibleAmt) {
                wsClaimDeductibleAmt = zeroes;
                } else {
                if (policyDeductiblePaid > zeroes) {
                wsClaimDeductibleAmt = wsClaimDeductibleAmt - policyDeductiblePaid; // ou wsClaimDeductibleAmt.subtract(policyDeductiblePaid) para BigDecimal
    }

    /**
     * Origem COBOL: END-IF
     */
    public void endIf() {
        // COMPUTE sem operandos suficientes
    }

    /**
     * Origem COBOL: END-COMPUTE
     */
    public void endCompute() {
        wsClaimPaidAmt = claimAmount - wsClaimDeductibleAmt - wsClaimCopayAmt;
    }

    /**
     * Origem COBOL: END-COMPUTE
     */
    public void endCompute() {
        if (wsClaimPaidAmt > policyAmount) {
                wsInvalidClaim = true;
                System.out.println("** Invalid Claim **");
                System.out.println("Claim exceeds Policy Amount);
                System.out.println("Policy Number: " Insured-Policy-No);
                System.out.println(spaces);
                } else {
                if (wsClaimDeductibleAmt > zeroes) {
                r1PolicyDeductibleMet = "N";
                } else {
                r1PolicyDeductibleMet = "Y";
                }
                r1DeductibleAmount = wsClaimDeductibleAmt;
                r1PolicyCopayAmount = wsClaimCopayAmt;
                r1ClaimAmountPaid = wsClaimPaidAmt;
    }

    /**
     * Origem COBOL: END-IF
     */
    public void endIf() {
        // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: 2120-Move-Fixed-Fields
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                // STRING ... INTO r1InsuredPolicyNo
        StringBuilder sb = new StringBuilder();
        r1InsuredPolicyNo = sb.toString();
                r1InsuredLastName = insuredLastName;
                r1InsuredFirstName = insuredFirstName;
                switch (true) {
                case PRIVATE:
                r1PolicyType = "Employer-Private";
                case MEDICARE:
                r1PolicyType = "Standard Medicare";
                case AFFORDABLE-CARE:
                r1PolicyType = "Affordable Care Act";
    }

    /**
     * Origem COBOL: END-EVALUATE
     */
    public void endEvaluate() {
        r1ClaimAmount = claimAmount;
                // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: 3000-End-Job
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                r1TotalRecsRead = wsInsclaimRecordCnt;
                r1TotalValidRecords = wsClaimValidClaims;
                r1TotalInvalidRecords = wsClaimInvalidClaims;
                var6130WriteR1Footer();
                // CLOSE INSCLAIM
        try {
            if (insclaimReader != null) { insclaimReader.close(); insclaimReader = null; }
            if (insclaimWriter != null) { insclaimWriter.close(); insclaimWriter = null; }
            insclaimStatus = "00";
        } catch (IOException e) {
            insclaimStatus = "30";
        }
    }

    /**
     * Origem COBOL: INSRPT
     */
    public void insrpt() {
        // Convertido via LLM (comandos não suportados: 1)
        This is a bit redundant. The `if (record == null)` and `catch (EOFException e)` handle the same logical condition. A well-designed reader would do one or the other, not both. The `readLine() == null` pattern is more common and simpler than throwing a checked `EOFException`. I will stick to
    }

    /**
     * Origem COBOL: END-READ
     */
    public void endRead() {
        if (wsInsclaimGood) {
                wsInsclaimRecordCnt = wsInsclaimRecordCnt + var1; // ou wsInsclaimRecordCnt.add(var1) para BigDecimal
                } else {
                if (wsInsclaimEof next sentence) {
                } else {
                System.out.println("** ERROR **: 5100-Read-INSClaim");
                System.out.println("Read INSCLAIM Failed);
                System.out.println("File Status: " WS-INSClaim-Status);
                return; // GOBACK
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
                // WRITE Print-Line
        try {
            printLineWriter.write(r1PageHeader.toString());
            printLineWriter.newLine();
            printLineStatus = "00";
        } catch (IOException e) {
            printLineStatus = "30";
            throw new RuntimeException("Erro ao escrever arquivo: " + e.getMessage());
        }
                // WRITE Print-Line
        try {
            printLineWriter.write(r1PageHeader2.toString());
            printLineWriter.newLine();
            printLineStatus = "00";
        } catch (IOException e) {
            printLineStatus = "30";
            throw new RuntimeException("Erro ao escrever arquivo: " + e.getMessage());
        }
                // WRITE Print-Line
        try {
            printLineWriter.write(r1ColumnHeader1.toString());
            printLineWriter.newLine();
            printLineStatus = "00";
        } catch (IOException e) {
            printLineStatus = "30";
            throw new RuntimeException("Erro ao escrever arquivo: " + e.getMessage());
        }
                // WRITE Print-Line
        try {
            printLineWriter.write(r1ColumnHeader2.toString());
            printLineWriter.newLine();
            printLineStatus = "00";
        } catch (IOException e) {
            printLineStatus = "30";
            throw new RuntimeException("Erro ao escrever arquivo: " + e.getMessage());
        }
                // WRITE Print-Line
        try {
            printLineWriter.write(r1ColumnHeader3.toString());
            printLineWriter.newLine();
            printLineStatus = "00";
        } catch (IOException e) {
            printLineStatus = "30";
            throw new RuntimeException("Erro ao escrever arquivo: " + e.getMessage());
        }
                r1LineCount = var6;
                // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: 6120-Write-R1-Detail
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                printLine = r1DetailLine;
                // WRITE Print-Line
        try {
            printLineWriter.write(printLine.toString());
            printLineWriter.newLine();
            printLineStatus = "00";
        } catch (IOException e) {
            printLineStatus = "30";
            throw new RuntimeException("Erro ao escrever arquivo: " + e.getMessage());
        }
                r1LineCount = r1LineCount + r1LineAdvance; // ou r1LineCount.add(r1LineAdvance) para BigDecimal
                r1LinesWritten = r1LinesWritten + +1; // ou r1LinesWritten.add(+1) para BigDecimal
                // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: 6130-Write-R1-Footer
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                if (r1LineCount + var4 > r1MaxLines) {
                var6110WriteR1PageHeader();
    }

    /**
     * Origem COBOL: END-IF
     */
    public void endIf() {
        printLine = r1Footer1;
                // WRITE Print-Line
        try {
            printLineWriter.write(printLine.toString());
            for (int i = 0; i < 2; i++) printLineWriter.newLine();
            printLineStatus = "00";
        } catch (IOException e) {
            printLineStatus = "30";
            throw new RuntimeException("Erro ao escrever arquivo: " + e.getMessage());
        }
                printLine = r1Footer2;
                // WRITE Print-Line
        try {
            printLineWriter.write(printLine.toString());
            for (int i = 0; i < 1; i++) printLineWriter.newLine();
            printLineStatus = "00";
        } catch (IOException e) {
            printLineStatus = "30";
            throw new RuntimeException("Erro ao escrever arquivo: " + e.getMessage());
        }
                printLine = r1Footer3;
                // WRITE Print-Line
        try {
            printLineWriter.write(printLine.toString());
            for (int i = 0; i < 1; i++) printLineWriter.newLine();
            printLineStatus = "00";
        } catch (IOException e) {
            printLineStatus = "30";
            throw new RuntimeException("Erro ao escrever arquivo: " + e.getMessage());
        }
                var6140DisplayEojMessages();
                // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: 6140-Display-EOJ-Messages
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                System.out.println(eojEndMessage);
    }

    /**
     * Ponto de entrada do programa
     */
    public static void main(String[] args) {
        new Clmrpt().goback();
    }

    // ========== Getters e Setters ==========

    public Object getWsFileStatus() {
        return this.wsFileStatus;
    }
    
    public void setWsFileStatus(Object wsFileStatus) {
        this.wsFileStatus = wsFileStatus;
    }

    public Object getCurrentDateAndTime() {
        return this.currentDateAndTime;
    }
    
    public void setCurrentDateAndTime(Object currentDateAndTime) {
        this.currentDateAndTime = currentDateAndTime;
    }

    public Object getWsCounters() {
        return this.wsCounters;
    }
    
    public void setWsCounters(Object wsCounters) {
        this.wsCounters = wsCounters;
    }

    public int getWsInsclaimRecordCnt() {
        return this.wsInsclaimRecordCnt;
    }
    
    public void setWsInsclaimRecordCnt(int wsInsclaimRecordCnt) {
        this.wsInsclaimRecordCnt = wsInsclaimRecordCnt;
    }

    public int getWsDaysDiff() {
        return this.wsDaysDiff;
    }
    
    public void setWsDaysDiff(int wsDaysDiff) {
        this.wsDaysDiff = wsDaysDiff;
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

    public String getFiller3356() {
        return this.filler3356;
    }
    
    public void setFiller3356(String filler3356) {
        this.filler3356 = filler3356;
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

    public String getFiller3357() {
        return this.filler3357;
    }
    
    public void setFiller3357(String filler3357) {
        this.filler3357 = filler3357;
    }

    public int getR1HdrMm() {
        return this.r1HdrMm;
    }
    
    public void setR1HdrMm(int r1HdrMm) {
        this.r1HdrMm = r1HdrMm;
    }

    public String getFiller3358() {
        return this.filler3358;
    }
    
    public void setFiller3358(String filler3358) {
        this.filler3358 = filler3358;
    }

    public int getR1HdrDd() {
        return this.r1HdrDd;
    }
    
    public void setR1HdrDd(int r1HdrDd) {
        this.r1HdrDd = r1HdrDd;
    }

    public String getFiller3359() {
        return this.filler3359;
    }
    
    public void setFiller3359(String filler3359) {
        this.filler3359 = filler3359;
    }

    public String getFiller3360() {
        return this.filler3360;
    }
    
    public void setFiller3360(String filler3360) {
        this.filler3360 = filler3360;
    }

    public String getFiller3361() {
        return this.filler3361;
    }
    
    public void setFiller3361(String filler3361) {
        this.filler3361 = filler3361;
    }

    public String getFiller3362() {
        return this.filler3362;
    }
    
    public void setFiller3362(String filler3362) {
        this.filler3362 = filler3362;
    }

    public String getFiller3363() {
        return this.filler3363;
    }
    
    public void setFiller3363(String filler3363) {
        this.filler3363 = filler3363;
    }

    public String getR1HdrPageCount() {
        return this.r1HdrPageCount;
    }
    
    public void setR1HdrPageCount(String r1HdrPageCount) {
        this.r1HdrPageCount = r1HdrPageCount;
    }

    public Object getR1PageHeader2() {
        return this.r1PageHeader2;
    }
    
    public void setR1PageHeader2(Object r1PageHeader2) {
        this.r1PageHeader2 = r1PageHeader2;
    }

    public String getFiller3364() {
        return this.filler3364;
    }
    
    public void setFiller3364(String filler3364) {
        this.filler3364 = filler3364;
    }

    public Object getR1ColumnHeader1() {
        return this.r1ColumnHeader1;
    }
    
    public void setR1ColumnHeader1(Object r1ColumnHeader1) {
        this.r1ColumnHeader1 = r1ColumnHeader1;
    }

    public String getFiller3365() {
        return this.filler3365;
    }
    
    public void setFiller3365(String filler3365) {
        this.filler3365 = filler3365;
    }

    public String getFiller3366() {
        return this.filler3366;
    }
    
    public void setFiller3366(String filler3366) {
        this.filler3366 = filler3366;
    }

    public String getFiller3367() {
        return this.filler3367;
    }
    
    public void setFiller3367(String filler3367) {
        this.filler3367 = filler3367;
    }

    public String getFiller3368() {
        return this.filler3368;
    }
    
    public void setFiller3368(String filler3368) {
        this.filler3368 = filler3368;
    }

    public String getFiller3369() {
        return this.filler3369;
    }
    
    public void setFiller3369(String filler3369) {
        this.filler3369 = filler3369;
    }

    public String getFiller3370() {
        return this.filler3370;
    }
    
    public void setFiller3370(String filler3370) {
        this.filler3370 = filler3370;
    }

    public String getFiller3371() {
        return this.filler3371;
    }
    
    public void setFiller3371(String filler3371) {
        this.filler3371 = filler3371;
    }

    public String getFiller3372() {
        return this.filler3372;
    }
    
    public void setFiller3372(String filler3372) {
        this.filler3372 = filler3372;
    }

    public String getFiller3373() {
        return this.filler3373;
    }
    
    public void setFiller3373(String filler3373) {
        this.filler3373 = filler3373;
    }

    public String getFiller3374() {
        return this.filler3374;
    }
    
    public void setFiller3374(String filler3374) {
        this.filler3374 = filler3374;
    }

    public String getFiller3375() {
        return this.filler3375;
    }
    
    public void setFiller3375(String filler3375) {
        this.filler3375 = filler3375;
    }

    public String getFiller3376() {
        return this.filler3376;
    }
    
    public void setFiller3376(String filler3376) {
        this.filler3376 = filler3376;
    }

    public String getFiller3377() {
        return this.filler3377;
    }
    
    public void setFiller3377(String filler3377) {
        this.filler3377 = filler3377;
    }

    public String getFiller3378() {
        return this.filler3378;
    }
    
    public void setFiller3378(String filler3378) {
        this.filler3378 = filler3378;
    }

    public String getFiller3379() {
        return this.filler3379;
    }
    
    public void setFiller3379(String filler3379) {
        this.filler3379 = filler3379;
    }

    public String getFiller3380() {
        return this.filler3380;
    }
    
    public void setFiller3380(String filler3380) {
        this.filler3380 = filler3380;
    }

    public String getFiller3381() {
        return this.filler3381;
    }
    
    public void setFiller3381(String filler3381) {
        this.filler3381 = filler3381;
    }

    public String getFiller3382() {
        return this.filler3382;
    }
    
    public void setFiller3382(String filler3382) {
        this.filler3382 = filler3382;
    }

    public Object getR1ColumnHeader2() {
        return this.r1ColumnHeader2;
    }
    
    public void setR1ColumnHeader2(Object r1ColumnHeader2) {
        this.r1ColumnHeader2 = r1ColumnHeader2;
    }

    public String getFiller3383() {
        return this.filler3383;
    }
    
    public void setFiller3383(String filler3383) {
        this.filler3383 = filler3383;
    }

    public String getFiller3384() {
        return this.filler3384;
    }
    
    public void setFiller3384(String filler3384) {
        this.filler3384 = filler3384;
    }

    public String getFiller3385() {
        return this.filler3385;
    }
    
    public void setFiller3385(String filler3385) {
        this.filler3385 = filler3385;
    }

    public String getFiller3386() {
        return this.filler3386;
    }
    
    public void setFiller3386(String filler3386) {
        this.filler3386 = filler3386;
    }

    public String getFiller3387() {
        return this.filler3387;
    }
    
    public void setFiller3387(String filler3387) {
        this.filler3387 = filler3387;
    }

    public String getFiller3388() {
        return this.filler3388;
    }
    
    public void setFiller3388(String filler3388) {
        this.filler3388 = filler3388;
    }

    public String getFiller3389() {
        return this.filler3389;
    }
    
    public void setFiller3389(String filler3389) {
        this.filler3389 = filler3389;
    }

    public String getFiller3390() {
        return this.filler3390;
    }
    
    public void setFiller3390(String filler3390) {
        this.filler3390 = filler3390;
    }

    public String getFiller3391() {
        return this.filler3391;
    }
    
    public void setFiller3391(String filler3391) {
        this.filler3391 = filler3391;
    }

    public String getFiller3392() {
        return this.filler3392;
    }
    
    public void setFiller3392(String filler3392) {
        this.filler3392 = filler3392;
    }

    public String getFiller3393() {
        return this.filler3393;
    }
    
    public void setFiller3393(String filler3393) {
        this.filler3393 = filler3393;
    }

    public String getFiller3394() {
        return this.filler3394;
    }
    
    public void setFiller3394(String filler3394) {
        this.filler3394 = filler3394;
    }

    public String getFiller3395() {
        return this.filler3395;
    }
    
    public void setFiller3395(String filler3395) {
        this.filler3395 = filler3395;
    }

    public String getFiller3396() {
        return this.filler3396;
    }
    
    public void setFiller3396(String filler3396) {
        this.filler3396 = filler3396;
    }

    public String getFiller3397() {
        return this.filler3397;
    }
    
    public void setFiller3397(String filler3397) {
        this.filler3397 = filler3397;
    }

    public String getFiller3398() {
        return this.filler3398;
    }
    
    public void setFiller3398(String filler3398) {
        this.filler3398 = filler3398;
    }

    public String getFiller3399() {
        return this.filler3399;
    }
    
    public void setFiller3399(String filler3399) {
        this.filler3399 = filler3399;
    }

    public String getFiller3400() {
        return this.filler3400;
    }
    
    public void setFiller3400(String filler3400) {
        this.filler3400 = filler3400;
    }

    public String getFiller3401() {
        return this.filler3401;
    }
    
    public void setFiller3401(String filler3401) {
        this.filler3401 = filler3401;
    }

    public Object getR1ColumnHeader3() {
        return this.r1ColumnHeader3;
    }
    
    public void setR1ColumnHeader3(Object r1ColumnHeader3) {
        this.r1ColumnHeader3 = r1ColumnHeader3;
    }

    public String getFiller3402() {
        return this.filler3402;
    }
    
    public void setFiller3402(String filler3402) {
        this.filler3402 = filler3402;
    }

    public String getFiller3403() {
        return this.filler3403;
    }
    
    public void setFiller3403(String filler3403) {
        this.filler3403 = filler3403;
    }

    public String getFiller3404() {
        return this.filler3404;
    }
    
    public void setFiller3404(String filler3404) {
        this.filler3404 = filler3404;
    }

    public String getFiller3405() {
        return this.filler3405;
    }
    
    public void setFiller3405(String filler3405) {
        this.filler3405 = filler3405;
    }

    public String getFiller3406() {
        return this.filler3406;
    }
    
    public void setFiller3406(String filler3406) {
        this.filler3406 = filler3406;
    }

    public String getFiller3407() {
        return this.filler3407;
    }
    
    public void setFiller3407(String filler3407) {
        this.filler3407 = filler3407;
    }

    public String getFiller3408() {
        return this.filler3408;
    }
    
    public void setFiller3408(String filler3408) {
        this.filler3408 = filler3408;
    }

    public String getFiller3409() {
        return this.filler3409;
    }
    
    public void setFiller3409(String filler3409) {
        this.filler3409 = filler3409;
    }

    public String getFiller3410() {
        return this.filler3410;
    }
    
    public void setFiller3410(String filler3410) {
        this.filler3410 = filler3410;
    }

    public String getFiller3411() {
        return this.filler3411;
    }
    
    public void setFiller3411(String filler3411) {
        this.filler3411 = filler3411;
    }

    public String getFiller3412() {
        return this.filler3412;
    }
    
    public void setFiller3412(String filler3412) {
        this.filler3412 = filler3412;
    }

    public String getFiller3413() {
        return this.filler3413;
    }
    
    public void setFiller3413(String filler3413) {
        this.filler3413 = filler3413;
    }

    public String getFiller3414() {
        return this.filler3414;
    }
    
    public void setFiller3414(String filler3414) {
        this.filler3414 = filler3414;
    }

    public String getFiller3415() {
        return this.filler3415;
    }
    
    public void setFiller3415(String filler3415) {
        this.filler3415 = filler3415;
    }

    public String getFiller3416() {
        return this.filler3416;
    }
    
    public void setFiller3416(String filler3416) {
        this.filler3416 = filler3416;
    }

    public String getFiller3417() {
        return this.filler3417;
    }
    
    public void setFiller3417(String filler3417) {
        this.filler3417 = filler3417;
    }

    public String getFiller3418() {
        return this.filler3418;
    }
    
    public void setFiller3418(String filler3418) {
        this.filler3418 = filler3418;
    }

    public String getFiller3419() {
        return this.filler3419;
    }
    
    public void setFiller3419(String filler3419) {
        this.filler3419 = filler3419;
    }

    public String getFiller3420() {
        return this.filler3420;
    }
    
    public void setFiller3420(String filler3420) {
        this.filler3420 = filler3420;
    }

    public Object getR1DetailLine() {
        return this.r1DetailLine;
    }
    
    public void setR1DetailLine(Object r1DetailLine) {
        this.r1DetailLine = r1DetailLine;
    }

    public String getR1PolicyType() {
        return this.r1PolicyType;
    }
    
    public void setR1PolicyType(String r1PolicyType) {
        this.r1PolicyType = r1PolicyType;
    }

    public String getFiller3421() {
        return this.filler3421;
    }
    
    public void setFiller3421(String filler3421) {
        this.filler3421 = filler3421;
    }

    public String getR1InsuredPolicyNo() {
        return this.r1InsuredPolicyNo;
    }
    
    public void setR1InsuredPolicyNo(String r1InsuredPolicyNo) {
        this.r1InsuredPolicyNo = r1InsuredPolicyNo;
    }

    public String getFiller3422() {
        return this.filler3422;
    }
    
    public void setFiller3422(String filler3422) {
        this.filler3422 = filler3422;
    }

    public String getR1InsuredFirstName() {
        return this.r1InsuredFirstName;
    }
    
    public void setR1InsuredFirstName(String r1InsuredFirstName) {
        this.r1InsuredFirstName = r1InsuredFirstName;
    }

    public String getFiller3423() {
        return this.filler3423;
    }
    
    public void setFiller3423(String filler3423) {
        this.filler3423 = filler3423;
    }

    public String getR1InsuredLastName() {
        return this.r1InsuredLastName;
    }
    
    public void setR1InsuredLastName(String r1InsuredLastName) {
        this.r1InsuredLastName = r1InsuredLastName;
    }

    public String getFiller3424() {
        return this.filler3424;
    }
    
    public void setFiller3424(String filler3424) {
        this.filler3424 = filler3424;
    }

    public String getR1PolicyBenefitDateNum() {
        return this.r1PolicyBenefitDateNum;
    }
    
    public void setR1PolicyBenefitDateNum(String r1PolicyBenefitDateNum) {
        this.r1PolicyBenefitDateNum = r1PolicyBenefitDateNum;
    }

    public String getFiller3425() {
        return this.filler3425;
    }
    
    public void setFiller3425(String filler3425) {
        this.filler3425 = filler3425;
    }

    public String getR1PolicyDeductibleMet() {
        return this.r1PolicyDeductibleMet;
    }
    
    public void setR1PolicyDeductibleMet(String r1PolicyDeductibleMet) {
        this.r1PolicyDeductibleMet = r1PolicyDeductibleMet;
    }

    public String getFiller3426() {
        return this.filler3426;
    }
    
    public void setFiller3426(String filler3426) {
        this.filler3426 = filler3426;
    }

    public String getR1PolicyCopayAmount() {
        return this.r1PolicyCopayAmount;
    }
    
    public void setR1PolicyCopayAmount(String r1PolicyCopayAmount) {
        this.r1PolicyCopayAmount = r1PolicyCopayAmount;
    }

    public String getFiller3427() {
        return this.filler3427;
    }
    
    public void setFiller3427(String filler3427) {
        this.filler3427 = filler3427;
    }

    public String getR1DeductibleAmount() {
        return this.r1DeductibleAmount;
    }
    
    public void setR1DeductibleAmount(String r1DeductibleAmount) {
        this.r1DeductibleAmount = r1DeductibleAmount;
    }

    public String getFiller3428() {
        return this.filler3428;
    }
    
    public void setFiller3428(String filler3428) {
        this.filler3428 = filler3428;
    }

    public String getR1ClaimAmount() {
        return this.r1ClaimAmount;
    }
    
    public void setR1ClaimAmount(String r1ClaimAmount) {
        this.r1ClaimAmount = r1ClaimAmount;
    }

    public String getFiller3429() {
        return this.filler3429;
    }
    
    public void setFiller3429(String filler3429) {
        this.filler3429 = filler3429;
    }

    public String getR1ClaimAmountPaid() {
        return this.r1ClaimAmountPaid;
    }
    
    public void setR1ClaimAmountPaid(String r1ClaimAmountPaid) {
        this.r1ClaimAmountPaid = r1ClaimAmountPaid;
    }

    public Object getR1Footer1() {
        return this.r1Footer1;
    }
    
    public void setR1Footer1(Object r1Footer1) {
        this.r1Footer1 = r1Footer1;
    }

    public String getFiller3430() {
        return this.filler3430;
    }
    
    public void setFiller3430(String filler3430) {
        this.filler3430 = filler3430;
    }

    public String getFiller3431() {
        return this.filler3431;
    }
    
    public void setFiller3431(String filler3431) {
        this.filler3431 = filler3431;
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

    public String getFiller3432() {
        return this.filler3432;
    }
    
    public void setFiller3432(String filler3432) {
        this.filler3432 = filler3432;
    }

    public String getFiller3433() {
        return this.filler3433;
    }
    
    public void setFiller3433(String filler3433) {
        this.filler3433 = filler3433;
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

    public String getFiller3434() {
        return this.filler3434;
    }
    
    public void setFiller3434(String filler3434) {
        this.filler3434 = filler3434;
    }

    public String getFiller3435() {
        return this.filler3435;
    }
    
    public void setFiller3435(String filler3435) {
        this.filler3435 = filler3435;
    }

    public String getR1TotalInvalidRecords() {
        return this.r1TotalInvalidRecords;
    }
    
    public void setR1TotalInvalidRecords(String r1TotalInvalidRecords) {
        this.r1TotalInvalidRecords = r1TotalInvalidRecords;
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

    public Object getWsClaimFlags() {
        return this.wsClaimFlags;
    }
    
    public void setWsClaimFlags(Object wsClaimFlags) {
        this.wsClaimFlags = wsClaimFlags;
    }

    public String getWsValidClaimFlag() {
        return this.wsValidClaimFlag;
    }
    
    public void setWsValidClaimFlag(String wsValidClaimFlag) {
        this.wsValidClaimFlag = wsValidClaimFlag;
    }

    public Object getWsValidClaim() {
        return this.wsValidClaim;
    }
    
    public void setWsValidClaim(Object wsValidClaim) {
        this.wsValidClaim = wsValidClaim;
    }

    public Object getWsInvalidClaim() {
        return this.wsInvalidClaim;
    }
    
    public void setWsInvalidClaim(Object wsInvalidClaim) {
        this.wsInvalidClaim = wsInvalidClaim;
    }

    public Object getWsClaimCounters() {
        return this.wsClaimCounters;
    }
    
    public void setWsClaimCounters(Object wsClaimCounters) {
        this.wsClaimCounters = wsClaimCounters;
    }

    public BigDecimal getWsClaimDeductibleAmt() {
        return this.wsClaimDeductibleAmt;
    }
    
    public void setWsClaimDeductibleAmt(BigDecimal wsClaimDeductibleAmt) {
        this.wsClaimDeductibleAmt = wsClaimDeductibleAmt;
    }

    public BigDecimal getWsClaimCopayAmt() {
        return this.wsClaimCopayAmt;
    }
    
    public void setWsClaimCopayAmt(BigDecimal wsClaimCopayAmt) {
        this.wsClaimCopayAmt = wsClaimCopayAmt;
    }

    public BigDecimal getWsClaimPaidAmt() {
        return this.wsClaimPaidAmt;
    }
    
    public void setWsClaimPaidAmt(BigDecimal wsClaimPaidAmt) {
        this.wsClaimPaidAmt = wsClaimPaidAmt;
    }

    public int getWsClaimValidClaims() {
        return this.wsClaimValidClaims;
    }
    
    public void setWsClaimValidClaims(int wsClaimValidClaims) {
        this.wsClaimValidClaims = wsClaimValidClaims;
    }

    public int getWsClaimInvalidClaims() {
        return this.wsClaimInvalidClaims;
    }
    
    public void setWsClaimInvalidClaims(int wsClaimInvalidClaims) {
        this.wsClaimInvalidClaims = wsClaimInvalidClaims;
    }

}