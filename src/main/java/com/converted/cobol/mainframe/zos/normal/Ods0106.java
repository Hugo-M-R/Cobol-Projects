package com.converted.cobol.mainframe.zos.normal;

import java.io.OutputStream;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Serviço de aplicação principal que orquestra a execução do processo em lote,
 * análogo ao parágrafo 0000-MAINLINE do programa COBOL ODS0106.
 * Este serviço é o ponto de entrada e coordena a leitura, processamento e
 * geração de relatório.
 */
public class Ods0106ApplicationService {

    private final AccountRepository accountRepository;
    private final AccountProcessingService processingService;
    private final FinancialReportWriter reportWriter;

    /**
     * Construtor que inicializa os serviços e repositórios necessários.
     * A injeção de dependência é feita aqui de forma simples.
     */
    public Ods0106ApplicationService() {
        // Na vida real, a fonte de dados e o destino da saída seriam configuráveis.
        // Aqui, usamos um repositório mock e a saída padrão (console) para demonstração.
        this.accountRepository = new MockAccountRepository();
        this.processingService = new AccountProcessingService();
        this.reportWriter = new FinancialReportWriter(System.out);
    }

    /**
     * Ponto de entrada da aplicação. Instancia o serviço e executa o processo.
     * Corresponde à chamada inicial do programa COBOL.
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        new Ods0106ApplicationService().run();
    }

    /**
     * Executa o fluxo principal do processo em lote.
     * Corresponde à sequência de PERFORM em 0000-MAINLINE.
     */
    public void run() {
        // 1. Início do Trabalho (BOJ - Beginning of Job)
        // Corresponde ao parágrafo 1000-BOJ
        reportWriter.writeHeader(LocalDate.now());

        // 2. Processamento Principal
        // Corresponde ao parágrafo 2000-PROCESS
        List<CustomerAccount> allAccounts = accountRepository.findAll();
        
        // A lógica de negócio é delegada a um serviço de domínio
        ProcessingResult result = processingService.processAccounts(allAccounts);

        // 3. Geração do Relatório de Detalhe
        // Corresponde ao loop que chama 6000-WRITE-RECORD
        allAccounts.forEach(reportWriter::writeAccountDetail);

        // 4. Fim do Trabalho (EOJ - End of Job)
        // Corresponde ao parágrafo 3000-EOJ
        reportWriter.writeSummary(result);
        
        // Fecha os recursos (análogo ao CLOSE dos arquivos)
        reportWriter.close();
    }
}

/**
 * Entidade de domínio que representa uma conta de cliente.
 * Mapeia a estrutura de dados de ACCT-FIELDS no arquivo ACCT-REC.
 */
class CustomerAccount {
    private final String accountNumber; // ACCT-NO
    private final BigDecimal limit;       // ACCT-LIMIT
    private final BigDecimal balance;     // ACCT-BALANCE
    private final String lastName;      // LAST-NAME
    private final String firstName;     // FIRST-NAME
    private final Address address;        // CLIENT-ADDR

    public CustomerAccount(String accountNumber, BigDecimal limit, BigDecimal balance, String lastName, String firstName, Address address) {
        this.accountNumber = accountNumber;
        this.limit = limit;
        this.balance = balance;
        this.lastName = lastName;
        this.firstName = firstName;
        this.address = address;
    }

    // Getters para acesso aos dados
    public String getAccountNumber() { return accountNumber; }
    public BigDecimal getLimit() { return limit; }
    public BigDecimal getBalance() { return balance; }
    public String getLastName() { return lastName; }
    public String getFirstName() { return firstName; }
    public Address getAddress() { return address; }

    /**
     * Encapsula a regra de negócio para verificar se a conta está com o saldo acima do limite.
     * Corresponde à lógica em 2220-IS-OVERLIMIT.
     * @return true se o saldo for maior que o limite, false caso contrário.
     */
    public boolean isOverlimit() {
        return this.balance.compareTo(this.limit) > 0;
    }

