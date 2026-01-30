package com.converted.cobol;

import java.io.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Convertido de: HOSPEDIT
 * Description: Program to print Hospital/Insurance Report.
 */
public class Hospedit {

    //region Estruturas de Dados (COBOL Records)

    /**
     * Representa a estrutura do registro do arquivo de entrada (INFILE).
     * Inferido do COPY PATIENT e do uso na PROCEDURE DIVISION.
     */
    private record PatientRecord(
        String rawData,
        String patientNum,      // PIC 9(5)
        String patientName,     // PIC X(20)
        String patientFName,    // PIC X(10)
        String patientLName,    // PIC X(10)
        String patientPhone,    // PIC X(10)
        String patientType,     // PIC X(1)
        int patientBedId,       // PIC 9(4)
        String patientDateAdmit,// PIC X(10)
        BigDecimal patientAmtPDay, // PIC S9(5)V99
        int patientDiagCode,    // PIC 9(3)
        String patientInsType,  // PIC X(3)
        int patientStayLth,     // PIC 9(3)
        String patientInOutNet, // PIC X(1)
        BigDecimal patientCoPay,    // PIC S9(5)V99
        BigDecimal patientDeduct,   // PIC S9(5)V99
        BigDecimal patientTotAmt    // PIC S9(7)V99
    ) {
        public static PatientRecord parse(String line) {
            if (line == null || line.length() < 90) {
                throw new IllegalArgumentException("Linha de entrada inválida ou curta demais.");
            }
            String patientNum = line.substring(0, 5);
            String patientName = line.substring(5, 25);
            String patientFName = line.substring(5, 15);
            String patientLName = line.substring(15, 25);
            String patientPhone = line.substring(25, 35);
            String patientType = line.substring(35, 36);
            int patientBedId = Integer.parseInt(line.substring(36, 40).trim());
            String patientDateAdmit = line.substring(40, 50);
            BigDecimal patientAmtPDay = new BigDecimal(line.substring(50, 57)).movePointLeft(2);
            int patientDiagCode = Integer.parseInt(line.substring(57, 60).trim());
            String patientInsType = line.substring(60, 63);
            int patientStayLth = Integer.parseInt(line.substring(63, 66).trim());
            String patientInOutNet = line.substring(66, 67);
            BigDecimal patientCoPay = new BigDecimal(line.substring(67, 74)).movePointLeft(2);
            BigDecimal patientDeduct = new BigDecimal(line.substring(74, 81)).movePointLeft(2);
            BigDecimal patientTotAmt = new BigDecimal(line.substring(81, 90)).movePointLeft(2);

            return new PatientRecord(line, patientNum, patientName, patientFName, patientLName, patientPhone,
                patientType, patientBedId, patientDateAdmit, patientAmtPDay, patientDiagCode, patientInsType,
                patientStayLth, patientInOutNet, patientCoPay, patientDeduct, patientTotAmt);
        }
    }

    /**
     * Representa uma entrada na tabela de tipos de seguro.
     * De: 01 WS-Type-Table
     */
    private static class WsTypeTableEntry {
        String wsType;      // PIC X(3)
        int wsTypeCounter;  // PIC S9(4) COMP

        WsTypeTableEntry(String wsType) {
            this.wsType = wsType;
            this.wsTypeCounter = 0;
        }
    }

    //endregion

    //region Constantes e Formatadores
    private static final int WS_TYPE_MAX_ELEMENT_COUNTER = 10;
    private static final int R1_MAX_LINES = 60;
    private static final BigDecimal WS_INS_COVERAGE_PERC = new BigDecimal("10");

    private static final DecimalFormat ZZZ9_FORMAT = new DecimalFormat("###0");
    private static final DecimalFormat ZZ9_FORMAT = new DecimalFormat("##0");
    private static final DecimalFormat ZZZZ9_FORMAT = new DecimalFormat("####0");
    private static final DecimalFormat ZZ_ZZ9_FORMAT = new DecimalFormat("##,##0");
    private static final DecimalFormat CURRENCY_FORMAT_AMT_PDAY = new DecimalFormat("$$$,$$0.00");
    private static final DecimalFormat CURRENCY_FORMAT_RPT_AMT_PDAY = new DecimalFormat(" $$,$$0.00");
    private static final DecimalFormat CURRENCY_FORMAT_COPAY = new DecimalFormat("$$$$0");
    private static final DecimalFormat CURRENCY_FORMAT_DEDUCT = new DecimalFormat(" $$,$$$");
    private static final DecimalFormat CURRENCY_FORMAT_GROSS_TOTAL = new DecimalFormat(" $$,$$$,$$0.00");
    private static final DateTimeFormatter DATE_FORMAT_YYYY_MM_DD = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter DATE_FORMAT_MMDDYYYY = DateTimeFormatter.ofPattern("MMddyyyy");
    //endregion

