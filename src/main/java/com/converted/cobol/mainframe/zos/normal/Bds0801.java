package com.converted.cobol.mainframe.zos.normal;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Serviço de aplicação principal que orquestra o processamento do arquivo de vendas da loja,
 * replicando a lógica do programa COBOL BDS0801.
 * <p>
 * Este serviço é o ponto de entrada e coordena a leitura do arquivo, o cálculo
 * dos totais de vendas por loja e a geração do relatório de saída.
 *
 * @see #run() O método que executa o fluxo principal.
 * @see #main(String[]) O ponto de entrada da aplicação Java.
 */
public class Bds0801ApplicationService {

    private static final String SHOP_FILE_PATH = "SHOPFILE"; // Nome do arquivo de entrada, conforme ASSIGN TO SHOPFILE

    private final ShopFileReader shopFileReader;
    private final SalesSummaryService salesSummaryService;
    private final SalesReporter salesReporter;

    /**
     * Constrói o serviço de aplicação, inicializando suas dependências.
     *
     * @param shopFileReader      Serviço para ler e parsear o arquivo de lojas.
     * @param salesSummaryService Serviço de domínio para calcular os totais de vendas.
     * @param salesReporter       Serviço para formatar e exibir o relatório de vendas.
     */
    public Bds0801ApplicationService(ShopFileReader shopFileReader, SalesSummaryService salesSummaryService, SalesReporter salesReporter) {
        this.shopFileReader = shopFileReader;
        this.salesSummaryService = salesSummaryService;
        this.salesReporter = salesReporter;
    }

    /**
     * Ponto de entrada da aplicação Java.
     * Cria uma instância do serviço de aplicação e invoca o método {@link #run()}.
     * Nenhuma lógica de negócio reside aqui.
     *
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        // Injeção de dependência manual para os componentes da aplicação.
        var reader = new ShopFileReader(SHOP_FILE_PATH);
        var summaryService = new SalesSummaryService();
        var reporter = new SalesReporter();

        var app = new Bds0801ApplicationService(reader, summaryService, reporter);
        app.run();
    }

    /**
     * Orquestra o fluxo de alto nível do programa, correspondendo à PROCEDURE DIVISION.
     * 1. Abre e lê o arquivo de entrada.
     * 2. Valida o primeiro registro (deve ser um cabeçalho).
     * 3. Processa os registros em lotes (por loja) até o final do arquivo.
     * 4. Para cada loja, calcula o total de vendas e exibe um sumário.
     * 5. Fecha o arquivo ao final do processamento.
     */
    public void run() {
        try (shopFileReader) {
            // Corresponde a 1000-BOJ: Leitura inicial e validação do cabeçalho.
            Optional<ShopFileRecord> recordOpt = shopFileReader.readNextRecord();
            if (recordOpt.isEmpty() || !(recordOpt.get() instanceof ShopHeaderRecord)) {
                System.err.println("*** ERROR *** First Record not HEADER or file is empty.");
                return;
            }

            // Corresponde a 2000-Process: Loop principal que processa cada loja.
            while (recordOpt.isPresent()) {
                // O registro atual deve ser um cabeçalho de loja.
                ShopHeaderRecord currentHeader = (ShopHeaderRecord) recordOpt.get();
                List<SaleRecord> salesForShop = new ArrayList<>();

                // Corresponde a 5010-Summarize-Country-Sales e o PERFORM interno 5020-Summarize-Shop-Sales.
                // Este loop lê todos os registros de venda ('S') até encontrar o próximo cabeçalho ('H') ou o fim do arquivo.
                while (true) {
                    recordOpt = shopFileReader.readNextRecord();
                    if (recordOpt.isEmpty() || recordOpt.get() instanceof ShopHeaderRecord) {
                        // Fim dos registros de venda para a loja atual.
                        break;
                    }
                    salesForShop.add((SaleRecord) recordOpt.get());
                }

                // Calcula o sumário para a loja processada.
                ShopSalesSummary summary = salesSummaryService.calculateSummary(currentHeader, salesForShop);

                // Exibe a linha de total, correspondendo ao 'DISPLAY RPT-Shop-Sales-Total-Line'.
                salesReporter.printSummary(summary);

                // O loop externo continuará se 'recordOpt' contiver o cabeçalho da próxima loja.
                // Se 'recordOpt' estiver vazio (EOF), o loop terminará.
            }
        } catch (IOException e) {
            // Corresponde a verificação de FILE STATUS.
            System.err.println("Error reading file '" + SHOP_FILE_PATH + "': " + e.getMessage());
        } catch (InvalidRecordFormatException e) {
            System.err.println("Error parsing file record: " + e.getMessage());
        }
        // O bloco try-with-resources garante que 3000-EOJ (CLOSE Shop-File) seja executado.
    }
}

