package com.converted.cobol.mainframe.zos.ecbap;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Objects;
import java.util.Optional;

// =====================================================================================
// 1. APPLICATION LAYER
// =====================================================================================

/**
 * Serviço de aplicação principal que orquestra a execução do processo de relatório de sinistros,
 * substituindo o parágrafo 0000-Mainline do programa COBOL CLMRPT.
 * Este é o ponto de entrada do programa.
 */
public class ClmrptApplicationService {

    private static final String INPUT_FILE_PATH = "insclaim.dat.txt";
    private static final String OUTPUT_FILE_PATH = "insclaim-report.rpt";

    private final ClaimProcessingService claimProcessingService;

    public ClmrptApplicationService() {
        this.claimProcessingService = new ClaimProcessingService();
    }

    /**
     * Ponto de entrada principal da aplicação.
     * Instancia o serviço de aplicação e inicia o processo.
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        new ClmrptApplicationService().run();
    }

    /**
     * Executa o fluxo principal do programa: ler sinistros, processá-los e gerar um relatório.
     * Orquestra a interação entre os leitores de arquivo, serviços de domínio e escritores de relatório.
     */
    public void run() {
        ReportSummary summary = new ReportSummary();

        try (
            InsClaimFileReader claimReader = new InsClaimFileReader(INPUT_FILE_PATH);
            ClaimReportWriter reportWriter = new ClaimReportWriter(OUTPUT_FILE_PATH)
        ) {
            // Corresponde a 1000-Begin-Job
            reportWriter.writePageHeader();

            // Corresponde a 2000-Process
            Optional<InsuranceClaim> claimOptional;
            while ((claimOptional = claimReader.readNextClaim()).isPresent()) {
                InsuranceClaim claim = claimOptional.get();
                summary.incrementRecordsRead();

                // Corresponde a 2100-Process-Claims
                ProcessedClaim processedClaim = claimProcessingService.process(claim);

                if (processedClaim.isValid()) {
                    summary.incrementValidClaims();
                    ReportDetailLine detailLine = createReportDetailLine(claim, processedClaim);
                    reportWriter.writeDetailLine(detailLine);
                } else {
                    summary.incrementInvalidClaims();
                    // A lógica de DISPLAY do COBOL para sinistros inválidos é tratada no serviço de domínio.
                }
            }

            // Corresponde a 3000-End-Job
            reportWriter.writeFooter(summary);

        } catch (IOException e) {
            System.err.println("** ERRO **: Falha ao processar arquivos.");
            System.err.println("Detalhes: " + e.getMessage());
            // Equivalente ao GOBACK após erro de I/O
            return;
        }

        // Corresponde a 6140-Display-EOJ-Messages
        System.out.println("*** Programa CLMRPT - Fim da Execução ***");
    }

    /**
     * Mapeia os dados do sinistro de entrada e do sinistro processado para um objeto de dados
     * de linha de detalhe do relatório.
     * Corresponde a 2120-Move-Fixed-Fields.
     *
     * @param claim A entidade do sinistro original.
     * @param processedClaim O resultado do processamento do sinistro.
     * @return Um objeto DTO pronto para ser formatado no relatório.
     */
    private ReportDetailLine createReportDetailLine(InsuranceClaim claim, ProcessedClaim processedClaim) {
        return new ReportDetailLine(
            claim.policyType().getDescription(),
            claim.policyNumber(),
            claim.insuredFirstName(),
            claim.insuredLastName(),
            claim.policyBenefitDate(),
            processedClaim.isDeductibleMet(),
            processedClaim.copayAmount(),
            processedClaim.deductibleAmount(),
            claim.claimAmount(),
            processedClaim.amountPaid()
        );
    }
}

// =====================================================================================
// 2. DOMAIN LAYER
// =====================================================================================

/**
 * Serviço de domínio responsável por encapsular as regras de negócio para processamento de sinistros.
 * Contém a lógica dos parágrafos 2110, 2111 e 2112.
 */
class ClaimProcessingService {

    private static final BigDecimal STD_DEDUCTIBLE_RATE = new BigDecimal("0.002");

