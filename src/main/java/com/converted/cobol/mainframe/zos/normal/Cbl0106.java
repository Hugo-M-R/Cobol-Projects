// TODO: O método main aparenta conter lógica de negócio ou não delegar claramente para o serviço de aplicação (Cbl0106ApplicationService). Considere mover regras para serviços de aplicação/domínio e manter main como apenas bootstrap.
package com.converted.cobol.mainframe.zos.normal;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringReader;
import java.io.StringWriter;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * Serviço de aplicação principal que orquestra a lógica do programa COBOL CBL0106.
 * <p>
 * Este serviço é responsável pelo fluxo de alto nível: ler registros de contas,
 * processar as regras de negócio e gerar um relatório financeiro.
 */
public class Cbl0106ApplicationService {

    private final AccountRepository accountRepository;
    private final FinancialReportService financialReportService;

    /**
     * Constrói o serviço de aplicação com suas dependências.
     *
     * @param accountRepository      O repositório para acessar os dados das contas.
     * @param financialReportService O serviço para gerar o relatório de saída.
     */
    public Cbl0106ApplicationService(AccountRepository accountRepository, FinancialReportService financialReportService) {
        this.accountRepository = Objects.requireNonNull(accountRepository);
        this.financialReportService = Objects.requireNonNull(financialReportService);
    }

    /**
     * Ponto de entrada principal para a execução da lógica de negócio.
     * Corresponde à execução da PROCEDURE DIVISION.
     */
    public void run() {
        // Corresponde ao parágrafo WRITE-HEADERS
        financialReportService.printHeader();

        // Objeto para acumular os resultados do processamento em lote
        ProcessingResult result = new ProcessingResult();

        // Corresponde ao laço principal em READ-NEXT-RECORD
        try (Stream<Account> accountStream = accountRepository.streamAllAccounts()) {
            accountStream.forEach(account -> {
                // Processa cada regra de negócio para a conta atual
                processAccount(account, result);

                // Corresponde ao parágrafo WRITE-RECORD
                financialReportService.printAccountDetail(account);
            });
        }

        // Corresponde à lógica final no parágrafo CLOSE-STOP
        financialReportService.printSummary(result);
    }

    /**
     * Aplica as regras de negócio a uma única conta e atualiza os resultados.
     *
     * @param account O objeto de domínio da conta a ser processado.
     * @param result  O objeto que acumula os resultados do processamento.
     */
    private void processAccount(Account account, ProcessingResult result) {
        // Corresponde ao parágrafo IS-STATE-VIRGINIA
        if (account.isLocatedInState("Virginia")) {
            result.incrementVirginiaClients();
        }

        // Corresponde ao parágrafo IS-OVERLIMIT
        if (account.isOverlimit()) {
            result.addOverlimitAccount(account);
        }
    }

