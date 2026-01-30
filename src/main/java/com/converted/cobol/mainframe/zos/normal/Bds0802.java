package com.converted.cobol.mainframe.zos.normal;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;

/**
 * Convertido de: BDS0802
 * Este programa lê um arquivo de vendas de lojas, processa os registros
 * para cada loja (cabeçalho, vendas, rodapé), calcula o total de vendas
 * e valida a contagem de registros.
 */
public class Bds0802 {

    // Constantes de formatação para PIC editados
    // PIC $$$$,$$9.99 -> 10 caracteres, com símbolo de moeda flutuante
    private static final DecimalFormat CURRENCY_FORMAT = new DecimalFormat("$#,##0.00");

    // --- FILE SECTION ---
    // Representação dos records do arquivo Shop-File

    /**
     * Interface base para todos os tipos de registro do arquivo.
     */
    sealed interface ShopFileRecord permits ShopHeader, ShopSale, ShopFooter {
        char recType();
    }

    /**
     * Representa o registro de cabeçalho da loja (SF-Shop-Header).
     * 01 Shop-Details.
     *    02 SF-Rec-Type            PIC X.
     *    02 SF-Shop-Id             PIC X(5).
     *    02 SF-Shop-Location       PIC X(30).
     */
    public static record ShopHeader(char recType, String shopId, String shopLocation) implements ShopFileRecord {
        public static ShopHeader parse(String line) {
            char recType = line.charAt(0);
            String shopId = line.substring(1, 6).stripTrailing();
            String shopLocation = line.substring(6, 36).stripTrailing();
            return new ShopHeader(recType, shopId, shopLocation);
        }
    }

    /**
     * Representa o registro de venda (Sales-Receipt).
     * 01 Sales-Receipt.
     *    02 SF-Rec-Type            PIC X.
     *    02 SR-Item-Id             PIC X(8).
     *    02 SR-Qty-Sold            PIC 9(3).
     *    02 SR-Item-Cost           PIC 999V99.
     */
    public static record ShopSale(char recType, String itemId, int qtySold, BigDecimal itemCost) implements ShopFileRecord {
        public static ShopSale parse(String line) {
            char recType = line.charAt(0);
            String itemId = line.substring(1, 9).stripTrailing();
            int qtySold = Integer.parseInt(line.substring(9, 12));
            // PIC 999V99 é um número de 5 dígitos com 2 casas decimais implícitas
            BigDecimal itemCost = new BigDecimal(line.substring(12, 17)).scaleByPowerOfTen(-2);
            return new ShopSale(recType, itemId, qtySold, itemCost);
        }
    }

    /**
     * Representa o registro de rodapé da loja (Shop-Sales-Count).
     * 01 Shop-Sales-Count.
     *    02 SF-Rec-Type            PIC X.
     *    02 SC-Rec-Count           PIC 9(5).
     */
    public static record ShopFooter(char recType, int recCount) implements ShopFileRecord {
        public static ShopFooter parse(String line) {
            char recType = line.charAt(0);
            int recCount = Integer.parseInt(line.substring(1, 6));
            return new ShopFooter(recType, recCount);
        }
    }

    // --- WORKING-STORAGE SECTION ---

    // WS-FILE-STATUS. COPY "wsfst" ...
    // Em Java, o status do arquivo é tratado por exceções e verificação de null.
    private boolean wsShopFileEof = false;

    // Variáveis para totais e contagens
    // 01 WS-Shop-Total             PIC 9(5)V99.
    private BigDecimal wsShopTotal;

    // 01 WS-Actual-Count           PIC 9(5).
    // Esta variável é usada localmente em um loop, então será uma variável local.

    // Variáveis para manipulação de arquivos e registros
    private BufferedReader shopFileReader;
    private ShopFileRecord currentRecord;

