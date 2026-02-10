package com.converted.cobol.mainframe.zos.ecbap;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

/**
 * Serviço de aplicação principal que orquestra o fluxo do programa COBOL TABLE3.
 * <p>
 * Este serviço é responsável por inicializar os dados, invocar a lógica de
 * negócio (que neste caso é demonstrativa) e finalizar o processo,
 * espelhando a estrutura do COBOL original (Begin-Job, Process, End-Job).
 */
public class Table3ApplicationService {

    private final StaticDataLoader dataLoader;
    private final SalesAnalyticsService salesAnalyticsService;

    /**
     * Construtor que inicializa os serviços e repositórios necessários.
     */
    public Table3ApplicationService() {
        this.dataLoader = new StaticDataLoader();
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
     * Orquestra o fluxo principal da aplicação, correspondendo ao `0000-Mainline` do COBOL.
     */
    public void run() {
        beginJob();
        process();
        endJob();
    }

    /**
     * Corresponde ao parágrafo `1000-Begin-Job`.
     * Carrega todos os dados das estruturas estáticas para objetos de domínio.
     */
    private void beginJob() {
        System.out.println("1000-Begin-Job: Carregando tabelas...");

        // Carrega e exibe os dados para demonstrar que o carregamento ocorreu.
        List<Division> divisions = dataLoader.loadSalesData();
        System.out.println("-> Dados de Vendas (Divisions/Regions) carregados: " + divisions.size() + " divisões.");

        // As outras tabelas são carregadas mas não usadas no processamento principal,
        // assim como no COBOL original. Apenas demonstramos o carregamento.
        dataLoader.loadSimpleStringTable();
        dataLoader.loadSimpleNumericTable();
        dataLoader.loadTwoDimStringTable();
        dataLoader.loadTwoDimNumericTable();
        dataLoader.loadTwoDimIntegerTable();
        dataLoader.loadThreeDimStringTable();
        System.out.println("-> Todas as tabelas auxiliares foram carregadas na memória.");
    }

    /**
     * Corresponde ao parágrafo `2000-Process`.
     * <p>
     * O programa COBOL original não possuía lógica neste parágrafo, mas definia
     * variáveis para totais. Para demonstrar um design OO robusto, implementamos
     * a lógica de cálculo de totais que estaria aqui.
     */
    private void process() {
        System.out.println("\n2000-Process: Iniciando processamento...");

        List<Division> divisions = dataLoader.loadSalesData();

        // Calcula e exibe os totais, demonstrando o uso de um serviço de domínio.
        for (Division division : divisions) {
            long divisionTotal = salesAnalyticsService.calculateDivisionTotal(division);
            System.out.printf("Total para Divisão %s: %d%n", division.id(), divisionTotal);

            for (Region region : division.regions()) {
                long regionTotal = salesAnalyticsService.calculateRegionTotal(region);
                System.out.printf("  - Total para Região %s: %d%n", region.id(), regionTotal);
            }
        }

        long companyTotal = salesAnalyticsService.calculateCompanyTotal(divisions);
        System.out.printf("%nTotal Geral da Companhia: %d%n", companyTotal);
    }

    /**
     * Corresponde ao parágrafo `3000-End-Job`.
     * Exibe uma mensagem de finalização.
     */
    private void endJob() {
        System.out.println("\n3000-EOJ: ");
        System.out.println("Normally, I would have something to do here");
    }
}

// -----------------------------------------------------------------------------
// DOMAIN MODEL (ENTITIES AND VALUE OBJECTS)
// -----------------------------------------------------------------------------

/**
 * Entidade que representa uma Divisão da empresa.
 * Contém um identificador e uma lista de Regiões.
 * Corresponde ao primeiro nível de `WS-3D-Index-Table-Storage`.
 *
 * @param id      O identificador da divisão (ex: "3D-A1").
 * @param regions A lista de regiões pertencentes a esta divisão.
 */
record Division(String id, List<Region> regions) {
}

/**
 * Entidade que representa uma Região dentro de uma Divisão.
 * Contém um identificador e os dados de vendas associados.
 * Corresponde ao segundo nível de `WS-3D-Index-Table-Storage`.
 *
 * @param id    O identificador da região (ex: "A1LB1").
 * @param sales Os valores de vendas para esta região.
 */
record Region(String id, Sales sales) {
}

/**
 * Value Object que encapsula os valores de vendas de uma Região.
 * Corresponde ao terceiro nível (`WS-3D-L3-C`) de `WS-3D-Index-Table-Storage`.
 *
 * @param monthlyValues Uma lista de valores inteiros representando as vendas.
 */
record Sales(List<Integer> monthlyValues) {
}

// --- Value Objects para as outras tabelas ---

/**
 * VO para `WS-Simple-Table-Storage`.
 */
record SimpleStringEntry(String value) {
}

/**
 * VO para `WS-Simple-Num-Table-Storage`.
 */
record SimpleNumericEntry(int value) {
}

/**
 * VO para `WS-Two-Dim-Table-Storage`.
 */
record TwoDimStringEntry(String level1Id, List<String> level2Values) {
}

/**
 * VO para `WS-Two-Dim-Num-Table-Storage`.
 */
record TwoDimNumericEntry(String level1Id, List<BigDecimal> level2Values) {
}

/**
 * VO para `WS-Two-Dim-HNum-Table-Storage`.
 */
record TwoDimIntegerEntry(String level1Id, List<Integer> level2Values) {
}

/**
 * VO para o segundo nível de `WS-Three-Dim-Table-Storage`.
 */
record ThreeDimLevel2(String level2Id, List<String> level3Values) {
}

/**
 * VO para `WS-Three-Dim-Table-Storage`.
 */
record ThreeDimStringEntry(String level1Id, List<ThreeDimLevel2> level2Entries) {
}


// -----------------------------------------------------------------------------
// DOMAIN SERVICES
// -----------------------------------------------------------------------------

/**
 * Serviço de domínio responsável por encapsular as regras de negócio
 * relacionadas à análise de dados de vendas.
 * A lógica aqui implementada corresponde ao propósito das variáveis em
 * `WS-Company-Storage` no COBOL.
 */
class SalesAnalyticsService {

