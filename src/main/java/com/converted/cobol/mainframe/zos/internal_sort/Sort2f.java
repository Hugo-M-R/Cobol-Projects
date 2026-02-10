package com.converted.cobol.mainframe.zos.internal_sort;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;

/**
 * Serviço de aplicação principal para a conversão do programa COBOL SORT2F.
 * Esta classe orquestra todo o processo de leitura, filtragem, ordenação
 * e escrita de dados de clientes, seguindo a lógica do programa original,
 * mas utilizando um design orientado a objetos.
 *
 * Corresponde ao parágrafo 0000-Mainline do COBOL.
 */
public class Sort2fApplicationService {

    private static final String IN_FILE_PATH = "INFILE.DAT";
    private static final String OUT_FILE_PATH = "OUTFILE.DAT";

    private final CustomerFileHandler fileHandler;
    private final CustomerFilterService filterService;

    /**
     * Constrói o serviço de aplicação e inicializa suas dependências (serviços e handlers).
     */
    public Sort2fApplicationService() {
        this.fileHandler = new CustomerFileHandler();
        this.filterService = new CustomerFilterService();
    }

    /**
     * O ponto de entrada principal para a lógica da aplicação, análogo ao
     * procedimento principal do programa COBOL.
     */
    public void run() {
        // Corresponde a 1000-Begin-Job
        beginJob();

        // Corresponde a 2000-Process
        boolean success = processAndSortData();

        // Corresponde a 3000-End-Job
        endJob(success);
    }

    /**
     * Simula o parágrafo 1000-Begin-Job.
     * Exibe uma mensagem de início. A abertura de arquivos é tratada de forma mais
     * moderna pelo processamento de streams (try-with-resources).
     */
    private void beginJob() {
        System.out.println("1000-Begin-Job: Iniciando o processo SORT2F.");
    }

    /**
     * Orquestra a lógica principal de ordenação, espelhando o verbo COBOL SORT
     * com uma INPUT PROCEDURE e a cláusula GIVING.
     *
     * @return {@code true} se o processo for concluído com sucesso, {@code false} caso contrário.
     */
    private boolean processAndSortData() {
        System.out.println("2000-Process: Iniciando a operação de ordenação.");
        
        // Contadores para mimetizar WS-File-Counters
        AtomicLong inputFileReadCount = new AtomicLong(0);
        
        try (Stream<Customer> customerStream = fileHandler.readCustomers(IN_FILE_PATH)) {
            
            // O pipeline de streams mimetiza a INPUT PROCEDURE.
            // Cada etapa é processada de forma "lazy" (preguiçosa).
            List<Customer> sortedCustomers = customerStream
                // Corresponde a 5000-Read-INFile (incremento do contador)
                .peek(customer -> inputFileReadCount.incrementAndGet())
                // Corresponde a 2110-Process-INFile-Record (lógica de filtragem)
                .filter(filterService::isEligibleForSorting)
                // Corresponde a 'ON ASCENDING KEY SORTFILE-Cust-City'
                .sorted(Comparator.comparing(Customer::city))
                // Coleta os resultados, que é o passo final antes do 'GIVING'
                .toList();

            // Corresponde a 'GIVING OUTFILE'
            fileHandler.writeCustomers(OUT_FILE_PATH, sortedCustomers);

            System.out.println("Ordenação concluída com sucesso.");
            System.out.println("Registros lidos de INFILE: " + inputFileReadCount.get());
            System.out.println("Registros escritos em OUTFILE: " + sortedCustomers.size());
            
            // Corresponde a SORT-RETURN = 0
            return true;

        } catch (IOException e) {
            // Corresponde a SORT-RETURN > 0 ou um erro de status de arquivo
            System.err.println("*** WARNING ***");
            System.err.println("  SORT FAILED  ");
            System.err.println("Erro durante o processamento do arquivo: " + e.getMessage());
            return false;
        }
    }

    /**
     * Simula o parágrafo 3000-End-Job.
     * Exibe uma mensagem final.
     * @param success O status do processo anterior.
     */
    private void endJob(boolean success) {
        System.out.println("3000-End-Job: ");
        if (success) {
            System.out.println("Processo finalizado normalmente.");
        } else {
            System.out.println("Processo finalizado com erros.");
        }
    }

    /**
     * O método main, atuando como ponto de entrada do programa.
     * Ele cria uma instância do serviço de aplicação e o executa.
     * Nenhuma lógica de negócio é colocada aqui.
     *
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        // Para tornar este exemplo executável, criamos um arquivo de entrada fictício.
        createDummyInputFile();
        
        new Sort2fApplicationService().run();
    }
    
    /**
     * Método auxiliar para criar um arquivo INFILE.DAT fictício para fins de teste.
     */
    private static void createDummyInputFile() {
        List<String> lines = List.of(
            "10001John Smith       Illinois       Chicago        ",
            "10002Jane Doe         California     Los Angeles    ",
            "10003Peter Jones      New York       New York City  ",
            "10004Sue Miller       Texas          Austin         ",
            "10005David Brown      California     San Diego      ",
            "10006Emily White      Florida        Miami          ",
            "10007Chris Green      Illinois       Springfield    ",
            "10008Pat Taylor       Texas          Houston        "
        );
        try {
            Files.write(Paths.get(IN_FILE_PATH), lines);
            System.out.println("Arquivo fictício INFILE.DAT criado para demonstração.");
        } catch (IOException e) {
            System.err.println("Não foi possível criar o arquivo de entrada fictício: " + e.getMessage());
        }
    }
}

