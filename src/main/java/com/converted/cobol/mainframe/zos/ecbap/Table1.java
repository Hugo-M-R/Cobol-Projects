package com.converted.cobol.mainframe.zos.ecbap;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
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
 * Serviço de aplicação principal que orquestra a conversão do programa COBOL TABLE1.
 * Este serviço é responsável por inicializar os dados, executar a lógica de negócio
 * e exibir os resultados, espelhando o fluxo do programa COBOL original.
 * <p>
 * COBOL paragraphs emulated: 0000-Mainline
 */
public class Table1ApplicationService {

    private final TableLoader tableLoader;
    private final PayrollService payrollService;
    private final BonusService bonusService;
    private final StatisticsService statisticsService;
    private final ReportDisplayService reportDisplayService;

    /**
     * Construtor que inicializa todos os serviços e repositórios necessários.
     */
    public Table1ApplicationService() {
        this.tableLoader = new TableLoader();
        this.payrollService = new PayrollService();
        this.bonusService = new BonusService();
        this.statisticsService = new StatisticsService();
        this.reportDisplayService = new ReportDisplayService();
    }

    /**
     * Ponto de entrada principal para a execução da aplicação.
     * Orquestra o carregamento de dados, processamento e finalização.
     * <p>
     * COBOL paragraphs emulated: 0000-Mainline, 1000-Begin-Job, 2000-Process, 3000-End-Job
     */
    public void run() {
        // 1000-Begin-Job
        ApplicationData data = initializeData();

        // 2000-Process
        processAndDisplayData(data);

        // 3000-End-Job
        endJob();
    }

    /**
     * Carrega todos os dados necessários para a aplicação, tanto de arquivos quanto de
     * fontes de dados hardcoded, simulando a inicialização do WORKING-STORAGE.
     * <p>
     * COBOL paragraphs emulated: 1000-Begin-Job, 1010-Load-Type-Table, 1100-Load-Other-Tables
     * @return Um objeto ApplicationData populado.
     */
    private ApplicationData initializeData() {
        ApplicationData data = new ApplicationData();
        tableLoader.loadAllTables(data);
        return data;
    }

    /**
     * Executa toda a lógica de processamento e exibe os resultados.
     * <p>
     * COBOL paragraph emulated: 2000-Process
     * @param data Os dados da aplicação a serem processados.
     */
    private void processAndDisplayData(ApplicationData data) {
        System.out.println("2000-Process: ");

        reportDisplayService.displaySimpleStringTables(data.getSimpleTable());
        reportDisplayService.displayTwoDimStringTable(data.getTwoDimTable());
        reportDisplayService.displayThreeDimStringTables(data.getThreeDimTable());
        reportDisplayService.displayThreeDimIndexedTable(data.getThreeDimIndexedTable());
        reportDisplayService.displaySimpleNumericTables(data.getSimpleNumericTable(), data.getSimpleFlatNumericTable());

        calculateAndDisplayStatistics(data.getSimpleNumericTable());

        processAndDisplayPayroll(data.getPayrollRecords());
        processAndDisplayBonuses(data.getEmployeeBonuses());
    }

    /**
     * Calcula e exibe estatísticas sobre a tabela numérica simples.
     * <p>
     * COBOL logic: COMPUTE statements using intrinsic functions (MAX, ORD-MAX, MEAN, etc.)
     * @param simpleNumericTable A lista de números para análise.
     */
    private void calculateAndDisplayStatistics(List<Integer> simpleNumericTable) {
        System.out.println("Now, let's play with functions");
        System.out.println(" Max-Salary    = " + statisticsService.calculateMax(simpleNumericTable));
        System.out.println(" I             = " + statisticsService.findIndexOfMax(simpleNumericTable));
        System.out.println(" Avg-Salary    = " + statisticsService.calculateMean(simpleNumericTable));
        System.out.println(" Salary-Range  = " + statisticsService.calculateRange(simpleNumericTable));
        System.out.println(" Total-Payroll = " + statisticsService.calculateSum(simpleNumericTable));
        System.out.println(".");
    }

