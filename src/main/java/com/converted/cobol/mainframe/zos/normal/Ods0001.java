package com.converted.cobol.mainframe.zos.normal;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.Closeable;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.DecimalFormat;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;

/**
 * Serviço de aplicação principal que orquestra o processo de geração de relatório
 * de contas, espelhando o fluxo do programa COBOL ODS0001.
 * <p>
 * Este serviço é o ponto de entrada e coordena a leitura de dados,
 * a transformação e a escrita do relatório.
 *
 * COBOL Origin: 0000-Mainline paragraph.
 */
public class Ods0001ApplicationService {

    // Nomes de arquivos hardcoded para espelhar a simplicidade do JCL/ASSIGN
    private static final String INPUT_FILE_PATH = "acctrec.dat.txt";
    private static final String OUTPUT_FILE_PATH = "ODS0001-AccRpt.rpt";

    private final AccountReportService accountReportService;

    /**
     * Constrói o serviço de aplicação, inicializando os serviços de domínio necessários.
     */
    public Ods0001ApplicationService() {
        this.accountReportService = new AccountReportService();
    }

    /**
     * Ponto de entrada da aplicação Java.
     * Apenas instancia e executa o serviço de aplicação.
     *
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        Ods0001ApplicationService app = new Ods0001ApplicationService();
        app.run();
    }

    /**
     * Executa o fluxo principal do processo de negócio.
     * Corresponde à sequência de PERFORM em 0000-Mainline.
     */
    public void run() {
        // O try-with-resources gerencia a abertura e fechamento dos arquivos,
        // similar a OPEN e CLOSE no COBOL.
        // COBOL Origin: 1000-Begin-Job, 3000-End-Job.
        try (AccountFileReader reader = new AccountFileReader(INPUT_FILE_PATH);
             AccountReportWriter writer = new AccountReportWriter(OUTPUT_FILE_PATH)) {

            System.out.println("Iniciando processamento do relatório de contas...");

            // Itera sobre os registros do arquivo de entrada.
            // COBOL Origin: 2000-Process paragraph (PERFORM UNTIL WS-AcctRec-EOF).
            reader.forEach(account -> {
                // Mapeia a entidade de domínio para um objeto de dados do relatório.
                // COBOL Origin: 2100-Move-Fields.
                AccountReportLine reportLine = accountReportService.createReportLine(account);

                // Escreve a linha formatada no arquivo de saída.
                // COBOL Origin: WRITE-RECORD.
                writer.writeLine(reportLine);
            });

            System.out.println("Processamento concluído. Relatório gerado em: " + OUTPUT_FILE_PATH);

        } catch (IOException e) {
            // Tratamento de erro de I/O, similar aos checks de FILE STATUS.
            System.err.println("** ERRO **: Falha no processamento de arquivos.");
            System.err.println("Detalhes: " + e.getMessage());
            // Em uma aplicação real, usaríamos um framework de logging.
            // O GOBACK em caso de erro é análogo a uma terminação abrupta.
            System.exit(1);
        }
    }
}

// -----------------------------------------------------------------------------
// ENTIDADES E VALUE OBJECTS (CAMADA DE DOMÍNIO)
// -----------------------------------------------------------------------------

/**
 * Entidade que representa uma Conta de cliente.
 * Contém os dados e a identidade de uma conta.
 *
 * COBOL Origin: 01 ACCT-FIELDS in FD ACCT-REC.
 */
class Account {
    private final String accountNumber; // ACCT-NO
    private final BigDecimal limit;       // ACCT-LIMIT
    private final BigDecimal balance;     // ACCT-BALANCE
    private final String lastName;      // LAST-NAME
    private final String firstName;     // FIRST-NAME
    private final Address address;        // CLIENT-ADDR
    private final String comments;      // COMMENTS

    public Account(String accountNumber, BigDecimal limit, BigDecimal balance, String lastName, String firstName, Address address, String comments) {
        this.accountNumber = accountNumber;
        this.limit = limit;
        this.balance = balance;
        this.lastName = lastName;
        this.firstName = firstName;
        this.address = address;
        this.comments = comments;
    }

    // Getters para acesso aos dados
    public String getAccountNumber() { return accountNumber; }
    public BigDecimal getLimit() { return limit; }
    public BigDecimal getBalance() { return balance; }
    public String getLastName() { return lastName; }
    public String getFirstName() { return firstName; }
    public Address getAddress() { return address; }
    public String getComments() { return comments; }
}

