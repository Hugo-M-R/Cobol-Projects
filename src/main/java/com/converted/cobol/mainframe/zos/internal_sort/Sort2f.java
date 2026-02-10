package com.converted.cobol.mainframe.zos.internal_sort;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Serviço de aplicação principal que orquestra a conversão do programa COBOL SORT2F.
 * <p>
 * Este serviço emula o fluxo principal do COBOL (0000-Mainline),
 * coordenando a leitura, processamento (filtragem e ordenação) e escrita dos dados de clientes.
 */
public class Sort2fApplicationService {

    private static final String INPUT_FILE_NAME = "INFILE.dat";
    private static final String OUTPUT_FILE_NAME = "OUTFILE.dat";

    private final CustomerFileHandler customerFileHandler;
    private final CustomerProcessingService customerProcessingService;

    /**
     * Construtor que inicializa os serviços dependentes.
     */
    public Sort2fApplicationService() {
        this.customerFileHandler = new CustomerFileHandler();
        this.customerProcessingService = new CustomerProcessingService();
    }

    /**
     * Ponto de entrada da aplicação. Instancia e executa o serviço de aplicação.
     *
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        new Sort2fApplicationService().run();
    }

    /**
     * Executa o fluxo de negócio principal, análogo à PROCEDURE DIVISION do COBOL.
     */
    public void run() {
        // Corresponde a 1000-Begin-Job
        System.out.println("1000-Begin-Job: Iniciando processo de ordenação de clientes.");
        prepareInputFile();

        try {
            // Corresponde a OPEN INPUT INFile e ao loop de leitura em 2100-Input-Procedure
            List<Customer> allCustomers = customerFileHandler.readCustomersFromFile(INPUT_FILE_NAME);
            System.out.println("Lidos " + allCustomers.size() + " registros do arquivo de entrada.");

            // Corresponde a SORT... INPUT PROCEDURE 2100-Input-Procedure... GIVING OUTFILE
            // A lógica de filtragem (2110) e ordenação (ON ASCENDING KEY) está encapsulada no serviço.
            List<Customer> processedCustomers = customerProcessingService.filterAndSortCustomers(allCustomers);
            System.out.println("Processados " + processedCustomers.size() + " registros após filtragem.");

            // A cláusula GIVING é implementada pela escrita explícita no arquivo de saída.
            customerFileHandler.writeCustomersToFile(OUTPUT_FILE_NAME, processedCustomers);
            System.out.println("Escritos " + processedCustomers.size() + " registros no arquivo de saída.");

        } catch (IOException e) {
            // Corresponde à verificação de FILE STATUS e exibição de erro.
            System.err.println("** ERRO **: Falha durante o processamento de arquivos.");
            System.err.println("Detalhes: " + e.getMessage());
            // Emulando o GOBACK em caso de erro.
            System.exit(1);
        }

        // Corresponde a 3000-End-Job
        System.out.println("3000-End-Job: Processo finalizado com sucesso.");
    }

    /**
     * Cria um arquivo de entrada de exemplo se ele não existir, para permitir a execução imediata.
     */
    private void prepareInputFile() {
        Path path = Paths.get(INPUT_FILE_NAME);
        if (Files.notExists(path)) {
            System.out.println("Arquivo de entrada '" + INPUT_FILE_NAME + "' não encontrado. Criando um arquivo de exemplo.");
            try {
                List<String> lines = List.of(
                    "00001John Doe             Illinois  Chicago             ",
                    "00002Jane Smith           CaliforniaLos Angeles         ",
                    "00003Peter Jones          New York  New York City       ",
                    "00004Sue Miller           Texas     Houston             ",
                    "00005Alice Brown          Florida   Miami               ",
                    "00006Bob White            Illinois  Springfield         ",
                    "00007Charlie Green        Texas     Austin              "
                );
                Files.write(path, lines);
            } catch (IOException e) {
                System.err.println("Falha ao criar arquivo de entrada de exemplo: " + e.getMessage());
                System.exit(1);
            }
        }
    }
}

/**
 * Entidade de domínio que representa um cliente.
 * Implementado como um 'record' Java 21 para imutabilidade e concisão.
 * <p>
 * Corresponde à estrutura de registro definida no copybook 'CUSTOMER'.
 */
