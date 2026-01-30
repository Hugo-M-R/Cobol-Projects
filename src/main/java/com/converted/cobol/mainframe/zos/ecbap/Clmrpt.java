package com.converted.cobol.mainframe.zos.ecbap;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

/**
 * Converted from: CLMRPT
 * This program reads insurance claim records, validates them, calculates payment amounts,
 * and generates a formatted report.
 */
public class Clmrpt {

    //================================================================================
    // DATA DIVISION - FILE SECTION
    //================================================================================

    /**
     * Represents the record structure of the INSCLAIM file (from CLAIMREC copybook).
     * The structure is inferred from its usage in the PROCEDURE DIVISION.
     */
    private static class Claimrec {
        String insuredPolicyNo;      // PIC X(9)
        String insuredFirstName;     // PIC X(10)
        String insuredLastName;      // PIC X(15)
        String policyBenefitDateNum; // PIC 9(8) -> YYYYMMDD (Renewal Date)
        BigDecimal policyAmount;     // PIC 9(7)V99
        BigDecimal policyDeductiblePaid; // PIC 9(7)V99
        BigDecimal claimAmount;      // PIC 9(7)V99
        BigDecimal policyCoinsurance; // PIC V99
        char policyType;             // PIC X

        /**
         * Parses a fixed-length string line into a Claimrec object.
         * @param line The raw string from the input file.
         * @return A populated Claimrec object.
         */
        public static Claimrec parse(String line) {
            Claimrec rec = new Claimrec();
            int offset = 0;
            rec.insuredPolicyNo = line.substring(offset, offset + 9); offset += 9;
            rec.insuredFirstName = line.substring(offset, offset + 10); offset += 10;
            rec.insuredLastName = line.substring(offset, offset + 15); offset += 15;
            rec.policyBenefitDateNum = line.substring(offset, offset + 8); offset += 8;
            rec.policyAmount = new BigDecimal(line.substring(offset, offset + 9)).movePointLeft(2); offset += 9;
            rec.policyDeductiblePaid = new BigDecimal(line.substring(offset, offset + 9)).movePointLeft(2); offset += 9;
            rec.claimAmount = new BigDecimal(line.substring(offset, offset + 9)).movePointLeft(2); offset += 9;
            rec.policyCoinsurance = new BigDecimal(line.substring(offset, offset + 2)).movePointLeft(2); offset += 2;
            rec.policyType = line.charAt(offset);
            return rec;
        }
    }

    //================================================================================
    // DATA DIVISION - WORKING-STORAGE SECTION
    //================================================================================

    // WS-FILE-STATUS
    private String wsInsclaimStatus = "00";
    private String wsInsrptStatus = "00";
    private boolean wsInsclaimEof = false;

    // CURRENT-DATE-AND-TIME
    private LocalDate cdtFullDate;

    // WS-Counters
    private int wsInsclaimRecordCnt = 0;
    private long wsDaysDiff = 0;

    // R1-Counters
    private static final int R1_MAX_LINES = 60;
    private int r1LineCount = 0;
    private int r1LineAdvance = 0;
    private int r1PageCount = 0;
    private int r1LinesWritten = 0;

    // R1-Detail-Line (as a holder class for formatted values)
    private static class R1DetailLine {
        String r1PolicyType = "";
        String r1InsuredPolicyNo = "";
        String r1InsuredFirstName = "";
        String r1InsuredLastName = "";
        String r1PolicyBenefitDateNum = "";
        String r1PolicyDeductibleMet = "";
        String r1PolicyCopayAmount = "";
        String r1DeductibleAmount = "";
        String r1ClaimAmount = "";
        String r1ClaimAmountPaid = "";
    }
    private final R1DetailLine r1DetailLine = new R1DetailLine();

    // WS-Claim-Flags
    private boolean wsValidClaim; // 88 WS-Valid-Claim -> true, 88 WS-InValid-Claim -> false

    // WS-Claim-Counters
    private BigDecimal wsClaimDeductibleAmt = BigDecimal.ZERO;
    private BigDecimal wsClaimCoPayAmt = BigDecimal.ZERO;
    private BigDecimal wsClaimPaidAmt = BigDecimal.ZERO;
    private int wsClaimValidClaims = 0;
    private int wsClaimInvalidClaims = 0;

