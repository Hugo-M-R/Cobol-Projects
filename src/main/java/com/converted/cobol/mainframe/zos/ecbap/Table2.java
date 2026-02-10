package com.converted.cobol.mainframe.zos.ecbap;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

// =================================================================================
// APPLICATION LAYER
// =================================================================================

/**
 * Serviço de aplicação principal para o programa COBOL TABLE2.
 * Orquestra o carregamento de dados, processamento de regras de negócio e
 * geração de relatórios, seguindo o fluxo do programa original.
 *
 * Corresponde ao parágrafo 0000-Mainline do COBOL.
 */
public class Table2ApplicationService {

    private final DataLoader dataLoader;
    private final SalaryService salaryService;
    private final PayrollService payrollService;
    private final BonusService bonusService;
    private final CompanyReportingService companyReportingService;
    private final ReportPrinter reportPrinter;

    /**
     * Construtor que inicializa todos os serviços e dependências necessárias.
     */
    public Table2ApplicationService() {
        this.dataLoader = new DataLoader();
        this.salaryService = new SalaryService();
        this.payrollService = new PayrollService();
        this.bonusService = new BonusService();
        this.companyReportingService = new CompanyReportingService();
        this.reportPrinter = new ReportPrinter();
    }

    /**
     * Ponto de entrada para a execução da lógica de negócio.
     * Simula a sequência de PERFORM do COBOL.
     */
    public void run() {
        // Corresponde a 1000-Begin-Job
        initializeAndLoadData();

        // Corresponde a 2000-Process
        processDataAndGenerateReports();

        // Corresponde a 3000-End-Job
        finalizeJob();
    }

    /**
     * Carrega todos os dados iniciais a partir das fontes de dados (neste caso, hardcoded).
     * Corresponde a 1100-Load-Other-Tables.
     */
    private void initializeAndLoadData() {
        // A carga é feita sob demanda pelos serviços,
        // mas esta etapa representa a prontidão dos dados.
        System.out.println("1000-Begin-Job: Dados prontos para processamento.");
    }

    /**
     * Executa as várias lógicas de processamento e exibe os resultados.
     * Corresponde ao parágrafo 2000-Process.
     */
    private void processDataAndGenerateReports() {
        System.out.println("\n2000-Process: Iniciando processamento de dados.");

        processSalaryFunctions();
        processPayrollCalculations();
        processBonusCalculations();
        processCompanySalesReports();

        System.out.println("\n2000-Process: Fim do processamento.");
    }

    /**
     * Processa as funções de estatística sobre a tabela de salários.
     */
    private void processSalaryFunctions() {
        List<BigDecimal> salaries = dataLoader.loadSalaries();
        SalaryStats stats = salaryService.calculateStats(salaries);
        reportPrinter.printSalaryStats(stats);
    }

    /**
     * Processa os cálculos da folha de pagamento.
     */
    private void processPayrollCalculations() {
        List<PayrollRecord> payrollRecords = dataLoader.loadPayrollData();
        PayrollReport report = payrollService.processPayroll(payrollRecords);
        reportPrinter.printPayrollReport(report);
    }

    /**
     * Processa os cálculos de bônus dos funcionários.
     */
    private void processBonusCalculations() {
        List<BonusRecord> bonusRecords = dataLoader.loadBonusData();
        BonusReport report = bonusService.processBonuses(bonusRecords);
        reportPrinter.printBonusReport(report);
    }

    /**
     * Processa e gera os relatórios de vendas da empresa (totais e por trimestre).
     */
    private void processCompanySalesReports() {
        // Relatório de totais gerais
        Company companyForTotalReport = dataLoader.loadCompanyStructure();
        companyReportingService.generateFullSalesReport(companyForTotalReport);

        // Relatório do 4º trimestre
        Company companyForQuarterlyReport = dataLoader.loadCompanyStructure(); // Recarrega para estado original
        companyReportingService.generateQuarterlySalesReport(companyForQuarterlyReport, 4);
    }

    /**
     * Finaliza a execução do job.
     * Corresponde ao parágrafo 3000-End-Job.
     */
    private void finalizeJob() {
        System.out.println("\n3000-EOJ: ");
        System.out.println("Normally, I would have something to do here");
    }