    /**
     * Processa os registros de folha de pagamento e exibe os resultados antes e depois dos cálculos.
     * <p>
     * COBOL logic: Calculations on WS-DTN-Table
     * @param payrollRecords A lista de registros de folha de pagamento.
     */
    private void processAndDisplayPayroll(List<PayrollRecord> payrollRecords) {
        reportDisplayService.displayPayrollTable("This is the Two Dim Number Table:", payrollRecords);

        payrollService.calculateAllPayrolls(payrollRecords);
        reportDisplayService.displayPayrollCalculations(payrollRecords);

        reportDisplayService.displayPayrollTable("This is the Two Dim Number Table:", payrollRecords);

        PayrollTotals totals = payrollService.calculateTotals(payrollRecords);
        reportDisplayService.displayPayrollTotals(totals);
    }

    /**
     * Processa os bônus dos funcionários e exibe os resultados.
     * <p>
     * COBOL logic: Calculations on WS-DTHN-Table
     * @param employeeBonuses A lista de dados de bônus.
     */
    private void processAndDisplayBonuses(List<EmployeeBonus> employeeBonuses) {
        bonusService.calculateAllBonuses(employeeBonuses);
        reportDisplayService.displayBonusCalculations(employeeBonuses);

        reportDisplayService.displayBonusTable("This is the Two Dim HNumber Table:", employeeBonuses);
    }

    /**
     * Exibe a mensagem de final de job.
     * <p>
     * COBOL paragraph emulated: 3000-End-Job
     */
    private void endJob() {
        System.out.println("3000-EOJ: ");
        System.out.println("Normally, I would have something to do here");
    }

    /**
     * Ponto de entrada da aplicação Java.
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        new Table1ApplicationService().run();
    }
}

// --- DOMAIN SERVICES ---

/**
 * Serviço de domínio responsável pela lógica de cálculo da folha de pagamento.
 * Encapsula as regras de negócio para calcular salário bruto, deduções e salário líquido.
 */
class PayrollService {

    private static final BigDecimal DEDUCTION_RATE = new BigDecimal("0.05");

    /**
     * Calcula o salário bruto, dedução e salário líquido para uma lista de registros.
     * @param records A lista de PayrollRecord a ser processada.
     */
    public void calculateAllPayrolls(List<PayrollRecord> records) {
        records.forEach(this::calculateSinglePayroll);
    }

    /**
     * Calcula os totais para cada coluna da tabela de folha de pagamento.
     * @param records A lista de registros de folha de pagamento processados.
     * @return Um objeto PayrollTotals contendo a soma de cada coluna.
     */
    public PayrollTotals calculateTotals(List<PayrollRecord> records) {
        BigDecimal totalRate = records.stream().map(PayrollRecord::getRate).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalHours = records.stream().map(PayrollRecord::getHours).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalGrossPay = records.stream().map(PayrollRecord::getGrossPay).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalDeductions = records.stream().map(PayrollRecord::getDeduction).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalNetPay = records.stream().map(PayrollRecord::getNetPay).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new PayrollTotals(totalRate, totalHours, totalGrossPay, totalDeductions, totalNetPay);
    }

    private void calculateSinglePayroll(PayrollRecord record) {
        BigDecimal grossPay = record.getRate().multiply(record.getHours()).setScale(2, RoundingMode.HALF_UP);
        BigDecimal deduction = grossPay.multiply(DEDUCTION_RATE).setScale(2, RoundingMode.HALF_UP);
        BigDecimal netPay = grossPay.subtract(deduction);

        record.setGrossPay(grossPay);
        record.setDeduction(deduction);
        record.setNetPay(netPay);
    }
}

/**
 * Serviço de domínio responsável pela lógica de cálculo de bônus.
 */
class BonusService {

    /**
     * Calcula o bônus total para cada funcionário (soma horizontal) e o bônus total geral.
     * @param bonuses A lista de EmployeeBonus a ser processada.
     */
    public void calculateAllBonuses(List<EmployeeBonus> bonuses) {
        bonuses.forEach(bonus -> {
            int total = bonus.getBonusComponents().stream().mapToInt(Integer::intValue).sum();
            bonus.setTotalBonus(total);
        });
    }

