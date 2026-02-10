package com.converted.cobol.mainframe.zos.normal;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Serviço de aplicação principal que orquestra a conversão do programa COBOL BDS0802.
 * <p>
 * Esta classe é o ponto de entrada e coordena a leitura do arquivo, o processamento
 * das vendas de cada loja e a exibição dos resultados, seguindo o fluxo do COBOL original.
 * Corresponde ao parágrafo 0000-Mainline.
 */
public class Bds0802ApplicationService {

    private final ShopSalesProcessingService processingService;
    private final ReportFormatter reportFormatter;
    private final String inputFileName;

    /**
     * Construtor que inicializa os serviços dependentes.
     */
    public Bds0802ApplicationService() {
        this.processingService = new ShopSalesProcessingService();
        this.reportFormatter = new ReportFormatter();
        // Nome do arquivo definido na cláusula ASSIGN do COBOL.
        this.inputFileName = "SHOPFILE";
    }

    /**
     * Ponto de entrada da aplicação Java.
     * Apenas instancia e executa o serviço de aplicação.
     *
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        new Bds0802ApplicationService().run();
    }

    /**
     * Executa o fluxo principal do processo de negócio.
     * Orquestra a abertura do arquivo, o processamento em lote de cada loja e o fechamento do arquivo.
     * <p>
     * - Abertura/Fechamento do arquivo corresponde a 1000-BOJ e 3000-EOJ.
     * - O loop de processamento corresponde a 2000-Process.
     */
    public void run() {
        // O try-with-resources gerencia a abertura (1000-BOJ) e o fechamento (3000-EOJ) do arquivo.
        try (ShopFileReader reader = new ShopFileReader(inputFileName)) {
            // Corresponde ao loop "PERFORM ... UNTIL WS-Shop-File-EOF" em 2000-Process.
            while (reader.hasNext()) {
                try {
                    // Lê um bloco completo de dados de uma loja (Header, Sales, Footer).
                    ShopDataBatch batch = reader.readNextShopBatch();
                    // Processa a lógica de negócio para o lote lido.
                    ProcessingResult result = processingService.processShopSales(batch);
                    // Exibe o resultado formatado.
                    reportFormatter.displayResult(result);
                } catch (InvalidFileFormatException e) {
                    System.err.println("Erro de formato de arquivo: " + e.getMessage());
                    // O programa COBOL provavelmente ABENDaria. Aqui, paramos o processamento.
                    break;
                }
            }
        } catch (FileNotFoundException e) {
            System.err.println("ERRO: Arquivo de entrada não encontrado: " + inputFileName);
        } catch (IOException e) {
            System.err.println("ERRO: Ocorreu um erro de I/O ao ler o arquivo: " + e.getMessage());
        }
    }
}

// ----------------------------------------------------------------------------------
// CAMADA DE DOMÍNIO (DOMAIN LAYER)
// ----------------------------------------------------------------------------------

/**
 * Entidade que representa uma loja.
 * Derivada da estrutura SF-Shop-Header no COBOL.
 *
 * @param id       Identificador da loja (SF-Shop-Id).
 * @param location Localização da loja (SF-Shop-Location).
 */
record Shop(String id, String location) {
}

/**
 * Value Object que representa um único registro de venda.
 * Derivado da estrutura Sales-Receipt no COBOL.
 *
 * @param itemId       Identificador do item (SR-Item-Id).
 * @param quantitySold Quantidade vendida (SR-Qty-Sold).
 * @param itemCost     Custo unitário do item (SR-Item-Cost).
 */
record SaleRecord(String itemId, int quantitySold, BigDecimal itemCost) {
}

/**
 * Agregado que agrupa todos os dados de uma única loja lidos do arquivo.
 * Representa uma unidade de trabalho para o processamento.
 *
 * @param shop                Os detalhes da loja (do registro Header).
 * @param sales               A lista de vendas (dos registros Sale).
 * @param expectedRecordCount A contagem de registros esperada (do registro Footer).
 */
record ShopDataBatch(Shop shop, List<SaleRecord> sales, int expectedRecordCount) {
}

/**
 * Value Object que encapsula o resultado do processamento de um {@link ShopDataBatch}.
 *
 * @param status              Indica se o processamento foi bem-sucedido ou houve erro.
 * @param shopId              O ID da loja processada.
 * @param totalSales          O valor total das vendas calculado.
 * @param expectedRecordCount A contagem de registros esperada do arquivo.
 * @param actualRecordCount   A contagem de registros real encontrada no arquivo.
 */
record ProcessingResult(
    ProcessingResult.Status status,
    String shopId,
    BigDecimal totalSales,
    int expectedRecordCount,
    int actualRecordCount
) {
    /**
     * Enum para representar o status do processamento.
     */
    public enum Status {
        SUCCESS,
        COUNT_MISMATCH
    }
}

/**
 * Serviço de domínio responsável pela lógica de negócio principal.
 * Encapsula as regras de cálculo e validação que estavam nos parágrafos
 * 2010-Summarize-Country-Sales e 2020-Summarize-Shop-Sales.
 */
