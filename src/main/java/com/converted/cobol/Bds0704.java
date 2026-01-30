package com.converted.cobol;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;

/**
 * Converted from: BDS0704
 * REMARKS:
 * This IS an extension OF Michael Coughlan's
 * REPORT PROGRAM FROM the Apress book
 * "BEGINNING COBOL FOR Programers"
 * Chapter 7.
 * I have added a basic structure AND ERROR checking.
 */
public class Bds0704 {

    //<editor-fold desc="File Section Records">
    /**
     * Represents the record structure of the GadgetStockFile.
     * Corresponds to FD GadgetStockFile and 01 StockRec.
     */
    static class StockRec {
        // 02 GadgetID         PIC 9(6).
        private int gadgetId;
        // 02 GadgetName       PIC X(30).
        private String gadgetName;
        // 02 QtyInStock       PIC 9(4).
        private int qtyInStock;
        // 02 Price            PIC 9(4)V99.
        private BigDecimal price;

        public static StockRec parse(String line) {
            StockRec rec = new StockRec();
            rec.gadgetId = Integer.parseInt(line.substring(0, 6));
            rec.gadgetName = line.substring(6, 36);
            rec.qtyInStock = Integer.parseInt(line.substring(36, 40));
            // Price PIC 9(4)V99 is a 6-digit string with 2 implied decimal places
            rec.price = new BigDecimal(line.substring(40, 46)).scaleByPowerOfTen(-2);
            return rec;
        }
    }
    //</editor-fold>

    //<editor-fold desc="Working-Storage Section">
    // 01 WS-FILE-STATUS. (WS-Gadget-EOF)
    private boolean wsGadgetEof = false;

    // 01 FinalStockTotal        PIC 9(6)V99.
    private BigDecimal finalStockTotal;

    // 01 StockValue             PIC 9(6)V99.
    private BigDecimal stockValue;

    // Represents the current record being processed from the file
    private StockRec stockRec;

    // For formatting PIC $$$,$$9.99
    private static final DecimalFormat CURRENCY_FORMAT = new DecimalFormat("$#,##0.00");
    //</editor-fold>

    /**
     * Main execution method, corresponds to 0000-Mainline in COBOL.
     */
    public void run() {
        // The try-with-resources block handles OPEN and CLOSE of the file.
        try (BufferedReader gadgetStockFileReader = new BufferedReader(new FileReader("GADGETS"))) {
            perform1000BeginJob(gadgetStockFileReader);
            perform2000Process(gadgetStockFileReader);
            perform3000EndJob();
        } catch (IOException e) {
            System.err.println("Error processing file GADGETS: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Corresponds to the 1000-Begin-Job paragraph.
     * Initializes variables and performs the initial read.
     * @param reader The file reader.
     * @throws IOException If a read error occurs.
     */
    private void perform1000BeginJob(BufferedReader reader) throws IOException {
        // OPEN INPUT GadgetStockFile is handled by try-with-resources.
        finalStockTotal = BigDecimal.ZERO;
        
        // READ GadgetStockFile AT END SET WS-Gadget-EOF TO TRUE
        readGadgetStockFile(reader);
    }

    /**
     * Corresponds to the 2000-Process paragraph.
     * Processes records until the end of the file and then prints the total.
     * @param reader The file reader.
     * @throws IOException If a read error occurs.
     */
    private void perform2000Process(BufferedReader reader) throws IOException {
        // PERFORM 5010-DisplayGadgetValues UNTIL WS-Gadget-EOF
        while (!wsGadgetEof) {
            perform5010DisplayGadgetValues(reader);
        }
        
        // MOVE FinalStockTotal TO PrnFinalTotal.
        // DISPLAY PrnFinalStockTotal.
        System.out.println(formatFinalTotalLine(finalStockTotal));
    }

    /**
     * Corresponds to the 3000-End-Job paragraph.
     */
    private void perform3000EndJob() {
        // CLOSE GadgetStockFile is handled automatically by the try-with-resources block.
    }

    /**
     * Corresponds to the 5010-DisplayGadgetValues paragraph.
     * Calculates and displays the value for a single stock record.
     * @param reader The file reader for the next read operation.
     * @throws IOException If a read error occurs.
     */
    private void perform5010DisplayGadgetValues(BufferedReader reader) throws IOException {
        // COMPUTE StockValue = Price * QtyInStock
        stockValue = stockRec.price.multiply(new BigDecimal(stockRec.qtyInStock));
        stockValue = stockValue.setScale(2, RoundingMode.HALF_UP);

        // ADD StockValue TO FinalStockTotal
        finalStockTotal = finalStockTotal.add(stockValue);

        // MOVE GadgetName TO PrnGadgetName
        // MOVE StockValue TO PrnValue
        // DISPLAY PrnStockValue
        System.out.println(formatStockValueLine(stockRec.gadgetName, stockValue));

        // READ GadgetStockFile AT END SET WS-Gadget-EOF TO TRUE
        readGadgetStockFile(reader);
    }

    /**
     * Helper method to encapsulate the file read logic.
     * @param reader The file reader.
     * @throws IOException If a read error occurs.
     */
    private void readGadgetStockFile(BufferedReader reader) throws IOException {
        String line = reader.readLine();
        if (line == null) {
            wsGadgetEof = true;
        } else {
            stockRec = StockRec.parse(line);
        }
    }

    //<editor-fold desc="Formatting Methods">
    /**
     * Formats a detail line corresponding to PrnStockValue.
     * 01 PrnStockValue.
     *    02 PrnGadgetName      PIC X(30).
     *    02 FILLER             PIC XX VALUE SPACES.
     *    02 PrnValue           PIC $$$,$$9.99.
     * @param gadgetName The name of the gadget.
     * @param value The calculated stock value.
     * @return A formatted string for display.
     */
    private String formatStockValueLine(String gadgetName, BigDecimal value) {
        String formattedValue = formatCurrency(value);
        // Right-align the currency value in a field of 11 characters.
        return String.format("%-30s  %11s", gadgetName, formattedValue);
    }

    /**
     * Formats the final total line corresponding to PrnFinalStockTotal.
     * 01 PrnFinalStockTotal.
     *    02 FILLER              PIC X(16) VALUE SPACES.
     *    02 FILLER              PIC X(16) VALUE "Stock Total:".
     *    02 PrnFinalTotal       PIC $$$,$$9.99.
     * @param total The final stock total.
     * @return A formatted string for display.
     */
    private String formatFinalTotalLine(BigDecimal total) {
        String filler1 = " ".repeat(16);
        String filler2 = String.format("%-16s", "Stock Total:");
        String formattedTotal = formatCurrency(total);
        // Right-align the currency value in a field of 11 characters.
        return String.format("%s%s%11s", filler1, filler2, formattedTotal);
    }

    /**
     * Formats a BigDecimal value into a currency string like $1,234.56.
     * @param value The value to format.
     * @return The formatted currency string.
     */
    private String formatCurrency(BigDecimal value) {
        return CURRENCY_FORMAT.format(value);
    }
    //</editor-fold>

    /**
     * Entry point for the application.
     * @param args Command line arguments (not used).
     */
    public static void main(String[] args) {
        // STOP RUN in COBOL is equivalent to the main method returning.
        new Bds0704().run();
    }
}