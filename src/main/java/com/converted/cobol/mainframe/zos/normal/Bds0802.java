package com.converted.cobol.mainframe.zos.normal;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;

/**
 * Convertido de: BDS0802
 */
public class Bds0802 {

    // --- FILE SECTION Data Structures ---

    /**
     * Base interface for records in Shop-File.
     */
    interface ShopFileRecord {
        char getRecType();
    }

    /**
     * Represents the Shop-Details record (Header).
     * 01  Shop-Details.
     *     02 SF-Rec-Type            PIC X.
     *        88 SF-Shop-Header      VALUE "H".
     *     02 SF-Shop-Id             PIC X(5).
     *     02 SF-Shop-Location       PIC X(30).
     */
    static class ShopHeader implements ShopFileRecord {
        private final char recType;
        private final String shopId;
        private final String shopLocation;

        public ShopHeader(char recType, String shopId, String shopLocation) {
            this.recType = recType;
            this.shopId = shopId;
            this.shopLocation = shopLocation;
        }

        public static ShopHeader fromString(String line) {
            return new ShopHeader(
                line.charAt(0),
                line.substring(1, 6),
                line.substring(6, 36)
            );
        }

        @Override
        public char getRecType() { return recType; }
        public String getShopId() { return shopId; }
    }

    /**
     * Represents the Sales-Receipt record.
     * 01  Sales-Receipt.
     *     02 SF-Rec-Type            PIC X.
     *        88 SF-Shop-Sale        VALUE "S".
     *     02 SR-Item-Id             PIC X(8).
     *     02 SR-Qty-Sold            PIC 9(3).
     *     02 SR-Item-Cost           PIC 999V99.
     */
    static class SalesReceipt implements ShopFileRecord {
        private final char recType;
        private final String itemId;
        private final int qtySold;
        private final BigDecimal itemCost;

        public SalesReceipt(char recType, String itemId, int qtySold, BigDecimal itemCost) {
            this.recType = recType;
            this.itemId = itemId;
            this.qtySold = qtySold;
            this.itemCost = itemCost;
        }

        public static SalesReceipt fromString(String line) {
            return new SalesReceipt(
                line.charAt(0),
                line.substring(1, 9),
                Integer.parseInt(line.substring(9, 12)),
                new BigDecimal(line.substring(12, 17)).divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP)
            );
        }

