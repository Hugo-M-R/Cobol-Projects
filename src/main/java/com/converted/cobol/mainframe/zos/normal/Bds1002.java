package com.converted.cobol.mainframe.zos.normal;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.text.DecimalFormat;

/**
 * Converted from: BDS1002
 * Control Break program to process the Census file and produce
 * a report that shows, for each county, the most popular surname
 * and the number of times it occurs.
 * The Records in the sequential Census file are ordered on
 * ascending Surname within ascending CountyName.
 * The report must be printed in ascending CountyName order.
 */
public class Bds1002 {

    // --- FILE-CONTROL ---
    private static final String CENSUS_FILE_PATH = "DA-S-CENSFILE";
    private static final String REPORT_FILE_PATH = "DA-S-RPTFILE";

    // --- FILE SECTION ---

    /**
     * Represents the record structure of the CensusFile.
     * FD CensusFile.
     * 01 CensusRec.
     */
    static class CensusRec {
        // 02 CensusNum PIC 9(8).
        String censusNum;
        // 02 Surname PIC X(20).
        String surname;
        // 02 CountyName PIC X(9).
        String countyName;
    }

    // --- WORKING-STORAGE SECTION ---

    /**
     * Represents the structure for the detail line of the report.
     * 01 CountySurnameLine.
     */
    static class CountySurnameLine {
        // 02 PrnCountyName PIC X(9).
        String prnCountyName;
        // 02 PrnSurname PIC X(20).
        String prnSurname;
        // 02 PrnCount PIC BBBZZZ,ZZ9.
        int prnCount;

        /**
         * Formats the record into a fixed-length string for the report.
         * @return A formatted string representing the report line.
         */
        public String format() {
            // FILLER PIC X(3) VALUE SPACES is handled by the format string.
            return String.format("%-9s   %-20s%s",
                prnCountyName != null ? prnCountyName : "",
                prnSurname != null ? prnSurname : "",
                formatCount(prnCount));
        }
    }

    // Report Layouts
    // 01 ReportHeading.
    private static final String REPORT_HEADING = "             Popular Surname Report";
    // 01 SubjectHeading.
    private static final String SUBJECT_HEADING = "CountyName  Surname                  Count";
    // 01 ReportFooter.
    private static final String REPORT_FOOTER = "************* end of report ***************";

    // Working storage variables
    private CensusRec censusRec = new CensusRec();
    private boolean endOfCensusFile = false;

    // 01 PrevCountyName PIC X(9).
    private String prevCountyName;
    // 01 PrevSurname PIC X(20).
    private String prevSurname;
    // 01 MostPopularSurname PIC X(20).
    private String mostPopularSurname;
    // 01 MostPopularCount PIC 9(6).
    private int mostPopularCount;
    // 01 SurnameCount PIC 9(6).
    private int surnameCount;

    /**
     * Main entry point for the application.
     * @param args Command line arguments (not used).
     */
    public static void main(String[] args) {
        try {
            new Bds1002().run();
        } catch (IOException e) {
            System.err.println("An error occurred during file processing.");
            e.printStackTrace();
        }
    }

    /**
     * Executes the main logic of the COBOL program.
     * Corresponds to the PROCEDURE DIVISION.
     * @throws IOException if an I/O error occurs.
     */
    public void run() throws IOException {
        // 0000-Mainline.
        try (BufferedReader censusReader = new BufferedReader(new FileReader(CENSUS_FILE_PATH));
             BufferedWriter reportWriter = new BufferedWriter(new FileWriter(REPORT_FILE_PATH))) {

            perform1000Boj(censusReader, reportWriter);
            perform2000Process(censusReader, reportWriter);
            perform3000Eoj(reportWriter);
        }
    }

    /**
     * Corresponds to the 1000-BOJ paragraph.
     * Handles Beginning-Of-Job processing: opening files, writing headers, and initial read.
     */
    private void perform1000Boj(BufferedReader censusReader, BufferedWriter reportWriter) throws IOException {
        // OPEN INPUT/OUTPUT is handled by try-with-resources.
        reportWriter.write(REPORT_HEADING);
        reportWriter.newLine(); // AFTER ADVANCING 1 LINE
        reportWriter.write(SUBJECT_HEADING);
        reportWriter.newLine(); // AFTER ADVANCING 1 LINE

        // Initial read
        perform5000ReadCensusFile(censusReader);
    }

