package com.converted.cobol.mainframe.zos.normal;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.DecimalFormat;

/**
 * Convertido de: BDS0801
 * Este programa lê um arquivo de vendas de lojas, que contém registros de cabeçalho
 * para cada loja e registros de vendas detalhados. Ele calcula e exibe o total
 * de vendas para cada loja.
 */
public class Bds0801 {

    // --- FILE SECTION ---
    // Classes para representar os records de arquivo

    /**
     * Representa um registro do Shop-File, que pode ser um cabeçalho (Header)
     * ou um registro de venda (Sale). A estrutura é determinada pelo
     * recordTypeCode.
     */
    static class ShopFileRecord {
        // SF-Rec-Type-Code PIC X.
        String recordTypeCode;

        // 88 SF-Header VALUE "H".
        public boolean isHeader() {
            return "H".equals(recordTypeCode);
        }

        // 88 SF-Sale VALUE "S".
        public boolean isSale() {
            return "S".equals(recordTypeCode);
        }

        // Campos do Header (SF-Details)
        // 02 SH-Shop-Id PIC X(5).
        String shShopId;
        // 02 SH-Shop-Location PIC X(30).
        String shShopLocation;

        // Campos da Venda (SF-Receipt)
        // 02 SR-Item-Id PIC X(8).
        String srItemId;
        // 02 SR-Qty-Sold PIC 9(3).
        int srQtySold;
        // 02 SR-Item-Cost PIC 999V99.
        BigDecimal srItemCost;

        /**
         * Analisa uma linha do arquivo de entrada e a converte em um objeto ShopFileRecord.
         * @param line A linha lida do arquivo.
         * @return Um objeto ShopFileRecord preenchido.
         */
        public static ShopFileRecord parse(String line) {
            if (line == null || line.length() < 1) {
                return null;
            }
            ShopFileRecord record = new ShopFileRecord();
            record.recordTypeCode = line.substring(0, 1);

            if (record.isHeader()) {
                record.shShopId = line.substring(1, 6);
                record.shShopLocation = line.substring(6, 36);
            } else if (record.isSale()) {
                record.srItemId = line.substring(1, 9);
                record.srQtySold = Integer.parseInt(line.substring(9, 12));
                // PIC 999V99 é um número de 5 dígitos com 2 casas decimais implícitas
                BigDecimal rawCost = new BigDecimal(line.substring(12, 17));
                record.srItemCost = rawCost.movePointLeft(2);
            }
            return record;
        }
    }

    // --- WORKING-STORAGE SECTION ---

    // WS-FILE-STATUS. COPY wsfst...
    // Em Java, o status do arquivo é tratado por exceções e verificação de nulo.
    private boolean wsShopFileEof = false;

    // 01 RPT-Shop-Sales-Total-Line.
    //    02 RPT-Shop-Id PIC X(5).
    private String rptShopId;
    //    02 RPT-Shop-Total PIC $$$$,$$9.99.
    private BigDecimal rptShopTotal;

    // 01 WS-Shop-Total PIC 9(5)V99 VALUE ZERO.
    private BigDecimal wsShopTotal = BigDecimal.ZERO;

    // Constantes de formatação para PIC $$$$,$$9.99
    private static final DecimalFormat CURRENCY_FORMAT = new DecimalFormat("$#,##0.00");

    // Variáveis de controle de arquivo
    private static final String SHOP_FILE_NAME = "SHOPFILE.DAT";
    private BufferedReader shopFileReader;
    private ShopFileRecord currentRecord;

    /**
     * Método principal que executa a lógica do programa COBOL.
     * Corresponde ao parágrafo 0000-Mainline.
     */
    public void run() {
        try {
            // PERFORM 1000-BOJ.
            boj();
            // A verificação de erro no BOJ pode impedir o processamento
            if (!wsShopFileEof) {
                // PERFORM 2000-Process.
                process();
            }
        } catch (IOException e) {
            System.err.println("Erro de I/O durante a execução: " + e.getMessage());
        } finally {
            // PERFORM 3000-EOJ.
            eoj();
        }
    }

