package com.converted.cobol.mainframe.zos.ecbap;

import java.io.BufferedReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.IntSummaryStatistics;
import java.util.List;
import java.util.OptionalInt;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * Serviço de aplicação principal para a conversão do programa COBOL TABLE1.
 * Orquestra o carregamento de dados, processamento e exibição de resultados,
 * substituindo a lógica procedural do COBOL por uma abordagem orientada a objetos.
 */
public class Table1ApplicationService {

    private final InsurancePlanTypeRepository insurancePlanTypeRepository;
    private final DemonstrationTableLoader demonstrationTableLoader;
    private final PayrollService payrollService;
    private final BonusService bonusService;
    private final StatisticsService statisticsService;
    private final ReportGenerator reportGenerator;

    /**
     * Constrói o serviço de aplicação, inicializando todas as dependências necessárias.
     */
    public Table1ApplicationService() {
        this.insurancePlanTypeRepository = new InsurancePlanTypeRepository();
        this.demonstrationTableLoader = new DemonstrationTableLoader();
        this.payrollService = new PayrollService();
        this.bonusService = new BonusService();
        this.statisticsService = new StatisticsService();
        this.reportGenerator = new ReportGenerator();
    }

    /**
     * Ponto de entrada para a execução da aplicação.
     * Este método é o equivalente ao parágrafo 0000-Mainline do COBOL.
     */
    public void run() {
        try {
            // COBOL: PERFORM 1000-Begin-Job
            DataContainer data = initializeData();

            // COBOL: PERFORM 2000-Process
            ProcessedData results = processData(data);

            // A exibição (DISPLAY) é separada do processamento
            displayResults(data, results);

            // COBOL: PERFORM 3000-End-Job
            endJob();

        } catch (TableOverflowException e) {
            System.err.println("** ERROR **: " + e.getMessage());
            System.err.println("WS table size is too small for file.");
            System.err.println("Increase WS-Type-Table-Storage variables.");
            System.exit(9); // COBOL: MOVE +9 TO RETURN-CODE
        }
    }

    /**
     * Carrega todos os dados necessários para a aplicação, tanto do arquivo
     * quanto das constantes embutidas.
     * Corresponde aos parágrafos 1010-Load-Type-Table e 1100-Load-Other-Tables.
     * @return Um container com todos os dados carregados.
     */
    private DataContainer initializeData() {
        // COBOL: PERFORM 1010-Load-Type-Table
        List<String> insurancePlanTypes = insurancePlanTypeRepository.loadFromFile("TABLOAD");
        reportGenerator.displayTypeTableVerification(insurancePlanTypes);

        // COBOL: PERFORM 1100-Load-Other-Tables
        DemonstrationTables tables = demonstrationTableLoader.loadAllTables();

        return new DataContainer(insurancePlanTypes, tables);
    }

    /**
     * Executa a lógica de negócio principal sobre os dados carregados.
     * Corresponde à maior parte do parágrafo 2000-Process.
     * @param data Os dados de entrada.
     * @return Os resultados do processamento.
     */
    private ProcessedData processData(DataContainer data) {
        DemonstrationTables tables = data.demonstrationTables();

        // Processamento da tabela de folha de pagamento
        payrollService.processPayrolls(tables.payrollTable());
        PayrollTotals payrollTotals = payrollService.calculateTotals(tables.payrollTable());

        // Processamento da tabela de bônus
        bonusService.processBonuses(tables.bonusTable());
        BigDecimal grandTotalBonus = bonusService.calculateGrandTotal(tables.bonusTable());

        // Cálculos estatísticos sobre a tabela numérica simples
        StatisticsResult stats = statisticsService.calculate(tables.simpleNumericTable());

        return new ProcessedData(stats, payrollTotals, grandTotalBonus);
    }

    /**
     * Exibe todos os resultados do processamento.
     * Corresponde a todas as instruções DISPLAY do COBOL.
     * @param data Os dados originais carregados.
     * @param results Os dados processados.
     */
    private void displayResults(DataContainer data, ProcessedData results) {
        reportGenerator.displayAll(data.demonstrationTables(), results);
    }

