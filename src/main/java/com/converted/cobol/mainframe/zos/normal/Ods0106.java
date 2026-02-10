package com.converted.cobol.mainframe.zos.normal;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

/**
 * Serviço de aplicação principal que orquestra a conversão do programa COBOL ODS0106.
 * Este serviço coordena a leitura de dados de contas, o processamento de regras de negócio
 * e a geração de um relatório financeiro.
 *
 * COBOL Origin: 0000-MAINLINE paragraph.
 */
public class Ods0106ApplicationService {

    private final AccountRepository accountRepository;
    private final AccountProcessingService accountProcessingService;
    private final FinancialReportGenerator reportGenerator;

    /**
     * Constrói o serviço de aplicação, inicializando suas dependências.
     * Para simplificar, os nomes dos arquivos de entrada e saída estão fixos.
     */
    public Ods0106ApplicationService() {
        // Em uma aplicação real, os nomes dos arquivos viriam de configuração.
        this.accountRepository = new AccountRepository("ACCTREC.dat");
        this.reportGenerator = new FinancialReportGenerator("PRTLINE.dat");
        this.accountProcessingService = new AccountProcessingService();
    }

    /**
     * Ponto de entrada da aplicação.
     * @param args Argumentos da linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        // Mantém o main limpo, apenas para inicializar e executar o serviço.
        new Ods0106ApplicationService().run();
    }

    /**
     * Executa o fluxo principal do processo, espelhando a lógica do COBOL.
     * COBOL Origin: 0000-MAINLINE -> 1000-BOJ, 2000-PROCESS, 3000-EOJ.
     */
    public void run() {
        try {
            initializeProcessing();
            processAccountRecords();
            finalizeProcessing();
        } catch (IOException e) {
            System.err.println("Ocorreu um erro de I/O durante o processamento: " + e.getMessage());
            e.printStackTrace();
        } finally {
            reportGenerator.close();
        }
        System.out.println("Processamento concluído. Verifique o arquivo PRTLINE.dat.");
    }

    /**
     * Prepara o ambiente para o processamento.
     * COBOL Origin: 1000-BOJ.
     */
    private void initializeProcessing() {
        reportGenerator.writeHeaders();
    }

    /**
     * Lê e processa cada registro de conta do arquivo de entrada.
     * COBOL Origin: 2000-PROCESS.
     */
    private void processAccountRecords() throws IOException {
        try (Stream<Account> accountStream = accountRepository.streamAllAccounts()) {
            accountStream.forEach(account -> {
                // Aplica as regras de negócio para cada conta.
                accountProcessingService.processAccount(account);
                // Escreve a linha de detalhe no relatório.
                reportGenerator.writeDetailLine(account);
            });
        }
    }

    /**
     * Finaliza o processamento, gerando os sumários do relatório.
     * COBOL Origin: 3000-EOJ.
     */
    private void finalizeProcessing() {
        AccountProcessingResult result = accountProcessingService.getResults();
        reportGenerator.writeSummary(result);
    }
}

// -----------------------------------------------------------------------------
// DOMAIN LAYER
// -----------------------------------------------------------------------------

/**
 * Entidade que representa uma conta de cliente.
 * Contém os dados da conta e a lógica de negócio intrínseca a ela.
 * COBOL Origin: ACCT-FIELDS in FD ACCT-REC.
 */
class Account {
    private final String accountNumber; // ACCT-NO
    private final BigDecimal limit;       // ACCT-LIMIT
    private final BigDecimal balance;     // ACCT-BALANCE
    private final String lastName;      // LAST-NAME
    private final String firstName;     // FIRST-NAME
    private final Address address;      // CLIENT-ADDR

    public Account(String accountNumber, BigDecimal limit, BigDecimal balance, String lastName, String firstName, Address address) {
        this.accountNumber = Objects.requireNonNull(accountNumber);
        this.limit = Objects.requireNonNull(limit);
        this.balance = Objects.requireNonNull(balance);
        this.lastName = Objects.requireNonNull(lastName);
        this.firstName = Objects.requireNonNull(firstName);
        this.address = Objects.requireNonNull(address);
    }

    /**
     * Verifica se o saldo da conta excede o limite.
     * COBOL Origin: 2220-IS-OVERLIMIT (IF ACCT-LIMIT < ACCT-BALANCE).
     * @return true se a conta estiver acima do limite, false caso contrário.
     */
    public boolean isOverlimit() {
        return this.balance.compareTo(this.limit) > 0;
    }

