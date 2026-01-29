package com.converted.cobol.mainframe.zos.normal;

import java.io.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

/**
 * Convertido de: ODS000C
 * Este programa lê um arquivo binário com dados de contas (ACCTREC)
 * contendo campos de texto e numéricos em formato COMP-3 (packed decimal),
 * e o converte para um arquivo de texto de formato fixo (PRTLINE).
 */
public class Ods000c {

    // --- Constantes de Arquivo e Registro ---
    private static final String ACCTREC_FILE = "ACCTREC";
    private static final String PRTLINE_FILE = "PRTLINE";
    private static final int ACCT_REC_LENGTH = 8 + 5 + 5 + 20 + 15 + 25 + 20 + 15 + 7 + 50; // 170 bytes

    // --- WORKING-STORAGE SECTION ---
    // 01 FLAGS.
    //   05 LASTREC PIC X VALUE SPACE.
    private boolean lastRec = false;

    // --- FILE SECTION: Estruturas de Dados ---

    /**
     * Representa a estrutura de endereço do cliente, comum a ambos os registros.
     * COBOL: 05 CLIENT-ADDR
     */
    public record ClientAddr(String streetAddr, String cityCounty, String usaState) {
        public ClientAddr() {
            this("", "", "");
        }
    }

    /**
     * Representa o registro de entrada do arquivo ACCT-REC.
     * COBOL: FD ACCT-REC / 01 ACCT-FIELDS
     */
    public record AcctFields(
        String acctNo,
        BigDecimal acctLimit,
        BigDecimal acctBalance,
        String lastName,
        String firstName,
        ClientAddr clientAddr,
        String reserved,
        String comments
    ) {}

    /**
     * Representa o registro de saída do arquivo PRINT-LINE.
     * COBOL: FD PRINT-LINE / 01 PRINT-REC
     */
    public static class PrintRec {
        String acctNo;
        BigDecimal acctLimit;
        BigDecimal acctBalance;
        String lastName;
        String firstName;
        ClientAddr clientAddr;
        String reserved;
        String comments;

        /**
         * Formata o registro em uma string de largura fixa para escrita no arquivo.
         * @return A string formatada do registro.
         */
        public String toRecordString() {
            StringBuilder sb = new StringBuilder(ACCT_REC_LENGTH);
            sb.append(formatString(this.acctNo, 8));
            sb.append(formatUnsignedDecimal(this.acctLimit, 7, 2));
            sb.append(formatUnsignedDecimal(this.acctBalance, 7, 2));
            sb.append(formatString(this.lastName, 20));
            sb.append(formatString(this.firstName, 15));
            sb.append(formatString(this.clientAddr.streetAddr(), 25));
            sb.append(formatString(this.clientAddr.cityCounty(), 20));
            sb.append(formatString(this.clientAddr.usaState(), 15));
            sb.append(formatString(this.reserved, 7));
            sb.append(formatString(this.comments, 50));
            return sb.toString();
        }
    }

    /**
     * Ponto de entrada principal do programa.
     * @param args Argumentos da linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        System.out.println("Iniciando conversão de ODS000C...");
        try {
            new Ods000c().run();
            System.out.println("Conversão concluída com sucesso.");
            System.out.println("Arquivo de entrada: " + new File(ACCTREC_FILE).getAbsolutePath());
            System.out.println("Arquivo de saída: " + new File(PRTLINE_FILE).getAbsolutePath());
        } catch (IOException e) {
            System.err.println("Erro durante a execução do programa: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Executa a lógica principal do programa COBOL.
     * Equivalente à PROCEDURE DIVISION.
     */
    public void run() throws IOException {
        // COBOL: OPEN-FILES
        try (FileInputStream acctRecStream = new FileInputStream(ACCTREC_FILE);
             BufferedWriter printLineWriter = new BufferedWriter(new FileWriter(PRTLINE_FILE, StandardCharsets.UTF_8))) {

            // COBOL: READ-NEXT-RECORD
            // PERFORM READ-RECORD
            AcctFields currentRecord = readRecord(acctRecStream);

            // PERFORM UNTIL LASTREC = 'Y'
            while (!lastRec) {
                // PERFORM WRITE-RECORD
                writeRecord(printLineWriter, currentRecord);
                // PERFORM READ-RECORD
                currentRecord = readRecord(acctRecStream);
            }
        } // COBOL: CLOSE-STOP (CLOSE é feito pelo try-with-resources)
          // COBOL: STOP RUN (fim do método)
    }

