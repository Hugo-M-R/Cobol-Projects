package com.converted.cobol.mainframe.zos.internal_sort;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Serviço de aplicação principal que orquestra a lógica do programa COBOL SORT1F.
 * <p>
 * O objetivo deste programa é ler um arquivo de clientes, ordená-lo pelo sobrenome
 * e gravar o resultado em um novo arquivo. Este serviço coordena as operações de
 * I/O e a lógica de ordenação de domínio.
 *
 * @see <a href="COBOL#SORT1F">SORT1F</a>
 * @see <a href="COBOL#2000-Process">2000-Process</a>
 */
public class Sort1fApplicationService {

    private static final String INPUT_FILE_NAME = "INFILE.DAT";
    private static final String OUTPUT_FILE_NAME = "OUTFILE.DAT";

    private final CustomerFileRepository customerRepository;
    private final CustomerSortingService customerSortingService;

    /**
     * Constrói o serviço de aplicação, inicializando suas dependências.
     * As dependências (repositório e serviço de domínio) são criadas aqui
     * para desacoplar a lógica.
     */
    public Sort1fApplicationService() {
        this.customerRepository = new CustomerFileRepository();
        this.customerSortingService = new CustomerSortingService();
    }

    /**
     * Ponto de entrada para a execução da lógica de negócio.
     * Este método corresponde ao parágrafo `0000-Mainline` do COBOL.
     */
    public void run() {
        beginJob();
        processSort();
        endJob();
    }

    /**
     * Executa a fase de inicialização do processo.
     * Corresponde ao parágrafo `1000-Begin-Job` do COBOL.
     */
    private void beginJob() {
        // COBOL: DISPLAY "1000-Begin-Job: ".
        System.out.println("1000-Begin-Job: ");
        System.out.println("Normally, I would have something to do here");
    }

    /**
     * Orquestra a operação principal de ordenação.
     * Lê os dados do arquivo de entrada, invoca o serviço de domínio para ordenar
     * e, em seguida, grava os dados ordenados no arquivo de saída.
     * <p>
     * Esta lógica encapsula a instrução `SORT` do parágrafo `2000-Process` do COBOL.
     * O tratamento de exceções simula a verificação do `SORT-RETURN`.
     */
    private void processSort() {
        try {
            // COBOL: USING INFile
            List<Customer> customers = customerRepository.readAllFromFile(INPUT_FILE_NAME);

            // COBOL: SORT SORTFile ON ASCENDING KEY SORTFile-Cust-Last-Name
            List<Customer> sortedCustomers = customerSortingService.sortCustomersByLastName(customers);

            // COBOL: GIVING OUTFile
            customerRepository.writeAllToFile(OUTPUT_FILE_NAME, sortedCustomers);

        } catch (IOException e) {
            // COBOL: IF SORT-RETURN > 0 ...
            System.err.println("*** WARNING ***");
            System.err.println("  SORT FAILED  ");
            System.err.println("Java Exception: " + e.getMessage());
        }
    }

    /**
     * Executa a fase de finalização do processo.
     * Corresponde ao parágrafo `3000-End-Job` do COBOL.
     */
    private void endJob() {
        // COBOL: DISPLAY "3000-End-Job: ".
        System.out.println("3000-End-Job: ");
        System.out.println("Normally, I would have something to do here");
    }

    /**
     * Ponto de entrada principal da aplicação Java.
     * Apenas instancia e executa o serviço de aplicação, mantendo a lógica
     * de negócio fora do método `main`.
     *
     * @param args Argumentos da linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        // Para testar, vamos criar um arquivo de entrada de exemplo.
        // Em um ambiente real, este arquivo já existiria.
        createSampleInputFile();

        new Sort1fApplicationService().run();
    }

    /**
     * Método auxiliar para criar um arquivo de entrada de exemplo para demonstração.
     */
    private static void createSampleInputFile() {
        List<String> lines = List.of(
            "00001Smith      John                NY",
            "00002Doe        Jane                CA",
            "00003Zimmerman  Robert              MN",
            "00004Abrams     Jessica             FL",
            "00005Jones      David               TX"
        );
        try {
            Files.write(Paths.get(INPUT_FILE_NAME), lines);
            System.out.println("Arquivo de entrada de exemplo '" + INPUT_FILE_NAME + "' criado.");
        } catch (IOException e) {
            System.err.println("Falha ao criar arquivo de entrada de exemplo: " + e.getMessage());
        }
    }
}

