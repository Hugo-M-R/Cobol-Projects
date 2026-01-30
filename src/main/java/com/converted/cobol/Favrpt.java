package com.converted.cobol;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;

/**
 * Converted from: FAVRPT
 * REMARKS: This program reads a file of favorite music groups, calculates
 * the total cost for their CDs, and writes an enhanced record to an output file.
 */
public class Favrpt {

    // --- FILE SECTION ---
    // Represents the input record from FAVIN
    // 01 FAV-RECORD.
    public record FavRecord(
        // 12 FI-Group-Name PIC X(30).
        String groupName,
        // 12 FI-Number-Of-Musicians PIC 9(02).
        int numberOfMusicians,
        // 12 FI-Musical-Genre PIC X(12).
        String musicalGenre,
        // 15 FI-CD-Cost PIC 9(3)V99.
        BigDecimal cdCost,
        // 15 FI-Shipping-Cost PIC 9(2)V99.
        BigDecimal shippingCost,
        // 15 FI-Tax PIC 9(2)V99.
        BigDecimal tax,
        // 12 FI-Group-Is-Still-Together PIC X.
        String groupIsStillTogether
    ) {
        /**
         * Parses a fixed-length string line into a FavRecord object.
         * Corresponds to reading a record from FAVIN.
         */
        public static FavRecord parse(String line) {
            if (line.length() < 58) {
                line = String.format("%-58s", line); // Pad if line is too short
            }
            String groupName = line.substring(0, 30).trim();
            int numberOfMusicians = Integer.parseInt(line.substring(30, 32));
            String musicalGenre = line.substring(32, 44).trim();
            BigDecimal cdCost = CobolUtils.parseDecimal(line.substring(44, 49), 2);
            BigDecimal shippingCost = CobolUtils.parseDecimal(line.substring(49, 53), 2);
            BigDecimal tax = CobolUtils.parseDecimal(line.substring(53, 57), 2);
            String groupIsStillTogether = line.substring(57, 58);

            return new FavRecord(groupName, numberOfMusicians, musicalGenre, cdCost, shippingCost, tax, groupIsStillTogether);
        }
    }

    // Represents the output record for FAVOUT
    // 01 FAVOUT-RECORD.
    public record FavoutRecord(
        // 12 FO-Group-Name PIC X(30).
        String groupName,
        // 12 FO-Number-Of-Musicians PIC 9(02).
        int numberOfMusicians,
        // 12 FO-Musical-Genre PIC X(12).
        String musicalGenre,
        // 15 FO-CD-Cost PIC 9(3)V99.
        BigDecimal cdCost,
        // 15 FO-Shipping-Cost PIC 9(2)V99.
        BigDecimal shippingCost,
        // 15 FO-Tax PIC 9(2)V99.
        BigDecimal tax,
        // 12 FO-Group-Is-Still-Together PIC X.
        String groupIsStillTogether,
        // 12 FO-Total-Cost PIC 9(3)V99.
        BigDecimal totalCost
    ) {
        /**
         * Formats the record object into a fixed-length string for writing.
         * Corresponds to writing a record to FAVOUT.
         */
        public String toRecordString() {
            StringBuilder sb = new StringBuilder(63);
            sb.append(CobolUtils.formatAlphanumeric(groupName, 30));
            sb.append(CobolUtils.formatNumeric(numberOfMusicians, 2));
            sb.append(CobolUtils.formatAlphanumeric(musicalGenre, 12));
            sb.append(CobolUtils.formatDecimal(cdCost, 3, 2));
            sb.append(CobolUtils.formatDecimal(shippingCost, 2, 2));
            sb.append(CobolUtils.formatDecimal(tax, 2, 2));
            sb.append(CobolUtils.formatAlphanumeric(groupIsStillTogether, 1));
            sb.append(CobolUtils.formatDecimal(totalCost, 3, 2));
            return sb.toString();
        }
    }

    // --- WORKING-STORAGE SECTION ---
    // 01 WS-FILE-STATUS.
    // Java handles file status via exceptions and null checks.
    // 88 WS-Favin-EOF is represented by reader.readLine() returning null.
    private static final String FAVIN_FILENAME = "FAVIN.dat";
    private static final String FAVOUT_FILENAME = "FAVOUT.dat";

