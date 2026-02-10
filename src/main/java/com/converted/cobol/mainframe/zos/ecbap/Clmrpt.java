package com.converted.cobol.mainframe.zos.ecbap;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Serviço de aplicação principal que orquestra a conversão do programa COBOL CLMRPT.
 * Ele é responsável por coordenar a leitura de dados, o processamento de regras de negócio
 * e a geração do relatório final, delegando as responsabilidades para classes específicas.
 * <p>
 * Substitui o parágrafo COBOL: 0000-Mainline.
 */
public class ClmrptApplicationService {

    private static final String INPUT_FILE_PATH = "insclaim.dat.txt";
    private static final String OUTPUT_FILE_PATH = "insclaim-report.rpt";

    private final ClaimFileRepository claimRepository;
    private final ClaimProcessingService claimProcessingService;
    private final ClaimReportGenerator claimReportGenerator;

    /**
     * Constrói o serviço de aplicação, inicializando suas dependências.
     */
    public ClmrptApplicationService() {
        this.claimRepository = new ClaimFileRepository();
        this.claimProcessingService = new ClaimProcessingService(LocalDate.now());
        this.claimReportGenerator = new ClaimReportGenerator();
    }

    /**
     * Ponto de entrada para a execução do programa.
     *
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        // Para simular o ambiente COBOL, criamos um arquivo de entrada de exemplo.
        createSampleInputFile();
        
        ClmrptApplicationService app = new ClmrptApplicationService();
        app.run();
    }

    /**
     * Orquestra o fluxo principal da aplicação: ler, processar e gerar relatório.
     * <p>
     * Corresponde à lógica de alto nível dos parágrafos 0000-Mainline, 1000-Begin-Job,
     * 2000-Process, e 3000-End-Job.
     */
    public void run() {
        try {
            // 1. Carregar dados (Equivalente a parte de 1000-Begin-Job e 5100-Read-INSClaim)
            List<InsuranceClaim> claims = claimRepository.findAll(INPUT_FILE_PATH);
            
            // 2. Processar regras de negócio (Equivalente a 2000-Process)
            List<ProcessedClaimResult> validResults = new ArrayList<>();
            int invalidClaimCount = 0;

            for (InsuranceClaim claim : claims) {
                ProcessedClaimResult result = claimProcessingService.process(claim);
                if (result.isValid()) {
                    validResults.add(result);
                } else {
                    invalidClaimCount++;
                    // Exibe mensagens de erro no console, como o COBOL fazia com DISPLAY
                    System.out.println("** Invalid Claim **");
                    System.out.println(result.rejectionReason());
                    System.out.println("Policy Number: " + claim.policyNumber());
                    System.out.println();
                }
            }

            // 3. Gerar relatório (Equivalente a 3000-End-Job e parágrafos 6xxx)
            ReportStats stats = new ReportStats(claims.size(), validResults.size(), invalidClaimCount);
            claimReportGenerator.generate(OUTPUT_FILE_PATH, validResults, stats);

            // Mensagem de fim de execução (Equivalente a 6140-Display-EOJ-Messages)
            System.out.println("*** Program CLMRPT - End of Run ***");

        } catch (IOException e) {
            System.err.println("** ERROR **: Application failed.");
            System.err.println("I/O operation failed: " + e.getMessage());
        }
    }

    /**
     * Método auxiliar para criar um arquivo de dados de exemplo para que o programa possa ser executado.
     */
    private static void createSampleInputFile() {
        String content = """
P123456789DOE       JOHN           202501010500000010000002500000150
M987654321SMITH     JANE           2024031510000000050000012000000100
A112233445ROE       RICHARD        2023120107500000000000008000000200
P555667778BROWN     SALLY          2024052025000000200000030000000125
M443322119GREEN     PETER          2024010115000000000000015500000050
P888888888BLACK     WENDY          2026010105000000000000001000000100
""";
        try (PrintWriter out = new PrintWriter(INPUT_FILE_PATH)) {
            out.print(content);
        } catch (IOException e) {
            System.err.println("Could not create sample input file: " + e.getMessage());
        }
    }
}

/**
 * Enum que representa os tipos de apólice de seguro.
 * <p>
 * Derivado das condições 88 (PRIVATE, MEDICARE, AFFORDABLE-CARE) no COBOL.
 */