    /**
     * Ponto de entrada da aplicação Java.
     * Apenas instancia e executa o serviço de aplicação.
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        new Table2ApplicationService().run();
    }
}

// =================================================================================
// DOMAIN SERVICES
// =================================================================================

/**
 * Serviço de domínio responsável por cálculos estatísticos sobre salários.
 * Encapsula a lógica das funções MAX, MEAN, RANGE, SUM do COBOL.
 */
class SalaryService {
    /**
     * Calcula várias estatísticas com base em uma lista de salários.
     * @param salaries A lista de salários.
     * @return um objeto SalaryStats contendo os resultados.
     */
    public SalaryStats calculateStats(List<BigDecimal> salaries) {
        if (salaries == null || salaries.isEmpty()) {
            return new SalaryStats(BigDecimal.ZERO, 0, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO);
        }

        BigDecimal maxSalary = Collections.max(salaries);
        int indexOfMax = salaries.indexOf(maxSalary) + 1; // COBOL é 1-based
        BigDecimal minSalary = Collections.min(salaries);
        BigDecimal sum = salaries.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal average = sum.divide(BigDecimal.valueOf(salaries.size()), 2, RoundingMode.HALF_UP);
        BigDecimal range = maxSalary.subtract(minSalary);

        return new SalaryStats(maxSalary, indexOfMax, average, range, sum);
    }
}

/**
 * Serviço de domínio para processamento da folha de pagamento.
 * Corresponde à lógica de cálculo de Gross Pay, Deduction e Net Pay.
 */
class PayrollService {
    private static final BigDecimal DEDUCTION_RATE = new BigDecimal("0.05");

    /**
     * Processa uma lista de registros de folha de pagamento para calcular os valores derivados.
     * @param records A lista de registros de entrada.
     * @return um objeto PayrollReport contendo os registros processados e os totais.
     */
    public PayrollReport processPayroll(List<PayrollRecord> records) {
        List<ProcessedPayrollRecord> processedRecords = new ArrayList<>();
        
        for (PayrollRecord record : records) {
            BigDecimal grossPay = record.rate().multiply(record.hours()).setScale(2, RoundingMode.HALF_UP);
            BigDecimal deduction = grossPay.multiply(DEDUCTION_RATE).setScale(2, RoundingMode.HALF_UP);
            BigDecimal netPay = grossPay.subtract(deduction);
            processedRecords.add(new ProcessedPayrollRecord(record, grossPay, deduction, netPay));
        }

        BigDecimal totalRate = sum(records.stream().map(PayrollRecord::rate));
        BigDecimal totalHours = sum(records.stream().map(PayrollRecord::hours));
        BigDecimal totalGrossPay = sum(processedRecords.stream().map(ProcessedPayrollRecord::grossPay));
        BigDecimal totalDeductions = sum(processedRecords.stream().map(ProcessedPayrollRecord::deduction));
        BigDecimal totalNetPay = sum(processedRecords.stream().map(ProcessedPayrollRecord::netPay));

        return new PayrollReport(processedRecords, totalRate, totalHours, totalGrossPay, totalDeductions, totalNetPay);
    }

    private BigDecimal sum(Stream<BigDecimal> stream) {
        return stream.reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}

/**
 * Serviço de domínio para cálculo de bônus.
 * Corresponde à lógica de soma horizontal da tabela WS-DTHN-Table.
 */
class BonusService {
    /**
     * Processa uma lista de registros de bônus, calculando o total para cada um e o total geral.
     * @param records A lista de registros de bônus.
     * @return um objeto BonusReport com os resultados.
     */
    public BonusReport processBonuses(List<BonusRecord> records) {
        // A lógica do COBOL calcula o total de cada linha e depois o total geral.
        // O objeto BonusRecord já encapsula o cálculo do total da linha.
        int grandTotal = records.stream()
                                .mapToInt(BonusRecord::calculateTotalBonus)
                                .sum();
        
        return new BonusReport(records, grandTotal);
    }
}

/**
 * Serviço de domínio para gerar relatórios de vendas da empresa.
 * Encapsula a lógica complexa de agregação da tabela 3D (WS-3D-Table).
 */
class CompanyReportingService {

