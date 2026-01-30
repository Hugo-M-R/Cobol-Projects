package com.converted.cobol.mainframe.zos.normal;

import java.io.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Objects;

/**
 * Convertido de: ODS0106
 * Este programa lê um arquivo de registros de contas, gera um relatório
 * listando cada conta e, no final, resume o número de clientes da Virgínia
 * e o status das contas com saldo superior ao limite.
 */
public class Ods0106 {

    //<editor-fold desc="File Section Records">

    /**
     * Representa o registro de entrada do arquivo ACCTREC.
     * COBOL: FD ACCT-REC / 01 ACCT-FIELDS
     */
    private static class AcctRec {
        String acctNo;          // PIC X(8)
        BigDecimal acctLimit;   // PIC S9(7)V99 COMP-3
        BigDecimal acctBalance; // PIC S9(7)V99 COMP-3
        String lastName;        // PIC X(20)
        String firstName;       // PIC X(15)
        ClientAddr clientAddr = new ClientAddr();
        String reserved;        // PIC X(7)
        String comments;        // PIC X(50)

        static class ClientAddr {
            String streetAddr;  // PIC X(25)
            String cityCounty;  // PIC X(20)
            String usaState;    // PIC X(15)
        }

        /**
         * Analisa uma linha de texto de comprimento fixo e preenche o objeto AcctRec.
         * @param line A linha do arquivo de entrada.
         * @return Um objeto AcctRec preenchido.
         */
        public static AcctRec fromString(String line) {
            AcctRec rec = new AcctRec();
            int offset = 0;

            rec.acctNo = line.substring(offset, offset + 8);
            offset += 8;
            // Assumindo que S9(7)V99 COMP-3 foi descompactado para 9 caracteres de texto
            rec.acctLimit = parsePackedDecimal(line.substring(offset, offset + 9));
            offset += 9;
            rec.acctBalance = parsePackedDecimal(line.substring(offset, offset + 9));
            offset += 9;
            rec.lastName = line.substring(offset, offset + 20);
            offset += 20;
            rec.firstName = line.substring(offset, offset + 15);
            offset += 15;
            rec.clientAddr.streetAddr = line.substring(offset, offset + 25);
            offset += 25;
            rec.clientAddr.cityCounty = line.substring(offset, offset + 20);
            offset += 20;
            rec.clientAddr.usaState = line.substring(offset, offset + 15);
            offset += 15;
            rec.reserved = line.substring(offset, offset + 7);
            offset += 7;
            rec.comments = line.substring(offset, offset + 50);

            return rec;
        }

        /**
         * Converte uma string de 9 dígitos em um BigDecimal com 2 casas decimais.
         * Ex: "001234567" -> 12345.67
         */
        private static BigDecimal parsePackedDecimal(String s) {
            if (s == null || s.trim().isEmpty()) {
                return BigDecimal.ZERO;
            }
            String integral = s.substring(0, 7);
            String fractional = s.substring(7, 9);
            return new BigDecimal(integral + "." + fractional);
        }
    }

    //</editor-fold>

    //<editor-fold desc="Working-Storage Section">

    // 01 FILLER.
    private char lastRec = ' ';
    private int dispSub1 = 0;
    private int sub1 = 0;

    // 01 OVERLIMIT.
    private static class OverlimitEntry {
        String olAcctNo = "";       // PIC X(8)
        BigDecimal olAcctLimit = BigDecimal.ZERO; // PIC S9(7)V99 COMP-3
        BigDecimal olAcctBalance = BigDecimal.ZERO; // PIC S9(7)V99 COMP-3
        String olLastname = "";     // PIC X(20)
        String olFirstname = "";    // PIC X(15)
    }
    private final OverlimitEntry[] overlimit = new OverlimitEntry[45];

    // 01 CLIENTS-PER-STATE.
    private int virginiaClients = 0;

    // Constantes para cabeçalhos e formatação
    private static final String HEADER_1 = "Financial REPORT FOR                                                ";
    private static final String HEADER_3 = "Account   LAST Name               LIMIT       Balance               ";
    private static a final String HEADER_4 = "--------  ----------               ----------  -------------               ";
    private static final DecimalFormat CURRENCY_FORMAT = new DecimalFormat("$$,$$$,$$0.00");