    /**
     * Finaliza a execução do job.
     * Corresponde ao parágrafo 3000-End-Job.
     */
    private void endJob() {
        reportGenerator.displayEndOfJob();
    }

    /**
     * Ponto de entrada principal da aplicação Java.
     * Apenas instancia e executa o serviço de aplicação.
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        new Table1ApplicationService().run();
    }

    /**
     * Record para agrupar os dados carregados.
     */
    private record DataContainer(List<String> insurancePlanTypes, DemonstrationTables demonstrationTables) {}

    /**
     * Record para agrupar os resultados do processamento.
     */
    private record ProcessedData(StatisticsResult statistics, PayrollTotals payrollTotals, BigDecimal grandTotalBonus) {}
}

// --- DOMAIN MODEL (ENTITIES, VALUE OBJECTS) ---

/**
 * Representa uma coleção de todas as tabelas de demonstração carregadas
 * a partir das constantes do programa COBOL.
 */
record DemonstrationTables(
    List<String> simpleTable,
    List<Integer> simpleNumericTable,
    List<Integer> simpleFlatNumericTable,
    List<TwoDimStringEntry> twoDimTable,
    List<EmployeePayroll> payrollTable,
    List<EmployeeBonus> bonusTable,
    List<ThreeDimStringEntry> threeDimTable,
    List<ThreeDimStringEntry> threeDimIndexedTable
) {}

/**
 * Representa uma entrada em uma tabela de duas dimensões com valores de String.
 * COBOL: WS-DT-Table
 */
record TwoDimStringEntry(String key, List<String> values) {}

/**
 * Representa uma entrada em uma tabela de três dimensões com valores de String.
 * COBOL: WS-TT-Table
 */
record ThreeDimStringEntry(String key, List<TwoDimStringEntry> nestedValues) {}

/**
 * Entidade que representa os dados de folha de pagamento de um funcionário.
 * Corresponde a uma linha em WS-DTN-Table.
 */
class EmployeePayroll {
    private final String id;
    private final BigDecimal rate;
    private final BigDecimal hours;
    private BigDecimal grossPay;
    private BigDecimal deduction;
    private BigDecimal netPay;

    public EmployeePayroll(String id, BigDecimal rate, BigDecimal hours) {
        this.id = id;
        this.rate = rate;
        this.hours = hours;
        this.grossPay = BigDecimal.ZERO;
        this.deduction = BigDecimal.ZERO;
        this.netPay = BigDecimal.ZERO;
    }

    /**
     * Calcula o salário bruto, deduções e salário líquido.
     * COBOL: COMPUTE statements inside 2000-Process.
     */
    public void calculate() {
        // COMPUTE WS-DTN-L2-B(WS-DTN-SUB1, 3) = WS-DTN-L2-B(WS-DTN-SUB1, 1) * WS-DTN-L2-B(WS-DTN-SUB1, 2)
        this.grossPay = this.rate.multiply(this.hours).setScale(2, RoundingMode.HALF_UP);
        // COMPUTE WS-DTN-L2-B(WS-DTN-SUB1, 4) = WS-DTN-L2-B(WS-DTN-SUB1, 3) * .05
        this.deduction = this.grossPay.multiply(new BigDecimal("0.05")).setScale(2, RoundingMode.HALF_UP);
        // COMPUTE WS-DTN-L2-B(WS-DTN-SUB1, 5) = WS-DTN-L2-B(WS-DTN-SUB1, 3) - WS-DTN-L2-B(WS-DTN-SUB1, 4)
        this.netPay = this.grossPay.subtract(this.deduction);
    }

    // Getters
    public String getId() { return id; }
    public BigDecimal getRate() { return rate; }
    public BigDecimal getHours() { return hours; }
    public BigDecimal getGrossPay() { return grossPay; }
    public BigDecimal getDeduction() { return deduction; }
    public BigDecimal getNetPay() { return netPay; }
}

/**
 * Entidade que representa os dados de bônus de um funcionário.
 * Corresponde a uma linha em WS-DTHN-Table.
 */
