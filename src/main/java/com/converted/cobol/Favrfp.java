package com.converted.cobol;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Set;

/**
 * Converted from: FAVRFP
 * REMARKS.
 * The specifications present a circular calculation.
 * COST-PER-INSTRUMENT = Price + Quality + Tax + Shipping.
 * Tax = 8% of COST-PER-INSTRUMENT
 * Shipping = % of COST-PER-INSTRUMENT
 * If both are included in the COST, how to calculate?
 * This program will calculate the amounts as follows:
 * P1 = Price + Quality
 * P2 = P1 * Shipping
 * P3 = P1 * Tax.
 * COST-PER-INSTRUMENT = P1 + P2 + P3.
 */
public class Favrfp {

    //<editor-fold desc="File and I/O Constants">
    private static final String RFPIN_FILENAME = "favrfp.dat.txt";
    private static final String PROPOSAL_FILENAME = "proposal.dat.txt";
    private static final String PROPRPT_FILENAME = "prop-report.rpt";
    //</editor-fold>

    //<editor-fold desc="File Record Structures">

    /**
     * Represents the FD RFPIN - 01 RFP-Record
     */
    public record RfpRecord(
        String rfpArtistAcctNo,
        String rfpArtistMusicalGenre,
        String rfpMusicianLname,
        String rfpMusicianFname,
        String rfpMusicianInstrumentType,
        String rfpInstrumentQuality,
        BigDecimal rfpMaxMusicianBudgetAmount,
        String rfpShipTo
    ) {
        public static RfpRecord parse(String line) {
            if (line == null || line.length() < 80) {
                // Handle short lines to prevent exceptions, maybe return null or throw
                line = padRight(line, 80);
            }
            String budgetStr = line.substring(51, 58);
            BigDecimal budget = new BigDecimal(budgetStr).movePointLeft(2);

            return new RfpRecord(
                line.substring(0, 8),   // RFP-Artist-Acct-No
                line.substring(8, 14),  // RFP-Artist-Musical-Genre
                line.substring(14, 29), // RFP-Musician-Lname
                line.substring(29, 44), // RFP-Musician-Fname
                line.substring(44, 50), // RFP-Musician-Instrument-Type
                line.substring(50, 51), // RFP-Instrument-Quality
                budget,                 // RFP-Max-Musician-Budget-Amount
                line.substring(58, 61)  // RFP-Ship-To
            );
        }
    }

    /**
     * Represents the FD PROPOSAL - 01 PRP-Record
     */
    public static class PrpRecord {
        String prpArtistAcctNo = "";
        String prpArtistMusicalGenre = "";
        String prpMusicianLname = "";
        String prpMusicianFname = "";
        String prpMusicianInstrumentType = "";
        String prpInstrumentQuality = "";
        String prpShipTo = "";
        BigDecimal prpCostPerInstrument = BigDecimal.ZERO;
        BigDecimal prpShippingCost = BigDecimal.ZERO;
        BigDecimal prpTax = BigDecimal.ZERO;

        public String format() {
            StringBuilder sb = new StringBuilder(91);
            sb.append(padRight(prpArtistAcctNo, 8));
            sb.append(padRight(prpArtistMusicalGenre, 6));
            sb.append(padRight(prpMusicianLname, 15));
            sb.append(padRight(prpMusicianFname, 15));
            sb.append(padRight(prpMusicianInstrumentType, 12));
            sb.append(padRight(prpInstrumentQuality, 12));
            sb.append(padRight(prpShipTo, 3));
            sb.append(formatDecimal(prpCostPerInstrument, 9)); // 9(7)V99
            sb.append(formatDecimal(prpShippingCost, 6));      // 9(4)V99
            sb.append(formatDecimal(prpTax, 5));               // 9(3)V99
            return sb.toString();
        }
    }
    //</editor-fold>

    //<editor-fold desc="Working-Storage Section Variables">

    // 01 WS-FILE-STATUS
    private String wsRfpinStatus = "00";
    private String wsProposalStatus = "00";
    private String wsProprptStatus = "00";

    // 01 WS-Counters
    private int wsFin1RecordCnt = 0;
    private int wsFout1RecordCnt = 0; // Declared in COBOL, but not used
    private int wsFout2RecordCnt = 0; // Declared in COBOL, but not used

    // 01 R1-Counters
    private final int r1MaxLines = 60;
    private int r1LineCount = 0;
    private int r1LineAdvance = 0;
    private int r1PageCount = 0;
    private int r1LinesWritten = 0;

