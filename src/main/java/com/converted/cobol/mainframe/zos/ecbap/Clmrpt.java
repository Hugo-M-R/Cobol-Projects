package com.converted.cobol.mainframe.zos.ecbap;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Objects;
import java.util.stream.Stream;

// =====================================================================================
// APPLICATION LAYER
// =====================================================================================

/**
 * Serviço de aplicação principal que orquestra a conversão do programa COBOL CLMRPT.
 * Substitui a PROCEDURE DIVISION 0000-Mainline.
 * Responsável pelo fluxo de alto nível: ler dados, processar e gerar o relatório.
 */
public class ClmrptApplicationService {

    // Simula os DDNAMES do JCL
    private static final String INSCLAIM_FILE_PATH = "insclaim.dat.txt";
    private static final String INSRPT_FILE_PATH = "insclaim-report.rpt";

    private final ClaimRepository claimRepository;
    private final ClaimProcessingService claimProcessingService;
    private final ClaimReportGenerator claimReportGenerator;

    /**
     * Constrói o serviço de aplicação, inicializando suas dependências.
     * @param claimRepository Repositório para ler os dados de sinistros.
     * @param claimProcessingService Serviço de domínio para aplicar as regras de negócio.
     * @param claimReportGenerator Gerador para criar o arquivo de relatório de saída.
     */
    public ClmrptApplicationService(ClaimRepository claimRepository,
                                    ClaimProcessingService claimProcessingService,
                                    ClaimReportGenerator claimReportGenerator) {
        this.claimRepository = Objects.requireNonNull(claimRepository);
        this.claimProcessingService = Objects.requireNonNull(claimProcessingService);
        this.claimReportGenerator = Objects.requireNonNull(claimReportGenerator);
    }

    /**
     * Ponto de entrada da aplicação. Instancia o serviço e executa o processo.
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        try {
            // Injeção de dependência manual para as implementações de infraestrutura.
            ClaimRepository repository = new FileClaimRepository(INSCLAIM_FILE_PATH);
            ClaimReportGenerator reportGenerator = new ClaimReportGenerator(INSRPT_FILE_PATH);
            ClaimProcessingService processingService = new ClaimProcessingService();

            ClmrptApplicationService app = new ClmrptApplicationService(repository, processingService, reportGenerator);
            app.run();

        } catch (IOException e) {
            System.err.println("** ERRO FATAL **: Não foi possível inicializar os recursos da aplicação.");
            System.err.println("Detalhes: " + e.getMessage());
            // No COBOL, isso seria um GOBACK com um return code diferente de zero.
        }
    }

    /**
     * Executa o fluxo principal do processo de geração de relatório de sinistros.
     * Orquestra a leitura, processamento e escrita, similar ao 0000-Mainline.
     */
    public void run() {
        // Corresponde a 1000-Begin-Job (parcialmente)
        LocalDate currentDate = LocalDate.now();
        ReportSummary summary = new ReportSummary();

        // O try-with-resources gerencia o fechamento do relatório (CLOSE INSRPT)
        try (claimReportGenerator) {
            // Corresponde a 6101-Setup-R1 e 6110-Write-R1-Page-Header
            claimReportGenerator.startReport(currentDate);

            // Corresponde a 2000-Process e 5100-Read-INSClaim
            try (Stream<InsuranceClaim> claims = claimRepository.findAll()) {
                claims.forEach(claim -> {
                    summary.incrementTotalRead();

                    // Corresponde a 2100-Process-Claims
                    ProcessedClaim processedClaim = claimProcessingService.process(claim, currentDate);

                    if (processedClaim.isValid()) {
                        summary.incrementTotalPaid();
                        // Corresponde a 2120-Move-Fixed-Fields e 6100-Write-R1
                        claimReportGenerator.addClaimDetail(processedClaim, claim);
                    } else {
                        summary.incrementTotalNotPaid();
                        // A lógica de log de sinistros inválidos está no serviço de domínio
                    }
                });
            } catch (IOException e) {
                System.err.println("** ERRO **: Falha ao ler o arquivo de sinistros: " + INSCLAIM_FILE_PATH);
                System.err.println("Detalhes: " + e.getMessage());
            }

            // Corresponde a 3000-End-Job
            claimReportGenerator.endReport(summary);

        } catch (IOException e) {
            System.err.println("** ERRO **: Falha ao escrever o arquivo de relatório: " + INSRPT_FILE_PATH);
            System.err.println("Detalhes: " + e.getMessage());
        }
    }
}

// =====================================================================================
// DOMAIN LAYER
// =====================================================================================

/**
 * Enum que representa os tipos de apólice, substituindo as condições 88.
 */