enum PolicyType {
    PRIVATE('P', "Employer-Private"),
    MEDICARE('M', "Standard Medicare"),
    AFFORDABLE_CARE('A', "Affordable Care Act");

    private final char code;
    private final String description;

    PolicyType(char code, String description) {
        this.code = code;
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    public static PolicyType fromCode(char code) {
        for (PolicyType type : values()) {
            if (type.code == code) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown policy type code: " + code);
    }
}

/**
 * Entidade de domínio que representa uma apólice/reivindicação de seguro.
 * Corresponde a um registro do arquivo INSCLAIM (COPY CLAIMREC).
 * Usamos um record Java 21 para imutabilidade.
 *
 * @param policyType           Tipo da apólice.
 * @param policyNumber         Número da apólice.
 * @param insuredFirstName     Primeiro nome do segurado.
 * @param insuredLastName      Último nome do segurado.
 * @param policyBenefitDate    Data de início dos benefícios da apólice.
 * @param policyAmount         Valor total da cobertura da apólice.
 * @param policyDeductiblePaid Valor da franquia já paga pelo segurado.
 * @param claimAmount          Valor da reivindicação atual.
 * @param policyCoinsurance    Percentual de co-participação.
 */
record InsuranceClaim(
    PolicyType policyType,
    String policyNumber,
    String insuredFirstName,
    String insuredLastName,
    LocalDate policyBenefitDate,
    BigDecimal policyAmount,
    BigDecimal policyDeductiblePaid,
    BigDecimal claimAmount,
    BigDecimal policyCoinsurance
) {}

/**
 * Value Object que encapsula o resultado do processamento de uma reivindicação.
 * Contém o status da validação e os valores calculados.
 *
 * @param originalClaim      A reivindicação original que foi processada.
 * @param isValid            True se a reivindicação for válida para pagamento.
 * @param rejectionReason    Motivo da rejeição, se inválida.
 * @param calculatedPaidAmount Valor calculado a ser pago.
 * @param calculatedCopay      Valor de co-participação calculado.
 * @param calculatedDeductible Valor da franquia calculada para esta reivindicação.
 * @param isDeductibleMet    Indica se a franquia total foi atendida.
 */
record ProcessedClaimResult(
    InsuranceClaim originalClaim,
    boolean isValid,
    String rejectionReason,
    BigDecimal calculatedPaidAmount,
    BigDecimal calculatedCopay,
    BigDecimal calculatedDeductible,
    boolean isDeductibleMet
) {
    // Fábricas estáticas para criar resultados de sucesso ou falha de forma clara.
    public static ProcessedClaimResult success(InsuranceClaim claim, BigDecimal paid, BigDecimal copay, BigDecimal deductible, boolean met) {
        return new ProcessedClaimResult(claim, true, null, paid, copay, deductible, met);
    }

    public static ProcessedClaimResult failure(InsuranceClaim claim, String reason) {
        return new ProcessedClaimResult(claim, false, reason, null, null, null, false);
    }
}

/**
 * Value Object para armazenar as estatísticas finais do relatório.
 *
 * @param totalRecordsRead Total de registros lidos do arquivo de entrada.
 * @param validClaimsCount Total de reivindicações válidas processadas.
 * @param invalidClaimsCount Total de reivindicações inválidas.
 */
record ReportStats(int totalRecordsRead, int validClaimsCount, int invalidClaimsCount) {}

/**
 * Serviço de Domínio responsável por encapsular as regras de negócio para processar uma reivindicação.
 * <p>
 * Contém a lógica dos parágrafos COBOL: 2110-Determine-Claim-Payment, 2111-Check-Benefit-Date,
 * e 2112-Check-Deductible.
 */
class ClaimProcessingService {

    private static final BigDecimal STD_DEDUCTIBLE_RATE = new BigDecimal("0.002");
    private final LocalDate processingDate;

    public ClaimProcessingService(LocalDate processingDate) {
        this.processingDate = Objects.requireNonNull(processingDate);
    }

    /**
     * Processa uma única reivindicação, aplicando todas as regras de negócio.
     *
     * @param claim A reivindicação a ser processada.
     * @return Um {@link ProcessedClaimResult} com o resultado do processamento.
     */
    public ProcessedClaimResult process(InsuranceClaim claim) {
        // Lógica de 2111-Check-Benefit-Date
        if (claim.policyBenefitDate().isAfter(processingDate)) {
            return ProcessedClaimResult.failure(claim, "Policy Not in Effect.");
        }

        // Lógica de 2112-Check-Deductible
        BigDecimal standardDeductible = claim.policyAmount().multiply(STD_DEDUCTIBLE_RATE).setScale(2, RoundingMode.HALF_UP);
        
        BigDecimal remainingDeductible;
        if (claim.policyDeductiblePaid().compareTo(standardDeductible) >= 0) {
            remainingDeductible = BigDecimal.ZERO;
        } else {
            remainingDeductible = standardDeductible.subtract(claim.policyDeductiblePaid());
        }

        BigDecimal copayAmount = claim.claimAmount().multiply(claim.policyCoinsurance()).setScale(2, RoundingMode.HALF_UP);

        BigDecimal paidAmount = claim.claimAmount().subtract(remainingDeductible).subtract(copayAmount);
        
        // Garante que o valor pago não seja negativo.
        if (paidAmount.compareTo(BigDecimal.ZERO) < 0) {
            paidAmount = BigDecimal.ZERO;
        }

        if (paidAmount.compareTo(claim.policyAmount()) > 0) {
            return ProcessedClaimResult.failure(claim, "Claim exceeds Policy Amount.");
        }

        boolean isDeductibleMet = remainingDeductible.compareTo(BigDecimal.ZERO) <= 0;

        return ProcessedClaimResult.success(claim, paidAmount, copayAmount, remainingDeductible, isDeductibleMet);
    }
}

/**
 * Classe de infraestrutura responsável pela leitura e parsing do arquivo de entrada de reivindicações.
 * <p>
 * Substitui a lógica de I/O do parágrafo COBOL 5100-Read-INSClaim.
 */
class ClaimFileRepository {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");

    /**
     * Lê todas as linhas do arquivo de entrada e as converte em uma lista de entidades {@link InsuranceClaim}.
     *
     * @param filePath O caminho para o arquivo de entrada.
     * @return Uma lista de objetos InsuranceClaim.
     * @throws IOException Se ocorrer um erro de I/O.
     */
    public List<InsuranceClaim> findAll(String filePath) throws IOException {
        List<InsuranceClaim> claims = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(Paths.get(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                claims.add(parseLine(line));
            }
        }
        return claims;
    }

    /**
     * Faz o parsing de uma única linha do arquivo de dados para um objeto InsuranceClaim.
     * A estrutura é inferida do uso dos campos no programa COBOL.
     */
    private InsuranceClaim parseLine(String line) {
        // Simulação da estrutura do COPYBOOK CLAIMREC
        return new InsuranceClaim(
            PolicyType.fromCode(line.charAt(0)),                                  // POLICY-TYPE-CODE
            line.substring(1, 10).trim(),                                         // INSURED-POLICY-NO
            line.substring(10, 20).trim(),                                        // INSURED-FIRST-NAME
            line.substring(20, 35).trim(),                                        // INSURED-LAST-NAME
            LocalDate.parse(line.substring(35, 43), DATE_FORMATTER),              // POLICY-BENEFIT-DATE-NUM
            new BigDecimal(line.substring(43, 50)).movePointLeft(2), // POLICY-AMOUNT (9(5)V99)
            new BigDecimal(line.substring(50, 57)).movePointLeft(2), // POLICY-DEDUCTIBLE-PAID (9(5)V99)
            new BigDecimal(line.substring(57, 66)).movePointLeft(2), // CLAIM-AMOUNT (9(7)V99)
            new BigDecimal(line.substring(66, 69)).movePointLeft(3)  // POLICY-COINSURANCE (V999)
        );
    }
}

/**
 * Classe de infraestrutura responsável por gerar o arquivo de relatório formatado.
 * <p>
 * Encapsula toda a lógica de formatação e escrita contida nos parágrafos COBOL da série 6xxx.
 */
class ClaimReportGenerator {

    private static final int MAX_LINES_PER_PAGE = 60;
    private static final DateTimeFormatter HEADER_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DecimalFormat MONEY_FORMAT_COPAY = new DecimalFormat("$####,##0.00");
    private static final DecimalFormat MONEY_FORMAT_DEDUCTIBLE = new DecimalFormat("$####0");
    private static final DecimalFormat MONEY_FORMAT_CLAIM = new DecimalFormat("$$#,###,##0.00");

    private PrintWriter writer;
    private int lineCount;
    private int pageCount;

    /**
     * Gera o relatório completo com base nos resultados processados e estatísticas.
     *
     * @param filePath O caminho para o arquivo de saída.
     * @param validResults A lista de reivindicações válidas a serem impressas.
     * @param stats As estatísticas finais do processamento.
     * @throws IOException Se ocorrer um erro de I/O.
     */
    public void generate(String filePath, List<ProcessedClaimResult> validResults, ReportStats stats) throws IOException {
        try (PrintWriter printWriter = new PrintWriter(Files.newBufferedWriter(Paths.get(filePath)))) {
            this.writer = printWriter;
            this.lineCount = 0;
            this.pageCount = 0;

            // Lógica de 6101-Setup-R1 e 6110-Write-R1-Page-Header
            writePageHeader();

            // Lógica de 6120-Write-R1-Detail em um loop
            for (ProcessedClaimResult result : validResults) {
                writeDetailLine(result);
            }

            // Lógica de 6130-Write-R1-Footer
            writeFooter(stats);
        }
    }

    private void writePageHeader() {
        pageCount++;
        // R1-Page-Header
        writer.printf("Date: %-29s    Group Claims Daily Totals     %49sPage: %3d%n",
            HEADER_DATE_FORMATTER.format(LocalDate.now()), " ", pageCount);
        // R1-Page-Header2
        writer.println("All policies STD deductible: .002%");
        writer.println(); // AFTER ADVANCING 2
        // R1-Column-Header1
        writer.println("                         Policy   First      Last               Renew    Deduc   Co-Pay  Deduc        Claim         Claim");
        // R1-Column-Header2
        writer.println("Policy Type               Number   Name       Name               Date     Met     Amount  Amount       Amount        Paid");
        // R1-Column-Header3
        writer.println("----------------------- ---------- ---------- --------------- ---------- ----- ----------- ------ --------------- ---------------");
        lineCount = 6; // Aproximação do número de linhas do cabeçalho
    }

    private void writeDetailLine(ProcessedClaimResult result) {
        if (lineCount + 1 > MAX_LINES_PER_PAGE) {
            writer.print("\f"); // Form feed para nova página
            writePageHeader();
        }

        InsuranceClaim claim = result.originalClaim();
        
        // Formatação do número da apólice (lógica de 2120-Move-Fixed-Fields)
        String formattedPolicyNo = String.format("%s-%s-%s",
            claim.policyNumber().substring(0, 1),
            claim.policyNumber().substring(1, 4),
            claim.policyNumber().substring(4, 7));

        String detailLine = String.format("%-23s %-10s %-10s %-15s %-10s   %-5s %11s %6s %15s %15s",
            claim.policyType().getDescription(),
            formattedPolicyNo,
            claim.insuredFirstName(),
            claim.insuredLastName(),
            claim.policyBenefitDate().format(DateTimeFormatter.ofPattern("yyyy/MM/dd")),
            result.isDeductibleMet() ? "Y" : "N",
            MONEY_FORMAT_COPAY.format(result.calculatedCopay()),
            MONEY_FORMAT_DEDUCTIBLE.format(result.calculatedDeductible()),
            MONEY_FORMAT_CLAIM.format(claim.claimAmount()),
            MONEY_FORMAT_CLAIM.format(result.calculatedPaidAmount())
        );
        
        writer.println(detailLine);
        lineCount++;
    }

    private void writeFooter(ReportStats stats) {
        if (lineCount + 4 > MAX_LINES_PER_PAGE) {
            writer.print("\f");
            writePageHeader();
        }
        
        writer.println(); // AFTER ADVANCING 2
        // R1-Footer1
        writer.printf(" Number of Input Records Read:   %3d%n", stats.totalRecordsRead());
        // R1-Footer2
        writer.printf("        Number of Claims Paid:   %3d%n", stats.validClaimsCount());
        // R1-Footer3
        writer.printf("    Number of Claims Not Paid:   %3d%n", stats.invalidClaimsCount());
    }
}