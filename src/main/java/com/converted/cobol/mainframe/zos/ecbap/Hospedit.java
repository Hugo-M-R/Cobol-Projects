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
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Serviço de aplicação principal que orquestra a conversão e processamento
 * do programa COBOL HOSPEDIT. Ele segue o fluxo de alto nível: carregar dados,
 * processar registros um a um e gerar os arquivos de saída e relatório.
 * <p>
 * Corresponde ao parágrafo 0000-Mainline do COBOL.
 */
public class HospeditApplicationService {

    private final FilePaths filePaths;
    private final InsuranceTypeRepository insuranceTypeRepository;
    private final PatientProcessingService patientProcessingService;

    /**
     * Construtor que inicializa os serviços e repositórios necessários.
     */
    public HospeditApplicationService() {
        // Em uma aplicação real, os caminhos dos arquivos viriam de configuração.
        this.filePaths = new FilePaths(
            "HOSPIN.dat",
            "HOSPOUT.dat",
            "HOSPERR.dat",
            "RPTFILE.dat",
            "INSTYPE.dat"
        );
        this.insuranceTypeRepository = new InsuranceTypeRepository();
        this.patientProcessingService = new PatientProcessingService();
    }

    /**
     * Ponto de entrada da aplicação. Instancia o serviço e executa o processo.
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        System.out.println("*** Program HOSPEDIT - Start of Run ***");
        try {
            new HospeditApplicationService().run();
        } catch (Exception e) {
            System.err.println("A critical error occurred during execution: " + e.getMessage());
            e.printStackTrace();
            System.exit(8); // Simula o GOBACK com RETURN-CODE
        }
        System.out.println("*** Program HOSPEDIT - End of Run ***");
    }

    /**
     * Orquestra o fluxo principal do programa.
     * Corresponde aos parágrafos 1000-Begin-Job, 2000-Process, e 3000-End-Job.
     */
    public void run() {
        // 1000-Begin-Job
        Set<String> validInsuranceTypes = insuranceTypeRepository.loadInsuranceTypes(filePaths.insuranceTypeFile());
        ProcessingStatistics stats = new ProcessingStatistics(validInsuranceTypes);

        // Abre todos os arquivos de saída usando try-with-resources para garantir o fechamento.
        try (
            Stream<String> patientLines = Files.lines(Paths.get(filePaths.inputFile()));
            BufferedWriter validOutputWriter = Files.newBufferedWriter(Paths.get(filePaths.outputFile()));
            BufferedWriter errorOutputWriter = Files.newBufferedWriter(Paths.get(filePaths.errorFile()));
            DailyClaimsReportGenerator reportGenerator = new DailyClaimsReportGenerator(filePaths.reportFile())
        ) {
            PatientDataFileHandler fileHandler = new PatientDataFileHandler(validOutputWriter, errorOutputWriter);

            // 6101-Setup-R1 & 6110-Write-R1-Page-Header
            reportGenerator.writePageHeader();

            // 2000-Process: Itera sobre cada linha do arquivo de entrada.
            patientLines.forEach(line -> {
                stats.incrementInputRecordsRead();
                PatientRecord patientRecord = PatientDataFileHandler.parsePatientRecord(line);

                // 2100-Process-INFile-Records
                ValidationResult validationResult = patientProcessingService.validate(patientRecord, validInsuranceTypes);

                if (validationResult.isValid()) {
                    // Processamento de registro válido
                    stats.incrementValidRecordsWritten();
                    if (patientRecord.networkStatus() == NetworkStatus.IN_NETWORK) {
                        stats.incrementInNetworkPatients();
                    } else {
                        stats.incrementOutOfNetworkPatients();
                    }
                    stats.countInsuranceType(patientRecord.insuranceType());

                    BillingDetails billing = patientProcessingService.calculateBilling(patientRecord);
                    stats.addGrossTotal(billing.dailyAmount());

                    ProcessedPatient processedPatient = new ProcessedPatient(patientRecord, billing);

                    fileHandler.writeValidRecord(processedPatient);
                    reportGenerator.addDetailLine(processedPatient);

                } else {
                    // Processamento de registro inválido
                    stats.incrementInvalidRecordsWritten();
                    System.err.println("*** Warning *** Invalid Patient Record: " + validationResult.errors());
                    System.err.println("* This record was not processed: " + line);
                    fileHandler.writeInvalidRecord(line);
                }
            });

            // 3000-End-Job
            reportGenerator.writeFooter(stats);

        } catch (IOException e) {
            throw new RuntimeException("Failed to process files.", e);
        }
    }
}

