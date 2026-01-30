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
 * Converted from: SORT2F
 * Description: Program to use COBOL's internal sort facility to sort and process datasets.
 * This version will sort with an Input Procedure and GIVING.
 */
public class Sort2f {

    //region Data Division: File Section and Working-Storage

    // Representing the CUSTOMER copybook record structure
    // Assuming a fixed-width format based on field names in the COBOL program.
    // Total length: 80 characters
    // 01 :tag:-Customer-Record.
    //    05 :tag:-Cust-ID      PIC 9(5).
    //    05 :tag:-Cust-Name    PIC X(30).
    //    05 :tag:-Cust-City     PIC X(20).
    //    05 :tag:-Cust-State    PIC X(2).
    //    05 FILLER             PIC X(23).
    static class CustomerRecord {
        private String custId;      // PIC 9(5)
        private String custName;    // PIC X(30)
        private String custCity;    // PIC X(20)
        private String custState;   // PIC X(2)
        private String filler1;     // PIC X(23)

        public String getCustCity() {
            return custCity;
        }

        public String getCustState() {
            return custState;
        }

        /**
         * Parses a fixed-width string line into a CustomerRecord object.
         * @param line The 80-character string from the input file.
         * @return A new CustomerRecord instance.
         */
        public static CustomerRecord parse(String line) {
            CustomerRecord rec = new CustomerRecord();
            if (line.length() >= 80) {
                rec.custId = line.substring(0, 5);
                rec.custName = line.substring(5, 35);
                rec.custCity = line.substring(35, 55);
                rec.custState = line.substring(55, 57);
                rec.filler1 = line.substring(57, 80);
            } else {
                // Handle short lines to avoid exceptions, similar to COBOL's behavior
                rec.custId = padRight(line.substring(0, Math.min(5, line.length())), 5);
                rec.custName = padRight(line.length() > 5 ? line.substring(5, Math.min(35, line.length())) : "", 30);
                rec.custCity = padRight(line.length() > 35 ? line.substring(35, Math.min(55, line.length())) : "", 20);
                rec.custState = padRight(line.length() > 55 ? line.substring(55, Math.min(57, line.length())) : "", 2);
                rec.filler1 = padRight(line.length() > 57 ? line.substring(57, Math.min(80, line.length())) : "", 23);
            }
            return rec;
        }

        /**
         * Formats the CustomerRecord object back into a fixed-width string.
         * @return An 80-character string representation of the record.
         */
        public String format() {
            return String.format("%-5s%-30s%-20s%-2s%-23s",
                Objects.toString(custId, ""),
                Objects.toString(custName, ""),
                Objects.toString(custCity, ""),
                Objects.toString(custState, ""),
                Objects.toString(filler1, "")
            );
        }

        private static String padRight(String s, int n) {
            return String.format("%-" + n + "s", s);
        }
    }

    // FD INFile, SD SORTFile, FD OUTFile records
    private CustomerRecord inFileCustomerRecord;
    private CustomerRecord sortFileCustomerRecord;

    // WS-FILE-STATUS and related 88-level conditions
    private String wsInFileStatus = "00";
    private boolean wsInFileEof = false;
    private String wsOutFileStatus = "00";

    // WS-File-Counters
    private int fdInFileRecordCnt = 0;
    // SD-SORTFile-Record-Cnt is implicit in the size of the list to be sorted
    // FD-OUTFile-Record-Cnt is implicit in the size of the sorted list

    //endregion

    /**
     * Main entry point for the application logic, equivalent to PROCEDURE DIVISION.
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
     * Note: File opening is handled within the process() method using try-with-resources
     * to better align with Java practices. The initial read is also done there.
     */
    private void beginJob() {
        System.out.println("1000-Begin-Job: ");
    }

