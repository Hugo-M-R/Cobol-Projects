package com.converted.cobol.mainframe.zos.ecbap;

import java.io.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Convertido de: HOSPEDIT
 * Description: Program to print Hospital/Insurance Report.
 */
public class Hospedit {

    //<editor-fold desc="File and Record Structures">

    /**
     * Represents the record structure from COPY PATIENT.
     * Based on field usage in PROCEDURE DIVISION.
     */
    public record PatientRecord(
            String patientNum,        // PIC 9(5)
            String patientFName,      // PIC X(10)
            String patientLName,      // PIC X(10)
            String patientPhone,      // PIC X(10)
            String patientType,       // PIC X(1) - 'I' or 'O'
            int patientBedId,         // PIC 9(4)
            String patientDateAdmit,  // PIC X(10)
            BigDecimal patientAmtPDay,// PIC S9(5)V99
            int patientDiagCode,      // PIC 9(3)
            String patientInsType,    // PIC X(3)
            int patientStayLth,       // PIC 9(3)
            String patientInOutNet,   // PIC X(1) - 'N' or 'O'
            BigDecimal patientCoPay,  // PIC S9(5)V99
            BigDecimal patientDeduct, // PIC S9(5)V99
            BigDecimal patientTotAmt  // PIC S9(7)V99
    ) {
        public static PatientRecord parse(String line) {
            // Assuming a fixed-width layout based on field definitions
            // This layout is inferred and may need adjustment
            return new PatientRecord(
                    line.substring(0, 5),                                     // patientNum
                    line.substring(5, 15).trim(),                             // patientFName
                    line.substring(15, 25).trim(),                            // patientLName
                    line.substring(25, 35),                                   // patientPhone
                    line.substring(35, 36),                                   // patientType
                    Integer.parseInt(line.substring(36, 40)),                 // patientBedId
                    line.substring(40, 50),                                   // patientDateAdmit
                    new BigDecimal(line.substring(50, 57)).movePointLeft(2),  // patientAmtPDay
                    Integer.parseInt(line.substring(57, 60)),                 // patientDiagCode
                    line.substring(60, 63),                                   // patientInsType
                    Integer.parseInt(line.substring(63, 66)),                 // patientStayLth
                    line.substring(66, 67),                                   // patientInOutNet
                    new BigDecimal(line.substring(67, 74)).movePointLeft(2),  // patientCoPay
                    new BigDecimal(line.substring(74, 81)).movePointLeft(2),  // patientDeduct
                    new BigDecimal(line.substring(81, 90)).movePointLeft(2)   // patientTotAmt
            );
        }
    }

    /**
     * Represents WS-OutFile-Record structure.
     */
    private static class WsOutfileRecord {
        String wsOutfilePatientNum = "";        // PIC 9(5)
        String wsOutfilePatientName = "";       // PIC X(20)
        String wsOutfilePatientPhone = "";      // PIC X(10)
        String wsOutfilePatientType = "";       // PIC X(2)
        int wsOutfilePatientBedId;              // PIC ZZZ9 -> int
        String wsOutfileCurrDate = "";          // PIC X(8)
        BigDecimal wsOutfilePatientAmtPDay;     // PIC $$$,$$9.99 -> BigDecimal
        int wsOutfileInsCovPercent;             // PIC 999
        String wsOutfilePatientInsType = "";    // PIC X(4)
        int wsOutfilePatientStayLth;            // PIC 999

        public String format() {
            return String.format("%-5s"      // Patient Num
                            + "%-2s"         // FILLER
                            + "%-20s"        // Patient Name
                            + "%-10s"        // Patient Phone
                            + "%-2s"         // FILLER
                            + "%-2s"         // Patient Type
                            + "%4s"          // Patient Bed ID
                            + "%-2s"         // FILLER
                            + "%-8s"         // Current Date
                            + "%-2s"         // FILLER
                            + "%10s"         // Patient Amt PDay
                            + "%-2s"         // FILLER
                            + "%03d"         // Ins Cov Percent
                            + "%-2s"         // FILLER
                            + "%-4s"         // Patient Ins Type
                            + "%03d"         // Patient Stay LTH
                            + "%-4s",        // FILLER
                    wsOutfilePatientNum,
                    " ",
                    wsOutfilePatientName,
                    wsOutfilePatientPhone,
                    " ",
                    wsOutfilePatientType,
                    formatBedId(wsOutfilePatientBedId),
                    " ",
                    wsOutfileCurrDate,
                    " ",
                    formatCurrency(wsOutfilePatientAmtPDay, CURRENCY_FORMAT_OUTFILE),
                    " ",
                    wsOutfileInsCovPercent,
                    " ",
                    wsOutfilePatientInsType,
                    wsOutfilePatientStayLth,
                    " "
            );
        }
    }

