package com.converted.cobol.mainframe.zos.ecbap;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * Serviço de aplicação principal que orquestra a execução do processo
 * equivalente ao programa COBOL TABLE3.
 * <p>
 * Este serviço é responsável por:
 * 1. Coordenar a inicialização dos dados (carregando as "tabelas" COBOL).
 * 2. Invocar os serviços de domínio para executar a lógica de negócio.
 * 3. Finalizar o processo.
 *
 * @see #main(String[])
 * @see #run()
 */
public class Table3ApplicationService {

    private final SalesAnalyticsService salesAnalyticsService;
    private final DataDisplayService dataDisplayService;

    /**
     * Construtor que inicializa os serviços necessários.
     * Na injeção de dependência real, estes seriam injetados.
     */
    public Table3ApplicationService() {
        this.salesAnalyticsService = new SalesAnalyticsService();
        this.dataDisplayService = new DataDisplayService();
    }

    /**
     * Ponto de entrada principal da aplicação.
     * Apenas instancia o serviço de aplicação e o executa.
     * Nenhuma lógica de negócio deve residir aqui.
     *
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        new Table3ApplicationService().run();
    }

    /**
     * Orquestra o fluxo de alto nível da aplicação, espelhando a PROCEDURE DIVISION.
     * Corresponde ao parágrafo COBOL `0000-Mainline`.
     */
    public void run() {
        // Corresponde a PERFORM 1000-Begin-Job
        beginJob();

        // Corresponde a PERFORM 2000-Process
        processData();

        // Corresponde a PERFORM 3000-End-Job
        endJob();
    }

    /**
     * Executa as tarefas de inicialização.
     * Corresponde ao parágrafo COBOL `1000-Begin-Job`.
     */
    private void beginJob() {
        System.out.println("1000-Begin-Job: Iniciando a carga das tabelas...");
        // A carga real acontece sob demanda no método processData()
        // para demonstrar a separação de responsabilidades.
        System.out.println("Inicialização concluída.");
    }

    /**
     * Executa a lógica de negócio principal.
     * Carrega os dados, invoca serviços de domínio e exibe os resultados.
     * Corresponde ao parágrafo COBOL `2000-Process`.
     */
    private void processData() {
        System.out.println("\n2000-Process: Carregando e processando dados...");

        // Carrega todas as estruturas de dados a partir das constantes
        // Corresponde a 1100-Load-Other-Tables
        var salesDivisions = CobolDataInitializer.loadSalesDivisions();
        var salaryData = CobolDataInitializer.loadSalaryDataTable();
        var headcountData = CobolDataInitializer.loadHeadcountDataTable();

        // Exibe uma amostra dos dados carregados para verificação
        dataDisplayService.displaySalesDivisions(salesDivisions);
        dataDisplayService.displaySalaryData(salaryData);
        dataDisplayService.displayHeadcountData(headcountData);

        // Executa a lógica de negócio (que estava ausente no COBOL original)
        // Aqui, demonstramos como um serviço de domínio operaria sobre os dados.
        SalesAnalyticsResult analyticsResult = salesAnalyticsService.analyzeSales(salesDivisions);

        System.out.println("\n--- Resultados da Análise de Vendas ---");
        System.out.printf("Total de Vendas da Companhia: %d%n", analyticsResult.companyTotal());
        analyticsResult.divisionTotals().forEach((divisionId, total) ->
                System.out.printf("Total para a Divisão %s: %d%n", divisionId, total)
        );
        System.out.println("-------------------------------------\n");
    }

    /**
     * Executa as tarefas de finalização.
     * Corresponde ao parágrafo COBOL `3000-End-Job`.
     */
    private void endJob() {
        System.out.println("3000-EOJ: ");
        System.out.println("Normally, I would have something to do here");
    }
}

// --- DOMAIN ENTITIES AND VALUE OBJECTS ---

/**
 * Entidade que representa uma Divisão de Vendas.
 * Uma Divisão contém múltiplas Regiões.
 * Corresponde à primeira dimensão de `WS-3D-Index-Table-Storage`.
 *
 * @param id      O identificador da divisão (ex: "3D-A1").
 * @param regions A lista de regiões pertencentes a esta divisão.
 */
record Division(String id, List<Region> regions) {
}

/**
 * Entidade que representa uma Região de Vendas, contida dentro de uma Divisão.
 * Uma Região contém uma lista de dados de vendas.
 * Corresponde à segunda dimensão de `WS-3D-Index-Table-Storage`.
 *
 * @param id        O identificador da região (ex: "A1LB1").
 * @param salesData Uma lista de valores de vendas (inteiros).
 */
record Region(String id, List<Integer> salesData) {
}

/**
 * Entidade que representa dados de salário para um determinado item.
 * Corresponde à estrutura `WS-DTN-Table-Setup`.
 *
 * @param id       O identificador do item (ex: "DT-A1").
 * @param salaries Uma lista de valores de salário.
 */
record SalaryData(String id, List<BigDecimal> salaries) {
}