    // Input record holder
    private Claimrec claimrec;

    // File handlers and names
    private final String insclaimFilename;
    private final String insrptFilename;
    private BufferedReader insclaimReader;
    private BufferedWriter insrptWriter;

    // Formatting constants
    private static final DecimalFormat HDR_PAGE_COUNT_FORMAT = new DecimalFormat("##0");
    private static final DecimalFormat FOOTER_COUNT_FORMAT = new DecimalFormat("##0");
    private static final DecimalFormat CURRENCY_FORMAT_COPAY = new DecimalFormat("$#,##0.00");
    private static final DecimalFormat CURRENCY_FORMAT_DEDUCT = new DecimalFormat("$###0");
    private static final DecimalFormat CURRENCY_FORMAT_CLAIM = new DecimalFormat("$#,###,##0.00");
    private static final DateTimeFormatter DATE_YYYYMMDD_PARSER = DateTimeFormatter.ofPattern("yyyyMMdd");
    private static final DateTimeFormatter DATE_YYYY_MM_DD_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter DATE_YYYY_MM_DD_SLASH_FORMATTER = DateTimeFormatter.ofPattern("yyyy/MM/dd");

    /**
     * Constructor for Clmrpt.
     * @param insclaimFilename Input file name.
     * @param insrptFilename Output report file name.
     */
    public Clmrpt(String insclaimFilename, String insrptFilename) {
        this.insclaimFilename = insclaimFilename;
        this.insrptFilename = insrptFilename;
    }

    /**
     * Main execution logic, equivalent to the COBOL program's top-level procedure.
     */
    public void run() {
        try (
            BufferedReader reader = new BufferedReader(new FileReader(insclaimFilename));
            BufferedWriter writer = new BufferedWriter(new FileWriter(insrptFilename))
        ) {
            this.insclaimReader = reader;
            this.insrptWriter = writer;

            // Corresponds to 0000-Mainline
            beginJob();
            process();
            endJob();

        } catch (IOException e) {
            System.err.println("I/O Error: " + e.getMessage());
            // In COBOL, this would be a file status error check.
            wsInsclaimStatus = "30"; // Example of an I/O error status
            wsInsrptStatus = "30";
            e.printStackTrace();
        }
    }

    //================================================================================
    // PROCEDURE DIVISION
    //================================================================================

    /**
     * Corresponds to 1000-Begin-Job.
     * Initializes files, report headers, and performs the first read.
     */
    private void beginJob() throws IOException {
        // OPEN statements are handled by try-with-resources in run()
        setupR1();
        writeR1PageHeader();
        readInsclaim();
    }

    /**
     * Corresponds to 2000-Process.
     * Main processing loop that continues until the input file is exhausted.
     */
    private void process() throws IOException {
        // PERFORM 2100-Process-Claims UNTIL WS-INSClaim-EOF
        while (!wsInsclaimEof) {
            processClaims();
        }
    }

    /**
     * Corresponds to 2100-Process-Claims.
     * Processes a single claim record.
     */
    private void processClaims() throws IOException {
        // Set WS-Valid-Claim to TRUE
        wsValidClaim = true;
        determineClaimPayment();

        if (wsValidClaim) {
            wsClaimValidClaims++;
            moveFixedFields();

            r1LineAdvance = 1;
            writeR1();
        } else {
            wsClaimInvalidClaims++;
        }

        readInsclaim();
    }

    /**
     * Corresponds to 2110-Determine-Claim-Payment.
     * Orchestrates the validation checks for a claim.
     */
    private void determineClaimPayment() {
        checkBenefitDate();
        if (wsValidClaim) {
            checkDeductible();
        }
    }

