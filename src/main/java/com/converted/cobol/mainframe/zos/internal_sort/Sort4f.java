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
 * Serviço de aplicação principal que orquestra a conversão do programa COBOL SORT4F.
 * <p>
 * Este serviço substitui a PROCEDURE DIVISION, coordenando a leitura,
 * o processamento (filtragem e ordenação) e a escrita dos dados do cliente.
 */
public class Sort4fApplicationService {

    private final CustomerFileHandler customerFileHandler;
    private final CustomerSortingService customerSortingService;

    /**
     * Construtor que inicializa os serviços e handlers necessários.
     * Em um framework moderno (como Spring), isso seria feito por injeção de dependência.
     */
    public Sort4fApplicationService() {
        // Nomes de arquivo derivados das cláusulas ASSIGN no COBOL.
        this.customerFileHandler = new CustomerFileHandler("INFILE.DAT", "OUTFILE.DAT");
        this.customerSortingService = new CustomerSortingService();
    }

    /**
     * Ponto de entrada do programa Java.
     * Apenas instancia e executa o serviço de aplicação, mantendo a lógica de negócio fora do `main`.
     *
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        new Sort4fApplicationService().run();
    }

    /**
     * Orquestra o fluxo principal do processo, análogo ao parágrafo 0000-Mainline do COBOL.
     * O fluxo é:
     * 1. Iniciar o trabalho.
     * 2. Ler todos os clientes do arquivo de entrada.
     * 3. Aplicar as regras de negócio de filtragem e ordenação.
     * 4. Escrever os clientes processados no arquivo de saída.
     * 5. Finalizar o trabalho.
     */
    public void run() {
        try {
            // Corresponde ao parágrafo 1000-Begin-Job
            System.out.println("1000-Begin-Job: Iniciando o processo.");
            long inputFileRecordCount;
            long outputFileRecordCount;

            // O verbo SORT com INPUT e OUTPUT PROCEDURE é uma operação coesa.
            // Em Java, modelamos isso compondo os passos de leitura, processamento e escrita.

            // Passo 1: Ler todos os dados (lógica conceitual do INPUT PROCEDURE)
            List<Customer> allCustomers = customerFileHandler.readAllCustomers();
            inputFileRecordCount = allCustomers.size();
            System.out.println("Lidos " + inputFileRecordCount + " registros do arquivo de entrada.");

            // Passo 2: Aplicar a lógica de filtragem e ordenação (o núcleo do verbo SORT)
            List<Customer> processedCustomers = customerSortingService.filterAndSortCustomers(allCustomers);
            System.out.println(processedCustomers.size() + " registros restaram após a filtragem e serão ordenados.");

            // Passo 3: Escrever o resultado (lógica conceitual do OUTPUT PROCEDURE)
            customerFileHandler.writeAllCustomers(processedCustomers);
            outputFileRecordCount = processedCustomers.size();
            System.out.println("Escritos " + outputFileRecordCount + " registros no arquivo de saída.");

            // Corresponde ao parágrafo 3000-End-Job
            System.out.println("3000-End-Job: Processo finalizado com sucesso.");

        } catch (IOException e) {
            // Corresponde às verificações de FILE STATUS e exibições de erro no COBOL.
            System.err.println("** ERRO **: Ocorreu um erro de I/O durante o processamento.");
            System.err.println("Detalhes do erro: " + e.getMessage());
            // No COBOL, isso seria um GOBACK. Em Java, terminamos com um código de erro.
            System.exit(1);
        } catch (Exception e) {
            System.err.println("** ERRO FATAL **: Ocorreu um erro inesperado.");
            e.printStackTrace();
            System.exit(1);
        }
    }
}

/**
 * Representa a entidade/Value Object Cliente.
 * <p>
 * Mapeia a estrutura do registro `CUSTOMER` definida nos copybooks do COBOL.
 * Usamos um `record` do Java 21 para uma representação imutável e concisa dos dados.
 */
record Customer(String id, String name, String state, String postalCode) {

    /**
     * Cria um objeto Customer a partir de uma linha de texto de formato fixo.
     *
     * @param line A linha do arquivo de entrada.
     * @return Uma nova instância de Customer.
     * @throws IllegalArgumentException se a linha for inválida.
     */
    public static Customer fromString(String line) {
        // Layout de arquivo de formato fixo inferido:
        // ID:         1-5   (5 caracteres)
        // Name:       6-35  (30 caracteres)
        // State:      36-45 (10 caracteres)
        // PostalCode: 46-50 (5 caracteres)
        if (line == null || line.length() < 50) {
            throw new IllegalArgumentException("Linha de registro inválida: " + line);
        }
        String id = line.substring(0, 5).trim();
        String name = line.substring(5, 35).trim();
        String state = line.substring(35, 45).trim();
        String postalCode = line.substring(45, 50).trim();
        return new Customer(id, name, state, postalCode);
    }