class EmployeeBonus {
    private final String id;
    private final List<BigDecimal> bonusComponents;
    private BigDecimal totalBonus;

    public EmployeeBonus(String id, List<BigDecimal> bonusComponents) {
        this.id = id;
        this.bonusComponents = new ArrayList<>(bonusComponents);
        this.totalBonus = BigDecimal.ZERO;
    }

    /**
     * Calcula o bônus total para o funcionário.
     * COBOL: COMPUTE WS-DTHN-L2-B(...) = FUNCTION SUM(...)
     */
    public void calculateTotal() {
        this.totalBonus = bonusComponents.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    // Getters
    public String getId() { return id; }
    public List<BigDecimal> getBonusComponents() { return bonusComponents; }
    public BigDecimal getTotalBonus() { return totalBonus; }
}

/**
 * Value Object para armazenar os totais da folha de pagamento.
 */
record PayrollTotals(
    BigDecimal totalRate,
    BigDecimal totalHours,
    BigDecimal totalGrossPay,
    BigDecimal totalDeductions,
    BigDecimal totalNetPay
) {}

/**
 * Value Object para armazenar os resultados dos cálculos estatísticos.
 * COBOL: WS-Function-Storage
 */
record StatisticsResult(
    int maxSalary,
    int maxSalaryIndex, // Corresponds to Ord-Max
    double averageSalary,
    int salaryRange,
    long totalPayroll
) {}

// --- INFRASTRUCTURE (DATA ACCESS, PARSING) ---

/**
 * Repositório responsável por carregar os tipos de plano de seguro do arquivo TABLOAD.
 * Encapsula a lógica de I/O de arquivo.
 * COBOL: 1010-Load-Type-Table paragraph.
 */
class InsurancePlanTypeRepository {
    private static final int MAX_ELEMENTS = 10; // COBOL: WS-Type-Max-Element-Counter

    /**
     * Lê o arquivo TABLOAD e o carrega em uma lista de strings.
     * @param fileName O nome do arquivo a ser lido.
     * @return Uma lista de tipos de plano.
     * @throws TableOverflowException se o arquivo contiver mais registros que a capacidade da tabela.
     */
    public List<String> loadFromFile(String fileName) {
        // COBOL: OPEN INPUT TABLOAD
        List<String> types = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(Paths.get(fileName))) {
            String line;
            // COBOL: PERFORM 1015-Load-Type Until WS-TL-EOF
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    types.add(line.substring(0, Math.min(line.length(), 3))); // COBOL: MOVE TL-REC TO WS-Type
                }
            }
        } catch (IOException e) {
            // COBOL: IF NOT WS-TL-Good
            System.err.println("** ERROR **: Reading TABLOAD");
            System.err.println("Read TABLOAD Failed.");
            System.err.println("File Status: " + e.getMessage());
            System.exit(8); // COBOL: MOVE +8 TO RETURN-CODE, GOBACK
        }

        // COBOL: 1099-Verify-Type-Table
        if (types.size() > MAX_ELEMENTS) {
            throw new TableOverflowException("1099-Verify-Type-Table");
        }
        return types;
    }
}

/**
 * Carregador responsável por analisar as strings de dados fixos (HOLD areas)
 * e popular as estruturas de tabela.
 * COBOL: 1100-Load-Other-Tables paragraph.
 */
class DemonstrationTableLoader {

