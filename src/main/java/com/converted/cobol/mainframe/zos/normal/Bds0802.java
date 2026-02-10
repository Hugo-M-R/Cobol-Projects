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
import java.util.Optional;

// =====================================================================================
// 1. APPLICATION LAYER
// =====================================================================================

/**
 * Serviço de aplicação principal que orquestra o fluxo do programa COBOL BDS0802.
 * Responsável por coordenar a leitura do arquivo, o processamento dos dados
 * e a geração do relatório de saída.
 * Corresponde ao parágrafo 0000-Mainline do COBOL.
 */
public class Bds0802ApplicationService {

    private static final String SHOP_FILE_NAME = "SHOPFILE"; // Nome do arquivo de entrada
    private final ShopProcessingService shopProcessingService;
    private final ReportGenerator reportGenerator;

    /**
     * Construtor que inicializa os serviços necessários.
     */
    public Bds0802ApplicationService() {
        this.shopProcessingService = new ShopProcessingService();
        this.reportGenerator = new ReportGenerator();
    }

    /**
     * Ponto de entrada para a execução da lógica de negócio.
     * Orquestra a abertura, processamento e fechamento dos recursos.
     */
    public void run() {
        // Corresponde a 1000-BOJ (início), 2000-Process e 3000-EOJ (fim)
        System.out.println("Iniciando processamento do arquivo de vendas...");

        try (ShopFileParser parser = new ShopFileParser(SHOP_FILE_NAME)) {
            // Corresponde ao loop em 2000-Process
            while (parser.hasNext()) {
                ShopDataBlock shopBlock = parser.next();
                // Corresponde a 2010-Summarize-Country-Sales
                ShopProcessingResult result = shopProcessingService.processShopSales(shopBlock);
                reportGenerator.printReportLine(result);
            }
        } catch (FileNotFoundException e) {
            System.err.println("Erro: Arquivo de entrada não encontrado: " + SHOP_FILE_NAME);
        } catch (IOException e) {
            System.err.println("Erro de I/O ao processar o arquivo: " + e.getMessage());
        } catch (InvalidFileFormatException e) {
            System.err.println("Erro: Formato do arquivo inválido. " + e.getMessage());
        }

        System.out.println("Processamento concluído.");
    }

    /**
     * Método main, conforme as regras. Apenas instancia e executa o serviço de aplicação.
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        new Bds0802ApplicationService().run();
    }
}

// =====================================================================================
// 2. DOMAIN LAYER
// =====================================================================================

// --------------------
// 2.1. Domain Services
// --------------------

/**
 * Serviço de domínio responsável pela lógica de negócio principal.
 * Encapsula as regras de cálculo e validação das vendas de uma loja.
 */
class ShopProcessingService {

