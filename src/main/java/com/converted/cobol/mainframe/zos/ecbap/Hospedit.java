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
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

// =====================================================================================
// 1. APPLICATION SERVICE (MAIN ORCHESTRATOR)
// =====================================================================================

/**
 * Serviço de aplicação principal para o programa COBOL HOSPEDIT.
 * Orquestra a leitura, processamento e gravação de registros de pacientes,
 * e a geração de um relatório de sinistros.
 *
 * COBOL Origin: 0000-Mainline
 */
public class HospeditApplicationService {

    private final InsuranceTypeRepository insuranceTypeRepository;
    private final PatientProcessingService patientProcessingService;
    private final PatientFileProcessor patientFileProcessor;

    public HospeditApplicationService() {
        // Injeção de dependência manual para simplicidade
        this.insuranceTypeRepository = new InsuranceTypeRepository(FilePaths.INSURANCE_TYPE_FILE);
        this.patientProcessingService = new PatientProcessingService();
        this.patientFileProcessor = new PatientFileProcessor(
            FilePaths.INPUT_FILE,
            FilePaths.OUTPUT_FILE,
            FilePaths.ERROR_FILE,
            FilePaths.REPORT_FILE
        );
    }

    /**
     * Ponto de entrada da aplicação.
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        new HospeditApplicationService().run();
    }

    /**
     * Executa o fluxo principal da aplicação.
     * COBOL Origin: 0000-Mainline, 1000-Begin-Job, 2000-Process, 3000-End-Job
     */
    public void run() {
        try {
            // 1. Inicialização (COBOL: 1000-Begin-Job)
            Set<InsuranceType> validInsuranceTypes = insuranceTypeRepository.loadAll();
            System.out.println("Tabela de tipos de seguro carregada com " + validInsuranceTypes.size() + " tipos.");

            // 2. Processamento (COBOL: 2000-Process)
            ProcessingSummary summary = patientFileProcessor.processPatients(validInsuranceTypes, patientProcessingService);

            // 3. Finalização (COBOL: 3000-End-Job / 6140-Display-EOJ-Messages)
            System.out.println("*** Program HOSPEDIT - End of Run ***");
            System.out.println("Registros de entrada lidos: " + summary.getTotalRecordsRead());
            System.out.println("Registros válidos escritos: " + summary.getValidRecordsCount());
            System.out.println("Registros inválidos escritos: " + summary.getInvalidRecordsCount());

        } catch (IOException e) {
            System.err.println("Ocorreu um erro crítico de I/O. Encerrando a aplicação.");
            e.printStackTrace();
            System.exit(8); // Similar to RETURN-CODE = 8
        } catch (Exception e) {
            System.err.println("Ocorreu um erro inesperado: " + e.getMessage());
            e.printStackTrace();
            System.exit(16);
        }
    }
}

// =====================================================================================
// 2. DOMAIN (ENTITIES, VALUE OBJECTS, ENUMS)
// =====================================================================================

/**
 * Entidade que representa um registro de paciente lido do arquivo de entrada.
 * Contém os dados brutos e a linha original para referência.
 * COBOL Origin: FD INFILE (COPY PATIENT)
 */
record PatientRecord(
    String originalRecord,
    String patientNumber,
    String firstName,
    String lastName,
    String phoneNumber,
    PatientType patientType,
    int bedId,
    String admissionDate, // Mantido como String para fidelidade ao COBOL
    BigDecimal amountPerDay,
    int diagnosisCode,
    String insuranceTypeCode,
    int lengthOfStay,
    NetworkStatus networkStatus,
    BigDecimal coPay,
    BigDecimal deductible,
    BigDecimal totalAmount
) {
    public String getFullName() {
        return (firstName.trim() + " " + lastName.trim()).trim();
    }
}

/**
 * Value Object para um tipo de seguro.
 * COBOL Origin: WS-Type-Table
 * @param code O código de 3 letras para o tipo de seguro (ex: "HMO").
 */
record InsuranceType(String code) {
    public InsuranceType {
        Objects.requireNonNull(code);
    }
}