    // COBOL: WS-ST-HOLD
    private static final String ST_HOLD = "ST-A1ST-A2ST-A3ST-A4ST-A5";
    // COBOL: WS-STN-HOLD
    private static final String STN_HOLD = "0001000020000300004000050";
    // COBOL: WS-DT-HOLD
    private static final String[] DT_HOLD = {
        "DT-A1DTL11DTL12DTL13DTL14DTL15",
        "DT-A2DTL21DTL22DTL23DTL24DTL25",
        "DT-A3DTL31DTL32DTL33DTL34DTL35",
        "DT-A4DTL41DTL42DTL43DTL44DTL45",
        "DT-A5DTL51DTL52DTL53DTL54DTL55"
    };
    // COBOL: WS-DTN-HOLD
    private static final String[] DTN_HOLD = {
        "DT-A10100004000000000000000000",
        "DT-A20120004000000000000000000",
        "DT-A30150003000000000000000000",
        "DT-A40100002000000000000000000",
        "DT-A50120002000000000000000000"
    };
    // COBOL: WS-DTHN-HOLD
    private static final String[] DTHN_HOLD = {
        "DT-H10010000100001000010000000",
        "DT-H20020000000003000010000000",
        "DT-H30050000500005000050000000",
        "DT-H40025000210002300027000000",
        "DT-H50011000120001300014000000"
    };
    // COBOL: WS-TT-HOLD
    private static final String[] TT_HOLD = {
        "TT-A1" + "A1LB1B1LC1B1LC2B1LC3B1LC4B1LC5" + "A1LB2B2LC1B2LC2B2LC3B2LC4B2LC5" + "A1LB3B3LC1B3LC2B3LC3B3LC4B3LC5" + "A1LB4B4LC1B4LC2B4LC3B4LC4B4LC5" + "A1LB5B5LC1B5LC2B5LC3B5LC4B5LC5",
        "TT-A2" + "A2LB1B1LC1B1LC2B1LC3B1LC4B1LC5" + "A2LB2B2LC1B2LC2B2LC3B2LC4B2LC5" + "A2LB3B3LC1B3LC2B3LC3B3LC4B3LC5" + "A2LB4B4LC1B4LC2B4LC3B4LC4B4LC5" + "A2LB5B5LC1B5LC2B5LC3B5LC4B5LC5",
        "TT-A3" + "A3LB1B1LC1B1LC2B1LC3B1LC4B1LC5" + "A3LB2B2LC1B2LC2B2LC3B2LC4B2LC5" + "A3LB3B3LC1B3LC2B3LC3B3LC4B3LC5" + "A3LB4B4LC1B4LC2B4LC3B4LC4B4LC5" + "A3LB5B5LC1B5LC2B5LC3B5LC4B5LC5",
        "TT-A4" + "A4LB1B1LC1B1LC2B1LC3B1LC4B1LC5" + "A4LB2B2LC1B2LC2B2LC3B2LC4B2LC5" + "A4LB3B3LC1B3LC2B3LC3B3LC4B3LC5" + "A4LB4B4LC1B4LC2B4LC3B4LC4B4LC5" + "A4LB5B5LC1B5LC2B5LC3B5LC4B5LC5",
        "TT-A5" + "A5LB1B1LC1B1LC2B1LC3B1LC4B1LC5" + "A5LB2B2LC1B2LC2B2LC3B2LC4B2LC5" + "A5LB3B3LC1B3LC2B3LC3B3LC4B3LC5" + "A5LB4B4LC1B4LC2B4LC3B4LC4B4LC5" + "A5LB5B5LC1B5LC2B5LC3B5LC4B5LC5"
    };

    /**
     * Carrega todas as tabelas de demonstração.
     * @return Um objeto DemonstrationTables preenchido.
     */
    public DemonstrationTables loadAllTables() {
        return new DemonstrationTables(
            parseStringTable(ST_HOLD, 5, 5),
            parseNumericTable(STN_HOLD, 5, 5),
            parseNumericTable(STN_HOLD, 5, 5), // WS-STF-A is loaded from the same source
            parseTwoDimStringTable(DT_HOLD),
            parsePayrollTable(DTN_HOLD),
            parseBonusTable(DTHN_HOLD),
            parseThreeDimStringTable(TT_HOLD),
            parseThreeDimStringTable(TT_HOLD) // WS-TI-Table is loaded from the same source
        );
    }

    private List<String> parseStringTable(String data, int occurrences, int itemLength) {
        return IntStream.range(0, occurrences)
            .mapToObj(i -> data.substring(i * itemLength, (i + 1) * itemLength))
            .collect(Collectors.toList());
    }

    private List<Integer> parseNumericTable(String data, int occurrences, int itemLength) {
        return parseStringTable(data, occurrences, itemLength)
            .stream()
            .map(Integer::parseInt)
            .collect(Collectors.toList());
    }

