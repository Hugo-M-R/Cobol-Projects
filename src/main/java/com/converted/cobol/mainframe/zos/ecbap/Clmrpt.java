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
import java.util.Objects;

/**
 * Convertido de: CLMRPT
 * REMARKS: This program reads an insurance claim file and generates a daily totals report.
 */
public class Clmrpt {

    //<editor-fold desc="File and IO Constants">
    // COBOL: SELECT INSCLAIM ASSIGN TO DA-S-INSCLAIM
    private static final String INSCLAIM_FILE = "insclaim.dat.txt";
    // COBOL: SELECT INSRPT ASSIGN TO DA-S-INSRPT
    private static final String INSRPT_FILE = "insclaim-report.rpt";
    //</editor-fold>

    //<editor-fold desc="File Status">
    // COBOL: FILE STATUS IS WS-INSClaim-Status
    private String wsInsclaimStatus;
    // COBOL: FILE STATUS IS WS-INSRpt-Status
    private String wsInsrptStatus;
    //</editor-fold>

    //<editor-fold desc="Data Structures & Records">

    /**
     * Represents the layout of the input file INSCLAIM.
     * COBOL: FD INSCLAIM ... COPY CLAIMREC.
     * NOTE: The structure is inferred from its usage in the PROCEDURE DIVISION.
     */
    public record Claimrec(
        String policyType,              // PIC X(1)
        String insuredPolicyNo,         // PIC X(9)
        String insuredFirstName,        // PIC X(10)
        String insuredLastName,         // PIC X(15)
        String policyBenefitDateNum,    // PIC 9(8) YYYYMMDD
        BigDecimal policyDeductiblePaid,  // PIC S9(7)V99
        BigDecimal policyAmount,          // PIC S9(7)V99
        BigDecimal claimAmount,           // PIC S9(7)V99
        BigDecimal policyCoinsurance      // PIC V99
    ) {
        public static Claimrec parse(String line) {
            String policyType = line.substring(0, 1);
            String insuredPolicyNo = line.substring(1, 10);
            String insuredFirstName = line.substring(10, 20).trim();
            String insuredLastName = line.substring(20, 35).trim();
            String policyBenefitDateNum = line.substring(35, 43);
            BigDecimal policyDeductiblePaid = parseCobolNumberString(line.substring(43, 52), 2);
            BigDecimal policyAmount = parseCobolNumberString(line.substring(52, 61), 2);
            BigDecimal claimAmount = parseCobolNumberString(line.substring(61, 70), 2);
            BigDecimal policyCoinsurance = parseCobolNumberString(line.substring(70, 72), 2);
            return new Claimrec(policyType, insuredPolicyNo, insuredFirstName, insuredLastName, policyBenefitDateNum, policyDeductiblePaid, policyAmount, claimAmount, policyCoinsurance);
        }

        private static BigDecimal parseCobolNumberString(String s, int decimalPlaces) {
            s = s.trim();
            if (s.isEmpty()) {
                return BigDecimal.ZERO;
            }
            return new BigDecimal(s).movePointLeft(decimalPlaces);
        }

        // COBOL: 88 levels for policy type
        public boolean isPrivate() { return "P".equalsIgnoreCase(policyType); }
        public boolean isMedicare() { return "M".equalsIgnoreCase(policyType); }
        public boolean isAffordableCare() { return "A".equalsIgnoreCase(policyType); }
    }

    /**
     * Represents the report detail line structure.
     * COBOL: 01 R1-Detail-Line.
     */
    private static class R1DetailLine {
        String r1PolicyType;
        String r1InsuredPolicyNo;
        String r1InsuredFirstName;
        String r1InsuredLastName;
        String r1PolicyBenefitDateNum;
        char r1PolicyDeductibleMet;
        BigDecimal r1PolicyCopayAmount;
        BigDecimal r1DeductibleAmount;
        BigDecimal r1ClaimAmount;
        BigDecimal r1ClaimAmountPaid;
    }

    /**
     * Represents the date part of the report header.
     * COBOL: 12 R1-HDR-DATE.
     */
    private static class R1HdrDate {
        int r1HdrYy;
        int r1HdrMm;
        int r1HdrDd;
    }
    //</editor-fold>

