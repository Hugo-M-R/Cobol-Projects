package com.converted.cobol.mainframe.zos.ecbap;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.IntStream;

/**
 * Serviço de aplicação principal que orquestra a conversão e execução
 * da lógica do programa COBOL TABLE2.
 *
 * @author Especialista em Refatoração COBOL para Java
 * @version 21
 */
public class Table2ApplicationService {

    private final CobolDataLoader dataLoader;
    private final SimpleStatsService simpleStatsService;
    private final PayrollService payrollService;
    private final BonusService bonusService;
    private final SalesAnalyticsService salesAnalyticsService;
    private final ReportPrinter reportPrinter;

    /**
     * Construtor que inicializa todos os serviços e dependências.
     */
    public Table2ApplicationService() {
        this.dataLoader = new CobolDataLoader();
        this.simpleStatsService = new SimpleStatsService();
        this.payrollService = new PayrollService();
        this.bonusService = new BonusService();
        this.salesAnalyticsService = new SalesAnalyticsService();
        this.reportPrinter = new ReportPrinter();
    }

    /**
     * Ponto de entrada da aplicação Java.
     * Cria uma instância do serviço de aplicação e executa o processo.
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        new Table2ApplicationService().run();
    }

    /**
     * Orquestra o fluxo de alto nível da aplicação, espelhando a PROCEDURE DIVISION.
     */
    public void run() {
        // Corresponde a 1000-Begin-Job -> 1100-Load-Other-Tables
        var salaries = dataLoader.loadSalaries();
        var payrollData = dataLoader.loadPayrollData();
        var bonusData = dataLoader.loadBonusData();

        // Corresponde a 2000-Process
        processSimpleNumericTable(salaries);
        processPayrollTable(payrollData);
        processBonusTable(bonusData);

        // A lógica de processamento da tabela 3D é complexa e foi dividida
        // em múltiplos cenários, assim como no COBOL original.
        processCompanySalesDataScenario1();
        processCompanySalesDataScenario2();
        processCompanySalesDataScenario3();

        // Corresponde a 3000-End-Job
        endJob();
    }

    /**
     * Processa e exibe estatísticas de uma lista de salários.
     * Corresponde à primeira parte de 2000-Process.
     * @param salaries A lista de salários a ser analisada.
     */
    private void processSimpleNumericTable(List<BigDecimal> salaries) {
        SimpleStats stats = simpleStatsService.calculate(salaries);
        reportPrinter.printSimpleStats(stats);
    }

    /**
     * Processa uma lista de registros de folha de pagamento, calcula os valores
     * e exibe os resultados individuais e totais.
     * Corresponde à segunda parte de 2000-Process.
     * @param records A lista de registros de folha de pagamento.
     */
    private void processPayrollTable(List<PayrollRecord> records) {
        payrollService.calculatePay(records);
        reportPrinter.printPayrollDetails(records);

        PayrollTotals totals = payrollService.calculateTotals(records);
        reportPrinter.printPayrollTotals(totals);
    }

    /**
     * Processa uma lista de registros de bônus, calcula os totais por registro
     * e o total geral.
     * Corresponde à terceira parte de 2000-Process.
     * @param records A lista de registros de bônus.
     */
    private void processBonusTable(List<BonusRecord> records) {
        bonusService.calculateTotals(records);
        BigDecimal grandTotal = bonusService.getGrandTotal(records);
        reportPrinter.printBonusReport(records, grandTotal);
    }

    /**
     * Executa o primeiro cenário de análise de dados de vendas da empresa,
     * calculando totais por região, divisão e para a empresa toda.
     * Corresponde à seção de cálculo de totais em 2000-Process.
     */
    private void processCompanySalesDataScenario1() {
        Company company = dataLoader.loadCompanyData(); // Recarrega dados frescos
        salesAnalyticsService.calculateRegionTotals(company);
        reportPrinter.printRegionTotalsOnly(company);

        salesAnalyticsService.calculateDivisionAndCompanyTotals(company);
        reportPrinter.printDivisionAndCompanyTotalsOnly(company);
    }

