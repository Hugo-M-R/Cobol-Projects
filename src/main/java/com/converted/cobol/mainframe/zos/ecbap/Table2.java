package com.converted.cobol.mainframe.zos.ecbap;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * Serviço de aplicação principal para o programa COBOL TABLE2.
 * Orquestra o carregamento de dados, a execução da lógica de negócio e a exibição dos resultados,
 * convertendo o fluxo procedural do COBOL em uma colaboração de objetos.
 */
public class Table2ApplicationService {

    private final StaticDataLoader dataLoader;
    private final SalaryAnalysisService salaryAnalysisService;
    private final PayrollService payrollService;
    private final BonusService bonusService;
    private final SalesReportingService salesReportingService;
    private final ConsoleReporter reporter;

    /**
     * Construtor que inicializa todos os serviços e componentes necessários.
     */
    public Table2ApplicationService() {
        this.dataLoader = new StaticDataLoader();
        this.salaryAnalysisService = new SalaryAnalysisService();
        this.payrollService = new PayrollService();
        this.bonusService = new BonusService();
        this.salesReportingService = new SalesReportingService();
        this.reporter = new ConsoleReporter();
    }

    /**
     * Ponto de entrada para a execução da aplicação.
     * Este método é o único local onde a lógica de negócio deve ser chamada.
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        new Table2ApplicationService().run();
    }

    /**
     * Orquestra o fluxo de alto nível da aplicação, espelhando as seções do programa COBOL original.
     */
    public void run() {
        // Corresponde a 1000-Begin-Job -> 1100-Load-Other-Tables
        var salaries = dataLoader.loadSalaries();
        var payrollData = dataLoader.loadPayrollData();
        var bonusData = dataLoader.loadBonusData();
        var company = dataLoader.loadCompanyStructure();

        // Corresponde a 2000-Process
        processSalaryStatistics(salaries);
        processPayrollCalculations(payrollData);
        processEmployeeBonuses(bonusData);
        processCompanySalesReports(company);

        // Corresponde a 3000-End-Job
        reporter.displayEndOfJob();
    }

    /**
     * Executa e reporta as análises estatísticas sobre a lista de salários.
     * @param salaries A lista de salários a ser analisada.
     */
    private void processSalaryStatistics(List<BigDecimal> salaries) {
        SalaryStats stats = salaryAnalysisService.calculateStats(salaries);
        reporter.displaySalaryStats(stats);
    }

    /**
     * Processa os cálculos da folha de pagamento e exibe os resultados.
     * @param payrollData A lista de registros de folha de pagamento.
     */
    private void processPayrollCalculations(List<PayrollRecord> payrollData) {
        payrollService.processPayroll(payrollData);
        reporter.displayPayrollResults(payrollData);

        PayrollTotals totals = payrollService.calculateTotals(payrollData);
        reporter.displayPayrollTotals(totals);
    }

    /**
     * Processa os bônus dos funcionários e exibe os totais.
     * @param bonusData A lista de registros de bônus.
     */
    private void processEmployeeBonuses(List<BonusRecord> bonusData) {
        bonusService.calculateEmployeeTotals(bonusData);
        long grossBonusTotal = bonusService.calculateGrossTotal(bonusData);
        reporter.displayBonusResults(bonusData, grossBonusTotal);
    }