    private final ReportPrinter reportPrinter = new ReportPrinter();

    /**
     * Gera um relatório completo de vendas, calculando e exibindo totais por região, divisão e empresa.
     * Corresponde à segunda metade do parágrafo 2000-Process.
     * @param company O agregado raiz da empresa.
     */
    public void generateFullSalesReport(Company company) {
        System.out.println("\n\n\n--- Relatório de Vendas Totais ---");
        
        // Calcula o total de cada região (soma dos 4 termos) e armazena no 5º termo.
        company.getDivisions().forEach(division -> 
            division.getRegions().forEach(region -> 
                region.getSalesData().calculateAndStoreRegionTotal()
            )
        );

        long companyTotal = 0;
        for (Division division : company.getDivisions()) {
            for (Region region : division.getRegions()) {
                reportPrinter.printRegionTotal(region);
            }
            long divisionTotal = division.calculateTotalForTerm(5); // O 5º termo agora é o total
            companyTotal += divisionTotal;
            reportPrinter.printDivisionTotal(division, divisionTotal);
        }

        reportPrinter.printCompanyTotal(companyTotal);
    }

    /**
     * Gera um relatório de vendas para um trimestre/termo específico.
     * @param company O agregado raiz da empresa.
     * @param quarter O número do trimestre (1-based).
     */
    public void generateQuarterlySalesReport(Company company, int quarter) {
        System.out.printf("\n\n\n--- Relatório de Vendas para o %dº Trimestre ---\n", quarter);
        
        long companyTotal = 0;
        for (Division division : company.getDivisions()) {
            for (Region region : division.getRegions()) {
                reportPrinter.printRegionQuarterlySale(region, quarter);
            }
            long divisionTotal = division.calculateTotalForTerm(quarter);
            companyTotal += divisionTotal;
            reportPrinter.printDivisionQuarterlyTotal(division, quarter, divisionTotal);
        }

        reportPrinter.printCompanyQuarterlyTotal(quarter, companyTotal);
    }
}

// =================================================================================
// DOMAIN MODEL (ENTITIES, AGGREGATES, VALUE OBJECTS)
// =================================================================================

// --- Value Objects ---

/**
 * Value Object para armazenar os resultados dos cálculos estatísticos de salários.
 * @param maxSalary Maior salário (Function Max).
 * @param indexOfMax Índice do maior salário (Function Ord-Max).
 * @param averageSalary Média salarial (Function Mean).
 * @param salaryRange Amplitude salarial (Function Range).
 * @param totalPayroll Folha de pagamento total (Function Sum).
 */
record SalaryStats(
    BigDecimal maxSalary,
    int indexOfMax,
    BigDecimal averageSalary,
    BigDecimal salaryRange,
    BigDecimal totalPayroll
) {}

/**
 * Value Object representando um registro de folha de pagamento após o processamento.
 * @param originalRecord O registro de entrada.
 * @param grossPay Salário bruto calculado.
 * @param deduction Dedução calculada.
 * @param netPay Salário líquido calculado.
 */
record ProcessedPayrollRecord(
    PayrollRecord originalRecord,
    BigDecimal grossPay,
    BigDecimal deduction,
    BigDecimal netPay
) {}

/**
 * Value Object que encapsula os resultados completos do processamento da folha de pagamento.
 */
record PayrollReport(
    List<ProcessedPayrollRecord> processedRecords,
    BigDecimal totalRate,
    BigDecimal totalHours,
    BigDecimal totalGrossPay,
    BigDecimal totalDeductions,
    BigDecimal totalNetPay
) {}

/**
 * Value Object que encapsula os resultados do processamento de bônus.
 */
record BonusReport(
    List<BonusRecord> records,
    int grandTotalBonus
) {}

/**
 * Value Object que representa os dados de vendas de uma região.
 * A lista de vendas é mutável para simular o cálculo e armazenamento do total
 * no 5º elemento, como no programa COBOL.
 */
class SalesData {
    private final List<Integer> salesTerms; // PIC 9(05)