    /**
     * Processa um sinistro de seguro, aplicando as regras de negócio para determinar sua validade e os valores a serem pagos.
     *
     * @param claim O sinistro a ser processado.
     * @return Um objeto {@link ProcessedClaim} contendo o resultado do processamento.
     */
    public ProcessedClaim process(InsuranceClaim claim) {
        // Corresponde a 2111-Check-Benefit-Date
        if (isPolicyDateInvalid(claim.policyBenefitDate())) {
            System.out.println("** Sinistro Inválido **");
            System.out.println("Apólice não está em vigor.");
            System.out.println("Número da Apólice: " + claim.policyNumber());
            System.out.println();
            return ProcessedClaim.invalid();
        }

        // Corresponde a 2112-Check-Deductible
        BigDecimal calculatedDeductible = claim.policyAmount().multiply(STD_DEDUCTIBLE_RATE).setScale(2, RoundingMode.HALF_UP);
        BigDecimal remainingDeductible = calculateRemainingDeductible(calculatedDeductible, claim.policyDeductiblePaid());
        BigDecimal copayAmount = claim.claimAmount().multiply(claim.policyCoinsurance()).setScale(2, RoundingMode.HALF_UP);
        BigDecimal amountPaid = claim.claimAmount().subtract(remainingDeductible).subtract(copayAmount);

        if (amountPaid.compareTo(claim.policyAmount()) > 0) {
            System.out.println("** Sinistro Inválido **");
            System.out.println("Sinistro excede o valor da apólice.");
            System.out.println("Número da Apólice: " + claim.policyNumber());
            System.out.println();
            return ProcessedClaim.invalid();
        }

        boolean isDeductibleMet = remainingDeductible.compareTo(BigDecimal.ZERO) <= 0;

        return new ProcessedClaim(true, isDeductibleMet, copayAmount, remainingDeductible, amountPaid);
    }

    /**
     * Verifica se a data de benefício da apólice é válida em relação à data atual.
     * Corresponde à lógica de cálculo de WS-Days-Diff em 2111.
     */
    private boolean isPolicyDateInvalid(LocalDate policyBenefitDate) {
        long daysDiff = ChronoUnit.DAYS.between(LocalDate.now(), policyBenefitDate);
        return daysDiff < 0;
    }

    /**
     * Calcula a franquia restante a ser paga.
     * Corresponde à lógica de cálculo de WS-Claim-Deductible-Amt em 2112.
     */
    private BigDecimal calculateRemainingDeductible(BigDecimal calculatedDeductible, BigDecimal deductiblePaid) {
        if (deductiblePaid.compareTo(calculatedDeductible) > 0) {
            return BigDecimal.ZERO;
        }
        return calculatedDeductible.subtract(deductiblePaid);
    }
}

/**
 * Entidade que representa um registro de sinistro do arquivo de entrada INSCLAIM.
 * Baseado na estrutura inferida do copybook CLAIMREC.
 */
record InsuranceClaim(
    String policyNumber,        // Insured-Policy-No
    String insuredFirstName,    // Insured-First-Name
    String insuredLastName,     // Insured-Last-Name
    PolicyType policyType,      // PRIVATE, MEDICARE, AFFORDABLE-CARE
    LocalDate policyBenefitDate, // Policy-Benefit-Date-Num (YYYYMMDD)
    BigDecimal policyAmount,    // Policy-Amount
    BigDecimal policyDeductiblePaid, // Policy-Deductible-Paid
    BigDecimal claimAmount,     // Claim-Amount
    BigDecimal policyCoinsurance // Policy-Coinsurance
) {
    /**
     * Factory method para criar uma instância de InsuranceClaim a partir de uma linha de texto de formato fixo.
     * @param line A linha do arquivo de dados.
     * @return Uma instância de {@link InsuranceClaim}.
     */
    public static InsuranceClaim parse(String line) {
        // As posições são baseadas em suposições da lógica COBOL.
        // Ex: Policy-Type(1), Policy-Number(9), First-Name(10), Last-Name(15), etc.
        return new InsuranceClaim(
            line.substring(1, 10).trim(), // Insured-Policy-No
            line.substring(10, 20).trim(), // Insured-First-Name
            line.substring(20, 35).trim(), // Insured-Last-Name
            PolicyType.fromCode(line.substring(0, 1)), // Policy-Type-Code
            parseCobolDate(line.substring(35, 43)), // Policy-Benefit-Date-Num
            parseCobolDecimal(line.substring(43, 52), 2), // Policy-Amount (9 chars, 2 decimals)
            parseCobolDecimal(line.substring(52, 61), 2), // Policy-Deductible-Paid (9 chars, 2 decimals)
            parseCobolDecimal(line.substring(61, 70), 2), // Claim-Amount (9 chars, 2 decimals)
            parseCobolDecimal(line.substring(70, 73), 3)  // Policy-Coinsurance (3 chars, 3 decimals, e.g., 025 = 0.025)
        );
    }

    private static LocalDate parseCobolDate(String yyyymmdd) {
        return LocalDate.parse(yyyymmdd, DateTimeFormatter.ofPattern("yyyyMMdd"));
    }

    private static BigDecimal parseCobolDecimal(String value, int scale) {
        return new BigDecimal(value).movePointLeft(scale);
    }
}

