package com.converted.cobol.mainframe.zos.internal_sort;

import java.io.BufferedReader;
import java.io.BufferedWriter;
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
 * Description: This program reads customer records from an input file,
 * sorts them by state using an in-memory sort, and then writes the
 * sorted records to an output file using a logic block equivalent to
 * a COBOL SORT's OUTPUT PROCEDURE.
 */
public class Sort3f {

    // --- FILE-CONTROL ---
    private static final String INFILE_PATH = "INFILE.DAT";
    private static final String OUTFILE_PATH = "OUTFILE.DAT";

    // File handler for OUTFILE, managed across paragraphs
    private BufferedWriter outFile;

    // --- WORKING-STORAGE SECTION ---

    // 01 WS-FILE-STATUS.
    // Equivalent to FILE STATUS IS WS-INFile-Status.
    private String wsInFileStatus = "00";
    // Equivalent to FILE STATUS IS WS-OUTFile-Status.
    private String wsOutFileStatus = "00";

    // 01 WS-File-Counters.
    private int fdOutFileRecordCnt = 0;
    private int sdSortFileRecordCnt = 0;
    // fdInFileRecordCnt is not used in the COBOL program but would be here if needed.

    // --- FILE SECTION Records ---
    // Represents the record structure from 'COPY CUSTOMER'.
    // Assuming a fixed-width 80-byte record.
    // 01 CUSTOMER-RECORD.
    //    05 CUST-ID       PIC 9(5).
    //    05 FILLER        PIC X(1).
    //    05 CUST-NAME     PIC X(30).
    //    05 FILLER        PIC X(1).
    //    05 CUST-STATE    PIC X(2).
    //    05 FILLER        PIC X(41).
    public record CustomerRecord(int custId, String custName, String custState) {

        public static CustomerRecord parse(String line) {
            if (line.length() < 80) {
                line = String.format("%-80s", line); // Pad if line is too short
            }
            int id = Integer.parseInt(line.substring(0, 5).trim());
            String name = line.substring(6, 36).trim();
            String state = line.substring(37, 39);
            return new CustomerRecord(id, name, state);
        }

        public String toFixedWidthString() {
            // Format back to an 80-character fixed-width string
            return String.format("%05d %-30s %-2s%-41s",
                custId,
                custName,
                custState,
                ""); // filler4
        }
    }

