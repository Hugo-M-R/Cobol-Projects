package com.converted.cobol.mainframe.zos.ecbap;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

// =====================================================================================
// 1. APPLICATION LAYER
// =====================================================================================

/**
 * Serviço de aplicação principal que orquestra o fluxo do programa COBOL TABLE3.
 * <p>
 * Responsabilidades:
 * <ul>
 *   <li>Inicializar os serviços necessários (parsing de dados, lógica de negócio).</li>
 *   <li>Executar o fluxo de alto nível: carregar dados, processar e exibir resultados.</li>
 *   <li>Servir como o ponto de entrada da aplicação (main method).</li>
 * </ul>
 * Corresponde ao parágrafo `0000-Mainline` no COBOL.
 */
public class Table3ApplicationService {

    private final CobolDataParser dataParser;
    private final SalesAnalyticsService salesAnalyticsService;

    /**
     * Construtor que injeta as dependências necessárias.
     */
    public Table3ApplicationService() {
        this.dataParser = new CobolDataParser();
        this.salesAnalyticsService = new SalesAnalyticsService();
    }

    /**
     * Ponto de entrada para a execução da aplicação.
     *
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        new Table3ApplicationService().run();
    }

    /**
     * Orquestra o fluxo principal da aplicação, espelhando a `PROCEDURE DIVISION`.
     */
    public void run() {
        // Corresponde a PERFORM 1000-Begin-Job
        System.out.println("1000-Begin-Job: Loading data from COBOL WORKING-STORAGE...");
        List<Division> divisions = loadData();
        System.out.println("Data loaded successfully.");
        displayLoadedData(divisions);

        // Corresponde a PERFORM 2000-Process
        System.out.println("\n2000-Process: Performing analysis...");
        processData(divisions);

        // Corresponde a PERFORM 3000-End-Job
        System.out.println("\n3000-End-Job:");
        System.out.println("Normally, I would have something to do here");
    }

    /**
     * Carrega os dados, simulando o parágrafo `1100-Load-Other-Tables`.
     * A responsabilidade de parsing é delegada para uma classe específica.
     *
     * @return Uma lista de entidades de domínio `Division` populadas.
     */
    private List<Division> loadData() {
        // O programa COBOL carrega várias tabelas. Focamos na mais complexa e
        // com semântica de negócio (WS-3D-HOLD) para a lógica principal.
        return dataParser.parseDivisions();
        // Outras tabelas poderiam ser carregadas aqui, por exemplo:
        // List<FinancialDataEntry> financialData = dataParser.parseFinancialData();
        // List<StatisticalDataEntry> statisticalData = dataParser.parseStatisticalData();
    }

    /**
     * Executa a lógica de negócio principal.
     * O programa COBOL original não tem lógica em `2000-Process`, mas preparamos
     * a estrutura para onde ela iria, usando um serviço de domínio.
     *
     * @param divisions Os dados de domínio a serem processados.
     */
    private void processData(List<Division> divisions) {
        // O COBOL original não faz nada aqui. Como exemplo de design OO,
        // invocamos um serviço de domínio para realizar cálculos que seriam
        // armazenados em `WS-Company-Storage`.
        CompanySalesSummary summary = salesAnalyticsService.calculateCompanySummary(divisions);

        System.out.println("Sales Summary calculated by SalesAnalyticsService:");
        System.out.println(summary);
    }

    /**
     * Exibe os dados carregados para verificação.
     *
     * @param divisions A lista de divisões carregadas.
     */
    private void displayLoadedData(List<Division> divisions) {
        System.out.println("\n--- Loaded Division/Region Data ---");
        for (Division division : divisions) {
            System.out.printf("Division ID: %s%n", division.id());
            for (Region region : division.regions()) {
                System.out.printf("  - Region ID: %s, Sales: %s%n", region.id(), region.sales());
            }
        }
        System.out.println("------------------------------------");
    }
}


// =====================================================================================
// 2. DOMAIN LAYER
// =====================================================================================

/**
 * Entidade de domínio que representa uma Divisão da empresa.
 * Corresponde ao primeiro nível da `WS-3D-Index-Table-Storage`.
 *
 * @param id      O identificador da divisão (ex: "3D-A1"), vindo de `WS-3D-A`.
 * @param regions Uma lista de Regiões que pertencem a esta Divisão.
 */
record Division(String id, List<Region> regions) {
    public Division(String id, List<Region> regions) {
        this.id = id;
        this.regions = Collections.unmodifiableList(regions);
    }
}

/**
 * Entidade de domínio que representa uma Região dentro de uma Divisão.
 * Corresponde ao segundo nível da `WS-3D-Index-Table-Storage`.
 *
 * @param id    O identificador da região (ex: "A1LB1"), vindo de `WS-3D-L2-B`.
 * @param sales Uma lista de valores de vendas para a região, vindo de `WS-3D-L3-C`.
 */
