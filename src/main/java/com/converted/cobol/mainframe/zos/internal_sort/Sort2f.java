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

/**
 * Converted from: SORT2F
 * Description: This version will sort with an Input Procedure and GIVING.
 * The program reads a customer file, filters out records from "Illinois" and "New York",
 * sorts the remaining records by city, and writes them to an output file.
 */
public class Sort2f {

    // --- File and Record Structures ---

    /**
     * Represents the CUSTOMER record layout.
     * Inferred from `COPY CUSTOMER`.
     * Assumed fixed-width format:
     * - Cust-Id:    positions 1-5
     * - Cust-Name:  positions 6-35
     * - Cust-City:  positions 36-55
     * - Cust-State: positions 56-70
     */
    public static record CustomerRecord(String custId, String custName, String custCity, String custState) {
        
        /**
         * Parses a fixed-width string into a CustomerRecord.
         * @param line The string to parse.
         * @return A new CustomerRecord instance.
         */
        public static CustomerRecord parse(String line) {
            String paddedLine = String.format("%-70s", line);
            String id = paddedLine.substring(0, 5);
            String name = paddedLine.substring(5, 35);
            String city = paddedLine.substring(35, 55);
            String state = paddedLine.substring(55, 70);
            return new CustomerRecord(id.trim(), name.trim(), city.trim(), state.trim());
        }

        /**
         * Formats the record into a fixed-width string for file output.
         * @return The formatted string.
         */
        public String toFixedWidthString() {
            return String.format("%-5s%-30s%-20s%-15s",
                custId, custName, custCity, custState);
        }
    }

    // --- Working-Storage Section ---

    // WS-FILE-STATUS
    private String wsInFileStatus = "00";
    private String wsOutFileStatus = "00";
    private boolean wsInFileEof = false;

    // WS-File-Counters
    private int fdInFileRecordCnt = 0;
    private int sdSortFileRecordCnt = 0;
    private int fdOutFileRecordCnt = 0;

    // Record buffers, similar to COBOL's file buffers
    private CustomerRecord inFileCustomerRecord;
    private CustomerRecord sortFileCustomerRecord;

    // In-memory list to hold records for sorting, simulating the SORT work file
    private final List<CustomerRecord> sortFile = new ArrayList<>();

    /**
     * Main execution method, equivalent to the PROCEDURE DIVISION.
     */
    public void run() {
        try {
            // 0000-Mainline
            perform1000BeginJob();
            perform2000Process();
            perform3000EndJob();
        } catch (IOException e) {
            System.err.println("An I/O error occurred during execution: " + e.getMessage());
            // In COBOL, this would be a STOP RUN with a non-zero return code.
        }
    }

    /**
     * Corresponds to COBOL paragraph 1000-Begin-Job.
     */
    private void perform1000BeginJob() {
        System.out.println("1000-Begin-Job: ");
        // In COBOL: OPEN INPUT INFile.
        // In Java, file opening is handled by try-with-resources just before use.
        // The initial read is performed at the start of the input procedure.
    }

    /**
     * Corresponds to COBOL paragraph 2000-Process.
     * This method orchestrates the entire SORT operation.
     */
    private void perform2000Process() throws IOException {
        // This block simulates the COBOL SORT verb:
        // SORT SORTFile
        //    ON ASCENDING KEY SORTFILE-Cust-City
        //    INPUT PROCEDURE 2100-Input-Procedure
        //    GIVING OUTFILE.

        // 1. INPUT PROCEDURE: Populate the in-memory list.
        perform2100InputProcedure();

        // 2. SORT: Sort the in-memory list.
        sortFile.sort(Comparator.comparing(CustomerRecord::custCity));

        // 3. GIVING: Write the sorted list to the output file.
        try (BufferedWriter outFile = new BufferedWriter(new FileWriter("OUTFILE"))) {
            for (CustomerRecord record : sortFile) {
                outFile.write(record.toFixedWidthString());
                outFile.newLine();
                fdOutFileRecordCnt++;
            }
        } catch (IOException e) {
            wsOutFileStatus = "30"; // Example I/O error status
            System.err.println("** ERROR **: Writing to OUTFILE failed.");
            System.err.println("File Status: " + wsOutFileStatus);
            throw e;
        }

        // IF SORT-RETURN > 0
        // In Java, a sort failure would likely be an exception. We can check if the
        // process yielded results as a proxy for the COBOL SORT-RETURN check.
        if (sortFile.isEmpty() && fdInFileRecordCnt > 0) {
            System.out.println("*** WARNING ***");
            System.out.println("  SORT FAILED (produced no output records from non-empty input)  ");
        }
    }

