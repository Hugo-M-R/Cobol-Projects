package com.converted.cobol.mainframe.zos.normal;

import java.io.BufferedWriter;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.text.DecimalFormat;

/**
 * Converted from: ODS0001
 * This program reads a binary file of account records, formats the data,
 * and writes a human-readable report.
 */
public class Ods0001 {

    // --- File and Record Constants ---
    private static final String ACCT_REC_FILENAME = "acctrec.dat";
    private static final String PRINT_LINE_FILENAME = "AccRpt.rpt";
    private static final int ACCT_REC_LENGTH = 170;

    // --- Working-Storage Section ---
    private String wsAcctRecStatus = "00";
    private String wsAcctRptStatus = "00";
    private boolean wsAcctRecEof = false;

    // File record holders
    private AcctFields acctFields;
    private FdPrintRec fdPrintRec;

    // --- Formatting Constants for PIC edit ---
    private static final DecimalFormat CURRENCY_FORMAT = new DecimalFormat("$#,##0.00");

    // --- Input Record Structure (from FILE SECTION FD ACCT-REC) ---
    static class AcctFields {
        String acctNo; // PIC X(8)
        BigDecimal acctLimit; // PIC S9(7)V99 COMP-3
        BigDecimal acctBalance; // PIC S9(7)V99 COMP-3
        String lastName; // PIC X(20)
        String firstName; // PIC X(15)
        ClientAddr clientAddr; // Group Item
        String reserved; // PIC X(7)
        String comments; // PIC X(50)

        static class ClientAddr {
            String streetAddr; // PIC X(25)
            String cityCounty; // PIC X(20)
            String usaState; // PIC X(15)
        }

        /**
         * Parses a fixed-length byte array into an AcctFields object.
         */
        public static AcctFields parse(byte[] recordBytes) {
            AcctFields rec = new AcctFields();
            int offset = 0;

            // Using ISO_8859_1 as a common 8-bit character set for PIC X fields
            rec.acctNo = new String(recordBytes, offset, 8, StandardCharsets.ISO_8859_1);
            offset += 8;
            rec.acctLimit = parsePackedDecimal(recordBytes, offset, 5, 2);
            offset += 5;
            rec.acctBalance = parsePackedDecimal(recordBytes, offset, 5, 2);
            offset += 5;
            rec.lastName = new String(recordBytes, offset, 20, StandardCharsets.ISO_8859_1);
            offset += 20;
            rec.firstName = new String(recordBytes, offset, 15, StandardCharsets.ISO_8859_1);
            offset += 15;
            
            rec.clientAddr = new ClientAddr();
            rec.clientAddr.streetAddr = new String(recordBytes, offset, 25, StandardCharsets.ISO_8859_1);
            offset += 25;
            rec.clientAddr.cityCounty = new String(recordBytes, offset, 20, StandardCharsets.ISO_8859_1);
            offset += 20;
            rec.clientAddr.usaState = new String(recordBytes, offset, 15, StandardCharsets.ISO_8859_1);
            offset += 15;

            rec.reserved = new String(recordBytes, offset, 7, StandardCharsets.ISO_8859_1);
            offset += 7;
            rec.comments = new String(recordBytes, offset, 50, StandardCharsets.ISO_8859_1);
            
            return rec;
        }
    }

    // --- Output Record Structure (from FILE SECTION FD PRINT-LINE) ---
    static class FdPrintRec {
        String acctNoO;      // PIC X(8)
        String acctLimitO;   // PIC $$,$$$,$$9.99
        String acctBalanceO; // PIC $$,$$$,$$9.99
        String lastNameO;    // PIC X(20)
        String firstNameO;   // PIC X(15)
        String commentsO;    // PIC X(50)

        /**
         * Formats the record object into a single fixed-width string for writing.
         */
        public String format() {
            StringBuilder sb = new StringBuilder();
            sb.append(padRight(acctNoO, 8));
            sb.append(acctLimitO); // Already formatted to 12 chars
            sb.append(acctBalanceO); // Already formatted to 12 chars
            sb.append(padRight(lastNameO, 20));
            sb.append(padRight(firstNameO, 15));
            sb.append(padRight(commentsO, 50));
            sb.append(System.lineSeparator());
            return sb.toString();
        }
    }

    /**
     * Main business logic, equivalent to PROCEDURE DIVISION.
     * This method orchestrates the entire process.
     */
    public void run() {
        // 0000-Mainline
        // try-with-resources handles OPEN and CLOSE (part of 1000-Begin-Job and 3000-End-Job)
        try (FileInputStream acctRecStream = new FileInputStream(ACCT_REC_FILENAME);
             BufferedWriter printLineWriter = new BufferedWriter(new FileWriter(PRINT_LINE_FILENAME))) {
            
            // Corresponds to 1000-Begin-Job
            performReadAcctRec(acctRecStream);

            // Corresponds to 2000-Process
            while (!wsAcctRecEof) {
                perform2100MoveFields();
                performWriteRecord(printLineWriter);
                performReadAcctRec(acctRecStream);
            }
            
            // Corresponds to 3000-End-Job (CLOSE files), handled automatically by try-with-resources
            
        } catch (FileNotFoundException e) {
            System.err.println("** ERROR **: Input file not found: " + ACCT_REC_FILENAME);
            System.exit(1);
        } catch (IOException e) {
            System.err.println("** ERROR **: I/O exception during processing.");
            e.printStackTrace();
            System.exit(1);
        }
    }

