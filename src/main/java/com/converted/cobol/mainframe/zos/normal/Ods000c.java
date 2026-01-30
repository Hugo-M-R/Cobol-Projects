package com.converted.cobol.mainframe.zos.normal;

import java.io.BufferedWriter;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.Writer;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

/**
 * Convertido de: ODS000C
 * <p>
 * Este programa lê um arquivo binário (ACCTREC) com registros de contas,
 * incluindo campos de texto e campos numéricos em formato COMP-3 (packed decimal).
 * Ele converte cada registro para um formato de texto de largura fixa e o
 * escreve em um arquivo de saída (PRTLINE).
 * </p>
 * <p>
 * Para testar, crie um arquivo de entrada binário chamado 'ACCTREC'.
 * O programa irá gerar um arquivo de texto de saída chamado 'PRTLINE'.
 * </p>
 */
public class Ods000c {

    // Nomes de arquivo da cláusula ASSIGN TO
    private static final String INPUT_FILE = "ACCTREC";
    private static final String OUTPUT_FILE = "PRTLINE";

    // Comprimento do registro de entrada
    private static final int ACCT_REC_LENGTH = 170;

    // --- Estruturas de Dados da DATA DIVISION ---

    /**
     * Representa o item de grupo CLIENT-ADDR.
     * Mapeado de:
     * 10  STREET-ADDR    PIC X(25).
     * 10  CITY-COUNTY    PIC X(20).
     * 10  USA-STATE      PIC X(15).
     */
    static class ClientAddr {
        String streetAddr = "";
        String cityCounty = "";
        String usaState = "";
    }

    /**
     * Representa o registro ACCT-FIELDS do arquivo de entrada ACCT-REC.
     * Também usado para o registro de saída, pois a estrutura é idêntica
     * após a conversão dos campos COMP-3.
     */
    static class AcctFields {
        String acctNo = "";         // PIC X(8)
        BigDecimal acctLimit;       // PIC S9(7)V99 COMP-3
        BigDecimal acctBalance;     // PIC S9(7)V99 COMP-3
        String lastName = "";       // PIC X(20)
        String firstName = "";      // PIC X(15)
        ClientAddr clientAddr = new ClientAddr();
        String reserved = "";       // PIC X(7)
        String comments = "";       // PIC X(50)
    }

    /**
     * Ponto de entrada da aplicação.
     */
    public static void main(String[] args) {
        System.out.println("Iniciando a execução do programa Java convertido de ODS000C...");
        new Ods000c().run();
        System.out.println("Programa concluído.");
    }

    /**
     * Lógica principal convertida da PROCEDURE DIVISION.
     */
    public void run() {
        // COBOL: OPEN-FILES
        try (InputStream acctRecStream = new FileInputStream(INPUT_FILE);
             BufferedWriter printLineWriter = new BufferedWriter(new FileWriter(OUTPUT_FILE))) {

            AcctFields acctFields = new AcctFields();
            boolean eof = false;

            // COBOL: READ-NEXT-RECORD
            // PERFORM READ-RECORD
            eof = !readRecord(acctRecStream, acctFields);

            // PERFORM UNTIL LASTREC = 'Y'
            while (!eof) {
                // PERFORM WRITE-RECORD
                writeRecord(printLineWriter, acctFields);
                // PERFORM READ-RECORD
                eof = !readRecord(acctRecStream, acctFields);
            }

        } catch (FileNotFoundException e) {
            System.err.println("Erro: Arquivo não encontrado - " + e.getMessage());
        } catch (IOException e) {
            System.err.println("Ocorreu um erro de I/O: " + e.getMessage());
        }
        // COBOL: CLOSE-STOP (CLOSE é tratado pelo try-with-resources, STOP RUN é o fim do método)
    }

    /**
     * Corresponde ao parágrafo READ-RECORD.
     * Lê um registro binário de comprimento fixo de ACCT-REC e o analisa.
     * @return true se um registro foi lido, false se for fim de arquivo (EOF).
     */
    private boolean readRecord(InputStream in, AcctFields record) throws IOException {
        byte[] buffer = new byte[ACCT_REC_LENGTH];
        int bytesRead = in.read(buffer);

        // COBOL: AT END MOVE 'Y' TO LASTREC
        if (bytesRead < ACCT_REC_LENGTH) {
            return false; // Fim de arquivo
        }

        int offset = 0;

        // Analisa ACCT-NO PIC X(8)
        record.acctNo = new String(buffer, offset, 8, StandardCharsets.ISO_8859_1);
        offset += 8;

        // Analisa ACCT-LIMIT PIC S9(7)V99 COMP-3 (5 bytes)
        record.acctLimit = unpackComp3(Arrays.copyOfRange(buffer, offset, offset + 5), 2);
        offset += 5;

        // Analisa ACCT-BALANCE PIC S9(7)V99 COMP-3 (5 bytes)
        record.acctBalance = unpackComp3(Arrays.copyOfRange(buffer, offset, offset + 5), 2);
        offset += 5;

        // Analisa LAST-NAME PIC X(20)
        record.lastName = new String(buffer, offset, 20, StandardCharsets.ISO_8859_1);
        offset += 20;

        // Analisa FIRST-NAME PIC X(15)
        record.firstName = new String(buffer, offset, 15, StandardCharsets.ISO_8859_1);
        offset += 15;

        // Analisa o grupo CLIENT-ADDR
        record.clientAddr.streetAddr = new String(buffer, offset, 25, StandardCharsets.ISO_8859_1);
        offset += 25;
        record.clientAddr.cityCounty = new String(buffer, offset, 20, StandardCharsets.ISO_8859_1);
        offset += 20;
        record.clientAddr.usaState = new String(buffer, offset, 15, StandardCharsets.ISO_8859_1);
        offset += 15;

        // Analisa RESERVED PIC X(7)
        record.reserved = new String(buffer, offset, 7, StandardCharsets.ISO_8859_1);
        offset += 7;

        // Analisa COMMENTS PIC X(50)
        record.comments = new String(buffer, offset, 50, StandardCharsets.ISO_8859_1);
        offset += 50;

        return true;
    }

