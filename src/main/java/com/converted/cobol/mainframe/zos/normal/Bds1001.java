package com.converted.cobol.mainframe.zos.normal;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;

/**
 * Convertido de: BDS1001
 * A three level Control Break program to process Electronics2Go
 * Sales file and produce a report that shows value of sales for
 * each Salesperson, each branch, each state, and for the country.
 * The SalesFile is sorted ascending SalespersonId within BranchId
 * within Statename.
 * The report must be printed in the same order.
 */
public class Bds1001 {

    //<editor-fold desc="File and Record Structures">

    // FD SalesFile
    /**
     * Represents the layout of a record in SalesFile.
     * 01 SalesRecord.
     *    02 StateName         PIC X(14).
     *    02 BranchId          PIC X(5).
     *    02 SalesPersonId     PIC X(6).
     *    02 ValueOfSale       PIC 9(4)V99.
     */
    private record SalesRecord(String stateName, String branchId, String salesPersonId, BigDecimal valueOfSale) {
        public static SalesRecord fromString(String line) {
            if (line == null || line.length() < 27) {
                return null;
            }
            String stateName = line.substring(0, 14);
            String branchId = line.substring(14, 19);
            String salesPersonId = line.substring(19, 25);
            // PIC 9(4)V99 is a 6-digit number with an implied decimal point.
            String valueStr = line.substring(25, 31);
            BigDecimal valueOfSale = new BigDecimal(valueStr.substring(0, 4) + "." + valueStr.substring(4));
            return new SalesRecord(stateName, branchId, salesPersonId, valueOfSale);
        }
    }

    //</editor-fold>

    //<editor-fold desc="Working-Storage Section">

    // File Status Flags
    private boolean wsSaleFileEof = false;

    // Report Line Constants
    private static final String REPORT_HEADING = "        Electronics2Go Sales Report";
    private static final String SUBJECT_HEADING = "State Name      Branch  SalesId  SalesTotal";
    private static final String BRANCH_TOTAL_LITERAL = "                         Branch Total:    ";
    private static final String STATE_TOTAL_LITERAL = "                         State Total :  ";
    private static final String FINAL_TOTAL_LITERAL = "                         Final Total :";

    // Total Accumulators
    private BigDecimal salespersonTotal;
    private BigDecimal branchTotal;
    private BigDecimal stateTotal;
    private BigDecimal finalTotal;

    // Control Break "Previous" Value Holders
    private String prevStateName;
    private String prevBranchId;
    private String prevSalespersonId;

    // Current record from SalesFile
    private SalesRecord salesRecord;

    // Report Line Fields (for suppression logic)
    private String prnStateName;
    private String prnBranchId;
    private String prnSalespersonId;

    // Formatting constants for PIC edit patterns
    private static final DecimalFormat SP_TOTAL_FORMAT = new DecimalFormat("$#,##0.00");
    private static final DecimalFormat BRANCH_TOTAL_FORMAT = new DecimalFormat("$##,##0.00");
    private static final DecimalFormat STATE_TOTAL_FORMAT = new DecimalFormat("$##,###,##0.00");
    private static final DecimalFormat FINAL_TOTAL_FORMAT = new DecimalFormat("$###,###,##0.00");

    //</editor-fold>

    //<editor-fold desc="File I/O">

    private BufferedReader salesFileReader;
    private BufferedWriter salesReportWriter;

    //</editor-fold>