/**
 * Value Object que representa um endereço.
 * Não possui identidade própria e é imutável.
 *
 * COBOL Origin: 05 CLIENT-ADDR group item.
 *
 * @param street     STREET-ADDR
 * @param cityCounty CITY-COUNTY
 * @param state      USA-STATE
 */
record Address(String street, String cityCounty, String state) {
}

// -----------------------------------------------------------------------------
// SERVIÇOS DE DOMÍNIO
// -----------------------------------------------------------------------------

/**
 * Serviço de domínio responsável pelas regras de negócio relacionadas à geração
 * de relatórios de contas.
 * <p>
 * Neste caso, sua responsabilidade é transformar a entidade {@link Account} em
 * um objeto de dados formatado para o relatório.
 */
class AccountReportService {

    private final DecimalFormat currencyFormatter;

    /**
     * Construtor que inicializa o formatador de moeda.
     * COBOL Origin: PIC $$,$$$,$$9.99.
     */
    public AccountReportService() {
        this.currencyFormatter = new DecimalFormat("$###,###,##0.00");
    }

    /**
     * Cria uma linha de relatório a partir de uma entidade de Conta.
     * Encapsula a lógica de formatação e mapeamento de dados.
     *
     * COBOL Origin: 2100-Move-Fields paragraph.
     *
     * @param account A entidade de conta a ser processada.
     * @return Um {@link AccountReportLine} pronto para ser escrito.
     */
    public AccountReportLine createReportLine(Account account) {
        String formattedLimit = currencyFormatter.format(account.getLimit());
        String formattedBalance = currencyFormatter.format(account.getBalance());

        return new AccountReportLine(
            account.getAccountNumber(),
            formattedLimit,
            formattedBalance,
            account.getLastName(),
            account.getFirstName(),
            account.getComments()
        );
    }
}

// -----------------------------------------------------------------------------
// DTO (Data Transfer Object) / VALUE OBJECT DE RELATÓRIO
// -----------------------------------------------------------------------------

/**
 * Representa uma única linha de dados formatada para o relatório de saída.
 * É um Value Object imutável.
 *
 * COBOL Origin: 01 FD-PRINT-REC in FD PRINT-LINE.
 */
record AccountReportLine(
    String accountNumber,  // ACCT-NO-O
    String formattedLimit,   // ACCT-LIMIT-O
    String formattedBalance, // ACCT-BALANCE-O
    String lastName,       // LAST-NAME-O
    String firstName,      // FIRST-NAME-O
    String comments        // COMMENTS-O
) {
}

// -----------------------------------------------------------------------------
// CAMADA DE INFRAESTRUTURA (MANIPULAÇÃO DE ARQUIVOS)
// -----------------------------------------------------------------------------

/**
 * Classe auxiliar responsável por ler e parsear o arquivo de entrada de contas.
 * Abstrai os detalhes de I/O do arquivo de layout fixo.
 *
 * COBOL Origin: SELECT ACCT-REC, OPEN INPUT, READ ACCT-REC.
 */
class AccountFileReader implements Iterator<Account>, Closeable, Iterable<Account> {

    private final BufferedReader reader;
    private String nextLine;

    /**
     * Abre o arquivo de entrada. Lança IOException em caso de erro.
     * @param filePath Caminho para o arquivo de entrada.
     * @throws IOException Se o arquivo não puder ser aberto.
     */
    public AccountFileReader(String filePath) throws IOException {
        this.reader = Files.newBufferedReader(Paths.get(filePath));
        readNextLine(); // Realiza a primeira leitura (prime read)
    }

    /**
     * Lê a próxima linha do arquivo para o buffer interno.
     */
    private void readNextLine() {
        try {
            this.nextLine = reader.readLine();
        } catch (IOException e) {
            // Converte a exceção checada em uma não checada para simplificar a interface do Iterator.
            throw new UncheckedIOExceptionWithCause("Erro ao ler o arquivo de entrada.", e);
        }
    }

    @Override
    public boolean hasNext() {
        // Corresponde a verificação de AT END (WS-AcctRec-EOF).
        return nextLine != null;
    }

    @Override
    public Account next() {
        if (!hasNext()) {
            throw new NoSuchElementException("Não há mais registros no arquivo.");
        }
        String lineToProcess = this.nextLine;
        readNextLine(); // Lê a próxima linha para a chamada subsequente de hasNext().
        return parseLine(lineToProcess);
    }