enum PolicyType {
    PRIVATE('P', "Employer-Private"),
    MEDICARE('M', "Standard Medicare"),
    AFFORDABLE_CARE('A', "Affordable Care Act"),
    UNKNOWN(' ', "Unknown Policy Type");

    private final char code;
    private final String description;

    PolicyType(char code, String description) {
        this.code = code;
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    /**
     * Converte um código de caractere do arquivo de entrada para o tipo de apólice correspondente.
     * @param code O caractere lido do arquivo.
     * @return O enum PolicyType correspondente.
     */
    public static PolicyType fromCode(char code) {
        for (PolicyType type : values()) {
            if (type.code == code) {
                return type;
            }
        }
        return UNKNOWN;
    }
}

/**
 * Entidade de Domínio que representa um sinistro lido do arquivo de entrada (INSCLAIM).
 * Esta classe é imutável, modelada como um record Java 21.
 * Corresponde à estrutura do `COPY CLAIMREC`.
 */
record InsuranceClaim(
    String policyNumber,
    String lastName,
    String firstName,
    PolicyType policyType,
    LocalDate benefitDate,
    BigDecimal policyAmount,
    BigDecimal deductiblePaid,
    BigDecimal claimAmount,
    BigDecimal coInsurance
) {}

/**
 * Value Object que representa o resultado do processamento de um sinistro.
 * Contém os valores calculados e o status de validade.
 */
record ProcessedClaim(
    boolean isValid,
    String invalidReason,
    boolean isDeductibleMet,
    BigDecimal deductibleAmount,
    BigDecimal copayAmount,
    BigDecimal paidAmount
) {}

/**
 * Serviço de Domínio responsável por encapsular as regras de negócio de processamento de sinistros.
 * Contém a lógica dos parágrafos 2110, 2111 e 2112.
 */
class ClaimProcessingService {

    private static final BigDecimal STD_DEDUCTIBLE_RATE = new BigDecimal("0.002");

    /**
     * Processa um único sinistro, aplicando todas as regras de validação e cálculo.
     * @param claim O sinistro original lido do arquivo.
     * @param currentDate A data atual para comparação.
     * @return Um objeto {@link ProcessedClaim} com os resultados.
     */
    public ProcessedClaim process(InsuranceClaim claim, LocalDate currentDate) {
        // Corresponde a 2111-Check-Benefit-Date
        if (claim.benefitDate().isAfter(currentDate)) {
            logInvalidClaim(claim.policyNumber(), "Policy Not in Effect.");
            return new ProcessedClaim(false, "Policy not yet in effect", false, null, null, null);
        }

        // Corresponde a 2112-Check-Deductible
        // COMPUTE WS-Claim-Deductible-Amt ROUNDED = Policy-Amount * .002
        BigDecimal calculatedDeductible = claim.policyAmount().multiply(STD_DEDUCTIBLE_RATE)
                .setScale(2, RoundingMode.HALF_UP);

        // IF Policy-Deductible-Paid > WS-Claim-Deductible-Amt ...
        if (claim.deductiblePaid().compareTo(calculatedDeductible) > 0) {
            calculatedDeductible = BigDecimal.ZERO;
        } else {
            // SUBTRACT Policy-Deductible-Paid FROM WS-Claim-Deductible-Amt
            calculatedDeductible = calculatedDeductible.subtract(claim.deductiblePaid());
        }

        // COMPUTE WS-Claim-CoPay-Amt ROUNDED = Claim-Amount * Policy-Coinsurance
        BigDecimal copayAmount = claim.claimAmount().multiply(claim.coInsurance())
                .setScale(2, RoundingMode.HALF_UP);

        // COMPUTE WS-Claim-Paid-Amt = Claim-Amount - WS-Claim-Deductible-Amt - WS-Claim-CoPay-Amt
        BigDecimal paidAmount = claim.claimAmount()
                .subtract(calculatedDeductible)
                .subtract(copayAmount);

        // IF WS-Claim-Paid-Amt > Policy-Amount
        if (paidAmount.compareTo(claim.policyAmount()) > 0) {
            logInvalidClaim(claim.policyNumber(), "Claim exceeds Policy Amount.");
            return new ProcessedClaim(false, "Paid amount exceeds policy limit", false, null, null, null);
        }

        boolean deductibleMet = calculatedDeductible.compareTo(BigDecimal.ZERO) <= 0;

        return new ProcessedClaim(true, null, deductibleMet, calculatedDeductible, copayAmount, paidAmount);
    }