    /**
     * Executa o segundo cenário de análise, recalculando e imprimindo
     * relatórios consolidados de totais por região e divisão.
     * Corresponde à seção "calculate and print subtotals in one go".
     */
    private void processCompanySalesDataScenario2() {
        System.out.println("\n\n");
        Company company = dataLoader.loadCompanyData(); // Recarrega dados frescos
        salesAnalyticsService.calculateAllTotals(company);
        reportPrinter.printConsolidatedSalesReport(company);
    }

    /**
     * Executa o terceiro cenário de análise, focando nos dados do 4º "trimestre" (termo).
     * Corresponde à seção "Show me the numbers for each region for the 4th term".
     */
    private void processCompanySalesDataScenario3() {
        System.out.println("\n\n");
        // Os dados já foram carregados e os totais calculados no cenário anterior,
        // então podemos reutilizar a mesma instância de 'company' se a lógica permitir.
        // No entanto, para fidelidade ao COBOL que recarrega, vamos recarregar.
        Company company = dataLoader.loadCompanyData();
        reportPrinter.printQuarterlyReport(company, 4); // O 4º termo é o índice 3
    }

    /**
     * Exibe a mensagem de fim de job.
     * Corresponde a 3000-End-Job.
     */
    private void endJob() {
        System.out.println("3000-EOJ: ");
        System.out.println("Normally, I would have something to do here");
    }
}

// -----------------------------------------------------------------------------
// DOMAIN MODEL (ENTITIES AND VALUE OBJECTS)
// -----------------------------------------------------------------------------

/**
 * Entidade raiz que representa a estrutura da empresa.
 * Corresponde a WS-3D-Index-Table-Storage.
 */
class Company {
    private final List<Division> divisions;

    public Company(List<Division> divisions) {
        this.divisions = divisions;
    }

    public List<Division> getDivisions() {
        return divisions;
    }
}

/**
 * Entidade que representa uma divisão dentro da empresa.
 */
class Division {
    private final String id;
    private final List<Region> regions;
    private long divisionTotal; // Para armazenar o total calculado

    public Division(String id, List<Region> regions) {
        this.id = id;
        this.regions = regions;
    }

    public String getId() {
        return id;
    }

    public List<Region> getRegions() {
        return regions;
    }

    public long getDivisionTotal() {
        return divisionTotal;
    }

    public void setDivisionTotal(long divisionTotal) {
        this.divisionTotal = divisionTotal;
    }
}

/**
 * Entidade que representa uma região dentro de uma divisão.
 */
class Region {
    private final String id;
    // Corresponde a WS-3D-L3-C. O 5º elemento (índice 4) é para o total.
    private final List<Integer> salesData;

    public Region(String id, List<Integer> salesData) {
        this.id = id;
        this.salesData = new ArrayList<>(salesData); // Garante mutabilidade interna
    }

    public String getId() {
        return id;
    }

    public List<Integer> getSalesData() {
        return salesData;
    }

    /**
     * Calcula e armazena o total das vendas da região.
     * Corresponde a COMPUTE WS-3D-L3-C(..., 5) = FUNCTION SUM(...)
     */
    public void calculateAndStoreTotal() {
        int total = salesData.stream().limit(4).mapToInt(Integer::intValue).sum();
        if (salesData.size() > 4) {
            salesData.set(4, total);
        } else {
            salesData.add(total);
        }
    }
}

/**
 * Representa um registro da folha de pagamento.
 * Corresponde a uma ocorrência em WS-DTN-Table.
 * É uma classe mutável para espelhar o cálculo passo a passo do COBOL.
 */
class PayrollRecord {
    private final String id;
    private final BigDecimal rate;
    private final BigDecimal hours;
    private BigDecimal grossPay = BigDecimal.ZERO;
    private BigDecimal deduction = BigDecimal.ZERO;
    private BigDecimal netPay = BigDecimal.ZERO;

    public PayrollRecord(String id, BigDecimal rate, BigDecimal hours) {
        this.id = id;
        this.rate = rate;
        this.hours = hours;
    }

    // Getters
    public String getId() { return id; }
    public BigDecimal getRate() { return rate; }
    public BigDecimal getHours() { return hours; }
    public BigDecimal getGrossPay() { return grossPay; }
    public BigDecimal getDeduction() { return deduction; }
    public BigDecimal getNetPay() { return netPay; }