    /**
     * Corresponds to the 2000-Process paragraph.
     * Main processing loop that performs a control break on CountyName.
     */
    private void perform2000Process(BufferedReader censusReader, BufferedWriter reportWriter) throws IOException {
        // PERFORM UNTIL EndOfCensusFile
        while (!endOfCensusFile) {
            // MOVE CountyName TO PrevCountyName
            prevCountyName = censusRec.countyName;
            // MOVE ZEROS TO MostPopularCount
            mostPopularCount = 0;
            // MOVE SPACES TO MostPopularSurname
            mostPopularSurname = "";

            // PERFORM 2100-FindMostPopularSurname UNTIL CountyName NOT EQUAL TO PrevCountyName OR EndOfCensusFile
            while (!endOfCensusFile && censusRec.countyName.equals(prevCountyName)) {
                perform2100FindMostPopularSurname(censusReader);
            }

            // After processing all surnames for a county, prepare and write the result line.
            CountySurnameLine line = new CountySurnameLine();
            line.prnCountyName = prevCountyName;
            line.prnSurname = mostPopularSurname;
            line.prnCount = mostPopularCount;

            reportWriter.write(line.format());
            reportWriter.newLine(); // AFTER ADVANCING 1 LINE
        }
    }

    /**
     * Corresponds to the 2100-FindMostPopularSurname paragraph.
     * Finds the most popular surname for the current county.
     */
    private void perform2100FindMostPopularSurname(BufferedReader censusReader) throws IOException {
        // MOVE Surname TO PrevSurname.
        prevSurname = censusRec.surname;
        surnameCount = 0;

        // This loop corresponds to:
        // PERFORM 5000-Read-Census-File
        //    VARYING SurnameCount FROM 0 BY 1
        //         UNTIL Surname NOT EQUAL TO PrevSurname
        //               OR CountyName NOT EQUAL TO PrevCountyName
        //               OR EndOfCensusFile
        while (!endOfCensusFile &&
               censusRec.countyName.equals(prevCountyName) &&
               censusRec.surname.equals(prevSurname)) {
            surnameCount++;
            perform5000ReadCensusFile(censusReader);
        }

        // IF SurnameCount > MostPopularCount
        if (surnameCount > mostPopularCount) {
            // MOVE SurnameCount TO MostPopularCount
            mostPopularCount = surnameCount;
            // MOVE PrevSurname TO MostPopularSurname
            mostPopularSurname = prevSurname;
        }
    }

    /**
     * Corresponds to the 3000-EOJ paragraph.
     * Handles End-Of-Job processing: writing the report footer and closing files.
     */
    private void perform3000Eoj(BufferedWriter reportWriter) throws IOException {
        // AFTER ADVANCING 2 LINES (one from the last write's newLine, one from this)
        reportWriter.newLine();
        reportWriter.write(REPORT_FOOTER);
        reportWriter.newLine();
        // CLOSE CensusFile, SurnameReport is handled by try-with-resources.
    }

    /**
     * Corresponds to the 5000-Read-Census-File paragraph.
     * Reads a line from the CensusFile and parses it into the CensusRec object.
     */
    private void perform5000ReadCensusFile(BufferedReader reader) throws IOException {
        String line = reader.readLine();
        // AT END SET EndOfCensusFile TO TRUE
        if (line == null) {
            endOfCensusFile = true;
        } else {
            // Ensure line is long enough to prevent StringIndexOutOfBoundsException,
            // mimicking COBOL's behavior of padding with spaces.
            if (line.length() < 37) {
                line = String.format("%-37s", line);
            }
            censusRec.censusNum = line.substring(0, 8);
            censusRec.surname = line.substring(8, 28);
            censusRec.countyName = line.substring(28, 37);
        }
    }

    /**
     * Formats an integer count according to the COBOL PIC BBBZZZ,ZZ9.
     * This results in a 9-character, right-aligned, space-padded string.
     * @param count The integer value to format.
     * @return The formatted string.
     */
    private static String formatCount(int count) {
        if (count == 0) {
            return "        0";
        }
        DecimalFormat formatter = new DecimalFormat("###,##0");
        return String.format("%9s", formatter.format(count));
    }
}