    /**
     * Faz o parse de uma linha de texto do arquivo para um objeto Account.
     * NOTA: Assume um layout de texto de largura fixa, uma simplificação comum
     * para os campos COMP-3 do COBOL em projetos de migração.
     *
     * @param line A linha de texto a ser parseada.
     * @return Uma nova instância de {@link Account}.
     */
    private Account parseLine(String line) {
        // Layout do registro de entrada (178 bytes)
        // ACCT-NO:      1-8   (8)
        // ACCT-LIMIT:   9-17  (9) -> 9(7)V99
        // ACCT-BALANCE: 18-26 (9) -> 9(7)V99
        // LAST-NAME:    27-46 (20)
        // FIRST-NAME:   47-61 (15)
        // STREET-ADDR:  62-86 (25)
        // CITY-COUNTY:  87-106(20)
        // USA-STATE:    107-121(15)
        // RESERVED:     122-128(7)
        // COMMENTS:     129-178(50)
        String accountNumber = safeSubstring(line, 0, 8).trim();
        BigDecimal limit = parseAmount(safeSubstring(line, 8, 17));
        BigDecimal balance = parseAmount(safeSubstring(line, 17, 26));
        String lastName = safeSubstring(line, 26, 46).trim();
        String firstName = safeSubstring(line, 46, 61).trim();
        Address address = new Address(
            safeSubstring(line, 61, 86).trim(),
            safeSubstring(line, 86, 106).trim(),
            safeSubstring(line, 106, 121).trim()
        );
        String comments = safeSubstring(line, 128, 178).trim();

        return new Account(accountNumber, limit, balance, lastName, firstName, address, comments);
    }

    private String safeSubstring(String s, int begin, int end) {
        return s.substring(begin, Math.min(end, s.length()));
    }

    private BigDecimal parseAmount(String amountStr) {
        if (amountStr == null || amountStr.trim().isEmpty()) {
            return BigDecimal.ZERO;
        }
        // Converte "001234567" para BigDecimal 12345.67
        return new BigDecimal(amountStr).scaleByPowerOfTen(-2);
    }

    @Override
    public void close() throws IOException {
        if (reader != null) {
            reader.close();
        }
    }

    @Override
    public Iterator<Account> iterator() {
        return this;
    }
}

/**
 * Classe auxiliar responsável por escrever o relatório de saída formatado.
 * Abstrai os detalhes de I/O da escrita do arquivo.
 *
 * COBOL Origin: SELECT PRINT-LINE, OPEN OUTPUT, WRITE FD-PRINT-REC.
 */
class AccountReportWriter implements Closeable {

    private final BufferedWriter writer;

    /**
     * Abre o arquivo de saída para escrita.
     * @param filePath Caminho para o arquivo de saída.
     * @throws IOException Se o arquivo não puder ser criado/aberto.
     */
    public AccountReportWriter(String filePath) throws IOException {
        this.writer = Files.newBufferedWriter(Paths.get(filePath));
    }

    /**
     * Formata e escreve uma linha no relatório.
     *
     * COBOL Origin: WRITE FD-PRINT-REC.
     *
     * @param line O objeto com os dados da linha do relatório.
     */
    public void writeLine(AccountReportLine line) {
        try {
            // Constrói a linha de saída com padding para alinhar as colunas.
            // Layout do registro de saída (117 bytes)
            // ACCT-NO-O:      8
            // ACCT-LIMIT-O:   12 (com formatação monetária)
            // ACCT-BALANCE-O: 12 (com formatação monetária)
            // LAST-NAME-O:    20
            // FIRST-NAME-O:   15
            // COMMENTS-O:     50
            StringBuilder sb = new StringBuilder(120);
            sb.append(String.format("%-8s", line.accountNumber()));
            sb.append(String.format("%12s", line.formattedLimit()));
            sb.append(String.format("%12s", line.formattedBalance()));
            sb.append(String.format(" %-20s", line.lastName())); // Espaço para separar
            sb.append(String.format(" %-15s", line.firstName()));
            sb.append(String.format(" %-50s", line.comments()));

            writer.write(sb.toString());
            writer.newLine();
        } catch (IOException e) {
            // Corresponde ao check de WS-AcctRpt-Status.
            throw new UncheckedIOExceptionWithCause("Erro ao escrever no arquivo de relatório.", e);
        }
    }

    @Override
    public void close() throws IOException {
        if (writer != null) {
            writer.close();
        }
    }
}

/**
 * Exceção customizada para encapsular IOException dentro de fluxos (streams/iterators)
 * que não permitem exceções checadas.
 */
class UncheckedIOExceptionWithCause extends RuntimeException {
    public UncheckedIOExceptionWithCause(String message, IOException cause) {
        super(message, Objects.requireNonNull(cause));
    }
}