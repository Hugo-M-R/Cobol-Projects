package com.converted.cobol.mainframe.zos.ecbap;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Stream;

// =====================================================================================
// APPLICATION SERVICE (MAIN ORCHESTRATOR)
// =====================================================================================

/**
 * Serviço de aplicação principal que orquestra a conversão do programa COBOL HOSPEDIT.
 * Responsável pelo fluxo de alto nível: inicialização, processamento de registros e finalização.
 * Corresponde ao parágrafo 0000-Mainline do COBOL.
 */
public class HospeditApplicationService {

    // Dependências injetadas via construtor para desacoplamento.
    private final InsuranceTypeRepository insuranceTypeRepository;
    private final PatientFileProcessor patientFileProcessor;
    private final PatientValidationService validationService;
    private final BillingService billingService;
    private final ReportGenerator reportGenerator;

    /**
     * Construtor que inicializa todos os serviços e repositórios necessários.
     */
    public HospeditApplicationService() {
        // Em uma aplicação real, isso seria feito por um framework de injeção de dependência.
        this.insuranceTypeRepository = new FileInsuranceTypeRepository(FilePaths.INS_TYPE_FILE);
        this.validationService = new PatientValidationService();
        this.billingService = new BillingService();
        
        // File handlers são criados aqui para serem passados e gerenciados centralmente.
        try {
            this.reportGenerator = new ReportGenerator(FilePaths.REPORT_FILE);
            this.patientFileProcessor = new PatientFileProcessor(
                FilePaths.INPUT_FILE,
                FilePaths.OUTPUT_FILE,
                FilePaths.ERROR_FILE
            );
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to initialize file handlers", e);
        }
    }

    /**
     * Ponto de entrada para a execução da lógica de negócio.
     * Orquestra o carregamento de dados, processamento em lote e geração de saídas.
     */
    public void run() {
        // Usando try-with-resources para garantir que todos os arquivos sejam fechados.
        try (reportGenerator; patientFileProcessor) {
            initialize();
            processRecords();
            generateFooter();
        } catch (Exception e) {
            System.err.println("An unrecoverable error occurred during processing: " + e.getMessage());
            e.printStackTrace();
        } finally {
            System.out.println("*** Program HOSPEDIT - End of Run ***");
        }
    }

    /**
     * Etapa de inicialização: carrega dados de lookup e prepara o relatório.
     * Corresponde a partes de 1000-Begin-Job.
     */
    private void initialize() throws IOException {
        System.out.println("Initializing process...");
        reportGenerator.writePageHeader();
    }

    /**
     * Processa todos os registros do arquivo de entrada.
     * Corresponde ao loop em 2000-Process.
     */
    private void processRecords() {
        System.out.println("Processing patient records...");
        Set<String> validInsuranceTypes = insuranceTypeRepository.loadInsuranceTypes();
        ProcessingStats stats = new ProcessingStats(validInsuranceTypes);

        try (Stream<String> lines = patientFileProcessor.streamInputRecords()) {
            lines.forEach(line -> {
                stats.incrementTotalRecordsRead();
                PatientRecord patient = PatientFileParser.parse(line);
                
                ValidationResult validationResult = validationService.validate(patient, validInsuranceTypes);

                if (validationResult.isValid()) {
                    processValidRecord(patient, stats);
                } else {
                    processInvalidRecord(line, stats, validationResult);
                }
            });
        } catch (UncheckedIOException e) {
            System.err.println("Error reading input file: " + e.getMessage());
        }
        
        // Após o processamento de todos os registros, o estado final das estatísticas é usado para o rodapé.
        stats.setFinalStatsForReport(reportGenerator);
    }

