package com.converted.cobol.mainframe.zos.normal;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

// =====================================================================================
// APPLICATION LAYER
// =====================================================================================

/**
 * Serviço de aplicação principal que orquestra a execução do processo,
 * análogo ao parágrafo 0000-MAINLINE do programa COBOL ODS0106.
 * Ele coordena a leitura de dados, o processamento de regras de negócio e a geração do relatório.
 */
public class Ods0106ApplicationService {

    private final AccountRepository accountRepository;
    private final AccountProcessingService accountProcessingService;
    private final ReportGenerator reportGenerator;

    /**
     * Constrói o serviço de aplicação injetando suas dependências.
     * Na vida real, isso seria feito por um framework de injeção de dependência.
     */
    public Ods0106ApplicationService() {
        // Simula a leitura de um arquivo de entrada "ACCTREC"
        this.accountRepository = new MockAccountRepository();
        // Simula a escrita em um arquivo de saída "PRTLINE"
        this.reportGenerator = new FileReportGenerator("PRTLINE.txt");
        this.accountProcessingService = new AccountProcessingService();
    }

    /**
     * Ponto de entrada para a execução do programa.
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        // Apenas instancia e executa o serviço de aplicação.
        // Nenhuma lógica de negócio reside aqui.
        new Ods0106ApplicationService().run();
    }

    /**
     * Orquestra o fluxo principal do programa:
     * 1. Inicializa (BOJ - Beginning of Job).
     * 2. Carrega e processa os dados.
     * 3. Finaliza (EOJ - End of Job), gerando o relatório completo.
     */
    public void run() {
        System.out.println("Iniciando a execução do processo ODS0106...");
        try {
            // Corresponde a 1000-BOJ (parcialmente) e 2000-PROCESS
            List<Account> allAccounts = accountRepository.findAll();
            ProcessingResult result = accountProcessingService.processBatch(allAccounts);

            // Corresponde a 6010-WRITE-HEADERS, 6000-WRITE-RECORD, e 3000-EOJ
            reportGenerator.generateFullReport(allAccounts, result);

            System.out.println("Processo finalizado com sucesso. Relatório gerado em 'PRTLINE.txt'.");
        } catch (Exception e) {
            System.err.println("Ocorreu um erro durante a execução: " + e.getMessage());
            e.printStackTrace();
        }
    }
}

// =====================================================================================
// DOMAIN LAYER
// =====================================================================================

/**
 * Entidade de domínio que representa uma conta de cliente.
 * Mapeia a estrutura de dados de ACCT-FIELDS no COBOL.
 * Contém dados e comportamentos intrínsecos a uma conta.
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
     * Encapsula a regra de negócio para verificar se a conta está acima do limite.
     * Corresponde à lógica em 2220-IS-OVERLIMIT.
     * @return true se o saldo for maior que o limite, false caso contrário.
     */
    public boolean isOverLimit() {
        return this.balance.compareTo(this.limit) > 0;
    }

    /**
     * Encapsula a regra de negócio para verificar se o cliente reside em um estado específico.
     * Corresponde à lógica em 2210-IS-STATE-VIRGINIA.
     * @param state O estado a ser verificado.
     * @return true se o endereço da conta for no estado fornecido.
     */
    public boolean isLocatedInState(String state) {
        return this.address.state().equalsIgnoreCase(state);
    }

    // Getters para acesso aos dados
    public String getAccountNumber() { return accountNumber; }
    public BigDecimal getLimit() { return limit; }
    public BigDecimal getBalance() { return balance; }
    public String getLastName() { return lastName; }
    public String getFirstName() { return firstName; }
    public Address getAddress() { return address; }
}

/**
 * Value Object que representa um endereço.
 * Mapeia a estrutura de dados CLIENT-ADDR.
 * Usamos um 'record' do Java 21 para imutabilidade e concisão.
 */
record Address(
    String street,    // STREET-ADDR
    String cityCounty, // CITY-COUNTY
    String state       // USA-STATE
) {}

/**
 * Value Object para armazenar os resultados do processamento em lote.
 * Agrega os totais e listas calculados durante a fase de processamento.
 */
record ProcessingResult(
    long virginiaClientCount, // VIRGINIA-CLIENTS
    List<Account> overLimitAccounts // Tabela OVERLIMIT
) {}

