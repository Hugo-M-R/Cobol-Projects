package com.converted.cobol.mainframe.zos.normal;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Serviço de aplicação principal que orquestra o fluxo do programa COBOL BDS0702.
 * Responsável por inicializar os serviços, ler os dados dos funcionários e processá-los.
 * Esta classe substitui a lógica de controle de alto nível da PROCEDURE DIVISION.
 */
public class Bds0702ApplicationService {

    private final EmployeeRepository employeeRepository;
    private final EmployeeProcessingService employeeProcessingService;

    // Simula o DD NAME 'EMPFILE' que seria definido no JCL.
    private static final String EMPLOYEE_FILE_PATH = "EMPFILE.DAT";

    /**
     * Constrói o serviço de aplicação injetando suas dependências (serviços e repositórios).
     */
    public Bds0702ApplicationService() {
        this.employeeRepository = new EmployeeRepository();
        this.employeeProcessingService = new EmployeeProcessingService();
    }

    /**
     * Ponto de entrada principal da aplicação Java.
     * A única responsabilidade deste método é instanciar e executar o serviço de aplicação.
     * Nenhuma lógica de negócio deve ser colocada aqui.
     *
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        new Bds0702ApplicationService().run();
    }

    /**
     * Executa o fluxo principal da aplicação, espelhando a PROCEDURE DIVISION do COBOL.
     * Corresponde ao parágrafo 0000-MAINLINE.
     */
    public void run() {
        try {
            // Corresponde a 1000-BOJ (Begin of Job)
            List<Employee> employees = initializeAndLoadData();

            // Corresponde ao loop PERFORM 2000-PROCESS UNTIL WS-EOF = 'Y'
            processAllEmployees(employees);

            // Corresponde a 3000-EOJ (End of Job)
            finalizeProcessing();

        } catch (IOException e) {
            System.err.println("ERRO FATAL: Falha ao ler o arquivo de entrada: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("ERRO FATAL: Ocorreu um erro inesperado durante o processamento: " + e.getMessage());
        }
    }

    /**
     * Orquestra a inicialização e o carregamento de dados.
     * @return Uma lista de entidades Employee.
     * @throws IOException se ocorrer um erro de I/O.
     */
    private List<Employee> initializeAndLoadData() throws IOException {
        System.out.println("Iniciando leitura do arquivo: " + EMPLOYEE_FILE_PATH);
        return employeeRepository.findAll(EMPLOYEE_FILE_PATH);
    }

    /**
     * Itera sobre a lista de funcionários e invoca o serviço de processamento para cada um.
     * @param employees A lista de funcionários a ser processada.
     */
    private void processAllEmployees(List<Employee> employees) {
        System.out.println("Iniciando processamento dos registros de funcionários...");
        for (Employee employee : employees) {
            employeeProcessingService.processAndDisplayEmployee(employee);
        }
    }

    /**
     * Executa as tarefas de finalização. No COBOL original, isso envolvia fechar arquivos.
     * Em Java, com try-with-resources, o fechamento é automático, então este método
     * apenas sinaliza a conclusão bem-sucedida.
     */
    private void finalizeProcessing() {
        System.out.println("Processamento concluído com sucesso.");
    }
}

/**
 * Entidade de domínio que representa um funcionário (Employee).
 * Mapeia a estrutura do registro EMPDETAILS da FILE SECTION do COBOL.
 * Implementado como um 'record' Java 21 para imutabilidade e concisão.
 *
 * <p><b>Origem COBOL:</b></p>
 * <pre>
 * 01  EMPDETAILS.
 *     02 EMPSSN              PIC 9(9).
 *     02 EMPNAME.
 *        03 EMPSURNAME       PIC X(15).
 *        03 EMPFORENAME      PIC X(10).
 *     02 EMPDATEOFBIRTH.
 *        03 EMPYOB           PIC 9(4).
 *        03 EMPMOB           PIC 99.
 *        03 EMPDOB           PIC 99.
 *     02 EMPGENDER           PIC X.
 * </pre>
 */
record Employee(
    String ssn,
    String surname,
    String forename,
    LocalDate dateOfBirth,
    char gender
) {}

/**
 * Repositório responsável pelo acesso aos dados dos funcionários.
 * Encapsula toda a lógica de I/O (leitura e parsing) do arquivo de entrada (EMPFILE),
 * isolando a lógica de negócio dos detalhes de acesso a arquivos.
 */
class EmployeeRepository {

