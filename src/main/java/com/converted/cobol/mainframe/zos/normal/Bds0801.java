package com.converted.cobol.mainframe.zos.normal;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Optional;

/**
 * Serviço de aplicação principal que orquestra o processamento do arquivo de vendas da loja,
 * replicando a lógica do programa COBOL BDS0801.
 * <p>
 * Este serviço é responsável por:
 * 1. Ler os registros do arquivo de entrada.
 * 2. Processar os registros em um fluxo de quebra de controle por loja.
 * 3. Calcular o total de vendas para cada loja.
 * 4. Gerar uma linha de relatório para cada total de loja.
 *
 * @see #main(String[]) O ponto de entrada da aplicação.
 * @see #run() O método que executa a lógica de negócio principal.
 */
public class Bds0801ApplicationService {

    private static final String SHOP_FILE_PATH = "SHOPFILE"; // Caminho do arquivo de entrada

    private final ShopFileReader shopFileReader;
    private final ShopSalesReportService reportService;

    /**
     * Constrói o serviço de aplicação com suas dependências.
     *
     * @param shopFileReader Serviço para ler e parsear o arquivo de lojas.
     * @param reportService  Serviço para formatar e exibir o relatório de vendas.
     */
    public Bds0801ApplicationService(ShopFileReader shopFileReader, ShopSalesReportService reportService) {
        this.shopFileReader = shopFileReader;
        this.reportService = reportService;
    }

    /**
     * Ponto de entrada principal da aplicação.
     * Instancia e executa o serviço de aplicação.
     * Nenhuma lógica de negócio deve residir aqui.
     *
     * @param args Argumentos da linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        // Injeção de dependência manual para os serviços de infraestrutura.
        ShopFileReader reader = new ShopFileReader(SHOP_FILE_PATH);
        ShopSalesReportService reporter = new ShopSalesReportService();
        Bds0801ApplicationService app = new Bds0801ApplicationService(reader, reporter);

        app.run();
    }

    /**
     * Orquestra o fluxo de alto nível do processo, correspondendo à PROCEDURE DIVISION do COBOL.
     */
    public void run() {
        try {
            // COBOL: 1000-BOJ - Beginning of Job
            initializeProcessing();

            // COBOL: 2000-Process - Processamento principal em loop
            processAllShops();

        } catch (IOException e) {
            System.err.println("Erro fatal de I/O ao processar o arquivo: " + e.getMessage());
        } catch (InvalidFileFormatException e) {
            System.err.println("*** ERRO *** " + e.getMessage());
        } finally {
            // COBOL: 3000-EOJ - End of Job
            shutdownProcessing();
        }
    }

    /**
     * Prepara o processamento, abrindo o arquivo e validando o primeiro registro.
     * Corresponde ao parágrafo 1000-BOJ.
     *
     * @throws IOException Se ocorrer um erro ao abrir ou ler o arquivo.
     * @throws InvalidFileFormatException Se o primeiro registro não for um cabeçalho.
     */
    private void initializeProcessing() throws IOException, InvalidFileFormatException {
        shopFileReader.open();
        // Valida se o primeiro registro é um cabeçalho
        if (!shopFileReader.isNextRecordHeader()) {
            throw new InvalidFileFormatException("Primeiro registro não é um CABEÇALHO.");
        }
    }

    /**
     * Processa todas as lojas do arquivo em um loop de quebra de controle.
     * Corresponde ao parágrafo 2000-Process e ao loop UNTIL WS-Shop-File-EOF.
     *
     * @throws IOException Se ocorrer um erro de leitura durante o processamento.
     */
    private void processAllShops() throws IOException {
        Optional<ShopFileRecord> recordOpt;
        while ((recordOpt = shopFileReader.readNextRecord()).isPresent()) {
            if (recordOpt.get() instanceof ShopHeader shop) {
                // COBOL: 5010-Summarize-Country-Sales
                processSingleShop(shop);
            }
            // Se não for um cabeçalho, o loop interno de processSingleShop já o consumiu.
        }
    }