    /**
     * Processa um único registro de paciente válido.
     * Corresponde à lógica dentro do IF WS-INFile-Valid em 2100-Process-INFile-Records.
     * @param patient O registro do paciente validado.
     * @param stats O objeto de estatísticas para atualização.
     */
    private void processValidRecord(PatientRecord patient, ProcessingStats stats) {
        stats.incrementValidRecords();
        stats.updatePatientTypeCounters(patient.getPatientType());
        stats.updateNetworkCounters(patient.getNetworkStatus());
        stats.updateInsuranceTypeCount(patient.getInsuranceType());

        BillingResult billingResult = billingService.calculate(patient);
        stats.addToGrossTotal(billingResult.dailyAmount());

        reportGenerator.writeDetailLine(patient, billingResult);
        
        ProcessedPatientRecord processedRecord = ProcessedPatientRecord.from(patient, billingResult);
        patientFileProcessor.writeValidRecord(processedRecord.toFileString());
    }

    /**
     * Processa um único registro de paciente inválido.
     * Corresponde à lógica do ELSE em 2100-Process-INFile-Records.
     * @param rawLine A linha original do arquivo de entrada.
     * @param stats O objeto de estatísticas para atualização.
     * @param validationResult O resultado da validação contendo os erros.
     */
    private void processInvalidRecord(String rawLine, ProcessingStats stats, ValidationResult validationResult) {
        stats.incrementInvalidRecords();
        System.err.println("*** Warning *** Invalid Patient Record found.");
        validationResult.getErrors().forEach(System.err::println);
        System.err.println("* Record not processed: " + rawLine);
        System.err.println();
        patientFileProcessor.writeErrorRecord(rawLine);
    }

    /**
     * Gera a seção final do relatório (rodapé).
     * Corresponde a 3000-End-Job e 6130-Write-R1-Footer.
     */
    private void generateFooter() {
        System.out.println("Generating report footer...");
        reportGenerator.writeFooter();
    }

    /**
     * Método principal da aplicação. Apenas instancia e executa o serviço de aplicação.
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        new HospeditApplicationService().run();
    }
}

// =====================================================================================
// DOMAIN MODEL (ENTITIES AND VALUE OBJECTS)
// =====================================================================================

/**
 * Entidade que representa um registro de paciente do arquivo de entrada.
 * Contém todos os dados brutos e lógicos de um paciente.
 * @param accountNumber Número da conta (identidade).
 * @param name Nome do paciente.
 * @param phoneNumber Número de telefone.
 * @param patientType Tipo de paciente (Internado/Externo).
 * @param bedId Identificador do leito.
 * @param admissionDate Data de admissão.
 * @param amountPerDay Custo diário.
 * @param diagnosisCode Código de diagnóstico.
 * @param insuranceType Tipo de seguro.
 * @param lengthOfStay Duração da estadia.
 * @param networkStatus Status da rede (Dentro/Fora).
 * @param coPay Valor do co-pagamento.
 * @param deductible Valor da franquia.
 * @param totalAmount Valor total (não utilizado nos cálculos principais, mas presente nos dados).
 */
record PatientRecord(
    String accountNumber,
    PatientName name,
    PhoneNumber phoneNumber,
    PatientType patientType,
    int bedId,
    LocalDate admissionDate,
    BigDecimal amountPerDay,
    int diagnosisCode,
    String insuranceType,
    int lengthOfStay,
    NetworkStatus networkStatus,
    BigDecimal coPay,
    BigDecimal deductible,
    BigDecimal totalAmount
) {}

/**
 * Value Object para representar o nome de um paciente.
 * @param firstName Primeiro nome.
 * @param lastName Sobrenome.
 */
record PatientName(String firstName, String lastName) {
    public String fullName() {
        return (firstName + " " + lastName).trim();
    }
}

/**
 * Value Object para representar um número de telefone.
 * @param number O número de 10 dígitos.
 */
record PhoneNumber(String number) {
    /**
     * Formata o número de telefone no padrão (XXX) XXX-XXXX.
     * Corresponde à lógica STRING em 2110-Move-Static-Fields.
     * @return O número de telefone formatado.
     */
    public String formatted() {
        if (number == null || number.length() != 10) {
            return number != null ? number : "";
        }
        return String.format("(%s) %s-%s",
            number.substring(0, 3),
            number.substring(3, 6),
            number.substring(6, 10)
        );
    }
}

/**
 * Enum para representar o tipo de paciente (In-patient/Out-patient).
 * Corresponde a FD-INFile-Patient-Type.
 */
enum PatientType {
    IN_PATIENT("I", "In"),
    OUT_PATIENT("O", "Out");