    private static final int RECORD_LENGTH = 43;

    /**
     * Lê todos os registros do arquivo de funcionários e os converte em uma lista de entidades Employee.
     * Substitui a lógica de OPEN, READ e CLOSE do arquivo EMPFILE.
     *
     * @param filePath O caminho para o arquivo de dados.
     * @return Uma lista de objetos Employee.
     * @throws IOException se o arquivo não puder ser lido.
     */
    public List<Employee> findAll(String filePath) throws IOException {
        // O uso de try-with-resources garante que o stream (e o arquivo subjacente) seja fechado,
        // espelhando a lógica de 3000-EOJ (CLOSE EMPFILE).
        try (Stream<String> lines = Files.lines(Paths.get(filePath))) {
            return lines
                .filter(line -> !line.isBlank() && line.length() >= RECORD_LENGTH)
                .map(this::parseEmployeeRecord)
                .collect(Collectors.toList());
        }
    }

    /**
     * Converte uma única linha do arquivo (um registro de funcionário) em um objeto Employee.
     * Esta é a implementação da estrutura de registro EMPDETAILS.
     *
     * @param record A linha de texto do arquivo.
     * @return Um objeto Employee.
     * @throws IllegalArgumentException se o registro for malformado.
     */
    private Employee parseEmployeeRecord(String record) {
        try {
            // Extração de campos baseada no layout COBOL (PIC) usando posições 0-based.
            String ssn = record.substring(0, 9);
            String surname = record.substring(9, 24);
            String forename = record.substring(24, 34);

            int year = Integer.parseInt(record.substring(34, 38));
            int month = Integer.parseInt(record.substring(38, 40));
            int day = Integer.parseInt(record.substring(40, 42));
            LocalDate dateOfBirth = LocalDate.of(year, month, day);

            char gender = record.charAt(42);

            return new Employee(ssn, surname, forename, dateOfBirth, gender);
        } catch (NumberFormatException | DateTimeParseException | StringIndexOutOfBoundsException e) {
            String errorMessage = "Registro inválido no arquivo: '" + record + "'. Causa: " + e.getMessage();
            System.err.println(errorMessage);
            // Lança uma exceção para interromper o processamento em caso de dado inválido,
            // uma prática mais segura do que ignorar silenciosamente.
            throw new IllegalArgumentException(errorMessage, e);
        }
    }
}

/**
 * Serviço de domínio que contém a lógica de negócio para processar um funcionário.
 * Encapsula a lógica do parágrafo 2000-PROCESS do COBOL.
 */
class EmployeeProcessingService {

    /**
     * Processa um único funcionário e exibe suas informações formatadas no console.
     *
     * <p><b>Origem COBOL:</b></p>
     * <pre>
     * 2000-PROCESS.
     *     DISPLAY EMPFORENAME SPACE EMPSURNAME SPACE '- '
     *  -    EMPMOB '/' EMPDOB '/' EMPYOB.
     * </pre>
     *
     * @param employee A entidade funcionário a ser processada.
     */
    public void processAndDisplayEmployee(Employee employee) {
        // O COBOL DISPLAY automaticamente remove espaços à direita. O trim() faz o mesmo.
        String forename = employee.forename().trim();
        String surname = employee.surname().trim();

        // Formata a data no formato MM/DD/YYYY, replicando a concatenação do COBOL.
        String formattedDate = String.format("%02d/%02d/%d",
            employee.dateOfBirth().getMonthValue(),
            employee.dateOfBirth().getDayOfMonth(),
            employee.dateOfBirth().getYear());

        String output = String.format("%s %s - %s", forename, surname, formattedDate);

        System.out.println(output);
    }
}