    /**
     * Executa e exibe vários relatórios de vendas com base na estrutura da empresa.
     * @param originalCompany A entidade raiz representando a empresa e seus dados.
     */
    private void processCompanySalesReports(Company originalCompany) {
        // O COBOL recarrega os dados antes de cada grande cálculo.
        // Para manter a fidelidade, criamos cópias profundas para cada cenário.

        // Cenário 1: Calcular e exibir totais de região dentro da divisão.
        Company companyForRegionTotals = originalCompany.deepCopy();
        salesReportingService.calculateRegionTotals(companyForRegionTotals);
        reporter.displaySimpleRegionTotals(companyForRegionTotals);

        // Cenário 2: Calcular e exibir totais de divisão.
        Company companyForDivisionTotals = originalCompany.deepCopy();
        salesReportingService.calculateRegionTotals(companyForDivisionTotals); // Pré-requisito
        reporter.displayDivisionTotals(companyForDivisionTotals, salesReportingService);

        // Cenário 3: Calcular e exibir o total da empresa.
        Company companyForCompanyTotal = originalCompany.deepCopy();
        salesReportingService.calculateRegionTotals(companyForCompanyTotal); // Pré-requisito
        long companyTotal = salesReportingService.calculateCompanyTotal(companyForCompanyTotal, 5);
        reporter.displayCompanyTotal("Company Total: ", companyTotal);

        // Cenário 4: Relatório consolidado com subtotais.
        reporter.startNewReportSection();
        Company companyForConsolidatedReport = originalCompany.deepCopy();
        salesReportingService.generateConsolidatedReport(companyForConsolidatedReport, reporter);

        // Cenário 5: Relatório do 4º trimestre.
        reporter.startNewReportSection();
        Company companyForQ4Report = originalCompany.deepCopy(); // Usa dados originais, sem totais calculados
        salesReportingService.generateQuarterlyReport(companyForQ4Report, 4, reporter);
    }
}

// --- DOMAIN MODEL ---

/**
 * Value Object para armazenar os resultados das estatísticas de salário.
 * Corresponde aos campos em WS-Function-Storage.
 * @param maxSalary Valor máximo.
 * @param maxSalaryIndex Índice (1-based) do valor máximo.
 * @param averageSalary Média dos valores.
 * @param salaryRange Diferença entre o maior e o menor valor.
 * @param totalPayroll Soma de todos os valores.
 */
record SalaryStats(
    BigDecimal maxSalary,
    int maxSalaryIndex,
    BigDecimal averageSalary,
    BigDecimal salaryRange,
    BigDecimal totalPayroll
) {}

/**
 * Value Object para armazenar os totais da folha de pagamento.
 * @param totalRate Soma das taxas.
 * @param totalHours Soma das horas.
 * @param totalGrossPay Soma dos salários brutos.
 * @param totalDeductions Soma das deduções.
 * @param totalNetPay Soma dos salários líquidos.
 */
record PayrollTotals(
    BigDecimal totalRate,
    BigDecimal totalHours,
    BigDecimal totalGrossPay,
    BigDecimal totalDeductions,
    BigDecimal totalNetPay
) {}

/**
 * Entidade que representa um registro da folha de pagamento.
 * Corresponde a uma ocorrência em WS-DTN-Table.
 * É uma classe (e não um record) porque seu estado é modificado após a criação (cálculo de pagamento).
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
        this.grossPay = BigDecimal.ZERO;
        this.deduction = BigDecimal.ZERO;
        this.netPay = BigDecimal.ZERO;
    }

    public void calculatePay() {
        this.grossPay = this.rate.multiply(this.hours).setScale(2, RoundingMode.HALF_UP);
        this.deduction = this.grossPay.multiply(new BigDecimal("0.05")).setScale(2, RoundingMode.HALF_UP);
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
 * Entidade que representa os bônus de um funcionário.
 * Corresponde a uma ocorrência em WS-DTHN-Table.
 */
class BonusRecord {
    private final String employeeId;
    private final List<Long> bonuses; // 4 bônus + 1 para o total

    public BonusRecord(String employeeId, List<Long> bonuses) {
        this.employeeId = employeeId;
        // Garante que a lista seja mutável e tenha espaço para o total
        this.bonuses = new ArrayList<>(bonuses);
        this.bonuses.add(0L); // Espaço para o total, como no COBOL
    }

    public void calculateTotal() {
        long sum = bonuses.stream().limit(4).mapToLong(Long::longValue).sum();
        bonuses.set(4, sum);
    }

    public String getEmployeeId() { return employeeId; }
    public long getTotal() { return bonuses.get(4); }
    public List<Long> getBonuses() { return Collections.unmodifiableList(bonuses); }
}


/**
 * Entidade Raiz do Agregado que representa a estrutura da empresa.
 * Corresponde a WS-3D-Index-Table-Storage.
 */
class Company {
    private final List<Division> divisions;

    public Company(List<Division> divisions) {
        this.divisions = divisions;
    }

    public List<Division> getDivisions() {
        return Collections.unmodifiableList(divisions);
    }