record Region(String id, List<Integer> sales) {
    public Region(String id, List<Integer> sales) {
        this.id = id;
        this.sales = Collections.unmodifiableList(sales);
    }
}

/**
 * Value Object que encapsula os resultados dos cálculos de vendas.
 * Representa os campos de totais encontrados em `WS-Company-Storage`.
 *
 * @param totalCompanySales  Soma total das vendas da empresa (`WS-Company-Total`).
 * @param totalSalesByDivision Mapa com o total de vendas por divisão (`WS-Division-Total`).
 */
record CompanySalesSummary(long totalCompanySales, Map<String, Long> totalSalesByDivision) {
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("  - Company Total Sales: %d%n", totalCompanySales));
        sb.append("  - Totals by Division:\n");
        totalSalesByDivision.forEach((divisionId, total) ->
            sb.append(String.format("    * %s: %d%n", divisionId, total))
        );
        return sb.toString();
    }
}

/**
 * Serviço de domínio responsável por encapsular a lógica de negócio de análise de vendas.
 * <p>
 * Conterá os métodos que operam sobre as entidades de domínio (Division, Region)
 * para produzir resultados de negócio, como os totais que seriam armazenados em
 * `WS-Company-Storage`.
 */
class SalesAnalyticsService {

    /**
     * Calcula o total de vendas para a empresa e para cada divisão.
     *
     * @param divisions A lista de todas as divisões com seus dados de vendas.
     * @return Um {@link CompanySalesSummary} com os totais calculados.
     */
    public CompanySalesSummary calculateCompanySummary(List<Division> divisions) {
        long companyTotal = 0;
        // Usamos LinkedHashMap para manter a ordem de inserção, como no COBOL.
        Map<String, Long> divisionTotals = new LinkedHashMap<>();

        for (Division division : divisions) {
            // Calcula o WS-Division-Total
            long currentDivisionTotal = division.regions().stream()
                .flatMap(region -> region.sales().stream())
                .mapToLong(Integer::longValue)
                .sum();

            divisionTotals.put(division.id(), currentDivisionTotal);
            companyTotal += currentDivisionTotal;
        }

        return new CompanySalesSummary(companyTotal, divisionTotals);
    }
}


// =====================================================================================
// 3. INFRASTRUCTURE / DATA LAYER
// =====================================================================================

/**
 * Classe auxiliar responsável por parsear os dados hardcoded da WORKING-STORAGE do COBOL.
 * <p>
 * Esta classe isola a complexidade da manipulação de strings de formato fixo,
 * convertendo-as em objetos de domínio limpos. Corresponde à lógica implícita
 * de `MOVE WS-*-HOLD TO WS-*-Table-Setup`.
 */
class CobolDataParser {

    // Dados de WS-3D-HOLD concatenados em uma única string.
    private static final String RAW_3D_DATA =
        "3D-A1A1LB10010000100001000010000000A1LB20020000200002000020000000A1LB30030000300003000030000000A1LB40040000400004000040000000A1LB50050000500005000050000000" +
        "3D-A2A2LB10010000100001000010000000A2LB20020000200002000020000000A2LB30030000300003000030000000A2LB40040000400004000040000000A2LB50050000500005000050000000" +
        "3D-A3A3LB10010000100001000010000000A3LB20020000200002000020000000A3LB30030000300003000030000000A3LB40040000400004000040000000A3LB50050000500005000050000000" +
        "3D-A4A4LB10010000100001000010000000A4LB20020000200002000020000000A4LB30030000300003000030000000A4LB40040000400004000040000000A4LB50050000500005000050000000" +
        "3D-A5A5LB10010000100001000010000000A5LB20020000200002000020000000A5LB30030000300003000030000000A5LB40040000400004000040000000A5LB50050000500005000050000000";

    // Dados de WS-DTN-HOLD
    private static final String RAW_DTN_DATA =
        "DT-A10100004000000000000000000" +
        "DT-A20120004000000000000000000" +
        "DT-A30150003000000000000000000" +
        "DT-A40100002000000000000000000" +
        "DT-A50120002000000000000000000";

    // Dados de WS-DTHN-HOLD
    private static final String RAW_DTHN_DATA =
        "DT-H10010000100001000010000000" +
        "DT-H20020000000003000010000000" +
        "DT-H30050000500005000050000000" +
        "DT-H40025000210002300027000000" +
        "DT-H50011000120001300014000000";

