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

// =====================================================================================
// 1. APPLICATION SERVICE (Entry Point & Orchestrator)
// =====================================================================================

/**
 * Serviço de aplicação principal que orquestra o processo de sumarização de vendas,
 * espelhando o fluxo do programa COBOL BDS0801.
 * Responsável por coordenar a leitura de dados, a execução da lógica de negócio
 * e a geração do relatório de saída.
 *
 * COBOL Origin: 0000-Mainline paragraph.
 */
public class Bds0801ApplicationService {

    private static final String SHOP_FILE_PATH = "SHOPFILE";

    private final SalesCalculationService salesCalculationService;
    private final SalesReportFormatter salesReportFormatter;

    /**
     * Constrói o serviço de aplicação, injetando suas dependências.
     */
    public Bds0801ApplicationService() {
        this.salesCalculationService = new SalesCalculationService();
        this.salesReportFormatter = new SalesReportFormatter();
    }

    /**
     * Ponto de entrada para a execução do programa.
     * Instancia o serviço de aplicação e invoca o método run().
     *
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        new Bds0801ApplicationService().run();
    }

    /**
     * Executa o fluxo principal do processo de sumarização de vendas.
     * Corresponde à lógica sequencial da PROCEDURE DIVISION.
     */
    public void run() {
        // COBOL Origin: 1000-BOJ, 2000-Process, 3000-EOJ
        try (ShopFileReader reader = new ShopFileReader(SHOP_FILE_PATH)) {
            initialize(reader);
            processAllShops(reader);
        } catch (IOException | ParseException e) {
            System.err.println("FATAL ERROR: " + e.getMessage());
        }
        // O fechamento do arquivo (3000-EOJ) é tratado pelo try-with-resources.
    }

    /**
     * Inicializa o processo, lendo o primeiro registro e validando se é um cabeçalho.
     *
     * COBOL Origin: 1000-BOJ.
     * @param reader O leitor de arquivo a ser inicializado.
     * @throws ParseException Se o primeiro registro não for um cabeçalho válido.
     * @throws IOException Se ocorrer um erro de I/O.
     */
    private void initialize(ShopFileReader reader) throws IOException, ParseException {
        Optional<ShopFileRecord> firstRecord = reader.peekNextRecord();
        if (firstRecord.isEmpty() || !(firstRecord.get() instanceof ShopHeader)) {
            throw new ParseException("*** ERROR *** First Record not HEADER.");
        }
    }

    /**
     * Processa todos os grupos de vendas por loja até o final do arquivo.
     *
     * COBOL Origin: 2000-Process paragraph.
     * @param reader O leitor de arquivo de onde os dados são lidos.
     * @throws IOException Se ocorrer um erro de I/O.
     * @throws ParseException Se um registro tiver um formato inválido.
     */
    private void processAllShops(ShopFileReader reader) throws IOException, ParseException {
        Optional<ShopFileRecord> currentRecordOpt = reader.readNextRecord();

        // COBOL Origin: PERFORM 5010-Summarize-Country-Sales UNTIL WS-Shop-File-EOF.
        while (currentRecordOpt.isPresent()) {
            // Garante que estamos no início de um bloco de loja, que deve ser um cabeçalho.
            if (!(currentRecordOpt.get() instanceof ShopHeader currentShopHeader)) {
                throw new ParseException("Data integrity error: Expected a Shop Header record.");
            }

            // Processa todas as vendas para a loja atual.
            ShopSalesSummary summary = processSingleShop(currentShopHeader, reader);

            // Exibe o total da loja.
            String reportLine = salesReportFormatter.formatTotalLine(summary);
            System.out.println(reportLine);

            // O próximo registro (novo cabeçalho ou fim de arquivo) já foi lido e está no reader.
            currentRecordOpt = reader.peekNextRecord();
            if (currentRecordOpt.isPresent()) {
                reader.readNextRecord(); // Consome o registro que foi "peeked"
            }
        }
    }