    /**
     * Calcula o bônus total geral (soma vertical dos totais de cada funcionário).
     * @param bonuses A lista de EmployeeBonus processada.
     * @return O bônus total geral.
     */
    public int calculateGrandTotalBonus(List<EmployeeBonus> bonuses) {
        return bonuses.stream().mapToInt(EmployeeBonus::getTotalBonus).sum();
    }
}

/**
 * Serviço utilitário para realizar cálculos estatísticos, espelhando as funções intrínsecas do COBOL.
 */
class StatisticsService {
    public int calculateMax(List<Integer> numbers) {
        return Collections.max(numbers);
    }

    public double calculateMean(List<Integer> numbers) {
        return numbers.stream().mapToInt(Integer::intValue).average().orElse(0.0);
    }

    public int calculateRange(List<Integer> numbers) {
        return Collections.max(numbers) - Collections.min(numbers);
    }

    public int calculateSum(List<Integer> numbers) {
        return numbers.stream().mapToInt(Integer::intValue).sum();
    }

    /**
     * Encontra o índice (base 1) do valor máximo na lista.
     * Corresponde a FUNCTION ORD-MAX.
     * @param numbers A lista de números.
     * @return O índice baseado em 1 do valor máximo.
     */
    public int findIndexOfMax(List<Integer> numbers) {
        if (numbers == null || numbers.isEmpty()) {
            return 0;
        }
        int max = calculateMax(numbers);
        return numbers.indexOf(max) + 1;
    }
}

/**
 * Serviço responsável por formatar e exibir os dados no console,
 * simulando as cláusulas DISPLAY do COBOL.
 */
class ReportDisplayService {

    public void displaySimpleStringTables(List<String> simpleTable) {
        System.out.println("This is the Simple Table:");
        System.out.println("Using numbers:");
        for (int i = 0; i < simpleTable.size(); i++) {
            System.out.printf("WS-ST-Table - %d: %s%n", i + 1, simpleTable.get(i));
        }
        System.out.println();

        System.out.println("This is the Simple Table:");
        System.out.println("Subscript Addition:");
        for (String entry : simpleTable) {
            System.out.println("WS-ST-Table Entry: " + entry);
        }
        System.out.println();

        System.out.println("This is the Simple Table:");
        System.out.println("Subscript P-Varying:");
        for (String entry : simpleTable) {
            System.out.println("WS-ST-Table Entry: " + entry);
        }
        System.out.println();
    }

    public void displayTwoDimStringTable(List<TwoDimTableRow> table) {
        System.out.println("This is the Two Dim Table:");
        System.out.println("Using numbers:");
        for (int i = 0; i < table.size(); i++) {
            TwoDimTableRow row = table.get(i);
            for (int j = 0; j < row.getColumns().size(); j++) {
                System.out.printf("WS-DT-Table %d-Level %d: %s-%s%n", i + 1, j + 1, row.getKey(), row.getColumns().get(j));
            }
            System.out.println();
        }

        System.out.println("This is the Two Dim Table:");
        System.out.println("Subscript Addition:");
        for (TwoDimTableRow row : table) {
            System.out.println("WS-DT-Table Entry: " + row.getKey());
            for (String col : row.getColumns()) {
                System.out.println("      WS-DT-SUB Entry: " + col);
            }
        }
        System.out.println();

        System.out.println("This is the Two Dim Table:");
        System.out.println("Subscript P-Varying:");
        for (TwoDimTableRow row : table) {
            System.out.println("WS-DT-Table Entry: " + row.getKey());
            for (String col : row.getColumns()) {
                System.out.println("      WS-DT-SUB Entry: " + col);
            }
        }
        System.out.println();
    }

    public void displayThreeDimStringTables(List<ThreeDimTableLayer> table) {
        System.out.println("This is the Three Dim Table:");
        System.out.println("Using numbers:");
        System.out.println("** Yeah, Not gonna type all that out.***");
        System.out.println();

        System.out.println("This is the Three Dim Table:");
        System.out.println("Subscript Addition:");
        for (ThreeDimTableLayer layer1 : table) {
            System.out.println("WS-TT-Table Entry: " + layer1.getKey());
            for (TwoDimTableRow layer2 : layer1.getRows()) {
                System.out.println("      WS-TT-SUB Entry: " + layer2.getKey());
                for (String layer3 : layer2.getColumns()) {
                    System.out.println("           WS-TT-SUB-SUB Entry: " + layer3);
                }
            }
        }
        System.out.println();

        System.out.println("This is the Three Dim Table:");
        System.out.println("Subscript P-Varying:");
        for (ThreeDimTableLayer layer1 : table) {
            System.out.println("WS-TT-Table Entry: " + layer1.getKey());
            for (TwoDimTableRow layer2 : layer1.getRows()) {
                System.out.println("      WS-TT-SUB Entry: " + layer2.getKey());
                for (String layer3 : layer2.getColumns()) {
                    System.out.println("           WS-TT-SUB-SUB Entry: " + layer3);
                }
            }
        }
        System.out.println();
    }