    /**
     * Parseia a string `RAW_3D_DATA` para criar uma lista de objetos `Division`.
     *
     * @return A lista de divisões populada.
     */
    public List<Division> parseDivisions() {
        List<Division> divisions = new ArrayList<>();
        final int divisionRecordLength = 155; // 5 + 5 * (5 + 25)
        final int regionBlockLength = 30;    // 5 + 25
        final int salesFigureLength = 5;
        final int numDivisions = 5;
        final int numRegionsPerDivision = 5;
        final int numSalesPerRegion = 5;

        for (int i = 0; i < numDivisions; i++) {
            int divisionStart = i * divisionRecordLength;
            String divisionRecord = RAW_3D_DATA.substring(divisionStart, divisionStart + divisionRecordLength);

            String divisionId = divisionRecord.substring(0, 5);
            List<Region> regions = new ArrayList<>();

            for (int j = 0; j < numRegionsPerDivision; j++) {
                int regionStartInRecord = 5 + (j * regionBlockLength);
                String regionId = divisionRecord.substring(regionStartInRecord, regionStartInRecord + 5);
                String salesDataString = divisionRecord.substring(regionStartInRecord + 5, regionStartInRecord + 30);

                List<Integer> sales = new ArrayList<>();
                for (int k = 0; k < numSalesPerRegion; k++) {
                    int salesStart = k * salesFigureLength;
                    String salesString = salesDataString.substring(salesStart, salesStart + salesFigureLength);
                    sales.add(Integer.parseInt(salesString));
                }
                regions.add(new Region(regionId, sales));
            }
            divisions.add(new Division(divisionId, regions));
        }
        return divisions;
    }

    /**
     * Exemplo de parsing para a tabela `WS-Two-Dim-Num-Table-Storage`.
     * Converte os dados de `WS-DTN-HOLD` em uma lista de objetos.
     *
     * @return Lista de `FinancialDataEntry`.
     */
    public List<FinancialDataEntry> parseFinancialData() {
        List<FinancialDataEntry> entries = new ArrayList<>();
        final int recordLength = 30;
        final int valueLength = 5; // S999v99
        final int numRecords = 5;
        final int numValuesPerRecord = 5;

        for (int i = 0; i < numRecords; i++) {
            int recordStart = i * recordLength;
            String record = RAW_DTN_DATA.substring(recordStart, recordStart + recordLength);
            String id = record.substring(0, 5);
            List<BigDecimal> values = new ArrayList<>();

            for (int j = 0; j < numValuesPerRecord; j++) {
                int valueStart = 5 + (j * valueLength);
                String valueStr = record.substring(valueStart, valueStart + valueLength);
                // Converte "99999" para BigDecimal 999.99
                BigDecimal value = new BigDecimal(valueStr).setScale(2, RoundingMode.UNNECESSARY);
                values.add(value);
            }
            entries.add(new FinancialDataEntry(id, values));
        }
        return entries;
    }

    /**
     * Exemplo de parsing para a tabela `WS-Two-Dim-HNum-Table-Storage`.
     * Converte os dados de `WS-DTHN-HOLD` em uma lista de objetos.
     *
     * @return Lista de `StatisticalDataEntry`.
     */
    public List<StatisticalDataEntry> parseStatisticalData() {
        List<StatisticalDataEntry> entries = new ArrayList<>();
        final int recordLength = 30;
        final int valueLength = 5; // S99999
        final int numRecords = 5;
        final int numValuesPerRecord = 5;

        for (int i = 0; i < numRecords; i++) {
            int recordStart = i * recordLength;
            String record = RAW_DTHN_DATA.substring(recordStart, recordStart + recordLength);
            String id = record.substring(0, 5);
            List<Integer> values = new ArrayList<>();

            for (int j = 0; j < numValuesPerRecord; j++) {
                int valueStart = 5 + (j * valueLength);
                String valueStr = record.substring(valueStart, valueStart + valueLength);
                values.add(Integer.parseInt(valueStr));
            }
            entries.add(new StatisticalDataEntry(id, values));
        }
        return entries;
    }
}

/**
 * Value Object para representar uma entrada da tabela `WS-Two-Dim-Num-Table-Storage`.
 *
 * @param id     Identificador da entrada (ex: "DT-A1"), de `WS-DTN-A`.
 * @param values Lista de valores monetários, de `WS-DTN-L2-B`.
 */
record FinancialDataEntry(String id, List<BigDecimal> values) {}

/**
 * Value Object para representar uma entrada da tabela `WS-Two-Dim-HNum-Table-Storage`.
 *
 * @param id     Identificador da entrada (ex: "DT-H1"), de `WS-DTHN-A`.
 * @param values Lista de valores inteiros, de `WS-DTHN-L2-B`.
 */
record StatisticalDataEntry(String id, List<Integer> values) {}