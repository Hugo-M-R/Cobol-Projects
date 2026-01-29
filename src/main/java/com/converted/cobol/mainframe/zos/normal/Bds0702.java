package com.converted.cobol.mainframe.zos.normal;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.DecimalFormat;

/**
 * Convertido de: BDS0702
 * Este programa lê um arquivo de registros de funcionários e exibe
 * informações formatadas de cada registro na saída padrão.
 */
public class Bds0702 {

    // COBOL: FD EMPFILE
    private static final String EMPFILE_NAME = "EMPFILE.dat";

    //<editor-fold desc="File Section Records">

    /**
     * Representa o registro EMPDETAILS do arquivo EMPFILE.
     * COBOL: 01 EMPDETAILS.
     */
    static class EmpDetails {
        // 02 EMPSSN PIC 9(9).
        String empssn;
        // 02 EMPNAME.
        // 03 EMPSURNAME PIC X(15).
        String empsurname;
        // 03 EMPFORENAME PIC X(10).
        String empforename;
        // 02 EMPDATEOFBIRTH.
        // 03 EMPYOB PIC 9(4).
        String empyob;
        // 03 EMPMOB PIC 99.
        String empmob;
        // 03 EMPDOB PIC 99.
        String empdob;
        // 02 EMPGENDER PIC X.
        String empgender;

        /**
         * Analisa uma linha de texto de layout fixo e a converte em um objeto EmpDetails.
         * @param line A linha de 43 caracteres do arquivo.
         * @return Um objeto EmpDetails preenchido.
         */
        public static EmpDetails parse(String line) {
            EmpDetails record = new EmpDetails();
            record.empssn = line.substring(0, 9);
            record.empsurname = line.substring(9, 24);
            record.empforename = line.substring(24, 34);
            record.empyob = line.substring(34, 38);
            record.empmob = line.substring(38, 40);
            record.empdob = line.substring(40, 42);
            record.empgender = line.substring(42, 43);
            return record;
        }
    }
    //</editor-fold>

    //<editor-fold desc="Working-Storage Section">

    // 01 FILE-STATUS.
    //    15 WS-EOF PIC X(1) VALUE 'N'.
    private String wsEof = "N";

    // Variável para armazenar o registro atual lido do arquivo
    private EmpDetails empDetails;

    //</editor-fold>

    /**
     * Ponto de entrada principal para a lógica do programa.
     * COBOL: PROCEDURE DIVISION. 0000-MAINLINE.
     */
    public void run() {
        // O bloco try-with-resources lida com OPEN e CLOSE do arquivo.
        try (BufferedReader empFileReader = new BufferedReader(new FileReader(EMPFILE_NAME))) {
            // PERFORM 1000-BOJ.
            boj1000(empFileReader);

            // PERFORM 2000-PROCESS UNTIL WS-EOF = 'Y'.
            while (!wsEof.equals("Y")) {
                process2000(empFileReader);
            }

            // PERFORM 3000-EOJ.
            eoj3000();

        } catch (IOException e) {
            System.err.println("Erro ao processar o arquivo: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Parágrafo de início de trabalho (Begin-Of-Job).
     * Realiza a leitura inicial do arquivo.
     * COBOL: 1000-BOJ.
     */
    private void boj1000(BufferedReader reader) throws IOException {
        // OPEN INPUT EMPFILE. (tratado pelo try-with-resources)
        // READ EMPFILE AT END MOVE 'Y' TO WS-EOF.
        readEmpfile(reader);
    }

    /**
     * Parágrafo de processamento principal.
     * Exibe os detalhes do registro atual e lê o próximo.
     * COBOL: 2000-PROCESS.
     */
    private void process2000(BufferedReader reader) throws IOException {
        // DISPLAY EMPFORENAME SPACE EMPSURNAME SPACE '- '
        // -    EMPMOB '/' EMPDOB '/' EMPYOB.
        System.out.printf("%s %s - %s/%s/%s%n",
                empDetails.empforename.trim(),
                empDetails.empsurname.trim(),
                empDetails.empmob,
                empDetails.empdob,
                empDetails.empyob);

        // READ EMPFILE AT END MOVE 'Y' TO WS-EOF.
        readEmpfile(reader);
    }

    /**
     * Parágrafo de fim de trabalho (End-Of-Job).
     * COBOL: 3000-EOJ.
     */
    private void eoj3000() {
        // CLOSE EMPFILE. (tratado pelo try-with-resources)
        // STOP RUN. (tratado pelo retorno do método run())
        System.out.println("Processamento do arquivo concluído.");
    }

    /**
     * Lógica auxiliar para ler um registro do arquivo e atualizar o status de EOF.
     * COBOL: READ EMPFILE...
     */
    private void readEmpfile(BufferedReader reader) throws IOException {
        String line = reader.readLine();
        if (line == null) {
            wsEof = "Y";
        } else {
            if (line.length() >= 43) {
                empDetails = EmpDetails.parse(line);
            } else {
                System.err.println("Aviso: Ignorando registro malformado (muito curto): " + line);
                // Lê a próxima linha para evitar um loop infinito se a linha curta for a última
                readEmpfile(reader);
            }
        }
    }

    /**
     * Ponto de entrada da aplicação Java.
     * @param args Argumentos da linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        new Bds0702().run();
    }
}