    /**
     * Equivalent to COBOL paragraph: 2100-Move-Fields.
     * Moves data from the input record to the output record structure and formats it.
     */
    private void perform2100MoveFields() {
        fdPrintRec = new FdPrintRec();
        fdPrintRec.acctNoO = acctFields.acctNo;
        fdPrintRec.acctLimitO = formatCurrency(acctFields.acctLimit);
        fdPrintRec.acctBalanceO = formatCurrency(acctFields.acctBalance);
        fdPrintRec.lastNameO = acctFields.lastName;
        fdPrintRec.firstNameO = acctFields.firstName;
        fdPrintRec.commentsO = acctFields.comments;
    }

    /**
     * Equivalent to COBOL paragraph: READ-ACCT-REC.
     * Reads a fixed-length binary record from the input file.
     */
    private void performReadAcctRec(FileInputStream acctRecStream) throws IOException {
        byte[] buffer = new byte[ACCT_REC_LENGTH];
        int bytesRead = acctRecStream.read(buffer);

        if (bytesRead == -1) {
            // AT END SET WS-AcctRec-EOF TO TRUE
            wsAcctRecEof = true;
            wsAcctRecStatus = "10";
        } else if (bytesRead < ACCT_REC_LENGTH) {
            // Handle incomplete record read, an error condition
            wsAcctRecStatus = "99"; // Custom error status
            System.err.println("** ERROR **: 5000-Read-INFILE");
            System.err.println("Read INFILE Failed. Incomplete record read.");
            System.err.println("File Status: " + wsAcctRecStatus);
            System.exit(1); // GOBACK
        } else {
            // IF WS-AcctRec-Good
            wsAcctRecStatus = "00";
            acctFields = AcctFields.parse(buffer);
        }
    }

    /**
     * Equivalent to COBOL paragraph: WRITE-RECORD.
     * Writes the formatted output record to the report file.
     */
    private void performWriteRecord(BufferedWriter printLineWriter) {
        try {
            printLineWriter.write(fdPrintRec.format());
            wsAcctRptStatus = "00"; // IF WS-AcctRpt-Good
        } catch (IOException e) {
            wsAcctRptStatus = "99"; // Custom error status
            System.err.println("** ERROR **");
            System.err.println("WRITE Account Report Failed.");
            System.err.println("File Status: " + wsAcctRptStatus);
            System.exit(1); // GOBACK
        }
    }

    // --- Helper Methods ---

    /**
     * Formats a BigDecimal value into a fixed-length currency string.
     * Equivalent to MOVE to a PIC $$,$$$,$$9.99 field.
     * @param value The BigDecimal value to format.
     * @return A 12-character string, left-padded with spaces.
     */
    private String formatCurrency(BigDecimal value) {
        String formatted = CURRENCY_FORMAT.format(value);
        return String.format("%12s", formatted);
    }

    /**
     * Pads a string on the right with spaces or truncates it to a specific length.
     * @param s The string to pad.
     * @param n The target length.
     * @return The padded/truncated string.
     */
    private static String padRight(String s, int n) {
        if (s == null) {
            s = "";
        }
        if (s.length() >= n) {
            return s.substring(0, n);
        }
        return String.format("%-" + n + "s", s);
    }

    /**
     * Parses a COBOL COMP-3 (Packed Decimal) field from a byte array.
     * @param buffer The byte array containing the data.
     * @param offset The starting position of the field in the buffer.
     * @param length The length of the field in bytes.
     * @param scale The number of decimal places.
     * @return A BigDecimal representing the value.
     */
    private static BigDecimal parsePackedDecimal(byte[] buffer, int offset, int length, int scale) {
        StringBuilder sb = new StringBuilder();
        boolean isNegative = false;

        for (int i = 0; i < length; i++) {
            int b = buffer[offset + i] & 0xFF;
            int d1 = (b >> 4);
            int d2 = (b & 0x0F);

            if (i == length - 1) { // Last byte contains the sign
                if (d1 > 9) throw new NumberFormatException("Invalid packed decimal digit: " + d1);
                sb.append(d1);
                int signNibble = d2;
                if (signNibble == 0x0B || signNibble == 0x0D) {
                    isNegative = true;
                } else if (!(signNibble == 0x0A || signNibble == 0x0C || signNibble == 0x0E || signNibble == 0x0F)) {
                    throw new NumberFormatException("Invalid packed decimal sign nibble: " + Integer.toHexString(signNibble));
                }
            } else {
                if (d1 > 9 || d2 > 9) throw new NumberFormatException("Invalid packed decimal digit in byte: " + b);
                sb.append(d1);
                sb.append(d2);
            }
        }

        if (sb.length() == 0) {
            return BigDecimal.ZERO.setScale(scale);
        }

        BigInteger unscaledValue = new BigInteger(sb.toString());
        if (isNegative) {
            unscaledValue = unscaledValue.negate();
        }
        return new BigDecimal(unscaledValue, scale);
    }

    /**
     * Entry point of the application.
     * @param args Command line arguments (not used).
     */
    public static void main(String[] args) {
        // To run this, you need a file named "acctrec.dat" in the execution directory.
        // It will produce a file named "AccRpt.rpt".
        System.out.println("Starting ODS0001 program execution...");
        new Ods0001().run();
        System.out.println("ODS0001 program finished.");
    }
}