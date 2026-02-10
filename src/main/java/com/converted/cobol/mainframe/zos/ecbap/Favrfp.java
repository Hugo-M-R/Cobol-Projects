package com.converted.cobol.mainframe.zos.ecbap;

import java.io.IOException;
import java.math.BigDecimal;

/**
 * Classe convertida do programa COBOL: FAVRFP
 * 
 * Arquivo original: WS81D.cbl
 * 
 * ⚠️ Conversão via regras - revisar manualmente
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-10
 */
public class Favrfp {

    // ========== Campos ==========

    /** Origem COBOL: WS-FILE-STATUS */
    private Object wsFileStatus;
    /** Origem COBOL: WS-RFPIN-Status
    PIC: X(2) */
    private String wsRfpinStatus;
    /** Origem COBOL: WS-RFPIN-EOF */
    private Object wsRfpinEof;
    /** Origem COBOL: WS-RFPIN-Okay */
    private Object wsRfpinOkay;
    /** Origem COBOL: WS-Proposal-Status
    PIC: X(2) */
    private String wsProposalStatus;
    /** Origem COBOL: WS-Proposal-EOF */
    private Object wsProposalEof;
    /** Origem COBOL: WS-Proposal-Okay */
    private Object wsProposalOkay;
    /** Origem COBOL: WS-Proprpt-Status
    PIC: X(2) */
    private String wsProprptStatus;
    /** Origem COBOL: WS-Proprpt-EOF */
    private Object wsProprptEof;
    /** Origem COBOL: WS-Proprpt-Okay */
    private Object wsProprptOkay;
    /** Origem COBOL: WS-Counters */
    private Object wsCounters;
    /** Origem COBOL: WS-Fin-1-Record-Cnt
    PIC: 9(4) */
    private int wsFin1RecordCnt;
    /** Origem COBOL: WS-Fout-1-Record-Cnt
    PIC: 9(4) */
    private int wsFout1RecordCnt;
    /** Origem COBOL: WS-Fout-2-Record-Cnt
    PIC: 9(4) */
    private int wsFout2RecordCnt;
    /** Origem COBOL: CURRENT-DATE-AND-TIME */
    private Object currentDateAndTime;
    /** Origem COBOL: CDT-Year
    PIC: 9(4) */
    private int cdtYear;
    /** Origem COBOL: CDT-Month
    PIC: 9(2) */
    private int cdtMonth;
    /** Origem COBOL: CDT-Day
    PIC: 9(2) */
    private int cdtDay;
    /** Origem COBOL: CDT-Hour
    PIC: 9(2) */
    private int cdtHour;
    /** Origem COBOL: CDT-Minutes
    PIC: 9(2) */
    private int cdtMinutes;
    /** Origem COBOL: CDT-Seconds
    PIC: 9(2) */
    private int cdtSeconds;
    /** Origem COBOL: CDT-Hundredths-Of-Secs
    PIC: 9(2) */
    private int cdtHundredthsOfSecs;
    /** Origem COBOL: CDT-GMT-Diff-Hours
    PIC: S9(2) */
    private int cdtGmtDiffHours;
    /** Origem COBOL: CDT-GMT-Diff-Minutes
    PIC: 9(2) */
    private int cdtGmtDiffMinutes;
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
    private String filler1127;
    /** Origem COBOL: R1-HDR-DATE */
    private Object r1HdrDate;
    /** Origem COBOL: R1-HDR-YY
    PIC: 9(4) */
    private int r1HdrYy;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(1) */
    private String filler1128;
    /** Origem COBOL: R1-HDR-MM
    PIC: 9(2) */
    private int r1HdrMm;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(1) */
    private String filler1129;
    /** Origem COBOL: R1-HDR-DD
    PIC: 9(2) */
    private int r1HdrDd;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(021) */
    private String filler1130;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(034) */
    private String filler1131;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(049) */
    private String filler1132;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(005) */
    private String filler1133;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(001) */
    private String filler1134;
    /** Origem COBOL: R1-HDR-Page-Count
    PIC: ZZ9 */
    private String r1HdrPageCount;
    /** Origem COBOL: R1-Column-Header1 */
    private Object r1ColumnHeader1;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(007) */
    private String filler1135;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(002) */
    private String filler1136;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(005) */
    private String filler1137;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(002) */
    private String filler1138;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(010) */
    private String filler1139;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(022) */
    private String filler1140;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(005) */
    private String filler1141;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(019) */
    private String filler1142;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(006) */
    private String filler1143;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(003) */
    private String filler1144;
    /** Origem COBOL: R1-Column-Header2 */
    private Object r1ColumnHeader2;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(006) */
    private String filler1145;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(003) */
    private String filler1146;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(005) */
    private String filler1147;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(002) */
    private String filler1148;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(009) */
    private String filler1149;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(007) */
    private String filler1150;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(010) */
    private String filler1151;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(006) */
    private String filler1152;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(010) */
    private String filler1153;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(003) */
    private String filler1154;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(007) */
    private String filler1155;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(004) */
    private String filler1156;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(007) */
    private String filler1157;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(003) */
    private String filler1158;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(011) */
    private String filler1159;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(002) */
    private String filler1160;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(008) */
    private String filler1161;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(005) */
    private String filler1162;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(003) */
    private String filler1163;
    /** Origem COBOL: R1-Column-Header3 */
    private Object r1ColumnHeader3;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(008) */
    private String filler1164;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(001) */
    private String filler1165;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(006) */
    private String filler1166;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(001) */
    private String filler1167;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(015) */
    private String filler1168;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(001) */
    private String filler1169;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(015) */
    private String filler1170;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(001) */
    private String filler1171;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(012) */
    private String filler1172;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(001) */
    private String filler1173;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(010) */
    private String filler1174;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(001) */
    private String filler1175;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(007) */
    private String filler1176;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(002) */
    private String filler1177;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(012) */
    private String filler1178;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(001) */
    private String filler1179;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(009) */
    private String filler1180;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(001) */
    private String filler1181;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(007) */
    private String filler1182;
    /** Origem COBOL: R1-Detail-Line */
    private Object r1DetailLine;
    /** Origem COBOL: R1-Artist-Acct-No
    PIC: X(008) */
    private String r1ArtistAcctNo;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(001) */
    private String filler1183;
    /** Origem COBOL: R1-Artist-Musical-Genre
    PIC: X(006) */
    private String r1ArtistMusicalGenre;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(001) */
    private String filler1184;
    /** Origem COBOL: R1-Musician-Lname
    PIC: X(015) */
    private String r1MusicianLname;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(001) */
    private String filler1185;
    /** Origem COBOL: R1-Musician-Fname
    PIC: X(015) */
    private String r1MusicianFname;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(001) */
    private String filler1186;
    /** Origem COBOL: R1-Musician-Instrument-Type
    PIC: X(012) */
    private String r1MusicianInstrumentType;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(001) */
    private String filler1187;
    /** Origem COBOL: R1-Instrument-Quality
    PIC: X(012) */
    private String r1InstrumentQuality;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(001) */
    private String filler1188;
    /** Origem COBOL: R1-Ship-To
    PIC: X(003) */
    private String r1ShipTo;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(003) */
    private String filler1189;
    /** Origem COBOL: R1-Cost-Per-Instrument
    PIC: $$,$$$,$$9 */
    private String r1CostPerInstrument;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(001) */
    private String filler1190;
    /** Origem COBOL: R1-Shipping-Cost
    PIC: $$,$$9 */
    private String r1ShippingCost;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(001) */
    private String filler1191;
    /** Origem COBOL: R1-Tax
    PIC: $$$9 */
    private String r1Tax;
    /** Origem COBOL: R1-Footer1 */
    private Object r1Footer1;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(036) */
    private String filler1192;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X */
    private String filler1193;
    /** Origem COBOL: R1-Total-Line-Printed
    PIC: ZZ9 */
    private String r1TotalLinePrinted;
    /** Origem COBOL: EOJ-Display-Messages */
    private Object eojDisplayMessages;
    /** Origem COBOL: EOJ-End-Message
    PIC: X(034) */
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
    /** Origem COBOL: WS-RPF-Price-List */
    private Object wsRpfPriceList;
    /** Origem COBOL: WS-Price-Keyboards
    PIC: 9(5)V99 */
    private BigDecimal wsPriceKeyboards;
    /** Origem COBOL: WS-Price-Vocals
    PIC: 9(5)V99 */
    private BigDecimal wsPriceVocals;
    /** Origem COBOL: WS-Price-Guitar
    PIC: 9(5)V99 */
    private BigDecimal wsPriceGuitar;
    /** Origem COBOL: WS-Price-Bass
    PIC: 9(5)V99 */
    private BigDecimal wsPriceBass;
    /** Origem COBOL: WS-Price-Drums
    PIC: 9(5)V99 */
    private BigDecimal wsPriceDrums;
    /** Origem COBOL: WS-Price-Perc
    PIC: 9(5)V99 */
    private BigDecimal wsPricePerc;
    /** Origem COBOL: WS-STD-Tax-Rate
    PIC: V99 */
    private BigDecimal wsStdTaxRate;
    /** Origem COBOL: WS-Ship-Rate-In
    PIC: V99 */
    private BigDecimal wsShipRateIn;
    /** Origem COBOL: WS-Ship-Rate-Out
    PIC: V99 */
    private BigDecimal wsShipRateOut;
    /** Origem COBOL: WS-Used-Adjustment
    PIC: V99 */
    private BigDecimal wsUsedAdjustment;
    /** Origem COBOL: WS-Prem-Adjustment
    PIC: V99 */
    private BigDecimal wsPremAdjustment;
    /** Origem COBOL: WS-RPF-Storage */
    private Object wsRpfStorage;
    /** Origem COBOL: WS-RFP-P1
    PIC: 9(5)V99 */
    private BigDecimal wsRfpP1;
    /** Origem COBOL: WS-RFP-P2
    PIC: 9(5)V99 */
    private BigDecimal wsRfpP2;
    /** Origem COBOL: WS-RFP-P3
    PIC: 9(5)V99 */
    private BigDecimal wsRfpP3;
    /** Origem COBOL: WS-RFP-Valid-Flag
    PIC: X */
    private String wsRfpValidFlag;
    /** Origem COBOL: WS-RFP-Valid */
    private Object wsRfpValid;
    /** Origem COBOL: WS-RFP-Invalid */
    private Object wsRfpInvalid;
    /** Origem COBOL: WS-RFP-Error-Counters */
    private Object wsRfpErrorCounters;
    /** Origem COBOL: WS-RFP-Err-Account-Number
    PIC: S9(5) */
    private int wsRfpErrAccountNumber;
    /** Origem COBOL: WS-RFP-Err-Genre
    PIC: S9(5) */
    private int wsRfpErrGenre;
    /** Origem COBOL: WS-RFP-Err-Names
    PIC: S9(5) */
    private int wsRfpErrNames;
    /** Origem COBOL: WS-RFP-Err-Instrument-Type
    PIC: S9(5) */
    private int wsRfpErrInstrumentType;
    /** Origem COBOL: WS-RFP-Err-Quality
    PIC: S9(5) */
    private int wsRfpErrQuality;
    /** Origem COBOL: WS-RFP-Err-Budget
    PIC: S9(5) */
    private int wsRfpErrBudget;
    /** Origem COBOL: WS-RFP-Err-Ship-To
    PIC: S9(5) */
    private int wsRfpErrShipTo;