    /**
     * Processa os registros de uma única loja, acumulando o total de vendas.
     *
     * COBOL Origin: 5010-Summarize-Country-Sales and 5020-Summarize-Shop-Sales paragraphs.
     * @param shopHeader O cabeçalho da loja a ser processada.
     * @param reader O leitor de arquivo.
     * @return Um {@link ShopSalesSummary} contendo o ID da loja e o total de vendas.
     * @throws IOException Se ocorrer um erro de I/O.
     * @throws ParseException Se um registro de venda for inválido.
     */
    private ShopSalesSummary processSingleShop(ShopHeader shopHeader, ShopFileReader reader) throws IOException, ParseException {
        List<SaleRecord> salesForCurrentShop = new ArrayList<>();

        // COBOL Origin: PERFORM 5020-Summarize-Shop-Sales UNTIL SF-Header OR WS-Shop-File-EOF.
        while (reader.peekNextRecord().isPresent() && reader.peekNextRecord().get() instanceof SaleRecord) {
            SaleRecord sale = (SaleRecord) reader.readNextRecord().get();
            salesForCurrentShop.add(sale);
        }

        BigDecimal totalSales = salesCalculationService.calculateTotalForShop(salesForCurrentShop);
        return new ShopSalesSummary(shopHeader.shopId(), totalSales);
    }
}


// =====================================================================================
// 2. DOMAIN MODEL (Entities, Value Objects)
// =====================================================================================

/**
 * Representa um registro genérico do arquivo de entrada (Shop-File).
 * Utiliza uma interface selada para modelar os diferentes tipos de registro ('H' e 'S').
 *
 * COBOL Origin: FD Shop-File.
 */
sealed interface ShopFileRecord permits ShopHeader, SaleRecord {
}

/**
 * Value Object que representa um registro de cabeçalho ('H') do arquivo.
 * Contém informações sobre a loja.
 *
 * COBOL Origin: 01 SF-Details where SF-Rec-Type-Code is "H".
 * @param shopId Identificador da loja (SH-Shop-Id).
 * @param shopLocation Localização da loja (SH-Shop-Location).
 */
record ShopHeader(String shopId, String shopLocation) implements ShopFileRecord {
}

/**
 * Value Object que representa um registro de venda ('S') do arquivo.
 * Contém os detalhes de uma transação de venda.
 *
 * COBOL Origin: 01 SF-Receipt where SF-Rec-Type-Code is "S".
 * @param itemId Identificador do item (SR-Item-Id).
 * @param quantity Quantidade vendida (SR-Qty-Sold).
 * @param itemCost Custo unitário do item (SR-Item-Cost).
 */
record SaleRecord(String itemId, int quantity, BigDecimal itemCost) implements ShopFileRecord {
}

/**
 * Value Object (ou DTO) que encapsula o resultado da sumarização de vendas para uma loja.
 * Usado para passar dados entre o serviço de domínio e a camada de apresentação.
 */
record ShopSalesSummary(String shopId, BigDecimal totalSales) {
}


// =====================================================================================
// 3. DOMAIN SERVICE (Business Logic)
// =====================================================================================

/**
 * Serviço de domínio responsável por encapsular a lógica de negócio de cálculo de vendas.
 */
class SalesCalculationService {