/**
 * Value Object para armazenar os caminhos dos arquivos utilizados pela aplicação.
 */
record FilePaths(
    String inputFile,
    String outputFile,
    String errorFile,
    String reportFile,
    String insuranceTypeFile
) {}

// --- DOMAIN MODEL ---

/**
 * Value Object que representa um registro de paciente lido do arquivo de entrada.
 * É imutável para garantir a integridade dos dados.
 * Corresponde à estrutura do registro em FD INFILE (COPY PATIENT).
 */
record PatientRecord(
    String accountNumber,
    String firstName,
    String lastName,
    String phoneNumber,
    PatientType patientType,
    int bedId,
    String admissionDate,
    BigDecimal dailyAmount,
    int diagnosisCode,
    String insuranceType,
    int lengthOfStay,
    NetworkStatus networkStatus,
    BigDecimal coPay,
    BigDecimal deductible,
    BigDecimal totalAmount
) {}

/**
 * Enum para o tipo de paciente (Interno/Externo).
 * Corresponde a FD-INFile-Patient-Type e 88 levels.
 */
enum PatientType {
    IN_PATIENT('I'),
    OUT_PATIENT('O');

    public final char code;

    PatientType(char code) {
        this.code = code;
    }

    public static PatientType fromCode(char code) {
        for (PatientType type : values()) {
            if (type.code == code) {
                return type;
            }
        }
        throw new IllegalArgumentException("Invalid PatientType code: " + code);
    }
}

/**
 * Enum para o status da rede do paciente (Dentro/Fora).
 * Corresponde a FD-INFile-Patient-In-Out-Net e 88 levels.
 */
enum NetworkStatus {
    IN_NETWORK('N'),
    OUT_OF_NETWORK('O');

    public final char code;

    NetworkStatus(char code) {
        this.code = code;
    }

    public static NetworkStatus fromCode(char code) {
        for (NetworkStatus status : values()) {
            if (status.code == code) {
                return status;
            }
        }
        throw new IllegalArgumentException("Invalid NetworkStatus code: " + code);
    }
}

/**
 * Value Object que representa os detalhes financeiros calculados para um paciente.
 * Corresponde aos campos em WS-Program-Storage.
 */
record BillingDetails(
    BigDecimal dailyAmount,
    BigDecimal coPay,
    BigDecimal newTotalAmount
) {}

/**
 * Value Object que agrupa um registro de paciente válido com seus detalhes de faturamento calculados.
 * Usado para passar dados consistentes para os geradores de arquivo e relatório.
 */
record ProcessedPatient(
    PatientRecord record,
    BillingDetails billing
) {}


// --- DOMAIN SERVICES ---

/**
 * Serviço de domínio responsável por encapsular as regras de negócio
 * para processamento de um registro de paciente.
 */
class PatientProcessingService {

    private static final BigDecimal INSURANCE_COVERAGE_PERCENT = new BigDecimal("0.10"); // 10%

