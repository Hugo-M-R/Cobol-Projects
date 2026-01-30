package com.converted.cobol;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileNotFoundException;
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
 * Convertido de: CLMRPT
 * REMARKS: This program reads an insurance claim file and generates a daily totals report.
 */
public class Clmrpt {

    //<editor-fold desc="Data Structures from DATA DIVISION">

    /**
     * Represents the record structure from FD INSCLAIM (CLAIMREC.cpy).
     */
    private static class Claimrec {
        String insuredPolicyNo;      // PIC X(9)
        String insuredLastName;      // PIC X(15)
        String insuredFirstName;     // PIC X(10)
        char policyType;             // PIC X(1)
        int policyBenefitDateNum;    // PIC 9(8) as YYYYMMDD
        BigDecimal policyAmount;     // PIC S9(7)V99
        BigDecimal policyDeductiblePaid; // PIC S9(7)V99
        BigDecimal policyCoinsurance;    // PIC V99
        BigDecimal claimAmount;      // PIC S9(7)V99

        // 88 level conditions from COBOL
        boolean isPrivate() { return policyType == 'P'; }
        boolean isMedicare() { return policyType == 'M'; }
        boolean isAffordableCare() { return policyType == 'A'; }
    }

    /**
     * Represents the R1-Detail-Line structure from WORKING-STORAGE.
     */
    private static class R1DetailLine {
        String r1PolicyType = "";
        String r1InsuredPolicyNo = "";
        String r1InsuredFirstName = "";
        String r1InsuredLastName = "";
        String r1PolicyBenefitDateNum = "";
        char r1PolicyDeductibleMet = ' ';
        BigDecimal r1PolicyCopayAmount = BigDecimal.ZERO;
        BigDecimal r1DeductibleAmount = BigDecimal.ZERO;
        BigDecimal r1ClaimAmount = BigDecimal.ZERO;
        BigDecimal r1ClaimAmountPaid = BigDecimal.ZERO;
    }
    //</editor-fold>

    //<editor-fold desc="Working Storage Variables">

    // WS-FILE-STATUS
    private String wsInsclaimStatus = "00";
    private String wsInsrptStatus = "00";
    private boolean wsInsclaimEof = false;

    // CURRENT-DATE-AND-TIME
    private LocalDate currentDate;

    // WS-Counters
    private int wsInsclaimRecordCnt = 0;
    private long wsDaysDiff = 0;

    // R1-Counters
    private static final int R1_MAX_LINES = 60;
    private int r1LineCount = 0;
    private int r1LineAdvance = 0;
    private int r1PageCount = 0;

    // WS-Claim-Flags (replaces 88 levels)
    private boolean isValidClaim;

    // WS-Claim-Counters
    private BigDecimal wsClaimDeductibleAmt = BigDecimal.ZERO;
    private BigDecimal wsClaimCoPayAmt = BigDecimal.ZERO;
    private BigDecimal wsClaimPaidAmt = BigDecimal.ZERO;
    private int wsClaimValidClaims = 0;
    private int wsClaimInvalidClaims = 0;

    // File record holders
    private final Claimrec claimrec = new Claimrec();
    private final R1DetailLine r1DetailLine = new R1DetailLine();

    // File handlers
    private final String insclaimPath;
    private final String insrptPath;
    private BufferedWriter insrptWriter;
    //</editor-fold>

    /**
     * Constructor for the Clmrpt class.
     * @param insclaimPath Path to the input file (INSCLAIM).
     * @param insrptPath Path to the output report file (INSRPT).
     */
    public Clmrpt(String insclaimPath, String insrptPath) {
        this.insclaimPath = insclaimPath;
        this.insrptPath = insrptPath;
    }

