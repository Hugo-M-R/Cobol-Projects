package com.converted.cobol.mainframe.zos.normal;

import java.io.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;

/**
 * Converted from: FAVRPT
 * This program reads a file of favorite music groups, calculates the total
 * cost for each, and writes an enhanced record to an output file.
 */
public class Favrpt {

    // --- FILE SECTION ---
    // Represents the input file record structure from FD FAVIN
    private static class FavRecord {
        String groupName;              // PIC X(30)
        int numberOfMusicians;         // PIC 9(02)
        String musicalGenre;           // PIC X(12)
        BigDecimal cdCost;             // PIC 9(3)V99
        BigDecimal shippingCost;       // PIC 9(2)V99
        BigDecimal tax;                // PIC 9(2)V99
        String groupIsStillTogether;   // PIC X

        /**
         * Parses a fixed-width string line into a FavRecord object.
         * @param line The 58-character string from the input file.
         * @return A populated FavRecord object.
         */
        public static FavRecord parse(String line) {
            if (line == null || line.length() < 58) {
                throw new IllegalArgumentException("Input line is too short or null.");
            }
            FavRecord rec = new FavRecord();
            rec.groupName = line.substring(0, 30);
            rec.numberOfMusicians = Integer.parseInt(line.substring(30, 32));
            rec.musicalGenre = line.substring(32, 44);
            rec.cdCost = new BigDecimal(line.substring(44, 49)).movePointLeft(2);
            rec.shippingCost = new BigDecimal(line.substring(49, 53)).movePointLeft(2);
            rec.tax = new BigDecimal(line.substring(53, 57)).movePointLeft(2);
            rec.groupIsStillTogether = line.substring(57, 58);
            return rec;
        }
    }

    // Represents the output file record structure from FD FAVOUT
    private static class FavoutRecord {
        String groupName;              // PIC X(30)
        int numberOfMusicians;         // PIC 9(02)
        String musicalGenre;           // PIC X(12)
        BigDecimal cdCost;             // PIC 9(3)V99
        BigDecimal shippingCost;       // PIC 9(2)V99
        BigDecimal tax;                // PIC 9(2)V99
        String groupIsStillTogether;   // PIC X
        BigDecimal totalCost;          // PIC 9(3)V99

        /**
         * Formats the FavoutRecord object into a fixed-width string for the output file.
         * @return A 63-character formatted string.
         */
        public String format() {
            StringBuilder sb = new StringBuilder();
            sb.append(String.format("%-30.30s", groupName));
            sb.append(String.format("%02d", numberOfMusicians));
            sb.append(String.format("%-12.12s", musicalGenre));
            sb.append(formatDecimal(cdCost, 5));
            sb.append(formatDecimal(shippingCost, 4));
            sb.append(formatDecimal(tax, 4));
            sb.append(String.format("%-1.1s", groupIsStillTogether));
            sb.append(formatDecimal(totalCost, 5));
            return sb.toString();
        }

        private String formatDecimal(BigDecimal value, int totalLength) {
            String plainString = value.setScale(2, RoundingMode.HALF_UP)
                                      .toPlainString()
                                      .replace(".", "");
            return String.format("%0" + totalLength + "d", Long.parseLong(plainString));
        }
    }

    // --- WORKING-STORAGE SECTION ---
    // Corresponds to WS-FILE-STATUS
    private boolean wsFavinEof = false;

    // File record holders
    private FavRecord favRecord;
    
    // I/O Handlers
    private BufferedReader favinReader;
    private BufferedWriter favoutWriter;

    /**
     * Main business logic execution, equivalent to PROCEDURE DIVISION.
     */
    public void run() {
        try (
            // Equivalent to OPEN INPUT FAVIN and OPEN OUTPUT FAVOUT
            BufferedReader reader = new BufferedReader(new FileReader("FAVIN.dat", StandardCharsets.UTF_8));
            BufferedWriter writer = new BufferedWriter(new FileWriter("FAVOUT.dat", StandardCharsets.UTF_8))
        ) {
            this.favinReader = reader;
            this.favoutWriter = writer;

            // PERFORM 1000-Begin-Job
            beginJob();
            
            // PERFORM 2000-Process
            process();
            
            // PERFORM 3000-End-Job
            endJob();

        } catch (IOException e) {
            System.err.println("An I/O error occurred: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Corresponds to COBOL paragraph 1000-Begin-Job.
     * Opens files (handled by try-with-resources) and performs the initial read.
     */
    private void beginJob() throws IOException {
        // READ FAVIN AT END SET WS-Favin-EOF TO TRUE
        readFavin();
    }

    /**
     * Corresponds to COBOL paragraph 2000-Process.
     * Processes records until the end of the input file is reached.
     */
    private void process() throws IOException {
        // PERFORM 5010-Move-Favin-Values UNTIL WS-Favin-EOF
        while (!wsFavinEof) {
            moveFavinValues();
        }
    }

    /**
     * Corresponds to COBOL paragraph 3000-End-Job.
     * Closes files (handled automatically by try-with-resources).
     */
    private void endJob() {
        // CLOSE FAVIN FAVOUT
        System.out.println("Job finished. Files closed automatically.");
    }

    /**
     * Corresponds to COBOL paragraph 5010-Move-Favin-Values.
     * Moves data, performs calculation, writes the output record, and reads the next input record.
     */
    private void moveFavinValues() throws IOException {
        FavoutRecord favoutRecord = new FavoutRecord();

        // MOVE FI-Group-Name TO FO-Group-Name.
        favoutRecord.groupName = favRecord.groupName;
        // MOVE FI-Number-Of-Musicians TO FO-Number-Of-Musicians.
        favoutRecord.numberOfMusicians = favRecord.numberOfMusicians;
        // MOVE FI-Musical-Genre TO FO-Musical-Genre.
        favoutRecord.musicalGenre = favRecord.musicalGenre;
        // MOVE FI-CD-Cost TO FO-CD-Cost.
        favoutRecord.cdCost = favRecord.cdCost;
        // MOVE FI-Shipping-Cost TO FO-Shipping-Cost.
        favoutRecord.shippingCost = favRecord.shippingCost;
        // MOVE FI-Tax TO FO-Tax.
        favoutRecord.tax = favRecord.tax;
        // MOVE FI-Group-Is-Still-Together TO FO-Group-Is-Still-Together.
        favoutRecord.groupIsStillTogether = favRecord.groupIsStillTogether;

        // COMPUTE FO-Total-Cost = FO-CD-Cost + FO-Shipping-Cost + FO-Tax.
        favoutRecord.totalCost = favoutRecord.cdCost
                                     .add(favoutRecord.shippingCost)
                                     .add(favoutRecord.tax);

        // WRITE FAVOUT-REC. (Corrected to FAVOUT-RECORD)
        favoutWriter.write(favoutRecord.format());
        favoutWriter.newLine();

        // READ FAVIN AT END SET WS-Favin-EOF TO TRUE
        readFavin();
    }

    /**
     * Helper method to read a line from FAVIN and parse it.
     * Sets the EOF flag if the end of the file is reached.
     */
    private void readFavin() throws IOException {
        String line = favinReader.readLine();
        if (line == null) {
            wsFavinEof = true;
        } else {
            favRecord = FavRecord.parse(line);
        }
    }

    /**
     * Entry point of the application.
     * Corresponds to the start of the COBOL program execution.
     * @param args Command line arguments (not used).
     */
    public static void main(String[] args) {
        // Equivalent to 0000-Mainline GOBACK.
        new Favrpt().run();
    }
}