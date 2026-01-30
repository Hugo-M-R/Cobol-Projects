package com.converted.cobol.mainframe.zos.normal;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.DecimalFormat;

/**
 * Convertido de: BDS1001
 * A three level Control Break program to process Electronics2Go
 * Sales file and produce a report that shows value of sales for
 * each Salesperson, each branch, each state, and for the country.
 */
public class Bds1001 {

    //<editor-fold desc="File and Record Structures">

    /**
     * Represents the FD SalesFile and 01 SalesRecord.
     */
    private record SalesRecord(String stateName, String branchId, String salespersonId, BigDecimal valueOfSale) {
        /**
         * Parses a fixed-width string line into a SalesRecord.
         * @param line The raw string from the input file.
         * @return A new SalesRecord instance.
         */
        public static SalesRecord parse(String line) {
            String stateName = line.substring(0, 14);
            String branchId = line.substring(14, 19);
            String salespersonId = line.substring(19, 25);
            // PIC 9(4)V99 is a 6-digit number with 2 implied decimal places.
            BigDecimal valueOfSale = new BigDecimal(line.substring(25, 31)).scaleByPowerOfTen(-2);
            return new SalesRecord(stateName, branchId, salespersonId, valueOfSale);
        }
    }

    /**
     * Represents the 01 DetailLine structure for printing.
     */
    private static class DetailLine {
        String prnStateName = " ".repeat(14);
        String prnBranchId = " ".repeat(5);
        String prnSalespersonId = " ".repeat(6);
        BigDecimal prnSalespersonTotal = BigDecimal.ZERO;

        /**
         * Formats the detail line according to the COBOL PIC clauses.
         * @return A formatted string ready for writing to the report.
         */
        public String format() {
            StringBuilder sb = new StringBuilder(55);
            // 02 PrnStateName         PIC X(14).
            sb.append(String.format("%-14s", this.prnStateName));
            // 02 PrnBranchId          PIC BBX(5).
            sb.append("  ").append(String.format("%-5s", this.prnBranchId));
            // 02 PrnSalespersonId     PIC BBBBX(6).
            sb.append("    ").append(String.format("%-6s", this.prnSalespersonId));
            // 02 PrnSalespersonTotal  PIC BB$$,$$9.99.
            String formattedTotal = SALESPERSON_TOTAL_FORMAT.format(this.prnSalespersonTotal);
            sb.append("  ").append(String.format("%9s", formattedTotal));
            return sb.toString();
        }
    }
    //</editor-fold>

    //<editor-fold desc="Working-Storage Variables">

    // File Status and EOF flag
    private boolean saleFileEof = false;

    // Report line layouts (constants)
    private static final String REPORT_HEADING = "        Electronics2Go Sales Report";
    private static final String SUBJECT_HEADING = "State Name      Branch  SalesId  SalesTotal";
    private static final String BRANCH_TOTAL_LITERAL = "                         Branch Total:    ";
    private static final String STATE_TOTAL_LITERAL = "                         State Total :  ";
    private static final String FINAL_TOTAL_LITERAL = "                         Final Total :";

    // Numeric accumulators
    private BigDecimal salespersonTotal = BigDecimal.ZERO;
    private BigDecimal branchTotal = BigDecimal.ZERO;
    private BigDecimal stateTotal = BigDecimal.ZERO;
    private BigDecimal finalTotal = BigDecimal.ZERO;

    // Control break fields
    private String prevStateName;
    private String prevBranchId;
    private String prevSalespersonId;

    // Mutable detail line object
    private final DetailLine detailLine = new DetailLine();

    //</editor-fold>

    //<editor-fold desc="Formatting Constants">
    private static final DecimalFormat SALESPERSON_TOTAL_FORMAT = new DecimalFormat("$#,##0.00");
    private static final DecimalFormat BRANCH_TOTAL_FORMAT = new DecimalFormat("$##,##0.00");
    private static final DecimalFormat STATE_TOTAL_FORMAT = new DecimalFormat("$#,###,##0.00");
    private static final DecimalFormat FINAL_TOTAL_FORMAT = new DecimalFormat("$##,###,##0.00");
    //</editor-fold>

    //<editor-fold desc="File I/O Objects">
    private BufferedReader salesFileReader;
    private BufferedWriter salesReportWriter;
    private SalesRecord salesRecord;
    //</editor-fold>