    /**
     * Valida um registro de paciente de acordo com as regras de negócio.
     * Corresponde ao parágrafo 2180-Validate-INFile-Record.
     * @param record O registro do paciente a ser validado.
     * @param validInsuranceTypes O conjunto de tipos de seguro válidos.
     * @return Um ValidationResult contendo o status da validação e uma lista de erros.
     */
    public ValidationResult validate(PatientRecord record, Set<String> validInsuranceTypes) {
        List<String> errors = new ArrayList<>();

        // 2181-Validate-INS-Type
        if (!validInsuranceTypes.contains(record.insuranceType())) {
            errors.add("Insurance Type not found: " + record.insuranceType());
        }

        // 2182-Validate-Patient-Type (a validação ocorre no parsing, mas podemos checar aqui também)
        if (record.patientType() == null) {
            errors.add("Patient Type was not valid.");
        }

        // 2183-Validate-Network (a validação ocorre no parsing, mas podemos checar aqui também)
        if (record.networkStatus() == null) {
            errors.add("Patient Network was not valid.");
        }

        return new ValidationResult(errors.isEmpty(), errors);
    }

    /**
     * Calcula os valores financeiros para um registro de paciente.
     * Corresponde ao parágrafo 2130-Calculate-Totals.
     * @param record O registro do paciente.
     * @return Um objeto BillingDetails com os valores calculados.
     */
    public BillingDetails calculateBilling(PatientRecord record) {
        // COMPUTE WS-Daily-Amt = (FD-INFile-Patient-Amt-PDay * (100 - WS-Ins-Coverage-Perc) / 100)
        // No COBOL, WS-Ins-Coverage-Perc é 10, então o cálculo é * 90 / 100.
        // Aqui, INSURANCE_COVERAGE_PERCENT é 0.10, então o cálculo é * (1 - 0.10) = * 0.90
        BigDecimal dailyAmount = record.dailyAmount()
            .multiply(BigDecimal.ONE.subtract(INSURANCE_COVERAGE_PERCENT))
            .setScale(2, RoundingMode.HALF_UP);

        // COMPUTE WS-Daily-Co-Pay = FD-INFile-Patient-Amt-PDay - WS-Daily-Amt
        BigDecimal coPay = record.dailyAmount().subtract(dailyAmount);

        // COMPUTE WS-OutFile-Patient-Amt-PDay = FD-INFile-Patient-Tot-Amt + FD-INFile-Patient-Amt-PDay
        BigDecimal newTotalAmount = record.totalAmount().add(record.dailyAmount());

        return new BillingDetails(dailyAmount, coPay, newTotalAmount);
    }
}

/**
 * Value Object para encapsular o resultado de uma operação de validação.
 */
record ValidationResult(boolean isValid, List<String> errors) {}


// --- INFRASTRUCTURE ---

/**
 * Repositório para carregar os tipos de seguro válidos do arquivo INSTYPE.
 * Corresponde ao parágrafo 1010-Load-Type-Table.
 */
class InsuranceTypeRepository {
    private static final int MAX_TYPES = 10;

    /**
     * Lê o arquivo de tipos de seguro e retorna um conjunto de códigos válidos.
     * @param filePath O caminho para o arquivo INSTYPE.
     * @return Um Set de Strings contendo os códigos de seguro.
     */
    public Set<String> loadInsuranceTypes(String filePath) {
        try (Stream<String> lines = Files.lines(Paths.get(filePath))) {
            Set<String> types = lines
                .map(String::trim)
                .filter(line -> !line.isEmpty())
                .collect(Collectors.toSet());

            // 1019-Verify-Type-Table
            if (types.size() > MAX_TYPES) {
                System.err.println("** ERROR **: 1099-Verify-Type-Table");
                System.err.println("WS table size is too small for file.");
                System.err.println("Increase WS-Type-Table-Storage variables.");
                System.exit(9); // Simula GOBACK com RETURN-CODE = 9
            }
            return types;
        } catch (IOException e) {
            System.err.println("** ERROR **: 1015-Load-Type");
            System.err.println("Read INSTYPE Failed.");
            throw new RuntimeException("Could not load insurance types from " + filePath, e);
        }
    }
}

/**
 * Classe responsável por ler, analisar (parse) e escrever os dados dos pacientes.
 * Lida com a formatação de largura fixa dos arquivos.
 */
class PatientDataFileHandler {

    private final BufferedWriter validOutputWriter;
    private final BufferedWriter errorOutputWriter;