class ShopSalesProcessingService {

    /**
     * Processa os dados de uma loja para calcular o total de vendas e validar a contagem de registros.
     *
     * @param batch O lote de dados da loja a ser processado.
     * @return Um {@link ProcessingResult} com os resultados do processamento.
     */
    public ProcessingResult processShopSales(ShopDataBatch batch) {
        // Corresponde a "MOVE ZEROS TO WS-Shop-Total"
        BigDecimal totalSales = BigDecimal.ZERO;

        // Corresponde ao loop "PERFORM 2020-Summarize-Shop-Sales"
        for (SaleRecord sale : batch.sales()) {
            // Corresponde a "COMPUTE WS-Shop-Total = WS-Shop-Total + (SR-Qty-Sold * SR-Item-Cost)"
            BigDecimal saleValue = sale.itemCost().multiply(new BigDecimal(sale.quantitySold()));
            totalSales = totalSales.add(saleValue);
        }

        // Corresponde a "VARYING WS-Actual-Count FROM 0 BY 1"
        int actualCount = batch.sales().size();

        // Corresponde ao "IF SC-Rec-Count = WS-Actual-Count"
        ProcessingResult.Status status = (actualCount == batch.expectedRecordCount())
            ? ProcessingResult.Status.SUCCESS
            : ProcessingResult.Status.COUNT_MISMATCH;

        return new ProcessingResult(
            status,
            batch.shop().id(),
            totalSales,
            batch.expectedRecordCount(),
            actualCount
        );
    }
}

// ----------------------------------------------------------------------------------
// CAMADA DE INFRAESTRUTURA (INFRASTRUCTURE LAYER)
// ----------------------------------------------------------------------------------

/**
 * Classe responsável pela leitura e parsing do arquivo de entrada (Shop-File).
 * Isola a lógica de I/O do resto da aplicação.
 * Implementa {@link AutoCloseable} para ser usado em blocos try-with-resources.
 */
class ShopFileReader implements AutoCloseable {

    private final BufferedReader reader;
    private String currentLine;

    /**
     * Construtor que abre o arquivo e realiza a primeira leitura.
     * Corresponde a "OPEN INPUT Shop-File" e a primeira "PERFORM 5000-Read-Shop-File" em 1000-BOJ.
     *
     * @param fileName O caminho para o arquivo de entrada.
     * @throws FileNotFoundException se o arquivo não for encontrado.
     * @throws IOException           se ocorrer um erro na leitura inicial.
     */
    public ShopFileReader(String fileName) throws IOException {
        try {
            this.reader = new BufferedReader(new FileReader(fileName));
            readNextLine(); // Leitura inicial
        } catch (FileNotFoundException e) {
            // Re-lança para ser tratada pelo serviço de aplicação.
            throw e;
        }
    }

    /**
     * Verifica se há mais registros no arquivo para processar.
     * Corresponde à verificação "AT END" ou "WS-Shop-File-EOF".
     *
     * @return true se houver mais linhas, false caso contrário.
     */
    public boolean hasNext() {
        return this.currentLine != null;
    }

    /**
     * Lê um lote completo de dados para uma única loja (Header, Sales, Footer).
     *
     * @return Um {@link ShopDataBatch} contendo os dados da loja.
     * @throws IOException              se ocorrer um erro de I/O.
     * @throws InvalidFileFormatException se a estrutura do arquivo for inesperada.
     */
    public ShopDataBatch readNextShopBatch() throws IOException, InvalidFileFormatException {
        if (!hasNext() || CobolRecordParser.getRecordType(currentLine) != 'H') {
            throw new InvalidFileFormatException("Esperado um registro de Header de Loja ('H'), mas não foi encontrado.");
        }

        // 1. Processa o registro Header
        Shop shop = parseHeader(currentLine);
        readNextLine();

        // 2. Processa os registros de Venda (Sale)
        List<SaleRecord> sales = new ArrayList<>();
        while (hasNext() && CobolRecordParser.getRecordType(currentLine) == 'S') {
            sales.add(parseSale(currentLine));
            readNextLine();
        }

        // 3. Processa o registro Footer
        if (!hasNext() || CobolRecordParser.getRecordType(currentLine) != 'F') {
            throw new InvalidFileFormatException("Esperado um registro de Footer de Loja ('F') para a loja " + shop.id());
        }
        int expectedCount = parseFooter(currentLine);
        readNextLine(); // Consome a linha do footer para preparar para o próximo lote.

        return new ShopDataBatch(shop, sales, expectedCount);
    }

    /**
     * Fecha o leitor de arquivo. Chamado automaticamente pelo try-with-resources.
     * Corresponde a "CLOSE Shop-File" em 3000-EOJ.
     */
    @Override
    public void close() throws IOException {
        if (reader != null) {
            reader.close();
        }
    }

