package com.converted.cobol.mainframe.zos.ecbap;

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
import java.util.Objects;
import java.util.Set;

/**
 * Convertido de: FAVRFP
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

    //<editor-fold desc="File Section Records">

    /**
     * Represents the RFP-Record from FD RFPIN.
     */
    static class RfpRecord {
        String rfpArtistAcctNo; // PIC X(08)
        String rfpArtistMusicalGenre; // PIC X(06)
        String rfpMusicianLname; // PIC X(15)
        String rfpMusicianFname; // PIC X(15)
        String rfpMusicianInstrumentType; // PIC X(06)
        String rfpInstrumentQuality; // PIC X(01)
        BigDecimal rfpMaxMusicianBudgetAmount; // PIC 9(5)V99
        String rfpShipTo; // PIC X(03)
        String filler1; // PIC X(19)

        public static RfpRecord parse(String line) {
            if (line == null || line.length() < 80) {
                return null;
            }
            RfpRecord rec = new RfpRecord();
            rec.rfpArtistAcctNo = line.substring(0, 8);
            rec.rfpArtistMusicalGenre = line.substring(8, 14);
            rec.rfpMusicianLname = line.substring(14, 29);
            rec.rfpMusicianFname = line.substring(29, 44);
            rec.rfpMusicianInstrumentType = line.substring(44, 50);
            rec.rfpInstrumentQuality = line.substring(50, 51);
            String budgetStr = line.substring(51, 58);
            rec.rfpMaxMusicianBudgetAmount = new BigDecimal(budgetStr).movePointLeft(2);
            rec.rfpShipTo = line.substring(58, 61);
            rec.filler1 = line.substring(61, 80);
            return rec;
        }

        @Override
        public String toString() {
            return rfpArtistAcctNo + rfpArtistMusicalGenre + rfpMusicianLname + rfpMusicianFname +
                   rfpMusicianInstrumentType + rfpInstrumentQuality +
                   String.format("%07d", rfpMaxMusicianBudgetAmount.movePointRight(2).intValue()) +
                   rfpShipTo + filler1;
        }
    }

    /**
     * Represents the PRP-Record from FD PROPOSAL.
     */
    static class PrpRecord {
        String prpArtistAcctNo; // PIC X(08)
        String prpArtistMusicalGenre; // PIC X(06)
        String prpMusicianLname; // PIC X(15)
        String prpMusicianFname; // PIC X(15)
        String prpMusicianInstrumentType; // PIC X(12)
        String prpInstrumentQuality; // PIC X(12)
        String prpShipTo; // PIC X(03)
        BigDecimal prpCostPerInstrument; // PIC 9(7)V99
        BigDecimal prpShippingCost; // PIC 9(4)V99
        BigDecimal prpTax; // PIC 9(3)V99

        public String format() {
            return String.format("%-8s%-6s%-15s%-15s%-12s%-12s%-3s%09d%06d%05d",
                Objects.toString(prpArtistAcctNo, ""),
                Objects.toString(prpArtistMusicalGenre, ""),
                Objects.toString(prpMusicianLname, ""),
                Objects.toString(prpMusicianFname, ""),
                Objects.toString(prpMusicianInstrumentType, ""),
                Objects.toString(prpInstrumentQuality, ""),
                Objects.toString(prpShipTo, ""),
                prpCostPerInstrument.movePointRight(2).toBigInteger(),
                prpShippingCost.movePointRight(2).toBigInteger(),
                prpTax.movePointRight(2).toBigInteger()
            );
        }
    }
    //</editor-fold>

    //<editor-fold desc="Working-Storage Data Structures">

    /**
     * Corresponds to WS-RPF-Price-List.
     */
    static class WsRpfPriceList {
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
     * Corresponds to WS-RPF-Storage.
     */
    static class WsRpfStorage {
        BigDecimal wsRfpP1 = BigDecimal.ZERO;
        BigDecimal wsRfpP2 = BigDecimal.ZERO;
        BigDecimal wsRfpP3 = BigDecimal.ZERO;
        boolean wsRfpValid;
        WsRfpErrorCounters wsRfpErrorCounters = new WsRfpErrorCounters();
    }

    /**
     * Corresponds to WS-RFP-Error-Counters.
     */
    static class WsRfpErrorCounters {
        int wsRfpErrAccountNumber = 0;
        int wsRfpErrGenre = 0;
        int wsRfpErrNames = 0;
        int wsRfpErrInstrumentType = 0;
        int wsRfpErrQuality = 0;
        int wsRfpErrBudget = 0;
        int wsRfpErrShipTo = 0;
    }

    /**
     * Corresponds to R1-Detail-Line.
     */
    static class R1DetailLine {
        String r1ArtistAcctNo;
        String r1ArtistMusicalGenre;
        String r1MusicianLname;
        String r1MusicianFname;
        String r1MusicianInstrumentType;
        String r1InstrumentQuality;
        String r1ShipTo;
        BigDecimal r1CostPerInstrument;
        BigDecimal r1ShippingCost;
        BigDecimal r1Tax;
    }
    //</editor-fold>

    //<editor-fold desc="Working-Storage Variables">

    // File Status
    private String wsRfpinstatus = "00";
    private String wsProposalStatus = "00";

    // Counters
    private int wsFin1RecordCnt = 0;

    // Report variables
    private final int r1MaxLines = 60;
    private int r1LineCount = 0;
    private int r1LineAdvance = 0;
    private int r1PageCount = 0;
    private int r1LinesWritten = 0;
    private String r1HdrDate;

    // Data holders
    private WsRpfPriceList wsRpfPriceList = new WsRpfPriceList();
    private WsRpfStorage wsRpfStorage = new WsRpfStorage();
    private RfpRecord rfpRecord = new RfpRecord();
    private PrpRecord prpRecord = new PrpRecord();
    private R1DetailLine r1DetailLine = new R1DetailLine();

    // File I/O
    private BufferedReader rfpinReader;
    private BufferedWriter proposalWriter;
    private BufferedWriter proprptWriter;
    //</editor-fold>

    //<editor-fold desc="Formatting Constants">
    private static final DecimalFormat PAGE_COUNT_FORMAT = new DecimalFormat("##0");
    private static final DecimalFormat TOTAL_LINE_FORMAT = new DecimalFormat("##0");
    private static final DecimalFormat COST_FORMAT = new DecimalFormat("$$,$$$,$$9.99");
    private static final DecimalFormat SHIPPING_FORMAT = new DecimalFormat("$$,$$9.99");
    private static final DecimalFormat TAX_FORMAT = new DecimalFormat("$$$9.99");
    //</editor-fold>

    /**
     * Main execution method, equivalent to the top-level PROCEDURE DIVISION.
     */
    public void run() {
        String rfpinPath = getEnvOrDefault("DA_S_RFPIN", "favrfp.dat.txt");
        String proposalPath = getEnvOrDefault("DA_S_PROPOSAL", "proposal.dat.txt");
        String proprptPath = getEnvOrDefault("DA_S_PROPRPT", "prop-report.rpt");

        try (BufferedReader rfpin = new BufferedReader(new FileReader(rfpinPath));
             BufferedWriter proposal = new BufferedWriter(new FileWriter(proposalPath));
             BufferedWriter proprpt = new BufferedWriter(new FileWriter(proprptPath))) {

            this.rfpinReader = rfpin;
            this.proposalWriter = proposal;
            this.proprptWriter = proprpt;

            // Equivalent to 0000-Mainline
            beginJob();
            process();
            endJob();

        } catch (FileNotFoundException e) {
            System.err.println("Error: Input file not found: " + e.getMessage());
        } catch (IOException e) {
            System.err.println("An I/O error occurred: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * COBOL Paragraph: 1000-Begin-Job
     */
    private void beginJob() throws IOException {
        // OPEN statements are handled by try-with-resources
        populateRfpPriceList();
        setupR1();
        writeR1PageHeader();
        readRFPIN();
    }

    /**
     * COBOL Paragraph: 1010-Populate-RFP-Price-List
     */
    private void populateRfpPriceList() {
        wsRpfPriceList = new WsRpfPriceList();
        wsRpfStorage = new WsRpfStorage();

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
     * COBOL Paragraph: 2000-Process
     */
    private void process() throws IOException {
        // PERFORM 2100-Create-RFP UNTIL WS-RFPIN-EOF
        while (!"10".equals(wsRfpinstatus)) {
            createRfp();
        }
    }

    /**
     * COBOL Paragraph: 2100-Create-RFP
     */
    private void createRfp() throws IOException {
        wsRpfStorage.wsRfpValid = true;
        validateRfpRecord();

        if (wsRpfStorage.wsRfpValid) {
            moveFixedFields();
            calculateInstPrice();
            calculateShipping();
            calculateTax();

            prpRecord.prpCostPerInstrument = wsRpfStorage.wsRfpP1
                .add(wsRpfStorage.wsRfpP2)
                .add(wsRpfStorage.wsRfpP3);
            r1DetailLine.r1CostPerInstrument = prpRecord.prpCostPerInstrument;

            prpRecord.prpShippingCost = wsRpfStorage.wsRfpP2;
            r1DetailLine.r1ShippingCost = wsRpfStorage.wsRfpP2;

            prpRecord.prpTax = wsRpfStorage.wsRfpP3;
            r1DetailLine.r1Tax = wsRpfStorage.wsRfpP3;

            r1LineAdvance = 1;
            writeR1();
            writeProposal();
        } else {
            System.out.println("*** Warning *** Invalid RFP-Record.");
            System.out.println("* This record was not processed. *");
            System.out.println(rfpRecord.toString());
            System.out.println();
        }

        readRFPIN();
    }

    /**
     * COBOL Paragraph: 2110-Move-Fixed-Fields
     */
    private void moveFixedFields() {
        prpRecord.prpArtistAcctNo = rfpRecord.rfpArtistAcctNo;
        r1DetailLine.r1ArtistAcctNo = rfpRecord.rfpArtistAcctNo;

        prpRecord.prpArtistMusicalGenre = rfpRecord.rfpArtistMusicalGenre;
        r1DetailLine.r1ArtistMusicalGenre = rfpRecord.rfpArtistMusicalGenre;

        prpRecord.prpMusicianLname = rfpRecord.rfpMusicianLname;
        r1DetailLine.r1MusicianLname = rfpRecord.rfpMusicianLname;

        prpRecord.prpMusicianFname = rfpRecord.rfpMusicianFname;
        r1DetailLine.r1MusicianFname = rfpRecord.rfpMusicianFname;

        prpRecord.prpMusicianInstrumentType = rfpRecord.rfpMusicianInstrumentType.stripTrailing();
        r1DetailLine.r1MusicianInstrumentType = rfpRecord.rfpMusicianInstrumentType.stripTrailing();

        String quality;
        switch (rfpRecord.rfpInstrumentQuality) {
            case "U": quality = "USED"; break;
            case "N": quality = "NEW"; break;
            case "P": quality = "PREMIUM"; break;
            default: quality = ""; break;
        }
        prpRecord.prpInstrumentQuality = quality;
        r1DetailLine.r1InstrumentQuality = quality;

        prpRecord.prpShipTo = rfpRecord.rfpShipTo;
        r1DetailLine.r1ShipTo = rfpRecord.rfpShipTo;
    }

    /**
     * COBOL Paragraph: 2120-Calculate-Inst-Price
     */
    private void calculateInstPrice() {
        BigDecimal basePrice;
        String instrumentType = rfpRecord.rfpMusicianInstrumentType.stripTrailing();

        switch (instrumentType) {
            case "KEYS":   basePrice = wsRpfPriceList.wsPriceKeyboards; break;
            case "VOCALS": basePrice = wsRpfPriceList.wsPriceVocals; break;
            case "GUITAR": basePrice = wsRpfPriceList.wsPriceGuitar; break;
            case "BASS":   basePrice = wsRpfPriceList.wsPriceBass; break;
            case "DRUMS":  basePrice = wsRpfPriceList.wsPriceDrums; break;
            case "PERC":   basePrice = wsRpfPriceList.wsPricePerc; break;
            default:
                System.out.println("** ERROR **: 2120-Calculate-Inst-Price");
                System.out.println("RFP-Musician-Instrument-Type is INVALID: " + rfpRecord.rfpMusicianInstrumentType);
                return;
        }

        switch (rfpRecord.rfpInstrumentQuality) {
            case "U":
                BigDecimal usedAdj = basePrice.multiply(wsRpfPriceList.wsUsedAdjustment);
                wsRpfStorage.wsRfpP1 = basePrice.subtract(usedAdj).setScale(2, RoundingMode.HALF_UP);
                break;
            case "P":
                BigDecimal premAdj = basePrice.multiply(wsRpfPriceList.wsPremAdjustment);
                wsRpfStorage.wsRfpP1 = basePrice.add(premAdj).setScale(2, RoundingMode.HALF_UP);
                break;
            case "N":
                wsRpfStorage.wsRfpP1 = basePrice;
                break;
        }
    }

    /**
     * COBOL Paragraph: 2130-Calculate-Shipping
     */
    private void calculateShipping() {
        String shipTo = rfpRecord.rfpShipTo.stripTrailing();
        switch (shipTo) {
            case "IN":
                wsRpfStorage.wsRfpP2 = wsRpfStorage.wsRfpP1.multiply(wsRpfPriceList.wsShipRateIn).setScale(2, RoundingMode.HALF_UP);
                break;
            case "OUT":
                wsRpfStorage.wsRfpP2 = wsRpfStorage.wsRfpP1.multiply(wsRpfPriceList.wsShipRateOut).setScale(2, RoundingMode.HALF_UP);
                break;
            default:
                System.out.println("** ERROR **: 2130-Calculate-Shipping");
                System.out.println("RFP-Ship-To is INVALID: " + rfpRecord.rfpShipTo);
                break;
        }
    }

    /**
     * COBOL Paragraph: 2140-Calculate-Tax
     */
    private void calculateTax() {
        wsRpfStorage.wsRfpP3 = wsRpfStorage.wsRfpP1.multiply(wsRpfPriceList.wsStdTaxRate).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * COBOL Paragraph: 2180-Validate-RFP-Record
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
        if (!rfpRecord.rfpArtistAcctNo.stripTrailing().matches("\\d+")) {
            wsRpfStorage.wsRfpValid = false;
            wsRpfStorage.wsRfpErrorCounters.wsRfpErrAccountNumber++;
            System.out.println("Bad Acct. Num.: " + rfpRecord.rfpArtistAcctNo);
        }
    }

    private void validateGenre() {
        final Set<String> validGenres = Set.of("ROCK", "JAZZ", "FUSION", "FOLK", "CLASS", "CNTRY");
        if (!validGenres.contains(rfpRecord.rfpArtistMusicalGenre.stripTrailing())) {
            wsRpfStorage.wsRfpValid = false;
            wsRpfStorage.wsRfpErrorCounters.wsRfpErrGenre++;
            System.out.println("Bad Genre: " + rfpRecord.rfpArtistMusicalGenre);
        }
    }

    private void validateNames() {
        if (rfpRecord.rfpMusicianLname.isBlank() || rfpRecord.rfpMusicianFname.isBlank()) {
            wsRpfStorage.wsRfpValid = false;
            wsRpfStorage.wsRfpErrorCounters.wsRfpErrNames++;
            System.out.println("Bad Names: " + rfpRecord.rfpMusicianLname + rfpRecord.rfpMusicianFname);
        }
    }

    private void validateInstrumentType() {
        final Set<String> validInstruments = Set.of("DRUMS", "GUITAR", "BASS", "VOCALS", "KEYS", "PERC");
        if (!validInstruments.contains(rfpRecord.rfpMusicianInstrumentType.stripTrailing())) {
            wsRpfStorage.wsRfpValid = false;
            wsRpfStorage.wsRfpErrorCounters.wsRfpErrInstrumentType++;
            System.out.println("Bad Instrument: " + rfpRecord.rfpMusicianInstrumentType);
        }
    }

    private void validateQuality() {
        final Set<String> validQualities = Set.of("U", "N", "P");
        if (!validQualities.contains(rfpRecord.rfpInstrumentQuality)) {
            wsRpfStorage.wsRfpValid = false;
            wsRpfStorage.wsRfpErrorCounters.wsRfpErrQuality++;
            System.out.println("Bad Quality: " + rfpRecord.rfpInstrumentQuality);
        }
    }

    private void validateBudget() {
        BigDecimal minBudget = new BigDecimal("1000.00");
        BigDecimal maxBudget = new BigDecimal("9999.99");
        if (rfpRecord.rfpMaxMusicianBudgetAmount.compareTo(minBudget) < 0 ||
            rfpRecord.rfpMaxMusicianBudgetAmount.compareTo(maxBudget) > 0) {
            wsRpfStorage.wsRfpValid = false;
            wsRpfStorage.wsRfpErrorCounters.wsRfpErrBudget++;
            System.out.println("Bad Budget Amount: " + rfpRecord.rfpMaxMusicianBudgetAmount);
        }
    }

    private void validateShipTo() {
        final Set<String> validShipTo = Set.of("IN", "OUT");
        if (!validShipTo.contains(rfpRecord.rfpShipTo.stripTrailing())) {
            wsRpfStorage.wsRfpValid = false;
            wsRpfStorage.wsRfpErrorCounters.wsRfpErrShipTo++;
            System.out.println("Bad Ship To: " + rfpRecord.rfpShipTo);
        }
    }

    /**
     * COBOL Paragraph: 3000-End-Job
     */
    private void endJob() throws IOException {
        writeR1Footer();
        // CLOSE statements are handled by try-with-resources
    }

    /**
     * COBOL Paragraph: 5100-Read-RFPIN
     */
    private void readRFPIN() throws IOException {
        String line = rfpinReader.readLine();
        if (line == null) {
            wsRfpinstatus = "10"; // AT END
            return;
        }
        rfpRecord = RfpRecord.parse(String.format("%-80s", line));
        if (rfpRecord != null) {
            wsRfpinstatus = "00"; // OK
            wsFin1RecordCnt++;
        } else {
            wsRfpinstatus = "99"; // Should not happen with padding
            throw new IOException("Failed to parse RFPIN record.");
        }
    }

    /**
     * COBOL Paragraph: 6000-Write-Proposal
     */
    private void writeProposal() throws IOException {
        try {
            proposalWriter.write(prpRecord.format());
            proposalWriter.newLine();
            wsProposalStatus = "00";
        } catch (IOException e) {
            wsProposalStatus = "99"; // Generic error status
            System.out.println("** ERROR **");
            System.out.println("WRITE PROPOSAL Failed.");
            System.out.println("File Status: " + wsProposalStatus);
            throw e;
        }
    }

    /**
     * COBOL Paragraph: 6100-Write-R1
     */
    private void writeR1() throws IOException {
        if (r1LineCount + r1LineAdvance > r1MaxLines) {
            writeR1PageHeader();
        }
        writeR1Detail();
    }

    /**
     * COBOL Paragraph: 6101-Setup-R1
     */
    private void setupR1() {
        LocalDate today = LocalDate.now();
        r1HdrDate = String.format("%04d-%02d-%02d", today.getYear(), today.getMonthValue(), today.getDayOfMonth());
    }

    /**
     * COBOL Paragraph: 6110-Write-R1-Page-Header
     */
    private void writeR1PageHeader() throws IOException {
        r1PageCount++;
        String pageCountStr = PAGE_COUNT_FORMAT.format(r1PageCount);

        String headerLine = String.format("Date: %-10s%21s%-34s%49sPage: %3s",
            r1HdrDate, " ", "Artist Request for Proposal Report", " ", pageCountStr);

        String colHeader1 = "Account  Music  Musician's                Music                 In/Out   ";
        String colHeader2 = "Number   Genre  Last Name       First Name      Instrument   Quality    Country   Total Price  Shipping     Tax";
        String colHeader3 = "======== ====== =============== =============== ============ ========== =======  ============ ========= =======";

        writeReportLine(proprptWriter, headerLine, 0, true); // After advancing page
        writeReportLine(proprptWriter, colHeader1, 2, false);
        writeReportLine(proprptWriter, colHeader2, 1, false);
        writeReportLine(proprptWriter, colHeader3, 1, false);

        r1LineCount = 5;
    }

    /**
     * COBOL Paragraph: 6120-Write-R1-Detail
     */
    private void writeR1Detail() throws IOException {
        String detailLineStr = String.format("%-8s %-6s %-15s %-15s %-12s %-12s %-3s   %12s %10s %8s",
            r1DetailLine.r1ArtistAcctNo,
            r1DetailLine.r1ArtistMusicalGenre,
            r1DetailLine.r1MusicianLname,
            r1DetailLine.r1MusicianFname,
            r1DetailLine.r1MusicianInstrumentType,
            r1DetailLine.r1InstrumentQuality,
            r1DetailLine.r1ShipTo,
            COST_FORMAT.format(r1DetailLine.r1CostPerInstrument),
            SHIPPING_FORMAT.format(r1DetailLine.r1ShippingCost),
            TAX_FORMAT.format(r1DetailLine.r1Tax)
        );

        writeReportLine(proprptWriter, detailLineStr, r1LineAdvance, false);
        r1LineCount += r1LineAdvance;
        r1LinesWritten++;
    }

    /**
     * COBOL Paragraph: 6130-Write-R1-Footer
     */
    private void writeR1Footer() throws IOException {
        if (r1LineCount + 3 > r1MaxLines) {
            writeR1PageHeader();
        }
        String footerLine = String.format("Number of Proposals in this Report:  %s", TOTAL_LINE_FORMAT.format(r1LinesWritten));
        writeReportLine(proprptWriter, footerLine, 2, false);
        displayEojMessages();
    }

    /**
     * COBOL Paragraph: 6140-Display-EOJ-Messages
     */
    private void displayEojMessages() {
        System.out.println("*** Program WS81D - End of Run ***");
    }

    //<editor-fold desc="Utility Methods">

    /**
     * Helper to write report lines with spacing control.
     */
    private void writeReportLine(BufferedWriter writer, String line, int linesToAdvance, boolean newPage) throws IOException {
        if (newPage) {
            writer.write('\f');
        } else {
            for (int i = 1; i < linesToAdvance; i++) {
                writer.newLine();
            }
        }
        if (line != null) {
            writer.write(line);
            writer.newLine();
        }
    }

    /**
     * Gets a file path from an environment variable or returns a default value.
     */
    private static String getEnvOrDefault(String envVar, String defaultValue) {
        String path = System.getenv(envVar);
        return (path != null && !path.isEmpty()) ? path : defaultValue;
    }
    //</editor-fold>

    /**
     * Ponto de entrada.
     */
    public static void main(String[] args) {
        new Favrfp().run();
    }
}