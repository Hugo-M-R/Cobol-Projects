package com.converted.cobol.mainframe.zos.ecbap;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * Serviço de aplicação principal que orquestra a lógica do programa COBOL TABLE1.
 * Este serviço é responsável por inicializar os dados, executar o processamento
 * e finalizar o trabalho, espelhando o fluxo do COBOL original.
 */
public class Table1ApplicationService {

    private final InsuranceTypeLoader insuranceTypeLoader;
    private final StaticDataInitializer staticDataInitializer;
    private final PayrollService payrollService;
    private final BonusService bonusService;
    private final StatisticsService statisticsService;
    private final ReportDisplayService reportDisplayService;

    // Data loaded during initialization
    private List<InsuranceType> insuranceTypes;
    private List<String> simpleTable;
    private List<Integer> simpleNumericTable;
    private List<Integer> simpleFlatNumericTable;
    private List<TwoDimTableRow> twoDimTable;
    private List<EmployeePayroll> employeePayrolls;
    private List<EmployeeBonus> employeeBonuses;
    private List<ThreeDimTableLayer> threeDimTable;

    /**
     * Construtor que injeta as dependências de serviço necessárias.
     */
    public Table1ApplicationService() {
        this.insuranceTypeLoader = new InsuranceTypeLoader();
        this.staticDataInitializer = new StaticDataInitializer();
        this.payrollService = new PayrollService();
        this.bonusService = new BonusService();
        this.statisticsService = new StatisticsService();
        this.reportDisplayService = new ReportDisplayService();
    }

