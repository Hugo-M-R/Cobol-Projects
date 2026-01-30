package com.converted.cobol;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Convertido de: BDS1004
 * File Update program based on the algorithm described by Barry Dwyer.
 * Applies transactions to a master file to create a new master file.
 */
public class Bds1004 {

    // --- File Paths (from COBOL ASSIGN TO) ---
    private static final String MASTER_STOCK_FILE_PATH = "c10-4master.dat.txt";
    private static final String NEW_STOCK_FILE_PATH = "c10-4newmast.dat.txt";
    private static final String TRANSACTION_FILE_PATH = "c10-4trans.dat.txt";

    // --- Constants for 88 levels and special values ---
    private static final int TYPE_CODE_INSERTION = 1;
    private static final int TYPE_CODE_DELETION = 2;
    private static final int TYPE_CODE_UPDATE_PRICE = 3;
    private static final int HIGH_VALUES_KEY = 999999; // Sentinel for End-Of-File

    // --- File Section Classes (Records) ---

    /**
     * Represents MasterStockRec and NewStockRec from FILE SECTION.
     * 01 MasterStockRec.
     *    88 EndOfMasterFile     VALUE HIGH-VALUES.
     *    02 GadgetID-MF         PIC 9(6).
     *    02 GadgetName-MF       PIC X(30).
     *    02 QtyInStock-MF       PIC 9(4).
     *    02 Price-MF            PIC 9(4)V99.
     */
    static class StockRec {
        int gadgetId;
        String gadgetName;
        int qtyInStock;
        BigDecimal price;

        public StockRec() {
            this.gadgetId = HIGH_VALUES_KEY; // Represents EndOfMasterFile
            this.gadgetName = "";
            this.qtyInStock = 0;
            this.price = BigDecimal.ZERO;
        }

        // Copy constructor for 'MOVE MasterStockRec TO NewStockRec'
        public StockRec(StockRec other) {
            this.gadgetId = other.gadgetId;
            this.gadgetName = other.gadgetName;
            this.qtyInStock = other.qtyInStock;
            this.price = other.price;
        }

        public static StockRec parse(String line) {
            if (line == null || line.length() < 46) {
                return null; // End of file or invalid record
            }
            StockRec rec = new StockRec();
            rec.gadgetId = Integer.parseInt(line.substring(0, 6));
            rec.gadgetName = line.substring(6, 36);
            rec.qtyInStock = Integer.parseInt(line.substring(36, 40));
            rec.price = new BigDecimal(line.substring(40, 46)).divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
            return rec;
        }

        public String toFileString() {
            String gadgetIdStr = String.format("%06d", gadgetId);
            String gadgetNameStr = String.format("%-30s", gadgetName);
            String qtyInStockStr = String.format("%04d", qtyInStock);
            String priceStr = String.format("%06d", price.multiply(new BigDecimal("100")).intValue());
            return gadgetIdStr + gadgetNameStr + qtyInStockStr + priceStr;
        }
    }

    /**
     * Represents the various TransactionRec layouts from FILE SECTION.
     * The layouts are treated as overlays on a single record structure.
     */
    static class TransactionRec {
        int typeCode;
        int gadgetId;
        String gadgetName;
        int qtyInStock;
        BigDecimal price;

        public TransactionRec() {
            this.typeCode = 0;
            this.gadgetId = HIGH_VALUES_KEY; // Represents EndOfTransFile
        }

        public static TransactionRec parse(String line) {
            if (line == null || line.isEmpty()) {
                return null; // End of file
            }
            TransactionRec rec = new TransactionRec();
            rec.typeCode = Integer.parseInt(line.substring(0, 1));
            rec.gadgetId = Integer.parseInt(line.substring(1, 7));

            switch (rec.typeCode) {
                case TYPE_CODE_INSERTION: // InsertionRec
                    rec.gadgetName = line.substring(7, 37);
                    rec.qtyInStock = Integer.parseInt(line.substring(37, 41));
                    rec.price = new BigDecimal(line.substring(41, 47)).divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
                    break;
                case TYPE_CODE_DELETION: // DeletionRec
                    // No other fields needed
                    break;
                case TYPE_CODE_UPDATE_PRICE: // PriceChangeRec
                    // Price-PCR starts after the 7-digit filler (TypeCode + GadgetID)
                    rec.price = new BigDecimal(line.substring(7, 13)).divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
                    break;
            }
            return rec;
        }
    }