    /**
     * Exibe uma mensagem no console para sinistros inválidos, replicando o comportamento do COBOL.
     * @param policyNumber O número da apólice.
     * @param reason O motivo da invalidade.
     */
    private void logInvalidClaim(String policyNumber, String reason) {
        System.out.println("** Invalid Claim **");
        System.out.println(reason);
        System.out.println("Policy Number: " + policyNumber);
        System.out.println();
    }
}

// =====================================================================================
// INFRASTRUCTURE LAYER
// =====================================================================================

/**
 * Interface que define o contrato para obter dados de sinistros.
 * Abstrai a origem dos dados (arquivo, banco de dados, etc.).
 */
interface ClaimRepository {
    /**
     * Retorna todos os sinistros da fonte de dados como um Stream.
     * @return Um Stream de objetos {@link InsuranceClaim}.
     * @throws IOException Se ocorrer um erro de I/O ao ler os dados.
     */
    Stream<InsuranceClaim> findAll() throws IOException;
}

/**
 * Implementação de {@link ClaimRepository} que lê os dados de um arquivo de texto com formato fixo.
 * Encapsula a lógica do parágrafo 5100-Read-INSClaim.
 */
class FileClaimRepository implements ClaimRepository {

    private final Path filePath;
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");

    public FileClaimRepository(String path) {
        this.filePath = Paths.get(path);
    }

    @Override
    public Stream<InsuranceClaim> findAll() throws IOException {
        return Files.lines(filePath).map(this::parseLine);
    }

    /**
     * Converte uma única linha do arquivo de entrada em um objeto {@link InsuranceClaim}.
     * A estrutura do registro é inferida do programa COBOL.
     *
     * Layout inferido do `COPY CLAIMREC`:
     *  - 0-8   (9 chars):   Policy Number (PIC X(9))
     *  - 9-23  (15 chars):  Last Name (PIC X(15))
     *  - 24-33 (10 chars):  First Name (PIC X(10))
     *  - 34    (1 char):    Policy Type (PIC X)
     *  - 35-42 (8 chars):   Benefit Date (PIC 9(8)) - YYYYMMDD
     *  - 43-51 (9 chars):   Policy Amount (PIC 9(7)V99)
     *  - 52-60 (9 chars):   Deductible Paid (PIC 9(7)V99)
     *  - 61-69 (9 chars):   Claim Amount (PIC 9(7)V99)
     *  - 70-71 (2 chars):   Co-Insurance (PIC V99)
     *
     * @param line A linha de texto do arquivo.
     * @return Um objeto {@link InsuranceClaim} populado.
     */
    private InsuranceClaim parseLine(String line) {
        return new InsuranceClaim(
            line.substring(0, 9).trim(),
            line.substring(9, 24).trim(),
            line.substring(24, 34).trim(),
            PolicyType.fromCode(line.charAt(34)),
            LocalDate.parse(line.substring(35, 43), DATE_FORMATTER),
            parseCobolDecimal(line.substring(43, 52), 2),
            parseCobolDecimal(line.substring(52, 61), 2),
            parseCobolDecimal(line.substring(61, 70), 2),
            parseCobolDecimal(line.substring(70, 72), 2)
        );
    }

    /**
     * Utilitário para converter uma string numérica (sem ponto decimal) em um BigDecimal.
     * @param value A string numérica.
     * @param scale O número de casas decimais.
     * @return O BigDecimal correspondente.
     */
    private BigDecimal parseCobolDecimal(String value, int scale) {
        return new BigDecimal(value).movePointLeft(scale);
    }
}

/**
 * Classe responsável por gerar o relatório de texto formatado.
 * Encapsula toda a lógica dos parágrafos 6xxx.
 * Implementa AutoCloseable para garantir que o arquivo de saída seja fechado corretamente.
 */
class ClaimReportGenerator implements AutoCloseable {

    private static final int MAX_LINES_PER_PAGE = 60;

    private final PrintWriter writer;
    private int lineCount = 0;
    private int pageCount = 0;
    private LocalDate reportDate;

    // Formatadores para valores monetários, replicando as máscaras PIC
    private final DecimalFormat copayFormat = new DecimalFormat("$####,##0.00");
    private final DecimalFormat deductibleFormat = new DecimalFormat("$####");
    private final DecimalFormat claimAmountFormat = new DecimalFormat("$$#,###,##0.00");

    public ClaimReportGenerator(String filePath) throws IOException {
        this.writer = new PrintWriter(new FileWriter(filePath));
    }

    /**
     * Inicia o relatório, definindo a data e escrevendo o primeiro cabeçalho de página.
     * Corresponde a 6101-Setup-R1 e 6110-Write-R1-Page-Header.
     * @param reportDate A data a ser exibida no cabeçalho.
     */
    public void startReport(LocalDate reportDate) {
        this.reportDate = reportDate;
        writePageHeader();
    }

