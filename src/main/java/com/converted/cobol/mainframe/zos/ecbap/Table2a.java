package com.converted.cobol.mainframe.zos.ecbap;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Serviço de aplicação principal que orquestra a conversão e execução
 * da lógica do programa COBOL TABLE2A.
 * <p>
 * Este serviço coordena o carregamento de dados, o processamento de
 * regras de negócio e a geração de relatórios, seguindo um design
 * orientado a objetos e princípios de Domain-Driven Design (DDD) light.
 *
 * @see <a href="TABLE2A.cobol">TABLE2A.cobol</a>
 */
public class Table2aApplicationService {

    private final CompanyDataLoader dataLoader;
    private final SalesAnalysisService analysisService;

    /**
     * Construtor que inicializa os serviços necessários para a aplicação.
     */
    public Table2aApplicationService() {
        this.dataLoader = new CompanyDataLoader();
        this.analysisService = new SalesAnalysisService();
    }

    /**
     * Ponto de entrada para a execução da lógica de negócio.
     * Orquestra o fluxo: carregar dados, gerar relatórios.
     * Corresponde ao parágrafo `0000-Mainline` do COBOL.
     */
    public void run() {
        // Corresponde a 1000-Begin-Job e 1100-Load-Other-Tables
        Company company = dataLoader.loadCompanyData();

        // Corresponde à segunda parte do parágrafo 2000-Process
        analysisService.generateConsolidatedReport(company);

        // Corresponde à terceira parte do parágrafo 2000-Process
        analysisService.generateFourthQuarterReport(company);

        // Corresponde a 3000-End-Job
        System.out.println("3000-EOJ: ");
        System.out.println("Normally, I would have something to do here");
    }

    /**
     * Método principal (main) da aplicação.
     * Apenas instancia e executa o serviço de aplicação.
     *
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        new Table2aApplicationService().run();
    }
}

/**
 * Entidade de domínio que representa a Companhia.
 * Contém uma lista de divisões e encapsula a lógica para calcular
 * totais em nível de companhia.
 *
 * @param divisions A lista de divisões pertencentes à companhia.
 */
record Company(List<Division> divisions) {

    /**
     * Calcula o total de vendas consolidado para toda a companhia.
     * Corresponde a `COMPUTE WS-Company-Total = FUNCTION SUM(WS-3D-L3-C(ALL, ALL, 5))`
     *
     * @return O valor total das vendas.
     */
    public long calculateTotalSales() {
        return divisions.stream()
                .mapToLong(Division::calculateTotalSales)
                .sum();
    }

    /**
     * Calcula o total de vendas para um período específico (ex: 4º trimestre)
     * em toda a companhia.
     * Corresponde a `COMPUTE WS-Company-Total = FUNCTION SUM(WS-3D-L3-C(ALL, ALL, 4))`
     *
     * @param periodIndex O índice do período (0-based).
     * @return O valor total das vendas para o período.
     */
    public long calculateTotalSalesForPeriod(int periodIndex) {
        return divisions.stream()
                .mapToLong(division -> division.calculateTotalSalesForPeriod(periodIndex))
                .sum();
    }
}

/**
 * Entidade de domínio que representa uma Divisão da companhia.
 * Possui uma identificação e uma lista de regiões.
 *
 * @param id      O identificador da divisão (ex: "3D-A1").
 * @param regions A lista de regiões pertencentes à divisão.
 */
record Division(String id, List<Region> regions) {

    /**
     * Calcula o total de vendas consolidado para a divisão.
     * Corresponde a `COMPUTE WS-Division-Total = FUNCTION SUM(WS-3D-L3-C(WS-3D1-IDX, ALL, 5))`
     *
     * @return O valor total das vendas da divisão.
     */
    public long calculateTotalSales() {
        return regions.stream()
                .mapToLong(Region::calculateTotalSales)
                .sum();
    }

    /**
     * Calcula o total de vendas para um período específico (ex: 4º trimestre)
     * para a divisão.
     * Corresponde a `COMPUTE WS-Division-Total = FUNCTION SUM(WS-3D-L3-C(WS-3D1-IDX, ALL, 4))`
     *
     * @param periodIndex O índice do período (0-based).
     * @return O valor total das vendas da divisão para o período.
     */
    public long calculateTotalSalesForPeriod(int periodIndex) {
        return regions.stream()
                .mapToLong(region -> region.getSalesForPeriod(periodIndex))
                .sum();
    }
}

/**
 * Entidade de domínio que representa uma Região dentro de uma Divisão.
 * Possui uma identificação e uma lista de dados de vendas.
 *
 * @param id        O identificador da região (ex: "A1LB1").
 * @param salesData A lista de valores de vendas para a região.
 */
record Region(String id, List<Long> salesData) {

    /**
     * Calcula o total de vendas para a região.
     * Corresponde a `COMPUTE WS-3D-L3-C(..., 5) = FUNCTION SUM(WS-3D-L3-C(..., ALL))`
     *
     * @return O valor total das vendas da região.
     */
    public long calculateTotalSales() {
        return salesData.stream()
                .mapToLong(Long::longValue)
                .sum();
    }