    public final String code;
    public final String description;

    PatientType(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public static PatientType fromCode(String code) {
        for (PatientType type : values()) {
            if (type.code.equalsIgnoreCase(code)) {
                return type;
            }
        }
        return null; // Será tratado como inválido pelo serviço de validação
    }
}

/**
 * Enum para representar o status da rede do paciente (In-network/Out-of-network).
 * Corresponde a FD-INFile-Patient-In-Out-Net.
 */
enum NetworkStatus {
    IN_NETWORK("N", "Net"),
    OUT_OF_NETWORK("O", "Out");

    public final String code;
    public final String description;

    NetworkStatus(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public static NetworkStatus fromCode(String code) {
        for (NetworkStatus status : values()) {
            if (status.code.equalsIgnoreCase(code)) {
                return status;
            }
        }
        return null; // Será tratado como inválido
    }
}

/**
 * Value Object para representar um registro processado para o arquivo de saída.
 * Corresponde a WS-OutFile-Record.
 */
record ProcessedPatientRecord(
    String patientNum,
    String patientName,
    String patientPhone,
    String patientType,
    int bedId,
    String currentDate,
    BigDecimal amountPerDay,
    int insuranceCoveragePercent,
    String insuranceType,
    int lengthOfStay
) {
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("MM/dd/yy");

    /**
     * Factory method para criar um registro de saída a partir do domínio.
     */
    public static ProcessedPatientRecord from(PatientRecord patient, BillingResult billingResult) {
        return new ProcessedPatientRecord(
            patient.accountNumber(),
            patient.name().fullName(),
            patient.phoneNumber().number(),
            patient.patientType().code,
            patient.bedId(),
            LocalDate.now().format(DATE_FORMATTER),
            billingResult.totalAmountPlusDaily(), // Corresponde a FD-INFile-Patient-Tot-Amt + FD-INFile-Patient-Amt-PDay
            BillingService.INSURANCE_COVERAGE_PERCENT,
            patient.insuranceType(),
            patient.lengthOfStay() + 1 // Corresponde a ADD +1 TO FD-INFile-Patient-Stay-LTH
        );
    }

    /**
     * Formata o registro para a linha de 85 bytes do arquivo de saída.
     */
    public String toFileString() {
        // Formatação dos campos para o layout de arquivo de largura fixa.
        String formattedBedId = String.format("%4s", bedId == 0 ? "" : bedId).replace(' ', ' ');
        String formattedAmount = new DecimalFormat("$$$,$$0.00").format(amountPerDay);

        return String.format("%-5s  %-20s%-10s  %-2s%4s  %-8s  %-10s  %03d  %-4s%03d    ",
            patientNum,
            patientName.length() > 20 ? patientName.substring(0, 20) : patientName,
            patientPhone,
            patientType,
            formattedBedId,
            currentDate,
            formattedAmount,
            insuranceCoveragePercent,
            insuranceType,
            lengthOfStay
        );
    }
}

/**
 * Value Object para encapsular o resultado dos cálculos de faturamento.
 */
record BillingResult(BigDecimal dailyAmount, BigDecimal dailyCoPay, BigDecimal totalAmountPlusDaily) {}

/**
 * Value Object para encapsular o resultado de uma validação.
 */
record ValidationResult(boolean isValid, List<String> errors) {
    public static ValidationResult valid() {
        return new ValidationResult(true, new ArrayList<>());
    }