    /**
     * Cria uma cópia profunda da entidade Company para evitar efeitos colaterais entre os cálculos.
     * @return Uma nova instância de Company com todos os dados copiados.
     */
    public Company deepCopy() {
        List<Division> copiedDivisions = this.divisions.stream()
            .map(Division::deepCopy)
            .collect(Collectors.toList());
        return new Company(copiedDivisions);
    }
}

/**
 * Entidade que representa uma divisão da empresa.
 */
class Division {
    private final String id;
    private final List<Region> regions;

    public Division(String id, List<Region> regions) {
        this.id = id;
        this.regions = regions;
    }

    public String getId() { return id; }
    public List<Region> getRegions() { return Collections.unmodifiableList(regions); }

    public Division deepCopy() {
        List<Region> copiedRegions = this.regions.stream()
            .map(Region::deepCopy)
            .collect(Collectors.toList());
        return new Division(this.id, copiedRegions);
    }
}

/**
 * Entidade que representa uma região dentro de uma divisão.
 */
class Region {
    private final String id;
    private final List<Long> salesData; // Lista mutável para armazenar o total calculado

    public Region(String id, List<Long> salesData) {
        this.id = id;
        this.salesData = new ArrayList<>(salesData); // Garante que a lista seja mutável
    }

    public String getId() { return id; }
    public List<Long> getSalesData() { return salesData; }

    /**
     * Retorna um valor de vendas específico (1-based index).
     * @param term O índice do dado (1 a 5).
     * @return O valor de vendas.
     */
    public long getSalesForTerm(int term) {
        if (term < 1 || term > salesData.size()) {
            return 0L;
        }
        return salesData.get(term - 1);
    }

    /**
     * Calcula a soma dos 4 primeiros termos e armazena no 5º elemento.
     */
    public void calculateAndStoreTotal() {
        if (salesData.size() >= 5) {
            long total = salesData.stream().limit(4).mapToLong(Long::longValue).sum();
            salesData.set(4, total);
        }
    }

    public Region deepCopy() {
        return new Region(this.id, new ArrayList<>(this.salesData));
    }
}


// --- DOMAIN SERVICES ---

/**
 * Serviço de domínio para encapsular a lógica de análise de salários.
 */
class SalaryAnalysisService {
    public SalaryStats calculateStats(List<BigDecimal> salaries) {
        if (salaries == null || salaries.isEmpty()) {
            return new SalaryStats(BigDecimal.ZERO, 0, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO);
        }

        BigDecimal max = salaries.stream().max(Comparator.naturalOrder()).orElse(BigDecimal.ZERO);
        BigDecimal min = salaries.stream().min(Comparator.naturalOrder()).orElse(BigDecimal.ZERO);
        BigDecimal sum = salaries.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal avg = sum.divide(BigDecimal.valueOf(salaries.size()), 2, RoundingMode.HALF_UP);
        BigDecimal range = max.subtract(min);
        int maxIndex = salaries.indexOf(max) + 1; // COBOL é 1-based

        return new SalaryStats(max, maxIndex, avg, range, sum);
    }
}

/**
 * Serviço de domínio para a lógica de processamento da folha de pagamento.
 */
class PayrollService {
    /**
     * Itera sobre os registros e calcula os valores de pagamento para cada um.
     * @param records Lista de registros de folha de pagamento a serem processados.
     */
    public void processPayroll(List<PayrollRecord> records) {
        records.forEach(PayrollRecord::calculatePay);
    }

    /**
     * Calcula os totais de todas as colunas da folha de pagamento.
     * @param records Lista de registros já processados.
     * @return Um objeto PayrollTotals com as somas.
     */
    public PayrollTotals calculateTotals(List<PayrollRecord> records) {
        BigDecimal totalRate = records.stream().map(PayrollRecord::getRate).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalHours = records.stream().map(PayrollRecord::getHours).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalGross = records.stream().map(PayrollRecord::getGrossPay).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalDeduct = records.stream().map(PayrollRecord::getDeduction).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalNet = records.stream().map(PayrollRecord::getNetPay).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new PayrollTotals(totalRate, totalHours, totalGross, totalDeduct, totalNet);
    }
}

/**
 * Serviço de domínio para a lógica de processamento de bônus.
 */
class BonusService {
    public void calculateEmployeeTotals(List<BonusRecord> records) {
        records.forEach(BonusRecord::calculateTotal);
    }