    // Setters para os valores calculados
    public void setGrossPay(BigDecimal grossPay) { this.grossPay = grossPay; }
    public void setDeduction(BigDecimal deduction) { this.deduction = deduction; }
    public void setNetPay(BigDecimal netPay) { this.netPay = netPay; }
}

/**
 * Representa um registro de bônus.
 * Corresponde a uma ocorrência em WS-DTHN-Table.
 */
class BonusRecord {
    private final String id;
    private final List<Integer> bonuses;
    private int totalBonus;

    public BonusRecord(String id, List<Integer> bonuses) {
        this.id = id;
        this.bonuses = bonuses;
    }

    public String getId() { return id; }
    public List<Integer> getBonuses() { return bonuses; }
    public int getTotalBonus() { return totalBonus; }
    public void setTotalBonus(int totalBonus) { this.totalBonus = totalBonus; }
}

/**
 * Value Object para armazenar os resultados das estatísticas simples.
 * Corresponde a WS-Function-Storage.
 */
record SimpleStats(BigDecimal max, int maxIndex, BigDecimal mean, BigDecimal range, BigDecimal sum) {}

/**
 * Value Object para armazenar os totais da folha de pagamento.
 */
record PayrollTotals(BigDecimal totalRate, BigDecimal totalHours, BigDecimal totalGrossPay, BigDecimal totalDeductions, BigDecimal totalNetPay) {}


// -----------------------------------------------------------------------------
// DOMAIN SERVICES
// -----------------------------------------------------------------------------

/**
 * Serviço de domínio para calcular estatísticas básicas sobre uma lista de números.
 */
class SimpleStatsService {
    public SimpleStats calculate(List<BigDecimal> numbers) {
        if (numbers == null || numbers.isEmpty()) {
            return new SimpleStats(BigDecimal.ZERO, 0, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO);
        }

        BigDecimal max = Collections.max(numbers);
        int maxIndex = numbers.indexOf(max) + 1; // 1-based index
        BigDecimal min = Collections.min(numbers);
        BigDecimal sum = numbers.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal mean = sum.divide(BigDecimal.valueOf(numbers.size()), 2, RoundingMode.HALF_UP);
        BigDecimal range = max.subtract(min);

        return new SimpleStats(max, maxIndex, mean, range, sum);
    }
}

/**
 * Serviço de domínio para regras de negócio relacionadas à folha de pagamento.
 */
class PayrollService {
    private static final BigDecimal DEDUCTION_RATE = new BigDecimal("0.05");

    /**
     * Calcula os campos de pagamento para cada registro.
     * @param records Lista de registros a serem processados.
     */
    public void calculatePay(List<PayrollRecord> records) {
        for (PayrollRecord record : records) {
            BigDecimal grossPay = record.getRate().multiply(record.getHours()).setScale(2, RoundingMode.HALF_UP);
            record.setGrossPay(grossPay);

            BigDecimal deduction = grossPay.multiply(DEDUCTION_RATE).setScale(2, RoundingMode.HALF_UP);
            record.setDeduction(deduction);

            BigDecimal netPay = grossPay.subtract(deduction);
            record.setNetPay(netPay);
        }
    }

    /**
     * Calcula os totais de todas as colunas da folha de pagamento.
     * @param records Lista de registros processados.
     * @return Um objeto com todos os totais.
     */
    public PayrollTotals calculateTotals(List<PayrollRecord> records) {
        BigDecimal totalRate = records.stream().map(PayrollRecord::getRate).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalHours = records.stream().map(PayrollRecord::getHours).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalGrossPay = records.stream().map(PayrollRecord::getGrossPay).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalDeductions = records.stream().map(PayrollRecord::getDeduction).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalNetPay = records.stream().map(PayrollRecord::getNetPay).reduce(BigDecimal.ZERO, BigDecimal::add);

        return new PayrollTotals(totalRate, totalHours, totalGrossPay, totalDeductions, totalNetPay);
    }
}

/**
 * Serviço de domínio para regras de negócio relacionadas a bônus.
 */
