package com.converted.cobol.mainframe.zos.normal;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.text.DecimalFormat;
import java.time.LocalDate;

/**
 * Convertido de: ODS0106
 * <p>
 * This Java program is a conversion of the COBOL program ODS0106.
 * It reads an account record file (ACCTREC), processes each record,
 * and generates a financial report (PRTLINE).
 * <p>
 * ASSUMPTIONS:
 * 1. The input file 'ACCTREC' is a fixed-length text file.
 * 2. The packed decimal fields (COMP-3) are represented as right-justified,
 *    zero-padded numeric strings in the text file (e.g., 9 characters for S9(7)V99).
 */
public class Ods0106 {

    // --- FILE SECTION Data Structures (as inner classes) ---

    /**
     * Represents the record structure of the input file ACCT-REC.
     * Corresponds to FD ACCT-REC.
     */
    static class AcctRec {
        String acctNo;          // PIC X(8)
        BigDecimal acctLimit;   // PIC S9(7)V99 COMP-3
        BigDecimal acctBalance; // PIC S9(7)V99 COMP-3
        String lastName;        // PIC X(20)
        String firstName;       // PIC X(15)
        ClientAddr clientAddr = new ClientAddr();
        String reserved;        // PIC X(7)
        String comments;        // PIC X(50)

        /**
         * Represents the nested CLIENT-ADDR structure.
         */
        static class ClientAddr {
            String streetAddr;  // PIC X(25)
            String cityCounty;  // PIC X(20)
            String usaState;    // PIC X(15)
        }
    }

    /**
     * Represents the record structure for accounts that are over their limit.
     * Corresponds to 01 OVERLIMIT.
     */
    static class OverlimitRecord {
        String olAcctNo;        // PIC X(8)
        BigDecimal olAcctLimit; // PIC S9(7)V99 COMP-3
        BigDecimal olAcctBalance; // PIC S9(7)V99 COMP-3
        String olLastname;      // PIC X(20)
        String olFirstname;     // PIC X(15)
    }

    // --- WORKING-STORAGE SECTION Variables ---

    // 01 FILLER
    private char lastrec = ' ';
    private int dispSub1;
    private int sub1;

    // 01 OVERLIMIT (Array for OCCURS)
    private final OverlimitRecord[] overlimit = new OverlimitRecord[45];

    // 01 CLIENTS-PER-STATE
    private int virginiaClients = 0;

    // 01 OVERLIMIT-STATUS
    private String olsStatus = "NO Accounts Overlimit ";
    private String olsAcctnum = "    ";

    // 01 HEADER constants
    private static final String HEADER_1 = "Financial REPORT FOR" + " ".repeat(60);
    private static final String HEADER_3 = "Account   LAST Name               LIMIT       Balance     " + " ".repeat(35);
    private static final String HEADER_4 = "--------  ----------              ----------  ------------- " + " ".repeat(35);

    // Holds the current record being processed from the input file
    private AcctRec acctRec;

    // Formatting for currency fields (PIC $$,$$$,$$9.99)
    private static final DecimalFormat CURRENCY_FORMAT = new DecimalFormat("$##,###,##0.00");

    /**
     * Entry point of the program.
     * Corresponds to the execution of the COBOL program.
     * @param args Command line arguments: input file name, output file name.
     */
    public static void main(String[] args) {
        String inputFile = (args.length > 0) ? args[0] : "ACCTREC";
        String outputFile = (args.length > 1) ? args[1] : "PRTLINE";
        System.out.printf("Starting conversion process. Input: %s, Output: %s%n", inputFile, outputFile);
        new Ods0106().run(inputFile, outputFile);
        System.out.println("Processing complete.");
    }

    /**
     * Main execution flow, equivalent to 0000-MAINLINE.
     * @param inputFileName The name of the input file (e.g., "ACCTREC").
     * @param outputFileName The name of the output file (e.g., "PRTLINE").
     */
    public void run(String inputFileName, String outputFileName) {
        // try-with-resources handles OPEN and CLOSE for files
        try (BufferedReader acctRecReader = new BufferedReader(new FileReader(inputFileName));
             BufferedWriter printLineWriter = new BufferedWriter(new FileWriter(outputFileName))) {

            // PERFORM 1000-BOJ
            boj1000(printLineWriter);
            // PERFORM 2000-PROCESS
            process2000(acctRecReader, printLineWriter);
            // PERFORM 3000-EOJ
            eoj3000(printLineWriter);

        } catch (IOException e) {
            System.err.println("An error occurred during file processing: " + e.getMessage());
            e.printStackTrace();
        }
        // GOBACK is implicit when the method ends
    }

