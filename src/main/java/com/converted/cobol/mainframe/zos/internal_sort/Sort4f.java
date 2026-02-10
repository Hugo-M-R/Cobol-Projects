package com.converted.cobol.mainframe.zos.internal_sort;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Serviço de aplicação principal que orquestra a conversão do programa COBOL SORT4F.
 * <p>
 * Este serviço gerencia o fluxo de alto nível: ler clientes de um arquivo de entrada,
 * aplicar regras de negócio para filtrar e ordenar, e escrever o resultado em um
 * arquivo de saída. Ele delega as responsabilidades específicas para serviços de domínio
 * e manipuladores de infraestrutura.
 * <p>
 * Corresponde ao parágrafo `0000-Mainline` do COBOL.
 */
public class Sort4fApplicationService {

    private static final String INPUT_FILE_PATH = "INFILE.DAT";
    private static final String OUTPUT_FILE_PATH = "OUTFILE.DAT";

    private final CustomerFileHandler customerFileHandler;
    private final CustomerProcessingService customerProcessingService;

    /**
     * Constrói o serviço de aplicação, inicializando suas dependências.
     */
    public Sort4fApplicationService() {
        this.customerFileHandler = new CustomerFileHandler();
        this.customerProcessingService = new CustomerProcessingService();
    }

    /**
     * Ponto de entrada para a execução do programa.
     *
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        // Apenas instancia e executa o serviço de aplicação.
        // Nenhuma lógica de negócio deve residir aqui.
        new Sort4fApplicationService().run();
    }

    /**
     * Executa o fluxo principal do processo de negócio.
     * <p>
     * Corresponde à sequência de `PERFORM`s em `0000-Mainline`.
     */
    public void run() {
        try {
            // Corresponde a 1000-Begin-Job
            beginJob();

            // Corresponde a 2000-Process
            process();

            // Corresponde a 3000-End-Job
            endJob();

        } catch (IOException e) {
            System.err.println("** ERRO CRÍTICO **: Falha durante a execução do processo.");
            System.err.println("Detalhes: " + e.getMessage());
            // Emula o GOBACK em caso de falha de I/O
            System.exit(1);
        }
    }



    /**
     * Prepara o ambiente para a execução.
     * <p>
     * Corresponde ao parágrafo `1000-Begin-Job`.
     */
    private void beginJob() {
        System.out.println("1000-Begin-Job: Iniciando o processo.");
        // A criação de um arquivo de exemplo é feita para que o programa possa ser executado imediatamente.
        customerFileHandler.createSampleInputFile(INPUT_FILE_PATH);
    }

    /**
     * Orquestra a lógica principal de leitura, filtragem, ordenação e escrita.
     * <p>
     * Corresponde ao parágrafo `2000-Process` e encapsula a lógica
     * dos procedimentos de entrada (`2100-Input-Procedure`) e saída (`2200-Output-Procedure`).
     *
     * @throws IOException se ocorrer um erro de I/O.
     */
    private void process() throws IOException {
        // 1. INPUT PROCEDURE: Ler todos os clientes do arquivo de entrada.
        List<Customer> allCustomers = customerFileHandler.readCustomers(INPUT_FILE_PATH);
        System.out.println("Lidos " + allCustomers.size() + " registros do arquivo de entrada.");

        // 2. SORT: Aplicar a lógica de filtragem e ordenação.
        //    - A filtragem corresponde a `2110-Process-INFile-Record`.
        //    - A ordenação corresponde a `ON ASCENDING KEY SORTFile-Cust-Postal-Code`.
        List<Customer> processedCustomers = customerProcessingService.filterAndSort(allCustomers);
        System.out.println(processedCustomers.size() + " registros retidos após a filtragem para ordenação.");

        // 3. OUTPUT PROCEDURE: Escrever os clientes processados no arquivo de saída.
        //    - Corresponde a `2210-Process-OUTFile-Record` e `6000-Write-OutFile`.
        customerFileHandler.writeCustomers(OUTPUT_FILE_PATH, processedCustomers);
        System.out.println("Escritos " + processedCustomers.size() + " registros no arquivo de saída.");
    }

    /**
     * Finaliza o processo e exibe mensagens de conclusão.
     * <p>
     * Corresponde ao parágrafo `3000-End-Job`.
     */
    private void endJob() {
        System.out.println("3000-End-Job: Processo concluído com sucesso.");
    }
}

/**
 * Representa um registro de cliente como um Value Object imutável.
 * <p>
 * Esta classe modela a estrutura de dados definida no copybook `CUSTOMER`
 * usado em `INFile`, `SORTFile` e `OUTFile`.
 *
 * @param id          ID do cliente.
 * @param name        Nome do cliente.
 * @param address     Endereço do cliente.
 * @param city        Cidade do cliente.
 * @param state       Estado do cliente (ex: "Illinois", "California").
 * @param postalCode  Código postal do cliente.
 */
record Customer(String id, String name, String address, String city, String state, String postalCode) {

    /**
     * Converte uma linha de texto de formato fixo em um objeto Customer.
     *
     * @param line A linha do arquivo de entrada.
     * @return Uma nova instância de Customer.
     * @throws IllegalArgumentException se a linha for muito curta.
     */
    public static Customer fromFixedWidthString(String line) {
        if (line.length() < 125) {
            throw new IllegalArgumentException("A linha do registro é muito curta para ser parseada: " + line.length());
        }
        String id = line.substring(0, 10).trim();
        String name = line.substring(10, 40).trim();
        String address = line.substring(40, 80).trim();
        String city = line.substring(80, 100).trim();
        String state = line.substring(100, 115).trim();
        String postalCode = line.substring(115, 125).trim();
        return new Customer(id, name, address, city, state, postalCode);
    }

