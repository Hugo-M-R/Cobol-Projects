package com.converted.cobol.mainframe.zos.ecbap;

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

/**
 * Convertido de: FAVRFP
 * REMARKS.
 *
 * The specifications present a circular calculation.
 * COST-PER-INSTRUMENT = Price + Quality + Tax + Shipping.
 *
 * Tax = 8% of COST-PER-INSTRUMENT
 * Shipping = % of COST-PER-INSTRUMENT
 * If both are included in the COST, how to calculate?
 *
 * This program will calculate the amounts as follows:
 * P1 = Price + Quality
 * P2 = P1 * Shipping
 * P3 = P1 * Tax.
 * COST-PER-INSTRUMENT = P1 + P2 + P3.
 */
public class Favrfp {

    //<editor-fold desc="File Section Record Classes">
    /**
     * Represents the record structure for the input file RFPIN.
     * FD RFPIN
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
        // FILLER PIC X(19)

        // 88 level condition checks
        public boolean isRfpUsedFlag() { return "U".equals(rfpInstrumentQuality); }
        public boolean isRfpNewFlag() { return "N".equals(rfpInstrumentQuality); }
        public boolean isRfpPremiumFlag() { return "P".equals(rfpInstrumentQuality); }
        public boolean isRfpInCountry() { return "IN ".equals(rfpShipTo); }
        public boolean isRfpOutOfCountry() { return "OUT".equals(rfpShipTo); }

        public static RfpRecord fromString(String line) {
            RfpRecord rec = new RfpRecord();
            rec.rfpArtistAcctNo = line.substring(0, 8);
            rec.rfpArtistMusicalGenre = line.substring(8, 14);
            rec.rfpMusicianLname = line.substring(14, 29);
            rec.rfpMusicianFname = line.substring(29, 44);
            rec.rfpMusicianInstrumentType = line.substring(44, 50);
            rec.rfpInstrumentQuality = line.substring(50, 51);
            String budgetStr = line.substring(51, 58);
            rec.rfpMaxMusicianBudgetAmount = new BigDecimal(budgetStr.substring(0, 5) + "." + budgetStr.substring(5));
            rec.rfpShipTo = line.substring(58, 61);
            return rec;
        }
    }

    /**
     * Represents the record structure for the output file PROPOSAL.
     * FD PROPOSAL
     */
    static class PrpRecord {
        String prpArtistAcctNo = ""; // PIC X(08)
        String prpArtistMusicalGenre = ""; // PIC X(06)
        String prpMusicianLname = ""; // PIC X(15)
        String prpMusicianFname = ""; // PIC X(15)
        String prpMusicianInstrumentType = ""; // PIC X(12)
        String prpInstrumentQuality = ""; // PIC X(12)
        String prpShipTo = ""; // PIC X(03)
        BigDecimal prpCostPerInstrument = BigDecimal.ZERO; // PIC 9(7)V99
        BigDecimal prpShippingCost = BigDecimal.ZERO; // PIC 9(4)V99
        BigDecimal prpTax = BigDecimal.ZERO; // PIC 9(3)V99

        public String toRecordString() {
            StringBuilder sb = new StringBuilder();
            sb.append(String.format("%-8s", prpArtistAcctNo));
            sb.append(String.format("%-6s", prpArtistMusicalGenre));
            sb.append(String.format("%-15s", prpMusicianLname));
            sb.append(String.format("%-15s", prpMusicianFname));
            sb.append(String.format("%-12s", prpMusicianInstrumentType));
            sb.append(String.format("%-12s", prpInstrumentQuality));
            sb.append(String.format("%-3s", prpShipTo));
            sb.append(formatDecimal(prpCostPerInstrument, 7, 2));
            sb.append(formatDecimal(prpShippingCost, 4, 2));
            sb.append(formatDecimal(prpTax, 3, 2));
            return sb.toString();
        }
    }
    //</editor-fold>

