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
 * Convertido de: BDS1004
 * Description: File Update program based on the algorithm described by Barry
 * Dwyer in "One more time - How to update a Master File".
 * Applies transactions to a master file to produce a new master file.
 */
public class Bds1004 {

    //<editor-fold desc="File and Record Definitions">

    // File paths from ASSIGN TO clauses
    private static final String MASTER_STOCK_FILE = "MSTIN4";
    private static final String NEW_STOCK_FILE = "MSTOUT4";
    private static final String TRANSACTION_FILE = "TRANS4";

    /**
     * Represents the FD MasterStockFile record.
     */
    static class MasterStockRec {
        long gadgetIdMf;
        String gadgetNameMf;
        int qtyInStockMf;
        BigDecimal priceMf;

        private static final int RECORD_LENGTH = 46;

        public static MasterStockRec parse(String line) {
            if (line == null || line.length() < RECORD_LENGTH) {
                return null;
            }
            MasterStockRec rec = new MasterStockRec();
            rec.gadgetIdMf = Long.parseLong(line.substring(0, 6));
            rec.gadgetNameMf = line.substring(6, 36);
            rec.qtyInStockMf = Integer.parseInt(line.substring(36, 40));
            rec.priceMf = new BigDecimal(line.substring(40, 46)).movePointLeft(2);
            return rec;
        }
    }

    /**
     * Represents the FD NewStockFile record.
     */
    static class NewStockRec {
        long gadgetIdNsf;
        String gadgetNameNsf;
        int qtyInStockNsf;
        BigDecimal priceNsf;

        public String format() {
            // PIC 9(6), X(30), 9(4), 9(4)V99
            return String.format("%06d%-30s%04d%06d",
                gadgetIdNsf,
                Objects.toString(gadgetNameNsf, ""),
                qtyInStockNsf,
                priceNsf.movePointRight(2).longValue());
        }
    }

    /**
     * Represents the FD TransactionFile records (InsertionRec, DeletionRec, PriceChangeRec).
     */
    static class TransactionRec {
        // 88 level constants for TypeCode-TF
        static final int TYPE_INSERTION = 1;
        static final int TYPE_DELETION = 2;
        static final int TYPE_UPDATE_PRICE = 3;

        // Common fields
        int typeCodeTf;
        long gadgetIdTf;

        // Fields from InsertionRec
        String gadgetNameIr;
        int qtyInStockIr;
        BigDecimal priceIr;

        // Fields from PriceChangeRec
        BigDecimal pricePcr;

        public static TransactionRec parse(String line) {
            if (line == null || line.isEmpty()) {
                return null;
            }
            TransactionRec rec = new TransactionRec();
            rec.typeCodeTf = Integer.parseInt(line.substring(0, 1));
            rec.gadgetIdTf = Long.parseLong(line.substring(1, 7));

            switch (rec.typeCodeTf) {
                case TYPE_INSERTION:
                    if (line.length() >= 47) {
                        rec.gadgetNameIr = line.substring(7, 37);
                        rec.qtyInStockIr = Integer.parseInt(line.substring(37, 41));
                        rec.priceIr = new BigDecimal(line.substring(41, 47)).movePointLeft(2);
                    }
                    break;
                case TYPE_DELETION:
                    // No other fields needed
                    break;
                case TYPE_UPDATE_PRICE:
                    if (line.length() >= 13) {
                        rec.pricePcr = new BigDecimal(line.substring(7, 13)).movePointLeft(2);
                    }
                    break;
            }
            return rec;
        }
    }
    //</editor-fold>

    //<editor-fold desc="Working-Storage Variables">

    // Corresponds to ErrorMessage structure and 88 levels
    private static final String INSERT_ERROR = "Insert Error - Record already exists";
    private static final String DELETE_ERROR = "Delete Error - No such record in Master";
    private static final String PRICE_UPDATE_ERROR = "Price Update Error - No such record in Master";

    // Corresponds to 88 levels RecordInMaster/RecordNotInMaster
    private boolean recordInMaster;

    // Corresponds to CurrentKey PIC 9(6)
    private long currentKey;

    // File record objects
    private MasterStockRec masterStockRec;
    private NewStockRec newStockRec;
    private TransactionRec transactionRec;

    // EOF flags, equivalent to AT END SET ... TO TRUE
    private boolean endOfMasterFile = false;
    private boolean endOfTransFile = false;

