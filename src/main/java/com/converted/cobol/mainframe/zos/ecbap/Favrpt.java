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

/**
 * Convertido de: FAVRPT
 * REMARKS: This program reads a file of favorite artists and generates a formatted report.
 */
public class Favrpt {

    //<editor-fold desc="File and Record Structures">

    /**
     * Represents the input file record structure.
     * COBOL: FD FAVIN / 01 FAV-RECORD
     */
    static class FavRecord {
        String fiGroupName;              // PIC X(30)
        int fiNumberOfMusicians;         // PIC 9(02)
        String fiMusicalGenre;           // PIC X(12)
        BigDecimal fiCdCost;             // PIC 9(3)V99
        BigDecimal fiShippingCost;       // PIC 9(2)V99
        BigDecimal fiTax;                // PIC 9(2)V99
        String fiGroupIsStillTogether;   // PIC X

        /**
         * Parses a fixed-width string line into a FavRecord object.
         * Total length: 58 characters.
         */
        public static FavRecord parse(String line) {
            FavRecord rec = new FavRecord();
            rec.fiGroupName = line.substring(0, 30);
            rec.fiNumberOfMusicians = Integer.parseInt(line.substring(30, 32));
            rec.fiMusicalGenre = line.substring(32, 44);
            rec.fiCdCost = new BigDecimal(line.substring(44, 49)).movePointLeft(2);
            rec.fiShippingCost = new BigDecimal(line.substring(49, 53)).movePointLeft(2);
            rec.fiTax = new BigDecimal(line.substring(53, 57)).movePointLeft(2);
            rec.fiGroupIsStillTogether = line.substring(57, 58);
            return rec;
        }
    }

    /**
     * Represents a temporary data holder.
     * COBOL: 01 FAVOUT-RECORD
     */
    static class FavoutRecord {
        String foGroupName;
        int foNumberOfMusicians;
        String foMusicalGenre;
        BigDecimal foShippingCost;
        BigDecimal foTax;
        String foGroupIsStillTogether;
    }

    /**
     * Represents the detail line of the report.
     * COBOL: 01 R1-Detail-Line
     */
    static class R1DetailLine {
        String r1GroupName;
        int r1NoOfMusicians;
        String r1MusicalGenre;
        BigDecimal r1CdCost;
        BigDecimal r1ShippingCost;
        BigDecimal r1Tax;
        BigDecimal r1TotalSale;
    }
    //</editor-fold>

    //<editor-fold desc="Constants">
    private static final String FAVIN_FILENAME = "favin.dat.txt";
    private static final String FAVOUT_FILENAME = "fav-report.rpt";

    // COBOL: R1-Column-Header1
    private static final String R1_COLUMN_HEADER1 =
        "Artist                        " + "   " +
        "Number of " + "  " +
        "Musical   " + "     " +
        "CD     " + "  " +
        "SHIP    " + "   " +
        "Tax     " + "   " +
        "Total     ";

    // COBOL: R1-Column-Header2
    private static final String R1_COLUMN_HEADER2 =
        "Name                          " + "   " +
        "Musicians " + "  " +
        "Genre     " + "    " +
        "Cost    " + "  " +
        "Cost    " + "              " +
        "Cost      ";

    // COBOL: R1-Column-Header3
    private static final String R1_COLUMN_HEADER3 =
        "==============================" + "   " +
        "=========" + "   " +
        "=========" + "   " +
        "========" + "  " +
        "========" + "  " +
        "=========" + "  " +
        "==========";
    //</editor-fold>

    //<editor-fold desc="Working Storage Variables">
    // COBOL: WS-FILE-STATUS
    private String wsFavinStatus = "00"; // 88 WS-Favin-Okay

    // COBOL: WS-Counters
    private int wsFiRecordCnt = 0;
    private BigDecimal wsGrossRevenue = BigDecimal.ZERO;
    private BigDecimal wsTotalSale = BigDecimal.ZERO;
    private BigDecimal wsHighestSale = BigDecimal.ZERO;
    private BigDecimal wsLowestSale = BigDecimal.ZERO;

    // COBOL: R1-Counters
    private static final int R1_MAX_LINES = 60;
    private int r1LineCount = 0;
    private int r1LineAdvance = 0;
    private int r1PageCount = 0;

    // Data Record objects
    private FavRecord favRecord;
    private final FavoutRecord favoutRecord = new FavoutRecord();
    private final R1DetailLine r1DetailLine = new R1DetailLine();

    // COBOL: CURRENT-DATE-AND-TIME (used for R1-HDR-DATE)
    private int r1HdrYy;
    private int r1HdrMm;
    private int r1HdrDd;

    // File I/O handlers
    private BufferedReader favinReader;
    private BufferedWriter favReportWriter;
    //</editor-fold>