    /**
     * Represents ErrorMessage from WORKING-STORAGE SECTION.
     * 01 ErrorMessage.
     *    02 PrnGadgetId         PIC 9(6).
     *    02 FILLER              PIC XXX VALUE " - ".
     *    02 FILLER              PIC X(45).
     *      88 InsertError, DeleteError, PriceUpdateError
     */
    static class ErrorMessage {
        int prnGadgetId;
        String message;

        public static final String INSERT_ERROR = "Insert Error - Record already exists";
        public static final String DELETE_ERROR = "Delete Error - No such record in Master";
        public static final String PRICE_UPDATE_ERROR = "Price Update Error - No such record in Master";

        public String format() {
            return String.format("%06d - %-45s", prnGadgetId, message);
        }
    }

    // --- Working Storage Variables ---
    private boolean recordInMaster; // Replaces 88 levels RecordInMaster/RecordNotInMaster
    private int currentKey;
    private final ErrorMessage errorMessage = new ErrorMessage();

    // --- File processing state variables ---
    private StockRec masterStockRec;
    private StockRec newStockRec;
    private TransactionRec transactionRec;
    private boolean endOfMasterFile;
    private boolean endOfTransFile;

    // --- File I/O objects ---
    private BufferedReader masterFileReader;
    private BufferedReader transactionFileReader;
    private BufferedWriter newStockFileWriter;

