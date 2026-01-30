package com.converted.cobol;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Converted from: CBL0106
 * Author: Otto B. Boolean.
 */
public class Cbl0106 {

    // --- FILE SECTION Data Structures ---

    /**
     * Represents the ACCT-REC record structure from the input file.
     * Corresponds to: FD ACCT-REC / 01 ACCT-FIELDS.
     */
    static class AcctFields {
        String acctNo;          // PIC X(8)
        BigDecimal acctLimit;   // PIC S9(7)V99 COMP-3
        BigDecimal acctBalance; // PIC S9(7)V99 COMP-3
        String lastName;        // PIC X(20)
        String firstName;       // PIC X(15)
        ClientAddr clientAddr = new ClientAddr();
        String reserved;        // PIC X(7)
        String comments;        // PIC X(50)

        static class ClientAddr {
            String streetAddr;  // PIC X(25)
            String cityCounty;  // PIC X(20)
            String usaState;    // PIC X(15)
        }

        /**
         * Parses a fixed-width string line into an AcctFields object.
         * NOTE: Assumes COMP-3 fields are represented as plain numeric strings
         * in the input text file. For S9(7)V99, this is a 9-digit string.
         * Total record length is assumed to be 178 characters.
         */
        public static AcctFields parse(String line) {
            AcctFields record = new AcctFields();
            int offset = 0;

            record.acctNo = line.substring(offset, offset + 8);
            offset += 8;
            record.acctLimit = parseNumericString(line.substring(offset, offset + 9), 2);
            offset += 9;
            record.acctBalance = parseNumericString(line.substring(offset, offset + 9), 2);
            offset += 9;
            record.lastName = line.substring(offset, offset + 20);
            offset += 20;
            record.firstName = line.substring(offset, offset + 15);
            offset += 15;
            record.clientAddr.streetAddr = line.substring(offset, offset + 25);
            offset += 25;
            record.clientAddr.cityCounty = line.substring(offset, offset + 20);
            offset += 20;
            record.clientAddr.usaState = line.substring(offset, offset + 15);
            offset += 15;
            record.reserved = line.substring(offset, offset + 7);
            offset += 7;
            record.comments = line.substring(offset, offset + 50);
            
            return record;
        }

        private static BigDecimal parseNumericString(String s, int scale) {
            if (s == null || s.trim().isEmpty()) {
                return BigDecimal.ZERO;
            }
            return new BigDecimal(s).movePointLeft(scale);
        }
    }

    // --- WORKING-STORAGE SECTION ---

    // 01 Filler.
    private boolean endOfFile = false; // Represents LASTREC PIC X
    private int dispSub1;              // PIC 9999
    private int sub1;                  // PIC 99

    /**
     * Represents an entry in the OVERLIMIT table.
     * Corresponds to: 01 OVERLIMIT.
     */
    static class OverlimitEntry {
        String olAcctNo;        // PIC X(8)
        BigDecimal olAcctLimit;   // PIC S9(7)V99 COMP-3
        BigDecimal olAcctBalance; // PIC S9(7)V99 COMP-3
        String olLastname;      // PIC X(20)
        String olFirstname;     // PIC X(15)
    }
    // 03 FILLER OCCURS 45 TIMES.
    private final OverlimitEntry[] overlimit = new OverlimitEntry[45];

    // 01 CLIENTS-PER-STATE.
    private int virginiaClients = 0; // VIRGINIA-CLIENTS PIC 9(3)

    // 01 OVERLIMIT-STATUS.
    private String olsStatus = "No Accounts Overlimit "; // PIC X(30)
    private String olsAcctnum = "    ";                  // PIC XXXX

    // 01 HEADER-1.
    private static final String HEADER_1 = "Financial Report for                                                            ";
    
    // 01 HEADER-2. (Dynamic parts will be inserted)
    private static final String HEADER_2_TEMPLATE = "Year %s  Month %s  Day %s                                                        ";

    // 01 HEADER-3.
    private static final String HEADER_3 = "Account   Last Name               Limit        Balance                                  ";

    // 01 HEADER-4.
    private static final String HEADER_4 = "--------  ----------              -------------  -------------                            ";

    // Formatting for PIC $$,$$$,$$9.99
    private static final DecimalFormat CURRENCY_FORMAT = new DecimalFormat("$#,##0.00");

    /**
     * Constructor to initialize data structures.
     */
    public Cbl0106() {
        // Initialize the array for OCCURS
        for (int i = 0; i < overlimit.length; i++) {
            overlimit[i] = new OverlimitEntry();
        }
    }

