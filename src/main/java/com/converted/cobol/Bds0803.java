package com.converted.cobol;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal; // Included for compatibility, not used in this specific program
import java.text.DecimalFormat; // Included for compatibility, not used in this specific program

/**
 * Converted from: BDS0803
 * This program reads a member file and generates a formatted membership report with pagination.
 */
public class Bds0803 {

    // --- File I/O Handlers ---
    private BufferedReader memberFile;
    private BufferedWriter membershipReport;

    // --- File Section Records ---
    /**
     * Represents the record structure for Member-File (FD Member-File).
     * Using a Java record for immutability and conciseness.
     */
    static record MemberRec(String memberId, String memberName, String memberType, String gender) {
        /**
         * Parses a fixed-width string line into a MemberRec object.
         * @param line The raw string line from the input file.
         * @return A new MemberRec instance.
         */
        public static MemberRec fromLine(String line) {
            // Pad the line to prevent StringIndexOutOfBoundsException on short lines
            String paddedLine = String.format("%-27s", line);
            String memberId = paddedLine.substring(0, 5);
            String memberName = paddedLine.substring(5, 25);
            String memberType = paddedLine.substring(25, 26);
            String gender = paddedLine.substring(26, 27);
            return new MemberRec(memberId, memberName, memberType, gender);
        }
    }

    // The current record being processed
    private MemberRec memberRec;

    // --- Working-Storage Section ---

    // From 01 WS-FILE-STATUS. Simulates the end-of-file flag.
    private boolean wsMembFileEof = false;

    // From 01 Page-Heading.
    private static final String PAGE_HEADING = "Rolling Greens Golf Club - Membership Report";

    // From 01 Column-Headings.
    private static final String COLUMN_HEADINGS = "MemberID  Member Name         Type Gender";

    // From 01 Report-Footing.
    private static final String REPORT_FOOTING = "**** End of Membership Report ****";

    // From 01 Line-Count PIC 99.
    private int lineCount = 0;

    // From 01 Page-Count PIC 99.
    private int pageCount = 0;

    /**
     * Main execution method, equivalent to the PROCEDURE DIVISION.
     */
    public void run() {
        // try-with-resources handles OPEN and CLOSE for the files
        try (BufferedReader memberFileReader = new BufferedReader(new FileReader("MEMBERS.txt"));
             BufferedWriter membershipReportWriter = new BufferedWriter(new FileWriter("MEMRPT.txt"))) {

            this.memberFile = memberFileReader;
            this.membershipReport = membershipReportWriter;

            // Equivalent to 0000-Mainline paragraph
            perform1000Boj();
            perform2000Process();
            perform3000Eoj();

        } catch (IOException e) {
            // Handle potential file I/O errors
            e.printStackTrace();
        }
    }

    /**
     * Corresponds to COBOL paragraph 1000-BOJ (Beginning of Job).
     * Initializes the report and performs the first read.
     */
    private void perform1000Boj() throws IOException {
        perform6010PrintPageHeadings();
        perform5000ReadMemberFile();
    }

    /**
     * Corresponds to COBOL paragraph 2000-Process.
     * Loops through the input file records until the end is reached.
     */
    private void perform2000Process() throws IOException {
        // PERFORM 6020-Print-Report-Body UNTIL WS-Memb-File-EOF
        while (!wsMembFileEof) {
            perform6020PrintReportBody();
        }
    }

    /**
     * Corresponds to COBOL paragraph 3000-EOJ (End of Job).
     * Writes the final report footer.
     */
    private void perform3000Eoj() throws IOException {
        // WRITE Print-Line FROM Report-Footing AFTER ADVANCING 5 LINES.
        writeNewLines(4);
        membershipReport.write(REPORT_FOOTING);
        membershipReport.newLine();
    }