    public long calculateGrossTotal(List<BonusRecord> records) {
        return records.stream().mapToLong(BonusRecord::getTotal).sum();
    }
}

/**
 * Serviço de domínio para a lógica de relatórios de vendas da empresa.
 */
class SalesReportingService {

    /**
     * Calcula o total para cada região (soma dos 4 trimestres) e armazena o resultado.
     * Corresponde ao primeiro loop sobre a tabela 3D.
     * @param company A entidade Company a ser processada.
     */
    public void calculateRegionTotals(Company company) {
        company.getDivisions().forEach(division ->
            division.getRegions().forEach(Region::calculateAndStoreTotal)
        );
    }

    /**
     * Calcula o total para uma única divisão, somando os totais de suas regiões.
     * @param division A divisão a ser totalizada.
     * @param term O índice do dado a ser somado (1-5). 5 representa o total.
     * @return O total da divisão.
     */
    public long calculateDivisionTotal(Division division, int term) {
        return division.getRegions().stream()
            .mapToLong(region -> region.getSalesForTerm(term))
            .sum();
    }

    /**
     * Calcula o total geral da empresa.
     * @param company A empresa a ser totalizada.
     * @param term O índice do dado a ser somado (1-5). 5 representa o total.
     * @return O total da empresa.
     */
    public long calculateCompanyTotal(Company company, int term) {
        return company.getDivisions().stream()
            .mapToLong(division -> calculateDivisionTotal(division, term))
            .sum();
    }

    /**
     * Orquestra o cálculo e a exibição de um relatório consolidado com subtotais.
     * @param company A entidade Company.
     * @param reporter O objeto responsável pela exibição.
     */
    public void generateConsolidatedReport(Company company, ConsoleReporter reporter) {
        calculateRegionTotals(company); // Garante que os totais de região estejam calculados

        for (Division division : company.getDivisions()) {
            for (Region region : division.getRegions()) {
                reporter.displayRegionTotal(region.getId(), region.getSalesForTerm(5));
            }
            long divisionTotal = calculateDivisionTotal(division, 5);
            reporter.displayDivisionTotal(division.getId(), divisionTotal);
        }

        long companyTotal = calculateCompanyTotal(company, 5);
        reporter.displayCompanyTotal("\nCompany Total: ", companyTotal);
    }

    /**
     * Orquestra o cálculo e a exibição de um relatório para um trimestre específico.
     * @param company A entidade Company.
     * @param quarter O trimestre (1-4) para o relatório.
     * @param reporter O objeto responsável pela exibição.
     */
    public void generateQuarterlyReport(Company company, int quarter, ConsoleReporter reporter) {
        for (Division division : company.getDivisions()) {
            for (Region region : division.getRegions()) {
                reporter.displayQuarterlyRegionTotal(region.getId(), quarter, region.getSalesForTerm(quarter));
            }
            long divisionTotal = calculateDivisionTotal(division, quarter);
            reporter.displayQuarterlyDivisionTotal(division.getId(), quarter, divisionTotal);
        }

        long companyTotal = calculateCompanyTotal(company, quarter);
        reporter.displayCompanyTotal(String.format("\nCompany Total for %dth Qtr is: ", quarter), companyTotal);
    }
}


// --- INFRASTRUCTURE / DATA ---

/**
 * Classe auxiliar para carregar dados estáticos definidos no programa COBOL.
 * Isola a lógica de parsing de strings da lógica de negócio.
 */
class StaticDataLoader {

    // Corresponde a WS-STN-HOLD
    private static final String SALARY_DATA_HOLDER = "0001000020000300004000050";

    // Corresponde a WS-DTN-HOLD
    private static final List<String> PAYROLL_DATA_HOLDER = Arrays.asList(
        "DT-A10100004000000000000000000",
        "DT-A20120004000000000000000000",
        "DT-A30150003000000000000000000",
        "DT-A40100002000000000000000000",
        "DT-A50120002000000000000000000"
    );

    // Corresponde a WS-DTHN-HOLD
    private static final List<String> BONUS_DATA_HOLDER = Arrays.asList(
        "DT-H10010000100001000010000000",
        "DT-H20020000000003000010000000",
        "DT-H30050000500005000050000000",
        "DT-H40025000210002300027000000",
        "DT-H50011000120001300014000000"
    );

