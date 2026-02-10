package com.converted.cobol.mainframe.zos.internal_sort;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Serviço de aplicação principal que orquestra a lógica do programa COBOL SORT3F.
 * <p>
 * Este serviço é responsável por coordenar a leitura de dados de clientes,
 * solicitar a ordenação e, em seguida, processar os dados ordenados para
 * gerar um arquivo de saída. Ele espelha o fluxo de alto nível da PROCEDURE DIVISION.
 *
 * @see #run()
 */
public class Sort3fApplicationService {

    private final CustomerFileHandler customerFileHandler;
    private final CustomerSortingService customerSortingService;
    private final Statistics statistics;

    /**
     * Constrói o serviço de aplicação, inicializando suas dependências.
     * No mundo real, isso seria feito por um framework de injeção de dependência.
     */
    public Sort3fApplicationService() {
        this.customerFileHandler = new CustomerFileHandler("INFILE.DAT", "OUTFILE.DAT");
        this.customerSortingService = new CustomerSortingService();
        this.statistics = new Statistics();
    }

    /**
     * Ponto de entrada para a execução da lógica de negócio.
     * Este método é o equivalente ao parágrafo `0000-Mainline` do COBOL.
     */
    public void run() {
        try {
            beginJob();
            process();
            endJob();
        } catch (BusinessException e) {
            System.err.println(e.getMessage());
            System.exit(1); // Equivalente ao GOBACK em caso de erro.
        }
    }

    /**
     * Simula o parágrafo `1000-Begin-Job`.
     * Prepara o ambiente para a execução.
     */
    private void beginJob() {
        System.out.println("1000-Begin-Job: ");
        System.out.println("Normally, I would have something to do here");
        // Em uma aplicação real, poderia criar arquivos de teste aqui.
        customerFileHandler.createSampleInputFile();
    }

    /**
     * Executa o processo principal de ordenação e processamento.
     * Corresponde ao parágrafo `2000-Process` e à `OUTPUT PROCEDURE`.
     * <p>
     * A lógica do COBOL `SORT ... USING ... OUTPUT PROCEDURE` é traduzida em três passos:
     * 1. Ler todos os dados do arquivo de entrada (`USING INFile`).
     * 2. Ordenar os dados em memória (`SORT SORTFile ON ASCENDING KEY`).
     * 3. Processar a lista ordenada (`OUTPUT PROCEDURE 2200-Output-Procedure`).
     */
    private void process() {
        // O `USING INFile` é efetivamente realizado aqui, carregando todos os registros.
        List<Customer> customersToSort = customerFileHandler.readAllCustomers();
        statistics.setInputRecordsRead(customersToSort.size());

        // A operação `SORT SORTFile ON ASCENDING KEY` é encapsulada no serviço de domínio.
        List<Customer> sortedCustomers = customerSortingService.sortCustomersByState(customersToSort);

        // A `OUTPUT PROCEDURE 2200-Output-Procedure` é implementada aqui.
        // Em vez de um callback, iteramos sobre a coleção já ordenada.
        processSortedCustomers(sortedCustomers);
    }

    /**
     * Implementa a lógica da `OUTPUT PROCEDURE 2200-Output-Procedure`.
     * Abre o arquivo de saída, itera sobre os registros ordenados, processa e escreve cada um.
     *
     * @param sortedCustomers A lista de clientes já ordenada.
     */
    private void processSortedCustomers(List<Customer> sortedCustomers) {
        // `OPEN OUTPUT OUTFile` é tratado pelo try-with-resources.
        try (CustomerFileHandler.CustomerWriter writer = customerFileHandler.createWriter()) {
            // O loop `PERFORM UNTIL WS-SORTFile-EOF` se torna um for-each.
            for (Customer sortedCustomer : sortedCustomers) {
                // `8000-Return-SortFile` é o ato de obter o próximo item da lista.
                statistics.incrementSortedRecordsReturned();

                // `2210-Process-OUTFile-Record` é a lógica dentro do loop.
                // `MOVE SORTFile-Customer-Record TO OUTFile-Customer-Record` é implícito.
                // `PERFORM 6000-Write-OutFile` é a chamada ao writer.
                writer.writeCustomer(sortedCustomer);
                statistics.incrementOutputRecordsWritten();
            }
        } catch (IOException e) {
            throw new BusinessException("** ERROR **: Writing to OutFile Failed. Reason: " + e.getMessage(), e);
        }
    }

