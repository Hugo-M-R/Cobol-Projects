package com.converted.cobol.mainframe.zos.internal_sort;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Serviço de aplicação principal que orquestra o processo de ordenação de clientes,
 * replicando a funcionalidade do programa COBOL SORT1F.
 * <p>
 * Este serviço coordena a leitura de dados de clientes de um arquivo de entrada,
 * a ordenação desses dados e a escrita do resultado em um arquivo de saída.
 *
 * @see <a href="https://github.com/dastagg/COBOL-Examples/blob/master/SORT/SORT1F.cbl">SORT1F.cbl</a>
 */
public class Sort1fApplicationService {

    // Corresponds to INFILE and OUTFILE in the COBOL program.
    // In a real application, these would be read from a configuration file.
    private static final String INPUT_FILE_PATH = "INFILE.txt";
    private static final String OUTPUT_FILE_PATH = "OUTFILE.txt";

    private final CustomerRepository customerRepository;
    private final CustomerSortService customerSortService;

    /**
     * Constrói o serviço de aplicação com suas dependências.
     */
    public Sort1fApplicationService() {
        this.customerRepository = new CustomerFileRepository();
        this.customerSortService = new CustomerSortService();
    }

    /**
     * Ponto de entrada principal para a execução do programa.
     * <p>
     * Para executar este programa, crie um arquivo chamado `INFILE.txt` no mesmo
     * diretório com o seguinte conteúdo de exemplo (cada linha deve ter 80 caracteres):
     * <pre>
     * 00002Zoe      Washington          The second customer record.            
     * 00003Charlie  Brown               The third customer record.             
     * 00001Adam     Smith               The first customer record.             
     * </pre>
     * Após a execução, um arquivo `OUTFILE.txt` será criado com o conteúdo ordenado.
     *
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        new Sort1fApplicationService().run();
    }

    /**
     * Orquestra o fluxo principal do programa, correspondendo a `0000-Mainline` em COBOL.
     */
    public void run() {
        try {
            beginJob();
            processSort();
            endJob();
        } catch (Exception e) {
            // This block corresponds to the `IF SORT-RETURN > 0` check in COBOL.
            // Any failure in reading, processing, or writing will be caught here.
            System.err.println("*** WARNING ***");
            System.err.println("  SORT FAILED  ");
            System.err.println("Error details: " + e.getMessage());
        }
    }

    /**
     * Executa as tarefas de inicialização do job.
     * Corresponde ao parágrafo `1000-Begin-Job`.
     */
    private void beginJob() {
        System.out.println("1000-Begin-Job: ");
        System.out.println("Normally, I would have something to do here");
    }

    /**
     * Executa o processo principal de ordenação.
     * Corresponde ao parágrafo `2000-Process` e ao comando `SORT`.
     * <p>
     * O comando `SORT ... USING INFile GIVING OUTFile` é decomposto em três etapas explícitas:
     * 1. Ler todos os registros do arquivo de entrada (`USING INFile`).
     * 2. Ordenar os registros em memória (`ON ASCENDING KEY`).
     * 3. Escrever os registros ordenados no arquivo de saída (`GIVING OUTFile`).
     *
     * @throws IOException se ocorrer um erro de I/O durante a leitura ou escrita.
     */
    private void processSort() throws IOException {
        System.out.println("2000-Process: Reading, sorting, and writing customer data...");

        // 1. USING INFile: Read all customers from the input file.
        List<Customer> customers = customerRepository.findAll(INPUT_FILE_PATH);

        // 2. ON ASCENDING KEY SORTFile-Cust-Last-Name: Sort the list of customers.
        List<Customer> sortedCustomers = customerSortService.sortByLastName(customers);

        // 3. GIVING OUTFile: Write the sorted customers to the output file.
        customerRepository.saveAll(OUTPUT_FILE_PATH, sortedCustomers);

        System.out.println("Process completed successfully.");
    }

    /**
     * Executa as tarefas de finalização do job.
     * Corresponde ao parágrafo `3000-End-Job`.
     */
    private void endJob() {
        System.out.println("3000-End-Job: ");
        System.out.println("Normally, I would have something to do here");
    }
}

/**
 * Entidade de domínio que representa um Cliente.
 * Corresponde à estrutura de registro definida no copybook `CUSTOMER`.
 * Esta classe é imutável para garantir a integridade dos dados.
 */
final class Customer {
    private final int id;
    private final String firstName;
    private final String lastName;
    private final String otherData;

