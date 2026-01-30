package com.converted.cobol.mainframe.zos.normal;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Converted from: CBL0106
 * Author: Otto B. Boolean.
 */
public class Cbl0106 {

    // --- FILE SECTION ---

    /**
     * Represents the ACCT-REC record structure.
     * FD ACCT-REC RECORDING MODE F.
     */
    private static class AcctRec {
        String acctNo;          // PIC X(8)
        BigDecimal acctLimit;   // PIC S9(7)V99 COMP-3
        BigDecimal acctBalance; // PIC S9(7)V99 COMP-3
        String lastName;        // PIC X(20)
        String firstName;       // PIC X(15)
        ClientAddr clientAddr = new ClientAddr(); // CLIENT-ADDR group
        String reserved;        // PIC X(7)
        String comments;        // PIC X(50)

        static class ClientAddr {
            String streetAddr;  // PIC X(25)
            String cityCounty;  // PIC X(20)
            String usaState;    // PIC X(15)
        }
    }

    // --- WORKING-STORAGE SECTION ---

    // 01 Filler.
    private char lastrec = ' ';         // PIC X VALUE SPACE
    private int dispSub1;               // PIC 9999
    private int sub1 = 0;               // PIC 99

    /**
     * Represents the OVERLIMIT record structure.
     * 01 OVERLIMIT.
     */
    private static class OverlimitRec {
        BigDecimal olAcctLimit;     // PIC S9(7)V99 COMP-3
        BigDecimal olAcctBalance;   // PIC S9(7)V99 COMP-3
        String olLastname;          // PIC X(20)
        String olFirstname;         // PIC X(15)
    }

    // 03 FILLER OCCURS 45 TIMES.
    private final OverlimitRec[] overlimit = new OverlimitRec[45];

    // 01 CLIENTS-PER-STATE.
    private int virginiaClients = 0;    // PIC 9(3) VALUE ZERO

    // 01 OVERLIMIT-STATUS.
    private String olsStatus = "No Accounts Overlimit "; // PIC X(30)
    private String olsAcctnum = "    ";                  // PIC XXXX

    // Headers
    private static final String HEADER_1 = "Financial Report for                                                ";
    private static final String HEADER_3 = "Account   Last Name               Limit       Balance                                       ";
    private static final String HEADER_4 = "--------  ----------               ----------  -------------                                 ";

    // Formatting constants and file paths
    private static final DecimalFormat CURRENCY_FORMAT = new DecimalFormat("$##,##0.00");
    private static final String ACCTREC_FILE_PATH = "ACCTREC.dat";
    private static final String PRTLINE_FILE_PATH = "PRTLINE.txt";

    // Current record being processed
    private AcctRec acctRec;

    /**
     * Main execution logic, equivalent to PROCEDURE DIVISION.
     */
    public void run() {
        // The COBOL program structure is a sequence of paragraphs.
        // We model this with a try-with-resources block for file handling.
        try (BufferedReader acctRecReader = new BufferedReader(new FileReader(ACCTREC_FILE_PATH));
             BufferedWriter printLineWriter = new BufferedWriter(new FileWriter(PRTLINE_FILE_PATH))) {

            // OPEN-FILES is implicitly handled by try-with-resources.

            // Corresponds to WRITE-HEADERS paragraph
            writeHeaders(printLineWriter);

            // Corresponds to READ-NEXT-RECORD paragraph
            readNextRecord(acctRecReader, printLineWriter);

            // Corresponds to CLOSE-STOP paragraph
            closeStop(printLineWriter);

        } catch (IOException e) {
            System.err.println("An error occurred during file processing: " + e.getMessage());
            e.printStackTrace();
        }
        // STOP RUN is implicitly handled by the method ending.
    }

    /**
     * Corresponds to the WRITE-HEADERS paragraph.
     */
    private void writeHeaders(BufferedWriter writer) throws IOException {
        // MOVE FUNCTION CURRENT-DATE TO WS-CURRENT-DATE-DATA.
        LocalDate today = LocalDate.now();
        String hdrYr = today.format(DateTimeFormatter.ofPattern("yyyy"));
        String hdrMo = today.format(DateTimeFormatter.ofPattern("MM"));
        String hdrDay = today.format(DateTimeFormatter.ofPattern("dd"));

        // Build HEADER-2 dynamically
        String header2 = String.format("Year %s  Month %s  Day %s", hdrYr, hdrMo, hdrDay);

        // WRITE PRINT-REC FROM HEADER-1.
        writer.write(HEADER_1);
        writer.newLine();

        // WRITE PRINT-REC FROM HEADER-2.
        writer.write(String.format("%-80s", header2));
        writer.newLine();

        // WRITE PRINT-REC AFTER ADVANCING 1 LINES.
        writer.newLine();

        // WRITE PRINT-REC FROM HEADER-3.
        writer.write(HEADER_3);
        writer.newLine();

        // WRITE PRINT-REC FROM HEADER-4.
        writer.write(HEADER_4);
        writer.newLine();

        // MOVE 0 TO SUB1.
        this.sub1 = 0;
    }