    public List<String> getErrors() {
        return errors;
    }
}

// =====================================================================================
// DOMAIN SERVICES
// =====================================================================================

/**
 * Serviço de domínio responsável por validar um registro de paciente.
 * Encapsula as regras de negócio de 2180-Validate-INFile-Record.
 */
class PatientValidationService {
    /**
     * Valida um registro de paciente com base em um conjunto de regras.
     * @param patient O registro a ser validado.
     * @param validInsuranceTypes Um conjunto de códigos de seguro válidos.
     * @return Um ValidationResult indicando sucesso ou falha com detalhes.
     */
    public ValidationResult validate(PatientRecord patient, Set<String> validInsuranceTypes) {
        List<String> errors = new ArrayList<>();

        // 2181-Validate-INS-Type
        if (!validInsuranceTypes.contains(patient.insuranceType())) {
            errors.add("Insurance Type not found: " + patient.insuranceType());
        }

        // 2182-Validate-Patient-Type
        if (patient.patientType() == null) {
            errors.add("Patient Type was not valid: " + PatientFileParser.lastParsedPatientTypeCode);
        }

        // 2183-Validate-Network
        if (patient.networkStatus() == null) {
            errors.add("Patient Network was not valid: " + PatientFileParser.lastParsedNetworkStatusCode);
        }

        return new ValidationResult(errors.isEmpty(), errors);
    }
}

/**
 * Serviço de domínio responsável pelos cálculos de faturamento.
 * Encapsula a lógica de 2130-Calculate-Totals.
 */
class BillingService {
    // Corresponde a WS-Ins-Coverage-Perc PIC 9(3) VALUE 10.
    public static final int INSURANCE_COVERAGE_PERCENT = 10;
    private static final BigDecimal ONE_HUNDRED = new BigDecimal("100");

    /**
     * Calcula os valores diários e co-pagamento com base no registro do paciente.
     * @param patient O registro do paciente.
     * @return Um BillingResult com os valores calculados.
     */
    public BillingResult calculate(PatientRecord patient) {
        BigDecimal coverageFactor = ONE_HUNDRED.subtract(new BigDecimal(INSURANCE_COVERAGE_PERCENT))
                                               .divide(ONE_HUNDRED, 2, RoundingMode.HALF_UP);

        // COMPUTE WS-Daily-Amt
        BigDecimal dailyAmount = patient.amountPerDay().multiply(coverageFactor).setScale(2, RoundingMode.HALF_UP);

        // COMPUTE WS-Daily-Co-Pay
        BigDecimal dailyCoPay = patient.amountPerDay().subtract(dailyAmount);

        // COMPUTE WS-OutFile-Patient-Amt-PDay
        BigDecimal totalAmountPlusDaily = patient.totalAmount().add(patient.amountPerDay());

        return new BillingResult(dailyAmount, dailyCoPay, totalAmountPlusDaily);
    }
}

// =====================================================================================
// INFRASTRUCTURE (FILE HANDLING, REPOSITORIES, REPORTING)
// =====================================================================================

/**
 * Classe de constantes para os nomes dos arquivos, facilitando a configuração.
 */
class FilePaths {
    private static final String BASE_PATH = "./"; // Diretório atual
    public static final Path INPUT_FILE = Paths.get(BASE_PATH, "hospin.dat.txt");
    public static final Path OUTPUT_FILE = Paths.get(BASE_PATH, "houtfile.dat.txt");
    public static final Path ERROR_FILE = Paths.get(BASE_PATH, "herrfile.dat.txt");
    public static final Path REPORT_FILE = Paths.get(BASE_PATH, "hrptfile.dat.txt");
    public static final Path INS_TYPE_FILE = Paths.get(BASE_PATH, "hinstype.dat.txt");
}

/**
 * Interface para o repositório de tipos de seguro.
 */
interface InsuranceTypeRepository {
    Set<String> loadInsuranceTypes();
}

/**
 * Implementação do repositório que lê os tipos de seguro de um arquivo.
 * Corresponde a 1010-Load-Type-Table.
 */
class FileInsuranceTypeRepository implements InsuranceTypeRepository {
    private final Path filePath;

    public FileInsuranceTypeRepository(Path filePath) {
        this.filePath = filePath;
    }