    /**
     * Corresponds to 2111-Check-Benefit-Date.
     * Validates if the policy renewal date has passed.
     */
    private void checkBenefitDate() {
        LocalDate policyDate = LocalDate.parse(claimrec.policyBenefitDateNum, DATE_YYYYMMDD_PARSER);
        
        // COMPUTE WS-Days-Diff = FUNCTION INTEGER-OF-DATE(...) - FUNCTION INTEGER-OF-DATE(...)
        wsDaysDiff = ChronoUnit.DAYS.between(cdtFullDate, policyDate);

        // IF WS-Days-Diff < ZERO (i.e., policy renewal date is in the past)
        if (wsDaysDiff < 0) {
            // SET WS-InValid-Claim TO TRUE
            wsValidClaim = false;
            System.out.println("** Invalid Claim **");
            System.out.println("Policy Not in Effect.");
            System.out.println("Policy Number: " + claimrec.insuredPolicyNo);
            System.out.println();
        } else {
            // MOVE Policy-Benefit-Date-Num TO R1-Policy-Benefit-Date-Num
            r1DetailLine.r1PolicyBenefitDateNum = policyDate.format(DATE_YYYY_MM_DD_SLASH_FORMATTER);
        }
    }

    /**
     * Corresponds to 2112-Check-Deductible.
     * Calculates deductible, co-pay, and final paid amount.
     */
    private void checkDeductible() {
        // COMPUTE WS-Claim-Deductible-Amt ROUNDED = Policy-Amount * .002
        wsClaimDeductibleAmt = claimrec.policyAmount.multiply(new BigDecimal("0.002"))
            .setScale(2, RoundingMode.HALF_UP);

        if (claimrec.policyDeductiblePaid.compareTo(wsClaimDeductibleAmt) > 0) {
            wsClaimDeductibleAmt = BigDecimal.ZERO;
        } else {
            if (claimrec.policyDeductiblePaid.compareTo(BigDecimal.ZERO) > 0) {
                // SUBTRACT Policy-Deductible-Paid FROM WS-Claim-Deductible-Amt
                wsClaimDeductibleAmt = wsClaimDeductibleAmt.subtract(claimrec.policyDeductiblePaid);
            }
        }

        // COMPUTE WS-Claim-CoPay-Amt ROUNDED = Claim-Amount * Policy-Coinsurance
        wsClaimCoPayAmt = claimrec.claimAmount.multiply(claimrec.policyCoinsurance)
            .setScale(2, RoundingMode.HALF_UP);

        // COMPUTE WS-Claim-Paid-Amt = Claim-Amount - WS-Claim-Deductible-Amt - WS-Claim-CoPay-Amt
        wsClaimPaidAmt = claimrec.claimAmount.subtract(wsClaimDeductibleAmt).subtract(wsClaimCoPayAmt);

        if (wsClaimPaidAmt.compareTo(claimrec.policyAmount) > 0) {
            // SET WS-InValid-Claim TO TRUE
            wsValidClaim = false;
            System.out.println("** Invalid Claim **");
            System.out.println("Claim exceeds Policy Amount.");
            System.out.println("Policy Number: " + claimrec.insuredPolicyNo);
            System.out.println();
        } else {
            if (wsClaimDeductibleAmt.compareTo(BigDecimal.ZERO) > 0) {
                r1DetailLine.r1PolicyDeductibleMet = "N";
            } else {
                r1DetailLine.r1PolicyDeductibleMet = "Y";
            }
            r1DetailLine.r1DeductibleAmount = formatDeductible(wsClaimDeductibleAmt);
            r1DetailLine.r1PolicyCopayAmount = formatCopay(wsClaimCoPayAmt);
            r1DetailLine.r1ClaimAmountPaid = formatClaimAmount(wsClaimPaidAmt);
        }
    }

    /**
     * Corresponds to 2120-Move-Fixed-Fields.
     * Moves data from the input record to the report detail line structure.
     */
    private void moveFixedFields() {
        // STRING Insured-Policy-No(...) INTO R1-Insured-Policy-No
        r1DetailLine.r1InsuredPolicyNo = String.format("%s-%s-%s",
            claimrec.insuredPolicyNo.substring(0, 1),
            claimrec.insuredPolicyNo.substring(1, 4),
            claimrec.insuredPolicyNo.substring(4, 7)); // Note: COBOL was (5:3), 1-based. Java is 0-based.

        r1DetailLine.r1InsuredLastName = claimrec.insuredLastName;
        r1DetailLine.r1InsuredFirstName = claimrec.insuredFirstName;

        // EVALUATE TRUE
        switch (claimrec.policyType) {
            case 'P': // WHEN PRIVATE
                r1DetailLine.r1PolicyType = "Employer-Private";
                break;
            case 'M': // WHEN MEDICARE
                r1DetailLine.r1PolicyType = "Standard Medicare";
                break;
            case 'A': // WHEN AFFORDABLE-CARE
                r1DetailLine.r1PolicyType = "Affordable Care Act";
                break;
            default:
                r1DetailLine.r1PolicyType = "Unknown Policy Type";
                break;
        }
        r1DetailLine.r1ClaimAmount = formatClaimAmount(claimrec.claimAmount);
    }