    /**
     * Corresponds to the READ-NEXT-RECORD paragraph.
     */
    private void readNextRecord(BufferedReader reader, BufferedWriter writer) throws IOException {
        // PERFORM READ-RECORD
        readRecord(reader);

        // PERFORM UNTIL LASTREC = 'Y'
        while (lastrec != 'Y') {
            // PERFORM IS-STATE-VIRGINIA
            isStateVirginia();
            // PERFORM IS-OVERLIMIT
            isOverlimit();
            // PERFORM WRITE-RECORD
            writeRecord(writer);
            // PERFORM READ-RECORD
            readRecord(reader);
        }
    }

    /**
     * Corresponds to the CLOSE-STOP paragraph.
     */
    private void closeStop(BufferedWriter writer) throws IOException {
        // WRITE PRINT-REC FROM CLIENTS-PER-STATE.
        String virginiaClientsReport = String.format("Virginia Clients = %03d", this.virginiaClients);
        writer.write(String.format("%-80s", virginiaClientsReport));
        writer.newLine();

        // PERFORM WRITE-OVERLIMIT.
        writeOverlimit(writer);

        // CLOSE ACCT-REC and CLOSE PRINT-LINE are handled by try-with-resources.
    }

    /**
     * Corresponds to the READ-RECORD paragraph.
     * This method parses a fixed-format text line into an AcctRec object.
     */
    private void readRecord(BufferedReader reader) throws IOException {
        String line = reader.readLine();
        // AT END MOVE 'Y' TO LASTREC
        if (line == null) {
            lastrec = 'Y';
        } else {
            // This is a simplification. Real COMP-3 would be binary.
            // We assume the input file is text with numeric fields.
            // S9(7)V99 -> 9 characters (e.g., 001234567 for 12345.67)
            acctRec = new AcctRec();
            int pos = 0;
            acctRec.acctNo = line.substring(pos, pos + 8); pos += 8;
            acctRec.acctLimit = parsePackedDecimal(line.substring(pos, pos + 9), 2); pos += 9;
            acctRec.acctBalance = parsePackedDecimal(line.substring(pos, pos + 9), 2); pos += 9;
            acctRec.lastName = line.substring(pos, pos + 20); pos += 20;
            acctRec.firstName = line.substring(pos, pos + 15); pos += 15;
            acctRec.clientAddr.streetAddr = line.substring(pos, pos + 25); pos += 25;
            acctRec.clientAddr.cityCounty = line.substring(pos, pos + 20); pos += 20;
            acctRec.clientAddr.usaState = line.substring(pos, pos + 15); pos += 15;
            acctRec.reserved = line.substring(pos, pos + 7); pos += 7;
            acctRec.comments = line.substring(pos, pos + 50);
        }
    }

    /**
     * Corresponds to the IS-OVERLIMIT paragraph.
     */
    private void isOverlimit() {
        // IF ACCT-LIMIT < ACCT-BALANCE THEN
        if (acctRec.acctLimit.compareTo(acctRec.acctBalance) < 0) {
            // ADD 1 TO SUB1
            sub1++;
            if (sub1 <= overlimit.length) {
                OverlimitRec olRec = new OverlimitRec();
                // MOVE ACCT-LIMIT TO OL-ACCT-LIMIT(SUB1)
                olRec.olAcctLimit = acctRec.acctLimit;
                // MOVE ACCT-BALANCE TO OL-ACCT-BALANCE(SUB1)
                olRec.olAcctBalance = acctRec.acctBalance;
                // MOVE LAST-NAME TO OL-LASTNAME(SUB1)
                olRec.olLastname = acctRec.lastName;
                // MOVE FIRST-NAME TO OL-FIRSTNAME(SUB1)
                olRec.olFirstname = acctRec.firstName;
                overlimit[sub1 - 1] = olRec;
            }
        }
    }

    /**
     * Corresponds to the IS-STATE-VIRGINIA paragraph.
     */
    private void isStateVirginia() {
        // IF USA-STATE = 'Virginia' THEN
        if ("Virginia".equals(acctRec.clientAddr.usaState.trim())) {
            // ADD 1 TO VIRGINIA-CLIENTS
            virginiaClients++;
        }
    }