    /**
     * Represents an entry in the WS-Type-Table.
     */
    private static class WsTypeTableEntry {
        String wsType;          // PIC X(3)
        int wsTypeCounter;      // PIC S9(4) COMP

        WsTypeTableEntry(String wsType) {
            this.wsType = wsType;
            this.wsTypeCounter = 0;
        }
    }
    //</editor-fold>

    //<editor-fold desc="Working Storage Variables">

    // WS-FILE-STATUS
    private boolean wsInfileEof = false;
    private boolean wsInstypeEof = false;
    private boolean wsInfileValid;

    // WS-File-Counters
    private int fdInfileRecordCnt = 0;
    private int fdOutfileRecordCnt = 0;
    private int fdErrfileRecordCnt = 0;
    private int fdInstypeRecordCnt = 0;

    // WS-Program-Storage
    private final int wsInsCoveragePerc = 10;
    private int wsInPatientCnt = 0;
    private int wsOutPatientCnt = 0;
    private BigDecimal wsDailyAmt = BigDecimal.ZERO;
    private BigDecimal wsDailyCoPay = BigDecimal.ZERO;
    private BigDecimal wsGrossTotalCnt = BigDecimal.ZERO;

    // WS-Type-Table-Storage
    private static final int WS_TYPE_MAX_ELEMENT_COUNTER = 10;
    private final List<WsTypeTableEntry> wsTypeTable = new ArrayList<>();
    private int wsTypeIdx; // Represents the COBOL index, 0-based in Java

    // R1-Counters
    private static final int R1_MAX_LINES = 60;
    private int r1LineCount = 0;
    private int r1LineAdvance = 0;
    private int r1PageCount = 0;

    // Current Patient Record being processed
    private PatientRecord inFilePatientRecord;
    private String currentInfileLine;

    //</editor-fold>

    //<editor-fold desc="Formatting Constants">
    private static final DecimalFormat BED_ID_FORMAT = new DecimalFormat("###0");
    private static final DecimalFormat PAGE_COUNT_FORMAT = new DecimalFormat("##0");
    private static final DecimalFormat TOTALS_FORMAT = new DecimalFormat("##0");
    private static final DecimalFormat DIAG_CODE_FORMAT = new DecimalFormat("##0");
    private static final DecimalFormat STAY_LTH_FORMAT = new DecimalFormat("##0");
    private static final DecimalFormat CURRENCY_FORMAT_RPT_DETAIL = new DecimalFormat("$$#,##0.00");
    private static final DecimalFormat CURRENCY_FORMAT_OUTFILE = new DecimalFormat("$###,##0.00");
    private static final DecimalFormat CURRENCY_FORMAT_COPAY = new DecimalFormat("$$$$0");
    private static final DecimalFormat CURRENCY_FORMAT_DEDUCT = new DecimalFormat("$$#,###");
    private static final DecimalFormat CURRENCY_FORMAT_FOOTER = new DecimalFormat("$##,###,##0.00");
    private static final DateTimeFormatter DATE_FORMAT_YYYY_MM_DD = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter DATE_FORMAT_MMDDYYYY = DateTimeFormatter.ofPattern("MMddyyyy");
    //</editor-fold>

    /**
     * Main entry point for the program logic.
     * Equivalent to 0000-Mainline.
     */
    public void run() {
        try {
            beginJob();
            processRecords();
        } catch (IOException e) {
            System.err.println("An I/O error occurred: " + e.getMessage());
            e.printStackTrace();
            System.exit(8); // Simulating GOBACK with error code
        } finally {
            endJob();
        }
    }