    /**
     * Main execution logic, equivalent to 0000-Mainline.
     */
    public void run() {
        try (
            BufferedReader masterReader = new BufferedReader(new FileReader(MASTER_STOCK_FILE_PATH));
            BufferedReader transReader = new BufferedReader(new FileReader(TRANSACTION_FILE_PATH));
            BufferedWriter newMasterWriter = new BufferedWriter(new FileWriter(NEW_STOCK_FILE_PATH))
        ) {
            this.masterFileReader = masterReader;
            this.transactionFileReader = transReader;
            this.newStockFileWriter = newMasterWriter;

            // COBOL: PERFORM 1000-BOJ.
            boj1000();
            // COBOL: PERFORM 2000-Process.
            process2000();
            // COBOL: PERFORM 3000-EOJ.
            eoj3000();

        } catch (IOException e) {
            System.err.println("An I/O error occurred: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Corresponds to 1000-BOJ paragraph.
     * Beginning of Job processing: opens files and performs initial reads.
     */
    private void boj1000() throws IOException {
        // OPEN statements are handled by try-with-resources in run()
        readMasterFile5100();
        readTransFile5000();
        chooseNextKey2010();
    }

    /**
     * Corresponds to 2000-Process paragraph.
     * Main processing loop to merge master and transaction files.
     */
    private void process2000() throws IOException {
        // COBOL: PERFORM UNTIL EndOfMasterFile AND EndOfTransFile
        while (!endOfMasterFile || !endOfTransFile) {
            setInitialStatus2020();

            // COBOL: PERFORM 2100-ProcessOneTransaction UNTIL GadgetID-TF NOT = CurrentKey
            while (transactionRec.gadgetId == currentKey && !endOfTransFile) {
                processOneTransaction2100();
            }

            // After processing all transactions for the key, check if the record should be kept.
            if (recordInMaster) {
                writeNewStockRec6000();
            }

            chooseNextKey2010();
        }
    }

    /**
     * Corresponds to 2010-ChooseNextKey paragraph.
     * Selects the next key to process from either master or transaction file.
     */
    private void chooseNextKey2010() {
        // COBOL: IF GadgetID-TF < GadgetID-MF
        if (transactionRec.gadgetId < masterStockRec.gadgetId) {
            currentKey = transactionRec.gadgetId;
        } else {
            currentKey = masterStockRec.gadgetId;
        }
    }

    /**
     * Corresponds to 2020-SetInitialStatus paragraph.
     * Sets the status of the current key (whether it exists in the master).
     */
    private void setInitialStatus2020() throws IOException {
        // COBOL: IF GadgetID-MF = CurrentKey
        if (masterStockRec.gadgetId == currentKey) {
            newStockRec = new StockRec(masterStockRec);
            recordInMaster = true;
            readMasterFile5100();
        } else {
            recordInMaster = false;
        }
    }

    /**
     * Corresponds to 2100-ProcessOneTransaction paragraph.
     * Applies a single transaction to the current record.
     */
    private void processOneTransaction2100() throws IOException {
        // COBOL: EVALUATE TRUE
        switch (transactionRec.typeCode) {
            case TYPE_CODE_INSERTION:
                applyInsertion2110();
                break;
            case TYPE_CODE_UPDATE_PRICE:
                applyPriceChange2120();
                break;
            case TYPE_CODE_DELETION:
                applyDeletion2130();
                break;
        }
        readTransFile5000();
    }

    /**
     * Corresponds to 2110-ApplyInsertion paragraph.
     */
    private void applyInsertion2110() {
        if (recordInMaster) {
            errorMessage.message = ErrorMessage.INSERT_ERROR;
            System.out.println(errorMessage.format());
        } else {
            recordInMaster = true;
            // COBOL: MOVE RecordBody-IR TO NewStockRec
            newStockRec = new StockRec();
            newStockRec.gadgetId = transactionRec.gadgetId;
            newStockRec.gadgetName = transactionRec.gadgetName;
            newStockRec.qtyInStock = transactionRec.qtyInStock;
            newStockRec.price = transactionRec.price;
        }
    }

    /**
     * Corresponds to 2120-ApplyPriceChange paragraph.
     */
    private void applyPriceChange2120() {
        if (!recordInMaster) {
            errorMessage.message = ErrorMessage.PRICE_UPDATE_ERROR;
            System.out.println(errorMessage.format());
        } else {
            // COBOL: MOVE Price-PCR TO Price-NSF
            newStockRec.price = transactionRec.price;
        }
    }

    /**
     * Corresponds to 2130-ApplyDeletion paragraph.
     */
    private void applyDeletion2130() {
        if (!recordInMaster) {
            errorMessage.message = ErrorMessage.DELETE_ERROR;
            System.out.println(errorMessage.format());
        } else {
            // This prevents the record from being written to the new master file.
            recordInMaster = false;
        }
    }

    /**
     * Corresponds to 3000-EOJ paragraph.
     * End of Job processing.
     */
    private void eoj3000() {
        // CLOSE statements are handled automatically by try-with-resources in run()
    }

    /**
     * Corresponds to 5000-ReadTransFile paragraph.
     */
    private void readTransFile5000() throws IOException {
        String line = transactionFileReader.readLine();
        TransactionRec rec = TransactionRec.parse(line);

        if (rec == null) {
            // COBOL: AT END SET EndOfTransFile TO TRUE
            endOfTransFile = true;
            transactionRec = new TransactionRec(); // Sentinel record
        } else {
            transactionRec = rec;
            // COBOL: MOVE GadgetID-TF TO PrnGadgetId.
            errorMessage.prnGadgetId = transactionRec.gadgetId;
        }
    }

    /**
     * Corresponds to 5100-ReadMasterFile paragraph.
     */
    private void readMasterFile5100() throws IOException {
        String line = masterFileReader.readLine();
        StockRec rec = StockRec.parse(line);

        if (rec == null) {
            // COBOL: AT END SET EndOfMasterFile TO TRUE
            endOfMasterFile = true;
            masterStockRec = new StockRec(); // Sentinel record
        } else {
            masterStockRec = rec;
        }
    }

    /**
     * Corresponds to 6000-Write-NewStockRec paragraph.
     */
    private void writeNewStockRec6000() throws IOException {
        // COBOL: WRITE NewStockRec.
        newStockFileWriter.write(newStockRec.toFileString());
        newStockFileWriter.newLine();
    }

    /**
     * Entry point for the application.
     * @param args Command line arguments (not used).
     */
    public static void main(String[] args) {
        System.out.println("Starting COBOL to Java conversion: BDS1004");
        new Bds1004().run();
        System.out.println("Processing complete. Check output file: " + NEW_STOCK_FILE_PATH);
    }
}