/**
 * Serviço de domínio responsável por encapsular as regras de negócio
 * que operam sobre um conjunto de contas.
 */
class AccountProcessingService {

    private static final String TARGET_STATE = "Virginia";

    /**
     * Processa uma lista de contas para calcular estatísticas e identificar contas especiais.
     * Corresponde ao loop principal em 2000-PROCESS e aos parágrafos 2210 e 2220.
     * @param accounts A lista de contas a ser processada.
     * @return Um objeto ProcessingResult contendo os resultados.
     */
    public ProcessingResult processBatch(List<Account> accounts) {
        long virginiaClients = accounts.stream()
            .filter(acc -> acc.isLocatedInState(TARGET_STATE))
            .count();

        List<Account> overLimit = accounts.stream()
            .filter(Account::isOverLimit)
            .toList(); // .toList() é do Java 16+

        return new ProcessingResult(virginiaClients, overLimit);
    }
}


// =====================================================================================
// INFRASTRUCTURE / DATA ACCESS LAYER
// =====================================================================================

/**
 * Interface que define o contrato para obter dados de contas.
 * Abstrai a fonte de dados (arquivo, banco de dados, etc.).
 */
interface AccountRepository {
    /**
     * Busca todas as contas da fonte de dados.
     * @return Uma lista de entidades Account.
     */
    List<Account> findAll();
}

/**
 * Implementação mock do repositório de contas.
 * Em um projeto real, esta classe leria o arquivo "ACCTREC", decodificaria os campos
 * (incluindo os campos COMP-3) e criaria os objetos Account.
 * Para este exemplo, ela gera dados de teste em memória.
 */
class MockAccountRepository implements AccountRepository {

    @Override
    public List<Account> findAll() {
        // Simula a leitura do arquivo ACCT-REC
        // Corresponde ao parágrafo 5000-READ-RECORD em um loop
        List<Account> accounts = new ArrayList<>();

        accounts.add(new Account("100001", new BigDecimal("5000.00"), new BigDecimal("4500.50"),
            "Smith", "John", new Address("123 Main St", "Fairfax", "Virginia")));

        accounts.add(new Account("100002", new BigDecimal("2500.00"), new BigDecimal("2650.75"),
            "Doe", "Jane", new Address("456 Oak Ave", "Arlington", "Virginia")));

        accounts.add(new Account("200003", new BigDecimal("10000.00"), new BigDecimal("8000.00"),
            "Jones", "Peter", new Address("789 Pine Ln", "Rockville", "Maryland")));

        accounts.add(new Account("100004", new BigDecimal("1500.00"), new BigDecimal("1500.01"),
            "Williams", "Mary", new Address("321 Elm St", "Richmond", "Virginia")));

        accounts.add(new Account("300005", new BigDecimal("7500.00"), new BigDecimal("7499.99"),
            "Brown", "Charles", new Address("654 Maple Rd", "New York", "New York")));

        return accounts;
    }
}


// =====================================================================================
// INFRASTRUCTURE / REPORTING LAYER
// =====================================================================================

/**
 * Interface que define o contrato para a geração de relatórios.
 */
interface ReportGenerator {
    /**
     * Gera o relatório completo com base nos dados processados.
     * @param allAccounts A lista original de todas as contas para as linhas de detalhe.
     * @param result O resultado do processamento contendo as estatísticas.
     */
    void generateFullReport(List<Account> allAccounts, ProcessingResult result);
}

/**
 * Implementação do gerador de relatórios que escreve para um arquivo de texto.
 * Encapsula toda a lógica de formatação e escrita que estava espalhada
 * pelos parágrafos 6000-WRITE-RECORD, 6010-WRITE-HEADERS e 6020-WRITE-OVERLIMIT.
 */
class FileReportGenerator implements ReportGenerator {

    private final String outputFileName;
    private final DecimalFormat moneyFormat = new DecimalFormat("$##,##0.00");

    public FileReportGenerator(String outputFileName) {
        this.outputFileName = outputFileName;
    }

