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
 * Serviço de aplicação principal que orquestra a conversão do programa COBOL SORT3F.
 * <p>
 * Este serviço emula o parágrafo `0000-Mainline` do COBOL, coordenando
 * as fases de inicialização, processamento e finalização.
 */
public class Sort3fApplicationService {

    private final CustomerProcessingService customerProcessingService;
    private final CustomerFileHandler customerFileHandler;

    /**
     * Construtor que inicializa os serviços e handlers necessários.
     * A injeção de dependência é feita aqui.
     */
    public Sort3fApplicationService() {
        this.customerFileHandler = new CustomerFileHandler();
        this.customerProcessingService = new CustomerProcessingService(customerFileHandler);
    }

    /**
     * Ponto de entrada principal para a execução da lógica de negócio.
     * Corresponde ao `0000-Mainline` do COBOL.
     */
    public void run() {
        try {
            beginJob();
            customerProcessingService.sortAndProcessCustomers();
            endJob();
        } catch (IOException e) {
            System.err.println("Erro fatal durante a execução do job: " + e.getMessage());
            // Emula o GOBACK após um erro crítico de I/O.
            System.exit(1);
        }
    }

    /**
     * Executa as tarefas de inicialização do job.
     * Corresponde ao parágrafo `1000-Begin-Job`.
     */
    private void beginJob() {
        System.out.println("1000-Begin-Job: Iniciando o processo de ordenação de clientes.");
        // Cria um arquivo de entrada de exemplo para que o programa seja executável.
        try {
            customerFileHandler.createSampleInputFile();
        } catch (IOException e) {
            System.err.println("Falha ao criar o arquivo de entrada de exemplo.");
            throw new RuntimeException(e);
        }
    }

    /**
     * Executa as tarefas de finalização do job.
     * Corresponde ao parágrafo `3000-End-Job`.
     *
     * @throws IOException se ocorrer um erro ao fechar os arquivos.
     */
    private void endJob() throws IOException {
        System.out.println("3000-End-Job: Finalizando o processo.");
        // O fechamento do arquivo de saída é a principal responsabilidade aqui.
        customerFileHandler.closeOutputFile();
        System.out.println("Arquivo de saída fechado com sucesso.");
    }

    /**
     * O método main da aplicação. Apenas instancia e executa o serviço de aplicação.
     *
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        new Sort3fApplicationService().run();
    }
}

/**
 * Serviço de domínio responsável pela lógica de negócio principal:
 * ordenar e processar os registros de clientes.
 * <p>
 * Encapsula a lógica contida nos parágrafos `2000-Process` e `2200-Output-Procedure`.
 */
class CustomerProcessingService {

    private final CustomerFileHandler fileHandler;
    private int sortedRecordsReturnedCount = 0;

    public CustomerProcessingService(CustomerFileHandler fileHandler) {
        this.fileHandler = fileHandler;
    }

    /**
     * Orquestra a leitura, ordenação e processamento dos clientes.
     * Este método é a representação moderna do comando `SORT` do COBOL
     * com as cláusulas `USING` e `OUTPUT PROCEDURE`.
     *
     * @throws IOException se ocorrer um erro de I/O durante a leitura.
     */
    public void sortAndProcessCustomers() throws IOException {
        // A cláusula 'USING INFile' é implementada lendo todos os registros para a memória.
        List<Customer> customers = fileHandler.readAllCustomers();

        // A cláusula 'ON ASCENDING KEY SORTFile-Cust-State' é implementada com a API de Stream do Java.
        List<Customer> sortedCustomers = customers.stream()
                .sorted(Comparator.comparing(Customer::state))
                .collect(Collectors.toList());

        // A cláusula 'OUTPUT PROCEDURE 2200-Output-Procedure' é implementada pelo método abaixo.
        // A verificação de 'SORT-RETURN > 0' é tratada pelo sistema de exceções do Java.
        // Se a leitura ou a escrita falhar, uma IOException será lançada.
        System.out.println("Ordenação em memória concluída. Iniciando o procedimento de saída.");
        outputProcedure(sortedCustomers);
    }

    /**
     * Simula o `2200-Output-Procedure` do COBOL.
     * Este procedimento é executado após a ordenação estar completa.
     *
     * @param sortedCustomers A lista de clientes já ordenada.
     * @throws IOException se ocorrer um erro de I/O durante a escrita.
     */
    private void outputProcedure(List<Customer> sortedCustomers) throws IOException {
        // Corresponde a 'OPEN OUTPUT OUTFile' dentro do procedimento.
        fileHandler.openOutputFile();

        // Corresponde a 'PERFORM UNTIL WS-SORTFile-EOF'
        for (Customer customer : sortedCustomers) {
            // Corresponde a '8000-Return-SortFile' para obter o próximo registro ordenado.
            returnFromSort(customer);

            // Corresponde a '2210-Process-OUTFile-Record' para processar o registro obtido.
            processAndWriteRecord(customer);
        }
        // O fim do loop representa a condição 'AT END' do 'RETURN'.
        System.out.printf("Procedimento de saída concluído. Total de %d registros processados.%n", sortedRecordsReturnedCount);
    }

    /**
     * Simula a obtenção de um registro do arquivo de sort.
     * Corresponde ao parágrafo `8000-Return-SortFile`.
     *
     * @param customer O cliente "retornado" pela operação de sort.
     */
    private void returnFromSort(Customer customer) {
        // Em Java, simplesmente recebemos o próximo item da lista.
        // A verificação de erro do 'RETURN' é desnecessária, pois a operação é segura.
        // Corresponde a 'ADD +1 TO SD-SORTFile-Record-Cnt'.
        this.sortedRecordsReturnedCount++;
    }