    //<editor-fold desc="Working-Storage Section">
    // WS-FILE-STATUS
    private String wsRfpinStatus = "00";
    private String wsProposalStatus = "00";
    private boolean wsRfpinEof = false;

    // WS-Counters
    private int wsFin1RecordCnt = 0;

    // R1-Counters
    private final int r1MaxLines = 60;
    private int r1LineCount = 0;
    private int r1LineAdvance = 0;
    private int r1PageCount = 0;

    // R1-Detail-Line data holders
    private String r1ArtistAcctNo = "";
    private String r1ArtistMusicalGenre = "";
    private String r1MusicianLname = "";
    private String r1MusicianFname = "";
    private String r1MusicianInstrumentType = "";
    private String r1InstrumentQuality = "";
    private String r1ShipTo = "";
    private BigDecimal r1CostPerInstrument = BigDecimal.ZERO;
    private BigDecimal r1ShippingCost = BigDecimal.ZERO;
    private BigDecimal r1Tax = BigDecimal.ZERO;

    // WS-RPF-Price-List
    private final WsRpfPriceList wsRpfPriceList = new WsRpfPriceList();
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

    // WS-RPF-Storage
    private BigDecimal wsRfpP1 = BigDecimal.ZERO;
    private BigDecimal wsRfpP2 = BigDecimal.ZERO;
    private BigDecimal wsRfpP3 = BigDecimal.ZERO;

    // Current Record Holders
    private RfpRecord rfpRecord;
    private final PrpRecord prpRecord = new PrpRecord();
    private LocalDate currentDate;

    // Formatting constants
    private static final DecimalFormat PAGE_COUNT_FORMAT = new DecimalFormat("##0");
    private static final DecimalFormat TOTAL_RECS_FORMAT = new DecimalFormat("##0");
    private static final DecimalFormat COST_FORMAT = new DecimalFormat("$#,##0.00");
    private static final DecimalFormat SHIPPING_FORMAT = new DecimalFormat("$#,##0.00");
    private static final DecimalFormat TAX_FORMAT = new DecimalFormat("$##0.00");
    //</editor-fold>

    /**
     * Main execution method, equivalent to 0000-Mainline.
     */
    public void run() {
        try (
            BufferedReader rfpinReader = new BufferedReader(new FileReader("RFPIN.DAT"));
            BufferedWriter proposalWriter = new BufferedWriter(new FileWriter("PROPOSAL.DAT"));
            BufferedWriter proprptWriter = new BufferedWriter(new FileWriter("PROPRPT.LST"))
        ) {
            beginJob(proprptWriter);
            process(rfpinReader, proposalWriter, proprptWriter);
            endJob(proprptWriter);
        } catch (IOException e) {
            System.err.println("An I/O error occurred: " + e.getMessage());
            e.printStackTrace();
        } catch (RuntimeException e) {
            System.err.println("A critical error occurred, terminating program: " + e.getMessage());
        }
    }

    //<editor-fold desc="Procedure Division">
    /**
     * Corresponds to 1000-Begin-Job.
     */
    private void beginJob(BufferedWriter proprptWriter) throws IOException {
        populateRfpPriceList();
        setupR1();
        writeR1PageHeader(proprptWriter);
    }

    /**
     * Corresponds to 1010-Populate-RFP-Price-List.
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

        wsRfpP1 = BigDecimal.ZERO;
        wsRfpP2 = BigDecimal.ZERO;
        wsRfpP3 = BigDecimal.ZERO;
    }

    /**
     * Corresponds to 2000-Process.
     */
    private void process(BufferedReader rfpinReader, BufferedWriter proposalWriter, BufferedWriter proprptWriter) throws IOException {
        readRfpin(rfpinReader); // Initial read
        while (!wsRfpinEof) {
            createRfp(rfpinReader, proposalWriter, proprptWriter);
        }
    }