    @Override
    public Set<String> loadInsuranceTypes() {
        Set<String> types = new HashSet<>();
        try (Stream<String> lines = Files.lines(filePath)) {
            lines.filter(line -> line != null && !line.trim().isEmpty())
                 .forEach(line -> types.add(line.trim()));
        } catch (IOException e) {
            System.err.println("Failed to load insurance types from " + filePath);
            // Em um cenário real, poderia lançar uma exceção mais específica.
            // O COBOL faria um GOBACK com RETURN-CODE = 8.
            throw new UncheckedIOException("Read INSTYPE Failed.", e);
        }
        if (types.size() > 10) { // Corresponde a 1019-Verify-Type-Table
             System.err.println("** ERROR **: WS table size is too small for file.");
             System.err.println("Increase WS-Type-Table-Storage variables.");
             // O COBOL faria um GOBACK com RETURN-CODE = 9.
             throw new IllegalStateException("Insurance type table overflow.");
        }
        return types;
    }
}

/**
 * Classe utilitária para parsear uma linha do arquivo de entrada em um objeto PatientRecord.
 */
class PatientFileParser {
    // Usado para logging de erros
    public static String lastParsedPatientTypeCode;
    public static String lastParsedNetworkStatusCode;

    /**
     * Converte uma string de largura fixa em um objeto PatientRecord.
     * A estrutura do arquivo é inferida dos comandos MOVE na PROCEDURE DIVISION.
     */
    public static PatientRecord parse(String line) {
        String accountNumber = safeSubstring(line, 0, 5);
        PatientName name = new PatientName(safeSubstring(line, 5, 15), safeSubstring(line, 15, 25));
        PhoneNumber phoneNumber = new PhoneNumber(safeSubstring(line, 25, 35));
        
        lastParsedPatientTypeCode = safeSubstring(line, 35, 36);
        PatientType patientType = PatientType.fromCode(lastParsedPatientTypeCode);
        
        int bedId = parseInt(safeSubstring(line, 36, 40));
        LocalDate admissionDate = parseDate(safeSubstring(line, 40, 50));
        BigDecimal amountPerDay = parseAmount(safeSubstring(line, 50, 57), 2);
        int diagnosisCode = parseInt(safeSubstring(line, 57, 60));
        String insuranceType = safeSubstring(line, 60, 63);
        int lengthOfStay = parseInt(safeSubstring(line, 63, 66));
        
        lastParsedNetworkStatusCode = safeSubstring(line, 66, 67);
        NetworkStatus networkStatus = NetworkStatus.fromCode(lastParsedNetworkStatusCode);
        
        BigDecimal coPay = parseAmount(safeSubstring(line, 67, 74), 2);
        BigDecimal deductible = parseAmount(safeSubstring(line, 74, 81), 2);
        BigDecimal totalAmount = parseAmount(safeSubstring(line, 81, 90), 2);

        return new PatientRecord(accountNumber, name, phoneNumber, patientType, bedId, admissionDate,
                                 amountPerDay, diagnosisCode, insuranceType, lengthOfStay,
                                 networkStatus, coPay, deductible, totalAmount);
    }

    private static String safeSubstring(String s, int begin, int end) {
        if (s == null) return "";
        int len = s.length();
        if (begin >= len) return "";
        return s.substring(begin, Math.min(end, len)).trim();
    }

    private static int parseInt(String s) {
        if (s == null || s.isEmpty()) return 0;
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private static BigDecimal parseAmount(String s, int scale) {
        if (s == null || s.isEmpty()) return BigDecimal.ZERO;
        try {
            return new BigDecimal(s).movePointLeft(scale);
        } catch (NumberFormatException e) {
            return BigDecimal.ZERO;
        }
    }

    private static LocalDate parseDate(String s) {
        if (s == null || s.length() != 10) return LocalDate.MIN;
        try {
            // Assumindo formato YYYY-MM-DD como no COBOL
            return LocalDate.parse(s, DateTimeFormatter.ISO_LOCAL_DATE);
        } catch (Exception e) {
            return LocalDate.MIN;
        }
    }
}

/**
 * Gerencia a leitura e escrita dos arquivos de dados (entrada, saída, erro).
 */
class PatientFileProcessor implements AutoCloseable {
    private final BufferedReader reader;
    private final BufferedWriter validWriter;
    private final BufferedWriter errorWriter;

    public PatientFileProcessor(Path inputPath, Path outputPath, Path errorPath) throws IOException {
        this.reader = Files.newBufferedReader(inputPath);
        this.validWriter = Files.newBufferedWriter(outputPath);
        this.errorWriter = Files.newBufferedWriter(errorPath);
    }

