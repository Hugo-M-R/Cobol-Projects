package com.converted.cobol;

import java.io.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.text.DecimalFormat;
import java.util.Arrays;

/**
 * Convertido de: ODS0001
 * Este programa lê um arquivo de dados de contas de cliente (binário com campos COMP-3)
 * e gera um relatório de texto formatado.
 */
public class Ods0001 {

    // --- FILE SECTION ---

    /**
     * Representa o registro de entrada ACCT-REC.
     * COBOL: FD ACCT-REC
     */
    private static class AcctFields {
        String acctNo;
        BigDecimal acctLimit;
        BigDecimal acctBalance;
        String lastName;
        String firstName;
        ClientAddr clientAddr = new ClientAddr();
        String reserved;
        String comments;

        static class ClientAddr {
            String streetAddr;
            String cityCounty;
            String usaState;
        }

        /**
         * Analisa um array de bytes de comprimento fixo e preenche os campos deste objeto.
         * @param recordData O array de bytes lido do arquivo de entrada.
         */
        public void parse(byte[] recordData) {
            // COBOL: 05 ACCT-NO PIC X(8).
            this.acctNo = new String(recordData, 0, 8, StandardCharsets.ISO_8859_1);
            // COBOL: 05 ACCT-LIMIT PIC S9(7)V99 COMP-3. (5 bytes)
            this.acctLimit = parsePackedDecimal(recordData, 8, 5, 2);
            // COBOL: 05 ACCT-BALANCE PIC S9(7)V99 COMP-3. (5 bytes)
            this.acctBalance = parsePackedDecimal(recordData, 13, 5, 2);
            // COBOL: 05 LAST-NAME PIC X(20).
            this.lastName = new String(recordData, 18, 20, StandardCharsets.ISO_8859_1);
            // COBOL: 05 FIRST-NAME PIC X(15).
            this.firstName = new String(recordData, 38, 15, StandardCharsets.ISO_8859_1);
            // COBOL: 10 STREET-ADDR PIC X(25).
            this.clientAddr.streetAddr = new String(recordData, 53, 25, StandardCharsets.ISO_8859_1);
            // COBOL: 10 CITY-COUNTY PIC X(20).
            this.clientAddr.cityCounty = new String(recordData, 78, 20, StandardCharsets.ISO_8859_1);
            // COBOL: 10 USA-STATE PIC X(15).
            this.clientAddr.usaState = new String(recordData, 98, 15, StandardCharsets.ISO_8859_1);
            // COBOL: 05 RESERVED PIC X(7).
            this.reserved = new String(recordData, 113, 7, StandardCharsets.ISO_8859_1);
            // COBOL: 05 COMMENTS PIC X(50).
            this.comments = new String(recordData, 120, 50, StandardCharsets.ISO_8859_1);
        }
    }

    /**
     * Representa o registro de saída PRINT-LINE.
     * COBOL: FD PRINT-LINE
     */
    private static class FdPrintRec {
        String acctNoO;
        String acctLimitO;
        String acctBalanceO;
        String lastNameO;
        String firstNameO;
        String commentsO;

        /**
         * Formata os campos em uma única linha de texto de largura fixa para o relatório.
         * @return A linha formatada do relatório.
         */
        public String format() {
            return String.format("%-8s %-15s %-15s %-20s %-15s %-50s",
                acctNoO,
                acctLimitO,
                acctBalanceO,
                lastNameO,
                firstNameO,
                commentsO
            );
        }
    }

    // --- WORKING-STORAGE SECTION ---

    // COBOL: 01 WS-FILE-STATUS.
    // Em Java, o status do arquivo é tratado por exceções e valores de retorno.
    // WS-AcctRec-Status e WS-AcctRpt-Status são simulados por blocos try-catch.
    private boolean wsAcctRecEof = false;

    // Representa os registros atualmente em processamento
    private AcctFields acctFields;
    private FdPrintRec fdPrintRec;

