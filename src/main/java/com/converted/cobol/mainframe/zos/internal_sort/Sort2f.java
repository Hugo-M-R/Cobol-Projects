package com.converted.cobol.mainframe.zos.internal_sort;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Serviço de aplicação principal que orquestra a lógica do programa COBOL SORT2F.
 * <p>
 * O fluxo de negócio é:
 * 1. Ler todos os registros de clientes de um arquivo de entrada.
 * 2. Filtrar os registros, removendo clientes dos estados "Illinois" e "New York".
 * 3. Ordenar os registros filtrados em ordem ascendente pela cidade do cliente.
 * 4. Escrever os registros ordenados em um arquivo de saída.
 * <p>
 * Este fluxo simula o comportamento do COBOL `SORT` com `INPUT PROCEDURE` e `GIVING`.
 *
 * @see #run() para a orquestração principal, análoga a `0000-Mainline`.
 */
public class Sort2fApplicationService {

    private static final String INPUT_FILE_PATH = "INFILE.DAT";
    private static final String OUTPUT_FILE_PATH = "OUTFILE.DAT";

    private final CustomerFileHandler fileHandler;
    private final CustomerProcessingService processingService;

    /**
     * Construtor que inicializa os serviços dependentes.
     */
    public Sort2fApplicationService() {
        this.fileHandler = new CustomerFileHandler();
        this.processingService = new CustomerProcessingService();
    }

    /**
     * Ponto de entrada principal da aplicação.
     * Apenas instancia e executa o serviço de aplicação.
     *
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        new Sort2fApplicationService().run();
    }

    /**
     * Orquestra a execução do processo, espelhando a `PROCEDURE DIVISION` do COBOL.
     * Corresponde ao parágrafo `0000-Mainline`.
     */
    public void run() {
        // Corresponde a 1000-Begin-Job
        System.out.println("1000-Begin-Job: Iniciando o processo de conversão do SORT2F.");

        try {
            // Corresponde a 2000-Process
            // O bloco inteiro simula o comando SORT com INPUT PROCEDURE e GIVING.

            // 1. Leitura do arquivo de entrada (parte da INPUT PROCEDURE)
            System.out.println("Lendo clientes de " + INPUT_FILE_PATH);
            List<Customer> allCustomers = fileHandler.readAllCustomers(INPUT_FILE_PATH);
            System.out.println("Lidos " + allCustomers.size() + " registros do arquivo de entrada.");

            // 2. Filtragem dos registros (lógica da INPUT PROCEDURE 2100/2110)
            // A INPUT PROCEDURE seleciona quais registros serão "RELEASEd" para a fase de ordenação.
            System.out.println("Filtrando clientes (excluindo Illinois e New York).");
            List<Customer> filteredCustomers = processingService.filterCustomers(allCustomers);
            System.out.println(filteredCustomers.size() + " registros restantes após a filtragem.");

            // 3. Ordenação dos registros filtrados (lógica do SORT ON ASCENDING KEY)
            System.out.println("Ordenando clientes por cidade.");
            List<Customer> sortedCustomers = processingService.sortCustomersByCity(filteredCustomers);

            // 4. Escrita no arquivo de saída (lógica da cláusula GIVING)
            System.out.println("Escrevendo clientes ordenados em " + OUTPUT_FILE_PATH);
            fileHandler.writeAllCustomers(OUTPUT_FILE_PATH, sortedCustomers);
            System.out.println("Escritos " + sortedCustomers.size() + " registros no arquivo de saída.");

        } catch (IOException e) {
            // Corresponde à verificação de FILE STATUS e SORT-RETURN > 0
            System.err.println("*** ERRO ***: Ocorreu um erro durante o processamento do arquivo.");
            System.err.println("Detalhes do erro: " + e.getMessage());
            // No COBOL, isso resultaria em um GOBACK. Em Java, encerramos o método.
            return;
        }

        // Corresponde a 3000-End-Job
        System.out.println("3000-End-Job: Processo concluído com sucesso.");
    }
}

/**
 * Value Object (ou Entidade leve) que representa um registro de cliente.
 * Corresponde à estrutura do registro `CUSTOMER` definida nos `FD` e `SD` do COBOL.
 * Usar um `record` Java 21 é ideal para dados imutáveis.
 * <p>
 * Para que este programa funcione, crie um arquivo `INFILE.DAT` com dados de formato fixo, por exemplo:
 * <pre>
 * C0001John Smith            Chicago         Illinois
 * C0002Jane Doe              Los Angeles     California
 * C0003Peter Jones           New York        New York
 * C0004Mary Williams         Miami           Florida
 * C0005David Brown           Austin          Texas
 * </pre>
 * O layout esperado é: ID(5), Nome(30), Cidade(20), Estado(15).
 *
 * @param id    ID do cliente (5 caracteres).
 * @param name  Nome do cliente (30 caracteres).
 * @param city  Cidade do cliente (20 caracteres).
 * @param state Estado do cliente (15 caracteres).
 */
