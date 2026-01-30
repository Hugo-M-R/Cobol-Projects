package com.converted.cobol.mainframe.zos.normal;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.text.DecimalFormat;
import java.util.Objects;

/**
 * Converted from: BDS1002
 * Description: Control Break program to process the Census file and produce
 * a report that shows, for each county, the most popular surname
 * and the number of times it occurs.
 */
public class Bds1002 {

    // --- FILE SECTION ---

    /**
     * Represents the record structure of the input CensusFile.
     * Corresponds to FD CensusFile and 01 CensusRec.
     */
    static class CensusRec {
        // 02 CensusNum PIC 9(8)
        String censusNum;
        // 02 Surname PIC X(20)
        String surname;
        // 02 CountyName PIC X(9)
        String countyName;

        /**
         * Parses a fixed-width string line into a CensusRec object.
         * @param line The string line read from the file.
         * @return A populated CensusRec object.
         */
        public static CensusRec parse(String line) {
            if (line == null || line.length() < 37) {
                // In a real-world scenario, handle this error more robustly.
                return null;
            }
            CensusRec rec = new CensusRec();
            rec.censusNum = line.substring(0, 8);
            rec.surname = line.substring(8, 28);
            rec.countyName = line.substring(28, 37);
            return rec;
        }
    }

    // --- WORKING-STORAGE SECTION ---

    // 01 ReportHeading
    private static final String REPORT_HEADING = "             Popular Surname Report";

    // 01 SubjectHeading
    private static final String SUBJECT_HEADING = "CountyName  Surname                  Count";

    // 01 ReportFooter
    private static final String REPORT_FOOTER = "************* end of report ***************";

    // Working variables
    private CensusRec censusRec;
    // 88 EndOfCensusFile
    private boolean endOfCensusFile = false;

    // 01 PrevCountyName PIC X(9)
    private String prevCountyName;
    // 01 PrevSurname PIC X(20)
    private String prevSurname;
    // 01 MostPopularSurname PIC X(20)
    private String mostPopularSurname;
    // 01 MostPopularCount PIC 9(6)
    private long mostPopularCount;
    // 01 SurnameCount PIC 9(6)
    private long surnameCount;

    // File names from ASSIGN clause
    private static final String CENSUS_FILE_NAME = "CENSFILE.DAT";
    private static final String REPORT_FILE_NAME = "RPTFILE.DAT";

    /**
     * Main entry point for the application.
     * @param args Command line arguments (not used).
     */
    public static void main(String[] args) {
        new Bds1002().run();
    }

    /**
     * Main processing logic, equivalent to 0000-Mainline in COBOL.
     */
    public void run() {
        try (BufferedReader censusFileReader = new BufferedReader(new FileReader(CENSUS_FILE_NAME));
             BufferedWriter surnameReportWriter = new BufferedWriter(new FileWriter(REPORT_FILE_NAME))) {

            // PERFORM 1000-BOJ
            boj(surnameReportWriter, censusFileReader);

            // PERFORM 2000-Process
            processRecords(surnameReportWriter, censusFileReader);

            // PERFORM 3000-EOJ
            eoj(surnameReportWriter);

        } catch (IOException e) {
            System.err.println("An error occurred during file processing: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Beginning of Job routine.
     * Corresponds to 1000-BOJ.
     */
    private void boj(BufferedWriter writer, BufferedReader reader) throws IOException {
        // OPEN INPUT/OUTPUT is handled by try-with-resources

        // WRITE PrintLine FROM ReportHeading AFTER ADVANCING 1 LINE
        writer.write(REPORT_HEADING);
        writer.newLine();

        // WRITE PrintLine FROM SubjectHeading AFTER ADVANCING 1 LINE
        writer.write(SUBJECT_HEADING);
        writer.newLine();

        // PERFORM 5000-Read-Census-File (Priming read)
        readCensusFile(reader);
    }

    /**
     * Main record processing loop with control break logic.
     * Corresponds to 2000-Process.
     */
    private void processRecords(BufferedWriter writer, BufferedReader reader) throws IOException {
        // PERFORM UNTIL EndOfCensusFile
        while (!endOfCensusFile) {
            // MOVE CountyName TO PrevCountyName
            prevCountyName = censusRec.countyName;

            // MOVE ZEROS TO MostPopularCount
            mostPopularCount = 0;

            // MOVE SPACES TO MostPopularSurname
            mostPopularSurname = "";

            // PERFORM 2100-FindMostPopularSurname UNTIL CountyName NOT EQUAL TO PrevCountyName OR EndOfCensusFile
            while (!endOfCensusFile && Objects.equals(censusRec.countyName, prevCountyName)) {
                findMostPopularSurname(reader);
            }

            // After processing all surnames for a county, write the result
            // MOVE MostPopularCount TO PrnCount
            // MOVE MostPopularSurname TO PrnSurname
            // WRITE PrintLine FROM CountySurnameLine AFTER ADVANCING 1 LINE
            String outputLine = formatCountySurnameLine(prevCountyName, mostPopularSurname, mostPopularCount);
            writer.write(outputLine);
            writer.newLine();
        }
    }

    /**
     * Finds the most popular surname within the current county group.
     * Corresponds to 2100-FindMostPopularSurname.
     */
    private void findMostPopularSurname(BufferedReader reader) throws IOException {
        // MOVE Surname TO PrevSurname
        prevSurname = censusRec.surname;

        // This block replaces the PERFORM 5000-Read-Census-File VARYING SurnameCount...
        surnameCount = 0;
        while (!endOfCensusFile &&
               Objects.equals(censusRec.countyName, prevCountyName) &&
               Objects.equals(censusRec.surname, prevSurname)) {
            surnameCount++;
            // PERFORM 5000-Read-Census-File
            readCensusFile(reader);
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
     * End of Job routine.
     * Corresponds to 3000-EOJ.
     */
    private void eoj(BufferedWriter writer) throws IOException {
        // WRITE PrintLine FROM ReportFooter AFTER ADVANCING 2 LINES
        writer.newLine();
        writer.write(REPORT_FOOTER);
        writer.newLine();

        // CLOSE is handled by try-with-resources
    }

    /**
     * Reads a single record from the census file.
     * Corresponds to 5000-Read-Census-File.
     */
    private void readCensusFile(BufferedReader reader) throws IOException {
        String line = reader.readLine();
        if (line == null) {
            // AT END SET EndOfCensusFile TO TRUE
            endOfCensusFile = true;
        } else {
            censusRec = CensusRec.parse(line);
        }
    }

    /**
     * Formats the detail line for the report.
     * Corresponds to the structure of 01 CountySurnameLine.
     */
    private String formatCountySurnameLine(String county, String surname, long count) {
        // PrnCountyName PIC X(9)
        // FILLER PIC X(3)
        // PrnSurname PIC X(20)
        // PrnCount PIC BBBZZZ,ZZ9
        return String.format("%-9s   %-20s%s",
                county != null ? county.trim() : "",
                surname != null ? surname.trim() : "",
                formatCount(count));
    }

    /**
     * Formats a number according to PIC BBBZZZ,ZZ9.
     * Total width is 9 characters.
     * B = Blank when zero, Z = Zero suppress.
     */
    private String formatCount(long count) {
        if (count == 0) {
            return " ".repeat(9);
        }
        // ZZZ,ZZ9 format
        DecimalFormat df = new DecimalFormat("###,##0");
        String formattedNumber = df.format(count);
        // Pad with leading spaces to a total width of 9
        return String.format("%9s", formattedNumber);
    }
}