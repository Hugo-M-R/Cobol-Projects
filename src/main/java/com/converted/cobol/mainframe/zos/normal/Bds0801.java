package com.converted.cobol.mainframe.zos.normal;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;

/**
 * Converted from: BDS0801
 * This program reads a file of shop sales records, grouped by shop.
 * It calculates and prints the total sales for each shop.
 */
public class Bds0801 {

    // COBOL: FD Shop-File
    // Represents the two possible layouts for a record in Shop-File.
    // A sealed interface is a modern Java equivalent for this kind of variant type.
    private sealed interface ShopFileRecord permits SfHeaderRecord, SfSaleRecord {}

    /**
     * Represents a Header record (SF-Header, Rec-Type 'H').
     * COBOL:
     * 01 SF-Details.
     *    02 SF-Rec-Type-Code     PIC X.
     *        88 SF-Header        VALUE "H".
     *    02 SH-Shop-Id           PIC X(5).
     *    02 SH-Shop-Location     PIC X(30).
     */
    private static final class SfHeaderRecord implements ShopFileRecord {
        private final String shopId;
        private final String shopLocation;

        public SfHeaderRecord(String shopId, String shopLocation) {
            this.shopId = shopId;
            this.shopLocation = shopLocation;
        }
    }

    /**
     * Represents a Sale record (SF-Sale, Rec-Type 'S').
     * COBOL:
     * 01 SF-Receipt.
     *    02 SF-Rec-Type-Code     PIC X.
     *    02 SR-Item-Id           PIC X(8).
     *    02 SR-Qty-Sold          PIC 9(3).
     *    02 SR-Item-Cost         PIC 999V99.
     */
    private static final class SfSaleRecord implements ShopFileRecord {
        private final String itemId;
        private final int qtySold;
        private final BigDecimal itemCost;

        public SfSaleRecord(String itemId, int qtySold, BigDecimal itemCost) {
            this.itemId = itemId;
            this.qtySold = qtySold;
            this.itemCost = itemCost;
        }
    }

    // COBOL: WORKING-STORAGE SECTION.
    
    // COBOL: 01 WS-Shop-Total PIC 9(5)V99 VALUE ZERO.
    private BigDecimal wsShopTotal;

    // COBOL: 01 RPT-Shop-Sales-Total-Line.
    // 02 RPT-Shop-Total   PIC $$$$,$$9.99.
    private static final DecimalFormat CURRENCY_FORMAT = new DecimalFormat("$#,##0.00");

    // File status flag, equivalent to WS-Shop-File-EOF
    private boolean wsShopFileEof = false;
    
    // Holds the current line read from the file
    private String currentLine;

    /**
     * Main entry point for the application logic.
     * COBOL: PROCEDURE DIVISION. 0000-Mainline.
     */
    public void run() {
        // The entire processing is wrapped in a try-with-resources block
        // to handle file opening and closing automatically.
        try (BufferedReader shopFileReader = new BufferedReader(new FileReader("SHOPFILE"))) {
            
            // COBOL: PERFORM 1000-BOJ.
            perform1000Boj(shopFileReader);

            // COBOL: PERFORM 2000-Process.
            if (!wsShopFileEof) {
                perform2000Process(shopFileReader);
            }

        } catch (IOException e) {
            System.err.println("An I/O error occurred: " + e.getMessage());
            // In COBOL, this would be handled by checking WS-Shop-File-Status.
        }
        // COBOL: PERFORM 3000-EOJ. (Handled by try-with-resources)
        // COBOL: STOP RUN. (End of method)
    }

    /**
     * Beginning of Job routine. Opens the file, reads the first record,
     * and validates it's a header.
     * COBOL: 1000-BOJ.
     */
    private void perform1000Boj(BufferedReader reader) throws IOException {
        // COBOL: OPEN INPUT Shop-File (Handled by try-with-resources)
        
        // COBOL: READ Shop-File AT END SET WS-Shop-File-EOF TO TRUE
        currentLine = reader.readLine();
        if (currentLine == null) {
            wsShopFileEof = true;
        }

        // COBOL: IF NOT SF-Header ...
        if (wsShopFileEof || currentLine.charAt(0) != 'H') {
            System.out.println("*** ERROR *** First Record not HEADER.");
            // Setting EOF to true effectively stops further processing in the main loop.
            wsShopFileEof = true; 
        }
    }

    /**
     * Main processing loop.
     * COBOL: 2000-Process.
     */
    private void perform2000Process(BufferedReader reader) throws IOException {
        // COBOL: PERFORM 5010-Summarize-Country-Sales UNTIL WS-Shop-File-EOF.
        while (!wsShopFileEof) {
            perform5010SummarizeCountrySales(reader);
        }
    }