    /**
     * Main execution method, equivalent to the PROCEDURE DIVISION top level.
     */
    public void run() {
        try {
            // PROCEDURE DIVISION.
            // 0000-Mainline.
            perform1000BeginJob();
            perform2000Process();
            perform3000EndJob();
            // GOBACK.
        } catch (IOException e) {
            System.err.println("I/O Error during execution: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        } catch (Exception e) {
            System.err.println("An unexpected error occurred: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }

    /**
     * Equivalent to 1000-Begin-Job paragraph.
     */
    private void perform1000BeginJob() {
        // 1000-Begin-Job.
        System.out.println("1000-Begin-Job: ");
        System.out.println("Normally, I would have something to do here");
    }

    /**
     * Equivalent to 2000-Process paragraph.
     * Handles the SORT verb logic.
     */
    private void perform2000Process() throws IOException {
        // 2000-Process.
        // SORT SORTFile ON ASCENDING KEY SORTFile-Cust-State
        //    USING INFile
        //    OUTPUT PROCEDURE 2200-Output-Procedure.

        // Step 1: Read all records from INFile (the "USING" part)
        List<CustomerRecord> recordsToSort = new ArrayList<>();
        try (BufferedReader inFile = new BufferedReader(new FileReader(INFILE_PATH))) {
            String line;
            while ((line = inFile.readLine()) != null) {
                recordsToSort.add(CustomerRecord.parse(line));
            }
            wsInFileStatus = "00";
        } catch (IOException e) {
            wsInFileStatus = "30"; // Permanent I/O error
            System.err.println("Error reading INFILE: " + e.getMessage());
            throw e;
        }

        // Step 2: Sort the records in memory (the "SORT ON ASCENDING KEY" part)
        recordsToSort.sort(Comparator.comparing(CustomerRecord::custState));
        int sortReturn = 0; // 0 indicates success, like COBOL's SORT-RETURN special register.

        // Step 3: Check sort result and execute the output procedure
        // IF SORT-RETURN > 0
        if (sortReturn > 0) {
            System.out.println("*** WARNING ***");
            System.out.println("  SORT FAILED  ");
        } else {
            // The "OUTPUT PROCEDURE" is called with the sorted data.
            perform2200OutputProcedure(recordsToSort);
        }
    }

    /**
     * Equivalent to 2200-Output-Procedure.
     * This method processes the sorted list of records.
     * @param sortedRecords The list of records after sorting.
     */
    private void perform2200OutputProcedure(List<CustomerRecord> sortedRecords) throws IOException {
        // 2200-Output-Procedure.
        // OPEN OUTPUT OUTFile.
        outFile = new BufferedWriter(new FileWriter(OUTFILE_PATH));
        wsOutFileStatus = "00";

        // PERFORM UNTIL WS-SORTFile-EOF
        // This COBOL loop is replaced by a Java for-each loop over the sorted collection.
        for (CustomerRecord sortedRecord : sortedRecords) {
            // Each iteration of this loop represents the combined logic of
            // 8000-Return-SortFile and 2210-Process-OUTFile-Record.

            // Logic from 8000-Return-SortFile
            perform8000ReturnSortFile();

            // Logic from 2210-Process-OUTFile-Record
            perform2210ProcessOutFileRecord(sortedRecord);
        }
    }

    /**
     * Equivalent to 2210-Process-OUTFile-Record.
     * @param sortFileRecord The current record from the sorted list.
     */
    private void perform2210ProcessOutFileRecord(CustomerRecord sortFileRecord) throws IOException {
        // 2210-Process-OUTFile-Record.
        // MOVE SORTFile-Customer-Record TO OUTFile-Customer-Record.
        CustomerRecord outFileRecord = sortFileRecord;
        // PERFORM 6000-Write-OutFile.
        perform6000WriteOutFile(outFileRecord);
    }

    /**
     * Equivalent to 3000-End-Job paragraph.
     */
    private void perform3000EndJob() throws IOException {
        // 3000-End-Job.
        System.out.println("3000-End-Job: ");
        System.out.println("Records returned from sort: " + sdSortFileRecordCnt);
        System.out.println("Records written to output: " + fdOutFileRecordCnt);

        // CLOSE OUTFile.
        if (outFile != null) {
            outFile.close();
        }
    }

    /**
     * Equivalent to 6000-Write-OutFile.
     * @param record The record to write to the output file.
     */
    private void perform6000WriteOutFile(CustomerRecord record) throws IOException {
        // 6000-Write-OutFile.
        try {
            // WRITE OUTFile-Customer-Record.
            outFile.write(record.toFixedWidthString());
            outFile.newLine();
            wsOutFileStatus = "00";
        } catch (IOException e) {
            wsOutFileStatus = "30"; // Permanent I/O error
            // The exception will be caught by the main run() method.
            // The GOBACK logic is handled by exiting the program.
            System.out.println("** ERROR **");
            System.out.println("WRITE OutFile Failed.");
            System.out.println("File Status: " + wsOutFileStatus);
            System.exit(1); // Equivalent to GOBACK in an error condition
        }

        // IF WS-OutFile-Good
        if ("00".equals(wsOutFileStatus)) {
            // ADD +1 TO FD-OUTFile-Record-Cnt
            fdOutFileRecordCnt++;
        }
        // The ELSE block is handled by the catch block above.
    }

    /**
     * Equivalent to 8000-Return-SortFile.
     * In Java, getting the next sorted record is implicit in the for-each loop.
     * This method simulates the non-I/O parts of the paragraph.
     */
    private void perform8000ReturnSortFile() {
        // 8000-Return-SortFile.
        // RETURN SORTFile AT END SET WS-SORTFile-EOF TO TRUE
        // The loop handles the AT END condition.

        // IF WS-SORTFile-Good
        // We assume the in-memory fetch is always good.
        // ADD +1 TO SD-SORTFile-Record-Cnt
        sdSortFileRecordCnt++;
    }

    /**
     * Entry point of the application.
     * @param args Command line arguments (not used).
     */
    public static void main(String[] args) {
        System.out.println("Starting SORT3F program conversion.");
        createDummyInfile();
        new Sort3f().run();
        System.out.println("SORT3F program conversion finished.");
    }

    /**
     * Helper method to create a dummy input file for testing purposes.
     */
    private static void createDummyInfile() {
        System.out.println("Creating dummy file: " + INFILE_PATH);
        // Using a record to create the fixed-width string
        List<String> lines = List.of(
            new CustomerRecord(101, "JOHN SMITH", "CA").toFixedWidthString(),
            new CustomerRecord(102, "JANE DOE", "NY").toFixedWidthString(),
            new CustomerRecord(103, "PETER JONES", "FL").toFixedWidthString(),
            new CustomerRecord(104, "MARY BROWN", "CA").toFixedWidthString(),
            new CustomerRecord(105, "BILL WILLIAMS", "TX").toFixedWidthString(),
            new CustomerRecord(106, "SUE DAVIS", "NY").toFixedWidthString(),
            new CustomerRecord(107, "CHARLES MILLER", "FL").toFixedWidthString()
        );
        try {
            Files.write(Paths.get(INFILE_PATH), lines);
        } catch (IOException e) {
            System.err.println("Failed to create dummy input file: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
}