/**
 * Enum para o tipo de paciente (Interno/Externo).
 * COBOL Origin: FD-INFile-Patient-Type ('I'/'O')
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
        return null; // Indica tipo inválido
    }
}

/**
 * Enum para o status da rede do paciente (Na Rede/Fora da Rede).
 * COBOL Origin: FD-INFile-Patient-In-Out-Net ('N'/'O')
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
        return null; // Indica status inválido
    }
}

// =====================================================================================
// 3. DOMAIN & APPLICATION SERVICES
// =====================================================================================

/**
 * Serviço de domínio responsável por encapsular as regras de negócio
 * para validação e processamento de registros de pacientes.
 */
class PatientProcessingService {

    private static final BigDecimal INSURANCE_COVERAGE_PERCENT = new BigDecimal("10.00");
    private static final BigDecimal ONE_HUNDRED = new BigDecimal("100");

    /**
     * Valida um registro de paciente.
     * COBOL Origin: 2180-Validate-INFile-Record
     * @param record O registro do paciente a ser validado.
     * @param validInsuranceTypes O conjunto de tipos de seguro válidos.
     * @return Um ValidationResult indicando se o registro é válido e as mensagens de erro.
     */
    public ValidationResult validate(PatientRecord record, Set<InsuranceType> validInsuranceTypes) {
        List<String> errors = new ArrayList<>();

        // COBOL: 2181-Validate-INS-Type
        if (validInsuranceTypes.stream().noneMatch(it -> it.code().equals(record.insuranceTypeCode()))) {
            errors.add("Insurance Type not found: " + record.insuranceTypeCode());
        }

        // COBOL: 2182-Validate-Patient-Type
        if (record.patientType() == null) {
            errors.add("Patient Type was not valid.");
        }

        // COBOL: 2183-Validate-Network
        if (record.networkStatus() == null) {
            errors.add("Patient Network was not valid.");
        }

        return new ValidationResult(errors.isEmpty(), Collections.unmodifiableList(errors));
    }

    /**
     * Processa um registro de paciente validado, calculando novos valores.
     * COBOL Origin: 2130-Calculate-Totals, 2111-Move-Dynamic-Fields
     * @param record O registro de paciente válido.
     * @return Um objeto ProcessedData contendo os dados originais e calculados.
     */
    public ProcessedData process(PatientRecord record) {
        // COBOL: 2130-Calculate-Totals
        BigDecimal patientShare = record.amountPerDay()
            .multiply(ONE_HUNDRED.subtract(INSURANCE_COVERAGE_PERCENT))
            .divide(ONE_HUNDRED, 2, RoundingMode.HALF_UP);

        BigDecimal insuranceShare = record.amountPerDay().subtract(patientShare);

        BigDecimal newPatientTotalAmount = record.totalAmount().add(record.amountPerDay());

        // COBOL: 2111-Move-Dynamic-Fields
        int newLengthOfStay = record.lengthOfStay() + 1;

        return new ProcessedData(record, patientShare, insuranceShare, newPatientTotalAmount, newLengthOfStay);
    }
}

/**
 * Value Object que representa o resultado de uma validação.
 */
record ValidationResult(boolean isValid, List<String> messages) {}

/**
 * Value Object que agrupa todos os dados de um paciente após o processamento.
 * Usado para passar informações para o gerador de relatório e o escritor de arquivo de saída.
 */
record ProcessedData(
    PatientRecord originalRecord,
    BigDecimal patientShare,
    BigDecimal insuranceShare,
    BigDecimal newPatientTotalAmount,
    int newLengthOfStay
) {}

/**
 * Classe para acumular os totais e contadores durante o processamento do batch.
 * COBOL Origin: Vários contadores em WS-File-Counters e WS-Program-Storage.
 */
class ProcessingSummary {
    private long totalRecordsRead = 0;
    private long validRecordsCount = 0;
    private long invalidRecordsCount = 0;
    private long inNetworkPatientCount = 0;
    private long outOfNetworkPatientCount = 0;
    private BigDecimal grandTotalPatientShare = BigDecimal.ZERO;
    private final Map<String, Long> insuranceTypeCounts = new HashMap<>();