    public PatientDataFileHandler(BufferedWriter validOutputWriter, BufferedWriter errorOutputWriter) {
        this.validOutputWriter = validOutputWriter;
        this.errorOutputWriter = errorOutputWriter;
    }

    /**
     * Analisa uma linha de texto do arquivo de entrada e a converte em um objeto PatientRecord.
     * @param line A linha de texto do arquivo.
     * @return Um objeto PatientRecord.
     */
    public static PatientRecord parsePatientRecord(String line) {
        return new PatientRecord(
            line.substring(0, 5),   // Patient-Num
            line.substring(5, 15).trim(),  // Patient-FName
            line.substring(15, 25).trim(), // Patient-LName
            line.substring(25, 35), // Patient-Phone
            PatientType.fromCode(line.charAt(35)), // Patient-Type
            Integer.parseInt(line.substring(36, 40).trim()), // Patient-Bed-Id
            line.substring(40, 50), // Patient-Date-Admit
            CobolDecimal.parse(line.substring(50, 57), 2), // Patient-Amt-PDay
            Integer.parseInt(line.substring(57, 60).trim()), // Patient-Diag-Code
            line.substring(60, 63), // Patient-Ins-Type
            Integer.parseInt(line.substring(63, 66).trim()), // Patient-Stay-LTH
            NetworkStatus.fromCode(line.charAt(66)), // Patient-In-Out-Net
            CobolDecimal.parse(line.substring(67, 74), 2), // Patient-CoPay
            CobolDecimal.parse(line.substring(74, 81), 2), // Patient-Deduct
            CobolDecimal.parse(line.substring(81, 88), 2)  // Patient-Tot-Amt
        );
    }

    /**
     * Escreve um registro de paciente processado e válido no arquivo de saída.
     * Corresponde ao parágrafo 6000-Write-OutFile.
     * @param processedPatient O paciente processado.
     */
    public void writeValidRecord(ProcessedPatient processedPatient) {
        try {
            String outputLine = formatValidRecord(processedPatient);
            validOutputWriter.write(outputLine);
            validOutputWriter.newLine();
        } catch (IOException e) {
            throw new RuntimeException("Failed to write to output file.", e);
        }
    }

    /**
     * Escreve um registro inválido (a linha original) no arquivo de erro.
     * Corresponde ao parágrafo 6200-Write-ErrFile.
     * @param rawLine A linha original do arquivo de entrada que foi considerada inválida.
     */
    public void writeInvalidRecord(String rawLine) {
        try {
            errorOutputWriter.write(rawLine);
            errorOutputWriter.newLine();
        } catch (IOException e) {
            throw new RuntimeException("Failed to write to error file.", e);
        }
    }

    /**
     * Formata os dados de um paciente processado para o formato do arquivo de saída (HOSPOUT).
     * Corresponde à estrutura de WS-OutFile-Record.
     */
    private String formatValidRecord(ProcessedPatient processedPatient) {
        PatientRecord r = processedPatient.record();
        BillingDetails b = processedPatient.billing();

        String fullName = String.format("%-10s %-9s", r.firstName(), r.lastName()).substring(0, 20);
        String patientTypeStr = r.patientType() == PatientType.IN_PATIENT ? "In" : "Ot";
        String currentDate = LocalDate.now().format(DateTimeFormatter.ofPattern("MM/dd/yy"));
        String dailyAmountStr = new DecimalFormat("$$$,$$0.00").format(b.newTotalAmount());
        int newLengthOfStay = r.lengthOfStay() + 1;

        return String.format("%-5s  %-20s%-10s  %-2s%4d  %-8s  %10s  %03d  %-4s%03d    ",
            r.accountNumber(),
            fullName,
            r.phoneNumber(),
            patientTypeStr,
            r.bedId(),
            currentDate,
            dailyAmountStr,
            10, // WS-OutFile-Ins-Cov-Percent (hardcoded 10 in COBOL)
            r.insuranceType(),
            newLengthOfStay
        );
    }
}

/**
 * Classe responsável por gerar o relatório formatado (RPTFILE).
 * Gerencia o estado do relatório, como contagem de páginas e linhas.
 */
