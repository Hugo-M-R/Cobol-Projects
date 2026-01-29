package com.converted.cobol.mainframe.zos.internal_sort;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Convertido de: SORT1F
 * Description: Program to use COBOL's internal sort facility to sort and process datasets.
 * This version will sort with USING and GIVING.
 */
public class Sort1f {

    // FQNs for files, as in ASSIGN TO
    private static final String INFILE_NAME = "INFILE.DAT";
    private static final String OUTFILE_NAME = "OUTFILE.DAT";
    // SORTWK is a work file, handled in memory in Java

    /**
     * Represents the record structure from the CUSTOMER copybook.
     * Assumed fixed-length format based on context.
     *
     * COBOL:
     * COPY CUSTOMER.
     *
     * Assumed structure:
     * 01 CUSTOMER-RECORD.
     *    05 CUST-ID          PIC X(5).
     *    05 CUST-LAST-NAME   PIC X(20).
     *    05 CUST-FIRST-NAME  PIC X(20).
     *    05 FILLER           PIC X(35).
     */
    public static record CustomerRecord(String custId, String custLastName, String custFirstName, String filler1) {
        private static final int RECORD_LENGTH = 80;

        /**
         * Parses a fixed-width string line into a CustomerRecord.
         * @param line The string line from the input file.
         * @return A new CustomerRecord instance.
         */
        public static CustomerRecord parse(String line) {
            String paddedLine = String.format("%-" + RECORD_LENGTH + "s", line);
            String id = paddedLine.substring(0, 5);
            String lastName = paddedLine.substring(5, 25);
            String firstName = paddedLine.substring(25, 45);
            String filler = paddedLine.substring(45, 80);
            return new CustomerRecord(id, lastName, firstName, filler);
        }

        /**
         * Formats the record into a fixed-width string for file writing.
         * @return A fixed-width string representation of the record.
         */
        public String toFileString() {
            return String.format("%-5s%-20s%-20s%-35s",
                custId,
                custLastName,
                custFirstName,
                filler1
            );
        }
    }

    /**
     * Main execution method, equivalent to PROCEDURE DIVISION.
     */
    public void run() {
        // COBOL: 0000-Mainline.
        beginJob(); // PERFORM 1000-Begin-Job.
        process();  // PERFORM 2000-Process.
        endJob();   // PERFORM 3000-End-Job.
        // COBOL: GOBACK.
    }

    /**
     * Corresponds to 1000-Begin-Job paragraph.
     */
    private void beginJob() {
        // COBOL: 1000-Begin-Job.
        System.out.println("1000-Begin-Job: ");
        System.out.println("Normally, I would have something to do here");
    }

    /**
     * Corresponds to 2000-Process paragraph.
     * This method implements the core SORT logic.
     */
    private void process() {
        // COBOL: 2000-Process.
        // The COBOL SORT verb is a single statement that reads, sorts, and writes.
        // In Java, this is implemented as three distinct steps:
        // 1. Read all records from the input file into a list.
        // 2. Sort the list in memory.
        // 3. Write the sorted list to the output file.

        List<CustomerRecord> records = new ArrayList<>();
        boolean sortOk = true;

        try {
            // Step 1: Read records (equivalent to USING INFile)
            try (BufferedReader reader = new BufferedReader(new FileReader(INFILE_NAME))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    records.add(CustomerRecord.parse(line));
                }
            }

            // Step 2: Sort the list (equivalent to ON ASCENDING KEY SORTFile-Cust-Last-Name)
            records.sort(Comparator.comparing(CustomerRecord::custLastName));

            // Step 3: Write sorted records (equivalent to GIVING OUTFile)
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(OUTFILE_NAME))) {
                for (CustomerRecord record : records) {
                    writer.write(record.toFileString());
                    writer.newLine();
                }
            }

        } catch (IOException e) {
            sortOk = false;
            e.printStackTrace();
        }

        // COBOL: IF SORT-RETURN > 0 ...
        // We check our boolean flag which is set to false in the catch block.
        if (!sortOk) {
            System.out.println("*** WARNING ***");
            System.out.println("  SORT FAILED  ");
        }
    }

    /**
     * Corresponds to 3000-End-Job paragraph.
     */
    private void endJob() {
        // COBOL: 3000-End-Job.
        System.out.println("3000-End-Job: ");
        System.out.println("Normally, I would have something to do here");
    }

    /**
     * Creates a sample input file for demonstration purposes.
     */
    private static void createSampleInputFile() {
        System.out.println("Creating sample input file: " + INFILE_NAME);
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(INFILE_NAME))) {
            writer.write(new CustomerRecord("10001", "SMITH", "JOHN", "").toFileString());
            writer.newLine();
            writer.write(new CustomerRecord("10005", "DOE", "JANE", "").toFileString());
            writer.newLine();
            writer.write(new CustomerRecord("10003", "WILLIAMS", "PETER", "").toFileString());
            writer.newLine();
            writer.write(new CustomerRecord("10002", "JONES", "MARY", "").toFileString());
            writer.newLine();
            writer.write(new CustomerRecord("10004", "BROWN", "PATRICIA", "").toFileString());
            writer.newLine();
        } catch (IOException e) {
            System.err.println("Error creating sample input file: " + e.getMessage());
        }
    }

    /**
     * Entry point of the program.
     * @param args Command line arguments (not used).
     */
    public static void main(String[] args) {
        createSampleInputFile();
        new Sort1f().run();
        System.out.println("\nExecution finished. Check " + OUTFILE_NAME + " for sorted output.");
    }
}