    public void incrementTotalRecordsRead() { this.totalRecordsRead++; }
    public void incrementValidRecordsCount() { this.validRecordsCount++; }
    public void incrementInvalidRecordsCount() { this.invalidRecordsCount++; }

    public void recordProcessedData(ProcessedData data) {
        if (data.originalRecord().networkStatus() == NetworkStatus.IN_NETWORK) {
            inNetworkPatientCount++;
        } else {
            outOfNetworkPatientCount++;
        }
        grandTotalPatientShare = grandTotalPatientShare.add(data.patientShare());
        insuranceTypeCounts.merge(data.originalRecord().insuranceTypeCode(), 1L, Long::sum);
    }

    // Getters
    public long getTotalRecordsRead() { return totalRecordsRead; }
    public long getValidRecordsCount() { return validRecordsCount; }
    public long getInvalidRecordsCount() { return invalidRecordsCount; }
    public long getInNetworkPatientCount() { return inNetworkPatientCount; }
    public long getOutOfNetworkPatientCount() { return outOfNetworkPatientCount; }
    public BigDecimal getGrandTotalPatientShare() { return grandTotalPatientShare; }
    public Map<String, Long> getInsuranceTypeCounts() { return Collections.unmodifiableMap(insuranceTypeCounts); }
}

// =====================================================================================
// 4. INFRASTRUCTURE (FILE I/O, REPOSITORIES, PARSERS)
// =====================================================================================

/**
 * Centraliza os caminhos dos arquivos usados pela aplicação.
 */
class FilePaths {
    private static final String BASE_PATH = "."; // Assume execução no diretório dos arquivos
    public static final Path INPUT_FILE = Paths.get(BASE_PATH, "hospin.dat.txt");
    public static final Path OUTPUT_FILE = Paths.get(BASE_PATH, "houtfile.dat.txt");
    public static final Path ERROR_FILE = Paths.get(BASE_PATH, "herrfile.dat.txt");
    public static final Path REPORT_FILE = Paths.get(BASE_PATH, "hrptfile.dat.txt");
    public static final Path INSURANCE_TYPE_FILE = Paths.get(BASE_PATH, "hinstype.dat.txt");
}

/**
 * Repositório para carregar os tipos de seguro do arquivo de dados.
 * COBOL Origin: 1010-Load-Type-Table
 */
class InsuranceTypeRepository {
    private final Path filePath;
    private static final int MAX_TYPES = 10; // COBOL: WS-Type-Max-Element-Counter

    public InsuranceTypeRepository(Path filePath) {
        this.filePath = filePath;
    }

    /**
     * Carrega todos os tipos de seguro do arquivo.
     * @return Um conjunto de InsuranceType.
     * @throws IOException Se ocorrer um erro de leitura.
     * @throws IllegalStateException Se o número de tipos exceder o limite.
     */
    public Set<InsuranceType> loadAll() throws IOException {
        Set<InsuranceType> types = new HashSet<>();
        try (BufferedReader reader = Files.newBufferedReader(filePath)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.length() >= 3) {
                    types.add(new InsuranceType(line.substring(0, 3)));
                }
            }
        }
        // COBOL: 1019-Verify-Type-Table
        if (types.size() > MAX_TYPES) {
            System.err.println("** ERROR **: WS table size is too small for file.");
            System.err.println("Increase WS-Type-Table-Storage variables.");
            System.exit(9); // Similar to RETURN-CODE = 9
        }
        return Collections.unmodifiableSet(types);
    }
}

/**
 * Processador de arquivo principal que lê o arquivo de entrada e orquestra
 * a validação, processamento e escrita nos arquivos de saída e relatório.
 */
class PatientFileProcessor {
    private final Path inputFile;
    private final Path outputFile;
    private final Path errorFile;
    private final Path reportFile;

    public PatientFileProcessor(Path inputFile, Path outputFile, Path errorFile, Path reportFile) {
        this.inputFile = inputFile;
        this.outputFile = outputFile;
        this.errorFile = errorFile;
        this.reportFile = reportFile;
    }

