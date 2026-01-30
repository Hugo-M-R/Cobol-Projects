package com.converted.cobol.mainframe.zos.internal_sort;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

/**
 * Convertido de: SORT4F
 * Description: Sorts customer records using an Input and Output Procedure.
 * Records from "Illinois" or "New York" are filtered out before sorting.
 * The sort key is the customer's postal code.
 */
public class Sort4f {

    // --- File and Record Definitions (from FILE SECTION) ---

    /**
     * Represents the record layout from 'COPY CUSTOMER'.
     * Assuming a 100-byte fixed-width record for INFile, SORTFile, and OUTFile.
     */
    public record CustomerRecord(
        String custId,          // PIC X(5)
        String custName,        // PIC X(30)
        String custAddress,     // PIC X(30)
        String custCity,        // PIC X(20)
        String custState,       // PIC X(10)
        String custPostalCode   // PIC X(5)
    ) {
        /**
         * Parses a fixed-width string into a CustomerRecord.
         * @param line The string to parse.
         * @return A new CustomerRecord instance.
         */
        public static CustomerRecord parse(String line) {
            if (line == null || line.length() < 100) {
                line = String.format("%-100s", (line == null ? "" : line));
            }
            return new CustomerRecord(
                line.substring(0, 5),
                line.substring(5, 35).trim(),
                line.substring(35, 65).trim(),
                line.substring(65, 85).trim(),
                line.substring(85, 95).trim(),
                line.substring(95, 100)
            );
        }

        /**
         * Formats the record into a fixed-width string for writing.
         * @return A 100-character formatted string.
         */
        public String format() {
            return String.format("%-5s%-30s%-30s%-20s%-10s%-5s",
                Objects.toString(custId, ""),
                Objects.toString(custName, ""),
                Objects.toString(custAddress, ""),
                Objects.toString(custCity, ""),
                Objects.toString(custState, ""),
                Objects.toString(custPostalCode, "")
            );
        }
    }

    // --- Working-Storage Section ---

    // WS-FILE-STATUS
    private String wsInFileStatus = "00";
    private String wsOutFileStatus = "00";
    private int sortReturn = 0; // Represents SORT-RETURN special register

    // End-of-File flags
    private boolean wsInFileEof = false;

    // WS-File-Counters
    private int fdInFileRecordCnt = 0;
    private int sdSortFileRecordCnt = 0;
    private int fdOutFileRecordCnt = 0;

    // Record holders, equivalent to FD/SD record definitions in memory
    private CustomerRecord inFileCustomerRecord;
    private CustomerRecord sortFileCustomerRecord;

    /**
     * Ponto de entrada - cria uma instância da classe e executa o programa.
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        createDummyInfile();
        new Sort4f().run();
    }

    /**
     * Main execution method, equivalent to PROCEDURE DIVISION.
     */
    public void run() {
        try {
            // COBOL Paragraph: 0000-Mainline
            perform1000BeginJob();
            perform2000Process();
            perform3000EndJob();
        } catch (IOException e) {
            System.err.println("An unrecoverable I/O error occurred. Program terminated.");
            e.printStackTrace();
            System.exit(1); // Equivalent to GOBACK after error
        }
    }

    // --- Parágrafos COBOL convertidos para métodos Java ---

    /**
     * COBOL Paragraph: 1000-Begin-Job
     */
    private void perform1000BeginJob() {
        System.out.println("1000-Begin-Job: ");
        // OPEN and initial READ are handled inside perform2000Process
        // to align with Java's try-with-resources scoping.
    }

    /**
     * COBOL Paragraph: 2000-Process
     * This method encapsulates the entire SORT verb with its procedures.
     */
    private void perform2000Process() throws IOException {
        // The list acts as the in-memory representation of the SORTFile
        List<CustomerRecord> recordsForSort = new ArrayList<>();

        // The INPUT PROCEDURE reads from INFile and populates the list
        try (BufferedReader inFile = new BufferedReader(new FileReader("INFILE"))) {
            perform2100InputProcedure(inFile, recordsForSort);
        } // INFile is closed here automatically, as per COBOL logic.

        // This is the "SORT" operation itself
        recordsForSort.sort(Comparator.comparing(CustomerRecord::custPostalCode));
        // In Java, a sort failure would throw an exception. We simulate SORT-RETURN.
        sortReturn = 0;

        if (sortReturn > 0) {
            System.out.println("*** WARNING ***");
            System.out.println("  SORT FAILED  ");
            return;
        }

        // The OUTPUT PROCEDURE reads from the sorted list and writes to OUTFile
        try (BufferedWriter outFile = new BufferedWriter(new FileWriter("OUTFILE"))) {
            perform2200OutputProcedure(outFile, recordsForSort);
        } // OUTFile is closed here automatically.
    }

    /**
     * COBOL Paragraph: 2100-Input-Procedure
     */
    private void perform2100InputProcedure(BufferedReader inFile, List<CustomerRecord> recordsForSort) throws IOException {
        // Initial read before the loop
        perform5000ReadINFile(inFile);

        while (!wsInFileEof) {
            perform2110ProcessINFileRecord();
            perform8000ReleaseSortFile(recordsForSort);
            perform5000ReadINFile(inFile);
        }
    }

