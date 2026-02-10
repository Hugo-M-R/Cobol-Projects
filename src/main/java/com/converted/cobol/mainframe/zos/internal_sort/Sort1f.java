package com.converted.cobol.mainframe.zos.internal_sort;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Serviço de aplicação principal que orquestra a lógica do programa COBOL SORT1F.
 * <p>
 * O objetivo deste serviço é ler um arquivo de clientes, ordená-lo pelo sobrenome
 * e escrever o resultado em um novo arquivo. Ele coordena as interações entre
 * o repositório de arquivos e o serviço de domínio de ordenação.
 * <p>
 * Corresponde ao parágrafo 0000-Mainline do COBOL.
 */
public class Sort1fApplicationService {

    private final CustomerFileRepository customerRepository;
    private final CustomerSortingService customerSortingService;

    /**
     * Constrói o serviço de aplicação, inicializando suas dependências.
     * Os nomes dos arquivos de entrada e saída são definidos aqui.
     */
    public Sort1fApplicationService() {
        // Nomes dos arquivos mapeados da seção FILE-CONTROL do COBOL.
        this.customerRepository = new CustomerFileRepository("INFILE.txt", "OUTFILE.txt");
        this.customerSortingService = new CustomerSortingService();
    }

    /**
     * Ponto de entrada para a execução da lógica de negócio.
     * Este método executa o fluxo principal: iniciar, processar e finalizar.
     */
    public void run() {
        beginJob();
        process();
        endJob();
    }

    /**
     * Simula o parágrafo 1000-Begin-Job.
     * Exibe mensagens iniciais. No COBOL original, a abertura e fechamento
     * de arquivos para SORT USING/GIVING é implícita.
     */
    private void beginJob() {
        System.out.println("1000-Begin-Job: ");
        System.out.println("Normally, I would have something to do here");
    }

    /**
     * Orquestra o processo principal de ordenação.
     * Corresponde ao parágrafo 2000-Process.
     * <p>
     * A lógica do `SORT SORTFile ON ASCENDING KEY ... USING INFile GIVING OUTFile`
     * é implementada aqui através da colaboração entre o repositório e o serviço de domínio.
     */
    private void process() {
        try {
            // USING INFile: Lê todos os registros do arquivo de entrada.
            List<Customer> customers = customerRepository.readAllCustomers();

            // ON ASCENDING KEY SORTFile-Cust-Last-Name: Ordena a lista de clientes.
            List<Customer> sortedCustomers = customerSortingService.sortCustomersByLastName(customers);

            // GIVING OUTFile: Escreve os registros ordenados no arquivo de saída.
            customerRepository.writeAllCustomers(sortedCustomers);

            // Simula a verificação de SORT-RETURN = 0 (sucesso).
            System.out.println("Sort process completed successfully.");

        } catch (IOException e) {
            // Simula a verificação de SORT-RETURN > 0 (falha).
            System.err.println("*** WARNING ***");
            System.err.println("  SORT FAILED  ");
            System.err.println("I/O Error: " + e.getMessage());
        }
    }

    /**
     * Simula o parágrafo 3000-End-Job.
     * Exibe mensagens finais.
     */
    private void endJob() {
        System.out.println("3000-End-Job: ");
        System.out.println("Normally, I would have something to do here");
    }

    /**
     * Método principal da aplicação. Apenas instancia e executa o serviço de aplicação.
     *
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        new Sort1fApplicationService().run();
    }
}

/**
 * Entidade de domínio que representa um cliente.
 * <p>
 * Esta classe é um `record` Java, que é imutável e ideal para representar
 * estruturas de dados como as definidas em copybooks COBOL.
 * A estrutura de dados foi inferida a partir do nome da chave de ordenação
 * `SORTFile-Cust-Last-Name` e do `COPY CUSTOMER`.
 * <p>
 * Implementa `Comparable` para permitir a ordenação natural baseada no sobrenome,
 * espelhando a cláusula `ON ASCENDING KEY`.
 *
 * @param customerId      ID do cliente (PIC 9(5)).
 * @param firstName       Primeiro nome (PIC X(15)).
 * @param lastName        Sobrenome (PIC X(15)).
 * @param accountBalance  Saldo da conta (PIC S9(7)V99).
 */
record Customer(
    int customerId,
    String firstName,
    String lastName,
    BigDecimal accountBalance
) implements Comparable<Customer> {

    // Definição dos tamanhos dos campos para o formato de arquivo de largura fixa.
    private static final int ID_LEN = 5;
    private static final int FNAME_LEN = 15;
    private static final int LNAME_LEN = 15;
    private static final int BALANCE_LEN = 10; // 7 inteiros + 2 decimais + sinal

    /**
     * Compara dois clientes com base no sobrenome, em ordem ascendente.
     * Esta é a implementação da chave de ordenação do COBOL.
     *
     * @param other O outro objeto Customer a ser comparado.
     * @return um valor negativo, zero ou positivo se este objeto for menor,
     *         igual ou maior que o objeto especificado.
     */
    @Override
    public int compareTo(Customer other) {
        return this.lastName.compareTo(other.lastName);
    }

    /**
     * Converte uma linha de texto de largura fixa em um objeto Customer.
     *
     * @param line A linha do arquivo de entrada.
     * @return Uma nova instância de Customer.
     * @throws IllegalArgumentException se a linha for mal formatada.
     */
    public static Customer parse(String line) {
        int offset = 0;
        try {
            int id = Integer.parseInt(line.substring(offset, offset + ID_LEN).trim());
            offset += ID_LEN;

            String fname = line.substring(offset, offset + FNAME_LEN).trim();
            offset += FNAME_LEN;

            String lname = line.substring(offset, offset + LNAME_LEN).trim();
            offset += LNAME_LEN;

            String balanceStr = line.substring(offset, offset + BALANCE_LEN).trim();
            BigDecimal balance = new BigDecimal(balanceStr);

            return new Customer(id, fname, lname, balance);
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid record format: " + line, e);
        }
    }

    /**
     * Formata o objeto Customer em uma string de largura fixa para escrita no arquivo.
     *
     * @return A representação em string formatada do registro.
     */
    public String toFixedFormatString() {
        // Formata o ID com zeros à esquerda.
        String idPart = String.format("%0" + ID_LEN + "d", customerId);
        // Formata os nomes com espaços à direita.
        String fnamePart = String.format("%-" + FNAME_LEN + "s", firstName);
        String lnamePart = String.format("%-" + LNAME_LEN + "s", lastName);
        // Formata o saldo com espaços à esquerda e duas casas decimais.
        String balancePart = String.format("%" + BALANCE_LEN + ".2f", accountBalance);

        return idPart + fnamePart + lnamePart + balancePart;
    }
}

/**
 * Serviço de domínio responsável pela lógica de ordenação de clientes.
 * <p>
 * Encapsula a regra de negócio de como os clientes devem ser ordenados,
 * mantendo o serviço de aplicação focado na orquestração do fluxo.
 */
class CustomerSortingService {