    /**
     * Equivalent to 1000-Begin-Job.
     * @throws IOException if file operations fail.
     */
    private void beginJob() throws IOException {
        loadTypeTable();

        // Files will be opened in processRecords using try-with-resources
        // This section prepares for the main processing loop
    }

    /**
     * Equivalent to 2000-Process.
     * @throws IOException if file operations fail.
     */
    private void processRecords() throws IOException {
        // OPEN INPUT INFILE, OPEN OUTPUT OUTFILE, ERRFILE, RPTFILE
        try (BufferedReader infileReader = new BufferedReader(new FileReader("HOSPIN"));
             BufferedWriter outfileWriter = new BufferedWriter(new FileWriter("HOSPOUT"));
             BufferedWriter errfileWriter = new BufferedWriter(new FileWriter("HOSPERR"));
             BufferedWriter rptfileWriter = new BufferedWriter(new FileWriter("RPTFILE"))) {

            setupR1(rptfileWriter);
            writeR1PageHeader(rptfileWriter);
            readInfile(infileReader);

            // PERFORM 2100-Process-INFile-Records UNTIL WS-INFile-EOF
            while (!wsInfileEof) {
                processInfileRecords(outfileWriter, errfileWriter, rptfileWriter);
            }

            writeR1Footer(rptfileWriter);
        }
    }

    /**
     * Equivalent to 3000-End-Job.
     */
    private void endJob() {
        // CLOSE statements are handled by try-with-resources
        System.out.println("*** Program HOSPEDIT - End of Run ***");
    }

    /**
     * Equivalent to 1010-Load-Type-Table.
     * @throws IOException if INSTYPE file cannot be read.
     */
    private void loadTypeTable() throws IOException {
        // OPEN INPUT INSTYPE
        try (BufferedReader instypeReader = new BufferedReader(new FileReader("INSTYPE"))) {
            // PERFORM 1015-Load-Type Until WS-InsType-EOF
            while (!wsInstypeEof) {
                loadType(instypeReader);
            }
        } // CLOSE INSTYPE is handled by try-with-resources
        verifyTypeTable();
    }

    /**
     * Equivalent to 1015-Load-Type.
     * @param reader Reader for the INSTYPE file.
     * @throws IOException if read fails.
     */
    private void loadType(BufferedReader reader) throws IOException {
        String line = reader.readLine();
        if (line == null) {
            wsInstypeEof = true;
            return;
        }

        fdInstypeRecordCnt++;
        wsTypeTable.add(new WsTypeTableEntry(line.trim()));
    }

    /**
     * Equivalent to 1019-Verify-Type-Table.
     */
    private void verifyTypeTable() {
        if (wsTypeTable.size() > WS_TYPE_MAX_ELEMENT_COUNTER) {
            System.err.println("** ERROR **: 1099-Verify-Type-Table");
            System.err.println("WS table size is too small for file.");
            System.err.println("Increase WS-Type-Table-Storage variables.");
            System.exit(9); // MOVE +9 TO RETURN-CODE, GOBACK
        }
    }

    /**
     * Equivalent to 2100-Process-INFile-Records.
     * @param outfileWriter Writer for valid records.
     * @param errfileWriter Writer for invalid records.
     * @param rptfileWriter Writer for the report.
     * @throws IOException if file I/O fails.
     */
    private void processInfileRecords(BufferedWriter outfileWriter, BufferedWriter errfileWriter, BufferedWriter rptfileWriter) throws IOException {
        wsInfileValid = true;
        validateInfileRecord();

        if (wsInfileValid) {
            WsOutfileRecord wsOutfileRecord = new WsOutfileRecord();
            moveStaticFields(wsOutfileRecord);
            moveDynamicFields(wsOutfileRecord);
            updateR1Counters();
            calculateTotals(wsOutfileRecord);

            r1LineAdvance = 1;
            writeR1(rptfileWriter, formatR1DetailLine());
            writeOutfile(outfileWriter, wsOutfileRecord.format());
        } else {
            System.out.println("*** Warning *** Invalid Patient Record.");
            System.out.println("* This record was not processed. *");
            System.out.println(currentInfileLine);
            System.out.println();
            writeErrfile(errfileWriter, currentInfileLine);
        }

        readInfile((BufferedReader) outfileWriter.getClass().getEnclosingMethod().getDeclaringClass().cast(this));
    }