    // Constantes para nomes de arquivos e formatos
    private static final String INPUT_FILE_NAME = "DA-S-ACCTREC";
    private static final String OUTPUT_FILE_NAME = "DA-S-PRTLINE";
    private static final int ACCT_REC_LENGTH = 170;
    private static final DecimalFormat CURRENCY_FORMAT = new DecimalFormat("$#,##0.00");

    /**
     * Ponto de entrada principal do programa.
     * @param args Argumentos da linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        // Cria uma instância da classe e executa a lógica principal
        new Ods0001().run();
    }

    /**
     * Contém a lógica principal do programa, equivalente à PROCEDURE DIVISION.
     */
    public void run() {
        // COBOL: 0000-Mainline.
        try (
            // Os arquivos são abertos aqui, equivalente a OPEN INPUT/OUTPUT
            InputStream acctRecStream = new FileInputStream(INPUT_FILE_NAME);
            BufferedWriter printLineWriter = new BufferedWriter(new FileWriter(OUTPUT_FILE_NAME))
        ) {
            // PERFORM 1000-Begin-Job.
            beginJob(acctRecStream);
            // PERFORM 2000-Process.
            processRecords(acctRecStream, printLineWriter);
            // PERFORM 3000-End-Job.
            endJob();
        } catch (FileNotFoundException e) {
            System.err.println("** ERRO **: Arquivo não encontrado: " + e.getMessage());
            System.exit(1);
        } catch (IOException e) {
            System.err.println("** ERRO **: Erro de I/O: " + e.getMessage());
            System.exit(1);
        }
        // COBOL: GOBACK.
    }

    /**
     * COBOL: 1000-Begin-Job.
     * Inicializa o processo, realizando a primeira leitura do arquivo de entrada.
     * A abertura dos arquivos é tratada pelo try-with-resources no método run().
     */
    private void beginJob(InputStream acctRecStream) throws IOException {
        // PERFORM READ-ACCT-REC.
        readAcctRec(acctRecStream);
    }

    /**
     * COBOL: 2000-Process.
     * Processa todos os registros do arquivo de entrada até o final.
     */
    private void processRecords(InputStream acctRecStream, BufferedWriter printLineWriter) throws IOException {
        // PERFORM UNTIL WS-AcctRec-EOF
        while (!wsAcctRecEof) {
            // PERFORM 2100-Move-Fields
            moveFields();
            // PERFORM WRITE-RECORD
            writeRecord(printLineWriter);
            // PERFORM READ-ACCT-REC
            readAcctRec(acctRecStream);
        }
    }

    /**
     * COBOL: 2100-Move-Fields.
     * Move os dados do registro de entrada para o registro de saída e formata.
     */
    private void moveFields() {
        fdPrintRec = new FdPrintRec();
        // MOVE ACCT-NO TO ACCT-NO-O.
        fdPrintRec.acctNoO = acctFields.acctNo;
        // MOVE ACCT-LIMIT TO ACCT-LIMIT-O.
        fdPrintRec.acctLimitO = formatCurrency(acctFields.acctLimit);
        // MOVE ACCT-BALANCE TO ACCT-BALANCE-O.
        fdPrintRec.acctBalanceO = formatCurrency(acctFields.acctBalance);
        // MOVE LAST-NAME TO LAST-NAME-O.
        fdPrintRec.lastNameO = acctFields.lastName;
        // MOVE FIRST-NAME TO FIRST-NAME-O.
        fdPrintRec.firstNameO = acctFields.firstName;
        // MOVE COMMENTS TO COMMENTS-O.
        fdPrintRec.commentsO = acctFields.comments;
    }

    /**
     * COBOL: 3000-End-Job.
     * Finaliza o processo. O fechamento dos arquivos é tratado pelo try-with-resources.
     */
    private void endJob() {
        // CLOSE ACCT-REC PRINT-LINE.
        // Ação realizada automaticamente pelo bloco try-with-resources.
        System.out.println("Processamento concluído com sucesso.");
    }

