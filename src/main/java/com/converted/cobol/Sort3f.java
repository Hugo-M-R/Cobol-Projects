package com.converted.cobol;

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
 * Convertido de: SORT3F
 * Description: Program to use COBOL's internal sort facility to sort and process datasets.
 * This version will sort with an USING and Output Procedure.
 * In Java, this is implemented by reading all records into a list, sorting the list in memory,
 * and then iterating through the sorted list to write to the output file.
 */
public class Sort3f {

    // --- File and I/O constants ---
    private static final String INFILE_NAME = "INFILE.DAT";
    private static final String OUTFILE_NAME = "OUTFILE.DAT";

    // --- Working-Storage Section ---

    // 01 WS-File-Counters.
    private int fdInFileRecordCnt;
    private int sdSortFileRecordCnt;
    private int fdOutFileRecordCnt;

    // File status is handled by Java's IOException

    /**
     * Represents the record structure for the CUSTOMER file.
     * Based on `COPY CUSTOMER`.
     * This is a fixed-width record format. Total length: 78 bytes.
     */
    public static class CustomerRecord {
        private final String custId;      // PIC X(6)
        private final String custName;    // PIC X(25)
        private final String custAddress; // PIC X(25)
        private final String custCity;    // PIC X(15)
        private final String custState;   // PIC X(2)  (SORT KEY)
        private final String custZip;     // PIC X(5)

        public CustomerRecord(String custId, String custName, String custAddress, String custCity, String custState, String custZip) {
            this.custId = custId;
            this.custName = custName;
            this.custAddress = custAddress;
            this.custCity = custCity;
            this.custState = custState;
            this.custZip = custZip;
        }

        public String getCustState() {
            return custState;
        }

        /**
         * Parses a fixed-length string from the input file into a CustomerRecord object.
         * @param line A string representing a single record.
         * @return A new CustomerRecord instance.
         */
        public static CustomerRecord fromString(String line) {
            // Ensure the line is long enough to prevent exceptions, padding with spaces if necessary.
            String paddedLine = String.format("%-78s", line);
            return new CustomerRecord(
                paddedLine.substring(0, 6),
                paddedLine.substring(6, 31),
                paddedLine.substring(31, 56),
                paddedLine.substring(56, 71),
                paddedLine.substring(71, 73),
                paddedLine.substring(73, 78)
            );
        }

        /**
         * Formats the CustomerRecord object into a fixed-length string for the output file.
         * @return A fixed-width string representation of the record.
         */
        public String toFixedLengthString() {
            return String.format("%-6s%-25s%-25s%-15s%-2s%-5s",
                custId, custName, custAddress, custCity, custState, custZip);
        }
    }

    /**
     * Main execution method, equivalent to the PROCEDURE DIVISION.
     */
    public void run() {
        // Corresponds to 0000-Mainline
        beginJob();
        process();
        endJob();
        // Corresponds to GOBACK
    }

    /**
     * Corresponds to 1000-Begin-Job.
     */
    private void beginJob() {
        System.out.println("1000-Begin-Job: ");
        System.out.println("Normally, I would have something to do here");
        
        // Initialize counters
        fdInFileRecordCnt = 0;
        sdSortFileRecordCnt = 0;
        fdOutFileRecordCnt = 0;
    }

    /**
     * Corresponds to 2000-Process.
     * Implements the SORT...USING...OUTPUT PROCEDURE logic.
     */
    private void process() {
        try {
            // The SORT verb is implemented as a series of steps in Java:
            
            // 1. "USING INFile": Read all records from the input file into a list.
            List<CustomerRecord> recordsToSort = new ArrayList<>();
            try (BufferedReader inFile = new BufferedReader(new FileReader(INFILE_NAME))) {
                String line;
                while ((line = inFile.readLine()) != null) {
                    recordsToSort.add(CustomerRecord.fromString(line));
                }
            }
            
            // 2. "ON ASCENDING KEY SORTFile-Cust-State": Sort the list in memory.
            recordsToSort.sort(Comparator.comparing(CustomerRecord::getCustState));

            // 3. "OUTPUT PROCEDURE 2200-Output-Procedure": Process the sorted list.
            outputProcedure(recordsToSort);

        } catch (IOException e) {
            // This block is equivalent to "IF SORT-RETURN > 0"
            System.err.println("*** WARNING ***");
            System.err.println("  SORT FAILED (due to I/O Error)");
            e.printStackTrace();
        }
    }