    /**
     * Método principal (main) da aplicação.
     * Responsável apenas por configurar o ambiente e iniciar o serviço de aplicação.
     * NÃO contém lógica de negócio.
     *
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        // Simula o arquivo de entrada ACCT-REC
        String acctRecData =
            "10000001001000000000500000SMITH               JOHN            123 OAK AVE              ANYTOWN                 VIRGINIA       RESERVEDCOMMENT 1                                           \n" +
            "10000002000500000000550000JONES               MARY            456 MAPLE ST             SOMEWHERE               MARYLAND       RESERVEDCOMMENT 2                                           \n" +
            "10000003000250000000250001WILLIAMS            PETER           789 PINE LN              OTHERVILLE              VIRGINIA       RESERVEDCOMMENT 3                                           \n" +
            "10000004001500000001400000BROWN               SUSAN           101 ELM CT               YOURTOWN                NEW YORK       RESERVEDCOMMENT 4                                           \n";

        // Simula os arquivos de entrada e saída
        BufferedReader inputReader = new BufferedReader(new StringReader(acctRecData));
        StringWriter outputStringWriter = new StringWriter();
        PrintWriter outputWriter = new PrintWriter(outputStringWriter);

        // Injeção de dependência manual
        AccountRepository repository = new AccountRepository(inputReader);
        FinancialReportService reportService = new FinancialReportService(outputWriter);
        Cbl0106ApplicationService app = new Cbl0106ApplicationService(repository, reportService);

        // Executa a aplicação
        app.run();

        // Exibe o relatório gerado (simulando o arquivo PRTLINE)
        System.out.println("--- INÍCIO DO RELATÓRIO GERADO ---");
        System.out.println(outputStringWriter.toString());
        System.out.println("--- FIM DO RELATÓRIO GERADO ---");
    }
}

/**
 * Entidade de domínio que representa uma conta de cliente.
 * Mapeia a estrutura de ACCT-FIELDS no arquivo ACCT-REC.
 *
 * @param accountNumber O número da conta (ACCT-NO).
 * @param limit         O limite de crédito da conta (ACCT-LIMIT).
 * @param balance       O saldo atual da conta (ACCT-BALANCE).
 * @param lastName      O sobrenome do cliente (LAST-NAME).
 * @param firstName     O primeiro nome do cliente (FIRST-NAME).
 * @param address       O endereço do cliente (CLIENT-ADDR), modelado como um Value Object.
 */
record Account(
    String accountNumber,
    BigDecimal limit,
    BigDecimal balance,
    String lastName,
    String firstName,
    Address address
) {
    /**
     * Verifica se o saldo da conta excede seu limite.
     * Corresponde à lógica no parágrafo IS-OVERLIMIT.
     *
     * @return true se a conta estiver acima do limite, false caso contrário.
     */
    public boolean isOverlimit() {
        return this.balance.compareTo(this.limit) > 0;
    }

    /**
     * Verifica se o endereço da conta está em um determinado estado.
     * Corresponde à lógica no parágrafo IS-STATE-VIRGINIA.
     *
     * @param state O nome do estado para verificar.
     * @return true se o estado corresponder, false caso contrário.
     */
    public boolean isLocatedInState(String state) {
        return this.address.usaState().trim().equalsIgnoreCase(state);
    }
}

/**
 * Value Object que representa o endereço de um cliente.
 * Mapeia o grupo de dados CLIENT-ADDR.
 *
 * @param streetAddress O endereço da rua (STREET-ADDR).
 * @param cityCounty    A cidade/condado (CITY-COUNTY).
 * @param usaState      O estado (USA-STATE).
 */
record Address(
    String streetAddress,
    String cityCounty,
    String usaState
) {}

/**
 * Repositório responsável por ler e analisar os dados das contas do arquivo de entrada.
 * Abstrai o acesso ao arquivo ACCT-REC.
 */
class AccountRepository {

    private final BufferedReader reader;

    /**
     * Constrói o repositório com uma fonte de dados de leitura.
     *
     * @param reader O leitor para o arquivo de entrada ACCT-REC.
     */
    public AccountRepository(BufferedReader reader) {
        this.reader = reader;
    }

    /**
     * Lê todas as linhas do arquivo e as converte em um Stream de objetos Account.
     * Corresponde ao laço de leitura (PERFORM READ-RECORD UNTIL...).
     *
     * @return Um Stream de entidades Account.
     */
    public Stream<Account> streamAllAccounts() {
        return reader.lines()
                     .map(this::parseLineToAccount)
                     .filter(Optional::isPresent)
                     .map(Optional::get);
    }

    /**
     * Analisa uma única linha de texto do arquivo e a converte em um objeto Account.
     * Corresponde à estrutura FD ACCT-REC.
     *
     * @param line A linha de texto a ser analisada.
     * @return Um Optional contendo o objeto Account se a análise for bem-sucedida, ou vazio caso contrário.
     */
    private Optional<Account> parseLineToAccount(String line) {
        if (line == null || line.length() < 121) { // Comprimento mínimo para os campos principais
            return Optional.empty();
        }
        try {
            String accountNumber = line.substring(0, 8);
            // NOTA: O COBOL usa COMP-3 (packed decimal). Aqui, assumimos que o dado foi
            // convertido para um formato de texto com 9 dígitos (7 inteiros, 2 decimais).
            BigDecimal limit = parsePackedDecimal(line.substring(8, 17));
            BigDecimal balance = parsePackedDecimal(line.substring(17, 26));
            String lastName = line.substring(26, 46);
            String firstName = line.substring(46, 61);
            Address address = new Address(
                line.substring(61, 86),
                line.substring(86, 106),
                line.substring(106, 121)
            );

            Account account = new Account(accountNumber, limit, balance, lastName, firstName, address);
            return Optional.of(account);
        } catch (Exception e) {
            System.err.println("Erro ao analisar a linha: " + line + " - " + e.getMessage());
            return Optional.empty();
        }
    }