    // 01 WS-RPF-Price-List
    private final WsRpfPriceList wsRpfPriceList = new WsRpfPriceList();

    // 01 WS-RPF-Storage
    private final WsRpfStorage wsRpfStorage = new WsRpfStorage();

    // Current record being processed
    private RfpRecord rfpRecord;
    private final PrpRecord prpRecord = new PrpRecord();
    private final R1DetailLine r1DetailLine = new R1DetailLine();
    //</editor-fold>

    //<editor-fold desc="Data Structures (from Working-Storage)">

    /**
     * Corresponds to 01 WS-RPF-Price-List
     */
    private static class WsRpfPriceList {
        BigDecimal wsPriceKeyboards;
        BigDecimal wsPriceVocals;
        BigDecimal wsPriceGuitar;
        BigDecimal wsPriceBass;
        BigDecimal wsPriceDrums;
        BigDecimal wsPricePerc;
        BigDecimal wsStdTaxRate;
        BigDecimal wsShipRateIn;
        BigDecimal wsShipRateOut;
        BigDecimal wsUsedAdjustment;
        BigDecimal wsPremAdjustment;
    }

    /**
     * Corresponds to 01 WS-RPF-Storage
     */
    private static class WsRpfStorage {
        BigDecimal wsRfpP1 = BigDecimal.ZERO;
        BigDecimal wsRfpP2 = BigDecimal.ZERO;
        BigDecimal wsRfpP3 = BigDecimal.ZERO;
        boolean wsRfpValid;
        // WS-RFP-Error-Counters
        int wsRfpErrAccountNumber = 0;
        int wsRfpErrGenre = 0;
        int wsRfpErrNames = 0;
        int wsRfpErrInstrumentType = 0;
        int wsRfpErrQuality = 0;
        int wsRfpErrBudget = 0;
        int wsRfpErrShipTo = 0;
    }

    /**
     * Corresponds to 01 R1-Detail-Line
     */
    private static class R1DetailLine {
        String r1ArtistAcctNo = "";
        String r1ArtistMusicalGenre = "";
        String r1MusicianLname = "";
        String r1MusicianFname = "";
        String r1MusicianInstrumentType = "";
        String r1InstrumentQuality = "";
        String r1ShipTo = "";
        BigDecimal r1CostPerInstrument = BigDecimal.ZERO;
        BigDecimal r1ShippingCost = BigDecimal.ZERO;
        BigDecimal r1Tax = BigDecimal.ZERO;
    }
    //</editor-fold>

    //<editor-fold desc="Formatting Constants and Methods">
    private static final DecimalFormat R1_HDR_PAGE_COUNT_FORMAT = new DecimalFormat("##0");
    private static final DecimalFormat R1_COST_FORMAT = new DecimalFormat("$$,$$$,$$0.00");
    private static final DecimalFormat R1_SHIPPING_FORMAT = new DecimalFormat("$$$,$$0.00");
    private static final DecimalFormat R1_TAX_FORMAT = new DecimalFormat("$$$0.00");
    private static final DecimalFormat R1_TOTAL_LINE_FORMAT = new DecimalFormat("##0");

    private static String padRight(String s, int n) {
        if (s == null) s = "";
        return String.format("%-" + n + "s", s);
    }

    private static String padLeft(String s, int n) {
        if (s == null) s = "";
        return String.format("%" + n + "s", s);
    }

    private static String formatDecimal(BigDecimal value, int totalDigits) {
        String s = value.setScale(2, RoundingMode.HALF_UP).toPlainString().replace(".", "");
        return padLeft(s, totalDigits, '0');
    }

    private static String padLeft(String s, int n, char padChar) {
        if (s.length() >= n) {
            return s;
        }
        StringBuilder sb = new StringBuilder(n);
        for (int i = 0; i < n - s.length(); i++) {
            sb.append(padChar);
        }
        sb.append(s);
        return sb.toString();
    }
    //</editor-fold>