    /**
     * Equivalent to 2180-Validate-INFile-Record.
     */
    private void validateInfileRecord() {
        validateInsType();
        if (wsInfileValid) validatePatientType();
        if (wsInfileValid) validateNetwork();
    }

    /**
     * Equivalent to 2181-Validate-INS-Type.
     */
    private void validateInsType() {
        // SEARCH WS-Type-Table
        boolean found = false;
        for (int i = 0; i < wsTypeTable.size(); i++) {
            if (wsTypeTable.get(i).wsType.equals(inFilePatientRecord.patientInsType())) {
                this.wsTypeIdx = i; // Store the 0-based index
                found = true;
                break;
            }
        }
        if (!found) {
            wsInfileValid = false;
            System.out.println("Insurance Type not found. " + inFilePatientRecord.patientInsType());
        }
    }

    /**
     * Equivalent to 2182-Validate-Patient-Type.
     */
    private void validatePatientType() {
        // IF FD-INFile-Patient-V-Type (I or O)
        String type = inFilePatientRecord.patientType();
        if (!("I".equals(type) || "O".equals(type))) {
            wsInfileValid = false;
            System.out.println("Patient Type was not valid: " + type);
        }
    }

    /**
     * Equivalent to 2183-Validate-Network.
     */
    private void validateNetwork() {
        // IF FD-INFile-Patient-In-Net OR FD-INFile-Patient-Out-Net (N or O)
        String network = inFilePatientRecord.patientInOutNet();
        if (!("N".equals(network) || "O".equals(network))) {
            wsInfileValid = false;
            System.out.println("Patient Network was not valid: " + network);
        }
    }

    /**
     * Equivalent to 2110-Move-Static-Fields.
     * @param wsOutfileRecord The output record to populate.
     * @return A formatted detail line string for the report.
     */
    private String formatR1DetailLine() {
        // This method combines moving fields and formatting the R1-Detail-Line
        String r1PatientNum = inFilePatientRecord.patientNum();
        String r1PatientFName = inFilePatientRecord.patientFName();
        String r1PatientLName = inFilePatientRecord.patientLName();

        String phone = inFilePatientRecord.patientPhone();
        String r1PatientPhone = String.format("(%s) %s-%s", phone.substring(0, 3), phone.substring(3, 6), phone.substring(6));

        String r1PatientType = "I".equals(inFilePatientRecord.patientType()) ? "In" : "Out";
        int r1PatientBedId = inFilePatientRecord.patientBedId();
        String r1PatientDateAdmit = inFilePatientRecord.patientDateAdmit();
        int r1PatientDiagCode = inFilePatientRecord.patientDiagCode();
        String r1PatientInsType = inFilePatientRecord.patientInsType();
        int r1PatientStayLth = inFilePatientRecord.patientStayLth();
        String r1PatientInOutNet = "N".equals(inFilePatientRecord.patientInOutNet()) ? "Net" : "Out";

        // Amounts are calculated in calculateTotals and moved to these fields
        BigDecimal r1PatientAmtPDay = wsDailyAmt;
        BigDecimal r1PatientCoPay = wsDailyCoPay;
        BigDecimal r1PatientDeduct = inFilePatientRecord.patientDeduct();

        return String.format("%-5s %-10s %-10s %-15s %-3s %4s %-10s   %10s   %3s %-3s  %3s %-3s      %6s  %7s",
                r1PatientNum,
                r1PatientFName,
                r1PatientLName,
                r1PatientPhone,
                r1PatientType,
                formatBedId(r1PatientBedId),
                r1PatientDateAdmit,
                formatCurrency(r1PatientAmtPDay, CURRENCY_FORMAT_RPT_DETAIL),
                formatDiagCode(r1PatientDiagCode),
                r1PatientInsType,
                formatStayLth(r1PatientStayLth),
                r1PatientInOutNet,
                formatCoPay(r1PatientCoPay),
                formatDeduct(r1PatientDeduct)
        );
    }