    /**
     * Formata o objeto Customer em uma string de formato fixo para escrita em arquivo.
     *
     * @return A string formatada.
     */
    public String toFixedWidthString() {
        return String.format("%-10s%-30s%-40s%-20s%-15s%-10s",
                id, name, address, city, state, postalCode);
    }
}

/**
 * Serviço de Domínio que encapsula as regras de negócio para processamento de clientes.
 * <p>
 * A lógica contida aqui corresponde diretamente às regras de negócio encontradas
 * na `PROCEDURE DIVISION`, como filtragem e critérios de ordenação.
 */
class CustomerProcessingService {

    private static final Set<String> STATES_TO_EXCLUDE = Set.of("Illinois", "New York");

    /**
     * Filtra clientes com base no estado e os ordena pelo código postal.
     * <p>
     * Esta lógica é uma tradução direta de:
     * <ul>
     *   <li>`2110-Process-INFile-Record`: `IF INFile-Cust-State = "Illinois" OR "New York"` (lógica de exclusão).</li>
     *   <li>`SORT ON ASCENDING KEY SORTFile-Cust-Postal-Code`.</li>
     * </ul>
     *
     * @param customers A lista de clientes a ser processada.
     * @return Uma nova lista contendo os clientes filtrados e ordenados.
     */
    public List<Customer> filterAndSort(List<Customer> customers) {
        return customers.stream()
                // Lógica de filtro: mantém clientes cujo estado NÃO está na lista de exclusão.
                .filter(customer -> !STATES_TO_EXCLUDE.contains(customer.state()))
                // Lógica de ordenação: ordena em ordem ascendente pelo código postal.
                .sorted(Comparator.comparing(Customer::postalCode))
                .collect(Collectors.toList());
    }
}

/**
 * Classe de infraestrutura responsável por todas as operações de I/O de arquivos de clientes.
 * <p>
 * Isola os detalhes de leitura e escrita de arquivos, mantendo o serviço de aplicação
 * e os serviços de domínio agnósticos em relação à persistência.
 * <p>
 * Corresponde aos parágrafos `5000-Read-INFile` e `6000-Write-OutFile`.
 */
class CustomerFileHandler {

    /**
     * Lê todos os registros de clientes de um arquivo de formato fixo.
     * <p>
     * Emula a lógica de loop de `READ INFile` até `AT END`.
     *
     * @param filePath O caminho para o arquivo de entrada.
     * @return Uma lista de objetos Customer.
     * @throws IOException se ocorrer um erro ao ler o arquivo.
     */
    public List<Customer> readCustomers(String filePath) throws IOException {
        Path path = Paths.get(filePath);
        if (!Files.exists(path)) {
            System.err.println("** ERRO **: Arquivo de entrada não encontrado: " + filePath);
            throw new IOException("Arquivo de entrada não encontrado: " + filePath);
        }
        try (Stream<String> lines = Files.lines(path)) {
            return lines
                    .map(Customer::fromFixedWidthString)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            System.err.println("** ERRO **: Falha ao ler ou parsear o arquivo " + filePath);
            throw new IOException("Falha ao ler o arquivo " + filePath, e);
        }
    }

    /**
     * Escreve uma lista de clientes em um arquivo de formato fixo.
     * <p>
     * Emula a lógica de `WRITE OUTFile-Customer-Record`.
     *
     * @param filePath  O caminho para o arquivo de saída.
     * @param customers A lista de clientes a ser escrita.
     * @throws IOException se ocorrer um erro ao escrever no arquivo.
     */
    public void writeCustomers(String filePath, List<Customer> customers) throws IOException {
        List<String> lines = customers.stream()
                .map(Customer::toFixedWidthString)
                .collect(Collectors.toList());
        try {
            Files.write(Paths.get(filePath), lines);
        } catch (IOException e) {
            System.err.println("** ERRO **: Falha ao escrever no arquivo " + filePath);
            throw e;
        }
    }

    /**
     * Cria um arquivo de entrada de exemplo se ele não existir.
     * Isso garante que o programa possa ser executado sem configuração manual.
     *
     * @param filePath O caminho do arquivo a ser criado.
     */
    public void createSampleInputFile(String filePath) {
        Path path = Paths.get(filePath);
        if (!Files.exists(path)) {
            System.out.println("Arquivo de entrada não encontrado. Criando arquivo de exemplo: " + filePath);
            List<String> sampleData = List.of(
                "100       John Smith                    123 Main St                             Anytown               Illinois         60601     ",
                "200       Jane Doe                      456 Oak Ave                             Otherville            New York         10001     ",
                "300       Peter Jones                   789 Pine Ln                             Smalltown             California       90210     ",
                "400       Mary Major                    101 Maple Dr                            Bigcity               Texas            75001     ",
                "500       Pat Price                     212 Elm Ct                              Yourtown              Florida          33101     ",
                "600       Chris Green                   333 Birch Rd                            Villageton            California       90212     "
            );
            try {
                Files.write(path, sampleData);
            } catch (IOException e) {
                System.err.println("Não foi possível criar o arquivo de entrada de exemplo: " + e.getMessage());
            }
        }
    }
}