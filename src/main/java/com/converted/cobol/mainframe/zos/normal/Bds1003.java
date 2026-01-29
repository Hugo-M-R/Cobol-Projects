package com.converted.cobol.mainframe.zos.normal;

import java.io.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Converted from: BDS1003
 * Applies transactions to a master file to create a new master file.
 * Assumption: Insert not followed by updates to inserted record.
 *             Multiple updates per master record permitted.
 */
public class Bds1003 {

    // --- File Paths (from ASSIGN TO clauses) ---
    // Using commented-out paths as placeholders
    private static final String MASTER_STOCK_FILE_PATH = "c10-3master.dat.txt";
    private static final String NEW_STOCK_FILE_PATH = "c10-bdsnewmast.dat.txt";
    private static final String TRANSACTION_FILE_PATH = "c10-3trans.dat.txt";

    // --- File Record Structures ---

    /**
     * Represents the MasterStockRec layout from FD MasterStockFile.
     */
    static class MasterStockRec {
        long gadgetIdMf;
        String gadgetNameMf;
        int qtyInStockMf;
        BigDecimal priceMf;

        public static MasterStockRec fromString(String line) {
            MasterStockRec rec = new MasterStockRec();
            rec.gadgetIdMf = Long.parseLong(line.substring(0, 6));
            rec.gadgetNameMf = line.substring(6, 36).trim();
            rec.qtyInStockMf = Integer.parseInt(line.substring(36, 40));
            rec.priceMf = new BigDecimal(line.substring(40, 46)).divide(new BigDecimal("100"));
            return rec;
        }
    }

    /**
     * Represents the NewStockRec layout from FD NewStockFile.
     */
    static class NewStockRec {
        long gadgetIdNsf;
        String gadgetNameNsf;
        int qtyInStockNsf;
        BigDecimal priceNsf;

        public String toFileString() {
            String gadgetIdStr = String.format("%06d", gadgetIdNsf);
            String gadgetNameStr = String.format("%-30s", gadgetNameNsf);
            String qtyInStockStr = String.format("%04d", qtyInStockNsf);
            String priceStr = String.format("%06d", priceNsf.multiply(new BigDecimal("100")).setScale(0, RoundingMode.HALF_UP).longValue());
            return gadgetIdStr + gadgetNameStr + qtyInStockStr + priceStr;
        }
    }

    /**
     * Represents the various TransactionRec layouts from FD TransactionFile.
     */
    static class TransactionRec {
        int typeCodeTf;
        long gadgetIdTf;
        // Fields for InsertionRec
        String gadgetNameIr;
        int qtyInStockIr;
        BigDecimal priceIr;
        // Fields for PriceChangeRec
        BigDecimal pricePcr;

        public static TransactionRec fromString(String line) {
            TransactionRec rec = new TransactionRec();
            rec.typeCodeTf = Integer.parseInt(line.substring(0, 1));
            rec.gadgetIdTf = Long.parseLong(line.substring(1, 7));

            switch (rec.typeCodeTf) {
                case 1: // Insertion
                    rec.gadgetNameIr = line.substring(7, 37).trim();
                    rec.qtyInStockIr = Integer.parseInt(line.substring(37, 41));
                    rec.priceIr = new BigDecimal(line.substring(41, 47)).divide(new BigDecimal("100"));
                    break;
                case 2: // Deletion
                    // No other fields
                    break;
                case 3: // UpdatePrice
                    rec.pricePcr = new BigDecimal(line.substring(7, 13)).divide(new BigDecimal("100"));
                    break;
            }
            return rec;
        }
    }

    // --- Working-Storage Section ---

    private MasterStockRec masterStockRec;
    private TransactionRec transactionRec;
    private NewStockRec newStockRec = new NewStockRec();

    private boolean endOfMasterFile = false;
    private boolean endOfTransFile = false;

    // Equivalent to ErrorMessage structure
    private long prnGadgetId;
    private static final String INSERT_ERROR = "Insert Error - Record already exists";
    private static final String DELETE_ERROR = "Delete Error - No such record in Master";
    private static final String PRICE_UPDATE_ERROR = "Price Update Error - No such record in Master";

    // File I/O resources
    private BufferedReader masterStockFileReader;
    private BufferedReader transactionFileReader;
    private BufferedWriter newStockFileWriter;

    /**
     * Main processing logic, equivalent to PROCEDURE DIVISION.
     */
    public void run() throws IOException {
        try (
            BufferedReader masterReader = new BufferedReader(new FileReader(MASTER_STOCK_FILE_PATH));
            BufferedReader transReader = new BufferedReader(new FileReader(TRANSACTION_FILE_PATH));
            BufferedWriter newMasterWriter = new BufferedWriter(new FileWriter(NEW_STOCK_FILE_PATH))
        ) {
            this.masterStockFileReader = masterReader;
            this.transactionFileReader = transReader;
            this.newStockFileWriter = newMasterWriter;

            // PERFORM 1000-BOJ
            boj1000();
            // PERFORM 2000-Process
            process2000();
            // PERFORM 3000-EOJ
            eoj3000();

        } catch (FileNotFoundException e) {
            System.err.println("Error: Input file not found. " + e.getMessage());
        }
    }

    /**
     * Equivalent to 1000-BOJ paragraph.
     * Initializes files and performs initial reads.
     */
    private void boj1000() throws IOException {
        // OPEN statements are handled by try-with-resources
        readMasterFile5100();
        readTransFile5000();
    }