    /**
     * Main execution logic, equivalent to the PROCEDURE DIVISION.
     */
    public void run() {
        // OPEN-FILES is handled by try-with-resources
        try (BufferedReader acctRecReader = new BufferedReader(new FileReader("ACCTREC"));
             BufferedWriter printLineWriter = new BufferedWriter(new FileWriter("PRTLINE"))) {

            // Corresponds to WRITE-HEADERS paragraph
            writeHeaders(printLineWriter);

            // Corresponds to READ-NEXT-RECORD paragraph
            AcctFields currentRecord = readRecord(acctRecReader);
            
            // PERFORM UNTIL LASTREC = 'Y'
            while (!endOfFile) {
                // PERFORM IS-STATE-VIRGINIA
                isStateVirginia(currentRecord);
                
                // PERFORM IS-OVERLIMIT
                isOverlimit(currentRecord);
                
                // PERFORM WRITE-RECORD
                writeRecord(printLineWriter, currentRecord);
                
                // PERFORM READ-RECORD
                currentRecord = readRecord(acctRecReader);
            }

            // Corresponds to CLOSE-STOP paragraph
            closeStop(printLineWriter);

        } catch (IOException e) {
            e.printStackTrace();
        }
        // STOP RUN is implicit when the method ends.
    }

    /**
     * Corresponds to WRITE-HEADERS paragraph.
     */
    private void writeHeaders(BufferedWriter writer) throws IOException {
        // MOVE FUNCTION CURRENT-DATE TO WS-CURRENT-DATE-DATA
        LocalDate today = LocalDate.now();
        String year = today.format(DateTimeFormatter.ofPattern("yyyy"));
        String month = today.format(DateTimeFormatter.ofPattern("MM"));
        String day = today.format(DateTimeFormatter.ofPattern("dd"));

        // WRITE PRINT-REC FROM HEADER-1
        writer.write(HEADER_1);
        writer.newLine();

        // MOVE WS-CURRENT-YEAR TO HDR-YR, etc. and WRITE
        writer.write(String.format(HEADER_2_TEMPLATE, year, month, day));
        writer.newLine();

        // WRITE PRINT-REC AFTER ADVANCING 1 LINES
        writer.newLine();

        // WRITE PRINT-REC FROM HEADER-3
        writer.write(HEADER_3);
        writer.newLine();

        // WRITE PRINT-REC FROM HEADER-4
        writer.write(HEADER_4);
        writer.newLine();
        
        // MOVE 0 TO SUB1
        this.sub1 = 0;
    }

    /**
     * Corresponds to READ-RECORD paragraph.
     */
    private AcctFields readRecord(BufferedReader reader) throws IOException {
        String line = reader.readLine();
        // AT END MOVE 'Y' TO LASTREC
        if (line == null) {
            this.endOfFile = true;
            return null;
        }
        return AcctFields.parse(line);
    }

    /**
     * Corresponds to IS-STATE-VIRGINIA paragraph.
     */
    private void isStateVirginia(AcctFields record) {
        // IF USA-STATE = 'Virginia'
        if ("Virginia".equalsIgnoreCase(record.clientAddr.usaState.trim())) {
            // ADD 1 TO VIRGINIA-CLIENTS
            this.virginiaClients++;
        }
    }

    /**
     * Corresponds to IS-OVERLIMIT paragraph.
     */
    private void isOverlimit(AcctFields record) {
        // IF ACCT-LIMIT < ACCT-BALANCE
        if (record.acctLimit.compareTo(record.acctBalance) < 0) {
            // ADD 1 TO SUB1
            if (this.sub1 < overlimit.length) {
                this.sub1++;
                // COBOL uses 1-based indexing, Java uses 0-based
                int index = this.sub1 - 1;
                // MOVE ACCT-LIMIT TO OL-ACCT-LIMIT(SUB1), etc.
                overlimit[index].olAcctLimit = record.acctLimit;
                overlimit[index].olAcctBalance = record.acctBalance;
                overlimit[index].olLastname = record.lastName;
                overlimit[index].olFirstname = record.firstName;
            }
        }
    }

