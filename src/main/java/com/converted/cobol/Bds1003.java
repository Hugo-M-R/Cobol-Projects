package com.converted.cobol;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Converted from: BDS1003
 * Applies the transactions ordered on ascending GadgetId-TF
 * to the MasterStockFile ordered on ascending GadgetId-MF.
 * Assumption: Insert not followed by updates to inserted record
 *             Multiple updates per master record permitted
 */
public class Bds1003 {

    // --- File Paths (from COBOL comments for a runnable example) ---
    private static final String MASTER_STOCK_FILE_PATH = "c10-3master.dat.txt";
    private static final String NEW_STOCK_FILE_PATH = "c10-bdsnewmast.dat.txt";
    private static final String TRANSACTION_FILE_PATH = "c10-3trans.dat.txt";

    // --- File I/O Handlers ---
    private BufferedReader masterStockFileReader;
    private BufferedReader transactionFileReader;
    private BufferedWriter newStockFileWriter;

    // --- FILE SECTION -> Record Classes ---

    /**
     * Represents the record structure of MasterStockFile (FD MasterStockFile).
     */
    static class MasterStockRec {
        // 02 GadgetId-MF          PIC 9(6).
        long gadgetIdMf;
        // 02 GadgetName-MF        PIC X(30).
        String gadgetNameMf;
        // 02 QtyInStock-MF        PIC 9(4).
        int qtyInStockMf;
        // 02 Price-MF             PIC 9(4)V99.
        BigDecimal priceMf;

        public static MasterStockRec fromString(String line) {
            MasterStockRec rec = new MasterStockRec();
            rec.gadgetIdMf = Long.parseLong(line.substring(0, 6));
            rec.gadgetNameMf = line.substring(6, 36);
            rec.qtyInStockMf = Integer.parseInt(line.substring(36, 40));
            String priceStr = line.substring(40, 46);
            rec.priceMf = new BigDecimal(priceStr).divide(new BigDecimal("100"), 2, RoundingMode.UNNECESSARY);
            return rec;
        }
    }

    /**
     * Represents the record structure of NewStockFile (FD NewStockFile).
     */
    static class NewStockRec {
        // 02 GadgetId-NSF        PIC 9(6).
        long gadgetIdNsf;
        // 02 GadgetName-NSF      PIC X(30).
        String gadgetNameNsf;
        // 02 QtyInStock-NSF      PIC 9(4).
        int qtyInStockNsf;
        // 02 Price-NSF           PIC 9(4)V99.
        BigDecimal priceNsf;

        public String toFileString() {
            String gadgetIdStr = String.format("%06d", gadgetIdNsf);
            String gadgetNameStr = String.format("%-30s", gadgetNameNsf);
            String qtyInStockStr = String.format("%04d", qtyInStockNsf);
            String priceStr = String.format("%06d", priceNsf.multiply(new BigDecimal("100")).toBigInteger());
            return gadgetIdStr + gadgetNameStr + qtyInStockStr + priceStr + System.lineSeparator();
        }
    }

    /**
     * Represents the combined record structures of TransactionFile (FD TransactionFile).
     */
    static class TransactionRec {
        // 88 level names for TypeCode-TF
        static final int INSERTION = 1;
        static final int DELETION = 2;
        static final int UPDATE_PRICE = 3;

        // 02 TypeCode-TF         PIC 9.
        int typeCodeTf;
        // 02 GadgetId-TF         PIC 9(6).
        long gadgetIdTf;
        // Fields from 01 InsertionRec
        String gadgetNameIr;
        int qtyInStockIr;
        BigDecimal priceIr;
        // Fields from 01 PriceChangeRec
        BigDecimal pricePcr;

        public static TransactionRec fromString(String line) {
            TransactionRec rec = new TransactionRec();
            rec.typeCodeTf = Integer.parseInt(line.substring(0, 1));
            rec.gadgetIdTf = Long.parseLong(line.substring(1, 7));

            switch (rec.typeCodeTf) {
                case INSERTION:
                    rec.gadgetNameIr = line.substring(7, 37);
                    rec.qtyInStockIr = Integer.parseInt(line.substring(37, 41));
                    String priceIrStr = line.substring(41, 47);
                    rec.priceIr = new BigDecimal(priceIrStr).divide(new BigDecimal("100"), 2, RoundingMode.UNNECESSARY);
                    break;
                case UPDATE_PRICE:
                    String pricePcrStr = line.substring(7, 13);
                    rec.pricePcr = new BigDecimal(pricePcrStr).divide(new BigDecimal("100"), 2, RoundingMode.UNNECESSARY);
                    break;
                case DELETION:
                    // No other fields to parse
                    break;
            }
            return rec;
        }
    }

    // --- WORKING-STORAGE SECTION ---