    /**
     * Corresponds to 2100-Create-RFP.
     */
    private void createRfp(BufferedReader rfpinReader, BufferedWriter proposalWriter, BufferedWriter proprptWriter) throws IOException {
        moveFixedFields();
        calculateInstPrice();
        calculateShipping();
        calculateTax();

        prpRecord.prpCostPerInstrument = wsRfpP1.add(wsRfpP2).add(wsRfpP3);
        r1CostPerInstrument = prpRecord.prpCostPerInstrument;

        prpRecord.prpShippingCost = wsRfpP2;
        r1ShippingCost = wsRfpP2;

        prpRecord.prpTax = wsRfpP3;
        r1Tax = wsRfpP3;

        r1LineAdvance = 1;
        writeR1(proprptWriter);
        writeProposal(proposalWriter);
        readRfpin(rfpinReader);
    }

    /**
     * Corresponds to 2110-Move-Fixed-Fields.
     */
    private void moveFixedFields() {
        prpRecord.prpArtistAcctNo = rfpRecord.rfpArtistAcctNo;
        r1ArtistAcctNo = rfpRecord.rfpArtistAcctNo;

        prpRecord.prpArtistMusicalGenre = rfpRecord.rfpArtistMusicalGenre;
        r1ArtistMusicalGenre = rfpRecord.rfpArtistMusicalGenre;

        prpRecord.prpMusicianLname = rfpRecord.rfpMusicianLname;
        r1MusicianLname = rfpRecord.rfpMusicianLname;

        prpRecord.prpMusicianFname = rfpRecord.rfpMusicianFname;
        r1MusicianFname = rfpRecord.rfpMusicianFname;

        prpRecord.prpMusicianInstrumentType = rfpRecord.rfpMusicianInstrumentType.trim();
        r1MusicianInstrumentType = rfpRecord.rfpMusicianInstrumentType.trim();

        if (rfpRecord.isRfpUsedFlag()) {
            prpRecord.prpInstrumentQuality = "USED";
            r1InstrumentQuality = "USED";
        } else if (rfpRecord.isRfpNewFlag()) {
            prpRecord.prpInstrumentQuality = "NEW";
            r1InstrumentQuality = "NEW";
        } else if (rfpRecord.isRfpPremiumFlag()) {
            prpRecord.prpInstrumentQuality = "PREMIUM";
            r1InstrumentQuality = "PREMIUM";
        }

        prpRecord.prpShipTo = rfpRecord.rfpShipTo;
        r1ShipTo = rfpRecord.rfpShipTo;
    }

    /**
     * Corresponds to 2120-Calculate-Inst-Price.
     */
    private void calculateInstPrice() {
        BigDecimal basePrice;
        String instrumentType = rfpRecord.rfpMusicianInstrumentType.trim();

        switch (instrumentType) {
            case "KEYS" -> basePrice = wsRpfPriceList.wsPriceKeyboards;
            case "VOCALS" -> basePrice = wsRpfPriceList.wsPriceVocals;
            case "GUITAR" -> basePrice = wsRpfPriceList.wsPriceGuitar;
            case "BASS" -> basePrice = wsRpfPriceList.wsPriceBass;
            case "DRUMS" -> basePrice = wsRpfPriceList.wsPriceDrums;
            case "PERC" -> basePrice = wsRpfPriceList.wsPricePerc;
            default -> {
                System.out.println("** ERROR **: 2120-Calculate-Inst-Price");
                System.out.println("RFP-Musician-Instrument-Type is INVALID: " + rfpRecord.rfpMusicianInstrumentType);
                basePrice = BigDecimal.ZERO;
            }
        }

        if (rfpRecord.isRfpUsedFlag()) {
            wsRfpP1 = basePrice.subtract(basePrice.multiply(wsRpfPriceList.wsUsedAdjustment))
                             .setScale(2, RoundingMode.HALF_UP);
        } else if (rfpRecord.isRfpPremiumFlag()) {
            wsRfpP1 = basePrice.add(basePrice.multiply(wsRpfPriceList.wsPremAdjustment))
                             .setScale(2, RoundingMode.HALF_UP);
        } else if (rfpRecord.isRfpNewFlag()) {
            wsRfpP1 = basePrice;
        }
    }