    public void displayThreeDimIndexedTable(List<ThreeDimTableLayer> table) {
        System.out.println("This is the 3D Indexed Table:");
        System.out.println("Index-Varying:");
        for (ThreeDimTableLayer layer1 : table) {
            System.out.println("WS-TI-Table Entry: " + layer1.getKey());
            for (TwoDimTableRow layer2 : layer1.getRows()) {
                System.out.println("      WS-TI-SUB Entry: " + layer2.getKey());
                for (String layer3 : layer2.getColumns()) {
                    System.out.println("           WS-TI3-SUB-SUB Entry: " + layer3);
                }
            }
        }
        System.out.println();
    }

    public void displaySimpleNumericTables(List<Integer> simpleNumericTable, List<Integer> simpleFlatNumericTable) {
        System.out.println("This is the Simple Number Table:");
        System.out.println("Using numbers:");
        for (int i = 0; i < simpleNumericTable.size(); i++) {
            System.out.printf("WS-STN-Table - %d: %05d%n", i + 1, simpleNumericTable.get(i));
        }
        System.out.println();

        System.out.println("This is the Simple Number Table:");
        System.out.println("Subscript Addition:");
        for (Integer entry : simpleNumericTable) {
            System.out.printf("WS-STN-Table Entry: %05d%n", entry);
        }
        System.out.println();

        System.out.println("This is the Simple Number Table:");
        System.out.println("Subscript P-Varying:");
        for (Integer entry : simpleNumericTable) {
            System.out.printf("WS-STN-Table Entry: %05d%n", entry);
        }
        System.out.println();

        System.out.println("This is the Simple Flat Numbers Table:");
        System.out.println("Subscript Addition:");
        for (Integer entry : simpleFlatNumericTable) {
            System.out.printf("WS-ST-Table Entry: %05d%n", entry);
        }
        System.out.println();
    }

    public void displayPayrollTable(String title, List<PayrollRecord> records) {
        System.out.println(title);
        System.out.println("Subscript P-Varying:");
        for (PayrollRecord record : records) {
            System.out.println("WS-DT-Table Entry: " + record.getId());
            System.out.println("      WS-DTN-SUB Entry: " + record.getRate());
            System.out.println("      WS-DTN-SUB Entry: " + record.getHours());
            System.out.println("      WS-DTN-SUB Entry: " + record.getGrossPay());
            System.out.println("      WS-DTN-SUB Entry: " + record.getDeduction());
            System.out.println("      WS-DTN-SUB Entry: " + record.getNetPay());
        }
        System.out.println();
    }

    public void displayPayrollCalculations(List<PayrollRecord> records) {
        System.out.println("Two Dim Table - Calc Gross Pay:");
        System.out.println("Subscript P-Varying:");
        for (PayrollRecord record : records) {
            System.out.println("      Gross Pay =: " + record.getGrossPay());
            System.out.println("      Deduction =: " + record.getDeduction());
            System.out.println("        Net Pay =: " + record.getNetPay());
        }
        System.out.println();
    }

    public void displayPayrollTotals(PayrollTotals totals) {
        System.out.println(" Sum of Rate    = " + totals.totalRate());
        System.out.println(" Sum of Hours   = " + totals.totalHours());
        System.out.println(" Sum of GPay    = " + totals.totalGrossPay());
        System.out.println(" Deductions     = " + totals.totalDeductions());
        System.out.println(" Net Payroll    = " + totals.totalNetPay());
        System.out.println();
    }

    public void displayBonusCalculations(List<EmployeeBonus> bonuses) {
        System.out.println("Two Dim Table - Horizontal Numbers:");
        System.out.println();
        for (EmployeeBonus bonus : bonuses) {
            System.out.println("Total Emp Bonus =: " + bonus.getTotalBonus());
        }
        int grandTotal = new BonusService().calculateGrandTotalBonus(bonuses);
        System.out.println("Gross Emp Bonus =: " + grandTotal);
        System.out.println();
    }

