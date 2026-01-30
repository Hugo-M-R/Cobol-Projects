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
import java.time.format.DateTimeFormatter;

/**
 * Converted from: WS182
 * Description: One Level Control Break reporting program.
 */
public class Ws182 {

    // --- FILE SECTION ---

    /**
     * Represents the record structure of the ACCTREC input file.
     * FD-Account-Record
     */
    static class FdAccountRecord {
        int fdYearTermStart;
        int fdYearTermEnd;
        BigDecimal fdSalary;
        BigDecimal fdNetWorth;
        String fdLastName;
        String fdFirstName;
        String fdAddress;
        String fdCity;
        String fdState;
        String fdText;

        /**
         * Parses a fixed-width string from the input file into an FdAccountRecord object.
         * The layout is inferred from the COBOL PIC clauses.
         * Total length: 4+4+9+9+20+15+25+20+20+50+2 = 178
         */
        public static FdAccountRecord parse(String line) {
            FdAccountRecord rec = new FdAccountRecord();
            rec.fdYearTermStart = Integer.parseInt(line.substring(0, 4));
            rec.fdYearTermEnd = Integer.parseInt(line.substring(4, 8));
            // PIC 9(7)V99 is parsed from a 9-char string with an implied decimal point
            rec.fdSalary = new BigDecimal(line.substring(8, 17)).movePointLeft(2);
            rec.fdNetWorth = new BigDecimal(line.substring(17, 26)).movePointLeft(2);
            rec.fdLastName = line.substring(26, 46).trim();
            rec.fdFirstName = line.substring(46, 61).trim();
            rec.fdAddress = line.substring(61, 86).trim();
            rec.fdCity = line.substring(86, 106).trim();
            rec.fdState = line.substring(106, 126).trim();
            rec.fdText = line.substring(126, 176).trim();
            // FILLER PIC X(02) at the end is ignored
            return rec;
        }
    }

    // --- WORKING-STORAGE SECTION ---

    // File Status and Counters
    private boolean wsAcctrecEof = false;
    private int fdAcctrecRecordCnt = 0;

    // Program Storage
    private BigDecimal wsTotalSalary = BigDecimal.ZERO;
    private BigDecimal wsTotalNetWorth = BigDecimal.ZERO;
    private BigDecimal wsHighSalary = BigDecimal.ZERO;
    private String wsHighSalaryName = "";
    private BigDecimal wsLowSalary = new BigDecimal("999999999.99");
    private String wsLowSalaryName = "";

    // Control Break Hold Storage
    private String wsCbState = "";
    private BigDecimal wsCbTotalSalary = BigDecimal.ZERO;
    private BigDecimal wsCbTotalNetWorth = BigDecimal.ZERO;

    // Report Storage
    private static final int R1_MAX_LINES = 60;
    private int r1LineCount = 0;
    private int r1LineAdvance = 0;
    private int r1PageCount = 0;
    private String r1PrintLine = "";

    // Report Header Fields
    private String r1HdrYy;
    private String r1HdrMm;
    private String r1HdrDd;
    private String r1ReportName;

    // File I/O objects
    private BufferedReader acctrecReader;
    private BufferedWriter rptfileWriter;
    
    // Current record being processed
    private FdAccountRecord fdAccountRecord;

    // Formatting constants
    private static final DecimalFormat CURRENCY_FORMAT_DETAIL = new DecimalFormat("$#,##0.00");
    private static final DecimalFormat CURRENCY_FORMAT_TOTAL = new DecimalFormat("$##,###,##0.00");
    private static final DecimalFormat PAGE_COUNT_FORMAT = new DecimalFormat("###0");
    private static final DecimalFormat LARGE_INT_CURRENCY_FORMAT = new DecimalFormat("$,###,###,##0");

    // --- Main execution logic ---

