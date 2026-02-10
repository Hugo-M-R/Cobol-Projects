package com.converted.cobol.mainframe.zos.normal;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

// =================================================================================================
// 1. APPLICATION LAYER
// =================================================================================================

/**
 * Serviço de aplicação principal que orquestra a execução do processo de relatório de estoque,
 * análogo ao parágrafo 0000-Mainline do programa COBOL BDS0704.
 * Este é o ponto de entrada da aplicação.
 */
public class Bds0704ApplicationService {

    private final GadgetRepository gadgetRepository;
    private final StockValuationService stockValuationService;
    private final StockReportGenerator stockReportGenerator;
    private static final String GADGET_STOCK_FILE_PATH = "GADGETS";

    /**
     * Constrói o serviço de aplicação injetando suas dependências.
     * Em uma aplicação real, isso seria feito por um framework de injeção de dependência.
     */
    public Bds0704ApplicationService() {
        // COBOL: SELECT GadgetStockFile ASSIGN TO GADGETS
        this.gadgetRepository = new FileGadgetRepository();
        this.stockValuationService = new StockValuationService();
        this.stockReportGenerator = new ConsoleStockReportGenerator();
    }

    /**
     * Orquestra o fluxo principal da aplicação: carregar dados, processar e gerar o relatório.
     * Corresponde à lógica de alto nível em 0000-Mainline -> 1000-Begin-Job, 2000-Process, 3000-End-Job.
     */
    public void run() {
        try {
            // COBOL: 1000-Begin-Job (OPEN INPUT, READ inicial)
            List<Gadget> allGadgets = gadgetRepository.loadAll(GADGET_STOCK_FILE_PATH);

            // COBOL: 2000-Process (PERFORM 5010-DisplayGadgetValues UNTIL EOF)
            if (!allGadgets.isEmpty()) {
                processAndGenerateReport(allGadgets);
            } else {
                System.out.println("Arquivo de estoque '" + GADGET_STOCK_FILE_PATH + "' está vazio ou não foi encontrado.");
            }

            // COBOL: 3000-End-Job (CLOSE) é tratado automaticamente pelo try-with-resources no repositório.

        } catch (IOException e) {
            // COBOL: FILE STATUS IS WS-Gadget-Status.
            // A exceção do Java fornece mais detalhes que o file status.
            System.err.println("Erro de I/O ao processar o arquivo de estoque: " + e.getMessage());
        }
    }

    /**
     * Coordena o processamento dos dados e a geração do relatório.
     *
     * @param gadgets A lista de gadgets carregada do arquivo.
     */
    private void processAndGenerateReport(List<Gadget> gadgets) {
        // COBOL: MOVE FinalStockTotal TO PrnFinalTotal. DISPLAY PrnFinalStockTotal.
        // A lógica de cálculo do total é delegada ao serviço de domínio.
        BigDecimal finalTotal = stockValuationService.calculateGrandTotal(gadgets);

        // A geração do relatório (formatação e display) é delegada a um componente de apresentação.
        stockReportGenerator.printStockValueReport(gadgets, finalTotal);
    }

    /**
     * Ponto de entrada principal da aplicação Java.
     * A única responsabilidade é instanciar e executar o serviço de aplicação.
     *
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        Bds0704ApplicationService app = new Bds0704ApplicationService();
        app.run();
    }
}


// =================================================================================================
// 2. DOMAIN LAYER
// =================================================================================================

/**
 * Entidade de domínio que representa um Gadget.
 * Corresponde à estrutura do registro `01 StockRec` no COBOL.
 * É um `record` Java 21 para imutabilidade e concisão.
 *
 * @param gadgetId      ID do gadget (COBOL: GadgetID PIC 9(6)).
 * @param gadgetName    Nome do gadget (COBOL: GadgetName PIC X(30)).
 * @param quantityInStock Quantidade em estoque (COBOL: QtyInStock PIC 9(4)).
 * @param price         Preço unitário (COBOL: Price PIC 9(4)V99).
 */
record Gadget(long gadgetId, String gadgetName, int quantityInStock, BigDecimal price) {
    /**
     * Encapsula a regra de negócio para calcular o valor total de estoque para este gadget.
     * Corresponde à lógica: COMPUTE StockValue = Price * QtyInStock.
     *
     * @return O valor total do estoque para este item (preço * quantidade).
     */
    public BigDecimal calculateStockValue() {
        // COBOL: StockValue PIC 9(6)V99.
        // Usar BigDecimal garante a precisão para cálculos monetários.
        return price.multiply(BigDecimal.valueOf(quantityInStock));
    }
}

/**
 * Serviço de domínio responsável por regras de negócio de valoração de estoque.
 * Este serviço encapsula a lógica que opera sobre um conjunto de entidades `Gadget`.
 */
class StockValuationService {

    /**
     * Calcula o valor total do estoque somando os valores de uma lista de gadgets.
     * Corresponde à lógica: ADD StockValue TO FinalStockTotal.
     *
     * @param gadgets A lista de gadgets a ser avaliada.
     * @return O valor total do estoque como um BigDecimal.
     */
    public BigDecimal calculateGrandTotal(List<Gadget> gadgets) {
        // COBOL: FinalStockTotal PIC 9(6)V99.
        return gadgets.stream()
                .map(Gadget::calculateStockValue) // Calcula o valor para cada gadget
                .reduce(BigDecimal.ZERO, BigDecimal::add); // Soma todos os valores
    }
}


// =================================================================================================
// 3. INFRASTRUCTURE / DATA ACCESS LAYER
// =================================================================================================

/**
 * Interface que define o contrato para carregar dados de Gadgets.
 * Abstrai a fonte de dados (arquivo, banco de dados, etc.).
 */
interface GadgetRepository {
    /**
     * Carrega todos os gadgets da fonte de dados.
     *
     * @param source A identificação da fonte de dados (ex: caminho do arquivo).
     * @return Uma lista de entidades Gadget.
     * @throws IOException Se ocorrer um erro de leitura.
     */
    List<Gadget> loadAll(String source) throws IOException;
}

/**
 * Implementação de GadgetRepository que lê de um arquivo de texto com formato fixo,
 * simulando o `GadgetStockFile` sequencial do COBOL.
 */
class FileGadgetRepository implements GadgetRepository {