    private List<TwoDimStringEntry> parseTwoDimStringTable(String[] data) {
        return Arrays.stream(data)
            .map(row -> {
                String key = row.substring(0, 5);
                List<String> values = parseStringTable(row.substring(5), 5, 5);
                return new TwoDimStringEntry(key, values);
            })
            .collect(Collectors.toList());
    }

    private List<ThreeDimStringEntry> parseThreeDimStringTable(String[] data) {
        return Arrays.stream(data)
            .map(row -> {
                String l1Key = row.substring(0, 5);
                List<TwoDimStringEntry> l2Entries = new ArrayList<>();
                for (int i = 0; i < 5; i++) {
                    String l2Block = row.substring(5 + (i * 30), 5 + ((i + 1) * 30));
                    String l2Key = l2Block.substring(0, 5);
                    List<String> l3Values = parseStringTable(l2Block.substring(5), 5, 5);
                    l2Entries.add(new TwoDimStringEntry(l2Key, l3Values));
                }
                return new ThreeDimStringEntry(l1Key, l2Entries);
            })
            .collect(Collectors.toList());
    }

    private List<EmployeePayroll> parsePayrollTable(String[] data) {
        return Arrays.stream(data)
            .map(row -> {
                String id = row.substring(0, 5);
                // PIC S999v99 is 5 digits, with 2 implied decimal places.
                BigDecimal rate = new BigDecimal(row.substring(5, 10)).movePointLeft(2);
                BigDecimal hours = new BigDecimal(row.substring(10, 15)).movePointLeft(2);
                return new EmployeePayroll(id, rate, hours);
            })
            .collect(Collectors.toList());
    }

    private List<EmployeeBonus> parseBonusTable(String[] data) {
        return Arrays.stream(data)
            .map(row -> {
                String id = row.substring(0, 5);
                // PIC S99999 is 5 digits, integer.
                List<BigDecimal> components = IntStream.range(0, 5)
                    .mapToObj(i -> {
                        String numStr = row.substring(5 + (i * 5), 5 + ((i + 1) * 5));
                        return new BigDecimal(numStr);
                    })
                    .collect(Collectors.toList());
                return new EmployeeBonus(id, components);
            })
            .collect(Collectors.toList());
    }
}

// --- DOMAIN SERVICES ---

/**
 * Serviço de domínio para encapsular a lógica de negócio relacionada à folha de pagamento.
 */
class PayrollService {
    /**
     * Processa a lista de registros de folha de pagamento para calcular os valores derivados.
     * @param payrolls A lista de registros de folha de pagamento.
     */
    public void processPayrolls(List<EmployeePayroll> payrolls) {
        payrolls.forEach(EmployeePayroll::calculate);
    }

    /**
     * Calcula os totais para todos os campos da folha de pagamento.
     * @param payrolls A lista de registros de folha de pagamento processados.
     * @return Um objeto PayrollTotals com as somas.
     */
    public PayrollTotals calculateTotals(List<EmployeePayroll> payrolls) {
        BigDecimal totalRate = payrolls.stream().map(EmployeePayroll::getRate).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalHours = payrolls.stream().map(EmployeePayroll::getHours).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalGrossPay = payrolls.stream().map(EmployeePayroll::getGrossPay).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalDeductions = payrolls.stream().map(EmployeePayroll::getDeduction).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalNetPay = payrolls.stream().map(EmployeePayroll::getNetPay).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new PayrollTotals(totalRate, totalHours, totalGrossPay, totalDeductions, totalNetPay);
    }
}

/**
 * Serviço de domínio para encapsular a lógica de negócio relacionada a bônus.
 */
class BonusService {
    /**
     * Processa a lista de registros de bônus para calcular os totais individuais.
     * @param bonuses A lista de registros de bônus.
     */
    public void processBonuses(List<EmployeeBonus> bonuses) {
        bonuses.forEach(EmployeeBonus::calculateTotal);
    }