    @Override
    public void generateFullReport(List<Account> allAccounts, ProcessingResult result) {
        // Usa try-with-resources para garantir que o arquivo seja fechado
        try (PrintWriter writer = new PrintWriter(new FileWriter(outputFileName, StandardCharsets.UTF_8))) {
            writeHeader(writer);
            writeAllDetailLines(writer, allAccounts);
            writeSummary(writer, result);
        } catch (IOException e) {
            throw new RuntimeException("Falha ao gerar o relatório: " + outputFileName, e);
        }
    }

    /**
     * Escreve o cabeçalho do relatório.
     * Corresponde ao parágrafo 6010-WRITE-HEADERS.
     */
    private void writeHeader(PrintWriter writer) {
        LocalDate today = LocalDate.now();
        String year = today.format(DateTimeFormatter.ofPattern("yyyy"));
        String month = today.format(DateTimeFormatter.ofPattern("MM"));
        String day = today.format(DateTimeFormatter.ofPattern("dd"));

        writer.println("Financial REPORT FOR"); // HEADER-1
        writer.println(String.format("Year %s  Month %s  DAY %s", year, month, day)); // HEADER-2
        writer.println(); // Linha em branco
        writer.println("Account   LAST Name             LIMIT       Balance      "); // HEADER-3
        writer.println("--------  ----------            ----------  -------------"); // HEADER-4
    }

    /**
     * Escreve as linhas de detalhe para cada conta.
     * Corresponde à chamada de 6000-WRITE-RECORD dentro do loop.
     */
    private void writeAllDetailLines(PrintWriter writer, List<Account> accounts) {
        for (Account acc : accounts) {
            String detailLine = String.format("%-8s  %-20s  %12s  %13s",
                acc.getAccountNumber(),
                acc.getLastName(),
                moneyFormat.format(acc.getLimit()),
                moneyFormat.format(acc.getBalance())
            );
            writer.println(detailLine);
        }
    }

    /**
     * Escreve o sumário no final do relatório.
     * Corresponde à lógica em 3000-EOJ e 6020-WRITE-OVERLIMIT.
     */
    private void writeSummary(PrintWriter writer, ProcessingResult result) {
        writer.println(); // Linha em branco para separar

        // Escreve a contagem de clientes da Virginia
        // Corresponde a WRITE PRINT-REC FROM CLIENTS-PER-STATE
        writer.println(String.format("Virginia Clients = %d", result.virginiaClientCount()));

        // Escreve o status das contas acima do limite
        // Corresponde a 6020-WRITE-OVERLIMIT
        if (result.overLimitAccounts().isEmpty()) {
            writer.println("NO Accounts Overlimit ");
        } else {
            writer.println(String.format("ACCOUNTS OVERLIMIT          %04d", result.overLimitAccounts().size()));
            // O COBOL original não lista as contas no sumário, apenas a contagem.
            // Se fosse necessário, a lista estaria em result.overLimitAccounts().
        }
    }
}

// =====================================================================================
// UTILITY LAYER (Exemplo de como seria um conversor COMP-3)
// =====================================================================================

/**
 * Classe utilitária para conversões de formatos de dados legados.
 * Esta classe não é usada ativamente pelo MockAccountRepository, mas demonstra
 * como a conversão de um campo COMP-3 (packed decimal) seria implementada.
 */
class CobolDataConverter {

    /**
     * Converte um array de bytes em formato COMP-3 (packed decimal) para BigDecimal.
     * @param bytes O array de bytes do campo COMP-3.
     * @param scale O número de casas decimais.
     * @return Um BigDecimal representando o valor.
     */
    public static BigDecimal fromPackedDecimal(byte[] bytes, int scale) {
        if (bytes == null || bytes.length == 0) {
            return BigDecimal.ZERO;
        }

        StringBuilder numericString = new StringBuilder();
        for (int i = 0; i < bytes.length - 1; i++) {
            numericString.append(String.format("%02X", bytes[i]));
        }

        // Último byte contém o último dígito e o sinal
        byte lastByte = bytes[bytes.length - 1];
        int lastDigit = (lastByte & 0xF0) >>> 4;
        int signNibble = lastByte & 0x0F;

        numericString.append(lastDigit);

        boolean isNegative = (signNibble == 0x0D);

        BigInteger unscaledValue = new BigInteger(numericString.toString());
        if (isNegative) {
            unscaledValue = unscaledValue.negate();
        }

        return new BigDecimal(unscaledValue, scale);
    }
}