class BonusService {
    /**
     * Calcula o total de bônus para cada registro.
     * @param records A lista de registros de bônus.
     */
    public void calculateTotals(List<BonusRecord> records) {
        for (BonusRecord record : records) {
            int total = record.getBonuses().stream().mapToInt(Integer::intValue).sum();
            record.setTotalBonus(total);
        }
    }

    /**
     * Calcula o total geral de todos os bônus.
     * @param records A lista de registros de bônus processados.
     * @return O total geral.
     */
    public BigDecimal getGrandTotal(List<BonusRecord> records) {
        return BigDecimal.valueOf(records.stream().mapToInt(BonusRecord::getTotalBonus).sum());
    }
}

/**
 * Serviço de domínio para análises de vendas da empresa.
 */
class SalesAnalyticsService {

    /**
     * Calcula o total para cada região e armazena no 5º elemento de salesData.
     * @param company O objeto da empresa.
     */
    public void calculateRegionTotals(Company company) {
        company.getDivisions().forEach(division ->
            division.getRegions().forEach(Region::calculateAndStoreTotal)
        );
    }

    /**
     * Calcula os totais para cada divisão e o total geral da empresa.
     * Assume que os totais das regiões já foram calculados.
     * @param company O objeto da empresa.
     */
    public void calculateDivisionAndCompanyTotals(Company company) {
        company.getDivisions().forEach(division -> {
            long divisionTotal = division.getRegions().stream()
                .mapToLong(region -> region.getSalesData().get(4)) // Soma dos totais da região (índice 4)
                .sum();
            division.setDivisionTotal(divisionTotal);
        });
    }

    /**
     * Orquestra o cálculo de todos os níveis de totais (região, divisão).
     * @param company O objeto da empresa.
     */
    public void calculateAllTotals(Company company) {
        calculateRegionTotals(company);
        calculateDivisionAndCompanyTotals(company);
    }

    /**
     * Calcula o total geral da empresa com base nos totais de divisão já calculados.
     * @param company O objeto da empresa.
     * @return O total da empresa.
     */
    public long getCompanyTotal(Company company) {
        return company.getDivisions().stream()
            .mapToLong(Division::getDivisionTotal)
            .sum();
    }

    /**
     * Calcula o total da empresa para um trimestre específico.
     * @param company O objeto da empresa.
     * @param quarterIndex O índice do trimestre (0-based).
     * @return O total do trimestre para a empresa.
     */
    public long getCompanyTotalForQuarter(Company company, int quarterIndex) {
        return company.getDivisions().stream()
            .mapToLong(division -> getDivisionTotalForQuarter(division, quarterIndex))
            .sum();
    }

    /**
     * Calcula o total da divisão para um trimestre específico.
     * @param division O objeto da divisão.
     * @param quarterIndex O índice do trimestre (0-based).
     * @return O total do trimestre para a divisão.
     */
    public long getDivisionTotalForQuarter(Division division, int quarterIndex) {
        return division.getRegions().stream()
            .mapToLong(region -> region.getSalesData().get(quarterIndex))
            .sum();
    }
}


// -----------------------------------------------------------------------------
// INFRASTRUCTURE / DATA LAYER
// -----------------------------------------------------------------------------

/**
 * Carrega e parseia os dados hardcoded do programa COBOL.
 * Isola a lógica de "I/O" (neste caso, parsing de strings) do resto da aplicação.
 */
class CobolDataLoader {

