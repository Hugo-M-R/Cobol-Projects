package com.converted.cobol.mainframe.zos.normal;

import java.io.BufferedReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * Serviço de aplicação principal que orquestra a lógica do programa COBOL BDS0704.
 * <p>
 * Este serviço é responsável por ler um arquivo de estoque de gadgets, calcular o valor
 * total de cada item e do estoque completo, e gerar um relatório simples na saída padrão.
 * Ele substitui o parágrafo 0000-Mainline do COBOL.
 */
public class Bds0704ApplicationService {

    private static final String GADGET_STOCK_FILE_NAME = "GADGETS";

    private final GadgetFileReader gadgetFileReader;
    private final StockReportGenerator stockReportGenerator;

    /**
     * Constrói o serviço de aplicação, inicializando suas dependências.
     */
    public Bds0704ApplicationService() {
        this.gadgetFileReader = new GadgetFileReader();
        this.stockReportGenerator = new StockReportGenerator();
    }

    /**
     * Ponto de entrada principal para a execução do programa Java.
     * Apenas instancia e executa o serviço de aplicação.
     *
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        Bds0704ApplicationService app = new Bds0704ApplicationService();
        app.run();
    }

    /**
     * Executa o fluxo de negócio principal, orquestrando a leitura, processamento e relatório.
     * Este método é o equivalente moderno da PROCEDURE DIVISION.
     */
    public void run() {
        try {
            // Corresponde a 1000-Begin-Job: OPEN INPUT e a primeira READ.
            List<Gadget> gadgets = gadgetFileReader.readAllGadgets(GADGET_STOCK_FILE_NAME);

            // Corresponde a 2000-Process.
            processGadgetsAndGenerateReport(gadgets);

        } catch (IOException e) {
            // Corresponde ao tratamento de FILE STATUS não-zero.
            System.err.println("Erro ao ler o arquivo de estoque: " + GADGET_STOCK_FILE_NAME);
            e.printStackTrace();
        }
        // O fechamento do arquivo (3000-END-Job) é tratado automaticamente
        // pelo try-with-resources dentro do GadgetFileReader.
    }

    /**
     * Processa a lista de gadgets e gera o relatório de valores.
     * Encapsula a lógica do parágrafo 2000-Process.
     *
     * @param gadgets A lista de gadgets lida do arquivo.
     */
    private void processGadgetsAndGenerateReport(List<Gadget> gadgets) {
        // Corresponde a 'FinalStockTotal PIC 9(6)V99'.
        BigDecimal finalStockTotal = BigDecimal.ZERO;

        // Corresponde a 'PERFORM 5010-DisplayGadgetValues UNTIL WS-Gadget-EOF'.
        for (Gadget gadget : gadgets) {
            // Lógica dentro de 5010-DisplayGadgetValues:
            // COMPUTE StockValue = Price * QtyInStock
            BigDecimal stockValue = gadget.calculateStockValue();

            // ADD StockValue TO FinalStockTotal
            finalStockTotal = finalStockTotal.add(stockValue);

            // DISPLAY PrnStockValue
            stockReportGenerator.printGadgetDetailLine(gadget, stockValue);
        }

        // Lógica final de 2000-Process:
        // MOVE FinalStockTotal TO PrnFinalTotal.
        // DISPLAY PrnFinalStockTotal.
        stockReportGenerator.printFinalTotalLine(finalStockTotal);
    }
}

/**
 * Entidade de domínio que representa um Gadget do estoque.
 * <p>
 * Esta classe é um Value Object (usando record) que encapsula os dados
 * do registro 'StockRec' da FILE SECTION do COBOL.
 *
 * @param id              ID do gadget (COBOL: GadgetID).
 * @param name            Nome do gadget (COBOL: GadgetName).
 * @param quantityInStock Quantidade em estoque (COBOL: QtyInStock).
 * @param price           Preço unitário (COBOL: Price).
 */
record Gadget(long id, String name, int quantityInStock, BigDecimal price) {

    /**
     * Calcula o valor total do estoque para este gadget.
     * <p>
     * Esta é a implementação orientada a objetos da lógica:
     * 'COMPUTE StockValue = Price * QtyInStock'.
     *
     * @return O valor total do estoque (preço * quantidade).
     */
    public BigDecimal calculateStockValue() {
        return price.multiply(BigDecimal.valueOf(quantityInStock));
    }
}

/**
 * Classe auxiliar responsável pela leitura e parsing do arquivo de estoque.
 * <p>
 * Isola toda a lógica de I/O, correspondendo às operações de OPEN, READ e CLOSE
 * do programa COBOL, além de tratar o status do arquivo (WS-Gadget-Status)
 * através de exceções Java.
 */