    /**
     * COBOL Paragraph: 2110-Process-INFile-Record
     * Filters records. Only records not from IL or NY are prepared for sorting.
     */
    private void perform2110ProcessINFileRecord() {
        // Reset sortFile record to null. It will be populated only if the filter passes.
        this.sortFileCustomerRecord = null;

        String state = inFileCustomerRecord.custState();
        if ("Illinois".equals(state) || "New York".equals(state)) {
            // NEXT SENTENCE - do nothing, record is skipped
        } else {
            // MOVE INFile-Customer-Record TO SORTFile-Customer-Record
            this.sortFileCustomerRecord = this.inFileCustomerRecord;
        }
    }

    /**
     * COBOL Paragraph: 2200-Output-Procedure
     */
    private void perform2200OutputProcedure(BufferedWriter outFile, List<CustomerRecord> sortedRecords) throws IOException {
        // OPEN OUTPUT is handled by try-with-resources in perform2000Process
        Iterator<CustomerRecord> sortedIterator = sortedRecords.iterator();

        // The loop simulates PERFORM UNTIL WS-SORTFile-EOF
        while (sortedIterator.hasNext()) {
            perform8000ReturnSortFile(sortedIterator);
            perform2210ProcessOUTFileRecord(outFile);
        }
    }

    /**
     * COBOL Paragraph: 2210-Process-OUTFile-Record
     */
    private void perform2210ProcessOUTFileRecord(BufferedWriter outFile) throws IOException {
        // MOVE SORTFile-Customer-Record TO OUTFile-Customer-Record is implicit
        perform6000WriteOutFile(outFile);
    }

    /**
     * COBOL Paragraph: 3000-End-Job
     */
    private void perform3000EndJob() {
        System.out.println("3000-End-Job: ");
        System.out.println("Records read from INFILE: " + fdInFileRecordCnt);
        System.out.println("Records sorted (released and returned): " + sdSortFileRecordCnt);
        System.out.println("Records written to OUTFILE: " + fdOutFileRecordCnt);
        // CLOSE OUTFile is handled by try-with-resources.
    }

    /**
     * COBOL Paragraph: 5000-Read-INFile
     */
    private void perform5000ReadINFile(BufferedReader reader) throws IOException {
        String line = reader.readLine();
        if (line == null) {
            wsInFileEof = true;
            wsInFileStatus = "10"; // Standard EOF status
        } else {
            this.inFileCustomerRecord = CustomerRecord.parse(line);
            fdInFileRecordCnt++;
            wsInFileStatus = "00";
        }
    }

    /**
     * COBOL Paragraph: 6000-Write-OutFile
     */
    private void perform6000WriteOutFile(BufferedWriter writer) throws IOException {
        try {
            writer.write(this.sortFileCustomerRecord.format());
            writer.newLine();
            fdOutFileRecordCnt++;
            wsOutFileStatus = "00";
        } catch (IOException e) {
            wsOutFileStatus = "30"; // I/O Error
            System.err.println("** ERROR **");
            System.err.println("WRITE OutFile Failed.");
            System.err.println("File Status: " + wsOutFileStatus);
            throw e; // Propagate to exit
        }
    }

    /**
     * COBOL Paragraph: 8000-Return-SortFile
     * Simulates RETURN by getting the next item from the sorted list iterator.
     */
    private void perform8000ReturnSortFile(Iterator<CustomerRecord> iterator) {
        // The check for EOF is iterator.hasNext() in the calling loop
        this.sortFileCustomerRecord = iterator.next();
        sdSortFileRecordCnt++;
    }

    /**
     * COBOL Paragraph: 8000-Release-SortFile
     * Simulates RELEASE by adding the record to the in-memory list if it passed the filter.
     */
    private void perform8000ReleaseSortFile(List<CustomerRecord> list) {
        // Only add the record to the sort list if it was not filtered out
        if (this.sortFileCustomerRecord != null) {
            list.add(this.sortFileCustomerRecord);
        }
    }

    /**
     * Helper method to create a dummy input file for testing if it doesn't exist.
     */
    private static void createDummyInfile() {
        File infile = new File("INFILE");
        if (!infile.exists()) {
            System.out.println("Creating dummy INFILE for demonstration.");
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(infile))) {
                writer.write(new CustomerRecord("00001", "John Smith", "123 Main St", "Anytown", "California", "90210").format());
                writer.newLine();
                writer.write(new CustomerRecord("00002", "Jane Doe", "456 Oak Ave", "Springfield", "Illinois", "62704").format());
                writer.newLine();
                writer.write(new CustomerRecord("00003", "Peter Jones", "789 Pine Ln", "Metropolis", "New York", "10001").format());
                writer.newLine();
                writer.write(new CustomerRecord("00004", "Sue White", "101 Maple Dr", "Smallville", "Kansas", "66002").format());
                writer.newLine();
                writer.write(new CustomerRecord("00005", "Bob Brown", "212 Birch Rd", "Gotham", "New Jersey", "07001").format());
                writer.newLine();
                writer.write(new CustomerRecord("00006", "Mary Green", "333 Elm St", "Star City", "Washington", "98101").format());
                writer.newLine();
            } catch (IOException e) {
                System.err.println("Could not create dummy INFILE: " + e.getMessage());
            }
        }
    }
}