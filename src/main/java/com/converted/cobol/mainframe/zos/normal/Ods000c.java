package com.converted.cobol.mainframe.zos.normal;

import java.io.Closeable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;

/**
 * Serviço de aplicação principal que orquestra a conversão do programa COBOL ODS000C.
 * <p>
 * Este serviço substitui a PROCEDURE DIVISION de alto nível, coordenando a leitura,
 * o processamento (neste caso, uma simples transferência de dados) e a escrita dos registros de contas.
 *
 * @see #main(String[]) Ponto de entrada da aplicação.
 * @see #run() Método que executa o fluxo principal.
 */
public class Ods000cApplicationService {

    /**
     * Ponto de entrada da aplicação Java.
     * <p>
     * Responsável unicamente por instanciar e executar o serviço de aplicação,
     * mantendo a lógica de negócio fora do método `main`.
     *
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        // Instancia e executa o serviço de aplicação.
        new Ods000cApplicationService().run();
    }

    /**
     * Executa o fluxo de negócio principal do programa.
     * <p>
     * Este método orquestra as operações que antes estavam espalhadas pela PROCEDURE DIVISION.
     * Ele utiliza injeção de dependência manual para fornecer os manipuladores de arquivo
     * ao serviço de processamento. O uso de try-with-resources garante que os arquivos
     * (simulados) sejam fechados corretamente, espelhando a lógica de `OPEN` e `CLOSE` do COBOL.
     */
    public void run() {
        System.out.println("Iniciando processamento do batch ODS000C...");

        // Simula os arquivos de entrada (ACCTREC) e saída (PRTLINE)
        // Em um cenário real, os nomes dos arquivos viriam de configurações.
        String inputFile = "ACCTREC.dat";
        String outputFile = "PRTLINE.rpt";

        // O serviço de processamento encapsula a lógica do loop principal.
        AccountProcessingService processingService = new AccountProcessingService();

        // O try-with-resources gerencia a abertura e fechamento dos "arquivos",
        // substituindo os comandos OPEN e CLOSE explícitos do COBOL.
        try (
            AccountFileReader reader = new AccountFileReader(inputFile);
            AccountReportWriter writer = new AccountReportWriter(outputFile)
        ) {
            // Corresponde ao parágrafo 'READ-NEXT-RECORD' que contém o loop principal.
            processingService.processAccounts(reader, writer);

        } catch (Exception e) {
            System.err.println("Erro durante o processamento do batch: " + e.getMessage());
            // Em uma aplicação real, logaríamos o stack trace.
            // e.printStackTrace();
        }

        System.out.println("Processamento do batch ODS000C concluído.");
    }
}

/**
 * Serviço de domínio responsável pela lógica de processamento de contas.
 * <p>
 * Encapsula a lógica de negócio principal, que neste caso é um loop de leitura e escrita.
 * Em programas mais complexos, conteria regras de validação, cálculo e transformação.
 */
class AccountProcessingService {

    /**
     * Processa todos os registros de conta de um leitor e os escreve em um escritor.
     * <p>
     * Este método implementa o loop principal do parágrafo `READ-NEXT-RECORD` do COBOL.
     * A lógica `PERFORM UNTIL LASTREC = 'Y'` é substituída por um loop `while`
     * que verifica se há mais registros para ler.
     *
     * @param reader A fonte de dados das contas (substitui `FD ACCT-REC`).
     * @param writer O destino dos dados formatados (substitui `FD PRINT-LINE`).
     */
    public void processAccounts(AccountFileReader reader, AccountReportWriter writer) {
        // O loop `while` substitui o `PERFORM UNTIL LASTREC = 'Y'`.
        // A lógica de `READ-RECORD` está encapsulada no método `reader.readNextAccount()`.
        while (reader.hasMoreRecords()) {
            Account account = reader.readNextAccount();

            // A lógica de `WRITE-RECORD` está encapsulada no método `writer.writeAccountRecord()`.
            writer.writeAccountRecord(account);
        }
    }
}

/**
 * Entidade de domínio que representa uma Conta de Cliente.
 * <p>
 * Esta classe é um modelo orientado a objetos para os dados definidos em
 * `FD ACCT-REC` e `FD PRINT-REC`. O uso de `java.lang.Record` garante
 * imutabilidade e expressividade. Os tipos de dados COBOL são mapeados
 * para tipos Java apropriados, como `String` e `BigDecimal`.
 *
 * @param accountNumber Mapeado de `ACCT-NO PIC X(8)`.
 * @param accountLimit  Mapeado de `ACCT-LIMIT PIC S9(7)V99 COMP-3`.
 * @param accountBalance Mapeado de `ACCT-BALANCE PIC S9(7)V99 COMP-3`.
 * @param lastName      Mapeado de `LAST-NAME PIC X(20)`.
 * @param firstName     Mapeado de `FIRST-NAME PIC X(15)`.
 * @param address       Mapeado do grupo `CLIENT-ADDR`.
 * @param comments      Mapeado de `COMMENTS PIC X(50)`.
 */
