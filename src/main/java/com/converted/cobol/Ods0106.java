package com.converted.cobol;

import java.io.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;

/**
 * Convertido de: ODS0106
 * Este programa lê um arquivo de registros de contas de clientes,
 * gera um relatório listando todas as contas e, no final,
 * resume o número de clientes da Virgínia e o número de contas
 * que excederam seu limite de crédito.
 */
public class Ods0106 {

    //<editor-fold desc="Estruturas de Dados (Data Division)">

    // FD ACCT-REC
    private record AcctRec(
        String acctNo,          // PIC X(8)
        BigDecimal acctLimit,   // PIC S9(7)V99 COMP-3
        BigDecimal acctBalance, // PIC S9(7)V99 COMP-3
        String lastName,        // PIC X(20)
        String firstName,       // PIC X(15)
        ClientAddr clientAddr,
        String reserved,        // PIC X(7)
        String comments         // PIC X(50)
    ) {}

    private record ClientAddr(
        String streetAddr,      // PIC X(25)
        String cityCounty,      // PIC X(20)
        String usaState         // PIC X(15)
    ) {}

    // 01 OVERLIMIT
    private static class OverlimitEntry {
        String olAcctNo;        // PIC X(8)
        BigDecimal olAcctLimit; // PIC S9(7)V99
        BigDecimal olAcctBalance; // PIC S9(7)V99
        String olLastname;      // PIC X(20)
        String olFirstname;     // PIC X(15)
    }
    //</editor-fold>

    //<editor-fold desc="Variáveis de Trabalho (Working-Storage)">

    // 01 FILLER
    private char lastrec = ' ';
    // private int dispSub1; // Usado diretamente na formatação
    private int sub1 = 0;

    // 01 OVERLIMIT
    private final OverlimitEntry[] overlimit = new OverlimitEntry[45];

    // 01 CLIENTS-PER-STATE
    private int virginiaClients = 0;

    // Variável para o registro atual lido do arquivo
    private AcctRec currentAcctRec;

    // Handlers de arquivo, gerenciados por try-with-resources
    private InputStream acctRecStream;
    private BufferedWriter printLineWriter;
    //</editor-fold>

    //<editor-fold desc="Constantes de Formatação e Cabeçalhos">

    // PIC $$,$$$,$$9.99
    private static final DecimalFormat CURRENCY_FORMAT = new DecimalFormat("$##,##0.00");

    // 01 HEADER-1
    private static final String HEADER_1 = "Financial REPORT FOR                                                  ";
    // 01 HEADER-2
    private static final String HEADER_2_FORMAT = "Year %s  Month %s  DAY %s                                                ";
    // 01 HEADER-3
    private static final String HEADER_3 = "Account   LAST Name               LIMIT       Balance                                       ";
    // 01 HEADER-4
    private static final String HEADER_4 = "--------  ----------               ----------  -------------                                       ";
    //</editor-fold>

    /**
     * Método principal que executa a lógica do programa COBOL.
     * Equivalente a PROCEDURE DIVISION.
     */
    public void run() {
        try (FileInputStream fis = new FileInputStream("ACCTREC");
             BufferedWriter bw = new BufferedWriter(new FileWriter("PRTLINE"))) {

            this.acctRecStream = fis;
            this.printLineWriter = bw;

            // 0000-MAINLINE
            boj();      // PERFORM 1000-BOJ
            process();  // PERFORM 2000-PROCESS
            eoj();      // PERFORM 3000-EOJ
            // GOBACK é implícito ao final do método

        } catch (IOException e) {
            throw new RuntimeException("Erro ao processar arquivos", e);
        }
    }

    //<editor-fold desc="Parágrafos COBOL como Métodos Java">

    /**
     * Lógica de início de trabalho.
     * Equivalente a 1000-BOJ.
     */
    private void boj() throws IOException {
        // OPEN INPUT ACCT-REC e OPEN OUTPUT PRINT-LINE são tratados pelo try-with-resources.
        writeHeaders(); // PERFORM 6010-WRITE-HEADERS
    }

    /**
     * Lógica principal de processamento de registros.
     * Equivalente a 2000-PROCESS.
     */
    private void process() throws IOException {
        readRecord(); // PERFORM 5000-READ-RECORD
        // PERFORM UNTIL LASTREC = 'Y'
        while (lastrec != 'Y') {
            isStateVirginia(); // PERFORM 2210-IS-STATE-VIRGINIA
            isOverlimit();     // PERFORM 2220-IS-OVERLIMIT
            writeRecord();     // PERFORM 6000-WRITE-RECORD
            readRecord();      // PERFORM 5000-READ-RECORD
        }
    }

