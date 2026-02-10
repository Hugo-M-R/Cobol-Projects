package com.converted.cobol.mainframe.zos.ecbap;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

// ############################################################################
// # 1. APPLICATION SERVICE (ENTRY POINT & ORCHESTRATION)
// ############################################################################

/**
 * Serviço de aplicação principal para o programa COBOL TABLE2A.
 * Orquestra o carregamento de dados, processamento e geração de relatórios,
 * substituindo a PROCEDURE DIVISION do COBOL.
 */
public class Table2aApplicationService {

    private final CompanyDataLoader dataLoader;
    private final ReportingService reportingService;

    /**
     * Construtor que inicializa os serviços necessários.
     */
    public Table2aApplicationService() {
        this.dataLoader = new CompanyDataLoader();
        this.reportingService = new ReportingService();
    }

    /**
     * Ponto de entrada principal da aplicação.
     * Executa o fluxo de negócio que era o `0000-Mainline` no COBOL.
     *
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        new Table2aApplicationService().run();
    }

    /**
     * Orquestra o fluxo de alto nível da aplicação.
     * 1. Carrega os dados da empresa.
     * 2. Executa o primeiro relatório de totais.
     * 3. Executa o segundo relatório focado no 4º "trimestre".
     * 4. Finaliza a execução.
     */
    public void run() {
        // Corresponde a PERFORM 1000-Begin-Job
        Company company = dataLoader.loadCompanyData();

        // Corresponde a PERFORM 2000-Process
        processReports(company);

        // Corresponde a PERFORM 3000-End-Job
        endJob();
    }

    /**
     * Executa as várias lógicas de processamento e relatório.
     *
     * @param initialCompanyState O estado inicial dos dados da empresa.
     */
    private void processReports(Company initialCompanyState) {
        // O programa COBOL executa várias análises sequenciais.
        // A primeira análise calcula e exibe os totais gerais.
        reportingService.generateAndPrintFullSummaryReport(initialCompanyState);

        System.out.println();
        System.out.println();
        System.out.println();

        // A segunda análise foca nos dados do "4º trimestre".
        // O estado da empresa não é recarregado, usando os dados já em memória.
        reportingService.generateAndPrintFourthQuarterReport(initialCompanyState);
    }

    /**
     * Exibe a mensagem de fim de job.
     * Corresponde ao parágrafo `3000-End-Job`.
     */
    private void endJob() {
        System.out.println();
        System.out.println("3000-EOJ: ");
        System.out.println("Normally, I would have something to do here");
    }
}

// ############################################################################
// # 2. DOMAIN SERVICES (BUSINESS LOGIC)
// ############################################################################

/**
 * Serviço de domínio responsável pela lógica de cálculo e geração de relatórios.
 * Encapsula a lógica que estava espalhada no parágrafo `2000-Process`.
 */
class ReportingService {

    /**
     * Gera e imprime um relatório de resumo completo, calculando totais de região e divisão.
     * Este método recria o estado inicial dos dados para garantir uma execução limpa,
     * assim como o COBOL faz com `MOVE WS-3D-HOLD TO WS-3D-Table-Setup`.
     *
     * @param pristineCompany O estado original da empresa, usado para criar uma cópia de trabalho.
     */
    public void generateAndPrintFullSummaryReport(Company pristineCompany) {
        // Cria uma cópia profunda para não modificar o estado original, simulando o `MOVE` do COBOL.
        Company company = new Company(pristineCompany);

        System.out.println("--- Relatório de Resumo Completo ---");
        System.out.println();

        // Lógica correspondente ao primeiro loop de cálculo em `2000-Process`.
        company.getDivisions().forEach(division -> {
            division.getRegions().forEach(region -> {
                long regionTotal = region.calculateAndStoreTotal();
                System.out.printf("Total for Region: %s is %d%n", region.getId(), regionTotal);
            });

            long divisionTotal = division.calculateTotalOfRegionTotals();
            System.out.printf("Total for Division: %s is %d%n", division.getId(), divisionTotal);
            System.out.println();
        });

        long companyTotal = company.calculateGrandTotalOfRegionTotals();
        System.out.println();
        System.out.printf("Company Total: %d%n", companyTotal);
    }

