package com.converted.cobol.mainframe.zos.normal;

import java.io.BufferedWriter;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.DecimalFormat;
import java.util.Arrays;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;

/**
 * Serviço de aplicação principal que emula o fluxo do programa COBOL ODS000C.
 * Este serviço orquestra a leitura de um arquivo de contas de entrada, a conversão
 * de seus dados e a gravação em um arquivo de relatório de saída.
 *
 * <p>Origem COBOL: PROGRAM-ID ODS000C.</p>
 */
public class Ods000cApplicationService {

    private final AccountRepository accountRepository;
    private final AccountReportWriter accountReportWriter;

    /**
     * Constrói o serviço de aplicação com suas dependências.
     *
     * @param inputFilePath  Caminho para o arquivo de entrada (ACCTREC).
     * @param outputFilePath Caminho para o arquivo de saída (PRTLINE).
     */
    public Ods000cApplicationService(String inputFilePath, String outputFilePath) {
        this.accountRepository = new AccountFileRepository(inputFilePath);
        this.accountReportWriter = new AccountFileReportWriter(outputFilePath);
    }

    /**
     * Ponto de entrada principal da aplicação.
     * Instancia e executa o serviço de aplicação.
     *
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        // Nomes de arquivo baseados na cláusula ASSIGN TO do COBOL.
        Ods000cApplicationService app = new Ods000cApplicationService("ACCTREC", "PRTLINE");
        try {
            app.run();
            System.out.println("Processamento concluído com sucesso.");
        } catch (IOException e) {
            System.err.println("Ocorreu um erro durante o processamento dos arquivos: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Orquestra o fluxo principal do programa: abrir arquivos, ler, processar e gravar.
     * Este método substitui a PROCEDURE DIVISION do COBOL.
     *
     * <p>Origem COBOL: Parágrafos OPEN-FILES, READ-NEXT-RECORD, CLOSE-STOP.</p>
     *
     * @throws IOException se ocorrer um erro de I/O.
     */
    public void run() throws IOException {
        try (AccountReader reader = accountRepository.openReader();
             AccountReportWriter writer = accountReportWriter.openWriter()) {

            // O loop do Iterator substitui a lógica 'PERFORM UNTIL LASTREC = 'Y''.
            while (reader.hasNext()) {
                Account account = reader.next();
                // A lógica 'MOVE CORRESPONDING' é representada pela passagem do objeto Account.
                writer.writeAccount(account);
            }
        }
    }
}

/**
 * Entidade de domínio que representa uma conta de cliente.
 * Corresponde à estrutura de dados em ACCT-REC e PRINT-REC.
 */
class Account {
    private final String accountNumber;
    private final BigDecimal accountLimit;
    private final BigDecimal accountBalance;
    private final String lastName;
    private final String firstName;
    private final Address address;
    private final String reserved;
    private final String comments;

    public Account(String accountNumber, BigDecimal accountLimit, BigDecimal accountBalance, String lastName, String firstName, Address address, String reserved, String comments) {
        this.accountNumber = accountNumber;
        this.accountLimit = accountLimit;
        this.accountBalance = accountBalance;
        this.lastName = lastName;
        this.firstName = firstName;
        this.address = address;
        this.reserved = reserved;
        this.comments = comments;
    }

    // Getters para acesso aos dados
    public String getAccountNumber() { return accountNumber; }
    public BigDecimal getAccountLimit() { return accountLimit; }
    public BigDecimal getAccountBalance() { return accountBalance; }
    public String getLastName() { return lastName; }
    public String getFirstName() { return firstName; }
    public Address getAddress() { return address; }
    public String getReserved() { return reserved; }
    public String getComments() { return comments; }
}

/**
 * Value Object que representa um endereço de cliente.
 * É imutável e não possui identidade própria.
 *
 * <p>Origem COBOL: Grupo de dados 05 CLIENT-ADDR.</p>
 *
 * @param streetAddress Endereço da rua.
 * @param cityCounty    Cidade/Condado.
 * @param usaState      Estado.
 */
record Address(String streetAddress, String cityCounty, String usaState) {
}

/**
 * Interface para um repositório de contas, abstraindo a origem dos dados.
 */
interface AccountRepository {
    AccountReader openReader() throws IOException;
}

/**
 * Interface para um leitor de contas, permitindo o processamento sequencial.
 * Similar a um cursor de arquivo em COBOL.
 */
interface AccountReader extends Iterator<Account>, AutoCloseable {
    @Override
    void close() throws IOException;
}

/**
 * Interface para um escritor de relatórios de contas.
 */
interface AccountReportWriter extends AutoCloseable {
    void writeAccount(Account account) throws IOException;
    AccountReportWriter openWriter() throws IOException;
    @Override
    void close() throws IOException;
}

