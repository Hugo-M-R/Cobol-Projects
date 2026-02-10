package com.converted.cobol.mainframe.zos.internal_sort;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Serviço de aplicação principal que orquestra a conversão do programa COBOL SORT3F.
 * <p>
 * Este serviço coordena a leitura, ordenação e escrita de registros de clientes,
 * mantendo a lógica de negócio original do COBOL, mas com uma arquitetura moderna
 * baseada em DDD light.
 *
 * COBOL Origin: 0000-Mainline
 */
public class Sort3fApplicationService {

    private final CustomerFileRepository customerFileRepository;
    private final CustomerSortingService customerSortingService;

    /**
     * Construtor que inicializa os serviços e repositórios necessários.
     */
    public Sort3fApplicationService() {
        this.customerFileRepository = new CustomerFileRepository("INFILE", "OUTFILE");
        this.customerSortingService = new CustomerSortingService(this.customerFileRepository);
    }

    /**
     * Ponto de entrada da aplicação Java.
     * Apenas instancia e executa o serviço de aplicação.
     *
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        new Sort3fApplicationService().run();
    }

    /**
     * Executa o fluxo principal da aplicação, espelhando a PROCEDURE DIVISION do COBOL.
     */
    public void run() {
        try {
            beginJob();
            processData();
            endJob();
        } catch (Exception e) {
            System.err.println("A execução falhou: " + e.getMessage());
            // Em uma aplicação real, usaríamos um framework de logging.
            e.printStackTrace();
            System.exit(1); // Termina a aplicação em caso de erro, similar ao GOBACK.
        }
    }

    /**
     * Simula a seção de inicialização do job COBOL.
     * COBOL Origin: 1000-Begin-Job
     */
    private void beginJob() {
        System.out.println("1000-Begin-Job: Iniciando o processo de ordenação.");
    }

    /**
     * Orquestra o processo principal de ordenação e escrita dos dados.
     * COBOL Origin: 2000-Process
     */
    private void processData() {
        System.out.println("2000-Process: Iniciando a operação de SORT.");
        ProcessingStats stats = customerSortingService.sortAndProcessCustomers();

        // O COBOL verifica o SORT-RETURN. Em Java, exceções são usadas para sinalizar falhas.
        // Se chegamos aqui, a operação foi bem-sucedida.
        System.out.println("Operação de SORT concluída com sucesso.");
        System.out.println("Total de registros lidos do arquivo de entrada: " + stats.inputRecordsRead());
        System.out.println("Total de registros processados (retornados do sort): " + stats.sortedRecordsProcessed());
        System.out.println("Total de registros escritos no arquivo de saída: " + stats.outputRecordsWritten());
    }

    /**
     * Simula a seção de finalização do job COBOL.
     * COBOL Origin: 3000-End-Job
     */
    private void endJob() {
        // O fechamento de arquivos é tratado pelo try-with-resources no repositório,
        // que é uma prática mais segura e moderna que o CLOSE explícito no final.
        System.out.println("3000-End-Job: Processo finalizado.");
    }
}

/**
 * Serviço de domínio responsável pela lógica de negócio de ordenação de clientes.
 * <p>
 * Encapsula a lógica contida na operação SORT e na OUTPUT PROCEDURE do COBOL.
 */
class CustomerSortingService {

    private final CustomerFileRepository customerFileRepository;

    /**
     * Construtor que injeta a dependência do repositório de arquivos.
     *
     * @param customerFileRepository O repositório para acesso aos dados dos clientes.
     */
    public CustomerSortingService(CustomerFileRepository customerFileRepository) {
        this.customerFileRepository = customerFileRepository;
    }

    /**
     * Executa o processo completo: lê todos os clientes, ordena-os por estado e
     * escreve o resultado em um novo arquivo.
     * <p>
     * Este método é o equivalente moderno da instrução COBOL:
     * {@code SORT SORTFile ON ASCENDING KEY SORTFile-Cust-State USING INFile OUTPUT PROCEDURE 2200-Output-Procedure.}
     *
     * @return Estatísticas do processamento.
     */
    public ProcessingStats sortAndProcessCustomers() {
        // A cláusula 'USING INFile' é implementada lendo todos os registros para a memória.
        List<CustomerRecord> allCustomers = customerFileRepository.readAllCustomers();

        // A cláusula 'ON ASCENDING KEY SORTFile-Cust-State' é implementada com um Comparator.
        List<CustomerRecord> sortedCustomers = allCustomers.stream()
                .sorted(Comparator.comparing(CustomerRecord::customerState))
                .collect(Collectors.toList());

        // A 'OUTPUT PROCEDURE 2200-Output-Procedure' é implementada escrevendo os registros ordenados.
        long recordsWritten = processSortedRecords(sortedCustomers);

        return new ProcessingStats(allCustomers.size(), sortedCustomers.size(), recordsWritten);
    }