/**
 * Entidade de domínio que representa um Cliente.
 * <p>
 * Esta classe é um "record" do Java 21, que é uma forma concisa de criar classes
 * imutáveis para guardar dados. Corresponde à estrutura de dados definida no
 * copybook `CUSTOMER` do COBOL.
 *
 * @param id        O identificador do cliente. Corresponde a `Cust-Id`.
 * @param lastName  O sobrenome do cliente. Corresponde a `Cust-Last-Name`.
 * @param firstName O primeiro nome do cliente. Corresponde a `Cust-First-Name`.
 * @param state     O estado de residência do cliente. Corresponde a `Cust-State`.
 *
 * @see <a href="COBOL#CUSTOMER-COPYBOOK">CUSTOMER COPYBOOK</a>
 */
record Customer(long id, String lastName, String firstName, String state) {
    /**
     * Formata o objeto Customer em uma string de largura fixa para gravação em arquivo.
     * O formato simula o layout do registro COBOL.
     *
     * @return Uma string formatada representando o registro do cliente.
     */
    public String toFixedWidthString() {
        return String.format("%05d%-20s%-20s%-2s",
            id,
            padRight(lastName, 20),
            padRight(firstName, 20),
            padRight(state, 2)
        );
    }

    /**
     * Cria uma instância de Customer a partir de uma linha de texto de largura fixa.
     *
     * @param line A linha do arquivo a ser parseada.
     * @return Uma nova instância de Customer.
     * @throws IllegalArgumentException se a linha for muito curta.
     */
    public static Customer fromFixedWidthString(String line) {
        if (line.length() < 47) {
            throw new IllegalArgumentException("A linha do registro é muito curta para ser parseada: " + line.length());
        }
        long id = Long.parseLong(line.substring(0, 5).trim());
        String lastName = line.substring(5, 25).trim();
        String firstName = line.substring(25, 45).trim();
        String state = line.substring(45, 47).trim();
        return new Customer(id, lastName, firstName, state);
    }

    private static String padRight(String s, int n) {
        return String.format("%-" + n + "s", s);
    }
}

/**
 * Serviço de domínio responsável por encapsular as regras de negócio de ordenação de clientes.
 * <p>
 * A responsabilidade desta classe é puramente a lógica de ordenação,
 * sem se preocupar com a origem (banco de dados, arquivo) ou destino dos dados.
 */
class CustomerSortingService {

    /**
     * Ordena uma lista de clientes pelo sobrenome em ordem ascendente.
     * <p>
     * Corresponde à cláusula `ON ASCENDING KEY SORTFile-Cust-Last-Name` da instrução `SORT` do COBOL.
     *
     * @param customers A lista de clientes a ser ordenada.
     * @return Uma nova lista contendo os clientes ordenados.
     */
    public List<Customer> sortCustomersByLastName(List<Customer> customers) {
        return customers.stream()
            .sorted(Comparator.comparing(Customer::lastName))
            .collect(Collectors.toList());
    }
}

/**
 * Repositório que lida com a persistência de entidades Customer em arquivos de texto.
 * <p>
 * Esta classe isola toda a lógica de I/O (leitura e escrita de arquivos),
 * permitindo que o resto da aplicação trabalhe com objetos de domínio sem
 * conhecer os detalhes de armazenamento.
 * Corresponde às cláusulas `SELECT` e às operações de I/O implícitas no `SORT`.
 *
 * @see <a href="COBOL#FILE-CONTROL">FILE-CONTROL</a>
 */
class CustomerFileRepository {

    /**
     * Lê todos os registros de um arquivo e os converte em uma lista de objetos Customer.
     *
     * @param fileName O caminho para o arquivo de entrada.
     * @return Uma lista de entidades Customer.
     * @throws IOException Se ocorrer um erro durante a leitura do arquivo.
     */
    public List<Customer> readAllFromFile(String fileName) throws IOException {
        Path path = Paths.get(fileName);
        try (BufferedReader reader = Files.newBufferedReader(path)) {
            return reader.lines()
                .map(Customer::fromFixedWidthString)
                .collect(Collectors.toList());
        }
    }

    /**
     * Grava uma lista de objetos Customer em um arquivo, formatando cada um
     * como uma string de largura fixa.
     *
     * @param fileName  O caminho para o arquivo de saída.
     * @param customers A lista de clientes a ser gravada.
     * @throws IOException Se ocorrer um erro durante a escrita do arquivo.
     */
    public void writeAllToFile(String fileName, List<Customer> customers) throws IOException {
        Path path = Paths.get(fileName);
        try (BufferedWriter writer = Files.newBufferedWriter(path)) {
            for (Customer customer : customers) {
                writer.write(customer.toFixedWidthString());
                writer.newLine();
            }
        }
    }
}