/**
 * Entidade que representa dados de contagem de pessoal (headcount) para um item.
 * Corresponde à estrutura `WS-DTHN-Table-Setup`.
 *
 * @param id         O identificador do item (ex: "DT-H1").
 * @param headcounts Uma lista de contagens (inteiros).
 */
record HeadcountData(String id, List<Integer> headcounts) {
}

/**
 * Value Object para encapsular os resultados da análise de vendas.
 *
 * @param companyTotal   O total de vendas para toda a companhia.
 * @param divisionTotals Uma lista de totais por divisão.
 */
record SalesAnalyticsResult(long companyTotal, List<DivisionTotal> divisionTotals) {
}

/**
 * Value Object para representar o total de vendas de uma única divisão.
 *
 * @param divisionId O ID da divisão.
 * @param total      O total de vendas para essa divisão.
 */
record DivisionTotal(String divisionId, long total) {
}


// --- DOMAIN SERVICES ---

/**
 * Serviço de domínio responsável por encapsular a lógica de negócio
 * relacionada à análise de dados de vendas.
 */
class SalesAnalyticsService {

    /**
     * Calcula os totais de vendas por divisão e o total geral da companhia.
     * Esta é uma implementação de exemplo da lógica que estaria em `2000-Process`.
     *
     * @param divisions A lista de divisões para analisar.
     * @return Um {@link SalesAnalyticsResult} contendo os totais calculados.
     */
    public SalesAnalyticsResult analyzeSales(List<Division> divisions) {
        long companyTotal = 0;
        List<DivisionTotal> divisionTotals = new ArrayList<>();

        for (Division division : divisions) {
            long divisionTotal = 0;
            for (Region region : division.regions()) {
                // Corresponde a WS-Region-Total
                long regionTotal = region.salesData().stream()
                        .mapToLong(Integer::longValue)
                        .sum();
                divisionTotal += regionTotal;
            }
            // Corresponde a WS-Division-Total
            divisionTotals.add(new DivisionTotal(division.id(), divisionTotal));
            companyTotal += divisionTotal;
        }
        // Corresponde a WS-Company-Total
        return new SalesAnalyticsResult(companyTotal, divisionTotals);
    }
}

// --- APPLICATION SERVICES / INFRASTRUCTURE ---

/**
 * Serviço auxiliar responsável por formatar e exibir os dados carregados.
 * Isola a lógica de apresentação da lógica de negócio.
 */
class DataDisplayService {

    public void displaySalesDivisions(List<Division> divisions) {
        System.out.println("\n--- Amostra de Dados de Vendas Carregados (WS-3D-Table) ---");
        divisions.stream().limit(2).forEach(division -> {
            System.out.printf("Divisão: %s%n", division.id());
            division.regions().stream().limit(2).forEach(region ->
                    System.out.printf("  Região: %s, Vendas: %s%n", region.id(), region.salesData())
            );
        });
        System.out.println("...");
    }

    public void displaySalaryData(List<SalaryData> salaryData) {
        System.out.println("\n--- Amostra de Dados de Salário Carregados (WS-DTN-Table) ---");
        salaryData.stream().limit(2).forEach(data ->
                System.out.printf("ID: %s, Salários: %s%n", data.id(), data.salaries())
        );
        System.out.println("...");
    }

    public void displayHeadcountData(List<HeadcountData> headcountData) {
        System.out.println("\n--- Amostra de Dados de Headcount Carregados (WS-DTHN-Table) ---");
        headcountData.stream().limit(2).forEach(data ->
                System.out.printf("ID: %s, Headcounts: %s%n", data.id(), data.headcounts())
        );
        System.out.println("...");
    }
}

/**
 * Classe auxiliar para isolar a lógica de "carga" dos dados hardcoded
 * da WORKING-STORAGE SECTION do COBOL.
 * <p>
 * Esta classe atua como uma fonte de dados em memória, simulando a leitura
 * de um arquivo ou banco de dados. Corresponde ao parágrafo `1100-Load-Other-Tables`.
 */
class CobolDataInitializer {

    // Dados brutos da WORKING-STORAGE
    private static final String[] WS_3D_HOLD = {
            "3D-A1A1LB10010000100001000010000000A1LB20020000200002000020000000A1LB30030000300003000030000000A1LB40040000400004000040000000A1LB50050000500005000050000000",
            "3D-A2A2LB10010000100001000010000000A2LB20020000200002000020000000A2LB30030000300003000030000000A2LB40040000400004000040000000A2LB50050000500005000050000000",
            "3D-A3A3LB10010000100001000010000000A3LB20020000200002000020000000A3LB30030000300003000030000000A3LB40040000400004000040000000A3LB50050000500005000050000000",
            "3D-A4A4LB10010000100001000010000000A4LB20020000200002000020000000A4LB30030000300003000030000000A4LB40040000400004000040000000A4LB50050000500005000050000000",
            "3D-A5A5LB10010000100001000010000000A5LB20020000200002000020000000A5LB30030000300003000030000000A5LB40040000400004000040000000A5LB50050000500005000050000000"
    };