    /**
     * Calcula o grande total de todos os bônus.
     * @param bonuses A lista de registros de bônus processados.
     * @return O valor total do bônus.
     */
    public BigDecimal calculateGrandTotal(List<EmployeeBonus> bonuses) {
        return bonuses.stream().map(EmployeeBonus::getTotalBonus).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}

/**
 * Serviço de domínio para realizar cálculos estatísticos.
 * COBOL: FUNCTION MAX, ORD-MAX, MEAN, RANGE, SUM
 */
class StatisticsService {
    public StatisticsResult calculate(List<Integer> data) {
        IntSummaryStatistics stats = data.stream().mapToInt(Integer::intValue).summaryStatistics();

        int maxSalary = stats.getMax();
        long totalPayroll = stats.getSum();
        double averageSalary = stats.getAverage();
        int salaryRange = stats.getMax() - stats.getMin();

        // Function Ord-Max: Find the index of the max value (1-based)
        OptionalInt maxIndexOpt = IntStream.range(0, data.size())
            .reduce((i, j) -> data.get(i) > data.get(j) ? i : j);
        int maxSalaryIndex = maxIndexOpt.isPresent() ? maxIndexOpt.getAsInt() + 1 : 0;

        return new StatisticsResult(maxSalary, maxSalaryIndex, averageSalary, salaryRange, totalPayroll);
    }
}

// --- PRESENTATION ---

/**
 * Classe responsável por gerar a saída para o console, separando a lógica de
 * apresentação da lógica de negócio.
 * Corresponde a todas as instruções DISPLAY do COBOL.
 */
class ReportGenerator {
    private final DecimalFormat moneyFormat = new DecimalFormat("#,##0.00");
    private final DecimalFormat integerFormat = new DecimalFormat("#,##0");

    public void displayTypeTableVerification(List<String> types) {
        System.out.println("1099-Verify-Type-Table: Running");
        System.out.println("WS-Type-Table: ");
        types.forEach(System.out::println);
    }

    public void displayAll(DemonstrationTables tables, Table1ApplicationService.ProcessedData results) {
        System.out.println("2000-Process: ");

        displaySimpleTable(tables.simpleTable());
        displayTwoDimTable(tables.twoDimTable());
        displayThreeDimTable(tables.threeDimTable());
        displayThreeDimIndexedTable(tables.threeDimIndexedTable());
        displaySimpleNumericTable(tables.simpleNumericTable());
        displaySimpleFlatNumericTable(tables.simpleFlatNumericTable());
        displayStatistics(results.statistics());
        displayPayrollTableBeforeProcessing(tables.payrollTable());
        displayPayrollCalculations(tables.payrollTable());
        displayPayrollTableAfterProcessing(tables.payrollTable());
        displayPayrollTotals(results.payrollTotals());
        displayBonusCalculations(tables.bonusTable(), results.grandTotalBonus());
        displayBonusTableAfterProcessing(tables.bonusTable());
    }

    private void displaySimpleTable(List<String> table) {
        System.out.println("This is the Simple Table:");
        System.out.println("Using numbers:");
        for (int i = 0; i < table.size(); i++) {
            System.out.println("WS-ST-Table - " + (i + 1) + ": " + table.get(i));
        }
        System.out.println();

        System.out.println("This is the Simple Table:");
        System.out.println("Subscript Addition:");
        table.forEach(entry -> System.out.println("WS-ST-Table Entry: " + entry));
        System.out.println();

        System.out.println("This is the Simple Table:");
        System.out.println("Subscript P-Varying:");
        table.forEach(entry -> System.out.println("WS-ST-Table Entry: " + entry));
        System.out.println();
    }

    private void displayTwoDimTable(List<TwoDimStringEntry> table) {
        System.out.println("This is the Two Dim Table:");
        System.out.println("Using numbers:");
        for (int i = 0; i < table.size(); i++) {
            TwoDimStringEntry row = table.get(i);
            for (int j = 0; j < row.values().size(); j++) {
                System.out.println("WS-DT-Table " + (i + 1) + "-Level " + (j + 1) + ": " + row.key() + "-" + row.values().get(j));
            }
            System.out.println();
        }

        System.out.println("This is the Two Dim Table:");
        System.out.println("Subscript Addition:");
        table.forEach(row -> {
            System.out.println("WS-DT-Table Entry: " + row.key());
            row.values().forEach(val -> System.out.println("      WS-DT-SUB Entry: " + val));
        });
        System.out.println();

        System.out.println("This is the Two Dim Table:");
        System.out.println("Subscript P-Varying:");
        table.forEach(row -> {
            System.out.println("WS-DT-Table Entry: " + row.key());
            row.values().forEach(val -> System.out.println("      WS-DT-SUB Entry: " + val));
        });
        System.out.println();
    }

