package com.converted.cobol.mainframe.zos.normal;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.DecimalFormat;

/**
 * Convertido de: BDS0704
 * REMARKS:
 * This IS an extension OF Michael Coughlan's
 * REPORT PROGRAM FROM the Apress book
 * "BEGINNING COBOL FOR Programers"
 * Chapter 7.
 * I have added a basic structure AND ERROR checking.
 */
public class Bds0704 {

    // --- FILE SECTION ---

    /**
     * Represents the StockRec layout from FD GadgetStockFile.
     * 01 StockRec.
     *   02 GadgetID         PIC 9(6).
     *   02 GadgetName       PIC X(30).
     *   02 QtyInStock       PIC 9(4).
     *   02 Price            PIC 9(4)V99.
     */
    private static class StockRec {
        String gadgetId;
        String gadgetName;
        int qtyInStock;
        BigDecimal price;

        /**
         * Parses a fixed-length string record into a StockRec object.
         * @param line The raw string line from the input file.
         * @return A populated StockRec object.
         */
        public static StockRec parse(String line) {
            if (line.length() < 46) {
                throw new IllegalArgumentException("Record length is too short. Expected 46, got " + line.length());
            }
            StockRec rec = new StockRec();
            rec.gadgetId = line.substring(0, 6);
            rec.gadgetName = line.substring(6, 36).trim();
            rec.qtyInStock = Integer.parseInt(line.substring(36, 40));
            // Price is PIC 9(4)V99, meaning 6 digits with 2 decimal places.
            rec.price = new BigDecimal(line.substring(40, 46)).movePointLeft(2);
            return rec;
        }
    }

    // --- WORKING-STORAGE SECTION ---

    // 01 FinalStockTotal PIC 9(6)V99
    private BigDecimal finalStockTotal = BigDecimal.ZERO;

    // 01 StockValue PIC 9(6)V99 -> Mapped to a local variable in displayGadgetValues

    // WS-Gadget-EOF flag is handled by checking reader.readLine() for null

    // For formatting PIC $$$,$$9.99
    private static final DecimalFormat CURRENCY_FORMAT = new DecimalFormat("$###,##0.00");
    
    // Input file name from 'ASSIGN TO GADGETS'
    private static final String GADGET_STOCK_FILE_NAME = "GADGETS.dat";

    /**
     * Ponto de entrada da aplicação.
     * @param args Argumentos da linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        // Helper to create a dummy input file if it doesn't exist, making the program runnable.
        createDummyInputFile();
        new Bds0704().run();
    }

    /**
     * Método principal que executa a lógica do programa COBOL.
     * Equivalente a 0000-Mainline.
     */
    public void run() {
        // The COBOL paragraphs are mapped to method calls.
        // The try-with-resources block handles OPEN and CLOSE (1000-Begin-Job and 3000-End-Job).
        try {
            // PERFORM 1000-Begin-Job (OPEN)
            try (BufferedReader gadgetStockFileReader = new BufferedReader(new FileReader(GADGET_STOCK_FILE_NAME))) {
                // PERFORM 2000-Process
                process(gadgetStockFileReader);
            }
            // PERFORM 3000-End-Job (CLOSE) is handled automatically by try-with-resources.
        } catch (IOException e) {
            System.err.println("Error processing file: " + e.getMessage());
            // In COBOL, this would check WS-Gadget-Status.
        } catch (NumberFormatException | IllegalArgumentException e) {
            System.err.println("Error parsing data: " + e.getMessage());
        }
    }

    /**
     * Processa os registros do arquivo de entrada.
     * Equivalente a 2000-Process.
     * @param reader O leitor para o arquivo de entrada.
     * @throws IOException Se ocorrer um erro de I/O.
     */
    private void process(BufferedReader reader) throws IOException {
        // Initial READ from 1000-Begin-Job
        String currentLine = reader.readLine();

        // PERFORM 5010-DisplayGadgetValues UNTIL WS-Gadget-EOF
        while (currentLine != null) {
            StockRec stockRec = StockRec.parse(currentLine);
            displayGadgetValues(stockRec);
            
            // Subsequent READs from 5010-DisplayGadgetValues
            currentLine = reader.readLine();
        }

        // MOVE FinalStockTotal TO PrnFinalTotal.
        // DISPLAY PrnFinalStockTotal.
        printFinalTotal();
    }

    /**
     * Processa um único registro, calcula valores e exibe a linha de detalhe.
     * Equivalente a 5010-DisplayGadgetValues.
     * @param stockRec O registro de estoque a ser processado.
     */
    private void displayGadgetValues(StockRec stockRec) {
        // COMPUTE StockValue = Price * QtyInStock
        BigDecimal stockValue = stockRec.price.multiply(new BigDecimal(stockRec.qtyInStock));

        // ADD StockValue TO FinalStockTotal
        this.finalStockTotal = this.finalStockTotal.add(stockValue);

        // MOVE GadgetName TO PrnGadgetName
        // MOVE StockValue TO PrnValue
        // DISPLAY PrnStockValue
        // 01 PrnStockValue.
        //    02 PrnGadgetName      PIC X(30).
        //    02 FILLER             PIC XX VALUE SPACES.
        //    02 PrnValue           PIC $$$,$$9.99.
        String prnGadgetName = String.format("%-30s", stockRec.gadgetName);
        String filler1 = "  ";
        String prnValue = formatCurrency(stockValue);
        System.out.println(prnGadgetName + filler1 + prnValue);
    }

    /**
     * Imprime a linha de total final, formatada conforme PrnFinalStockTotal.
     */
    private void printFinalTotal() {
        // 01 PrnFinalStockTotal.
        //    02 FILLER              PIC X(16) VALUE SPACES.
        //    02 FILLER              PIC X(16) VALUE "Stock Total:".
        //    02 PrnFinalTotal       PIC $$$,$$9.99.
        String filler1 = " ".repeat(16);
        String filler2 = String.format("%-16s", "Stock Total:");
        String prnFinalTotal = formatCurrency(this.finalStockTotal);
        System.out.println(filler1 + filler2 + prnFinalTotal);
    }

    /**
     * Formata um valor BigDecimal para o formato de moeda $$$,$$9.99.
     * A largura total do campo é 10 caracteres.
     * @param value O valor a ser formatado.
     * @return A string formatada.
     */
    private String formatCurrency(BigDecimal value) {
        return String.format("%10s", CURRENCY_FORMAT.format(value));
    }

    /**
     * Cria um arquivo de entrada de exemplo (GADGETS.dat) se ele não existir.
     * Isso torna a classe Java imediatamente executável para fins de demonstração.
     */
    private static void createDummyInputFile() {
        File file = new File(GADGET_STOCK_FILE_NAME);
        if (!file.exists()) {
            System.out.println("INFO: Dummy input file not found. Creating " + GADGET_STOCK_FILE_NAME);
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
                // Record format: GadgetID(6) GadgetName(30) QtyInStock(4) Price(6 -> 9(4)V99)
                writer.write("000001Widget Alpha                  0100012345\n"); // 100 * 123.45
                writer.write("000002Gizmo Beta                    0050009999\n"); // 50 * 99.99
                writer.write("000003Thingamajig Gamma             0250000550\n"); // 250 * 5.50
                writer.write("000004Doodad Delta                  1200000100\n"); // 1200 * 1.00
            } catch (IOException e) {
                System.err.println("ERROR: Could not create dummy input file: " + e.getMessage());
            }
        }
    }
}