    public void displayBonusTable(String title, List<EmployeeBonus> bonuses) {
        System.out.println(title);
        System.out.println("Subscript P-Varying:");
        for (EmployeeBonus bonus : bonuses) {
            System.out.println("WS-DT-HTable Entry: " + bonus.getId());
            for (int component : bonus.getBonusComponents()) {
                System.out.println("      WS-DTHN-SUB Entry: " + component);
            }
            System.out.println("      WS-DTHN-SUB Entry: " + bonus.getTotalBonus());
        }
        System.out.println();
    }
}


// --- INFRASTRUCTURE / DATA HANDLING ---

/**
 * Classe responsável por carregar todos os dados das tabelas, seja de arquivos
 * ou de constantes hardcoded, simulando o preenchimento do WORKING-STORAGE.
 */
class TableLoader {

    private static final String TABLOAD_FILENAME = "TABLOAD";
    private static final int MAX_PLAN_TYPES = 10;

    /**
     * Orquestra o carregamento de todas as tabelas na estrutura de dados da aplicação.
     * @param data O objeto ApplicationData a ser populado.
     */
    public void loadAllTables(ApplicationData data) {
        loadInsurancePlanTypesFromFile(data);
        loadHardcodedTables(data);
    }

    /**
     * Carrega os tipos de plano de um arquivo externo.
     * <p>
     * COBOL paragraphs emulated: 1010-Load-Type-Table, 1015-Load-Type, 1099-Verify-Type-Table
     * @param data O objeto ApplicationData a ser populado.
     */
    private void loadInsurancePlanTypesFromFile(ApplicationData data) {
        // Simula a criação do arquivo se não existir, para facilitar a execução.
        // Em um cenário real, o arquivo seria um pré-requisito.
        // java.io.File tempFile = new java.io.File(TABLOAD_FILENAME);
        // if (!tempFile.exists()) {
        //     try (java.io.PrintWriter writer = new java.io.PrintWriter(tempFile)) {
        //         writer.println("HMO");
        //         writer.println("PRI");
        //         writer.println("PPO");
        //     } catch (FileNotFoundException e) { /* ignore */ }
        // }
        
        List<InsurancePlanType> planTypes = new ArrayList<>();
        System.out.println("Attempting to load insurance types from file: " + TABLOAD_FILENAME);
        try (BufferedReader reader = new BufferedReader(new FileReader(TABLOAD_FILENAME))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    planTypes.add(InsurancePlanType.fromString(line.trim()));
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("WARNING: File not found: " + TABLOAD_FILENAME + ". Proceeding without loading plan types.");
        } catch (IOException e) {
            System.err.println("** ERROR **: Reading " + TABLOAD_FILENAME + " failed.");
            e.printStackTrace();
            System.exit(8);
        }

        // 1099-Verify-Type-Table
        if (planTypes.size() > MAX_PLAN_TYPES) {
            System.err.println("** ERROR **: 1099-Verify-Type-Table");
            System.err.println("WS table size is too small for file.");
            System.err.println("Increase WS-Type-Table-Storage variables.");
            System.exit(9);
        }
        data.setInsurancePlanTypes(planTypes);
        System.out.println("Loaded " + planTypes.size() + " plan types.");
    }