    /**
     * Main execution method, equivalent to the PROCEDURE DIVISION.
     */
    public void run() {
        try (
            BufferedReader rfpin = new BufferedReader(new FileReader(RFPIN_FILENAME));
            BufferedWriter proposal = new BufferedWriter(new FileWriter(PROPOSAL_FILENAME));
            BufferedWriter proprpt = new BufferedWriter(new FileWriter(PROPRPT_FILENAME))
        ) {
            // Equivalent to 0000-Mainline
            beginJob(rfpin, proprpt);
            process(rfpin, proposal, proprpt);
            endJob(proprpt);
        } catch (IOException e) {
            System.err.println("An I/O error occurred: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Corresponds to 1000-Begin-Job
     */
    private void beginJob(BufferedReader rfpin, BufferedWriter proprpt) throws IOException {
        populateRfpPriceList();
        setupR1();
        writeR1PageHeader(proprpt);
        readRfpin(rfpin);
    }

    /**
     * Corresponds to 1010-Populate-RFP-Price-List
     */
    private void populateRfpPriceList() {
        wsRpfPriceList.wsPriceKeyboards = new BigDecimal("3017.89");
        wsRpfPriceList.wsPriceVocals = new BigDecimal("599.05");
        wsRpfPriceList.wsPriceGuitar = new BigDecimal("2648.99");
        wsRpfPriceList.wsPriceBass = new BigDecimal("1876.10");
        wsRpfPriceList.wsPriceDrums = new BigDecimal("3087.22");
        wsRpfPriceList.wsPricePerc = new BigDecimal("799.99");

        wsRpfPriceList.wsStdTaxRate = new BigDecimal("0.08");
        wsRpfPriceList.wsShipRateIn = new BigDecimal("0.10");
        wsRpfPriceList.wsShipRateOut = new BigDecimal("0.20");
        wsRpfPriceList.wsUsedAdjustment = new BigDecimal("0.20");
        wsRpfPriceList.wsPremAdjustment = new BigDecimal("0.20");
    }

    /**
     * Corresponds to 2000-Process
     */
    private void process(BufferedReader rfpin, BufferedWriter proposal, BufferedWriter proprpt) throws IOException {
        // PERFORM 2100-Create-RFP UNTIL WS-RFPIN-EOF
        while (!"10".equals(wsRfpinStatus)) {
            createRfp(proposal, proprpt);
            readRfpin(rfpin);
        }
    }

    /**
     * Corresponds to 2100-Create-RFP
     */
    private void createRfp(BufferedWriter proposal, BufferedWriter proprpt) throws IOException {
        wsRpfStorage.wsRfpValid = true;
        validateRfpRecord();

        if (wsRpfStorage.wsRfpValid) {
            moveFixedFields();
            calculateInstPrice();
            calculateShipping();
            calculateTax();

            prpRecord.prpCostPerInstrument = wsRpfStorage.wsRfpP1.add(wsRpfStorage.wsRfpP2).add(wsRpfStorage.wsRfpP3);
            r1DetailLine.r1CostPerInstrument = prpRecord.prpCostPerInstrument;

            prpRecord.prpShippingCost = wsRpfStorage.wsRfpP2;
            r1DetailLine.r1ShippingCost = wsRpfStorage.wsRfpP2;

            prpRecord.prpTax = wsRpfStorage.wsRfpP3;
            r1DetailLine.r1Tax = wsRpfStorage.wsRfpP3;

            r1LineAdvance = 1;
            writeR1(proprpt);
            writeProposal(proposal);
        } else {
            System.out.println("*** Warning *** Invalid RFP-Record.");
            System.out.println("* This record was not processed. *");
            System.out.println(rfpRecord); // Using record's default toString()
            System.out.println();
        }
    }

    /**
     * Corresponds to 2110-Move-Fixed-Fields
     */
    private void moveFixedFields() {
        prpRecord.prpArtistAcctNo = rfpRecord.rfpArtistAcctNo();
        r1DetailLine.r1ArtistAcctNo = rfpRecord.rfpArtistAcctNo();

        prpRecord.prpArtistMusicalGenre = rfpRecord.rfpArtistMusicalGenre();
        r1DetailLine.r1ArtistMusicalGenre = rfpRecord.rfpArtistMusicalGenre();

        prpRecord.prpMusicianLname = rfpRecord.rfpMusicianLname();
        r1DetailLine.r1MusicianLname = rfpRecord.rfpMusicianLname();

        prpRecord.prpMusicianFname = rfpRecord.rfpMusicianFname();
        r1DetailLine.r1MusicianFname = rfpRecord.rfpMusicianFname();

        prpRecord.prpMusicianInstrumentType = rfpRecord.rfpMusicianInstrumentType();
        r1DetailLine.r1MusicianInstrumentType = rfpRecord.rfpMusicianInstrumentType();

        switch (rfpRecord.rfpInstrumentQuality()) {
            case "U" -> {
                prpRecord.prpInstrumentQuality = "USED";
                r1DetailLine.r1InstrumentQuality = "USED";
            }
            case "N" -> {
                prpRecord.prpInstrumentQuality = "NEW";
                r1DetailLine.r1InstrumentQuality = "NEW";
            }
            case "P" -> {
                prpRecord.prpInstrumentQuality = "PREMIUM";
                r1DetailLine.r1InstrumentQuality = "PREMIUM";
            }
        }

        prpRecord.prpShipTo = rfpRecord.rfpShipTo();
        r1DetailLine.r1ShipTo = rfpRecord.rfpShipTo();
    }

    /**
     * Corresponds to 2120-Calculate-Inst-Price
     */
    private void calculateInstPrice() {
        BigDecimal basePrice;
        String instrumentType = rfpRecord.rfpMusicianInstrumentType().strip();

        switch (instrumentType) {
            case "KEYS"   -> basePrice = wsRpfPriceList.wsPriceKeyboards;
            case "VOCALS" -> basePrice = wsRpfPriceList.wsPriceVocals;
            case "GUITAR" -> basePrice = wsRpfPriceList.wsPriceGuitar;
            case "BASS"   -> basePrice = wsRpfPriceList.wsPriceBass;
            case "DRUMS"  -> basePrice = wsRpfPriceList.wsPriceDrums;
            case "PERC"   -> basePrice = wsRpfPriceList.wsPricePerc;
            default -> {
                System.out.println("** ERROR **: 2120-Calculate-Inst-Price");
                System.out.println("RFP-Musician-Instrument-Type is INVALID: " + instrumentType);
                return;
            }
        }

        switch (rfpRecord.rfpInstrumentQuality()) {
            case "U" -> wsRpfStorage.wsRfpP1 = basePrice.subtract(basePrice.multiply(wsRpfPriceList.wsUsedAdjustment)).setScale(2, RoundingMode.HALF_UP);
            case "P" -> wsRpfStorage.wsRfpP1 = basePrice.add(basePrice.multiply(wsRpfPriceList.wsPremAdjustment)).setScale(2, RoundingMode.HALF_UP);
            case "N" -> wsRpfStorage.wsRfpP1 = basePrice;
        }
    }

    /**
     * Corresponds to 2130-Calculate-Shipping
     */
    private void calculateShipping() {
        String shipTo = rfpRecord.rfpShipTo().strip();
        switch (shipTo) {
            case "IN" -> wsRpfStorage.wsRfpP2 = wsRpfStorage.wsRfpP1.multiply(wsRpfPriceList.wsShipRateIn).setScale(2, RoundingMode.HALF_UP);
            case "OUT" -> wsRpfStorage.wsRfpP2 = wsRpfStorage.wsRfpP1.multiply(wsRpfPriceList.wsShipRateOut).setScale(2, RoundingMode.HALF_UP);
            default -> {
                System.out.println("** ERROR **: 2130-Calculate-Shipping");
                System.out.println("RFP-Ship-To is INVALID: " + shipTo);
            }
        }
    }

    /**
     * Corresponds to 2140-Calculate-Tax
     */
    private void calculateTax() {
        wsRpfStorage.wsRfpP3 = wsRpfStorage.wsRfpP1.multiply(wsRpfPriceList.wsStdTaxRate).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Corresponds to 2180-Validate-RFP-Record
     */
    private void validateRfpRecord() {
        validateAccountNumber();
        validateGenre();
        validateNames();
        validateInstrumentType();
        validateQuality();
        validateBudget();
        validateShipTo();
    }

    private void validateAccountNumber() {
        try {
            new BigDecimal(rfpRecord.rfpArtistAcctNo().strip());
        } catch (NumberFormatException e) {
            wsRpfStorage.wsRfpValid = false;
            wsRpfStorage.wsRfpErrAccountNumber++;
            System.out.println("Bad Acct. Num.: " + rfpRecord.rfpArtistAcctNo());
        }
    }

    private void validateGenre() {
        if (!Set.of("ROCK", "JAZZ", "FUSION", "FOLK", "CLASS", "CNTRY").contains(rfpRecord.rfpArtistMusicalGenre().strip())) {
            wsRpfStorage.wsRfpValid = false;
            wsRpfStorage.wsRfpErrGenre++;
            System.out.println("Bad Genre: " + rfpRecord.rfpArtistMusicalGenre());
        }
    }

    private void validateNames() {
        if (rfpRecord.rfpMusicianLname().isBlank() || rfpRecord.rfpMusicianFname().isBlank()) {
            wsRpfStorage.wsRfpValid = false;
            wsRpfStorage.wsRfpErrNames++;
            System.out.println("Bad Names: " + rfpRecord.rfpMusicianLname() + rfpRecord.rfpMusicianFname());
        }
    }

    private void validateInstrumentType() {
        if (!Set.of("DRUMS", "GUITAR", "BASS", "VOCALS", "KEYS", "PERC").contains(rfpRecord.rfpMusicianInstrumentType().strip())) {
            wsRpfStorage.wsRfpValid = false;
            wsRpfStorage.wsRfpErrInstrumentType++;
            System.out.println("Bad Instrument: " + rfpRecord.rfpMusicianInstrumentType());
        }
    }

    private void validateQuality() {
        if (!Set.of("U", "N", "P").contains(rfpRecord.rfpInstrumentQuality().strip())) {
            wsRpfStorage.wsRfpValid = false;
            wsRpfStorage.wsRfpErrQuality++;
            System.out.println("Bad Quality: " + rfpRecord.rfpInstrumentQuality());
        }
    }

    private void validateBudget() {
        BigDecimal minBudget = new BigDecimal("1000.00");
        BigDecimal maxBudget = new BigDecimal("9999.99");
        if (rfpRecord.rfpMaxMusicianBudgetAmount().compareTo(minBudget) < 0 || rfpRecord.rfpMaxMusicianBudgetAmount().compareTo(maxBudget) > 0) {
            wsRpfStorage.wsRfpValid = false;
            wsRpfStorage.wsRfpErrBudget++;
            System.out.println("Bad Budget Amount: " + rfpRecord.rfpMaxMusicianBudgetAmount());
        }
    }

    private void validateShipTo() {
        if (!Set.of("IN", "OUT").contains(rfpRecord.rfpShipTo().strip())) {
            wsRpfStorage.wsRfpValid = false;
            wsRpfStorage.wsRfpErrShipTo++;
            System.out.println("Bad Ship To: " + rfpRecord.rfpShipTo());
        }
    }

    /**
     * Corresponds to 3000-End-Job
     */
    private void endJob(BufferedWriter proprpt) throws IOException {
        writeR1Footer(proprpt);
        // Files are closed automatically by try-with-resources
    }

    /**
     * Corresponds to 5100-Read-RFPIN
     */
    private void readRfpin(BufferedReader rfpin) throws IOException {
        String line = rfpin.readLine();
        if (line == null) {
            wsRfpinStatus = "10"; // EOF
        } else {
            wsRfpinStatus = "00"; // OK
            rfpRecord = RfpRecord.parse(line);
            wsFin1RecordCnt++;
        }
    }

    /**
     * Corresponds to 6000-Write-Proposal
     */
    private void writeProposal(BufferedWriter proposal) throws IOException {
        try {
            proposal.write(prpRecord.format());
            proposal.newLine();
            wsProposalStatus = "00";
        } catch (IOException e) {
            wsProposalStatus = "99"; // Generic error status
            System.out.println("** ERROR **");
            System.out.println("WRITE PROPOSAL Failed.");
            System.out.println("File Status: " + wsProposalStatus);
            throw e; // Re-throw to stop execution
        }
    }

    /**
     * Corresponds to 6100-Write-R1
     */
    private void writeR1(BufferedWriter proprpt) throws IOException {
        if (r1LineCount + r1LineAdvance > r1MaxLines) {
            writeR1PageHeader(proprpt);
        }
        writeR1Detail(proprpt);
    }

    /**
     * Corresponds to 6101-Setup-R1
     */
    private void setupR1() {
        // Date is retrieved in writeR1PageHeader as it's only used there
    }

    /**
     * Corresponds to 6110-Write-R1-Page-Header
     */
    private void writeR1PageHeader(BufferedWriter proprpt) throws IOException {
        r1PageCount++;
        LocalDate today = LocalDate.now();
        String formattedDate = today.format(DateTimeFormatter.ISO_LOCAL_DATE);
        String pageHeader = String.format("Date: %-10s %21s %-34s %49s Page: %4s",
            formattedDate, "", "Artist Request for Proposal Report", "", R1_HDR_PAGE_COUNT_FORMAT.format(r1PageCount));

        String colHeader1 = "Account  Music  Musician's                  Music                 In/Out   ";
        String colHeader2 = "Number   Genre  Last Name       First Name        Instrument   Quality    Country     Total Price  Shipping     Tax";
        String colHeader3 = "======== ====== =============== =============== ============ ========== =======  ============ ========= =======";

        writeLine(proprpt, pageHeader, 0, true); // Advance PAGE
        writeLine(proprpt, colHeader1, 2, false);
        writeLine(proprpt, colHeader2, 1, false);
        writeLine(proprpt, colHeader3, 1, false);
        r1LineCount = 5; // Header lines
    }

    /**
     * Corresponds to 6120-Write-R1-Detail
     */
    private void writeR1Detail(BufferedWriter proprpt) throws IOException {
        String detail = String.format("%-8s %-6s %-15s %-15s %-12s %-12s %-3s   %12s %9s %7s",
            r1DetailLine.r1ArtistAcctNo.strip(),
            r1DetailLine.r1ArtistMusicalGenre.strip(),
            r1DetailLine.r1MusicianLname.strip(),
            r1DetailLine.r1MusicianFname.strip(),
            r1DetailLine.r1MusicianInstrumentType.strip(),
            r1DetailLine.r1InstrumentQuality.strip(),
            r1DetailLine.r1ShipTo.strip(),
            padLeft(R1_COST_FORMAT.format(r1DetailLine.r1CostPerInstrument), 12),
            padLeft(R1_SHIPPING_FORMAT.format(r1DetailLine.r1ShippingCost), 9),
            padLeft(R1_TAX_FORMAT.format(r1DetailLine.r1Tax), 7)
        );
        writeLine(proprpt, detail, r1LineAdvance, false);
        r1LineCount += r1LineAdvance;
        r1LinesWritten++;
    }

    /**
     * Corresponds to 6130-Write-R1-Footer
     */
    private void writeR1Footer(BufferedWriter proprpt) throws IOException {
        if (r1LineCount + 3 > r1MaxLines) {
            writeR1PageHeader(proprpt);
        }
        String footer = String.format("Number of Proposals in this Report:  %s", R1_TOTAL_LINE_FORMAT.format(r1LinesWritten));
        writeLine(proprpt, footer, 2, false);
        displayEojMessages();
    }

    /**
     * Corresponds to 6140-Display-EOJ-Messages
     */
    private void displayEojMessages() {
        System.out.println("*** Program FAVRFP - End of Run ***");
    }

    /**
     * Helper to write lines with COBOL-style advancing.
     */
    private void writeLine(BufferedWriter writer, String text, int advance, boolean newPage) throws IOException {
        if (newPage) {
            writer.write('\f'); // Form feed for new page
        } else {
            for (int i = 0; i < advance - 1; i++) {
                writer.newLine();
            }
        }
        writer.write(text);
        writer.newLine();
    }

    /**
     * Entry point of the application.
     */
    public static void main(String[] args) {
        // Create a dummy input file if it doesn't exist for demonstration
        try {
            File rfpinFile = new File(RFPIN_FILENAME);
            if (!rfpinFile.exists()) {
                System.out.println("Creating dummy input file: " + RFPIN_FILENAME);
                try (PrintWriter writer = new PrintWriter(rfpinFile)) {
                    writer.println("ACCT0001ROCK   DOE             JOHN            GUITAR N500000IN                 ");
                    writer.println("ACCT0002JAZZ   SMITH           JANE            KEYS   U250000OUT                ");
                    writer.println("ACCT0003FUSION BROWN           CHARLIE         BASS   P750000IN                 ");
                    writer.println("99999999ROCK   VALID           RECORD          DRUMS  N100000IN                 ");
                    writer.println("BAD-ACCTROCK   INVALID         NAMES           VOCALS N100000IN                 ");
                    writer.println("ACCT0004BADGEN DOE             JOHN            PERC   N100000IN                 ");
                    writer.println("ACCT0005ROCK   BLANKLNAME                      GUITAR N100000IN                 ");
                    writer.println("ACCT0006JAZZ   DOE             JOHN            BADINSTN100000IN                 ");
                    writer.println("ACCT0007FUSION DOE             JOHN            BASS   X100000IN                 ");
                    writer.println("ACCT0008ROCK   DOE             JOHN            DRUMS  N005000IN                 ");
                    writer.println("ACCT0009JAZZ   DOE             JOHN            KEYS   N100000XXX                ");
                }
            }
        } catch (IOException e) {
            System.err.println("Could not create dummy input file: " + e.getMessage());
        }

        new Favrfp().run();
    }
}