package com.converted.cobol;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.Arrays;

/**
 * Convertido de: EXE4
 * Original author: Ari
 */
public class Exe4 {

    // FDs from FILE SECTION
    private static final String MYWAETHERCSV_INPUT_FILE = "WEATIN";
    private static final String MYWAETHER_OUTPUT_FILE = "WEATOUT";

    // Classes internas para records de arquivo
    /**
     * Represents the MyDATAOutput record from the FILE SECTION.
     * FD MyWaether RECORDING MODE F.
     * 01 MyDATAOutput.
     */
    static class MyDataOutput {
        // 05 StationNumber pic x(10).
        String stationNumber;
        // 05 Month pic x(10).
        String month;
        // 05 ADay pic x(10).
        String aDay;
        // 05 Year pic x(10).
        String year;
        // 05 MeanTemp pic x(10).
        String meanTemp;
        // 05 Fog pic x(10).
        String fog;
        // 05 Rian pic x(10).
        String rian;
        // 05 Snow pic x(10).
        String snow;
        // 05 Hail pic x(10).
        String hail;
        // 05 Thunder pic x(10).
        String thunder;
        // 05 Tornado pic x(10).
        String tornado;

        /**
         * Populates the record from a CSV line split into fields.
         * Corresponds to UNSTRING MyDATA DELIMITED BY ','.
         * @param fields The array of strings from the split CSV line.
         */
        public MyDataOutput(String[] fields) {
            this.stationNumber = fields.length > 0 ? fields[0] : "";
            this.month = fields.length > 1 ? fields[1] : "";
            this.aDay = fields.length > 2 ? fields[2] : "";
            this.year = fields.length > 3 ? fields[3] : "";
            this.meanTemp = fields.length > 4 ? fields[4] : "";
            this.fog = fields.length > 5 ? fields[5] : "";
            this.rian = fields.length > 6 ? fields[6] : "";
            this.snow = fields.length > 7 ? fields[7] : "";
            this.hail = fields.length > 8 ? fields[8] : "";
            this.thunder = fields.length > 9 ? fields[9] : "";
            this.tornado = fields.length > 10 ? fields[10] : "";
        }

        /**
         * Formats the record for writing to a file, padding each field to 10 characters.
         * This mimics the fixed-width layout of the COBOL record.
         * @return A formatted string representation of the record.
         */
        public String toFileString() {
            return padRight(stationNumber, 10) +
                   padRight(month, 10) +
                   padRight(aDay, 10) +
                   padRight(year, 10) +
                   padRight(meanTemp, 10) +
                   padRight(fog, 10) +
                   padRight(rian, 10) +
                   padRight(snow, 10) +
                   padRight(hail, 10) +
                   padRight(thunder, 10) +
                   padRight(tornado, 10);
        }

        /**
         * Helper method to pad a string on the right with spaces to a specific length.
         * Truncates if the string is longer than the desired length.
         * @param s The string to pad.
         * @param n The target length.
         * @return The padded/truncated string.
         */
        private static String padRight(String s, int n) {
            if (s == null) {
                s = "";
            }
            return String.format("%-" + n + "." + n + "s", s);
        }
    }

    // Variáveis de trabalho (WORKING-STORAGE SECTION)
    // 01 FLAGS.
    //   05 LASTREC PIC X VALUE SPACE.
    private String lastRec = " ";

    // 01 MyDATA pic x(80). (From FD MyWaetherCSV)
    private String myData;

    /**
     * Método principal que executa a lógica do programa COBOL.
     * Corresponde à PROCEDURE DIVISION.
     */
    public void run() throws IOException {
        // Corresponds to Open-Files paragraph
        // D DISPLAY 'Before OPENING'.
        System.out.println("Before OPENING");

        // OPEN INPUT MyWaetherCSV and OPEN OUTPUT MyWaether
        try (BufferedReader myWaetherCsvReader = new BufferedReader(new FileReader(MYWAETHERCSV_INPUT_FILE));
             BufferedWriter myWaetherWriter = new BufferedWriter(new FileWriter(MYWAETHER_OUTPUT_FILE))) {

            // D DISPLAY 'Succees OPENING'.
            System.out.println("Succees OPENING");

            // Corresponds to ReadNextRecord paragraph
            // PERFORM READ-RECORD
            readRecord(myWaetherCsvReader);

            // PERFORM UNTIL LASTREC = 'Y'
            while (!"Y".equals(lastRec)) {
                // PERFORM Move_To_Output
                moveToOutput(myWaetherWriter);
                // PERFORM READ-RECORD
                readRecord(myWaetherCsvReader);
            }
        }
        // Corresponds to CLOSE-STOP paragraph
        // CLOSE statements are handled by try-with-resources
        // STOP RUN is the end of this method execution
    }

    /**
     * Lê um único registro do arquivo de entrada.
     * Corresponde ao parágrafo READ-RECORD.
     * @param reader O BufferedReader para o arquivo de entrada.
     * @throws IOException Se ocorrer um erro de I/O.
     */
    private void readRecord(BufferedReader reader) throws IOException {
        // READ MyWaetherCSV
        myData = reader.readLine();
        // AT END MOVE 'Y' TO LASTREC
        if (myData == null) {
            lastRec = "Y";
        }
    }

    /**
     * Processa o registro lido e o escreve no arquivo de saída.
     * Corresponde ao parágrafo Move_To_Output.
     * @param writer O BufferedWriter para o arquivo de saída.
     * @throws IOException Se ocorrer um erro de I/O.
     */
    private void moveToOutput(BufferedWriter writer) throws IOException {
        // MOVE SPACES to MyDATAOutput. (Handled by creating a new object)

        // UNSTRING MyDATA DELIMITED BY ',' INTO ...
        // The -1 limit ensures that trailing empty strings are not discarded.
        String[] fields = myData.split(",", -1);
        MyDataOutput outputRecord = new MyDataOutput(fields);

        // WRITE MyDATAOutput.
        writer.write(outputRecord.toFileString());
        writer.newLine();
    }

    /**
     * Ponto de entrada do programa Java.
     * @param args Argumentos da linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        try {
            new Exe4().run();
        } catch (IOException e) {
            System.err.println("Ocorreu um erro durante o processamento do arquivo:");
            e.printStackTrace();
        }
    }
}