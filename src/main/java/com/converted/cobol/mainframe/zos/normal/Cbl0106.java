package com.converted.cobol.mainframe.zos.normal;

import java.io.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.util.Arrays;

/**
 * Convertido de: CBL0106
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
        ClientAddr clientAddr;  // Group item
        String reserved;        // PIC X(7)
        String comments;        // PIC X(50)

        static class ClientAddr {
            String streetAddr;  // PIC X(25)
            String cityCounty;  // PIC X(20)
            String usaState;    // PIC X(15)
        }

        public static final int RECORD_LENGTH = 8 + 5 + 5 + 20 + 15 + 25 + 20 + 15 + 7 + 50; // 170 bytes

        public static AcctRec parse(byte[] recordBytes) {
            if (recordBytes.length != RECORD_LENGTH) {
                throw new IllegalArgumentException("Invalid record length: " + recordBytes.length);
            }
            AcctRec rec = new AcctRec();
            int offset = 0;

            rec.acctNo = new String(recordBytes, offset, 8, StandardCharsets.ISO_8859_1);
            offset += 8;

            rec.acctLimit = parsePackedDecimal(Arrays.copyOfRange(recordBytes, offset, offset + 5), 2);
            offset += 5;

            rec.acctBalance = parsePackedDecimal(Arrays.copyOfRange(recordBytes, offset, offset + 5), 2);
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

    /**
     * Represents the PRINT-REC record structure.
     * FD PRINT-LINE RECORDING MODE F.
     */
    private static class PrintRec {
        String acctNoO;      // PIC X(8)
        String lastNameO;    // PIC X(20)
        String acctLimitO;   // PIC $$,$$$,$$9.99
        String acctBalanceO; // PIC $$,$$$,$$9.99

        public String format() {
            // Corresponds to the layout of PRINT-REC with FILLERs
            return String.format("%-8s  %-20s  %12s  %12s",
                acctNoO != null ? acctNoO : "",
                lastNameO != null ? lastNameO : "",
                acctLimitO != null ? acctLimitO : "",
                acctBalanceO != null ? acctBalanceO : ""
            );
        }
    }

    // --- WORKING-STORAGE SECTION ---

    private char lastRec = ' ';
    private int dispSub1;
    private int sub1 = 0;

    /**
     * Represents the OVERLIMIT table structure.
     * 01 OVERLIMIT.
     *    03 FILLER OCCURS 45 TIMES.
     */
    private static class OverlimitEntry {
        String olAcctNo;        // PIC X(8)
        BigDecimal olAcctLimit;   // PIC S9(7)V99 COMP-3
        BigDecimal olAcctBalance; // PIC S9(7)V99 COMP-3
        String olLastname;      // PIC X(20)
        String olFirstname;     // PIC X(15)
    }
    private final OverlimitEntry[] overlimit = new OverlimitEntry[45];

    // 01 CLIENTS-PER-STATE
    private int virginiaClients = 0;

    // 01 OVERLIMIT-STATUS
    private String olsStatus = "No Accounts Overlimit ";
    private String olsAcctnum = "    ";

    // Headers
    private static final String HEADER_1 = "Financial Report for";
    private static final String HEADER_3 = "Account   Last Name             Limit         Balance";
    private static final String HEADER_4 = "--------  ----------            ------------  ------------";

    // Current record being processed
    private AcctRec currentAcctRec;

    // Formatting constants for PIC $$,$$$,$$9.99
    private static final DecimalFormat CURRENCY_FORMAT = new DecimalFormat("$##,##0.00");

    // --- PROCEDURE DIVISION ---

    public static void main(String[] args) {
        // Create a dummy input file for testing if it doesn't exist.
        createDummyInputFile("ACCTREC");
        new Cbl0106().run();
    }

    /**
     * Main processing logic, equivalent to the PROCEDURE DIVISION.
     */
    public void run() {
        // OPEN-FILES is handled by try-with-resources
        try (DataInputStream acctRecReader = new DataInputStream(new FileInputStream("ACCTREC"));
             BufferedWriter printLineWriter = new BufferedWriter(new FileWriter("PRTLINE"))) {

            writeHeaders(printLineWriter);
            readNextRecord(acctRecReader, printLineWriter);
            closeStop(printLineWriter);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Corresponds to WRITE-HEADERS paragraph.
     */
    private void writeHeaders(BufferedWriter writer) throws IOException {
        LocalDate today = LocalDate.now();
        String hdrYr = String.valueOf(today.getYear());
        String hdrMo = String.format("%02d", today.getMonthValue());
        String hdrDay = String.format("%02d", today.getDayOfMonth());

        writer.write(HEADER_1);
        writer.newLine();

        String header2 = String.format("Year %s  Month %s  Day %s", hdrYr, hdrMo, hdrDay);
        writer.write(header2);
        writer.newLine();

        writer.newLine(); // MOVE SPACES TO PRINT-REC, WRITE PRINT-REC AFTER ADVANCING 1 LINES.

        writer.write(HEADER_3);
        writer.newLine();
        writer.write(HEADER_4);
        writer.newLine();
        
        // MOVE 0 TO SUB1 is done at field initialization
    }

    /**
     * Corresponds to READ-NEXT-RECORD paragraph.
     */
    private void readNextRecord(DataInputStream reader, BufferedWriter writer) throws IOException {
        readRecord(reader); // PERFORM READ-RECORD
        while (lastRec != 'Y') { // PERFORM UNTIL LASTREC = 'Y'
            isStateVirginia();   // PERFORM IS-STATE-VIRGINIA
            isOverlimit();       // PERFORM IS-OVERLIMIT
            writeRecord(writer); // PERFORM WRITE-RECORD
            readRecord(reader);  // PERFORM READ-RECORD
        }
    }

    /**
     * Corresponds to CLOSE-STOP paragraph.
     */
    private void closeStop(BufferedWriter writer) throws IOException {
        String clientsPerStateLine = String.format("Virginia Clients = %03d", virginiaClients);
        writer.write(clientsPerStateLine);
        writer.newLine();

        writeOverlimit(writer); // PERFORM WRITE-OVERLIMIT

        // CLOSE statements are handled by try-with-resources
        // STOP RUN is equivalent to the end of the run() method
    }

    /**
     * Corresponds to READ-RECORD paragraph.
     */
    private void readRecord(DataInputStream reader) throws IOException {
        byte[] buffer = new byte[AcctRec.RECORD_LENGTH];
        int bytesRead = reader.read(buffer);

        if (bytesRead == -1) { // AT END
            lastRec = 'Y';
        } else if (bytesRead < AcctRec.RECORD_LENGTH) {
            System.err.println("Warning: Partial record read. Treating as end of file.");
            lastRec = 'Y';
        } else {
            currentAcctRec = AcctRec.parse(buffer);
        }
    }

    /**
     * Corresponds to IS-OVERLIMIT paragraph.
     */
    private void isOverlimit() {
        if (currentAcctRec.acctLimit.compareTo(currentAcctRec.acctBalance) < 0) {
            if (sub1 < overlimit.length) {
                sub1++;
                OverlimitEntry entry = new OverlimitEntry();
                entry.olAcctLimit = currentAcctRec.acctLimit;
                entry.olAcctBalance = currentAcctRec.acctBalance;
                entry.olLastname = currentAcctRec.lastName;
                entry.olFirstname = currentAcctRec.firstName;
                entry.olAcctNo = currentAcctRec.acctNo;
                overlimit[sub1 - 1] = entry;
            } else {
                System.err.println("Overlimit array is full. Cannot add more entries.");
            }
        }
    }

    /**
     * Corresponds to IS-STATE-VIRGINIA paragraph.
     */
    private void isStateVirginia() {
        if ("Virginia".equals(currentAcctRec.clientAddr.usaState.trim())) {
            virginiaClients++;
        }
    }

    /**
     * Corresponds to WRITE-OVERLIMIT paragraph.
     */
    private void writeOverlimit(BufferedWriter writer) throws IOException {
        String overlimitStatusLine;
        if (sub1 == 0) {
            overlimitStatusLine = olsStatus;
        } else {
            olsStatus = "ACCOUNTS OVERLIMIT            "; // 30 chars
            dispSub1 = sub1;
            olsAcctnum = String.format("%4d", dispSub1);
            overlimitStatusLine = olsStatus + olsAcctnum;
        }
        writer.write(overlimitStatusLine.trim());
        writer.newLine();
    }

    /**
     * Corresponds to WRITE-RECORD paragraph.
     */
    private void writeRecord(BufferedWriter writer) throws IOException {
        PrintRec printRec = new PrintRec();
        printRec.acctNoO = currentAcctRec.acctNo;
        printRec.lastNameO = currentAcctRec.lastName;
        printRec.acctLimitO = formatCurrency(currentAcctRec.acctLimit);
        printRec.acctBalanceO = formatCurrency(currentAcctRec.acctBalance);

        writer.write(printRec.format());
        writer.newLine();
    }

    // --- Helper Methods ---

    /**
     * Formats a BigDecimal value into a currency string like $##,##0.00.
     */
    private String formatCurrency(BigDecimal value) {
        return CURRENCY_FORMAT.format(value);
    }

    /**
     * Parses a COBOL COMP-3 (Packed Decimal) byte array into a BigDecimal.
     * @param bytes The byte array representing the COMP-3 value.
     * @param scale The number of decimal places.
     * @return The parsed BigDecimal.
     */
    private static BigDecimal parsePackedDecimal(byte[] bytes, int scale) {
        final int positiveSign = 0x0C;
        final int negativeSign = 0x0D;
        final int unsignedSign = 0x0F;

        StringBuilder sb = new StringBuilder();
        boolean isNegative = false;

        for (int i = 0; i < bytes.length; i++) {
            int b = bytes[i] & 0xFF;
            int d1 = b >> 4;
            int d2 = b & 0x0F;

            if (i == bytes.length - 1) { // Last byte with sign
                sb.append(d1);
                if (d2 == negativeSign) {
                    isNegative = true;
                } else if (d2 != positiveSign && d2 != unsignedSign) {
                    // Other positive signs (A, E) are also possible but C and F are standard.
                }
            } else {
                sb.append(d1);
                sb.append(d2);
            }
        }
        
        if (sb.length() == 0) {
            return BigDecimal.ZERO;
        }

        BigInteger unscaledValue = new BigInteger(sb.toString());
        if (isNegative) {
            unscaledValue = unscaledValue.negate();
        }
        return new BigDecimal(unscaledValue, scale);
    }

    /**
     * Helper to create a dummy binary input file for testing purposes.
     */
    private static void createDummyInputFile(String filename) {
        File f = new File(filename);
        if (f.exists()) {
            return;
        }
        try (DataOutputStream dos = new DataOutputStream(new FileOutputStream(filename))) {
            writeAcctRec(dos, "10000001", 5000.00, 1234.56, "SMITH", "JOHN", "123 Main St", "Anytown", "Virginia", "Normal record");
            writeAcctRec(dos, "10000002", 2500.00, 3000.50, "JONES", "SALLY", "456 Oak Ave", "Otherville", "Maryland", "Overlimit record");
            writeAcctRec(dos, "10000003", 10000.00, 9500.00, "WILLIAMS", "ROBERT", "789 Pine Ln", "Someplace", "Virginia", "VA client");
            writeAcctRec(dos, "10000004", 1500.00, 0.00, "BROWN", "PATRICIA", "101 Maple Dr", "Metropolis", "New York", "Zero balance");
            writeAcctRec(dos, "10000005", 0.00, -150.25, "DAVIS", "JAMES", "212 Birch Rd", "Gotham", "New Jersey", "Negative balance");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void writeAcctRec(DataOutputStream dos, String acctNo, double limit, double balance,
                                     String lastName, String firstName, String street, String city, String state,
                                     String comments) throws IOException {
        dos.write(padRight(acctNo, 8).getBytes(StandardCharsets.ISO_8859_1));
        dos.write(toPackedDecimal(limit, 9, 2));
        dos.write(toPackedDecimal(balance, 9, 2));
        dos.write(padRight(lastName, 20).getBytes(StandardCharsets.ISO_8859_1));
        dos.write(padRight(firstName, 15).getBytes(StandardCharsets.ISO_8859_1));
        dos.write(padRight(street, 25).getBytes(StandardCharsets.ISO_8859_1));
        dos.write(padRight(city, 20).getBytes(StandardCharsets.ISO_8859_1));
        dos.write(padRight(state, 15).getBytes(StandardCharsets.ISO_8859_1));
        dos.write(padRight("", 7).getBytes(StandardCharsets.ISO_8859_1)); // RESERVED
        dos.write(padRight(comments, 50).getBytes(StandardCharsets.ISO_8859_1));
    }

    private static String padRight(String s, int n) {
        return String.format("%-" + n + "s", s);
    }

    private static byte[] toPackedDecimal(double value, int totalDigits, int scale) {
        int packedLength = (totalDigits + 2) / 2;
        byte[] bytes = new byte[packedLength];
        
        BigDecimal bd = BigDecimal.valueOf(value).setScale(scale, BigDecimal.ROUND_HALF_UP);
        boolean isNegative = bd.signum() < 0;
        
        String s = bd.abs().toPlainString().replace(".", "");
        
        while (s.length() < totalDigits) {
            s = "0" + s;
        }
        
        int charIndex = 0;
        for (int i = 0; i < packedLength - 1; i++) {
            int d1 = s.charAt(charIndex++) - '0';
            int d2 = s.charAt(charIndex++) - '0';
            bytes[i] = (byte) ((d1 << 4) | d2);
        }
        
        int lastDigit = s.charAt(charIndex) - '0';
        int sign = isNegative ? 0x0D : 0x0C;
        bytes[packedLength - 1] = (byte) ((lastDigit << 4) | sign);
        
        return bytes;
    }
}