    /**
     * Carrega todas as tabelas definidas com valores hardcoded no COBOL.
     * <p>
     * COBOL paragraph emulated: 1100-Load-Other-Tables
     * @param data O objeto ApplicationData a ser populado.
     */
    private void loadHardcodedTables(ApplicationData data) {
        // MOVE WS-ST-HOLD TO WS-ST-Table-Setup.
        data.setSimpleTable(parseStringChunks("ST-A1ST-A2ST-A3ST-A4ST-A5", 5));

        // MOVE WS-STN-HOLD TO WS-STN-Table-Setup.
        data.setSimpleNumericTable(parseIntChunks("0001000020000300004000050", 5));

        // MOVE WS-STN-HOLD TO WS-STF-A-TAB.
        data.setSimpleFlatNumericTable(parseIntChunks("0001000020000300004000050", 5));

        // MOVE WS-DT-HOLD TO WS-DT-Table-Setup.
        data.setTwoDimTable(parseTwoDimTable(
            "DT-A1DTL11DTL12DTL13DTL14DTL15",
            "DT-A2DTL21DTL22DTL23DTL24DTL25",
            "DT-A3DTL31DTL32DTL33DTL34DTL35",
            "DT-A4DTL41DTL42DTL43DTL44DTL45",
            "DT-A5DTL51DTL52DTL53DTL54DTL55"
        ));

        // MOVE WS-DTN-HOLD TO WS-DTN-Table-Setup.
        data.setPayrollRecords(parsePayrollRecords(
            "DT-A10100004000000000000000000",
            "DT-A20120004000000000000000000",
            "DT-A30150003000000000000000000",
            "DT-A40100002000000000000000000",
            "DT-A50120002000000000000000000"
        ));

        // MOVE WS-DTHN-HOLD TO WS-DTHN-Table-Setup.
        data.setEmployeeBonuses(parseEmployeeBonuses(
            "DT-H10010000100001000010000000",
            "DT-H20020000000003000010000000",
            "DT-H30050000500005000050000000",
            "DT-H40025000210002300027000000",
            "DT-H50011000120001300014000000"
        ));

        // MOVE WS-TT-HOLD TO WS-TT-Table-Setup.
        List<ThreeDimTableLayer> threeDimTable = parseThreeDimTable(
            new String[]{"TT-A1", "A1LB1B1LC1B1LC2B1LC3B1LC4B1LC5", "A1LB2B2LC1B2LC2B2LC3B2LC4B2LC5", "A1LB3B3LC1B3LC2B3LC3B3LC4B3LC5", "A1LB4B4LC1B4LC2B4LC3B4LC4B4LC5", "A1LB5B5LC1B5LC2B5LC3B5LC4B5LC5"},
            new String[]{"TT-A2", "A2LB1B1LC1B1LC2B1LC3B1LC4B1LC5", "A2LB2B2LC1B2LC2B2LC3B2LC4B2LC5", "A2LB3B3LC1B3LC2B3LC3B3LC4B3LC5", "A2LB4B4LC1B4LC2B4LC3B4LC4B4LC5", "A2LB5B5LC1B5LC2B5LC3B5LC4B5LC5"},
            new String[]{"TT-A3", "A3LB1B1LC1B1LC2B1LC3B1LC4B1LC5", "A3LB2B2LC1B2LC2B2LC3B2LC4B2LC5", "A3LB3B3LC1B3LC2B3LC3B3LC4B3LC5", "A3LB4B4LC1B4LC2B4LC3B4LC4B4LC5", "A3LB5B5LC1B5LC2B5LC3B5LC4B5LC5"},
            new String[]{"TT-A4", "A4LB1B1LC1B1LC2B1LC3B1LC4B1LC5", "A4LB2B2LC1B2LC2B2LC3B2LC4B2LC5", "A4LB3B3LC1B3LC2B3LC3B3LC4B3LC5", "A4LB4B4LC1B4LC2B4LC3B4LC4B4LC5", "A4LB5B5LC1B5LC2B5LC3B5LC4B5LC5"},
            new String[]{"TT-A5", "A5LB1B1LC1B1LC2B1LC3B1LC4B1LC5", "A5LB2B2LC1B2LC2B2LC3B2LC4B2LC5", "A5LB3B3LC1B3LC2B3LC3B3LC4B3LC5", "A5LB4B4LC1B4LC2B4LC3B4LC4B4LC5", "A5LB5B5LC1B5LC2B5LC3B5LC4B5LC5"}
        );
        data.setThreeDimTable(threeDimTable);
        // MOVE WS-TT-HOLD TO WS-TI-Table-Setup.
        data.setThreeDimIndexedTable(new ArrayList<>(threeDimTable)); // Re-use the same structure
    }

    // --- Helper methods for parsing COBOL string literals ---

    private List<String> parseStringChunks(String source, int chunkSize) {
        List<String> result = new ArrayList<>();
        for (int i = 0; i < source.length(); i += chunkSize) {
            result.add(source.substring(i, i + chunkSize));
        }
        return result;
    }