    /**
     * COBOL: READ-ACCT-REC.
     * Lê um registro do arquivo de entrada.
     */
    private void readAcctRec(InputStream acctRecStream) throws IOException {
        byte[] buffer = new byte[ACCT_REC_LENGTH];
        int bytesRead = acctRecStream.read(buffer);

        if (bytesRead == ACCT_REC_LENGTH) {
            // Simula WS-AcctRec-Good
            acctFields = new AcctFields();
            acctFields.parse(buffer);
        } else if (bytesRead == -1) {
            // AT END SET WS-AcctRec-EOF TO TRUE
            wsAcctRecEof = true;
        } else {
            // Simula uma falha de leitura (registro incompleto)
            // DISPLAY "** ERROR **: 5000-Read-INFILE"
            System.err.println("** ERRO **: Leitura de ACCT-REC falhou.");
            System.err.println("Esperava " + ACCT_REC_LENGTH + " bytes, mas leu " + bytesRead);
            // GOBACK
            System.exit(1);
        }
    }

    /**
     * COBOL: WRITE-RECORD.
     * Escreve o registro formatado no arquivo de saída.
     */
    private void writeRecord(BufferedWriter printLineWriter) {
        try {
            // WRITE FD-PRINT-REC.
            printLineWriter.write(fdPrintRec.format());
            printLineWriter.newLine();
        } catch (IOException e) {
            // Simula a verificação de WS-AcctRpt-Good
            // DISPLAY "** ERROR **"
            System.err.println("** ERRO **: Escrita no relatório de contas falhou.");
            System.err.println("File Status: " + e.getMessage());
            // GOBACK
            System.exit(1);
        }
    }

    // --- Métodos Utilitários ---

    /**
     * Formata um valor BigDecimal para uma string de moeda com largura fixa.
     * Equivalente à formatação de PIC $$,$$$,$$9.99.
     * @param value O valor a ser formatado.
     * @return A string formatada.
     */
    private String formatCurrency(BigDecimal value) {
        if (value == null) {
            return String.format("%15s", "");
        }
        String formatted = CURRENCY_FORMAT.format(value);
        // Garante que a string tenha uma largura fixa, preenchendo com espaços à esquerda.
        return String.format("%15s", formatted);
    }

    /**
     * Converte um array de bytes em formato Packed Decimal (COMP-3) para BigDecimal.
     * @param bytes O array de bytes contendo os dados.
     * @param offset O início dos dados no array.
     * @param length O número de bytes a serem lidos.
     * @param scale O número de casas decimais.
     * @return O valor BigDecimal convertido.
     */
    private static BigDecimal parsePackedDecimal(byte[] bytes, int offset, int length, int scale) {
        StringBuilder sb = new StringBuilder();
        boolean isNegative = false;

        for (int i = 0; i < length; i++) {
            int b = bytes[offset + i] & 0xFF;
            int highNibble = (b >> 4) & 0x0F;
            int lowNibble = b & 0x0F;

            if (i == length - 1) { // Último byte contém o sinal
                if (highNibble > 9) throw new NumberFormatException("Nibble inválido em COMP-3");
                sb.append(highNibble);
                if (lowNibble == 0x0D) {
                    isNegative = true;
                } else if (lowNibble != 0x0C && lowNibble != 0x0F) {
                    throw new NumberFormatException("Sinal inválido em COMP-3: " + Integer.toHexString(lowNibble));
                }
            } else {
                if (highNibble > 9 || lowNibble > 9) throw new NumberFormatException("Nibble inválido em COMP-3");
                sb.append(highNibble);
                sb.append(lowNibble);
            }
        }

        String numStr = sb.toString();
        if (isNegative) {
            numStr = "-" + numStr;
        }

        return new BigDecimal(new BigInteger(numStr)).movePointLeft(scale);
    }
}