    /**
     * Processa a lista de clientes já ordenada, escrevendo cada um no arquivo de saída.
     * <p>
     * COBOL Origin: 2200-Output-Procedure, 2210-Process-OUTFile-Record, 6000-Write-OutFile, 8000-Return-SortFile
     *
     * @param sortedCustomers A lista de clientes ordenada.
     * @return O número de registros escritos.
     */
    private long processSortedRecords(List<CustomerRecord> sortedCustomers) {
        long recordsWrittenCount = 0;
        // O 'OPEN OUTPUT OUTFile' do COBOL é tratado aqui pelo try-with-resources.
        try (BufferedWriter writer = customerFileRepository.getOutputWriter()) {
            // O 'PERFORM UNTIL WS-SORTFile-EOF' é substituído por um loop for-each.
            // O 'RETURN SORTFile' é o ato de obter o próximo item da lista 'sortedCustomers'.
            for (CustomerRecord record : sortedCustomers) {
                // 'MOVE SORTFile-Customer-Record TO OUTFile-Customer-Record' e 'WRITE'
                customerFileRepository.writeCustomer(writer, record);
                recordsWrittenCount++;
            }
        } catch (IOException e) {
            // Tratamento de erro similar ao 'IF NOT WS-OutFile-Good'
            System.err.println("** ERROR **: Falha ao escrever no arquivo de saída.");
            System.err.println("Detalhes: " + e.getMessage());
            // Lança uma exceção para interromper o fluxo, similar ao 'GOBACK'.
            throw new UncheckedIOException(e);
        }
        return recordsWrittenCount;
    }
}

/**
 * Repositório responsável por todas as operações de I/O de arquivos de clientes.
 * <p>
 * Abstrai os detalhes de leitura, escrita e formatação de arquivos de formato fixo,
 * atuando como a camada de infraestrutura.
 *
 * COBOL Origin: FILE-CONTROL, FILE SECTION, READ, WRITE
 */
class CustomerFileRepository {

    private final String inputFilePath;
    private final String outputFilePath;

    public CustomerFileRepository(String inputFilePath, String outputFilePath) {
        this.inputFilePath = inputFilePath;
        this.outputFilePath = outputFilePath;
    }

    /**
     * Lê todos os registros do arquivo de entrada e os converte em uma lista de objetos CustomerRecord.
     *
     * @return Uma lista de {@link CustomerRecord}.
     * @throws UncheckedIOException se ocorrer um erro de I/O durante a leitura.
     */
    public List<CustomerRecord> readAllCustomers() {
        try (BufferedReader reader = Files.newBufferedReader(Paths.get(inputFilePath))) {
            return reader.lines()
                    .map(this::parseLine)
                    .collect(Collectors.toList());
        } catch (IOException e) {
            System.err.println("** ERROR **: Falha ao ler o arquivo de entrada: " + inputFilePath);
            throw new UncheckedIOException(e);
        }
    }

    /**
     * Cria e retorna um {@link BufferedWriter} para o arquivo de saída.
     * O chamador é responsável por fechar o writer (preferencialmente com try-with-resources).
     *
     * @return Um BufferedWriter para o arquivo de saída.
     * @throws IOException se não for possível criar o writer.
     */
    public BufferedWriter getOutputWriter() throws IOException {
        return Files.newBufferedWriter(Paths.get(outputFilePath));
    }

    /**
     * Escreve um único registro de cliente no writer fornecido.
     *
     * @param writer O writer para o arquivo de saída.
     * @param record O registro do cliente a ser escrito.
     * @throws IOException se ocorrer um erro de I/O durante a escrita.
     */
    public void writeCustomer(BufferedWriter writer, CustomerRecord record) throws IOException {
        String formattedLine = formatRecord(record);
        writer.write(formattedLine);
        writer.newLine();
    }

    /**
     * Converte uma linha de texto de formato fixo em um objeto CustomerRecord.
     * COBOL Copybook: CUSTOMER
     *
     * @param line A linha lida do arquivo.
     * @return Um objeto {@link CustomerRecord}.
     */
    private CustomerRecord parseLine(String line) {
        // Suposição da estrutura do copybook CUSTOMER:
        // 01 CUSTOMER-RECORD.
        //    05 CUST-ID      PIC X(5).
        //    05 CUST-NAME    PIC X(30).
        //    05 CUST-STATE   PIC X(2).
        //    05 FILLER       PIC X(43). (Total 80)
        String customerId = line.substring(0, 5);
        String customerName = line.substring(5, 35);
        String customerState = line.substring(35, 37);
        return new CustomerRecord(customerId, customerName, customerState);
    }

    /**
     * Converte um objeto CustomerRecord em uma string de formato fixo para escrita.
     *
     * @param record O objeto a ser formatado.
     * @return Uma string formatada.
     */
    private String formatRecord(CustomerRecord record) {
        // Usando String.format para preencher com espaços e garantir o comprimento fixo.
        return String.format("%-5s%-30s%-2s%s",
                record.customerId(),
                record.customerName(),
                record.customerState(),
                " ".repeat(43) // FILLER
        );
    }
}

/**
 * Value Object que representa um registro de cliente.
 * Imutável e baseado em valor.
 * <p>
 * COBOL Origin: CUSTOMER copybook record (INFile-Customer-Record, SORTFile-Customer-Record, etc.)
 *
 * @param customerId   ID do cliente (PIC X(5)).
 * @param customerName Nome do cliente (PIC X(30)).
 * @param customerState  Estado do cliente (PIC X(2)), usado como chave de ordenação.
 */
public record CustomerRecord(String customerId, String customerName, String customerState) {
}

/**
 * Value Object para encapsular as estatísticas do processamento.
 * <p>
 * COBOL Origin: WS-File-Counters
 *
 * @param inputRecordsRead      Total de registros lidos do arquivo de entrada.
 * @param sortedRecordsProcessed Total de registros processados após a ordenação.
 * @param outputRecordsWritten   Total de registros escritos no arquivo de saída.
 */
public record ProcessingStats(long inputRecordsRead, long sortedRecordsProcessed, long outputRecordsWritten) {
}

/**
 * Exceção não verificada para encapsular IOExceptions, simplificando o tratamento
 * de erros em lambdas e streams.
 */
final class UncheckedIOException extends java.io.UncheckedIOException {
    public UncheckedIOException(IOException cause) {
        super(cause);
    }
}