    private List<Integer> parseIntChunks(String source, int chunkSize) {
        return parseStringChunks(source, chunkSize).stream()
            .map(Integer::parseInt)
            .collect(Collectors.toList());
    }

    private List<TwoDimTableRow> parseTwoDimTable(String... rows) {
        return Arrays.stream(rows).map(rowStr -> {
            String key = rowStr.substring(0, 5);
            List<String> columns = parseStringChunks(rowStr.substring(5), 5);
            return new TwoDimTableRow(key, columns);
        }).collect(Collectors.toList());
    }

    private List<PayrollRecord> parsePayrollRecords(String... rows) {
        return Arrays.stream(rows).map(rowStr -> {
            String id = rowStr.substring(0, 5);
            // PIC S999v99 means divide by 100
            BigDecimal rate = new BigDecimal(rowStr.substring(5, 10)).divide(new BigDecimal(100));
            BigDecimal hours = new BigDecimal(rowStr.substring(10, 15)).divide(new BigDecimal(100));
            return new PayrollRecord(id, rate, hours);
        }).collect(Collectors.toList());
    }

    private List<EmployeeBonus> parseEmployeeBonuses(String... rows) {
        return Arrays.stream(rows).map(rowStr -> {
            String id = rowStr.substring(0, 5);
            // PIC S99999 is a whole number
            List<Integer> components = new ArrayList<>();
            components.add(Integer.parseInt(rowStr.substring(5, 10)));
            components.add(Integer.parseInt(rowStr.substring(10, 15)));
            components.add(Integer.parseInt(rowStr.substring(15, 20)));
            components.add(Integer.parseInt(rowStr.substring(20, 25)));
            return new EmployeeBonus(id, components);
        }).collect(Collectors.toList());
    }

    private List<ThreeDimTableLayer> parseThreeDimTable(String[]... layers) {
        return Arrays.stream(layers).map(layerData -> {
            String layer1Key = layerData[0];
            List<TwoDimTableRow> layer2Rows = new ArrayList<>();
            for (int i = 1; i < layerData.length; i++) {
                String rowStr = layerData[i];
                String layer2Key = rowStr.substring(0, 5);
                List<String> layer3Columns = parseStringChunks(rowStr.substring(5), 5);
                layer2Rows.add(new TwoDimTableRow(layer2Key, layer3Columns));
            }
            return new ThreeDimTableLayer(layer1Key, layer2Rows);
        }).collect(Collectors.toList());
    }
}


// --- DOMAIN MODEL (ENTITIES, VALUE OBJECTS) & DATA CONTAINERS ---

/**
 * Um container de dados para manter todas as tabelas e estruturas de dados
 * que eram definidas no WORKING-STORAGE do programa COBOL.
 */
class ApplicationData {
    private List<InsurancePlanType> insurancePlanTypes;
    private List<String> simpleTable;
    private List<Integer> simpleNumericTable;
    private List<Integer> simpleFlatNumericTable;
    private List<TwoDimTableRow> twoDimTable;
    private List<PayrollRecord> payrollRecords;
    private List<EmployeeBonus> employeeBonuses;
    private List<ThreeDimTableLayer> threeDimTable;
    private List<ThreeDimTableLayer> threeDimIndexedTable;