    //<editor-fold desc="Working Storage Variables">
    // Current record being processed
    private Claimrec claimrec;

    // COBOL: 01 WS-Counters.
    private int wsInsclaimRecordCnt;
    private long wsDaysDiff;

    // COBOL: 01 R1-Counters.
    private final int r1MaxLines = 60;
    private int r1LineCount;
    private int r1LineAdvance;
    private int r1PageCount;
    private int r1LinesWritten;

    // COBOL: 01 WS-Claim-Flags.
    private boolean wsValidClaim; // 88 WS-Valid-Claim -> true, 88 WS-InValid-Claim -> false

    // COBOL: 01 WS-Claim-Counters.
    private BigDecimal wsClaimDeductibleAmt;
    private BigDecimal wsClaimCopayAmt;
    private BigDecimal wsClaimPaidAmt;
    private int wsClaimValidClaims;
    private int wsClaimInvalidClaims;

    // Report line data holders
    private final R1DetailLine r1DetailLine = new R1DetailLine();
    private final R1HdrDate r1HdrDate = new R1HdrDate();
    //</editor-fold>

    //<editor-fold desc="Formatting Constants">
    private static final DateTimeFormatter DATE_FORMAT_YYYYMMDD = DateTimeFormatter.BASIC_ISO_DATE;
    private static final DateTimeFormatter DATE_FORMAT_REPORT = DateTimeFormatter.ofPattern("yyyy/MM/dd");
    private static final DecimalFormat COPAY_FORMAT = new DecimalFormat("$#,##0.00");
    private static final DecimalFormat DEDUCTIBLE_FORMAT = new DecimalFormat("$###0");
    private static final DecimalFormat CLAIM_FORMAT = new DecimalFormat("$##,###,##0.00");
    //</editor-fold>

    /**
     * Main entry point for the application.
     * @param args Command line arguments (not used).
     */
    public static void main(String[] args) {
        try {
            new Clmrpt().run();
        } catch (IOException e) {
            System.err.println("Error during program execution: " + e.getMessage());
            e.printStackTrace(System.err);
            System.exit(1);
        }
    }

    /**
     * Executes the main logic of the COBOL program.
     * COBOL: PROCEDURE DIVISION. 0000-Mainline.
     */
    public void run() throws IOException {
        try (
            BufferedReader insclaimReader = new BufferedReader(new FileReader(INSCLAIM_FILE));
            BufferedWriter insrptWriter = new BufferedWriter(new FileWriter(INSRPT_FILE))
        ) {
            perform1000BeginJob(insclaimReader, insrptWriter);
            perform2000Process(insclaimReader, insrptWriter);
            perform3000EndJob(insrptWriter);
        }
        // COBOL: GOBACK.
    }

    /**
     * Initializes files, sets up the report, and performs the initial read.
     * COBOL: 1000-Begin-Job.
     */
    private void perform1000BeginJob(BufferedReader insclaimReader, BufferedWriter insrptWriter) throws IOException {
        // OPEN statements are handled by try-with-resources in run()
        perform6101SetupR1();
        perform6110WriteR1PageHeader(insrptWriter);
        perform5100ReadInsclaim(insclaimReader);
    }

    /**
     * Main processing loop that handles each claim record.
     * COBOL: 2000-Process.
     */
    private void perform2000Process(BufferedReader insclaimReader, BufferedWriter insrptWriter) throws IOException {
        // PERFORM 2100-Process-Claims UNTIL WS-INSClaim-EOF.
        while (claimrec != null) {
            perform2100ProcessClaims(insclaimReader, insrptWriter);
        }
    }

    /**
     * Processes a single claim record.
     * COBOL: 2100-Process-Claims.
     */
    private void perform2100ProcessClaims(BufferedReader insclaimReader, BufferedWriter insrptWriter) throws IOException {
        wsValidClaim = true; // Set WS-Valid-Claim to TRUE.
        perform2110DetermineClaimPayment();

        if (wsValidClaim) {
            wsClaimValidClaims++;
            perform2120MoveFixedFields();

            r1LineAdvance = 1;
            perform6100WriteR1(insrptWriter);
        } else {
            wsClaimInvalidClaims++;
        }

        perform5100ReadInsclaim(insclaimReader);
    }