    /**
     * Corresponds to 2130-Calculate-Shipping.
     */
    private void calculateShipping() {
        String shipTo = rfpRecord.rfpShipTo.trim();
        if ("IN".equals(shipTo)) {
            wsRfpP2 = wsRfpP1.multiply(wsRpfPriceList.wsShipRateIn).setScale(2, RoundingMode.HALF_UP);
        } else if ("OUT".equals(shipTo)) {
            wsRfpP2 = wsRfpP1.multiply(wsRpfPriceList.wsShipRateOut).setScale(2, RoundingMode.HALF_UP);
        } else {
            System.out.println("** ERROR **: 2130-Calculate-Shipping");
            System.out.println("RFP-Ship-To is INVALID: " + rfpRecord.rfpShipTo);
            wsRfpP2 = BigDecimal.ZERO;
        }
    }

    /**
     * Corresponds to 2140-Calculate-Tax.
     */
    private void calculateTax() {
        wsRfpP3 = wsRfpP1.multiply(wsRpfPriceList.wsStdTaxRate).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Corresponds to 3000-End-Job.
     */
    private void endJob(BufferedWriter proprptWriter) throws IOException {
        writeR1Footer(proprptWriter);
    }

    /**
     * Corresponds to 5100-Read-RFPIN.
     */
    private void readRfpin(BufferedReader reader) throws IOException {
        String line = reader.readLine();
        if (line == null) {
            wsRfpinStatus = "10";
            wsRfpinEof = true;
        } else {
            wsRfpinStatus = "00";
            rfpRecord = RfpRecord.fromString(line);
            wsFin1RecordCnt++;
        }
    }

    /**
     * Corresponds to 6000-Write-Proposal.
     */
    private void writeProposal(BufferedWriter writer) throws IOException {
        try {
            writer.write(prpRecord.toRecordString());
            writer.newLine();
            wsProposalStatus = "00";
        } catch (IOException e) {
            wsProposalStatus = "99"; // Generic error status
            System.out.println("** ERROR **");
            System.out.println("WRITE PROPOSAL Failed.");
            System.out.println("File Status: " + wsProposalStatus);
            throw new RuntimeException("Failed to write to PROPOSAL file.", e);
        }
    }

    /**
     * Corresponds to 6100-Write-R1.
     */
    private void writeR1(BufferedWriter writer) throws IOException {
        if (r1LineCount + r1LineAdvance > r1MaxLines) {
            writeR1PageHeader(writer);
        }
        writeR1Detail(writer);
    }

    /**
     * Corresponds to 6101-Setup-R1.
     */
    private void setupR1() {
        currentDate = LocalDate.now();
    }

    /**
     * Corresponds to 6110-Write-R1-Page-Header.
     */
    private void writeR1PageHeader(BufferedWriter writer) throws IOException {
        r1PageCount++;
        String pageCountStr = PAGE_COUNT_FORMAT.format(r1PageCount);
        String dateStr = currentDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));

        writer.write('\f'); // Form feed for new page

        StringBuilder header = new StringBuilder(132);
        header.append("Date: ").append(dateStr);
        header.append(" ".repeat(21));
        header.append("Artist Request for Proposal Report");
        header.append(" ".repeat(49));
        header.append("Page: ");
        header.append(String.format("%3s", pageCountStr));
        writer.write(String.format("%-132s", header.toString()));
        writer.newLine();
        writer.newLine(); // AFTER ADVANCING 2

        writer.write(String.format("%-132s", "Account  Music  Musician's                  Music                 In/Out"));
        writer.newLine();
        writer.write(String.format("%-132s", "Number   Genre  Last Name       First Name      Instrument   Quality    Country   Total Price  Shipping     Tax"));
        writer.newLine();
        writer.write(String.format("%-132s", "======== ====== =============== =============== ============ ========== =======  ============ ========= ========"));
        writer.newLine();