    /**
     * Processes all records for a single shop. It assumes the current record
     * is a header record. It reads subsequent sale records until the next
     * header or the end of the file is found.
     * COBOL: 5010-Summarize-Country-Sales.
     */
    private void perform5010SummarizeCountrySales(BufferedReader reader) throws IOException {
        // Assumes currentLine is a header record
        SfHeaderRecord header = parseHeaderRecord(currentLine);
        
        // COBOL: MOVE SH-Shop-Id TO RPT-Shop-Id
        String rptShopId = header.shopId;
        
        // COBOL: MOVE ZEROS TO WS-Shop-Total
        wsShopTotal = BigDecimal.ZERO;

        // COBOL: READ Shop-File ...
        currentLine = reader.readLine();
        if (currentLine == null) {
            wsShopFileEof = true;
        }

        // COBOL: PERFORM 5020-Summarize-Shop-Sales UNTIL SF-Header OR WS-Shop-File-EOF
        while (!wsShopFileEof && currentLine.charAt(0) != 'H') {
            perform5020SummarizeShopSales(reader);
        }

        // COBOL: MOVE WS-Shop-Total TO RPT-Shop-Total
        String rptShopTotal = formatCurrency(wsShopTotal);
        
        // COBOL: DISPLAY RPT-Shop-Sales-Total-Line.
        // 02 FILLER PIC X(21) VALUE "Total sales for shop ".
        System.out.println("Total sales for shop " + rptShopId + rptShopTotal);
    }

    /**
     * Processes a single sale record, adding its value to the shop total.
     * COBOL: 5020-Summarize-Shop-Sales.
     */
    private void perform5020SummarizeShopSales(BufferedReader reader) throws IOException {
        SfSaleRecord sale = parseSaleRecord(currentLine);

        // COBOL: COMPUTE WS-Shop-Total = WS-Shop-Total + (SR-Qty-Sold * SR-Item-Cost)
        BigDecimal quantity = new BigDecimal(sale.qtySold);
        BigDecimal lineTotal = sale.itemCost.multiply(quantity);
        wsShopTotal = wsShopTotal.add(lineTotal);

        // COBOL: READ Shop-File AT END SET WS-Shop-File-EOF TO TRUE
        currentLine = reader.readLine();
        if (currentLine == null) {
            wsShopFileEof = true;
        }
    }

    /**
     * Parses a string line into a SfHeaderRecord object.
     * Based on COBOL layout for SF-Details.
     */
    private SfHeaderRecord parseHeaderRecord(String line) {
        // 02 SF-Rec-Type-Code     PIC X.      (pos 1, len 1)
        // 02 SH-Shop-Id           PIC X(5).    (pos 2, len 5)
        // 02 SH-Shop-Location     PIC X(30).   (pos 7, len 30)
        String shopId = line.substring(1, 6);
        String shopLocation = line.substring(6, 36);
        return new SfHeaderRecord(shopId, shopLocation);
    }

    /**
     * Parses a string line into a SfSaleRecord object.
     * Based on COBOL layout for SF-Receipt.
     */
    private SfSaleRecord parseSaleRecord(String line) {
        // 02 SF-Rec-Type-Code     PIC X.      (pos 1, len 1)
        // 02 SR-Item-Id           PIC X(8).    (pos 2, len 8)
        // 02 SR-Qty-Sold          PIC 9(3).    (pos 10, len 3)
        // 02 SR-Item-Cost         PIC 999V99.  (pos 13, len 5)
        String itemId = line.substring(1, 9);
        int qtySold = Integer.parseInt(line.substring(9, 12));
        
        // For PIC 999V99, we parse the 5 digits and set the scale to 2.
        String costStr = line.substring(12, 17);
        BigDecimal itemCost = new BigDecimal(costStr).setScale(2, RoundingMode.UNNECESSARY);
        
        return new SfSaleRecord(itemId, qtySold, itemCost);
    }

    /**
     * Formats a BigDecimal value into a currency string.
     * Equivalent to moving a value to a PIC $$$$,$$9.99 field.
     */
    private String formatCurrency(BigDecimal value) {
        return CURRENCY_FORMAT.format(value);
    }

    /**
     * The main entry point for the Java application.
     */
    public static void main(String[] args) {
        // To run this, create a file named "SHOPFILE" in the execution directory.
        // Example SHOPFILE content:
        // HNYC01New York Store              
        // SITEM000100201000
        // SITEM000200102550
        // HSF01 San Francisco Store         
        // SITEM000301000575
        new Bds0801().run();
    }
}