    public SalesData(List<Integer> salesTerms) {
        // Garante que a lista seja mutável
        this.salesTerms = new ArrayList<>(salesTerms);
    }

    /**
     * Calcula a soma dos 4 primeiros termos e armazena no 5º.
     * Corresponde a: COMPUTE WS-3D-L3-C(..., 5) = FUNCTION SUM(WS-3D-L3-C(..., ALL))
     */
    public void calculateAndStoreRegionTotal() {
        int total = salesTerms.subList(0, 4).stream().mapToInt(Integer::intValue).sum();
        if (salesTerms.size() > 4) {
            salesTerms.set(4, total);
        } else {
            salesTerms.add(total);
        }
    }

    /**
     * Obtém o valor de um termo/trimestre específico.
     * @param termIndex O índice do termo (1-based).
     * @return O valor de vendas.
     */
    public int getTermValue(int termIndex) {
        if (termIndex < 1 || termIndex > salesTerms.size()) {
            return 0;
        }
        return salesTerms.get(termIndex - 1);
    }
}

// --- Entities ---

/**
 * Entidade representando um registro de folha de pagamento.
 * Corresponde a uma ocorrência em WS-DTN-Table.
 * @param id Identificador do registro (WS-DTN-A).
 * @param rate Taxa/hora (WS-DTN-L2-B, 1).
 * @param hours Horas trabalhadas (WS-DTN-L2-B, 2).
 */
record PayrollRecord(String id, BigDecimal rate, BigDecimal hours) {}

/**
 * Entidade representando um registro de bônus de funcionário.
 * Corresponde a uma ocorrência em WS-DTHN-Table.
 * @param id Identificador do registro (WS-DTHN-A).
 * @param bonusComponents Lista de componentes do bônus (WS-DTHN-L2-B).
 */
record BonusRecord(String id, List<Integer> bonusComponents) {
    /**
     * Calcula o bônus total para este registro.
     * @return A soma dos componentes do bônus.
     */
    public int calculateTotalBonus() {
        return bonusComponents.stream().mapToInt(Integer::intValue).sum();
    }
}

/**
 * Entidade representando uma Região dentro de uma Divisão.
 * Corresponde a WS-3D-L2.
 */
class Region {
    private final String id; // WS-3D-L2-B
    private final SalesData salesData; // WS-3D-L3

    public Region(String id, SalesData salesData) {
        this.id = id;
        this.salesData = salesData;
    }

    public String getId() {
        return id;
    }

    public SalesData getSalesData() {
        return salesData;
    }
}

/**
 * Entidade representando uma Divisão da Empresa.
 * Corresponde a WS-3D-Table.
 */
class Division {
    private final String id; // WS-3D-A
    private final List<Region> regions;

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

    /**
     * Calcula o total de vendas da divisão para um termo específico.
     * Corresponde a: FUNCTION SUM(WS-3D-L3-C(WS-3D1-IDX, ALL, term))
     * @param termIndex O índice do termo (1-based).
     * @return O total da divisão.
     */
    public long calculateTotalForTerm(int termIndex) {
        return regions.stream()
                      .mapToLong(region -> region.getSalesData().getTermValue(termIndex))
                      .sum();
    }
}

// --- Aggregate Root ---

/**
 * Agregado raiz que representa a Empresa.
 * Contém a estrutura completa de Divisões e Regiões.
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

// =================================================================================
// INFRASTRUCTURE / DATA LAYER
// =================================================================================

/**
 * Responsável por carregar os dados hardcoded do programa COBOL.
 * Simula a leitura de arquivos ou a inicialização de WORKING-STORAGE.
 * Corresponde às seções ...-HOLD e aos comandos MOVE para as tabelas.
 */
class DataLoader {

    // Origem: WS-STN-HOLD
    private static final String SIMPLE_NUM_TABLE_HOLD = "0001000020000300004000050";
    
    // Origem: WS-DTN-HOLD
    private static final String[] TWO_DIM_NUM_TABLE_HOLD = {
        "DT-A10100004000000000000000000",
        "DT-A20120004000000000000000000",
        "DT-A30150003000000000000000000",
        "DT-A40100002000000000000000000",
        "DT-A50120002000000000000000000"
    };