        @Override
        public char getRecType() { return recType; }
        public int getQtySold() { return qtySold; }
        public BigDecimal getItemCost() { return itemCost; }
    }

    /**
     * Represents the Shop-Sales-Count record (Footer).
     * 01  Shop-Sales-Count.
     *     02 SF-Rec-Type            PIC X.
     *        88 SF-Shop-Footer      VALUE "F".
     *     02 SC-Rec-Count           PIC 9(5).
     */
    static class ShopSalesCount implements ShopFileRecord {
        private final char recType;
        private final int recCount;

        public ShopSalesCount(char recType, int recCount) {
            this.recType = recType;
            this.recCount = recCount;
        }

        public static ShopSalesCount fromString(String line) {
            return new ShopSalesCount(
                line.charAt(0),
                Integer.parseInt(line.substring(1, 6))
            );
        }

        @Override
        public char getRecType() { return recType; }
        public int getRecCount() { return recCount; }
    }

    // --- WORKING-STORAGE SECTION ---

    // WS-FILE-STATUS is handled by wsShopFileEof and IOException
    private boolean wsShopFileEof = false;

    // WS-Shop-Total PIC 9(5)V99
    private BigDecimal wsShopTotal;

    // WS-Actual-Count PIC 9(5)
    private int wsActualCount;

    // --- File Handling ---
    private BufferedReader shopFile;
    private ShopFileRecord currentRecord;

    // --- Formatting Constants ---
    // For RPT-Shop-Total PIC $$$$,$$9.99
    private static final DecimalFormat CURRENCY_FORMAT = new DecimalFormat("$#,##0.00");

    /**
     * Main execution method, equivalent to PROCEDURE DIVISION.
     */
    public void run() {
        // The COBOL 'ASSIGN TO SHOPFILE' is mapped to "SHOPFILE.dat"
        try (BufferedReader reader = new BufferedReader(new FileReader("SHOPFILE.dat"))) {
            this.shopFile = reader;
            // Corresponds to 0000-Mainline
            boj1000();
            process2000();
            eoj3000();
        } catch (IOException e) {
            System.err.println("Error processing file: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Corresponds to 1000-BOJ paragraph.
     * Beginning of Job processing.
     */
    private void boj1000() throws IOException {
        // OPEN INPUT Shop-File is handled by try-with-resources
        readShopFile5000();
    }

    /**
     * Corresponds to 2000-Process paragraph.
     * Processes records until end of file.
     */
    private void process2000() throws IOException {
        // PERFORM 2010-Summarize-Country-Sales UNTIL WS-Shop-File-EOF
        while (!wsShopFileEof) {
            summarizeCountrySales2010();
        }
    }

    /**
     * Corresponds to 2010-Summarize-Country-Sales paragraph.
     * Processes one complete shop block (Header, Sales, Footer).
     */
    private void summarizeCountrySales2010() throws IOException {
        if (!(currentRecord instanceof ShopHeader)) {
            System.err.println("Error: Expected a Shop Header record ('H'), but found: " + (currentRecord != null ? currentRecord.getRecType() : "EOF"));
            wsShopFileEof = true; // Prevent infinite loop
            return;
        }
        ShopHeader header = (ShopHeader) currentRecord;
        String rptShopId = header.getShopId();

        wsShopTotal = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

        readShopFile5000();

        // PERFORM 2020-Summarize-Shop-Sales VARYING WS-Actual-Count FROM 0 BY 1 UNTIL SF-Shop-Footer
        wsActualCount = 0;
        while (!wsShopFileEof && currentRecord.getRecType() == 'S') {
            summarizeShopSales2020();
            wsActualCount++;
        }

        if (!wsShopFileEof && currentRecord.getRecType() == 'F') {
            ShopSalesCount footer = (ShopSalesCount) currentRecord;

            if (footer.getRecCount() == wsActualCount) {
                // MOVE WS-Shop-Total TO RPT-Shop-Total and DISPLAY RPT-Shop-Sales-Total
                System.out.println("Total sales for shop " + rptShopId + " " + formatCurrency(wsShopTotal));
            } else {
                // DISPLAY RPT-Error-Message
                System.out.println("Error on Shop: " + rptShopId + " RCount = " +
                                   String.format("%05d", footer.getRecCount()) + " ACount = " +
                                   String.format("%05d", wsActualCount));
            }
            readShopFile5000(); // Read the next header or EOF
        } else {
             System.err.println("Error: Expected a Shop Footer record ('F') for shop " + rptShopId + ", but found: " + (currentRecord != null ? currentRecord.getRecType() : "EOF"));
             wsShopFileEof = true; // Prevent infinite loop
        }
    }

    /**
     * Corresponds to 2020-Summarize-Shop-Sales paragraph.
     * Processes a single sales record.
     */
    private void summarizeShopSales2020() throws IOException {
        if (currentRecord instanceof SalesReceipt) {
            SalesReceipt sale = (SalesReceipt) currentRecord;
            // COMPUTE WS-Shop-Total = WS-Shop-Total + (SR-Qty-Sold * SR-Item-Cost)
            BigDecimal quantity = new BigDecimal(sale.getQtySold());
            BigDecimal saleAmount = quantity.multiply(sale.getItemCost());
            wsShopTotal = wsShopTotal.add(saleAmount);
        }
        readShopFile5000();
    }

    /**
     * Corresponds to 3000-EOJ paragraph.
     * End of Job processing.
     */
    private void eoj3000() {
        // CLOSE Shop-File is handled by try-with-resources
    }

    /**
     * Corresponds to 5000-Read-Shop-File paragraph.
     * Reads and parses the next record from the input file.
     */
    private void readShopFile5000() throws IOException {
        String line = shopFile.readLine();
        if (line == null) {
            wsShopFileEof = true;
            currentRecord = null;
            return;
        }

        if (line.isEmpty()) {
            readShopFile5000(); // Skip empty lines
            return;
        }

        char recType = line.charAt(0);
        try {
            switch (recType) {
                case 'H': // SF-Shop-Header
                    currentRecord = ShopHeader.fromString(line);
                    break;
                case 'S': // SF-Shop-Sale
                    currentRecord = SalesReceipt.fromString(line);
                    break;
                case 'F': // SF-Shop-Footer
                    currentRecord = ShopSalesCount.fromString(line);
                    break;
                default:
                    System.err.println("Warning: Unknown record type '" + recType + "' found. Skipping line: " + line);
                    readShopFile5000(); // Read next line to avoid getting stuck
                    break;
            }
        } catch (Exception e) {
            System.err.println("Error parsing line: \"" + line + "\"");
            throw new IOException("Failed to parse record", e);
        }
    }

    /**
     * Formats a BigDecimal value into the currency format $$$$,$$9.99.
     * @param value The value to format.
     * @return The formatted string.
     */
    private String formatCurrency(BigDecimal value) {
        return CURRENCY_FORMAT.format(value);
    }

    /**
     * Entry point for the application.
     * @param args Command line arguments (not used).
     */
    public static void main(String[] args) {
        new Bds0802().run();
    }
}