    /**
     * Carrega os dados de WS-STN-HOLD.
     * @return Uma lista de salários como BigDecimal.
     */
    public List<BigDecimal> loadSalaries() {
        String data = "0001000020000300004000050";
        List<BigDecimal> salaries = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            String numStr = data.substring(i * 5, (i + 1) * 5);
            salaries.add(new BigDecimal(numStr));
        }
        return salaries;
    }

    /**
     * Carrega os dados de WS-DTN-HOLD.
     * @return Uma lista de objetos PayrollRecord.
     */
    public List<PayrollRecord> loadPayrollData() {
        String[] data = {
            "DT-A10100004000000000000000000",
            "DT-A20120004000000000000000000",
            "DT-A30150003000000000000000000",
            "DT-A40100002000000000000000000",
            "DT-A50120002000000000000000000"
        };
        List<PayrollRecord> records = new ArrayList<>();
        for (String line : data) {
            String id = line.substring(0, 5);
            // PIC S999v99 -> 5 chars, 2 casas decimais
            BigDecimal rate = new BigDecimal(line.substring(5, 10)).movePointLeft(2);
            BigDecimal hours = new BigDecimal(line.substring(10, 15)).movePointLeft(2);
            records.add(new PayrollRecord(id, rate, hours));
        }
        return records;
    }

    /**
     * Carrega os dados de WS-DTHN-HOLD.
     * @return Uma lista de objetos BonusRecord.
     */
    public List<BonusRecord> loadBonusData() {
        String[] data = {
            "DT-H10010000100001000010000000",
            "DT-H20020000000003000010000000",
            "DT-H30050000500005000050000000",
            "DT-H40025000210002300027000000",
            "DT-H50011000120001300014000000"
        };
        List<BonusRecord> records = new ArrayList<>();
        for (String line : data) {
            String id = line.substring(0, 5);
            List<Integer> bonuses = new ArrayList<>();
            // 4 valores de bônus, cada um com 5 dígitos
            for (int i = 0; i < 4; i++) {
                int start = 5 + (i * 5);
                bonuses.add(Integer.parseInt(line.substring(start, start + 5)));
            }
            records.add(new BonusRecord(id, bonuses));
        }
        return records;
    }

    /**
     * Carrega os dados de WS-3D-HOLD.
     * @return Um objeto Company populado com divisões e regiões.
     */
    public Company loadCompanyData() {
        String data =
            "3D-A1A1LB10010000100001000010000000A1LB20020000200002000020000000A1LB30030000300003000030000000A1LB40040000400004000040000000A1LB50050000500005000050000000" +
            "3D-A2A2LB10010000100001000010000000A2LB20020000200002000020000000A2LB30030000300003000030000000A2LB40040000400004000040000000A2LB50050000500005000050000000" +
            "3D-A3A3LB10010000100001000010000000A3LB20020000200002000020000000A3LB30030000300003000030000000A3LB40040000400004000040000000A3LB50050000500005000050000000" +
            "3D-A4A4LB10010000100001000010000000A4LB20020000200002000020000000A4LB30030000300003000030000000A4LB40040000400004000040000000A4LB50050000500005000050000000" +
            "3D-A5A5LB10010000100001000010000000A5LB20020000200002000020000000A5LB30030000300003000030000000A5LB40040000400004000040000000A5LB50050000500005000050000000";

        List<Division> divisions = new ArrayList<>();
        int divisionBlockSize = 155; // 5 + 5 * (5 + 25)
        int regionBlockSize = 30; // 5 + 25
        int salesDataSize = 5;

        for (int i = 0; i < 5; i++) { // 5 Divisões
            int divStart = i * divisionBlockSize;
            String divisionId = data.substring(divStart, divStart + 5);
            List<Region> regions = new ArrayList<>();

            for (int j = 0; j < 5; j++) { // 5 Regiões por Divisão
                int regStart = divStart + 5 + (j * regionBlockSize);
                String regionId = data.substring(regStart, regStart + 5);
                List<Integer> salesData = new ArrayList<>();

                for (int k = 0; k < 4; k++) { // 4 valores de vendas por Região
                    int salesStart = regStart + 5 + (k * salesDataSize);
                    salesData.add(Integer.parseInt(data.substring(salesStart, salesStart + 5)));
                }
                salesData.add(0); // Adiciona espaço para o total calculado
                regions.add(new Region(regionId, salesData));
            }
            divisions.add(new Division(divisionId, regions));
        }
        return new Company(divisions);
    }
}

// -----------------------------------------------------------------------------
// PRESENTATION / REPORTING LAYER
// -----------------------------------------------------------------------------

/**
 * Classe auxiliar para formatar e imprimir saídas no console,
 * simulando os `DISPLAY` do COBOL.
 */
class ReportPrinter {
    private final DecimalFormat moneyFormat = new DecimalFormat("#,##0.00");
    private final DecimalFormat integerFormat = new DecimalFormat("#,##0");