    private void displayThreeDimTable(List<ThreeDimStringEntry> table) {
        System.out.println("This is the Three Dim Table:");
        System.out.println("Using numbers:");
        System.out.println("** Yeah, Not gonna type all that out.***");
        System.out.println();

        System.out.println("This is the Three Dim Table:");
        System.out.println("Subscript Addition:");
        table.forEach(l1 -> {
            System.out.println("WS-TT-Table Entry: " + l1.key());
            l1.nestedValues().forEach(l2 -> {
                System.out.println("      WS-TT-SUB Entry: " + l2.key());
                l2.values().forEach(l3 -> System.out.println("           WS-TT-SUB-SUB Entry: " + l3));
            });
        });
        System.out.println();

        System.out.println("This is the Three Dim Table:");
        System.out.println("Subscript P-Varying:");
        table.forEach(l1 -> {
            System.out.println("WS-TT-Table Entry: " + l1.key());
            l1.nestedValues().forEach(l2 -> {
                System.out.println("      WS-TT-SUB Entry: " + l2.key());
                l2.values().forEach(l3 -> System.out.println("           WS-TT-SUB-SUB Entry: " + l3));
            });
        });
        System.out.println();
    }

    private void displayThreeDimIndexedTable(List<ThreeDimStringEntry> table) {
        System.out.println("This is the 3D Indexed Table:");
        System.out.println("Index-Varying:");
        table.forEach(l1 -> {
            System.out.println("WS-TI-Table Entry: " + l1.key());
            l1.nestedValues().forEach(l2 -> {
                System.out.println("      WS-TI-SUB Entry: " + l2.key());
                l2.values().forEach(l3 -> System.out.println("           WS-TI3-SUB-SUB Entry: " + l3));
            });
        });
        System.out.println();
    }

    private void displaySimpleNumericTable(List<Integer> table) {
        System.out.println("This is the Simple Number Table:");
        System.out.println("Using numbers:");
        for (int i = 0; i < table.size(); i++) {
            System.out.println("WS-STN-Table - " + (i + 1) + ": " + table.get(i));
        }
        System.out.println();

        System.out.println("This is the Simple Number Table:");
        System.out.println("Subscript Addition:");
        table.forEach(entry -> System.out.println("WS-STN-Table Entry: " + entry));
        System.out.println();

        System.out.println("This is the Simple Number Table:");
        System.out.println("Subscript P-Varying:");
        table.forEach(entry -> System.out.println("WS-STN-Table Entry: " + entry));
        System.out.println();
    }

    private void displaySimpleFlatNumericTable(List<Integer> table) {
        System.out.println("This is the Simple Flat Numbers Table:");
        System.out.println("Subscript Addition:");
        table.forEach(entry -> System.out.println("WS-ST-Table Entry: " + entry));
        System.out.println();
    }

    private void displayStatistics(StatisticsResult stats) {
        System.out.println(" Max-Salary    = " + moneyFormat.format(stats.maxSalary()));
        System.out.println(" I             = " + stats.maxSalaryIndex());
        System.out.println(" Avg-Salary    = " + moneyFormat.format(stats.averageSalary()));
        System.out.println(" Salary-Range  = " + moneyFormat.format(stats.salaryRange()));
        System.out.println(" Total-Payroll = " + moneyFormat.format(stats.totalPayroll()));
        System.out.println();
    }