    public Stream<String> streamInputRecords() {
        return reader.lines();
    }

    public void writeValidRecord(String line) {
        try {
            validWriter.write(line);
            validWriter.newLine();
        } catch (IOException e) {
            throw new UncheckedIOException("WRITE OutFile Failed.", e);
        }
    }

    public void writeErrorRecord(String line) {
        try {
            errorWriter.write(line);
            errorWriter.newLine();
        } catch (IOException e) {
            throw new UncheckedIOException("WRITE ErrFile Failed.", e);
        }
    }

    @Override
    public void close() throws IOException {
        try {
            if (reader != null) reader.close();
        } finally {
            try {
                if (validWriter != null) validWriter.close();
            } finally {
                if (errorWriter != null) errorWriter.close();
            }
        }
    }
}

/**
 * Classe para acumular estatísticas durante o processamento.
 * Corresponde a vários contadores em WS-File-Counters e WS-Program-Storage.
 */
class ProcessingStats {
    private long totalRecordsRead = 0;
    private long validRecords = 0;
    private long invalidRecords = 0;
    private long inNetworkPatients = 0;
    private long outOfNetworkPatients = 0;
    private BigDecimal grossTotal = BigDecimal.ZERO;
    private final Map<String, Long> insuranceTypeCounts;

    public ProcessingStats(Set<String> insuranceTypes) {
        this.insuranceTypeCounts = new HashMap<>();
        insuranceTypes.forEach(type -> this.insuranceTypeCounts.put(type, 0L));
    }

    public void incrementTotalRecordsRead() { totalRecordsRead++; }
    public void incrementValidRecords() { validRecords++; }
    public void incrementInvalidRecords() { invalidRecords++; }
    public void addToGrossTotal(BigDecimal amount) { grossTotal = grossTotal.add(amount); }

    public void updateNetworkCounters(NetworkStatus status) {
        if (status == NetworkStatus.IN_NETWORK) {
            inNetworkPatients++;
        } else {
            outOfNetworkPatients++;
        }
    }
    
    public void updatePatientTypeCounters(PatientType type) {
        // Lógica para contadores de In/Out Patient, se necessário (não usado no footer do COBOL)
    }

    public void updateInsuranceTypeCount(String type) {
        insuranceTypeCounts.computeIfPresent(type, (k, v) -> v + 1);
    }
    
    public void setFinalStatsForReport(ReportGenerator reportGenerator) {
        reportGenerator.setStats(this);
    }

    // Getters para o ReportGenerator
    public long getTotalRecordsRead() { return totalRecordsRead; }
    public long getValidRecords() { return validRecords; }
    public long getInvalidRecords() { return invalidRecords; }
    public long getInNetworkPatients() { return inNetworkPatients; }
    public long getOutOfNetworkPatients() { return outOfNetworkPatients; }
    public BigDecimal getGrossTotal() { return grossTotal; }
    public Map<String, Long> getInsuranceTypeCounts() { return insuranceTypeCounts; }
}

/**
 * Responsável por toda a geração do arquivo de relatório formatado (RPTFILE).
 * Encapsula toda a lógica dos parágrafos 61xx.
 */
class ReportGenerator implements AutoCloseable {
    private static final int MAX_LINES_PER_PAGE = 60;
    private final BufferedWriter writer;
    private int lineCount = 0;
    private int pageCount = 0;
    private ProcessingStats stats;

    public ReportGenerator(Path reportPath) throws IOException {
        this.writer = Files.newBufferedWriter(reportPath);
    }
    
    public void setStats(ProcessingStats stats) {
        this.stats = stats;
    }