    /**
     * Entry point for the program logic.
     * Manages file resources using try-with-resources.
     */
    public void run() {
        try (BufferedReader acctrecReader = new BufferedReader(new FileReader("acctrec.sort.dat.txt"));
             BufferedWriter rptfileWriter = new BufferedWriter(new FileWriter("pres-cb1-report.rpt"))) {
            
            this.acctrecReader = acctrecReader;
            this.rptfileWriter = rptfileWriter;

            mainline();

        } catch (FileNotFoundException e) {
            System.err.println("Error: Input file not found. Please create 'acctrec.sort.dat.txt'.");
        } catch (IOException e) {
            System.err.println("An I/O error occurred: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Equivalent to 0000-Mainline in COBOL.
     */
    private void mainline() throws IOException {
        perform1000BeginJob();
        perform2000Process();
        perform3000EndJob();
    }

    // --- PROCEDURE DIVISION ---

    /**
     * Equivalent to 1000-Begin-Job.
     * Initializes the program, opens files, and performs the first read.
     */
    private void perform1000BeginJob() throws IOException {
        // OPEN statements are handled by try-with-resources in run()
        perform5000ReadAcctrec();
        if (!wsAcctrecEof) {
            perform6101SetupR1();
            perform6110WriteR1PageHeader();
            perform2120SetupCbFields();
        }
    }

    /**
     * Equivalent to 2000-Process.
     * Main processing loop that reads records until EOF.
     */
    private void perform2000Process() throws IOException {
        while (!wsAcctrecEof) {
            // IF WS-ACCTREC-Good (implicit in the loop)
            if (!fdAccountRecord.fdState.equals(wsCbState)) {
                perform2100MainBreak();
                perform2900DetailLine();
            } else {
                perform2900DetailLine();
            }
            perform5000ReadAcctrec();
        }
        // After loop, print the final control break footer if any records were processed
        if (fdAcctrecRecordCnt > 0) {
            perform2110PrintMainFooter();
        }
    }

    /**
     * Equivalent to 2100-Main-Break.
     * Handles the control break logic when the state changes.
     */
    private void perform2100MainBreak() throws IOException {
        perform2110PrintMainFooter();
        perform2120SetupCbFields();
    }

    /**
     * Equivalent to 2110-Print-Main-Footer.
     * Formats and writes the subtotal line for a state.
     */
    private void perform2110PrintMainFooter() throws IOException {
        String r1CbState = padRight(wsCbState, 17);
        String r1CbTotalSalary = formatCurrency(wsCbTotalSalary, CURRENCY_FORMAT_TOTAL, 15);
        String r1CbTotalNetWorth = formatCurrency(wsCbTotalNetWorth, CURRENCY_FORMAT_TOTAL, 15);

        r1PrintLine = String.format("Sub Totals:  %-17s     Salary | Net Worth:          %s %s",
            r1CbState, r1CbTotalSalary, r1CbTotalNetWorth);
        
        r1LineAdvance = 2;
        perform6100WriteR1();
    }

    /**
     * Equivalent to 2120-Setup-CB-Fields.
     * Resets control break accumulators and sets the new state.
     */
    private void perform2120SetupCbFields() {
        // INITIALIZE WS-CB-Hold-Storage
        wsCbTotalSalary = BigDecimal.ZERO;
        wsCbTotalNetWorth = BigDecimal.ZERO;
        // MOVE FD-State TO WS-CB-State
        wsCbState = fdAccountRecord.fdState;
    }

    /**
     * Equivalent to 2900-Detail-Line.
     */
    private void perform2900DetailLine() throws IOException {
        perform2910PrintDetailLine();
    }

    /**
     * Equivalent to 2910-Print-Detail-Line.
     * Processes a single record, accumulates totals, and prints the detail line.
     */
    private void perform2910PrintDetailLine() throws IOException {
        // MOVE and STRING operations
        String r1State = padRight(fdAccountRecord.fdState, 17);
        String r1NameCombined = padRight(fdAccountRecord.fdFirstName + " " + fdAccountRecord.fdLastName, 35);
        String r1YearTermStart = String.valueOf(fdAccountRecord.fdYearTermStart);
        String r1YearTermEnd = String.valueOf(fdAccountRecord.fdYearTermEnd);

        // Accumulate totals
        wsCbTotalSalary = wsCbTotalSalary.add(fdAccountRecord.fdSalary);
        wsTotalSalary = wsTotalSalary.add(fdAccountRecord.fdSalary);
        wsCbTotalNetWorth = wsCbTotalNetWorth.add(fdAccountRecord.fdNetWorth);
        wsTotalNetWorth = wsTotalNetWorth.add(fdAccountRecord.fdNetWorth);

        // COMPUTE R1-Salary-Accum
        BigDecimal years = new BigDecimal(fdAccountRecord.fdYearTermEnd - fdAccountRecord.fdYearTermStart);
        BigDecimal r1SalaryAccum = fdAccountRecord.fdSalary.multiply(years).setScale(0, RoundingMode.HALF_UP);

        // Check for high/low salary
        if (fdAccountRecord.fdSalary.compareTo(wsLowSalary) < 0) {
            wsLowSalary = fdAccountRecord.fdSalary;
            wsLowSalaryName = r1NameCombined.trim();
        }
        if (fdAccountRecord.fdSalary.compareTo(wsHighSalary) > 0) {
            wsHighSalary = fdAccountRecord.fdSalary;
            wsHighSalaryName = r1NameCombined.trim();
        }

        // Format for printing
        String r1Salary = formatCurrency(fdAccountRecord.fdSalary, CURRENCY_FORMAT_DETAIL, 12);
        String r1NetWorth = formatCurrency(fdAccountRecord.fdNetWorth, CURRENCY_FORMAT_DETAIL, 12);
        String r1SalaryAccumFormatted = formatLargeIntCurrency(r1SalaryAccum, 14);

        // Build the detail line string
        r1PrintLine = String.format("%-17s %-35s %-4s  %-4s  %s  %s  %s",
            r1State,
            r1NameCombined,
            r1YearTermStart,
            r1YearTermEnd,
            r1Salary,
            r1NetWorth,
            r1SalaryAccumFormatted
        );

        r1LineAdvance = 1;
        perform6100WriteR1();
    }

    /**
     * Equivalent to 3000-End-Job.
     * Performs final calculations and prints the report footer.
     */
    private void perform3000EndJob() throws IOException {
        if (fdAcctrecRecordCnt > 0) {
            BigDecimal r1FtAvgSalary = wsTotalSalary.divide(new BigDecimal(fdAcctrecRecordCnt), 2, RoundingMode.HALF_UP);
            perform6130WriteR1Footer(wsTotalSalary, wsHighSalaryName, wsLowSalaryName, r1FtAvgSalary);
        }
        // CLOSE statements are handled by try-with-resources
    }

    /**
     * Equivalent to 5000-Read-ACCTREC.
     * Reads the next record from the input file.
     */
    private void perform5000ReadAcctrec() throws IOException {
        String line = acctrecReader.readLine();
        if (line == null) {
            wsAcctrecEof = true;
        } else {
            // IF WS-ACCTREC-Good
            fdAccountRecord = FdAccountRecord.parse(line);
            fdAcctrecRecordCnt++;
        }
        // The COBOL error handling for non-EOF errors is replaced by Java's IOException
    }

    /**
     * Equivalent to 6100-Write-R1.
     * Checks for page overflow before writing a line.
     */
    private void perform6100WriteR1() throws IOException {
        if (r1LineCount + r1LineAdvance > R1_MAX_LINES) {
            perform6110WriteR1PageHeader();
        }
        perform6120WriteR1Detail();
    }

    /**
     * Equivalent to 6101-Setup-R1.
     * Prepares report header information like date and report name.
     */
    private void perform6101SetupR1() {
        LocalDate today = LocalDate.now();
        r1HdrYy = today.format(DateTimeFormatter.ofPattern("yyyy"));
        r1HdrMm = today.format(DateTimeFormatter.ofPattern("MM"));
        r1HdrDd = today.format(DateTimeFormatter.ofPattern("dd"));
        r1ReportName = "A124";
    }

    /**
     * Equivalent to 6110-Write-R1-Page-Header.
     * Writes the page and column headers for the report.
     */
    private void perform6110WriteR1PageHeader() throws IOException {
        r1PageCount++;
        String r1HdrPageCount = padLeft(PAGE_COUNT_FORMAT.format(r1PageCount), 4);

        // R1-Page-Header
        String pageHeader = String.format("Report: %-4s%33sPresidents Broken Out by State of Birth%14s%s/%s/%s%12sPage %s",
            r1ReportName, "", "", r1HdrYy, r1HdrMm, r1HdrDd, "", r1HdrPageCount);
        
        // R1-Column-Header1
        String colHeader1 = "State             President                                Elected Thru          Salary      Net Worth   Salary-Accum";
        
        // R1-Column-Header2
        String colHeader2 = "================= ================================ ======= =====   ============  =============  =============";

        if (r1PageCount > 1) {
            writeLine("", 0, true); // Form feed for new page
        }
        writeLine(pageHeader, 1, false);
        writeLine(colHeader1, 2, false);
        writeLine(colHeader2, 1, false);
        
        r1LineCount = 4; // Header lines written
    }

    /**
     * Equivalent to 6120-Write-R1-Detail.
     * Writes a formatted line to the report file.
     */
    private void perform6120WriteR1Detail() throws IOException {
        writeLine(r1PrintLine, r1LineAdvance, false);
        r1LineCount += r1LineAdvance;
    }

    /**
     * Equivalent to 6130-Write-R1-Footer.
     * Writes the final summary footers at the end of the report.
     */
    private void perform6130WriteR1Footer(BigDecimal totalSalary, String highestName, String lowestName, BigDecimal avgSalary) throws IOException {
        if (r1LineCount + 5 > R1_MAX_LINES) {
            perform6110WriteR1PageHeader();
        }

        String r1FtTotalSalary = formatCurrency(totalSalary, CURRENCY_FORMAT_TOTAL, 15);
        String r1FtAvgSalary = formatCurrency(avgSalary, CURRENCY_FORMAT_TOTAL, 15);

        String footer1 = "      Total of All Presidents Salaries:  " + r1FtTotalSalary;
        String footer2 = "     President with the Highest Salary:  " + padRight(highestName, 35);
        String footer3 = "      President with the Lowest Salary:  " + padRight(lowestName, 35);
        String footer4 = "     Average Salary for all Presidents:  " + r1FtAvgSalary;

        writeLine(footer1, 2, false);
        writeLine(footer2, 1, false);
        writeLine(footer3, 1, false);
        writeLine(footer4, 1, false);

        perform6140DisplayEojMessages();
    }

    /**
     * Equivalent to 6140-Display-EOJ-Messages.
     * Displays end-of-job messages to the console.
     */
    private void perform6140DisplayEojMessages() {
        System.out.println("*** Program WS182 - End of Run ***");
    }

    // --- Utility and Formatting Methods ---

    /**
     * Writes a line to the report file, handling line advancement and page breaks.
     */
    private void writeLine(String line, int advance, boolean newPage) throws IOException {
        if (newPage) {
            rptfileWriter.write('\f');
        }
        for (int i = 0; i < advance - 1; i++) {
            rptfileWriter.newLine();
        }
        rptfileWriter.write(padRight(line, 132));
        rptfileWriter.newLine();
    }

    /**
     * Formats a BigDecimal value into a currency string, padded to a specific length.
     */
    private String formatCurrency(BigDecimal value, DecimalFormat formatter, int length) {
        return padLeft(formatter.format(value), length);
    }
    
    /**
     * Formats a BigDecimal value into a large integer currency string, padded to a specific length.
     */
    private String formatLargeIntCurrency(BigDecimal value, int length) {
        return padLeft(LARGE_INT_CURRENCY_FORMAT.format(value), length);
    }

    /**
     * Pads a string with spaces on the right to a specific length.
     */
    private String padRight(String s, int n) {
        return String.format("%-" + n + "s", s);
    }

    /**
     * Pads a string with spaces on the left to a specific length.
     */
    private String padLeft(String s, int n) {
        return String.format("%" + n + "s", s);
    }

    /**
     * Main method to run the conversion.
     */
    public static void main(String[] args) {
        new Ws182().run();
    }
}