    /**
     * Determines if a claim is valid and calculates payment amounts.
     * COBOL: 2110-Determine-Claim-Payment.
     */
    private void perform2110DetermineClaimPayment() {
        perform2111CheckBenefitDate();
        if (wsValidClaim) {
            perform2112CheckDeductible();
        }
    }

    /**
     * Checks if the policy is in effect based on the benefit date.
     * COBOL: 2111-Check-Benefit-Date.
     */
    private void perform2111CheckBenefitDate() {
        LocalDate policyDate = LocalDate.parse(claimrec.policyBenefitDateNum(), DATE_FORMAT_YYYYMMDD);
        LocalDate currentDate = LocalDate.now();

        // COMPUTE WS-Days-Diff = FUNCTION INTEGER-OF-DATE(...) - FUNCTION INTEGER-OF-DATE(...)
        wsDaysDiff = policyDate.toEpochDay() - currentDate.toEpochDay();

        if (wsDaysDiff < 0) {
            wsValidClaim = false; // SET WS-InValid-Claim TO TRUE
            System.out.println("** Invalid Claim **");
            System.out.println("Policy Not in Effect.");
            System.out.println("Policy Number: " + claimrec.insuredPolicyNo());
            System.out.println();
        } else {
            r1DetailLine.r1PolicyBenefitDateNum = policyDate.format(DATE_FORMAT_REPORT);
        }
    }

    /**
     * Calculates deductible, co-pay, and final paid amount for the claim.
     * COBOL: 2112-Check-Deductible.
     */
    private void perform2112CheckDeductible() {
        // COMPUTE WS-Claim-Deductible-Amt ROUNDED = Policy-Amount * .002
        wsClaimDeductibleAmt = claimrec.policyAmount()
            .multiply(new BigDecimal("0.002"))
            .setScale(2, RoundingMode.HALF_UP);

        if (claimrec.policyDeductiblePaid().compareTo(wsClaimDeductibleAmt) > 0) {
            wsClaimDeductibleAmt = BigDecimal.ZERO;
        } else {
            if (claimrec.policyDeductiblePaid().compareTo(BigDecimal.ZERO) > 0) {
                wsClaimDeductibleAmt = wsClaimDeductibleAmt.subtract(claimrec.policyDeductiblePaid());
            }
        }

        // COMPUTE WS-Claim-CoPay-Amt ROUNDED = Claim-Amount * Policy-Coinsurance
        wsClaimCopayAmt = claimrec.claimAmount()
            .multiply(claimrec.policyCoinsurance())
            .setScale(2, RoundingMode.HALF_UP);

        // COMPUTE WS-Claim-Paid-Amt = Claim-Amount - WS-Claim-Deductible-Amt - WS-Claim-CoPay-Amt
        wsClaimPaidAmt = claimrec.claimAmount()
            .subtract(wsClaimDeductibleAmt)
            .subtract(wsClaimCopayAmt);

        if (wsClaimPaidAmt.compareTo(claimrec.policyAmount()) > 0) {
            wsValidClaim = false; // SET WS-InValid-Claim TO TRUE
            System.out.println("** Invalid Claim **");
            System.out.println("Claim exceeds Policy Amount.");
            System.out.println("Policy Number: " + claimrec.insuredPolicyNo());
            System.out.println();
        } else {
            r1DetailLine.r1PolicyDeductibleMet = (wsClaimDeductibleAmt.compareTo(BigDecimal.ZERO) > 0) ? 'N' : 'Y';
            r1DetailLine.r1DeductibleAmount = wsClaimDeductibleAmt;
            r1DetailLine.r1PolicyCopayAmount = wsClaimCopayAmt;
            r1DetailLine.r1ClaimAmountPaid = wsClaimPaidAmt;
        }
    }