    /**
     * Escreve o cabeçalho da página no relatório.
     * Corresponde a 6110-Write-R1-Page-Header.
     */
    public void writePageHeader() {
        try {
            pageCount++;
            if (pageCount > 1) {
                writer.write("\f"); // Form feed for new page
            }
            
            String date = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE);
            writeLine(String.format("Date: %-10s %55s %49s Page: %3d", date, "Group Claims Daily Totals", "", pageCount));
            writer.newLine();

            writeLine("Account                                     I/O Bed    Admit           Daily    Diag Ins");
            writeLine("Number  Patient Name        Phone Number        Pat. No.   Date            Amount   Code Typ Stay Network   Co-Pay  Deduct");
            writeLine("=====   =====================   ==============    === ====   ==========    ==========   === === ==== =======   ====    ======");
            
            lineCount = 5; // Header lines
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to write report header", e);
        }
    }

    /**
     * Escreve uma linha de detalhe para um paciente válido.
     * Corresponde a 6120-Write-R1-Detail.
     */
    public void writeDetailLine(PatientRecord patient, BillingResult billing) {
        if (lineCount >= MAX_LINES_PER_PAGE) {
            writePageHeader();
        }
        
        String detailLine = String.format("%-5s   %-10s %-10s %-15s %-3s %4s   %-10s   %10s   %3d %-3s  %3d %-3s       %7s  %7s",
            patient.accountNumber(),
            patient.name().firstName(),
            patient.name().lastName(),
            patient.phoneNumber().formatted(),
            patient.patientType().description,
            patient.bedId() == 0 ? "" : String.valueOf(patient.bedId()),
            patient.admissionDate().format(DateTimeFormatter.ISO_LOCAL_DATE),
            new DecimalFormat("$$,$$0.00").format(billing.dailyAmount()),
            patient.diagnosisCode(),
            patient.insuranceType(),
            patient.lengthOfStay(),
            patient.networkStatus().description,
            new DecimalFormat("$$$$0").format(billing.dailyCoPay()),
            new DecimalFormat("$$,$$$").format(patient.deductible())
        );
        
        writeLine(detailLine);
        lineCount++;
    }

    /**
     * Escreve o rodapé do relatório com as estatísticas finais.
     * Corresponde a 6130-Write-R1-Footer.
     */
    public void writeFooter() {
        Objects.requireNonNull(stats, "ProcessingStats must be set before writing footer.");
        
        try {
            if (lineCount + 15 > MAX_LINES_PER_PAGE) {
                writePageHeader();
            }
            
            writer.newLine();
            writeLine(String.format(" Number of Input Records Read:  %3d", stats.getTotalRecordsRead()));
            writeLine(String.format("      Number of Valid Records:  %3d", stats.getValidRecords()));
            writeLine(String.format("    Number of Invalid Records:  %3d", stats.getInvalidRecords()));
            
            writeLine("Network In/Out Patients: ");
            writeLine(String.format("          In Network Patients:  %3d", stats.getInNetworkPatients()));
            writeLine(String.format("      Out of Network Patients:  %3d", stats.getOutOfNetworkPatients()));
            
            writeLine("Number of Insurance Types: ");
            
            // Corresponde a 6135-Display-Ins-Type-Messages
            stats.getInsuranceTypeCounts().entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .forEach(entry -> {
                    String typeDesc = getInsuranceTypeDescription(entry.getKey());
                    writeLine(String.format("                   %-10s: %3d", typeDesc, entry.getValue()));
                });
            
            writer.newLine();
            writeLine(String.format("   Grand Total: Daily Amounts:  %12s", new DecimalFormat("$$,$$$,$$0.00").format(stats.getGrossTotal())));
            
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to write report footer", e);
        }
    }

    private String getInsuranceTypeDescription(String code) {
        return switch (code) {
            case "HMO" -> "HMO";
            case "PRI" -> "Private";
            case "PPO" -> "PPO";
            case "AFF" -> "Affordable";
            case "MED" -> "Medicare";
            default -> code;
        };
    }

    private void writeLine(String line) {
        try {
            writer.write(line);
            writer.newLine();
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to write to report file", e);
        }
    }

    @Override
    public void close() throws IOException {
        if (writer != null) {
            writer.close();
        }
    }
}

/**
 * Exceção não verificada para encapsular IOExceptions em streams e lambdas.
 */
class UncheckedIOException extends RuntimeException {
    public UncheckedIOException(String message, IOException cause) {
        super(message, cause);
    }
}