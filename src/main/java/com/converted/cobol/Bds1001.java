package com.converted.cobol;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.DecimalFormat;

/**
 * Converted from: BDS1001
 * A three level Control Break program to process Electronics2Go
 * Sales file and produce a report that shows value of sales for
 * each Salesperson, each branch, each state, and for the country.
 */
public class Bds1001 {

    // --- File and IO constants ---
    private static final String SALES_FILE_PATH = "SALEFILE.dat";
    private static final String SALES_REPORT_PATH = "SALERPT.rpt";

    // --- File Section Records ---

    /**
     * Represents the SalesRecord from FD SalesFile.
     * <pre>
     * 01  SalesRecord.
     *     02 StateName         PIC X(14).
     *     02 BranchId          PIC X(5).
     *     02 SalesPersonId     PIC X(6).
     *     02 ValueOfSale       PIC 9(4)V99.
     * </pre>
     */
    private static class SalesRecord {
        String stateName;
        String branchId;
        String salesPersonId;
        BigDecimal valueOfSale;

        public static SalesRecord fromString(String line) {
            if (line == null || line.length() < 31) {
                return null;
            }
            SalesRecord record = new SalesRecord();
            record.stateName = line.substring(0, 14).trim();
            record.branchId = line.substring(14, 19).trim();
            record.salesPersonId = line.substring(19, 25).trim();
            // PIC 9(4)V99 is 6 digits total, 2 decimal places. e.g., "012345" -> 123.45
            String saleValueStr = line.substring(25, 31);
            record.valueOfSale = new BigDecimal(saleValueStr).movePointLeft(2);
            return record;
        }
    }

    // --- Working-Storage Section Variables ---

    // File Status (simplified to EOF flag)
    private boolean wsSaleFileEof = false;

    // Report Line Structures
    private static final String REPORT_HEADING = "        Electronics2Go Sales Report";
    private static final String SUBJECT_HEADING = "State Name      Branch  SalesId  SalesTotal";
    private static final String BRANCH_TOTAL_PREFIX = "                         Branch Total:    ";
    private static final String STATE_TOTAL_PREFIX = "                         State Total :  ";
    private static final String FINAL_TOTAL_PREFIX = "                         Final Total :";

    // Accumulators
    private BigDecimal salespersonTotal = BigDecimal.ZERO;
    private BigDecimal branchTotal = BigDecimal.ZERO;
    private BigDecimal stateTotal = BigDecimal.ZERO;
    private BigDecimal finalTotal = BigDecimal.ZERO;

    // Control Break "Previous" Value Holders
    private String prevStateName = "";
    private String prevBranchId = "";
    private String prevSalespersonId = "";

    // Detail Line components for printing
    private String prnStateName;
    private String prnBranchId;
    private String prnSalespersonId;
    private BigDecimal prnSalespersonTotal;

    // Current record being processed
    private SalesRecord currentSalesRecord;

    // Formatting constants for PIC editados
    private static final DecimalFormat DETAIL_FORMAT = new DecimalFormat("$#,##0.00");
    private static final DecimalFormat BRANCH_TOTAL_FORMAT = new DecimalFormat("$##,##0.00");
    private static final DecimalFormat STATE_TOTAL_FORMAT = new DecimalFormat("$#,###,##0.00");
    private static final DecimalFormat FINAL_TOTAL_FORMAT = new DecimalFormat("$##,###,##0.00");

    // IO Handlers
    private BufferedReader salesFileReader;
    private BufferedWriter salesReportWriter;