    /**
     * Equivalent to 2000-Process paragraph.
     * Main processing loop to merge master and transaction files.
     */
    private void process2000() throws IOException {
        // PERFORM UNTIL EndOfMasterFile AND EndOfTransFile
        while (!endOfMasterFile || !endOfTransFile) {
            // EVALUATE TRUE
            if (transactionRec.gadgetIdTf > masterStockRec.gadgetIdMf) {
                // WHEN GadgetId-TF > GadgetId-MF
                copyToNewMaster2100();
            } else if (transactionRec.gadgetIdTf == masterStockRec.gadgetIdMf) {
                // WHEN GadgetId-TF = GadgetId-MF
                tryToApplyToMaster2200();
            } else { // transactionRec.gadgetIdTf < masterStockRec.gadgetIdMf
                // WHEN GadgetId-TF < GadgetId-MF
                tryToInsert2300();
            }
        }
    }

    /**
     * Equivalent to 2100-CopyToNewMaster paragraph.
     * Writes the current master record to the new file and reads the next master.
     */
    private void copyToNewMaster2100() throws IOException {
        // MOVE MasterStockRec TO NewStockRec
        newStockRec.gadgetIdNsf = masterStockRec.gadgetIdMf;
        newStockRec.gadgetNameNsf = masterStockRec.gadgetNameMf;
        newStockRec.qtyInStockNsf = masterStockRec.qtyInStockMf;
        newStockRec.priceNsf = masterStockRec.priceMf;

        // PERFORM 6000-Write-NewStockRec
        writeNewStockRec6000();
        // PERFORM 5100-ReadMasterFile
        readMasterFile5100();
    }

    /**
     * Equivalent to 2200-TryToApplyToMaster paragraph.
     * Applies an update or deletion to a matching master record.
     */
    private void tryToApplyToMaster2200() throws IOException {
        // EVALUATE TRUE
        switch (transactionRec.typeCodeTf) {
            case 3: // UpdatePrice
                // MOVE Price-PCR TO Price-MF
                masterStockRec.priceMf = transactionRec.pricePcr;
                // Note: The updated master record is not written yet.
                // It will be written on the next loop iteration when a larger transaction ID is found.
                break;
            case 2: // Deletion
                // PERFORM 5100-ReadMasterFile
                // This effectively deletes the record by skipping the write and reading the next master.
                readMasterFile5100();
                break;
            case 1: // Insertion
                // SET InsertError TO TRUE
                // DISPLAY ErrorMessage
                displayError(INSERT_ERROR);
                break;
        }
        // PERFORM 5000-ReadTransFile
        readTransFile5000();
    }



    /**
     * Equivalent to 2300-TryToInsert paragraph.
     * Inserts a new record or reports an error for a non-matching update/delete.
     */
    private void tryToInsert2300() throws IOException {
        // IF Insertion
        if (transactionRec.typeCodeTf == 1) {
            // MOVE ... TO NewStockRec
            newStockRec.gadgetIdNsf = transactionRec.gadgetIdTf;
            newStockRec.gadgetNameNsf = transactionRec.gadgetNameIr;
            newStockRec.qtyInStockNsf = transactionRec.qtyInStockIr;
            newStockRec.priceNsf = transactionRec.priceIr;
            // PERFORM 6000-Write-NewStockRec
            writeNewStockRec6000();
        } else {
            // ELSE
            if (transactionRec.typeCodeTf == 3) { // UpdatePrice
                // SET PriceUpdateError TO TRUE
                displayError(PRICE_UPDATE_ERROR);
            }
            if (transactionRec.typeCodeTf == 2) { // Deletion
                // SET DeleteError TO TRUE
                displayError(DELETE_ERROR);
            }
        }
        // PERFORM 5000-ReadTransFile
        readTransFile5000();
    }

    /**
     * Equivalent to 3000-EOJ paragraph.
     * Finalizes processing.
     */
    private void eoj3000() {
        // CLOSE statements are handled by try-with-resources
        System.out.println("Processing complete.");
    }

    /**
     * Equivalent to 5000-ReadTransFile paragraph.
     */
    private void readTransFile5000() throws IOException {
        String line = transactionFileReader.readLine();
        // AT END SET EndOfTransFile TO TRUE
        if (line == null) {
            endOfTransFile = true;
            // Simulate HIGH-VALUES to flush remaining master records
            transactionRec = new TransactionRec();
            transactionRec.gadgetIdTf = Long.MAX_VALUE;
        } else {
            transactionRec = TransactionRec.fromString(line);
            // MOVE GadgetId-TF TO PrnGadgetId
            prnGadgetId = transactionRec.gadgetIdTf;
        }
    }

    /**
     * Equivalent to 5100-ReadMasterFile paragraph.
     */
    private void readMasterFile5100() throws IOException {
        String line = masterStockFileReader.readLine();
        // AT END SET EndOfMasterFile TO TRUE
        if (line == null) {
            endOfMasterFile = true;
            // Simulate HIGH-VALUES to flush remaining transaction records
            masterStockRec = new MasterStockRec();
            masterStockRec.gadgetIdMf = Long.MAX_VALUE;
        } else {
            masterStockRec = MasterStockRec.fromString(line);
        }
    }

    /**
     * Equivalent to 6000-Write-NewStockRec paragraph.
     */
    private void writeNewStockRec6000() throws IOException {
        newStockFileWriter.write(newStockRec.toFileString());
        newStockFileWriter.newLine();
    }

    /**
     * Helper method to display formatted error messages.
     * @param message The error message string.
     */
    private void displayError(String message) {
        System.out.printf("%06d - %s%n", prnGadgetId, message);
    }

    /**
     * Entry point for the application.
     * @param args Command line arguments (not used).
     */
    public static void main(String[] args) {
        // To run this, create the necessary input files:
        // c10-3master.dat.txt
        // c10-3trans.dat.txt
        try {
            new Bds1003().run();
        } catch (IOException e) {
            System.err.println("An I/O error occurred during processing: " + e.getMessage());
            e.printStackTrace();
        }
    }
}