    /**
     * Helper para converter uma string numérica (representando S9(7)V99) em BigDecimal.
     * Ex: "001234567" se torna 12345.67.
     */
    private BigDecimal parsePackedDecimal(String textValue) {
        return new BigDecimal(textValue).setScale(2, RoundingMode.UNNECESSARY).divide(new BigDecimal("100"));
    }
}

/**
 * Serviço de domínio responsável pela geração do relatório financeiro.
 * Encapsula toda a lógica de formatação e escrita no arquivo de saída PRINT-LINE.
 */
class FinancialReportService {

    private final PrintWriter writer;
    private final NumberFormat currencyFormatter;

    public FinancialReportService(PrintWriter writer) {
        this.writer = writer;
        // Formato correspondente a PIC $$,$$$,$$9.99
        this.currencyFormatter = new DecimalFormat("$###,###,##0.00");
    }

    /**
     * Escreve os cabeçalhos do relatório.
     * Corresponde ao parágrafo WRITE-HEADERS.
     */
    public void printHeader() {
        LocalDate today = LocalDate.now();
        writer.println(String.format("%-20s", "Financial Report for"));
        writer.println(String.format("Year %04d  Month %02d  Day %02d",
            today.getYear(),
            today.getMonthValue(),
            today.getDayOfMonth()
        ));
        writer.println(); // Linha em branco
        writer.println("Account   Last Name             Limit       Balance");
        writer.println("--------  ----------            ----------  -------------");
    }

    /**
     * Escreve uma linha de detalhe para uma conta específica.
     * Corresponde ao parágrafo WRITE-RECORD.
     *
     * @param account A conta a ser impressa.
     */
    public void printAccountDetail(Account account) {
        String formattedLine = String.format("%-8s  %-20s  %12s  %13s",
            account.accountNumber().trim(),
            account.lastName().trim(),
            currencyFormatter.format(account.limit()),
            currencyFormatter.format(account.balance())
        );
        writer.println(formattedLine);
    }

    /**
     * Escreve o sumário no final do relatório.
     * Corresponde à lógica de escrita em CLOSE-STOP e ao parágrafo WRITE-OVERLIMIT.
     *
     * @param result Os resultados acumulados do processamento.
     */
    public void printSummary(ProcessingResult result) {
        writer.println(); // Linha em branco para separar do corpo

        // Corresponde a WRITE PRINT-REC FROM CLIENTS-PER-STATE
        writer.println(String.format("Virginia Clients = %d", result.getVirginiaClientsCount()));

        // Corresponde ao parágrafo WRITE-OVERLIMIT
        List<Account> overlimitAccounts = result.getOverlimitAccounts();
        if (overlimitAccounts.isEmpty()) {
            writer.println("No Accounts Overlimit");
        } else {
            writer.println(String.format("ACCOUNTS OVERLIMIT: %d", overlimitAccounts.size()));
            // Opcional: Listar as contas com excesso de limite, o que seria um aprimoramento.
            // for (Account acc : overlimitAccounts) {
            //     writer.println(String.format("  -> %s %s", acc.accountNumber(), acc.lastName().trim()));
            // }
        }
    }
}

/**
 * Classe auxiliar para armazenar os resultados do processamento em lote.
 * Agrega os contadores e listas que eram variáveis globais na WORKING-STORAGE.
 */
class ProcessingResult {
    private long virginiaClientsCount = 0;
    private final List<Account> overlimitAccounts = new ArrayList<>();

    public void incrementVirginiaClients() {
        this.virginiaClientsCount++;
    }

    public void addOverlimitAccount(Account account) {
        // O COBOL original tinha um limite de 45. Uma lista dinâmica é mais robusta.
        this.overlimitAccounts.add(account);
    }

    public long getVirginiaClientsCount() {
        return virginiaClientsCount;
    }

    public List<Account> getOverlimitAccounts() {
        return new ArrayList<>(overlimitAccounts); // Retorna uma cópia para proteger o estado interno
    }
}