    /**
     * Verifica se o estado do cliente é 'Virginia'.
     * Equivalente a 2210-IS-STATE-VIRGINIA.
     */
    private void isStateVirginia() {
        // IF USA-STATE = 'Virginia'
        if ("Virginia".equals(currentAcctRec.clientAddr().usaState().trim())) {
            // ADD 1 TO VIRGINIA-CLIENTS
            virginiaClients++;
        }
    }

    /**
     * Verifica se o saldo da conta excede o limite.
     * Equivalente a 2220-IS-OVERLIMIT.
     */
    private void isOverlimit() {
        // IF ACCT-LIMIT < ACCT-BALANCE
        if (currentAcctRec.acctLimit().compareTo(currentAcctRec.acctBalance()) < 0) {
            // ADD 1 TO SUB1
            sub1++;
            if (sub1 <= overlimit.length) {
                // Índices em COBOL são 1-based, em Java são 0-based
                int index = sub1 - 1;
                overlimit[index] = new OverlimitEntry();
                // MOVE ACCT-LIMIT TO OL-ACCT-LIMIT(SUB1)
                overlimit[index].olAcctLimit = currentAcctRec.acctLimit();
                // MOVE ACCT-BALANCE TO OL-ACCT-BALANCE(SUB1)
                overlimit[index].olAcctBalance = currentAcctRec.acctBalance();
                // MOVE LAST-NAME TO OL-LASTNAME(SUB1)
                overlimit[index].olLastname = currentAcctRec.lastName();
                // MOVE FIRST-NAME TO OL-FIRSTNAME(SUB1)
                overlimit[index].olFirstname = currentAcctRec.firstName();
                // Nota: O código COBOL original define OL-ACCT-NO mas não move um valor para ele.
                // Este comportamento é preservado para uma conversão fiel.
            }
        }
    }

    /**
     * Lógica de fim de trabalho.
     * Equivalente a 3000-EOJ.
     */
    private void eoj() throws IOException {
        // WRITE PRINT-REC FROM CLIENTS-PER-STATE
        String virginiaClientsLine = String.format("Virginia Clients = %03d", virginiaClients);
        printLineWriter.write(padRight(virginiaClientsLine, 80));
        printLineWriter.newLine();

        // PERFORM 6020-WRITE-OVERLIMIT
        writeOverlimit();

        // CLOSE ACCT-REC e CLOSE PRINT-LINE são tratados pelo try-with-resources.
    }

    /**
     * Lê um registro do arquivo de entrada.
     * Equivalente a 5000-READ-RECORD.
     */
    private void readRecord() throws IOException {
        byte[] buffer = new byte[170]; // Comprimento total de ACCT-FIELDS
        int bytesRead = acctRecStream.read(buffer);

        if (bytesRead == -1) {
            // AT END MOVE 'Y' TO LASTREC
            this.lastrec = 'Y';
            return;
        }
        if (bytesRead < 170) {
            throw new IOException("Registro incompleto lido do arquivo ACCTREC.");
        }

        int offset = 0;
        // Usar ISO_8859_1 é uma forma segura de mapear bytes para caracteres sem perda de dados
        String acctNo = new String(Arrays.copyOfRange(buffer, offset, offset + 8), StandardCharsets.ISO_8859_1);
        offset += 8;

        BigDecimal acctLimit = parseComp3(Arrays.copyOfRange(buffer, offset, offset + 5), 2);
        offset += 5;

        BigDecimal acctBalance = parseComp3(Arrays.copyOfRange(buffer, offset, offset + 5), 2);
        offset += 5;

        String lastName = new String(Arrays.copyOfRange(buffer, offset, offset + 20), StandardCharsets.ISO_8859_1);
        offset += 20;

        String firstName = new String(Arrays.copyOfRange(buffer, offset, offset + 15), StandardCharsets.ISO_8859_1);
        offset += 15;

        String streetAddr = new String(Arrays.copyOfRange(buffer, offset, offset + 25), StandardCharsets.ISO_8859_1);
        offset += 25;

        String cityCounty = new String(Arrays.copyOfRange(buffer, offset, offset + 20), StandardCharsets.ISO_8859_1);
        offset += 20;

        String usaState = new String(Arrays.copyOfRange(buffer, offset, offset + 15), StandardCharsets.ISO_8859_1);
        offset += 15;

        String reserved = new String(Arrays.copyOfRange(buffer, offset, offset + 7), StandardCharsets.ISO_8859_1);
        offset += 7;

        String comments = new String(Arrays.copyOfRange(buffer, offset, offset + 50), StandardCharsets.ISO_8859_1);

        ClientAddr clientAddr = new ClientAddr(streetAddr, cityCounty, usaState);
        this.currentAcctRec = new AcctRec(acctNo, acctLimit, acctBalance, lastName, firstName, clientAddr, reserved, comments);
    }