    /**
     * Gera e imprime um relatório focado nos dados do "4º trimestre".
     * Corresponde à segunda parte do parágrafo `2000-Process`.
     *
     * @param company O estado atual da empresa.
     */
    public void generateAndPrintFourthQuarterReport(Company company) {
        final int QUARTER_TO_ANALYZE = 4; // O COBOL foca no 4º elemento.

        System.out.println("--- Relatório do 4º Trimestre ---");
        System.out.println();

        company.getDivisions().forEach(division -> {
            division.getRegions().forEach(region -> {
                long qtrValue = region.getSalesForQuarter(QUARTER_TO_ANALYZE);
                System.out.printf("Region %s Total for the 4th Qtr is: %d%n", region.getId(), qtrValue);
            });

            long divisionQtrTotal = division.calculateTotalForQuarter(QUARTER_TO_ANALYZE);
            System.out.printf("Division %s Total for 4th Qtr is: %d%n", division.getId(), divisionQtrTotal);
            System.out.println();
        });

        long companyQtrTotal = company.calculateGrandTotalForQuarter(QUARTER_TO_ANALYZE);
        System.out.println();
        System.out.printf("Company Total for 4th Qtr is: %d%n", companyQtrTotal);
    }
}

// ############################################################################
// # 3. DATA LOADER (INFRASTRUCTURE/HELPER)
// ############################################################################

/**
 * Responsável por carregar e parsear os dados brutos da empresa.
 * Substitui a lógica de `MOVE WS-3D-HOLD TO WS-3D-Table-Setup`.
 */
class CompanyDataLoader {

    // Dados brutos hardcoded, equivalentes a `WS-3D-HOLD`.
    private static final String RAW_DATA =
            "3D-A1" + "A1LB1" + "0010000100001000010000000" +
                    "A1LB2" + "0020000200002000020000000" +
                    "A1LB3" + "0030000300003000030000000" +
                    "A1LB4" + "0040000400004000040000000" +
                    "A1LB5" + "0050000500005000050000000" +
            "3D-A2" + "A2LB1" + "0010000100001000010000000" +
                    "A2LB2" + "0020000200002000020000000" +
                    "A2LB3" + "0030000300003000030000000" +
                    "A2LB4" + "0040000400004000040000000" +
                    "A2LB5" + "0050000500005000050000000" +
            "3D-A3" + "A3LB1" + "0010000100001000010000000" +
                    "A3LB2" + "0020000200002000020000000" +
                    "A3LB3" + "0030000300003000030000000" +
                    "A3LB4" + "0040000400004000040000000" +
                    "A3LB5" + "0050000500005000050000000" +
            "3D-A4" + "A4LB1" + "0010000100001000010000000" +
                    "A4LB2" + "0020000200002000020000000" +
                    "A4LB3" + "0030000300003000030000000" +
                    "A4LB4" + "0040000400004000040000000" +
                    "A4LB5" + "0050000500005000050000000" +
            "3D-A5" + "A5LB1" + "0010000100001000010000000" +
                    "A5LB2" + "0020000200002000020000000" +
                    "A5LB3" + "0030000300003000030000000" +
                    "A5LB4" + "0040000400004000040000000" +
                    "A5LB5" + "0050000500005000050000000";

    private static final int NUM_DIVISIONS = 5;
    private static final int NUM_REGIONS_PER_DIVISION = 5;
    private static final int NUM_SALES_ENTRIES = 5;

