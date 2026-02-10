package com.converted.cobol.mainframe.zos.normal;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Serviço de aplicação principal que orquestra a conversão do programa COBOL CBL0106.
 * Este serviço coordena a leitura de dados de contas, o processamento de regras de negócio
 * e a geração de um relatório financeiro.
 * <p>
 * Corresponde ao fluxo geral da PROCEDURE DIVISION do programa COBOL.
 */
public class Cbl0106ApplicationService {

    private final AccountRepository accountRepository;
    private final AccountProcessingService accountProcessingService;
    private final ReportGeneratorFactory reportGeneratorFactory;

    /**
     * Construtor que inicializa os serviços e repositórios necessários.
     * Em um framework moderno, isso seria gerenciado por injeção de dependência.
     */
    public Cbl0106ApplicationService() {
        this.accountRepository = new InMemoryAccountRepository();
        this.accountProcessingService = new AccountProcessingService();
        this.reportGeneratorFactory = new ReportGeneratorFactory();
    }

    /**
     * Ponto de entrada da aplicação.
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        Cbl0106ApplicationService app = new Cbl0106ApplicationService();
        app.run();
    }

    /**
     * Executa o fluxo principal da aplicação, orquestrando as etapas de
     * leitura, processamento e geração de relatório.
     * <p>
     * Corresponde à sequência de parágrafos na PROCEDURE DIVISION:
     * OPEN-FILES, WRITE-HEADERS, READ-NEXT-RECORD, e CLOSE-STOP.
     */
    public void run() {
        System.out.println("Iniciando a execução do processo CBL0106...");

        try (ReportGenerator reportGenerator = reportGeneratorFactory.create("PRTLINE.txt")) {
            // Corresponde a: WRITE-HEADERS
            reportGenerator.printHeader(LocalDate.now());

            // Corresponde a: READ-RECORD (primeira leitura)
            List<Account> allAccounts = accountRepository.findAllAccounts();

            // Corresponde a: PERFORM UNTIL LASTREC = 'Y'
            processAndReportAccounts(allAccounts, reportGenerator);

            // Corresponde a: CLOSE-STOP
            generateReportSummaries(allAccounts, reportGenerator);

        } catch (IOException e) {
            System.err.println("Erro ao escrever o arquivo de relatório: " + e.getMessage());
            // Em uma aplicação real, um tratamento de exceção mais robusto seria necessário.
        }

        System.out.println("Processo concluído. Relatório gerado em PRTLINE.txt.");
    }

    /**
     * Processa a lista de contas, gerando a linha de detalhe para cada uma no relatório.
     * @param accounts A lista de contas a ser processada.
     * @param reportGenerator O gerador de relatório para escrever a saída.
     */
    private void processAndReportAccounts(List<Account> accounts, ReportGenerator reportGenerator) {
        // Corresponde ao loop PERFORM que chama WRITE-RECORD para cada registro.
        for (Account account : accounts) {
            reportGenerator.printAccountDetail(account);
        }
    }

    /**
     * Calcula e gera os sumários no final do relatório.
     * @param allAccounts A lista completa de contas para análise.
     * @param reportGenerator O gerador de relatório para escrever os sumários.
     */
    private void generateReportSummaries(List<Account> allAccounts, ReportGenerator reportGenerator) {
        // Corresponde a: PERFORM IS-STATE-VIRGINIA (agregado)
        long virginiaClientsCount = accountProcessingService.countClientsInState(allAccounts, "Virginia");
        // Corresponde a: WRITE PRINT-REC FROM CLIENTS-PER-STATE
        reportGenerator.printVirginiaClientsSummary(virginiaClientsCount);

        // Corresponde a: PERFORM IS-OVERLIMIT (agregado)
        List<Account> overLimitAccounts = accountProcessingService.findOverLimitAccounts(allAccounts);
        // Corresponde a: PERFORM WRITE-OVERLIMIT
        reportGenerator.printOverLimitSummary(overLimitAccounts);
    }
}

/**
 * Entidade de domínio que representa uma conta de cliente.
 * Utiliza um 'record' Java para imutabilidade e concisão.
 * <p>
 * Corresponde à estrutura de dados ACCT-FIELDS na FILE SECTION.
 */