    // ========== Construtor ==========

    public Favrfp() {
        // Inicialização padrão
        this.wsRfpinStatus = "";
        this.wsRfpinEof = 10;
        this.wsRfpinOkay = 00;
        this.wsProposalStatus = "";
        this.wsProposalEof = 10;
        this.wsProposalOkay = 00;
        this.wsProprptStatus = "";
        this.wsProprptEof = 10;
        this.wsProprptOkay = 00;
        this.wsFin1RecordCnt = 0;
        this.wsFout1RecordCnt = 0;
        this.wsFout2RecordCnt = 0;
        this.r1MaxLines = 60;
        this.r1LineCount = 0;
        this.r1LineAdvance = 0;
        this.r1PageCount = 0;
        this.r1LinesWritten = 0;
        this.filler1127 = "Date:";
        this.filler1128 = "-";
        this.filler1129 = "-";
        this.filler1130 = "";
        this.filler1132 = "";
        this.filler1133 = "Page:";
        this.filler1134 = "";
        this.filler1135 = "Account";
        this.filler1136 = "";
        this.filler1137 = "Music";
        this.filler1138 = "";
        this.filler1139 = "Musician's";
        this.filler1140 = "";
        this.filler1141 = "Music";
        this.filler1142 = "";
        this.filler1143 = "In/Out";
        this.filler1144 = "";
        this.filler1145 = "Number";
        this.filler1146 = "";
        this.filler1147 = "Genre";
        this.filler1148 = "";
        this.filler1149 = "Last";
        this.filler1150 = "";
        this.filler1151 = "First";
        this.filler1152 = "";
        this.filler1153 = "Instrument";
        this.filler1154 = "";
        this.filler1155 = "Quality";
        this.filler1156 = "";
        this.filler1157 = "Country";
        this.filler1158 = "";
        this.filler1159 = "Total";
        this.filler1160 = "";
        this.filler1161 = "Shipping";
        this.filler1162 = "";
        this.filler1163 = "Tax";
        this.filler1164 = "ALL "="";
        this.filler1165 = "ALL";
        this.filler1166 = "ALL "="";
        this.filler1167 = "ALL";
        this.filler1168 = "ALL "="";
        this.filler1169 = "ALL";
        this.filler1170 = "ALL "="";
        this.filler1171 = "ALL";
        this.filler1172 = "ALL "="";
        this.filler1173 = "ALL";
        this.filler1174 = "ALL "="";
        this.filler1175 = "ALL";
        this.filler1176 = "ALL "="";
        this.filler1177 = "ALL";
        this.filler1178 = "ALL "="";
        this.filler1179 = "ALL";
        this.filler1180 = "ALL "="";
        this.filler1181 = "ALL";
        this.filler1182 = "ALL "="";
        this.filler1183 = "";
        this.filler1184 = "";
        this.filler1185 = "";
        this.filler1186 = "";
        this.filler1187 = "";
        this.filler1188 = "";
        this.filler1189 = "";
        this.filler1190 = "";
        this.filler1191 = "";
        this.filler1193 = "";
        this.eojPrintMessage = "";
        this.eojPrintNumber = "ZERO";
        this.eojPrintMoney = "ZERO";
        this.wsRfpP1 = BigDecimal.ZERO;
        this.wsRfpP2 = BigDecimal.ZERO;
        this.wsRfpP3 = BigDecimal.ZERO;
        this.wsRfpValid = Y;
        this.wsRfpInvalid = N;
    }

    // ========== Métodos ==========