    /**
     * Main execution method, equivalent to COBOL's main procedure.
     */
    public void run() {
        // The file names are derived from the ASSIGN TO clause in COBOL.
        try (BufferedReader reader = new BufferedReader(new FileReader("SALEFILE.DAT"));
             BufferedWriter writer = new BufferedWriter(new FileWriter("SALERPT.TXT"))) {

            this.salesFileReader = reader;
            this.salesReportWriter = writer;

            // PERFORM 1000-BOJ.
            boj1000();
            // PERFORM 2000-Process.
            process2000();
            // PERFORM 3000-EOJ.
            eoj3000();

        } catch (IOException e) {
            System.err.println("Error during file processing: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Corresponds to 1000-BOJ (Beginning of Job).
     * Opens files, writes headers, and performs the initial read.
     */
    private void boj1000() throws IOException {
        // OPEN INPUT SalesFile, OPEN OUTPUT SalesReport (handled by try-with-resources)

        // WRITE PrintLine FROM ReportHeading AFTER ADVANCING 1 LINE
        salesReportWriter.write(REPORT_HEADING);
        salesReportWriter.newLine();

        // WRITE PrintLine FROM SubjectHeading AFTER ADVANCING 2 LINE
        salesReportWriter.newLine(); // Advance 1 extra line
        salesReportWriter.write(SUBJECT_HEADING);
        salesReportWriter.newLine();

        // PERFORM 5000-Read-Sales-File
        readSalesFile5000();
    }

    /**
     * Corresponds to 2000-Process.
     * Main processing loop with the highest level control break (State).
     */
    private void process2000() throws IOException {
        // PERFORM UNTIL WS-SaleFile-EOF
        while (!saleFileEof) {
            prevStateName = salesRecord.stateName();
            detailLine.prnStateName = salesRecord.stateName();
            stateTotal = BigDecimal.ZERO;

            // PERFORM 2100-SumSalesForState UNTIL StateName NOT = PrevStateName OR WS-SaleFile-EOF
            while (!saleFileEof && salesRecord.stateName().equals(prevStateName)) {
                sumSalesForState2100();
            }

            // WRITE PrintLine FROM StateTotalLine AFTER ADVANCING 1 LINE
            String stateTotalLine = String.format("%-40s%12s",
                STATE_TOTAL_LITERAL, STATE_TOTAL_FORMAT.format(stateTotal));
            salesReportWriter.write(stateTotalLine);
            salesReportWriter.newLine();
        }
    }

    /**
     * Corresponds to 2100-SumSalesForState.
     * Processes records for a single state, with a control break on Branch.
     */
    private void sumSalesForState2100() throws IOException {
        // WRITE PrintLine AFTER ADVANCING 1 LINE (blank line between state groups)
        salesReportWriter.newLine();

        prevBranchId = salesRecord.branchId();
        detailLine.prnBranchId = salesRecord.branchId();
        branchTotal = BigDecimal.ZERO;

        // PERFORM 2200-SumSalesForBranch UNTIL BranchId NOT = PrevBranchId OR StateName NOT = PrevStateName OR WS-SaleFile-EOF
        while (!saleFileEof &&
               salesRecord.stateName().equals(prevStateName) &&
               salesRecord.branchId().equals(prevBranchId)) {
            sumSalesForBranch2200();
        }

        // WRITE PrintLine FROM BranchTotalLine AFTER ADVANCING 1 LINE
        String branchTotalLine = String.format("%-43s%10s",
            BRANCH_TOTAL_LITERAL, BRANCH_TOTAL_FORMAT.format(branchTotal));
        salesReportWriter.write(branchTotalLine);
        salesReportWriter.newLine();
    }

    /**
     * Corresponds to 2200-SumSalesForBranch.
     * Processes records for a single branch, with a control break on Salesperson.
     */
    private void sumSalesForBranch2200() throws IOException {
        prevSalespersonId = salesRecord.salespersonId();
        detailLine.prnSalespersonId = salesRecord.salespersonId();
        salespersonTotal = BigDecimal.ZERO;

        // PERFORM 2300-SumSalespersonSales UNTIL SalespersonId NOT = PrevSalespersonId OR ...
        while (!saleFileEof &&
               salesRecord.stateName().equals(prevStateName) &&
               salesRecord.branchId().equals(prevBranchId) &&
               salesRecord.salespersonId().equals(prevSalespersonId)) {
            sumSalespersonSales2300();
        }

        detailLine.prnSalespersonTotal = salespersonTotal;
        // WRITE PrintLine FROM DetailLine AFTER ADVANCING 1 LINE
        salesReportWriter.write(detailLine.format());
        salesReportWriter.newLine();

        // SET SuppressBranchId TO TRUE, SET SuppressStateName TO TRUE
        // This blanks the fields for the next detail line in the same group.
        detailLine.prnStateName = " ".repeat(14);
        detailLine.prnBranchId = " ".repeat(5);
    }

    /**
     * Corresponds to 2300-SumSalespersonSales.
     * Accumulates totals for a single salesperson and reads the next record.
     */
    private void sumSalespersonSales2300() throws IOException {
        // ADD ValueOfSale TO SalespersonTotal, BranchTotal, StateTotal, FinalTotal
        BigDecimal value = salesRecord.valueOfSale();
        salespersonTotal = salespersonTotal.add(value);
        branchTotal = branchTotal.add(value);
        stateTotal = stateTotal.add(value);
        finalTotal = finalTotal.add(value);

        // PERFORM 5000-Read-Sales-File
        readSalesFile5000();
    }

    /**
     * Corresponds to 3000-EOJ (End of Job).
     * Writes the final total and closes files.
     */
    private void eoj3000() throws IOException {
        // WRITE PrintLine FROM FinalTotalLine AFTER ADVANCING 1 LINE
        String finalTotalLine = String.format("%-39s%13s",
            FINAL_TOTAL_LITERAL, FINAL_TOTAL_FORMAT.format(finalTotal));
        salesReportWriter.write(finalTotalLine);
        salesReportWriter.newLine();

        // CLOSE SalesFile, SalesReport (handled by try-with-resources)
    }

    /**
     * Corresponds to 5000-Read-Sales-File.
     * Reads a line from the input file and parses it. Sets EOF flag if needed.
     */
    private void readSalesFile5000() throws IOException {
        String line = salesFileReader.readLine();
        if (line == null) {
            // AT END SET WS-SaleFile-EOF TO TRUE
            saleFileEof = true;
        } else {
            salesRecord = SalesRecord.parse(line);
        }
    }

    /**
     * Entry point for the Java application.
     * @param args Command line arguments (not used).
     */
    public static void main(String[] args) {
        new Bds1001().run();
    }
}