    /**
     * Verifica se o endereço do cliente está em um estado específico.
     * COBOL Origin: 2210-IS-STATE-VIRGINIA (IF USA-STATE = 'Virginia').
     * @param state O nome do estado para verificar.
     * @return true se o cliente for do estado especificado.
     */
    public boolean isLocatedInState(String state) {
        return this.address.state().equalsIgnoreCase(state);
    }

    // Getters
    public String getAccountNumber() { return accountNumber; }
    public BigDecimal getLimit() { return limit; }
    public BigDecimal getBalance() { return balance; }
    public String getLastName() { return lastName; }
    public String getFirstName() { return firstName; }
    public Address getAddress() { return address; }
}

/**
 * Value Object que representa um endereço. Sendo um record, é imutável por padrão.
 * COBOL Origin: CLIENT-ADDR group item.
 */
record Address(String street, String cityCounty, String state) {
}

/**
 * Value Object para armazenar os dados de uma conta que excedeu o limite.
 * COBOL Origin: OVERLIMIT table entry.
 */
record OverlimitAccount(String accountNumber, String lastName, String firstName, BigDecimal limit, BigDecimal balance) {
}

/**
 * DTO (Data Transfer Object) para encapsular os resultados do processamento.
 * Facilita a passagem dos dados de sumário para o gerador de relatório.
 */
record AccountProcessingResult(int virginiaClientCount, List<OverlimitAccount> overlimitAccounts) {
}

/**
 * Serviço de domínio responsável por aplicar as regras de negócio durante o processamento.
 * Ele mantém o estado agregado do lote, como contadores e listas.
 */
class AccountProcessingService {
    private int virginiaClientCount = 0; // VIRGINIA-CLIENTS
    private final List<OverlimitAccount> overlimitAccounts = new ArrayList<>(); // OVERLIMIT table

    /**
     * Processa uma única conta, aplicando as regras de negócio relevantes.
     * @param account A conta a ser processada.
     */
    public void processAccount(Account account) {
        // COBOL Origin: 2210-IS-STATE-VIRGINIA
        if (account.isLocatedInState("Virginia")) {
            this.virginiaClientCount++;
        }

        // COBOL Origin: 2220-IS-OVERLIMIT
        if (account.isOverlimit()) {
            this.overlimitAccounts.add(new OverlimitAccount(
                account.getAccountNumber(),
                account.getLastName(),
                account.getFirstName(),
                account.getLimit(),
                account.getBalance()
            ));
        }
    }

    /**
     * Retorna os resultados consolidados do processamento.
     * @return Um objeto com os totais e listas gerados.
     */
    public AccountProcessingResult getResults() {
        return new AccountProcessingResult(virginiaClientCount, List.copyOf(overlimitAccounts));
    }
}

// -----------------------------------------------------------------------------
// INFRASTRUCTURE LAYER
// -----------------------------------------------------------------------------

/**
 * Repositório responsável pela leitura e parsing dos dados de contas do arquivo de entrada.
 * Abstrai os detalhes de I/O do arquivo de formato fixo.
 * COBOL Origin: INPUT ACCT-REC, 5000-READ-RECORD.
 */
class AccountRepository {
    private final String inputFilePath;

    public AccountRepository(String inputFilePath) {
        this.inputFilePath = inputFilePath;
    }

    /**
     * Lê o arquivo de entrada e retorna um Stream de entidades Account.
     * @return Um Stream de contas.
     * @throws IOException Se ocorrer um erro ao ler o arquivo.
     */
    public Stream<Account> streamAllAccounts() throws IOException {
        // Usar try-with-resources para garantir que o stream e o arquivo sejam fechados.
        return Files.lines(Paths.get(inputFilePath)).map(this::parseLineToAccount);
    }

    /**
     * Converte uma linha de texto do arquivo em uma entidade Account.
     * NOTA: A conversão de COMP-3 é simulada aqui pela leitura de texto plano.
     * Uma implementação real exigiria uma biblioteca ou código customizado para
     * ler dados binários packed-decimal.
     *
     * @param line A linha do arquivo.
     * @return A entidade Account correspondente.
     */
    private Account parseLineToAccount(String line) {
        // COBOL: 01 ACCT-FIELDS.
        String accountNumber = line.substring(0, 8).trim();   // 05 ACCT-NO            PIC X(8).
        // S9(7)V99 COMP-3 ocupa 5 bytes. Simulando com 10 caracteres (9 + ponto).
        BigDecimal limit = new BigDecimal(line.substring(8, 18).trim()); // 05 ACCT-LIMIT         PIC S9(7)V99 COMP-3.
        BigDecimal balance = new BigDecimal(line.substring(18, 28).trim());// 05 ACCT-BALANCE       PIC S9(7)V99 COMP-3.
        String lastName = line.substring(28, 48).trim();    // 05 LAST-NAME          PIC X(20).
        String firstName = line.substring(48, 63).trim();   // 05 FIRST-NAME         PIC X(15).
        // 05 CLIENT-ADDR.
        String street = line.substring(63, 88).trim();      // 10 STREET-ADDR    PIC X(25).
        String cityCounty = line.substring(88, 108).trim(); // 10 CITY-COUNTY    PIC X(20).
        String state = line.substring(108, 123).trim();     // 10 USA-STATE      PIC X(15).

        Address address = new Address(street, cityCounty, state);
        return new Account(accountNumber, limit, balance, lastName, firstName, address);
    }
}