    /**
     * Calcula o total de vendas para toda a empresa.
     *
     * @param divisions A lista de todas as divisões.
     * @return O total de vendas somado.
     */
    public long calculateCompanyTotal(List<Division> divisions) {
        return divisions.stream()
                .mapToLong(this::calculateDivisionTotal)
                .sum();
    }

    /**
     * Calcula o total de vendas para uma única divisão.
     *
     * @param division A divisão a ser calculada.
     * @return O total de vendas da divisão.
     */
    public long calculateDivisionTotal(Division division) {
        return division.regions().stream()
                .mapToLong(this::calculateRegionTotal)
                .sum();
    }

    /**
     * Calcula o total de vendas para uma única região.
     *
     * @param region A região a ser calculada.
     * @return O total de vendas da região.
     */
    public long calculateRegionTotal(Region region) {
        return region.sales().monthlyValues().stream()
                .mapToLong(Integer::longValue)
                .sum();
    }
}

// -----------------------------------------------------------------------------
// INFRASTRUCTURE / DATA LOADING
// -----------------------------------------------------------------------------

/**
 * Classe auxiliar responsável por carregar os dados estáticos definidos
 * nas áreas `*-HOLD` do programa COBOL.
 * <p>
 * Esta classe isola a complexidade do parsing de strings de formato fixo,
 * agindo como um repositório de dados em memória.
 */
class StaticDataLoader {

    // Corresponde a WS-ST-HOLD
    private static final String SIMPLE_TABLE_DATA = "ST-A1ST-A2ST-A3ST-A4ST-A5";

    // Corresponde a WS-STN-HOLD
    private static final String SIMPLE_NUM_TABLE_DATA = "0001000020000300004000050";

    // Corresponde a WS-DT-HOLD
    private static final List<String> TWO_DIM_TABLE_DATA = List.of(
            "DT-A1DTL11DTL12DTL13DTL14DTL15",
            "DT-A2DTL21DTL22DTL23DTL24DTL25",
            "DT-A3DTL31DTL32DTL33DTL34DTL35",
            "DT-A4DTL41DTL42DTL43DTL44DTL45",
            "DT-A5DTL51DTL52DTL53DTL54DTL55"
    );

    // Corresponde a WS-DTN-HOLD
    private static final List<String> TWO_DIM_NUM_TABLE_DATA = List.of(
            "DT-A10100004000000000000000000",
            "DT-A20120004000000000000000000",
            "DT-A30150003000000000000000000",
            "DT-A40100002000000000000000000",
            "DT-A50120002000000000000000000"
    );

