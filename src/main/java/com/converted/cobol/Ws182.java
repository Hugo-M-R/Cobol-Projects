package com.converted.cobol;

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
 * Convertido de: WS182
 * Description: One Level Control Break reporting program.
 */
public class Ws182 {

    //<editor-fold desc="Data Division - File Section">

    /**
     * Represents the record structure for the ACCTREC file.
     * FD: ACCTREC
     */
    static class FdAccountRecord {
        int yearTermStart;      // PIC 9(04)
        int yearTermEnd;        // PIC 9(04)
        BigDecimal salary;      // PIC 9(7)V99 COMP-3
        BigDecimal netWorth;    // PIC 9(7)V99 COMP-3
        String lastName;        // PIC X(20)
        String firstName;       // PIC X(15)
        String address;         // PIC X(25)
        String city;            // PIC X(20)
        String state;           // PIC X(20)
        String text;            // PIC X(50)
        // FILLER               // PIC X(02)

        /**
         * Parses a fixed-width string line into an FdAccountRecord object.
         * Note: COMP-3 fields are interpreted as text representations (e.g., "005000000" for 50000.00)
         * as the file is treated as LINE SEQUENTIAL.
         */
        public static FdAccountRecord parse(String line) {
            FdAccountRecord rec = new FdAccountRecord();
            int offset = 0;

            rec.yearTermStart = Integer.parseInt(line.substring(offset, offset + 4));
            offset += 4;
            rec.yearTermEnd = Integer.parseInt(line.substring(offset, offset + 4));
            offset += 4;
            rec.salary = parseDecimal(line.substring(offset, offset + 9), 2);
            offset += 9;
            rec.netWorth = parseDecimal(line.substring(offset, offset + 9), 2);
            offset += 9;
            rec.lastName = line.substring(offset, offset + 20);
            offset += 20;
            rec.firstName = line.substring(offset, offset + 15);
            offset += 15;
            rec.address = line.substring(offset, offset + 25);
            offset += 25;
            rec.city = line.substring(offset, offset + 20);
            offset += 20;
            rec.state = line.substring(offset, offset + 20);
            offset += 20;
            rec.text = line.substring(offset, offset + 50);
            // offset += 50;
            // Final 2 bytes are filler
            return rec;
        }

        private static BigDecimal parseDecimal(String s, int scale) {
            String integral = s.substring(0, s.length() - scale);
            String fractional = s.substring(s.length() - scale);
            return new BigDecimal(integral + "." + fractional);
        }
    }
    //</editor-fold>

    //<editor-fold desc="Data Division - Working Storage">

    // WS-FILE-STATUS
    private String wsAcctrecStatus = "00";
    private boolean wsAcctrecEof = false;
    private String wsReportStatus = "00";

    // WS-File-Counters
    private int fdAcctrecRecordCnt = 0;
    private int fdReportRecordCnt = 0;

    // WS-Program-Storage
    private BigDecimal wsTotalSalary = BigDecimal.ZERO;
    private BigDecimal wsTotalNetWorth = BigDecimal.ZERO;
    private BigDecimal wsHighSalary = BigDecimal.ZERO;
    private String wsHighSalaryName = "";
    private BigDecimal wsLowSalary = new BigDecimal("999999999.99");
    private String wsLowSalaryName = "";

    // WS-CB-Hold-Storage (Control Break)
    private String wsCbState = "";
    private BigDecimal wsCbTotalSalary = BigDecimal.ZERO;
    private BigDecimal wsCbTotalNetWorth = BigDecimal.ZERO;

    // R1-Storage (Report variables)
    private static final int R1_MAX_LINES = 60;
    private int r1LineCount = 0;
    private int r1LineAdvance = 0;
    private int r1PageCount = 0;
    private int r1LinesWritten = 0;

    // Report header variables from CURRENT-DATE
    private String r1HdrYy;
    private String r1HdrMm;
    private String r1HdrDd;
    private String r1ReportName;

    // Current record being processed
    private FdAccountRecord currentRecord;

    // File handlers
    private BufferedReader acctrecReader;
    private BufferedWriter rptfileWriter;

