package com.converted.cobol.mainframe.zos.normal;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Converted from: BDS1004
 * Description: File Update program based on the algorithm described by Barry Dwyer.
 * Applies transactions to a master file to produce a new master file.
 */
public class Bds1004 {

    // --- File Paths (from ASSIGN TO clauses) ---
    private static final String MASTER_FILE_IN_PATH = "DA-S-MSTIN4";
    private static final String NEW_MASTER_FILE_OUT_PATH = "DA-S-MSTOUT4";
    private static final String TRANSACTION_FILE_IN_PATH = "DA-S-TRANS4";
    
    // --- Constants for Transaction Types (from 88 levels) ---
    private static final int INSERTION = 1;
    private static final int DELETION = 2;
    private static final int UPDATE_PRICE = 3;

    // --- Constants for Error Messages (from 88 levels) ---
    private static final String INSERT_ERROR_MSG = "Insert Error - Record already exists";
    private static final String DELETE_ERROR_MSG = "Delete Error - No such record in Master";
    private static final String PRICE_UPDATE_ERROR_MSG = "Price Update Error - No such record in Master";

    // --- File Record Structures ---

    /**
     * Represents a record in MasterStockFile (FD MasterStockFile).
     * Using an immutable record as it's only read.
     */
    private record MasterStockRec(int gadgetIdMF, String gadgetNameMF, int qtyInStockMF, BigDecimal priceMF) {
        private static final int GADGET_ID_LEN = 6;
        private static final int GADGET_NAME_LEN = 30;
        private static final int QTY_LEN = 4;
        private static final int PRICE_LEN = 6;

        public static MasterStockRec parse(String line) {
            int offset = 0;
            int gadgetId = Integer.parseInt(line.substring(offset, offset + GADGET_ID_LEN));
            offset += GADGET_ID_LEN;
            String gadgetName = line.substring(offset, offset + GADGET_NAME_LEN).trim();
            offset += GADGET_NAME_LEN;
            int qtyInStock = Integer.parseInt(line.substring(offset, offset + QTY_LEN));
            offset += QTY_LEN;
            BigDecimal price = new BigDecimal(line.substring(offset, offset + PRICE_LEN)).movePointLeft(2);
            return new MasterStockRec(gadgetId, gadgetName, qtyInStock, price);
        }
    }

    /**
     * Represents a record in NewStockFile (FD NewStockFile).
     * Using a mutable class as its state changes during processing.
     */
    private static class NewStockRec {
        int gadgetIdNSF;
        String gadgetNameNSF;
        int qtyInStockNSF;
        BigDecimal priceNSF;

        public String format() {
            String gadgetIdStr = String.format("%06d", gadgetIdNSF);
            String gadgetNameStr = String.format("%-30s", gadgetNameNSF);
            String qtyInStockStr = String.format("%04d", qtyInStockNSF);
            String priceStr = String.format("%06d", priceNSF.movePointRight(2).toBigInteger());
            return gadgetIdStr + gadgetNameStr + qtyInStockStr + priceStr;
        }
    }

    /**
     * Represents a record from TransactionFile (FD TransactionFile).
     * Handles multiple layouts (Insertion, Deletion, PriceChange).
     */
    private static class TransactionRec {
        int typeCodeTF;
        int gadgetIdTF;
        String gadgetNameIR;
        int qtyInStockIR;
        BigDecimal priceIR; // Used for both Insertion and PriceChange

        public static TransactionRec parse(String line) {
            TransactionRec rec = new TransactionRec();
            if (line == null || line.isEmpty()) return null;

            rec.typeCodeTF = Integer.parseInt(line.substring(0, 1));
            rec.gadgetIdTF = Integer.parseInt(line.substring(1, 7));

            switch (rec.typeCodeTF) {
                case INSERTION:
                    rec.gadgetNameIR = line.substring(7, 37).trim();
                    rec.qtyInStockIR = Integer.parseInt(line.substring(37, 41));
                    rec.priceIR = new BigDecimal(line.substring(41, 47)).movePointLeft(2);
                    break;
                case UPDATE_PRICE:
                    rec.priceIR = new BigDecimal(line.substring(7, 13)).movePointLeft(2);
                    break;
                case DELETION:
                    // No other fields needed
                    break;
            }
            return rec;
        }
    }