    /**
     * Main execution method, equivalent to the COBOL main procedure.
     */
    public void run() {
        // COBOL: OPEN INPUT/OUTPUT and CLOSE are handled by try-with-resources
        try (BufferedReader reader = new BufferedReader(new FileReader(FAVIN_FILENAME));
             BufferedWriter writer = new BufferedWriter(new FileWriter(FAVOUT_FILENAME))) {

            this.favinReader = reader;
            this.favReportWriter = writer;

            perform0000Mainline();

        } catch (IOException e) {
            System.err.println("An I/O error occurred: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * COBOL: 0000-Mainline
     */
    private void perform0000Mainline() throws IOException {
        perform1000BeginJob();
        perform2000Process();
        perform3000EndJob();
    }

    /**
     * COBOL: 1000-Begin-Job
     */
    private void perform1000BeginJob() throws IOException {
        perform6101SetupR1();
        perform6110WriteR1PageHeader();
        perform5100ReadFavin();
        perform1010InitializeCounters();
    }

    /**
     * COBOL: 1010-Initalize-Counters
     */
    private void perform1010InitializeCounters() {
        if (isFavinOkay()) {
            // COMPUTE WS-Highest-Sale WS-Lowest-Sale = FI-CD-Cost + FI-Shipping-Cost + FI-Tax
            BigDecimal initialSale = favRecord.fiCdCost
                .add(favRecord.fiShippingCost)
                .add(favRecord.fiTax);
            wsHighestSale = initialSale;
            wsLowestSale = initialSale;
        }
    }

    /**
     * COBOL: 2000-Process
     */
    private void perform2000Process() throws IOException {
        // PERFORM 2010-Move-Favin-Values UNTIL WS-Favin-EOF
        while (isFavinOkay()) {
            perform2010MoveFavinValues();
        }
    }

    /**
     * COBOL: 2010-Move-Favin-Values
     */
    private void perform2010MoveFavinValues() throws IOException {
        // MOVE FI-* TO FO-* and R1-*
        favoutRecord.foGroupName = favRecord.fiGroupName;
        r1DetailLine.r1GroupName = favRecord.fiGroupName;

        favoutRecord.foNumberOfMusicians = favRecord.fiNumberOfMusicians;
        r1DetailLine.r1NoOfMusicians = favRecord.fiNumberOfMusicians;

        favoutRecord.foMusicalGenre = favRecord.fiMusicalGenre;
        r1DetailLine.r1MusicalGenre = favRecord.fiMusicalGenre;

        r1DetailLine.r1CdCost = favRecord.fiCdCost;

        favoutRecord.foShippingCost = favRecord.fiShippingCost;
        r1DetailLine.r1ShippingCost = favRecord.fiShippingCost;

        favoutRecord.foTax = favRecord.fiTax;
        r1DetailLine.r1Tax = favRecord.fiTax;

        favoutRecord.foGroupIsStillTogether = favRecord.fiGroupIsStillTogether;

        // COMPUTE WS-Total-Sale = FI-CD-Cost + FI-Shipping-Cost + FI-Tax
        wsTotalSale = favRecord.fiCdCost
            .add(favRecord.fiShippingCost)
            .add(favRecord.fiTax);

        perform2020CheckHighLowSales();

        r1DetailLine.r1TotalSale = wsTotalSale;
        wsGrossRevenue = wsGrossRevenue.add(wsTotalSale);

        r1LineAdvance = 1;
        perform6100WriteR1();

        perform5100ReadFavin();
    }

    /**
     * COBOL: 2020-Check-High-Low-Sales
     */
    private void perform2020CheckHighLowSales() {
        if (wsTotalSale.compareTo(wsHighestSale) > 0) {
            wsHighestSale = wsTotalSale;
        }
        if (wsTotalSale.compareTo(wsLowestSale) < 0) {
            wsLowestSale = wsTotalSale;
        }
    }

    /**
     * COBOL: 3000-End-Job
     */
    private void perform3000EndJob() throws IOException {
        BigDecimal avgSale = BigDecimal.ZERO;
        if (wsFiRecordCnt > 0) {
            // COMPUTE R1-Avg-Sale = WS-Gross-Revenue / WS-FI-Record-Cnt
            avgSale = wsGrossRevenue.divide(new BigDecimal(wsFiRecordCnt), 2, RoundingMode.HALF_UP);
        }
        perform6130WriteR1Footer(avgSale);
    }

    /**
     * COBOL: 5100-Read-FAVIN
     */
    private void perform5100ReadFavin() throws IOException {
        String line = favinReader.readLine();
        if (line == null) {
            // AT END SET WS-Favin-EOF TO TRUE
            wsFavinStatus = "10";
        } else {
            wsFavinStatus = "00";
            favRecord = FavRecord.parse(line);
            wsFiRecordCnt++;
        }
    }

    /**
     * COBOL: 6100-Write-R1
     */
    private void perform6100WriteR1() throws IOException {
        if (r1LineCount + r1LineAdvance > R1_MAX_LINES) {
            perform6110WriteR1PageHeader();
        }
        perform6120WriteR1Detail();
    }

    /**
     * COBOL: 6101-Setup-R1
     */
    private void perform6101SetupR1() {
        // MOVE FUNCTION CURRENT-DATE TO CURRENT-DATE-AND-TIME
        LocalDate today = LocalDate.now();
        r1HdrYy = today.getYear();
        r1HdrMm = today.getMonthValue();
        r1HdrDd = today.getDayOfMonth();
    }

    /**
     * COBOL: 6110-Write-R1-Page-Header
     */
    private void perform6110WriteR1PageHeader() throws IOException {
        r1PageCount++;
        
        // R1-Page-Header
        String headerLine = String.format("Date: %04d-%02d-%02d%20s%s",
            r1HdrYy, r1HdrMm, r1HdrDd, "", "Favorite Artists Report");

        // WRITE Print-Line FROM R1-Page-Header AFTER ADVANCING PAGE
        if (r1PageCount > 1) {
            favReportWriter.write('\f');
        }
        writeLine(headerLine, 1);

        // WRITE Print-Line FROM R1-Column-Header1 AFTER ADVANCING 2
        writeLine(R1_COLUMN_HEADER1, 2);
        // WRITE Print-Line FROM R1-Column-Header2 AFTER ADVANCING 1
        writeLine(R1_COLUMN_HEADER2, 1);
        // WRITE Print-Line FROM R1-Column-Header3 AFTER ADVANCING 1
        writeLine(R1_COLUMN_HEADER3, 1);

        r1LineCount = 5; // 1 for header + 1 blank + 3 for columns
    }

    /**
     * COBOL: 6120-Write-R1-Detail
     */
    private void perform6120WriteR1Detail() throws IOException {
        String detailLineFormatted = formatDetailLine(r1DetailLine);
        writeLine(detailLineFormatted, r1LineAdvance);
        r1LineCount += r1LineAdvance;
    }

    /**
     * COBOL: 6130-Write-R1-Footer
     */
    private void perform6130WriteR1Footer(BigDecimal avgSale) throws IOException {
        if (r1LineCount + 5 > R1_MAX_LINES) {
            perform6110WriteR1PageHeader();
        }

        // R1-Footer1
        String footer1 = "Number of Artists in this Report:  " + formatSmallCount(wsFiRecordCnt);
        writeLine(footer1, 2);

        // R1-Footer2
        String footer2 = "                   Gross Revenue:  " + formatTotalCurrency(wsGrossRevenue);
        writeLine(footer2, 1);

        // R1-Footer3
        String footer3 = "                 Average CD Sale:  " + formatTotalCurrency(avgSale);
        writeLine(footer3, 1);

        perform6140DisplayEojMessages();
    }

    /**
     * COBOL: 6140-Display-EOJ-Messages
     */
    private void perform6140DisplayEojMessages() {
        System.out.println("*** Program WS72O - End of Run Messages");
        System.out.println("Highest Sale:  " + formatTotalCurrency(wsHighestSale));
        System.out.println(" Lowest Sale:  " + formatTotalCurrency(wsLowestSale));
    }

    //<editor-fold desc="Utility and Formatting Methods">

    private boolean isFavinOkay() {
        return "00".equals(wsFavinStatus);
    }

    private void writeLine(String content, int advance) throws IOException {
        for (int i = 0; i < advance - 1; i++) {
            favReportWriter.newLine();
        }
        favReportWriter.write(padRight(content, 132));
        favReportWriter.newLine();
    }

    private String formatDetailLine(R1DetailLine dl) {
        return padRight(dl.r1GroupName, 30) +
               "      " + // filler1
               padLeft(String.valueOf(dl.r1NoOfMusicians), 2) +
               "       " + // filler2
               padRight(dl.r1MusicalGenre, 10) +
               "  " + // filler3
               padLeft(formatCurrency(dl.r1CdCost), 8) +
               "  " + // filler4
               padLeft(formatCurrency(dl.r1ShippingCost), 8) +
               "   " + // filler5
               padLeft(formatCurrency(dl.r1Tax), 8) +
               "   " + // filler6
               padLeft(formatTotalCurrency(dl.r1TotalSale), 10);
    }

    // For PIC $,$$9.99
    private String formatCurrency(BigDecimal value) {
        return new DecimalFormat("$#,##0.00").format(value);
    }

    // For PIC $$,$$9.99
    private String formatTotalCurrency(BigDecimal value) {
        return new DecimalFormat("$$#,##0.00").format(value);
    }

    // For PIC ZZ9
    private String formatSmallCount(int value) {
        return new DecimalFormat("##0").format(value);
    }

    private static String padRight(String s, int n) {
        if (s == null) s = "";
        return String.format("%-" + n + "s", s.substring(0, Math.min(s.length(), n)));
    }

    private static String padLeft(String s, int n) {
        if (s == null) s = "";
        return String.format("%" + n + "s", s.substring(0, Math.min(s.length(), n)));
    }
    //</editor-fold>

    /**
     * Entry point for the application.
     * @param args Command line arguments (not used).
     */
    public static void main(String[] args) {
        // To run this, create a 'favin.dat.txt' file with test data.
        // Example line (58 chars):
        // The Beatles                  04Rock        0159901990099Y
        // Another Band Name            05Alternative 0125002500125N
        new Favrpt().run();
    }
}