    /**
     * Escreve um registro formatado no arquivo de saída.
     * Equivalente a 6000-WRITE-RECORD.
     */
    private void writeRecord() throws IOException {
        // MOVE ACCT-NO TO ACCT-NO-O
        String acctNoO = padRight(currentAcctRec.acctNo(), 8);
        // MOVE LAST-NAME TO LAST-NAME-O
        String lastNameO = padRight(currentAcctRec.lastName(), 20);
        // MOVE ACCT-LIMIT TO ACCT-LIMIT-O
        String acctLimitO = formatCurrency(currentAcctRec.acctLimit());
        // MOVE ACCT-BALANCE TO ACCT-BALANCE-O
        String acctBalanceO = formatCurrency(currentAcctRec.acctBalance());

        // Monta a linha de saída
        String printRec = String.format("%s  %s  %s  %s",
            acctNoO,
            lastNameO,
            acctLimitO,
            acctBalanceO);

        // WRITE PRINT-REC
        printLineWriter.write(padRight(printRec, 80));
        printLineWriter.newLine();
    }

    /**
     * Escreve os cabeçalhos do relatório.
     * Equivalente a 6010-WRITE-HEADERS.
     */
    private void writeHeaders() throws IOException {
        // MOVE FUNCTION CURRENT-DATE TO WS-CURRENT-DATE-DATA
        LocalDate today = LocalDate.now();
        String year = today.format(DateTimeFormatter.ofPattern("yyyy"));
        String month = today.format(DateTimeFormatter.ofPattern("MM"));
        String day = today.format(DateTimeFormatter.ofPattern("dd"));

        // WRITE PRINT-REC FROM HEADER-1
        printLineWriter.write(HEADER_1);
        printLineWriter.newLine();

        // WRITE PRINT-REC FROM HEADER-2
        printLineWriter.write(String.format(HEADER_2_FORMAT, year, month, day));
        printLineWriter.newLine();

        // WRITE PRINT-REC AFTER ADVANCING 1 LINES
        printLineWriter.newLine();

        // WRITE PRINT-REC FROM HEADER-3
        printLineWriter.write(HEADER_3);
        printLineWriter.newLine();

        // WRITE PRINT-REC FROM HEADER-4
        printLineWriter.write(HEADER_4);
        printLineWriter.newLine();

        // MOVE SPACES TO PRINT-REC (linha em branco implícita)
        printLineWriter.newLine();

        // MOVE 0 TO SUB1
        this.sub1 = 0;
    }

    /**
     * Escreve o status das contas com limite excedido.
     * Equivalente a 6020-WRITE-OVERLIMIT.
     */
    private void writeOverlimit() throws IOException {
        String overlimitStatusLine;
        // IF SUB1 = 0
        if (sub1 == 0) {
            // MOVE OVERLIMIT-STATUS TO PRINT-REC
            overlimitStatusLine = "NO Accounts Overlimit ";
        } else {
            // MOVE 'ACCOUNTS OVERLIMIT' TO OLS-STATUS
            String olsStatus = "ACCOUNTS OVERLIMIT ";
            // MOVE SUB1 TO DISP-SUB1 e MOVE DISP-SUB1 TO OLS-ACCTNUM
            String olsAcctnum = String.format("%04d", sub1);
            // MOVE OVERLIMIT-STATUS TO PRINT-REC
            overlimitStatusLine = olsStatus + olsAcctnum;
        }
        printLineWriter.write(padRight(overlimitStatusLine, 80));
        printLineWriter.newLine();
    }
    //</editor-fold>

    //<editor-fold desc="Métodos Utilitários">

    /**
     * Formata um valor BigDecimal como moeda, alinhado à direita para corresponder ao PIC editado.
     * @param value O valor a ser formatado.
     * @return A string de moeda formatada.
     */
    private String formatCurrency(BigDecimal value) {
        String formatted = CURRENCY_FORMAT.format(value);
        // Preenche à esquerda com espaços para corresponder à largura do campo COBOL (12)
        return String.format("%12s", formatted);
    }

    /**
     * Preenche uma string com espaços à direita até um determinado comprimento.
     * @param s A string original.
     * @param n O comprimento final desejado.
     * @return A string preenchida.
     */
    private String padRight(String s, int n) {
        return String.format("%-" + n + "s", s);
    }