    /**
     * Ordena uma lista de clientes pelo sobrenome em ordem ascendente.
     * <p>
     * A lógica de comparação está na própria classe `Customer` (que implementa `Comparable`),
     * tornando este serviço um simples orquestrador da funcionalidade de ordenação do Java.
     *
     * @param customers A lista de clientes a ser ordenada.
     * @return Uma nova lista contendo os clientes ordenados.
     */
    public List<Customer> sortCustomersByLastName(List<Customer> customers) {
        return customers.stream()
            .sorted() // Usa a ordenação natural definida em Customer.compareTo()
            .collect(Collectors.toList());
    }

    /**
     * Alternativa que usa um Comparator explícito, útil se múltiplas
     * ordens fossem necessárias.
     *
     * @param customers A lista de clientes a ser ordenada.
     * @return Uma nova lista contendo os clientes ordenados.
     */
    public List<Customer> sortWithExplicitComparator(List<Customer> customers) {
        return customers.stream()
            .sorted(Comparator.comparing(Customer::lastName))
            .collect(Collectors.toList());
    }
}

/**
 * Repositório responsável pelo acesso aos dados dos clientes em arquivos.
 * <p>
 * Esta classe abstrai os detalhes de I/O (leitura e escrita de arquivos),
 * permitindo que o resto da aplicação trabalhe com objetos `Customer` sem
 * se preocupar com o formato ou localização dos dados.
 * <p>
 * Corresponde às cláusulas `SELECT INFile` e `SELECT OUTFile` e às operações
 * de I/O implícitas no comando `SORT`.
 */
class CustomerFileRepository {

    private final Path inputFile;
    private final Path outputFile;

    /**
     * Constrói o repositório com os caminhos para os arquivos de entrada e saída.
     *
     * @param inputFileName  Nome do arquivo de entrada (ex: "INFILE.txt").
     * @param outputFileName Nome do arquivo de saída (ex: "OUTFILE.txt").
     */
    public CustomerFileRepository(String inputFileName, String outputFileName) {
        this.inputFile = Paths.get(inputFileName);
        this.outputFile = Paths.get(outputFileName);
    }

    /**
     * Lê todos os registros do arquivo de entrada e os converte em uma lista de objetos Customer.
     * <p>
     * Para que este método funcione, crie um arquivo chamado `INFILE.txt` no mesmo
     * diretório da aplicação com o seguinte formato de largura fixa por linha:
     * <pre>
     * ID(5) NOME(15) SOBRENOME(15) SALDO(10 com 2 decimais)
     * Exemplo:
     * 00001John          Smith               1500.75
     * 00002Jane          Doe                  -50.00
     * 00003Peter         Jones              12345.00
     * 00004Susan         Abrams              -12.34
     * </pre>
     *
     * @return Uma lista de objetos Customer.
     * @throws IOException se ocorrer um erro durante a leitura do arquivo.
     */
    public List<Customer> readAllCustomers() throws IOException {
        System.out.println("Reading from file: " + inputFile.toAbsolutePath());
        if (!Files.exists(inputFile)) {
            throw new IOException("Input file not found: " + inputFile.toAbsolutePath() +
                ". Please create it with sample data.");
        }
        try (BufferedReader reader = Files.newBufferedReader(inputFile)) {
            return reader.lines()
                .map(Customer::parse)
                .collect(Collectors.toCollection(ArrayList::new));
        }
    }

    /**
     * Escreve uma lista de objetos Customer no arquivo de saída, usando o formato de largura fixa.
     *
     * @param customers A lista de clientes a ser escrita.
     * @throws IOException se ocorrer um erro durante a escrita do arquivo.
     */
    public void writeAllCustomers(List<Customer> customers) throws IOException {
        System.out.println("Writing to file: " + outputFile.toAbsolutePath());
        try (BufferedWriter writer = Files.newBufferedWriter(outputFile)) {
            for (Customer customer : customers) {
                writer.write(customer.toFixedFormatString());
                writer.newLine();
            }
        }
    }
}