    /**
     * Processa um bloco de dados de uma loja, calculando o total de vendas e
     * validando a contagem de registros.
     * Corresponde à lógica dentro de 2010-Summarize-Country-Sales e 2020-Summarize-Shop-Sales.
     *
     * @param shopBlock O bloco de dados contendo cabeçalho, vendas e rodapé da loja.
     * @return Um {@link ShopProcessingResult} com o resultado do processamento.
     */
    public ShopProcessingResult processShopSales(ShopDataBlock shopBlock) {
        // Corresponde a 'MOVE ZEROS TO WS-Shop-Total'
        BigDecimal totalSales = BigDecimal.ZERO;

        // Corresponde ao loop em 2020-Summarize-Shop-Sales
        for (SaleRecord sale : shopBlock.sales()) {
            // Corresponde a 'COMPUTE WS-Shop-Total = WS-Shop-Total + (SR-Qty-Sold * SR-Item-Cost)'
            BigDecimal saleValue = sale.itemCost().multiply(new BigDecimal(sale.quantitySold()));
            totalSales = totalSales.add(saleValue);
        }

        // Corresponde a 'VARYING WS-Actual-Count FROM 0 BY 1'
        int actualCount = shopBlock.sales().size();
        int expectedCount = shopBlock.footer().expectedRecordCount();

        // Corresponde ao 'IF SC-Rec-Count = WS-Actual-Count'
        if (expectedCount == actualCount) {
            return new ShopProcessingResult.Success(shopBlock.header().shopId(), totalSales);
        } else {
            return new ShopProcessingResult.CountMismatch(shopBlock.header().shopId(), expectedCount, actualCount);
        }
    }
}

// --------------------
// 2.2. Domain Entities / Value Objects (usando Records para imutabilidade)
// --------------------

/**
 * Representa o registro de cabeçalho de uma loja (SF-Shop-Header).
 * É um Value Object.
 *
 * @param shopId       ID da loja (SF-Shop-Id).
 * @param location     Localização da loja (SF-Shop-Location).
 */
record ShopHeader(String shopId, String location) {}

/**
 * Representa um registro de venda (SF-Shop-Sale).
 * É um Value Object.
 *
 * @param itemId       ID do item (SR-Item-Id).
 * @param quantitySold Quantidade vendida (SR-Qty-Sold).
 * @param itemCost     Custo unitário do item (SR-Item-Cost).
 */
record SaleRecord(String itemId, int quantitySold, BigDecimal itemCost) {}

/**
 * Representa o registro de rodapé de uma loja (SF-Shop-Footer).
 * É um Value Object.
 *
 * @param expectedRecordCount Contagem de registros de venda esperada (SC-Rec-Count).
 */
record ShopFooter(int expectedRecordCount) {}

/**
 * Agregado que representa um bloco completo de dados para uma única loja,
 * consistindo de um cabeçalho, uma lista de vendas e um rodapé.
 * Este conceito não existe explicitamente no COBOL, mas é implícito no fluxo de processamento.
 */
record ShopDataBlock(ShopHeader header, List<SaleRecord> sales, ShopFooter footer) {}


/**
 * Representa o resultado do processamento de um {@link ShopDataBlock}.
 * Utiliza uma interface selada (sealed interface) para modelar os possíveis resultados
 * de forma segura e explícita (sucesso ou falha de contagem).
 */
sealed interface ShopProcessingResult {
    String shopId();

    /**
     * Resultado de sucesso, contendo o total de vendas calculado.
     * Corresponde à condição para exibir RPT-Shop-Sales-Total.
     */
    record Success(String shopId, BigDecimal totalSales) implements ShopProcessingResult {}

    /**
     * Resultado de falha devido à divergência na contagem de registros.
     * Corresponde à condição para exibir RPT-Error-Message.
     */
    record CountMismatch(String shopId, int expectedCount, int actualCount) implements ShopProcessingResult {}
}


// =====================================================================================
// 3. INFRASTRUCTURE LAYER
// =====================================================================================

/**
 * Classe responsável por ler e parsear o arquivo de entrada sequencial (SHOPFILE).
 * Abstrai os detalhes de I/O e a lógica de agrupar linhas em blocos de dados de loja.
 * Implementa um padrão de iterador para facilitar o consumo pelo serviço de aplicação.
 */
class ShopFileParser implements AutoCloseable, java.util.Iterator<ShopDataBlock> {

    private final BufferedReader reader;
    private String nextLine;

    /**
     * Construtor que abre o arquivo para leitura.
     * Corresponde a 'OPEN INPUT Shop-File'.
     *
     * @param fileName O nome do arquivo a ser lido.
     * @throws FileNotFoundException se o arquivo não for encontrado.
     * @throws IOException se ocorrer um erro ao ler a primeira linha.
     */
    public ShopFileParser(String fileName) throws IOException {
        this.reader = new BufferedReader(new FileReader(fileName));
        // Corresponde ao primeiro 'PERFORM 5000-Read-Shop-File' em 1000-BOJ
        this.nextLine = reader.readLine();
    }

    /**
     * Verifica se há mais blocos de loja para processar no arquivo.
     * @return true se houver mais dados, false caso contrário (EOF).
     */
    @Override
    public boolean hasNext() {
        return nextLine != null;
    }