    //region Variáveis de Trabalho (Working-Storage)
    // File Status
    private boolean wsInfileEof = false;
    private boolean wsInsTypeEof = false;
    private boolean wsInfileValid = true;

    // File Counters
    private int fdInfileRecordCnt = 0;
    private int fdHrptRecordCnt = 0;
    private int fdOutfileRecordCnt = 0;
    private int fdErrfileRecordCnt = 0;
    private int fdInstypeRecordCnt = 0;

    // Program Storage
    private int wsInPatientCnt = 0;
    private int wsOutPatientCnt = 0;
    private BigDecimal wsDailyAmt = BigDecimal.ZERO;
    private BigDecimal wsDailyCoPay = BigDecimal.ZERO;
    private BigDecimal wsGrossTotalCnt = BigDecimal.ZERO;

    // Type Table Storage
    private final List<WsTypeTableEntry> wsTypeTable = new ArrayList<>();
    private int wsTypeIdx = 0; // 0-based index for Java list

    // Report Counters
    private int r1LineCount = 0;
    private int r1LineAdvance = 0;
    private int r1PageCount = 0;
    private int r1LinesWritten = 0;

    // Current Record
    private PatientRecord currentInfileRecord;
    //endregion

    //region Nomes de Arquivos
    private static final String HOSPIN_FILENAME = "hospin.dat.txt";
    private static final String RPTFILE_FILENAME = "hrptfile.dat.txt";
    private static final String HOSPOUT_FILENAME = "houtfile.dat.txt";
    private static final String HOSPERR_FILENAME = "herrfile.dat.txt";
    private static final String INSTYPE_FILENAME = "hinstype.dat.txt";
    //endregion

    /**
     * Ponto de entrada principal, equivalente a 0000-Mainline.
     */
    public void run() {
        try {
            beginJob();
            process();
            endJob();
        } catch (IOException e) {
            System.err.println("Erro de I/O fatal: " + e.getMessage());
            e.printStackTrace();
            System.exit(16);
        } catch (Exception e) {
            System.err.println("Erro inesperado no programa: " + e.getMessage());
            e.printStackTrace();
            System.exit(16);
        }
        System.out.println("*** Program HOSPEDIT - End of Run ***");
    }

    /**
     * Equivalente a 1000-Begin-Job.
     */
    private void beginJob() throws IOException {
        loadTypeTable();
        // A abertura dos arquivos é gerenciada pelo método process() com try-with-resources
    }

    /**
     * Equivalente a 1010-Load-Type-Table.
     */
    private void loadTypeTable() throws IOException {
        try (BufferedReader insTypeReader = new BufferedReader(new FileReader(INSTYPE_FILENAME))) {
            wsInsTypeEof = false;
            while (!wsInsTypeEof) {
                loadType(insTypeReader);
            }
        }
        verifyTypeTable();
    }

    /**
     * Equivalente a 1015-Load-Type.
     */
    private void loadType(BufferedReader insTypeReader) throws IOException {
        String line = insTypeReader.readLine();
        if (line == null) {
            wsInsTypeEof = true;
            return;
        }

        fdInstypeRecordCnt++;
        if (wsTypeTable.size() < WS_TYPE_MAX_ELEMENT_COUNTER) {
            wsTypeTable.add(new WsTypeTableEntry(line.substring(0, 3)));
        }
    }

    /**
     * Equivalente a 1019-Verify-Type-Table.
     */
    private void verifyTypeTable() {
        if (wsTypeTable.size() > WS_TYPE_MAX_ELEMENT_COUNTER) {
            System.err.println("** ERROR **: 1099-Verify-Type-Table");
            System.err.println("WS table size is too small for file.");
            System.err.println("Increase WS-Type-Table-Storage variables.");
            System.exit(9);
        }
    }

    /**
     * Equivalente a 2000-Process.
     */
    private void process() throws IOException {
        try (BufferedReader infileReader = new BufferedReader(new FileReader(HOSPIN_FILENAME));
             BufferedWriter outfileWriter = new BufferedWriter(new FileWriter(HOSPOUT_FILENAME));
             BufferedWriter errfileWriter = new BufferedWriter(new FileWriter(HOSPERR_FILENAME));
             BufferedWriter rptfileWriter = new BufferedWriter(new FileWriter(RPTFILE_FILENAME))) {

            setupR1(rptfileWriter);
            writeR1PageHeader(rptfileWriter);
            readInfile(infileReader);

            while (!wsInfileEof) {
                processInfileRecords(outfileWriter, errfileWriter, rptfileWriter, infileReader);
            }
            
            writeR1Footer(rptfileWriter);
        }
    }