/**
 * Implementação de repositório que lê contas de um arquivo de formato fixo com campos COMP-3.
 *
 * <p>Origem COBOL: FILE-CONTROL e FD para ACCT-REC.</p>
 */
class AccountFileRepository implements AccountRepository {
    private final String filePath;

    public AccountFileRepository(String filePath) {
        this.filePath = filePath;
    }

    @Override
    public AccountReader openReader() throws IOException {
        return new AccountFileReader(filePath);
    }

    private static class AccountFileReader implements AccountReader {
        // Definições de layout do registro de entrada
        private static final int RECORD_LENGTH = 8 + 5 + 5 + 20 + 15 + 25 + 20 + 15 + 7 + 50;
        private final InputStream inputStream;
        private Account nextAccount;

        public AccountFileReader(String filePath) throws IOException {
            this.inputStream = new FileInputStream(filePath);
            readNext(); // Realiza a leitura inicial, similar ao primeiro PERFORM READ-RECORD.
        }

        @Override
        public boolean hasNext() {
            return nextAccount != null;
        }

        @Override
        public Account next() {
            if (!hasNext()) {
                throw new NoSuchElementException("Não há mais registros no arquivo.");
            }
            Account currentAccount = nextAccount;
            try {
                readNext(); // Prepara o próximo registro para a chamada seguinte.
            } catch (IOException e) {
                throw new RuntimeException("Falha ao ler o próximo registro do arquivo.", e);
            }
            return currentAccount;
        }

        /**
         * Lê o próximo registro do arquivo e o converte em um objeto Account.
         * Substitui o parágrafo READ-RECORD do COBOL.
         */
        private void readNext() throws IOException {
            byte[] recordBytes = new byte[RECORD_LENGTH];
            int bytesRead = inputStream.read(recordBytes);

            if (bytesRead == -1) {
                // Fim do arquivo, similar a 'AT END MOVE 'Y' TO LASTREC'.
                this.nextAccount = null;
            } else if (bytesRead < RECORD_LENGTH) {
                throw new IOException("Registro incompleto encontrado. Esperado: " + RECORD_LENGTH + ", Lido: " + bytesRead);
            } else {
                this.nextAccount = parseRecord(recordBytes);
            }
        }

        private Account parseRecord(byte[] data) {
            int offset = 0;

            String accountNumber = CobolUtils.unpackString(data, offset, 8);
            offset += 8;

            // S9(7)V99 COMP-3 ocupa 5 bytes.
            BigDecimal accountLimit = CobolUtils.unpackPackedDecimal(data, offset, 5, 2);
            offset += 5;

            BigDecimal accountBalance = CobolUtils.unpackPackedDecimal(data, offset, 5, 2);
            offset += 5;

            String lastName = CobolUtils.unpackString(data, offset, 20);
            offset += 20;

            String firstName = CobolUtils.unpackString(data, offset, 15);
            offset += 15;

            String streetAddr = CobolUtils.unpackString(data, offset, 25);
            offset += 25;

            String cityCounty = CobolUtils.unpackString(data, offset, 20);
            offset += 20;

            String usaState = CobolUtils.unpackString(data, offset, 15);
            offset += 15;
            Address address = new Address(streetAddr, cityCounty, usaState);

            String reserved = CobolUtils.unpackString(data, offset, 7);
            offset += 7;

            String comments = CobolUtils.unpackString(data, offset, 50);

            return new Account(accountNumber, accountLimit, accountBalance, lastName, firstName, address, reserved, comments);
        }

        @Override
        public void close() throws IOException {
            if (inputStream != null) {
                inputStream.close();
            }
        }
    }
}

/**
 * Implementação de escritor de relatório que grava contas em um arquivo de texto de formato fixo.
 *
 * <p>Origem COBOL: FILE-CONTROL e FD para PRINT-LINE, e parágrafo WRITE-RECORD.</p>
 */
class AccountFileReportWriter implements AccountReportWriter {
    private final String filePath;
    private BufferedWriter writer;

    public AccountFileReportWriter(String filePath) {
        this.filePath = filePath;
    }

    @Override
    public AccountReportWriter openWriter() throws IOException {
        this.writer = Files.newBufferedWriter(Paths.get(filePath), StandardCharsets.ISO_8859_1);
        return this;
    }