    /**
     * Lê e retorna o próximo bloco de dados completo de uma loja.
     * @return O {@link ShopDataBlock} lido.
     * @throws InvalidFileFormatException se a estrutura do arquivo for inesperada.
     */
    @Override
    public ShopDataBlock next() {
        if (!hasNext()) {
            throw new java.util.NoSuchElementException("Não há mais blocos de loja no arquivo.");
        }

        try {
            // O bloco deve começar com um cabeçalho
            if (getRecordType(nextLine) != 'H') {
                throw new InvalidFileFormatException("Esperado registro de cabeçalho ('H'), mas encontrado: " + nextLine);
            }
            ShopHeader header = parseHeader(nextLine);
            readNextLine(); // Avança para o primeiro registro de venda

            List<SaleRecord> sales = new ArrayList<>();
            // Loop para ler os registros de venda
            // Corresponde ao loop 'PERFORM 2020-Summarize-Shop-Sales UNTIL SF-Shop-Footer'
            while (hasNext() && getRecordType(nextLine) == 'S') {
                sales.add(parseSale(nextLine));
                readNextLine();
            }

            // O bloco deve terminar com um rodapé
            if (!hasNext() || getRecordType(nextLine) != 'F') {
                throw new InvalidFileFormatException("Bloco da loja " + header.shopId() + " não terminou com um rodapé ('F').");
            }
            ShopFooter footer = parseFooter(nextLine);
            readNextLine(); // Avança para o próximo cabeçalho ou EOF

            return new ShopDataBlock(header, sales, footer);

        } catch (IOException e) {
            throw new RuntimeException("Erro ao ler o arquivo durante o parse.", e);
        }
    }

    /**
     * Lê a próxima linha do arquivo.
     * Corresponde à implementação de '5000-Read-Shop-File'.
     */
    private void readNextLine() throws IOException {
        this.nextLine = reader.readLine();
    }

    private char getRecordType(String line) {
        if (line == null || line.isEmpty()) {
            return ' ';
        }
        return line.charAt(0);
    }

    private ShopHeader parseHeader(String line) {
        // 02 SF-Shop-Id   PIC X(5).
        // 02 SF-Shop-Location PIC X(30).
        String shopId = line.substring(1, 6);
        String location = line.substring(6, 36);
        return new ShopHeader(shopId.trim(), location.trim());
    }

    private SaleRecord parseSale(String line) {
        // 02 SR-Item-Id   PIC X(8).
        // 02 SR-Qty-Sold  PIC 9(3).
        // 02 SR-Item-Cost PIC 999V99.
        String itemId = line.substring(1, 9);
        int qty = Integer.parseInt(line.substring(9, 12));
        // Converte 999V99 para BigDecimal (ex: "12345" -> 123.45)
        BigDecimal cost = new BigDecimal(line.substring(12, 17)).movePointLeft(2);
        return new SaleRecord(itemId.trim(), qty, cost);
    }

    private ShopFooter parseFooter(String line) {
        // 02 SC-Rec-Count PIC 9(5).
        int count = Integer.parseInt(line.substring(1, 6));
        return new ShopFooter(count);
    }

    /**
     * Fecha o leitor de arquivo.
     * Corresponde a 'CLOSE Shop-File'.
     */
    @Override
    public void close() throws IOException {
        if (reader != null) {
            reader.close();
        }
    }
}

/**
 * Classe auxiliar para formatar e exibir os resultados do processamento.
 * Isola a lógica de apresentação (formatação de strings) do resto da aplicação.
 */
class ReportGenerator {

    private final DecimalFormat moneyFormatter;

    public ReportGenerator() {
        // Corresponde a PIC $$$$,$$9.99
        this.moneyFormatter = new DecimalFormat("$#,##0.00");
    }

    /**
     * Imprime uma linha de relatório com base no resultado do processamento.
     * @param result O resultado a ser impresso.
     */
    public void printReportLine(ShopProcessingResult result) {
        // Usa pattern matching para tratar os diferentes tipos de resultado
        switch (result) {
            case ShopProcessingResult.Success s -> {
                // Corresponde a 'DISPLAY RPT-Shop-Sales-Total'
                String formattedTotal = moneyFormatter.format(s.totalSales());
                System.out.printf("Total sales for shop %-5s %11s%n", s.shopId(), formattedTotal);
            }
            case ShopProcessingResult.CountMismatch m -> {
                // Corresponde a 'DISPLAY RPT-Error-Message'
                System.out.printf("Error on Shop: %-5s RCount = %05d ACount = %05d%n",
                        m.shopId(), m.expectedCount(), m.actualCount());
            }
        }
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