    /**
     * Processa o arquivo de pacientes completo.
     * COBOL Origin: 2000-Process
     */
    public ProcessingSummary processPatients(Set<InsuranceType> validInsuranceTypes, PatientProcessingService service) throws IOException {
        ProcessingSummary summary = new ProcessingSummary();
        try (
            BufferedReader reader = Files.newBufferedReader(inputFile);
            BufferedWriter validWriter = Files.newBufferedWriter(outputFile);
            BufferedWriter errorWriter = Files.newBufferedWriter(errorFile);
            DailyClaimsReportGenerator reportGenerator = new DailyClaimsReportGenerator(reportFile)
        ) {
            reportGenerator.writeHeader();
            String line;
            while ((line = reader.readLine()) != null) {
                summary.incrementTotalRecordsRead();
                PatientRecord record = PatientRecordParser.parse(line);
                ValidationResult validation = service.validate(record, validInsuranceTypes);

                if (validation.isValid()) {
                    summary.incrementValidRecordsCount();
                    ProcessedData processedData = service.process(record);
                    summary.recordProcessedData(processedData);
                    
                    ValidRecordWriter.write(validWriter, processedData);
                    reportGenerator.writeDetailLine(processedData);
                } else {
                    summary.incrementInvalidRecordsCount();
                    System.err.println("*** Warning *** Invalid Patient Record: " + record.patientNumber());
                    validation.messages().forEach(msg -> System.err.println("* " + msg));
                    System.err.println("* This record was not processed. *");
                    System.err.println(line);
                    System.err.println();
                    ErrorRecordWriter.write(errorWriter, record);
                }
            }
            reportGenerator.writeFooter(summary, validInsuranceTypes);
        }
        return summary;
    }
}

/**
 * Classe utilitária para converter uma linha de texto em um objeto PatientRecord.
 */
class PatientRecordParser {
    /**
     * Converte uma string de largura fixa em um PatientRecord.
     * @param line A linha do arquivo de entrada.
     * @return Um objeto PatientRecord.
     */
    public static PatientRecord parse(String line) {
        // Layout inferido do COBOL
        return new PatientRecord(
            line,
            CobolParser.parseString(line, 0, 5),
            CobolParser.parseString(line, 5, 10),
            CobolParser.parseString(line, 15, 10),
            CobolParser.parseString(line, 25, 10),
            PatientType.fromCode(CobolParser.parseString(line, 35, 1)),
            CobolParser.parseInt(line, 36, 4),
            CobolParser.parseString(line, 40, 10),
            CobolParser.parseDecimal(line, 50, 7, 2),
            CobolParser.parseInt(line, 57, 3),
            CobolParser.parseString(line, 60, 3),
            CobolParser.parseInt(line, 63, 3),
            NetworkStatus.fromCode(CobolParser.parseString(line, 66, 1)),
            CobolParser.parseDecimal(line, 67, 7, 2),
            CobolParser.parseDecimal(line, 74, 7, 2),
            CobolParser.parseDecimal(line, 81, 9, 2)
        );
    }
}

/**
 * Escreve registros válidos e processados no arquivo de saída.
 * COBOL Origin: 6000-Write-OutFile
 */
class ValidRecordWriter {
    public static void write(BufferedWriter writer, ProcessedData data) throws IOException {
        // Layout de WS-OutFile-Record
        String outputLine = Formatters.formatString(data.originalRecord().patientNumber(), 5) +
            "  " +
            Formatters.formatString(data.originalRecord().getFullName(), 20) +
            Formatters.formatString(data.originalRecord().phoneNumber(), 10) +
            "  " +
            Formatters.formatString(data.originalRecord().patientType().code, 2) +
            Formatters.formatNumber(data.originalRecord().bedId(), 4, true) +
            "  " +
            Formatters.formatDate(LocalDate.now()) +
            "  " +
            Formatters.formatMoney(data.newPatientTotalAmount(), 10) + // WS-OutFile-Patient-Amt-PDay
            "  " +
            Formatters.formatNumber((int) INSURANCE_COVERAGE_PERCENT.doubleValue(), 3, false) +
            "  " +
            Formatters.formatString(data.originalRecord().insuranceTypeCode(), 4) +
            Formatters.formatNumber(data.newLengthOfStay(), 3, false) +
            "    "; // FILLER
        writer.write(outputLine);
        writer.newLine();
    }
}