    /**
     * Main entry point for the application logic.
     * Corresponds to the main procedure in COBOL.
     */
    public void run() {
        try (BufferedReader insclaimReader = new BufferedReader(new FileReader(insclaimPath))) {
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(insrptPath))) {
                this.insrptWriter = writer;
                
                // PERFORM 1000-Begin-Job
                beginJob(insclaimReader);
                // PERFORM 2000-Process
                processRecords(insclaimReader);
                // PERFORM 3000-End-Job
                endJob();

            } catch (IOException e) {
                wsInsrptStatus = "30"; // I/O Error
                System.err.println("Error writing to report file: " + insrptPath);
                e.printStackTrace();
            }
        } catch (FileNotFoundException e) {
            wsInsclaimStatus = "35"; // File not found
            System.err.println("Input file not found: " + insclaimPath);
        } catch (IOException e) {
            wsInsclaimStatus = "30"; // I/O Error
            System.err.println("Error reading input file: " + insclaimPath);
            e.printStackTrace();
        } catch (RuntimeException e) {
            // Catches fatal errors like the one from readInsclaim to mimic GOBACK
            System.err.println("Processing halted due to a fatal error: " + e.getMessage());
        }
        // GOBACK is implicit by method return
    }

    /**
     * Corresponds to COBOL paragraph 1000-Begin-Job.
     * Initializes files and writes the initial report header.
     */
    private void beginJob(BufferedReader insclaimReader) throws IOException {
        // OPEN INPUT/OUTPUT is handled by try-with-resources in run()
        setupR1();
        writeR1PageHeader();
        readInsclaim(insclaimReader);
    }

    /**
     * Corresponds to COBOL paragraph 2000-Process.
     * Main processing loop for the input file.
     */
    private void processRecords(BufferedReader insclaimReader) throws IOException {
        // PERFORM 2100-Process-Claims UNTIL WS-INSClaim-EOF
        while (!wsInsclaimEof) {
            processClaims(insclaimReader);
        }
    }

    /**
     * Corresponds to COBOL paragraph 3000-End-Job.
     * Writes the report footer and closes files.
     */
    private void endJob() throws IOException {
        writeR1Footer();
        // CLOSE INSCLAIM/INSRPT is handled by try-with-resources in run()
    }

    /**
     * Corresponds to COBOL paragraph 2100-Process-Claims.
     * Processes a single claim record.
     */
    private void processClaims(BufferedReader insclaimReader) throws IOException {
        // Set WS-Valid-Claim to TRUE
        isValidClaim = true;
        
        determineClaimPayment();
        
        if (isValidClaim) {
            wsClaimValidClaims++;
            moveFixedFields();
            
            r1LineAdvance = 1;
            writeR1();
        } else {
            wsClaimInvalidClaims++;
        }
        
        readInsclaim(insclaimReader);
    }

    /**
     * Corresponds to COBOL paragraph 2110-Determine-Claim-Payment.
     * Orchestrates claim validation logic.
     */
    private void determineClaimPayment() {
        checkBenefitDate();
        if (isValidClaim) {
            checkDeductible();
        }
    }

    /**
     * Corresponds to COBOL paragraph 2111-Check-Benefit-Date.
     * Validates if the policy is in effect.
     */
    private void checkBenefitDate() {
        try {
            LocalDate benefitDate = LocalDate.parse(String.format("%08d", claimrec.policyBenefitDateNum), DateTimeFormatter.ofPattern("yyyyMMdd"));
            // COMPUTE WS-Days-Diff
            wsDaysDiff = ChronoUnit.DAYS.between(currentDate, benefitDate);

            if (wsDaysDiff < 0) {
                isValidClaim = false;
                System.out.println("** Invalid Claim **");
                System.out.println("Policy Not in Effect.");
                System.out.println("Policy Number: " + claimrec.insuredPolicyNo);
                System.out.println();
            } else {
                r1DetailLine.r1PolicyBenefitDateNum = benefitDate.format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
            }
        } catch (Exception e) {
            isValidClaim = false;
            System.out.println("** Invalid Claim **");
            System.out.println("Invalid Benefit Date Format for policy: " + claimrec.insuredPolicyNo);
            System.out.println();
        }
    }

    /**
     * Corresponds to COBOL paragraph 2112-Check-Deductible.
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
                wsClaimDeductibleAmt = wsClaimDeductibleAmt.subtract(claimrec.policyDeductiblePaid);
            }
        }

        // COMPUTE WS-Claim-CoPay-Amt ROUNDED = Claim-Amount * Policy-Coinsurance
        wsClaimCoPayAmt = claimrec.claimAmount.multiply(claimrec.policyCoinsurance)
                                .setScale(2, RoundingMode.HALF_UP);

        // COMPUTE WS-Claim-Paid-Amt
        wsClaimPaidAmt = claimrec.claimAmount.subtract(wsClaimDeductibleAmt).subtract(wsClaimCoPayAmt);

        if (wsClaimPaidAmt.compareTo(claimrec.policyAmount) > 0) {
            isValidClaim = false;
            System.out.println("** Invalid Claim **");
            System.out.println("Claim exceeds Policy Amount.");
            System.out.println("Policy Number: " + claimrec.insuredPolicyNo);
            System.out.println();
        } else {
            r1DetailLine.r1PolicyDeductibleMet = (wsClaimDeductibleAmt.compareTo(BigDecimal.ZERO) > 0) ? 'N' : 'Y';
            r1DetailLine.r1DeductibleAmount = wsClaimDeductibleAmt;
            r1DetailLine.r1PolicyCopayAmount = wsClaimCoPayAmt;
            r1DetailLine.r1ClaimAmountPaid = wsClaimPaidAmt;
        }
    }

    /**
     * Corresponds to COBOL paragraph 2120-Move-Fixed-Fields.
     * Moves data from the input record to the report detail line structure.
     */
    private void moveFixedFields() {
        // STRING Insured-Policy-No...
        String p = claimrec.insuredPolicyNo;
        r1DetailLine.r1InsuredPolicyNo = String.format("%s-%s-%s", p.substring(0, 1), p.substring(1, 4), p.substring(4, 7));

        r1DetailLine.r1InsuredLastName = claimrec.insuredLastName;
        r1DetailLine.r1InsuredFirstName = claimrec.insuredFirstName;

        // EVALUATE TRUE
        if (claimrec.isPrivate()) {
            r1DetailLine.r1PolicyType = "Employer-Private";
        } else if (claimrec.isMedicare()) {
            r1DetailLine.r1PolicyType = "Standard Medicare";
        } else if (claimrec.isAffordableCare()) {
            r1DetailLine.r1PolicyType = "Affordable Care Act";
        } else {
            r1DetailLine.r1PolicyType = "Unknown Policy Type";
        }
        
        r1DetailLine.r1ClaimAmount = claimrec.claimAmount;
    }

    /**
     * Corresponds to COBOL paragraph 5100-Read-INSClaim.
     * Reads and parses a single record from the input file.
     */
    private void readInsclaim(BufferedReader reader) throws IOException {
        String line = reader.readLine();
        if (line == null) {
            wsInsclaimEof = true;
            wsInsclaimStatus = "10"; // AT END
            return;
        }
        
        wsInsclaimStatus = "00";
        wsInsclaimRecordCnt++;
        
        try {
            // Assumed fixed-width layout for CLAIMREC
            claimrec.insuredPolicyNo = line.substring(0, 9).trim();
            claimrec.insuredLastName = line.substring(9, 24).trim();
            claimrec.insuredFirstName = line.substring(24, 34).trim();
            claimrec.policyType = line.charAt(34);
            claimrec.policyBenefitDateNum = Integer.parseInt(line.substring(35, 43));
            claimrec.policyAmount = parseCobolDecimal(line.substring(43, 52), 2);
            claimrec.policyDeductiblePaid = parseCobolDecimal(line.substring(52, 61), 2);
            claimrec.policyCoinsurance = parseCobolDecimal(line.substring(61, 63), 2);
            claimrec.claimAmount = parseCobolDecimal(line.substring(63, 72), 2);
        } catch (Exception e) {
            // Mimics GOBACK on a fatal read/parse error
            System.err.println("** ERROR **: 5100-Read-INSClaim");
            System.err.println("Read/Parse INSCLAIM Failed for record: " + wsInsclaimRecordCnt);
            System.err.println("File Status: 99 (Parse Error)");
            throw new RuntimeException("Fatal error parsing INSCLAIM file.", e);
        }
    }

    /**
     * Corresponds to COBOL paragraph 6100-Write-R1.
     * Handles page breaks before writing a detail line.
     */
    private void writeR1() throws IOException {
        if (r1LineCount + r1LineAdvance > R1_MAX_LINES) {
            writeR1PageHeader();
        }
        writeR1Detail();
    }

    /**
     * Corresponds to COBOL paragraph 6101-Setup-R1.
     * Gets the current date for the report header.
     */
    private void setupR1() {
        currentDate = LocalDate.now();
    }

    /**
     * Corresponds to COBOL paragraph 6110-Write-R1-Page-Header.
     * Writes the multi-line page header to the report.
     */
    private void writeR1PageHeader() throws IOException {
        r1PageCount++;
        
        String hdrDate = currentDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        String pageHeader1 = String.format("Date: %-10s %21s %-34s %49s Page: %s",
            hdrDate, "", "    Group Claims Daily Totals     ", "", formatPageCount(r1PageCount));
        
        // AFTER ADVANCING PAGE
        insrptWriter.write("\f" + pageHeader1);
        insrptWriter.newLine();

        // AFTER ADVANCING 1
        insrptWriter.write("All policies STD deductible: .002%");
        insrptWriter.newLine();

        // AFTER ADVANCING 2
        insrptWriter.newLine();
        insrptWriter.write("                         Policy   First      Last               Renew    Deduc   Co-Pay  Deduc            Claim               Claim");
        insrptWriter.newLine();

        // AFTER ADVANCING 1
        insrptWriter.write("Policy Type               Number   Name       Name               Date     Met    Amount   Amount            Amount              Paid");
        insrptWriter.newLine();

        // AFTER ADVANCING 1
        insrptWriter.write("----------------------- ---------- ---------- --------------- ---------- ----- ----------- ------ --------------- ---------------");
        insrptWriter.newLine();

        r1LineCount = 6;
    }

    /**
     * Corresponds to COBOL paragraph 6120-Write-R1-Detail.
     * Formats and writes a single detail line to the report.
     */
    private void writeR1Detail() throws IOException {
        String detailLine = String.format("%-23s %-9s  %-10s %-15s %-10s   %c   %s  %s    %s   %s",
            r1DetailLine.r1PolicyType,
            r1DetailLine.r1InsuredPolicyNo,
            r1DetailLine.r1InsuredFirstName,
            r1DetailLine.r1InsuredLastName,
            r1DetailLine.r1PolicyBenefitDateNum,
            r1DetailLine.r1PolicyDeductibleMet,
            formatPolicyCopay(r1DetailLine.r1PolicyCopayAmount),
            formatDeductibleAmount(r1DetailLine.r1DeductibleAmount),
            formatClaimAmount(r1DetailLine.r1ClaimAmount),
            formatClaimAmount(r1DetailLine.r1ClaimAmountPaid)
        );
        
        // AFTER ADVANCING R1-Line-Advance LINES
        for (int i = 0; i < r1LineAdvance - 1; i++) {
            insrptWriter.newLine();
        }
        insrptWriter.write(detailLine.substring(0, Math.min(detailLine.length(), 131)));
        insrptWriter.newLine();
        
        r1LineCount += r1LineAdvance;
    }

    /**
     * Corresponds to COBOL paragraph 6130-Write-R1-Footer.
     * Writes the final summary lines to the report.
     */
    private void writeR1Footer() throws IOException {
        if (r1LineCount + 4 > R1_MAX_LINES) {
            writeR1PageHeader();
        }
        
        // AFTER ADVANCING 2 LINES
        insrptWriter.newLine();
        insrptWriter.write(String.format(" Number of Input Records Read:  %s", formatInteger(wsInsclaimRecordCnt)));
        insrptWriter.newLine();

        // AFTER ADVANCING 1 LINES
        insrptWriter.write(String.format("        Number of Claims Paid:  %s", formatInteger(wsClaimValidClaims)));
        insrptWriter.newLine();

        // AFTER ADVANCING 1 LINES
        insrptWriter.write(String.format("    Number of Claims Not Paid:  %s", formatInteger(wsClaimInvalidClaims)));
        insrptWriter.newLine();
        
        displayEojMessages();
    }

    /**
     * Corresponds to COBOL paragraph 6140-Display-EOJ-Messages.
     * Displays the end-of-job message to the console.
     */
    private void displayEojMessages() {
        System.out.println("*** Program CLMRPT - End of Run ***");
    }

    //<editor-fold desc="Utility and Formatting Methods">

    /**
     * Parses a COBOL-style numeric string (e.g., "0012345") into a BigDecimal.
     * @param s The numeric string.
     * @param precision The number of decimal places.
     * @return The corresponding BigDecimal.
     */
    private BigDecimal parseCobolDecimal(String s, int precision) {
        s = s.trim();
        if (s.isEmpty()) {
            return BigDecimal.ZERO;
        }
        StringBuilder sb = new StringBuilder(s);
        if (s.length() <= precision) {
            sb.insert(0, "0".repeat(precision - s.length() + 1));
        }
        sb.insert(sb.length() - precision, '.');
        return new BigDecimal(sb.toString());
    }

    private String formatPolicyCopay(BigDecimal value) { // PIC $$$$,$$9.99
        return String.format("%12s", new DecimalFormat("$#,##0.00").format(value));
    }

    private String formatDeductibleAmount(BigDecimal value) { // PIC $$$$
        return String.format("%5s", new DecimalFormat("$###0").format(value.intValue()));
    }

    private String formatClaimAmount(BigDecimal value) { // PIC $$,$$$,$$9.99
        return String.format("%15s", new DecimalFormat("$#,##0.00").format(value));
    }

    private String formatInteger(int value) { // PIC ZZ9
        return String.format("%3s", new DecimalFormat("##0").format(value));
    }
    
    private String formatPageCount(int value) { // PIC ZZ9
        return String.format("%3s", new DecimalFormat("##0").format(value));
    }
    //</editor-fold>

    /**
     * Ponto de entrada.
     * @param args Command line arguments: [0] = input file path, [1] = output file path.
     */
    public static void main(String[] args) {
        System.out.println("Starting CLMRPT Java conversion...");
        String insclaimPath = args.length > 0 ? args[0] : "insclaim.dat.txt";
        String insrptPath = args.length > 1 ? args[1] : "insclaim-report.rpt";
        
        System.out.println("Input file: " + insclaimPath);
        System.out.println("Output report: " + insrptPath);
        
        new Clmrpt(insclaimPath, insrptPath).run();
    }
}