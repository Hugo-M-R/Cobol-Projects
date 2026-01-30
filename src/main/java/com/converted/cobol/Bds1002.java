package com.converted.cobol;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.text.DecimalFormat;

/**
 * Converted from: BDS1002
 *
 * COBOL Program Description:
 * Control Break program to process the Census file and produce
 * a report that shows, for each county, the most popular surname
 * and the number of times it occurs.
 * The Records in the sequential Census file are ordered on
 * ascending Surname within ascending CountyName.
 * The report must be printed in ascending CountyName order.
 */
public class Bds1002 {

    // --- File Section Records ---

    /**
     * Represents the record structure of CensusFile.
     * <pre>
     * 01  CensusRec.
     *     02 CensusNum            PIC 9(8).
     *     02 Surname              PIC X(20).
     *     02 CountyName           PIC X(9).
     * </pre>
     */
    static class CensusRec {
        String censusNum;  // PIC 9(8)
        String surname;    // PIC X(20)
        String countyName; // PIC X(9)

        /**
         * Parses a fixed-width string into a CensusRec object.
         * Total length: 8 + 20 + 9 = 37.
         */
        public static CensusRec parse(String line) {
            CensusRec rec = new CensusRec();
            if (line.length() >= 37) {
                rec.censusNum = line.substring(0, 8);
                rec.surname = line.substring(8, 28);
                rec.countyName = line.substring(28, 37);
            } else {
                // Handle potentially short lines gracefully
                rec.censusNum = padRight(line.length() > 0 ? line.substring(0, Math.min(line.length(), 8)) : "", 8);
                rec.surname = padRight(line.length() > 8 ? line.substring(8, Math.min(line.length(), 28)) : "", 20);
                rec.countyName = padRight(line.length() > 28 ? line.substring(28, Math.min(line.length(), 37)) : "", 9);
            }
            return rec;
        }

        private static String padRight(String s, int n) {
            return String.format("%-" + n + "s", s);
        }
    }

    /**
     * Represents the structure for a detail line in the report.
     * <pre>
     * 01  CountySurnameLine.
     *     02 PrnCountyName        PIC X(9).
     *     02 FILLER               PIC X(3) VALUE SPACES.
     *     02 PrnSurname           PIC X(20).
     *     02 PrnCount             PIC BBBZZZ,ZZ9.
     * </pre>
     */
    static class CountySurnameLine {
        String prnCountyName;
        String prnSurname;
        int prnCount;

        private static final DecimalFormat COUNT_FORMAT = new DecimalFormat("###,##0");

        /**
         * Formats the data into a fixed-width string for the report.
         */
        public String format() {
            // PIC BBBZZZ,ZZ9 is a 10-character field, right-aligned, with comma, blank when zero.
            String formattedCount = (prnCount == 0) ? "" : COUNT_FORMAT.format(prnCount);
            String paddedCount = String.format("%10s", formattedCount);

            return String.format("%-9s   %-20s%s",
                prnCountyName != null ? prnCountyName : "",
                prnSurname != null ? prnSurname : "",
                paddedCount);
        }
    }

    // --- Working-Storage Section Variables ---

    // Report constants
    private static final String REPORT_HEADING = "             Popular Surname Report";
    private static final String SUBJECT_HEADING = "CountyName  Surname                  Count";
    private static final String REPORT_FOOTER = "************* end of report ***************";

    // Report line structure
    private final CountySurnameLine countySurnameLine = new CountySurnameLine();

    // Control break and counting variables
    private String prevCountyName;
    private String prevSurname;
    private String mostPopularSurname;
    private int mostPopularCount;
    private int surnameCount;

    // Program status flags
    private boolean endOfCensusFile = false;

    // Current record from input file
    private CensusRec censusRec;