    // --- PROCEDURE DIVISION Paragraphs (as methods) ---

    /**
     * Corresponds to 1000-BOJ (Beginning of Job).
     */
    private void boj1000(BufferedWriter writer) throws IOException {
        // OPEN INPUT/OUTPUT is handled by try-with-resources in run()
        // PERFORM 6010-WRITE-HEADERS
        writeHeaders6010(writer);
    }

    /**
     * Corresponds to 2000-PROCESS.
     */
    private void process2000(BufferedReader reader, BufferedWriter writer) throws IOException {
        // PERFORM 5000-READ-RECORD
        readRecord5000(reader);
        // PERFORM UNTIL LASTREC = 'Y'
        while (lastrec != 'Y') {
            // PERFORM 2210-IS-STATE-VIRGINIA
            isStateVirginia2210();
            // PERFORM 2220-IS-OVERLIMIT
            isOverlimit2220();
            // PERFORM 6000-WRITE-RECORD
            writeRecord6000(writer);
            // PERFORM 5000-READ-RECORD
            readRecord5000(reader);
        }
    }

    /**
     * Corresponds to 2210-IS-STATE-VIRGINIA.
     */
    private void isStateVirginia2210() {
        if (acctRec != null && "Virginia".equalsIgnoreCase(acctRec.clientAddr.usaState.trim())) {
            // ADD 1 TO VIRGINIA-CLIENTS
            virginiaClients++;
        }
    }

    /**
     * Corresponds to 2220-IS-OVERLIMIT.
     */
    private void isOverlimit2220() {
        // IF ACCT-LIMIT < ACCT-BALANCE
        if (acctRec != null && acctRec.acctLimit.compareTo(acctRec.acctBalance) < 0) {
            if (sub1 < overlimit.length) {
                // ADD 1 TO SUB1
                sub1++;
                OverlimitRecord olRecord = new OverlimitRecord();
                // MOVE ACCT-LIMIT TO OL-ACCT-LIMIT(SUB1)
                olRecord.olAcctLimit = acctRec.acctLimit;
                // MOVE ACCT-BALANCE TO OL-ACCT-BALANCE(SUB1)
                olRecord.olAcctBalance = acctRec.acctBalance;
                // MOVE LAST-NAME TO OL-LASTNAME(SUB1)
                olRecord.olLastname = acctRec.lastName;
                // MOVE FIRST-NAME TO OL-FIRSTNAME(SUB1)
                olRecord.olFirstname = acctRec.firstName;
                // Note: The COBOL program does not move ACCT-NO to OL-ACCT-NO.
                // This conversion faithfully reproduces that logic.
                overlimit[sub1 - 1] = olRecord; // Java arrays are 0-based
            }
        }
    }

    /**
     * Corresponds to 3000-EOJ (End of Job).
     */
    private void eoj3000(BufferedWriter writer) throws IOException {
        // WRITE PRINT-REC FROM CLIENTS-PER-STATE
        String virginiaClientsLine = String.format("Virginia Clients = %03d", virginiaClients) + " ".repeat(59);
        writer.write(virginiaClientsLine);
        writer.newLine();

        // PERFORM 6020-WRITE-OVERLIMIT
        writeOverlimit6020(writer);

        // CLOSE ACCT-REC and CLOSE PRINT-LINE are handled by try-with-resources
    }

    /**
     * Corresponds to 5000-READ-RECORD.
     */
    private void readRecord5000(BufferedReader reader) throws IOException {
        String line = reader.readLine();
        // AT END MOVE 'Y' TO LASTREC
        if (line == null) {
            lastrec = 'Y';
            acctRec = null;
        } else {
            acctRec = parseAcctRec(line);
        }
    }

    /**
     * Corresponds to 6000-WRITE-RECORD.
     */
    private void writeRecord6000(BufferedWriter writer) throws IOException {
        if (acctRec == null) return;

        // MOVE fields to output record and format
        String acctNoO = acctRec.acctNo;
        String lastNameO = acctRec.lastName;
        String acctLimitO = formatCurrency(acctRec.acctLimit);
        String acctBalanceO = formatCurrency(acctRec.acctBalance);

        // Build the output record string, matching COBOL layout with FILLERs
        String printRec = String.format("%-8s  %-20s  %12s  %12s  ",
                acctNoO,
                lastNameO,
                acctLimitO,
                acctBalanceO);

        // WRITE PRINT-REC
        writer.write(printRec);
        writer.newLine();
    }