/**
 * Enum para representar os tipos de apólice de forma segura.
 * Substitui os level 88 (PRIVATE, MEDICARE, AFFORDABLE-CARE).
 */
enum PolicyType {
    PRIVATE("P", "Employer-Private"),
    MEDICARE("M", "Standard Medicare"),
    AFFORDABLE_CARE("A", "Affordable Care Act"),
    UNKNOWN("U", "Unknown Policy Type");

    private final String code;
    private final String description;

    PolicyType(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    public static PolicyType fromCode(String code) {
        for (PolicyType type : values()) {
            if (type.code.equalsIgnoreCase(code)) {
                return type;
            }
        }
        return UNKNOWN;
    }
}

/**
 * Value Object que representa o resultado do processamento de um sinistro.
 * Contém os valores calculados e o status de validade.
 * Substitui WS-Claim-Flags e WS-Claim-Counters.
 */
record ProcessedClaim(
    boolean isValid,
    boolean isDeductibleMet,
    BigDecimal copayAmount,
    BigDecimal deductibleAmount,
    BigDecimal amountPaid
) {
    private static final ProcessedClaim INVALID_CLAIM = new ProcessedClaim(false, false, null, null, null);

    public static ProcessedClaim invalid() {
        return INVALID_CLAIM;
    }
}

// =====================================================================================
// 3. INFRASTRUCTURE LAYER
// =====================================================================================

/**
 * Classe auxiliar responsável pela leitura e parsing do arquivo de entrada INSCLAIM.
 * Encapsula a lógica do parágrafo 5100-Read-INSClaim.
 */
class InsClaimFileReader implements AutoCloseable {
    private final BufferedReader reader;

    public InsClaimFileReader(String filePath) throws IOException {
        this.reader = Files.newBufferedReader(Paths.get(filePath));
    }

    /**
     * Lê a próxima linha do arquivo e a converte em um objeto InsuranceClaim.
     * @return Um Optional contendo o sinistro, ou vazio se o fim do arquivo for alcançado.
     * @throws IOException Se ocorrer um erro de leitura.
     */
    public Optional<InsuranceClaim> readNextClaim() throws IOException {
        String line = reader.readLine();
        if (line == null) {
            // Corresponde a AT END SET WS-INSClaim-EOF TO TRUE
            return Optional.empty();
        }
        // Corresponde a ADD 1 TO WS-INSClaim-Record-Cnt (movido para o ApplicationService)
        return Optional.of(InsuranceClaim.parse(line));
    }

    @Override
    public void close() throws IOException {
        if (reader != null) {
            reader.close();
        }
    }
}

/**
 * Classe auxiliar responsável por formatar e escrever o relatório de saída INSRPT.
 * Encapsula toda a lógica dos parágrafos 6xxx.
 */
class ClaimReportWriter implements AutoCloseable {
    private static final int MAX_LINES_PER_PAGE = 60;

    private final BufferedWriter writer;
    private int lineCount = 0;
    private int pageCount = 0;

    public ClaimReportWriter(String filePath) throws IOException {
        this.writer = Files.newBufferedWriter(Paths.get(filePath));
    }