    /**
     * Processa e escreve um único registro no arquivo de saída.
     * Corresponde ao parágrafo `2210-Process-OUTFile-Record`.
     *
     * @param customer O cliente a ser escrito.
     * @throws IOException se a escrita falhar.
     */
    private void processAndWriteRecord(Customer customer) throws IOException {
        // Corresponde a 'MOVE SORTFile-Customer-Record TO OUTFile-Customer-Record'.
        // Em Java, o próprio objeto 'customer' é passado para o método de escrita.

        // Corresponde a 'PERFORM 6000-Write-OutFile'.
        fileHandler.writeCustomerRecord(customer);
    }
}

/**
 * Classe auxiliar responsável por todas as operações de I/O de arquivos.
 * Isola os detalhes de infraestrutura da lógica de negócio.
 */
class CustomerFileHandler {

    private static final String IN_FILE_NAME = "INFILE.DAT";
    private static final String OUT_FILE_NAME = "OUTFILE.DAT";

    private BufferedWriter writer;
    private int outputRecordCount = 0;

    /**
     * Lê todos os registros do arquivo de entrada e os converte em uma lista de objetos Customer.
     *
     * @return Uma lista de objetos Customer.
     * @throws IOException se ocorrer um erro ao ler o arquivo.
     */
    public List<Customer> readAllCustomers() throws IOException {
        System.out.println("Lendo arquivo de entrada: " + IN_FILE_NAME);
        Path inputPath = Paths.get(IN_FILE_NAME);
        try (BufferedReader reader = Files.newBufferedReader(inputPath)) {
            return reader.lines()
                    .map(Customer::parse)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
        }
    }

    /**
     * Abre o arquivo de saída para escrita.
     * Corresponde a `OPEN OUTPUT OUTFile`.
     *
     * @throws IOException se não for possível criar ou abrir o arquivo.
     */
    public void openOutputFile() throws IOException {
        System.out.println("Abrindo arquivo de saída: " + OUT_FILE_NAME);
        Path outputPath = Paths.get(OUT_FILE_NAME);
        this.writer = Files.newBufferedWriter(outputPath);
        this.outputRecordCount = 0;
    }

    /**
     * Escreve um único registro de cliente no arquivo de saída.
     * Corresponde ao parágrafo `6000-Write-OutFile`.
     *
     * @param customer O cliente a ser escrito.
     * @throws IOException se o arquivo não estiver aberto ou ocorrer um erro de escrita.
     */
    public void writeCustomerRecord(Customer customer) throws IOException {
        if (writer == null) {
            throw new IOException("Arquivo de saída não está aberto. Chame openOutputFile() primeiro.");
        }
        try {
            writer.write(customer.toFileString());
            writer.newLine();
            // Corresponde a 'ADD +1 TO FD-OUTFile-Record-Cnt'
            outputRecordCount++;
        } catch (IOException e) {
            // Corresponde ao 'ELSE' do 'IF WS-OutFile-Good'
            System.err.println("** ERROR ** WRITE OutFile Failed.");
            System.err.println("File Status: " + e.getMessage());
            throw e; // Propaga a exceção para parar o processo, simulando o 'GOBACK'.
        }
    }

    /**
     * Fecha o arquivo de saída.
     * Corresponde a `CLOSE OUTFile`.
     *
     * @throws IOException se ocorrer um erro ao fechar o arquivo.
     */
    public void closeOutputFile() throws IOException {
        if (writer != null) {
            writer.close();
            writer = null;
            System.out.printf("Total de %d registros escritos em %s.%n", outputRecordCount, OUT_FILE_NAME);
        }
    }

    /**
     * Cria um arquivo de entrada de exemplo para demonstração.
     *
     * @throws IOException se ocorrer um erro de escrita.
     */
    public void createSampleInputFile() throws IOException {
        Path inputPath = Paths.get(IN_FILE_NAME);
        List<String> lines = List.of(
                "00101JOHN SMITH                   NY",
                "00203JANE DOE                     CA",
                "00105PETER JONES                  FL",
                "00410MARY WILLIAMS                CA",
                "00320DAVID BROWN                  NY",
                "00111SUSAN MILLER                 TX",
                "00500CHRIS DAVIS                  FL"
        );
        Files.write(inputPath, lines);
        System.out.println("Arquivo de entrada de exemplo '" + IN_FILE_NAME + "' criado com sucesso.");
    }
}

/**
 * Um Value Object que representa um registro de cliente.
 * Implementado como um `record` do Java para imutabilidade e concisão.
 * Corresponde à estrutura de dados definida no copybook `CUSTOMER`.
 *
 * @param id    ID do cliente (PIC X(5)).
 * @param name  Nome do cliente (PIC X(25)).
 * @param state Estado do cliente (PIC X(2)), usado como chave de ordenação.
 */
record Customer(String id, String name, String state) {

    /**
     * Converte uma linha de texto de formato fixo em um objeto Customer.
     *
     * @param line A linha do arquivo.
     * @return Um novo objeto Customer.
     */
    public static Customer parse(String line) {
        if (line == null || line.length() < 32) {
            return null; // Ignora linhas mal formatadas
        }
        String id = line.substring(0, 5);
        String name = line.substring(5, 30).trim();
        String state = line.substring(30, 32);
        return new Customer(id, name, state);
    }

    /**
     * Formata o objeto Customer de volta para uma string de formato fixo para escrita em arquivo.
     *
     * @return A representação em string do registro.
     */
    public String toFileString() {
        return String.format("%-5s%-25s%-2s", id, name, state);
    }
}