    /**
     * Corresponds to 6010-WRITE-HEADERS.
     */
    private void writeHeaders6010(BufferedWriter writer) throws IOException {
        // MOVE FUNCTION CURRENT-DATE TO WS-CURRENT-DATE-DATA
        LocalDate today = LocalDate.now();
        String hdrYr = String.valueOf(today.getYear());
        String hdrMo = String.format("%02d", today.getMonthValue());
        String hdrDay = String.format("%02d", today.getDayOfMonth());

        String header2 = String.format("Year %s  Month %s  DAY %s%s",
                hdrYr, hdrMo, hdrDay, " ".repeat(56));

        // WRITE PRINT-REC FROM HEADER-1
        writer.write(HEADER_1);
        writer.newLine();
        // WRITE PRINT-REC FROM HEADER-2
        writer.write(header2);
        writer.newLine();
        // WRITE PRINT-REC AFTER ADVANCING 1 LINES
        writer.newLine();
        // WRITE PRINT-REC FROM HEADER-3
        writer.write(HEADER_3);
        writer.newLine();
        // WRITE PRINT-REC FROM HEADER-4
        writer.write(HEADER_4);
        writer.newLine();
        // MOVE SPACES TO PRINT-REC (implied blank line)
        writer.newLine();

        // MOVE 0 TO SUB1
        sub1 = 0;
    }

    /**
     * Corresponds to 6020-WRITE-OVERLIMIT.
     */
    private void writeOverlimit6020(BufferedWriter writer) throws IOException {
        String statusLine;
        // IF SUB1 = 0
        if (sub1 == 0) {
            // MOVE OVERLIMIT-STATUS TO PRINT-REC
            statusLine = olsStatus + " ".repeat(49); // OLS-ACCTNUM (4) + FILLER (45)
        } else {
            // MOVE 'ACCOUNTS OVERLIMIT' TO OLS-STATUS
            olsStatus = "ACCOUNTS OVERLIMIT            "; // 30 chars
            // MOVE SUB1 TO DISP-SUB1
            dispSub1 = sub1;
            // MOVE DISP-SUB1 TO OLS-ACCTNUM
            olsAcctnum = String.format("%4s", dispSub1).replace(' ', '0'); // PIC XXXX
            // MOVE OVERLIMIT-STATUS TO PRINT-REC
            statusLine = olsStatus + olsAcctnum + " ".repeat(45);
        }
        // WRITE PRINT-REC
        writer.write(statusLine);
        writer.newLine();
    }

    // --- Helper Methods for Parsing and Formatting ---

    /**
     * Parses a fixed-length string into an AcctRec object.
     * @param line The string line read from the input file.
     * @return A populated AcctRec object.
     */
    private AcctRec parseAcctRec(String line) {
        AcctRec record = new AcctRec();
        int pos = 0;
        record.acctNo = line.substring(pos, pos += 8);
        record.acctLimit = parseS97v99(line.substring(pos, pos += 9));
        record.acctBalance = parseS97v99(line.substring(pos, pos += 9));
        record.lastName = line.substring(pos, pos += 20);
        record.firstName = line.substring(pos, pos += 15);
        record.clientAddr.streetAddr = line.substring(pos, pos += 25);
        record.clientAddr.cityCounty = line.substring(pos, pos += 20);
        record.clientAddr.usaState = line.substring(pos, pos += 15);
        record.reserved = line.substring(pos, pos += 7);
        record.comments = line.substring(pos, pos += 50);
        return record;
    }

    /**
     * Parses a string representation of a S9(7)V99 field.
     * Assumes a 9-character string of digits, e.g., "001234567" -> 12345.67.
     * This is a simplification for converting a text file representation of COMP-3.
     * @param s The 9-character numeric string.
     * @return A BigDecimal with a scale of 2.
     */
    private BigDecimal parseS97v99(String s) {
        if (s == null || s.trim().isEmpty()) {
            return BigDecimal.ZERO;
        }
        // Create a BigDecimal from the integer string with a scale of 2
        return new BigDecimal(new BigInteger(s.trim()), 2);
    }

    /**
     * Formats a BigDecimal value into the COBOL PIC $$,$$$,$$9.99 format.
     * @param value The BigDecimal value to format.
     * @return The formatted currency string.
     */
    private String formatCurrency(BigDecimal value) {
        return CURRENCY_FORMAT.format(value);
    }
}