    /**
     * Moves and formats data from the input record to the report detail line.
     * COBOL: 2120-Move-Fixed-Fields.
     */
    private void perform2120MoveFixedFields() {
        // STRING Insured-Policy-No(1:1), "-", Insured-Policy-No(2:3), "-", Insured-Policy-No(5:3)
        String policyNo = claimrec.insuredPolicyNo();
        r1DetailLine.r1InsuredPolicyNo = String.format("%s-%s-%s",
            policyNo.substring(0, 1), policyNo.substring(1, 4), policyNo.substring(4, 7));

        r1DetailLine.r1InsuredLastName = claimrec.insuredLastName();
        r1DetailLine.r1InsuredFirstName = claimrec.insuredFirstName();

        // EVALUATE TRUE
        if (claimrec.isPrivate()) {
            r1DetailLine.r1PolicyType = "Employer-Private";
        } else if (claimrec.isMedicare()) {
            r1DetailLine.r1PolicyType = "Standard Medicare";
        } else if (claimrec.isAffordableCare()) {
            r1DetailLine.r1PolicyType = "Affordable Care Act";
        } else {
            r1DetailLine.r1PolicyType = "Unknown";
        }

        r1DetailLine.r1ClaimAmount = claimrec.claimAmount();
    }

    /**
     * Writes the report footer and closes files.
     * COBOL: 3000-End-Job.
     */
    private void perform3000EndJob(BufferedWriter insrptWriter) throws IOException {
        perform6130WriteR1Footer(insrptWriter);
        // CLOSE statements are handled by try-with-resources
    }

    /**
     * Reads a single record from the INSCLAIM file.
     * COBOL: 5100-Read-INSClaim.
     */
    private void perform5100ReadInsclaim(BufferedReader insclaimReader) throws IOException {
        String line = insclaimReader.readLine();
        if (line == null) {
            claimrec = null; // AT END SET WS-INSClaim-EOF TO TRUE
            wsInsclaimStatus = "10"; // Standard EOF status
        } else {
            wsInsclaimStatus = "00"; // IF WS-INSClaim-Good
            wsInsclaimRecordCnt++;
            try {
                claimrec = Claimrec.parse(line);
            } catch (Exception e) {
                System.err.println("** ERROR **: 5100-Read-INSClaim");
                System.err.println("Read INSCLAIM Failed.");
                System.err.println("File Status: 39 (Mismatch in record description)");
                System.err.println("Problematic record: " + line);
                throw new IOException("Unrecoverable parse error in input file.", e);
            }
        }
    }

    /**
     * Manages page breaks and calls the detail write routine.
     * COBOL: 6100-Write-R1.
     */
    private void perform6100WriteR1(BufferedWriter writer) throws IOException {
        if (r1LineCount + r1LineAdvance > r1MaxLines) {
            perform6110WriteR1PageHeader(writer);
        }
        perform6120WriteR1Detail(writer);
    }

    /**
     * Sets up the report date from the current system date.
     * COBOL: 6101-Setup-R1.
     */
    private void perform6101SetupR1() {
        LocalDate today = LocalDate.now();
        r1HdrDate.r1HdrYy = today.getYear();
        r1HdrDate.r1HdrMm = today.getMonthValue();
        r1HdrDate.r1HdrDd = today.getDayOfMonth();
    }

    /**
     * Writes the page and column headers to the report.
     * COBOL: 6110-Write-R1-Page-Header.
     */
    private void perform6110WriteR1PageHeader(BufferedWriter writer) throws IOException {
        r1PageCount++;
        if (r1PageCount > 1) {
            writer.write('\f'); // Form feed for new page
        }

        // R1-Page-Header
        String header1 = String.format("Date: %04d-%02d-%02d%21s%s%49sPage: %s",
            r1HdrDate.r1HdrYy, r1HdrDate.r1HdrMm, r1HdrDate.r1HdrDd, " ",
            "    Group Claims Daily Totals     ", " ",
            formatForWidth(String.valueOf(r1PageCount), 3));
        writer.write(header1);
        writer.newLine();

        // R1-Page-Header2
        writer.write("All policies STD deductible: .002%");
        writer.newLine();

        // R1-Column-Headers
        writer.newLine(); // Blank line for ADVANCING 2
        writer.write(" ".repeat(25) + "Policy" + " ".repeat(3) + "First" + " ".repeat(6) + "Last" +
                     " ".repeat(14) + "Renew" + " ".repeat(4) + "Deduc" + " ".repeat(5) + "Co-Pay" +
                     " ".repeat(2) + "Deduc" + " ".repeat(12) + "Claim" + " ".repeat(11) + "Claim");
        writer.newLine();
        writer.write("Policy Type" + " ".repeat(15) + "Number" + " ".repeat(3) + "Name" + " ".repeat(7) +
                     "Name" + " ".repeat(15) + "Date" + " ".repeat(5) + "Met" + " ".repeat(6) +
                     "Amount" + " ".repeat(1) + "Amount" + " ".repeat(10) + "Amount" + " ".repeat(12) + "Paid");
        writer.newLine();
        writer.write("-".repeat(23) + " " + "-".repeat(10) + " " + "-".repeat(10) + " " +
                     "-".repeat(15) + " " + "-".repeat(10) + " " + "-".repeat(5) + " " +
                     "-".repeat(11) + " " + "-".repeat(6) + " " + "-".repeat(15) + " " +
                     "-".repeat(15));
        writer.newLine();

        r1LineCount = 6;
    }