    /**
     * Corresponds to COBOL paragraph 5000-Read-Member-File.
     * Reads one record from the input file and sets the EOF flag if necessary.
     */
    private void perform5000ReadMemberFile() throws IOException {
        String line = memberFile.readLine();
        // AT END SET WS-Memb-File-EOF TO TRUE
        if (line == null) {
            wsMembFileEof = true;
        } else {
            memberRec = MemberRec.fromLine(line);
        }
    }

    /**
     * Corresponds to COBOL paragraph 6010-PrintPageHeadings.
     * Writes the main page and column headers for a new page.
     */
    private void perform6010PrintPageHeadings() throws IOException {
        // WRITE Print-Line FROM Page-Heading AFTER ADVANCING PAGE
        if (pageCount > 0) {
            membershipReport.write('\f'); // Form feed for new page
        }
        membershipReport.write(String.format("%-44s", PAGE_HEADING));
        membershipReport.newLine();

        // WRITE Print-Line FROM Column-Headings AFTER ADVANCING 2 LINES
        writeNewLines(1);
        membershipReport.write(String.format("%-41s", COLUMN_HEADINGS));
        membershipReport.newLine();

        // MOVE 3 TO Line-Count
        lineCount = 3;

        // ADD 1 TO Page-Count
        pageCount++;
    }

    /**
     * Corresponds to COBOL paragraph 6020-Print-Report-Body.
     * Handles pagination logic and prints a single detail line.
     */
    private void perform6020PrintReportBody() throws IOException {
        // IF NewPageRequired (VALUE 40 THRU 99)
        if (lineCount >= 40) {
            // WRITE Print-Line FROM Page-Footing AFTER ADVANCING 5 LINES
            writeNewLines(4);
            membershipReport.write(formatPageFooting());
            membershipReport.newLine();
            
            perform6010PrintPageHeadings();
        }

        // Move data and write detail line
        // WRITE Print-Line FROM Member-Detail-Line AFTER ADVANCING 1 LINE
        membershipReport.write(formatMemberDetailLine());
        membershipReport.newLine();

        // ADD 1 TO Line-Count
        lineCount++;

        // Read the next record
        perform5000ReadMemberFile();
    }

    // --- Formatting and Utility Methods ---

    /**
     * Formats the Page-Footing line from its constituent parts.
     * Corresponds to 01 Page-Footing.
     * @return The formatted page footing string.
     */
    private String formatPageFooting() {
        // 12 FILLER        PIC X(15) VALUE SPACES.
        // 12 FILLER        PIC X(7)  VALUE "Page : ".
        // 12 PrnPageNum    PIC Z9.
        String prnPageNum = String.format("%2d", pageCount).replace(' ', ' '); // Z9 format
        return String.format("%-15s%-7s%s", "", "Page : ", prnPageNum);
    }

    /**
     * Formats the Member-Detail-Line from the current memberRec.
     * Corresponds to 01 Member-Detail-Line.
     * @return The formatted detail line string.
     */
    private String formatMemberDetailLine() {
        // 12 FILLER        PIC X  VALUE SPACES.
        // 12 PrnMemberId   PIC X(5).
        // 12 FILLER        PIC X(4) VALUE SPACES.
        // 12 PrnMemberName PIC X(20).
        // 12 FILLER        PIC XX VALUE SPACES.
        // 12 PrnMemberType PIC X.
        // 12 FILLER        PIC X(4) VALUE SPACES.
        // 12 PrnGender     PIC X.
        return String.format(" %-5s    %-20s  %-1s    %-1s",
                memberRec.memberId(),
                memberRec.memberName(),
                memberRec.memberType(),
                memberRec.gender());
    }

    /**
     * Helper method to write a specified number of new lines.
     * @param count The number of new lines to write.
     */
    private void writeNewLines(int count) throws IOException {
        for (int i = 0; i < count; i++) {
            membershipReport.newLine();
        }
    }

    /**
     * Entry point for the Java application.
     * @param args Command line arguments (not used).
     */
    public static void main(String[] args) {
        new Bds0803().run();
    }
}