record Customer(String id, String name, String city, String state) {
}

/**
 * Serviço de Domínio responsável por encapsular as regras de negócio relacionadas a clientes.
 */
class CustomerProcessingService {

    private static final Set<String> EXCLUDED_STATES = Set.of("Illinois", "New York");

    /**
     * Filtra uma lista de clientes, retornando apenas aqueles que não pertencem aos estados excluídos.
     * Esta lógica é extraída do parágrafo `2110-Process-INFile-Record` do COBOL.
     *
     * @param customers A lista completa de clientes.
     * @return Uma nova lista contendo apenas os clientes elegíveis para ordenação.
     */
    public List<Customer> filterCustomers(List<Customer> customers) {
        return customers.stream()
                .filter(customer -> !EXCLUDED_STATES.contains(customer.state()))
                .collect(Collectors.toList());
    }

    /**
     * Ordena uma lista de clientes pelo nome da cidade em ordem ascendente.
     * Esta lógica corresponde à cláusula `ON ASCENDING KEY SORTFILE-Cust-City` do COBOL.
     *
     * @param customers A lista de clientes a ser ordenada.
     * @return Uma nova lista de clientes ordenada por cidade.
     */
    public List<Customer> sortCustomersByCity(List<Customer> customers) {
        // Em Java, é mais eficiente ordenar a lista existente se ela não for mais necessária em sua ordem original.
        // No entanto, retornar uma nova stream ordenada é mais funcional e seguro.
        return customers.stream()
                .sorted(Comparator.comparing(Customer::city))
                .collect(Collectors.toList());
    }
}

/**
 * Classe de infraestrutura responsável por toda a interação com o sistema de arquivos.
 * Encapsula as operações de leitura (READ) e escrita (implícita no GIVING) dos arquivos de clientes.
 * Corresponde às seções `FILE-CONTROL` e `FILE SECTION`, e aos verbos `OPEN`, `READ`, `CLOSE`.
 */
class CustomerFileHandler {

    // Layout do registro de cliente em formato fixo.
    private static final int ID_LEN = 5;
    private static final int NAME_LEN = 30;
    private static final int CITY_LEN = 20;
    private static final int STATE_LEN = 15;

    private static final int NAME_START = ID_LEN;
    private static final int CITY_START = NAME_START + NAME_LEN;
    private static final int STATE_START = CITY_START + CITY_LEN;
    private static final int TOTAL_LEN = STATE_START + STATE_LEN;

    /**
     * Lê todos os registros do arquivo de entrada e os converte em uma lista de objetos {@link Customer}.
     * Corresponde ao loop de `READ INFile` no parágrafo `5000-Read-INFile`.
     *
     * @param filePath O caminho para o arquivo de entrada.
     * @return Uma lista de objetos Customer.
     * @throws IOException Se ocorrer um erro de I/O durante a leitura do arquivo.
     */
    public List<Customer> readAllCustomers(String filePath) throws IOException {
        List<Customer> customers = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(Paths.get(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                customers.add(parseCustomerFromLine(line));
            }
        }
        return customers;
    }

    /**
     * Escreve uma lista de objetos {@link Customer} em um arquivo de saída, formatando cada um como uma linha de texto.
     * Corresponde à operação da cláusula `GIVING OUTFILE` do comando `SORT`.
     *
     * @param filePath  O caminho para o arquivo de saída.
     * @param customers A lista de clientes a ser escrita.
     * @throws IOException Se ocorrer um erro de I/O durante a escrita do arquivo.
     */
    public void writeAllCustomers(String filePath, List<Customer> customers) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(Paths.get(filePath))) {
            for (Customer customer : customers) {
                writer.write(formatCustomerToLine(customer));
                writer.newLine();
            }
        }
    }

    /**
     * Converte uma linha de texto de formato fixo em um objeto {@link Customer}.
     *
     * @param line A linha de texto do arquivo.
     * @return Um objeto Customer.
     */
    private Customer parseCustomerFromLine(String line) {
        // Garante que a linha tenha o comprimento mínimo para evitar StringIndexOutOfBoundsException
        String paddedLine = String.format("%-" + TOTAL_LEN + "s", line);

        String id = paddedLine.substring(0, NAME_START).trim();
        String name = paddedLine.substring(NAME_START, CITY_START).trim();
        String city = paddedLine.substring(CITY_START, STATE_START).trim();
        String state = paddedLine.substring(STATE_START, TOTAL_LEN).trim();

        return new Customer(id, name, city, state);
    }

    /**
     * Formata um objeto {@link Customer} em uma string de formato fixo para escrita no arquivo.
     *
     * @param customer O objeto Customer.
     * @return Uma string formatada.
     */
    private String formatCustomerToLine(Customer customer) {
        return String.format("%-" + ID_LEN + "s" +
                             "%-" + NAME_LEN + "s" +
                             "%-" + CITY_LEN + "s" +
                             "%-" + STATE_LEN + "s",
                customer.id(),
                customer.name(),
                customer.city(),
                customer.state());
    }
}