    // 88 EndOfMasterFile / EndOfTransFile flags
    private boolean endOfMasterFile = false;
    private boolean endOfTransFile = false;

    // Current records being processed
    private MasterStockRec masterStockRec;
    private TransactionRec transactionRec;

    // 01 ErrorMessage
    private long prnGadgetId;
    private static final String INSERT_ERROR = "Insert Error - Record already exists";
    private static final String DELETE_ERROR = "Delete Error - No such record in Master";
    private static final String PRICE_UPDATE_ERROR = "Price Update Error - No such record in Master";

    /**
     * Main execution method, equivalent to 0000-Mainline in COBOL.
     */
    public void run() {
        // OPEN and CLOSE are handled by try-with-resources
        try (BufferedReader masterReader = new BufferedReader(new FileReader(MASTER_STOCK_FILE_PATH));
             BufferedReader transReader = new BufferedReader(new FileReader(TRANSACTION_FILE_PATH));
             BufferedWriter newWriter = new BufferedWriter(new FileWriter(NEW_STOCK_FILE_PATH))) {

            this.masterStockFileReader = masterReader;
            this.transactionFileReader = transReader;
            this.newStockFileWriter = newWriter;

            // PERFORM 1000-BOJ.
            boj1000();
            // PERFORM 2000-Process.
            process2000();
            // PERFORM 3000-EOJ.
            eoj3000();

        } catch (IOException e) {
            System.err.println("An I/O error occurred: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Corresponds to COBOL paragraph 1000-BOJ.
     * Performs initial file reads.
     */
    private void boj1000() throws IOException {
        // PERFORM 5100-ReadMasterFile.
        readMasterFile5100();
        // PERFORM 5000-ReadTransFile.
        readTransFile5000();
    }

    /**
     * Corresponds to COBOL paragraph 2000-Process.
     * Main processing loop to merge master and transaction files.
     */
    private void process2000() throws IOException {
        // PERFORM UNTIL EndOfMasterFile AND EndOfTransFile
        while (!(endOfMasterFile && endOfTransFile)) {
            // Simulate COBOL's HIGH-VALUES for comparison when one file ends
            long currentMasterId = endOfMasterFile ? Long.MAX_VALUE : masterStockRec.gadgetIdMf;
            long currentTransId = endOfTransFile ? Long.MAX_VALUE : transactionRec.gadgetIdTf;

            // EVALUATE TRUE
            if (currentTransId > currentMasterId) {
                // WHEN GadgetId-TF > GadgetId-MF
                copyToNewMaster2100();
            } else if (currentTransId == currentMasterId) {
                // WHEN GadgetId-TF = GadgetId-MF
                tryToApplyToMaster2200();
            } else { // currentTransId < currentMasterId
                // WHEN GadgetId-TF < GadgetId-MF
                tryToInsert2300();
            }
        }
    }

    /**
     * Corresponds to COBOL paragraph 2100-CopyToNewMaster.
     * Writes the current master record to the new file and reads the next master.
     */
    private void copyToNewMaster2100() throws IOException {
        NewStockRec newRec = new NewStockRec();
        // MOVE MasterStockRec TO NewStockRec.
        newRec.gadgetIdNsf = masterStockRec.gadgetIdMf;
        newRec.gadgetNameNsf = masterStockRec.gadgetNameMf;
        newRec.qtyInStockNsf = masterStockRec.qtyInStockMf;
        newRec.priceNsf = masterStockRec.priceMf;

        // PERFORM 6000-Write-NewStockRec
        writeNewStockRec6000(newRec);
        // PERFORM 5100-ReadMasterFile.
        readMasterFile5100();
    }

    /**
     * Corresponds to COBOL paragraph 2200-TryToApplyToMaster.
     * Applies an update or deletion to a matching master record.
     */
    private void tryToApplyToMaster2200() throws IOException {
        // EVALUATE TRUE
        switch (transactionRec.typeCodeTf) {
            case TransactionRec.UPDATE_PRICE:
                // MOVE Price-PCR TO Price-MF
                masterStockRec.priceMf = transactionRec.pricePcr;
                break;
            case TransactionRec.DELETION:
                // PERFORM 5100-ReadMasterFile (skips writing current master)
                readMasterFile5100();
                break;
            case TransactionRec.INSERTION:
                // SET InsertError TO TRUE
                // DISPLAY ErrorMessage
                displayError(INSERT_ERROR);
                break;
        }
        // PERFORM 5000-ReadTransFile.
        readTransFile5000();
    }

    /**
     * Corresponds to COBOL paragraph 2300-TryToInsert.
     * Handles an insertion or reports errors for other transaction types on non-existent records.
     */
    private void tryToInsert2300() throws IOException {
        if (transactionRec.typeCodeTf == TransactionRec.INSERTION) {
            NewStockRec newRec = new NewStockRec();
            // MOVE GadgetId-TF   TO GadgetId-NSF
            newRec.gadgetIdNsf = transactionRec.gadgetIdTf;
            // MOVE GadgetName-IR TO GadgetName-NSF
            newRec.gadgetNameNsf = transactionRec.gadgetNameIr;
            // MOVE QtyInStock-IR TO QtyInStock-NSF
            newRec.qtyInStockNsf = transactionRec.qtyInStockIr;
            // MOVE Price-Ir      TO Price-NSF
            newRec.priceNsf = transactionRec.priceIr;
            // PERFORM 6000-Write-NewStockRec
            writeNewStockRec6000(newRec);
        } else {
            if (transactionRec.typeCodeTf == TransactionRec.UPDATE_PRICE) {
                // SET PriceUpdateError TO TRUE
                displayError(PRICE_UPDATE_ERROR);
            }
            if (transactionRec.typeCodeTf == TransactionRec.DELETION) {
                // SET DeleteError TO TRUE
                displayError(DELETE_ERROR);
            }
        }
        // PERFORM 5000-ReadTransFile.
        readTransFile5000();
    }

    /**
     * Corresponds to COBOL paragraph 3000-EOJ.
     * File closing is handled by try-with-resources.
     */
    private void eoj3000() {
        System.out.println("File processing complete.");
    }

    /**
     * Corresponds to COBOL paragraph 5000-ReadTransFile.
     * Reads the next record from the transaction file.
     */
    private void readTransFile5000() throws IOException {
        String line = transactionFileReader.readLine();
        if (line == null) {
            // AT END SET EndOfTransFile TO TRUE
            endOfTransFile = true;
        } else {
            transactionRec = TransactionRec.fromString(line);
            // MOVE GadgetId-TF TO PrnGadgetId.
            this.prnGadgetId = transactionRec.gadgetIdTf;
        }
    }

    /**
     * Corresponds to COBOL paragraph 5100-ReadMasterFile.
     * Reads the next record from the master file.
     */
    private void readMasterFile5100() throws IOException {
        String line = masterStockFileReader.readLine();
        if (line == null) {
            // AT END SET EndOfMasterFile TO TRUE
            endOfMasterFile = true;
        } else {
            masterStockRec = MasterStockRec.fromString(line);
        }
    }

    /**
     * Corresponds to COBOL paragraph 6000-Write-NewStockRec.
     * Writes a record to the new master file.
     */
    private void writeNewStockRec6000(NewStockRec rec) throws IOException {
        // WRITE NewStockRec.
        newStockFileWriter.write(rec.toFileString());
    }

    /**
     * Helper method to display errors, equivalent to DISPLAY ErrorMessage.
     * @param message The specific error message to display.
     */
    private void displayError(String message) {
        System.err.printf("%06d - %s%n", this.prnGadgetId, message);
    }

    /**
     * Main entry point for the Java application.
     * @param args Command line arguments (not used).
     */
    public static void main(String[] args) {
        createDummyFilesForTesting();
        new Bds1003().run();
    }

    /**
     * Helper method to create dummy input files for a runnable example.
     */
    private static void createDummyFilesForTesting() {
        try {
            File masterFile = new File(MASTER_STOCK_FILE_PATH);
            if (!masterFile.exists()) {
                System.out.println("Creating dummy master file: " + MASTER_STOCK_FILE_PATH);
                try (BufferedWriter writer = new BufferedWriter(new FileWriter(masterFile))) {
                    // GadgetId(6), Name(30), Qty(4), Price(6) -> 46 chars
                    writer.write("100001Super Slicer                  0100019995" + System.lineSeparator());
                    writer.write("100003Power Dicer                   0050002999" + System.lineSeparator());
                    writer.write("100004Mega Peeler                   0025000995" + System.lineSeparator());
                    writer.write("100007Turbo Juicer                  0075004950" + System.lineSeparator());
                }
            }

            File transFile = new File(TRANSACTION_FILE_PATH);
            if (!transFile.exists()) {
                System.out.println("Creating dummy transaction file: " + TRANSACTION_FILE_PATH);
                try (BufferedWriter writer = new BufferedWriter(new FileWriter(transFile))) {
                    // Type(1), GadgetId(6), ...
                    // Insert new record 100002
                    writer.write("1100002Hyper Chopper                0030002499" + System.lineSeparator());
                    // Update price for 100003
                    writer.write("3100003003250" + System.lineSeparator());
                    // Try to insert existing record 100004 (error)
                    writer.write("1100004This will fail               0001000100" + System.lineSeparator());
                    // Delete record 100007
                    writer.write("2100007" + System.lineSeparator());
                    // Try to delete non-existent record 100008 (error)
                    writer.write("2100008" + System.lineSeparator());
                }
            }
        } catch (IOException e) {
            System.err.println("Could not create dummy files: " + e.getMessage());
        }
    }
}