    /**
     * Ponto de entrada principal para a execução da aplicação.
     * Orquestra as fases de inicialização, processamento e finalização.
     */
    public void run() {
        try {
            initializeData(); // Corresponds to 1000-Begin-Job
            processData();    // Corresponds to 2000-Process
            endJob();         // Corresponds to 3000-End-Job
        } catch (TableLoadException e) {
            System.err.println(e.getMessage());
            System.exit(e.getReturnCode());
        } catch (Exception e) {
            System.err.println("An unexpected error occurred: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }

    /**
     * Carrega todos os dados necessários para o processamento, tanto do arquivo
     * quanto das constantes estáticas.
     * Corresponde aos parágrafos 1010-Load-Type-Table e 1100-Load-Other-Tables.
     */
    private void initializeData() {
        System.out.println("1000-Begin-Job: Initializing data...");
        this.insuranceTypes = insuranceTypeLoader.loadTypesFromFile("TABLOAD");
        reportDisplayService.displayInsuranceTypes(insuranceTypes);

        this.simpleTable = staticDataInitializer.initializeSimpleTable();
        this.simpleNumericTable = staticDataInitializer.initializeSimpleNumericTable();
        this.simpleFlatNumericTable = staticDataInitializer.initializeSimpleFlatNumericTable();
        this.twoDimTable = staticDataInitializer.initializeTwoDimTable();
        this.employeePayrolls = staticDataInitializer.initializeEmployeePayrolls();
        this.employeeBonuses = staticDataInitializer.initializeEmployeeBonuses();
        this.threeDimTable = staticDataInitializer.initializeThreeDimTable();
        System.out.println("Initialization complete.\n");
    }

    /**
     * Executa a lógica de negócio principal: exibe os dados das tabelas,
     * realiza cálculos estatísticos, de folha de pagamento e de bônus.
     * Corresponde ao parágrafo 2000-Process.
     */
    private void processData() {
        System.out.println("2000-Process: Starting main processing...");

        reportDisplayService.displaySimpleTable(simpleTable);
        reportDisplayService.displaySimpleNumericTable("Simple Number Table", simpleNumericTable);
        reportDisplayService.displaySimpleNumericTable("Simple Flat Numbers Table", simpleFlatNumericTable);
        
        processSimpleTableStatistics();

        reportDisplayService.displayTwoDimTable(twoDimTable);
        reportDisplayService.displayThreeDimTable(threeDimTable);
        // A tabela indexada (WS-TI-Table) é estruturalmente idêntica à de 3 dimensões em Java.
        // Apenas a exibimos para mostrar que os dados foram carregados.
        reportDisplayService.displayThreeDimTableAsIndexed(threeDimTable);

        processPayroll();
        processBonuses();

        System.out.println("Main processing finished.\n");
    }

    /**
     * Realiza e exibe os cálculos estatísticos sobre a tabela numérica simples.
     */
    private void processSimpleTableStatistics() {
        System.out.println("Now, let's play with functions");
        List<BigDecimal> salaries = simpleNumericTable.stream()
            .map(BigDecimal::new)
            .collect(Collectors.toList());

        BigDecimal maxSalary = statisticsService.max(salaries);
        int maxSalaryIndex = statisticsService.ordMax(salaries);
        BigDecimal avgSalary = statisticsService.mean(salaries);
        BigDecimal salaryRange = statisticsService.range(salaries);
        BigDecimal totalPayroll = statisticsService.sum(salaries);

        System.out.println(" Max-Salary    = " + formatDecimal(maxSalary, 6, 2));
        System.out.println(" I             = " + maxSalaryIndex);
        System.out.println(" Avg-Salary    = " + formatDecimal(avgSalary, 6, 2));
        System.out.println(" Salary-Range  = " + formatDecimal(salaryRange, 6, 2));
        System.out.println(" Total-Payroll = " + formatDecimal(totalPayroll, 6, 2));
        System.out.println();
    }

    /**
     * Orquestra o processamento da folha de pagamento: exibe o estado inicial,
     * calcula os valores e exibe os resultados e os totais.
     */
    private void processPayroll() {
        reportDisplayService.displayPayrollTable("Initial Two Dim Number Table", employeePayrolls);
        
        payrollService.calculatePayroll(employeePayrolls);
        reportDisplayService.displayPayrollCalculations(employeePayrolls);

        reportDisplayService.displayPayrollTable("Final Two Dim Number Table", employeePayrolls);

        PayrollTotals totals = payrollService.calculateTotals(employeePayrolls);
        reportDisplayService.displayPayrollTotals(totals);
    }

    /**
     * Orquestra o processamento de bônus: calcula os bônus individuais e o total,
     * e exibe os resultados.
     */
    private void processBonuses() {
        bonusService.calculateBonuses(employeeBonuses);
        BigDecimal grandTotalBonus = bonusService.calculateGrandTotal(employeeBonuses);
        
        reportDisplayService.displayBonusCalculations(employeeBonuses, grandTotalBonus);
        reportDisplayService.displayBonusTable("Final Two Dim HNumber Table", employeeBonuses);
    }
    
    /**
     * Formata um BigDecimal para exibição, similar ao COBOL.
     */
    private String formatDecimal(BigDecimal value, int integerDigits, int fractionalDigits) {
        if (value == null) return "null";
        String pattern = "0".repeat(integerDigits) + "." + "0".repeat(fractionalDigits);
        DecimalFormat df = new DecimalFormat(pattern);
        return df.format(value);
    }

    /**
     * Exibe a mensagem de final de trabalho.
     * Corresponde ao parágrafo 3000-End-Job.
     */
    private void endJob() {
        System.out.println("3000-EOJ: ");
        System.out.println("Normally, I would have something to do here");
    }

    /**
     * Ponto de entrada da aplicação Java.
     * Apenas instancia e executa o serviço de aplicação.
     * @param args Argumentos da linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        new Table1ApplicationService().run();
    }
}

// -----------------------------------------------------------------------------
// DOMAIN MODEL (ENTITIES, VALUE OBJECTS, ENUMS)
// -----------------------------------------------------------------------------

/**
 * Enum que representa os tipos de plano de seguro.
 * Corresponde a `WS-Type` e seus `88 levels`.
 */
enum InsuranceType {
    HMO("HMO"),
    PRIVATE("PRI"),
    PPO("PPO"),
    AFFORDABLE("AFF"),
    MEDICARE("MED"),
    UNKNOWN("N/A");

    private final String code;

    InsuranceType(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public static InsuranceType fromCode(String code) {
        for (InsuranceType type : values()) {
            if (type.code.equalsIgnoreCase(code)) {
                return type;
            }
        }
        return UNKNOWN;
    }
}

/**
 * Entidade que representa os dados de folha de pagamento de um funcionário.
 * Corresponde a uma ocorrência em `WS-DTN-Table`.
 */
class EmployeePayroll {
    private final String id; // Corresponds to WS-DTN-A
    private BigDecimal rate; // Corresponds to WS-DTN-L2-B(..., 1)
    private BigDecimal hours; // Corresponds to WS-DTN-L2-B(..., 2)
    private BigDecimal grossPay; // Corresponds to WS-DTN-L2-B(..., 3)
    private BigDecimal deduction; // Corresponds to WS-DTN-L2-B(..., 4)
    private BigDecimal netPay; // Corresponds to WS-DTN-L2-B(..., 5)

    public EmployeePayroll(String id, BigDecimal rate, BigDecimal hours) {
        this.id = id;
        this.rate = rate;
        this.hours = hours;
        this.grossPay = BigDecimal.ZERO;
        this.deduction = BigDecimal.ZERO;
        this.netPay = BigDecimal.ZERO;
    }

    // Getters
    public String getId() { return id; }
    public BigDecimal getRate() { return rate; }
    public BigDecimal getHours() { return hours; }
    public BigDecimal getGrossPay() { return grossPay; }
    public BigDecimal getDeduction() { return deduction; }
    public BigDecimal getNetPay() { return netPay; }

    // Setters for calculated fields
    public void setGrossPay(BigDecimal grossPay) { this.grossPay = grossPay; }
    public void setDeduction(BigDecimal deduction) { this.deduction = deduction; }
    public void setNetPay(BigDecimal netPay) { this.netPay = netPay; }
}

/**
 * Entidade que representa os dados de bônus de um funcionário.
 * Corresponde a uma ocorrência em `WS-DTHN-Table`.
 */
class EmployeeBonus {
    private final String id; // Corresponds to WS-DTHN-A
    private final List<BigDecimal> bonusComponents; // Corresponds to WS-DTHN-L2-B(..., 1-4)
    private BigDecimal totalBonus; // Corresponds to WS-DTHN-L2-B(..., 5)

    public EmployeeBonus(String id, List<BigDecimal> bonusComponents) {
        this.id = id;
        this.bonusComponents = new ArrayList<>(bonusComponents);
        this.totalBonus = BigDecimal.ZERO;
    }

    // Getters
    public String getId() { return id; }
    public List<BigDecimal> getBonusComponents() { return Collections.unmodifiableList(bonusComponents); }
    public BigDecimal getTotalBonus() { return totalBonus; }

    // Setter for calculated field
    public void setTotalBonus(BigDecimal totalBonus) { this.totalBonus = totalBonus; }
}

/**
 * Value Object para armazenar os totais da folha de pagamento.
 */
record PayrollTotals(BigDecimal totalRate, BigDecimal totalHours, BigDecimal totalGrossPay, BigDecimal totalDeductions, BigDecimal totalNetPay) {}

/**
 * Value Object que representa uma linha da tabela de duas dimensões.
 * Corresponde a `WS-DT-Table OCCURS`.
 */
record TwoDimTableRow(String header, List<String> values) {}

/**
 * Value Object que representa uma camada da tabela de três dimensões.
 * Corresponde a `WS-TT-Table OCCURS`.
 */
record ThreeDimTableLayer(String header, List<TwoDimTableRow> rows) {}


// -----------------------------------------------------------------------------
// DOMAIN SERVICES
// -----------------------------------------------------------------------------

/**
 * Serviço de domínio responsável pela lógica de cálculo da folha de pagamento.
 */
class PayrollService {
    private static final BigDecimal DEDUCTION_RATE = new BigDecimal("0.05");

    /**
     * Calcula o pagamento bruto, deduções e pagamento líquido para uma lista de funcionários.
     * @param payrolls A lista de registros de folha de pagamento a ser processada.
     */
    public void calculatePayroll(List<EmployeePayroll> payrolls) {
        for (EmployeePayroll payroll : payrolls) {
            BigDecimal grossPay = payroll.getRate().multiply(payroll.getHours()).setScale(2, RoundingMode.HALF_UP);
            BigDecimal deduction = grossPay.multiply(DEDUCTION_RATE).setScale(2, RoundingMode.HALF_UP);
            BigDecimal netPay = grossPay.subtract(deduction);

            payroll.setGrossPay(grossPay);
            payroll.setDeduction(deduction);
            payroll.setNetPay(netPay);
        }
    }

    /**
     * Calcula os totais de todas as colunas da folha de pagamento.
     * @param payrolls A lista de registros de folha de pagamento processados.
     * @return Um objeto PayrollTotals contendo a soma de cada coluna.
     */
    public PayrollTotals calculateTotals(List<EmployeePayroll> payrolls) {
        BigDecimal totalRate = sum(payrolls, EmployeePayroll::getRate);
        BigDecimal totalHours = sum(payrolls, EmployeePayroll::getHours);
        BigDecimal totalGrossPay = sum(payrolls, EmployeePayroll::getGrossPay);
        BigDecimal totalDeductions = sum(payrolls, EmployeePayroll::getDeduction);
        BigDecimal totalNetPay = sum(payrolls, EmployeePayroll::getNetPay);
        return new PayrollTotals(totalRate, totalHours, totalGrossPay, totalDeductions, totalNetPay);
    }

    private BigDecimal sum(List<EmployeePayroll> list, java.util.function.Function<EmployeePayroll, BigDecimal> mapper) {
        return list.stream().map(mapper).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}

/**
 * Serviço de domínio responsável pela lógica de cálculo de bônus.
 */
class BonusService {
    /**
     * Calcula o bônus total para cada funcionário na lista.
     * @param bonuses A lista de registros de bônus a ser processada.
     */
    public void calculateBonuses(List<EmployeeBonus> bonuses) {
        for (EmployeeBonus bonus : bonuses) {
            BigDecimal total = bonus.getBonusComponents().stream().reduce(BigDecimal.ZERO, BigDecimal::add);
            bonus.setTotalBonus(total);
        }
    }

    /**
     * Calcula o grande total de todos os bônus dos funcionários.
     * @param bonuses A lista de registros de bônus processados.
     * @return O grande total dos bônus.
     */
    public BigDecimal calculateGrandTotal(List<EmployeeBonus> bonuses) {
        return bonuses.stream()
            .map(EmployeeBonus::getTotalBonus)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}

/**
 * Serviço de domínio para funções estatísticas genéricas.
 * Corresponde às funções `MAX`, `ORD-MAX`, `MEAN`, `RANGE`, `SUM` do COBOL.
 */
class StatisticsService {
    public BigDecimal sum(List<BigDecimal> numbers) {
        return numbers.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal max(List<BigDecimal> numbers) {
        return numbers.stream().max(Comparator.naturalOrder()).orElse(BigDecimal.ZERO);
    }

    public BigDecimal min(List<BigDecimal> numbers) {
        return numbers.stream().min(Comparator.naturalOrder()).orElse(BigDecimal.ZERO);
    }

    public BigDecimal mean(List<BigDecimal> numbers) {
        if (numbers.isEmpty()) return BigDecimal.ZERO;
        BigDecimal total = sum(numbers);
        return total.divide(new BigDecimal(numbers.size()), 2, RoundingMode.HALF_UP);
    }

    public BigDecimal range(List<BigDecimal> numbers) {
        if (numbers.isEmpty()) return BigDecimal.ZERO;
        return max(numbers).subtract(min(numbers));
    }

    /**
     * Retorna o índice (base 1) do maior valor na lista.
     * @param numbers A lista de números.
     * @return O índice baseado em 1 do valor máximo.
     */
    public int ordMax(List<BigDecimal> numbers) {
        if (numbers.isEmpty()) return 0;
        BigDecimal maxVal = max(numbers);
        return numbers.indexOf(maxVal) + 1;
    }
}

// -----------------------------------------------------------------------------
// DATA HANDLERS (FILE I/O, INITIALIZATION)
// -----------------------------------------------------------------------------

/**
 * Responsável por carregar a tabela de tipos de seguro do arquivo `TABLOAD`.
 * Corresponde ao parágrafo 1010-Load-Type-Table.
 */
class InsuranceTypeLoader {
    private static final int MAX_TABLE_SIZE = 10;
    private static final String FILENAME = "TABLOAD";

    /**
     * Lê o arquivo e o carrega em uma lista de InsuranceType.
     * Se o arquivo não existir, ele é criado com dados de exemplo.
     * @param filename O nome do arquivo a ser lido.
     * @return Uma lista de InsuranceType.
     * @throws TableLoadException se a tabela exceder o tamanho máximo ou houver erro de leitura.
     */
    public List<InsuranceType> loadTypesFromFile(String filename) {
        ensureFileExists();
        List<InsuranceType> types = new ArrayList<>();
        int recordsRead = 0;

        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = reader.readLine()) != null) {
                recordsRead++;
                if (recordsRead > MAX_TABLE_SIZE) {
                    throw new TableLoadException(
                        "** ERROR **: 1099-Verify-Type-Table\n" +
                        "WS table size is too small for file.\n" +
                        "Increase WS-Type-Table-Storage variables.", 9);
                }
                if (!line.trim().isEmpty()) {
                    types.add(InsuranceType.fromCode(line.trim()));
                }
            }
        } catch (IOException e) {
            throw new TableLoadException(
                "** ERROR **: 1015-TABLOAD\n" +
                "Read TABLOAD Failed.\n" +
                "File Status: " + e.getMessage(), 8);
        }
        return types;
    }

    private void ensureFileExists() {
        File file = new File(FILENAME);
        if (!file.exists()) {
            System.out.println("File " + FILENAME + " not found. Creating with default data.");
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
                writer.write("HMO\n");
                writer.write("PRI\n");
                writer.write("PPO\n");
                writer.write("AFF\n");
                writer.write("MED\n");
            } catch (IOException e) {
                System.err.println("Could not create default " + FILENAME + " file: " + e.getMessage());
            }
        }
    }
}

/**
 * Responsável por inicializar as estruturas de dados a partir de valores
 * estáticos, simulando o `MOVE` de áreas `HOLD` para tabelas em `WORKING-STORAGE`.
 * Corresponde ao parágrafo 1100-Load-Other-Tables.
 */
class StaticDataInitializer {

    public List<String> initializeSimpleTable() {
        String hold = "ST-A1ST-A2ST-A3ST-A4ST-A5";
        return splitString(hold, 5);
    }

    public List<Integer> initializeSimpleNumericTable() {
        String hold = "0001000020000300004000050";
        return splitString(hold, 5).stream().map(Integer::parseInt).collect(Collectors.toList());
    }

    public List<Integer> initializeSimpleFlatNumericTable() {
        // Same data source as simple numeric table in COBOL
        return initializeSimpleNumericTable();
    }

    public List<TwoDimTableRow> initializeTwoDimTable() {
        String[] hold = {
            "DT-A1DTL11DTL12DTL13DTL14DTL15",
            "DT-A2DTL21DTL22DTL23DTL24DTL25",
            "DT-A3DTL31DTL32DTL33DTL34DTL35",
            "DT-A4DTL41DTL42DTL43DTL44DTL45",
            "DT-A5DTL51DTL52DTL53DTL54DTL55"
        };
        List<TwoDimTableRow> table = new ArrayList<>();
        for (String rowData : hold) {
            String header = rowData.substring(0, 5);
            List<String> values = splitString(rowData.substring(5), 5);
            table.add(new TwoDimTableRow(header, values));
        }
        return table;
    }

    public List<EmployeePayroll> initializeEmployeePayrolls() {
        String[] hold = {
            "DT-A10100004000000000000000000",
            "DT-A20120004000000000000000000",
            "DT-A30150003000000000000000000",
            "DT-A40100002000000000000000000",
            "DT-A50120002000000000000000000"
        };
        List<EmployeePayroll> payrolls = new ArrayList<>();
        for (String rowData : hold) {
            String id = rowData.substring(0, 5);
            // PIC S999v99 from a 5-char string
            BigDecimal rate = new BigDecimal(rowData.substring(5, 10)).movePointLeft(2);
            BigDecimal hours = new BigDecimal(rowData.substring(10, 15)).movePointLeft(2);
            payrolls.add(new EmployeePayroll(id, rate, hours));
        }
        return payrolls;
    }

    public List<EmployeeBonus> initializeEmployeeBonuses() {
        String[] hold = {
            "DT-H10010000100001000010000000",
            "DT-H20020000000003000010000000",
            "DT-H30050000500005000050000000",
            "DT-H40025000210002300027000000",
            "DT-H50011000120001300014000000"
        };
        List<EmployeeBonus> bonuses = new ArrayList<>();
        for (String rowData : hold) {
            String id = rowData.substring(0, 5);
            // PIC S99999 from a 5-char string
            List<BigDecimal> components = splitString(rowData.substring(5, 25), 5)
                .stream()
                .map(s -> new BigDecimal(Integer.parseInt(s)))
                .collect(Collectors.toList());
            bonuses.add(new EmployeeBonus(id, components));
        }
        return bonuses;
    }

    public List<ThreeDimTableLayer> initializeThreeDimTable() {
        String[] hold = {
            "TT-A1A1LB1B1LC1B1LC2B1LC3B1LC4B1LC5A1LB2B2LC1B2LC2B2LC3B2LC4B2LC5A1LB3B3LC1B3LC2B3LC3B3LC4B3LC5A1LB4B4LC1B4LC2B4LC3B4LC4B4LC5A1LB5B5LC1B5LC2B5LC3B5LC4B5LC5",
            "TT-A2A2LB1B1LC1B1LC2B1LC3B1LC4B1LC5A2LB2B2LC1B2LC2B2LC3B2LC4B2LC5A2LB3B3LC1B3LC2B3LC3B3LC4B3LC5A2LB4B4LC1B4LC2B4LC3B4LC4B4LC5A2LB5B5LC1B5LC2B5LC3B5LC4B5LC5",
            "TT-A3A3LB1B1LC1B1LC2B1LC3B1LC4B1LC5A3LB2B2LC1B2LC2B2LC3B2LC4B2LC5A3LB3B3LC1B3LC2B3LC3B3LC4B3LC5A3LB4B4LC1B4LC2B4LC3B4LC4B4LC5A3LB5B5LC1B5LC2B5LC3B5LC4B5LC5",
            "TT-A4A4LB1B1LC1B1LC2B1LC3B1LC4B1LC5A4LB2B2LC1B2LC2B2LC3B2LC4B2LC5A4LB3B3LC1B3LC2B3LC3B3LC4B3LC5A4LB4B4LC1B4LC2B4LC3B4LC4B4LC5A4LB5B5LC1B5LC2B5LC3B5LC4B5LC5",
            "TT-A5A5LB1B1LC1B1LC2B1LC3B1LC4B1LC5A5LB2B2LC1B2LC2B2LC3B2LC4B2LC5A5LB3B3LC1B3LC2B3LC3B3LC4B3LC5A5LB4B4LC1B4LC2B4LC3B4LC4B4LC5A5LB5B5LC1B5LC2B5LC3B5LC4B5LC5"
        };
        List<ThreeDimTableLayer> table = new ArrayList<>();
        for (String layerData : hold) {
            String l1Header = layerData.substring(0, 5);
            List<TwoDimTableRow> rows = new ArrayList<>();
            String remainingData = layerData.substring(5);
            List<String> rowChunks = splitString(remainingData, 30);
            for (String chunk : rowChunks) {
                String l2Header = chunk.substring(0, 5);
                List<String> l3Values = splitString(chunk.substring(5), 5);
                rows.add(new TwoDimTableRow(l2Header, l3Values));
            }
            table.add(new ThreeDimTableLayer(l1Header, rows));
        }
        return table;
    }

    private List<String> splitString(String str, int chunkSize) {
        return IntStream.iterate(0, i -> i < str.length(), i -> i + chunkSize)
            .mapToObj(i -> str.substring(i, Math.min(i + chunkSize, str.length())))
            .collect(Collectors.toList());
    }
}

// -----------------------------------------------------------------------------
// PRESENTATION / REPORTING SERVICE
// -----------------------------------------------------------------------------

/**
 * Serviço auxiliar para encapsular a lógica de exibição de relatórios e dados,
 * mantendo o serviço de aplicação limpo.
 */
class ReportDisplayService {

    public void displayInsuranceTypes(List<InsuranceType> types) {
        System.out.println("1099-Verify-Type-Table: Running");
        System.out.println("WS-Type-Table: ");
        types.forEach(type -> System.out.println(type.getCode()));
        System.out.println();
    }

    public void displaySimpleTable(List<String> table) {
        System.out.println("This is the Simple Table:");
        System.out.println("Using numbers:");
        for (int i = 0; i < table.size(); i++) {
            System.out.println("WS-ST-Table - " + (i + 1) + ": " + table.get(i));
        }
        System.out.println();

        System.out.println("Subscript Addition:");
        for (String entry : table) {
            System.out.println("WS-ST-Table Entry: " + entry);
        }
        System.out.println();

        System.out.println("Subscript P-Varying:");
        for (String entry : table) {
            System.out.println("WS-ST-Table Entry: " + entry);
        }
        System.out.println();
    }
    
    public void displaySimpleNumericTable(String title, List<Integer> table) {
        System.out.println("This is the " + title + ":");
        System.out.println("Using numbers:");
        for (int i = 0; i < table.size(); i++) {
            System.out.println("WS-STN-Table - " + (i + 1) + ": " + String.format("%05d", table.get(i)));
        }
        System.out.println();

        System.out.println("Subscript Addition:");
        for (Integer entry : table) {
            System.out.println("WS-STN-Table Entry: " + String.format("%05d", entry));
        }
        System.out.println();

        System.out.println("Subscript P-Varying:");
        for (Integer entry : table) {
            System.out.println("WS-STN-Table Entry: " + String.format("%05d", entry));
        }
        System.out.println();
    }

    public void displayTwoDimTable(List<TwoDimTableRow> table) {
        System.out.println("This is the Two Dim Table:");
        System.out.println("Using numbers:");
        for (int i = 0; i < table.size(); i++) {
            TwoDimTableRow row = table.get(i);
            for (int j = 0; j < row.values().size(); j++) {
                System.out.println("WS-DT-Table " + (i + 1) + "-Level " + (j + 1) + ": " + row.header() + "-" + row.values().get(j));
            }
            System.out.println();
        }

        System.out.println("Subscript P-Varying:");
        for (TwoDimTableRow row : table) {
            System.out.println("WS-DT-Table Entry: " + row.header());
            for (String value : row.values()) {
                System.out.println("      WS-DT-SUB Entry: " + value);
            }
        }
        System.out.println();
    }

    public void displayThreeDimTable(List<ThreeDimTableLayer> table) {
        System.out.println("This is the Three Dim Table:");
        System.out.println("Subscript P-Varying:");
        for (ThreeDimTableLayer layer : table) {
            System.out.println("WS-TT-Table Entry: " + layer.header());
            for (TwoDimTableRow row : layer.rows()) {
                System.out.println("      WS-TT-SUB Entry: " + row.header());
                for (String value : row.values()) {
                    System.out.println("           WS-TT-SUB-SUB Entry: " + value);
                }
            }
        }
        System.out.println();
    }
    
    public void displayThreeDimTableAsIndexed(List<ThreeDimTableLayer> table) {
        System.out.println("This is the 3D Indexed Table:");
        System.out.println("Index-Varying:");
        for (ThreeDimTableLayer layer : table) {
            System.out.println("WS-TI-Table Entry: " + layer.header());
            for (TwoDimTableRow row : layer.rows()) {
                System.out.println("      WS-TI-SUB Entry: " + row.header());
                for (String value : row.values()) {
                    System.out.println("           WS-TI3-SUB-SUB Entry: " + value);
                }
            }
        }
        System.out.println();
    }

    public void displayPayrollTable(String title, List<EmployeePayroll> payrolls) {
        System.out.println("This is the " + title + ":");
        System.out.println("Subscript P-Varying:");
        for (EmployeePayroll p : payrolls) {
            System.out.println("WS-DT-Table Entry: " + p.getId());
            System.out.println("      WS-DTN-SUB Entry: " + formatDecimal(p.getRate(), 3, 2));
            System.out.println("      WS-DTN-SUB Entry: " + formatDecimal(p.getHours(), 3, 2));
            System.out.println("      WS-DTN-SUB Entry: " + formatDecimal(p.getGrossPay(), 3, 2));
            System.out.println("      WS-DTN-SUB Entry: " + formatDecimal(p.getDeduction(), 3, 2));
            System.out.println("      WS-DTN-SUB Entry: " + formatDecimal(p.getNetPay(), 3, 2));
        }
        System.out.println();
    }

    public void displayPayrollCalculations(List<EmployeePayroll> payrolls) {
        System.out.println("Two Dim Table - Calc Gross Pay:");
        System.out.println("Subscript P-Varying:");
        for (EmployeePayroll p : payrolls) {
            System.out.println("      Gross Pay =: " + formatDecimal(p.getGrossPay(), 3, 2));
            System.out.println("      Deduction =: " + formatDecimal(p.getDeduction(), 3, 2));
            System.out.println("        Net Pay =: " + formatDecimal(p.getNetPay(), 3, 2));
        }
        System.out.println();
    }

    public void displayPayrollTotals(PayrollTotals totals) {
        System.out.println(" Sum of Rate    = " + formatDecimal(totals.totalRate(), 6, 2));
        System.out.println(" Sum of Hours   = " + formatDecimal(totals.totalHours(), 6, 2));
        System.out.println(" Sum of GPay    = " + formatDecimal(totals.totalGrossPay(), 6, 2));
        System.out.println(" Deductions     = " + formatDecimal(totals.totalDeductions(), 6, 2));
        System.out.println(" Net Payroll    = " + formatDecimal(totals.totalNetPay(), 6, 2));
        System.out.println();
    }

    public void displayBonusCalculations(List<EmployeeBonus> bonuses, BigDecimal grandTotal) {
        System.out.println("Two Dim Table - Horizontal Numbers:");
        System.out.println();
        for (EmployeeBonus b : bonuses) {
            System.out.println("Total Emp Bonus =: " + formatDecimal(b.getTotalBonus(), 5, 0));
        }
        System.out.println("Gross Emp Bonus =: " + formatDecimal(grandTotal, 6, 2));
        System.out.println();
    }

    public void displayBonusTable(String title, List<EmployeeBonus> bonuses) {
        System.out.println("This is the " + title + ":");
        System.out.println("Subscript P-Varying:");
        for (EmployeeBonus b : bonuses) {
            System.out.println("WS-DT-HTable Entry: " + b.getId());
            for (BigDecimal component : b.getBonusComponents()) {
                System.out.println("      WS-DTHN-SUB Entry: " + formatDecimal(component, 5, 0));
            }
            System.out.println("      WS-DTHN-SUB Entry: " + formatDecimal(b.getTotalBonus(), 5, 0));
        }
        System.out.println();
    }

    private String formatDecimal(BigDecimal value, int integerDigits, int fractionalDigits) {
        if (value == null) return "null";
        String pattern = "0".repeat(integerDigits) + (fractionalDigits > 0 ? "." + "0".repeat(fractionalDigits) : "");
        DecimalFormat df = new DecimalFormat(pattern);
        return df.format(value);
    }
}

// -----------------------------------------------------------------------------
// EXCEPTIONS
// -----------------------------------------------------------------------------

/**
 * Exceção customizada para erros durante o carregamento da tabela,
 * permitindo a propagação do código de retorno do COBOL.
 */
class TableLoadException extends RuntimeException {
    private final int returnCode;

    public TableLoadException(String message, int returnCode) {
        super(message);
        this.returnCode = returnCode;
    }

    public int getReturnCode() {
        return returnCode;
    }
}