    // Corresponde a WS-3D-HOLD
    private static final String COMPANY_DATA_HOLDER =
        "3D-A1A1LB10010000100001000010000000A1LB20020000200002000020000000A1LB30030000300003000030000000A1LB40040000400004000040000000A1LB50050000500005000050000000" +
        "3D-A2A2LB10010000100001000010000000A2LB20020000200002000020000000A2LB30030000300003000030000000A2LB40040000400004000040000000A2LB50050000500005000050000000" +
        "3D-A3A3LB10010000100001000010000000A3LB20020000200002000020000000A3LB30030000300003000030000000A3LB40040000400004000040000000A3LB50050000500005000050000000" +
        "3D-A4A4LB10010000100001000010000000A4LB20020000200002000020000000A4LB30030000300003000030000000A4LB40040000400004000040000000A4LB50050000500005000050000000" +
        "3D-A5A5LB10010000100001000010000000A5LB20020000200002000020000000A5LB30030000300003000030000000A5LB40040000400004000040000000A5LB50050000500005000050000000";

    /**
     * Carrega a lista de salários a partir da string de dados estáticos.
     * @return Uma lista de BigDecimal representando os salários.
     */
    public List<BigDecimal> loadSalaries() {
        List<BigDecimal> salaries = new ArrayList<>();
        for (int i = 0; i < SALARY_DATA_HOLDER.length(); i += 5) {
            int value = Integer.parseInt(SALARY_DATA_HOLDER.substring(i, i + 5));
            salaries.add(new BigDecimal(value));
        }
        return salaries;
    }

    /**
     * Carrega os dados da folha de pagamento.
     * @return Uma lista de objetos PayrollRecord.
     */
    public List<PayrollRecord> loadPayrollData() {
        List<PayrollRecord> records = new ArrayList<>();
        for (String line : PAYROLL_DATA_HOLDER) {
            String id = line.substring(0, 5);
            // PIC S999v99 é um número de 5 dígitos com 2 casas decimais
            BigDecimal rate = new BigDecimal(line.substring(5, 10)).movePointLeft(2);
            BigDecimal hours = new BigDecimal(line.substring(10, 15)).movePointLeft(2);
            records.add(new PayrollRecord(id, rate, hours));
        }
        return records;
    }

    /**
     * Carrega os dados de bônus.
     * @return Uma lista de objetos BonusRecord.
     */
    public List<BonusRecord> loadBonusData() {
        List<BonusRecord> records = new ArrayList<>();
        for (String line : BONUS_DATA_HOLDER) {
            String id = line.substring(0, 5);
            List<Long> bonusValues = new ArrayList<>();
            // PIC S99999 é um inteiro de 5 dígitos
            for (int i = 0; i < 4; i++) { // Carrega os 4 valores de bônus
                int start = 5 + (i * 5);
                bonusValues.add(Long.parseLong(line.substring(start, start + 5)));
            }
            records.add(new BonusRecord(id, bonusValues));
        }
        return records;
    }

    /**
     * Carrega a estrutura completa da empresa, com divisões e regiões.
     * @return Um objeto Company populado.
     */
    public Company loadCompanyStructure() {
        List<Division> divisions = new ArrayList<>();
        final int divisionBlockSize = 155; // 5 + 5 * (5 + 25)
        final int regionBlockSize = 30;    // 5 + 25

        for (int i = 0; i < 5; i++) { // 5 divisões
            int divStart = i * divisionBlockSize;
            String divisionId = COMPANY_DATA_HOLDER.substring(divStart, divStart + 5);
            List<Region> regions = new ArrayList<>();

            for (int j = 0; j < 5; j++) { // 5 regiões por divisão
                int regStart = divStart + 5 + (j * regionBlockSize);
                String regionId = COMPANY_DATA_HOLDER.substring(regStart, regStart + 5);
                String salesStr = COMPANY_DATA_HOLDER.substring(regStart + 5, regStart + 30);
                List<Long> sales = new ArrayList<>();
                for (int k = 0; k < 5; k++) { // 5 valores de vendas por região
                    int saleStart = k * 5;
                    sales.add(Long.parseLong(salesStr.substring(saleStart, saleStart + 5)));
                }
                regions.add(new Region(regionId, sales));
            }
            divisions.add(new Division(divisionId, regions));
        }
        return new Company(divisions);
    }
}