    // Constants for fixed-width format, based on a typical 80-byte record.
    private static final int ID_LEN = 5;
    private static final int FIRST_NAME_LEN = 20;
    private static final int LAST_NAME_LEN = 20;
    private static final int OTHER_DATA_LEN = 35;

    public Customer(int id, String firstName, String lastName, String otherData) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.otherData = otherData;
    }

    public int getId() {
        return id;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getOtherData() {
        return otherData;
    }

    /**
     * Cria uma instância de Customer a partir de uma string de formato fixo.
     *
     * @param line A linha de 80 caracteres do arquivo de dados.
     * @return Uma nova instância de Customer.
     */
    public static Customer fromFixedWidthString(String line) {
        int offset = 0;

        String idStr = line.substring(offset, offset + ID_LEN).trim();
        offset += ID_LEN;

        String firstName = line.substring(offset, offset + FIRST_NAME_LEN).trim();
        offset += FIRST_NAME_LEN;

        String lastName = line.substring(offset, offset + LAST_NAME_LEN).trim();
        offset += LAST_NAME_LEN;

        String otherData = line.substring(offset, offset + OTHER_DATA_LEN).trim();

        return new Customer(Integer.parseInt(idStr), firstName, lastName, otherData);
    }

    /**
     * Converte o objeto Customer para uma string de formato fixo para escrita em arquivo.
     *
     * @return Uma string de 80 caracteres representando o cliente.
     */
    public String toFixedWidthString() {
        return String.format("%0" + ID_LEN + "d%-"+ FIRST_NAME_LEN + "s%-"+ LAST_NAME_LEN + "s%-"+ OTHER_DATA_LEN + "s",
                id,
                firstName,
                lastName,
                otherData
        );
    }

    @Override
    public String toString() {
        return "Customer{" +
                "id=" + id +
                ", firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                '}';
    }
}

/**
 * Serviço de domínio responsável por encapsular a lógica de negócio de ordenação de clientes.
 */
class CustomerSortService {

    /**
     * Ordena uma lista de clientes pelo sobrenome em ordem ascendente.
     * Corresponde à cláusula `ON ASCENDING KEY SORTFile-Cust-Last-Name`.
     *
     * @param customers A lista de clientes a ser ordenada.
     * @return Uma nova lista contendo os clientes ordenados.
     */
    public List<Customer> sortByLastName(List<Customer> customers) {
        return customers.stream()
                .sorted(Comparator.comparing(Customer::getLastName))
                .collect(Collectors.toList());
    }
}

/**
 * Interface que define o contrato para persistência de dados de Clientes.
 * Abstrai a fonte de dados (neste caso, arquivos de texto).
 */
interface CustomerRepository {
    /**
     * Lê todos os clientes de uma fonte de dados.
     *
     * @param sourcePath O caminho para a fonte de dados.
     * @return Uma lista de todos os clientes encontrados.
     * @throws IOException Se ocorrer um erro de leitura.
     */
    List<Customer> findAll(String sourcePath) throws IOException;

    /**
     * Salva uma lista de clientes em uma fonte de dados.
     *
     * @param destinationPath O caminho para o destino dos dados.
     * @param customers       A lista de clientes a ser salva.
     * @throws IOException Se ocorrer um erro de escrita.
     */
    void saveAll(String destinationPath, List<Customer> customers) throws IOException;
}

/**
 * Implementação do repositório de clientes que lida com arquivos de texto de formato fixo.
 * Esta classe isola toda a lógica de I/O de arquivos.
 */
class CustomerFileRepository implements CustomerRepository {

    /**
     * {@inheritDoc}
     * Lê um arquivo de texto linha por linha e converte cada linha em um objeto Customer.
     */
    @Override
    public List<Customer> findAll(String sourcePath) throws IOException {
        Path path = Paths.get(sourcePath);
        try (var lines = Files.lines(path, StandardCharsets.UTF_8)) {
            return lines
                    .map(Customer::fromFixedWidthString)
                    .collect(Collectors.toList());
        }
    }

    /**
     * {@inheritDoc}
     * Converte uma lista de objetos Customer em strings de formato fixo e as escreve em um arquivo.
     */
    @Override
    public void saveAll(String destinationPath, List<Customer> customers) throws IOException {
        Path path = Paths.get(destinationPath);
        List<String> lines = customers.stream()
                .map(Customer::toFixedWidthString)
                .collect(Collectors.toList());
        Files.write(path, lines, StandardCharsets.UTF_8);
    }
}