    private static final int DIVISION_ID_LEN = 5;
    private static final int REGION_ID_LEN = 5;
    private static final int SALES_VALUE_LEN = 5;
    private static final int SALES_BLOCK_LEN = SALES_VALUE_LEN * NUM_SALES_ENTRIES; // 25
    private static final int REGION_BLOCK_LEN = REGION_ID_LEN + SALES_BLOCK_LEN; // 30
    private static final int DIVISION_BLOCK_LEN = DIVISION_ID_LEN + (REGION_BLOCK_LEN * NUM_REGIONS_PER_DIVISION); // 155

    /**
     * Carrega os dados da empresa a partir da string de dados brutos.
     *
     * @return Um objeto {@link Company} populado com os dados.
     */
    public Company loadCompanyData() {
        List<Division> divisions = new ArrayList<>();
        int cursor = 0;

        for (int i = 0; i < NUM_DIVISIONS; i++) {
            String divisionId = RAW_DATA.substring(cursor, cursor + DIVISION_ID_LEN);
            cursor += DIVISION_ID_LEN;

            List<Region> regions = new ArrayList<>();
            for (int j = 0; j < NUM_REGIONS_PER_DIVISION; j++) {
                String regionId = RAW_DATA.substring(cursor, cursor + REGION_ID_LEN);
                cursor += REGION_ID_LEN;

                String salesBlock = RAW_DATA.substring(cursor, cursor + SALES_BLOCK_LEN);
                cursor += SALES_BLOCK_LEN;

                List<Long> salesData = parseSalesBlock(salesBlock);
                regions.add(new Region(regionId, salesData));
            }
            divisions.add(new Division(divisionId, regions));
        }
        return new Company(divisions);
    }

    /**
     * Converte um bloco de string de 25 caracteres em uma lista de 5 valores numéricos.
     *
     * @param salesBlock A string contendo os dados de vendas concatenados.
     * @return Uma lista de {@link Long} com os valores de vendas.
     */
    private List<Long> parseSalesBlock(String salesBlock) {
        List<Long> sales = new ArrayList<>();
        for (int k = 0; k < salesBlock.length(); k += SALES_VALUE_LEN) {
            String valueStr = salesBlock.substring(k, k + SALES_VALUE_LEN);
            sales.add(Long.parseLong(valueStr));
        }
        return sales;
    }
}

// ############################################################################
// # 4. DOMAIN ENTITIES (THE MODEL)
// ############################################################################

/**
 * Entidade que representa a Empresa. É o agregado raiz.
 * Contém uma coleção de Divisões.
 */
class Company {
    private final List<Division> divisions;

    public Company(List<Division> divisions) {
        this.divisions = List.copyOf(divisions);
    }

    /**
     * Construtor de cópia para criar um estado de trabalho imutável.
     * @param other A instância original a ser copiada.
     */
    public Company(Company other) {
        this.divisions = other.divisions.stream()
                .map(Division::new) // Chama o construtor de cópia de Division
                .collect(Collectors.toList());
    }

    public List<Division> getDivisions() {
        return divisions;
    }

    /**
     * Calcula o total geral da empresa somando os totais de cada região.
     * Corresponde a `COMPUTE WS-Company-Total = FUNCTION SUM(WS-3D-L3-C(ALL, ALL, 5))`.
     *
     * @return O total geral.
     */
    public long calculateGrandTotalOfRegionTotals() {
        return divisions.stream()
                .mapToLong(Division::calculateTotalOfRegionTotals)
                .sum();
    }

    /**
     * Calcula o total geral da empresa para um "trimestre" específico.
     * Corresponde a `COMPUTE WS-Company-Total = FUNCTION SUM(WS-3D-L3-C(ALL, ALL, 4))`.
     *
     * @param quarter O índice do trimestre (1-based).
     * @return O total para o trimestre especificado.
     */
    public long calculateGrandTotalForQuarter(int quarter) {
        return divisions.stream()
                .mapToLong(division -> division.calculateTotalForQuarter(quarter))
                .sum();
    }
}

/**
 * Entidade que representa uma Divisão da empresa.
 * Contém um ID e uma coleção de Regiões.
 */