    /**
     * Origem COBOL: GOBACK
     */
    public void goback() {
        // Convertido via LLM (comandos não suportados: 1)
        {
            // Em COBOL, o parágrafo GOBACK é usado para finalizar o programa,
            // fechar arquivos e exibir estatísticas de execução.
        
            // Exibe as contagens finais de registros processados.
            System.out.println("Total de registros lidos (RFPIN): " + wsFin1RecordCnt);
            System.out.println("Total de registros gravados (PROPOSAL): " + wsFout1RecordCnt);
            System.out.println("Total de registros gravados (PROPRPT): " + wsFout2RecordCnt);
        
            // TODO: A lógica para obter a data/hora atual e preencher as variáveis
            // cdt* deve ser chamada aqui para refletir o tempo de término.
            System.out.printf("Processo finalizado em: %04d-%02d-%02d %02d:%02d%n",
                cdtYear, cdtMonth, cdtDay, cdtHour, cdtMinutes);
        
            // TODO: Implementar a lógica de fechamento para todos os arquivos abertos.
            // Em Java, isso é geralmente tratado com blocos try-with-resources para
            // garantir o fechamento seguro. A falha ao fechar um arquivo deve
            // ser registrada e, se necessário, atualizar as variáveis de status
            // (ex: wsRfpinStatus, wsProposalStatus).
            // Exemplo de fechamento de um arquivo:
            // try {
            //     if (rfpinReader != null) {
            //         rfpinReader.close();
            //         wsRfpinStatus = "00"; // Sucesso
            //     }
            // } catch (IOException e) {
            //     wsRfpinStatus = "91"; // Simula um erro de fechamento
            //     System.err.println("Erro ao fechar o arquivo RFPIN: " + e.getMessage());
            // }
        
            // A instrução GOBACK em COBOL finaliza a execução e retorna o controle.
            // Em um método Java 'void', o retorno é implícito no final do bloco de código.
        }
    }

    /**
     * Origem COBOL: PROPRPT
     */
    public void proprpt() {
        // Convertido via LLM (comandos não suportados: 19)
        {
            // Parágrafo: 1010-Populate-RFP-Price-List
            // TODO: As variáveis de preço e taxa (WS-Price-..., WS-STD-Tax-Rate, etc.)
            // não foram fornecidas na lista de variáveis da classe. Assumindo que são
            // membros da classe ou inicializadas localmente para este processo.
            BigDecimal wsPriceKeyboards = new BigDecimal("3017.89");
            BigDecimal wsPriceVocals = new BigDecimal("599.05");
            BigDecimal wsPriceGuitar = new BigDecimal("2648.99");
            BigDecimal wsPriceBass = new BigDecimal("1876.10");
            BigDecimal wsPriceDrums = new BigDecimal("3087.22");
            BigDecimal wsPricePerc = new BigDecimal("799.99");
        
            BigDecimal wsStdTaxRate = new BigDecimal("0.08");
            BigDecimal wsShipRateIn = new BigDecimal("0.10");
            BigDecimal wsShipRateOut = new BigDecimal("0.20");
            BigDecimal wsUsedAdjustment = new BigDecimal("0.20");
            BigDecimal wsPremAdjustment = new BigDecimal("0.20");
        
            // TODO: Implementar a lógica de 'INITIALIZE WS-RPF-Price-List WS-RPF-Storage'.
            // Ex: wsRpfPriceList = new WsRpfPriceList(); wsRpfStorage = new WsRpfStorage();
        
            // Parágrafo: PROPRPT (continuação)
            // PERFORM 6101-Setup-R1.
            setupR1(); // TODO: Implementar o método privado setupR1().
        
            // PERFORM 6110-Write-R1-Page-Header.
            writeR1PageHeader(); // TODO: Implementar o método privado writeR1PageHeader().
        
            // PERFORM 5100-Read-RFPIN. (Leitura inicial antes do loop)
            readRfpin(); // TODO: Implementar o método privado readRfpin(), que deve atualizar wsRfpinStatus.
        
            // Parágrafo: 2000-Process
            // PERFORM 2100-Create-RFP UNTIL WS-RFPIN-EOF.
            // TODO: A condição de fim de arquivo (EOF) depende da implementação.
            // Assumindo que wsRfpinEof contém o valor de status para EOF (ex: "10").
            while (!wsRfpinEof.equals(wsRfpinStatus)) {
        
                // Parágrafo: 2100-Create-RFP
                // SET WS-RFP-Valid TO TRUE.
                boolean wsRfpValid = true;
        
                // PERFORM 2180-Validate-RFP-Record.
                // TODO: Implementar validateRfpRecord(). Deve retornar false se o registro for inválido.
                wsRfpValid = validateRfpRecord();
        
                if (wsRfpValid) {
                    // TODO: As variáveis wsRfpP1, wsRfpP2, wsRfpP3 não foram fornecidas.
                    // Elas devem ser membros da classe ou retornadas pelos métodos de cálculo.
                    BigDecimal wsRfpP1, wsRfpP2, wsRfpP3;
        
                    // PERFORM 2110-Move-Fixed-Fields
                    moveFixedFields(); // TODO: Implementar o método privado moveFixedFields().
        
                    // PERFORM 2120-Calculate-Inst-Price
                    wsRfpP1 = calculateInstPrice(); // TODO: Implementar calculateInstPrice() para retornar o preço.
        
                    // PERFORM 2130-Calculate-Shipping
                    wsRfpP2 = calculateShipping(); // TODO: Implementar calculateShipping() para retornar o frete.
        
                    // PERFORM 2140-Calculate-Tax
                    wsRfpP3 = calculateTax(); // TODO: Implementar calculateTax() para retornar o imposto.
        
                    // COMPUTE PRP-Cost-Per-Instrument = WS-RFP-P1 + WS-RFP-P2 + WS-RFP-P3
                    BigDecimal prpCostPerInstrument = wsRfpP1.add(wsRfpP2).add(wsRfpP3);
        
                    // TODO: As variáveis de relatório (R1-...) e de proposta (PRP-...) não foram fornecidas.
                    // Devem ser membros da classe ou parte de um objeto de modelo de dados.
                    BigDecimal r1CostPerInstrument = prpCostPerInstrument;
                    BigDecimal prpShippingCost = wsRfpP2;
                    BigDecimal r1ShippingCost = wsRfpP2;
                    BigDecimal prpTax = wsRfpP3;
                    BigDecimal r1Tax = wsRfpP3;
                    int r1LineAdvance = 1;
        
                    // PERFORM 6100-Write-R1
                    writeR1(r1CostPerInstrument, r1ShippingCost, r1Tax, r1LineAdvance); // TODO: Implementar writeR1().
        
                    // PERFORM 6000-Write-Proposal
                    writeProposal(prpCostPerInstrument, prpShippingCost, prpTax); // TODO: Implementar writeProposal().
        
                } else {
                    System.out.println("*** Warning *** Invalid RFP-Record.");
                    System.out.println("* This record was not processed. *");
                    // TODO: A variável RFP-Record não foi fornecida. Implementar um método para obter o registro atual.
                    System.out.println(getCurrentRfpRecordAsString());
                    System.out.println(); // Corresponde a DISPLAY SPACES
                }
        
                // Leitura do próximo registro para continuar ou terminar o loop
                readRfpin();
            }
        }
    }