    private static final String[] WS_DTN_HOLD = {
            "DT-A10100004000000000000000000",
            "DT-A20120004000000000000000000",
            "DT-A30150003000000000000000000",
            "DT-A40100002000000000000000000",
            "DT-A50120002000000000000000000"
    };

    private static final String[] WS_DTHN_HOLD = {
            "DT-H10010000100001000010000000",
            "DT-H20020000000003000010000000",
            "DT-H30050000500005000050000000",
            "DT-H40025000210002300027000000",
            "DT-H50011000120001300014000000"
    };

    /**
     * Carrega os dados de vendas, convertendo a string `WS-3D-HOLD` em uma lista de objetos {@link Division}.
     *
     * @return Uma lista de entidades {@link Division} populadas.
     */
    public static List<Division> loadSalesDivisions() {
        List<Division> divisions = new ArrayList<>();
        for (String divisionData : WS_3D_HOLD) {
            CobolStringParser parser = new CobolStringParser(divisionData);
            String divisionId = parser.next(5);
            List<Region> regions = new ArrayList<>();
            for (int i = 0; i < 5; i++) { // OCCURS 5 TIMES for Region
                String regionId = parser.next(5);
                String salesString = parser.next(25);
                List<Integer> sales = CobolStringParser.split(salesString, 5)
                        .stream()
                        .map(Integer::parseInt)
                        .collect(Collectors.toList());
                regions.add(new Region(regionId, sales));
            }
            divisions.add(new Division(divisionId, regions));
        }
        return Collections.unmodifiableList(divisions);
    }

    /**
     * Carrega os dados de salário, convertendo `WS-DTN-HOLD` em uma lista de {@link SalaryData}.
     *
     * @return Uma lista de entidades {@link SalaryData} populadas.
     */
    public static List<SalaryData> loadSalaryDataTable() {
        List<SalaryData> salaryDataList = new ArrayList<>();
        for (String rowData : WS_DTN_HOLD) {
            CobolStringParser parser = new CobolStringParser(rowData);
            String id = parser.next(5);
            List<BigDecimal> salaries = new ArrayList<>();
            for (int i = 0; i < 5; i++) { // OCCURS 5 TIMES
                String salaryStr = parser.next(5); // PIC S999v99
                if (Integer.parseInt(salaryStr) != 0) {
                    BigDecimal salary = new BigDecimal(salaryStr)
                            .divide(new BigDecimal("100"), 2, RoundingMode.UNNECESSARY);
                    salaries.add(salary);
                }
            }
            salaryDataList.add(new SalaryData(id, salaries));
        }
        return Collections.unmodifiableList(salaryDataList);
    }

    /**
     * Carrega os dados de headcount, convertendo `WS-DTHN-HOLD` em uma lista de {@link HeadcountData}.
     *
     * @return Uma lista de entidades {@link HeadcountData} populadas.
     */
    public static List<HeadcountData> loadHeadcountDataTable() {
        List<HeadcountData> headcountDataList = new ArrayList<>();
        for (String rowData : WS_DTHN_HOLD) {
            CobolStringParser parser = new CobolStringParser(rowData);
            String id = parser.next(5);
            List<Integer> headcounts = new ArrayList<>();
            for (int i = 0; i < 5; i++) { // OCCURS 5 TIMES
                String headcountStr = parser.next(5); // PIC S99999
                int headcount = Integer.parseInt(headcountStr);
                if (headcount != 0) {
                    headcounts.add(headcount);
                }
            }
            headcountDataList.add(new HeadcountData(id, headcounts));
        }
        return Collections.unmodifiableList(headcountDataList);
    }
}

/**
 * Classe utilitária para facilitar o parsing de strings de formato fixo,
 * similar a como o COBOL manipula substrings.
 */
class CobolStringParser {
    private final String source;
    private int currentIndex;

    public CobolStringParser(String source) {
        this.source = source;
        this.currentIndex = 0;
    }

    /**
     * Retorna a próxima substring de um determinado tamanho e avança o cursor.
     *
     * @param length O tamanho da substring a ser extraída.
     * @return A substring extraída.
     */
    public String next(int length) {
        if (currentIndex + length > source.length()) {
            throw new IndexOutOfBoundsException("Tentativa de ler além do final da string.");
        }
        String result = source.substring(currentIndex, currentIndex + length);
        currentIndex += length;
        return result;
    }

    /**
     * Método estático para dividir uma string em pedaços de tamanho fixo.
     *
     * @param text      A string a ser dividida.
     * @param chunkSize O tamanho de cada pedaço.
     * @return Uma lista de strings.
     */
    public static List<String> split(String text, int chunkSize) {
        return IntStream.iterate(0, i -> i + chunkSize)
                .limit((text.length() + chunkSize - 1) / chunkSize)
                .mapToObj(i -> text.substring(i, Math.min(i + chunkSize, text.length())))
                .collect(Collectors.toList());
    }
}