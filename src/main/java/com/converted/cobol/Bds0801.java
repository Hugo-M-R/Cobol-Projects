package com.converted.cobol;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.DecimalFormat;

/**
 * Convertido de: BDS0801
 */
public class Bds0801 {

    // --- FILE SECTION Classes ---

    /**
     * Base class for records in Shop-File, representing FD Shop-File.
     */
    abstract static class ShopFileRecord {
        protected String rawLine;

        protected ShopFileRecord(String rawLine) {
            this.rawLine = rawLine;
        }

        public char getRecordTypeCode() {
            if (rawLine == null || rawLine.isEmpty()) {
                return '\0';
            }
            return rawLine.charAt(0);
        }

        /**
         * Parses a line from the file into the correct record type.
         */
        public static ShopFileRecord parse(String line) {
            if (line == null || line.isEmpty()) {
                return null;
            }
            char recordType = line.charAt(0);
            switch (recordType) {
                case 'H':
                    return new ShopHeaderRecord(line);
                case 'S':
                    return new ShopSaleRecord(line);
                default:
                    System.err.println("Warning: Skipping unknown record type '" + recordType + "'");
                    return new UnknownRecord(line);
            }
        }
    }

    /**
     * Represents the Header record layout (01 SF-Details).
     * 88 SF-Header VALUE "H".
     */
    static class ShopHeaderRecord extends ShopFileRecord {
        // 02 SH-Shop-Id           PIC X(5).
        private final String shShopId;
        // 02 SH-Shop-Location     PIC X(30).
        private final String shShopLocation;

        public ShopHeaderRecord(String line) {
            super(line);
            // Fixed-length parsing based on COBOL layout
            this.shShopId = line.substring(1, 6);
            this.shShopLocation = line.substring(6, 36);
        }

        public String getShShopId() {
            return shShopId;
        }
    }

    /**
     * Represents the Sale record layout (01 SF-Receipt).
     * 88 SF-Sale VALUE "S".
     */
    static class ShopSaleRecord extends ShopFileRecord {
        // 02 SR-Item-Id           PIC X(8).
        private final String srItemId;
        // 02 SR-Qty-Sold          PIC 9(3).
        private final int srQtySold;
        // 02 SR-Item-Cost         PIC 999V99.
        private final BigDecimal srItemCost;

        public ShopSaleRecord(String line) {
            super(line);
            // Fixed-length parsing based on COBOL layout
            this.srItemId = line.substring(1, 9);
            this.srQtySold = Integer.parseInt(line.substring(9, 12));
            // PIC 999V99 is 5 digits with 2 implied decimal places
            String costStr = line.substring(12, 17);
            this.srItemCost = new BigDecimal(costStr).scaleByPowerOfTen(-2);
        }

        public int getSrQtySold() {
            return srQtySold;
        }

        public BigDecimal getSrItemCost() {
            return srItemCost;
        }
    }
    
    /**
     * Represents an unknown record type to handle gracefully.
     */
    static class UnknownRecord extends ShopFileRecord {
        public UnknownRecord(String line) {
            super(line);
        }
    }

    // --- WORKING-STORAGE SECTION ---

    // 01 WS-FILE-STATUS.
    // Mapped to IOException and a boolean flag for EOF (WS-Shop-File-EOF)
    private boolean wsShopFileEof = false;

    // 01 WS-Shop-Total           PIC 9(5)V99 VALUE ZERO.
    private BigDecimal wsShopTotal = BigDecimal.ZERO;

    // Implicit variables for file handling and current record state
    private BufferedReader shopFileReader;
    private ShopFileRecord currentRecord;

    // For RPT-Shop-Sales-Total-Line formatting
    // RPT-Shop-Total   PIC $$$$,$$9.99.
    private static final DecimalFormat SHOP_TOTAL_FORMAT = new DecimalFormat("$#,##0.00");

    /**
     * Ponto de entrada.
     */
    public static void main(String[] args) {
        String fileName = (args.length > 0) ? args[0] : "SHOPFILE";
        new Bds0801().run(fileName);
    }