    /**
     * Origem COBOL: END-IF
     */
    public void endIf() {
        var5100ReadRfpin();
                // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: 2110-Move-Fixed-Fields
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                prpArtistAcctNo = rfpArtistAcctNo;
        r1ArtistAcctNo = rfpArtistAcctNo;
                prpArtistMusicalGenre = rfpArtistMusicalGenre;
        r1ArtistMusicalGenre = rfpArtistMusicalGenre;
                prpMusicianLname = rfpMusicianLname;
        r1MusicianLname = rfpMusicianLname;
                prpMusicianFname = rfpMusicianFname;
        r1MusicianFname = rfpMusicianFname;
                prpMusicianInstrumentType = rfpMusicianInstrumentType;
        r1MusicianInstrumentType = rfpMusicianInstrumentType;
                switch (true) {
                case RFP-Used-Flag:
                prpInstrumentQuality = "USED";
        r1InstrumentQuality = "USED";
                case RFP-New-Flag:
                prpInstrumentQuality = "NEW";
        r1InstrumentQuality = "NEW";
                case RFP-Premium-Flag:
                prpInstrumentQuality = "PREMIUM";
        r1InstrumentQuality = "PREMIUM";
    }

    /**
     * Origem COBOL: END-EVALUATE
     */
    public void endEvaluate() {
        prpShipTo = rfpShipTo;
        r1ShipTo = rfpShipTo;
                // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: 2120-Calculate-Inst-Price
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                switch (rfpMusicianInstrumentType) {
                case 'KEYS':
                switch (true) {
                case RFP-Used-Flag:
                // COMPUTE sem operandos suficientes
                case RFP-Premium-Flag:
                // COMPUTE sem operandos suficientes
                case RFP-New-Flag:
                wsRfpP1 = wsPriceKeyboards;
                }
                case 'VOCALS':
                switch (true) {
                case RFP-Used-Flag:
                // COMPUTE sem operandos suficientes
                case RFP-Premium-Flag:
                // COMPUTE sem operandos suficientes
                case RFP-New-Flag:
                wsRfpP1 = wsPriceVocals;
                }
                case 'GUITAR':
                switch (true) {
                case RFP-Used-Flag:
                // COMPUTE sem operandos suficientes
                case RFP-Premium-Flag:
                // COMPUTE sem operandos suficientes
                case RFP-New-Flag:
                wsRfpP1 = wsPriceGuitar;
                }
                case 'BASS':
                switch (true) {
                case RFP-Used-Flag:
                // COMPUTE sem operandos suficientes
                case RFP-Premium-Flag:
                // COMPUTE sem operandos suficientes
                case RFP-New-Flag:
                wsRfpP1 = wsPriceBass;
                }
                case 'DRUMS':
                switch (true) {
                case RFP-Used-Flag:
                // COMPUTE sem operandos suficientes
                case RFP-Premium-Flag:
                // COMPUTE sem operandos suficientes
                case RFP-New-Flag:
                wsRfpP1 = wsPriceDrums;
                }
                case 'PERC':
                switch (true) {
                case RFP-Used-Flag:
                // COMPUTE sem operandos suficientes
                case RFP-Premium-Flag:
                // COMPUTE sem operandos suficientes
                case RFP-New-Flag:
                wsRfpP1 = wsPricePerc;
                }
                default:
                System.out.println("** ERROR **: 2120-Calculate-Inst-Price");
                System.out.println("RFP-Musician-Instrument-Type is INVALID: " RFP-Musician-Instrument-Type);
    }

    /**
     * Origem COBOL: END-EVALUATE
     */
    public void endEvaluate() {
        // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: 2130-Calculate-Shipping
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                switch (true) {
                case RFP-In-Country:
                // COMPUTE sem operandos suficientes
                case RFP-Out-of-Country:
                // COMPUTE sem operandos suficientes
                default:
                System.out.println("** ERROR **: 2130-Calculate-Shipping");
                System.out.println("RFP-Ship-To is INVALID: " RFP-Ship-To);
    }

    /**
     * Origem COBOL: END-EVALUATE
     */
    public void endEvaluate() {
        // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: 2140-Calculate-Tax
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                // COMPUTE sem operandos suficientes
    }

    /**
     * Origem COBOL: END-COMPUTE
     */
    public void endCompute() {
        // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: 2180-Validate-RFP-Record
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                var2181ValidateAccountNumber();
                var2182ValidateGenre();
                var2183ValidateNames();
                var2184ValidateInstrumentType();
                var2185ValidateQuality();
                var2186ValidateBudget();
                var2187ValidateShipTo();
                // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: 2181-Validate-Account-Number
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                if (rfpArtistAcctNo is numeric next sentence) {
                } else {
                wsRfpInvalid = true;
                wsRfpErrAccountNumber = wsRfpErrAccountNumber + +1; // ou wsRfpErrAccountNumber.add(+1) para BigDecimal
                System.out.println("Bad Acct);
                // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: Num
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: : " RFP-Artist-Acct-No
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
    }

    /**
     * Origem COBOL: END-IF
     */
    public void endIf() {
        // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: 2182-Validate-Genre
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                if (rfpArtistMusicalGenre == "rock" || "jazz" || "fusion" || "folk" || "class" || "cntry" next sentence) {
                } else {
                wsRfpInvalid = true;
                wsRfpErrGenre = wsRfpErrGenre + +1; // ou wsRfpErrGenre.add(+1) para BigDecimal
                System.out.println("Bad Genre: " RFP-Artist-Musical-Genre);
    }

    /**
     * Origem COBOL: END-IF
     */
    public void endIf() {
        // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: 2183-Validate-Names
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                if (rfpMusicianLname > spaces && rfpMusicianFname > spaces next sentence) {
                } else {
                wsRfpInvalid = true;
                wsRfpErrNames = wsRfpErrNames + +1; // ou wsRfpErrNames.add(+1) para BigDecimal
                System.out.println("Bad Names: " RFP-Musician);
    }

    /**
     * Origem COBOL: END-IF
     */
    public void endIf() {
        // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: 2184-Validate-Instrument-Type
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                if (rfpMusicianInstrumentType == "drums" || "guitar" || "bass" || "vocals" || "keys" || "perc" next sentence) {
                } else {
                wsRfpInvalid = true;
                wsRfpErrInstrumentType = wsRfpErrInstrumentType + +1; // ou wsRfpErrInstrumentType.add(+1) para BigDecimal
                System.out.println("Bad Instrument: " RFP-Musician-Instrument-Type);
    }

    /**
     * Origem COBOL: END-IF
     */
    public void endIf() {
        // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: 2185-Validate-Quality
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                if (rfpInstrumentQuality == "u" || "n" || "p" next sentence) {
                } else {
                wsRfpInvalid = true;
                wsRfpErrQuality = wsRfpErrQuality + +1; // ou wsRfpErrQuality.add(+1) para BigDecimal
                System.out.println("Bad Quality: " RFP-Instrument-Quality);
    }

    /**
     * Origem COBOL: END-IF
     */
    public void endIf() {
        // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: 2186-Validate-Budget
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                if (rfpMaxMusicianBudgetAmount >= var1000) {
                // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: 00 AND RFP-Max-Musician-Budget-Amount <= 9999
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                } else {
                wsRfpInvalid = true;
                wsRfpErrBudget = wsRfpErrBudget + +1; // ou wsRfpErrBudget.add(+1) para BigDecimal
                System.out.println("Bad Budget Amount: " RFP-Max-Musician-Budget-Amount);
    }

    /**
     * Origem COBOL: END-IF
     */
    public void endIf() {
        // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: 2187-Validate-Ship-To
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                if (rfpShipTo == "in" || "out" next sentence) {
                } else {
                wsRfpInvalid = true;
                wsRfpErrShipTo = wsRfpErrShipTo + +1; // ou wsRfpErrShipTo.add(+1) para BigDecimal
                System.out.println("Bad Ship To: " RFP-Ship-To);
    }

    /**
     * Origem COBOL: END-IF
     */
    public void endIf() {
        // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: 3000-End-Job
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                r1TotalLinePrinted = r1LinesWritten;
                var6130WriteR1Footer();
                // CLOSE RFPIN
        try {
            if (rfpinReader != null) { rfpinReader.close(); rfpinReader = null; }
            if (rfpinWriter != null) { rfpinWriter.close(); rfpinWriter = null; }
            rfpinStatus = "00";
        } catch (IOException e) {
            rfpinStatus = "30";
        }
        // CLOSE PROPOSAL
        try {
            if (proposalReader != null) { proposalReader.close(); proposalReader = null; }
            if (proposalWriter != null) { proposalWriter.close(); proposalWriter = null; }
            proposalStatus = "00";
        } catch (IOException e) {
            proposalStatus = "30";
        }
    }

    /**
     * Origem COBOL: PROPRPT
     */
    public void proprpt() {
        // Convertido via LLM (comandos não suportados: 1)
        {
            // Este método simula a operação 'READ RFPIN' do COBOL.
            // Em Java, a leitura de arquivos geralmente envolve um loop e tratamento de exceções.
        
            try {
                // TODO: A lógica real de leitura do arquivo RFPIN precisa ser implementada aqui.
                // Isso normalmente seria um método em um Data Access Object (DAO) ou um serviço
                // que retorna um objeto representando o registro ou null se o fim do arquivo for alcançado.
                // Exemplo de chamada de um método hipotético:
                Object recordLido = rfpinFileReader.lerProximoRegistro(); // Placeholder
        
                // A cláusula 'AT END' do COBOL é equivalente a verificar se o método de leitura
                // retornou null (ou um valor especial) para indicar o fim do arquivo.
                if (recordLido == null) {
                    // SET WS-RFPIN-EOF TO TRUE
                    wsRfpinEof = Boolean.TRUE; // Usando Boolean.TRUE para se adequar ao tipo Object
                    wsRfpinStatus = "10"; // Código de status padrão do COBOL para fim de arquivo (End-Of-File)
                } else {
                    // Se a leitura foi bem-sucedida (não está no 'AT END')
                    wsRfpinOkay = Boolean.TRUE;
                    wsRfpinStatus = "00"; // Código de status padrão do COBOL para operação bem-sucedida
                    
                    // TODO: Processar o 'recordLido' que foi lido do arquivo.
                    // Ex: mover dados do registro para outras variáveis, realizar cálculos, etc.
                }
        
            } catch (Exception e) {
                // Em COBOL, erros de I/O atualizariam o FILE STATUS com um código de erro.
                // Em Java, uma exceção é lançada.
                wsRfpinStatus = "30"; // Exemplo de código de status para erro permanente de I/O
                
                // TODO: Implementar tratamento de erro adequado, como logar a exceção.
                System.err.println("Ocorreu um erro ao ler o arquivo RFPIN: " + e.getMessage());
            }
        }
    }

    /**
     * Origem COBOL: END-READ
     */
    public void endRead() {
        if (wsRfpinOkay) {
                wsFin1RecordCnt = wsFin1RecordCnt + var1; // ou wsFin1RecordCnt.add(var1) para BigDecimal
                } else {
                if (wsRfpinEof next sentence) {
                } else {
                System.out.println("** ERROR **: 5100-Read-RFPIN");
                System.out.println("Read PFPIN Failed);
                System.out.println("File Status: " WS-RFPIN-Status);
                return; // GOBACK
    }

    /**
     * Origem COBOL: END-IF
     */
    public void endIf() {
        // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: 6000-Write-Proposal
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                // WRITE PRP-Record
        try {
            prpRecordWriter.write(prpRecord.toString());
            prpRecordWriter.newLine();
            prpRecordStatus = "00";
        } catch (IOException e) {
            prpRecordStatus = "30";
            throw new RuntimeException("Erro ao escrever arquivo: " + e.getMessage());
        }
                if (wsProposalOkay next sentence) {
                } else {
                System.out.println("** ERROR **");
                System.out.println("WRITE PROPOSAL Failed);
                System.out.println("File Status: " WS-Proposal-Status GOBACK);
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
                r1LineCount = var5;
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
                if (r1LineCount + var3 > r1MaxLines) {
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
        new Favrfp().goback();
    }

    // ========== Getters e Setters ==========

    public Object getWsFileStatus() {
        return this.wsFileStatus;
    }
    
    public void setWsFileStatus(Object wsFileStatus) {
        this.wsFileStatus = wsFileStatus;
    }

    public String getWsRfpinStatus() {
        return this.wsRfpinStatus;
    }
    
    public void setWsRfpinStatus(String wsRfpinStatus) {
        this.wsRfpinStatus = wsRfpinStatus;
    }

    public Object getWsRfpinEof() {
        return this.wsRfpinEof;
    }
    
    public void setWsRfpinEof(Object wsRfpinEof) {
        this.wsRfpinEof = wsRfpinEof;
    }

    public Object getWsRfpinOkay() {
        return this.wsRfpinOkay;
    }
    
    public void setWsRfpinOkay(Object wsRfpinOkay) {
        this.wsRfpinOkay = wsRfpinOkay;
    }

    public String getWsProposalStatus() {
        return this.wsProposalStatus;
    }
    
    public void setWsProposalStatus(String wsProposalStatus) {
        this.wsProposalStatus = wsProposalStatus;
    }

    public Object getWsProposalEof() {
        return this.wsProposalEof;
    }
    
    public void setWsProposalEof(Object wsProposalEof) {
        this.wsProposalEof = wsProposalEof;
    }

    public Object getWsProposalOkay() {
        return this.wsProposalOkay;
    }
    
    public void setWsProposalOkay(Object wsProposalOkay) {
        this.wsProposalOkay = wsProposalOkay;
    }

    public String getWsProprptStatus() {
        return this.wsProprptStatus;
    }
    
    public void setWsProprptStatus(String wsProprptStatus) {
        this.wsProprptStatus = wsProprptStatus;
    }

    public Object getWsProprptEof() {
        return this.wsProprptEof;
    }
    
    public void setWsProprptEof(Object wsProprptEof) {
        this.wsProprptEof = wsProprptEof;
    }

    public Object getWsProprptOkay() {
        return this.wsProprptOkay;
    }
    
    public void setWsProprptOkay(Object wsProprptOkay) {
        this.wsProprptOkay = wsProprptOkay;
    }

    public Object getWsCounters() {
        return this.wsCounters;
    }
    
    public void setWsCounters(Object wsCounters) {
        this.wsCounters = wsCounters;
    }

    public int getWsFin1RecordCnt() {
        return this.wsFin1RecordCnt;
    }
    
    public void setWsFin1RecordCnt(int wsFin1RecordCnt) {
        this.wsFin1RecordCnt = wsFin1RecordCnt;
    }

    public int getWsFout1RecordCnt() {
        return this.wsFout1RecordCnt;
    }
    
    public void setWsFout1RecordCnt(int wsFout1RecordCnt) {
        this.wsFout1RecordCnt = wsFout1RecordCnt;
    }

    public int getWsFout2RecordCnt() {
        return this.wsFout2RecordCnt;
    }
    
    public void setWsFout2RecordCnt(int wsFout2RecordCnt) {
        this.wsFout2RecordCnt = wsFout2RecordCnt;
    }

    public Object getCurrentDateAndTime() {
        return this.currentDateAndTime;
    }
    
    public void setCurrentDateAndTime(Object currentDateAndTime) {
        this.currentDateAndTime = currentDateAndTime;
    }

    public int getCdtYear() {
        return this.cdtYear;
    }
    
    public void setCdtYear(int cdtYear) {
        this.cdtYear = cdtYear;
    }

    public int getCdtMonth() {
        return this.cdtMonth;
    }
    
    public void setCdtMonth(int cdtMonth) {
        this.cdtMonth = cdtMonth;
    }

    public int getCdtDay() {
        return this.cdtDay;
    }
    
    public void setCdtDay(int cdtDay) {
        this.cdtDay = cdtDay;
    }

    public int getCdtHour() {
        return this.cdtHour;
    }
    
    public void setCdtHour(int cdtHour) {
        this.cdtHour = cdtHour;
    }

    public int getCdtMinutes() {
        return this.cdtMinutes;
    }
    
    public void setCdtMinutes(int cdtMinutes) {
        this.cdtMinutes = cdtMinutes;
    }

    public int getCdtSeconds() {
        return this.cdtSeconds;
    }
    
    public void setCdtSeconds(int cdtSeconds) {
        this.cdtSeconds = cdtSeconds;
    }

    public int getCdtHundredthsOfSecs() {
        return this.cdtHundredthsOfSecs;
    }
    
    public void setCdtHundredthsOfSecs(int cdtHundredthsOfSecs) {
        this.cdtHundredthsOfSecs = cdtHundredthsOfSecs;
    }

    public int getCdtGmtDiffHours() {
        return this.cdtGmtDiffHours;
    }
    
    public void setCdtGmtDiffHours(int cdtGmtDiffHours) {
        this.cdtGmtDiffHours = cdtGmtDiffHours;
    }

    public int getCdtGmtDiffMinutes() {
        return this.cdtGmtDiffMinutes;
    }
    
    public void setCdtGmtDiffMinutes(int cdtGmtDiffMinutes) {
        this.cdtGmtDiffMinutes = cdtGmtDiffMinutes;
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

    public String getFiller1127() {
        return this.filler1127;
    }
    
    public void setFiller1127(String filler1127) {
        this.filler1127 = filler1127;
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

    public String getFiller1128() {
        return this.filler1128;
    }
    
    public void setFiller1128(String filler1128) {
        this.filler1128 = filler1128;
    }

    public int getR1HdrMm() {
        return this.r1HdrMm;
    }
    
    public void setR1HdrMm(int r1HdrMm) {
        this.r1HdrMm = r1HdrMm;
    }

    public String getFiller1129() {
        return this.filler1129;
    }
    
    public void setFiller1129(String filler1129) {
        this.filler1129 = filler1129;
    }

    public int getR1HdrDd() {
        return this.r1HdrDd;
    }
    
    public void setR1HdrDd(int r1HdrDd) {
        this.r1HdrDd = r1HdrDd;
    }

    public String getFiller1130() {
        return this.filler1130;
    }
    
    public void setFiller1130(String filler1130) {
        this.filler1130 = filler1130;
    }

    public String getFiller1131() {
        return this.filler1131;
    }
    
    public void setFiller1131(String filler1131) {
        this.filler1131 = filler1131;
    }

    public String getFiller1132() {
        return this.filler1132;
    }
    
    public void setFiller1132(String filler1132) {
        this.filler1132 = filler1132;
    }

    public String getFiller1133() {
        return this.filler1133;
    }
    
    public void setFiller1133(String filler1133) {
        this.filler1133 = filler1133;
    }

    public String getFiller1134() {
        return this.filler1134;
    }
    
    public void setFiller1134(String filler1134) {
        this.filler1134 = filler1134;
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

    public String getFiller1135() {
        return this.filler1135;
    }
    
    public void setFiller1135(String filler1135) {
        this.filler1135 = filler1135;
    }

    public String getFiller1136() {
        return this.filler1136;
    }
    
    public void setFiller1136(String filler1136) {
        this.filler1136 = filler1136;
    }

    public String getFiller1137() {
        return this.filler1137;
    }
    
    public void setFiller1137(String filler1137) {
        this.filler1137 = filler1137;
    }

    public String getFiller1138() {
        return this.filler1138;
    }
    
    public void setFiller1138(String filler1138) {
        this.filler1138 = filler1138;
    }

    public String getFiller1139() {
        return this.filler1139;
    }
    
    public void setFiller1139(String filler1139) {
        this.filler1139 = filler1139;
    }

    public String getFiller1140() {
        return this.filler1140;
    }
    
    public void setFiller1140(String filler1140) {
        this.filler1140 = filler1140;
    }

    public String getFiller1141() {
        return this.filler1141;
    }
    
    public void setFiller1141(String filler1141) {
        this.filler1141 = filler1141;
    }

    public String getFiller1142() {
        return this.filler1142;
    }
    
    public void setFiller1142(String filler1142) {
        this.filler1142 = filler1142;
    }

    public String getFiller1143() {
        return this.filler1143;
    }
    
    public void setFiller1143(String filler1143) {
        this.filler1143 = filler1143;
    }

    public String getFiller1144() {
        return this.filler1144;
    }
    
    public void setFiller1144(String filler1144) {
        this.filler1144 = filler1144;
    }

    public Object getR1ColumnHeader2() {
        return this.r1ColumnHeader2;
    }
    
    public void setR1ColumnHeader2(Object r1ColumnHeader2) {
        this.r1ColumnHeader2 = r1ColumnHeader2;
    }

    public String getFiller1145() {
        return this.filler1145;
    }
    
    public void setFiller1145(String filler1145) {
        this.filler1145 = filler1145;
    }

    public String getFiller1146() {
        return this.filler1146;
    }
    
    public void setFiller1146(String filler1146) {
        this.filler1146 = filler1146;
    }

    public String getFiller1147() {
        return this.filler1147;
    }
    
    public void setFiller1147(String filler1147) {
        this.filler1147 = filler1147;
    }

    public String getFiller1148() {
        return this.filler1148;
    }
    
    public void setFiller1148(String filler1148) {
        this.filler1148 = filler1148;
    }

    public String getFiller1149() {
        return this.filler1149;
    }
    
    public void setFiller1149(String filler1149) {
        this.filler1149 = filler1149;
    }

    public String getFiller1150() {
        return this.filler1150;
    }
    
    public void setFiller1150(String filler1150) {
        this.filler1150 = filler1150;
    }

    public String getFiller1151() {
        return this.filler1151;
    }
    
    public void setFiller1151(String filler1151) {
        this.filler1151 = filler1151;
    }

    public String getFiller1152() {
        return this.filler1152;
    }
    
    public void setFiller1152(String filler1152) {
        this.filler1152 = filler1152;
    }

    public String getFiller1153() {
        return this.filler1153;
    }
    
    public void setFiller1153(String filler1153) {
        this.filler1153 = filler1153;
    }

    public String getFiller1154() {
        return this.filler1154;
    }
    
    public void setFiller1154(String filler1154) {
        this.filler1154 = filler1154;
    }

    public String getFiller1155() {
        return this.filler1155;
    }
    
    public void setFiller1155(String filler1155) {
        this.filler1155 = filler1155;
    }

    public String getFiller1156() {
        return this.filler1156;
    }
    
    public void setFiller1156(String filler1156) {
        this.filler1156 = filler1156;
    }

    public String getFiller1157() {
        return this.filler1157;
    }
    
    public void setFiller1157(String filler1157) {
        this.filler1157 = filler1157;
    }

    public String getFiller1158() {
        return this.filler1158;
    }
    
    public void setFiller1158(String filler1158) {
        this.filler1158 = filler1158;
    }

    public String getFiller1159() {
        return this.filler1159;
    }
    
    public void setFiller1159(String filler1159) {
        this.filler1159 = filler1159;
    }

    public String getFiller1160() {
        return this.filler1160;
    }
    
    public void setFiller1160(String filler1160) {
        this.filler1160 = filler1160;
    }

    public String getFiller1161() {
        return this.filler1161;
    }
    
    public void setFiller1161(String filler1161) {
        this.filler1161 = filler1161;
    }

    public String getFiller1162() {
        return this.filler1162;
    }
    
    public void setFiller1162(String filler1162) {
        this.filler1162 = filler1162;
    }

    public String getFiller1163() {
        return this.filler1163;
    }
    
    public void setFiller1163(String filler1163) {
        this.filler1163 = filler1163;
    }

    public Object getR1ColumnHeader3() {
        return this.r1ColumnHeader3;
    }
    
    public void setR1ColumnHeader3(Object r1ColumnHeader3) {
        this.r1ColumnHeader3 = r1ColumnHeader3;
    }

    public String getFiller1164() {
        return this.filler1164;
    }
    
    public void setFiller1164(String filler1164) {
        this.filler1164 = filler1164;
    }

    public String getFiller1165() {
        return this.filler1165;
    }
    
    public void setFiller1165(String filler1165) {
        this.filler1165 = filler1165;
    }

    public String getFiller1166() {
        return this.filler1166;
    }
    
    public void setFiller1166(String filler1166) {
        this.filler1166 = filler1166;
    }

    public String getFiller1167() {
        return this.filler1167;
    }
    
    public void setFiller1167(String filler1167) {
        this.filler1167 = filler1167;
    }

    public String getFiller1168() {
        return this.filler1168;
    }
    
    public void setFiller1168(String filler1168) {
        this.filler1168 = filler1168;
    }

    public String getFiller1169() {
        return this.filler1169;
    }
    
    public void setFiller1169(String filler1169) {
        this.filler1169 = filler1169;
    }

    public String getFiller1170() {
        return this.filler1170;
    }
    
    public void setFiller1170(String filler1170) {
        this.filler1170 = filler1170;
    }

    public String getFiller1171() {
        return this.filler1171;
    }
    
    public void setFiller1171(String filler1171) {
        this.filler1171 = filler1171;
    }

    public String getFiller1172() {
        return this.filler1172;
    }
    
    public void setFiller1172(String filler1172) {
        this.filler1172 = filler1172;
    }

    public String getFiller1173() {
        return this.filler1173;
    }
    
    public void setFiller1173(String filler1173) {
        this.filler1173 = filler1173;
    }

    public String getFiller1174() {
        return this.filler1174;
    }
    
    public void setFiller1174(String filler1174) {
        this.filler1174 = filler1174;
    }

    public String getFiller1175() {
        return this.filler1175;
    }
    
    public void setFiller1175(String filler1175) {
        this.filler1175 = filler1175;
    }

    public String getFiller1176() {
        return this.filler1176;
    }
    
    public void setFiller1176(String filler1176) {
        this.filler1176 = filler1176;
    }

    public String getFiller1177() {
        return this.filler1177;
    }
    
    public void setFiller1177(String filler1177) {
        this.filler1177 = filler1177;
    }

    public String getFiller1178() {
        return this.filler1178;
    }
    
    public void setFiller1178(String filler1178) {
        this.filler1178 = filler1178;
    }

    public String getFiller1179() {
        return this.filler1179;
    }
    
    public void setFiller1179(String filler1179) {
        this.filler1179 = filler1179;
    }

    public String getFiller1180() {
        return this.filler1180;
    }
    
    public void setFiller1180(String filler1180) {
        this.filler1180 = filler1180;
    }

    public String getFiller1181() {
        return this.filler1181;
    }
    
    public void setFiller1181(String filler1181) {
        this.filler1181 = filler1181;
    }

    public String getFiller1182() {
        return this.filler1182;
    }
    
    public void setFiller1182(String filler1182) {
        this.filler1182 = filler1182;
    }

    public Object getR1DetailLine() {
        return this.r1DetailLine;
    }
    
    public void setR1DetailLine(Object r1DetailLine) {
        this.r1DetailLine = r1DetailLine;
    }

    public String getR1ArtistAcctNo() {
        return this.r1ArtistAcctNo;
    }
    
    public void setR1ArtistAcctNo(String r1ArtistAcctNo) {
        this.r1ArtistAcctNo = r1ArtistAcctNo;
    }

    public String getFiller1183() {
        return this.filler1183;
    }
    
    public void setFiller1183(String filler1183) {
        this.filler1183 = filler1183;
    }

    public String getR1ArtistMusicalGenre() {
        return this.r1ArtistMusicalGenre;
    }
    
    public void setR1ArtistMusicalGenre(String r1ArtistMusicalGenre) {
        this.r1ArtistMusicalGenre = r1ArtistMusicalGenre;
    }

    public String getFiller1184() {
        return this.filler1184;
    }
    
    public void setFiller1184(String filler1184) {
        this.filler1184 = filler1184;
    }

    public String getR1MusicianLname() {
        return this.r1MusicianLname;
    }
    
    public void setR1MusicianLname(String r1MusicianLname) {
        this.r1MusicianLname = r1MusicianLname;
    }

    public String getFiller1185() {
        return this.filler1185;
    }
    
    public void setFiller1185(String filler1185) {
        this.filler1185 = filler1185;
    }

    public String getR1MusicianFname() {
        return this.r1MusicianFname;
    }
    
    public void setR1MusicianFname(String r1MusicianFname) {
        this.r1MusicianFname = r1MusicianFname;
    }

    public String getFiller1186() {
        return this.filler1186;
    }
    
    public void setFiller1186(String filler1186) {
        this.filler1186 = filler1186;
    }

    public String getR1MusicianInstrumentType() {
        return this.r1MusicianInstrumentType;
    }
    
    public void setR1MusicianInstrumentType(String r1MusicianInstrumentType) {
        this.r1MusicianInstrumentType = r1MusicianInstrumentType;
    }

    public String getFiller1187() {
        return this.filler1187;
    }
    
    public void setFiller1187(String filler1187) {
        this.filler1187 = filler1187;
    }

    public String getR1InstrumentQuality() {
        return this.r1InstrumentQuality;
    }
    
    public void setR1InstrumentQuality(String r1InstrumentQuality) {
        this.r1InstrumentQuality = r1InstrumentQuality;
    }

    public String getFiller1188() {
        return this.filler1188;
    }
    
    public void setFiller1188(String filler1188) {
        this.filler1188 = filler1188;
    }

    public String getR1ShipTo() {
        return this.r1ShipTo;
    }
    
    public void setR1ShipTo(String r1ShipTo) {
        this.r1ShipTo = r1ShipTo;
    }

    public String getFiller1189() {
        return this.filler1189;
    }
    
    public void setFiller1189(String filler1189) {
        this.filler1189 = filler1189;
    }

    public String getR1CostPerInstrument() {
        return this.r1CostPerInstrument;
    }
    
    public void setR1CostPerInstrument(String r1CostPerInstrument) {
        this.r1CostPerInstrument = r1CostPerInstrument;
    }

    public String getFiller1190() {
        return this.filler1190;
    }
    
    public void setFiller1190(String filler1190) {
        this.filler1190 = filler1190;
    }

    public String getR1ShippingCost() {
        return this.r1ShippingCost;
    }
    
    public void setR1ShippingCost(String r1ShippingCost) {
        this.r1ShippingCost = r1ShippingCost;
    }

    public String getFiller1191() {
        return this.filler1191;
    }
    
    public void setFiller1191(String filler1191) {
        this.filler1191 = filler1191;
    }

    public String getR1Tax() {
        return this.r1Tax;
    }
    
    public void setR1Tax(String r1Tax) {
        this.r1Tax = r1Tax;
    }

    public Object getR1Footer1() {
        return this.r1Footer1;
    }
    
    public void setR1Footer1(Object r1Footer1) {
        this.r1Footer1 = r1Footer1;
    }

    public String getFiller1192() {
        return this.filler1192;
    }
    
    public void setFiller1192(String filler1192) {
        this.filler1192 = filler1192;
    }

    public String getFiller1193() {
        return this.filler1193;
    }
    
    public void setFiller1193(String filler1193) {
        this.filler1193 = filler1193;
    }

    public String getR1TotalLinePrinted() {
        return this.r1TotalLinePrinted;
    }
    
    public void setR1TotalLinePrinted(String r1TotalLinePrinted) {
        this.r1TotalLinePrinted = r1TotalLinePrinted;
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

    public Object getWsRpfPriceList() {
        return this.wsRpfPriceList;
    }
    
    public void setWsRpfPriceList(Object wsRpfPriceList) {
        this.wsRpfPriceList = wsRpfPriceList;
    }

    public BigDecimal getWsPriceKeyboards() {
        return this.wsPriceKeyboards;
    }
    
    public void setWsPriceKeyboards(BigDecimal wsPriceKeyboards) {
        this.wsPriceKeyboards = wsPriceKeyboards;
    }

    public BigDecimal getWsPriceVocals() {
        return this.wsPriceVocals;
    }
    
    public void setWsPriceVocals(BigDecimal wsPriceVocals) {
        this.wsPriceVocals = wsPriceVocals;
    }

    public BigDecimal getWsPriceGuitar() {
        return this.wsPriceGuitar;
    }
    
    public void setWsPriceGuitar(BigDecimal wsPriceGuitar) {
        this.wsPriceGuitar = wsPriceGuitar;
    }

    public BigDecimal getWsPriceBass() {
        return this.wsPriceBass;
    }
    
    public void setWsPriceBass(BigDecimal wsPriceBass) {
        this.wsPriceBass = wsPriceBass;
    }

    public BigDecimal getWsPriceDrums() {
        return this.wsPriceDrums;
    }
    
    public void setWsPriceDrums(BigDecimal wsPriceDrums) {
        this.wsPriceDrums = wsPriceDrums;
    }

    public BigDecimal getWsPricePerc() {
        return this.wsPricePerc;
    }
    
    public void setWsPricePerc(BigDecimal wsPricePerc) {
        this.wsPricePerc = wsPricePerc;
    }

    public BigDecimal getWsStdTaxRate() {
        return this.wsStdTaxRate;
    }
    
    public void setWsStdTaxRate(BigDecimal wsStdTaxRate) {
        this.wsStdTaxRate = wsStdTaxRate;
    }

    public BigDecimal getWsShipRateIn() {
        return this.wsShipRateIn;
    }
    
    public void setWsShipRateIn(BigDecimal wsShipRateIn) {
        this.wsShipRateIn = wsShipRateIn;
    }

    public BigDecimal getWsShipRateOut() {
        return this.wsShipRateOut;
    }
    
    public void setWsShipRateOut(BigDecimal wsShipRateOut) {
        this.wsShipRateOut = wsShipRateOut;
    }

    public BigDecimal getWsUsedAdjustment() {
        return this.wsUsedAdjustment;
    }
    
    public void setWsUsedAdjustment(BigDecimal wsUsedAdjustment) {
        this.wsUsedAdjustment = wsUsedAdjustment;
    }

    public BigDecimal getWsPremAdjustment() {
        return this.wsPremAdjustment;
    }
    
    public void setWsPremAdjustment(BigDecimal wsPremAdjustment) {
        this.wsPremAdjustment = wsPremAdjustment;
    }

    public Object getWsRpfStorage() {
        return this.wsRpfStorage;
    }
    
    public void setWsRpfStorage(Object wsRpfStorage) {
        this.wsRpfStorage = wsRpfStorage;
    }

    public BigDecimal getWsRfpP1() {
        return this.wsRfpP1;
    }
    
    public void setWsRfpP1(BigDecimal wsRfpP1) {
        this.wsRfpP1 = wsRfpP1;
    }

    public BigDecimal getWsRfpP2() {
        return this.wsRfpP2;
    }
    
    public void setWsRfpP2(BigDecimal wsRfpP2) {
        this.wsRfpP2 = wsRfpP2;
    }

    public BigDecimal getWsRfpP3() {
        return this.wsRfpP3;
    }
    
    public void setWsRfpP3(BigDecimal wsRfpP3) {
        this.wsRfpP3 = wsRfpP3;
    }

    public String getWsRfpValidFlag() {
        return this.wsRfpValidFlag;
    }
    
    public void setWsRfpValidFlag(String wsRfpValidFlag) {
        this.wsRfpValidFlag = wsRfpValidFlag;
    }

    public Object getWsRfpValid() {
        return this.wsRfpValid;
    }
    
    public void setWsRfpValid(Object wsRfpValid) {
        this.wsRfpValid = wsRfpValid;
    }

    public Object getWsRfpInvalid() {
        return this.wsRfpInvalid;
    }
    
    public void setWsRfpInvalid(Object wsRfpInvalid) {
        this.wsRfpInvalid = wsRfpInvalid;
    }

    public Object getWsRfpErrorCounters() {
        return this.wsRfpErrorCounters;
    }
    
    public void setWsRfpErrorCounters(Object wsRfpErrorCounters) {
        this.wsRfpErrorCounters = wsRfpErrorCounters;
    }

    public int getWsRfpErrAccountNumber() {
        return this.wsRfpErrAccountNumber;
    }
    
    public void setWsRfpErrAccountNumber(int wsRfpErrAccountNumber) {
        this.wsRfpErrAccountNumber = wsRfpErrAccountNumber;
    }

    public int getWsRfpErrGenre() {
        return this.wsRfpErrGenre;
    }
    
    public void setWsRfpErrGenre(int wsRfpErrGenre) {
        this.wsRfpErrGenre = wsRfpErrGenre;
    }

    public int getWsRfpErrNames() {
        return this.wsRfpErrNames;
    }
    
    public void setWsRfpErrNames(int wsRfpErrNames) {
        this.wsRfpErrNames = wsRfpErrNames;
    }

    public int getWsRfpErrInstrumentType() {
        return this.wsRfpErrInstrumentType;
    }
    
    public void setWsRfpErrInstrumentType(int wsRfpErrInstrumentType) {
        this.wsRfpErrInstrumentType = wsRfpErrInstrumentType;
    }

    public int getWsRfpErrQuality() {
        return this.wsRfpErrQuality;
    }
    
    public void setWsRfpErrQuality(int wsRfpErrQuality) {
        this.wsRfpErrQuality = wsRfpErrQuality;
    }

    public int getWsRfpErrBudget() {
        return this.wsRfpErrBudget;
    }
    
    public void setWsRfpErrBudget(int wsRfpErrBudget) {
        this.wsRfpErrBudget = wsRfpErrBudget;
    }

    public int getWsRfpErrShipTo() {
        return this.wsRfpErrShipTo;
    }
    
    public void setWsRfpErrShipTo(int wsRfpErrShipTo) {
        this.wsRfpErrShipTo = wsRfpErrShipTo;
    }

}