    /**
     * Lê a próxima linha do arquivo.
     * Corresponde à lógica encapsulada em 5000-Read-Shop-File.
     */
    private void readNextLine() throws IOException {
        this.currentLine = reader.readLine();
    }

    private Shop parseHeader(String line) {
        // 02 SF-Shop-Id       PIC X(5).
        // 02 SF-Shop-Location PIC X(30).
        String id = CobolRecordParser.parseString(line, 1, 5);
        String location = CobolRecordParser.parseString(line, 6, 30);
        return new Shop(id, location);
    }

    private SaleRecord parseSale(String line) {
        // 02 SR-Item-Id       PIC X(8).
        // 02 SR-Qty-Sold      PIC 9(3).
        // 02 SR-Item-Cost     PIC 999V99.
        String itemId = CobolRecordParser.parseString(line, 1, 8);
        int qtySold = CobolRecordParser.parseInt(line, 9, 3);
        BigDecimal itemCost = CobolRecordParser.parseAmount(line, 12, 5, 2);
        return new SaleRecord(itemId, qtySold, itemCost);
    }

    private int parseFooter(String line) {
        // 02 SC-Rec-Count     PIC 9(5).
        return CobolRecordParser.parseInt(line, 1, 5);
    }
}

/**
 * Classe utilitária para formatar e exibir os resultados no console.
 * Encapsula a lógica de formatação contida nas estruturas RPT-* da WORKING-STORAGE.
 */
class ReportFormatter {

    private final DecimalFormat currencyFormat = new DecimalFormat("'$'#,##0.00");

    /**
     * Exibe o resultado do processamento, formatando-o como sucesso ou erro.
     *
     * @param result O resultado a ser exibido.
     */
    public void displayResult(ProcessingResult result) {
        Objects.requireNonNull(result, "O resultado não pode ser nulo.");
        switch (result.status()) {
            case SUCCESS -> displaySuccess(result);
            case COUNT_MISMATCH -> displayError(result);
        }
    }

    private void displaySuccess(ProcessingResult result) {
        // Formato de: RPT-Shop-Sales-Total
        // 02 FILLER PIC X(21) VALUE "Total sales for shop ".
        // 02 RPT-Shop-Id PIC X(5).
        // 02 RPT-Shop-Total PIC $$$$,$$9.99.
        String output = String.format("Total sales for shop %-5s %12s",
            result.shopId(),
            currencyFormat.format(result.totalSales()));
        System.out.println(output);
    }

    private void displayError(ProcessingResult result) {
        // Formato de: RPT-Error-Message
        // 02 FILLER PIC X(15) VALUE "Error on Shop: ".
        // 02 RPT-ERR-Shop-Id PIC X(5).
        // 02 FILLER PIC X(10) VALUE " RCount = ".
        // 02 RPT-ERR-Rec-Count PIC 9(5).
        // 02 FILLER PIC X(10) VALUE " ACount = ".
        // 02 RPT-ERR-Actual-Count PIC 9(5).
        String output = String.format("Error on Shop: %-5s RCount = %5d ACount = %5d",
            result.shopId(),
            result.expectedRecordCount(),
            result.actualRecordCount());
        System.out.println(output);
    }
}

/**
 * Classe utilitária para fazer o parsing de campos de tamanho fixo de uma string,
 * simulando a leitura de um registro COBOL.
 */
final class CobolRecordParser {

    private CobolRecordParser() {
        // Classe utilitária não deve ser instanciada.
    }

    public static char getRecordType(String record) {
        if (record == null || record.isEmpty()) {
            return '\0'; // Caractere nulo para indicar registro inválido
        }
        return record.charAt(0);
    }

    public static String parseString(String record, int zeroBasedStart, int length) {
        int end = zeroBasedStart + length;
        if (record == null || record.length() < end) {
            return "";
        }
        return record.substring(zeroBasedStart, end).trim();
    }

    public static int parseInt(String record, int zeroBasedStart, int length) {
        String numericStr = parseString(record, zeroBasedStart, length);
        if (numericStr.isEmpty()) {
            return 0;
        }
        try {
            return Integer.parseInt(numericStr);
        } catch (NumberFormatException e) {
            // Em um sistema real, isso poderia lançar uma exceção ou logar um erro.
            return 0;
        }
    }

    public static BigDecimal parseAmount(String record, int zeroBasedStart, int length, int decimalPlaces) {
        String amountStr = parseString(record, zeroBasedStart, length);
        if (amountStr.isEmpty()) {
            return BigDecimal.ZERO;
        }
        try {
            return new BigDecimal(amountStr).movePointLeft(decimalPlaces).setScale(decimalPlaces, RoundingMode.HALF_UP);
        } catch (NumberFormatException e) {
            return BigDecimal.ZERO;
        }
    }
}

/**
 * Exceção customizada para indicar problemas com o formato do arquivo de entrada.
 */
class InvalidFileFormatException extends Exception {
    public InvalidFileFormatException(String message) {
        super(message);
    }
}