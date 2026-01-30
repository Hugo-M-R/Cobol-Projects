package com.converted.cobol;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;

/**
 * Convertido de: BDS0802
 * Este programa processa um arquivo de vendas de lojas, totalizando as vendas
 * para cada loja e verificando a contagem de registros em um registro de rodapé.
 */
public class Bds0802 {

    // SECTION: Classes internas para estruturas de dados (FILE SECTION e WORKING-STORAGE)

    /**
     * Representa um registro genérico do Shop-File.
     * Usando uma interface selada para modelar os diferentes tipos de registro.
     */
    private sealed interface ShopFileRecord permits ShopHeader, ShopSale, ShopFooter, InvalidRecord {
    }

    /**
     * COBOL: 01 Shop-Details (quando SF-Rec-Type = 'H')
     */
    private record ShopHeader(String shopId, String shopLocation) implements ShopFileRecord {
    }

    /**
     * COBOL: 01 Sales-Receipt
     */
    private record ShopSale(String recType, String itemId, int qtySold, BigDecimal itemCost) implements ShopFileRecord {
    }

    /**
     * COBOL: 01 Shop-Sales-Count
     */
    private record ShopFooter(String recType, int recCount) implements ShopFileRecord {
    }

    /**
     * Para representar linhas que não podem ser parseadas.
     */
    private record InvalidRecord() implements ShopFileRecord {
    }

    // SECTION: Variáveis de trabalho (WORKING-STORAGE SECTION)

    // COBOL: 01 WS-FILE-STATUS
    private boolean wsShopFileEof = false;

    // COBOL: 01 WS-Shop-Total PIC 9(5)V99.
    private BigDecimal wsShopTotal;

    // COBOL: 01 WS-Actual-Count PIC 9(5).
    private int wsActualCount;

    // Variáveis para manter o estado do processamento
    private BufferedReader shopFileReader;
    private ShopFileRecord currentRecord;
    private String currentLine;

    // Constantes de formatação para PIC editados
    // COBOL: RPT-Shop-Total PIC $$$$,$$9.99
    private static final DecimalFormat CURRENCY_FORMAT = new DecimalFormat("$#,##0.00");

    /**
     * Ponto de entrada do programa.
     * @param args Argumentos da linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        // O nome do arquivo é derivado do comando ASSIGN TO SHOPFILE no COBOL.
        // Pode ser passado como argumento se necessário: args.length > 0 ? args[0] : "SHOPFILE"
        new Bds0802().run("SHOPFILE");
    }

    /**
     * COBOL: 0000-Mainline
     * Orquestra a execução do programa.
     * @param filename O nome do arquivo de entrada.
     */
    public void run(String filename) {
        try {
            perform1000Boj(filename);
            perform2000Process();
        } catch (IOException e) {
            System.err.println("Erro de I/O ao processar o arquivo: " + e.getMessage());
            e.printStackTrace();
        } finally {
            perform3000Eoj();
        }
    }

    /**
     * COBOL: 1000-BOJ (Beginning of Job)
     * Abre o arquivo de entrada e realiza a primeira leitura.
     * @param filename O nome do arquivo a ser aberto.
     * @throws IOException Se ocorrer um erro ao abrir o arquivo.
     */
    private void perform1000Boj(String filename) throws IOException {
        // COBOL: OPEN INPUT Shop-File
        shopFileReader = new BufferedReader(new FileReader(filename));
        // COBOL: PERFORM 5000-Read-Shop-File (leitura inicial)
        perform5000ReadShopFile();
    }

    /**
     * COBOL: 2000-Process
     * Processa os registros do arquivo até o final.
     */
    private void perform2000Process() {
        // COBOL: PERFORM 2010-Summarize-Country-Sales UNTIL WS-Shop-File-EOF
        while (!wsShopFileEof) {
            perform2010SummarizeShopSales();
        }
    }

