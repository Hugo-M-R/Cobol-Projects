// TODO: O método main aparenta conter lógica de negócio ou não delegar claramente para o serviço de aplicação (Ods0001ApplicationService). Considere mover regras para serviços de aplicação/domínio e manter main como apenas bootstrap.
package com.converted.cobol.mainframe.zos.normal;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.Closeable;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.Objects;
import java.util.Optional;

// =====================================================================================
// 1. APPLICATION LAYER
// =====================================================================================

/**
 * Serviço de aplicação principal que orquestra a conversão do programa COBOL ODS0001.
 * <p>
 * Responsável pelo fluxo de alto nível: inicialização de recursos, processamento
 * em lote e finalização. Corresponde ao parágrafo '0000-Mainline' do COBOL.
 */
public class Ods0001ApplicationService {

    private final AccountRepository accountRepository;
    private final AccountReportWriter accountReportWriter;

    /**
     * Constrói o serviço de aplicação, injetando as dependências de I/O.
     *
     * @param accountRepository Repositório para ler os dados das contas.
     * @param accountReportWriter Writer para gerar o relatório de contas.
     */
    public Ods0001ApplicationService(AccountRepository accountRepository, AccountReportWriter accountReportWriter) {
        this.accountRepository = accountRepository;
        this.accountReportWriter = accountReportWriter;
    }

    /**
     * Ponto de entrada da aplicação. Instancia e executa o serviço.
     *
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        // Configuração das implementações de I/O. No COBOL, isso é feito via JCL (ASSIGN TO).
        // Para este exemplo, os nomes dos arquivos são fixos.
        String inputFile = "acctrec.dat.txt";
        String outputFile = "ODS0001-AccRpt.rpt";

        try (
            FileAccountRepository repository = new FileAccountRepository(inputFile);
            FileAccountReportWriter writer = new FileAccountReportWriter(outputFile)
        ) {
            Ods0001ApplicationService app = new Ods0001ApplicationService(repository, writer);
            app.run();
        } catch (IOException e) {
            System.err.println("Erro fatal de I/O ao inicializar ou fechar recursos: " + e.getMessage());
            System.exit(1); // Equivalente ao GOBACK em caso de falha na abertura/fechamento.
        }
    }

    /**
     * Executa o fluxo principal do processo.
     * Corresponde à sequência de PERFORM em '0000-Mainline'.
     */
    public void run() {
        // 1000-Begin-Job é tratado pela construção e abertura dos recursos no main.
        processAccounts();
        // 3000-End-Job é tratado pelo bloco try-with-resources que fecha os arquivos.
    }

    /**
     * Processa todos os registros de conta do arquivo de entrada e gera o relatório.
     * Corresponde ao parágrafo '2000-Process' do COBOL.
     */
    private void processAccounts() {
        // O loop 'PERFORM UNTIL WS-AcctRec-EOF' é modelado com um while e Optional.
        Optional<Account> accountOptional;
        while ((accountOptional = accountRepository.readNextAccount()).isPresent()) {
            Account account = accountOptional.get();

            // 2100-Move-Fields: A lógica de mapeamento é encapsulada no AccountReportMapper.
            AccountReportLine reportLine = AccountReportMapper.fromAccount(account);

            // WRITE-RECORD: A escrita é delegada ao writer.
            accountReportWriter.writeReportLine(reportLine);
        }
    }
}

// =====================================================================================
// 2. DOMAIN LAYER
// =====================================================================================

/**
 * Entidade de domínio que representa uma conta de cliente.
 * Corresponde à estrutura 'ACCT-FIELDS' na FILE SECTION.
 */
final class Account {
    private final String accountNumber; // ACCT-NO
    private final BigDecimal accountLimit; // ACCT-LIMIT
    private final BigDecimal accountBalance; // ACCT-BALANCE
    private final String lastName; // LAST-NAME
    private final String firstName; // FIRST-NAME
    private final Address clientAddress; // CLIENT-ADDR
    private final String comments; // COMMENTS