    /**
     * Obtém o valor de vendas para um período específico.
     *
     * @param periodIndex O índice do período (0-based).
     * @return O valor de vendas para o período.
     */
    public long getSalesForPeriod(int periodIndex) {
        if (periodIndex >= 0 && periodIndex < salesData.size()) {
            return salesData.get(periodIndex);
        }
        return 0L;
    }
}

/**
 * Classe responsável por carregar e parsear os dados da companhia.
 * Esta classe isola a lógica de "I/O", que neste caso é a leitura
 * de uma estrutura de dados hardcoded, análoga ao `WS-3D-HOLD` do COBOL.
 */
class CompanyDataLoader {

    // Corresponde à seção `01 WS-3D-HOLD` no COBOL.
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
    private static final int NUM_SALES_FIGURES = 4; // Apenas os 4 primeiros são dados de entrada

    private static final int DIVISION_ID_LEN = 5;
    private static final int REGION_ID_LEN = 5;
    private static final int SALES_DATA_STR_LEN = 25;
    private static final int SALES_FIGURE_LEN = 5;

    private static final int REGION_BLOCK_LEN = REGION_ID_LEN + SALES_DATA_STR_LEN;
    private static final int DIVISION_BLOCK_LEN = DIVISION_ID_LEN + (NUM_REGIONS_PER_DIVISION * REGION_BLOCK_LEN);

    /**
     * Carrega os dados da string hardcoded e os transforma em um objeto de domínio `Company`.
     * Corresponde ao `MOVE WS-3D-HOLD TO WS-3D-Table-Setup`.
     *
     * @return Um objeto {@link Company} populado com os dados.
     */
    public Company loadCompanyData() {
        List<Division> divisions = new ArrayList<>();
        int dataCursor = 0;

        for (int i = 0; i < NUM_DIVISIONS; i++) {
            String divisionBlock = RAW_DATA.substring(dataCursor, dataCursor + DIVISION_BLOCK_LEN);
            String divisionId = divisionBlock.substring(0, DIVISION_ID_LEN);
            
            List<Region> regions = new ArrayList<>();
            int regionCursor = DIVISION_ID_LEN;

            for (int j = 0; j < NUM_REGIONS_PER_DIVISION; j++) {
                String regionBlock = divisionBlock.substring(regionCursor, regionCursor + REGION_BLOCK_LEN);
                String regionId = regionBlock.substring(0, REGION_ID_LEN);
                String salesString = regionBlock.substring(REGION_ID_LEN);

                List<Long> salesData = new ArrayList<>();
                int salesCursor = 0;
                for (int k = 0; k < NUM_SALES_FIGURES; k++) {
                    String salesFigureStr = salesString.substring(salesCursor, salesCursor + SALES_FIGURE_LEN);
                    salesData.add(Long.parseLong(salesFigureStr));
                    salesCursor += SALES_FIGURE_LEN;
                }
                
                regions.add(new Region(regionId.trim(), salesData));
                regionCursor += REGION_BLOCK_LEN;
            }
            
            divisions.add(new Division(divisionId.trim(), regions));
            dataCursor += DIVISION_BLOCK_LEN;
        }
        
        return new Company(divisions);
    }
}

/**
 * Serviço de domínio responsável por análises e geração de relatórios de vendas.
 * Contém a lógica de negócio que opera sobre o modelo de domínio (Company, Division, Region)
 * para produzir resultados específicos, como relatórios.
 */
class SalesAnalysisService {

    /**
     * Gera e exibe um relatório consolidado de totais por região, divisão e companhia.
     * Corresponde à lógica de cálculo e display da segunda parte do parágrafo `2000-Process`.
     *
     * @param company O objeto de domínio {@link Company} contendo os dados a serem processados.
     */
    public void generateConsolidatedReport(Company company) {
        System.out.println("\n--- Relatório Consolidado de Vendas ---\n");

        for (Division division : company.divisions()) {
            for (Region region : division.regions()) {
                System.out.printf("Total for Region: %s is %d%n",
                        region.id(),
                        region.calculateTotalSales());
            }
            System.out.printf("Total for Division: %s is %d%n",
                    division.id(),
                    division.calculateTotalSales());
            System.out.println();
        }

        System.out.printf("Company Total: %d%n", company.calculateTotalSales());
    }

    /**
     * Gera e exibe um relatório focado nos dados do "4º trimestre" (o 4º item de dados).
     * Corresponde à lógica de cálculo e display da terceira parte do parágrafo `2000-Process`.
     *
     * @param company O objeto de domínio {@link Company} contendo os dados a serem processados.
     */
    public void generateFourthQuarterReport(Company company) {
        final int QTR_INDEX = 3; // O 4º item está no índice 3 (0-based)

        System.out.println("\n\n\n--- Relatório de Vendas do 4º Trimestre ---\n");

        for (Division division : company.divisions()) {
            for (Region region : division.regions()) {
                System.out.printf("Region %s Total for the 4th Qtr is: %d%n",
                        region.id(),
                        region.getSalesForPeriod(QTR_INDEX));
            }
            System.out.printf("Division %s Total for 4th Qtr is: %d%n",
                    division.id(),
                    division.calculateTotalSalesForPeriod(QTR_INDEX));
            System.out.println();
        }

        System.out.printf("Company Total for 4th Qtr is: %d%n",
                company.calculateTotalSalesForPeriod(QTR_INDEX));
    }
}