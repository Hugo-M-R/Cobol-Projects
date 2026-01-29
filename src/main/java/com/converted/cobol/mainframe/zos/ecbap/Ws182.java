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

/**
 * Convertido de: WS182
 * Description: One Level Control Break reporting program.
 */
public class Ws182 {

    // COBOL: FILE SECTION
    /**
     * Represents the layout of a record in the ACCTREC file.
     * Based on FD-Account-Record.
     */
    private static class FdAccountRecord {
        int yearTermStart;
        int yearTermEnd;
        BigDecimal salary;
        BigDecimal netWorth;
        String lastName;
        String firstName;
        String address;
        String city;
        String state;
        String text;
        String filler1;
    }

    // COBOL: WORKING-STORAGE SECTION

    // WS-FILE-STATUS
    private String wsAcctrecStatus = "00";
    private String wsReportStatus = "00";
    private boolean wsAcctrecEof = false;

    // WS-File-Counters
    private int fdAcctrecRecordCnt = 0;
    // private int fdReportRecordCnt = 0; // Not used in COBOL logic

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
    // private int r1LinesWritten = 0; // Not used in COBOL logic

    // Report formatters
    private static final DecimalFormat PAGE_COUNT_FORMAT = new DecimalFormat("###0");
    private static final DecimalFormat SALARY_FORMAT = new DecimalFormat("$##,##0.00");
    private static final DecimalFormat NET_WORTH_FORMAT = new DecimalFormat("$##,##0.00");
    private static final DecimalFormat SALARY_ACCUM_FORMAT = new DecimalFormat("$#,###,##0");
    private static final DecimalFormat CB_TOTAL_FORMAT = new DecimalFormat("$###,###,##0.00");
    private static final DecimalFormat FT_TOTAL_FORMAT = new DecimalFormat("$###,###,##0.00");

    // File and record holders
    private FdAccountRecord currentRecord;
    private BufferedReader acctrecReader;
    private BufferedWriter rptfileWriter;