    /**
     * Corresponds to 3000-End-Job.
     * Writes the report footer and closes files.
     */
    private void endJob() throws IOException {
        writeR1Footer();
        // CLOSE statements are handled by try-with-resources in run()
    }

    /**
     * Corresponds to 5100-Read-INSClaim.
     * Reads a single record from the input file.
     */
    private void readInsclaim() throws IOException {
        String line = insclaimReader.readLine();
        if (line == null) {
            // AT END SET WS-INSClaim-EOF TO TRUE
            wsInsclaimEof = true;
            wsInsclaimStatus = "10";
        } else {
            // IF WS-INSClaim-Good
            wsInsclaimStatus = "00";
            claimrec = Claimrec.parse(line);
            wsInsclaimRecordCnt++;
        }
        // Error handling for read failure is managed by the IOException catch block in run()
    }

    /**
     * Corresponds to 6100-Write-R1.
     * Manages page breaks before writing a detail line.
     */
    private void writeR1() throws IOException {
        if (r1LineCount + r1LineAdvance > R1_MAX_LINES) {
            writeR1PageHeader();
        }
        writeR1Detail();
    }

    /**
     * Corresponds to 6101-Setup-R1.
     * Gets the current date for the report header.
     */
    private void setupR1() {
        // MOVE FUNCTION CURRENT-DATE TO CURRENT-DATE-AND-TIME
        cdtFullDate = LocalDate.now();
    }

    /**
     * Corresponds to 6110-Write-R1-Page-Header.
     * Writes the multi-line page header to the report file.
     */
    private void writeR1PageHeader() throws IOException {
        r1PageCount++;
        
        // WRITE Print-Line FROM R1-Page-Header AFTER ADVANCING PAGE
        if (r1PageCount > 1) {
            insrptWriter.write("\f"); // Form feed for new page
        }
        insrptWriter.write(buildR1PageHeader());
        insrptWriter.newLine();

        // WRITE Print-Line FROM R1-Page-Header2 AFTER ADVANCING 1
        insrptWriter.write(buildR1PageHeader2());
        insrptWriter.newLine();

        // WRITE Print-Line FROM R1-Column-Header1 AFTER ADVANCING 2
        insrptWriter.newLine();
        insrptWriter.write(buildR1ColumnHeader1());
        insrptWriter.newLine();

        // WRITE Print-Line FROM R1-Column-Header2 AFTER ADVANCING 1
        insrptWriter.write(buildR1ColumnHeader2());
        insrptWriter.newLine();

        // WRITE Print-Line FROM R1-Column-Header3 AFTER ADVANCING 1
        insrptWriter.write(buildR1ColumnHeader3());
        insrptWriter.newLine();

        r1LineCount = 6; // Header lines written
    }

    /**
     * Corresponds to 6120-Write-R1-Detail.
     * Writes a formatted detail line to the report.
     */
    private void writeR1Detail() throws IOException {
        // WRITE Print-Line AFTER ADVANCING R1-Line-Advance LINES
        for (int i = 1; i < r1LineAdvance; i++) {
            insrptWriter.newLine();
        }
        insrptWriter.write(buildR1DetailLine());
        insrptWriter.newLine();

        r1LineCount += r1LineAdvance;
        r1LinesWritten++;
    }

