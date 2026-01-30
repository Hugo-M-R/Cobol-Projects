package com.converted.cobol;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.Objects;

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

    // --- FILE SECTION ---

    /**
     * Represents the 01 MemberRec record structure.
     */
    static class MemberRec {
        String memberId;      // PIC X(5)
        String memberName;    // PIC X(20)
        int memberType;       // PIC 9
        String memberGender;  // PIC X
    }

    // --- WORKING-STORAGE SECTION ---

    // 01 WS-File-Status (from COPY wsfst)
    private String wsReportStatus = "00";
    private String wsMemberStatus = "00";

    // 01 PageHeading
    private static final String PAGE_HEADING = "Rolling Greens Golf Club - Membership Report";

    // 01 ColumnHeadings
    private static final String COLUMN_HEADINGS = "MemberID  Member Name         Type Gender";

    // 01 ReportFooting
    private static final String REPORT_FOOTING = "**** End - Rolling Greens Member Report ****";

    // 01 LineCount
    private int lineCount = 0;
    // 88 NewPageRequired VALUE 40 THRU 99 -> implemented as lineCount >= 40

    // 01 PageCount
    private int pageCount = 0;

    // File I/O handlers
    private BufferedReader memberFileReader;
    private BufferedWriter membershipReportWriter;

    // Current record being processed
    private MemberRec memberRec = new MemberRec();

    /**
     * Ponto de entrada
     */
    public static void main(String[] args) {
        new Prtrpt1().run();
    }

    /**
     * Main execution flow, equivalent to the top-level PROCEDURE DIVISION logic.
     */
    public void run() {
        try {
            // 0000-Mainline
            mainline();
        } catch (Exception e) {
            System.err.println("An unrecoverable error occurred: " + e.getMessage());
            e.printStackTrace();
            abnormalEnd("RUN", "99");
        }
    }

    /**
     * PROCEDURE DIVISION.
     * 0000-Mainline.
     */
    private void mainline() {
        // PERFORM 1000-Begin-Job.
        beginJob();

        // If files opened successfully, proceed.
        if (isWsMemberGood() && isWsReportGood()) {
            // PERFORM 2000-Process.
            processRecords();
            // PERFORM 3000-End-Job.
            endJob();
        }
        // STOP RUN is implicit at the end of this method or via System.exit in abnormalEnd.
    }

    /**
     * 1000-Begin-Job.
     */
    private void beginJob() {
        // PERFORM 1010-Open-Report.
        openReport();
        if (!isWsReportGood()) return;

        // PERFORM 1020-Open-Member-File.
        openMemberFile();
        if (!isWsMemberGood()) return;

        // PERFORM 6100-Print-Page-Headings.
        printPageHeadings();

        // PERFORM 5000-Read-Member-File. (Priming read)
        readMemberFile();
    }

    /**
     * 1010-Open-Report.
     */
    private void openReport() {
        try {
            // OPEN OUTPUT MembershipReport.
            membershipReportWriter = new BufferedWriter(new FileWriter("../spool/roster.rpt"));
            wsReportStatus = "00"; // Simulates successful open
        } catch (IOException e) {
            wsReportStatus = "30"; // Generic I/O error code
            // EVALUATE TRUE WHEN OTHER
            moveAndPerformAbnormalEnd("1010", wsReportStatus);
        }
    }

    /**
     * 1020-Open-Member-File.
     */
    private void openMemberFile() {
        try {
            // OPEN INPUT MemberFile.
            memberFileReader = new BufferedReader(new FileReader("../data/members.dat"));
            wsMemberStatus = "00"; // Simulates successful open
        } catch (FileNotFoundException e) {
            wsMemberStatus = "35"; // File not found
            // EVALUATE TRUE WHEN OTHER
            moveAndPerformAbnormalEnd("1020", wsMemberStatus);
        } catch (IOException e) {
            wsMemberStatus = "30"; // Generic I/O error
            moveAndPerformAbnormalEnd("1020", wsMemberStatus);
        }
    }

    /**
     * 2000-Process.
     */
    private void processRecords() {
        // PERFORM 6200-Print-Report-Body UNTIL WS-Member-EOF.
        while (!isWsMemberEof()) {
            printReportBody();
        }
    }

    /**
     * 3000-End-Job.
     */
    private void endJob() {
        try {
            // WRITE PrintLine FROM ReportFooting AFTER ADVANCING 5 LINES.
            for (int i = 0; i < 4; i++) {
                membershipReportWriter.newLine();
            }
            membershipReportWriter.write(REPORT_FOOTING);
            membershipReportWriter.newLine();
        } catch (IOException e) {
            // Error writing footer, but we'll proceed to close files.
            System.err.println("Error writing report footer: " + e.getMessage());
        } finally {
            // CLOSE MemberFile, MembershipReport.
            closeFiles();
        }
    }

    /**
     * 5000-Read-Member-File.
     */
    private void readMemberFile() {
        try {
            // READ MemberFile
            String line = memberFileReader.readLine();
            if (line == null) {
                // AT END SET WS-Member-EOF TO TRUE
                wsMemberStatus = "10"; // EOF
            } else {
                // Parse the fixed-width record
                if (line.length() >= 27) {
                    memberRec.memberId = line.substring(0, 5);
                    memberRec.memberName = line.substring(5, 25);
                    memberRec.memberType = Integer.parseInt(line.substring(25, 26));
                    memberRec.memberGender = line.substring(26, 27);
                    wsMemberStatus = "00"; // OK
                } else {
                    wsMemberStatus = "99"; // Custom error: Invalid record length
                    moveAndPerformAbnormalEnd("5000", wsMemberStatus);
                }
            }
        } catch (IOException e) {
            wsMemberStatus = "30"; // I/O error
            moveAndPerformAbnormalEnd("5000", wsMemberStatus);
        } catch (NumberFormatException e) {
            wsMemberStatus = "98"; // Custom error: Invalid numeric data
            moveAndPerformAbnormalEnd("5000", wsMemberStatus);
        }
    }

    /**
     * 6100-Print-Page-Headings.
     */
    private void printPageHeadings() {
        try {
            // ADD 1 TO PageCount.
            pageCount++;
            // WRITE PrintLine FROM PageHeading AFTER ADVANCING PAGE
            if (pageCount > 1) {
                membershipReportWriter.write("\f"); // Form feed for new page
            }
            membershipReportWriter.write(PAGE_HEADING);
            membershipReportWriter.newLine();

            // WRITE PrintLine FROM ColumnHeadings AFTER ADVANCING 2 LINES
            membershipReportWriter.newLine();
            membershipReportWriter.write(COLUMN_HEADINGS);
            membershipReportWriter.newLine();

            // MOVE 3 TO LineCount
            lineCount = 3;
        } catch (IOException e) {
            wsReportStatus = "30";
            moveAndPerformAbnormalEnd("6100", wsReportStatus);
        }
    }

    /**
     * 6200-Print-Report-Body.
     */
    private void printReportBody() {
        try {
            // IF NewPageRequired
            if (lineCount >= 40) {
                // WRITE PrintLine FROM PageFooting AFTER ADVANCING 5 LINES
                for (int i = 0; i < 4; i++) {
                    membershipReportWriter.newLine();
                }
                membershipReportWriter.write(formatPageFooting());
                membershipReportWriter.newLine();

                // PERFORM 6100-Print-Page-Headings
                printPageHeadings();
            }

            // MOVE data to Prn fields and WRITE
            String detailLine = formatMemberDetailLine(memberRec);
            // WRITE PrintLine FROM MemberDetailLine AFTER ADVANCING 1 LINE.
            membershipReportWriter.write(detailLine);
            membershipReportWriter.newLine();

            // ADD 1 TO LineCount.
            lineCount++;

            // PERFORM 5000-Read-Member-File.
            readMemberFile();
        } catch (IOException e) {
            wsReportStatus = "30";
            moveAndPerformAbnormalEnd("6200", wsReportStatus);
        }
    }

    /**
     * 9000-Abnormal-End.
     */
    private void abnormalEnd(String paragraph, String code) {
        String errorLine = formatAbnormalLine(paragraph, code);
        System.err.println(errorLine);
        try {
            // Attempt to write the error to the report file if it's open
            if (membershipReportWriter != null) {
                // WRITE PrintLine FROM Abnormal-Line AFTER ADVANCING PAGE.
                membershipReportWriter.write("\f"); // New page for error
                membershipReportWriter.write(errorLine);
                membershipReportWriter.newLine();
            }
        } catch (IOException e) {
            // Can't write to report, error is already on stderr
        } finally {
            // CLOSE MemberFile, MembershipReport.
            closeFiles();
            // STOP RUN.
            System.exit(1);
        }
    }

    // --- Helper and Formatting Methods ---

    /**
     * Helper to set parameters and call abnormalEnd.
     */
    private void moveAndPerformAbnormalEnd(String paragraph, String code) {
        abnormalEnd(paragraph, code);
    }

    /**
     * Formats the 01 MemberDetailLine.
     */
    private String formatMemberDetailLine(MemberRec rec) {
        return String.format(" %-5s    %-20s  %d    %s",
            rec.memberId,
            rec.memberName,
            rec.memberType,
            rec.memberGender);
    }

    /**
     * Formats the 01 PageFooting.
     */
    private String formatPageFooting() {
        // 02 PrnPageNum PIC Z9.
        DecimalFormat pageNumFormat = new DecimalFormat(" 0");
        return String.format("%15s%s%s",
            "",
            "Page : ",
            pageNumFormat.format(pageCount));
    }

    /**
     * Formats the 01 Abnormal-Line.
     */
    private String formatAbnormalLine(String paragraph, String code) {
        return String.format("**ERROR: %-4s File Status Code is: %-2s", paragraph, code);
    }

    /**
     * Closes all open file resources.
     */
    private void closeFiles() {
        try {
            if (memberFileReader != null) {
                memberFileReader.close();
            }
        } catch (IOException e) {
            System.err.println("Failed to close member file: " + e.getMessage());
        }
        try {
            if (membershipReportWriter != null) {
                membershipReportWriter.close();
            }
        } catch (IOException e) {
            System.err.println("Failed to close report file: " + e.getMessage());
        }
    }

    // --- File Status Condition Helpers (88 levels) ---

    private boolean isWsReportGood() {
        return Objects.equals(wsReportStatus, "00");
    }

    private boolean isWsMemberGood() {
        return Objects.equals(wsMemberStatus, "00");
    }

    private boolean isWsMemberEof() {
        return Objects.equals(wsMemberStatus, "10");
    }
}