    // Variável para o registro de entrada atual
    private AcctRec acctRec;

    //</editor-fold>

    /**
     * Construtor: Inicializa estruturas de dados.
     */
    public Ods0106() {
        // Inicializa o array para evitar NullPointerException
        for (int i = 0; i < overlimit.length; i++) {
            overlimit[i] = new OverlimitEntry();
        }
    }

    /**
     * Ponto de entrada principal da lógica do programa.
     * Equivalente a 0000-MAINLINE.
     */
    public void run() {
        try (BufferedReader acctRecReader = new BufferedReader(new FileReader("ACCTREC.dat"));
             BufferedWriter printLineWriter = new BufferedWriter(new FileWriter("PRTLINE.rpt"))) {

            perform1000Boj(printLineWriter);
            perform2000Process(acctRecReader, printLineWriter);
            perform3000Eoj(printLineWriter);

        } catch (IOException e) {
            System.err.println("Erro de I/O: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Lógica de inicialização do trabalho.
     * COBOL: 1000-BOJ.
     */
    private void perform1000Boj(BufferedWriter printLineWriter) throws IOException {
        // OPEN INPUT/OUTPUT é tratado pelo try-with-resources
        perform6010WriteHeaders(printLineWriter);
    }

    /**
     * Processa todos os registros do arquivo de entrada.
     * COBOL: 2000-PROCESS.
     */
    private void perform2000Process(BufferedReader acctRecReader, BufferedWriter printLineWriter) throws IOException {
        perform5000ReadRecord(acctRecReader);
        while (lastRec != 'Y') {
            perform2210IsStateVirginia();
            perform2220IsOverlimit();
            perform6000WriteRecord(printLineWriter);
            perform5000ReadRecord(acctRecReader);
        }
    }

    /**
     * Verifica se o estado do cliente é 'Virginia'.
     * COBOL: 2210-IS-STATE-VIRGINIA.
     */
    private void perform2210IsStateVirginia() {
        if ("Virginia".equals(acctRec.clientAddr.usaState.trim())) {
            virginiaClients++;
        }
    }

    /**
     * Verifica se o saldo da conta excede o limite.
     * COBOL: 2220-IS-OVERLIMIT.
     */
    private void perform2220IsOverlimit() {
        if (acctRec.acctLimit.compareTo(acctRec.acctBalance) < 0) {
            sub1++;
            if (sub1 <= overlimit.length) {
                // Índices COBOL são 1-based, Java são 0-based
                int index = sub1 - 1;
                overlimit[index].olAcctLimit = acctRec.acctLimit;
                overlimit[index].olAcctBalance = acctRec.acctBalance;
                overlimit[index].olLastname = acctRec.lastName;
                overlimit[index].olFirstname = acctRec.firstName;
            }
        }
    }

    /**
     * Lógica de finalização do trabalho.
     * COBOL: 3000-EOJ.
     */
    private void perform3000Eoj(BufferedWriter printLineWriter) throws IOException {
        // WRITE PRINT-REC FROM CLIENTS-PER-STATE.
        String virginiaClientsLine = String.format("Virginia Clients = %03d", virginiaClients);
        printLineWriter.write(String.format("%-78s", virginiaClientsLine));
        printLineWriter.newLine();

        perform6020WriteOverlimit(printLineWriter);
        // CLOSE é tratado pelo try-with-resources
    }

    /**
     * Lê um único registro do arquivo de entrada.
     * COBOL: 5000-READ-RECORD.
     */
    private void perform5000ReadRecord(BufferedReader acctRecReader) throws IOException {
        String line = acctRecReader.readLine();
        if (line == null) {
            lastRec = 'Y';
        } else {
            acctRec = AcctRec.fromString(line);
        }
    }

    /**
     * Formata e escreve um registro de detalhe no arquivo de saída.
     * COBOL: 6000-WRITE-RECORD.
     */
    private void perform6000WriteRecord(BufferedWriter printLineWriter) throws IOException {
        // MOVEs para a área de saída e formatação
        String acctNoO = String.format("%-8s", acctRec.acctNo);
        String lastNameO = String.format("%-20s", acctRec.lastName);
        String acctLimitO = formatCurrency(acctRec.acctLimit);
        String acctBalanceO = formatCurrency(acctRec.acctBalance);

        String printRec = String.format("%s  %s  %12s  %12s  ",
                acctNoO,
                lastNameO,
                acctLimitO,
                acctBalanceO);

        printLineWriter.write(printRec);
        printLineWriter.newLine();
    }

    /**
     * Escreve os cabeçalhos do relatório no arquivo de saída.
     * COBOL: 6010-WRITE-HEADERS.
     */
    private void perform6010WriteHeaders(BufferedWriter printLineWriter) throws IOException {
        // MOVE FUNCTION CURRENT-DATE TO WS-CURRENT-DATE-DATA.
        LocalDate today = LocalDate.now();
        String hdrYr = today.format(DateTimeFormatter.ofPattern("yyyy"));
        String hdrMo = today.format(DateTimeFormatter.ofPattern("MM"));
        String hdrDay = today.format(DateTimeFormatter.ofPattern("dd"));

        // WRITE PRINT-REC FROM HEADER-1.
        printLineWriter.write(HEADER_1);
        printLineWriter.newLine();

        // WRITE PRINT-REC FROM HEADER-2.
        String header2 = String.format("Year %s  Month %s  DAY %s", hdrYr, hdrMo, hdrDay);
        printLineWriter.write(String.format("%-80s", header2));
        printLineWriter.newLine();

        // WRITE PRINT-REC AFTER ADVANCING 1 LINES.
        printLineWriter.newLine();

        // WRITE PRINT-REC FROM HEADER-3.
        printLineWriter.write(HEADER_3);
        printLineWriter.newLine();

        // WRITE PRINT-REC FROM HEADER-4.
        printLineWriter.write(HEADER_4);
        printLineWriter.newLine();

        // MOVE SPACES TO PRINT-REC.
        // Não é necessário escrever uma linha em branco aqui, pois o próximo registro será escrito.
        
        // MOVE 0 TO SUB1.
        sub1 = 0;
    }

    /**
     * Escreve o resumo das contas com saldo acima do limite.
     * COBOL: 6020-WRITE-OVERLIMIT.
     */
    private void perform6020WriteOverlimit(BufferedWriter printLineWriter) throws IOException {
        String overlimitStatusLine;
        if (sub1 == 0) {
            // MOVE OVERLIMIT-STATUS TO PRINT-REC
            overlimitStatusLine = "NO Accounts Overlimit                                                     ";
        } else {
            // MOVE 'ACCOUNTS OVERLIMIT' TO OLS-STATUS
            String olsStatus = "ACCOUNTS OVERLIMIT          "; // 30 chars
            // MOVE SUB1 TO DISP-SUB1
            dispSub1 = sub1;
            // MOVE DISP-SUB1 TO OLS-ACCTNUM
            String olsAcctnum = String.format("%04d", dispSub1);
            // MOVE OVERLIMIT-STATUS TO PRINT-REC
            overlimitStatusLine = String.format("%s%s", olsStatus, olsAcctnum);
        }
        printLineWriter.write(String.format("%-79s", overlimitStatusLine));
        printLineWriter.newLine();
    }

    /**
     * Formata um valor BigDecimal para o formato de moeda.
     * Equivalente à edição PIC $$,$$$,$$9.99.
     * @param value O valor a ser formatado.
     * @return A string formatada.
     */
    private String formatCurrency(BigDecimal value) {
        // Garante que o valor não seja nulo
        BigDecimal nonNullValue = Objects.requireNonNullElse(value, BigDecimal.ZERO);
        return CURRENCY_FORMAT.format(nonNullValue);
    }

    /**
     * Ponto de entrada da aplicação Java.
     * @param args Argumentos da linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        System.out.println("Iniciando a conversão de ODS0106...");
        new Ods0106().run();
        System.out.println("Processo concluído. Verifique o arquivo PRTLINE.rpt.");
    }
}