    // Corresponde a WS-DTHN-HOLD
    private static final List<String> TWO_DIM_HNUM_TABLE_DATA = List.of(
            "DT-H10010000100001000010000000",
            "DT-H20020000000003000010000000",
            "DT-H30050000500005000050000000",
            "DT-H40025000210002300027000000",
            "DT-H50011000120001300014000000"
    );

    // Corresponde a WS-3D-HOLD
    private static final List<String> SALES_DATA_3D = List.of(
            "3D-A1A1LB10010000100001000010000000A1LB20020000200002000020000000A1LB30030000300003000030000000A1LB40040000400004000040000000A1LB50050000500005000050000000",
            "3D-A2A2LB10010000100001000010000000A2LB20020000200002000020000000A2LB30030000300003000030000000A2LB40040000400004000040000000A2LB50050000500005000050000000",
            "3D-A3A3LB10010000100001000010000000A3LB20020000200002000020000000A3LB30030000300003000030000000A3LB40040000400004000040000000A3LB50050000500005000050000000",
            "3D-A4A4LB10010000100001000010000000A4LB20020000200002000020000000A4LB30030000300003000030000000A4LB40040000400004000040000000A4LB50050000500005000050000000",
            "3D-A5A5LB10010000100001000010000000A5LB20020000200002000020000000A5LB30030000300003000030000000A5LB40040000400004000040000000A5LB50050000500005000050000000"
    );

    // Corresponde a WS-TT-HOLD
    private static final List<String> THREE_DIM_STRING_DATA = List.of(
            "TT-A1A1LB1B1LC1B1LC2B1LC3B1LC4B1LC5A1LB2B2LC1B2LC2B2LC3B2LC4B2LC5A1LB3B3LC1B3LC2B3LC3B3LC4B3LC5A1LB4B4LC1B4LC2B4LC3B4LC4B4LC5A1LB5B5LC1B5LC2B5LC3B5LC4B5LC5",
            "TT-A2A2LB1B1LC1B1LC2B1LC3B1LC4B1LC5A2LB2B2LC1B2LC2B2LC3B2LC4B2LC5A2LB3B3LC1B3LC2B3LC3B3LC4B3LC5A2LB4B4LC1B4LC2B4LC3B4LC4B4LC5A2LB5B5LC1B5LC2B5LC3B5LC4B5LC5",
            "TT-A3A3LB1B1LC1B1LC2B1LC3B1LC4B1LC5A3LB2B2LC1B2LC2B2LC3B2LC4B2LC5A3LB3B3LC1B3LC2B3LC3B3LC4B3LC5A3LB4B4LC1B4LC2B4LC3B4LC4B4LC5A3LB5B5LC1B5LC2B5LC3B5LC4B5LC5",
            "TT-A4A4LB1B1LC1B1LC2B1LC3B1LC4B1LC5A4LB2B2LC1B2LC2B2LC3B2LC4B2LC5A4LB3B3LC1B3LC2B3LC3B3LC4B3LC5A4LB4B4LC1B4LC2B4LC3B4LC4B4LC5A4LB5B5LC1B5LC2B5LC3B5LC4B5LC5",
            "TT-A5A5LB1B1LC1B1LC2B1LC3B1LC4B1LC5A5LB2B2LC1B2LC2B2LC3B2LC4B2LC5A5LB3B3LC1B3LC2B3LC3B3LC4B3LC5A5LB4B4LC1B4LC2B4LC3B4LC4B4LC5A5LB5B5LC1B5LC2B5LC3B5LC4B5LC5"
    );

    /**
     * Carrega os dados de vendas (Divisões e Regiões).
     * Corresponde a `MOVE WS-3D-HOLD TO WS-3D-Table-Setup`.
     */
    public List<Division> loadSalesData() {
        List<Division> divisions = new ArrayList<>();
        for (String divisionData : SALES_DATA_3D) {
            String divisionId = divisionData.substring(0, 5);
            List<Region> regions = new ArrayList<>();
            int cursor = 5;
            for (int i = 0; i < 5; i++) { // 5 regions per division
                String regionId = divisionData.substring(cursor, cursor + 5);
                cursor += 5;
                String salesValuesStr = divisionData.substring(cursor, cursor + 25);
                cursor += 25;

                List<Integer> monthlySales = new ArrayList<>();
                for (int j = 0; j < 5; j++) { // 5 sales values per region
                    String saleValue = salesValuesStr.substring(j * 5, (j + 1) * 5);
                    monthlySales.add(Integer.parseInt(saleValue));
                }
                regions.add(new Region(regionId, new Sales(monthlySales)));
            }
            divisions.add(new Division(divisionId, regions));
        }
        return divisions;
    }