    // --- Working Storage Variables ---
    private boolean recordInMaster; // Equivalent to 88 levels RecordInMaster/RecordNotInMaster
    private int currentKey;         // Equivalent to CurrentKey PIC 9(6)

    // --- File Handling and State Variables ---
    private BufferedReader masterFileReader;
    private BufferedReader transactionFileReader;
    private BufferedWriter newStockFileWriter;

    private MasterStockRec masterStockRec;
    private TransactionRec transactionRec;
    private NewStockRec newStockRec = new NewStockRec();

    private boolean endOfMasterFile = false;
    private boolean endOfTransFile = false;

    /**
     * Main processing logic, equivalent to PROCEDURE DIVISION.
     */
    public void run() {
        try (
            BufferedReader masterReader = new BufferedReader(new FileReader(MASTER_FILE_IN_PATH));
            BufferedReader transReader = new BufferedReader(new FileReader(TRANSACTION_FILE_IN_PATH));
            BufferedWriter newMasterWriter = new BufferedWriter(new FileWriter(NEW_MASTER_FILE_OUT_PATH))
        ) {
            this.masterFileReader = masterReader;
            this.transactionFileReader = transReader;
            this.newStockFileWriter = newMasterWriter;

            // Equivalent to 0000-Mainline
            perform1000Boj();
            perform2000Process();
            perform3000Eoj();

        } catch (IOException e) {
            System.err.println("An I/O error occurred: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Equivalent to 1000-BOJ (Begin Of Job).
     * Opens files, performs initial reads, and sets the first key.
     */
    private void perform1000Boj() throws IOException {
        perform5100ReadMasterFile();
        perform5000ReadTransFile();
        perform2010ChooseNextKey();
    }

    /**
     * Equivalent to 2000-Process.
     * Main processing loop that continues until both input files are exhausted.
     */
    private void perform2000Process() throws IOException {
        // PERFORM UNTIL EndOfMasterFile AND EndOfTransFile
        while (!endOfMasterFile || !endOfTransFile) {
            perform2020SetInitialStatus();
            
            // PERFORM 2100-ProcessOneTransaction UNTIL GadgetID-TF NOT = CurrentKey
            while (!endOfTransFile && transactionRec.gadgetIdTF == currentKey) {
                perform2100ProcessOneTransaction();
            }

            // CheckFinalStatus
            if (recordInMaster) {
                perform6000WriteNewStockRec();
            }
            perform2010ChooseNextKey();
        }
    }

    /**
     * Equivalent to 2010-ChooseNextKey.
     * Selects the next lowest key from the master and transaction files.
     */
    private void perform2010ChooseNextKey() {
        int masterKey = endOfMasterFile ? Integer.MAX_VALUE : masterStockRec.gadgetIdMF();
        int transKey = endOfTransFile ? Integer.MAX_VALUE : transactionRec.gadgetIdTF;

        currentKey = Math.min(masterKey, transKey);
    }

    /**
     * Equivalent to 2020-SetInitialStatus.
     * Checks if a master record exists for the current key and sets the status.
     */
    private void perform2020SetInitialStatus() throws IOException {
        if (!endOfMasterFile && masterStockRec.gadgetIdMF() == currentKey) {
            // MOVE MasterStockRec TO NewStockRec
            newStockRec.gadgetIdNSF = masterStockRec.gadgetIdMF();
            newStockRec.gadgetNameNSF = masterStockRec.gadgetNameMF();
            newStockRec.qtyInStockNSF = masterStockRec.qtyInStockMF();
            newStockRec.priceNSF = masterStockRec.priceMF();
            
            // SET RecordInMaster TO TRUE
            recordInMaster = true;
            
            perform5100ReadMasterFile();
        } else {
            // SET RecordNotInMaster TO TRUE
            recordInMaster = false;
        }
    }

    /**
     * Equivalent to 2100-ProcessOneTransaction.
     * Applies a single transaction to the current master record status.
     */
    private void perform2100ProcessOneTransaction() throws IOException {
        // EVALUATE TRUE
        switch (transactionRec.typeCodeTF) {
            case INSERTION:
                perform2110ApplyInsertion();
                break;
            case UPDATE_PRICE:
                perform2120ApplyPriceChange();
                break;
            case DELETION:
                perform2130ApplyDeletion();
                break;
            default:
                System.err.println("Unknown transaction type: " + transactionRec.typeCodeTF);
                break;
        }
        perform5000ReadTransFile();
    }

    /**
     * Equivalent to 2110-ApplyInsertion.
     */
    private void perform2110ApplyInsertion() {
        if (recordInMaster) {
            // SET InsertError TO TRUE, DISPLAY ErrorMessage
            displayError(INSERT_ERROR_MSG, transactionRec.gadgetIdTF);
        } else {
            // SET RecordInMaster TO TRUE
            recordInMaster = true;
            // MOVE RecordBody-IR TO NewStockRec
            newStockRec.gadgetIdNSF = transactionRec.gadgetIdTF;
            newStockRec.gadgetNameNSF = transactionRec.gadgetNameIR;
            newStockRec.qtyInStockNSF = transactionRec.qtyInStockIR;
            newStockRec.priceNSF = transactionRec.priceIR;
        }
    }

    /**
     * Equivalent to 2120-ApplyPriceChange.
     */
    private void perform2120ApplyPriceChange() {
        if (!recordInMaster) {
            // SET PriceUpdateError TO TRUE, DISPLAY ErrorMessage
            displayError(PRICE_UPDATE_ERROR_MSG, transactionRec.gadgetIdTF);
        } else {
            // MOVE Price-PCR TO Price-NSF
            newStockRec.priceNSF = transactionRec.priceIR;
        }
    }

    /**
     * Equivalent to 2130-ApplyDeletion.
     */
    private void perform2130ApplyDeletion() {
        if (!recordInMaster) {
            // SET DeleteError TO TRUE, DISPLAY ErrorMessage
            displayError(DELETE_ERROR_MSG, transactionRec.gadgetIdTF);
        } else {
            // SET RecordNotInMaster TO TRUE
            recordInMaster = false;
        }
    }

    /**
     * Equivalent to 3000-EOJ (End Of Job).
     * Closes files (handled by try-with-resources).
     */
    private void perform3000Eoj() {
        // Files are closed automatically by the try-with-resources block.
        System.out.println("File update processing finished.");
    }

    /**
     * Equivalent to 5000-ReadTransFile.
     * Reads the next record from the transaction file.
     */
    private void perform5000ReadTransFile() throws IOException {
        String line = transactionFileReader.readLine();
        if (line == null) {
            // AT END SET EndOfTransFile TO TRUE
            endOfTransFile = true;
        } else {
            transactionRec = TransactionRec.parse(line);
        }
    }

    /**
     * Equivalent to 5100-ReadMasterFile.
     * Reads the next record from the master file.
     */
    private void perform5100ReadMasterFile() throws IOException {
        String line = masterFileReader.readLine();
        if (line == null) {
            // AT END SET EndOfMasterFile TO TRUE
            endOfMasterFile = true;
        } else {
            masterStockRec = MasterStockRec.parse(line);
        }
    }

    /**
     * Equivalent to 6000-Write-NewStockRec.
     * Writes the processed record to the new master file.
     */
    private void perform6000WriteNewStockRec() throws IOException {
        newStockFileWriter.write(newStockRec.format());
        newStockFileWriter.newLine();
    }

    /**
     * Helper method to display formatted error messages.
     * Replaces the ErrorMessage structure in WORKING-STORAGE.
     */
    private void displayError(String message, int gadgetId) {
        System.out.printf("%06d - %s%n", gadgetId, message);
    }

    /**
     * Entry point for the application.
     * @param args Command line arguments (not used).
     */
    public static void main(String[] args) {
        new Bds1004().run();
    }
}