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
import java.util.Objects;

/**
 * Converted from: SORT4F
 * Description: Program to use COBOL's internal sort facility to sort and process datasets.
 * This version will sort with an Input Procedure and Output Procedure.
 */
public class Sort4f {

    // WORKING-STORAGE SECTION

    // 01 WS-File-Counters.
    private int fdInFileRecordCnt = 0;
    private int sdSortFileRecordCnt = 0;
    private int fdOutFileRecordCnt = 0;

    // FILE SECTION record definitions (from COPY CUSTOMER)
    // Assuming a fixed-length record of 80 characters based on common practice.
    // 01 CUSTOMER-RECORD.
    //    05 CUST-STATE         PIC X(10).
    //    05 CUST-POSTAL-CODE   PIC X(05).
    //    05 FILLER             PIC X(65).
    public record CustomerRecord(String state, String postalCode, String filler1) {

        public static CustomerRecord fromString(String line) {
            if (line == null) {
                line = "";
            }
            // Ensure the line is at least 80 characters to prevent StringIndexOutOfBoundsException
            String paddedLine = String.format("%-80s", line);
            
            String state = paddedLine.substring(0, 10);
            String postalCode = paddedLine.substring(10, 15);
            String filler1 = paddedLine.substring(15, 80);
            return new CustomerRecord(state, postalCode, filler1);
        }

        @Override
        public String toString() {
            return String.format("%-10s%-5s%-65s",
                Objects.toString(state, ""),
                Objects.toString(postalCode, ""),
                Objects.toString(filler1, ""));
        }
    }

    /**
     * Main entry point for the program logic.
     * Equivalent to PROCEDURE DIVISION.
     */
    public void run() {
        try {
            // 0000-Mainline.
            beginJob1000();
            process2000();
            endJob3000();
        } catch (IOException e) {
            System.err.println("An I/O error occurred: " + e.getMessage());
            System.exit(1);
        } catch (RuntimeException e) {
            System.err.println("A runtime error occurred: " + e.getMessage());
            System.exit(1);
        }
    }

    /**
     * Corresponds to 1000-Begin-Job.
     * Initializes the job. File opening is handled within the procedures
     * that use them to align with Java's try-with-resources.
     */
    private void beginJob1000() {
        // DISPLAY "1000-Begin-Job: ".
        System.out.println("1000-Begin-Job: ");
        // OPEN INPUT INFile and initial READ are handled in 2100-Input-Procedure.
    }

    /**
     * Corresponds to 2000-Process.
     * Manages the sorting process using an input and output procedure.
     */
    private void process2000() throws IOException {
        // SORT SORTFile ON ASCENDING KEY SORTFile-Cust-Postal-Code
        // This is represented by an in-memory List in Java.
        List<CustomerRecord> sortList = new ArrayList<>();

        // INPUT PROCEDURE 2100-Input-Procedure
        inputProcedure2100(sortList);

        // The actual sorting step after the input procedure is complete.
        sortList.sort(Comparator.comparing(CustomerRecord::postalCode));

        // OUTPUT PROCEDURE 2200-Output-Procedure
        outputProcedure2200(sortList);

        // IF SORT-RETURN > 0 ... (Handled by Java exceptions)
    }

    /**
     * Corresponds to 2100-Input-Procedure.
     * Reads the input file, filters records, and releases them to the sort list.
     * @param sortList The list to which records are "released".
     */
    private void inputProcedure2100(List<CustomerRecord> sortList) throws IOException {
        // OPEN INPUT INFile is handled by try-with-resources.
        try (BufferedReader inFile = new BufferedReader(new FileReader("INFILE"))) {
            String line;
            // PERFORM UNTIL WS-INFile-EOF
            // This loop combines 5000-Read-INFile and the loop control.
            while ((line = inFile.readLine()) != null) {
                // IF WS-INFile-Good ADD +1 TO FD-INFile-Record-Cnt (from 5000-Read-INFile)
                fdInFileRecordCnt++;
                
                CustomerRecord inFileRecord = CustomerRecord.fromString(line);
                
                // 2110-Process-INFile-Record
                // IF INFile-Cust-State = "Illinois" OR "New York" NEXT SENTENCE
                // ELSE MOVE INFile-Customer-Record TO SORTFile-Customer-Record
                if (!"Illinois".equals(inFileRecord.state().trim()) && !"New York".equals(inFileRecord.state().trim())) {
                    // 8000-Release-SortFile
                    // RELEASE SORTFile-Customer-Record.
                    sortList.add(inFileRecord);
                }
            }
        }
        // CLOSE INFile is handled by try-with-resources.
    }

    /**
     * Corresponds to 2200-Output-Procedure.
     * Takes sorted records, processes them, and writes to the output file.
     * @param sortedList The sorted list of records to be "returned".
     */
    private void outputProcedure2200(List<CustomerRecord> sortedList) throws IOException {
        // OPEN OUTPUT OUTFile is handled by try-with-resources.
        try (BufferedWriter outFile = new BufferedWriter(new FileWriter("OUTFILE"))) {
            // PERFORM UNTIL WS-SORTFile-EOF
            for (CustomerRecord sortFileRecord : sortedList) {
                // 8000-Return-SortFile
                // RETURN SORTFile AT END SET WS-SORTFile-EOF TO TRUE
                // The loop iteration itself is the RETURN.
                // IF WS-SORTFile-Good ADD +1 TO SD-SORTFile-Record-Cnt
                sdSortFileRecordCnt++;

                // 2210-Process-OUTFile-Record
                // MOVE SORTFile-Customer-Record TO OUTFile-Customer-Record.
                CustomerRecord outFileRecord = sortFileRecord;
                
                // PERFORM 6000-Write-OutFile.
                writeOutFile6000(outFile, outFileRecord);
            }
        }
        // The end of the loop signifies WS-SORTFile-EOF.
    }

    /**
     * Corresponds to 3000-End-Job.
     * Finalizes the job. File closing is handled by try-with-resources.
     */
    private void endJob3000() {
        // DISPLAY "3000-End-Job: ".
        System.out.println("3000-End-Job: ");
        System.out.println("Records read from INFILE: " + fdInFileRecordCnt);
        System.out.println("Records returned from Sort: " + sdSortFileRecordCnt);
        System.out.println("Records written to OUTFILE: " + fdOutFileRecordCnt);
        // CLOSE OUTFile is handled by try-with-resources in outputProcedure2200.
    }

    /**
     * Corresponds to 6000-Write-OutFile.
     * Writes a single record to the output file.
     * @param writer The BufferedWriter for OUTFile.
     * @param record The record to write.
     */
    private void writeOutFile6000(BufferedWriter writer, CustomerRecord record) {
        try {
            // WRITE OUTFile-Customer-Record.
            writer.write(record.toString());
            writer.newLine();
            // IF WS-OutFile-Good ADD +1 TO FD-OUTFile-Record-Cnt
            fdOutFileRecordCnt++;
        } catch (IOException e) {
            // ELSE DISPLAY "** ERROR **" ... GOBACK
            System.err.println("** ERROR **");
            System.err.println("WRITE OutFile Failed.");
            System.err.println("File Status: " + e.getMessage());
            // Re-throw as a runtime exception to stop the program, similar to GOBACK.
            throw new RuntimeException("Failed to write to OUTFILE", e);
        }
    }

    /**
     * The main entry point for the Java application.
     * @param args Command line arguments (not used).
     */
    public static void main(String[] args) {
        new Sort4f().run();
    }
}