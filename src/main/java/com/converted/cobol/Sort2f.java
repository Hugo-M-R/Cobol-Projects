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
 * Convertido de: SORT2F
 * 
 * <p>Description: Program to use COBOL's internal sort 
 * facility to sort and process datasets.
 * This version will sort with an Input Procedure and GIVING.
 * 
 * <p>To run this program, create a text file named 'INFILE' with sample data.
 * Each line should be a fixed-width record of 105 characters.
 * Example INFILE content:
 * <pre>
 * 00001Alice Smith                  123 Main St                   Springfield   Illinois      62704
 * 00002Bob Johnson                  456 Oak Ave                   Albany        New York      12201
 * 00003Charlie Brown                789 Pine Ln                   Chicago       Illinois      60601
 * 00004Diana Prince                 101 Wonder Way                Metropolis    Nevada        89403
 * 00005Edward Nygma                 202 Riddle Rd                 Gotham        New Jersey    07001
 * 00006Frank Castle                 303 Punisher Pl               New York      New York      10001
 * 00007Grace Hopper                 404 Cobol Ct                  Arlington     Virginia      22202
 * 00008Henry Jones                  505 Antiquity Aly             Princeton     New Jersey    08540
 * </pre>
 * The program will create an 'OUTFILE' with records sorted by city,
 * excluding those from 'Illinois' and 'New York'.
 */
public class Sort2f {

    // WORKING-STORAGE SECTION

    // 01 WS-FILE-STATUS.
    // COPY WSFST REPLACING ==:tag:== BY ==INFile==.
    private String wsInFileStatus = "00";
    private boolean wsInFileEof = false;

    // COPY WSFST REPLACING ==:tag:== BY ==OUTFile==.
    private String wsOutFileStatus = "00";

    // 01 WS-File-Counters.
    private int fdInFileRecordCnt = 0;
    private int sdSortFileRecordCnt = 0;
    private int fdOutFileRecordCnt = 0;

    // FILE SECTION records
    private CustomerRecord inFileCustomerRecord;

    /**
     * Represents the CUSTOMER record layout used in INFile, SORTFile, and OUTFile.
     * COBOL: COPY CUSTOMER
     */
    public record CustomerRecord(
        String custId,      // PIC 9(5)
        String custName,    // PIC X(30)
        String custAddress, // PIC X(30)
        String custCity,    // PIC X(20)
        String custState,   // PIC X(15)
        String custZip      // PIC X(5)
    ) {
        /**
         * Parses a fixed-width string line into a CustomerRecord.
         * @param line The 105-character string to parse.
         * @return A new CustomerRecord instance.
         */
        public static CustomerRecord parse(String line) {
            if (line == null || line.length() < 105) {
                throw new IllegalArgumentException("Invalid record length: " + (line != null ? line.length() : "null"));
            }
            return new CustomerRecord(
                line.substring(0, 5),
                line.substring(5, 35),
                line.substring(35, 65),
                line.substring(65, 85),
                line.substring(85, 100),
                line.substring(100, 105)
            );
        }

        /**
         * Formats the record into a fixed-width string for file writing.
         * @return A 105-character formatted string.
         */
        public String format() {
            return String.format("%-5s%-30s%-30s%-20s%-15s%-5s",
                custId, custName, custAddress, custCity, custState, custZip);
        }
    }

    /**
     * Main execution method, equivalent to PROCEDURE DIVISION.
     */
    public void run() {
        // 0000-Mainline.
        beginJob();
        process();
        endJob();
        // GOBACK.
    }

    /**
     * Equivalent to 1000-Begin-Job.
     */
    private void beginJob() {
        // 1000-Begin-Job.
        System.out.println("1000-Begin-Job: ");
        // OPEN and initial READ are handled within the input procedure's try-with-resources block.
    }

    /**
     * Equivalent to 2000-Process.
     * Handles the entire SORT operation.
     */
    private void process() {
        // 2000-Process.
        // SORT SORTFile ON ASCENDING KEY SORTFILE-Cust-City
        //    INPUT PROCEDURE 2100-Input-Procedure
        //    GIVING OUTFILE.
        try {
            // The list to hold records released by the input procedure.
            List<CustomerRecord> sortWorkList = new ArrayList<>();

            // Execute the input procedure to populate the list.
            inputProcedure(sortWorkList);

            // Sort the list in memory.
            sortWorkList.sort(Comparator.comparing(CustomerRecord::custCity));

            // Write the sorted records to the output file (GIVING OUTFILE).
            try (BufferedWriter writer = new BufferedWriter(new FileWriter("OUTFILE"))) {
                for (CustomerRecord record : sortWorkList) {
                    writer.write(record.format());
                    writer.newLine();
                    fdOutFileRecordCnt++;
                }
                wsOutFileStatus = "00";
            } catch (IOException e) {
                wsOutFileStatus = "30"; // I/O Error
                System.err.println("** ERROR **: Writing to OUTFILE failed.");
                System.err.println("File Status: " + wsOutFileStatus);
                e.printStackTrace();
                // IF SORT-RETURN > 0
                System.err.println("*** WARNING ***");
                System.err.println("  SORT FAILED (GIVING phase)");
            }

        } catch (IOException e) {
            // IF SORT-RETURN > 0
            System.err.println("*** WARNING ***");
            System.err.println("  SORT FAILED (INPUT PROCEDURE phase)");
            e.printStackTrace();
        }
    }