record Account(
    String accountNumber,
    BigDecimal accountLimit,
    BigDecimal accountBalance,
    String lastName,
    String firstName,
    Address address
) {
    /**
     * Verifica se o saldo da conta excede o limite.
     * <p>
     * Corresponde à lógica: IF ACCT-LIMIT < ACCT-BALANCE
     * @return true se a conta estiver acima do limite, false caso contrário.
     */
    public boolean isOverLimit() {
        // a.compareTo(b) > 0 significa que a > b
        return this.accountBalance.compareTo(this.accountLimit) > 0;
    }
}

/**
 * Value Object que representa o endereço de um cliente.
 * Sendo um 'record', é imutável por padrão, o que é ideal para Value Objects.
 * <p>
 * Corresponde ao grupo de dados CLIENT-ADDR no COBOL.
 */
record Address(String streetAddress, String cityCounty, String state) {
    /**
     * Verifica se o endereço pertence a um estado específico.
     * <p>
     * Corresponde à lógica: IF USA-STATE = 'Virginia'
     * @param stateName O nome do estado a ser verificado.
     * @return true se o estado corresponder, false caso contrário.
     */
    public boolean isInState(String stateName) {
        return this.state.equalsIgnoreCase(stateName);
    }
}

/**
 * Serviço de domínio responsável por encapsular as regras de negócio
 * relacionadas ao processamento de contas.
 */
class AccountProcessingService {

    /**
     * Filtra uma lista de contas para encontrar aquelas que excederam seu limite de crédito.
     * <p>
     * Corresponde à lógica agregada do parágrafo IS-OVERLIMIT.
     * @param accounts A lista de contas para verificar.
     * @return Uma nova lista contendo apenas as contas acima do limite.
     */
    public List<Account> findOverLimitAccounts(List<Account> accounts) {
        return accounts.stream()
                       .filter(Account::isOverLimit)
                       .collect(Collectors.toList());
    }

    /**
     * Conta o número de clientes em um estado específico.
     * <p>
     * Corresponde à lógica agregada do parágrafo IS-STATE-VIRGINIA.
     * @param accounts A lista de contas para verificar.
     * @param state O nome do estado para contar os clientes.
     * @return O número total de clientes no estado especificado.
     */
    public long countClientsInState(List<Account> accounts, String state) {
        return accounts.stream()
                       .filter(account -> account.address().isInState(state))
                       .count();
    }
}

/**
 * Interface que define o contrato para obter dados de contas.
 * Abstrai a fonte de dados (arquivo, banco de dados, etc.).
 */
interface AccountRepository {
    /**
     * Busca todas as contas de clientes da fonte de dados.
     * @return Uma lista de entidades {@link Account}.
     */
    List<Account> findAllAccounts();
}

/**
 * Implementação em memória do repositório de contas.
 * Simula a leitura do arquivo ACCTREC, fornecendo dados de teste.
 * Em uma aplicação real, esta classe leria e faria o parse do arquivo físico.
 */
class InMemoryAccountRepository implements AccountRepository {

    /**
     * Retorna uma lista fixa de contas para simular o conteúdo do arquivo de entrada.
     * <p>
     * Corresponde à leitura sequencial do arquivo ACCT-REC.
     * @return Uma lista de contas.
     */
    @Override
    public List<Account> findAllAccounts() {
        // Dados simulados que representam o conteúdo do arquivo ACCTREC.
        // Inclui casos para testar todas as regras de negócio.
        return List.of(
            new Account("10000001", bd("5000.00"), bd("2500.50"), "SMITH", "JOHN",
                new Address("123 Main St", "Anytown", "New York")),
            new Account("10000002", bd("10000.00"), bd("10000.01"), "DOE", "JANE",
                new Address("456 Oak Ave", "Someville", "California")), // Overlimit
            new Account("10000003", bd("2000.00"), bd("1500.00"), "WILLIAMS", "PETER",
                new Address("789 Pine Ln", "Richmond", "Virginia")), // Virginia Client
            new Account("10000004", bd("7500.00"), bd("0.00"), "BROWN", "MARY",
                new Address("101 Maple Dr", "Otherplace", "Texas")),
            new Account("10000005", bd("3000.00"), bd("4500.75"), "JONES", "DAVID",
                new Address("210 Birch Rd", "Norfolk", "Virginia")) // Virginia Client & Overlimit
        );
    }

