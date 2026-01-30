package com.converted.cobol;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Converted from: SORT1F
 * Original author: dastagg
 * Description: This program uses a simple SORT with USING and GIVING clauses.
 * It reads all records from an input file, sorts them based on the customer's
 * last name, and writes the sorted records to an output file.
 */
public class Sort1f {

    // File assignments from FILE-CONTROL
    private static final String INFILE_PATH = "INFILE.DAT";
    private static final String OUTFILE_PATH = "OUTFILE.DAT";
    // SORTWK is handled in memory in this Java implementation

    /**
     * Represents the record structure from the CUSTOMER copybook.
     * FD INFile, SD SORTFile, and FD OUTFile all use this structure.
     * Assumed structure based on sort key and common practices:
     * 01 CUSTOMER-RECORD.
     *    05 CUST-ID         PIC 9(5).
     *    05 CUST-FIRST-NAME PIC X(20).
     *    05 CUST-LAST-NAME  PIC X(20).
     *    05 FILLER          PIC X(35).
     * Total length: 80 bytes.
     */
    static class CustomerRecord {
        private String custId;
        private String custFirstName;
        private String custLastName;
        private String filler1;

        public CustomerRecord(String custId, String custFirstName, String custLastName, String filler1) {
            this.custId = custId;
            this.custFirstName = custFirstName;
            this.custLastName = custLastName;
            this.filler1 = filler1;
        }

        public String getCustLastName() {
            return custLastName;
        }

        /**
         * Parses a fixed-length string record into a CustomerRecord object.
         * @param line The 80-character string from the input file.
         * @return A new CustomerRecord instance.
         */
        public static CustomerRecord parse(String line) {
            if (line.length() != 80) {
                // Pad or truncate to ensure consistent parsing
                line = String.format("%-80.80s", line);
            }
            String id = line.substring(0, 5);
            String firstName = line.substring(5, 25);
            String lastName = line.substring(25, 45);
            String filler = line.substring(45, 80);
            return new CustomerRecord(id, firstName, lastName, filler);
        }

        /**
         * Formats the CustomerRecord object back into a fixed-length string record.
         * @return An 80-character string for the output file.
         */
        public String toRecordString() {
            return String.format("%-5s%-20s%-20s%-35s",
                custId,
                custFirstName,
                custLastName,
                filler1
            );
        }

        @Override
        public String toString() {
            return "CustomerRecord{" +
                   "custId='" + custId.trim() + '\'' +
                   ", custFirstName='" + custFirstName.trim() + '\'' +
                   ", custLastName='" + custLastName.trim() + '\'' +
                   '}';
        }
    }

    /**
     * Main execution method, equivalent to PROCEDURE DIVISION.
     */
    public void run() {
        // COBOL: PERFORM 1000-Begin-Job.
        beginJob();
        // COBOL: PERFORM 2000-Process.
        process();
        // COBOL: PERFORM 3000-End-Job.
        endJob();
        // COBOL: GOBACK.
    }

    /**
     * Corresponds to the 1000-Begin-Job paragraph.
     */
    private void beginJob() {
        // COBOL: DISPLAY "1000-Begin-Job: ".
        System.out.println("1000-Begin-Job: ");
        // COBOL: DISPLAY "Normally, I would have something to do here".
        System.out.println("Normally, I would have something to do here");
    }

    /**
     * Corresponds to the 2000-Process paragraph.
     * This method implements the core SORT logic.
     */
    private void process() {
        // COBOL: SORT SORTFile
        //           ON ASCENDING KEY SORTFile-Cust-Last-Name
        //           USING INFile
        //           GIVING OUTFile.
        // The Java equivalent is to read all records into a list, sort the list,
        // and then write the list to the output file.

        List<CustomerRecord> records = new ArrayList<>();
        boolean sortOk = true;

        try {
            // Read all records from INFile (USING INFile)
            try (BufferedReader reader = new BufferedReader(new FileReader(INFILE_PATH))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    records.add(CustomerRecord.parse(line));
                }
            }

            // Sort the records in memory (ON ASCENDING KEY)
            records.sort(Comparator.comparing(CustomerRecord::getCustLastName));

            // Write the sorted records to OUTFile (GIVING OUTFile)
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(OUTFILE_PATH))) {
                for (CustomerRecord record : records) {
                    writer.write(record.toRecordString());
                    writer.newLine();
                }
            }

        } catch (IOException e) {
            sortOk = false;
            System.err.println("An error occurred during the sort process: " + e.getMessage());
            e.printStackTrace();
        }

        // COBOL: IF SORT-RETURN > 0
        if (!sortOk) {
            // COBOL: DISPLAY '*** WARNING ***'
            System.out.println("*** WARNING ***");
            // COBOL: DISPLAY '  SORT FAILED  '
            System.out.println("  SORT FAILED  ");
        }
    }

    /**
     * Corresponds to the 3000-End-Job paragraph.
     */
    private void endJob() {
        // COBOL: DISPLAY "3000-End-Job: ".
        System.out.println("3000-End-Job: ");
        // COBOL: DISPLAY "Normally, I would have something to do here".
        System.out.println("Normally, I would have something to do here");
    }

    /**
     * Entry point for the Java application.
     * @param args Command line arguments (not used).
     */
    public static void main(String[] args) {
        try {
            createSampleInputFile();
            System.out.println("--- Starting SORT1F execution ---");
            new Sort1f().run();
            System.out.println("--- SORT1F execution finished ---");
            System.out.println("\nContents of " + INFILE_PATH + " (Input):");
            Files.lines(Paths.get(INFILE_PATH)).forEach(System.out::println);
            System.out.println("\nContents of " + OUTFILE_PATH + " (Sorted Output):");
            Files.lines(Paths.get(OUTFILE_PATH)).forEach(System.out::println);
        } catch (IOException e) {
            System.err.println("Failed to run the program: " + e.getMessage());
        }
    }

    /**
     * Helper method to create a sample input file for demonstration purposes.
     * This makes the program runnable out-of-the-box.
     */
    private static void createSampleInputFile() throws IOException {
        System.out.println("Creating sample input file: " + INFILE_PATH);
        try (PrintWriter writer = new PrintWriter(new FileWriter(INFILE_PATH))) {
            writer.println(new CustomerRecord("00100", "John", "Smith", "Data1").toRecordString());
            writer.println(new CustomerRecord("00200", "Jane", "Doe", "Data2").toRecordString());
            writer.println(new CustomerRecord("00300", "Peter", "Jones", "Data3").toRecordString());
            writer.println(new CustomerRecord("00400", "Mary", "Williams", "Data4").toRecordString());
            writer.println(new CustomerRecord("00500", "David", "Brown", "Data5").toRecordString());
            writer.println(new CustomerRecord("00600", "Susan", "Miller", "Data6").toRecordString());
            writer.println(new CustomerRecord("00700", "Robert", "Anderson", "Data7").toRecordString());
        }
    }
}