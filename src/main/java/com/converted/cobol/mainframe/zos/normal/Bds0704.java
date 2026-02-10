package com.converted.cobol.mainframe.zos.normal;

import java.io.BufferedReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Serviço de aplicação principal que orquestra a lógica do programa COBOL BDS0704.
 * <p>
 * Este serviço é responsável pelo fluxo de alto nível: ler os dados de estoque,
 * processar os valores e gerar um relatório de resumo. Ele delega as
 * responsabilidades específicas para outras classes, como o repositório de dados
 * e o formatador de relatório.
 * <p>
 * Corresponde ao parágrafo `0000-Mainline` do COBOL.
 */
public class Bds0704ApplicationService {

    private static final Logger LOGGER = Logger.getLogger(Bds0704ApplicationService.class.getName());

    private final GadgetRepository gadgetRepository;
    private final StockReportPrinter stockReportPrinter;

    /**
     * Constrói o serviço de aplicação, inicializando suas dependências.
     */
    public Bds0704ApplicationService() {
        // Injeção de dependência manual para simplicidade.
        // Em uma aplicação maior, um framework de DI seria usado.
        this.gadgetRepository = new GadgetRepository("GADGETS");
        this.stockReportPrinter = new StockReportPrinter();
    }

    /**
     * Ponto de entrada principal para a execução da lógica de negócio.
     * Orquestra a leitura, processamento e impressão do relatório.
     */
    public void run() {
        try {
            // Corresponde a '1000-Begin-Job': OPEN INPUT e a primeira READ.
            // O repositório abstrai a leitura de todos os registros.
            List<Gadget> gadgets = gadgetRepository.findAll();

            // Corresponde a '2000-Process': O loop principal e o cálculo final.
            processAndPrintReport(gadgets);

            // Corresponde a '3000-End-Job': CLOSE.
            // O fechamento do arquivo é tratado automaticamente pelo try-with-resources
            // dentro do GadgetRepository.

        } catch (IOException e) {
            // Equivalente a verificar o WS-Gadget-Status para um erro de I/O.
            LOGGER.log(Level.SEVERE, "Falha crítica ao processar o arquivo de estoque.", e);
        }
    }

    /**
     * Processa a lista de gadgets e imprime o relatório detalhado e o total.
     *
     * @param gadgets A lista de gadgets a ser processada.
     */
    private void processAndPrintReport(List<Gadget> gadgets) {
        // Acumulador para o valor total do estoque, como 'FinalStockTotal' no COBOL.
        BigDecimal finalStockTotal = BigDecimal.ZERO;

        // O loop 'PERFORM 5010-DisplayGadgetValues UNTIL WS-Gadget-EOF'.
        for (Gadget gadget : gadgets) {
            // Lógica de '5010-DisplayGadgetValues'.
            // 'COMPUTE StockValue = Price * QtyInStock'
            BigDecimal stockValue = gadget.calculateStockValue();

            // 'ADD StockValue TO FinalStockTotal'
            finalStockTotal = finalStockTotal.add(stockValue);

            // 'MOVE GadgetName TO PrnGadgetName', 'MOVE StockValue TO PrnValue', 'DISPLAY PrnStockValue'
            stockReportPrinter.printGadgetDetail(gadget.name(), stockValue);
        }

        // 'MOVE FinalStockTotal TO PrnFinalTotal', 'DISPLAY PrnFinalStockTotal'
        stockReportPrinter.printTotal(finalStockTotal);
    }

    /**
     * O método main da aplicação. Apenas instancia e executa o serviço de aplicação.
     *
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        Bds0704ApplicationService app = new Bds0704ApplicationService();
        app.run();
    }
}

/**
 * Entidade de domínio que representa um Gadget.
 * <p>
 * Esta classe é um Value Object (usando record) que encapsula os dados de um único
 * registro do arquivo de estoque (`StockRec`). Também contém a lógica de negócio
 * para calcular o valor do seu próprio estoque.
 *
 * @param id              Corresponde a `GadgetID PIC 9(6)`.
 * @param name            Corresponde a `GadgetName PIC X(30)`.
 * @param quantityInStock Corresponde a `QtyInStock PIC 9(4)`.
 * @param price           Corresponde a `Price PIC 9(4)V99`.
 */
record Gadget(long id, String name, int quantityInStock, BigDecimal price) {

    /**
     * Calcula o valor total do estoque para este gadget.
     * <p>
     * Corresponde à lógica: `COMPUTE StockValue = Price * QtyInStock`.
     *
     * @return O valor total do estoque como um {@link BigDecimal}.
     */
    public BigDecimal calculateStockValue() {
        return price.multiply(BigDecimal.valueOf(quantityInStock));
    }
}

/**
 * Repositório responsável pelo acesso aos dados dos Gadgets.
 * <p>
 * Esta classe abstrai os detalhes de I/O do arquivo sequencial `GadgetStockFile`,
 * fornecendo um método para ler e converter todos os registros em uma lista de
 * objetos {@link Gadget}.
 */
class GadgetRepository {