class DailyClaimsReportGenerator implements AutoCloseable {
    private static final int MAX_LINES_PER_PAGE = 60;
    private final BufferedWriter writer;
    private int lineCount = 0;
    private int pageCount = 0;

    public DailyClaimsReportGenerator(String reportFilePath) throws IOException {
        this.writer = Files.newBufferedWriter(Paths.get(reportFilePath));
    }

    /**
     * Escreve o cabeçalho da página no relatório.
     * Corresponde ao parágrafo 6110-Write-R1-Page-Header.
     */
    public void writePageHeader() {
        try {
            pageCount++;
            if (pageCount > 1) {
                writer.write("\f"); // Form feed for new page
            }

            String currentDate = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE);
            writer.write(String.format("Date: %-10s                     Group Claims Daily Totals                                             Page: %3d", currentDate, pageCount));
            writer.newLine();
            writer.newLine();

            writer.write("Account                                     I/O Bed    Admit         Daily     Diag Ins");
            writer.newLine();
            writer.write("Number  Patient Name        Phone Number        Pat. No.   Date          Amount    Code Typ Stay Network Co-Pay  Deduct");
            writer.newLine();
            writer.write("=====   =====================   ==============    === ====   ==========    ==========   === === ==== =======   ====   ======");
            writer.newLine();

            lineCount = 5; // Header takes 5 lines
        } catch (IOException e) {
            throw new RuntimeException("Failed to write report header.", e);
        }
    }

    /**
     * Adiciona uma linha de detalhe ao relatório para um paciente processado.
     * Gerencia a paginação automaticamente.
     * Corresponde aos parágrafos 6100-Write-R1 e 6120-Write-R1-Detail.
     * @param processedPatient O paciente cujos dados serão impressos.
     */
    public void addDetailLine(ProcessedPatient processedPatient) {
        try {
            if (lineCount >= MAX_LINES_PER_PAGE) {
                writePageHeader();
            }

            String detailLine = formatDetailLine(processedPatient);
            writer.write(detailLine);
            writer.newLine();
            lineCount++;
        } catch (IOException e) {
            throw new RuntimeException("Failed to write report detail line.", e);
        }
    }

    /**
     * Escreve o rodapé do relatório com as estatísticas finais.
     * Corresponde ao parágrafo 6130-Write-R1-Footer.
     * @param stats As estatísticas de processamento.
     */
    public void writeFooter(ProcessingStatistics stats) {
        try {
            // Check if footer fits on the current page
            if (lineCount + 15 > MAX_LINES_PER_PAGE) {
                writePageHeader();
            }

            writer.newLine();
            writeLine(String.format(" Number of Input Records Read:  %3d", stats.getInputRecordsRead()));
            writeLine(String.format("      Number of Valid Records:  %3d", stats.getValidRecordsWritten()));
            writeLine(String.format("    Number of Invalid Records:  %3d", stats.getInvalidRecordsWritten()));
            writeLine("Network In/Out Patients: ");
            writeLine(String.format("          In Network Patients:  %3d", stats.getInNetworkPatients()));
            writeLine(String.format("      Out of Network Patients:  %3d", stats.getOutOfNetworkPatients()));
            writeLine("Number of Insurance Types: ");

            // 6135-Display-Ins-Type-Messages
            stats.getInsuranceTypeCounts().forEach((type, count) -> {
                String typeDescription = switch (type) {
                    case "HMO" -> "       HMO";
                    case "PRI" -> "   Private";
                    case "PPO" -> "       PPO";
                    case "AFF" -> "Affordable";
                    case "MED" -> "  Medicare";
                    default -> String.format("%10s", type);
                };
                writeLine(String.format("                   %s: %3d", typeDescription, count));
            });

            writer.newLine();
            String grossTotal = new DecimalFormat(" $$,$$$,$$0.00").format(stats.getGrossTotalAmount());
            writeLine(String.format("   Grand Total: Daily Amounts: %s", grossTotal));

        } catch (IOException e) {
            throw new RuntimeException("Failed to write report footer.", e);
        }
    }

    private void writeLine(String line) {
        try {
            writer.write(line);
            writer.newLine();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private String formatDetailLine(ProcessedPatient pp) {
        PatientRecord r = pp.record();
        BillingDetails b = pp.billing();

        String fullName = String.format("%-10s %-10s", r.firstName(), r.lastName());
        String phone = String.format("(%s) %s-%s", r.phoneNumber().substring(0, 3), r.phoneNumber().substring(3, 6), r.phoneNumber().substring(6, 10));
        String patientType = r.patientType() == PatientType.IN_PATIENT ? "In" : "Out";
        String network = r.networkStatus() == NetworkStatus.IN_NETWORK ? "Net" : "Out";

        return String.format("%-5s %-21s %-15s %-3s %4d %-10s %10s %3d %-3s %3d %-7s %6s %7s",
            r.accountNumber(),
            fullName,
            phone,
            patientType,
            r.bedId(),
            r.admissionDate(),
            new DecimalFormat("$$,$$0.00").format(b.dailyAmount()),
            r.diagnosisCode(),
            r.insuranceType(),
            r.lengthOfStay(),
            network,
            new DecimalFormat("$$$$0").format(b.coPay()),
            new DecimalFormat("$$,$$$").format(r.deductible())
        );
    }

    @Override
    public void close() throws IOException {
        if (writer != null) {
            writer.close();
        }
    }
}

// --- UTILITY CLASSES ---

/**
 * Classe utilitária para lidar com a conversão de números decimais no formato COBOL.
 */
class CobolDecimal {
    /**
     * Converte uma string numérica (sem ponto decimal explícito) em um BigDecimal.
     * @param value A string a ser convertida (ex: "0012345").
     * @param scale O número de casas decimais (ex: 2 para V99).
     * @return Um objeto BigDecimal representando o valor.
     */
    public static BigDecimal parse(String value, int scale) {
        return new BigDecimal(value).movePointLeft(scale);
    }
}

/**
 * Classe para manter e gerenciar as estatísticas e contadores do processamento.
 * Corresponde a vários contadores em WS-File-Counters e WS-Program-Storage.
 */
class ProcessingStatistics {
    private long inputRecordsRead = 0;
    private long validRecordsWritten = 0;
    private long invalidRecordsWritten = 0;
    private long inNetworkPatients = 0;
    private long outOfNetworkPatients = 0;
    private BigDecimal grossTotalAmount = BigDecimal.ZERO;
    private final Map<String, Long> insuranceTypeCounts;

    public ProcessingStatistics(Set<String> insuranceTypes) {
        this.insuranceTypeCounts = new HashMap<>();
        insuranceTypes.forEach(type -> this.insuranceTypeCounts.put(type, 0L));
    }

    public void incrementInputRecordsRead() { this.inputRecordsRead++; }
    public void incrementValidRecordsWritten() { this.validRecordsWritten++; }
    public void incrementInvalidRecordsWritten() { this.invalidRecordsWritten++; }
    public void incrementInNetworkPatients() { this.inNetworkPatients++; }
    public void incrementOutOfNetworkPatients() { this.outOfNetworkPatients++; }
    public void addGrossTotal(BigDecimal amount) { this.grossTotalAmount = this.grossTotalAmount.add(amount); }
    public void countInsuranceType(String type) {
        this.insuranceTypeCounts.computeIfPresent(type, (k, v) -> v + 1);
    }

    public long getInputRecordsRead() { return inputRecordsRead; }
    public long getValidRecordsWritten() { return validRecordsWritten; }
    public long getInvalidRecordsWritten() { return invalidRecordsWritten; }
    public long getInNetworkPatients() { return inNetworkPatients; }
    public long getOutOfNetworkPatients() { return outOfNetworkPatients; }
    public BigDecimal getGrossTotalAmount() { return grossTotalAmount; }
    public Map<String, Long> getInsuranceTypeCounts() { return insuranceTypeCounts; }
}