    /**
     * Equivalent to 2100-Input-Procedure.
     * Reads INFile, processes records, and "releases" them to a list for sorting.
     * @param list The list to which records are "released".
     * @throws IOException If an error occurs reading INFile.
     */
    private void inputProcedure(List<CustomerRecord> list) throws IOException {
        // 2100-Input-Procedure.
        // OPEN INPUT INFile is handled by try-with-resources.
        try (BufferedReader reader = new BufferedReader(new FileReader("INFILE"))) {
            readInFile(reader); // Initial read

            // PERFORM UNTIL WS-INFile-EOF
            while (!wsInFileEof) {
                // PERFORM 2110-Process-INFile-Record
                // PERFORM 8000-Release-SortFile
                if (processAndShouldReleaseInFileRecord()) {
                    releaseSortFile(list);
                }
                
                // PERFORM 5000-Read-INFile
                readInFile(reader);
            }
        }
        // CLOSE INFile is handled by try-with-resources.
    }

    /**
     * Equivalent to 2110-Process-INFile-Record.
     * Determines if the current record should be passed to the sort.
     * @return true if the record should be released, false otherwise.
     */
    private boolean processAndShouldReleaseInFileRecord() {
        // 2110-Process-INFile-Record.
        String state = inFileCustomerRecord.custState().trim();
        
        // IF INFile-Cust-State = "Illinois" OR "New York"
        if (Objects.equals(state, "Illinois") || Objects.equals(state, "New York")) {
            // NEXT SENTENCE
            return false;
        } else {
            // MOVE INFile-Customer-Record TO SORTFile-Customer-Record
            // (The record is already in inFileCustomerRecord, ready to be released)
            return true;
        }
    }

    /**
     * Equivalent to 3000-End-Job.
     */
    private void endJob() {
        // 3000-End-Job.
        System.out.println("3000-End-Job: ");
        System.out.println("Records read from INFILE: " + fdInFileRecordCnt);
        System.out.println("Records released to sort: " + sdSortFileRecordCnt);
        System.out.println("Records written to OUTFILE: " + fdOutFileRecordCnt);
        System.out.println("Normally, I would have something to do here");
    }

    /**
     * Equivalent to 5000-Read-INFile.
     * Reads a single record from the input file.
     * @param reader The BufferedReader for INFile.
     */
    private void readInFile(BufferedReader reader) {
        // 5000-Read-INFile.
        try {
            String line = reader.readLine();
            // READ INFile AT END SET WS-INFile-EOF TO TRUE
            if (line == null) {
                wsInFileEof = true;
                wsInFileStatus = "10";
                return;
            }

            inFileCustomerRecord = CustomerRecord.parse(line);
            wsInFileStatus = "00";
            // IF WS-INFile-Good
            fdInFileRecordCnt++;

        } catch (IOException e) {
            wsInFileStatus = "30"; // I/O Error
            // ELSE (not EOF)
            System.err.println("** ERROR **: 5000-Read-INFile");
            System.err.println("Read INFile Failed.");
            System.err.println("File Status: " + wsInFileStatus);
            e.printStackTrace();
            // GOBACK
            System.exit(1);
        } catch (IllegalArgumentException e) {
            wsInFileStatus = "39"; // Record format error
            System.err.println("** ERROR **: 5000-Read-INFile");
            System.err.println("Invalid record format in INFile.");
            System.err.println("File Status: " + wsInFileStatus);
            e.printStackTrace();
            // GOBACK
            System.exit(1);
        }
    }

    /**
     * Equivalent to 8000-Release-SortFile.
     * Adds the current record to the list that will be sorted.
     * @param list The list to add the record to.
     */
    private void releaseSortFile(List<CustomerRecord> list) {
        // 8000-Release-SortFile.
        // RELEASE SORTFile-Customer-Record.
        list.add(inFileCustomerRecord);
        sdSortFileRecordCnt++;
    }

    /**
     * Entry point of the application.
     * @param args Command line arguments (not used).
     */
    public static void main(String[] args) {
        new Sort2f().run();
    }
}