    private void moveStaticFields(WsOutfileRecord wsOutfileRecord) {
        wsOutfileRecord.wsOutfilePatientNum = inFilePatientRecord.patientNum();
        wsOutfileRecord.wsOutfilePatientName = (inFilePatientRecord.patientFName() + " " + inFilePatientRecord.patientLName()).trim();
        wsOutfileRecord.wsOutfilePatientPhone = inFilePatientRecord.patientPhone();
        wsOutfileRecord.wsOutfilePatientType = inFilePatientRecord.patientType();
        wsOutfileRecord.wsOutfilePatientBedId = inFilePatientRecord.patientBedId();
        wsOutfileRecord.wsOutfilePatientInsType = inFilePatientRecord.patientInsType();
    }

    /**
     * Equivalent to 2111-Move-Dynamic-Fields.
     * @param wsOutfileRecord The output record to populate.
     */
    private void moveDynamicFields(WsOutfileRecord wsOutfileRecord) {
        wsOutfileRecord.wsOutfileCurrDate = LocalDate.now().format(DATE_FORMAT_MMDDYYYY);
        wsOutfileRecord.wsOutfilePatientStayLth = inFilePatientRecord.patientStayLth() + 1;
        wsOutfileRecord.wsOutfileInsCovPercent = wsInsCoveragePerc;
    }

    /**
     * Equivalent to 2120-Update-R1-Counters.
     */
    private void updateR1Counters() {
        // ADD +1 to WS-Type-Counter(WS-Type-IDX)
        if (wsTypeIdx >= 0 && wsTypeIdx < wsTypeTable.size()) {
            wsTypeTable.get(wsTypeIdx).wsTypeCounter++;
        }

        // IF FD-INFile-Patient-In-Net
        if ("N".equals(inFilePatientRecord.patientInOutNet())) {
            wsInPatientCnt++;
        } else {
            wsOutPatientCnt++;
        }
    }

    /**
     * Equivalent to 2130-Calculate-Totals.
     * @param wsOutfileRecord The output record to populate.
     */
    private void calculateTotals(WsOutfileRecord wsOutfileRecord) {
        BigDecimal amtPDay = inFilePatientRecord.patientAmtPDay();
        BigDecimal hundred = new BigDecimal("100");

        // COMPUTE WS-Daily-Amt
        BigDecimal coverageFactor = hundred.subtract(new BigDecimal(wsInsCoveragePerc)).divide(hundred, 2, RoundingMode.HALF_UP);
        wsDailyAmt = amtPDay.multiply(coverageFactor).setScale(2, RoundingMode.HALF_UP);

        // COMPUTE WS-Daily-Co-Pay
        wsDailyCoPay = amtPDay.subtract(wsDailyAmt);

        // COMPUTE WS-Gross-Total-Cnt
        wsGrossTotalCnt = wsGrossTotalCnt.add(wsDailyAmt);

        // COMPUTE WS-OutFile-Patient-Amt-PDay
        wsOutfileRecord.wsOutfilePatientAmtPDay = inFilePatientRecord.patientTotAmt().add(amtPDay);
    }

    /**
     * Equivalent to 5000-Read-INFILE.
     * @param reader Reader for the INFILE.
     * @throws IOException if read fails.
     */
    private void readInfile(BufferedReader reader) throws IOException {
        currentInfileLine = reader.readLine();
        if (currentInfileLine == null) {
            wsInfileEof = true;
            return;
        }
        try {
            inFilePatientRecord = PatientRecord.parse(currentInfileLine);
            fdInfileRecordCnt++;
        } catch (Exception e) {
            System.err.println("** ERROR **: 5000-Read-INFILE");
            System.err.println("Failed to parse INFILE record: " + currentInfileLine);
            System.err.println("Error: " + e.getMessage());
            System.exit(8); // GOBACK
        }
    }

    /**
     * Equivalent to 6000-Write-OutFile.
     * @param writer Writer for the OUTFILE.
     * @param record The formatted record string.
     * @throws IOException if write fails.
     */
    private void writeOutfile(BufferedWriter writer, String record) throws IOException {
        try {
            writer.write(record);
            writer.newLine();
            fdOutfileRecordCnt++;
        } catch (IOException e) {
            System.err.println("** ERROR **");
            System.err.println("WRITE OutFile Failed.");
            throw e;
        }
    }