/**
 * Representa um registro de cliente, atuando como um Value Object.
 * Esta classe é imutável e corresponde ao layout do registro CUSTOMER
 * usado em INFile, SORTFile e OUTFile.
 *
 * @param id ID do Cliente.
 * @param name Nome do Cliente.
 * @param state Estado do Cliente.
 * @param city Cidade do Cliente, usada como chave de ordenação.
 */
record Customer(String id, String name, String state, String city) {
    // O 'record' Java 21 fornece construtor, getters, equals, hashCode e toString automaticamente.
}

/**
 * Um Serviço de Domínio responsável por encapsular as regras de negócio
 * para filtrar clientes antes da operação de ordenação.
 */
class CustomerFilterService {

    private static final Set<String> EXCLUDED_STATES = Set.of("Illinois", "New York");

    /**
     * Determina se um cliente deve ser incluído no processo de ordenação.
     * Este método implementa a lógica do parágrafo COBOL 2110-Process-INFile-Record.
     * Clientes de "Illinois" ou "New York" são excluídos.
     *
     * @param customer O cliente a ser verificado.
     * @return {@code true} se o cliente deve ser processado e ordenado, {@code false} caso contrário.
     */
    public boolean isEligibleForSorting(Customer customer) {
        // A lógica COBOL era: IF state = "Illinois" OR "New York" não faz nada, ELSE move para sort.
        // Isso é equivalente a incluir o cliente se seu estado NÃO estiver na lista de excluídos.
        return !EXCLUDED_STATES.contains(customer.state());
    }
}

/**
 * Lida com as operações de entrada/saída de arquivos para os dados do Cliente.
 * Esta classe encapsula os detalhes de baixo nível da leitura do INFILE
 * e da escrita no OUTFILE, abstraindo-os da lógica de negócio.
 */
class CustomerFileHandler {

    // Assumindo um formato de largura fixa baseado em um copybook CUSTOMER hipotético.
    // ID:    1-5   (5 caracteres)
    // Name:  6-25  (20 caracteres)
    // State: 26-40 (15 caracteres)
    // City:  41-55 (15 caracteres)

    /**
     * Analisa (parse) uma única linha de string de largura fixa em um objeto Customer.
     * @param line A linha de string do arquivo de entrada.
     * @return Um novo objeto Customer.
     */
    private Customer parseCustomer(String line) {
        // Usa substring e trim para extrair os campos. Adiciona preenchimento por segurança.
        String paddedLine = String.format("%-55s", line);
        String id = paddedLine.substring(0, 5).trim();
        String name = paddedLine.substring(5, 25).trim();
        String state = paddedLine.substring(25, 40).trim();
        String city = paddedLine.substring(40, 55).trim();
        return new Customer(id, name, state, city);
    }

    /**
     * Formata um objeto Customer em uma única linha de string de largura fixa.
     * @param customer O objeto Customer a ser formatado.
     * @return Uma linha de string formatada para o arquivo de saída.
     */
    private String formatCustomer(Customer customer) {
        return String.format("%-5s%-20s%-15s%-15s",
            customer.id(),
            customer.name(),
            customer.state(),
            customer.city());
    }

    /**
     * Lê o arquivo de entrada e retorna um stream de objetos Customer.
     * Corresponde à lógica 'OPEN INPUT INFile' e 'READ INFile' repetida.
     *
     * @param filePath O caminho para o arquivo de entrada.
     * @return Um Stream de objetos Customer.
     * @throws IOException se ocorrer um erro de I/O ao abrir ou ler o arquivo.
     */
    public Stream<Customer> readCustomers(String filePath) throws IOException {
        Path path = Paths.get(filePath);
        // Files.lines fornece um Stream preenchido de forma "lazy", o que é eficiente.
        return Files.lines(path).map(this::parseCustomer);
    }

    /**
     * Escreve uma lista de objetos Customer no arquivo de saída.
     * Corresponde à cláusula 'GIVING OUTFILE' do verbo SORT.
     *
     * @param filePath O caminho para o arquivo de saída.
     * @param customers A lista de clientes a ser escrita.
     * @throws IOException se ocorrer um erro de I/O ao escrever no arquivo.
     */
    public void writeCustomers(String filePath, List<Customer> customers) throws IOException {
        Path path = Paths.get(filePath);
        List<String> lines = customers.stream()
                                      .map(this::formatCustomer)
                                      .toList();
        Files.write(path, lines);
    }
}