    /**
     * Método principal, equivalente ao `0000-Mainline`.
     */
    public void run(String fileName) {
        // OPEN and CLOSE are handled by try-with-resources, covering 1000-BOJ and 3000-EOJ
        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
            this.shopFileReader = reader;

            // PERFORM 1000-BOJ.
            if (boj1000()) {
                // PERFORM 2000-Process.
                process2000();
            }
            // PERFORM 3000-EOJ is implicitly called by try-with-resources .close()

        } catch (FileNotFoundException e) {
            System.err.println("*** ERROR *** Input file not found: " + fileName);
        } catch (IOException e) {
            System.err.println("An I/O error occurred: " + e.getMessage());
        }
    }

    /**
     * Equivalente ao parágrafo `1000-BOJ`.
     * Beginning of Job: Performs initial read and validation.
     * @return true if successful, false on critical error.
     */
    private boolean boj1000() throws IOException {
        // OPEN INPUT Shop-File (handled in run method)

        // READ Shop-File AT END ...
        readShopFile();

        // IF NOT SF-Header
        if (wsShopFileEof || !(currentRecord instanceof ShopHeaderRecord)) {
            System.err.println("*** ERROR *** First Record not HEADER.");
            // PERFORM 3000-EOJ (handled by finally block)
            // STOP RUN (achieved by returning false)
            return false;
        }
        return true;
    }

    /**
     * Equivalente ao parágrafo `2000-Process`.
     * Main processing loop.
     */
    private void process2000() throws IOException {
        // PERFORM 5010-Summarize-Country-Sales UNTIL WS-Shop-File-EOF.
        while (!wsShopFileEof) {
            summarizeCountrySales5010();
        }
    }

    /**
     * Equivalente ao parágrafo `3000-EOJ`.
     * End of Job: This logic is now handled by the try-with-resources block in run().
     */
    private void eoj3000() {
        // CLOSE Shop-File (Handled by try-with-resources)
    }

    /**
     * Equivalente ao parágrafo `5010-Summarize-Country-Sales`.
     * Processes all records for a single shop (control break logic).
     */
    private void summarizeCountrySales5010() throws IOException {
        // This paragraph is entered when currentRecord is a ShopHeaderRecord
        ShopHeaderRecord header = (ShopHeaderRecord) currentRecord;

        // MOVE SH-Shop-Id  TO RPT-Shop-Id
        String rptShopId = header.getShShopId();

        // MOVE ZEROS TO WS-Shop-Total
        wsShopTotal = BigDecimal.ZERO;

        // READ Shop-File (Read-ahead for the sales processing loop)
        readShopFile();

        // PERFORM 5020-Summarize-Shop-Sales UNTIL SF-Header OR WS-Shop-File-EOF
        while (!wsShopFileEof && currentRecord instanceof ShopSaleRecord) {
            summarizeShopSales5020();
        }

        // MOVE WS-Shop-Total TO RPT-Shop-Total
        String rptShopTotal = formatCurrency(wsShopTotal);

        // DISPLAY RPT-Shop-Sales-Total-Line
        // 02 FILLER PIC X(21) VALUE "Total sales for shop ".
        // 02 RPT-Shop-Id PIC X(5).
        // 02 RPT-Shop-Total PIC $$$$,$$9.99.
        String reportLine = "Total sales for shop " + rptShopId + " " + rptShopTotal;
        System.out.println(reportLine);
    }

    /**
     * Equivalente ao parágrafo `5020-Summarize-Shop-Sales`.
     * Processes a single sale record and reads the next record.
     */
    private void summarizeShopSales5020() throws IOException {
        ShopSaleRecord sale = (ShopSaleRecord) currentRecord;

        // COMPUTE WS-Shop-Total = WS-Shop-Total + (SR-Qty-Sold * SR-Item-Cost)
        BigDecimal quantity = new BigDecimal(sale.getSrQtySold());
        BigDecimal saleAmount = quantity.multiply(sale.getSrItemCost());
        wsShopTotal = wsShopTotal.add(saleAmount);

        // READ Shop-File AT END SET WS-Shop-File-EOF TO TRUE
        readShopFile();
    }

    /**
     * Helper method to centralize reading and parsing from the input file.
     * Equivalente a `READ Shop-File AT END ...`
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
     * Formats a BigDecimal value into the COBOL PIC $$$$,$$9.99 format.
     * @param value The BigDecimal value to format.
     * @return The formatted currency string.
     */
    private String formatCurrency(BigDecimal value) {
        return SHOP_TOTAL_FORMAT.format(value);
    }
}