    // Origem: WS-DTHN-HOLD
    private static final String[] TWO_DIM_HNUM_TABLE_HOLD = {
        "DT-H10010000100001000010000000",
        "DT-H20020000000003000010000000",
        "DT-H30050000500005000050000000",
        "DT-H40025000210002300027000000",
        "DT-H50011000120001300014000000"
    };

    // Origem: WS-3D-HOLD
    private static final String[] THREE_DIM_TABLE_HOLD = {
        "3D-A1A1LB10010000100001000010000000A1LB20020000200002000020000000A1LB30030000300003000030000000A1LB40040000400004000040000000A1LB50050000500005000050000000",
        "3D-A2A2LB10010000100001000010000000A2LB20020000200002000020000000A2LB30030000300003000030000000A2LB40040000400004000040000000A2LB50050000500005000050000000",
        "3D-A3A3LB10010000100001000010000000A3LB20020000200002000020000000A3LB30030000300003000030000000A3LB40040000400004000040000000A3LB50050000500005000050000000",
        "3D-A4A4LB10010000100001000010000000A4LB20020000200002000020000000A4LB30030000300003000030000000A4LB40040000400004000040000000A4LB50050000500005000050000000",
        "3D-A5A5LB10010000100001000010000000A5LB20020000200002000020000000A5LB30030000300003000030000000A5LB40040000400004000040000000A5LB50050000500005000050000000"
    };

    public List<BigDecimal> loadSalaries() {
        return CobolDataParser.parseStringChunks(SIMPLE_NUM_TABLE_HOLD, 5)
            .stream()
            .map(s -> new BigDecimal(s))
            .toList();
    }

    public List<PayrollRecord> loadPayrollData() {
        List<PayrollRecord> records = new ArrayList<>();
        for (String line : TWO_DIM_NUM_TABLE_HOLD) {
            String id = line.substring(0, 5);
            // PIC S999v99 is 5 chars
            BigDecimal rate = CobolDataParser.parseS999v99(line.substring(5, 10));
            BigDecimal hours = CobolDataParser.parseS999v99(line.substring(10, 15));
            records.add(new PayrollRecord(id, rate, hours));
        }
        return records;
    }

    public List<BonusRecord> loadBonusData() {
        List<BonusRecord> records = new ArrayList<>();
        for (String line : TWO_DIM_HNUM_TABLE_HOLD) {
            String id = line.substring(0, 5);
            // PIC S99999 is 5 chars
            List<Integer> components = CobolDataParser.parseStringChunks(line.substring(5, 25), 5)
                .stream()
                .map(Integer::parseInt)
                .toList();
            records.add(new BonusRecord(id, components));
        }
        return records;
    }

    public Company loadCompanyStructure() {
        List<Division> divisions = new ArrayList<>();
        for (String divisionData : THREE_DIM_TABLE_HOLD) {
            String divisionId = divisionData.substring(0, 5);
            List<Region> regions = new ArrayList<>();
            
            // Each region block is 5 (id) + 25 (data) = 30 chars long
            for (int i = 0; i < 5; i++) {
                int start = 5 + (i * 30);
                String regionId = divisionData.substring(start, start + 5);
                String salesString = divisionData.substring(start + 5, start + 30);
                
                List<Integer> sales = CobolDataParser.parseStringChunks(salesString, 5)
                    .stream()
                    .map(Integer::parseInt)
                    .toList();
                
                regions.add(new Region(regionId, new SalesData(sales)));
            }
            divisions.add(new Division(divisionId, regions));
        }
        return new Company(divisions);
    }
}

/**
 * Classe utilitária para fazer o parsing de formatos de dados COBOL.
 */
class CobolDataParser {
    /**
     * Divide uma string em pedaços de tamanho fixo.
     * @param source A string de origem.
     * @param chunkSize O tamanho de cada pedaço.
     * @return Uma lista de strings.
     */
    public static List<String> parseStringChunks(String source, int chunkSize) {
        List<String> chunks = new ArrayList<>();
        for (int i = 0; i < source.length(); i += chunkSize) {
            chunks.add(source.substring(i, Math.min(source.length(), i + chunkSize)));
        }
        return chunks;
    }

