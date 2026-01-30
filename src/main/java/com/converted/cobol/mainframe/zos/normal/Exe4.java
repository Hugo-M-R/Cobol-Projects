package com.converted.cobol.mainframe.zos.normal;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.DecimalFormat;

/**
 * Convertido de: EXE4
 * Original author: Ari
 */
public class Exe4 {

    //<editor-fold desc="File Section Records">
    // FD MyWaetherCSV -> Representado por uma String lida do arquivo
    // FD MyWaether
    /**
     * Represents the MyDATAOutput record structure.
     */
    static class MyDataOutputRecord {
        // 05 StationNumber pic x(10).
        String stationNumber = "";
        // 05 Month pic x(10).
        String month = "";
        // 05 ADay pic x(10).
        String aDay = "";
        // 05 Year pic x(10).
        String year = "";
        // 05 MeanTemp pic x(10).
        String meanTemp = "";
        // 05 Fog pic x(10).
        String fog = "";
        // 05 Rian pic x(10).
        String rian = "";
        // 05 Snow pic x(10).
        String snow = "";
        // 05 Hail pic x(10).
        String hail = "";
        // 05 Thunder pic x(10).
        String thunder = "";
        // 05 Tornado pic x(10).
        String tornado = "";

        /**
         * Formats the record into a fixed-width string for writing to the output file.
         * Each field is padded or truncated to 10 characters.
         * @return The formatted string representation of the record.
         */
        public String toFileString() {
            StringBuilder sb = new StringBuilder();
            sb.append(padAndTruncate(stationNumber, 10));
            sb.append(padAndTruncate(month, 10));
            sb.append(padAndTruncate(aDay, 10));
            sb.append(padAndTruncate(year, 10));
            sb.append(padAndTruncate(meanTemp, 10));
            sb.append(padAndTruncate(fog, 10));
            sb.append(padAndTruncate(rian, 10));
            sb.append(padAndTruncate(snow, 10));
            sb.append(padAndTruncate(hail, 10));
            sb.append(padAndTruncate(thunder, 10));
            sb.append(padAndTruncate(tornado, 10));
            return sb.toString();
        }

        private static String padAndTruncate(String str, int length) {
            String s = (str == null) ? "" : str;
            if (s.length() > length) {
                return s.substring(0, length);
            }
            return String.format("%-" + length + "s", s);
        }
    }
    //</editor-fold>

    //<editor-fold desc="Working-Storage Section">
    // 01 FLAGS.
    // 05 LASTREC PIC X VALUE SPACE. -> Handled by checking if readLine() is null.
    
    // Unused variables from WORKING-STORAGE
    // 01 FILE-CHECK pic x(2).
    @SuppressWarnings("unused")
    private String fileCheck;
    // 01 ECP pic 9(4) BINARY VALUE 1140.
    @SuppressWarnings("unused")
    private int ecp = 1140;
    // 01 ACP pic 9(4) BINARY VALUE 819.
    @SuppressWarnings("unused")
    private int acp = 819;
    
    // Header1 and Header2 are defined in COBOL but never used, so they are omitted.
    //</editor-fold>

    /**
     * Main processing method, equivalent to the PROCEDURE DIVISION.
     */
    public void run() {
        // COBOL: PROCEDURE DIVISION.
        // The logic of Open-Files, ReadNextRecord, and CLOSE-STOP is combined here.
        
        // COBOL: OPEN INPUT MyWaetherCSV.
        // COBOL: OPEN OUTPUT MyWaether.
        // Using try-with-resources to automatically handle file opening and closing.
        try (BufferedReader myWaetherCsvReader = new BufferedReader(new FileReader("WEATIN"));
             BufferedWriter myWaetherWriter = new BufferedWriter(new FileWriter("WEATOUT"))) {

            // COBOL: PERFORM READ-RECORD
            String myData = readRecord(myWaetherCsvReader);

            // COBOL: PERFORM UNTIL LASTREC = 'Y'
            while (myData != null) {
                // COBOL: PERFORM Move_To_Output
                moveToOutput(myData, myWaetherWriter);
                
                // COBOL: PERFORM READ-RECORD (at the end of the loop)
                myData = readRecord(myWaetherCsvReader);
            }
            // COBOL: END-PERFORM.

        } catch (IOException e) {
            System.err.println("An error occurred during file processing.");
            e.printStackTrace();
        }
        
        // COBOL: STOP RUN.
        // The program terminates after the try-with-resources block.
    }

    /**
     * Reads a single record from the input file.
     * Equivalent to the READ-RECORD paragraph.
     * @param reader The BufferedReader for the input file.
     * @return The line read, or null if the end of the file is reached.
     * @throws IOException If an I/O error occurs.
     */
    private String readRecord(BufferedReader reader) throws IOException {
        // COBOL: READ MyWaetherCSV AT END MOVE 'Y' TO LASTREC.
        return reader.readLine();
    }

    /**
     * Processes a single input record and writes the formatted output record.
     * Equivalent to the Move_To_Output paragraph.
     * @param myData The input record string (from MyWaetherCSV).
     * @param writer The BufferedWriter for the output file.
     * @throws IOException If an I/O error occurs.
     */
    private void moveToOutput(String myData, BufferedWriter writer) throws IOException {
        // COBOL: MOVE SPACES to MyDATAOutput.
        MyDataOutputRecord outRec = new MyDataOutputRecord();

        // COBOL: UNSTRING MyDATA DELIMITED BY ',' INTO ...
        // The -1 limit ensures trailing empty fields are preserved.
        String[] parts = myData.split(",", -1);

        if (parts.length > 0) outRec.stationNumber = parts[0];
        if (parts.length > 1) outRec.month = parts[1];
        if (parts.length > 2) outRec.aDay = parts[2];
        if (parts.length > 3) outRec.year = parts[3];
        if (parts.length > 4) outRec.meanTemp = parts[4];
        if (parts.length > 5) outRec.fog = parts[5];
        if (parts.length > 6) outRec.rian = parts[6];
        if (parts.length > 7) outRec.snow = parts[7];
        if (parts.length > 8) outRec.hail = parts[8];
        if (parts.length > 9) outRec.thunder = parts[9];
        if (parts.length > 10) outRec.tornado = parts[10];

        // COBOL: WRITE MyDATAOutput.
        writer.write(outRec.toFileString());
        writer.newLine();
    }

    /**
     * Entry point for the application.
     * @param args Command line arguments (not used).
     */
    public static void main(String[] args) {
        new Exe4().run();
    }
}