    /**
     * Equivalente a 2100-Process-INFile-Records.
     */
    private void processInfileRecords(BufferedWriter outfileWriter, BufferedWriter errfileWriter, BufferedWriter rptfileWriter, BufferedReader infileReader) throws IOException {
        wsInfileValid = true;
        validateInfileRecord();

        if (wsInfileValid) {
            String outfileRecord = formatOutfileRecord();
            String detailLine = formatDetailLine();

            updateR1Counters();
            calculateTotals();

            r1LineAdvance = 1;
            writeR1(rptfileWriter, detailLine);
            writeOutfile(outfileWriter, outfileRecord);
        } else {
            System.out.println("*** Warning *** Invalid Patient Record.");
            System.out.println("* This record was not processed. *");
            System.out.println(currentInfileRecord.rawData());
            System.out.println();
            writeErrfile(errfileWriter, currentInfileRecord.rawData());
        }

        readInfile(infileReader);
    }

    /**
     * Formata o registro de saída (WS-OutFile-Record).
     */
    private String formatOutfileRecord() {
        // Equivalente a 2110-Move-Static-Fields e 2111-Move-Dynamic-Fields para WS-OutFile-Record
        String wsOutfilePatientNum = currentInfileRecord.patientNum();
        String wsOutfilePatientName = currentInfileRecord.patientName();
        String wsOutfilePatientPhone = currentInfileRecord.patientPhone();
        String wsOutfilePatientType = currentInfileRecord.patientType().equals("I") ? "IN" : "OT";
        String wsOutfilePatientBedId = formatWithPadding(ZZZ9_FORMAT.format(currentInfileRecord.patientBedId()), 4, ' ');
        String wsOutfileCurrDate = LocalDate.now().format(DATE_FORMAT_MMDDYYYY);
        
        BigDecimal computedAmtPDay = currentInfileRecord.patientTotAmt().add(currentInfileRecord.patientAmtPDay());
        String wsOutfilePatientAmtPDay = formatWithPadding(CURRENCY_FORMAT_AMT_PDAY.format(computedAmtPDay), 10, ' ');
        
        String wsOutfileInsCovPercent = String.format("%03d", WS_INS_COVERAGE_PERC.intValue());
        String wsOutfilePatientInsType = String.format("%-4s", currentInfileRecord.patientInsType());
        String wsOutfilePatientStayLth = String.format("%03d", currentInfileRecord.patientStayLth() + 1);

        return String.format("%-5s  %-20s%-10s  %-2s%4s  %-8s  %10s  %3s  %-4s%3s    ",
            wsOutfilePatientNum,
            wsOutfilePatientName,
            wsOutfilePatientPhone,
            wsOutfilePatientType,
            wsOutfilePatientBedId,
            wsOutfileCurrDate,
            wsOutfilePatientAmtPDay,
            wsOutfileInsCovPercent,
            wsOutfilePatientInsType,
            wsOutfilePatientStayLth
        );
    }