    /**
     * Calcula o valor total das vendas para uma lista de registros de transação.
     *
     * COBOL Origin: COMPUTE WS-Shop-Total = WS-Shop-Total + (SR-Qty-Sold * SR-Item-Cost).
     * @param sales A lista de vendas de uma loja.
     * @return O valor total como um {@link BigDecimal}.
     */
    public BigDecimal calculateTotalForShop(List<SaleRecord> sales) {
        return sales.stream()
                .map(sale -> sale.itemCost().multiply(BigDecimal.valueOf(sale.quantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}


// =====================================================================================
// 4. INFRASTRUCTURE (File I/O, Formatting, etc.)
// =====================================================================================

/**
 * Classe auxiliar responsável pela leitura e parsing do arquivo sequencial de lojas (SHOPFILE).
 * Isola completamente a lógica de acesso e interpretação de arquivos.
 */
class ShopFileReader implements AutoCloseable {

    private final BufferedReader reader;
    private String nextLine; // Buffer para implementar o padrão "read-ahead" (peek)

    /**
     * Constrói o leitor e abre o arquivo especificado.
     *
     * @param filePath O caminho para o arquivo de entrada.
     * @throws IOException Se o arquivo não puder ser aberto.
     */
    public ShopFileReader(String filePath) throws IOException {
        this.reader = new BufferedReader(new FileReader(filePath));
        this.nextLine = this.reader.readLine(); // Priming read
    }

    /**
     * Lê o próximo registro do arquivo e o converte para um objeto de domínio.
     * Avança o cursor de leitura do arquivo.
     *
     * @return Um {@link Optional} contendo o {@link ShopFileRecord} ou vazio se o fim do arquivo for alcançado.
     * @throws ParseException Se a linha lida tiver um formato inválido.
     */
    public Optional<ShopFileRecord> readNextRecord() throws ParseException {
        if (nextLine == null) {
            return Optional.empty();
        }

        String lineToProcess = nextLine;
        try {
            this.nextLine = reader.readLine(); // Read ahead for the next call
            return Optional.of(parseLine(lineToProcess));
        } catch (IOException e) {
            // Encapsula a IOException em uma RuntimeException para simplificar a interface
            throw new RuntimeException("Failed to read from file", e);
        }
    }

    /**
     * Permite "espiar" o próximo registro sem consumi-lo (avançar o cursor).
     *
     * @return Um {@link Optional} contendo o próximo {@link ShopFileRecord} ou vazio se o fim do arquivo for alcançado.
     * @throws ParseException Se a linha espiada tiver um formato inválido.
     */
    public Optional<ShopFileRecord> peekNextRecord() throws ParseException {
        if (nextLine == null) {
            return Optional.empty();
        }
        return Optional.of(parseLine(nextLine));
    }

    /**
     * Realiza o parsing de uma única linha do arquivo para o objeto de domínio correspondente.
     *
     * @param line A linha de texto a ser analisada.
     * @return Um {@link ShopFileRecord} (ShopHeader ou SaleRecord).
     * @throws ParseException Se o tipo de registro for desconhecido ou os campos forem inválidos.
     */
    private ShopFileRecord parseLine(String line) throws ParseException {
        if (line == null || line.isEmpty()) {
            throw new ParseException("Cannot parse empty or null line.");
        }

        char recordType = line.charAt(0);
        // COBOL Origin: 88 SF-Header VALUE "H", 88 SF-Sale VALUE "S".
        return switch (recordType) {
            case 'H' -> parseHeader(line);
            case 'S' -> parseSale(line);
            default -> throw new ParseException("Unknown record type: '" + recordType + "'");
        };
    }

    private ShopHeader parseHeader(String line) throws ParseException {
        // COBOL Layout: 02 SH-Shop-Id PIC X(5), 02 SH-Shop-Location PIC X(30).
        try {
            String shopId = line.substring(1, 6);
            String shopLocation = line.substring(6, 36);
            return new ShopHeader(shopId.trim(), shopLocation.trim());
        } catch (IndexOutOfBoundsException e) {
            throw new ParseException("Invalid HEADER record format: " + line, e);
        }
    }

    private SaleRecord parseSale(String line) throws ParseException {
        // COBOL Layout: 02 SR-Item-Id PIC X(8), 02 SR-Qty-Sold PIC 9(3), 02 SR-Item-Cost PIC 999V99.
        try {
            String itemId = line.substring(1, 9);
            int quantity = Integer.parseInt(line.substring(9, 12));
            // PIC 999V99 (5 chars) is parsed by inserting a decimal point.
            String costString = line.substring(12, 17);
            BigDecimal itemCost = new BigDecimal(costString).setScale(2, RoundingMode.UNNECESSARY);
            return new SaleRecord(itemId.trim(), quantity, itemCost);
        } catch (IndexOutOfBoundsException | NumberFormatException e) {
            throw new ParseException("Invalid SALE record format: " + line, e);
        }
    }

    @Override
    public void close() throws IOException {
        if (reader != null) {
            reader.close();
        }
    }
}

/**
 * Classe auxiliar responsável pela formatação das linhas do relatório de saída.
 * Isola a lógica de apresentação.
 */
class SalesReportFormatter {

    private final NumberFormat currencyFormatter;

    public SalesReportFormatter() {
        // COBOL Origin: PIC $$$$,$$9.99.
        // Usar um formatador padrão é mais robusto, mas um DecimalFormat customizado
        // pode replicar o COBOL de forma mais precisa se necessário.
        this.currencyFormatter = new DecimalFormat("$#,##0.00");
    }

    /**
     * Formata a linha de total de vendas para uma loja.
     *
     * @param summary O objeto com os dados da loja e seu total de vendas.
     * @return A string formatada pronta para exibição.
     */
    public String formatTotalLine(ShopSalesSummary summary) {
        // COBOL Origin: 01 RPT-Shop-Sales-Total-Line.
        String formattedTotal = currencyFormatter.format(summary.totalSales());
        return String.format("Total sales for shop %-5s %12s", summary.shopId(), formattedTotal);
    }
}

/**
 * Exceção customizada para erros durante o parsing do arquivo de entrada.
 */
class ParseException extends Exception {
    public ParseException(String message) {
        super(message);
    }

    public ParseException(String message, Throwable cause) {
        super(message, cause);
    }
}