/**
 * Serviço de domínio responsável pela lógica de negócio de cálculo de vendas.
 * Encapsula a regra de como o total de vendas de uma loja é calculado.
 * COBOL Source: Lógica dentro de 5020-Summarize-Shop-Sales (COMPUTE).
 */
class SalesSummaryService {

    /**
     * Calcula o total de vendas para uma loja com base em uma lista de registros de venda.
     *
     * @param header O cabeçalho da loja, contendo seu ID.
     * @param sales  A lista de vendas realizadas naquela loja.
     * @return Um {@link ShopSalesSummary} contendo o ID da loja e o total de vendas calculado.
     */
    public ShopSalesSummary calculateSummary(ShopHeaderRecord header, List<SaleRecord> sales) {
        // Corresponde a 'MOVE ZEROS TO WS-Shop-Total'.
        BigDecimal total = BigDecimal.ZERO;

        for (SaleRecord sale : sales) {
            // Corresponde a 'COMPUTE WS-Shop-Total = WS-Shop-Total + (SR-Qty-Sold * SR-Item-Cost)'.
            BigDecimal lineTotal = sale.itemCost().multiply(BigDecimal.valueOf(sale.quantitySold()));
            total = total.add(lineTotal);
        }
        return new ShopSalesSummary(header.shopId(), total);
    }
}

/**
 * Responsável por formatar e exibir o relatório de sumário de vendas.
 * Isola a lógica de apresentação (formatação de números e texto) do resto da aplicação.
 * COBOL Source: RPT-Shop-Sales-Total-Line e a instrução DISPLAY.
 */
class SalesReporter {

    private final DecimalFormat currencyFormatter;

    public SalesReporter() {
        // Configura o formatador para replicar o PIC $$$$,$$9.99.
        // O padrão #,##0.00 garante dois decimais e separador de milhar.
        // O prefixo e sufixo são adicionados manualmente para maior controle.
        NumberFormat nf = NumberFormat.getCurrencyInstance(Locale.US);
        this.currencyFormatter = (DecimalFormat) nf;
        this.currencyFormatter.applyPattern("#,##0.00");
    }

    /**
     * Imprime uma linha de sumário formatada para o console.
     *
     * @param summary O objeto de sumário contendo os dados a serem exibidos.
     */
    public void printSummary(ShopSalesSummary summary) {
        // Corresponde a 'MOVE WS-Shop-Total TO RPT-Shop-Total'.
        String formattedTotal = "$" + currencyFormatter.format(summary.totalSales());

        // Corresponde a 'DISPLAY RPT-Shop-Sales-Total-Line'.
        // O uso de String.format com %12s alinha o valor à direita, similar ao COBOL.
        String reportLine = String.format("Total sales for shop %-5s %12s",
            summary.shopId(),
            formattedTotal);

        System.out.println(reportLine);
    }
}

/**
 * Classe de infraestrutura responsável por ler e interpretar o arquivo de entrada (Shop-File).
 * Encapsula os detalhes de I/O e parsing de formato de arquivo fixo.
 * Implementa {@link AutoCloseable} para ser usado em blocos try-with-resources.
 */
class ShopFileReader implements AutoCloseable {

    private final BufferedReader reader;

    /**
     * Abre o arquivo especificado para leitura.
     *
     * @param filePath O caminho para o arquivo de entrada.
     * @throws IOException Se ocorrer um erro ao abrir o arquivo.
     */
    public ShopFileReader(String filePath) throws IOException {
        this.reader = new BufferedReader(new FileReader(filePath));
    }

    /**
     * Lê a próxima linha do arquivo e a converte em um objeto de domínio {@link ShopFileRecord}.
     *
     * @return Um {@link Optional} contendo o registro lido, ou vazio se o fim do arquivo for alcançado.
     * @throws IOException                  Se ocorrer um erro de I/O.
     * @throws InvalidRecordFormatException Se a linha tiver um formato inválido.
     */
    public Optional<ShopFileRecord> readNextRecord() throws IOException, InvalidRecordFormatException {
        String line = reader.readLine();
        if (line == null) {
            return Optional.empty(); // Corresponde a 'AT END'.
        }
        return Optional.of(parseLine(line));
    }