    /**
     * Método utilitário para criar instâncias de BigDecimal a partir de Strings.
     * @param value O valor monetário como String.
     * @return Uma instância de BigDecimal.
     */
    private BigDecimal bd(String value) {
        return new BigDecimal(value).setScale(2, RoundingMode.HALF_UP);
    }
}

/**
 * Classe responsável pela geração do arquivo de relatório formatado.
 * Encapsula toda a lógica de I/O de saída e formatação de strings.
 * Implementa AutoCloseable para garantir que o arquivo seja fechado corretamente.
 * <p>
 * Corresponde a todas as operações de WRITE no arquivo PRINT-LINE.
 */
class ReportGenerator implements AutoCloseable {

    private final PrintWriter writer;
    private final DecimalFormat moneyFormat = new DecimalFormat("$#,##0.00");

    /**
     * Construtor que recebe um PrintWriter para escrever o relatório.
     * @param writer O objeto PrintWriter para o arquivo de saída.
     */
    public ReportGenerator(PrintWriter writer) {
        this.writer = writer;
    }

    /**
     * Escreve os cabeçalhos do relatório.
     * <p>
     * Corresponde ao parágrafo WRITE-HEADERS.
     * @param reportDate A data a ser impressa no cabeçalho.
     */
    public void printHeader(LocalDate reportDate) {
        writer.println(String.format("%-20s", "Financial Report for"));
        writer.println(String.format("Year %s  Month %s  Day %s",
            reportDate.format(DateTimeFormatter.ofPattern("yyyy")),
            reportDate.format(DateTimeFormatter.ofPattern("MM")),
            reportDate.format(DateTimeFormatter.ofPattern("dd"))
        ));
        writer.println(); // Linha em branco
        writer.println("Account   Last Name             Limit       Balance");
        writer.println("--------  ----------            ----------  -------------");
    }

    /**
     * Escreve uma linha de detalhe para uma única conta.
     * <p>
     * Corresponde ao parágrafo WRITE-RECORD.
     * @param account A conta cujos detalhes serão impressos.
     */
    public void printAccountDetail(Account account) {
        String formattedLimit = String.format("%12s", moneyFormat.format(account.accountLimit()));
        String formattedBalance = String.format("%13s", moneyFormat.format(account.accountBalance()));

        String detailLine = String.format("%-8s  %-20s  %s  %s",
            account.accountNumber(),
            account.lastName(),
            formattedLimit,
            formattedBalance
        );
        writer.println(detailLine);
    }

    /**
     * Escreve o sumário de clientes da Virgínia.
     * <p>
     * Corresponde a: WRITE PRINT-REC FROM CLIENTS-PER-STATE.
     * @param count O número de clientes da Virgínia.
     */
    public void printVirginiaClientsSummary(long count) {
        writer.println(); // Linha em branco antes do sumário
        writer.println(String.format("Virginia Clients = %d", count));
    }



    /**
     * Escreve o sumário de contas que excederam o limite.
     * <p>
     * Corresponde ao parágrafo WRITE-OVERLIMIT.
     * @param overLimitAccounts A lista de contas acima do limite.
     */
    public void printOverLimitSummary(List<Account> overLimitAccounts) {
        if (overLimitAccounts.isEmpty()) {
            // Corresponde a: IF SUB1 = 0
            writer.println("No Accounts Overlimit");
        } else {
            // Corresponde ao ELSE
            writer.println(String.format("ACCOUNTS OVERLIMIT: %d", overLimitAccounts.size()));
        }
    }

    /**
     * Fecha o PrintWriter. Este método é chamado automaticamente
     * quando o objeto é usado em um bloco try-with-resources.
     * <p>
     * Corresponde a: CLOSE PRINT-LINE.
     */
    @Override
    public void close() {
        if (writer != null) {
            writer.close();
        }
    }
}

/**
 * Factory para criar instâncias de ReportGenerator.
 * Abstrai a criação do PrintWriter, facilitando testes e gerenciamento de recursos.
 */
class ReportGeneratorFactory {
    /**
     * Cria uma nova instância de ReportGenerator para um nome de arquivo específico.
     * @param fileName O nome do arquivo de saída.
     * @return Uma nova instância de {@link ReportGenerator}.
     * @throws IOException Se ocorrer um erro ao abrir o arquivo para escrita.
     */
    public ReportGenerator create(String fileName) throws IOException {
        return new ReportGenerator(new PrintWriter(new FileWriter(fileName)));
    }
}