    // Formatting constants for PIC clauses
    private static final DecimalFormat CURRENCY_FORMAT = new DecimalFormat("$#,##0.00");
    private static final DecimalFormat ACCUM_SALARY_FORMAT = new DecimalFormat("$#,##0");
    private static final DecimalFormat PAGE_COUNT_FORMAT = new DecimalFormat("###0");
    private static final DecimalFormat CB_TOTAL_FORMAT = new DecimalFormat("$$$,$$$,$$0.00");
    private static final DecimalFormat FT_TOTAL_FORMAT = new DecimalFormat("$$$,$$$,$$0.00");
    //</editor-fold>

    /**
     * Main execution method, equivalent to the COBOL program's entry point.
     */
    public void run() {
        try (
            BufferedReader acctrec = new BufferedReader(new FileReader("ACCTREC"));
            BufferedWriter rptfile = new BufferedWriter(new FileWriter("RPTFILE"))
        ) {
            this.acctrecReader = acctrec;
            this.rptfileWriter = rptfile;
            
            mainline();

        } catch (IOException e) {
            System.err.println("An I/O error occurred: " + e.getMessage());
            e.printStackTrace();
        }
    }

    //<editor-fold desc="Procedure Division - Main Logic">

    /**
     * PROCEDURE DIVISION.
     * 0000-Mainline.
     */
    private void mainline() throws IOException {
        perform1000BeginJob();
        perform2000Process();
        perform3000EndJob();
    }

    /**
     * 1000-Begin-Job.
     */
    private void perform1000BeginJob() throws IOException {
        // OPEN statements are handled by try-with-resources
        perform5000ReadAcctrec();
        if (!wsAcctrecEof) {
            perform6101SetupR1();
            perform6110WriteR1PageHeader();
            perform2120SetupCbFields();
        }
    }

    /**
     * 2000-Process.
     */
    private void perform2000Process() throws IOException {
        // PERFORM UNTIL WS-ACCTREC-EOF
        while (!wsAcctrecEof) {
            if ("00".equals(wsAcctrecStatus)) {
                // IF FD-State NOT = WS-CB-State
                if (!currentRecord.state.trim().equals(wsCbState.trim())) {
                    perform2100MainBreak();
                }
                perform2900DetailLine();
                perform5000ReadAcctrec();
            } else {
                // Break on non-good status other than EOF
                break;
            }
        }
        
        // After the loop, print the footer for the last group if any records were processed
        if (fdAcctrecRecordCnt > 0) {
            perform2110PrintMainFooter();
        }
    }

    /**
     * 3000-End-Job.
     */
    private void perform3000EndJob() throws IOException {
        if (fdAcctrecRecordCnt > 0) {
            BigDecimal r1FtAvgSalary = BigDecimal.ZERO;
            if (fdAcctrecRecordCnt > 0) {
                r1FtAvgSalary = wsTotalSalary.divide(new BigDecimal(fdAcctrecRecordCnt), 2, RoundingMode.HALF_UP);
            }
            perform6130WriteR1Footer(wsTotalSalary, wsHighSalaryName, wsLowSalaryName, r1FtAvgSalary);
        }
        // CLOSE statements are handled by try-with-resources
    }
    //</editor-fold>

    //<editor-fold desc="Procedure Division - Paragraphs">

    /**
     * 2100-Main-Break.
     */
    private void perform2100MainBreak() throws IOException {
        perform2110PrintMainFooter();
        perform2120SetupCbFields();
    }

    /**
     * 2110-Print-Main-Footer.
     */
    private void perform2110PrintMainFooter() throws IOException {
        String line = formatCbLine1(wsCbState, wsCbTotalSalary, wsCbTotalNetWorth);
        r1LineAdvance = 2;
        perform6100WriteR1(line);
    }

    /**
     * 2120-Setup-CB-Fields.
     */
    private void perform2120SetupCbFields() {
        // INITIALIZE WS-CB-Hold-Storage.
        wsCbTotalSalary = BigDecimal.ZERO;
        wsCbTotalNetWorth = BigDecimal.ZERO;
        // MOVE FD-State TO WS-CB-State.
        wsCbState = currentRecord.state;
    }

    /**
     * 2900-Detail-Line.
     */
    private void perform2900DetailLine() throws IOException {
        perform2910PrintDetailLine();
    }