    /**
     * Formata o objeto Customer em uma string de formato fixo para o arquivo de saída.
     *
     * @return A representação em string do registro.
     */
    public String toFileString() {
        return String.format("%-5s%-30s%-10s%-5s", id, name, state, postalCode);
    }
}

/**
 * Serviço de domínio que encapsula as regras de negócio para processar clientes.
 * <p>
 * Contém a lógica de filtragem e ordenação que estava nos parágrafos
 * `2110-Process-INFile-Record` e na cláusula `ON ASCENDING KEY` do verbo `SORT`.
 */
class CustomerSortingService {

    private static final Set<String> EXCLUDED_STATES = Set.of("Illinois", "New York");

    /**
     * Filtra e ordena uma lista de clientes de acordo com as regras de negócio.
     *
     * @param customers A lista de todos os clientes lidos do arquivo de entrada.
     * @return Uma nova lista contendo os clientes filtrados e ordenados.
     */
    public List<Customer> filterAndSortCustomers(List<Customer> customers) {
        // Corresponde à lógica de filtragem do parágrafo 2110-Process-INFile-Record.
        // O COBOL libera para o sort apenas os registros que NÃO são de "Illinois" ou "New York".
        return customers.stream()
                .filter(customer -> !EXCLUDED_STATES.contains(customer.state()))
                // Corresponde à cláusula 'ON ASCENDING KEY SORTFile-Cust-Postal-Code' do verbo SORT.
                .sorted(Comparator.comparing(Customer::postalCode))
                .collect(Collectors.toList());
    }
}

/**
 * Classe de infraestrutura responsável por todas as operações de I/O de arquivo.
 * <p>
 * Isola a lógica de negócio dos detalhes de manipulação de arquivos,
 * substituindo os parágrafos `5000-Read-INFile` e `6000-Write-OutFile`.
 */
class CustomerFileHandler {

    private final Path inputFilePath;
    private final Path outputFilePath;

    /**
     * Construtor que define os caminhos para os arquivos de entrada e saída.
     *
     * @param inputFile  O nome do arquivo de entrada (ex: "INFILE.DAT").
     * @param outputFile O nome do arquivo de saída (ex: "OUTFILE.DAT").
     */
    public CustomerFileHandler(String inputFile, String outputFile) {
        this.inputFilePath = Paths.get(inputFile);
        this.outputFilePath = Paths.get(outputFile);
    }

    /**
     * Lê todos os registros do arquivo de entrada e os converte em uma lista de objetos Customer.
     * Substitui o loop de `READ` no parágrafo `5000-Read-INFile`.
     *
     * @return Uma lista de objetos Customer.
     * @throws IOException se ocorrer um erro de I/O.
     */
    public List<Customer> readAllCustomers() throws IOException {
        System.out.println("Lendo do arquivo: " + inputFilePath.toAbsolutePath());
        if (!Files.exists(inputFilePath)) {
            createDummyInputFile();
        }
        try (BufferedReader reader = Files.newBufferedReader(inputFilePath)) {
            return reader.lines()
                    .map(Customer::fromString)
                    .collect(Collectors.toList());
        }
    }

    /**
     * Escreve uma lista de objetos Customer no arquivo de saída.
     * Substitui o loop de `WRITE` no parágrafo `6000-Write-OutFile`.
     *
     * @param customers A lista de clientes a ser escrita.
     * @throws IOException se ocorrer um erro de I/O.
     */
    public void writeAllCustomers(List<Customer> customers) throws IOException {
        System.out.println("Escrevendo no arquivo: " + outputFilePath.toAbsolutePath());
        try (BufferedWriter writer = Files.newBufferedWriter(outputFilePath, java.nio.charset.StandardCharsets.UTF_8)) {
            for (Customer customer : customers) {
                writer.write(customer.toFileString());
                writer.newLine();
            }
        }
    }

    /**
     * Método auxiliar para criar um arquivo de entrada de exemplo se ele não existir.
     * Isso torna o programa Java executável sem a necessidade de configuração manual de arquivos.
     *
     * @throws IOException se ocorrer um erro ao criar o arquivo.
     */
    private void createDummyInputFile() throws IOException {
        System.out.println("Arquivo de entrada não encontrado. Criando um INFILE.DAT de exemplo para demonstração.");
        List<String> lines = List.of(
                String.format("%-5s%-30s%-10s%-5s", "101", "John Smith", "California", "90210"),
                String.format("%-5s%-30s%-10s%-5s", "102", "Jane Doe", "New York", "10001"), // Deve ser filtrado
                String.format("%-5s%-30s%-10s%-5s", "103", "Peter Jones", "Texas", "75001"),
                String.format("%-5s%-30s%-10s%-5s", "104", "Sue White", "Illinois", "60601"), // Deve ser filtrado
                String.format("%-5s%-30s%-10s%-5s", "105", "Mike Brown", "Florida", "33101"),
                String.format("%-5s%-30s%-10s%-5s", "106", "Pat Green", "California", "90001")
        );
        Files.write(inputFilePath, lines, java.nio.charset.StandardCharsets.UTF_8);
    }
}