    /**
     * Finaliza o trabalho, análogo ao parágrafo `3000-End-Job`.
     * O fechamento do arquivo (`CLOSE OUTFile`) é tratado automaticamente pelo
     * `try-with-resources` no método `processSortedCustomers`.
     */
    private void endJob() {
        System.out.println("3000-End-Job: ");
        System.out.println("Job finished. Final statistics:");
        System.out.println(statistics);
    }

    /**
     * Ponto de entrada da aplicação Java.
     * Apenas instancia e executa o serviço de aplicação, mantendo a lógica de negócio fora do `main`.
     */
    public static void main(String[] args) {
        new Sort3fApplicationService().run();
    }
}

/**
 * Representa um registro de cliente. É um Value Object imutável.
 * Corresponde à estrutura definida no copybook `CUSTOMER`.
 * Usamos um `record` do Java 21 para concisão e imutabilidade.
 *
 * @param id    O ID do cliente (ex: `SORTFile-Cust-Id`).
 * @param name  O nome do cliente (ex: `SORTFile-Cust-Name`).
 * @param state A sigla do estado do cliente (ex: `SORTFile-Cust-State`), usada como chave de ordenação.
 */
record Customer(String id, String name, String state) {
    private static final int ID_LEN = 5;
    private static final int NAME_LEN = 30;
    private static final int STATE_LEN = 2;
    private static final int TOTAL_LEN = ID_LEN + NAME_LEN + STATE_LEN;

    /**
     * Cria um objeto Customer a partir de uma linha de texto de tamanho fixo.
     *
     * @param line A linha lida do arquivo de entrada.
     * @return Uma nova instância de Customer.
     */
    public static Customer fromFixedLengthString(String line) {
        if (line.length() < TOTAL_LEN) {
            line = String.format("%-" + TOTAL_LEN + "s", line); // Pad para evitar exceções
        }
        String id = line.substring(0, ID_LEN).trim();
        String name = line.substring(ID_LEN, ID_LEN + NAME_LEN).trim();
        String state = line.substring(ID_LEN + NAME_LEN, TOTAL_LEN).trim();
        return new Customer(id, name, state);
    }

    /**
     * Formata o objeto Customer em uma string de tamanho fixo para escrita no arquivo.
     *
     * @return A representação em string formatada do registro.
     */
    public String toFixedLengthString() {
        return String.format("%-" + ID_LEN + "s" +
                             "%-" + NAME_LEN + "s" +
                             "%-" + STATE_LEN + "s",
                             id, name, state);
    }
}

/**
 * Serviço de domínio responsável por encapsular a lógica de ordenação de clientes.
 * Isola a regra de negócio "ordenar por estado" das outras partes do sistema.
 */
class CustomerSortingService {

    /**
     * Ordena uma lista de clientes pelo campo 'state' em ordem ascendente.
     * Corresponde à cláusula `ON ASCENDING KEY SORTFile-Cust-State` do COBOL.
     *
     * @param customers A lista de clientes a ser ordenada.
     * @return Uma nova lista contendo os clientes ordenados.
     */
    public List<Customer> sortCustomersByState(List<Customer> customers) {
        // A verificação de falha do SORT (`IF SORT-RETURN > 0`) não é diretamente
        // aplicável aqui, pois a ordenação em memória do Java não falha da mesma forma.
        // Exceções como OutOfMemoryError seriam tratadas em um nível superior.
        return customers.stream()
                .sorted(Comparator.comparing(Customer::state))
                .collect(Collectors.toList());
    }
}

/**
 * Classe de infraestrutura para lidar com a leitura e escrita de arquivos de cliente.
 * Abstrai os detalhes de I/O, como caminhos de arquivo e tratamento de exceções.
 * Corresponde às seções `FILE-CONTROL` e `FILE SECTION` e aos verbos `READ` e `WRITE`.
 */
class CustomerFileHandler {

    private final Path inputFilePath;
    private final Path outputFilePath;

    public CustomerFileHandler(String inputFileName, String outputFileName) {
        this.inputFilePath = Paths.get(inputFileName);
        this.outputFilePath = Paths.get(outputFileName);
    }