/**
 * Classe responsável por gerar o arquivo de relatório de saída.
 * Encapsula toda a lógica de formatação e escrita no arquivo.
 * COBOL Origin: OUTPUT PRINT-LINE, 6xxx paragraphs.
 */
class FinancialReportGenerator {
    private final PrintWriter writer;
    private final DecimalFormat moneyFormat = new DecimalFormat("$##,##0.00");

    public FinancialReportGenerator(String outputFilePath) {
        try {
            this.writer = new PrintWriter(Files.newBufferedWriter(Paths.get(outputFilePath)));
        } catch (IOException e) {
            throw new RuntimeException("Falha ao criar o arquivo de relatório: " + outputFilePath, e);
        }
    }

    /**
     * Escreve os cabeçalhos do relatório.
     * COBOL Origin: 6010-WRITE-HEADERS.
     */
    public void writeHeaders() {
        LocalDate today = LocalDate.now();
        // HEADER-1
        writer.println(String.format("%-20s", "Financial REPORT FOR"));
        // HEADER-2
        writer.println(String.format("Year %04d  Month %02d  DAY %02d",
            today.getYear(), today.getMonthValue(), today.getDayOfMonth()));
        writer.println(); // ADVANCING 1 LINES
        // HEADER-3
        writer.println(String.format("%-8s  %-20s  %-12s  %-12s",
            "Account", "LAST Name", "LIMIT", "Balance"));
        // HEADER-4
        writer.println(String.format("%-8s  %-20s  %-12s  %-12s",
            "--------", "----------", "----------", "-------------"));
        writer.println();
    }

    /**
     * Escreve uma linha de detalhe para uma conta.
     * COBOL Origin: 6000-WRITE-RECORD.
     * @param account A conta para a qual a linha será gerada.
     */
    public void writeDetailLine(Account account) {
        // Formatação baseada em PRINT-REC
        String formattedLimit = formatMoney(account.getLimit());
        String formattedBalance = formatMoney(account.getBalance());

        String line = String.format("%-8s  %-20s  %12s  %12s",
            account.getAccountNumber(),
            account.getLastName(),
            formattedLimit,
            formattedBalance);
        writer.println(line);
    }

    /**
     * Escreve as seções de sumário no final do relatório.
     * COBOL Origin: 3000-EOJ calls to write CLIENTS-PER-STATE and 6020-WRITE-OVERLIMIT.
     * @param result Os resultados consolidados do processamento.
     */
    public void writeSummary(AccountProcessingResult result) {
        writer.println(); // Espaçamento antes do sumário

        // COBOL: WRITE PRINT-REC FROM CLIENTS-PER-STATE.
        String virginiaLine = String.format("Virginia Clients = %d", result.virginiaClientCount());
        writer.println(virginiaLine);
        writer.println();

        // COBOL: 6020-WRITE-OVERLIMIT.
        if (result.overlimitAccounts().isEmpty()) {
            writer.println("NO Accounts Overlimit");
        } else {
            writer.println(String.format("ACCOUNTS OVERLIMIT: %d", result.overlimitAccounts().size()));
            // O COBOL original não lista as contas com excesso de limite, apenas o total.
            // Se fosse necessário listá-las, o código seria adicionado aqui.
            // Exemplo:
            // result.overlimitAccounts().forEach(oa -> writer.println(...));
        }
    }

    /**
     * Fecha o recurso de escrita do arquivo.
     */
    public void close() {
        if (writer != null) {
            writer.close();
        }
    }

    /**
     * Formata um valor BigDecimal para o formato monetário do relatório.
     * COBOL Origin: PIC $$,$$$,$$9.99.
     * @param value O valor a ser formatado.
     * @return A string formatada.
     */
    private String formatMoney(BigDecimal value) {
        // Garante que o valor seja formatado corretamente, mesmo que negativo.
        return moneyFormat.format(value.setScale(2, RoundingMode.HALF_UP));
    }
}