    /**
     * Main execution logic, equivalent to 0000-Mainline.
     */
    public void run() {
        try (
            BufferedReader reader = new BufferedReader(new FileReader(SALES_FILE_PATH));
            BufferedWriter writer = new BufferedWriter(new FileWriter(SALES_REPORT_PATH))
        ) {
            this.salesFileReader = reader;
            this.salesReportWriter = writer;

            boj1000();
            process2000();
            eoj3000();

        } catch (IOException e) {
            System.err.println("An I/O error occurred: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Corresponds to COBOL paragraph 1000-BOJ (Begin Of Job).
     * Opens files, writes headers, and performs the initial read.
     */
    private void boj1000() throws IOException {
        // OPEN INPUT/OUTPUT is handled by try-with-resources in run()
        
        // WRITE PrintLine FROM ReportHeading AFTER ADVANCING 1 LINE
        salesReportWriter.write(REPORT_HEADING);
        salesReportWriter.newLine();
        
        // WRITE PrintLine FROM SubjectHeading AFTER ADVANCING 2 LINE
        salesReportWriter.newLine();
        salesReportWriter.write(SUBJECT_HEADING);
        salesReportWriter.newLine();
        
        // PERFORM 5000-Read-Sales-File
        readSalesFile5000();
    }

    /**
     * Corresponds to COBOL paragraph 2000-Process.
     * Main processing loop with the highest level control break (State).
     */
    private void process2000() throws IOException {
        // PERFORM UNTIL WS-SaleFile-EOF
        while (!wsSaleFileEof) {
            // MOVE StateName TO PrevStateName, PrnStateName
            prevStateName = currentSalesRecord.stateName;
            prnStateName = currentSalesRecord.stateName;
            
            // MOVE ZEROS TO StateTotal
            stateTotal = BigDecimal.ZERO;
            
            // PERFORM 2100-SumSalesForState UNTIL StateName NOT = PrevStateName OR WS-SaleFile-EOF
            while (!wsSaleFileEof && currentSalesRecord.stateName.equals(prevStateName)) {
                sumSalesForState2100();
            }
            
            // MOVE StateTotal TO PrnStateTotal and WRITE
            String formattedStateTotal = STATE_TOTAL_FORMAT.format(stateTotal);
            salesReportWriter.write(STATE_TOTAL_PREFIX + formattedStateTotal);
            salesReportWriter.newLine();
        }
    }

    /**
     * Corresponds to COBOL paragraph 2100-SumSalesForState.
     * Second level control break (Branch).
     */
    private void sumSalesForState2100() throws IOException {
        // WRITE PrintLine AFTER ADVANCING 1 LINE (blank line)
        salesReportWriter.newLine();
        
        // MOVE BranchId TO PrevBranchId, PrnBranchId
        prevBranchId = currentSalesRecord.branchId;
        prnBranchId = currentSalesRecord.branchId;
        
        // MOVE ZEROS TO BranchTotal
        branchTotal = BigDecimal.ZERO;
        
        // PERFORM 2200-SumSalesForBranch UNTIL BranchId NOT = PrevBranchId OR StateName NOT = PrevStateName OR WS-SaleFile-EOF
        while (!wsSaleFileEof && 
               currentSalesRecord.stateName.equals(prevStateName) &&
               currentSalesRecord.branchId.equals(prevBranchId)) {
            sumSalesForBranch2200();
        }
        
        // MOVE BranchTotal TO PrnBranchTotal and WRITE
        String formattedBranchTotal = BRANCH_TOTAL_FORMAT.format(branchTotal);
        salesReportWriter.write(BRANCH_TOTAL_PREFIX + formattedBranchTotal);
        salesReportWriter.newLine();
    }

    /**
     * Corresponds to COBOL paragraph 2200-SumSalesForBranch.
     * Third level control break (Salesperson).
     */
    private void sumSalesForBranch2200() throws IOException {
        // MOVE SalespersonId TO PrevSalespersonId, PrnSalespersonId
        prevSalespersonId = currentSalesRecord.salesPersonId;
        prnSalespersonId = currentSalesRecord.salesPersonId;
        
        // MOVE ZEROS TO SalespersonTotal
        salespersonTotal = BigDecimal.ZERO;
        
        // PERFORM 2300-SumSalespersonSales UNTIL SalespersonId NOT = PrevSalespersonId OR ...
        while (!wsSaleFileEof &&
               currentSalesRecord.stateName.equals(prevStateName) &&
               currentSalesRecord.branchId.equals(prevBranchId) &&
               currentSalesRecord.salesPersonId.equals(prevSalespersonId)) {
            sumSalespersonSales2300();
        }
        
        // MOVE SalespersonTotal TO PrnSalespersonTotal
        prnSalespersonTotal = salespersonTotal;
        
        // WRITE PrintLine FROM DetailLine AFTER ADVANCING 1 LINE
        writeDetailLine();
        
        // SET SuppressBranchId TO TRUE
        // SET SuppressStateName TO TRUE
        // This is done by clearing the print variables for the next iteration.
        prnBranchId = "";
        prnStateName = "";
    }

    /**
     * Corresponds to COBOL paragraph 2300-SumSalespersonSales.
     * Accumulates totals and reads the next record.
     */
    private void sumSalespersonSales2300() throws IOException {
        // ADD ValueOfSale TO SalespersonTotal, BranchTotal, StateTotal, FinalTotal
        BigDecimal saleValue = currentSalesRecord.valueOfSale;
        salespersonTotal = salespersonTotal.add(saleValue);
        branchTotal = branchTotal.add(saleValue);
        stateTotal = stateTotal.add(saleValue);
        finalTotal = finalTotal.add(saleValue);
        
        // PERFORM 5000-Read-Sales-File
        readSalesFile5000();
    }

    /**
     * Corresponds to COBOL paragraph 3000-EOJ (End Of Job).
     * Writes the final total and closes files.
     */
    private void eoj3000() throws IOException {
        // MOVE FinalTotal TO PrnFinalTotal and WRITE
        String formattedFinalTotal = FINAL_TOTAL_FORMAT.format(finalTotal);
        salesReportWriter.write(FINAL_TOTAL_PREFIX + formattedFinalTotal);
        salesReportWriter.newLine();
        
        // CLOSE SalesFile, SalesReport is handled by try-with-resources
    }

    /**
     * Corresponds to COBOL paragraph 5000-Read-Sales-File.
     * Reads a line from the input file and parses it.
     */
    private void readSalesFile5000() throws IOException {
        String line = salesFileReader.readLine();
        if (line == null) {
            // AT END SET WS-SaleFile-EOF TO TRUE
            wsSaleFileEof = true;
        } else {
            currentSalesRecord = SalesRecord.fromString(line);
        }
    }

    /**
     * Helper method to format and write the DetailLine.
     * <pre>
     * 01  DetailLine.
     *     02 PrnStateName         PIC X(14).
     *     02 PrnBranchId          PIC BBX(5).
     *     02 PrnSalespersonId     PIC BBBBX(6).
     *     02 PrnSalespersonTotal  PIC BB$$,$$9.99.
     * </pre>
     */
    private void writeDetailLine() throws IOException {
        StringBuilder sb = new StringBuilder(55);
        
        sb.append(String.format("%-14s", prnStateName != null ? prnStateName : ""));
        sb.append("  "); // filler for BB
        sb.append(String.format("%-5s", prnBranchId != null ? prnBranchId : ""));
        sb.append("    "); // filler for BBBB
        sb.append(String.format("%-6s", prnSalespersonId != null ? prnSalespersonId : ""));
        sb.append("  "); // filler for BB
        
        String formattedTotal = DETAIL_FORMAT.format(prnSalespersonTotal);
        sb.append(String.format("%10s", formattedTotal));
        
        salesReportWriter.write(sb.toString());
        salesReportWriter.newLine();
    }

    /**
     * Entry point for the application.
     * @param args Command line arguments (not used).
     */
    public static void main(String[] args) {
        // To run this program, create a SALEFILE.dat file with test data
        // sorted by State, then Branch, then Salesperson.
        // Example SALEFILE.dat:
        // California      BR001 SL000100123456
        // California      BR001 SL000100050000
        // California      BR001 SL000200200000
        // California      BR002 SL000300350075
        // New York        BR003 SL000400987654
        new Bds1001().run();
    }
}