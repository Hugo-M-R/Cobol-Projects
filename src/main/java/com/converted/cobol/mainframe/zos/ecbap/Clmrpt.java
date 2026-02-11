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
 * @since 2026-02-11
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
    private String filler598;
    /** Origem COBOL: R1-HDR-DATE */
    private Object r1HdrDate;
    /** Origem COBOL: R1-HDR-YY
    PIC: 9(4) */
    private int r1HdrYy;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(1) */
    private String filler599;
    /** Origem COBOL: R1-HDR-MM
    PIC: 9(2) */
    private int r1HdrMm;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(1) */
    private String filler600;
    /** Origem COBOL: R1-HDR-DD
    PIC: 9(2) */
    private int r1HdrDd;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(021) */
    private String filler601;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(034) */
    private String filler602;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(049) */
    private String filler603;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(005) */
    private String filler604;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(001) */
    private String filler605;
    /** Origem COBOL: R1-HDR-Page-Count
    PIC: ZZ9 */
    private String r1HdrPageCount;
    /** Origem COBOL: R1-Page-Header2 */
    private Object r1PageHeader2;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(040) */
    private String filler606;
    /** Origem COBOL: R1-Column-Header1 */
    private Object r1ColumnHeader1;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(026) */
    private String filler607;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(006) */
    private String filler608;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(003) */
    private String filler609;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(005) */
    private String filler610;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(006) */
    private String filler611;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(004) */
    private String filler612;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(014) */
    private String filler613;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(005) */
    private String filler614;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(004) */
    private String filler615;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(005) */
    private String filler616;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(005) */
    private String filler617;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(006) */
    private String filler618;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(002) */
    private String filler619;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(005) */
    private String filler620;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(012) */
    private String filler621;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(005) */
    private String filler622;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(011) */
    private String filler623;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(005) */
    private String filler624;
    /** Origem COBOL: R1-Column-Header2 */
    private Object r1ColumnHeader2;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(011) */
    private String filler625;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(015) */
    private String filler626;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(006) */
    private String filler627;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(003) */
    private String filler628;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(004) */
    private String filler629;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(007) */
    private String filler630;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(004) */
    private String filler631;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(015) */
    private String filler632;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(004) */
    private String filler633;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(005) */
    private String filler634;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(003) */
    private String filler635;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(006) */
    private String filler636;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(007) */
    private String filler637;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(001) */
    private String filler638;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(006) */
    private String filler639;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(010) */
    private String filler640;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(006) */
    private String filler641;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(012) */
    private String filler642;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(004) */
    private String filler643;
    /** Origem COBOL: R1-Column-Header3 */
    private Object r1ColumnHeader3;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(023) */
    private String filler644;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(001) */
    private String filler645;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(010) */
    private String filler646;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(001) */
    private String filler647;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(010) */
    private String filler648;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(001) */
    private String filler649;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(015) */
    private String filler650;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(001) */
    private String filler651;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(010) */
    private String filler652;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(001) */
    private String filler653;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(005) */
    private String filler654;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(001) */
    private String filler655;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(011) */
    private String filler656;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(001) */
    private String filler657;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(006) */
    private String filler658;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(001) */
    private String filler659;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(015) */
    private String filler660;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(001) */
    private String filler661;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(015) */
    private String filler662;
    /** Origem COBOL: R1-Detail-Line */
    private Object r1DetailLine;
    /** Origem COBOL: R1-Policy-Type
    PIC: X(23) */
    private String r1PolicyType;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(001) */
    private String filler663;
    /** Origem COBOL: R1-Insured-Policy-No
    PIC: XXXXXXXXX */
    private String r1InsuredPolicyNo;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(002) */
    private String filler664;
    /** Origem COBOL: R1-Insured-First-Name
    PIC: X(10) */
    private String r1InsuredFirstName;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(001) */
    private String filler665;
    /** Origem COBOL: R1-Insured-Last-Name
    PIC: X(15) */
    private String r1InsuredLastName;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(001) */
    private String filler666;
    /** Origem COBOL: R1-Policy-Benefit-Date-Num
    PIC: XXXX/XX/XX */
    private String r1PolicyBenefitDateNum;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(003) */
    private String filler667;
    /** Origem COBOL: R1-Policy-Deductible-Met
    PIC: X */
    private String r1PolicyDeductibleMet;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(003) */
    private String filler668;
    /** Origem COBOL: R1-Policy-Copay-Amount
    PIC: $$$$,$$9 */
    private String r1PolicyCopayAmount;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(002) */
    private String filler669;
    /** Origem COBOL: R1-Deductible-Amount
    PIC: $$$$ */
    private String r1DeductibleAmount;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(004) */
    private String filler670;
    /** Origem COBOL: R1-Claim-Amount
    PIC: $$,$$$,$$9 */
    private String r1ClaimAmount;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(003) */
    private String filler671;
    /** Origem COBOL: R1-Claim-Amount-Paid
    PIC: $$,$$$,$$9 */
    private String r1ClaimAmountPaid;
    /** Origem COBOL: R1-Footer1 */
    private Object r1Footer1;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(036) */
    private String filler672;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X */
    private String filler673;
    /** Origem COBOL: R1-Total-Recs-Read
    PIC: ZZ9 */
    private String r1TotalRecsRead;
    /** Origem COBOL: R1-Footer2 */
    private Object r1Footer2;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(036) */
    private String filler674;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X */
    private String filler675;
    /** Origem COBOL: R1-Total-Valid-Records
    PIC: ZZ9 */
    private String r1TotalValidRecords;
    /** Origem COBOL: R1-Footer3 */
    private Object r1Footer3;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(036) */
    private String filler676;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X */
    private String filler677;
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
        this.filler598 = "Date:";
        this.filler599 = "-";
        this.filler600 = "-";
        this.filler601 = "";
        this.filler603 = "";
        this.filler604 = "Page:";
        this.filler605 = "";
        this.filler607 = "";
        this.filler608 = "Policy";
        this.filler609 = "";
        this.filler610 = "First";
        this.filler611 = "";
        this.filler612 = "Last";
        this.filler613 = "";
        this.filler614 = "Renew";
        this.filler615 = "";
        this.filler616 = "Deduc";
        this.filler617 = "";
        this.filler618 = "Co-Pay";
        this.filler619 = "";
        this.filler620 = "Deduc";
        this.filler621 = "";
        this.filler622 = "Claim";
        this.filler623 = "";
        this.filler624 = "Claim";
        this.filler625 = "Policy";
        this.filler626 = "";
        this.filler627 = "Number";
        this.filler628 = "";
        this.filler629 = "Name";
        this.filler630 = "";
        this.filler631 = "Name";
        this.filler632 = "";
        this.filler633 = "Date";
        this.filler634 = "";
        this.filler635 = "Met";
        this.filler636 = "";
        this.filler637 = "Amount";
        this.filler638 = "";
        this.filler639 = "Amount";
        this.filler640 = "";
        this.filler641 = "Amount";
        this.filler642 = "";
        this.filler643 = "Paid";
        this.filler644 = "ALL "-"";
        this.filler645 = "ALL";
        this.filler646 = "ALL "-"";
        this.filler647 = "ALL";
        this.filler648 = "ALL "-"";
        this.filler649 = "ALL";
        this.filler650 = "ALL "-"";
        this.filler651 = "ALL";
        this.filler652 = "ALL "-"";
        this.filler653 = "ALL";
        this.filler654 = "ALL "-"";
        this.filler655 = "ALL";
        this.filler656 = "ALL "-"";
        this.filler657 = "ALL";
        this.filler658 = "ALL "-"";
        this.filler659 = "ALL";
        this.filler660 = "ALL "-"";
        this.filler661 = "ALL";
        this.filler662 = "ALL "-"";
        this.filler663 = "ALL";
        this.filler664 = "ALL";
        this.filler665 = "ALL";
        this.filler666 = "ALL";
        this.filler667 = "ALL";
        this.filler668 = "ALL";
        this.filler669 = "ALL";
        this.filler670 = "ALL";
        this.filler671 = "ALL";
        this.filler673 = "";
        this.filler675 = "";
        this.filler677 = "";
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
            // TODO: As variáveis 'wsClaimDeductibleAmt' e 'policyAmount' não foram definidas na lista de variáveis da classe.
            // Assumindo que ambas são membros da classe do tipo BigDecimal.
            // Se 'policyAmount' for de outro tipo (ex: double, String), deve ser convertido para BigDecimal primeiro.
            
            // A cláusula ROUNDED do COBOL geralmente corresponde a RoundingMode.HALF_UP.
            // TODO: Confirme a escala (número de casas decimais) necessária para o arredondamento.
            // Usando 2 como padrão para valores monetários.
            int scale = 2;
            
            // COMPUTE WS-Claim-Deductible-Amt ROUNDED = Policy-Amount * .002
            wsClaimDeductibleAmt = policyAmount.multiply(new BigDecimal("0.002"))
                                               .setScale(scale, RoundingMode.HALF_UP);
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
        // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: 5100-Read-INSClaim
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                // READ INSCLAIM
        try {
            String insclaimRecordLine = insclaimReader.readLine();
            if (insclaimRecordLine == null) {
                insclaimStatus = "10"; // End of file
                insclaimEof = true;
                // AT END
            } else {
                insclaimStatus = "00";
                insclaimRecord = insclaimRecordLine;
            }
        } catch (IOException e) {
            insclaimStatus = "30";
            throw new RuntimeException("Erro ao ler arquivo: " + e.getMessage());
        }
                wsInsclaimEof = true;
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

    public String getFiller598() {
        return this.filler598;
    }
    
    public void setFiller598(String filler598) {
        this.filler598 = filler598;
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

    public String getFiller599() {
        return this.filler599;
    }
    
    public void setFiller599(String filler599) {
        this.filler599 = filler599;
    }

    public int getR1HdrMm() {
        return this.r1HdrMm;
    }
    
    public void setR1HdrMm(int r1HdrMm) {
        this.r1HdrMm = r1HdrMm;
    }

    public String getFiller600() {
        return this.filler600;
    }
    
    public void setFiller600(String filler600) {
        this.filler600 = filler600;
    }

    public int getR1HdrDd() {
        return this.r1HdrDd;
    }
    
    public void setR1HdrDd(int r1HdrDd) {
        this.r1HdrDd = r1HdrDd;
    }

    public String getFiller601() {
        return this.filler601;
    }
    
    public void setFiller601(String filler601) {
        this.filler601 = filler601;
    }

    public String getFiller602() {
        return this.filler602;
    }
    
    public void setFiller602(String filler602) {
        this.filler602 = filler602;
    }

    public String getFiller603() {
        return this.filler603;
    }
    
    public void setFiller603(String filler603) {
        this.filler603 = filler603;
    }

    public String getFiller604() {
        return this.filler604;
    }
    
    public void setFiller604(String filler604) {
        this.filler604 = filler604;
    }

    public String getFiller605() {
        return this.filler605;
    }
    
    public void setFiller605(String filler605) {
        this.filler605 = filler605;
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

    public String getFiller606() {
        return this.filler606;
    }
    
    public void setFiller606(String filler606) {
        this.filler606 = filler606;
    }

    public Object getR1ColumnHeader1() {
        return this.r1ColumnHeader1;
    }
    
    public void setR1ColumnHeader1(Object r1ColumnHeader1) {
        this.r1ColumnHeader1 = r1ColumnHeader1;
    }

    public String getFiller607() {
        return this.filler607;
    }
    
    public void setFiller607(String filler607) {
        this.filler607 = filler607;
    }

    public String getFiller608() {
        return this.filler608;
    }
    
    public void setFiller608(String filler608) {
        this.filler608 = filler608;
    }

    public String getFiller609() {
        return this.filler609;
    }
    
    public void setFiller609(String filler609) {
        this.filler609 = filler609;
    }

    public String getFiller610() {
        return this.filler610;
    }
    
    public void setFiller610(String filler610) {
        this.filler610 = filler610;
    }

    public String getFiller611() {
        return this.filler611;
    }
    
    public void setFiller611(String filler611) {
        this.filler611 = filler611;
    }

    public String getFiller612() {
        return this.filler612;
    }
    
    public void setFiller612(String filler612) {
        this.filler612 = filler612;
    }

    public String getFiller613() {
        return this.filler613;
    }
    
    public void setFiller613(String filler613) {
        this.filler613 = filler613;
    }

    public String getFiller614() {
        return this.filler614;
    }
    
    public void setFiller614(String filler614) {
        this.filler614 = filler614;
    }

    public String getFiller615() {
        return this.filler615;
    }
    
    public void setFiller615(String filler615) {
        this.filler615 = filler615;
    }

    public String getFiller616() {
        return this.filler616;
    }
    
    public void setFiller616(String filler616) {
        this.filler616 = filler616;
    }

    public String getFiller617() {
        return this.filler617;
    }
    
    public void setFiller617(String filler617) {
        this.filler617 = filler617;
    }

    public String getFiller618() {
        return this.filler618;
    }
    
    public void setFiller618(String filler618) {
        this.filler618 = filler618;
    }

    public String getFiller619() {
        return this.filler619;
    }
    
    public void setFiller619(String filler619) {
        this.filler619 = filler619;
    }

    public String getFiller620() {
        return this.filler620;
    }
    
    public void setFiller620(String filler620) {
        this.filler620 = filler620;
    }

    public String getFiller621() {
        return this.filler621;
    }
    
    public void setFiller621(String filler621) {
        this.filler621 = filler621;
    }

    public String getFiller622() {
        return this.filler622;
    }
    
    public void setFiller622(String filler622) {
        this.filler622 = filler622;
    }

    public String getFiller623() {
        return this.filler623;
    }
    
    public void setFiller623(String filler623) {
        this.filler623 = filler623;
    }

    public String getFiller624() {
        return this.filler624;
    }
    
    public void setFiller624(String filler624) {
        this.filler624 = filler624;
    }

    public Object getR1ColumnHeader2() {
        return this.r1ColumnHeader2;
    }
    
    public void setR1ColumnHeader2(Object r1ColumnHeader2) {
        this.r1ColumnHeader2 = r1ColumnHeader2;
    }

    public String getFiller625() {
        return this.filler625;
    }
    
    public void setFiller625(String filler625) {
        this.filler625 = filler625;
    }

    public String getFiller626() {
        return this.filler626;
    }
    
    public void setFiller626(String filler626) {
        this.filler626 = filler626;
    }

    public String getFiller627() {
        return this.filler627;
    }
    
    public void setFiller627(String filler627) {
        this.filler627 = filler627;
    }

    public String getFiller628() {
        return this.filler628;
    }
    
    public void setFiller628(String filler628) {
        this.filler628 = filler628;
    }

    public String getFiller629() {
        return this.filler629;
    }
    
    public void setFiller629(String filler629) {
        this.filler629 = filler629;
    }

    public String getFiller630() {
        return this.filler630;
    }
    
    public void setFiller630(String filler630) {
        this.filler630 = filler630;
    }

    public String getFiller631() {
        return this.filler631;
    }
    
    public void setFiller631(String filler631) {
        this.filler631 = filler631;
    }

    public String getFiller632() {
        return this.filler632;
    }
    
    public void setFiller632(String filler632) {
        this.filler632 = filler632;
    }

    public String getFiller633() {
        return this.filler633;
    }
    
    public void setFiller633(String filler633) {
        this.filler633 = filler633;
    }

    public String getFiller634() {
        return this.filler634;
    }
    
    public void setFiller634(String filler634) {
        this.filler634 = filler634;
    }

    public String getFiller635() {
        return this.filler635;
    }
    
    public void setFiller635(String filler635) {
        this.filler635 = filler635;
    }

    public String getFiller636() {
        return this.filler636;
    }
    
    public void setFiller636(String filler636) {
        this.filler636 = filler636;
    }

    public String getFiller637() {
        return this.filler637;
    }
    
    public void setFiller637(String filler637) {
        this.filler637 = filler637;
    }

    public String getFiller638() {
        return this.filler638;
    }
    
    public void setFiller638(String filler638) {
        this.filler638 = filler638;
    }

    public String getFiller639() {
        return this.filler639;
    }
    
    public void setFiller639(String filler639) {
        this.filler639 = filler639;
    }

    public String getFiller640() {
        return this.filler640;
    }
    
    public void setFiller640(String filler640) {
        this.filler640 = filler640;
    }

    public String getFiller641() {
        return this.filler641;
    }
    
    public void setFiller641(String filler641) {
        this.filler641 = filler641;
    }

    public String getFiller642() {
        return this.filler642;
    }
    
    public void setFiller642(String filler642) {
        this.filler642 = filler642;
    }

    public String getFiller643() {
        return this.filler643;
    }
    
    public void setFiller643(String filler643) {
        this.filler643 = filler643;
    }

    public Object getR1ColumnHeader3() {
        return this.r1ColumnHeader3;
    }
    
    public void setR1ColumnHeader3(Object r1ColumnHeader3) {
        this.r1ColumnHeader3 = r1ColumnHeader3;
    }

    public String getFiller644() {
        return this.filler644;
    }
    
    public void setFiller644(String filler644) {
        this.filler644 = filler644;
    }

    public String getFiller645() {
        return this.filler645;
    }
    
    public void setFiller645(String filler645) {
        this.filler645 = filler645;
    }

    public String getFiller646() {
        return this.filler646;
    }
    
    public void setFiller646(String filler646) {
        this.filler646 = filler646;
    }

    public String getFiller647() {
        return this.filler647;
    }
    
    public void setFiller647(String filler647) {
        this.filler647 = filler647;
    }

    public String getFiller648() {
        return this.filler648;
    }
    
    public void setFiller648(String filler648) {
        this.filler648 = filler648;
    }

    public String getFiller649() {
        return this.filler649;
    }
    
    public void setFiller649(String filler649) {
        this.filler649 = filler649;
    }

    public String getFiller650() {
        return this.filler650;
    }
    
    public void setFiller650(String filler650) {
        this.filler650 = filler650;
    }

    public String getFiller651() {
        return this.filler651;
    }
    
    public void setFiller651(String filler651) {
        this.filler651 = filler651;
    }

    public String getFiller652() {
        return this.filler652;
    }
    
    public void setFiller652(String filler652) {
        this.filler652 = filler652;
    }

    public String getFiller653() {
        return this.filler653;
    }
    
    public void setFiller653(String filler653) {
        this.filler653 = filler653;
    }

    public String getFiller654() {
        return this.filler654;
    }
    
    public void setFiller654(String filler654) {
        this.filler654 = filler654;
    }

    public String getFiller655() {
        return this.filler655;
    }
    
    public void setFiller655(String filler655) {
        this.filler655 = filler655;
    }

    public String getFiller656() {
        return this.filler656;
    }
    
    public void setFiller656(String filler656) {
        this.filler656 = filler656;
    }

    public String getFiller657() {
        return this.filler657;
    }
    
    public void setFiller657(String filler657) {
        this.filler657 = filler657;
    }

    public String getFiller658() {
        return this.filler658;
    }
    
    public void setFiller658(String filler658) {
        this.filler658 = filler658;
    }

    public String getFiller659() {
        return this.filler659;
    }
    
    public void setFiller659(String filler659) {
        this.filler659 = filler659;
    }

    public String getFiller660() {
        return this.filler660;
    }
    
    public void setFiller660(String filler660) {
        this.filler660 = filler660;
    }

    public String getFiller661() {
        return this.filler661;
    }
    
    public void setFiller661(String filler661) {
        this.filler661 = filler661;
    }

    public String getFiller662() {
        return this.filler662;
    }
    
    public void setFiller662(String filler662) {
        this.filler662 = filler662;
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

    public String getFiller663() {
        return this.filler663;
    }
    
    public void setFiller663(String filler663) {
        this.filler663 = filler663;
    }

    public String getR1InsuredPolicyNo() {
        return this.r1InsuredPolicyNo;
    }
    
    public void setR1InsuredPolicyNo(String r1InsuredPolicyNo) {
        this.r1InsuredPolicyNo = r1InsuredPolicyNo;
    }

    public String getFiller664() {
        return this.filler664;
    }
    
    public void setFiller664(String filler664) {
        this.filler664 = filler664;
    }

    public String getR1InsuredFirstName() {
        return this.r1InsuredFirstName;
    }
    
    public void setR1InsuredFirstName(String r1InsuredFirstName) {
        this.r1InsuredFirstName = r1InsuredFirstName;
    }

    public String getFiller665() {
        return this.filler665;
    }
    
    public void setFiller665(String filler665) {
        this.filler665 = filler665;
    }

    public String getR1InsuredLastName() {
        return this.r1InsuredLastName;
    }
    
    public void setR1InsuredLastName(String r1InsuredLastName) {
        this.r1InsuredLastName = r1InsuredLastName;
    }

    public String getFiller666() {
        return this.filler666;
    }
    
    public void setFiller666(String filler666) {
        this.filler666 = filler666;
    }

    public String getR1PolicyBenefitDateNum() {
        return this.r1PolicyBenefitDateNum;
    }
    
    public void setR1PolicyBenefitDateNum(String r1PolicyBenefitDateNum) {
        this.r1PolicyBenefitDateNum = r1PolicyBenefitDateNum;
    }

    public String getFiller667() {
        return this.filler667;
    }
    
    public void setFiller667(String filler667) {
        this.filler667 = filler667;
    }

    public String getR1PolicyDeductibleMet() {
        return this.r1PolicyDeductibleMet;
    }
    
    public void setR1PolicyDeductibleMet(String r1PolicyDeductibleMet) {
        this.r1PolicyDeductibleMet = r1PolicyDeductibleMet;
    }

    public String getFiller668() {
        return this.filler668;
    }
    
    public void setFiller668(String filler668) {
        this.filler668 = filler668;
    }

    public String getR1PolicyCopayAmount() {
        return this.r1PolicyCopayAmount;
    }
    
    public void setR1PolicyCopayAmount(String r1PolicyCopayAmount) {
        this.r1PolicyCopayAmount = r1PolicyCopayAmount;
    }

    public String getFiller669() {
        return this.filler669;
    }
    
    public void setFiller669(String filler669) {
        this.filler669 = filler669;
    }

    public String getR1DeductibleAmount() {
        return this.r1DeductibleAmount;
    }
    
    public void setR1DeductibleAmount(String r1DeductibleAmount) {
        this.r1DeductibleAmount = r1DeductibleAmount;
    }

    public String getFiller670() {
        return this.filler670;
    }
    
    public void setFiller670(String filler670) {
        this.filler670 = filler670;
    }

    public String getR1ClaimAmount() {
        return this.r1ClaimAmount;
    }
    
    public void setR1ClaimAmount(String r1ClaimAmount) {
        this.r1ClaimAmount = r1ClaimAmount;
    }

    public String getFiller671() {
        return this.filler671;
    }
    
    public void setFiller671(String filler671) {
        this.filler671 = filler671;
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

    public String getFiller672() {
        return this.filler672;
    }
    
    public void setFiller672(String filler672) {
        this.filler672 = filler672;
    }

    public String getFiller673() {
        return this.filler673;
    }
    
    public void setFiller673(String filler673) {
        this.filler673 = filler673;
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

    public String getFiller674() {
        return this.filler674;
    }
    
    public void setFiller674(String filler674) {
        this.filler674 = filler674;
    }

    public String getFiller675() {
        return this.filler675;
    }
    
    public void setFiller675(String filler675) {
        this.filler675 = filler675;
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

    public String getFiller676() {
        return this.filler676;
    }
    
    public void setFiller676(String filler676) {
        this.filler676 = filler676;
    }

    public String getFiller677() {
        return this.filler677;
    }
    
    public void setFiller677(String filler677) {
        this.filler677 = filler677;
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