    private void displayPayrollTableBeforeProcessing(List<EmployeePayroll> payrolls) {
        System.out.println("This is the Two Dim Number Table:");
        System.out.println("Subscript P-Varying:");
        payrolls.forEach(p -> {
            System.out.println("WS-DT-Table Entry: " + p.getId());
            System.out.println("      WS-DTN-SUB Entry: " + moneyFormat.format(p.getRate()));
            System.out.println("      WS-DTN-SUB Entry: " + moneyFormat.format(p.getHours()));
            System.out.println("      WS-DTN-SUB Entry: " + moneyFormat.format(p.getGrossPay()));
            System.out.println("      WS-DTN-SUB Entry: " + moneyFormat.format(p.getDeduction()));
            System.out.println("      WS-DTN-SUB Entry: " + moneyFormat.format(p.getNetPay()));
        });
        System.out.println();
    }

    private void displayPayrollCalculations(List<EmployeePayroll> payrolls) {
        System.out.println("Two Dim Table - Calc Gross Pay:");
        System.out.println("Subscript P-Varying:");
        payrolls.forEach(p -> {
            System.out.println("      Gross Pay =: " + moneyFormat.format(p.getGrossPay()));
            System.out.println("      Deduction =: " + moneyFormat.format(p.getDeduction()));
            System.out.println("        Net Pay =: " + moneyFormat.format(p.getNetPay()));
        });
        System.out.println();
    }

    private void displayPayrollTableAfterProcessing(List<EmployeePayroll> payrolls) {
        System.out.println("This is the Two Dim Number Table:");
        System.out.println("Subscript P-Varying:");
        payrolls.forEach(p -> {
            System.out.println("WS-DT-Table Entry: " + p.getId());
            System.out.println("      WS-DTN-SUB Entry: " + moneyFormat.format(p.getRate()));
            System.out.println("      WS-DTN-SUB Entry: " + moneyFormat.format(p.getHours()));
            System.out.println("      WS-DTN-SUB Entry: " + moneyFormat.format(p.getGrossPay()));
            System.out.println("      WS-DTN-SUB Entry: " + moneyFormat.format(p.getDeduction()));
            System.out.println("      WS-DTN-SUB Entry: " + moneyFormat.format(p.getNetPay()));
        });
        System.out.println();
    }

    private void displayPayrollTotals(PayrollTotals totals) {
        System.out.println(" Sum of Rate    = " + moneyFormat.format(totals.totalRate()));
        System.out.println(" Sum of Hours   = " + moneyFormat.format(totals.totalHours()));
        System.out.println(" Sum of GPay    = " + moneyFormat.format(totals.totalGrossPay()));
        System.out.println(" Deductions     = " + moneyFormat.format(totals.totalDeductions()));
        System.out.println(" Net Payroll    = " + moneyFormat.format(totals.totalNetPay()));
        System.out.println();
    }

    private void displayBonusCalculations(List<EmployeeBonus> bonuses, BigDecimal grandTotalBonus) {
        System.out.println("Two Dim Table - Horizontal Numbers:");
        System.out.println();
        bonuses.forEach(b -> System.out.println("Total Emp Bonus =: " + integerFormat.format(b.getTotalBonus())));
        System.out.println("Gross Emp Bonus =: " + integerFormat.format(grandTotalBonus));
        System.out.println();
    }

    private void displayBonusTableAfterProcessing(List<EmployeeBonus> bonuses) {
        System.out.println("This is the Two Dim HNumber Table:");
        System.out.println("Subscript P-Varying:");
        bonuses.forEach(b -> {
            System.out.println("WS-DT-HTable Entry: " + b.getId());
            Stream.concat(b.getBonusComponents().stream(), Stream.of(b.getTotalBonus()))
                  .forEach(val -> System.out.println("      WS-DTHN-SUB Entry: " + integerFormat.format(val)));
        });
        System.out.println();
    }

    public void displayEndOfJob() {
        System.out.println("3000-EOJ: ");
        System.out.println("Normally, I would have something to do here");
    }
}

// --- EXCEPTIONS ---

/**
 * Exceção customizada para indicar que uma tabela em memória excedeu seu tamanho máximo.
 * COBOL: RETURN-CODE = 0009
 */
class TableOverflowException extends RuntimeException {
    public TableOverflowException(String message) {
        super(message);
    }
}