    // File handlers
    private BufferedReader masterFileReader;
    private BufferedReader transactionFileReader;
    private BufferedWriter newStockFileWriter;

    //</editor-fold>

    /**
     * Main execution method, equivalent to the COBOL program's top-level execution.
     */
    public void run() {
        try (BufferedReader masterReader = new BufferedReader(new FileReader(MASTER_STOCK_FILE));
             BufferedReader transReader = new BufferedReader(new FileReader(TRANSACTION_FILE));
             BufferedWriter newWriter = new BufferedWriter(new FileWriter(NEW_STOCK_FILE))) {

            this.masterFileReader = masterReader;
            this.transactionFileReader = transReader;
            this.newStockFileWriter = newWriter;

            // COBOL: PERFORM 1000-BOJ.
            boj1000();
            // COBOL: PERFORM 2000-Process.
            process2000();
            // COBOL: PERFORM 3000-EOJ.
            eoj3000();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Corresponds to COBOL paragraph 1000-BOJ (Beginning of Job).
     */
    private void boj1000() throws IOException {
        // COBOL: OPEN INPUT/OUTPUT statements are handled by try-with-resources in run()
        System.out.println("Starting file update process...");

        // COBOL: PERFORM 5100-ReadMasterFile.
        readMasterFile5100();
        // COBOL: PERFORM 5000-ReadTransFile.
        readTransFile5000();
        // COBOL: PERFORM 2010-ChooseNextKey.
        chooseNextKey2010();
    }

    /**
     * Corresponds to COBOL paragraph 2000-Process.
     */
    private void process2000() throws IOException {
        // COBOL: PERFORM UNTIL EndOfMasterFile AND EndOfTransFile
        while (!(endOfMasterFile && endOfTransFile)) {
            // COBOL: PERFORM 2020-SetInitialStatus
            setInitialStatus2020();

            // COBOL: PERFORM 2100-ProcessOneTransaction UNTIL GadgetID-TF NOT = CurrentKey
            while (transactionRec.gadgetIdTf == currentKey && !endOfTransFile) {
                processOneTransaction2100();
            }

            // COBOL: IF RecordInMaster
            if (recordInMaster) {
                // COBOL: PERFORM 6000-Write-NewStockRec
                writeNewStockRec6000();
            }

            // COBOL: PERFORM 2010-ChooseNextKey
            chooseNextKey2010();
        }
    }

    /**
     * Corresponds to COBOL paragraph 2010-ChooseNextKey.
     */
    private void chooseNextKey2010() {
        // COBOL: IF GadgetID-TF < GadgetID-MF
        if (transactionRec.gadgetIdTf < masterStockRec.gadgetIdMf) {
            // COBOL: MOVE GadgetID-TF TO CurrentKey
            currentKey = transactionRec.gadgetIdTf;
        } else {
            // COBOL: MOVE GadgetID-MF TO CurrentKey
            currentKey = masterStockRec.gadgetIdMf;
        }
    }

    /**
     * Corresponds to COBOL paragraph 2020-SetInitialStatus.
     */
    private void setInitialStatus2020() throws IOException {
        // COBOL: IF GadgetID-MF = CurrentKey
        if (masterStockRec.gadgetIdMf == currentKey && !endOfMasterFile) {
            // COBOL: MOVE MasterStockRec TO NewStockRec
            newStockRec = new NewStockRec();
            newStockRec.gadgetIdNsf = masterStockRec.gadgetIdMf;
            newStockRec.gadgetNameNsf = masterStockRec.gadgetNameMf;
            newStockRec.qtyInStockNsf = masterStockRec.qtyInStockMf;
            newStockRec.priceNsf = masterStockRec.priceMf;

            // COBOL: SET RecordInMaster TO TRUE
            recordInMaster = true;

            // COBOL: PERFORM 5100-ReadMasterFile
            readMasterFile5100();
        } else {
            // COBOL: SET RecordNotInMaster TO TRUE
            recordInMaster = false;
        }
    }

    /**
     * Corresponds to COBOL paragraph 2100-ProcessOneTransaction.
     */
    private void processOneTransaction2100() throws IOException {
        // COBOL: EVALUATE TRUE
        switch (transactionRec.typeCodeTf) {
            // COBOL: WHEN Insertion
            case TransactionRec.TYPE_INSERTION:
                applyInsertion2110();
                break;
            // COBOL: WHEN UpdatePrice
            case TransactionRec.TYPE_UPDATE_PRICE:
                applyPriceChange2120();
                break;
            // COBOL: WHEN Deletion
            case TransactionRec.TYPE_DELETION:
                applyDeletion2130();
                break;
        }
        // COBOL: PERFORM 5000-ReadTransFile.
        readTransFile5000();
    }

    /**
     * Corresponds to COBOL paragraph 2110-ApplyInsertion.
     */
    private void applyInsertion2110() {
        // COBOL: IF RecordInMaster
        if (recordInMaster) {
            // COBOL: SET InsertError TO TRUE, DISPLAY ErrorMessage
            displayErrorMessage(transactionRec.gadgetIdTf, INSERT_ERROR);
        } else {
            // COBOL: SET RecordInMaster TO TRUE
            recordInMaster = true;
            // COBOL: MOVE RecordBody-IR TO NewStockRec
            newStockRec = new NewStockRec();
            newStockRec.gadgetIdNsf = transactionRec.gadgetIdTf;
            newStockRec.gadgetNameNsf = transactionRec.gadgetNameIr;
            newStockRec.qtyInStockNsf = transactionRec.qtyInStockIr;
            newStockRec.priceNsf = transactionRec.priceIr;
        }
    }

    /**
     * Corresponds to COBOL paragraph 2120-ApplyPriceChange.
     */
    private void applyPriceChange2120() {
        // COBOL: IF RecordNotInMaster
        if (!recordInMaster) {
            // COBOL: SET PriceUpdateError TO TRUE, DISPLAY ErrorMessage
            displayErrorMessage(transactionRec.gadgetIdTf, PRICE_UPDATE_ERROR);
        } else {
            // COBOL: MOVE Price-PCR TO Price-NSF
            newStockRec.priceNsf = transactionRec.pricePcr;
        }
    }

    /**
     * Corresponds to COBOL paragraph 2130-ApplyDeletion.
     */
    private void applyDeletion2130() {
        // COBOL: IF RecordNotInMaster
        if (!recordInMaster) {
            // COBOL: SET DeleteError TO TRUE, DISPLAY ErrorMessage
            displayErrorMessage(transactionRec.gadgetIdTf, DELETE_ERROR);
        } else {
            // COBOL: SET RecordNotInMaster TO TRUE
            recordInMaster = false;
        }
    }

    /**
     * Corresponds to COBOL paragraph 3000-EOJ (End of Job).
     */
    private void eoj3000() {
        // COBOL: CLOSE statements are handled by try-with-resources in run()
        System.out.println("File update process completed.");
    }

    /**
     * Corresponds to COBOL paragraph 5000-ReadTransFile.
     */
    private void readTransFile5000() throws IOException {
        // COBOL: READ TransactionFile AT END SET EndOfTransFile TO TRUE
        String line = transactionFileReader.readLine();
        if (line == null) {
            endOfTransFile = true;
            // Emulate HIGH-VALUES for key comparison to work correctly at EOF
            transactionRec = new TransactionRec();
            transactionRec.gadgetIdTf = Long.MAX_VALUE;
        } else {
            transactionRec = TransactionRec.parse(line);
        }
    }

    /**
     * Corresponds to COBOL paragraph 5100-ReadMasterFile.
     */
    private void readMasterFile5100() throws IOException {
        // COBOL: READ MasterStockFile AT END SET EndOfMasterFile TO TRUE
        String line = masterFileReader.readLine();
        if (line == null) {
            endOfMasterFile = true;
            // Emulate HIGH-VALUES for key comparison to work correctly at EOF
            masterStockRec = new MasterStockRec();
            masterStockRec.gadgetIdMf = Long.MAX_VALUE;
        } else {
            masterStockRec = MasterStockRec.parse(line);
        }
    }

    /**
     * Corresponds to COBOL paragraph 6000-Write-NewStockRec.
     */
    private void writeNewStockRec6000() throws IOException {
        // COBOL: WRITE NewStockRec.
        newStockFileWriter.write(newStockRec.format());
        newStockFileWriter.newLine();
    }

    /**
     * Helper method to display formatted error messages, like COBOL's DISPLAY ErrorMessage.
     */
    private void displayErrorMessage(long gadgetId, String message) {
        System.err.printf("%06d - %s%n", gadgetId, message);
    }

    /**
     * Entry point of the application.
     * @param args Command line arguments (not used).
     */
    public static void main(String[] args) {
        new Bds1004().run();
    }
}