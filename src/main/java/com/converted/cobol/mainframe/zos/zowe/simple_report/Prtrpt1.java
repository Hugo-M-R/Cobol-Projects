package com.converted.cobol.mainframe.zos.zowe.simple_report;

import java.io.BufferedReader;
import java.io.BufferedWriter;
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

    //<editor-fold desc="File and Record Structures">

    // FD MemberFile
    /**
     * Represents the 01 MemberRec structure.
     */
    static record MemberRec(String memberId, String memberName, int memberType, String memberGender) {
        /**
         * Parses a fixed-width string from members.dat into a MemberRec object.
         * 02 MemberId      PIC X(5).
         * 02 MemberName    PIC X(20).
         * 02 MemberType    PIC 9.
         * 02 MemberGender  PIC X.
         */
        public static MemberRec fromString(String line) {
            if (line.length() < 27) {
                // Handle short lines to prevent exceptions, maybe return a default/error record
                // For this conversion, we assume valid data as per COBOL's behavior before an I/O error.
                line = String.format("%-27s", line);
            }
            String memberId = line.substring(0, 5);
            String memberName = line.substring(5, 25);
            int memberType = Integer.parseInt(line.substring(25, 26));
            String memberGender = line.substring(26, 27);
            return new MemberRec(memberId, memberName, memberType, memberGender);
        }
    }

    //</editor-fold>

    //<editor-fold desc="Working-Storage Section">

    // File Status flags - In Java, these are largely replaced by exceptions and null checks.
    // WS-File-Status is simulated with boolean flags and exception handling.
    private boolean wsMemberEof = false;

    // Report layout constants
    private static final String PAGE_HEADING = "Rolling Greens Golf Club - Membership Report";
    private static final String COLUMN_HEADINGS = "MemberID  Member Name         Type Gender";
    private static final String REPORT_FOOTING = "**** End - Rolling Greens Member Report ****";

    // Counters
    private int lineCount = 0;
    private int pageCount = 0;

    // Condition for NewPageRequired (VALUE 40 THRU 99)
    private static final int LINES_PER_PAGE = 40;

    // Current record being processed
    private MemberRec currentMemberRec;

    // File I/O resources
    private BufferedReader memberFileReader;
    private BufferedWriter reportWriter;

    //</editor-fold>

    /**
     * Main entry point for the application.
     */
    public static void main(String[] args) {
        new Prtrpt1().run();
    }

    /**
     * Executes the main logic of the COBOL program.
     * It uses try-with-resources to manage file resources, which handles
     * OPEN, CLOSE, and I/O errors, replacing the COBOL file status checks.
     */
    public void run() {
        try (
            BufferedWriter writer = new BufferedWriter(new FileWriter("../spool/roster.rpt"));
            BufferedReader reader = new BufferedReader(new FileReader("../data/members.dat"))
        ) {
            this.reportWriter = writer;
            this.memberFileReader = reader;

            // The successful opening of files in try-with-resources is equivalent to
            // the checks for WS-Report-Good and WS-Member-Good in COBOL.
            // If opening fails, an IOException is thrown and caught below.

            mainline();

        } catch (IOException e) {
            // This catch block serves the purpose of the 9000-Abnormal-End paragraph
            // for file-related errors. It reports the error and terminates.
            System.err.println("**ERROR: A critical file I/O error occurred.");
            System.err.println("File Status Code is: " + e.getClass().getSimpleName());
            System.err.println("Message: " + e.getMessage());
        }
    }

    /**
     * Corresponds to 0000-Mainline in COBOL.
     * The main control flow of the program.
     */
    private void mainline() throws IOException {
        beginJob();
        process();
        endJob();
    }

    /**
     * Corresponds to 1000-Begin-Job.
     * Initializes the report and performs the first read.
     */
    private void beginJob() throws IOException {
        // 1010-Open-Report and 1020-Open-Member-File are handled by try-with-resources in run()
        printPageHeadings();
        readMemberFile();
    }

    /**
     * Corresponds to 2000-Process.
     * Processes records until the end of the member file is reached.
     */
    private void process() throws IOException {
        // PERFORM 6200-Print-Report-Body UNTIL WS-Member-EOF
        while (!wsMemberEof) {
            printReportBody();
        }
    }

    /**
     * Corresponds to 3000-End-Job.
     * Writes the final report footer. File closing is handled by try-with-resources.
     */
    private void endJob() throws IOException {
        // WRITE PrintLine FROM ReportFooting AFTER ADVANCING 5 LINES
        writeLine(REPORT_FOOTING, 5);
    }

    /**
     * Corresponds to 5000-Read-Member-File.
     * Reads a record from the member file and sets the EOF flag.
     * I/O errors are thrown and caught by the main run() method.
     */
    private void readMemberFile() throws IOException {
        String line = memberFileReader.readLine();
        // AT END SET WS-Member-EOF TO TRUE
        if (line == null) {
            wsMemberEof = true;
        } else {
            // The EVALUATE TRUE WHEN WS-Member-Okay is implicit.
            // If readLine() succeeds, the status is "Okay".
            // If it fails, it throws an IOException, which is the "OTHER" case.
            currentMemberRec = MemberRec.fromString(line);
        }
    }

    /**
     * Corresponds to 6100-Print-Page-Headings.
     * Prints the main page and column headers for a new page.
     */
    private void printPageHeadings() throws IOException {
        // WRITE PrintLine FROM PageHeading AFTER ADVANCING PAGE
        writeLine(PAGE_HEADING, -1); // -1 signifies new page
        // WRITE PrintLine FROM ColumnHeadings AFTER ADVANCING 2 LINES
        writeLine(COLUMN_HEADINGS, 2);
        // MOVE 3 TO LineCount
        lineCount = 3; // 1 for heading + 2 for columns (1 text, 1 blank)
        // ADD 1 TO PageCount
        pageCount++;
    }

    /**
     * Corresponds to 6200-Print-Report-Body.
     * Handles page breaks and prints a single member detail line.
     */
    private void printReportBody() throws IOException {
        // IF NewPageRequired
        if (lineCount >= LINES_PER_PAGE) {
            // MOVE PageCount TO PrnPageNum
            // WRITE PrintLine FROM PageFooting AFTER ADVANCING 5 LINES
            writeLine(formatPageFooting(pageCount), 5);
            // PERFORM 6100-Print-Page-Headings
            printPageHeadings();
        }

        // MOVE MemberId TO PrnMemberId, etc.
        String detailLine = formatMemberDetailLine(currentMemberRec);
        // WRITE PrintLine FROM MemberDetailLine AFTER ADVANCING 1 LINE
        writeLine(detailLine, 1);
        // ADD 1 TO LineCount
        lineCount++;
        // PERFORM 5000-Read-Member-File
        readMemberFile();
    }

    //<editor-fold desc="Formatting and I/O Helper Methods">

    /**
     * Formats the page footing line.
     * 01  PageFooting.
     *     02 FILLER        PIC X(15) VALUE SPACES.
     *     02 FILLER        PIC X(7)  VALUE "Page : ".
     *     02 PrnPageNum    PIC Z9.
     */
    private String formatPageFooting(int pageNum) {
        // Z9 format: leading zero is replaced by a space.
        String formattedPageNum = String.format("%2d", pageNum);
        return String.format("%15s%s%s", "", "Page : ", formattedPageNum);
    }

    /**
     * Formats the member detail line.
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
     * Helper method to write a line to the report with COBOL-style line advancing.
     * @param text The text to write.
     * @param linesToAdvance Number of lines to advance. 1 is next line, 2 is one blank line, etc.
     *                       A value of -1 signifies ADVANCING PAGE.
     */
    private void writeLine(String text, int linesToAdvance) throws IOException {
        if (linesToAdvance == -1) { // ADVANCING PAGE
            reportWriter.write('\f');
        } else {
            for (int i = 1; i < linesToAdvance; i++) {
                reportWriter.newLine();
            }
        }
        reportWriter.write(text);
        reportWriter.newLine();
    }

    //</editor-fold>
}