    public Account(String accountNumber, BigDecimal accountLimit, BigDecimal accountBalance, String lastName, String firstName, Address clientAddress, String comments) {
        this.accountNumber = accountNumber;
        this.accountLimit = accountLimit;
        this.accountBalance = accountBalance;
        this.lastName = lastName;
        this.firstName = firstName;
        this.clientAddress = clientAddress;
        this.comments = comments;
    }

    // Getters para acesso aos dados
    public String getAccountNumber() { return accountNumber; }
    public BigDecimal getAccountLimit() { return accountLimit; }
    public BigDecimal getAccountBalance() { return accountBalance; }
    public String getLastName() { return lastName; }
    public String getFirstName() { return firstName; }
    public Address getClientAddress() { return clientAddress; }
    public String getComments() { return comments; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Account account = (Account) o;
        return accountNumber.equals(account.accountNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hash(accountNumber);
    }
}

/**
 * Value Object que representa um endereço.
 * Corresponde ao grupo de dados 'CLIENT-ADDR'.
 * Usamos um 'record' do Java 21 para imutabilidade e concisão.
 */
record Address(
    String streetAddress, // STREET-ADDR
    String cityCounty,    // CITY-COUNTY
    String usaState       // USA-STATE
) {}

/**
 * Value Object (ou DTO) que representa uma linha formatada do relatório de saída.
 * Corresponde à estrutura 'FD-PRINT-REC' na FILE SECTION.
 */
record AccountReportLine(
    String accountNumber,      // ACCT-NO-O
    String formattedLimit,     // ACCT-LIMIT-O
    String formattedBalance,   // ACCT-BALANCE-O
    String lastName,           // LAST-NAME-O
    String firstName,          // FIRST-NAME-O
    String comments            // COMMENTS-O
) {}

/**
 * Serviço de domínio (neste caso, um Mapper estático) responsável por transformar
 * a entidade de domínio {@link Account} em um DTO para o relatório {@link AccountReportLine}.
 * <p>
 * Encapsula a lógica de formatação de dados ('MOVE' com edição de PIC).
 * Corresponde à lógica do parágrafo '2100-Move-Fields'.
 */
class AccountReportMapper {
    private static final DecimalFormat CURRENCY_FORMAT = new DecimalFormat("$##,###,##0.00");

    /**
     * Converte uma entidade Account em uma linha de relatório formatada.
     * @param account A entidade de domínio a ser convertida.
     * @return Um objeto AccountReportLine pronto para ser escrito.
     */
    public static AccountReportLine fromAccount(Account account) {
        return new AccountReportLine(
            account.getAccountNumber(),
            CURRENCY_FORMAT.format(account.getAccountLimit()),
            CURRENCY_FORMAT.format(account.getAccountBalance()),
            account.getLastName(),
            account.getFirstName(),
            account.getComments()
        );
    }
}

// =====================================================================================
// 3. DOMAIN INTERFACES (Ports for Infrastructure)
// =====================================================================================

/**
 * Interface (Port) que define o contrato para leitura de dados de contas.
 * Abstrai a origem dos dados (arquivo, banco de dados, etc.).
 */
interface AccountRepository extends Closeable {
    /**
     * Lê o próximo registro de conta da fonte de dados.
     * Corresponde ao parágrafo 'READ-ACCT-REC'.
     * @return um Optional contendo a próxima Account, ou Optional.empty() se o fim do arquivo for alcançado (AT END).
     */
    Optional<Account> readNextAccount();
}

/**
 * Interface (Port) que define o contrato para escrita do relatório de contas.
 * Abstrai o destino do relatório.
 */
interface AccountReportWriter extends Closeable {
    /**
     * Escreve uma linha formatada no relatório.
     * Corresponde ao parágrafo 'WRITE-RECORD'.
     * @param line A linha de relatório a ser escrita.
     */
    void writeReportLine(AccountReportLine line);
}

// =====================================================================================
// 4. INFRASTRUCTURE LAYER (Adapters)
// =====================================================================================

/**
 * Implementação (Adapter) de {@link AccountRepository} que lê de um arquivo de texto
 * com largura fixa, simulando o 'SELECT ACCT-REC'.
 */
class FileAccountRepository implements AccountRepository {
    private final BufferedReader reader;