    /**
     * Lê um arquivo sequencial e o converte em uma lista de objetos Gadget.
     * Gerencia a abertura, leitura e fechamento do arquivo.
     *
     * @param filePath O caminho para o arquivo de estoque.
     * @return Uma lista de Gadgets.
     * @throws IOException Se o arquivo não for encontrado ou não puder ser lido.
     */
    @Override
    public List<Gadget> loadAll(String filePath) throws IOException {
        // COBOL: OPEN INPUT GadgetStockFile.
        // O try-with-resources garante que o arquivo seja fechado (CLOSE).
        try (BufferedReader reader = Files.newBufferedReader(Paths.get(filePath))) {
            // COBOL: READ GadgetStockFile AT END SET WS-Gadget-EOF TO TRUE.
            // O stream processa linha a linha até o fim do arquivo.
            return reader.lines()
                    .map(this::parseRecord)
                    .collect(Collectors.toList());
        } catch (FileNotFoundException e) {
            // Retorna lista vazia se o arquivo não existir, um comportamento comum.
            return new ArrayList<>();
        }
    }

    /**
     * Converte uma única linha (registro) do arquivo em um objeto Gadget.
     * A lógica de parsing é baseada na `FILE SECTION` do COBOL.
     *
     * @param line A linha de texto do arquivo.
     * @return Um objeto Gadget.
     */
    private Gadget parseRecord(String line) {
        // 01 StockRec.
        //    02 GadgetID         PIC 9(6).
        //    02 GadgetName       PIC X(30).
        //    02 QtyInStock       PIC 9(4).
        //    02 Price            PIC 9(4)V99.
        if (line.length() < 46) {
            throw new IllegalArgumentException("Registro inválido, comprimento insuficiente: " + line);
        }

        long gadgetId = Long.parseLong(line.substring(0, 6).trim());
        String gadgetName = line.substring(6, 36).trim();
        int qtyInStock = Integer.parseInt(line.substring(36, 40).trim());

        // Para PIC 9(4)V99, o valor '123456' representa 1234.56
        String priceStr = line.substring(40, 46);
        BigDecimal price = new BigDecimal(priceStr).divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);

        return new Gadget(gadgetId, gadgetName, qtyInStock, price);
    }
}


// =================================================================================================
// 4. PRESENTATION / REPORTING LAYER
// =================================================================================================

/**
 * Interface que define o contrato para gerar o relatório de estoque.
 * Abstrai o destino da saída (console, arquivo, UI, etc.).
 */
interface StockReportGenerator {
    /**
     * Imprime o relatório completo de valoração de estoque.
     *
     * @param gadgets    A lista de gadgets para detalhar no relatório.
     * @param finalTotal O valor total do estoque a ser exibido no final.
     */
    void printStockValueReport(List<Gadget> gadgets, BigDecimal finalTotal);
}

/**
 * Implementação de `StockReportGenerator` que imprime o relatório no console.
 * Encapsula a lógica de formatação de `PrnStockValue` e `PrnFinalStockTotal`.
 */
class ConsoleStockReportGenerator implements StockReportGenerator {

    // Formato para valores monetários, similar a PIC $$$,$$9.99
    private static final NumberFormat CURRENCY_FORMAT = new DecimalFormat("$##,##0.00");

    @Override
    public void printStockValueReport(List<Gadget> gadgets, BigDecimal finalTotal) {
        // COBOL: PERFORM 5010-DisplayGadgetValues
        gadgets.forEach(this::printDetailLine);

        // COBOL: DISPLAY PrnFinalStockTotal
        printTotalLine(finalTotal);
    }

    /**
     * Formata e imprime uma linha de detalhe para um único gadget.
     * Corresponde a: DISPLAY PrnStockValue.
     *
     * @param gadget O gadget a ser impresso.
     */
    private void printDetailLine(Gadget gadget) {
        // 01 PrnStockValue.
        //    02 PrnGadgetName      PIC X(30).
        //    02 FILLER             PIC XX VALUE SPACES.
        //    02 PrnValue           PIC $$$,$$9.99.
        BigDecimal stockValue = gadget.calculateStockValue();
        String formattedValue = CURRENCY_FORMAT.format(stockValue);

        // Usa String.format para alinhar colunas de forma similar ao COBOL.
        String reportLine = String.format("%-30s  %10s", gadget.gadgetName(), formattedValue);
        System.out.println(reportLine);
    }

    /**
     * Formata e imprime a linha de total final do relatório.
     * Corresponde a: DISPLAY PrnFinalStockTotal.
     *
     * @param finalTotal O valor total do estoque.
     */
    private void printTotalLine(BigDecimal finalTotal) {
        // 01 PrnFinalStockTotal.
        //    02 FILLER              PIC X(16) VALUE SPACES.
        //    02 FILLER              PIC X(16) VALUE "Stock Total:".
        //    02 PrnFinalTotal       PIC $$$,$$9.99.
        String formattedTotal = CURRENCY_FORMAT.format(finalTotal);
        String totalLine = String.format("%32s %10s", "Stock Total:", formattedTotal);
        System.out.println(totalLine);
    }
}