    /**
     * COBOL: 2010-Summarize-Country-Sales
     * Processa um bloco de registros para uma única loja, do cabeçalho ao rodapé.
     */
    private void perform2010SummarizeShopSales() {
        if (!(currentRecord instanceof ShopHeader header)) {
            System.err.println("Erro: Bloco de loja esperado para começar com um registro de cabeçalho ('H'). Linha: " + currentLine);
            // Pula para o próximo registro para tentar se recuperar
            perform5000ReadShopFile();
            return;
        }

        // COBOL: MOVE SF-Shop-Id TO RPT-Shop-Id, RPT-ERR-Shop-Id
        String rptShopId = header.shopId();
        String rptErrShopId = header.shopId();

        // COBOL: MOVE ZEROS TO WS-Shop-Total
        wsShopTotal = BigDecimal.ZERO;

        // COBOL: PERFORM 5000-Read-Shop-File
        perform5000ReadShopFile();

        // COBOL: PERFORM 2020-Summarize-Shop-Sales VARYING WS-Actual-Count FROM 0 BY 1 UNTIL SF-Shop-Footer
        wsActualCount = 0;
        while (!(currentRecord instanceof ShopFooter) && !wsShopFileEof) {
            perform2020SummarizeShopSales();
            wsActualCount++;
        }

        if (currentRecord instanceof ShopFooter footer) {
            // COBOL: IF SC-Rec-Count = WS-Actual-Count
            if (footer.recCount() == wsActualCount) {
                // COBOL: MOVE WS-Shop-Total TO RPT-Shop-Total
                String rptShopTotal = formatCurrency(wsShopTotal);
                // COBOL: DISPLAY RPT-Shop-Sales-Total
                // 01 RPT-Shop-Sales-Total.
                //    02 FILLER            PIC X(21) VALUE "Total sales for shop ".
                //    02 RPT-Shop-Id       PIC X(5).
                //    02 RPT-Shop-Total    PIC $$$$,$$9.99.
                System.out.printf("Total sales for shop %s %s%n", rptShopId, rptShopTotal);
            } else {
                // COBOL: MOVE SC-Rec-Count TO RPT-ERR-Rec-Count
                int rptErrRecCount = footer.recCount();
                // COBOL: MOVE WS-Actual-Count TO RPT-ERR-Actual-Count
                int rptErrActualCount = wsActualCount;
                // COBOL: DISPLAY RPT-Error-Message
                // 01 RPT-Error-Message.
                //    02 FILLER                PIC X(15) VALUE "Error on Shop: ".
                //    02 RPT-ERR-Shop-Id       PIC X(5).
                //    02 FILLER                PIC X(10) VALUE " RCount = ".
                //    02 RPT-ERR-Rec-Count     PIC 9(5).
                //    02 FILLER                PIC X(10) VALUE " ACount = ".
                //    02 RPT-ERR-Actual-Count  PIC 9(5).
                System.out.printf("Error on Shop: %s RCount = %05d ACount = %05d%n",
                        rptErrShopId, rptErrRecCount, rptErrActualCount);
            }
            // COBOL: PERFORM 5000-Read-Shop-File (lê o próximo cabeçalho ou EOF)
            perform5000ReadShopFile();
        } else if (!wsShopFileEof) {
            System.err.println("Erro: Rodapé ('F') esperado para a loja " + rptShopId + " mas não encontrado.");
        }
    }

    /**
     * COBOL: 2020-Summarize-Shop-Sales
     * Processa um único registro de venda e lê o próximo registro.
     */
    private void perform2020SummarizeShopSales() {
        if (currentRecord instanceof ShopSale sale) {
            // COBOL: COMPUTE WS-Shop-Total = WS-Shop-Total + (SR-Qty-Sold * SR-Item-Cost)
            BigDecimal quantity = new BigDecimal(sale.qtySold());
            BigDecimal saleAmount = sale.itemCost().multiply(quantity);
            wsShopTotal = wsShopTotal.add(saleAmount);
        } else {
            System.err.println("Aviso: Registro de venda ('S') esperado, mas encontrado outro tipo. Linha: " + currentLine);
        }
        // COBOL: PERFORM 5000-Read-Shop-File
        perform5000ReadShopFile();
    }