    /**
     * Adiciona uma linha de detalhe ao relatório para um sinistro processado.
     * Gerencia a quebra de página se necessário.
     * Corresponde a 6100-Write-R1 e 6120-Write-R1-Detail.
     * @param processed O sinistro com os valores calculados.
     * @param original O sinistro original com os dados do segurado.
     */
    public void addClaimDetail(ProcessedClaim processed, InsuranceClaim original) {
        if (lineCount >= MAX_LINES_PER_PAGE) {
            writePageHeader();
        }

        // Corresponde a 2120-Move-Fixed-Fields e R1-Detail-Line
        String detailLine = String.format("%-23s %-1s %-9s %-2s %-10s %-1s %-15s %-1s %-10s %-3s %-1s %-3s %12s %-2s %6s %-4s %15s %-3s %15s",
            original.policyType().getDescription(),
            "", // FILLER
            formatPolicyNumber(original.policyNumber()),
            "", // FILLER
            original.firstName(),
            "", // FILLER
            original.lastName(),
            "", // FILLER
            original.benefitDate().format(DateTimeFormatter.ofPattern("yyyy/MM/dd")),
            "", // FILLER
            processed.isDeductibleMet() ? "Y" : "N",
            "", // FILLER
            copayFormat.format(processed.copayAmount()),
            "", // FILLER
            deductibleFormat.format(processed.deductibleAmount()),
            "", // FILLER
            claimAmountFormat.format(original.claimAmount()),
            "", // FILLER
            claimAmountFormat.format(processed.paidAmount())
        );

        writer.println(detailLine);
        lineCount++;
    }

    /**
     * Finaliza o relatório, escrevendo o rodapé com os totais.
     * Corresponde a 6130-Write-R1-Footer.
     * @param summary O objeto com os contadores finais.
     */
    public void endReport(ReportSummary summary) {
        // Verifica se o rodapé cabe na página atual
        if (lineCount + 4 > MAX_LINES_PER_PAGE) {
            writePageHeader();
        }

        writer.println();
        writer.println();
        writer.printf(" Number of Input Records Read:  %3d%n", summary.getTotalRead());
        writer.printf("        Number of Claims Paid:  %3d%n", summary.getTotalPaid());
        writer.printf("    Number of Claims Not Paid:  %3d%n", summary.getTotalNotPaid());

        // Corresponde a 6140-Display-EOJ-Messages
        System.out.println("*** Program CLMRPT - End of Run ***");
    }

    @Override
    public void close() {
        if (writer != null) {
            writer.close();
        }
    }

    /**
     * Escreve o cabeçalho completo da página, incluindo títulos e colunas.
     * Corresponde a 6110-Write-R1-Page-Header.
     */
    private void writePageHeader() {
        pageCount++;
        if (pageCount > 1) {
            writer.print("\f"); // Form feed para nova página
        }

        // R1-Page-Header
        writer.printf("Date: %s%21s    Group Claims Daily Totals     %49sPage: %3d%n",
            reportDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")), "", "", pageCount);

        // R1-Page-Header2
        writer.println("All policies STD deductible: .002%");
        writer.println();

        // R1-Column-Header1, R1-Column-Header2, R1-Column-Header3
        writer.println("                         Policy   First      Last               Renew     Deduc     Co-Pay   Deduc           Claim           Claim");
        writer.println("Policy Type               Number   Name       Name               Date      Met       Amount   Amount          Amount          Paid");
        writer.println("----------------------- ---------- ---------- --------------- ---------- ----- ----------- ------ --------------- ---------------");

        lineCount = 6; // Número de linhas consumidas pelo cabeçalho
    }

    /**
     * Formata o número da apólice de XXXXXXXXX para X-XXX-XXX.
     * Corresponde à lógica STRING em 2120-Move-Fixed-Fields.
     * @param policyNumber O número da apólice de 9 dígitos.
     * @return O número formatado.
     */
    private String formatPolicyNumber(String policyNumber) {
        if (policyNumber == null || policyNumber.length() != 9) {
            return String.format("%-9s", policyNumber); // Retorna como está se o formato for inesperado
        }
        return String.format("%s-%s-%s",
            policyNumber.substring(0, 1),
            policyNumber.substring(1, 4),
            policyNumber.substring(4, 9)); // COBOL era (5:3), mas o resto é 5, então (5:5)
    }
}

/**
 * Classe auxiliar para manter os contadores do relatório.
 * Substitui os contadores em WS-Counters e WS-Claim-Counters.
 * É uma classe mutável para facilitar a acumulação de totais.
 */
class ReportSummary {
    private int totalRead = 0;
    private int totalPaid = 0;
    private int totalNotPaid = 0;

    public void incrementTotalRead() { totalRead++; }
    public void incrementTotalPaid() { totalPaid++; }
    public void incrementTotalNotPaid() { totalNotPaid++; }

    public int getTotalRead() { return totalRead; }
    public int getTotalPaid() { return totalPaid; }
    public int getTotalNotPaid() { return totalNotPaid; }
}