    /**
     * Converte uma string no formato S999v99 para BigDecimal.
     * @param s A string de 5 caracteres.
     * @return O valor BigDecimal correspondente.
     */
    public static BigDecimal parseS999v99(String s) {
        return new BigDecimal(s).movePointLeft(2);
    }
}

// =================================================================================
// PRESENTATION LAYER
// =================================================================================

/**
 * Responsável por formatar e exibir os resultados no console.
 * Substitui os comandos DISPLAY do COBOL.
 */
class ReportPrinter {

    private final DecimalFormat moneyFormat = new DecimalFormat("#,##0.00");
    private final DecimalFormat integerFormat = new DecimalFormat("#,##0");

    public void printSalaryStats(SalaryStats stats) {
        System.out.println("\n--- Estatísticas de Salário (WS-STN-A) ---");
        System.out.println(" Max-Salary    = " + moneyFormat.format(stats.maxSalary()));
        System.out.println(" I             = " + stats.indexOfMax());
        System.out.println(" Avg-Salary    = " + moneyFormat.format(stats.averageSalary()));
        System.out.println(" Salary-Range  = " + moneyFormat.format(stats.salaryRange()));
        System.out.println(" Total-Payroll = " + moneyFormat.format(stats.totalPayroll()));
        System.out.println();
    }

    public void printPayrollReport(PayrollReport report) {
        System.out.println("--- Folha de Pagamento (WS-DTN-Table) ---");
        System.out.println("Subscript P-Varying:");
        for (ProcessedPayrollRecord record : report.processedRecords()) {
            System.out.println("      Gross Pay =: " + moneyFormat.format(record.grossPay()));
            System.out.println("      Deduction =: " + moneyFormat.format(record.deduction()));
            System.out.println("        Net Pay =: " + moneyFormat.format(record.netPay()));
        }
        System.out.println();
        System.out.println(" Sum of Rate    = " + moneyFormat.format(report.totalRate()));
        System.out.println(" Sum of Hours   = " + moneyFormat.format(report.totalHours()));
        System.out.println(" Sum of GPay    = " + moneyFormat.format(report.totalGrossPay()));
        System.out.println(" Deductions     = " + moneyFormat.format(report.totalDeductions()));
        System.out.println(" Net Payroll    = " + moneyFormat.format(report.totalNetPay()));
        System.out.println();
    }

    public void printBonusReport(BonusReport report) {
        System.out.println("--- Bônus de Funcionários (WS-DTHN-Table) ---");
        System.out.println();
        for (BonusRecord record : report.records()) {
            System.out.println("Total Emp Bonus =: " + integerFormat.format(record.calculateTotalBonus()));
        }
        System.out.println("Gross Emp Bonus =: " + integerFormat.format(report.grandTotalBonus()));
        System.out.println();
    }

    public void printRegionTotal(Region region) {
        System.out.println("Total for Region: " + region.getId() + " is " +
            integerFormat.format(region.getSalesData().getTermValue(5)));
    }


    public void printDivisionTotal(Division division, long total) {
        System.out.println("Total for Division: " + division.getId() + " is " + integerFormat.format(total));
        System.out.println();
    }

    public void printCompanyTotal(long total) {
        System.out.println();
        System.out.println("Company Total: " + integerFormat.format(total));
    }

    public void printRegionQuarterlySale(Region region, int quarter) {
        System.out.println("Region " + region.getId() + " Total for the " + quarter + "th Qtr is: " +
            integerFormat.format(region.getSalesData().getTermValue(quarter)));
    }

    public void printDivisionQuarterlyTotal(Division division, int quarter, long total) {
        System.out.println("Division " + division.getId() + " Total for " + quarter + "th Qtr is: " +
            integerFormat.format(total));
        System.out.println();
    }

    public void printCompanyQuarterlyTotal(int quarter, long total) {
        System.out.println();
        System.out.println("Company Total for " + quarter + "th Qtr is: " + integerFormat.format(total));
    }
}