    /**
     * Processa todos os registros de venda para uma única loja.
     * Corresponde à lógica interna dos parágrafos 5010 e 5020.
     *
     * @param currentShop O cabeçalho da loja a ser processada.
     * @throws IOException Se ocorrer um erro de leitura.
     */
    private void processSingleShop(ShopHeader currentShop) throws IOException {
        // COBOL: MOVE ZEROS TO WS-Shop-Total
        BigDecimal shopTotal = BigDecimal.ZERO;

        // COBOL: PERFORM 5020-Summarize-Shop-Sales UNTIL SF-Header OR WS-Shop-File-EOF
        while (shopFileReader.isNextRecordSale()) {
            Optional<ShopFileRecord> saleRecordOpt = shopFileReader.readNextRecord();
            if (saleRecordOpt.isPresent() && saleRecordOpt.get() instanceof SaleDetail sale) {
                // COBOL: COMPUTE WS-Shop-Total = WS-Shop-Total + (SR-Qty-Sold * SR-Item-Cost)
                shopTotal = shopTotal.add(sale.calculateTotal());
            } else {
                // Fim do arquivo ou registro inesperado, quebra o loop.
                break;
            }
        }

        // COBOL: DISPLAY RPT-Shop-Sales-Total-Line
        reportService.printShopTotal(currentShop, shopTotal);
    }

    /**
     * Finaliza o processamento, fechando os recursos.
     * Corresponde ao parágrafo 3000-EOJ.
     */
    private void shutdownProcessing() {
        try {
            shopFileReader.close();
        } catch (IOException e) {
            System.err.println("Falha ao fechar o arquivo: " + e.getMessage());
        }
    }
}

/**
 * Representa um registro lido do arquivo de entrada.
 * Esta é uma interface selada, permitindo apenas implementações conhecidas,
 * mimetizando a estrutura de dados com um código de tipo (H ou S) no COBOL.
 */
sealed interface ShopFileRecord permits ShopHeader, SaleDetail {
}

/**
 * Value Object que representa um registro de cabeçalho de loja (Tipo 'H').
 * Corresponde à estrutura SH-Shop-Id e SH-Shop-Location.
 *
 * @param shopId     O identificador da loja.
 * @param location   A localização da loja.
 */
record ShopHeader(String shopId, String location) implements ShopFileRecord {
}

/**
 * Value Object que representa um registro de detalhe de venda (Tipo 'S').
 * Corresponde à estrutura SR-Item-Id, SR-Qty-Sold, e SR-Item-Cost.
 *
 * @param itemId     O identificador do item vendido.
 * @param quantity   A quantidade vendida.
 * @param itemCost   O custo unitário do item.
 */
record SaleDetail(String itemId, int quantity, BigDecimal itemCost) implements ShopFileRecord {
    /**
     * Calcula o valor total para este item de venda.
     *
     * @return O valor total (quantidade * custo).
     */
    public BigDecimal calculateTotal() {
        return itemCost.multiply(BigDecimal.valueOf(quantity));
    }
}

/**
 * Classe de infraestrutura responsável por ler e interpretar o arquivo de entrada sequencial.
 * Encapsula os detalhes de I/O e parsing, separando-os da lógica de negócio.
 * Corresponde às operações OPEN, READ e CLOSE do COBOL.
 */
class ShopFileReader {
    private final String filePath;
    private BufferedReader reader;
    private String nextLine; // Buffer para lookahead (verificar próximo tipo de registro)

    public ShopFileReader(String filePath) {
        this.filePath = filePath;
    }

    /**
     * Abre o arquivo para leitura.
     *
     * @throws IOException Se o arquivo não puder ser aberto.
     */
    public void open() throws IOException {
        this.reader = new BufferedReader(new FileReader(filePath));
        // Preenche o buffer de lookahead
        this.nextLine = reader.readLine();
    }