    /**
     * Analisa uma única linha do arquivo e a transforma no tipo de registro apropriado.
     *
     * @param line A linha de texto do arquivo.
     * @return Uma instância de {@link ShopHeaderRecord} ou {@link SaleRecord}.
     * @throws InvalidRecordFormatException Se o tipo de registro for desconhecido ou os dados forem malformados.
     */
    private ShopFileRecord parseLine(String line) throws InvalidRecordFormatException {
        if (line.isEmpty()) {
            throw new InvalidRecordFormatException("Record line cannot be empty.");
        }

        char recordType = line.charAt(0); // SF-Rec-Type-Code

        try {
            switch (recordType) {
                case 'H': // 88 SF-Header
                    String shopId = line.substring(1, 6).trim();      // SH-Shop-Id PIC X(5)
                    String shopLocation = line.substring(6, 36).trim(); // SH-Shop-Location PIC X(30)
                    return new ShopHeaderRecord(shopId, shopLocation);

                case 'S': // 88 SF-Sale
                    String itemId = line.substring(1, 9).trim();      // SR-Item-Id PIC X(8)
                    int qtySold = Integer.parseInt(line.substring(9, 12)); // SR-Qty-Sold PIC 9(3)
                    // SR-Item-Cost PIC 999V99 (e.g., "01234" -> 12.34)
                    BigDecimal itemCost = new BigDecimal(line.substring(12, 17))
                        .divide(new BigDecimal("100"), 2, RoundingMode.UNNECESSARY);
                    return new SaleRecord(itemId, qtySold, itemCost);

                default:
                    throw new InvalidRecordFormatException("Unknown record type: '" + recordType + "'");
            }
        } catch (NumberFormatException | IndexOutOfBoundsException e) {
            throw new InvalidRecordFormatException("Failed to parse record line: '" + line + "'", e);
        }
    }

    @Override
    public void close() throws IOException {
        if (reader != null) {
            reader.close(); // Corresponde a 'CLOSE Shop-File'.
        }
    }
}

// ----------------------------------------------------------------------------------
// Value Objects e Modelos de Dados (correspondentes a registros em DATA DIVISION)
// ----------------------------------------------------------------------------------

/**
 * Representa um registro do arquivo de loja. É uma interface selada para modelar
 * os diferentes tipos de registro (cabeçalho e venda) de forma segura.
 * COBOL Source: FD Shop-File
 */
sealed interface ShopFileRecord permits ShopHeaderRecord, SaleRecord {
}

/**
 * Value Object que representa um registro de cabeçalho de loja ('H').
 * COBOL Source: 01 SF-Details (quando SF-Rec-Type-Code é "H")
 *
 * @param shopId       ID da loja (SH-Shop-Id).
 * @param shopLocation Localização da loja (SH-Shop-Location).
 */
record ShopHeaderRecord(String shopId, String shopLocation) implements ShopFileRecord {
}

/**
 * Value Object que representa um registro de venda ('S').
 * COBOL Source: 01 SF-Receipt (quando SF-Rec-Type-Code é "S")
 *
 * @param itemId       ID do item vendido (SR-Item-Id).
 * @param quantitySold Quantidade vendida (SR-Qty-Sold).
 * @param itemCost     Custo unitário do item (SR-Item-Cost).
 */
record SaleRecord(String itemId, int quantitySold, BigDecimal itemCost) implements ShopFileRecord {
}

/**
 * Value Object (ou DTO) que representa o resultado do cálculo de vendas para uma loja.
 * COBOL Source: RPT-Shop-Sales-Total-Line e WS-Shop-Total
 *
 * @param shopId     ID da loja.
 * @param totalSales Valor total das vendas para a loja.
 */
record ShopSalesSummary(String shopId, BigDecimal totalSales) {
}

/**
 * Exceção customizada para erros durante o parsing de uma linha do arquivo de entrada.
 */
class InvalidRecordFormatException extends Exception {
    public InvalidRecordFormatException(String message) {
        super(message);
    }

    public InvalidRecordFormatException(String message, Throwable cause) {
        super(message, cause);
    }
}