        r1LineCount = 5;
    }

    /**
     * Corresponds to 6120-Write-R1-Detail.
     */
    private void writeR1Detail(BufferedWriter writer) throws IOException {
        for (int i = 0; i < r1LineAdvance - 1; i++) {
            writer.newLine();
        }

        StringBuilder sb = new StringBuilder(132);
        sb.append(String.format("%-8s", r1ArtistAcctNo)).append(" ");
        sb.append(String.format("%-6s", r1ArtistMusicalGenre)).append(" ");
        sb.append(String.format("%-15s", r1MusicianLname)).append(" ");
        sb.append(String.format("%-15s", r1MusicianFname)).append(" ");
        sb.append(String.format("%-12s", r1MusicianInstrumentType)).append(" ");
        sb.append(String.format("%-12s", r1InstrumentQuality)).append(" ");
        sb.append(String.format("%-3s", r1ShipTo)).append("   ");
        sb.append(String.format("%13s", COST_FORMAT.format(r1CostPerInstrument))).append(" ");
        sb.append(String.format("%10s", SHIPPING_FORMAT.format(r1ShippingCost))).append(" ");
        sb.append(String.format("%8s", TAX_FORMAT.format(r1Tax)));

        writer.write(String.format("%-132s", sb.toString()));
        writer.newLine();

        r1LineCount += r1LineAdvance;
    }

    /**
     * Corresponds to 6130-Write-R1-Footer.
     */
    private void writeR1Footer(BufferedWriter writer) throws IOException {
        if (r1LineCount + 3 > r1MaxLines) {
            writeR1PageHeader(writer);
        }
        writer.newLine(); // For AFTER ADVANCING 2 LINES

        String footer = String.format("Number of Proposals in this Report:  %s",
            TOTAL_RECS_FORMAT.format(wsFin1RecordCnt));
        writer.write(String.format("%-132s", footer));
        writer.newLine();

        displayEojMessages();
    }

    /**
     * Corresponds to 6140-Display-EOJ-Messages.
     */
    private void displayEojMessages() {
        System.out.println("*** Program WS81C - End of Run Messages");
    }
    //</editor-fold>

    //<editor-fold desc="Utility Methods">
    /**
     * Helper method to format a BigDecimal into a fixed-length string without a decimal point.
     * e.g., 123.45 with (integerPart=7, decimalPart=2) becomes "000012345".
     */
    private static String formatDecimal(BigDecimal value, int integerPart, int decimalPart) {
        String formatted = value.setScale(decimalPart, RoundingMode.HALF_UP)
                                .toPlainString()
                                .replace(".", "");
        return String.format("%0" + (integerPart + decimalPart) + "d", new java.math.BigInteger(formatted));
    }

    /**
     * Entry point of the application.
     */
    public static void main(String[] args) {
        createDummyInputFile();
        new Favrfp().run();
    }

    /**
     * Creates a dummy input file for testing purposes if it doesn't exist.
     */
    private static void createDummyInputFile() {
        File rfpin = new File("RFPIN.DAT");
        if (!rfpin.exists()) {
            System.out.println("Creating dummy input file: RFPIN.DAT");
            try (PrintWriter writer = new PrintWriter(rfpin)) {
                writer.println("ACCT0001ROCK      DOE             JOHN            KEYS  N1000000IN CUSTINFO1          ");
                writer.println("ACCT0002JAZZ      SMITH           JANE            GUITARU0500000OUTCUSTINFO2          ");
                writer.println("ACCT0003FUSION    BROWN           CHARLIE         DRUMSP1500000IN CUSTINFO3          ");
                writer.println("ACCT0004ROCK      LENNON          JOHN            VOCALSN0150000OUTSOME INFO HERE     ");
                writer.println("ACCT0005JAZZ      DAVIS           MILES           PERC U0075000IN MORE INFO HERE    ");
            } catch (IOException e) {
                System.err.println("Could not create dummy RFPIN.DAT file.");
            }
        }
    }
    //</editor-fold>
}