    public FileAccountRepository(String filePath) throws IOException {
        this.reader = new BufferedReader(new FileReader(filePath));
    }

    @Override
    public Optional<Account> readNextAccount() {
        try {
            String line = reader.readLine();
            if (line == null) {
                // AT END SET WS-AcctRec-EOF TO TRUE
                return Optional.empty();
            }
            // IF WS-AcctRec-Good...
            return Optional.of(parseLine(line));
        } catch (IOException e) {
            // ELSE DISPLAY ERROR... GOBACK
            throw new CobolIoException("Falha ao ler o arquivo de contas (ACCT-REC).", "5000-Read-INFILE", e);
        }
    }

    /**
     * Analisa uma linha de texto de largura fixa e a converte em um objeto Account.
     * Esta é a conversão direta do layout do registro COBOL.
     */
    private Account parseLine(String line) {
        // O COBOL usa COMP-3, mas o nome do arquivo .txt sugere texto.
        // Assumimos um formato de texto com posições fixas.
        // A conversão de S9(7)V99 é feita lendo 9 dígitos e inserindo o ponto decimal.
        String accountNumber = substring(line, 0, 8);
        BigDecimal accountLimit = parsePackedDecimal(substring(line, 8, 17));
        BigDecimal accountBalance = parsePackedDecimal(substring(line, 17, 26));
        String lastName = substring(line, 26, 46);
        String firstName = substring(line, 46, 61);
        Address address = new Address(
            substring(line, 61, 86),   // STREET-ADDR
            substring(line, 86, 106),  // CITY-COUNTY
            substring(line, 106, 121)  // USA-STATE
        );
        // Pula RESERVED (pos 121, len 7)
        String comments = substring(line, 128, 178);

        return new Account(accountNumber, accountLimit, accountBalance, lastName, firstName, address, comments);
    }

    private BigDecimal parsePackedDecimal(String textValue) {
        if (textValue.isBlank()) {
            return BigDecimal.ZERO;
        }
        // Converte "nnnnnnnss" para nnnnnnn.ss
        return new BigDecimal(textValue.trim()).movePointLeft(2);
    }

    private String substring(String s, int begin, int end) {
        return s.substring(begin, Math.min(end, s.length()));
    }

    @Override
    public void close() throws IOException {
        if (reader != null) {
            reader.close();
        }
    }
}

/**
 * Implementação (Adapter) de {@link AccountReportWriter} que escreve em um arquivo de texto,
 * simulando o 'SELECT PRINT-LINE'.
 */
class FileAccountReportWriter implements AccountReportWriter {
    private final BufferedWriter writer;

    public FileAccountReportWriter(String filePath) throws IOException {
        this.writer = new BufferedWriter(new FileWriter(filePath));
    }

    @Override
    public void writeReportLine(AccountReportLine line) {
        try {
            // Monta a linha de saída com base no layout de FD-PRINT-REC
            String outputLine = String.format("%-8s%-15s%-15s%-20s%-15s%-50s",
                line.accountNumber(),
                line.formattedLimit(),
                line.formattedBalance(),
                line.lastName(),
                line.firstName(),
                line.comments()
            );
            writer.write(outputLine);
            writer.newLine();
        } catch (IOException e) {
            // IF WS-AcctRpt-Good... ELSE DISPLAY ERROR... GOBACK
            throw new CobolIoException("Falha ao escrever no arquivo de relatório (PRINT-LINE).", "WRITE-RECORD", e);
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
 * Exceção customizada para erros de I/O que espelham o comportamento de erro do COBOL.
 */
class CobolIoException extends RuntimeException {
    public CobolIoException(String message, String paragraph, Throwable cause) {
        super(String.format("** ERROR **: %s. %s", paragraph, message), cause);
    }
}