    /**
     * COBOL: 3000-EOJ (End of Job)
     * Fecha o arquivo de entrada.
     */
    private void perform3000Eoj() {
        // COBOL: CLOSE Shop-File
        if (shopFileReader != null) {
            try {
                shopFileReader.close();
            } catch (IOException e) {
                System.err.println("Erro ao fechar o arquivo: " + e.getMessage());
            }
        }
    }

    /**
     * COBOL: 5000-Read-Shop-File
     * Lê uma linha do arquivo e a converte para o objeto de registro apropriado.
     */
    private void perform5000ReadShopFile() {
        try {
            // COBOL: READ Shop-File AT END SET WS-Shop-File-EOF TO TRUE
            currentLine = shopFileReader.readLine();
            if (currentLine == null) {
                wsShopFileEof = true;
                currentRecord = null;
                return;
            }

            if (currentLine.isEmpty()) {
                currentRecord = new InvalidRecord();
                return;
            }

            char recType = currentLine.charAt(0);
            switch (recType) {
                case 'H': // SF-Shop-Header
                    // 02 SF-Rec-Type            PIC X.
                    // 02 SF-Shop-Id             PIC X(5).
                    // 02 SF-Shop-Location       PIC X(30).
                    String shopId = safeSubstring(currentLine, 1, 6);
                    String shopLocation = safeSubstring(currentLine, 6, 36);
                    currentRecord = new ShopHeader(shopId, shopLocation);
                    break;

                case 'S': // SF-Shop-Sale
                    // 02 SF-Rec-Type            PIC X.
                    // 02 SR-Item-Id             PIC X(8).
                    // 02 SR-Qty-Sold            PIC 9(3).
                    // 02 SR-Item-Cost           PIC 999V99.
                    String itemId = safeSubstring(currentLine, 1, 9);
                    int qtySold = Integer.parseInt(safeSubstring(currentLine, 9, 12));
                    // PIC 999V99 é um número de 5 dígitos com 2 casas decimais
                    BigDecimal itemCost = new BigDecimal(safeSubstring(currentLine, 12, 17))
                            .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
                    currentRecord = new ShopSale(String.valueOf(recType), itemId, qtySold, itemCost);
                    break;

                case 'F': // SF-Shop-Footer
                    // 02 SF-Rec-Type            PIC X.
                    // 02 SC-Rec-Count           PIC 9(5).
                    int recCount = Integer.parseInt(safeSubstring(currentLine, 1, 6));
                    currentRecord = new ShopFooter(String.valueOf(recType), recCount);
                    break;

                default:
                    System.err.println("Tipo de registro desconhecido: " + recType + " na linha: " + currentLine);
                    currentRecord = new InvalidRecord();
                    break;
            }
        } catch (IOException e) {
            System.err.println("Erro de leitura do arquivo: " + e.getMessage());
            wsShopFileEof = true;
            currentRecord = null;
        } catch (NumberFormatException | StringIndexOutOfBoundsException e) {
            System.err.println("Erro de parsing na linha: '" + currentLine + "'. " + e.getMessage());
            currentRecord = new InvalidRecord();
        }
    }

    // SECTION: Métodos de formatação e utilitários

    /**
     * Formata um valor BigDecimal para o formato de moeda.
     * COBOL: PIC $$$$,$$9.99
     * @param value O valor a ser formatado.
     * @return A string formatada.
     */
    private String formatCurrency(BigDecimal value) {
        return CURRENCY_FORMAT.format(value);
    }

    /**
     * Um método de substring seguro que preenche com espaços se a string for muito curta.
     * @param s A string original.
     * @param beginIndex O índice inicial (inclusivo).
     * @param endIndex O índice final (exclusivo).
     * @return A substring resultante.
     */
    private String safeSubstring(String s, int beginIndex, int endIndex) {
        int len = s.length();
        if (beginIndex >= len) {
            return "";
        }
        int realEndIndex = Math.min(endIndex, len);
        return s.substring(beginIndex, realEndIndex);
    }
}