package com.converted.cobol.mainframe.zos.normal;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/**
 * Converted from: ODS0001
 * This program reads customer account records and produces a formatted report.
 *
 * @author dastagg (Original COBOL Author)
 * @version 21 (Java Conversion)
 */
public class Ods0001 {

    // --- File DD Names ---
    private static final String ACCTREC_DD = "DA-S-ACCTREC";
    private static final String PRTLINE_DD = "DA-S-PRTLINE";

    // --- Working Storage Section ---
    // Equivalent to WS-AcctRec-EOF flag
    private boolean wsAcctRecEof = false;

    // Equivalent to FILE SECTION record structures
    private AcctFields acctFields;
    private FdPrintRec fdPrintRec;

    // --- File I/O Handlers ---
    private BufferedReader acctRecFile;
    private BufferedWriter printLineFile;

    /**
     * Represents the ACCT-REC file record (ACCT-FIELDS).
     * Assumes a fixed-length text file format based on PIC clauses.
     */
    static class AcctFields {
        String acctNo;          // PIC X(8)
        BigDecimal acctLimit;   // PIC S9(7)V99
        BigDecimal acctBalance; // PIC S9(7)V99
        String lastName;        // PIC X(20)
        String firstName;       // PIC X(15)
        ClientAddr clientAddr;  // Group Item
        String reserved;        // PIC X(7)
        String comments;        // PIC X(50)

        static class ClientAddr {
            String streetAddr;  // PIC X(25)
            String cityCounty;  // PIC X(20)
            String usaState;    // PIC X(15)
        }

        /**
         * Parses a fixed-length string record into an AcctFields object.
         * @param line The raw string line from the input file.
         * @return A populated AcctFields object.
         */
        public static AcctFields parse(String line) {
            AcctFields rec = new AcctFields();
            int offset = 0;

            rec.acctNo = line.substring(offset, offset + 8);
            offset += 8;
            
            // For S9(7)V99, read 9 characters and place decimal point
            String limitStr = line.substring(offset, offset + 9).trim();
            rec.acctLimit = new BigDecimal(limitStr).movePointLeft(2);
            offset += 9;

            String balanceStr = line.substring(offset, offset + 9).trim();
            rec.acctBalance = new BigDecimal(balanceStr).movePointLeft(2);
            offset += 9;

            rec.lastName = line.substring(offset, offset + 20);
            offset += 20;
            rec.firstName = line.substring(offset, offset + 15);
            offset += 15;

            rec.clientAddr = new ClientAddr();
            rec.clientAddr.streetAddr = line.substring(offset, offset + 25);
            offset += 25;
            rec.clientAddr.cityCounty = line.substring(offset, offset + 20);
            offset += 20;
            rec.clientAddr.usaState = line.substring(offset, offset + 15);
            offset += 15;

            rec.reserved = line.substring(offset, offset + 7);
            offset += 7;
            rec.comments = line.substring(offset, offset + 50);
            
            return rec;
        }
    }

    /**
     * Represents the PRINT-LINE file record (FD-PRINT-REC).
     */
    static class FdPrintRec {
        String acctNoO;         // PIC X(8)
        BigDecimal acctLimitO;  // PIC $$,$$$,$$9.99
        BigDecimal acctBalanceO;// PIC $$,$$$,$$9.99
        String lastNameO;       // PIC X(20)
        String firstNameO;      // PIC X(15)
        String commentsO;       // PIC X(50)

        private static final DecimalFormat CURRENCY_FORMAT = 
            new DecimalFormat("$##,##0.00;-$##,##0.00", new DecimalFormatSymbols(Locale.US));
        private static final int CURRENCY_FIELD_WIDTH = 13;

        /**
         * Formats a BigDecimal value into a fixed-width currency string.
         * Corresponds to PIC $$,$$$,$$9.99.
         * @param value The BigDecimal value to format.
         * @return A left-padded string of 13 characters.
         */
        private String formatCurrency(BigDecimal value) {
            String formatted = CURRENCY_FORMAT.format(value);
            return String.format("%" + CURRENCY_FIELD_WIDTH + "s", formatted);
        }

