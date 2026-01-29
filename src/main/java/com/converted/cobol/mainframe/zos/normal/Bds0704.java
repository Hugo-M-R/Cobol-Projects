package com.converted.cobol.mainframe.zos.normal;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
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

    //<editor-fold desc="File and Record Structures">

    /**
     * Represents the record structure of the GadgetStockFile.
     * Corresponds to FD GadgetStockFile and 01 StockRec.
     */
    static class StockRec {
        private int gadgetId;
        private String gadgetName;
        private int qtyInStock;
        private BigDecimal price;

        /**
         * Parses a fixed-width string line into a StockRec object.
         * @param line The raw string line from the input file.
         * @return A populated StockRec object.
         */
        public static StockRec parse(String line) {
            StockRec rec = new StockRec();
            // 02 GadgetID         PIC 9(6).
            rec.gadgetId = Integer.parseInt(line.substring(0, 6).trim());
            // 02 GadgetName       PIC X(30).
            rec.gadgetName = line.substring(6, 36);
            // 02 QtyInStock       PIC 9(4).
            rec.qtyInStock = Integer.parseInt(line.substring(36, 40).trim());
            // 02 Price            PIC 9(4)V99.
            String priceStr = line.substring(40, 46);
            rec.price = new BigDecimal(priceStr).divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
            return rec;
        }
    }

    //</editor-fold>

    //<editor-fold desc="Working-Storage Variables">

    // Corresponds to WS-FILE-STATUS and the AT END clause
    private boolean wsGadgetEof = false;

    // Corresponds to FinalStockTotal PIC 9(6)V99.
    private BigDecimal finalStockTotal = BigDecimal.ZERO;

    // Corresponds to StockValue PIC 9(6)V99.
    private BigDecimal stockValue = BigDecimal.ZERO;

    // Represents the current record being processed from GadgetStockFile
    private StockRec stockRec;

    // File handler for GadgetStockFile
    private BufferedReader gadgetStockFile;

    //</editor-fold>

    //<editor-fold desc="Formatting Constants">

    // For PIC $$$,$$9.99
    private static final DecimalFormat CURRENCY_FORMAT = new DecimalFormat("$###,##0.00");

    //</editor-fold>

    /**
     * Main entry point for the application.
     * @param args Command line arguments (not used).
     */
    public static void main(String[] args) {
        // The filename is hardcoded as "GADGETS" in the COBOL ASSIGN clause.
        // Ensure a file named GADGETS exists in the execution directory.
        new Bds0704().run();
    }

    /**
     * Main execution logic, equivalent to 0000-Mainline in COBOL.
     */
    public void run() {
        try {
            // PERFORM 1000-Begin-Job.
            beginJob();
            // PERFORM 2000-Process.
            process();
        } catch (IOException e) {
            System.err.println("An error occurred during file processing: " + e.getMessage());
            e.printStackTrace();
        } finally {
            // PERFORM 3000-End-Job.
            endJob();
        }
    }

    /**
     * Corresponds to the 1000-Begin-Job paragraph.
     * Opens files and performs the initial read.
     * @throws IOException if an error occurs opening or reading the file.
     */
    private void beginJob() throws IOException {
        // OPEN INPUT GadgetStockFile.
        gadgetStockFile = new BufferedReader(new FileReader("GADGETS"));
        // READ GadgetStockFile AT END SET WS-Gadget-EOF TO TRUE
        readGadgetStockFile();
    }

    /**
     * Corresponds to the 2000-Process paragraph.
     * Processes records until the end of the file and then prints the total.
     * @throws IOException if an error occurs during file reading.
     */
    private void process() throws IOException {
        // PERFORM 5010-DisplayGadgetValues UNTIL WS-Gadget-EOF
        while (!wsGadgetEof) {
            displayGadgetValues();
        }

        // MOVE FinalStockTotal TO PrnFinalTotal.
        String prnFinalTotal = formatCurrency(finalStockTotal);

        // DISPLAY PrnFinalStockTotal.
        // 01 PrnFinalStockTotal.
        //    02 FILLER              PIC X(16) VALUE SPACES.
        //    02 FILLER              PIC X(16) VALUE "Stock Total:".
        //    02 PrnFinalTotal       PIC $$$,$$9.99.
        String finalTotalLine = String.format("%16s%-16s%11s", "", "Stock Total:", prnFinalTotal);
        System.out.println(finalTotalLine);
    }

    /**
     * Corresponds to the 3000-END-Job paragraph.
     * Closes the file.
     */
    private void endJob() {
        // CLOSE GadgetStockFile.
        if (gadgetStockFile != null) {
            try {
                gadgetStockFile.close();
            } catch (IOException e) {
                System.err.println("Failed to close file: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    /**
     * Corresponds to the 5010-DisplayGadgetValues paragraph.
     * Calculates and displays the value for a single stock record and reads the next one.
     * @throws IOException if an error occurs reading the next record.
     */
    private void displayGadgetValues() throws IOException {
        // COMPUTE StockValue = Price * QtyInStock
        stockValue = stockRec.price.multiply(new BigDecimal(stockRec.qtyInStock));

        // ADD StockValue TO FinalStockTotal
        finalStockTotal = finalStockTotal.add(stockValue);

        // MOVE GadgetName TO PrnGadgetName
        String prnGadgetName = stockRec.gadgetName;
        // MOVE StockValue TO PrnValue
        String prnValue = formatCurrency(stockValue);

        // DISPLAY PrnStockValue
        // 01 PrnStockValue.
        //    02 PrnGadgetName      PIC X(30).
        //    02 FILLER             PIC XX VALUE SPACES.
        //    02 PrnValue           PIC $$$,$$9.99.
        String stockValueLine = String.format("%-30s  %11s", prnGadgetName, prnValue);
        System.out.println(stockValueLine);

        // READ GadgetStockFile AT END SET WS-Gadget-EOF TO TRUE
        readGadgetStockFile();
    }

    /**
     * Helper method to read a line from the GadgetStockFile and parse it.
     * Sets the end-of-file flag if no more lines are available.
     * @throws IOException if a read error occurs.
     */
    private void readGadgetStockFile() throws IOException {
        String line = gadgetStockFile.readLine();
        if (line == null) {
            wsGadgetEof = true;
        } else {
            stockRec = StockRec.parse(line);
        }
    }

    /**
     * Formats a BigDecimal value into a currency string (e.g., $1,234.56).
     * Corresponds to PIC $$$,$$9.99.
     * @param value The BigDecimal value to format.
     * @return The formatted currency string.
     */
    private String formatCurrency(BigDecimal value) {
        return CURRENCY_FORMAT.format(value);
    }
}