    /**
     * Corresponds to WRITE-RECORD paragraph.
     */
    private void writeRecord(BufferedWriter writer, AcctFields record) throws IOException {
        // MOVE ACCT-NO TO ACCT-NO-O, etc.
        String acctNoO = String.format("%-8s", record.acctNo);
        String lastNameO = String.format("%-20s", record.lastName);
        String acctLimitO = formatCurrency(record.acctLimit);
        String acctBalanceO = formatCurrency(record.acctBalance);

        // Build the PRINT-REC string
        String printRec = new StringBuilder()
            .append(acctNoO)
            .append("  ") // FILLER
            .append(lastNameO)
            .append("  ") // FILLER
            .append(String.format("%13s", acctLimitO)) // Padded currency
            .append("  ") // FILLER
            .append(String.format("%13s", acctBalanceO)) // Padded currency
            .append("  ") // FILLER
            .toString();

        // WRITE PRINT-REC
        writer.write(printRec);
        writer.newLine();
    }

    /**
     * Corresponds to the final part of CLOSE-STOP paragraph.
     */
    private void closeStop(BufferedWriter writer) throws IOException {
        // WRITE PRINT-REC FROM CLIENTS-PER-STATE
        String virginiaClientsLine = String.format("Virginia Clients = %03d", this.virginiaClients);
        writer.write(String.format("%-81s", virginiaClientsLine));
        writer.newLine();

        // PERFORM WRITE-OVERLIMIT
        writeOverlimit(writer);
    }

    /**
     * Corresponds to WRITE-OVERLIMIT paragraph.
     */
    private void writeOverlimit(BufferedWriter writer) throws IOException {
        String overlimitStatusLine;
        // IF SUB1 = 0
        if (this.sub1 == 0) {
            // MOVE OVERLIMIT-STATUS TO PRINT-REC
            overlimitStatusLine = String.format("%-79s", this.olsStatus);
        } else {
            // MOVE 'ACCOUNTS OVERLIMIT' TO OLS-STATUS
            this.olsStatus = "ACCOUNTS OVERLIMIT";
            // MOVE SUB1 TO DISP-SUB1
            this.dispSub1 = this.sub1;
            // MOVE DISP-SUB1 TO OLS-ACCTNUM
            this.olsAcctnum = String.format("%4d", this.dispSub1).replace(' ', '0');
            
            // MOVE OVERLIMIT-STATUS TO PRINT-REC
            String tempLine = String.format("%-30s%s", this.olsStatus, this.olsAcctnum);
            overlimitStatusLine = String.format("%-79s", tempLine);
        }
        // WRITE PRINT-REC
        writer.write(overlimitStatusLine);
        writer.newLine();
    }

    /**
     * Helper method to format BigDecimal values into the COBOL
     * PIC $$,$$$,$$9.99 format.
     * @param value The BigDecimal value to format.
     * @return A formatted currency string.
     */
    private String formatCurrency(BigDecimal value) {
        if (value == null) {
            return "";
        }
        // Set scale to 2, as expected by the currency format
        return CURRENCY_FORMAT.format(value.setScale(2, RoundingMode.HALF_UP));
    }

    /**
     * Entry point for the application.
     * Creates dummy input files if they don't exist.
     */
    public static void main(String[] args) {
        // Create a dummy ACCTREC file for testing if it doesn't exist
        try {
            File acctRecFile = new File("ACCTREC");
            if (!acctRecFile.exists()) {
                System.out.println("Creating dummy input file: ACCTREC");
                try (BufferedWriter writer = new BufferedWriter(new FileWriter(acctRecFile))) {
                    // Data must match the 178-character fixed-width format
                    writer.write("1000-A01001234599000987659Washington          George         1600 Pennsylvania Ave    Washington          Virginia       XXXXXXXComment line 1 here.                                 ");
                    writer.newLine();
                    writer.write("2000-B02005000000006500000Jefferson           Thomas         Monticello Mountain      Charlottesville     Virginia       XXXXXXXComment line 2 here.                                 ");
                    writer.newLine();
                    writer.write("3000-C03000100000000150000Roosevelt           Theodore       201 Sagamore Hill Rd     Cove Neck           New York       XXXXXXXComment line 3 here.                                 ");
                    writer.newLine();
                    writer.write("4000-D04000050000000055000Lincoln             Abraham        212 E 6th St             Springfield         Illinois       XXXXXXXComment line 4 here. Overlimit account.            ");
                    writer.newLine();
                }
            }
        } catch (IOException e) {
            System.err.println("Failed to create dummy input file.");
            e.printStackTrace();
        }

        new Cbl0106().run();
        System.out.println("Conversion program finished. Check PRTLINE file for output.");
    }
}