    /**
     * Equivalent to 6200-Write-ErrFile.
     * @param writer Writer for the ERRFILE.
     * @param record The original invalid record string.
     * @throws IOException if write fails.
     */
    private void writeErrfile(BufferedWriter writer, String record) throws IOException {
        try {
            writer.write(record);
            writer.newLine();
            fdErrfileRecordCnt++;
        } catch (IOException e) {
            System.err.println("** ERROR **");
            System.err.println("WRITE ErrFile Failed.");
            throw e;
        }
    }

    /**
     * Equivalent to 6100-Write-R1.
     * @param writer Writer for the RPTFILE.
     * @param detailLine The formatted detail line to write.
     * @throws IOException if write fails.
     */
    private void writeR1(BufferedWriter writer, String detailLine) throws IOException {
        if (r1LineCount + r1LineAdvance > R1_MAX_LINES) {
            writeR1PageHeader(writer);
        }
        writeR1Detail(writer, detailLine);
    }

    /**
     * Equivalent to 6101-Setup-R1.
     */
    private void setupR1(BufferedWriter writer) {
        // This logic is now part of writeR1PageHeader
    }

    /**
     * Equivalent to 6110-Write-R1-Page-Header.
     * @param writer Writer for the RPTFILE.
     * @throws IOException if write fails.
     */
    private void writeR1PageHeader(BufferedWriter writer) throws IOException {
        r1PageCount++;
        String dateStr = LocalDate.now().format(DATE_FORMAT_YYYY_MM_DD);
        String header = String.format("Date: %-10s                     Group Claims Daily Totals                                                 Page: %3s",
                dateStr, formatPageCount(r1PageCount));

        String col1 = "Account                                     I/O Bed    Admit          Daily    Diag Ins";
        String col2 = "Number  Patient Name        Phone Number    Pat. No.   Date         Amount    Code Typ Stay Network   Co-Pay  Deduct";
        String col3 = "===== ===================== ==============  === ==== ==========  ==========   === === ==== =======   ====  ======";

        writeLine(writer, header, 0, true); // AFTER ADVANCING PAGE
        writeLine(writer, col1, 2, false);
        writeLine(writer, col2, 1, false);
        writeLine(writer, col3, 1, false);
        r1LineCount = 5; // Header, 2 newlines, col1, col2, col3
    }

    /**
     * Equivalent to 6120-Write-R1-Detail.
     * @param writer Writer for the RPTFILE.
     * @param detailLine The formatted detail line.
     * @throws IOException if write fails.
     */
    private void writeR1Detail(BufferedWriter writer, String detailLine) throws IOException {
        writeLine(writer, detailLine, r1LineAdvance, false);
        r1LineCount += r1LineAdvance;
    }

    /**
     * Equivalent to 6130-Write-R1-Footer.
     * @param writer Writer for the RPTFILE.
     * @throws IOException if write fails.
     */
    private void writeR1Footer(BufferedWriter writer) throws IOException {
        if (r1LineCount + 15 > R1_MAX_LINES) {
            writeR1PageHeader(writer);
        }

        writeLine(writer, String.format(" Number of Input Records Read:  %3s", formatTotals(fdInfileRecordCnt)), 2, false);
        writeLine(writer, String.format("      Number of Valid Records:  %3s", formatTotals(fdOutfileRecordCnt)), 1, false);
        writeLine(writer, String.format("    Number of Invalid Records:  %3s", formatTotals(fdErrfileRecordCnt)), 1, false);

        writeLine(writer, "Network In/Out Patients: ", 1, false);
        writeLine(writer, String.format("          In Network Patients:  %3s", formatTotals(wsInPatientCnt)), 1, false);
        writeLine(writer, String.format("      Out of Network Patients:  %3s", formatTotals(wsOutPatientCnt)), 1, false);

        writeLine(writer, "Number of Insurance Types: ", 1, false);
        displayInsTypeMessages(writer);

        writeLine(writer, String.format("   Grand Total: Daily Amounts:  %15s", formatCurrency(wsGrossTotalCnt, CURRENCY_FORMAT_FOOTER)), 2, false);
    }

