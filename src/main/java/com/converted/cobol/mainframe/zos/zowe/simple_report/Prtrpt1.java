package com.converted.cobol.mainframe.zos.zowe.simple_report;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.DecimalFormat;

/**
 * Convertido de: PRTRPT1
 * REMARKS:
 * This is an extension of Michael Coughlan's
 * report program from the Apress book
 * "Beginning COBOL for Programers"
 * Chapter 8.
 * I have added a basic structure and error checking.
 */
public class Prtrpt1 {

    // --- FILE SECTION Records ---

    /**
     * Represents the MemberRec layout from MemberFile.
     * FD MemberFile.
     * 01 MemberRec.
     *    02 MemberId      PIC X(5).
     *    02 MemberName    PIC X(20).
     *    02 MemberType    PIC 9.
     *    02 MemberGender  PIC X.
     */
    static record MemberRec(String memberId, String memberName, int memberType, String memberGender) {
        public static MemberRec fromString(String line) {
            if (line == null || line.length() < 27) {
                // Handle potential short lines to avoid exceptions
                return new MemberRec("".repeat(5), "".repeat(20), 0, " ");
            }
            String memberId = line.substring(0, 5);
            String memberName = line.substring(5, 25);
            int memberType = Integer.parseInt(line.substring(25, 26));
            String memberGender = line.substring(26, 27);
            return new MemberRec(memberId, memberName, memberType, memberGender);
        }
    }

    // --- WORKING-STORAGE SECTION ---

    // 01 WS-File-Status.
    // Simulating file status codes and conditions from COPY wsfst.
    private String wsReportStatus = "00";
    private String wsMemberStatus = "00";
    private boolean wsMemberEof = false;

    // 01 PageHeading.
    private static final String PAGE_HEADING = "Rolling Greens Golf Club - Membership Report";

    // 01 ColumnHeadings
    private static final String COLUMN_HEADINGS = "MemberID  Member Name         Type Gender";

    // 01 ReportFooting
    private static final String REPORT_FOOTING = "**** End - Rolling Greens Member Report ****";

    // 01 LineCount PIC 99 VALUE ZEROS.
    //    88 NewPageRequired VALUE 40 THRU 99.
    private int lineCount = 0;

    // 01 PageCount PIC 99 VALUE ZEROS.
    private int pageCount = 0;

    // Represents the current record being processed
    private MemberRec currentMemberRec;

    // File I/O objects, managed as class members to mimic COBOL file handles
    private BufferedReader memberFile;
    private BufferedWriter membershipReport;
    
    // These fields are used to pass data to abnormalEnd, simulating MOVE.
    private String abnParagraph;
    private String abnCode;

    /**
     * Construtor
     */
    public Prtrpt1() {
        // Initialization, if any, would go here.
    }

    /**
     * Ponto de entrada da aplicação.
     * @param args Argumentos da linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        new Prtrpt1().run();
    }

    /**
     * Método principal, equivalente ao parágrafo 0000-Mainline do COBOL.
     */
    public void run() {
        // PERFORM 1000-Begin-Job.
        beginJob();
        // PERFORM 2000-Process.
        process();
        // PERFORM 3000-End-Job.
        endJob();
        // STOP RUN.
    }

    // --- MÉTODOS PARA CADA PARÁGRAFO COBOL ---

    /**
     * COBOL Paragraph: 1000-Begin-Job
     */
    private void beginJob() {
        openReport();
        openMemberFile();
        printPageHeadings();
        readMemberFile();
    }

    /**
     * COBOL Paragraph: 1010-Open-Report
     */
    private void openReport() {
        try {
            membershipReport = new BufferedWriter(new FileWriter("../spool/roster.rpt"));
            wsReportStatus = "00"; // WS-Report-Good
        } catch (IOException e) {
            wsReportStatus = "35"; // Example error code for "file not found" or access denied
            move("1010", wsReportStatus);
            abnormalEnd(null); // Pass null as writer is not open
        }
        
        // EVALUATE TRUE WHEN WS-Report-Good ...
        if (!wsReportStatus.equals("00")) {
            move("1010", wsReportStatus);
            abnormalEnd(null);
        }
    }