    /**
     * Main execution method, equivalent to PROCEDURE DIVISION.
     */
    public void run() {
        // The logical file names from JCL/environment variables are mapped to physical files here.
        String salesFilePath = "SALEFILE.dat";
        String salesReportPath = "SALERPT.rpt";

        try (BufferedReader reader = new BufferedReader(new FileReader(salesFilePath));
             BufferedWriter writer = new BufferedWriter(new FileWriter(salesReportPath))) {

            this.salesFileReader = reader;
            this.salesReportWriter = writer;

            // PERFORM 0000-Mainline
            mainline();

        } catch (IOException e) {
            System.err.println("Error during file processing: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * COBOL Paragraph: 0000-Mainline
     */
    private void mainline() throws IOException {
        perform1000Boj();
        perform2000Process();
        perform3000Eoj();
        // GOBACK is implicit when the method ends.
    }

    /**
     * COBOL Paragraph: 1000-BOJ (Beginning of Job)
     */
    private void perform1000Boj() throws IOException {
        // OPEN INPUT/OUTPUT is handled by try-with-resources in run()

        // WRITE PrintLine FROM ReportHeading AFTER ADVANCING 1 LINE
        salesReportWriter.write(String.format("%-55s", REPORT_HEADING));
        salesReportWriter.newLine();

        // WRITE PrintLine FROM SubjectHeading AFTER ADVANCING 2 LINES
        salesReportWriter.newLine();
        salesReportWriter.write(String.format("%-55s", SUBJECT_HEADING));
        salesReportWriter.newLine();

        // Initialize totals
        finalTotal = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

        // PERFORM 5000-Read-Sales-File (Initial Read)
        perform5000ReadSalesFile();
    }

    /**
     * COBOL Paragraph: 2000-Process
     */
    private void perform2000Process() throws IOException {
        // PERFORM UNTIL WS-SaleFile-EOF
        while (!wsSaleFileEof) {
            // Set up for the state-level control break
            prevStateName = salesRecord.stateName();
            prnStateName = salesRecord.stateName(); // For printing on the first line of the group
            stateTotal = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

            // PERFORM 2100-SumSalesForState UNTIL StateName NOT = PrevStateName OR WS-SaleFile-EOF
            while (!wsSaleFileEof && salesRecord.stateName().equals(prevStateName)) {
                perform2100SumSalesForState();
            }

            // End of state group, print total
            String stateTotalLine = String.format("%-40s%15s", STATE_TOTAL_LITERAL, STATE_TOTAL_FORMAT.format(stateTotal));
            salesReportWriter.write(stateTotalLine);
            salesReportWriter.newLine();
        }
    }

    /**
     * COBOL Paragraph: 2100-SumSalesForState
     */
    private void perform2100SumSalesForState() throws IOException {
        // MOVE SPACES TO Printline; WRITE PrintLine AFTER ADVANCING 1 LINE
        salesReportWriter.newLine(); // Blank line for spacing

        // Set up for the branch-level control break
        prevBranchId = salesRecord.branchId();
        prnBranchId = salesRecord.branchId(); // For printing on the first line of the group
        branchTotal = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

        // PERFORM 2200-SumSalesForBranch UNTIL BranchId NOT = PrevBranchId OR StateName NOT = PrevStateName OR WS-SaleFile-EOF
        while (!wsSaleFileEof && salesRecord.stateName().equals(prevStateName) && salesRecord.branchId().equals(prevBranchId)) {
            perform2200SumSalesForBranch();
        }

        // End of branch group, print total
        String branchTotalLine = String.format("%-43s%12s", BRANCH_TOTAL_LITERAL, BRANCH_TOTAL_FORMAT.format(branchTotal));
        salesReportWriter.write(branchTotalLine);
        salesReportWriter.newLine();
    }

    /**
     * COBOL Paragraph: 2200-SumSalesForBranch
     */
    private void perform2200SumSalesForBranch() throws IOException {
        // Set up for the salesperson-level control break
        prevSalespersonId = salesRecord.salesPersonId();
        prnSalespersonId = salesRecord.salesPersonId();
        salespersonTotal = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

        // PERFORM 2300-SumSalespersonSales UNTIL SalespersonId NOT = PrevSalespersonId OR ...
        while (!wsSaleFileEof && salesRecord.stateName().equals(prevStateName) &&
               salesRecord.branchId().equals(prevBranchId) &&
               salesRecord.salesPersonId().equals(prevSalespersonId)) {
            perform2300SumSalespersonSales();
        }

        // End of salesperson group, print detail line
        String formattedTotal = SP_TOTAL_FORMAT.format(salespersonTotal);
        // PIC BBX(5) -> "  " + value
        // PIC BBBBX(6) -> "    " + value
        // PIC BB$$,$$9.99 -> "  " + value
        String detailLine = String.format("%-14s  %-5s    %-6s  %11s",
                prnStateName, prnBranchId, prnSalespersonId, formattedTotal);
        salesReportWriter.write(detailLine);
        salesReportWriter.newLine();

        // SET SuppressBranchId TO TRUE, SET SuppressStateName TO TRUE
        // This is achieved by blanking out the print variables for the next iteration.
        prnBranchId = "";
        prnStateName = "";
    }

    /**
     * COBOL Paragraph: 2300-SumSalespersonSales
     */
    private void perform2300SumSalespersonSales() throws IOException {
        // ADD ValueOfSale TO SalespersonTotal, BranchTotal, StateTotal, FinalTotal
        BigDecimal saleValue = salesRecord.valueOfSale();
        salespersonTotal = salespersonTotal.add(saleValue);
        branchTotal = branchTotal.add(saleValue);
        stateTotal = stateTotal.add(saleValue);
        finalTotal = finalTotal.add(saleValue);

        // PERFORM 5000-Read-Sales-File
        perform5000ReadSalesFile();
    }

    /**
     * COBOL Paragraph: 3000-EOJ (End of Job)
     */
    private void perform3000Eoj() throws IOException {
        // MOVE FinalTotal TO PrnFinalTotal
        // WRITE PrintLine FROM FinalTotalLine AFTER ADVANCING 1 LINE
        String finalTotalLine = String.format("%-39s%16s", FINAL_TOTAL_LITERAL, FINAL_TOTAL_FORMAT.format(finalTotal));
        salesReportWriter.write(finalTotalLine);
        salesReportWriter.newLine();

        // CLOSE SalesFile, SalesReport is handled by try-with-resources in run()
    }

    /**
     * COBOL Paragraph: 5000-Read-Sales-File
     */
    private void perform5000ReadSalesFile() throws IOException {
        String line = salesFileReader.readLine();
        if (line == null) {
            // AT END SET WS-SaleFile-EOF TO TRUE
            wsSaleFileEof = true;
        } else {
            salesRecord = SalesRecord.fromString(line);
        }
    }

    /**
     * Entry point for the application.
     * @param args Command line arguments (not used).
     */
    public static void main(String[] args) {
        System.out.println("Starting COBOL program BDS1001 conversion...");
        // Create dummy input file for testing if it doesn't exist.
        createDummyInputFile();
        new Bds1001().run();
        System.out.println("Program finished. Check SALERPT.rpt for output.");
    }

    /**
     * Helper method to create a dummy input file for demonstration purposes.
     */
    private static void createDummyInputFile() {
        String fileName = "SALEFILE.dat";
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {
            // StateName(14), BranchId(5), SalesPersonId(6), ValueOfSale(6) -> 9(4)V99
            writer.write("California      LA001 S001A  015075"); writer.newLine();
            writer.write("California      LA001 S001A  007500"); writer.newLine();
            writer.write("California      LA001 S002B  120050"); writer.newLine();
            writer.write("California      SF002 S003C  050000"); writer.newLine();
            writer.write("California      SF002 S003C  030025"); writer.newLine();
            writer.write("California      SF002 S004D  250000"); writer.newLine();
            writer.write("Nevada          LV001 S101A  080000"); writer.newLine();
            writer.write("Nevada          LV001 S101A  020000"); writer.newLine();
            writer.write("Nevada          RE002 S201B  300000"); writer.newLine();
            writer.write("New York        NY001 S501X  550099"); writer.newLine();
            writer.write("New York        NY001 S502Y  005000"); writer.newLine();
        } catch (IOException e) {
            // File likely exists, which is fine.
        }
    }
}