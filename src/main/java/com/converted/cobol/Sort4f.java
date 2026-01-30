package com.converted.cobol;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * Converted from: SORT4F
 * Description: Program to use COBOL's internal sort facility to sort and process datasets.
 * This version uses an Input Procedure and an Output Procedure.
 */
public class Sort4f {

    // File handles, managed across methods to mirror COBOL's OPEN/CLOSE logic
    private BufferedReader inFile;
    private BufferedWriter outFile;

    // WORKING-STORAGE SECTION
    
    // 01 WS-FILE-STATUS.
    private String wsInfileStatus = "00";
    private String wsOutfileStatus = "00";
    // Note: SORTFile status is handled by Java's in-memory sort. SORT-RETURN is checked conceptually.

    private boolean wsInfileEof = false;
    private boolean wsSortfileEof = false; // Conceptually used for the output procedure loop

    // 01 WS-File-Counters.
    private int fdInfileRecordCnt = 0;
    private int sdSortfileRecordCnt = 0;
    private int fdOutfileRecordCnt = 0;

    // Record structures for file data
    private CustomerRecord inFileCustomerRecord = new CustomerRecord();
    private CustomerRecord sortFileCustomerRecord = new CustomerRecord();
    private CustomerRecord outFileCustomerRecord = new CustomerRecord();

    /**
     * Represents the layout of a customer record from the copybook.
     * Total length: 80 characters.
     */
    static class CustomerRecord {
        // Based on COPY CUSTOMER
        String custId;          // PIC X(5)
        String custName;        // PIC X(25)
        String custAddress;     // PIC X(25)
        String custCity;        // PIC X(13)
        String custState;       // PIC X(2)
        String custPostalCode;  // PIC X(5)
        String filler1;         // PIC X(5)

        /**
         * Parses a fixed-width string line into the record's fields.
         * @param line The 80-character string to parse.
         */
        public void parse(String line) {
            if (line.length() >= 80) {
                this.custId = line.substring(0, 5);
                this.custName = line.substring(5, 30);
                this.custAddress = line.substring(30, 55);
                this.custCity = line.substring(55, 68);
                this.custState = line.substring(68, 70);
                this.custPostalCode = line.substring(70, 75);
                this.filler1 = line.substring(75, 80);
            } else {
                // Handle short lines to avoid exceptions, similar to COBOL padding
                this.custId = padRight(line, 80).substring(0, 5);
                this.custName = padRight(line, 80).substring(5, 30);
                this.custAddress = padRight(line, 80).substring(30, 55);
                this.custCity = padRight(line, 80).substring(55, 68);
                this.custState = padRight(line, 80).substring(68, 70);
                this.custPostalCode = padRight(line, 80).substring(70, 75);
                this.filler1 = padRight(line, 80).substring(75, 80);
            }
        }

        /**
         * Formats the record's fields into a fixed-width 80-character string.
         * @return The formatted string.
         */
        public String format() {
            return new StringBuilder()
                .append(padRight(this.custId, 5))
                .append(padRight(this.custName, 25))
                .append(padRight(this.custAddress, 25))
                .append(padRight(this.custCity, 13))
                .append(padRight(this.custState, 2))
                .append(padRight(this.custPostalCode, 5))
                .append(padRight(this.filler1, 5))
                .toString();
        }

        /**
         * Creates a deep copy of this record.
         * @return A new CustomerRecord instance with the same data.
         */
        public CustomerRecord copy() {
            CustomerRecord newRecord = new CustomerRecord();
            newRecord.custId = this.custId;
            newRecord.custName = this.custName;
            newRecord.custAddress = this.custAddress;
            newRecord.custCity = this.custCity;
            newRecord.custState = this.custState;
            newRecord.custPostalCode = this.custPostalCode;
            newRecord.filler1 = this.filler1;
            return newRecord;
        }

        private static String padRight(String s, int n) {
            s = (s == null) ? "" : s;
            return String.format("%-" + n + "s", s);
        }
    }

    /**
     * Main execution method, equivalent to PROCEDURE DIVISION.
     */
    public void run() {
        // 0000-Mainline
        try {
            perform1000BeginJob();
            perform2000Process();
        } catch (IOException e) {
            System.err.println("An unrecoverable I/O error occurred: " + e.getMessage());
            e.printStackTrace();
        } finally {
            perform3000EndJob();
        }
        // GOBACK
    }

    /**
     * Corresponds to 1000-Begin-Job
     */
    private void perform1000BeginJob() throws IOException {
        System.out.println("1000-Begin-Job: ");
        // OPEN INPUT INFile
        inFile = new BufferedReader(new FileReader("INFILE"));
        // Initial read
        perform5000ReadInfile();
    }

    /**
     * Corresponds to 2000-Process
     */
    private void perform2000Process() throws IOException {
        // The SORT verb is implemented as a series of Java operations:
        // 1. An Input Procedure to read, filter, and collect records into a list.
        // 2. An in-memory sort of that list.
        // 3. An Output Procedure to process and write the sorted records.

        // INPUT PROCEDURE 2100-Input-Procedure
        List<CustomerRecord> recordsToSort = perform2100InputProcedure();

        // ON ASCENDING KEY SORTFile-Cust-Postal-Code
        recordsToSort.sort(Comparator.comparing(r -> r.custPostalCode));

        // IF SORT-RETURN > 0 (conceptual check; Java sort throws exceptions on error)
        if (recordsToSort == null) { // A simple check for failure
            System.out.println("*** WARNING ***");
            System.out.println("  SORT FAILED  ");
            return;
        }

        // OUTPUT PROCEDURE 2200-Output-Procedure
        perform2200OutputProcedure(recordsToSort);
    }