/**
 * Escreve registros inválidos no arquivo de erro.
 * COBOL Origin: 6200-Write-ErrFile
 */
class ErrorRecordWriter {
    public static void write(BufferedWriter writer, PatientRecord record) throws IOException {
        writer.write(record.originalRecord());
        writer.newLine();
    }
}

/**
 * Gerencia a criação e formatação do arquivo de relatório.
 * COBOL Origin: Parágrafos 61xx
 */
class DailyClaimsReportGenerator implements AutoCloseable {
    private final BufferedWriter writer;
    private int lineCount = 0;
    private int pageCount = 0;
    private static final int MAX_LINES_PER_PAGE = 60;

    public DailyClaimsReportGenerator(Path reportFile) throws IOException {
        this.writer = Files.newBufferedWriter(reportFile);
    }

    /**
     * Escreve o cabeçalho da página no relatório.
     * COBOL Origin: 6110-Write-R1-Page-Header
     */
    public void writeHeader() throws IOException {
        pageCount++;
        if (pageCount > 1) {
            writer.write("\f"); // Form feed for new page
        }
        String dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        writer.write(String.format("Date: %-29s    Group Claims Daily Totals     %49sPage: %3d",
            dateStr, "", pageCount));
        writer.newLine();
        writer.newLine();

        writer.write("Account                                     I/O Bed    Admit          Daily     Diag Ins");
        writer.newLine();
        writer.write("Number  Patient Name        Phone Number    Pat. No.   Date          Amount    Code Typ Stay Network   Co-Pay  Deduct");
        writer.newLine();
        writer.write("=====   =====================   ==============  === ====   ==========    ==========   === === ====   =======   ====    ======");
        writer.newLine();
        lineCount = 5;
    }

    /**
     * Escreve uma linha de detalhe para um paciente processado.
     * COBOL Origin: 6120-Write-R1-Detail
     */
    public void writeDetailLine(ProcessedData data) throws IOException {
        if (lineCount >= MAX_LINES_PER_PAGE) {
            writeHeader();
        }
        PatientRecord r = data.originalRecord();
        String detailLine = String.format("%-5s %-10s %-10s %-15s %-3s %4s %-10s   %10s   %3s %-3s  %3s %-3s       %7s  %7s",
            r.patientNumber(),
            r.firstName(),
            r.lastName(),
            Formatters.formatPhoneNumber(r.phoneNumber()),
            r.patientType().description,
            Formatters.formatNumber(r.bedId(), 4, true),
            r.admissionDate(),
            Formatters.formatMoney(data.patientShare(), 0), // R1-Patient-Amt-PDay
            Formatters.formatNumber(r.diagnosisCode(), 3, true),
            r.insuranceTypeCode(),
            Formatters.formatNumber(r.lengthOfStay(), 3, true),
            r.networkStatus().description,
            Formatters.formatMoney(data.insuranceShare(), 0), // R1-Patient-CoPay
            Formatters.formatMoney(r.deductible(), 0)
        );
        writer.write(detailLine);
        writer.newLine();
        lineCount++;
    }