    /**
     * Encapsula a regra de negócio para verificar a localização do cliente.
     * Corresponde à lógica em 2210-IS-STATE-VIRGINIA.
     * @param state O estado a ser verificado.
     * @return true se o cliente reside no estado especificado.
     */
    public boolean isLocatedInState(String state) {
        return this.address.usaState().equalsIgnoreCase(state);
    }
}

/**
 * Value Object que representa um endereço.
 * Mapeia a estrutura de dados CLIENT-ADDR.
 * Usar um 'record' Java 21 é ideal para objetos de valor imutáveis.
 */
record Address(
    String streetAddress, // STREET-ADDR
    String cityCounty,    // CITY-COUNTY
    String usaState       // USA-STATE
) {}

/**
 * DTO (Data Transfer Object) ou Value Object para carregar os resultados do processamento.
 * Agrega os totais e listas calculados durante a fase de processamento.
 */
record ProcessingResult(
    long virginiaClientCount,           // VIRGINIA-CLIENTS
    List<CustomerAccount> overlimitAccounts // Tabela OVERLIMIT
) {}

/**
 * Serviço de domínio responsável por aplicar as regras de negócio centrais.
 * Contém a lógica que estava nos parágrafos 2210-IS-STATE-VIRGINIA e 2220-IS-OVERLIMIT.
 */
class AccountProcessingService {

    /**
     * Processa uma lista de contas para extrair estatísticas e identificar contas problemáticas.
     * @param accounts A lista de todas as contas de clientes a serem processadas.
     * @return Um objeto ProcessingResult contendo os resultados agregados.
     */
    public ProcessingResult processAccounts(List<CustomerAccount> accounts) {
        // Análogo a VIRGINIA-CLIENTS
        long virginiaClients = accounts.stream()
            .filter(acc -> acc.isLocatedInState("Virginia"))
            .count();

        // Análogo a preencher a tabela OVERLIMIT
        List<CustomerAccount> overlimit = accounts.stream()
            .filter(CustomerAccount::isOverlimit)
            .toList(); // .toList() cria uma lista imutável

        return new ProcessingResult(virginiaClients, overlimit);
    }
}

/**
 * Interface que define o contrato para obter dados de contas de clientes.
 * Abstrai a fonte de dados (arquivo, banco de dados, etc.), correspondendo ao SELECT ACCT-REC.
 */
interface AccountRepository {
    /**
     * Busca todas as contas de clientes da fonte de dados.
     * Análogo a ler o arquivo ACCT-REC sequencialmente com 5000-READ-RECORD.
     * @return Uma lista de entidades CustomerAccount.
     */
    List<CustomerAccount> findAll();
}

/**
 * Implementação mock do repositório de contas.
 * Fornece dados de teste em memória para que a aplicação possa ser executada
 * sem o arquivo de entrada físico ACCT-REC.
 */
class MockAccountRepository implements AccountRepository {
    @Override
    public List<CustomerAccount> findAll() {
        // Simula os dados que seriam lidos do arquivo ACCT-REC
        return List.of(
            new CustomerAccount("10000001", new BigDecimal("5000.00"), new BigDecimal("4500.50"), "Smith", "John",
                new Address("123 Main St", "Fairfax", "Virginia")),
            new CustomerAccount("10000002", new BigDecimal("2500.00"), new BigDecimal("2650.75"), "Doe", "Jane",
                new Address("456 Oak Ave", "Rockville", "Maryland")),
            new CustomerAccount("10000003", new BigDecimal("10000.00"), new BigDecimal("11500.00"), "Jones", "Peter",
                new Address("789 Pine Ln", "Richmond", "Virginia")),
            new CustomerAccount("10000004", new BigDecimal("7500.00"), new BigDecimal("500.00"), "Williams", "Mary",
                new Address("321 Elm St", "Arlington", "Virginia")),
            new CustomerAccount("10000005", new BigDecimal("1000.00"), new BigDecimal("0.00"), "Brown", "Charles",
                new Address("654 Maple Rd", "Los Angeles", "California"))
        );
    }
}