    /**
     * Formata a linha de detalhe do relatório (R1-Detail-Line).
     */
    private String formatDetailLine() {
        // Equivalente a 2110-Move-Static-Fields para R1-Detail-Line
        String r1PatientNum = currentInfileRecord.patientNum();
        String r1PatientFName = currentInfileRecord.patientFName();
        String r1PatientLName = currentInfileRecord.patientLName();
        String r1PatientPhone = String.format("(%s) %s-%s",
            currentInfileRecord.patientPhone().substring(0, 3),
            currentInfileRecord.patientPhone().substring(3, 6),
            currentInfileRecord.patientPhone().substring(6, 10));
        String r1PatientType = currentInfileRecord.patientType().equals("I") ? "In" : "Out";
        String r1PatientBedId = formatWithPadding(ZZZ9_FORMAT.format(currentInfileRecord.patientBedId()), 4, ' ');
        String r1PatientDateAdmit = currentInfileRecord.patientDateAdmit();
        
        // Os valores de Amt-PDay e CoPay são calculados em calculateTotals()
        BigDecimal dailyAmt = currentInfileRecord.patientAmtPDay()
            .multiply(BigDecimal.valueOf(100).subtract(WS_INS_COVERAGE_PERC))
            .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        BigDecimal dailyCoPay = currentInfileRecord.patientAmtPDay().subtract(dailyAmt);

        String r1PatientAmtPDay = formatWithPadding(CURRENCY_FORMAT_RPT_AMT_PDAY.format(dailyAmt), 10, ' ');
        String r1PatientDiagCode = formatWithPadding(ZZ9_FORMAT.format(currentInfileRecord.patientDiagCode()), 3, ' ');
        String r1PatientInsType = currentInfileRecord.patientInsType();
        String r1PatientStayLth = formatWithPadding(ZZ9_FORMAT.format(currentInfileRecord.patientStayLth()), 3, ' ');
        String r1PatientInOutNet = currentInfileRecord.patientInOutNet().equals("N") ? "Net" : "Out";
        String r1PatientCoPay = formatWithPadding(CURRENCY_FORMAT_COPAY.format(dailyCoPay), 6, ' ');
        String r1PatientDeduct = formatWithPadding(CURRENCY_FORMAT_DEDUCT.format(currentInfileRecord.patientDeduct()), 7, ' ');

        return String.format("%-5s %-10s %-10s %-15s %-3s %4s %-10s   %10s   %3s %-3s  %3s %-3s      %6s  %7s",
            r1PatientNum, r1PatientFName, r1PatientLName, r1PatientPhone, r1PatientType, r1PatientBedId,
            r1PatientDateAdmit, r1PatientAmtPDay, r1PatientDiagCode, r1PatientInsType, r1PatientStayLth,
            r1PatientInOutNet, r1PatientCoPay, r1PatientDeduct);
    }

    /**
     * Equivalente a 2120-Update-R1-Counters.
     */
    private void updateR1Counters() {
        wsTypeTable.get(wsTypeIdx).wsTypeCounter++;

        if (Objects.equals(currentInfileRecord.patientInOutNet(), "N")) {
            wsInPatientCnt++;
        } else {
            wsOutPatientCnt++;
        }
    }

    /**
     * Equivalente a 2130-Calculate-Totals.
     */
    private void calculateTotals() {
        wsDailyAmt = currentInfileRecord.patientAmtPDay()
            .multiply(BigDecimal.valueOf(100).subtract(WS_INS_COVERAGE_PERC))
            .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

        wsDailyCoPay = currentInfileRecord.patientAmtPDay().subtract(wsDailyAmt);

        wsGrossTotalCnt = wsGrossTotalCnt.add(wsDailyAmt);
    }

    /**
     * Equivalente a 2180-Validate-INFile-Record.
     */
    private void validateInfileRecord() {
        validateInsType();
        if (wsInfileValid) validatePatientType();
        if (wsInfileValid) validateNetwork();
    }

    /**
     * Equivalente a 2181-Validate-INS-Type.
     */
    private void validateInsType() {
        boolean found = false;
        for (int i = 0; i < wsTypeTable.size(); i++) {
            if (wsTypeTable.get(i).wsType.equals(currentInfileRecord.patientInsType())) {
                wsTypeIdx = i;
                found = true;
                break;
            }
        }
        if (!found) {
            wsInfileValid = false;
            System.out.println("Insurance Type not found. " + currentInfileRecord.patientInsType());
        }
    }

    /**
     * Equivalente a 2182-Validate-Patient-Type.
     */
    private void validatePatientType() {
        String type = currentInfileRecord.patientType();
        if (!type.equals("I") && !type.equals("O")) {
            wsInfileValid = false;
            System.out.println("Patient Type was not valid: " + type);
        }
    }

    /**
     * Equivalente a 2183-Validate-Network.
     */
    private void validateNetwork() {
        String network = currentInfileRecord.patientInOutNet();
        if (!network.equals("N") && !network.equals("O")) {
            wsInfileValid = false;
            System.out.println("Patient Network was not valid: " + network);
        }
    }

    /**
     * Equivalente a 3000-End-Job.
     */
    private void endJob() {
        // O fechamento dos arquivos é gerenciado pelo try-with-resources em process()
        // A escrita do rodapé é a última operação antes do fechamento.
    }

    /**
     * Equivalente a 5000-Read-INFILE.
     */
    private void readInfile(BufferedReader reader) throws IOException {
        String line = reader.readLine();
        if (line == null) {
            wsInfileEof = true;
            currentInfileRecord = null;
        } else {
            fdInfileRecordCnt++;
            currentInfileRecord = PatientRecord.parse(line);
        }
    }

