package com.converted.cobol.mainframe.zos.normal;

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

    // --- File Section: Classes para representar os records de arquivo ---

    /**
     * Representa o record de saida MyDATAOutput.
     * FD MyWaether RECORDING MODE F.
     * 01 MyDATAOutput.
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
         * Formata o record para uma string de largura fixa para escrita no arquivo.
         * Cada campo tem 10 caracteres.
         */
        public String toFixedWidthString() {
            return formatField(stationNumber, 10) +
                   formatField(month, 10) +
                   formatField(aDay, 10) +
                   formatField(year, 10) +
                   formatField(meanTemp, 10) +
                   formatField(fog, 10) +
                   formatField(rian, 10) +
                   formatField(snow, 10) +
                   formatField(hail, 10) +
                   formatField(thunder, 10) +
                   formatField(tornado, 10);
        }

        /**
         * Helper para preencher ou truncar uma string para um comprimento fixo.
         */
        private String formatField(String value, int length) {
            if (value == null) {
                value = "";
            }
            if (value.length() > length) {
                return value.substring(0, length);
            }
            return String.format("%-" + length + "s", value);
        }
    }

    // --- Working-Storage Section ---

    // 01 FLAGS.
    // 05 LASTREC PIC X VALUE SPACE.
    private String lastRec = " ";

    // 01 FILE-CHECK pic x(2).
    private String fileCheck;

    // 01 ECP pic 9(4) BINARY VALUE 1140.
    private int ecp = 1140;

    // 01 ACP pic 9(4) BINARY VALUE 819.
    private int acp = 819;

    // 01 Header1. (Não utilizado no PROCEDURE DIVISION)
    private static final String HEADER_1 = "W  ID" + "   " + "  P NAME" + "   " + "  F NAME " + "YEAR" + "  " + "MONTH " + "  " + "DAY" + " " + "WORKER NUM" + " " + "GENDER";

    // 01 Header2. (Não utilizado no PROCEDURE DIVISION)
    private static final String HEADER_2 = "**********" + "***********************************************" + "**********";

    // Variáveis para manipulação de arquivos
    private BufferedReader myWaetherCsvReader;
    private String myData; // Representa 01 MyDATA pic x(80)

    /**
     * Ponto de entrada principal que executa a lógica do programa COBOL.
     * Corresponde ao fluxo principal da PROCEDURE DIVISION.
     */
    public void run() {
        try {
            // Corresponde a: Open-Files
            openFiles();

            // Corresponde a: ReadNextRecord
            readNextRecord();

        } catch (IOException e) {
            System.err.println("Erro durante o processamento do arquivo: " + e.getMessage());
            e.printStackTrace();
        } finally {
            // Corresponde a: CLOSE-STOP
            closeStop();
        }
    }

    /**
     * Corresponde ao parágrafo Open-Files.
     * OPEN INPUT MyWaetherCSV.
     * OPEN OUTPUT MyWaether.
     */
    private void openFiles() throws IOException {
        myWaetherCsvReader = new BufferedReader(new FileReader("WEATIN"));
        // O BufferedWriter será aberto no início do processamento
    }

    /**
     * Corresponde ao parágrafo ReadNextRecord.
     * Contém o loop principal de processamento.
     */
    private void readNextRecord() throws IOException {
        // O try-with-resources gerencia o BufferedWriter (arquivo de saída)
        try (BufferedWriter myWaetherWriter = new BufferedWriter(new FileWriter("WEATOUT"))) {
            // PERFORM READ-RECORD (leitura inicial)
            readRecord();

            // PERFORM UNTIL LASTREC = 'Y'
            while (!"Y".equals(lastRec)) {
                // PERFORM Move_To_Output
                moveToOutput(myWaetherWriter);
                // PERFORM READ-RECORD (leitura para a próxima iteração)
                readRecord();
            }
        }
    }

    /**
     * Corresponde ao parágrafo READ-RECORD.
     * READ MyWaetherCSV AT END MOVE 'Y' TO LASTREC.
     */
    private void readRecord() throws IOException {
        myData = myWaetherCsvReader.readLine();
        if (myData == null) {
            lastRec = "Y";
        }
    }

    /**
     * Corresponde ao parágrafo Move_To_Output.
     */
    private void moveToOutput(BufferedWriter writer) throws IOException {
        // MOVE SPACES to MyDATAOutput. (Implícito pela criação de um novo objeto)
        MyDataOutputRecord outputRecord = new MyDataOutputRecord();

        // UNSTRING MyDATA DELIMITED BY ',' INTO ...
        // Usar -1 como limite para garantir que campos vazios no final sejam contados
        String[] fields = myData.split(",", -1);

        if (fields.length > 0) outputRecord.stationNumber = fields[0].trim();
        if (fields.length > 1) outputRecord.month = fields[1].trim();
        if (fields.length > 2) outputRecord.aDay = fields[2].trim();
        if (fields.length > 3) outputRecord.year = fields[3].trim();
        if (fields.length > 4) outputRecord.meanTemp = fields[4].trim();
        if (fields.length > 5) outputRecord.fog = fields[5].trim();
        if (fields.length > 6) outputRecord.rian = fields[6].trim();
        if (fields.length > 7) outputRecord.snow = fields[7].trim();
        if (fields.length > 8) outputRecord.hail = fields[8].trim();
        if (fields.length > 9) outputRecord.thunder = fields[9].trim();
        if (fields.length > 10) outputRecord.tornado = fields[10].trim();

        // WRITE MyDATAOutput.
        writer.write(outputRecord.toFixedWidthString());
        writer.newLine();
    }

    /**
     * Corresponde ao parágrafo CLOSE-STOP.
     * CLOSE MyWaetherCSV.
     * CLOSE MyWaether. (Gerenciado pelo try-with-resources)
     * STOP RUN. (Implícito pelo fim do método run)
     */
    private void closeStop() {
        try {
            if (myWaetherCsvReader != null) {
                myWaetherCsvReader.close();
            }
        } catch (IOException e) {
            System.err.println("Erro ao fechar o arquivo de entrada: " + e.getMessage());
            e.printStackTrace();
        }
        // O programa termina após a execução do método run()
    }

    /**
     * Ponto de entrada da aplicação Java.
     */
    public static void main(String[] args) {
        new Exe4().run();
    }
}