/**
 * Classe responsável por gerar o relatório de saída formatado.
 * Encapsula toda a lógica de I/O e formatação que estava espalhada
 * pelos parágrafos 6000-WRITE-RECORD, 6010-WRITE-HEADERS e 6020-WRITE-OVERLIMIT.
 */
class FinancialReportWriter {

    private final PrintWriter writer;
    private final NumberFormat currencyFormatter;

    /**
     * Construtor que recebe um OutputStream para onde o relatório será escrito.
     * @param outputStream O stream de saída (ex: System.out ou um FileOutputStream).
     */
    public FinancialReportWriter(OutputStream outputStream) {
        this.writer = new PrintWriter(outputStream);
        // Formato análogo a PIC $$,$$$,$$9.99
        this.currencyFormatter = new DecimalFormat("'$'#,##0.00");
    }

    /**
     * Escreve os cabeçalhos do relatório.
     * Corresponde ao parágrafo 6010-WRITE-HEADERS.
     * @param reportDate A data a ser exibida no cabeçalho.
     */
    public void writeHeader(LocalDate reportDate) {
        writer.println(String.format("%-20s", "Financial REPORT FOR")); // HEADER-1
        writer.println(String.format("Year %s  Month %s  DAY %s",
            reportDate.format(DateTimeFormatter.ofPattern("yyyy")),
            reportDate.format(DateTimeFormatter.ofPattern("MM")),
            reportDate.format(DateTimeFormatter.ofPattern("dd"))
        )); // HEADER-2
        writer.println(); // Linha em branco
        writer.println(String.format("%-8s  %-20s  %-15s  %-15s",
            "Account", "LAST Name", "LIMIT", "Balance")); // HEADER-3
        writer.println(String.format("%-8s  %-20s  %-15s  %-15s",
            "--------", "----------", "----------", "-------------")); // HEADER-4
    }

    /**
     * Escreve uma linha de detalhe para uma única conta.
     * Corresponde ao parágrafo 6000-WRITE-RECORD.
     * @param account A conta do cliente a ser impressa.
     */
    public void writeAccountDetail(CustomerAccount account) {
        String formattedLimit = String.format("%12s", currencyFormatter.format(account.getLimit()));
        String formattedBalance = String.format("%15s", currencyFormatter.format(account.getBalance()));

        String detailLine = String.format("%-8s  %-20s  %s  %s",
            account.getAccountNumber(),
            account.getLastName(),
            formattedLimit,
            formattedBalance);
        writer.println(detailLine);
    }

    /**
     * Escreve as seções de sumário no final do relatório.
     * Corresponde à lógica em 3000-EOJ que chama 6020-WRITE-OVERLIMIT.
     * @param result O resultado do processamento contendo os totais.
     */
    public void writeSummary(ProcessingResult result) {
        writer.println(); // Linha em branco para separar
        
        // Escreve o total de clientes da Virginia
        // Corresponde a WRITE PRINT-REC FROM CLIENTS-PER-STATE
        writer.println(String.format("Virginia Clients = %d", result.virginiaClientCount()));
        writer.println();

        // Escreve o sumário de contas acima do limite
        // Corresponde ao parágrafo 6020-WRITE-OVERLIMIT
        List<CustomerAccount> overlimit = result.overlimitAccounts();
        if (overlimit.isEmpty()) {
            writer.println("NO Accounts Overlimit ");
        } else {
            writer.println(String.format("ACCOUNTS OVERLIMIT             %d", overlimit.size()));
        }
    }

    /**
     * Fecha o writer, garantindo que todos os dados sejam escritos no stream.
     * Análogo ao comando CLOSE do COBOL.
     */
    public void close() {
        writer.flush();
        writer.close();
    }
}