package com.converted.cobol;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.text.DecimalFormat;

/**
 * Converted from: ODS000C
 * Author: Otto B. Fun.
 * Description: This program reads account records, converts numeric fields,
 * and writes them to a printable report file.
 */
public class Ods000c {

    //----------------------------------------------------------------
    // DATA DIVISION - FILE SECTION
    //----------------------------------------------------------------

    /**
     * Represents the FD ACCT-REC and its 01 ACCT-FIELDS record.
     * Note: The original COBOL uses COMP-3 for numeric fields, implying a binary file.
     * For this Java conversion, we assume the input file 'ACCTREC' is a fixed-length text file
     * to align with the use of BufferedReader, as per conversion rules.
     */
    private static class AcctFields {
        String acctNo = "";
        BigDecimal acctLimit = BigDecimal.ZERO;
        BigDecimal acctBalance = BigDecimal.ZERO;
        String lastName = "";
        String firstName = "";
        ClientAddr clientAddr = new ClientAddr();
        String reserved = "";
        String comments = "";

        static class ClientAddr {
            String streetAddr = "";
            String cityCounty = "";
            String usaState = "";
        }

        /**
         * Parses a fixed-length string record from the input file.
         * @param line The string read from the file.
         */
        public void parse(String line) {
            int pos = 0;
            this.acctNo = line.substring(pos, pos += 8);
            // PIC S9(7)V99 is 9 characters (7 integer, 2 decimal) + sign.
            // Assuming text format, we parse 9 digits.
            this.acctLimit = new BigDecimal(line.substring(pos, pos += 9)).movePointLeft(2);
            this.acctBalance = new BigDecimal(line.substring(pos, pos += 9)).movePointLeft(2);
            this.lastName = line.substring(pos, pos += 20);
            this.firstName = line.substring(pos, pos += 15);
            this.clientAddr.streetAddr = line.substring(pos, pos += 25);
            this.clientAddr.cityCounty = line.substring(pos, pos += 20);
            this.clientAddr.usaState = line.substring(pos, pos += 15);
            this.reserved = line.substring(pos, pos += 7);
            this.comments = line.substring(pos, pos += 50);
        }
    }

    /**
     * Represents the FD PRINT-LINE and its 01 PRINT-REC record.
     */
    private static class PrintRec {
        String acctNo = "";
        BigDecimal acctLimit = BigDecimal.ZERO;
        BigDecimal acctBalance = BigDecimal.ZERO;
        String lastName = "";
        String firstName = "";
        ClientAddr clientAddr = new ClientAddr();
        String reserved = ""; // This is a filler in COBOL
        String comments = "";

        static class ClientAddr {
            String streetAddr = "";
            String cityCounty = "";
            String usaState = "";
        }

        /**
         * Formats the record into a fixed-length string for writing to the output file.
         * @return A formatted string representing the record.
         */
        public String format() {
            StringBuilder sb = new StringBuilder();
            sb.append(padRight(acctNo, 8));
            sb.append(formatDecimal(acctLimit, 9, 2));
            sb.append(formatDecimal(acctBalance, 9, 2));
            sb.append(padRight(lastName, 20));
            sb.append(padRight(firstName, 15));
            sb.append(padRight(clientAddr.streetAddr, 25));
            sb.append(padRight(clientAddr.cityCounty, 20));
            sb.append(padRight(clientAddr.usaState, 15));
            sb.append(padRight(reserved, 7));
            sb.append(padRight(comments, 50));
            return sb.toString();
        }

        private static String padRight(String s, int n) {
            return String.format("%-" + n + "s", (s == null) ? "" : s);
        }

        private static String formatDecimal(BigDecimal value, int totalLength, int decimalPlaces) {
            BigDecimal val = (value == null) ? BigDecimal.ZERO : value;
            // Format to a string with leading zeros, no decimal point.
            DecimalFormat df = new DecimalFormat("0".repeat(totalLength));
            return df.format(val.movePointRight(decimalPlaces));
        }
    }

