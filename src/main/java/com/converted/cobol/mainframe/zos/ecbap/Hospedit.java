package com.converted.cobol.mainframe.zos.ecbap;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.BigInteger;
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

    // Constantes para nomes de arquivos
    private static final String INFILE_PATH = "HOSPIN.dat";
    private static final String RPTFILE_PATH = "RPTFILE.dat";
    private static final String OUTFILE_PATH = "HOSPOUT.dat";
    private static final String ERRFILE_PATH = "HOSPERR.dat";
    private static final String INSTYPE_PATH = "INSTYPE.dat";

    // --- FILE SECTION ---

    /**
     * Representa o registro do paciente lido do INFILE.
     * Baseado na inferência do uso no PROCEDURE DIVISION.
     * COPY PATIENT
     */
    static class PatientRecord {
        String patientNum; // PIC 9(5)
        String patientName; // PIC X(20)
        String patientFName; // PIC X(10)
        String patientLName; // PIC X(10)
        String patientPhone; // PIC X(10)
        String patientType; // PIC X(1) - 'I' or 'O'
        int patientBedId; // PIC 9(4)
        String patientDateAdmit; // PIC X(10)
        BigDecimal patientAmtPDay; // PIC S9(5)V99
        int patientDiagCode; // PIC 9(3)
        String patientInsType; // PIC X(3)
        int patientStayLth; // PIC 9(3)
        String patientInOutNet; // PIC X(1) - 'N' or 'O'
        BigDecimal patientCoPay; // PIC S9(5)V99
        BigDecimal patientDeduct; // PIC S9(5)V99
        BigDecimal patientTotAmt; // PIC S9(7)V99

        public static PatientRecord parse(String line) {
            PatientRecord rec = new PatientRecord();
            rec.patientNum = line.substring(0, 5);
            rec.patientName = line.substring(5, 25);
            rec.patientFName = rec.patientName.substring(0, 10);
            rec.patientLName = rec.patientName.substring(10);
            rec.patientPhone = line.substring(25, 35);
            rec.patientType = line.substring(35, 36);
            rec.patientBedId = Integer.parseInt(line.substring(36, 40).trim());
            rec.patientDateAdmit = line.substring(40, 50);
            rec.patientAmtPDay = parseCobolDecimal(line.substring(50, 57), 2);
            rec.patientDiagCode = Integer.parseInt(line.substring(57, 60).trim());
            rec.patientInsType = line.substring(60, 63);
            rec.patientStayLth = Integer.parseInt(line.substring(63, 66).trim());
            rec.patientInOutNet = line.substring(66, 67);
            rec.patientCoPay = parseCobolDecimal(line.substring(67, 74), 2);
            rec.patientDeduct = parseCobolDecimal(line.substring(74, 81), 2);
            rec.patientTotAmt = parseCobolDecimal(line.substring(81, 90), 2);
            return rec;
        }

        private static BigDecimal parseCobolDecimal(String s, int scale) {
            return new BigDecimal(new BigInteger(s), scale);
        }
    }

    // --- WORKING-STORAGE SECTION ---

    // 01 WS-FILE-STATUS
    private boolean wsInFileEof = false;
    private boolean wsInsTypeEof = false;
    private boolean wsInFileValid;

    // 01 WS-File-Counters
    private int fdInFileRecordCnt = 0;
    private int fdHRptRecordCnt = 0;
    private int fdOutFileRecordCnt = 0;
    private int fdErrFileRecordCnt = 0;
    private int fdInsTypeRecordCnt = 0;

    // 01 WS-Program-Storage
    private final int wsInsCoveragePerc = 10;
    private int wsInPatientCnt = 0;
    private int wsOutPatientCnt = 0;
    private BigDecimal wsDailyAmt = BigDecimal.ZERO;
    private BigDecimal wsDailyCoPay = BigDecimal.ZERO;
    private BigDecimal wsGrossTotalCnt = BigDecimal.ZERO;

    // 01 WS-Type-Table-Storage
    static class WsTypeTableEntry {
        String wsType; // PIC X(3)
        int wsTypeCounter; // PIC S9(4) COMP
    }
    private final int wsTypeMaxElementCounter = 10;
    private List<WsTypeTableEntry> wsTypeTable = new ArrayList<>();
    private int wsTypeIdx; // Usado como índice de loop

    // 01 WS-OutFile-Record
    static class WsOutFileRecord {
        String wsOutFilePatientNum; // PIC 9(5)
        String wsOutFilePatientName; // PIC X(20)
        String wsOutFilePatientPhone; // PIC X(10)
        String wsOutFilePatientType; // PIC X(2)
        int wsOutFilePatientBedId; // PIC ZZZ9
        String wsOutFileCurrDate; // PIC X(8)
        BigDecimal wsOutFilePatientAmtPDay; // PIC $$$,$$9.99
        int wsOutFileInsCovPercent; // PIC 999
        String wsOutFilePatientInsType; // PIC X(4)
        int wsOutFilePatientStayLth; // PIC 999

        public String format() {
            return String.format("%-5s  %-20s%-10s  %-2s%s  %-8s  %s  %03d  %-4s%03d    ",
                wsOutFilePatientNum,
                wsOutFilePatientName,
                wsOutFilePatientPhone,
                wsOutFilePatientType,
                formatInteger(wsOutFilePatientBedId, 4, false),
                wsOutFileCurrDate,
                formatCurrency(wsOutFilePatientAmtPDay, "$$$,$$9.00", 10),
                wsOutFileInsCovPercent,
                wsOutFilePatientInsType,
                wsOutFilePatientStayLth
            );
        }
    }
    private WsOutFileRecord wsOutFileRecord = new WsOutFileRecord();

    // 01 R1-Counters
    private final int r1MaxLines = 60;
    private int r1LineCount = 0;
    private int r1LineAdvance = 0;
    private int r1PageCount = 0;
    private int r1LinesWritten = 0;

    // 01 R1-Detail-Line (representado como uma classe)
    static class R1DetailLine {
        String r1PatientNum;
        String r1PatientFName;
        String r1PatientLName;
        String r1PatientPhone;
        String r1PatientType;
        int r1PatientBedId;
        String r1PatientDateAdmit;
        BigDecimal r1PatientAmtPDay;
        int r1PatientDiagCode;
        String r1PatientInsType;
        int r1PatientStayLth;
        String r1PatientInOutNet;
        BigDecimal r1PatientCoPay;
        BigDecimal r1PatientDeduct;

        public String format() {
            return String.format("%-5s %-10s %-10s %-15s %-3s %s %-10s   %s   %s %-3s  %s %-3s      %s  %s",
                r1PatientNum,
                r1PatientFName,
                r1PatientLName,
                r1PatientPhone,
                r1PatientType,
                formatInteger(r1PatientBedId, 4, false),
                r1PatientDateAdmit,
                formatCurrency(r1PatientAmtPDay, "$$,$$9.99", 9),
                formatInteger(r1PatientDiagCode, 3, false),
                r1PatientInsType,
                formatInteger(r1PatientStayLth, 3, false),
                r1PatientInOutNet,
                formatCurrency(r1PatientCoPay, "$$$$9", 6),
                formatCurrency(r1PatientDeduct, "$$,$$$", 6)
            );
        }
    }
    private R1DetailLine r1DetailLine = new R1DetailLine();

    // Variáveis de estado
    private PatientRecord inFilePatientRecord;
    private String currentInfileLine;
    private LocalDate currentDate;

    // Formatadores
    private static final DateTimeFormatter HDR_DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter OUTFILE_DATE_FORMAT = DateTimeFormatter.ofPattern("MM/dd/yy");

    // Ponto de entrada
    public static void main(String[] args) {
        try {
            new Hospedit().run();
        } catch (IOException e) {
            System.err.println("Erro de I/O ao executar o programa: " + e.getMessage());
            e.printStackTrace();
            System.exit(16);
        }
    }

    /**
     * Método principal que orquestra a execução, equivalente ao PROCEDURE DIVISION.
     */
    public void run() throws IOException {
        // 0000-Mainline
        perform1000BeginJob();
        perform2000Process();
        // perform3000EndJob é chamado dentro do try-with-resources
    }

    /**
     * Equivalente ao parágrafo 1000-Begin-Job.
     */
    private void perform1000BeginJob() throws IOException {
        perform1010LoadTypeTable();

        try (BufferedReader inFileReader = new BufferedReader(new FileReader(INFILE_PATH));
             BufferedWriter outFileWriter = new BufferedWriter(new FileWriter(OUTFILE_PATH));
             BufferedWriter errFileWriter = new BufferedWriter(new FileWriter(ERRFILE_PATH));
             BufferedWriter rptFileWriter = new BufferedWriter(new FileWriter(RPTFILE_PATH))) {

            perform6101SetupR1();
            perform6110WriteR1PageHeader(rptFileWriter);
            perform5000ReadINFILE(inFileReader);

            // O processamento e o fim do trabalho ocorrem dentro deste bloco
            // para garantir que os writers estejam abertos.
            perform2000Process(inFileReader, outFileWriter, errFileWriter, rptFileWriter);
            perform3000EndJob(rptFileWriter);

        } // Os arquivos são fechados automaticamente aqui
    }

    /**
     * Equivalente ao parágrafo 1010-Load-Type-Table.
     */
    private void perform1010LoadTypeTable() throws IOException {
        try (BufferedReader insTypeReader = new BufferedReader(new FileReader(INSTYPE_PATH))) {
            wsTypeIdx = 0;
            // PERFORM 1015-Load-Type Until WS-InsType-EOF
            String line;
            while ((line = insTypeReader.readLine()) != null) {
                perform1015LoadType(line);
            }
            wsInsTypeEof = true;
        }
        perform1019VerifyTypeTable();
    }

    /**
     * Equivalente ao parágrafo 1015-Load-Type.
     */
    private void perform1015LoadType(String insTypeRecord) {
        if (insTypeRecord != null && !insTypeRecord.isEmpty()) {
            fdInsTypeRecordCnt++;
            WsTypeTableEntry entry = new WsTypeTableEntry();
            entry.wsType = insTypeRecord.substring(0, 3);
            entry.wsTypeCounter = 0;
            wsTypeTable.add(entry);
        }
        // A lógica de erro de leitura é tratada pela exceção IOException
    }

    /**
     * Equivalente ao parágrafo 1019-Verify-Type-Table.
     */
    private void perform1019VerifyTypeTable() {
        if (wsTypeTable.size() > wsTypeMaxElementCounter) {
            System.err.println("** ERROR **: 1099-Verify-Type-Table");
            System.err.println("WS table size is too small for file.");
            System.err.println("Increase WS-Type-Table-Storage variables.");
            System.exit(9);
        }
    }

    /**
     * Método de sobrecarga para iniciar o processamento.
     */
    private void perform2000Process() {
        // Este método é um stub, a lógica real está no método sobrecarregado
        // que recebe os readers/writers.
    }

    /**
     * Equivalente ao parágrafo 2000-Process.
     */
    private void perform2000Process(BufferedReader inFileReader, BufferedWriter outFileWriter, BufferedWriter errFileWriter, BufferedWriter rptFileWriter) throws IOException {
        // PERFORM 2100-Process-INFile-Records UNTIL WS-INFile-EOF
        while (!wsInFileEof) {
            perform2100ProcessINFileRecords(inFileReader, outFileWriter, errFileWriter, rptFileWriter);
        }
    }

    /**
     * Equivalente ao parágrafo 2100-Process-INFile-Records.
     */
    private void perform2100ProcessINFileRecords(BufferedReader inFileReader, BufferedWriter outFileWriter, BufferedWriter errFileWriter, BufferedWriter rptFileWriter) throws IOException {
        wsInFileValid = true;
        perform2180ValidateINFileRecord();

        if (wsInFileValid) {
            perform2110MoveStaticFields();
            perform2111MoveDynamicFields();
            perform2120UpdateR1Counters();
            perform2130CalculateTotals();

            r1LineAdvance = 1;
            perform6100WriteR1(rptFileWriter);
            perform6000WriteOutFile(outFileWriter);
        } else {
            System.out.println("*** Warning *** Invalid Patient Record.");
            System.out.println("* This record was not processed. *");
            System.out.println(currentInfileLine);
            System.out.println();
            perform6200WriteErrFile(errFileWriter);
        }

        perform5000ReadINFILE(inFileReader);
    }

    /**
     * Equivalente ao parágrafo 2110-Move-Static-Fields.
     */
    private void perform2110MoveStaticFields() {
        r1DetailLine.r1PatientNum = inFilePatientRecord.patientNum;
        wsOutFileRecord.wsOutFilePatientNum = inFilePatientRecord.patientNum;

        wsOutFileRecord.wsOutFilePatientName = inFilePatientRecord.patientName;
        r1DetailLine.r1PatientFName = inFilePatientRecord.patientFName;
        r1DetailLine.r1PatientLName = inFilePatientRecord.patientLName;

        wsOutFileRecord.wsOutFilePatientPhone = inFilePatientRecord.patientPhone;
        String phone = inFilePatientRecord.patientPhone;
        r1DetailLine.r1PatientPhone = String.format("(%s) %s-%s", phone.substring(0, 3), phone.substring(3, 6), phone.substring(6));

        wsOutFileRecord.wsOutFilePatientType = "I".equals(inFilePatientRecord.patientType) ? "IN" : "OT";
        r1DetailLine.r1PatientType = "I".equals(inFilePatientRecord.patientType) ? "In" : "Out";

        r1DetailLine.r1PatientBedId = inFilePatientRecord.patientBedId;
        wsOutFileRecord.wsOutFilePatientBedId = inFilePatientRecord.patientBedId;

        r1DetailLine.r1PatientDateAdmit = inFilePatientRecord.patientDateAdmit;
        // r1DetailLine.r1PatientAmtPDay é calculado em 2130
        r1DetailLine.r1PatientDiagCode = inFilePatientRecord.patientDiagCode;

        r1DetailLine.r1PatientInsType = inFilePatientRecord.patientInsType;
        wsOutFileRecord.wsOutFilePatientInsType = inFilePatientRecord.patientInsType;

        r1DetailLine.r1PatientStayLth = inFilePatientRecord.patientStayLth;

        r1DetailLine.r1PatientInOutNet = "N".equals(inFilePatientRecord.patientInOutNet) ? "Net" : "Out";
        r1DetailLine.r1PatientCoPay = inFilePatientRecord.patientCoPay;
        r1DetailLine.r1PatientDeduct = inFilePatientRecord.patientDeduct;
    }

    /**
     * Equivalente ao parágrafo 2111-Move-Dynamic-Fields.
     */
    private void perform2111MoveDynamicFields() {
        wsOutFileRecord.wsOutFileCurrDate = currentDate.format(OUTFILE_DATE_FORMAT);
        wsOutFileRecord.wsOutFilePatientStayLth = inFilePatientRecord.patientStayLth + 1;
        wsOutFileRecord.wsOutFileInsCovPercent = wsInsCoveragePerc;
    }

    /**
     * Equivalente ao parágrafo 2120-Update-R1-Counters.
     */
    private void perform2120UpdateR1Counters() {
        wsTypeTable.get(wsTypeIdx).wsTypeCounter++;

        if ("N".equals(inFilePatientRecord.patientInOutNet)) {
            wsInPatientCnt++;
        } else {
            wsOutPatientCnt++;
        }
    }

    /**
     * Equivalente ao parágrafo 2130-Calculate-Totals.
     */
    private void perform2130CalculateTotals() {
        BigDecimal hundred = new BigDecimal("100");
        BigDecimal coverage = new BigDecimal(wsInsCoveragePerc);
        BigDecimal factor = hundred.subtract(coverage).divide(hundred, 2, RoundingMode.HALF_UP);

        wsDailyAmt = inFilePatientRecord.patientAmtPDay.multiply(factor).setScale(2, RoundingMode.HALF_UP);
        wsDailyCoPay = inFilePatientRecord.patientAmtPDay.subtract(wsDailyAmt);

        r1DetailLine.r1PatientAmtPDay = wsDailyAmt;
        r1DetailLine.r1PatientCoPay = wsDailyCoPay;

        wsGrossTotalCnt = wsGrossTotalCnt.add(wsDailyAmt);

        wsOutFileRecord.wsOutFilePatientAmtPDay = inFilePatientRecord.patientTotAmt.add(inFilePatientRecord.patientAmtPDay);
    }

    /**
     * Equivalente ao parágrafo 2180-Validate-INFile-Record.
     */
    private void perform2180ValidateINFileRecord() {
        perform2181ValidateINSType();
        if (wsInFileValid) perform2182ValidatePatientType();
        if (wsInFileValid) perform2183ValidateNetwork();
    }

    /**
     * Equivalente ao parágrafo 2181-Validate-INS-Type.
     */
    private void perform2181ValidateINSType() {
        boolean found = false;
        for (int i = 0; i < wsTypeTable.size(); i++) {
            if (wsTypeTable.get(i).wsType.equals(inFilePatientRecord.patientInsType)) {
                wsTypeIdx = i;
                found = true;
                break;
            }
        }
        if (!found) {
            wsInFileValid = false;
            System.out.println("Insurance Type not found. " + inFilePatientRecord.patientInsType);
        }
    }

    /**
     * Equivalente ao parágrafo 2182-Validate-Patient-Type.
     */
    private void perform2182ValidatePatientType() {
        if (!("I".equals(inFilePatientRecord.patientType) || "O".equals(inFilePatientRecord.patientType))) {
            wsInFileValid = false;
            System.out.println("Patient Type was not valid: " + inFilePatientRecord.patientType);
        }
    }

    /**
     * Equivalente ao parágrafo 2183-Validate-Network.
     */
    private void perform2183ValidateNetwork() {
        if (!("N".equals(inFilePatientRecord.patientInOutNet) || "O".equals(inFilePatientRecord.patientInOutNet))) {
            wsInFileValid = false;
            System.out.println("Patient Network was not valid: " + inFilePatientRecord.patientInOutNet);
        }
    }

    /**
     * Equivalente ao parágrafo 3000-End-Job.
     */
    private void perform3000EndJob(BufferedWriter rptFileWriter) throws IOException {
        perform6130WriteR1Footer(rptFileWriter);
        // CLOSE statements are handled by try-with-resources
    }

    /**
     * Equivalente ao parágrafo 5000-Read-INFILE.
     */
    private void perform5000ReadINFILE(BufferedReader inFileReader) throws IOException {
        currentInfileLine = inFileReader.readLine();
        if (currentInfileLine == null) {
            wsInFileEof = true;
        } else {
            fdInFileRecordCnt++;
            inFilePatientRecord = PatientRecord.parse(currentInfileLine);
        }
    }

    /**
     * Equivalente ao parágrafo 6000-Write-OutFile.
     */
    private void perform6000WriteOutFile(BufferedWriter outFileWriter) throws IOException {
        outFileWriter.write(wsOutFileRecord.format());
        outFileWriter.newLine();
        fdOutFileRecordCnt++;
    }

    /**
     * Equivalente ao parágrafo 6100-Write-R1.
     */
    private void perform6100WriteR1(BufferedWriter rptFileWriter) throws IOException {
        if (r1LineCount + r1LineAdvance > r1MaxLines) {
            perform6110WriteR1PageHeader(rptFileWriter);
        }
        perform6120WriteR1Detail(rptFileWriter);
    }

    /**
     * Equivalente ao parágrafo 6101-Setup-R1.
     */
    private void perform6101SetupR1() {
        currentDate = LocalDate.now();
    }

    /**
     * Equivalente ao parágrafo 6110-Write-R1-Page-Header.
     */
    private void perform6110WriteR1PageHeader(BufferedWriter rptFileWriter) throws IOException {
        r1PageCount++;
        String header = String.format("Date: %-29s    Group Claims Daily Totals     %49sPage: %3s",
            currentDate.format(HDR_DATE_FORMAT), " ", formatInteger(r1PageCount, 3, true));
        
        writeLine(rptFileWriter, "\f" + header, 0); // Form feed for new page

        String col1 = "Account                                     I/O Bed    Admit          Daily    Diag Ins";
        writeLine(rptFileWriter, col1, 2);

        String col2 = "Number  Patient Name        Phone Number    Pat. No.    Date         Amount    Code Typ Stay Network   Co-Pay  Deduct";
        writeLine(rptFileWriter, col2, 1);

        String col3 = "===== ===================== ==============  === ==== ==========  ==========   === === ==== =======   ====  ======";
        writeLine(rptFileWriter, col3, 1);

        r1LineCount = 5; // Header lines
    }

    /**
     * Equivalente ao parágrafo 6120-Write-R1-Detail.
     */
    private void perform6120WriteR1Detail(BufferedWriter rptFileWriter) throws IOException {
        writeLine(rptFileWriter, r1DetailLine.format(), r1LineAdvance);
        r1LineCount += r1LineAdvance;
        r1LinesWritten++;
    }

    /**
     * Equivalente ao parágrafo 6130-Write-R1-Footer.
     */
    private void perform6130WriteR1Footer(BufferedWriter rptFileWriter) throws IOException {
        if (r1LineCount + 15 > r1MaxLines) {
            perform6110WriteR1PageHeader(rptFileWriter);
        }

        writeLine(rptFileWriter, String.format(" Number of Input Records Read:  %3d", fdInFileRecordCnt), 2);
        writeLine(rptFileWriter, String.format("      Number of Valid Records:  %3d", fdOutFileRecordCnt), 1);
        writeLine(rptFileWriter, String.format("    Number of Invalid Records:  %3d", fdErrFileRecordCnt), 1);
        writeLine(rptFileWriter, "Network In/Out Patients: ", 1);
        writeLine(rptFileWriter, String.format("          In Network Patients:  %3d", wsInPatientCnt), 1);
        writeLine(rptFileWriter, String.format("      Out of Network Patients:  %3d", wsOutPatientCnt), 1);
        writeLine(rptFileWriter, "Number of Insurance Types: ", 1);

        perform6135DisplayInsTypeMessages(rptFileWriter);

        String grandTotal = formatCurrency(wsGrossTotalCnt, "$$,$$$,$$9.99", 14);
        writeLine(rptFileWriter, String.format("   Grand Total: Daily Amounts:  %s", grandTotal), 2);

        perform6140DisplayEOJMessages();
    }

    /**
     * Equivalente ao parágrafo 6135-Display-Ins-Type-Messages.
     */
    private void perform6135DisplayInsTypeMessages(BufferedWriter rptFileWriter) throws IOException {
        for (WsTypeTableEntry entry : wsTypeTable) {
            String typeLabel;
            switch (entry.wsType) {
                case "HMO": typeLabel = "       HMO"; break;
                case "PRI": typeLabel = "   Private"; break;
                case "PPO": typeLabel = "       PPO"; break;
                case "AFF": typeLabel = "Affordable"; break;
                case "MED": typeLabel = "  Medicare"; break;
                default:    typeLabel = String.format("%10s", entry.wsType); break;
            }
            String line = String.format("                   %s:  %3d", typeLabel, entry.wsTypeCounter);
            writeLine(rptFileWriter, line, 1);
        }
    }

    /**
     * Equivalente ao parágrafo 6140-Display-EOJ-Messages.
     */
    private void perform6140DisplayEOJMessages() {
        System.out.println("*** Program HOSPEDIT - End of Run ***");
    }

    /**
     * Equivalente ao parágrafo 6200-Write-ErrFile.
     */
    private void perform6200WriteErrFile(BufferedWriter errFileWriter) throws IOException {
        errFileWriter.write(currentInfileLine);
        errFileWriter.newLine();
        fdErrFileRecordCnt++;
    }

    // --- Métodos Utilitários ---

    /**
     * Escreve uma linha em um BufferedWriter com avanço de linha.
     * @param writer O BufferedWriter a ser usado.
     * @param line A linha de texto a ser escrita.
     * @param advance O número de linhas a avançar (1 = linha seguinte, 2 = pular uma linha).
     */
    private void writeLine(BufferedWriter writer, String line, int advance) throws IOException {
        if (advance > 1) {
            for (int i = 0; i < advance - 1; i++) {
                writer.newLine();
            }
        }
        if (line != null && !line.isEmpty()) {
            if (line.charAt(0) == '\f') { // Form feed
                writer.write(line);
            } else {
                writer.write(line);
                writer.newLine();
            }
        }
    }

    /**
     * Formata um inteiro com preenchimento de espaços à esquerda.
     * @param value O valor a ser formatado.
     * @param width A largura total do campo.
     * @param zeroSuppress Se deve suprimir zeros à esquerda.
     * @return A string formatada.
     */
    private static String formatInteger(int value, int width, boolean zeroSuppress) {
        String format = "%" + (zeroSuppress ? "" : "0") + width + "d";
        String result = String.format(format, value);
        if (zeroSuppress && value == 0) {
            return " ".repeat(width);
        }
        return result.replace('0', ' '); // Simula ZZZ9
    }

    /**
     * Formata um BigDecimal como moeda, preenchendo com espaços à esquerda.
     * @param value O valor a ser formatado.
     * @param pattern O padrão para DecimalFormat.
     * @param width A largura total do campo.
     * @return A string formatada.
     */
    private static String formatCurrency(BigDecimal value, String pattern, int width) {
        if (value == null) {
            return " ".repeat(width);
        }
        DecimalFormat df = new DecimalFormat(pattern);
        String formatted = df.format(value);
        return String.format("%" + width + "s", formatted);
    }
}