    /**
     * Lê todos os registros do arquivo de entrada e os converte em uma lista de objetos Customer.
     * Equivalente a um loop de `READ INFile` até o fim.
     *
     * @return Uma lista de todos os clientes lidos do arquivo.
     */
    public List<Customer> readAllCustomers() {
        try (BufferedReader reader = Files.newBufferedReader(inputFilePath)) {
            return reader.lines()
                    .map(Customer::fromFixedLengthString)
                    .collect(Collectors.toList());
        } catch (IOException e) {
            throw new BusinessException("** ERROR **: Reading INFile Failed. File Status: " + e.getMessage(), e);
        }
    }

    /**
     * Cria e retorna um writer para o arquivo de saída.
     * O uso de `AutoCloseable` garante que o arquivo seja fechado corretamente.
     *
     * @return Uma instância de CustomerWriter.
     * @throws IOException se ocorrer um erro ao abrir o arquivo.
     */
    public CustomerWriter createWriter() throws IOException {
        return new CustomerWriter(outputFilePath);
    }

    /**
     * Cria um arquivo de entrada de exemplo se ele não existir.
     * Útil para tornar o programa executável sem preparação manual.
     */
    public void createSampleInputFile() {
        if (Files.exists(inputFilePath)) {
            return;
        }
        System.out.println("Creating sample input file: " + inputFilePath);
        List<String> lines = List.of(
            new Customer("1001", "John Smith", "CA").toFixedLengthString(),
            new Customer("1002", "Jane Doe", "NY").toFixedLengthString(),
            new Customer("1003", "Peter Jones", "TX").toFixedLengthString(),
            new Customer("1004", "Mary Williams", "FL").toFixedLengthString(),
            new Customer("1005", "David Brown", "CA").toFixedLengthString(),
            new Customer("1006", "Susan Miller", "NY").toFixedLengthString()
        );
        try {
            Files.write(inputFilePath, lines);
        } catch (IOException e) {
            throw new BusinessException("Failed to create sample input file.", e);
        }
    }

    /**
     * Classe interna que gerencia a escrita no arquivo de saída.
     * Implementa `AutoCloseable` para garantir que o `BufferedWriter` seja fechado,
     * espelhando o par `OPEN OUTPUT` / `CLOSE`.
     */
    public static class CustomerWriter implements AutoCloseable {
        private final BufferedWriter writer;

        private CustomerWriter(Path path) throws IOException {
            this.writer = Files.newBufferedWriter(path);
        }

        /**
         * Escreve um único registro de cliente no arquivo.
         * Corresponde ao parágrafo `6000-Write-OutFile`.
         *
         * @param customer O cliente a ser escrito.
         * @throws IOException se ocorrer um erro de escrita.
         */
        public void writeCustomer(Customer customer) throws IOException {
            // A verificação `IF WS-OutFile-Good` é substituída pelo tratamento de exceções do Java.
            writer.write(customer.toFixedLengthString());
            writer.newLine();
        }

        @Override
        public void close() throws IOException {
            writer.close();
        }
    }
}

/**
 * Mantém as estatísticas da execução do processo.
 * Corresponde ao grupo de dados `WS-File-Counters` na `WORKING-STORAGE SECTION`.
 */
class Statistics {
    private int inputRecordsRead;
    private int sortedRecordsReturned;
    private int outputRecordsWritten;

    public void setInputRecordsRead(int count) {
        this.inputRecordsRead = count;
    }

    public void incrementSortedRecordsReturned() {
        this.sortedRecordsReturned++;
    }

    public void incrementOutputRecordsWritten() {
        this.outputRecordsWritten++;
    }

    @Override
    public String toString() {
        return String.format(
            "  Input Records Read      : %d%n" +
            "  Sorted Records Returned : %d%n" +
            "  Output Records Written  : %d",
            inputRecordsRead, sortedRecordsReturned, outputRecordsWritten
        );
    }
}

/**
 * Exceção personalizada para representar erros de negócio que devem parar a execução.
 * Usada para traduzir as condições de erro que levariam a um `GOBACK` no COBOL.
 */
class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }

    public BusinessException(String message, Throwable cause) {
        super(message, cause);
    }
}