    /**
     * Equivalent to 6135-Display-Ins-Type-Messages.
     * @param writer Writer for the RPTFILE.
     * @throws IOException if write fails.
     */
    private void displayInsTypeMessages(BufferedWriter writer) throws IOException {
        for (WsTypeTableEntry entry : wsTypeTable) {
            String typeDescription;
            switch (entry.wsType) {
                case "HMO": typeDescription = "       HMO"; break;
                case "PRI": typeDescription = "   Private"; break;
                case "PPO": typeDescription = "       PPO"; break;
                case "AFF": typeDescription = "Affordable"; break;
                case "MED": typeDescription = "  Medicare"; break;
                default:    typeDescription = String.format("%10s", entry.wsType); break;
            }
            String line = String.format("                   %s: %3s", typeDescription, formatTotals(entry.wsTypeCounter));
            writeLine(writer, line, 1, false);
        }
    }

    //<editor-fold desc="Helper and Formatting Methods">

    /**
     * Helper to write a line with specified advancement.
     * @param writer The BufferedWriter.
     * @param text The line to write.
     * @param advance Number of lines to advance (1 = single space, 2 = double space).
     * @param pageBreak True to advance to a new page.
     * @throws IOException on write error.
     */
    private void writeLine(BufferedWriter writer, String text, int advance, boolean pageBreak) throws IOException {
        if (pageBreak) {
            writer.write('\f');
        } else {
            for (int i = 1; i < advance; i++) {
                writer.newLine();
            }
        }
        writer.write(text);
        writer.newLine();
    }

    private static String formatBedId(int value) {
        return BED_ID_FORMAT.format(value);
    }

    private static String formatPageCount(int value) {
        return PAGE_COUNT_FORMAT.format(value);
    }

    private static String formatTotals(int value) {
        return TOTALS_FORMAT.format(value);
    }

    private static String formatDiagCode(int value) {
        return DIAG_CODE_FORMAT.format(value);
    }

    private static String formatStayLth(int value) {
        return STAY_LTH_FORMAT.format(value);
    }

    private static String formatCurrency(BigDecimal value, DecimalFormat formatter) {
        return value != null ? formatter.format(value) : formatter.format(BigDecimal.ZERO);
    }

    private static String formatCoPay(BigDecimal value) {
        return value != null ? CURRENCY_FORMAT_COPAY.format(value) : CURRENCY_FORMAT_COPAY.format(BigDecimal.ZERO);
    }

    private static String formatDeduct(BigDecimal value) {
        return value != null ? CURRENCY_FORMAT_DEDUCT.format(value) : CURRENCY_FORMAT_DEDUCT.format(BigDecimal.ZERO);
    }
    //</editor-fold>

    /**
     * Program entry point.
     * @param args Command line arguments (not used).
     */
    public static void main(String[] args) {
        // Create dummy input files if they don't exist for a test run
        createDummyFiles();
        new Hospedit().run();
    }

    /**
     * Creates dummy input files for testing purposes.
     */
    private static void createDummyFiles() {
        try {
            File hospin = new File("HOSPIN");
            if (!hospin.exists()) {
                try (PrintWriter writer = new PrintWriter(hospin)) {
                    // PatientRecord: 90 chars
                    // Num(5), FName(10), LName(10), Phone(10), Type(1), Bed(4), Admit(10), Amt(7), Diag(3), Ins(3), Stay(3), Net(1), CoPay(7), Deduct(7), TotAmt(9)
                    writer.println("10001JOHN     DOE       5551234567I10102023-10-260055000123HMO010N0005000001000001000000");
                    writer.println("10002JANE     SMITH     5559876543O00002023-10-250070000456PPO005O00075000005000002500000");
                    writer.println("10003PETER    JONES     5555551111I20342023-10-240120050789PRI002N00120000025000005000000");
                    writer.println("10004MARY     BROWN     5552223333X99992023-10-230030000111AFF001Z0003000000000000000000"); // Invalid record
                }
            }
            File instype = new File("INSTYPE");
            if (!instype.exists()) {
                try (PrintWriter writer = new PrintWriter(instype)) {
                    writer.println("HMO");
                    writer.println("PRI");
                    writer.println("PPO");
                    writer.println("AFF");
                    writer.println("MED");
                }
            }
        } catch (IOException e) {
            System.err.println("Could not create dummy files: " + e.getMessage());
        }
    }
}