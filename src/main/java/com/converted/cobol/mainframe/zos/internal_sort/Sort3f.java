package com.converted.cobol.mainframe.zos.internal_sort;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Converted from: SORT3F
 * Description: Program to use COBOL's internal sort facility to sort and process datasets.
 * This version will sort with a USING and Output Procedure.
 */
public class Sort3f {

    // --- File and Record Definitions ---

    private static final String INFILE_NAME = "INFILE.txt";
    private static final String OUTFILE_NAME = "OUTFILE.txt";

    /**
     * Represents the record structure from 'COPY CUSTOMER'.
     * Assuming a fixed-length format based on common customer file layouts.
     * Total length: 37 bytes
     */
    public record CustomerRecord(String custId, String custName, String custState) {
        
        private static final int CUST_ID_LEN = 5;
        private static final int CUST_NAME_LEN = 30;
        private static final int CUST_STATE_LEN = 2;

        /**
         * Parses a fixed-width string line into a CustomerRecord.
         * @param line The string line to parse.
         * @return A new CustomerRecord instance.
         */
        public static CustomerRecord parse(String line) {
            if (line.length() < 37) {
                line = String.format("%-37s", line); // Pad to avoid exceptions
            }
            String id = line.substring(0, CUST_ID_LEN);
            String name = line.substring(CUST_ID_LEN, CUST_ID_LEN + CUST_NAME_LEN);
            String state = line.substring(CUST_ID_LEN + CUST_NAME_LEN, CUST_ID_LEN + CUST_NAME_LEN + CUST_STATE_LEN);
            return new CustomerRecord(id, name, state);
        }

        /**
         * Formats the record into a fixed-width string for writing to a file.
         * @return The formatted string.
         */
        public String toFixedWidthString() {
            return String.format("%-" + CUST_ID_LEN + "s" +
                                 "%-" + CUST_NAME_LEN + "s" +
                                 "%-" + CUST_STATE_LEN + "s",
                                 custId, custName, custState);
        }
    }

    // --- Working-Storage Section ---

    // WS-FILE-STATUS is handled by Java's IOException
    private String wsInFileStatus = "00";
    private String wsOutFileStatus = "00";

    // WS-File-Counters
    private int fdOutFileRecordCnt = 0;
    private int sdSortFileRecordCnt = 0;
    // fdInFileRecordCnt is not used in the COBOL logic but would be the size of the list

    // File status flags (simulating 88 levels)
    private boolean wsSortFileEof = false;

    /**
     * Main execution method, equivalent to PROCEDURE DIVISION.
     */
    public void run() {
        try {
            // 0000-Mainline
            beginJob(); // PERFORM 1000-Begin-Job
            process();  // PERFORM 2000-Process
            endJob();   // PERFORM 3000-End-Job
        } catch (IOException e) {
            System.err.println("An I/O error occurred: " + e.getMessage());
            e.printStackTrace();
            System.exit(1); // Equivalent to GOBACK after error
        }
    }

    /**
     * Corresponds to 1000-Begin-Job paragraph.
     */
    private void beginJob() {
        System.out.println("1000-Begin-Job: ");
        System.out.println("Normally, I would have something to do here");
    }

    /**
     * Corresponds to 2000-Process paragraph.
     * Implements the SORT verb with USING and OUTPUT PROCEDURE.
     */
    private void process() throws IOException {
        // The SORT verb reads the entire input, sorts it, then feeds it to the output procedure.
        // In Java, we'll read the file into a list, sort the list, then process it.

        List<CustomerRecord> recordsToSort = new ArrayList<>();
        
        // Part of SORT ... USING INFile
        System.out.println("SORT starting. Reading from " + INFILE_NAME);
        try (BufferedReader inFile = new BufferedReader(new FileReader(INFILE_NAME))) {
            String line;
            while ((line = inFile.readLine()) != null) {
                recordsToSort.add(CustomerRecord.parse(line));
            }
        } catch (IOException e) {
            wsInFileStatus = "30"; // Example of an error status
            System.err.println("*** ERROR *** Reading INFile failed. Status: " + wsInFileStatus);
            throw e; // Propagate exception to simulate SORT-RETURN > 0
        }

        // Part of SORT ... ON ASCENDING KEY SORTFile-Cust-State
        recordsToSort.sort(Comparator.comparing(CustomerRecord::custState));
        System.out.println("In-memory sort complete. " + recordsToSort.size() + " records sorted.");

        // Part of SORT ... OUTPUT PROCEDURE 2200-Output-Procedure
        outputProcedure(recordsToSort);
        
        // IF SORT-RETURN > 0 is handled by the try-catch block wrapping this method call.
    }