    /**
     * Equivalente a 6000-Write-OutFile.
     */
    private void writeOutfile(BufferedWriter writer, String record) throws IOException {
        writer.write(record);
        writer.newLine();
        fdOutfileRecordCnt++;
    }

    /**
     * Equivalente a 6200-Write-ErrFile.
     */
    private void writeErrfile(BufferedWriter writer, String record) throws IOException {
        writer.write(record);
        writer.newLine();
        fdErrfileRecordCnt++;
    }

    /**
     * Equivalente a 6100-Write-R1.
     */
    private void writeR1(BufferedWriter writer, String detailLine) throws IOException {
        if (r1LineCount + r1LineAdvance > R1_MAX_LINES) {
            writeR1PageHeader(writer);
        }
        writeR1Detail(writer, detailLine);
    }

    /**
     * Equivalente a 6101-Setup-R1.
     */
    private void setupR1(BufferedWriter writer) {
        // A data é obtida dinamicamente no cabeçalho.
    }

    /**
     * Equivalente a 6110-Write-R1-Page-Header.
     */
    private void writeR1PageHeader(BufferedWriter writer) throws IOException {
        r1PageCount++;
        String r1HdrPageCount = formatWithPadding(ZZ9_FORMAT.format(r1PageCount), 3, ' ');
        String currentDate = LocalDate.now().format(DATE_FORMAT_YYYY_MM_DD);

        writer.write("\f"); // Form feed for new page
        writer.write(String.format("Date: %-10s                     Group Claims Daily Totals                                                 Page: %3s", currentDate, r1HdrPageCount));
        writer.newLine();
        writer.newLine();
        writer.write("Account                                     I/O Bed    Admit          Daily    Diag Ins");
        writer.newLine();
        writer.write("Number  Patient Name        Phone Number        Pat. No.    Date         Amount    Code Typ Stay Network   Co-Pay  Deduct");
        writer.newLine();
        writer.write("===== ===================== ==============  === ==== ==========  ==========   === === ==== =======   ====  ======");
        writer.newLine();
        r1LineCount = 5;
    }

    /**
     * Equivalente a 6120-Write-R1-Detail.
     */
    private void writeR1Detail(BufferedWriter writer, String detailLine) throws IOException {
        for (int i = 0; i < r1LineAdvance; i++) {
            writer.newLine();
        }
        writer.write(detailLine);
        r1LineCount += r1LineAdvance;
        r1LinesWritten++;
    }

    /**
     * Equivalente a 6130-Write-R1-Footer.
     */
    private void writeR1Footer(BufferedWriter writer) throws IOException {
        if (r1LineCount + 15 > R1_MAX_LINES) {
            writeR1PageHeader(writer);
        }

        writer.newLine();
        writer.newLine();
        writer.write(String.format(" Number of Input Records Read:  %3s", ZZ9_FORMAT.format(fdInfileRecordCnt)));
        writer.newLine();
        writer.write(String.format("      Number of Valid Records:  %3s", ZZ9_FORMAT.format(fdOutfileRecordCnt)));
        writer.newLine();
        writer.write(String.format("    Number of Invalid Records:  %3s", ZZ9_FORMAT.format(fdErrfileRecordCnt)));
        writer.newLine();
        writer.write("Network In/Out Patients: ");
        writer.newLine();
        writer.write(String.format("          In Network Patients:  %3s", ZZ9_FORMAT.format(wsInPatientCnt)));
        writer.newLine();
        writer.write(String.format("      Out of Network Patients:  %3s", ZZ9_FORMAT.format(wsOutPatientCnt)));
        writer.newLine();
        writer.write("Number of Insurance Types: ");
        writer.newLine();

        displayInsTypeMessages(writer);

        writer.newLine();
        writer.newLine();
        writer.write(String.format("   Grand Total: Daily Amounts:  %15s", CURRENCY_FORMAT_GROSS_TOTAL.format(wsGrossTotalCnt)));
        writer.newLine();
    }

    /**
     * Equivalente a 6135-Display-Ins-Type-Messages.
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
            String footerLine = String.format("                   %s:  %3s", typeDescription, ZZ9_FORMAT.format(entry.wsTypeCounter));
            writer.write(footerLine);
            writer.newLine();
        }
    }

    /**
     * Helper para preencher strings à esquerda com um caractere.
     */
    private String formatWithPadding(String value, int length, char padChar) {
        if (value.length() >= length) {
            return value.substring(0, length);
        }
        return String.valueOf(padChar).repeat(length - value.length()) + value;
    }

    /**
     * Ponto de entrada da aplicação Java.
     */
    public static void main(String[] args) {
        new Hospedit().run();
    }
}