    /**
     * Corresponds to 2200-Output-Procedure.
     * Processes the sorted list of records and writes them to the output file.
     * @param sortedRecords The list of records after sorting.
     */
    private void outputProcedure(List<CustomerRecord> sortedRecords) {
        // OPEN OUTPUT OUTFile is handled by try-with-resources
        try (BufferedWriter outFile = new BufferedWriter(new FileWriter(OUTFILE_NAME))) {
            // PERFORM UNTIL WS-SORTFile-EOF is replaced by a for-each loop
            for (CustomerRecord sortedRecord : sortedRecords) {
                // The loop implicitly handles getting the next record.
                
                // PERFORM 8000-Return-SortFile
                returnSortFile();
                
                // PERFORM 2210-Process-OUTFile-Record
                processOutFileRecord(sortedRecord, outFile);
            }
        } catch (IOException e) {
            // This handles errors during the output procedure, like a write failure.
            System.err.println("** ERROR **: During Output Procedure");
            System.err.println("WRITE OutFile Failed.");
            System.err.println("File Status: " + e.getMessage());
            // Corresponds to GOBACK
            System.exit(1);
        }
    }

    /**
     * Corresponds to 2210-Process-OUTFile-Record.
     * @param sortFileRecord The record from the sorted list.
     * @param outFile The writer for the output file.
     */
    private void processOutFileRecord(CustomerRecord sortFileRecord, BufferedWriter outFile) throws IOException {
        // MOVE SORTFile-Customer-Record TO OUTFile-Customer-Record is implicit.
        // We pass the sorted record directly to the write method.
        
        // PERFORM 6000-Write-OutFile.
        writeOutFile(sortFileRecord, outFile);
    }

    /**
     * Corresponds to 3000-End-Job.
     */
    private void endJob() {
        System.out.println("3000-End-Job: ");
        System.out.println("Records returned from sort: " + sdSortFileRecordCnt);
        System.out.println("Records written to OUTFILE: " + fdOutFileRecordCnt);
        // CLOSE OUTFile is handled automatically by try-with-resources.
    }

    /**
     * Corresponds to 6000-Write-OutFile.
     * @param outFileRecord The record to write.
     * @param outFile The writer for the output file.
     */
    private void writeOutFile(CustomerRecord outFileRecord, BufferedWriter outFile) throws IOException {
        // WRITE OUTFile-Customer-Record.
        outFile.write(outFileRecord.toFixedLengthString());
        outFile.newLine();
        
        // IF WS-OutFile-Good
        // Success is assumed if no exception is thrown. The catch block in
        // outputProcedure handles the failure case.
        fdOutFileRecordCnt++; // ADD +1 TO FD-OUTFile-Record-Cnt
    }

    /**
     * Corresponds to 8000-Return-SortFile.
     * In COBOL, this fetches the next sorted record. In Java, this logic is
     * simplified as the loop handles iteration. We only keep the counter logic.
     */
    private void returnSortFile() {
        // RETURN SORTFile is handled by the for-each loop iterator.
        // AT END SET WS-SORTFile-EOF TO TRUE is the loop's exit condition.
        
        // IF WS-SORTFile-Good
        //    ADD +1 TO SD-SORTFile-Record-Cnt
        sdSortFileRecordCnt++;
        
        // The error handling for RETURN is covered by the main try-catch in process().
    }

    /**
     * Entry point for the application.
     * @param args Command line arguments (not used).
     */
    public static void main(String[] args) {
        // Create a sample input file for demonstration purposes.
        createSampleInputFile();
        new Sort3f().run();
    }

    /**
     * Helper method to create a sample INFILE.DAT to make the program runnable.
     */
    private static void createSampleInputFile() {
        List<String> lines = List.of(
            "C00001JOHN SMITH              123 MAIN ST              ANYTOWN          CA90210",
            "C00002JANE DOE                456 OAK AVE              SPRINGFIELD      IL62704",
            "C00003PETER JONES             789 PINE LN              AUSTIN           TX78701",
            "C00004SUSAN BROWN             101 ELM CT               MIAMI            FL33101",
            "C00005ROBERT DAVIS            212 MAPLE RD             DENVER           CO80202",
            "C00006MARY WILSON             333 BIRCH BLVD           ALBANY           NY12201",
            "C00007DAVID MILLER            444 CEDAR DR             SEATTLE          WA98101",
            "C00008LINDA TAYLOR            555 SPRUCE WAY           PHOENIX          AZ85001"
        );

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(INFILE_NAME))) {
            for (String line : lines) {
                writer.write(line);
                writer.newLine();
            }
            System.out.println("Sample file '" + INFILE_NAME + "' created successfully.");
        } catch (IOException e) {
            System.err.println("Error creating sample input file: " + e.getMessage());
        }
    }
}