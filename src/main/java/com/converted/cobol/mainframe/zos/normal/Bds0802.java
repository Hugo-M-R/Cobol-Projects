package com.converted.cobol.mainframe.zos.normal;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;

// =====================================================================================
// 1. APPLICATION SERVICE (DDD)
// =====================================================================================

/**
 * Serviço de aplicação principal para o programa COBOL BDS0802.
 * Orquestra a leitura do arquivo de vendas, o processamento dos dados de cada loja
 * e a geração do relatório de saída.
 * <p>
 * Corresponde ao parágrafo `0000-Mainline` do COBOL.
 */
public class Bds0802ApplicationService {

    private static final String SHOP_FILE_NAME = "SHOPFILE"; // Nome do arquivo de entrada
    private final ShopSalesService shopSalesService;
    private final ShopSalesReport report;

    /**
     * Constrói o serviço de aplicação, injetando suas dependências.
     */
    public Bds0802ApplicationService() {
        this.shopSalesService = new ShopSalesService();
        this.report = new ShopSalesReport();
    }

    /**
     * Ponto de entrada para a execução do programa.
     * Instancia o serviço de aplicação e invoca o método {@link #run()}.
     *
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        // Apenas instancia e executa o serviço, mantendo o main limpo.
        new Bds0802ApplicationService().run();
    }

    /**
     * Executa o fluxo principal do processo de negócio.
     * Corresponde à lógica de alto nível em `0000-Mainline` -> `2000-Process`.
     */
    public void run() {
        // Corresponde a `OPEN INPUT Shop-File` e o loop `PERFORM ... UNTIL EOF`.
        try (ShopFileReader reader = new ShopFileReader(SHOP_FILE_NAME)) {
            while (reader.hasNext()) {
                // Lê um bloco completo de dados de uma loja (Header, Sales, Footer)
                ShopDataBlock shopBlock = reader.next();

                // Processa a lógica de negócio para o bloco da loja
                ProcessResult result = shopSalesService.processShopData(shopBlock);

                // Exibe o resultado do processamento
                report.printResult(result);
            }
        } catch (IOException e) {
            System.err.println("Erro fatal de I/O ao processar o arquivo: " + e.getMessage());
        } catch (FileFormatException e) {
            System.err.println("Erro de formato no arquivo de entrada: " + e.getMessage());
        }
        // O `try-with-resources` garante o `CLOSE Shop-File` (lógica de 3000-EOJ).
    }
}

// =====================================================================================
// 2. DOMAIN SERVICE (DDD)
// =====================================================================================

/**
 * Serviço de domínio responsável por encapsular as regras de negócio
 * relacionadas ao processamento de vendas de uma loja.
 */
class ShopSalesService {

    /**
     * Processa um bloco de dados de uma loja, calculando o total de vendas e
     * o número real de registros de venda.
     * <p>
     * Corresponde à lógica principal dentro dos parágrafos `2010-Summarize-Country-Sales`
     * e `2020-Summarize-Shop-Sales`.
     *
     * @param shopBlock O bloco de dados contendo as informações da loja e suas vendas.
     * @return Um {@link ProcessResult} com o resultado do cálculo e da contagem.
     */
    public ProcessResult processShopData(ShopDataBlock shopBlock) {
        // Lógica de `MOVE ZEROS TO WS-Shop-Total` é implícita pelo uso de `reduce`.
        // Lógica de `COMPUTE WS-Shop-Total = WS-Shop-Total + (SR-Qty-Sold * SR-Item-Cost)`
        BigDecimal totalSales = shopBlock.sales().stream()
                .map(Sale::calculateTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Lógica de `VARYING WS-Actual-Count FROM 0 BY 1`
        int actualCount = shopBlock.sales().size();

        return new ProcessResult(
                shopBlock.shop(),
                totalSales,
                shopBlock.expectedSaleCount(),
                actualCount
        );
    }
}

// =====================================================================================
// 3. DOMAIN MODEL (ENTITIES, VALUE OBJECTS)
// =====================================================================================

/**
 * Entidade que representa uma loja.
 * Derivado da parte Header do registro `Shop-Details` (SF-Shop-Header).
 *
 * @param id       Corresponde a `SF-Shop-Id`.
 * @param location Corresponde a `SF-Shop-Location`.
 */
record Shop(String id, String location) {
    public Shop {
        Objects.requireNonNull(id);
        Objects.requireNonNull(location);
    }
}

/**
 * Value Object que representa uma única transação de venda.
 * Derivado do registro `Sales-Receipt` (SF-Shop-Sale).
 *
 * @param itemId   Corresponde a `SR-Item-Id`.
 * @param quantity Corresponde a `SR-Qty-Sold`.
 * @param itemCost Corresponde a `SR-Item-Cost` (PIC 999V99).
 */
record Sale(String itemId, int quantity, BigDecimal itemCost) {
    public Sale {
        Objects.requireNonNull(itemId);
        if (quantity < 0) throw new IllegalArgumentException("Quantity cannot be negative.");
        Objects.requireNonNull(itemCost);
    }

