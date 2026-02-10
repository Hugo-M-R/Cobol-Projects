package com.converted.cobol.mainframe.zos.internal_sort;

import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Serviço de aplicação principal que orquestra o processo de filtragem e
 * ordenação de clientes, replicando a lógica do programa COBOL SORT4F.
 * <p>
 * Este serviço coordena a leitura de dados, a aplicação de regras de negócio
 * (filtragem e ordenação) e a escrita do resultado final.
 *
 * @see #run() O método que executa o fluxo principal.
 */
public class Sort4fApplicationService {

    private final CustomerFileHandler customerFileHandler;
    private final CustomerProcessingService customerProcessingService;

    /**
     * Constrói o serviço de aplicação, inicializando suas dependências.
     * Na vida real, isso seria feito por um framework de injeção de dependência.
     */
    public Sort4fApplicationService() {
        this.customerFileHandler = new CustomerFileHandler();
        this.customerProcessingService = new CustomerProcessingService();
    }

    /**
     * Ponto de entrada para a execução da lógica de negócio.
     * Este método é o equivalente ao parágrafo '0000-Mainline' do COBOL.
     */
    public void run() {
        // Equivalente a 1000-Begin-Job
        System.out.println("1000-Begin-Job: Iniciando o processo.");
        ProcessStatistics stats = new ProcessStatistics();

        try {
            // O processo de SORT com INPUT e OUTPUT PROCEDURE é traduzido em três etapas:
            // 1. Ler todos os dados de entrada.
            List<Customer> inputCustomers = customerFileHandler.readAllCustomers("INFILE");
            stats.setRecordsRead(inputCustomers.size());
            System.out.println("Lidos " + stats.getRecordsRead() + " registros do arquivo de entrada.");

            // 2. Executar a lógica do "INPUT PROCEDURE": filtrar e preparar para ordenação.
            // Equivalente aos parágrafos 2100-Input-Procedure e 2110-Process-INFile-Record.
            List<Customer> customersToSort = customerProcessingService.filterEligibleCustomers(inputCustomers);
            stats.setRecordsForSort(customersToSort.size());
            System.out.println(stats.getRecordsForSort() + " registros selecionados para ordenação (após filtro).");

            // 3. Executar a ordenação (o próprio 'SORT ON ASCENDING KEY').
            List<Customer> sortedCustomers = customerProcessingService.sortCustomersByPostalCode(customersToSort);

            // 4. Executar a lógica do "OUTPUT PROCEDURE": processar e escrever os dados ordenados.
            // Equivalente aos parágrafos 2200-Output-Procedure e 2210-Process-OUTFile-Record.
            customerFileHandler.writeAllCustomers("OUTFILE", sortedCustomers);
            stats.setRecordsWritten(sortedCustomers.size());
            System.out.println("Escritos " + stats.getRecordsWritten() + " registros no arquivo de saída.");

        } catch (Exception e) {
            // Tratamento de erro genérico, similar aos DISPLAYs de erro do COBOL.
            System.err.println("** ERRO **: Ocorreu uma falha inesperada durante o processamento.");
            e.printStackTrace();
        } finally {
            // Equivalente a 3000-End-Job
            System.out.println("3000-End-Job: Processo finalizado.");
            System.out.println("Estatísticas finais: " + stats);
        }
    }

    /**
     * Método principal da aplicação. Apenas instancia e executa o serviço.
     *
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        new Sort4fApplicationService().run();
    }
}

/**
 * Serviço de domínio responsável por encapsular as regras de negócio
 * relacionadas ao processamento de clientes.
 * <p>
 * Contém a lógica de filtragem e ordenação que estava nos parágrafos
 * da PROCEDURE DIVISION do COBOL.
 */
class CustomerProcessingService {

    private static final Set<String> EXCLUDED_STATES = Set.of("Illinois", "New York");

    /**
     * Filtra uma lista de clientes, retornando apenas aqueles que são elegíveis
     * para o processamento.
     * <p>
     * Esta lógica é extraída do parágrafo '2110-Process-INFile-Record'.
     * A regra é: clientes dos estados "Illinois" ou "New York" são excluídos.
     *
     * @param customers A lista de clientes a ser filtrada.
     * @return Uma nova lista contendo apenas os clientes elegíveis.
     */
    public List<Customer> filterEligibleCustomers(List<Customer> customers) {
        return customers.stream()
                .filter(this::isEligible)
                .collect(Collectors.toList());
    }

    /**
     * Ordena uma lista de clientes pelo código postal em ordem ascendente.
     * <p>
     * Esta é a implementação da cláusula 'ON ASCENDING KEY SORTFile-Cust-Postal-Code'
     * do comando SORT.
     *
     * @param customers A lista de clientes a ser ordenada.
     * @return Uma nova lista de clientes ordenada pelo código postal.
     */
    public List<Customer> sortCustomersByPostalCode(List<Customer> customers) {
        return customers.stream()
                .sorted(Comparator.comparing(Customer::postalCode))
                .collect(Collectors.toList());
    }