    /**
     * Corresponds to 2100-Input-Procedure
     */
    private List<CustomerRecord> perform2100InputProcedure() throws IOException {
        List<CustomerRecord> releasedRecords = new ArrayList<>();
        
        // PERFORM UNTIL WS-INFile-EOF
        // The loop starts with the record from the initial read in beginJob()
        while (!wsInfileEof) {
            // PERFORM 2110-Process-INFile-Record
            perform2110ProcessInfileRecord(releasedRecords);
            
            // PERFORM 5000-Read-INFile (for the next iteration)
            perform5000ReadInfile();
        }
        
        // CLOSE INFile
        if (inFile != null) {
            inFile.close();
        }
        return releasedRecords;
    }

    /**
     * Corresponds to 2110-Process-INFile-Record
     */
    private void perform2110ProcessInfileRecord(List<CustomerRecord> releasedRecords) {
        // IF INFile-Cust-State = "Illinois" OR "New York"
        //    NEXT SENTENCE
        // ELSE
        //    MOVE INFile-Customer-Record TO SORTFile-Customer-Record
        //    (and then RELEASE is called in the calling procedure)
        if (!Objects.equals(inFileCustomerRecord.custState, "IL") &&
            !Objects.equals(inFileCustomerRecord.custState, "NY")) {
            
            // This simulates MOVE and subsequent RELEASE
            perform8000ReleaseSortfile(releasedRecords, inFileCustomerRecord);
        }
    }

    /**
     * Corresponds to 2200-Output-Procedure
     */
    private void perform2200OutputProcedure(List<CustomerRecord> sortedRecords) throws IOException {
        // OPEN OUTPUT OUTFile
        outFile = new BufferedWriter(new FileWriter("OUTFILE"));
        
        // SET WS-SORTFile-Good TO TRUE (implicit)
        
        // PERFORM UNTIL WS-SORTFile-EOF
        for (CustomerRecord record : sortedRecords) {
            // PERFORM 8000-Return-SortFile
            perform8000ReturnSortfile(record);
            
            // PERFORM 2210-Process-OUTFile-Record
            perform2210ProcessOutfileRecord();
        }
        wsSortfileEof = true; // Mark end of processing
    }

    /**
     * Corresponds to 2210-Process-OUTFile-Record
     */
    private void perform2210ProcessOutfileRecord() throws IOException {
        // MOVE SORTFile-Customer-Record TO OUTFile-Customer-Record
        outFileCustomerRecord = sortFileCustomerRecord.copy();
        
        // PERFORM 6000-Write-OutFile
        perform6000WriteOutfile();
    }

    /**
     * Corresponds to 3000-End-Job
     */
    private void perform3000EndJob() {
        System.out.println("3000-End-Job: ");
        // CLOSE OUTFile
        if (outFile != null) {
            try {
                outFile.close();
            } catch (IOException e) {
                System.err.println("Error closing OUTFILE: " + e.getMessage());
            }
        }
    }

    /**
     * Corresponds to 5000-Read-INFile
     */
    private void perform5000ReadInfile() throws IOException {
        String line = inFile.readLine();
        
        // AT END SET WS-INFile-EOF TO TRUE
        if (line == null) {
            wsInfileEof = true;
            wsInfileStatus = "10"; // Standard COBOL EOF status
            return;
        }
        
        wsInfileStatus = "00";
        inFileCustomerRecord.parse(line);
        fdInfileRecordCnt++;
    }

    /**
     * Corresponds to 6000-Write-OutFile
     */
    private void perform6000WriteOutfile() {
        try {
            // WRITE OUTFile-Customer-Record
            outFile.write(outFileCustomerRecord.format());
            outFile.newLine();
            wsOutfileStatus = "00";
            fdOutfileRecordCnt++;
        } catch (IOException e) {
            wsOutfileStatus = "30"; // Example I/O error status
            System.err.println("** ERROR **");
            System.err.println("WRITE OutFile Failed.");
            System.err.println("File Status: " + wsOutfileStatus);
            // GOBACK
            System.exit(1);
        }
    }

    /**
     * Corresponds to 8000-Return-SortFile
     */
    private void perform8000ReturnSortfile(CustomerRecord record) {
        // RETURN SORTFile AT END...
        // In Java, the for-each loop handles the "AT END" condition.
        // This method simulates receiving the next sorted record.
        sortFileCustomerRecord = record.copy();
        sdSortfileRecordCnt++;
    }

    /**
     * Corresponds to 8000-Release-SortFile
     */
    private void perform8000ReleaseSortfile(List<CustomerRecord> list, CustomerRecord record) {
        // RELEASE SORTFile-Customer-Record
        // In Java, this means adding the record to our in-memory list for sorting.
        list.add(record.copy());
    }

    /**
     * Entry point for the application.
     * To run this, create two files in the execution directory:
     * 1. INFILE: An ASCII text file with 80-character records.
     * 2. OUTFILE: An empty file that will be written to.
     */
    public static void main(String[] args) {
        new Sort4f().run();
    }
}