    /**
     * Formats and writes a single detail line to the report.
     * COBOL: 6120-Write-R1-Detail.
     */
    private void perform6120WriteR1Detail(BufferedWriter writer) throws IOException {
        for (int i = 1; i < r1LineAdvance; i++) {
            writer.newLine();
        }

        String detail = String.format("%-23s %-10s %-10s %-15s %-10s   %c   %s  %s    %s   %s",
            Objects.toString(r1DetailLine.r1PolicyType, ""),
            Objects.toString(r1DetailLine.r1InsuredPolicyNo, ""),
            Objects.toString(r1DetailLine.r1InsuredFirstName, ""),
            Objects.toString(r1DetailLine.r1InsuredLastName, ""),
            Objects.toString(r1DetailLine.r1PolicyBenefitDateNum, ""),
            r1DetailLine.r1PolicyDeductibleMet,
            formatCurrencyCopay(r1DetailLine.r1PolicyCopayAmount),
            formatCurrencyDeductible(r1DetailLine.r1DeductibleAmount),
            formatCurrencyClaim(r1DetailLine.r1ClaimAmount),
            formatCurrencyClaim(r1DetailLine.r1ClaimAmountPaid)
        );
        writer.write(detail);
        writer.newLine();

        r1LineCount += r1LineAdvance;
        r1LinesWritten++;
    }

    /**
     * Writes the final summary footers to the report.
     * COBOL: 6130-Write-R1-Footer.
     */
    private void perform6130WriteR1Footer(BufferedWriter writer) throws IOException {
        if (r1LineCount + 4 > r1MaxLines) {
            perform6110WriteR1PageHeader(writer);
        }

        writer.newLine(); // Blank line for ADVANCING 2
        writer.write(String.format(" Number of Input Records Read:  %s", formatForWidth(String.valueOf(wsInsclaimRecordCnt), 3)));
        writer.newLine();

        writer.write(String.format("        Number of Claims Paid:  %s", formatForWidth(String.valueOf(wsClaimValidClaims), 3)));
        writer.newLine();

        writer.write(String.format("    Number of Claims Not Paid:  %s", formatForWidth(String.valueOf(wsClaimInvalidClaims), 3)));
        writer.newLine();

        perform6140DisplayEojMessages();
    }

    /**
     * Displays the end-of-job message to the console.
     * COBOL: 6140-Display-EOJ-Messages.
     */
    private void perform6140DisplayEojMessages() {
        System.out.println("*** Program CLMRPT - End of Run ***");
    }

    //<editor-fold desc="Formatting Helper Methods">
    private String formatForWidth(String value, int width) {
        return String.format("%" + width + "s", value);
    }

    private String formatCurrencyCopay(BigDecimal value) { // Width 11
        if (value == null) return " ".repeat(11);
        return formatForWidth(COPAY_FORMAT.format(value), 11);
    }

    private String formatCurrencyDeductible(BigDecimal value) { // Width 5
        if (value == null) return " ".repeat(5);
        return formatForWidth(DEDUCTIBLE_FORMAT.format(value), 5);
    }

    private String formatCurrencyClaim(BigDecimal value) { // Width 15
        if (value == null) return " ".repeat(15);
        return formatForWidth(CLAIM_FORMAT.format(value), 15);
    }
    //</editor-fold>
}