    /**
     * Corresponds to COBOL paragraph 2100-Input-Procedure.
     * Reads the input file, filters records, and prepares them for sorting.
     */
    private void perform2100InputProcedure() throws IOException {
        try (BufferedReader inFile = new BufferedReader(new FileReader("INFILE"))) {
            perform5000ReadInFile(inFile); // Initial read

            // PERFORM UNTIL WS-INFile-EOF
            while (!wsInFileEof) {
                perform2110ProcessInFileRecord();
                perform8000ReleaseSortFile();
                perform5000ReadInFile(inFile);
            }
            // CLOSE INFile is handled automatically by try-with-resources.
        }
    }

    /**
     * Corresponds to COBOL paragraph 2110-Process-INFile-Record.
     * This method filters records. If a record is not from "Illinois" or "New York",
     * it is moved to the sort buffer for release. This implementation avoids a bug
     * in the original COBOL where the sort buffer could be released with stale data.
     */
    private void perform2110ProcessInFileRecord() {
        String state = inFileCustomerRecord.custState();
        if (state.equalsIgnoreCase("Illinois") || state.equalsIgnoreCase("New York")) {
            // NEXT SENTENCE - Do nothing, effectively skipping the record.
            // We set the sort buffer to null to prevent the unconditional RELEASE
            // from re-releasing the previous record's data.
            sortFileCustomerRecord = null;
        } else {
            // MOVE INFile-Customer-Record TO SORTFile-Customer-Record
            sortFileCustomerRecord = inFileCustomerRecord;
        }
    }

    /**
     * Corresponds to COBOL paragraph 3000-End-Job.
     */
    private void perform3000EndJob() {
        System.out.println("3000-End-Job: ");
        System.out.println("Normally, I would have something to do here");
        System.out.println("\n--- Run Summary ---");
        System.out.println("Records read from INFILE: " + fdInFileRecordCnt);
        System.out.println("Records released to sort: " + sdSortFileRecordCnt);
        System.out.println("Records written to OUTFILE: " + fdOutFileRecordCnt);
        System.out.println("-------------------");
    }

    /**
     * Corresponds to COBOL paragraph 5000-Read-INFile.
     * Reads a single record from the input file.
     */
    private void perform5000ReadInFile(BufferedReader inFile) throws IOException {
        String line = inFile.readLine();

        if (line == null) {
            // AT END SET WS-INFile-EOF TO TRUE
            wsInFileEof = true;
        } else {
            // IF WS-INFile-Good
            wsInFileStatus = "00";
            fdInFileRecordCnt++;
            inFileCustomerRecord = CustomerRecord.parse(line);
        }
        // The COBOL error handling for a bad read (not EOF) is simulated by
        // the IOException being thrown by readLine() and caught in the main run() method.
        // A specific GOBACK on read error is equivalent to a program-terminating exception.
    }

    /**
     * Corresponds to COBOL paragraph 8000-Release-SortFile.
     * Adds the record from the sort buffer to the in-memory sort list.
     */
    private void perform8000ReleaseSortFile() {
        // RELEASE SORTFile-Customer-Record.
        // We only add to the list if the sort buffer was populated by the processing paragraph.
        if (sortFileCustomerRecord != null) {
            sortFile.add(sortFileCustomerRecord);
            sdSortFileRecordCnt++;
        }
    }

    /**
     * Creates a dummy INFILE for demonstration purposes.
     */
    private static void createDummyInputFile() {
        try (PrintWriter writer = new PrintWriter("INFILE")) {
            writer.println(new CustomerRecord("10001", "John Smith", "Chicago", "Illinois").toFixedWidthString());
            writer.println(new CustomerRecord("10002", "Jane Doe", "New York", "New York").toFixedWidthString());
            writer.println(new CustomerRecord("10003", "Peter Jones", "Los Angeles", "California").toFixedWidthString());
            writer.println(new CustomerRecord("10004", "Sue White", "Boston", "Massachusetts").toFixedWidthString());
            writer.println(new CustomerRecord("10005", "David Green", "Miami", "Florida").toFixedWidthString());
            writer.println(new CustomerRecord("10006", "Chris Brown", "San Francisco", "California").toFixedWidthString());
            System.out.println("Dummy input file 'INFILE' created.");
        } catch (IOException e) {
            System.err.println("Failed to create dummy input file: " + e.getMessage());
        }
    }

    /**
     * The main entry point for the Java application.
     * @param args Command line arguments (not used).
     */
    public static void main(String[] args) {
        createDummyInputFile();
        System.out.println("Starting COBOL program SORT2F conversion...\n");
        new Sort2f().run();
        System.out.println("\nConversion of SORT2F finished.");
    }
}