record Account(
    String accountNumber,
    BigDecimal accountLimit,
    BigDecimal accountBalance,
    String lastName,
    String firstName,
    Address address,
    String comments
) {
    /**
     * Construtor canônico que valida os dados na criação do objeto.
     */
    public Account {
        Objects.requireNonNull(accountNumber, "Account number cannot be null");
        Objects.requireNonNull(accountLimit, "Account limit cannot be null");
        Objects.requireNonNull(accountBalance, "Account balance cannot be null");
        Objects.requireNonNull(lastName, "Last name cannot be null");
        Objects.requireNonNull(firstName, "First name cannot be null");
        Objects.requireNonNull(address, "Address cannot be null");
        Objects.requireNonNull(comments, "Comments cannot be null");
    }
}

/**
 * Value Object que representa um endereço.
 * <p>
 * Modela o grupo de dados `CLIENT-ADDR` do COBOL. Como um Value Object,
 * ele não tem identidade própria e é definido por seus atributos.
 * O uso de `java.lang.Record` o torna imutável por padrão.
 *
 * @param streetAddress Mapeado de `STREET-ADDR PIC X(25)`.
 * @param cityCounty    Mapeado de `CITY-COUNTY PIC X(20)`.
 * @param usaState      Mapeado de `USA-STATE PIC X(15)`.
 */
record Address(
    String streetAddress,
    String cityCounty,
    String usaState
) {
    /**
     * Construtor canônico que valida os dados na criação do objeto.
     */
    public Address {
        Objects.requireNonNull(streetAddress, "Street address cannot be null");
        Objects.requireNonNull(cityCounty, "City/County cannot be null");
        Objects.requireNonNull(usaState, "State cannot be null");
    }
}

/**
 * Classe de infraestrutura para ler registros de conta de uma fonte de dados.
 * <p>
 * Simula a leitura do arquivo `ACCT-REC`. Em um cenário real, esta classe
 * conteria a lógica para ler um arquivo físico (possivelmente binário,
 * para decodificar campos `COMP-3`) e mapear os bytes para objetos `Account`.
 * <p>
 * Implementa `AutoCloseable` para ser usada em blocos try-with-resources,
 * garantindo o fechamento de recursos de forma segura, similar ao `CLOSE` do COBOL.
 */
class AccountFileReader implements Closeable {
    private final String fileName;
    private Iterator<Account> recordIterator;
    private boolean isOpen = false;

    /**
     * Construtor que especifica o nome do arquivo de entrada.
     *
     * @param fileName Nome do arquivo a ser lido (simulado).
     */
    public AccountFileReader(String fileName) {
        this.fileName = fileName;
        // Corresponde ao `OPEN INPUT ACCT-REC`.
        open();
    }

    /**
     * Simula a abertura do arquivo e a preparação dos dados para leitura.
     */
    private void open() {
        System.out.println("Abrindo arquivo de entrada (simulado): " + fileName);
        // Em um cenário real, aqui ocorreria a abertura do stream de arquivo.
        // Para este exemplo, inicializamos uma lista de dados mock.
        // A conversão de COMP-3 para BigDecimal aconteceria nesta camada.
        List<Account> mockData = List.of(
            new Account("100001", new BigDecimal("15000.00"), new BigDecimal("7540.50"), "Stark", "Tony", new Address("10880 Malibu Point", "Malibu", "California"), "Loves technology."),
            new Account("100002", new BigDecimal("10000.00"), new BigDecimal("-150.25"), "Rogers", "Steve", new Address("569 Leaman Place", "Brooklyn", "New York"), "The first Avenger."),
            new Account("100003", new BigDecimal("5000.00"), new BigDecimal("2300.00"), "Romanoff", "Natasha", new Address("Unknown", "Various", "Global"), "Expert spy."),
            new Account("100004", new BigDecimal("25000.00"), new BigDecimal("19875.99"), "Banner", "Bruce", new Address("Science Street 123", "Dayton", "Ohio"), "Always angry.")
        );
        this.recordIterator = mockData.iterator();
        this.isOpen = true;
    }

    /**
     * Verifica se existem mais registros para serem lidos.
     * Substitui a verificação da flag `LASTREC`.
     *
     * @return `true` se houver mais registros, `false` caso contrário.
     */
    public boolean hasMoreRecords() {
        if (!isOpen) {
            throw new IllegalStateException("File is not open.");
        }
        return recordIterator.hasNext();
    }

    /**
     * Lê o próximo registro de conta.
     * <p>
     * Corresponde ao parágrafo `READ-RECORD`. O tratamento de fim de arquivo (`AT END`)
     * é gerenciado pelo iterador.
     *
     * @return O próximo objeto `Account`.
     * @throws NoSuchElementException se não houver mais registros.
     */
    public Account readNextAccount() {
        if (!hasMoreRecords()) {
            throw new NoSuchElementException("End of file reached.");
        }
        return recordIterator.next();
    }