    /**
     * Analisa um array de bytes COBOL COMP-3 (Decimal Compactado) para um BigDecimal.
     * @param bytes O array de bytes representando o valor COMP-3.
     * @param scale O número de casas decimais.
     * @return O BigDecimal analisado.
     */
    private static BigDecimal parseComp3(byte[] bytes, int scale) {
        final int signNibble = bytes[bytes.length - 1] & 0x0F;
        final boolean isNegative = (signNibble == 0x0D);

        StringBuilder digits = new StringBuilder(bytes.length * 2);
        for (int i = 0; i < bytes.length; i++) {
            int highNibble = (bytes[i] >> 4) & 0x0F;
            if (i == bytes.length - 1) {
                digits.append(highNibble);
                break;
            }
            digits.append(highNibble);

            int lowNibble = bytes[i] & 0x0F;
            digits.append(lowNibble);
        }

        if (digits.length() == 0) {
            return BigDecimal.ZERO;
        }

        BigInteger unscaledValue = new BigInteger(digits.toString());
        if (isNegative) {
            unscaledValue = unscaledValue.negate();
        }

        return new BigDecimal(unscaledValue, scale);
    }
    //</editor-fold>

    //<editor-fold desc="Ponto de Entrada e Geração de Dados de Teste">

    /**
     * Ponto de entrada principal para a aplicação.
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        try {
            createDummyInputFile("ACCTREC");
            new Ods0106().run();
            System.out.println("Execução concluída com sucesso. Verifique o arquivo de saída 'PRTLINE'.");
        } catch (IOException e) {
            System.err.println("Ocorreu um erro durante a execução:");
            e.printStackTrace();
        }
    }

    /**
     * Cria um arquivo de entrada binário fictício para fins de teste.
     * @param fileName O nome do arquivo a ser criado.
     * @throws IOException Se ocorrer um erro durante a escrita do arquivo.
     */
    private static void createDummyInputFile(String fileName) throws IOException {
        try (FileOutputStream fos = new FileOutputStream(fileName)) {
            fos.write(buildRecord("10000001", 5000.00, 4500.50, "DOE", "JOHN", "123 MAIN ST", "ANYTOWN", "Virginia", "R1", "COMMENTS 1"));
            fos.write(buildRecord("20000002", 2000.00, 2500.75, "SMITH", "JANE", "456 OAK AVE", "SOMEPLACE", "California", "R2", "COMMENTS 2"));
            fos.write(buildRecord("30000003", 10000.00, 10000.01, "BROWN", "CHARLIE", "789 PINE LN", "OTHERVILLE", "Virginia", "R3", "COMMENTS 3"));
            fos.write(buildRecord("40000004", 7500.00, -150.25, "GREEN", "SALLY", "101 ELM CT", "NEW CITY", "New York", "R4", "CREDIT BALANCE"));
        }
    }

    private static byte[] buildRecord(String acctNo, double limit, double balance, String last, String first, String street, String city, String state, String reserved, String comments) {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            baos.write(padRight(acctNo, 8).getBytes(StandardCharsets.ISO_8859_1));
            baos.write(formatComp3(BigDecimal.valueOf(limit), 9, 2));
            baos.write(formatComp3(BigDecimal.valueOf(balance), 9, 2));
            baos.write(padRight(last, 20).getBytes(StandardCharsets.ISO_8859_1));
            baos.write(padRight(first, 15).getBytes(StandardCharsets.ISO_8859_1));
            baos.write(padRight(street, 25).getBytes(StandardCharsets.ISO_8859_1));
            baos.write(padRight(city, 20).getBytes(StandardCharsets.ISO_8859_1));
            baos.write(padRight(state, 15).getBytes(StandardCharsets.ISO_8859_1));
            baos.write(padRight(reserved, 7).getBytes(StandardCharsets.ISO_8859_1));
            baos.write(padRight(comments, 50).getBytes(StandardCharsets.ISO_8859_1));
            return baos.toByteArray();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static byte[] formatComp3(BigDecimal value, int totalDigits, int scale) {
        int byteLength = (totalDigits + 2) / 2;
        byte[] bytes = new byte[byteLength];
        String digits = value.scaleByPowerOfTen(scale).toBigInteger().abs().toString();
        
        while (digits.length() < totalDigits) {
            digits = "0" + digits;
        }

        int digitIndex = 0;
        for (int i = 0; i < byteLength - 1; i++) {
            int d1 = digits.charAt(digitIndex++) - '0';
            int d2 = digits.charAt(digitIndex++) - '0';
            bytes[i] = (byte) ((d1 << 4) | d2);
        }

        int lastDigit = digits.charAt(digitIndex) - '0';
        int signNibble = (value.signum() < 0) ? 0x0D : 0x0C;
        bytes[byteLength - 1] = (byte) ((lastDigit << 4) | signNibble);

        return bytes;
    }
    //</editor-fold>
}