    /**
     * Corresponde ao parágrafo WRITE-RECORD.
     * Formata os dados e escreve um registro de texto para PRINT-LINE.
     */
    private void writeRecord(Writer out, AcctFields record) throws IOException {
        // COBOL: MOVE CORRESPONDING ACCT-FIELDS TO PRINT-REC.
        // Isso é feito formatando os campos do objeto AcctFields.
        StringBuilder sb = new StringBuilder(180);

        sb.append(padRight(record.acctNo, 8));
        sb.append(formatUnsignedDecimal(record.acctLimit, 7, 2));
        sb.append(formatUnsignedDecimal(record.acctBalance, 7, 2));
        sb.append(padRight(record.lastName, 20));
        sb.append(padRight(record.firstName, 15));
        sb.append(padRight(record.clientAddr.streetAddr, 25));
        sb.append(padRight(record.clientAddr.cityCounty, 20));
        sb.append(padRight(record.clientAddr.usaState, 15));
        sb.append(padRight(record.reserved, 7));
        sb.append(padRight(record.comments, 50));

        // COBOL: WRITE PRINT-REC.
        out.write(sb.toString());
        out.write(System.lineSeparator());
    }

    // --- Métodos Utilitários ---

    /**
     * Descompacta um array de bytes COBOL COMP-3 (decimal compactado) para um BigDecimal.
     * @param comp3Bytes O array de bytes contendo dados COMP-3.
     * @param scale O número de casas decimais.
     * @return O BigDecimal resultante.
     */
    private BigDecimal unpackComp3(byte[] comp3Bytes, int scale) {
        final StringBuilder digits = new StringBuilder(comp3Bytes.length * 2);
        boolean isNegative = false;

        for (int i = 0; i < comp3Bytes.length; i++) {
            int highNibble = (comp3Bytes[i] >> 4) & 0x0F;
            int lowNibble = comp3Bytes[i] & 0x0F;

            if (i == comp3Bytes.length - 1) { // Último byte contém o sinal
                if (highNibble > 9) throw new NumberFormatException("Dígito inválido em decimal compactado");
                digits.append(highNibble);
                if (lowNibble == 0x0D || lowNibble == 0x0B) {
                    isNegative = true;
                } else if (lowNibble != 0x0C && lowNibble != 0x0A && lowNibble != 0x0E && lowNibble != 0x0F) {
                    throw new NumberFormatException("Nibble de sinal inválido em decimal compactado: " + lowNibble);
                }
            } else {
                if (highNibble > 9 || lowNibble > 9) throw new NumberFormatException("Dígito inválido em decimal compactado");
                digits.append(highNibble);
                digits.append(lowNibble);
            }
        }

        if (digits.length() == 0) {
            return BigDecimal.ZERO.setScale(scale);
        }

        BigInteger unscaledValue = new BigInteger(digits.toString());
        if (isNegative) {
            unscaledValue = unscaledValue.negate();
        }

        return new BigDecimal(unscaledValue, scale);
    }

    /**
     * Formata um BigDecimal em uma string de comprimento fixo com um ponto decimal implícito.
     * Corresponde a PIC 9(7)V99.
     * @param value O valor BigDecimal.
     * @param integerDigits O número de dígitos antes do decimal implícito.
     * @param fractionDigits O número de dígitos após o decimal implícito.
     * @return Uma representação em string (ex: 123.45 se torna "000012345").
     */
    private String formatUnsignedDecimal(BigDecimal value, int integerDigits, int fractionDigits) {
        // O PIC de saída 9(7)V99 é não sinalizado. MOVE CORRESPONDING de um S9 para um 9
        // remove o sinal, então usamos abs().
        long unscaledValue = value.setScale(fractionDigits, RoundingMode.HALF_UP).unscaledValue().abs().longValue();
        String formatString = "%0" + (integerDigits + fractionDigits) + "d";
        return String.format(formatString, unscaledValue);
    }

    /**
     * Preenche uma string com espaços à direita até um comprimento específico.
     * @param s A string a ser preenchida.
     * @param n O comprimento alvo.
     * @return A string preenchida.
     */
    private String padRight(String s, int n) {
        if (s == null) {
            s = "";
        }
        if (s.length() > n) {
            return s.substring(0, n);
        }
        return String.format("%-" + n + "s", s);
    }
}