    public void printSimpleStats(SimpleStats stats) {
        System.out.println(" Max-Salary    = " + moneyFormat.format(stats.max()));
        System.out.println(" I             = " + stats.maxIndex());
        System.out.println(" Avg-Salary    = " + moneyFormat.format(stats.mean()));
        System.out.println(" Salary-Range  = " + moneyFormat.format(stats.range()));
        System.out.println(" Total-Payroll = " + moneyFormat.format(stats.sum()));
        System.out.println();
    }

    public void printPayrollDetails(List<PayrollRecord> records) {
        System.out.println("Two Dim Table - Calc Gross Pay:");
        System.out.println("Subscript P-Varying:");
        for (PayrollRecord record : records) {
            System.out.println("      Gross Pay =: " + moneyFormat.format(record.getGrossPay()));
            System.out.println("      Deduction =: " + moneyFormat.format(record.getDeduction()));
            System.out.println("        Net Pay =: " + moneyFormat.format(record.getNetPay()));
        }
        System.out.println();
    }

    public void printPayrollTotals(PayrollTotals totals) {
        System.out.println(" Sum of Rate    = " + moneyFormat.format(totals.totalRate()));
        System.out.println(" Sum of Hours   = " + moneyFormat.format(totals.totalHours()));
        System.out.println(" Sum of GPay    = " + moneyFormat.format(totals.totalGrossPay()));
        System.out.println(" Deductions     = " + moneyFormat.format(totals.totalDeductions()));
        System.out.println(" Net Payroll    = " + moneyFormat.format(totals.totalNetPay()));
        System.out.println();
    }

    public void printBonusReport(List<BonusRecord> records, BigDecimal grandTotal) {
        System.out.println("Two Dim Table - Horizontal Numbers:");
        System.out.println();
        for (BonusRecord record : records) {
            System.out.println("Total Emp Bonus =: " + integerFormat.format(record.getTotalBonus()));
        }
        System.out.println("Gross Emp Bonus =: " + integerFormat.format(grandTotal));
        System.out.println();
    }

    public void printRegionTotalsOnly(Company company) {
        company.getDivisions().forEach(division ->
            division.getRegions().forEach(region ->
                System.out.println("Region within Division Total: " + region.getSalesData().get(4))
            )
        );
    }

    public void printDivisionAndCompanyTotalsOnly(Company company) {
        long companyTotal = 0;
        for (Division division : company.getDivisions()) {
            System.out.println("Division within Company Total: " + division.getDivisionTotal());
            companyTotal += division.getDivisionTotal();
        }
        System.out.println();
        System.out.println("Company Total: " + companyTotal);
    }

    public void printConsolidatedSalesReport(Company company) {
        long companyTotal = 0;
        for (Division division : company.getDivisions()) {
            for (Region region : division.getRegions()) {
                System.out.printf("Total for Region: %s is %d%n",
                    region.getId(), region.getSalesData().get(4));
            }
            System.out.printf("Total for Division: %s is %d%n",
                division.getId(), division.getDivisionTotal());
            System.out.println();
            companyTotal += division.getDivisionTotal();
        }
        System.out.println();
        System.out.println("Company Total: " + companyTotal);
    }

    public void printQuarterlyReport(Company company, int quarter) {
        int quarterIndex = quarter - 1;
        if (quarterIndex < 0 || quarterIndex > 3) {
            System.out.println("Invalid quarter specified.");
            return;
        }

        SalesAnalyticsService analyticsService = new SalesAnalyticsService();
        long companyTotalForQtr = 0;

        for (Division division : company.getDivisions()) {
            for (Region region : division.getRegions()) {
                System.out.printf("Region %s Total for the %dth Qtr is: %d%n",
                    region.getId(), quarter, region.getSalesData().get(quarterIndex));
            }
            long divisionTotalForQtr = analyticsService.getDivisionTotalForQuarter(division, quarterIndex);
            System.out.printf("Division %s Total for %dth Qtr is: %d%n",
                division.getId(), quarter, divisionTotalForQtr);
            System.out.println();
            companyTotalForQtr += divisionTotalForQtr;
        }

        System.out.println();
        System.out.printf("Company Total for %dth Qtr is: %d%n", quarter, companyTotalForQtr);
    }
}