    /**
     * Corresponds to 6130-Write-R1-Footer.
     * Writes the summary footer to the report.
     */
    private void writeR1Footer() throws IOException {
        if (r1LineCount + 4 > R1_MAX_LINES) {
            writeR1PageHeader();
        }

        // AFTER ADVANCING 2 LINES
        insrptWriter.newLine();
        insrptWriter.write(buildR1Footer1());
        insrptWriter.newLine();

        // AFTER ADVANCING 1 LINES
        insrptWriter.write(buildR1Footer2());
        insrptWriter.newLine();

        // AFTER ADVANCING 1 LINES
        insrptWriter.write(buildR1Footer3());
        insrptWriter.newLine();

        displayEojMessages();
    }

    /**
     * Corresponds to 6140-Display-EOJ-Messages.
     * Displays the end-of-job message to the console.
     */
    private void displayEojMessages() {
        System.out.println("*** Program CLMRPT - End of Run ***");
    }

    //================================================================================
    // Helper methods for formatting report lines
    //================================================================================

    private String buildR1PageHeader() {
        String dateStr = cdtFullDate.format(DATE_YYYY_MM_DD_FORMATTER);
        String pageStr = HDR_PAGE_COUNT_FORMAT.format(r1PageCount);
        return String.format("Date: %-10s %21s %-34s %49s Page: %3s",
            dateStr, "", "    Group Claims Daily Totals     ", "", pageStr);
    }

    private String buildR1PageHeader2() {
        return "All policies STD deductible: .002%";
    }

    private String buildR1ColumnHeader1() {
        return "                         Policy   First      Last               Renew     Deduc     Co-Pay  Deduc        Claim         Claim";
    }

    private String buildR1ColumnHeader2() {
        return "Policy Type               Number   Name       Name               Date      Met       Amount  Amount       Amount        Paid";
    }

    private String buildR1ColumnHeader3() {
        return "----------------------- ---------- ---------- --------------- ---------- ----- ----------- ------ --------------- ---------------";
    }

    private String buildR1DetailLine() {
        return String.format("%-23s %-10s %-10s %-15s %-10s   %-1s     %-11s %-6s    %-15s %-15s",
            r1DetailLine.r1PolicyType,
            r1DetailLine.r1InsuredPolicyNo,
            r1DetailLine.r1InsuredFirstName,
            r1DetailLine.r1InsuredLastName,
            r1DetailLine.r1PolicyBenefitDateNum,
            r1DetailLine.r1PolicyDeductibleMet,
            r1DetailLine.r1PolicyCopayAmount,
            r1DetailLine.r1DeductibleAmount,
            r1DetailLine.r1ClaimAmount,
            r1DetailLine.r1ClaimAmountPaid);
    }

    private String buildR1Footer1() {
        return String.format(" Number of Input Records Read:  %3s", FOOTER_COUNT_FORMAT.format(wsInsclaimRecordCnt));
    }

    private String buildR1Footer2() {
        return String.format("        Number of Claims Paid:  %3s", FOOTER_COUNT_FORMAT.format(wsClaimValidClaims));
    }

    private String buildR1Footer3() {
        return String.format("    Number of Claims Not Paid:  %3s", FOOTER_COUNT_FORMAT.format(wsClaimInvalidClaims));
    }

    //================================================================================
    // Helper methods for PIC edit formatting
    //================================================================================

    private String formatCopay(BigDecimal value) {
        return CURRENCY_FORMAT_COPAY.format(value);
    }

    private String formatDeductible(BigDecimal value) {
        return CURRENCY_FORMAT_DEDUCT.format(value);
    }

    private String formatClaimAmount(BigDecimal value) {
        return CURRENCY_FORMAT_CLAIM.format(value);
    }

    //================================================================================
    // Main Entry Point
    //================================================================================

    /**
     * The main method that serves as the entry point for the Java application.
     * @param args Command-line arguments. Expects [inputFile] [outputFile].
     */
    public static void main(String[] args) {
        // Use default filenames from COBOL comments if no args provided
        String insclaimFile = args.length > 0 ? args[0] : "insclaim.dat.txt";
        String insrptFile = args.length > 1 ? args[1] : "insclaim-report.rpt";
        
        System.out.println("Starting CLMRPT conversion...");
        System.out.println("Input file: " + insclaimFile);
        System.out.println("Output file: " + insrptFile);
        
        new Clmrpt(insclaimFile, insrptFile).run();
    }
}