    /**
     * Corresponds to 2000-Process.
     * This method emulates the COBOL SORT verb with an INPUT PROCEDURE and GIVING clause.
     * 1. It reads records from INFILE (Input Procedure).
     * 2. It filters and collects them into a list.
     * 3. It sorts the list in memory.
     * 4. It writes the sorted list to OUTFILE (GIVING).
     */
    private void process() {
        List<CustomerRecord> recordsToSort = new ArrayList<>();
        boolean sortSuccess = true;

        try {
            // The INPUT PROCEDURE (2100-Input-Procedure) logic is encapsulated here.
            // OPEN INPUT INFile is handled by try-with-resources.
            try (BufferedReader inFile = new BufferedReader(new FileReader("INFILE"))) {
                // Initial read, corresponds to PERFORM 5000-Read-INFile in 1000-Begin-Job.
                readInFile(inFile);

                // Corresponds to PERFORM UNTIL WS-INFile-EOF
                while (!wsInFileEof) {
                    // Corresponds to PERFORM 2110-Process-INFile-Record
                    if (processInFileRecord()) {
                        // Corresponds to PERFORM 8000-Release-SortFile
                        releaseSortFile(recordsToSort);
                    }
                    // Corresponds to PERFORM 5000-Read-INFile
                    readInFile(inFile);
                }
            } // Corresponds to CLOSE INFile at the end of 2100-Input-Procedure.

            // This is the sorting step, corresponds to "ON ASCENDING KEY SORTFILE-Cust-City"
            recordsToSort.sort(Comparator.comparing(CustomerRecord::getCustCity));

            // This is the GIVING step, writing the sorted records to the output file.
            // OPEN OUTPUT OUTFile is handled by try-with-resources.
            try (BufferedWriter outFile = new BufferedWriter(new FileWriter("OUTFILE"))) {
                for (CustomerRecord record : recordsToSort) {
                    outFile.write(record.format());
                    outFile.newLine();
                }
            } // Corresponds to an implicit CLOSE OUTFile.

        } catch (IOException e) {
            System.err.println("An I/O error occurred during the sort process.");
            e.printStackTrace();
            sortSuccess = false;
        } catch (Exception e) {
            System.err.println("An unexpected error occurred during the sort process.");
            e.printStackTrace();
            sortSuccess = false;
        }

        // Corresponds to IF SORT-RETURN > 0
        if (!sortSuccess) {
            System.out.println("*** WARNING ***");
            System.out.println("  SORT FAILED  ");
        }
    }

    /**
     * Corresponds to 2110-Process-INFile-Record.
     * Processes the current inFileCustomerRecord and determines if it should be sorted.
     * @return true if the record should be released to sort, false otherwise.
     */
    private boolean processInFileRecord() {
        // IF INFile-Cust-State = "Illinois" OR "New York"
        if ("Illinois".equals(inFileCustomerRecord.getCustState().trim()) ||
            "New York".equals(inFileCustomerRecord.getCustState().trim())) {
            // NEXT SENTENCE (do nothing, effectively skipping the record)
            return false;
        } else {
            // MOVE INFile-Customer-Record TO SORTFile-Customer-Record
            this.sortFileCustomerRecord = this.inFileCustomerRecord;
            return true;
        }
    }

    /**
     * Corresponds to 3000-End-Job.
     */
    private void endJob() {
        System.out.println("3000-End-Job: ");
        System.out.println("Normally, I would have something to do here");
        System.out.println("Input records read: " + fdInFileRecordCnt);
    }

    /**
     * Corresponds to 5000-Read-INFile.
     * Reads a line from the input file and parses it.
     * @param reader The BufferedReader for INFile.
     * @throws IOException If a read error occurs.
     */
    private void readInFile(BufferedReader reader) throws IOException {
        String line = reader.readLine();

        // AT END SET WS-INFile-EOF TO TRUE
        if (line == null) {
            wsInFileEof = true;
            wsInFileStatus = "10"; // Standard COBOL EOF status
            return;
        }

        // IF WS-INFile-Good
        wsInFileStatus = "00";
        this.inFileCustomerRecord = CustomerRecord.parse(line);
        fdInFileRecordCnt++;
        // The ELSE block for non-EOF errors is handled by the IOException catch block in process().
    }

    /**
     * Corresponds to 8000-Release-SortFile.
     * Adds the record to the list that will be sorted.
     * @param recordsToSort The list of records to be sorted.
     */
    private void releaseSortFile(List<CustomerRecord> recordsToSort) {
        // RELEASE SORTFile-Customer-Record
        recordsToSort.add(this.sortFileCustomerRecord);
    }

    /**
     * The main entry point for the Java application.
     * @param args Command line arguments (not used).
     */
    public static void main(String[] args) {
        // To run this program, create two files in the project root:
        // 1. INFILE: The input data file.
        //    Example content (ensure each line is 80 chars, padded with spaces):
        //    00001Customer One                   Springfield     IL                                      
        //    00002Customer Two                   Albany          NY                                      
        //    00003Customer Three                 Los Angeles     CA                                      
        //    00004Customer Four                  Chicago         IL                                      
        //    00005Customer Five                  San Diego       CA                                      
        //    00006Customer Six                   Buffalo         NY                                      
        //    00007Customer Seven                 San Francisco   CA                                      
        // 2. OUTFILE: An empty file where the sorted output will be written.
        //
        // Expected OUTFILE content after running:
        //    00003Customer Three                 Los Angeles     CA                                      
        //    00005Customer Five                  San Diego       CA                                      
        //    00007Customer Seven                 San Francisco   CA                                      
        new Sort2f().run();
    }
}