    // Getters and Setters for all fields
    public List<InsurancePlanType> getInsurancePlanTypes() { return insurancePlanTypes; }
    public void setInsurancePlanTypes(List<InsurancePlanType> insurancePlanTypes) { this.insurancePlanTypes = insurancePlanTypes; }
    public List<String> getSimpleTable() { return simpleTable; }
    public void setSimpleTable(List<String> simpleTable) { this.simpleTable = simpleTable; }
    public List<Integer> getSimpleNumericTable() { return simpleNumericTable; }
    public void setSimpleNumericTable(List<Integer> simpleNumericTable) { this.simpleNumericTable = simpleNumericTable; }
    public List<Integer> getSimpleFlatNumericTable() { return simpleFlatNumericTable; }
    public void setSimpleFlatNumericTable(List<Integer> simpleFlatNumericTable) { this.simpleFlatNumericTable = simpleFlatNumericTable; }
    public List<TwoDimTableRow> getTwoDimTable() { return twoDimTable; }
    public void setTwoDimTable(List<TwoDimTableRow> twoDimTable) { this.twoDimTable = twoDimTable; }
    public List<PayrollRecord> getPayrollRecords() { return payrollRecords; }
    public void setPayrollRecords(List<PayrollRecord> payrollRecords) { this.payrollRecords = payrollRecords; }
    public List<EmployeeBonus> getEmployeeBonuses() { return employeeBonuses; }
    public void setEmployeeBonuses(List<EmployeeBonus> employeeBonuses) { this.employeeBonuses = employeeBonuses; }
    public List<ThreeDimTableLayer> getThreeDimTable() { return threeDimTable; }
    public void setThreeDimTable(List<ThreeDimTableLayer> threeDimTable) { this.threeDimTable = threeDimTable; }
    public List<ThreeDimTableLayer> getThreeDimIndexedTable() { return threeDimIndexedTable; }
    public void setThreeDimIndexedTable(List<ThreeDimTableLayer> threeDimIndexedTable) { this.threeDimIndexedTable = threeDimIndexedTable; }
}

/**
 * Representa um registro de folha de pagamento.
 * Mapeado de WS-DTN-Table. É uma entidade mutável, pois seus valores são calculados e atualizados.
 */
class PayrollRecord {
    private final String id;
    private final BigDecimal rate;
    private final BigDecimal hours;
    private BigDecimal grossPay;
    private BigDecimal deduction;
    private BigDecimal netPay;

    public PayrollRecord(String id, BigDecimal rate, BigDecimal hours) {
        this.id = id;
        this.rate = rate;
        this.hours = hours;
        this.grossPay = BigDecimal.ZERO.setScale(2);
        this.deduction = BigDecimal.ZERO.setScale(2);
        this.netPay = BigDecimal.ZERO.setScale(2);
    }

    // Getters
    public String getId() { return id; }
    public BigDecimal getRate() { return rate; }
    public BigDecimal getHours() { return hours; }
    public BigDecimal getGrossPay() { return grossPay; }
    public BigDecimal getDeduction() { return deduction; }
    public BigDecimal getNetPay() { return netPay; }

    // Setters
    public void setGrossPay(BigDecimal grossPay) { this.grossPay = grossPay; }
    public void setDeduction(BigDecimal deduction) { this.deduction = deduction; }
    public void setNetPay(BigDecimal netPay) { this.netPay = netPay; }
}

/**
 * Value Object para armazenar os totais da folha de pagamento.
 */
record PayrollTotals(BigDecimal totalRate, BigDecimal totalHours, BigDecimal totalGrossPay, BigDecimal totalDeductions, BigDecimal totalNetPay) {}

/**
 * Representa os dados de bônus de um funcionário.
 * Mapeado de WS-DTHN-Table.
 */
class EmployeeBonus {
    private final String id;
    private final List<Integer> bonusComponents;
    private int totalBonus;

    public EmployeeBonus(String id, List<Integer> bonusComponents) {
        this.id = id;
        this.bonusComponents = new ArrayList<>(bonusComponents);
        this.totalBonus = 0;
    }

    // Getters
    public String getId() { return id; }
    public List<Integer> getBonusComponents() { return Collections.unmodifiableList(bonusComponents); }
    public int getTotalBonus() { return totalBonus; }

    // Setter
    public void setTotalBonus(int totalBonus) { this.totalBonus = totalBonus; }
}

/**
 * Enum que representa os tipos de plano de seguro, mapeado dos 88 levels em WS-Type.
 */
enum InsurancePlanType {
    HMO("HMO"),
    PRIVATE("PRI"),
    PPO("PPO"),
    AFFORDABLE("AFF"),
    MEDICARE("MED");

    private final String code;

    InsurancePlanType(String code) {
        this.code = code;
    }

    public static InsurancePlanType fromString(String text) {
        for (InsurancePlanType b : InsurancePlanType.values()) {
            if (b.code.equalsIgnoreCase(text)) {
                return b;
            }
        }
        throw new IllegalArgumentException("No constant with text " + text + " found");
    }
}

/**
 * Value Object para representar uma linha em uma tabela 2D de strings.
 */
record TwoDimTableRow(String key, List<String> columns) {}

/**
 * Value Object para representar uma camada em uma tabela 3D de strings.
 */
record ThreeDimTableLayer(String key, List<TwoDimTableRow> rows) {}