    /**
     * Formata e escreve um único registro de conta no arquivo de saída.
     * Substitui a lógica de 'MOVE CORRESPONDING' e 'WRITE PRINT-REC'.
     *
     * @param account O objeto de conta a ser escrito.
     * @throws IOException se ocorrer um erro de escrita.
     */
    @Override
    public void writeAccount(Account account) throws IOException {
        Objects.requireNonNull(writer, "O escritor de arquivo não foi aberto. Chame openWriter() primeiro.");

        StringBuilder sb = new StringBuilder(180);

        sb.append(CobolUtils.formatString(account.getAccountNumber(), 8));
        sb.append(CobolUtils.formatDisplayNumeric(account.getAccountLimit(), 7, 2));
        sb.append(CobolUtils.formatDisplayNumeric(account.getAccountBalance(), 7, 2));
        sb.append(CobolUtils.formatString(account.getLastName(), 20));
        sb.append(CobolUtils.formatString(account.getFirstName(), 15));
        sb.append(CobolUtils.formatString(account.getAddress().streetAddress(), 25));
        sb.append(CobolUtils.formatString(account.getAddress().cityCounty(), 20));
        sb.append(CobolUtils.formatString(account.getAddress().usaState(), 15));
        sb.append(CobolUtils.formatString(account.getReserved(), 7));
        sb.append(CobolUtils.formatString(account.getComments(), 50));

        writer.write(sb.toString());
        writer.newLine();
    }

    @Override
    public void close() throws IOException {
        if (writer != null) {
            writer.close();
        }
    }
}

/**
 * Classe utilitária para manipulação de tipos de dados COBOL.
 */
final class CobolUtils {

    private CobolUtils() {} // Previne instanciação

    /**
     * Converte um array de bytes (COMP-3) em um BigDecimal.
     *
     * @param bytes O array de bytes contendo o número packed-decimal.
     * @param offset O início dos dados no array.
     * @param length O número de bytes a serem lidos.
     * @param scale O número de casas decimais.
     * @return O valor como BigDecimal.
     */
    public static BigDecimal unpackPackedDecimal(byte[] bytes, int offset, int length, int scale) {
        StringBuilder digits = new StringBuilder();
        boolean isNegative = false;

        for (int i = 0; i < length; i++) {
            int b = bytes[offset + i] & 0xFF;
            int d1 = b >> 4;
            int d2 = b & 0x0F;

            if (i == length - 1) { // Último byte contém o sinal
                digits.append(d1);
                if (d2 == 0x0D) {
                    isNegative = true;
                } else if (d2 != 0x0C && d2 != 0x0F && d2 != 0x0A && d2 != 0x0E) {
                    // Sinais válidos são C (positivo), F (positivo/sem sinal), D (negativo).
                    // A e E também são positivos.
                    throw new NumberFormatException("Sinal inválido no packed decimal: " + Integer.toHexString(d2));
                }
            } else {
                digits.append(d1);
                digits.append(d2);
            }
        }

        BigInteger unscaledValue = new BigInteger(digits.toString());
        if (isNegative) {
            unscaledValue = unscaledValue.negate();
        }
        return new BigDecimal(unscaledValue, scale);
    }

    /**
     * Extrai uma string de um array de bytes.
     *
     * @param data O array de bytes.
     * @param offset O início da string.
     * @param length O comprimento da string.
     * @return A string extraída.
     */
    public static String unpackString(byte[] data, int offset, int length) {
        return new String(data, offset, length, StandardCharsets.ISO_8859_1);
    }

    /**
     * Formata uma string para um comprimento fixo, preenchendo com espaços.
     *
     * @param value A string a ser formatada.
     * @param length O comprimento final.
     * @return A string formatada.
     */
    public static String formatString(String value, int length) {
        if (value == null) value = "";
        if (value.length() > length) {
            return value.substring(0, length);
        }
        return String.format("%-" + length + "s", value);
    }

    /**
     * Formata um BigDecimal para o formato numérico de exibição COBOL (PIC 9).
     *
     * @param value O valor a ser formatado.
     * @param integerPartLength O número de dígitos na parte inteira.
     * @param fractionalPartLength O número de dígitos na parte fracionária.
     * @return A string numérica formatada.
     */
    public static String formatDisplayNumeric(BigDecimal value, int integerPartLength, int fractionalPartLength) {
        int totalLength = integerPartLength + fractionalPartLength;
        // Move o ponto decimal para a direita para obter um inteiro
        BigInteger unscaledValue = value.setScale(fractionalPartLength, RoundingMode.HALF_UP).unscaledValue();

        // Formata com zeros à esquerda para o comprimento total
        String formatPattern = "%0" + totalLength + "d";
        String formatted = String.format(formatPattern, unscaledValue.abs());

        // Garante que não exceda o comprimento total em caso de overflow
        if (formatted.length() > totalLength) {
            return formatted.substring(formatted.length() - totalLength);
        }
        return formatted;
    }
}