class GadgetFileReader {

    /**
     * Lê todos os registros do arquivo de gadgets e os converte em uma lista de objetos Gadget.
     *
     * @param fileName O nome do arquivo a ser lido.
     * @return Uma lista de entidades Gadget.
     * @throws IOException Se ocorrer um erro durante a leitura do arquivo.
     */
    public List<Gadget> readAllGadgets(String fileName) throws IOException {
        Path filePath = Paths.get(fileName);
        // O try-with-resources garante que o arquivo seja fechado (equivalente a CLOSE).
        try (BufferedReader reader = Files.newBufferedReader(filePath)) {
            return reader.lines()
                         .map(this::parseLineToGadget)
                         .collect(Collectors.toList());
        }
    }

    /**
     * Converte uma única linha do arquivo de formato fixo em um objeto Gadget.
     * <p>
     * Esta lógica de parsing substitui a definição de layout do 'StockRec' do COBOL.
     *
     * @param line A linha de texto do arquivo.
     * @return Um objeto Gadget populado.
     * @throws NumberFormatException se os campos numéricos não puderem ser convertidos.
     */
    private Gadget parseLineToGadget(String line) {
        // 01 StockRec.
        //    02 GadgetID         PIC 9(6).      -> pos 0-5
        //    02 GadgetName       PIC X(30).     -> pos 6-35
        //    02 QtyInStock       PIC 9(4).      -> pos 36-39
        //    02 Price            PIC 9(4)V99.   -> pos 40-45
        if (line.length() < 46) {
            throw new IllegalArgumentException("Linha do arquivo inválida, muito curta: " + line);
        }

        long id = Long.parseLong(line.substring(0, 6).trim());
        String name = line.substring(6, 36).trim();
        int quantity = Integer.parseInt(line.substring(36, 40).trim());

        // Converte o preço de '9(4)V99' (ex: "001999") para BigDecimal (ex: 19.99)
        String priceStr = line.substring(40, 46);
        BigDecimal price = new BigDecimal(priceStr)
                .divide(new BigDecimal("100"), 2, RoundingMode.UNNECESSARY);

        return new Gadget(id, name, quantity, price);
    }
}

/**
 * Classe auxiliar responsável pela formatação e impressão do relatório de estoque.
 * <p>
 * Isola a lógica de apresentação, que no COBOL estava misturada na PROCEDURE DIVISION
 * através das variáveis de impressão 'PrnStockValue' e 'PrnFinalStockTotal' e do
 * comando DISPLAY.
 */
class StockReportGenerator {

    private final NumberFormat currencyFormatter;

    /**
     * Construtor que inicializa o formatador de moeda.
     * O formato '$$$,$$9.99' é melhor representado pelo formatador de moeda padrão dos EUA.
     */
    public StockReportGenerator() {
        // Usar NumberFormat é mais robusto e localizável que DecimalFormat diretamente.
        this.currencyFormatter = NumberFormat.getCurrencyInstance(Locale.US);
        // Ajusta o formato para corresponder ao COBOL (sem símbolo de moeda se necessário, mas $ é comum)
        if (currencyFormatter instanceof DecimalFormat) {
            ((DecimalFormat) currencyFormatter).applyPattern("$###,##0.00");
        }
    }

    /**
     * Imprime uma linha de detalhe para um único gadget.
     * Corresponde a:
     * MOVE GadgetName TO PrnGadgetName
     * MOVE StockValue TO PrnValue
     * DISPLAY PrnStockValue
     *
     * @param gadget     O gadget a ser impresso.
     * @param stockValue O valor de estoque já calculado para o gadget.
     */
    public void printGadgetDetailLine(Gadget gadget, BigDecimal stockValue) {
        String formattedValue = currencyFormatter.format(stockValue);
        // Formata a linha para alinhar as colunas como no COBOL.
        // %-30s: String alinhada à esquerda com 30 caracteres.
        // %12s: String alinhada à direita com 12 caracteres.
        String reportLine = String.format("%-30s  %12s", gadget.name(), formattedValue);
        System.out.println(reportLine);
    }

    /**
     * Imprime a linha de total final do relatório.
     * Corresponde a:
     * MOVE FinalStockTotal TO PrnFinalTotal
     * DISPLAY PrnFinalStockTotal
     *
     * @param finalTotal O valor total do estoque.
     */
    public void printFinalTotalLine(BigDecimal finalTotal) {
        String formattedTotal = currencyFormatter.format(finalTotal);
        // Formata a linha final com espaçamento e alinhamento.
        String totalLine = String.format("%n%32s %12s", "Stock Total:", formattedTotal);
        System.out.println(totalLine);
    }
}