    /**
     * Main execution method, equivalent to 0000-Mainline.
     */
    public void run(String censusFilePath, String reportFilePath) {
        try (BufferedReader censusFile = new BufferedReader(new FileReader(censusFilePath));
             BufferedWriter surnameReport = new BufferedWriter(new FileWriter(reportFilePath))) {

            // PERFORM 1000-BOJ
            boj1000(surnameReport, censusFile);

            // PERFORM 2000-Process
            process2000(surnameReport, censusFile);

            // PERFORM 3000-EOJ
            eoj3000(surnameReport);

        } catch (IOException e) {
            System.err.println("An I/O error occurred: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Corresponds to COBOL paragraph 1000-BOJ (Begin Of Job).
     * Initializes the report and performs the first read.
     */
    private void boj1000(BufferedWriter surnameReport, BufferedReader censusFile) throws IOException {
        // OPEN INPUT/OUTPUT is handled by try-with-resources

        // WRITE PrintLine FROM ReportHeading AFTER ADVANCING 1 LINE
        surnameReport.write(REPORT_HEADING);
        surnameReport.newLine();

        // WRITE PrintLine FROM SubjectHeading AFTER ADVANCING 1 LINE
        surnameReport.write(SUBJECT_HEADING);
        surnameReport.newLine();

        // PERFORM 5000-Read-Census-File
        readCensusFile5000(censusFile);
    }

    /**
     * Corresponds to COBOL paragraph 2000-Process.
     * Main control break processing loop.
     */
    private void process2000(BufferedWriter surnameReport, BufferedReader censusFile) throws IOException {
        // PERFORM UNTIL EndOfCensusFile
        while (!endOfCensusFile) {
            // Start of a new county control break
            prevCountyName = censusRec.countyName;
            countySurnameLine.prnCountyName = censusRec.countyName;
            mostPopularCount = 0;
            mostPopularSurname = "";

            // PERFORM 2100-FindMostPopularSurname UNTIL CountyName NOT EQUAL TO PrevCountyName OR EndOfCensusFile
            while (!endOfCensusFile && censusRec.countyName.equals(prevCountyName)) {
                findMostPopularSurname2100(censusFile);
            }

            // After the county changes, write the summary line for the previous county
            countySurnameLine.prnCount = mostPopularCount;
            countySurnameLine.prnSurname = mostPopularSurname;
            surnameReport.write(countySurnameLine.format());
            surnameReport.newLine();
        }
    }

    /**
     * Corresponds to COBOL paragraph 2100-FindMostPopularSurname.
     * Processes a group of records with the same surname within the current county.
     */
    private void findMostPopularSurname2100(BufferedReader censusFile) throws IOException {
        // Start of a new surname group
        prevSurname = censusRec.surname;
        surnameCount = 0;

        // This loop corresponds to:
        // PERFORM 5000-Read-Census-File VARYING SurnameCount FROM 0 BY 1
        // UNTIL Surname NOT EQUAL TO PrevSurname OR CountyName NOT EQUAL TO PrevCountyName OR EndOfCensusFile
        while (!endOfCensusFile &&
               censusRec.countyName.equals(prevCountyName) &&
               censusRec.surname.equals(prevSurname)) {
            surnameCount++;
            readCensusFile5000(censusFile);
        }

        // IF SurnameCount > MostPopularCount
        if (surnameCount > mostPopularCount) {
            mostPopularCount = surnameCount;
            mostPopularSurname = prevSurname;
        }
    }

    /**
     * Corresponds to COBOL paragraph 3000-EOJ (End Of Job).
     * Writes the report footer.
     */
    private void eoj3000(BufferedWriter surnameReport) throws IOException {
        // WRITE PrintLine FROM ReportFooter AFTER ADVANCING 2 LINES
        surnameReport.newLine();
        surnameReport.write(REPORT_FOOTER);
        surnameReport.newLine();

        // CLOSE CensusFile, SurnameReport is handled by try-with-resources
    }

    /**
     * Corresponds to COBOL paragraph 5000-Read-Census-File.
     * Reads and parses one line from the input file.
     */
    private void readCensusFile5000(BufferedReader censusFile) throws IOException {
        String line = censusFile.readLine();

        // AT END SET EndOfCensusFile TO TRUE
        if (line == null) {
            endOfCensusFile = true;
            censusRec = null; // No more records
        } else {
            censusRec = CensusRec.parse(line);
        }
    }

    /**
     * Entry point of the application.
     * Corresponds to GOBACK in 0000-Mainline.
     */
    public static void main(String[] args) {
        if (args.length != 2) {
            System.err.println("Usage: java com.converted.cobol.Bds1002 <inputFile> <outputFile>");
            System.err.println("Maps COBOL DD names: DA-S-CENSFILE -> <inputFile>, DA-S-RPTFILE -> <outputFile>");
            System.exit(1);
        }
        new Bds1002().run(args[0], args[1]);
    }
}