    /**
     * Calcula o valor total desta venda (quantidade * custo).
     * Corresponde a `(SR-Qty-Sold * SR-Item-Cost)`.
     *
     * @return O valor total da venda como um {@link BigDecimal}.
     */
    public BigDecimal calculateTotal() {
        return itemCost.multiply(BigDecimal.valueOf(quantity));
    }
}

/**
 * Agregado de dados que representa um bloco completo de informações para uma única loja,
 * lido sequencialmente do arquivo de entrada.
 *
 * @param shop              A loja (do registro Header 'H').
 * @param sales             A lista de vendas (dos registros Sale 'S').
 * @param expectedSaleCount A contagem de registros esperada (do registro Footer 'F').
 */
record ShopDataBlock(Shop shop, List<Sale> sales, int expectedSaleCount) {
    public ShopDataBlock {
        Objects.requireNonNull(shop);
        // Garante que a lista de vendas seja imutável.
        sales = Collections.unmodifiableList(new ArrayList<>(sales));
    }
}

/**
 * Value Object que encapsula o resultado do processamento de um {@link ShopDataBlock}.
 * Contém os totais calculados e as contagens para fins de relatório.
 *
 * @param shop          A loja processada.
 * @param totalSales    Corresponde a `WS-Shop-Total`.
 * @param expectedCount Corresponde a `SC-Rec-Count`.
 * @param actualCount   Corresponde a `WS-Actual-Count`.
 */
record ProcessResult(Shop shop, BigDecimal totalSales, int expectedCount, int actualCount) {
    /**
     * Verifica se a contagem de registros real difere da esperada.
     * Corresponde a `IF SC-Rec-Count = WS-Actual-Count`.
     *
     * @return `true` se houver uma divergência, `false` caso contrário.
     */
    public boolean isCountMismatch() {
        return expectedCount != actualCount;
    }
}


// =====================================================================================
// 4. INFRASTRUCTURE (FILE HANDLING & REPORTING)
// =====================================================================================

/**
 * Responsável por ler e interpretar o arquivo sequencial `Shop-File`.
 * Esta classe abstrai os detalhes de I/O e parsing, fornecendo blocos de dados
 * de loja (`ShopDataBlock`) prontos para serem processados.
 * <p>
 * Corresponde ao parágrafo `5000-Read-Shop-File` e à lógica de controle de leitura.
 */
class ShopFileReader implements java.util.Iterator<ShopDataBlock>, AutoCloseable {

    private final BufferedReader reader;
    private String currentLine;

    /**
     * Abre o arquivo de vendas para leitura.
     * Corresponde a `OPEN INPUT Shop-File`.
     *
     * @param fileName O nome do arquivo a ser lido.
     * @throws IOException Se ocorrer um erro ao abrir o arquivo.
     */
    public ShopFileReader(String fileName) throws IOException {
        File file = new File(fileName);
        if (!file.exists()) {
            throw new IOException("Arquivo não encontrado: " + fileName);
        }
        this.reader = new BufferedReader(new FileReader(file));
        // Realiza a primeira leitura para inicializar o processo.
        // Corresponde ao primeiro `PERFORM 5000-Read-Shop-File` em `1000-BOJ`.
        this.currentLine = reader.readLine();
    }

    @Override
    public boolean hasNext() {
        // Corresponde à verificação `AT END` ou `WS-Shop-File-EOF`.
        return this.currentLine != null;
    }

    @Override
    public ShopDataBlock next() {
        if (!hasNext()) {
            throw new NoSuchElementException("Não há mais dados no arquivo.");
        }

        // 1. Processar o registro Header ('H')
        Shop shop = RecordParser.parseHeader(currentLine)
                .orElseThrow(() -> new FileFormatException("Esperado registro de Header 'H', mas encontrado: " + currentLine));

        // 2. Processar os registros de Venda ('S')
        List<Sale> sales = new ArrayList<>();
        try {
            currentLine = reader.readLine();
            while (currentLine != null && currentLine.startsWith("S")) {
                sales.add(RecordParser.parseSale(currentLine)
                        .orElseThrow(() -> new FileFormatException("Formato inválido para registro de Venda 'S': " + currentLine)));
                currentLine = reader.readLine();
            }
        } catch (IOException e) {
            throw new RuntimeException("Erro de leitura durante o processamento de vendas.", e);
        }

        // 3. Processar o registro Footer ('F')
        if (currentLine == null) {
            throw new FileFormatException("Fim de arquivo inesperado. Esperado registro de Footer 'F' para a loja " + shop.id());
        }
        int expectedCount = RecordParser.parseFooter(currentLine)
                .orElseThrow(() -> new FileFormatException("Esperado registro de Footer 'F', mas encontrado: " + currentLine));

        // 4. Ler a próxima linha para preparar para a próxima iteração
        try {
            currentLine = reader.readLine();
        } catch (IOException e) {
            throw new RuntimeException("Erro de leitura após o footer.", e);
        }

        return new ShopDataBlock(shop, sales, expectedCount);
    }