    /**
     * Corresponds to 2200-Output-Procedure.
     * This procedure is invoked by the SORT after sorting is complete.
     * @param sortedRecords The list of records sorted in the process() method.
     */
    private void outputProcedure(List<CustomerRecord> sortedRecords) throws IOException {
        // Note: Open output here, close at End-Job (handled by try-with-resources).
        try (BufferedWriter outFile = new BufferedWriter(new FileWriter(OUTFILE_NAME))) {
            wsSortFileEof = false;
            
            // PERFORM UNTIL WS-SORTFile-EOF
            for (CustomerRecord sortedRecord : sortedRecords) {
                // The loop implicitly performs 8000-Return-SortFile
                // RETURN SORTFile...
                sdSortFileRecordCnt++;
                
                // The loop body performs 2210-Process-OUTFile-Record
                // MOVE SORTFile-Customer-Record TO OUTFile-Customer-Record.
                // PERFORM 6000-Write-OutFile.
                writeOutFile(outFile, sortedRecord);
            }
            // AT END SET WS-SORTFile-EOF TO TRUE
            wsSortFileEof = true;
        }
    }

    /**
     * Corresponds to 6000-Write-OutFile paragraph.
     * @param writer The BufferedWriter for the output file.
     * @param record The record to write.
     */
    private void writeOutFile(BufferedWriter writer, CustomerRecord record) throws IOException {
        try {
            writer.write(record.toFixedWidthString());
            writer.newLine();
            wsOutFileStatus = "00";
            // IF WS-OutFile-Good
            fdOutFileRecordCnt++;
        } catch (IOException e) {
            wsOutFileStatus = "30"; // Example of an error status
            // ELSE
            System.err.println("** ERROR **");
            System.err.println("WRITE OutFile Failed.");
            System.err.println("File Status: " + wsOutFileStatus);
            throw e; // Propagate to simulate GOBACK
        }
    }

    /**
     * Corresponds to 3000-End-Job paragraph.
     */
    private void endJob() {
        System.out.println("3000-End-Job: ");
        System.out.println("Records returned from sort: " + sdSortFileRecordCnt);
        System.out.println("Records written to outfile: " + fdOutFileRecordCnt);
        System.out.println("Job finished.");
        // CLOSE OUTFile is handled automatically by try-with-resources in outputProcedure.
    }

    /**
     * Creates a dummy input file for demonstration purposes.
     */
    private static void createDummyInputFile() {
        File file = new File(INFILE_NAME);
        if (file.exists()) {
            System.out.println(INFILE_NAME + " already exists. Skipping creation.");
            return;
        }
        System.out.println("Creating dummy input file: " + INFILE_NAME);
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            writer.write(new CustomerRecord("10001", "John Smith", "NY").toFixedWidthString());
            writer.newLine();
            writer.write(new CustomerRecord("10002", "Jane Doe", "CA").toFixedWidthString());
            writer.newLine();
            writer.write(new CustomerRecord("10003", "Peter Jones", "FL").toFixedWidthString());
            writer.newLine();
            writer.write(new CustomerRecord("10004", "Susan Williams", "CA").toFixedWidthString());
            writer.newLine();
            writer.write(new CustomerRecord("10005", "David Brown", "NY").toFixedWidthString());
            writer.newLine();
            writer.write(new CustomerRecord("10006", "Mary Miller", "TX").toFixedWidthString());
            writer.newLine();
        } catch (IOException e) {
            System.err.println("Failed to create dummy input file: " + e.getMessage());
        }
    }

    /**
     * Entry point of the application.
     * @param args Command line arguments (not used).
     */
    public static void main(String[] args) {
        createDummyInputFile();
        try {
            Files.deleteIfExists(Paths.get(OUTFILE_NAME));
        } catch (IOException e) {
            System.err.println("Could not delete old output file: " + e.getMessage());
        }
        
        new Sort3f().run();
    }
}