    /**
     * Main execution method, equivalent to the PROCEDURE DIVISION.
     */
    public void run() {
        // Corresponds to 0000-Mainline
        System.out.println("Starting COBOL program FAVRPT conversion...");

        try (BufferedReader favin = new BufferedReader(new FileReader(FAVIN_FILENAME));
             BufferedWriter favout = new BufferedWriter(new FileWriter(FAVOUT_FILENAME))) {

            // PERFORM 1000-Begin-Job.
            String currentLine = beginJob(favin);

            // PERFORM 2000-Process.
            process(currentLine, favin, favout);

            // PERFORM 3000-End-Job.
            endJob();

        } catch (IOException e) {
            System.err.println("An I/O error occurred: " + e.getMessage());
            e.printStackTrace(System.err);
        }
        System.out.println("Program finished.");
    }

    /**
     * Corresponds to 1000-Begin-Job paragraph.
     * Opens files (handled by try-with-resources) and performs the initial read.
     */
    private String beginJob(BufferedReader favin) throws IOException {
        // OPEN INPUT FAVIN and OPEN OUTPUT FAVOUT are handled by try-with-resources.
        System.out.println("Files opened. Performing initial read from " + FAVIN_FILENAME);
        // READ FAVIN AT END SET WS-Favin-EOF TO TRUE
        return favin.readLine();
    }

    /**
     * Corresponds to 2000-Process paragraph.
     * Processes records until the end of the input file.
     */
    private void process(String initialLine, BufferedReader favin, BufferedWriter favout) throws IOException {
        String currentLine = initialLine;
        int recordCount = 0;

        // PERFORM 5010-Move-Favin-Values UNTIL WS-Favin-EOF
        while (currentLine != null) {
            currentLine = moveFavinValues(currentLine, favin, favout);
            recordCount++;
        }
        System.out.println("Processing complete. " + recordCount + " records processed.");
    }

    /**
     * Corresponds to 5010-Move-Favin-Values paragraph.
     * Processes a single record: moves data, computes total, writes, and reads the next record.
     */
    private String moveFavinValues(String line, BufferedReader favin, BufferedWriter favout) throws IOException {
        FavRecord inRec = FavRecord.parse(line);

        // MOVE FI-Group-Name TO FO-Group-Name.
        // ... and other moves are handled by creating the FavoutRecord.

        // COMPUTE FO-Total-Cost = FO-CD-Cost + FO-Shipping-Cost + FO-Tax.
        BigDecimal totalCost = inRec.cdCost().add(inRec.shippingCost()).add(inRec.tax());

        FavoutRecord outRec = new FavoutRecord(
            inRec.groupName(),
            inRec.numberOfMusicians(),
            inRec.musicalGenre(),
            inRec.cdCost(),
            inRec.shippingCost(),
            inRec.tax(),
            inRec.groupIsStillTogether(),
            totalCost
        );

        // WRITE FAVOUT-REC.
        favout.write(outRec.toRecordString());
        favout.newLine();

        // READ FAVIN AT END SET WS-Favin-EOF TO TRUE
        return favin.readLine();
    }

    /**
     * Corresponds to 3000-End-Job paragraph.
     * Closes files (handled by try-with-resources).
     */
    private void endJob() {
        // CLOSE FAVIN FAVOUT is handled automatically by the try-with-resources block.
        System.out.println("Closing files " + FAVIN_FILENAME + " and " + FAVOUT_FILENAME);
    }

    /**
     * Entry point for the application.
     */
    public static void main(String[] args) {
        new Favrpt().run();
    }

    /**
     * Utility class for COBOL-like data conversions.
     */
    private static class CobolUtils {
        /**
         * Parses a string of digits into a BigDecimal with a specified scale.
         * e.g., "012345" with scale 2 becomes 123.45
         */
        public static BigDecimal parseDecimal(String s, int scale) {
            return new BigDecimal(new BigInteger(s), scale);
        }

        /**
         * Formats a BigDecimal into a zero-padded string of digits.
         * e.g., 123.45 with integerPart=3, fractionalPart=2 becomes "12345"
         */
        public static String formatDecimal(BigDecimal value, int integerPart, int fractionalPart) {
            int totalLength = integerPart + fractionalPart;
            BigInteger unscaledValue = value.setScale(fractionalPart, RoundingMode.HALF_UP).unscaledValue();
            return String.format("%0" + totalLength + "d", unscaledValue);
        }

        /**
         * Formats a number into a zero-padded string.
         * e.g., 7 with length 2 becomes "07"
         */
        public static String formatNumeric(long value, int length) {
            return String.format("%0" + length + "d", value);
        }

        /**
         * Formats a string to a fixed length, padding with spaces on the right or truncating.
         */
        public static String formatAlphanumeric(String s, int length) {
            if (s == null) s = "";
            if (s.length() > length) {
                return s.substring(0, length);
            }
            return String.format("%-" + length + "s", s);
        }
    }
}