    //----------------------------------------------------------------
    // WORKING-STORAGE SECTION
    //----------------------------------------------------------------
    // 01 FLAGS.
    //   05 LASTREC PIC X VALUE SPACE.
    private boolean lastRecReached = false;

    // File record holders
    private final AcctFields acctFields = new AcctFields();
    private final PrintRec printRec = new PrintRec();

    /**
     * Main business logic method, equivalent to the PROCEDURE DIVISION.
     */
    public void run() {
        // COBOL: OPEN-FILES.
        // OPEN INPUT ACCT-REC.
        // OPEN OUTPUT PRINT-LINE.
        // The try-with-resources statement handles opening and closing files.
        try (BufferedReader acctRecReader = new BufferedReader(new FileReader("ACCTREC", StandardCharsets.UTF_8));
             BufferedWriter printLineWriter = new BufferedWriter(new FileWriter("PRTLINE", StandardCharsets.UTF_8))) {

            // COBOL: READ-NEXT-RECORD.
            // PERFORM READ-RECORD
            readRecord(acctRecReader);

            // PERFORM UNTIL LASTREC = 'Y'
            while (!lastRecReached) {
                // PERFORM WRITE-RECORD
                writeRecord(printLineWriter);
                // PERFORM READ-RECORD
                readRecord(acctRecReader);
            }
            // END-PERFORM

        } catch (IOException e) {
            System.err.println("An I/O error occurred: " + e.getMessage());
            e.printStackTrace();
        }
        // COBOL: CLOSE-STOP.
        // CLOSE ACCT-REC.
        // CLOSE PRINT-LINE.
        // STOP RUN.
        // Files are closed automatically by try-with-resources.
        // Program execution ends when run() method completes.
    }

    /**
     * Equivalent to the READ-RECORD paragraph.
     * Reads a line from the input file and parses it into the acctFields object.
     * Sets the lastRecReached flag if the end of the file is reached.
     * @param reader The BufferedReader for the input file.
     * @throws IOException If an I/O error occurs.
     */
    private void readRecord(BufferedReader reader) throws IOException {
        // COBOL: READ ACCT-REC
        String line = reader.readLine();
        // COBOL: AT END MOVE 'Y' TO LASTREC
        if (line == null) {
            lastRecReached = true;
        } else {
            acctFields.parse(line);
        }
        // COBOL: END-READ.
    }

    /**
     * Equivalent to the WRITE-RECORD paragraph.
     * Moves data from the input record to the output record and writes it to the file.
     * @param writer The BufferedWriter for the output file.
     * @throws IOException If an I/O error occurs.
     */
    private void writeRecord(BufferedWriter writer) throws IOException {
        // COBOL: MOVE CORRESPONDING ACCT-FIELDS TO PRINT-REC.
        moveCorrespondingAcctToPrint();

        // COBOL: WRITE PRINT-REC.
        writer.write(printRec.format());
        writer.newLine();
    }

    /**
     * Simulates the MOVE CORRESPONDING statement by copying fields
     * from the input record structure to the output record structure.
     */
    private void moveCorrespondingAcctToPrint() {
        printRec.acctNo = acctFields.acctNo;
        printRec.acctLimit = acctFields.acctLimit;
        printRec.acctBalance = acctFields.acctBalance;
        printRec.lastName = acctFields.lastName;
        printRec.firstName = acctFields.firstName;
        printRec.clientAddr.streetAddr = acctFields.clientAddr.streetAddr;
        printRec.clientAddr.cityCounty = acctFields.clientAddr.cityCounty;
        printRec.clientAddr.usaState = acctFields.clientAddr.usaState;
        printRec.reserved = acctFields.reserved;
        printRec.comments = acctFields.comments;
    }

    /**
     * Entry point for the application.
     * @param args Command line arguments (not used).
     */
    public static void main(String[] args) {
        new Ods000c().run();
    }
}