    /**
     * Corresponde ao parágrafo 1000-BOJ (Beginning Of Job).
     * Abre o arquivo de entrada, lê o primeiro registro e verifica se é um cabeçalho.
     */
    private void boj() throws IOException {
        // OPEN INPUT Shop-File
        shopFileReader = new BufferedReader(new FileReader(SHOP_FILE_NAME));

        // READ Shop-File AT END SET WS-Shop-File-EOF TO TRUE
        readShopFile();

        // IF NOT SF-Header
        if (wsShopFileEof || (currentRecord != null && !currentRecord.isHeader())) {
            System.err.println("*** ERROR *** First Record not HEADER or file is empty.");
            // Emula o STOP RUN definindo a flag de fim de arquivo para
            // que o loop de processamento não seja executado.
            wsShopFileEof = true;
        }
    }

    /**
     * Corresponde ao parágrafo 2000-Process.
     * Executa o loop principal de processamento até o final do arquivo.
     */
    private void process() throws IOException {
        // PERFORM 5010-Summarize-Country-Sales UNTIL WS-Shop-File-EOF.
        while (!wsShopFileEof) {
            summarizeCountrySales();
        }
    }

    /**
     * Corresponde ao parágrafo 3000-EOJ (End Of Job).
     * Fecha o arquivo de entrada.
     */
    private void eoj() {
        // CLOSE Shop-File.
        if (shopFileReader != null) {
            try {
                shopFileReader.close();
            } catch (IOException e) {
                System.err.println("Erro ao fechar o arquivo: " + e.getMessage());
            }
        }
    }

    /**
     * Corresponde ao parágrafo 5010-Summarize-Country-Sales.
     * Processa todos os registros de venda para uma única loja.
     */
    private void summarizeCountrySales() throws IOException {
        // MOVE SH-Shop-Id TO RPT-Shop-Id
        rptShopId = currentRecord.shShopId;

        // MOVE ZEROS TO WS-Shop-Total
        wsShopTotal = BigDecimal.ZERO;

        // READ Shop-File
        readShopFile();

        // PERFORM 5020-Summarize-Shop-Sales UNTIL SF-Header OR WS-Shop-File-EOF
        while (!wsShopFileEof && (currentRecord != null && !currentRecord.isHeader())) {
            summarizeShopSales();
        }

        // MOVE WS-Shop-Total TO RPT-Shop-Total
        rptShopTotal = wsShopTotal;

        // DISPLAY RPT-Shop-Sales-Total-Line.
        displayShopSalesTotalLine();
    }

    /**
     * Corresponde ao parágrafo 5020-Summarize-Shop-Sales.
     * Acumula o total para um único registro de venda e lê o próximo registro.
     */
    private void summarizeShopSales() throws IOException {
        // COMPUTE WS-Shop-Total = WS-Shop-Total + (SR-Qty-Sold * SR-Item-Cost)
        BigDecimal quantity = new BigDecimal(currentRecord.srQtySold);
        BigDecimal lineTotal = currentRecord.srItemCost.multiply(quantity);
        wsShopTotal = wsShopTotal.add(lineTotal);

        // READ Shop-File
        readShopFile();
    }

    /**
     * Método auxiliar para encapsular a lógica de leitura e parsing do arquivo,
     * simulando a instrução READ do COBOL.
     */
    private void readShopFile() throws IOException {
        String line = shopFileReader.readLine();
        if (line == null) {
            wsShopFileEof = true;
            currentRecord = null;
        } else {
            currentRecord = ShopFileRecord.parse(line);
        }
    }

    /**
     * Formata e exibe a linha de total de vendas da loja,
     * simulando o DISPLAY de RPT-Shop-Sales-Total-Line.
     */
    private void displayShopSalesTotalLine() {
        // 02 FILLER PIC X(21) VALUE "Total sales for shop ".
        String filler1 = "Total sales for shop ";
        // 02 RPT-Shop-Id PIC X(5).
        String shopIdPart = rptShopId;
        // 02 RPT-Shop-Total PIC $$$$,$$9.99.
        String totalPart = formatCurrency(rptShopTotal);

        // Constrói a linha de relatório final
        String reportLine = filler1 + shopIdPart + " " + totalPart;
        System.out.println(reportLine);
    }

    /**
     * Formata um valor BigDecimal para o formato de moeda especificado.
     * @param value O valor a ser formatado.
     * @return A string formatada.
     */
    private String formatCurrency(BigDecimal value) {
        return CURRENCY_FORMAT.format(value);
    }

    /**
     * Ponto de entrada da aplicação Java.
     * @param args Argumentos da linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        System.out.println("Iniciando a execução do programa BDS0801 convertido...");
        new Bds0801().run();
        System.out.println("Execução concluída.");
    }
}