    /**
     * Fecha o recurso de leitura.
     * Corresponde ao `CLOSE ACCT-REC`.
     */
    @Override
    public void close() {
        System.out.println("Fechando arquivo de entrada (simulado): " + fileName);
        this.isOpen = false;
        // Em um cenário real, o stream do arquivo seria fechado aqui.
    }
}

/**
 * Classe de infraestrutura para escrever relatórios de contas formatados.
 * <p>
 * Simula a escrita no arquivo `PRINT-LINE`. Esta classe é responsável por
 * pegar um objeto de domínio `Account` e formatá-lo em uma string de layout fixo,
 * espelhando a estrutura de `PRINT-REC`.
 * <p>
 * A lógica `MOVE CORRESPONDING ACCT-FIELDS TO PRINT-REC` é implementada aqui,
 * no método `formatRecord`.
 * <p>
 * Implementa `AutoCloseable` para uso em blocos try-with-resources.
 */
class AccountReportWriter implements Closeable {
    private final String fileName;
    private boolean isOpen = false;

    // Formatadores para garantir a representação correta dos números.
    private final DecimalFormat moneyFormat = new DecimalFormat("0000000.00");

    /**
     * Construtor que especifica o nome do arquivo de saída.
     *
     * @param fileName Nome do arquivo a ser escrito (simulado).
     */
    public AccountReportWriter(String fileName) {
        this.fileName = fileName;
        // Corresponde ao `OPEN OUTPUT PRINT-LINE`.
        open();
    }

    /**
     * Simula a abertura do arquivo de saída.
     */
    private void open() {
        System.out.println("Abrindo arquivo de saída (simulado): " + fileName);
        // Imprime o cabeçalho do relatório para clareza.
        System.out.println("\n--- INÍCIO DO RELATÓRIO ---");
        this.isOpen = true;
    }

    /**
     * Escreve um único registro de conta no destino de saída.
     * Corresponde ao parágrafo `WRITE-RECORD`.
     *
     * @param account O objeto `Account` a ser escrito.
     */
    public void writeAccountRecord(Account account) {
        if (!isOpen) {
            throw new IllegalStateException("File is not open.");
        }
        String formattedRecord = formatRecord(account);
        // Em um cenário real, escreveríamos em um `FileWriter` ou `BufferedWriter`.
        // Aqui, imprimimos no console para simular a saída.
        System.out.println(formattedRecord);
    }

    /**
     * Formata um objeto Account em uma string de largura fixa, similar ao `PRINT-REC`.
     * Esta é a implementação Java do `MOVE CORRESPONDING`.
     *
     * @param account O objeto de domínio.
     * @return Uma string formatada.
     */
    private String formatRecord(Account account) {
        // Usa StringBuilder para eficiência na concatenação de strings.
        StringBuilder sb = new StringBuilder();

        // Formata cada campo para corresponder ao layout PIC do COBOL.
        sb.append(padRight(account.accountNumber(), 8));
        sb.append(formatBigDecimal(account.accountLimit(), 9)); // 7 inteiros + 2 decimais
        sb.append(formatBigDecimal(account.accountBalance(), 9));
        sb.append(padRight(account.lastName(), 20));
        sb.append(padRight(account.firstName(), 15));
        sb.append(padRight(account.address().streetAddress(), 25));
        sb.append(padRight(account.address().cityCounty(), 20));
        sb.append(padRight(account.address().usaState(), 15));
        sb.append(padRight("", 7)); // RESERVED PIC X(7)
        sb.append(padRight(account.comments(), 50));

        return sb.toString();
    }

    /**
     * Fecha o recurso de escrita.
     * Corresponde ao `CLOSE PRINT-LINE`.
     */
    @Override
    public void close() {
        System.out.println("--- FIM DO RELATÓRIO ---");
        System.out.println("\nFechando arquivo de saída (simulado): " + fileName);
        this.isOpen = false;
        // Em um cenário real, o stream do arquivo seria fechado e "flushed" aqui.
    }

    /**
     * Utilitário para preencher uma string à direita com espaços.
     */
    private String padRight(String s, int n) {
        return String.format("%-" + n + "s", s);
    }

    /**
     * Utilitário para formatar um BigDecimal como um número de ponto fixo sem o ponto decimal.
     */
    private String formatBigDecimal(BigDecimal value, int length) {
        // COBOL PIC 9(7)V99 tem 9 dígitos no total.
        // Multiplicamos por 100 e pegamos a parte inteira para simular a ausência do 'V'.
        BigDecimal scaledValue = value.setScale(2, RoundingMode.HALF_UP).multiply(new BigDecimal(100));
        String formatted = String.format("%0" + length + "d", scaledValue.toBigInteger());
        return formatted;
    }
}