    /**
     * Lê um registro do arquivo de entrada binário e o parseia.
     * COBOL: READ-RECORD paragraph.
     * @param fis O FileInputStream para o arquivo ACCT-REC.
     * @return Um objeto AcctFields preenchido ou null se o fim do arquivo for alcançado.
     * @throws IOException Se ocorrer um erro de I/O.
     */
    private AcctFields readRecord(FileInputStream fis) throws IOException {
        // COBOL: READ ACCT-REC
        byte[] buffer = new byte[ACCT_REC_LENGTH];
        int bytesRead = fis.read(buffer);

        // COBOL: AT END MOVE 'Y' TO LASTREC
        if (bytesRead == -1) {
            this.lastRec = true;
            return null;
        }
        if (bytesRead < ACCT_REC_LENGTH) {
            throw new IOException("Registro incompleto lido. Esperado: " + ACCT_REC_LENGTH + ", Lido: " + bytesRead);
        }

        int offset = 0;

        String acctNo = new String(buffer, offset, 8, StandardCharsets.ISO_8859_1);
        offset += 8;

        BigDecimal acctLimit = unpackComp3(Arrays.copyOfRange(buffer, offset, offset + 5), 2, true);
        offset += 5;

        BigDecimal acctBalance = unpackComp3(Arrays.copyOfRange(buffer, offset, offset + 5), 2, true);
        offset += 5;

        String lastName = new String(buffer, offset, 20, StandardCharsets.ISO_8859_1);
        offset += 20;

        String firstName = new String(buffer, offset, 15, StandardCharsets.ISO_8859_1);
        offset += 15;

        String streetAddr = new String(buffer, offset, 25, StandardCharsets.ISO_8859_1);
        offset += 25;

        String cityCounty = new String(buffer, offset, 20, StandardCharsets.ISO_8859_1);
        offset += 20;

        String usaState = new String(buffer, offset, 15, StandardCharsets.ISO_8859_1);
        offset += 15;

        String reserved = new String(buffer, offset, 7, StandardCharsets.ISO_8859_1);
        offset += 7;

        String comments = new String(buffer, offset, 50, StandardCharsets.ISO_8859_1);

        ClientAddr clientAddr = new ClientAddr(streetAddr, cityCounty, usaState);
        return new AcctFields(acctNo, acctLimit, acctBalance, lastName, firstName, clientAddr, reserved, comments);
    }

    /**
     * Mapeia os dados do registro de entrada para o de saída e o escreve no arquivo.
     * COBOL: WRITE-RECORD paragraph.
     * @param writer O BufferedWriter para o arquivo PRINT-LINE.
     * @param acctData O registro de entrada lido.
     * @throws IOException Se ocorrer um erro de I/O.
     */
    private void writeRecord(BufferedWriter writer, AcctFields acctData) throws IOException {
        // COBOL: MOVE CORRESPONDING ACCT-FIELDS TO PRINT-REC.
        PrintRec printData = new PrintRec();
        printData.acctNo = acctData.acctNo();
        printData.acctLimit = acctData.acctLimit();
        printData.acctBalance = acctData.acctBalance();
        printData.lastName = acctData.lastName();
        printData.firstName = acctData.firstName();
        printData.clientAddr = acctData.clientAddr();
        printData.reserved = acctData.reserved();
        printData.comments = acctData.comments();

        // COBOL: WRITE PRINT-REC.
        writer.write(printData.toRecordString());
        writer.newLine();
    }

    // --- Métodos Utilitários ---

    /**
     * Converte um array de bytes em formato COMP-3 (packed decimal) para BigDecimal.
     * @param bytes O array de bytes a ser decodificado.
     * @param scale O número de casas decimais.
     * @param signed Indica se o número é assinado (S na PIC).
     * @return O valor como BigDecimal.
     */
    private static BigDecimal unpackComp3(byte[] bytes, int scale, boolean signed) {
        StringBuilder digits = new StringBuilder();
        boolean isNegative = false;

        for (int i = 0; i < bytes.length; i++) {
            int highNibble = (bytes[i] >> 4) & 0x0F;
            int lowNibble = bytes[i] & 0x0F;

            if (i == bytes.length - 1 && signed) { // Último byte contém o sinal
                digits.append(highNibble);
                if (lowNibble == 0x0D) {
                    isNegative = true;
                } else if (lowNibble != 0x0C && lowNibble != 0x0F) {
                    throw new NumberFormatException("Sinal inválido no COMP-3: " + lowNibble);
                }
            } else {
                digits.append(highNibble);
                digits.append(lowNibble);
            }
        }

        BigInteger unscaledValue = new BigInteger(digits.toString());
        if (isNegative) {
            unscaledValue = unscaledValue.negate();
        }

        return new BigDecimal(unscaledValue, scale);
    }

    /**
     * Formata uma string para uma largura fixa, preenchendo com espaços à direita.
     * @param s A string a ser formatada.
     * @param length O comprimento final desejado.
     * @return A string formatada.
     */
    private static String formatString(String s, int length) {
        if (s == null) s = "";
        if (s.length() > length) {
            return s.substring(0, length);
        }
        return String.format("%-" + length + "s", s);
    }

    /**
     * Formata um BigDecimal como uma string de dígitos sem sinal, com preenchimento de zeros à esquerda.
     * Ex: (123.45, 7, 2) -> "000012345"
     * @param value O valor BigDecimal.
     * @param integerDigits O número de dígitos na parte inteira.
     * @param decimalDigits O número de dígitos na parte fracionária.
     * @return A string de dígitos formatada.
     */
    private static String formatUnsignedDecimal(BigDecimal value, int integerDigits, int decimalDigits) {
        if (value == null) value = BigDecimal.ZERO;
        
        // Remove o sinal para formatação
        BigDecimal absValue = value.abs();
        
        // Multiplica para mover a vírgula decimal para a direita
        BigInteger unscaledValue = absValue.movePointRight(decimalDigits).toBigInteger();
        
        int totalLength = integerDigits + decimalDigits;
        String format = "%0" + totalLength + "d";
        
        String formatted = String.format(format, unscaledValue);
        
        // Trunca se for maior que o esperado (overflow)
        if (formatted.length() > totalLength) {
            return formatted.substring(formatted.length() - totalLength);
        }
        return formatted;
    }
}