        /**
         * Formats the entire record into a single string for writing to the output file.
         * @return The formatted record line.
         */
        public String format() {
            return new StringBuilder()
                .append(String.format("%-8.8s", acctNoO))
                .append(formatCurrency(acctLimitO))
                .append(formatCurrency(acctBalanceO))
                .append(String.format("%-20.20s", lastNameO))
                .append(String.format("%-15.15s", firstNameO))
                .append(String.format("%-50.50s", commentsO))
                .toString();
        }
    }

    /**
     * Main entry point for the program execution.
     * Corresponds to 0000-Mainline in COBOL.
     */
    public void run() {
        try (BufferedReader reader = new BufferedReader(new FileReader(ACCTREC_DD));
             BufferedWriter writer = new BufferedWriter(new FileWriter(PRTLINE_DD))) {
            
            this.acctRecFile = reader;
            this.printLineFile = writer;

            perform1000BeginJob();
            perform2000Process();
            perform3000EndJob();

        } catch (IOException e) {
            // This block handles any file status errors from OPEN, READ, or WRITE
            System.err.println("** ERROR **: I/O operation failed.");
            System.err.println("Error details: " + e.getMessage());
            // Equivalent to GOBACK on error
            System.exit(1);
        }
    }

    /**
     * Corresponds to COBOL paragraph 1000-Begin-Job.
     * Opens files and performs the initial read.
     */
    private void perform1000BeginJob() throws IOException {
        // OPEN INPUT ACCT-REC and OPEN OUTPUT PRINT-LINE are handled by try-with-resources
        performReadAcctRec();
    }

    /**
     * Corresponds to COBOL paragraph 2000-Process.
     * Loops through the input file records until EOF.
     */
    private void perform2000Process() throws IOException {
        // PERFORM UNTIL WS-AcctRec-EOF
        while (!wsAcctRecEof) {
            perform2100MoveFields();
            performWriteRecord();
            performReadAcctRec();
        }
    }

    /**
     * Corresponds to COBOL paragraph 2100-Move-Fields.
     * Moves data from the input record to the output record structure.
     */
    private void perform2100MoveFields() {
        fdPrintRec = new FdPrintRec();
        fdPrintRec.acctNoO = acctFields.acctNo;
        fdPrintRec.acctLimitO = acctFields.acctLimit;
        fdPrintRec.acctBalanceO = acctFields.acctBalance;
        fdPrintRec.lastNameO = acctFields.lastName;
        fdPrintRec.firstNameO = acctFields.firstName;
        fdPrintRec.commentsO = acctFields.comments;
    }

    /**
     * Corresponds to COBOL paragraph 3000-End-Job.
     * Closes files.
     */
    private void perform3000EndJob() {
        // CLOSE ACCT-REC and PRINT-LINE are handled by try-with-resources
        System.out.println("Program ODS0001 finished successfully.");
    }

    /**
     * Corresponds to COBOL paragraph READ-ACCT-REC.
     * Reads a single record from the input file.
     */
    private void performReadAcctRec() throws IOException {
        String line = acctRecFile.readLine();
        
        // AT END SET WS-AcctRec-EOF TO TRUE
        if (line == null) {
            wsAcctRecEof = true;
        } else {
            // IF WS-AcctRec-Good
            acctFields = AcctFields.parse(line);
        }
        // The COBOL error handling (IF NOT WS-AcctRec-Good AND NOT WS-AcctRec-EOF)
        // is managed by the IOException catch block in the run() method.
    }

    /**
     * Corresponds to COBOL paragraph WRITE-RECORD.
     * Writes a single formatted record to the output file.
     */
    private void performWriteRecord() throws IOException {
        // WRITE FD-PRINT-REC
        printLineFile.write(fdPrintRec.format());
        printLineFile.newLine();
        // The COBOL error handling (IF NOT WS-AcctRpt-Good) is managed by
        // the IOException catch block in the run() method.
    }

    /**
     * The main method, entry point for the Java application.
     * @param args Command line arguments (not used).
     */
    public static void main(String[] args) {
        System.out.println("Starting execution of Ods0001...");
        System.out.println("Expecting input file: " + ACCTREC_DD);
        System.out.println("Will produce output file: " + PRTLINE_DD);
        new Ods0001().run();
    }
}