    /**
     * Escreve o rodapé do relatório com os totais.
     * COBOL Origin: 6130-Write-R1-Footer
     */
    public void writeFooter(ProcessingSummary summary, Set<InsuranceType> allTypes) throws IOException {
        if (lineCount + 15 > MAX_LINES_PER_PAGE) { // Check if footer fits
            writeHeader();
        }
        writeFooterLine("", 2);
        writeFooterLine(" Number of Input Records Read: " + Formatters.formatNumber(summary.getTotalRecordsRead(), 3, true), 1);
        writeFooterLine("      Number of Valid Records: " + Formatters.formatNumber(summary.getValidRecordsCount(), 3, true), 1);
        writeFooterLine("    Number of Invalid Records: " + Formatters.formatNumber(summary.getInvalidRecordsCount(), 3, true), 1);
        writeFooterLine("Network In/Out Patients: ", 1);
        writeFooterLine("          In Network Patients: " + Formatters.formatNumber(summary.getInNetworkPatientCount(), 3, true), 1);
        writeFooterLine("      Out of Network Patients: " + Formatters.formatNumber(summary.getOutOfNetworkPatientCount(), 3, true), 1);
        writeFooterLine("Number of Insurance Types: ", 1);

        // COBOL: 6135-Display-Ins-Type-Messages
        // Sort for consistent output
        List<String> sortedTypeCodes = allTypes.stream().map(InsuranceType::code).sorted().collect(Collectors.toList());
        for (String typeCode : sortedTypeCodes) {
            long count = summary.getInsuranceTypeCounts().getOrDefault(typeCode, 0L);
            String typeDescription = switch (typeCode) {
                case "HMO" -> "       HMO";
                case "PRI" -> "   Private";
                case "PPO" -> "       PPO";
                case "AFF" -> "Affordable";
                case "MED" -> "  Medicare";
                default -> String.format("%10s", typeCode);
            };
            String line = String.format("                   %s: %3d", typeDescription, count);
            writeFooterLine(line, 1);
        }

        writeFooterLine("", 1);
        writeFooterLine("   Grand Total: Daily Amounts: " + Formatters.formatMoney(summary.getGrandTotalPatientShare(), 12), 1);
    }



    private void writeFooterLine(String text, int linesToAdvance) throws IOException {
        for (int i = 1; i < linesToAdvance; i++) {
            writer.newLine();
        }
        writer.write(text);
        writer.newLine();
        lineCount += linesToAdvance;
    }

    @Override
    public void close() throws IOException {
        if (writer != null) {
            writer.close();
        }
    }
}

// =====================================================================================
// 5. UTILITIES
// =====================================================================================

/**
 * Classe utilitária para parsing de formatos de dados do COBOL.
 */
class CobolParser {
    public static String parseString(String line, int start, int length) {
        if (start + length > line.length()) {
            return "";
        }
        return line.substring(start, start + length);
    }

    public static int parseInt(String line, int start, int length) {
        try {
            return Integer.parseInt(parseString(line, start, length).trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    public static BigDecimal parseDecimal(String line, int start, int length, int decimalPlaces) {
        String numericStr = parseString(line, start, length);
        if (numericStr.trim().isEmpty()) {
            return BigDecimal.ZERO;
        }
        try {
            StringBuilder sb = new StringBuilder(numericStr);
            sb.insert(length - decimalPlaces, '.');
            return new BigDecimal(sb.toString());
        } catch (Exception e) {
            return BigDecimal.ZERO;
        }
    }
}

/**
 * Classe utilitária para formatação de dados para os arquivos de saída.
 */
class Formatters {
    public static String formatString(String value, int length) {
        if (value == null) value = "";
        return String.format("%-" + length + "." + length + "s", value);
    }

    public static String formatNumber(long value, int length, boolean trimLeadingZeros) {
        String format = "%0" + length + "d";
        String result = String.format(format, value);
        if (trimLeadingZeros) {
            // Replace leading zeros with spaces, but keep the last digit if it's zero
            result = result.replaceAll("^0+(?!$)", " ");
        }
        return result;
    }

    public static String formatMoney(BigDecimal value, int length) {
        DecimalFormat df = new DecimalFormat("$$,$$0.00");
        String formatted = df.format(value);
        if (length > 0) {
            return String.format("%" + length + "s", formatted);
        }
        return formatted;
    }

    public static String formatDate(LocalDate date) {
        return date.format(DateTimeFormatter.ofPattern("MM/dd/yy"));
    }

    public static String formatPhoneNumber(String phone) {
        if (phone == null || phone.length() != 10) {
            return formatString(phone, 15);
        }
        return String.format("(%s) %s-%s", phone.substring(0, 3), phone.substring(3, 6), phone.substring(6));
    }
}