    /**
     * 2910-Print-Detail-Line.
     */
    private void perform2910PrintDetailLine() throws IOException {
        // STRING FD-First-Name, " ", FD-Last-Name ...
        String r1NameCombined = String.format("%s %s", currentRecord.firstName.trim(), currentRecord.lastName.trim());
        
        // ADD FD-Salary TO WS-CB-Total-Salary, WS-Total-Salary
        wsCbTotalSalary = wsCbTotalSalary.add(currentRecord.salary);
        wsTotalSalary = wsTotalSalary.add(currentRecord.salary);
        
        // ADD FD-Net-Worth TO WS-CB-Total-Net-Worth, WS-Total-Net-Worth
        wsCbTotalNetWorth = wsCbTotalNetWorth.add(currentRecord.netWorth);
        wsTotalNetWorth = wsTotalNetWorth.add(currentRecord.netWorth);
        
        // COMPUTE R1-Salary-Accum ROUNDED = FD-Salary * (FD-Year-Term-End - FD-Year-Term-Start)
        BigDecimal years = new BigDecimal(currentRecord.yearTermEnd - currentRecord.yearTermStart);
        BigDecimal r1SalaryAccum = currentRecord.salary.multiply(years).setScale(0, RoundingMode.HALF_UP);
        
        // Check for lowest salary
        if (currentRecord.salary.compareTo(wsLowSalary) < 0) {
            wsLowSalary = currentRecord.salary;
            wsLowSalaryName = r1NameCombined;
        }
        
        // Check for highest salary
        if (currentRecord.salary.compareTo(wsHighSalary) > 0) {
            wsHighSalary = currentRecord.salary;
            wsHighSalaryName = r1NameCombined;
        }
        
        String line = formatDetailLine1(currentRecord.state, r1NameCombined, currentRecord.yearTermStart,
                                        currentRecord.yearTermEnd, currentRecord.salary, currentRecord.netWorth, r1SalaryAccum);
        
        r1LineAdvance = 1;
        perform6100WriteR1(line);
    }

    /**
     * 5000-Read-ACCTREC.
     */
    private void perform5000ReadAcctrec() throws IOException {
        String line = acctrecReader.readLine();
        if (line == null) {
            // AT END SET WS-ACCTREC-EOF TO TRUE
            wsAcctrecEof = true;
            wsAcctrecStatus = "10"; // Standard EOF status
        } else {
            // IF WS-ACCTREC-Good
            wsAcctrecStatus = "00";
            currentRecord = FdAccountRecord.parse(line);
            fdAcctrecRecordCnt++;
        }
        // The COBOL error handling for non-EOF errors is replaced by Java's IOException mechanism.
    }

    /**
     * 6100-Write-R1.
     */
    private void perform6100WriteR1(String printLine) throws IOException {
        if (r1LineCount + r1LineAdvance > R1_MAX_LINES) {
            perform6110WriteR1PageHeader();
        }
        perform6120WriteR1Detail(printLine);
    }

    /**
     * 6101-Setup-R1.
     */
    private void perform6101SetupR1() {
        LocalDate today = LocalDate.now();
        r1HdrYy = String.valueOf(today.getYear());
        r1HdrMm = String.format("%02d", today.getMonthValue());
        r1HdrDd = String.format("%02d", today.getDayOfMonth());
        r1ReportName = "A124";
    }

    /**
     * 6110-Write-R1-Page-Header.
     */
    private void perform6110WriteR1PageHeader() throws IOException {
        r1PageCount++;
        
        // WRITE FD-Report-Record AFTER ADVANCING PAGE.
        if (r1PageCount > 1) {
            rptfileWriter.write("\f"); // Form feed for new page
        }
        rptfileWriter.write(formatPageHeader());
        rptfileWriter.newLine();
        
        // WRITE FD-Report-Record AFTER ADVANCING 2 LINES.
        rptfileWriter.newLine();
        rptfileWriter.write(formatColumnHeader1());
        rptfileWriter.newLine();
        
        // WRITE FD-Report-Record AFTER ADVANCING 1 LINES.
        rptfileWriter.write(formatColumnHeader2());
        rptfileWriter.newLine();
        
        r1LineCount = 4; // Header, blank, col1, col2
    }