    /**
     * Ponto de entrada principal do programa.
     * @param args Argumentos da linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        // O nome do arquivo é hardcoded como no JCL/ASSIGN TO
        new Bds0802().run("SHOPFILE");
    }

    /**
     * Executa a lógica principal do programa, análogo a 0000-Mainline.
     * @param filename O nome do arquivo de entrada.
     */
    public void run(String filename) {
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            this.shopFileReader = reader;
            // PERFORM 0000-Mainline.
            mainline();
        } catch (IOException e) {
            System.err.println("Erro de I/O ao processar o arquivo: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Corresponde ao parágrafo 0000-Mainline.
     * Controla o fluxo principal do programa.
     */
    private void mainline() throws IOException {
        boj();
        processRecords();
        eoj();
    }

    /**
     * Corresponde ao parágrafo 1000-BOJ (Beginning of Job).
     * Abre os arquivos e realiza a primeira leitura.
     */
    private void boj() throws IOException {
        // OPEN INPUT Shop-File. (Realizado pelo try-with-resources)
        System.out.println("Iniciando processamento do arquivo de vendas...");
        readShopFile();
    }

    /**
     * Corresponde ao parágrafo 2000-Process.
     * Processa os registros do arquivo até o final.
     */
    private void processRecords() throws IOException {
        // PERFORM 2010-Summarize-Country-Sales UNTIL WS-Shop-File-EOF.
        while (!wsShopFileEof) {
            summarizeShopSalesByGroup();
        }
    }

    /**
     * Corresponde ao parágrafo 2010-Summarize-Country-Sales.
     * Processa um grupo de registros para uma única loja (Header, Sales, Footer).
     */
    private void summarizeShopSalesByGroup() throws IOException {
        if (!(currentRecord instanceof ShopHeader header)) {
            if (!wsShopFileEof) {
                System.err.println("Erro de estrutura de arquivo: Esperado registro de cabeçalho 'H'.");
            }
            // Força o fim do loop para evitar loop infinito em arquivo mal formatado.
            wsShopFileEof = true;
            return;
        }

        String currentShopId = header.shopId();
        
        // MOVE ZEROS TO WS-Shop-Total
        wsShopTotal = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

        // PERFORM 5000-Read-Shop-File
        readShopFile();

        // PERFORM 2020-Summarize-Shop-Sales VARYING WS-Actual-Count FROM 0 BY 1 UNTIL SF-Shop-Footer
        int wsActualCount = 0;
        while (currentRecord instanceof ShopSale) {
            summarizeShopSale(); // Este método faz o cálculo e a próxima leitura
            wsActualCount++;
        }

        // O loop terminou, o registro atual deve ser um rodapé
        if (currentRecord instanceof ShopFooter footer) {
            // IF SC-Rec-Count = WS-Actual-Count
            if (footer.recCount() == wsActualCount) {
                // MOVE WS-Shop-Total TO RPT-Shop-Total
                // DISPLAY RPT-Shop-Sales-Total
                // 02 FILLER PIC X(21) VALUE "Total sales for shop ".
                // 02 RPT-Shop-Id PIC X(5).
                // 02 RPT-Shop-Total PIC $$$$,$$9.99.
                System.out.printf("Total sales for shop %-5s %10s%n", currentShopId, formatCurrency(wsShopTotal));
            } else {
                // DISPLAY RPT-Error-Message
                // 02 FILLER PIC X(15) VALUE "Error on Shop: ".
                // 02 RPT-ERR-Shop-Id PIC X(5).
                // 02 FILLER PIC X(10) VALUE " RCount = ".
                // 02 RPT-ERR-Rec-Count PIC 9(5).
                // 02 FILLER PIC X(10) VALUE " ACount = ".
                // 02 RPT-ERR-Actual-Count PIC 9(5).
                System.out.printf("Error on Shop: %-5s RCount = %05d ACount = %05d%n",
                        currentShopId, footer.recCount(), wsActualCount);
            }
            // PERFORM 5000-Read-Shop-File (lê o próximo cabeçalho ou EOF)
            readShopFile();
        } else {
            if (!wsShopFileEof) {
                System.err.println("Erro de estrutura de arquivo: Rodapé 'F' ausente para a loja " + currentShopId);
            }
        }
    }

    /**
     * Corresponde ao parágrafo 2020-Summarize-Shop-Sales.
     * Acumula o total para um único registro de venda e lê o próximo registro.
     */
    private void summarizeShopSale() throws IOException {
        ShopSale sale = (ShopSale) currentRecord;

        // COMPUTE WS-Shop-Total = WS-Shop-Total + (SR-Qty-Sold * SR-Item-Cost)
        BigDecimal quantity = new BigDecimal(sale.qtySold());
        BigDecimal lineTotal = quantity.multiply(sale.itemCost());
        wsShopTotal = wsShopTotal.add(lineTotal);

        // PERFORM 5000-Read-Shop-File
        readShopFile();
    }

    /**
     * Corresponde ao parágrafo 3000-EOJ (End of Job).
     * Fecha os arquivos.
     */
    private void eoj() {
        // CLOSE Shop-File. (Realizado pelo try-with-resources)
        System.out.println("Processamento do arquivo concluído.");
    }

    /**
     * Corresponde ao parágrafo 5000-Read-Shop-File.
     * Lê uma linha do arquivo e a converte para o objeto de registro apropriado.
     */
    private void readShopFile() throws IOException {
        String line = shopFileReader.readLine();

        // AT END SET WS-Shop-File-EOF TO TRUE
        if (line == null) {
            wsShopFileEof = true;
            currentRecord = null;
            return;
        }

        if (line.isEmpty()) {
            // Pula linhas em branco, se houver
            readShopFile();
            return;
        }

        char recType = line.charAt(0);
        switch (recType) {
            case 'H':
                currentRecord = ShopHeader.parse(line);
                break;
            case 'S':
                currentRecord = ShopSale.parse(line);
                break;
            case 'F':
                currentRecord = ShopFooter.parse(line);
                break;
            default:
                throw new IOException("Tipo de registro desconhecido encontrado: " + recType);
        }
    }

    /**
     * Formata um valor BigDecimal para o formato de moeda especificado.
     * Equivalente a mover um valor para um campo com PIC $$$$,$$9.99.
     * @param value O valor a ser formatado.
     * @return A string formatada.
     */
    private String formatCurrency(BigDecimal value) {
        return CURRENCY_FORMAT.format(value);
    }
}