package com.converted.cobol.mainframe.zos.normal;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;

/**
 * Converted from: BDS1003
 * Applies the transactions ordered on ascending GadgetId-TF
 * to the MasterStockFile ordered on ascending GadgetId-MF.
 * Assumption: Insert not followed by updates to inserted record.
 *             Multiple updates per master record permitted.
 */
public class Bds1003 {

    // --- File Record Classes (from FILE SECTION) ---

    /**
     * Represents the MasterStockRec record layout.
     */
    static class MasterStockRec {
        long gadgetIdMf;      // PIC 9(6)
        String gadgetNameMf;    // PIC X(30)
        int qtyInStockMf;     // PIC 9(4)
        BigDecimal priceMf;     // PIC 9(4)V99

        public static MasterStockRec fromString(String line) {
            if (line == null || line.length() < 46) return null;
            MasterStockRec rec = new MasterStockRec();
            rec.gadgetIdMf = Long.parseLong(line.substring(0, 6));
            rec.gadgetNameMf = line.substring(6, 36).trim();
            rec.qtyInStockMf = Integer.parseInt(line.substring(36, 40));
            rec.priceMf = parseBigDecimal(line.substring(40, 46), 2);
            return rec;
        }
    }

    /**
     * Represents the NewStockRec record layout.
     */
    static class NewStockRec {
        long gadgetIdNsf;      // PIC 9(6)
        String gadgetNameNsf;    // PIC X(30)
        int qtyInStockNsf;     // PIC 9(4)
        BigDecimal priceNsf;     // PIC 9(4)V99

        public String toFileString() {
            return formatLong(gadgetIdNsf, 6) +
                   formatString(gadgetNameNsf, 30) +
                   formatInt(qtyInStockNsf, 4) +
                   formatBigDecimal(priceNsf, 4, 2);
        }
    }

    /**
     * Represents all possible TransactionFile records.
     * The structure is based on InsertionRec, as it's the largest.
     */
    static class TransactionRec {
        int typeCodeTf;       // PIC 9
        long gadgetIdTf;         // PIC 9(6)
        // Fields for Insertion
        String gadgetNameIr;    // PIC X(30)
        int qtyInStockIr;     // PIC 9(4)
        BigDecimal priceIr;     // PIC 9(4)V99
        // Field for Price Change
        BigDecimal pricePcr;    // PIC 9(4)V99

        public static TransactionRec fromString(String line) {
            if (line == null || line.length() < 47) return null;
            TransactionRec rec = new TransactionRec();
            rec.typeCodeTf = Integer.parseInt(line.substring(0, 1));
            rec.gadgetIdTf = Long.parseLong(line.substring(1, 7));

            // Parse fields based on record type, assuming a full-length record
            if (rec.typeCodeTf == TransactionType.INSERTION.code) {
                rec.gadgetNameIr = line.substring(7, 37).trim();
                rec.qtyInStockIr = Integer.parseInt(line.substring(37, 41));
                rec.priceIr = parseBigDecimal(line.substring(41, 47), 2);
            } else if (rec.typeCodeTf == TransactionType.UPDATE_PRICE.code) {
                // PriceChangeRec layout: FILLER(9(7)), Price-PCR(9(4)V99)
                // The price is at the same position as in InsertionRec
                rec.pricePcr = parseBigDecimal(line.substring(41, 47), 2);
            }
            // DeletionRec has no specific fields other than TypeCode and GadgetId
            return rec;
        }
    }

    // --- Enums for 88-level conditions ---
    enum TransactionType {
        INSERTION(1),
        DELETION(2),
        UPDATE_PRICE(3);

        private final int code;
        TransactionType(int code) { this.code = code; }
    }

    // --- Error Message Constants (from WORKING-STORAGE) ---
    private static final String INSERT_ERROR = "Insert Error - Record already exists";
    private static final String DELETE_ERROR = "Delete Error - No such record in Master";
    private static final String PRICE_UPDATE_ERROR = "Price Update Error - No such record in Master";

    // --- File Handling ---
    private BufferedReader masterFileReader;
    private BufferedReader transactionFileReader;
    private BufferedWriter newStockFileWriter;

    // --- File Paths (from ASSIGN TO) ---
    private final String masterStockFilePath = "MSTIN3.dat";
    private final String newStockFilePath = "MSTOUT3.dat";
    private final String transactionFilePath = "TRANS3.dat";

    // --- State Flags and Record Holders ---
    private boolean endOfMasterFile = false;
    private boolean endOfTransFile = false;

    private MasterStockRec masterStockRec;
    private TransactionRec transactionRec;

    private long prnGadgetId; // Corresponds to PrnGadgetId for error messages