record Customer(String id, String name, String state, String city) {

    private static final int ID_LEN = 5;
    private static final int NAME_LEN = 20;
    private static final int STATE_LEN = 10;
    private static final int CITY_LEN = 20;

    /**
     * Cria um objeto Customer a partir de uma linha de texto de largura fixa.
     *
     * @param line A linha do arquivo de entrada.
     * @return Uma nova instância de Customer.
     */
    public static Customer parse(String line) {
        int offset = 0;
        String id = line.substring(offset, offset += ID_LEN).trim();
        String name = line.substring(offset, offset += NAME_LEN).trim();
        String state = line.substring(offset, offset += STATE_LEN).trim();
        String city = line.substring(offset, offset += CITY_LEN).trim();
        return new Customer(id, name, state, city);
    }

    /**
     * Converte o objeto Customer de volta para uma string de largura fixa para escrita em arquivo.
     *
     * @return A representação do registro em formato de largura fixa.
     */
    public String toFixedWidthString() {
        return String.format("%-" + ID_LEN + "s" +
                             "%-" + NAME_LEN + "s" +
                             "%-" + STATE_LEN + "s" +
                             "%-" + CITY_LEN + "s",
                             id, name, state, city);
    }
}

/**
 * Serviço de domínio responsável por encapsular as regras de negócio de processamento de clientes.
 */
class CustomerProcessingService {

    private static final Set<String> EXCLUDED_STATES = Set.of("Illinois", "New York");

    /**
     * Filtra clientes que não são de estados específicos e os ordena por cidade.
     * <p>
     * Esta é a implementação OO da lógica contida na INPUT PROCEDURE do COBOL (2100 e 2110)
     * e da cláusula ON ASCENDING KEY.
     *
     * @param allCustomers A lista de todos os clientes lidos do arquivo.
     * @return Uma nova lista contendo os clientes filtrados e ordenados.
     */
    public List<Customer> filterAndSortCustomers(List<Customer> allCustomers) {
        return allCustomers.stream()
            .filter(this::isEligibleForProcessing) // Lógica de 2110-Process-INFile-Record
            .sorted(Comparator.comparing(Customer::city)) // Lógica de ON ASCENDING KEY SORTFILE-Cust-City
            .collect(Collectors.toList());
    }

    /**
     * Verifica se um cliente deve ser incluído no processo de ordenação.
     * <p>
     * Corresponde à lógica IF/ELSE no parágrafo 2110-Process-INFile-Record.
     *
     * @param customer O cliente a ser verificado.
     * @return {@code true} se o cliente não for de Illinois ou Nova York, {@code false} caso contrário.
     */
    private boolean isEligibleForProcessing(Customer customer) {
        return !EXCLUDED_STATES.contains(customer.state());
    }
}

/**
 * Classe auxiliar responsável por toda a interação com o sistema de arquivos.
 * <p>
 * Isola a lógica de I/O, que no COBOL está espalhada entre FILE-CONTROL, FILE SECTION
 * e os verbos OPEN, READ, CLOSE e a cláusula GIVING.
 */
class CustomerFileHandler {

    /**
     * Lê todos os registros de clientes de um arquivo de entrada.
     * <p>
     * Corresponde ao parágrafo 5000-Read-INFile, executado em um loop.
     *
     * @param filePath O caminho para o arquivo de entrada.
     * @return Uma lista de objetos Customer.
     * @throws IOException Se ocorrer um erro de I/O.
     */
    public List<Customer> readCustomersFromFile(String filePath) throws IOException {
        try (BufferedReader reader = Files.newBufferedReader(Paths.get(filePath))) {
            return reader.lines()
                .map(Customer::parse)
                .collect(Collectors.toList());
        }
    }

    /**
     * Escreve uma lista de clientes em um arquivo de saída.
     * <p>
     * Corresponde à cláusula GIVING OUTFILE do verbo SORT.
     *
     * @param filePath  O caminho para o arquivo de saída.
     * @param customers A lista de clientes a ser escrita.
     * @throws IOException Se ocorrer um erro de I/O.
     */
    public void writeCustomersToFile(String filePath, List<Customer> customers) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(Paths.get(filePath))) {
            for (Customer customer : customers) {
                writer.write(customer.toFixedWidthString());
                writer.newLine();
            }
        }
    }
}