    /**
     * COBOL Paragraph: 1020-Open-Member-File
     */
    private void openMemberFile() {
        try {
            memberFile = new BufferedReader(new FileReader("../data/members.dat"));
            wsMemberStatus = "00"; // WS-Member-Good
        } catch (FileNotFoundException e) {
            wsMemberStatus = "35"; // File not found
            move("1020", wsMemberStatus);
            abnormalEnd(membershipReport);
        }
        
        // EVALUATE TRUE WHEN WS-Member-Good ...
        if (!wsMemberStatus.equals("00")) {
            move("1020", wsMemberStatus);
            abnormalEnd(membershipReport);
        }
    }

    /**
     * COBOL Paragraph: 2000-Process
     */
    private void process() {
        // PERFORM 6200-Print-Report-Body UNTIL WS-Member-EOF.
        while (!wsMemberEof) {
            printReportBody();
        }
    }

    /**
     * COBOL Paragraph: 3000-End-Job
     */
    private void endJob() {
        // WRITE PrintLine FROM ReportFooting AFTER ADVANCING 5 LINES.
        writeWithHandler(membershipReport, REPORT_FOOTING, 5, "3000");
        
        // CLOSE MemberFile, MembershipReport.
        try {
            if (memberFile != null) memberFile.close();
            if (membershipReport != null) membershipReport.close();
        } catch (IOException e) {
            // Log error on close, but proceed to exit
            System.err.println("Error closing files: " + e.getMessage());
        }
    }

    /**
     * COBOL Paragraph: 5000-Read-Member-File
     */
    private void readMemberFile() {
        try {
            String line = memberFile.readLine();
            if (line == null) {
                // AT END SET WS-Member-EOF TO TRUE
                wsMemberEof = true;
                wsMemberStatus = "10"; // Standard EOF status
            } else {
                currentMemberRec = MemberRec.fromString(line);
                wsMemberStatus = "00"; // WS-Member-Okay
            }
        } catch (IOException e) {
            wsMemberStatus = "30"; // Permanent I/O error
        }

        // EVALUATE TRUE WHEN WS-Member-Okay ...
        // We check for "00" (Okay) and "10" (EOF). Any other status is an error.
        if (!wsMemberStatus.equals("00") && !wsMemberStatus.equals("10")) {
            move("5000", wsMemberStatus);
            abnormalEnd(membershipReport);
        }
    }

    /**
     * COBOL Paragraph: 6100-Print-Page-Headings
     */
    private void printPageHeadings() {
        // WRITE PrintLine FROM PageHeading AFTER ADVANCING PAGE
        writeWithHandler(membershipReport, PAGE_HEADING, -1, "6100"); // -1 for PAGE
        // WRITE PrintLine FROM ColumnHeadings AFTER ADVANCING 2 LINES
        writeWithHandler(membershipReport, COLUMN_HEADINGS, 2, "6100");
        // MOVE 3 TO LineCount
        lineCount = 3; // 1 for heading, 1 blank, 1 for columns
        // ADD 1 TO PageCount
        pageCount++;
    }

    /**
     * COBOL Paragraph: 6200-Print-Report-Body
     */
    private void printReportBody() {
        // IF NewPageRequired (VALUE 40 THRU 99)
        if (lineCount >= 40) {
            // MOVE PageCount TO PrnPageNum
            String pageFooting = formatPageFooting(pageCount);
            // WRITE PrintLine FROM PageFooting AFTER ADVANCING 5 LINES
            writeWithHandler(membershipReport, pageFooting, 5, "6200");
            // PERFORM 6100-Print-Page-Headings
            printPageHeadings();
        }

        // MOVE MemberId TO PrnMemberId, etc.
        String memberDetailLine = formatMemberDetailLine(currentMemberRec);
        // WRITE PrintLine FROM MemberDetailLine AFTER ADVANCING 1 LINE
        writeWithHandler(membershipReport, memberDetailLine, 1, "6200");
        // ADD 1 TO LineCount
        lineCount++;
        // PERFORM 5000-Read-Member-File
        readMemberFile();
    }