    /**
     * Carrega a tabela simples de strings.
     * Corresponde a `MOVE WS-ST-HOLD TO WS-ST-Table-Setup`.
     */
    public List<SimpleStringEntry> loadSimpleStringTable() {
        return parseFixedLengthString(SIMPLE_TABLE_DATA, 5)
                .stream()
                .map(SimpleStringEntry::new)
                .toList();
    }

    /**
     * Carrega a tabela simples numérica.
     * Corresponde a `MOVE WS-STN-HOLD TO WS-STN-Table-Setup`.
     */
    public List<SimpleNumericEntry> loadSimpleNumericTable() {
        return parseFixedLengthString(SIMPLE_NUM_TABLE_DATA, 5)
                .stream()
                .map(s -> new SimpleNumericEntry(Integer.parseInt(s)))
                .toList();
    }

    /**
     * Carrega a tabela de duas dimensões de strings.
     * Corresponde a `MOVE WS-DT-HOLD TO WS-DT-Table-Setup`.
     */
    public List<TwoDimStringEntry> loadTwoDimStringTable() {
        List<TwoDimStringEntry> entries = new ArrayList<>();
        for (String row : TWO_DIM_TABLE_DATA) {
            String level1Id = row.substring(0, 5);
            List<String> level2Values = parseFixedLengthString(row.substring(5), 5);
            entries.add(new TwoDimStringEntry(level1Id, level2Values));
        }
        return entries;
    }

    /**
     * Carrega a tabela de duas dimensões numérica (S999v99).
     * Corresponde a `MOVE WS-DTN-HOLD TO WS-DTN-Table-Setup`.
     */
    public List<TwoDimNumericEntry> loadTwoDimNumericTable() {
        List<TwoDimNumericEntry> entries = new ArrayList<>();
        for (String row : TWO_DIM_NUM_TABLE_DATA) {
            String level1Id = row.substring(0, 5);
            List<BigDecimal> level2Values = parseFixedLengthString(row.substring(5), 5)
                    .stream()
                    .map(s -> new BigDecimal(s).divide(new BigDecimal("100"), 2, RoundingMode.UNNECESSARY))
                    .toList();
            entries.add(new TwoDimNumericEntry(level1Id, level2Values));
        }
        return entries;
    }

    /**
     * Carrega a tabela de duas dimensões numérica (S99999).
     * Corresponde a `MOVE WS-DTHN-HOLD TO WS-DTHN-Table-Setup`.
     */
    public List<TwoDimIntegerEntry> loadTwoDimIntegerTable() {
        List<TwoDimIntegerEntry> entries = new ArrayList<>();
        for (String row : TWO_DIM_HNUM_TABLE_DATA) {
            String level1Id = row.substring(0, 5);
            List<Integer> level2Values = parseFixedLengthString(row.substring(5), 5)
                    .stream()
                    .map(Integer::parseInt)
                    .toList();
            entries.add(new TwoDimIntegerEntry(level1Id, level2Values));
        }
        return entries;
    }

    /**
     * Carrega a tabela de três dimensões de strings.
     * Corresponde a `MOVE WS-TT-HOLD TO WS-TT-Table-Setup`.
     */
    public List<ThreeDimStringEntry> loadThreeDimStringTable() {
        List<ThreeDimStringEntry> entries = new ArrayList<>();
        for (String row : THREE_DIM_STRING_DATA) {
            String level1Id = row.substring(0, 5);
            String level2Data = row.substring(5);
            List<ThreeDimLevel2> level2Entries = new ArrayList<>();
            for (int i = 0; i < 5; i++) { // 5 L2 entries
                String l2Block = level2Data.substring(i * 30, (i + 1) * 30);
                String level2Id = l2Block.substring(0, 5);
                List<String> level3Values = parseFixedLengthString(l2Block.substring(5), 5);
                level2Entries.add(new ThreeDimLevel2(level2Id, level3Values));
            }
            entries.add(new ThreeDimStringEntry(level1Id, level2Entries));
        }
        return entries;
    }

    /**
     * Utilitário para dividir uma string em pedaços de tamanho fixo.
     */
    private List<String> parseFixedLengthString(String data, int length) {
        return IntStream.iterate(0, i -> i < data.length(), i -> i + length)
                .mapToObj(i -> data.substring(i, i + length))
                .toList();
    }
}