    /**
     * Verifica se o próximo registro a ser lido é um cabeçalho de loja.
     *
     * @return true se o próximo registro é um cabeçalho, false caso contrário.
     */
    public boolean isNextRecordHeader() {
        return nextLine != null && !nextLine.isEmpty() && nextLine.charAt(0) == 'H';
    }

    /**
     * Verifica se o próximo registro a ser lido é um detalhe de venda.
     *
     * @return true se o próximo registro é um detalhe de venda, false caso contrário.
     */
    public boolean isNextRecordSale() {
        return nextLine != null && !nextLine.isEmpty() && nextLine.charAt(0) == 'S';
    }

    /**
     * Lê e parseia o próximo registro do arquivo.
     *
     * @return Um Optional contendo o registro parseado, ou Optional.empty() se o fim do arquivo for alcançado.
     * @throws IOException Se ocorrer um erro de I/O.
     * @throws InvalidFileFormatException Se uma linha tiver um formato inválido.
     */
    public Optional<ShopFileRecord> readNextRecord() throws IOException {
        if (nextLine == null) {
            return Optional.empty();
        }

        String currentLine = this.nextLine;
        this.nextLine = reader.readLine(); // Avança para a próxima linha para o lookahead

        char recordType = currentLine.charAt(0);
        return switch (recordType) {
            case 'H' -> Optional.of(parseHeader(currentLine));
            case 'S' -> Optional.of(parseSale(currentLine));
            default -> throw new InvalidFileFormatException("Tipo de registro desconhecido: " + recordType);
        };
    }

    private ShopHeader parseHeader(String line) {
        // SF-Rec-Type-Code: X(1), SH-Shop-Id: X(5), SH-Shop-Location: X(30)
        String shopId = line.substring(1, 6).stripTrailing();
        String location = line.substring(6, 36).stripTrailing();
        return new ShopHeader(shopId, location);
    }

    private SaleDetail parseSale(String line) {
        // SF-Rec-Type-Code: X(1), SR-Item-Id: X(8), SR-Qty-Sold: 9(3), SR-Item-Cost: 999V99
        String itemId = line.substring(1, 9).stripTrailing();
        int quantity = Integer.parseInt(line.substring(9, 12));
        // PIC 999V99 (5 dígitos) é lido como uma string e convertido para BigDecimal
        BigDecimal itemCost = new BigDecimal(line.substring(12, 17))
                .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
        return new SaleDetail(itemId, quantity, itemCost);
    }

    /**
     * Fecha o leitor de arquivo.
     *
     * @throws IOException Se ocorrer um erro ao fechar o arquivo.
     */
    public void close() throws IOException {
        if (reader != null) {
            reader.close();
        }
    }
}

/**
 * Serviço de apresentação responsável por formatar e exibir a saída do relatório.
 * Encapsula a lógica de formatação, correspondendo à RPT-Shop-Sales-Total-Line.
 */
class ShopSalesReportService {
    private final NumberFormat currencyFormatter;

    public ShopSalesReportService() {
        // Formato correspondente a PIC $$$$,$$9.99
        this.currencyFormatter = new DecimalFormat("'$'#,##0.00");
    }

    /**
     * Formata e exibe a linha de total de vendas para uma loja.
     *
     * @param shop  O cabeçalho da loja.
     * @param total O total de vendas calculado para a loja.
     */
    public void printShopTotal(ShopHeader shop, BigDecimal total) {
        // COBOL: MOVE WS-Shop-Total TO RPT-Shop-Total
        String formattedTotal = currencyFormatter.format(total);

        // COBOL: DISPLAY RPT-Shop-Sales-Total-Line
        String reportLine = String.format("Total sales for shop %-5s %12s", shop.shopId(), formattedTotal);
        System.out.println(reportLine);
    }
}

/**
 * Exceção customizada para indicar problemas com o formato do arquivo de entrada.
 */
class InvalidFileFormatException extends RuntimeException {
    public InvalidFileFormatException(String message) {
        super(message);
    }
}