class Division {
    private final String id;
    private final List<Region> regions;

    public Division(String id, List<Region> regions) {
        this.id = id;
        this.regions = List.copyOf(regions);
    }

    /**
     * Construtor de cópia.
     * @param other A instância original a ser copiada.
     */
    public Division(Division other) {
        this.id = other.id;
        this.regions = other.regions.stream()
                .map(Region::new) // Chama o construtor de cópia de Region
                .collect(Collectors.toList());
    }

    public String getId() {
        return id;
    }

    public List<Region> getRegions() {
        return regions;
    }

    /**
     * Calcula o total da divisão somando os totais de cada uma de suas regiões.
     * O total da região está armazenado no 5º elemento (índice 4).
     * Corresponde a `COMPUTE WS-Division-Total = FUNCTION SUM(WS-3D-L3-C(WS-3D1-IDX, ALL, 5))`.
     *
     * @return O total da divisão.
     */
    public long calculateTotalOfRegionTotals() {
        // O 5º elemento (índice 4) contém o total da região.
        final int TOTAL_INDEX = 4;
        return regions.stream()
                .mapToLong(region -> region.getSalesData().get(TOTAL_INDEX))
                .sum();
    }

    /**
     * Calcula o total da divisão para um "trimestre" específico.
     * Corresponde a `COMPUTE WS-Division-Total = FUNCTION SUM(WS-3D-L3-C(WS-3D1-IDX, ALL, 4))`.
     *
     * @param quarter O índice do trimestre (1-based).
     * @return O total da divisão para o trimestre.
     */
    public long calculateTotalForQuarter(int quarter) {
        return regions.stream()
                .mapToLong(region -> region.getSalesForQuarter(quarter))
                .sum();
    }
}

/**
 * Entidade que representa uma Região dentro de uma Divisão.
 * Contém um ID e uma lista de dados de vendas.
 */
class Region {
    private final String id;
    private final List<Long> salesData; // Lista mutável para permitir o cálculo do total

    public Region(String id, List<Long> salesData) {
        this.id = id;
        // Usa ArrayList para permitir a modificação (adicionar o total)
        this.salesData = new ArrayList<>(salesData);
    }

    /**
     * Construtor de cópia.
     * @param other A instância original a ser copiada.
     */
    public Region(Region other) {
        this.id = other.id;
        this.salesData = new ArrayList<>(other.salesData);
    }

    public String getId() {
        return id;
    }

    public List<Long> getSalesData() {
        return salesData;
    }

    /**
     * Calcula a soma dos 4 primeiros valores de vendas e armazena o resultado
     * na 5ª posição da lista, como no programa COBOL.
     * Corresponde a `COMPUTE WS-3D-L3-C(..., 5) = FUNCTION SUM(WS-3D-L3-C(..., ALL))`.
     *
     * @return O total calculado.
     */
    public long calculateAndStoreTotal() {
        // O COBOL usa SUM(ALL), mas o 5º elemento é zero, então na prática soma os 4 primeiros.
        long total = salesData.stream().limit(4).mapToLong(Long::longValue).sum();

        // Garante que a lista tenha tamanho 5 e atualiza o total.
        if (salesData.size() > 4) {
            salesData.set(4, total);
        } else {
            // Preenche com zeros se necessário e adiciona o total
            while (salesData.size() < 4) {
                salesData.add(0L);
            }
            salesData.add(total);
        }
        return total;
    }

    /**
     * Obtém o valor de vendas para um "trimestre" específico.
     *
     * @param quarter O índice do trimestre (1-based).
     * @return O valor de vendas.
     */
    public long getSalesForQuarter(int quarter) {
        if (quarter < 1 || quarter > salesData.size()) {
            throw new IllegalArgumentException("Índice de trimestre inválido: " + quarter);
        }
        // Converte de 1-based (COBOL) para 0-based (Java).
        return salesData.get(quarter - 1);
    }
}