    /**
     * Escreve o cabeçalho completo de uma nova página.
     * Corresponde a 6110-Write-R1-Page-Header.
     */
    public void writePageHeader() throws IOException {
        pageCount++;
        if (pageCount > 1) {
            writer.write("\f"); // Form feed for new page
        }

        LocalDate today = LocalDate.now();
        String header1 = String.format("Date: %s    Group Claims Daily Totals                                                 Page: %3d",
            today.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")), pageCount);
        String header2 = "All policies STD deductible: .002%";
        String colHeader1 = "                          Policy   First      Last               Renew     Deduc     Co-Pay   Deduc          Claim           Claim";
        String colHeader2 = "Policy Type               Number   Name       Name               Date      Met       Amount   Amount         Amount          Paid";
        String colHeader3 = "----------------------- ---------- ---------- --------------- ---------- ----- ----------- ------ --------------- ---------------";

        writeLine(header1, 0);
        writeLine(header2, 1);
        writeLine("", 1); // Blank line
        writeLine(colHeader1, 1);
        writeLine(colHeader2, 1);
        writeLine(colHeader3, 1);
        lineCount = 6;
    }

    /**
     * Formata e escreve uma linha de detalhe no relatório.
     * Gerencia a paginação automaticamente.
     * Corresponde a 6100-Write-R1 e 6120-Write-R1-Detail.
     *
     * @param detail DTO contendo os dados da linha.
     */
    public void writeDetailLine(ReportDetailLine detail) throws IOException {
        final int lineAdvance = 1;
        if (lineCount + lineAdvance > MAX_LINES_PER_PAGE) {
            writePageHeader();
        }

        String formattedLine = detail.format();
        writeLine(formattedLine, lineAdvance);
        lineCount += lineAdvance;
    }

    /**
     * Escreve o rodapé do relatório com os totais.
     * Corresponde a 6130-Write-R1-Footer.
     *
     * @param summary DTO contendo os totais.
     */
    public void writeFooter(ReportSummary summary) throws IOException {
        if (lineCount + 4 > MAX_LINES_PER_PAGE) {
            writePageHeader();
        }

        writeLine("", 2); // Advance 2 lines
        writeLine(String.format(" Number of Input Records Read:   %3d", summary.getRecordsRead()), 1);
        writeLine(String.format("        Number of Claims Paid:   %3d", summary.getValidClaims()), 1);
        writeLine(String.format("    Number of Claims Not Paid:   %3d", summary.getInvalidClaims()), 1);
    }

    private void writeLine(String line, int linesToAdvance) throws IOException {
        // Emula AFTER ADVANCING
        for (int i = 1; i < linesToAdvance; i++) {
            writer.newLine();
        }
        writer.write(line);
        writer.newLine();
    }

    @Override
    public void close() throws IOException {
        if (writer != null) {
            writer.close();
        }
    }
}

// =====================================================================================
// 4. DATA TRANSFER OBJECTS (DTOs)
// =====================================================================================

/**
 * DTO para transportar os dados de uma linha de detalhe para o {@link ClaimReportWriter}.
 * Substitui a estrutura R1-Detail-Line.
 */
record ReportDetailLine(
    String policyType,
    String policyNumber,
    String insuredFirstName,
    String insuredLastName,
    LocalDate policyBenefitDate,
    boolean deductibleMet,
    BigDecimal copayAmount,
    BigDecimal deductibleAmount,
    BigDecimal claimAmount,
    BigDecimal amountPaid
) {
    private static final DecimalFormat MONEY_FORMAT_COPAY = new DecimalFormat("$####,##0.00");
    private static final DecimalFormat MONEY_FORMAT_DEDUCT = new DecimalFormat("$####0");
    private static final DecimalFormat MONEY_FORMAT_CLAIM = new DecimalFormat("$$#,###,##0.00");
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy/MM/dd");

    /**
     * Formata os dados deste DTO em uma string de largura fixa para o relatório.
     * @return A linha de detalhe formatada.
     */
    public String format() {
        // Formata o número da apólice como no COBOL: XXX-XXX-XXX
        String formattedPolicyNo = String.format("%s-%s-%s",
            policyNumber.substring(0, 1),
            policyNumber.substring(1, 4),
            policyNumber.substring(4, 7)
        );

        return String.format("%-23s %-10s %-10s %-15s %-10s   %-5s %11s %6s %15s %15s",
            policyType,
            formattedPolicyNo,
            insuredFirstName,
            insuredLastName,
            policyBenefitDate.format(DATE_FORMAT),
            deductibleMet ? "Y" : "N",
            MONEY_FORMAT_COPAY.format(copayAmount),
            MONEY_FORMAT_DEDUCT.format(deductibleAmount),
            MONEY_FORMAT_CLAIM.format(claimAmount),
            MONEY_FORMAT_CLAIM.format(amountPaid)
        );
    }
}

/**
 * DTO/Value Object para manter os contadores de resumo do relatório.
 * Substitui os contadores em WS-Counters e WS-Claim-Counters que são usados no rodapé.
 */
class ReportSummary {
    private int recordsRead = 0;
    private int validClaims = 0;
    private int invalidClaims = 0;

    public void incrementRecordsRead() { this.recordsRead++; }
    public void incrementValidClaims() { this.validClaims++; }
    public void incrementInvalidClaims() { this.invalidClaims++; }

    public int getRecordsRead() { return recordsRead; }
    public int getValidClaims() { return validClaims; }
    public int getInvalidClaims() { return invalidClaims; }
}