    private final Path filePath;

    /**
     * Constrói o repositório com o caminho para o arquivo de dados.
     *
     * @param fileName O nome do arquivo de dados (ex: "GADGETS").
     */
    public GadgetRepository(String fileName) {
        this.filePath = Paths.get(fileName);
    }

    /**
     * Lê todos os registros do arquivo de estoque e os converte em uma lista de Gadgets.
     * <p>
     * Este método encapsula a abertura, leitura sequencial e fechamento do arquivo.
     *
     * @return Uma lista de objetos {@link Gadget}.
     * @throws IOException Se ocorrer um erro durante a leitura do arquivo.
     */
    public List<Gadget> findAll() throws IOException {
        List<Gadget> gadgets = new ArrayList<>();
        // O try-with-resources garante que o BufferedReader (e o arquivo) seja fechado,
        // o que corresponde à instrução 'CLOSE GadgetStockFile'.
        try (BufferedReader reader = Files.newBufferedReader(filePath)) {
            String line;
            // A condição 'reader.readLine() != null' é o equivalente moderno
            // de 'AT END SET WS-Gadget-EOF TO TRUE'.
            while ((line = reader.readLine()) != null) {
                gadgets.add(parseGadgetFromLine(line));
            }
        }
        return gadgets;
    }

    /**
     * Converte uma única linha do arquivo de dados em um objeto Gadget.
     *
     * @param line A string representando um registro do arquivo.
     * @return Um objeto {@link Gadget} populado.
     */
    private Gadget parseGadgetFromLine(String line) {
        // A estrutura do registro é baseada na 'FD GadgetStockFile' e '01 StockRec'.
        // 02 GadgetID         PIC 9(6).      -> Posições 0-5
        // 02 GadgetName       PIC X(30).     -> Posições 6-35
        // 02 QtyInStock       PIC 9(4).      -> Posições 36-39
        // 02 Price            PIC 9(4)V99.   -> Posições 40-45 (6 dígitos)

        if (line.length() < 46) {
            throw new IllegalArgumentException("Linha de registro inválida. Comprimento insuficiente: " + line.length());
        }

        long id = Long.parseLong(line.substring(0, 6).trim());
        String name = line.substring(6, 36).trim();
        int quantity = Integer.parseInt(line.substring(36, 40).trim());
        // Preço (PIC 9(4)V99) é um número de 6 dígitos com 2 casas decimais implícitas.
        BigDecimal price = new BigDecimal(line.substring(40, 46).trim()).movePointLeft(2);

        return new Gadget(id, name, quantity, price);
    }
}

/**
 * Classe de serviço de apresentação, responsável por formatar e imprimir o relatório.
 * <p>
 * Isola toda a lógica de formatação de saída, correspondendo às estruturas
 * `PrnStockValue` e `PrnFinalStockTotal` e às instruções `DISPLAY`.
 */
class StockReportPrinter {

    private final NumberFormat currencyFormatter;

    public StockReportPrinter() {
        // Formato para 'PIC $$$,$$9.99'.
        this.currencyFormatter = new DecimalFormat("$###,##0.00");
    }

    /**
     * Imprime uma linha de detalhe para um único gadget.
     * <p>
     * Corresponde a: `DISPLAY PrnStockValue`.
     *
     * @param gadgetName O nome do gadget.
     * @param stockValue O valor de estoque calculado para o gadget.
     */
    public void printGadgetDetail(String gadgetName, BigDecimal stockValue) {
        // Formata a linha de acordo com '01 PrnStockValue'.
        // 02 PrnGadgetName      PIC X(30).
        // 02 FILLER             PIC XX VALUE SPACES.
        // 02 PrnValue           PIC $$$,$$9.99.
        String formattedValue = currencyFormatter.format(stockValue);
        String outputLine = String.format("%-30s  %10s", gadgetName, formattedValue);
        System.out.println(outputLine);
    }

    /**
     * Imprime a linha de rodapé com o valor total do estoque.
     * <p>
     * Corresponde a: `DISPLAY PrnFinalStockTotal`.
     *
     * @param totalValue O valor total do estoque.
     */
    public void printTotal(BigDecimal totalValue) {
        // Formata a linha de acordo com '01 PrnFinalStockTotal'.
        // 02 FILLER              PIC X(16) VALUE SPACES.
        // 02 FILLER              PIC X(16) VALUE "Stock Total:".
        // 02 PrnFinalTotal       PIC $$$,$$9.99.
        String formattedTotal = currencyFormatter.format(totalValue);
        String outputLine = String.format("%16s%16s%10s", "", "Stock Total:", formattedTotal);
        System.out.println(outputLine);
    }
}