    @Override
    public void close() throws IOException {
        // Corresponde a `CLOSE Shop-File`.
        if (reader != null) {
            reader.close();
        }
    }
}

/**
 * Classe utilitária para fazer o parsing de linhas individuais do arquivo de entrada.
 * Converte strings de formato fixo em Value Objects.
 */
class RecordParser {

    /**
     * Faz o parsing de uma linha que se espera ser um registro Header.
     * `01 Shop-Details.`
     * `   02 SF-Rec-Type            PIC X.`
     * `   02 SF-Shop-Id             PIC X(5).`
     * `   02 SF-Shop-Location       PIC X(30).`
     */
    public static java.util.Optional<Shop> parseHeader(String line) {
        if (line == null || line.length() < 36 || line.charAt(0) != 'H') {
            return java.util.Optional.empty();
        }
        try {
            String shopId = line.substring(1, 6).trim();
            String location = line.substring(6, 36).trim();
            return java.util.Optional.of(new Shop(shopId, location));
        } catch (Exception e) {
            return java.util.Optional.empty();
        }
    }

    /**
     * Faz o parsing de uma linha que se espera ser um registro de Venda.
     * `01 Sales-Receipt.`
     * `   02 SF-Rec-Type            PIC X.`
     * `   02 SR-Item-Id             PIC X(8).`
     * `   02 SR-Qty-Sold            PIC 9(3).`
     * `   02 SR-Item-Cost           PIC 999V99.`
     */
    public static java.util.Optional<Sale> parseSale(String line) {
        if (line == null || line.length() < 17 || line.charAt(0) != 'S') {
            return java.util.Optional.empty();
        }
        try {
            String itemId = line.substring(1, 9).trim();
            int quantity = Integer.parseInt(line.substring(9, 12));
            // PIC 999V99 é um número de 5 dígitos com 2 casas decimais
            long costValue = Long.parseLong(line.substring(12, 17));
            BigDecimal itemCost = BigDecimal.valueOf(costValue, 2);
            return java.util.Optional.of(new Sale(itemId, quantity, itemCost));
        } catch (Exception e) {
            return java.util.Optional.empty();
        }
    }

    /**
     * Faz o parsing de uma linha que se espera ser um registro Footer.
     * `01 Shop-Sales-Count.`
     * `   02 SF-Rec-Type            PIC X.`
     * `   02 SC-Rec-Count           PIC 9(5).`
     */
    public static java.util.Optional<Integer> parseFooter(String line) {
        if (line == null || line.length() < 6 || line.charAt(0) != 'F') {
            return java.util.Optional.empty();
        }
        try {
            int count = Integer.parseInt(line.substring(1, 6));
            return java.util.Optional.of(count);
        } catch (Exception e) {
            return java.util.Optional.empty();
        }
    }
}

/**
 * Responsável por formatar e exibir os resultados do processamento.
 * Encapsula a lógica de `DISPLAY` e a formatação dos campos de relatório.
 */
class ShopSalesReport {

    // Formato para `PIC $$$$,$$9.99`
    private final DecimalFormat currencyFormat = new DecimalFormat("$#,##0.00");

    /**
     * Exibe o resultado de um processamento, escolhendo a mensagem de sucesso ou erro.
     *
     * @param result O resultado a ser exibido.
     */
    public void printResult(ProcessResult result) {
        if (result.isCountMismatch()) {
            printErrorMessage(result);
        } else {
            printSuccessSummary(result);
        }
    }

    /**
     * Exibe a linha de relatório de sucesso.
     * Corresponde a `DISPLAY RPT-Shop-Sales-Total`.
     */
    private void printSuccessSummary(ProcessResult result) {
        // `01 RPT-Shop-Sales-Total.`
        // `   02 FILLER            PIC X(21) VALUE "Total sales for shop ".`
        // `   02 RPT-Shop-Id       PIC X(5).`
        // `   02 RPT-Shop-Total    PIC $$$$,$$9.99.`
        String formattedTotal = currencyFormat.format(result.totalSales().setScale(2, RoundingMode.HALF_UP));
        System.out.printf("Total sales for shop %-5s %10s%n", result.shop().id(), formattedTotal);
    }

    /**
     * Exibe a linha de relatório de erro.
     * Corresponde a `DISPLAY RPT-Error-Message`.
     */
    private void printErrorMessage(ProcessResult result) {
        // `01 RPT-Error-Message.`
        // `   02 FILLER                PIC X(15) VALUE "Error on Shop: ".`
        // `   02 RPT-ERR-Shop-Id       PIC X(5).`
        // `   02 FILLER                PIC X(10) VALUE " RCount = ".`
        // `   02 RPT-ERR-Rec-Count     PIC 9(5).`
        // `   02 FILLER                PIC X(10) VALUE " ACount = ".`
        // `   02 RPT-ERR-Actual-Count  PIC 9(5).`
        System.out.printf("Error on Shop: %-5s RCount = %05d ACount = %05d%n",
                result.shop().id(),
                result.expectedCount(),
                result.actualCount());
    }
}

/**
 * Exceção customizada para indicar problemas com o formato do arquivo de entrada.
 */
class FileFormatException extends RuntimeException {
    public FileFormatException(String message) {
        super(message);
    }
}