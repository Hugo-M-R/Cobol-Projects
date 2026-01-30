package com.converted.cobol.mainframe.zos.internal_sort;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Convertido de: SORT1F
 * Original author: dastagg
 *
 * Overview: This is a series of simple examples demonstrating
 *    COBOL Internal Sorting.
 *
 * List:
 *     SORT1F: Just USING and GIVING
 *     SORT2F: Input Procedure and GIVING
 *     SORT3F: USING and Output Procedure
 *     SORT4F: Input Procedure and Output Procedure.
 *
 * Description: Program to use COBOL's internal sort
 *    facility to sort and process datasets.
 *
 * This version will sort with USING and GIVING.
 */
public class Sort1f {

    // File assignments from FILE-CONTROL
    private static final String IN_FILE_NAME = "INFILE.DAT";
    private static final String OUT_FILE_NAME = "OUTFILE.DAT";

    // --- FILE SECTION ---
    /**
     * Represents the record structure from the 'CUSTOMER' copybook.
     * Used for INFile, SORTFile, and OUTFile.
     * Assumed structure based on SORTFile-Cust-Last-Name key:
     * 01 CUSTOMER-REC.
     *    05 Cust-ID         PIC 9(5).
     *    05 Cust-First-Name PIC X(20).
     *    05 Cust-Last-Name  PIC X(20).
     *    05 FILLER          PIC X(35).
     */
    public record CustomerRecord(String custId, String custFirstName, String custLastName, String filler1) {
        
        private static final int CUST_ID_LEN = 5;
        private static final int CUST_FIRST_NAME_LEN = 20;
        private static final int CUST_LAST_NAME_LEN = 20;
        private static final int FILLER1_LEN = 35;
        private static final int TOTAL_LEN = CUST_ID_LEN + CUST_FIRST_NAME_LEN + CUST_LAST_NAME_LEN + FILLER1_LEN;

        /**
         * Parses a fixed-width string line into a CustomerRecord object.
         * @param line The string line from the input file.
         * @return A new CustomerRecord instance.
         */
        public static CustomerRecord parse(String line) {
            String paddedLine = String.format("%-" + TOTAL_LEN + "s", line);
            int offset = 0;
            
            String id = paddedLine.substring(offset, offset + CUST_ID_LEN);
            offset += CUST_ID_LEN;
            
            String firstName = paddedLine.substring(offset, offset + CUST_FIRST_NAME_LEN);
            offset += CUST_FIRST_NAME_LEN;
            
            String lastName = paddedLine.substring(offset, offset + CUST_LAST_NAME_LEN);
            offset += CUST_LAST_NAME_LEN;
            
            String filler = paddedLine.substring(offset, offset + FILLER1_LEN);
            
            return new CustomerRecord(id, firstName, lastName, filler);
        }

        /**
         * Formats the CustomerRecord object into a fixed-width string for file writing.
         * @return A formatted string representation of the record.
         */
        public String toFileString() {
            return String.format("%-" + CUST_ID_LEN + "s" +
                                 "%-" + CUST_FIRST_NAME_LEN + "s" +
                                 "%-" + CUST_LAST_NAME_LEN + "s" +
                                 "%-" + FILLER1_LEN + "s",
                                 custId, custFirstName, custLastName, filler1);
        }
    }

    /**
     * Main application logic, equivalent to PROCEDURE DIVISION.
     */
    public void run() {
        // Corresponds to 0000-Mainline
        beginJob();
        process();
        endJob();
    }

    /**
     * Corresponds to COBOL paragraph 1000-Begin-Job.
     */
    private void beginJob() {
        // DISPLAY "1000-Begin-Job: "
        System.out.println("1000-Begin-Job: ");
        // DISPLAY "Normally, I would have something to do here"
        System.out.println("Normally, I would have something to do here");
    }

    /**
     * Corresponds to COBOL paragraph 2000-Process.
     * This method simulates the COBOL SORT verb.
     */
    private void process() {
        boolean sortOk = true;
        try {
            // This block simulates:
            // SORT SORTFile
            //    ON ASCENDING KEY
            //       SORTFile-Cust-Last-Name
            //      USING INFile
            //      GIVING OUTFile.

            // 1. Read all records from INFile (USING INFile)
            List<CustomerRecord> records;
            try (BufferedReader reader = new BufferedReader(new FileReader(IN_FILE_NAME))) {
                records = reader.lines()
                                .map(CustomerRecord::parse)
                                .collect(Collectors.toList());
            }

            // 2. Sort the records (ON ASCENDING KEY SORTFile-Cust-Last-Name)
            records.sort(Comparator.comparing(CustomerRecord::custLastName));

            // 3. Write sorted records to OUTFile (GIVING OUTFile)
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(OUT_FILE_NAME))) {
                for (CustomerRecord record : records) {
                    writer.write(record.toFileString());
                    writer.newLine();
                }
            }

        } catch (IOException e) {
            sortOk = false; // Simulates a non-zero SORT-RETURN
            System.err.println("Error during file processing: " + e.getMessage());
            e.printStackTrace();
        }

        // Corresponds to IF SORT-RETURN > 0
        if (!sortOk) {
            // DISPLAY '*** WARNING ***'
            System.out.println("*** WARNING ***");
            // DISPLAY '  SORT FAILED  '
            System.out.println("  SORT FAILED  ");
        }
    }

    /**
     * Corresponds to COBOL paragraph 3000-End-Job.
     */
    private void endJob() {
        // DISPLAY "3000-End-Job: "
        System.out.println("3000-End-Job: ");
        // DISPLAY "Normally, I would have something to do here"
        System.out.println("Normally, I would have something to do here");
    }

    /**
     * Entry point for the Java application.
     * @param args Command line arguments (not used).
     */
    public static void main(String[] args) {
        // Create a sample input file for demonstration purposes.
        createSampleInputFile();
        
        // GOBACK in COBOL is equivalent to returning from main.
        new Sort1f().run();
    }

    /**
     * Helper method to create a sample INFILE.DAT for testing.
     * This makes the example runnable out-of-the-box.
     */
    private static void createSampleInputFile() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(IN_FILE_NAME))) {
            writer.println(new CustomerRecord("00003", "Zoe", "Washington", "This is some filler text for line 3.").toFileString());
            writer.println(new CustomerRecord("00001", "John", "Smith", "This is some filler text for line 1.").toFileString());
            writer.println(new CustomerRecord("00004", "Peter", "Jones", "This is some filler text for line 4.").toFileString());
            writer.println(new CustomerRecord("00002", "Jane", "Doe", "This is some filler text for line 2.").toFileString());
        } catch (IOException e) {
            System.err.println("Failed to create sample input file: " + e.getMessage());
            e.printStackTrace();
        }
    }
}