    /**
     * Corresponds to the WRITE-OVERLIMIT paragraph.
     */
    private void writeOverlimit(BufferedWriter writer) throws IOException {
        // IF SUB1 = 0 THEN
        if (sub1 == 0) {
            // MOVE OVERLIMIT-STATUS TO PRINT-REC
            // WRITE PRINT-REC
            writer.write(String.format("%-80s", this.olsStatus));
            writer.newLine();
        } else {
            // MOVE 'ACCOUNTS OVERLIMIT' TO OLS-STATUS
            this.olsStatus = "ACCOUNTS OVERLIMIT";
            // MOVE SUB1 TO DISP-SUB1
            this.dispSub1 = this.sub1;
            // MOVE DISP-SUB1 TO OLS-ACCTNUM
            this.olsAcctnum = String.format("%04d", this.dispSub1);
            // MOVE OVERLIMIT-STATUS TO PRINT-REC
            String overlimitReport = this.olsStatus + " " + this.olsAcctnum;
            // WRITE PRINT-REC
            writer.write(String.format("%-80s", overlimitReport));
            writer.newLine();
        }
    }

    /**
     * Corresponds to the WRITE-RECORD paragraph.
     */
    private void writeRecord(BufferedWriter writer) throws IOException {
        // MOVE ACCT-NO TO ACCT-NO-O.
        String acctNoO = acctRec.acctNo;
        // MOVE LAST-NAME TO LAST-NAME-O.
        String lastNameO = acctRec.lastName;
        // MOVE ACCT-LIMIT TO ACCT-LIMIT-O.
        String acctLimitO = formatCurrency(acctRec.acctLimit);
        // MOVE ACCT-BALANCE TO ACCT-BALANCE-O.
        String acctBalanceO = formatCurrency(acctRec.acctBalance);

        // Build the PRINT-REC string with fixed-width formatting
        String printRec = String.format("%-8s  %-20s  %15s  %15s",
                acctNoO,
                lastNameO,
                acctLimitO,
                acctBalanceO);

        // WRITE PRINT-REC.
        writer.write(String.format("%-80s", printRec));
        writer.newLine();
    }

    // --- Utility Methods ---

    /**
     * Parses a string representation of a packed decimal number.
     * e.g., "001234567" with 2 decimal places becomes BigDecimal("12345.67").
     * @param text The numeric string from the file.
     * @param decimalPlaces The number of decimal places.
     * @return A BigDecimal representation.
     */
    private BigDecimal parsePackedDecimal(String text, int decimalPlaces) {
        // This is a simulation for text files. Real COMP-3 is binary.
        boolean isNegative = text.startsWith("-");
        String digits = isNegative ? text.substring(1) : text;
        return new BigDecimal(digits).scaleByPowerOfTen(-decimalPlaces);
    }

    /**
     * Formats a BigDecimal value into a currency string like $##,##0.00.
     * Corresponds to PIC $$,$$$,$$9.99.
     * @param value The BigDecimal value to format.
     * @return The formatted currency string.
     */
    private String formatCurrency(BigDecimal value) {
        return CURRENCY_FORMAT.format(value);
    }

    /**
     * Entry point for the application.
     * @param args Command line arguments (not used).
     */
    public static void main(String[] args) {
        createDummyInputFile();
        new Cbl0106().run();
        System.out.println("Conversion finished. Check the output file: " + PRTLINE_FILE_PATH);
    }

    /**
     * Helper method to create a dummy ACCTREC.dat file for testing purposes.
     */
    private static void createDummyInputFile() {
        File inputFile = new File(ACCTREC_FILE_PATH);
        if (!inputFile.exists()) {
            System.out.println("Creating dummy input file: " + ACCTREC_FILE_PATH);
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(inputFile))) {
                // Record 1: Normal
                writer.write(padRight("10000001", 8) + "005000000" + "001234567" + padRight("SMITH", 20) + padRight("JOHN", 15) + padRight("123 MAIN ST", 25) + padRight("ANYTOWN", 20) + padRight("California", 15) + padRight("", 7) + padRight("Good client", 50));
                writer.newLine();
                // Record 2: Overlimit and Virginia
                writer.write(padRight("10000002", 8) + "001000000" + "001500000" + padRight("DOE", 20) + padRight("JANE", 15) + padRight("456 OAK AVE", 25) + padRight("SPRINGFIELD", 20) + padRight("Virginia", 15) + padRight("", 7) + padRight("Check credit", 50));
                writer.newLine();
                // Record 3: Virginia client, not overlimit
                writer.write(padRight("10000003", 8) + "010000000" + "000500000" + padRight("WILLIAMS", 20) + padRight("PETER", 15) + padRight("789 PINE LN", 25) + padRight("RICHMOND", 20) + padRight("Virginia", 15) + padRight("", 7) + padRight("", 50));
                writer.newLine();
                 // Record 4: Overlimit
                writer.write(padRight("10000004", 8) + "000500000" + "000500001" + padRight("BROWN", 20) + padRight("SALLY", 15) + padRight("101 MAPLE DR", 25) + padRight("METROPOLIS", 20) + padRight("New York", 15) + padRight("", 7) + padRight("Overlimit by 1 cent", 50));
                writer.newLine();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private static String padRight(String s, int n) {
        return String.format("%-" + n + "s", s);
    }
}