// --- PRESENTATION ---

/**
 * Classe responsável por formatar e exibir os resultados no console.
 * Substitui os comandos `DISPLAY` do COBOL.
 */
class ConsoleReporter {
    private final DecimalFormat moneyFormat = new DecimalFormat("#,##0.00");
    private final DecimalFormat integerFormat = new DecimalFormat("#,##0");

    public void displaySalaryStats(SalaryStats stats) {
        System.out.println(" Max-Salary    = " + moneyFormat.format(stats.maxSalary()));
        System.out.println(" I             = " + stats.maxSalaryIndex());
        System.out.println(" Avg-Salary    = " + moneyFormat.format(stats.averageSalary()));
        System.out.println(" Salary-Range  = " + moneyFormat.format(stats.salaryRange()));
        System.out.println(" Total-Payroll = " + moneyFormat.format(stats.totalPayroll()));
        System.out.println();
    }

    public void displayPayrollResults(List<PayrollRecord> records) {
        System.out.println("Two Dim Table - Calc Gross Pay:");
        System.out.println("Subscript P-Varying:");
        for (PayrollRecord record : records) {
            System.out.println("      Gross Pay =: " + moneyFormat.format(record.getGrossPay()));
            System.out.println("      Deduction =: " + moneyFormat.format(record.getDeduction()));
            System.out.println("        Net Pay =: " + moneyFormat.format(record.getNetPay()));
        }
        System.out.println();
    }

    public void displayPayrollTotals(PayrollTotals totals) {
        System.out.println(" Sum of Rate    = " + moneyFormat.format(totals.totalRate()));
        System.out.println(" Sum of Hours   = " + moneyFormat.format(totals.totalHours()));
        System.out.println(" Sum of GPay    = " + moneyFormat.format(totals.totalGrossPay()));
        System.out.println(" Deductions     = " + moneyFormat.format(totals.totalDeductions()));
        System.out.println(" Net Payroll    = " + moneyFormat.format(totals.totalNetPay()));
        System.out.println();
    }

    public void displayBonusResults(List<BonusRecord> records, long grossTotal) {
        System.out.println("Two Dim Table - Horizontal Numbers:");
        System.out.println();
        for (BonusRecord record : records) {
            System.out.println("Total Emp Bonus =: " + integerFormat.format(record.getTotal()));
        }
        System.out.println("Gross Emp Bonus =: " + integerFormat.format(grossTotal));
        System.out.println();
    }

    public void displaySimpleRegionTotals(Company company) {
        company.getDivisions().forEach(division ->
            division.getRegions().forEach(region ->
                System.out.println("Region within Division Total: " + region.getSalesForTerm(5))
            )
        );
    }

    public void displayDivisionTotals(Company company, SalesReportingService service) {
        company.getDivisions().forEach(division -> {
            long total = service.calculateDivisionTotal(division, 5);
            System.out.println("Division within Company Total: " + total);
        });
        System.out.println();
    }

    public void displayCompanyTotal(String label, long total) {
        System.out.println(label + integerFormat.format(total));
    }

    public void displayRegionTotal(String regionId, long total) {
        System.out.println("Total for Region: " + regionId + " is " + integerFormat.format(total));
    }

    public void displayDivisionTotal(String divisionId, long total) {
        System.out.println("Total for Division: " + divisionId + " is " + integerFormat.format(total));
        System.out.println();
    }

    public void displayQuarterlyRegionTotal(String regionId, int quarter, long total) {
        System.out.println("Region " + regionId + " Total for the " + quarter + "th Qtr is: " + integerFormat.format(total));
    }

    public void displayQuarterlyDivisionTotal(String divisionId, int quarter, long total) {
        System.out.println("Division " + divisionId + " Total for " + quarter + "th Qtr is: " + integerFormat.format(total));
        System.out.println();
    }

    public void startNewReportSection() {
        System.out.println();
        System.out.println();
        System.out.println();
    }

    public void displayEndOfJob() {
        System.out.println("3000-EOJ: ");
        System.out.println("Normally, I would have something to do here");
    }
}