    /**
     * 6120-Write-R1-Detail.
     */
    private void perform6120WriteR1Detail(String printLine) throws IOException {
        // AFTER ADVANCING R1-Line-Advance LINES.
        for (int i = 0; i < r1LineAdvance; i++) {
            rptfileWriter.newLine();
        }
        rptfileWriter.write(printLine);
        
        r1LineCount += r1LineAdvance + 1; // +1 for the line itself
        r1LinesWritten++;
    }

    /**
     * 6130-Write-R1-Footer.
     */
    private void perform6130WriteR1Footer(BigDecimal totalSalary, String highestName, String lowestName, BigDecimal avgSalary) throws IOException {
        if (r1LineCount + 5 > R1_MAX_LINES) {
            perform6110WriteR1PageHeader();
        }
        
        rptfileWriter.newLine(); // Blank line before footers
        rptfileWriter.newLine();
        rptfileWriter.write(formatFooter1(totalSalary));
        rptfileWriter.newLine();
        rptfileWriter.write(formatFooter2(highestName));
        rptfileWriter.newLine();
        rptfileWriter.write(formatFooter3(lowestName));
        rptfileWriter.newLine();
        rptfileWriter.write(formatFooter4(avgSalary));
        rptfileWriter.newLine();
        
        perform6140DisplayEojMessages();
    }

    /**
     * 6140-Display-EOJ-Messages.
     */
    private void perform6140DisplayEojMessages() {
        System.out.println("*** Program WS182 - End of Run ***");
    }
    //</editor-fold>

    //<editor-fold desc="Formatting and Utility Methods">

    private String padRight(String s, int n) {
        return String.format("%-" + n + "s", s == null ? "" : s);
    }

    private String padLeft(String s, int n) {
        return String.format("%" + n + "s", s == null ? "" : s);
    }

    private String formatPageHeader() {
        String date = String.format("%s/%s/%s", r1HdrYy, r1HdrMm, r1HdrDd);
        String page = padLeft(PAGE_COUNT_FORMAT.format(r1PageCount), 4);
        return String.format("Report: %-4s%33s%s%14s%s%12sPage %s",
            r1ReportName, " ", "Presidents Broken Out by State of Birth", " ", date, " ", page);
    }

    private String formatColumnHeader1() {
        return "State             President                           Elected Thru        Salary      Net Worth   Salary-Accum";
    }

    private String formatColumnHeader2() {
        return "================= =================================== ======= ===== ============= ============= ==============";
    }

    private String formatDetailLine1(String state, String name, int start, int end, BigDecimal salary, BigDecimal netWorth, BigDecimal accum) {
        return new StringBuilder()
            .append(padRight(state.trim(), 18))
            .append(padRight(name, 36))
            .append(padRight(String.valueOf(start), 8))
            .append(padRight(String.valueOf(end), 6))
            .append(padLeft(CURRENCY_FORMAT.format(salary), 14))
            .append(padLeft(CURRENCY_FORMAT.format(netWorth), 14))
            .append(padLeft(ACCUM_SALARY_FORMAT.format(accum), 15))
            .toString();
    }

    private String formatCbLine1(String state, BigDecimal totalSalary, BigDecimal totalNetWorth) {
        return new StringBuilder()
            .append("Sub Totals:   ")
            .append(padRight(state.trim(), 22)) // 2 + 17 + 5
            .append(padRight("Salary | Net Worth:", 29))
            .append(padLeft(CB_TOTAL_FORMAT.format(totalSalary), 16))
            .append(" ")
            .append(padLeft(CB_TOTAL_FORMAT.format(totalNetWorth), 16))
            .toString();
    }

    private String formatFooter1(BigDecimal totalSalary) {
        return "      Total of All Presidents Salaries:  " + FT_TOTAL_FORMAT.format(totalSalary);
    }

    private String formatFooter2(String highestName) {
        return "     President with the Highest Salary:  " + padRight(highestName, 35);
    }

    private String formatFooter3(String lowestName) {
        return "      President with the Lowest Salary:  " + padRight(lowestName, 35);
    }

    private String formatFooter4(BigDecimal avgSalary) {
        return "     Average Salary for all Presidents:  " + FT_TOTAL_FORMAT.format(avgSalary);
    }
    //</editor-fold>

    /**
     * Ponto de entrada.
     */
    public static void main(String[] args) {
        new Ws182().run();
    }
}