    /**
     * Main execution logic, equivalent to COBOL's 0000-Mainline.
     */
    public void run() {
        try (
            BufferedReader acctrec = new BufferedReader(new FileReader("ACCTREC"));
            BufferedWriter rptfile = new BufferedWriter(new FileWriter("RPTFILE"))
        ) {
            this.acctrecReader = acctrec;
            this.rptfileWriter = rptfile;

            beginJob();
            processRecords();
            endJob();

        } catch (IOException e) {
            System.err.println("Error during file processing: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // COBOL: PROCEDURE DIVISION

    /**
     * COBOL Paragraph: 1000-Begin-Job
     */
    private void beginJob() throws IOException {
        readAcctrec();
        setupR1();
        writeR1PageHeader();
        setupCbFields();
    }

    /**
     * COBOL Paragraph: 2000-Process
     */
    private void processRecords() throws IOException {
        while (!wsAcctrecEof) {
            // IF WS-ACCTREC-Good is implied by not being EOF
            if (!currentRecord.state.trim().equals(wsCbState.trim())) {
                mainBreak();
                detailLine();
            } else {
                detailLine();
            }
            readAcctrec();
        }
        // After loop, print the final control break footer
        printMainFooter();
    }

    /**
     * COBOL Paragraph: 3000-End-Job
     */
    private void endJob() throws IOException {
        BigDecimal r1FtAvgSalary;
        if (fdAcctrecRecordCnt > 0) {
            r1FtAvgSalary = wsTotalSalary.divide(new BigDecimal(fdAcctrecRecordCnt), 2, RoundingMode.HALF_UP);
        } else {
            r1FtAvgSalary = BigDecimal.ZERO;
        }

        writeR1Footer(wsTotalSalary, wsHighSalaryName, wsLowSalaryName, r1FtAvgSalary);
        // CLOSE is handled by try-with-resources
    }

    /**
     * COBOL Paragraph: 2100-Main-Break
     */
    private void mainBreak() throws IOException {
        printMainFooter();
        setupCbFields();
    }

    /**
     * COBOL Paragraph: 2110-Print-Main-Footer
     */
    private void printMainFooter() throws IOException {
        // Don't print footer for the very first record
        if (fdAcctrecRecordCnt > 1) {
            String r1CbState = String.format("%-17s", wsCbState);
            String r1CbTotalSalary = CB_TOTAL_FORMAT.format(wsCbTotalSalary);
            String r1CbTotalNetWorth = CB_TOTAL_FORMAT.format(wsCbTotalNetWorth);

            String r1CbLine1 = String.format("Sub Totals:   %-17s     Salary | Net Worth:          %15s %15s",
                r1CbState, r1CbTotalSalary, r1CbTotalNetWorth);

            r1LineAdvance = 2;
            writeR1(r1CbLine1);
        }
    }

    /**
     * COBOL Paragraph: 2120-Setup-CB-Fields
     */
    private void setupCbFields() {
        // INITIALIZE WS-CB-Hold-Storage
        wsCbTotalSalary = BigDecimal.ZERO;
        wsCbTotalNetWorth = BigDecimal.ZERO;
        // MOVE FD-State TO WS-CB-State
        wsCbState = currentRecord.state;
    }

    /**
     * COBOL Paragraph: 2900-Detail-Line
     */
    private void detailLine() throws IOException {
        printDetailLine();
    }

    /**
     * COBOL Paragraph: 2910-Print-Detail-Line
     */
    private void printDetailLine() throws IOException {
        String r1State = String.format("%-17s", currentRecord.state.trim());

        String r1NameCombined = (currentRecord.firstName.trim() + " " + currentRecord.lastName.trim());
        r1NameCombined = String.format("%-35s", r1NameCombined);

        String r1YearTermStart = String.format("%04d", currentRecord.yearTermStart);
        String r1YearTermEnd = String.format("%04d", currentRecord.yearTermEnd);

        String r1Salary = SALARY_FORMAT.format(currentRecord.salary);
        wsCbTotalSalary = wsCbTotalSalary.add(currentRecord.salary);
        wsTotalSalary = wsTotalSalary.add(currentRecord.salary);

        String r1NetWorth = NET_WORTH_FORMAT.format(currentRecord.netWorth);
        wsCbTotalNetWorth = wsCbTotalNetWorth.add(currentRecord.netWorth);
        wsTotalNetWorth = wsTotalNetWorth.add(currentRecord.netWorth);

        BigDecimal years = new BigDecimal(currentRecord.yearTermEnd - currentRecord.yearTermStart);
        BigDecimal salaryAccum = currentRecord.salary.multiply(years).setScale(0, RoundingMode.HALF_UP);
        String r1SalaryAccum = SALARY_ACCUM_FORMAT.format(salaryAccum);

        if (currentRecord.salary.compareTo(wsLowSalary) < 0) {
            wsLowSalary = currentRecord.salary;
            wsLowSalaryName = r1NameCombined.trim();
        }
        if (currentRecord.salary.compareTo(wsHighSalary) > 0) {
            wsHighSalary = currentRecord.salary;
            wsHighSalaryName = r1NameCombined.trim();
        }

        String r1DetailLine1 = String.format("%s %s %s  %s  %13s  %13s  %15s ",
            r1State, r1NameCombined, r1YearTermStart, r1YearTermEnd, r1Salary, r1NetWorth, r1SalaryAccum);

        r1LineAdvance = 1;
        writeR1(r1DetailLine1);
    }

    /**
     * COBOL Paragraph: 5000-Read-ACCTREC
     */
    private void readAcctrec() throws IOException {
        String line = acctrecReader.readLine();
        if (line == null) {
            wsAcctrecEof = true;
            wsAcctrecStatus = "10"; // Standard COBOL EOF status
            return;
        }

        try {
            currentRecord = parseFdAccountRecord(line);
            fdAcctrecRecordCnt++;
            wsAcctrecStatus = "00";
        } catch (Exception e) {
            wsAcctrecStatus = "39"; // Or other error code
            System.err.println("** ERROR **: 5000-Read-ACCTREC");
            System.err.println("Read ACCTREC Failed. Invalid data format.");
            System.err.println("File Status: " + wsAcctrecStatus);
            System.exit(1); // Equivalent to GOBACK in error path
        }
    }

    /**
     * COBOL Paragraph: 6100-Write-R1
     */
    private void writeR1(String printLine) throws IOException {
        if (r1LineCount + r1LineAdvance > R1_MAX_LINES) {
            writeR1PageHeader();
        }
        writeR1Detail(printLine);
    }

    /**
     * COBOL Paragraph: 6101-Setup-R1
     */
    private void setupR1() {
        // This method is called once at the beginning.
        // The date and report name are now handled directly in writeR1PageHeader.
    }

    /**
     * COBOL Paragraph: 6110-Write-R1-Page-Header
     */
    private void writeR1PageHeader() throws IOException {
        r1PageCount++;
        LocalDate today = LocalDate.now();
        String r1HdrDate = today.format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String r1ReportName = "A124";
        String r1HdrPageCount = PAGE_COUNT_FORMAT.format(r1PageCount);

        String r1PageHeader = String.format("Report: %-4s %-33s %-39s %-14s %s    Page %4s",
            r1ReportName, "", "Presidents Broken Out by State of Birth", "", r1HdrDate, r1HdrPageCount);

        String r1ColumnHeader1 = "State              President                               Elected Thru          Salary       Net Worth   Salary-Accum";
        String r1ColumnHeader2 = "================= ================================ ======= =====   ============  =============  =============";

        // WRITE ... AFTER ADVANCING PAGE
        rptfileWriter.write("\f");
        rptfileWriter.write(r1PageHeader);
        rptfileWriter.newLine();

        // WRITE ... AFTER ADVANCING 2 LINES
        rptfileWriter.newLine();
        rptfileWriter.write(r1ColumnHeader1);
        rptfileWriter.newLine();

        // WRITE ... AFTER ADVANCING 1 LINES
        rptfileWriter.write(r1ColumnHeader2);
        rptfileWriter.newLine();

        r1LineCount = 4; // Header lines written
    }

    /**
     * COBOL Paragraph: 6120-Write-R1-Detail
     */
    private void writeR1Detail(String printLine) throws IOException {
        for (int i = 1; i < r1LineAdvance; i++) {
            rptfileWriter.newLine();
        }
        rptfileWriter.write(printLine);
        rptfileWriter.newLine();

        r1LineCount += r1LineAdvance;
    }

    /**
     * COBOL Paragraph: 6130-Write-R1-Footer
     */
    private void writeR1Footer(BigDecimal totalSalary, String highestName, String lowestName, BigDecimal avgSalary) throws IOException {
        if (r1LineCount + 5 > R1_MAX_LINES) {
            writeR1PageHeader();
        }

        String r1Footer1 = String.format("%-41s %15s", "      Total of All Presidents Salaries: ", FT_TOTAL_FORMAT.format(totalSalary));
        String r1Footer2 = String.format("%-41s %-35s", "     President with the Highest Salary: ", highestName);
        String r1Footer3 = String.format("%-41s %-35s", "      President with the Lowest Salary: ", lowestName);
        String r1Footer4 = String.format("%-41s %15s", "     Average Salary for all Presidents: ", FT_TOTAL_FORMAT.format(avgSalary));

        writeLine(r1Footer1, 2);
        writeLine(r1Footer2, 1);
        writeLine(r1Footer3, 1);
        writeLine(r1Footer4, 1);

        displayEojMessages();
    }

    /**
     * COBOL Paragraph: 6140-Display-EOJ-Messages
     */
    private void displayEojMessages() {
        System.out.println("*** Program WS182 - End of Run ***");
    }

    // Helper methods

    /**
     * Parses a fixed-length string line into an FdAccountRecord object.
     */
    private FdAccountRecord parseFdAccountRecord(String line) {
        FdAccountRecord rec = new FdAccountRecord();
        int pos = 0;
        rec.yearTermStart = Integer.parseInt(line.substring(pos, pos + 4)); pos += 4;
        rec.yearTermEnd = Integer.parseInt(line.substring(pos, pos + 4)); pos += 4;
        rec.salary = parsePackedDecimal(line.substring(pos, pos + 9)); pos += 9;
        rec.netWorth = parsePackedDecimal(line.substring(pos, pos + 9)); pos += 9;
        rec.lastName = line.substring(pos, pos + 20); pos += 20;
        rec.firstName = line.substring(pos, pos + 15); pos += 15;
        rec.address = line.substring(pos, pos + 25); pos += 25;
        rec.city = line.substring(pos, pos + 20); pos += 20;
        rec.state = line.substring(pos, pos + 20); pos += 20;
        rec.text = line.substring(pos, pos + 50); pos += 50;
        rec.filler1 = line.substring(pos, pos + 2);
        return rec;
    }

    /**
     * Converts a string representation of a PIC 9(7)V99 value to BigDecimal.
     * Example: "001234567" becomes 12345.67
     */
    private BigDecimal parsePackedDecimal(String s) {
        if (s.length() != 9) {
            throw new IllegalArgumentException("Packed decimal string must be 9 characters long.");
        }
        String decimalString = s.substring(0, 7) + "." + s.substring(7);
        return new BigDecimal(decimalString);
    }

    /**
     * Helper to write a line to the report with specified line advancing.
     */
    private void writeLine(String line, int advance) throws IOException {
        for (int i = 1; i < advance; i++) {
            rptfileWriter.newLine();
        }
        rptfileWriter.write(line);
        rptfileWriter.newLine();
    }

    /**
     * Entry point of the application.
     */
    public static void main(String[] args) {
        // Create dummy input files if they don't exist for testing
        try {
            createDummyFiles();
        } catch (IOException e) {
            System.err.println("Could not create dummy files for testing: " + e.getMessage());
        }
        
        new Ws182().run();
    }

    /**
     * Creates a dummy ACCTREC file for testing purposes.
     */
    private static void createDummyFiles() throws IOException {
        java.io.File acctrecFile = new java.io.File("ACCTREC");
        if (!acctrecFile.exists()) {
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(acctrecFile))) {
                // Data format: YYYYstart(4) YYYYend(4) Salary(9) NetWorth(9) LName(20) FName(15) Address(25) City(20) State(20) Text(50) Filler(2)
                writer.write("17891797000250000000250000Washington          George         Mount Vernon             Mount Vernon        Virginia            First President of the US                                 XX");
                writer.newLine();
                writer.write("17971801000250000000050000Adams               John           Quincy                   Quincy              Massachusetts       Second President                                        XX");
                writer.newLine();
                writer.write("18011809000250000002100000Jefferson           Thomas         Charlottesville          Charlottesville     Virginia            Third President, author of Declaration                  XX");
                writer.newLine();
                writer.write("18611865000250000000016000Lincoln             Abraham        Springfield              Springfield         Illinois            Sixteenth President, Civil War leader                   XX");
                writer.newLine();
                writer.write("19331945000750000000037000Roosevelt           Franklin D.    Hyde Park                Hyde Park           New York            Thirty-second President, WWII leader                    XX");
                writer.newLine();
                writer.write("19611963001000000000100000Kennedy             John F.        Brookline                Brookline           Massachusetts       Thirty-fifth President                                  XX");
                writer.newLine();
            }
        }
    }
}