    /**
     * COBOL Paragraph: 9000-Abnormal-End
     * @param writer The report writer, which might be null if it failed to open.
     */
    private void abnormalEnd(BufferedWriter writer) {
        String abnormalLine = formatAbnormalLine(this.abnParagraph, this.abnCode);
        
        try {
            if (writer != null) {
                // WRITE PrintLine FROM Abnormal-Line AFTER ADVANCING PAGE.
                writeLines(writer, abnormalLine, -1);
            } else {
                // If the report file isn't open, write to standard error.
                System.err.println(abnormalLine);
            }
        } catch (IOException e) {
            System.err.println("Failed to write abnormal end message: " + e.getMessage());
            System.err.println(abnormalLine);
        } finally {
            // CLOSE MemberFile, MembershipReport.
            try { if (memberFile != null) memberFile.close(); } catch (IOException e) { /* ignore */ }
            try { if (writer != null) writer.close(); } catch (IOException e) { /* ignore */ }
            
            // STOP RUN.
            System.exit(1);
        }
    }
    
    // --- MÉTODOS DE FORMATAÇÃO E UTILITÁRIOS ---

    /**
     * Simulates the COBOL MOVE statement for error details.
     */
    private void move(String paragraph, String code) {
        this.abnParagraph = paragraph;
        this.abnCode = code;
    }

    /**
     * Formats the PageFooting line.
     * 01  PageFooting.
     *     02 FILLER        PIC X(15) VALUE SPACES.
     *     02 FILLER        PIC X(7)  VALUE "Page : ".
     *     02 PrnPageNum    PIC Z9.
     */
    private String formatPageFooting(int pageNum) {
        // PIC Z9 is a 2-digit field with leading zero suppression.
        // String.format("%2d", pageNum) achieves this (" 7", "12").
        return String.format("%15s%s%2d", "", "Page : ", pageNum);
    }

    /**
     * Formats the MemberDetailLine.
     * 01  MemberDetailLine.
     *     02 FILLER        PIC X  VALUE SPACES.
     *     02 PrnMemberId   PIC X(5).
     *     02 FILLER        PIC X(4) VALUE SPACES.
     *     02 PrnMemberName PIC X(20).
     *     02 FILLER        PIC XX VALUE SPACES.
     *     02 PrnMemberType PIC X.
     *     02 FILLER        PIC X(4) VALUE SPACES.
     *     02 PrnMemberGender     PIC X.
     */
    private String formatMemberDetailLine(MemberRec rec) {
        return String.format(" %-5s    %-20s  %d    %s",
                rec.memberId(),
                rec.memberName(),
                rec.memberType(),
                rec.memberGender());
    }

    /**
     * Formats the Abnormal-Line.
     * 01  Abnormal-Line.
     *     12 FILLER        PIC X(9) VALUE "**ERROR: ".
     *     12 Abn-Paragraph PIC X(4).
     *     12 FILLER        PIC X(21) VALUE "File Status Code is: ".
     *     12 Abn-Code      PIC X(02).
     */
    private String formatAbnormalLine(String paragraph, String code) {
        return String.format("**ERROR: %-4s File Status Code is: %-2s", paragraph, code);
    }

    /**
     * Wrapper for writeLines that includes error handling.
     */
    private void writeWithHandler(BufferedWriter writer, String content, int advance, String paragraph) {
        try {
            writeLines(writer, content, advance);
        } catch (IOException e) {
            wsReportStatus = "99"; // Generic write error
            move(paragraph, wsReportStatus);
            abnormalEnd(writer);
        }
    }

    /**
     * Helper to write a line to the report with COBOL-style advancing.
     * @param writer The BufferedWriter to write to.
     * @param content The string to write.
     * @param advance Number of lines to advance. 1 = next line, 2 = one blank line, -1 = new page.
     */
    private void writeLines(BufferedWriter writer, String content, int advance) throws IOException {
        if (advance == -1) { // ADVANCING PAGE
            writer.write('\f');
        } else {
            for (int i = 0; i < advance - 1; i++) {
                writer.newLine();
            }
        }
        writer.write(content);
        writer.newLine();
    }
}