    /**
     * Main execution method, corresponds to 0000-Mainline.
     */
    public void run() {
        try (
            BufferedReader masterReader = new BufferedReader(new FileReader(masterStockFilePath, StandardCharsets.UTF_8));
            BufferedReader transReader = new BufferedReader(new FileReader(transactionFilePath, StandardCharsets.UTF_8));
            BufferedWriter newStockWriter = new BufferedWriter(new FileWriter(newStockFilePath, StandardCharsets.UTF_8))
        ) {
            this.masterFileReader = masterReader;
            this.transactionFileReader = transReader;
            this.newStockFileWriter = newStockWriter;

            // PERFORM 1000-BOJ
            boj1000();
            // PERFORM 2000-Process
            process2000();
            // PERFORM 3000-EOJ
            eoj3000();

        } catch (IOException e) {
            System.err.println("An I/O error occurred: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Corresponds to 1000-BOJ.
     * Opens files (handled by try-with-resources) and performs initial reads.
     */
    private void boj1000() throws IOException {
        // OPEN statements are handled by try-with-resources
        // PERFORM 5100-ReadMasterFile
        readMasterFile5100();
        // PERFORM 5000-ReadTransFile
        readTransFile5000();
    }

    /**
     * Corresponds to 2000-Process.
     * Main processing loop to merge master and transaction files.
     */
    private void process2000() throws IOException {
        // PERFORM UNTIL EndOfMasterFile AND EndOfTransFile
        while (!endOfMasterFile || !endOfTransFile) {
            long masterKey = endOfMasterFile ? Long.MAX_VALUE : masterStockRec.gadgetIdMf;
            long transKey = endOfTransFile ? Long.MAX_VALUE : transactionRec.gadgetIdTf;

            if (masterKey == Long.MAX_VALUE && transKey == Long.MAX_VALUE) {
                break; // Both files are exhausted, exit loop
            }

            // EVALUATE TRUE
            if (transKey > masterKey) {
                // WHEN GadgetId-TF > GadgetId-MF
                copyToNewMaster2100();
            } else if (transKey == masterKey) {
                // WHEN GadgetId-TF = GadgetId-MF
                tryToApplyToMaster2200();
            } else { // transKey < masterKey
                // WHEN GadgetId-TF < GadgetId-MF
                tryToInsert2300();
            }
        }
    }

    /**
     * Corresponds to 2100-CopyToNewMaster.
     * Writes the current master record to the new file and reads the next master.
     */
    private void copyToNewMaster2100() throws IOException {
        // MOVE MasterStockRec TO NewStockRec
        NewStockRec newRec = new NewStockRec();
        newRec.gadgetIdNsf = masterStockRec.gadgetIdMf;
        newRec.gadgetNameNsf = masterStockRec.gadgetNameMf;
        newRec.qtyInStockNsf = masterStockRec.qtyInStockMf;
        newRec.priceNsf = masterStockRec.priceMf;

        // PERFORM 6000-Write-NewStockRec
        writeNewStockRec6000(newRec);
        // PERFORM 5100-ReadMasterFile
        readMasterFile5100();
    }

    /**
     * Corresponds to 2200-TryToApplyToMaster.
     * Applies an update or deletion to a matching master record.
     */
    private void tryToApplyToMaster2200() throws IOException {
        // EVALUATE TRUE
        if (transactionRec.typeCodeTf == TransactionType.UPDATE_PRICE.code) {
            // WHEN UpdatePrice
            // MOVE Price-PCR TO Price-MF
            masterStockRec.priceMf = transactionRec.pricePcr;
        } else if (transactionRec.typeCodeTf == TransactionType.DELETION.code) {
            // WHEN Deletion
            // PERFORM 5100-ReadMasterFile (skips writing the current master)
            readMasterFile5100();
        } else if (transactionRec.typeCodeTf == TransactionType.INSERTION.code) {
            // WHEN Insertion
            // SET InsertError TO TRUE
            // DISPLAY ErrorMessage
            displayError(INSERT_ERROR);
        }
        // PERFORM 5000-ReadTransFile
        readTransFile5000();
    }

    /**
     * Corresponds to 2300-TryToInsert.
     * Inserts a new record or reports an error if the transaction is not an insert.
     */
    private void tryToInsert2300() throws IOException {
        // IF Insertion
        if (transactionRec.typeCodeTf == TransactionType.INSERTION.code) {
            NewStockRec newRec = new NewStockRec();
            // MOVE GadgetId-TF TO GadgetId-NSF
            newRec.gadgetIdNsf = transactionRec.gadgetIdTf;
            // MOVE GadgetName-IR TO GadgetName-NSF
            newRec.gadgetNameNsf = transactionRec.gadgetNameIr;
            // MOVE QtyInStock-IR TO QtyInStock-NSF
            newRec.qtyInStockNsf = transactionRec.qtyInStockIr;
            // MOVE Price-Ir TO Price-NSF
            newRec.priceNsf = transactionRec.priceIr;
            // PERFORM 6000-Write-NewStockRec
            writeNewStockRec6000(newRec);
        } else {
            // ELSE (not an insertion for a non-existent master record)
            if (transactionRec.typeCodeTf == TransactionType.UPDATE_PRICE.code) {
                // SET PriceUpdateError TO TRUE
                displayError(PRICE_UPDATE_ERROR);
            }
            if (transactionRec.typeCodeTf == TransactionType.DELETION.code) {
                // SET DeleteError TO TRUE
                displayError(DELETE_ERROR);
            }
        }
        // PERFORM 5000-ReadTransFile
        readTransFile5000();
    }

    /**
     * Corresponds to 3000-EOJ.
     * Closes files (handled by try-with-resources).
     */
    private void eoj3000() {
        // CLOSE statements are handled by try-with-resources
        System.out.println("Processing complete.");
    }

    /**
     * Corresponds to 5000-ReadTransFile.
     * Reads and parses the next record from the transaction file.
     */
    private void readTransFile5000() throws IOException {
        String line = transactionFileReader.readLine();
        // AT END SET EndOfTransFile TO TRUE
        if (line == null) {
            endOfTransFile = true;
            transactionRec = null; // No more records
        } else {
            transactionRec = TransactionRec.fromString(line);
            // MOVE GadgetId-TF TO PrnGadgetId
            if (transactionRec != null) {
                prnGadgetId = transactionRec.gadgetIdTf;
            }
        }
    }

    /**
     * Corresponds to 5100-ReadMasterFile.
     * Reads and parses the next record from the master file.
     */
    private void readMasterFile5100() throws IOException {
        String line = masterFileReader.readLine();
        // AT END SET EndOfMasterFile TO TRUE
        if (line == null) {
            endOfMasterFile = true;
            masterStockRec = null; // No more records
        } else {
            masterStockRec = MasterStockRec.fromString(line);
        }
    }

    /**
     * Corresponds to 6000-Write-NewStockRec.
     * Formats and writes a record to the new master file.
     */
    private void writeNewStockRec6000(NewStockRec record) throws IOException {
        // WRITE NewStockRec
        newStockFileWriter.write(record.toFileString());
        newStockFileWriter.newLine();
    }

    /**
     * Displays an error message in the format of the COBOL program.
     * Corresponds to DISPLAY ErrorMessage.
     */
    private void displayError(String message) {
        System.out.println(prnGadgetId + " - " + message);
    }

    // --- Formatting and Parsing Helper Methods ---

    private static BigDecimal parseBigDecimal(String s, int scale) {
        return new BigDecimal(s).movePointLeft(scale);
    }

    private static String formatLong(long value, int length) {
        return String.format("%0" + length + "d", value);
    }

    private static String formatInt(int value, int length) {
        return String.format("%0" + length + "d", value);
    }

    private static String formatString(String value, int length) {
        String val = (value == null) ? "" : value;
        if (val.length() > length) {
            return val.substring(0, length);
        }
        return String.format("%-" + length + "s", val);
    }

    private static String formatBigDecimal(BigDecimal value, int integerPart, int decimalPart) {
        long totalLength = integerPart + decimalPart;
        String plainString = value.setScale(decimalPart, RoundingMode.HALF_UP)
                                  .toPlainString()
                                  .replace(".", "");
        return String.format("%0" + totalLength + "d", new java.math.BigInteger(plainString));
    }

    /**
     * Entry point for the application.
     */
    public static void main(String[] args) {
        System.out.println("Starting BDS1003 COBOL to Java conversion...");
        // Create dummy files for testing if they don't exist
        createDummyFiles();
        new Bds1003().run();
    }

    /**
     * Helper method to create dummy input files for a test run.
     */
    private static void createDummyFiles() {
        try {
            File masterFile = new File("MSTIN3.dat");
            if (!masterFile.exists()) {
                System.out.println("Creating dummy master file: " + masterFile.getName());
                try (BufferedWriter writer = new BufferedWriter(new FileWriter(masterFile))) {
                    writer.write("000100GADGET A                      0050012345"); writer.newLine();
                    writer.write("000200GADGET B                      0100009999"); writer.newLine();
                    writer.write("000400GADGET D                      0025050000"); writer.newLine();
                }
            }

            File transFile = new File("TRANS3.dat");
            if (!transFile.exists()) {
                System.out.println("Creating dummy transaction file: " + transFile.getName());
                try (BufferedWriter writer = new BufferedWriter(new FileWriter(transFile))) {
                    writer.write("3000100                                  015000"); writer.newLine(); // Update price for 100
                    writer.write("2000200                                       "); writer.newLine(); // Delete 200
                    writer.write("1000300GADGET C                      0075025000"); writer.newLine(); // Insert 300
                    writer.write("2000500                                       "); writer.newLine(); // Error: Delete non-existent
                }
            }
        } catch (IOException e) {
            System.err.println("Could not create dummy files: " + e.getMessage());
        }
    }
}