    /**
     * Verifica se um cliente individual é elegível com base em seu estado.
     *
     * @param customer O cliente a ser verificado.
     * @return {@code true} se o cliente não for de um estado excluído, {@code false} caso contrário.
     */
    private boolean isEligible(Customer customer) {
        // A lógica `IF INFile-Cust-State = "Illinois" OR "New York"` é invertida aqui,
        // pois o stream.filter mantém os elementos para os quais o predicado retorna true.
        return !EXCLUDED_STATES.contains(customer.state());
    }
}

/**
 * Representa um cliente. É um Value Object (usando record do Java) pois não possui
 * identidade própria neste contexto, apenas agrupa valores.
 * <p>
 * Corresponde à estrutura do registro 'CUSTOMER' definida nos copybooks do COBOL.
 *
 * @param id          Identificador do cliente.
 * @param name        Nome do cliente.
 * @param state       Estado de residência do cliente (ex: "California").
 * @param postalCode  Código postal do cliente.
 */
record Customer(int id, String name, String state, String postalCode) {
    /**
     * Converte o objeto Customer para um formato de string de linha de arquivo,
     * simulando um registro de layout fixo.
     *
     * @return Uma string formatada representando o registro do cliente.
     */
    public String toFileRecord() {
        return String.format("ID: %-5d | Nome: %-20s | Estado: %-15s | CEP: %-10s",
                id, name, state, postalCode);
    }
}

/**
 * Classe auxiliar responsável por toda a interação com o sistema de arquivos.
 * Abstrai as operações de leitura (READ) e escrita (WRITE) dos arquivos.
 * <p>
 * Para este exemplo, os arquivos são simulados com dados em memória para
 * tornar o código autossuficiente e executável sem arquivos externos.
 */
class CustomerFileHandler {

    /**
     * Simula a leitura do arquivo de entrada 'INFile'.
     * Corresponde ao parágrafo '5000-Read-INFile' executado em loop.
     *
     * @param fileName O nome lógico do arquivo (não utilizado na simulação).
     * @return Uma lista de objetos Customer lidos do "arquivo".
     */
    public List<Customer> readAllCustomers(String fileName) {
        System.out.println("Simulando leitura do arquivo: " + fileName);
        // Dados de exemplo para simular o INFILE
        return List.of(
                new Customer(101, "John Smith", "California", "90210"),
                new Customer(102, "Jane Doe", "New York", "10001"), // Será filtrado
                new Customer(103, "Peter Jones", "Florida", "33101"),
                new Customer(104, "Sue White", "Illinois", "60601"), // Será filtrado
                new Customer(105, "David Green", "Texas", "75001"),
                new Customer(106, "Mary Brown", "California", "90001"),
                new Customer(107, "Chris Black", "Arizona", "85001")
        );
    }

    /**
     * Simula a escrita dos dados processados no arquivo de saída 'OUTFile'.
     * Corresponde ao parágrafo '6000-Write-OutFile'.
     *
     * @param fileName   O nome lógico do arquivo (não utilizado na simulação).
     * @param customers  A lista de clientes a serem escritos.
     */
    public void writeAllCustomers(String fileName, List<Customer> customers) {
        System.out.println("\nSimulando escrita no arquivo: " + fileName);
        System.out.println("=====================================================================");
        if (customers.isEmpty()) {
            System.out.println("Nenhum registro para escrever.");
        } else {
            customers.forEach(customer -> System.out.println(customer.toFileRecord()));
        }
        System.out.println("=====================================================================");
    }
}

/**
 * Um simples contêiner de dados para manter as estatísticas do processo,
 * similar às variáveis em 'WS-File-Counters' no COBOL.
 */
class ProcessStatistics {
    private int recordsRead = 0;
    private int recordsForSort = 0;
    private int recordsWritten = 0;

    public int getRecordsRead() {
        return recordsRead;
    }

    public void setRecordsRead(int recordsRead) {
        this.recordsRead = recordsRead;
    }

    public int getRecordsForSort() {
        return recordsForSort;
    }

    public void setRecordsForSort(int recordsForSort) {
        this.recordsForSort = recordsForSort;
    }

    public int getRecordsWritten() {
        return recordsWritten;
    }

    public void setRecordsWritten(int recordsWritten) {
        this.recordsWritten = recordsWritten;
    }

    @Override
    public String toString() {
        return "Registros Lidos: " + recordsRead +
                ", Registros para Ordenação: " + recordsForSort +
                ", Registros Escritos: " + recordsWritten;
    }
}