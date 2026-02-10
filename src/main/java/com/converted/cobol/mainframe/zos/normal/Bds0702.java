package com.converted.cobol.mainframe.zos.normal;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

// --- Main Application Service ---

/**
 * Serviço de aplicação principal que orquestra o processo de leitura e exibição
 * de detalhes de funcionários, convertendo a lógica do programa COBOL BDS0702.
 * Este serviço segue o fluxo: inicializar, processar em lote e finalizar.
 */
public class Bds0702ApplicationService {

    // O nome do arquivo de entrada, correspondente a 'EMPFILE' no COBOL.
    // Em uma aplicação real, isso viria de um arquivo de configuração.
    private static final String EMPLOYEE_FILE_PATH = "EMPFILE.DAT";

    private final EmployeeRepository employeeRepository;
    private final EmployeeReportService employeeReportService;

    /**
     * Construtor padrão que inicializa as dependências internas.
     * Em um sistema maior, isso seria feito por um framework de injeção de dependência.
     */
    public Bds0702ApplicationService() {
        this.employeeRepository = new EmployeeRepository(EMPLOYEE_FILE_PATH);
        this.employeeReportService = new EmployeeReportService();
    }

    /**
     * Ponto de entrada principal da aplicação.
     * Apenas cria uma instância do serviço de aplicação e executa o processo.
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        // Método auxiliar para criar um arquivo de dados de exemplo para que o programa
        // possa ser executado de forma autônoma. Não faz parte da lógica de negócio.
        createSampleInputFile();

        Bds0702ApplicationService app = new Bds0702ApplicationService();
        app.run();
    }

    /**
     * Orquestra o fluxo principal da aplicação, espelhando a PROCEDURE DIVISION.
     * Corresponde ao parágrafo '0000-MAINLINE' do COBOL.
     */
    public void run() {
        try {
            // Corresponde a 'PERFORM 1000-BOJ'
            initializeProcessing();

            // Corresponde a 'PERFORM 2000-PROCESS UNTIL WS-EOF = 'Y''
            processAllEmployees();

        } catch (IOException e) {
            System.err.println("ERRO: Falha ao processar o arquivo de funcionários: " + e.getMessage());
        } finally {
            // Corresponde a 'PERFORM 3000-EOJ'
            finalizeProcessing();
        }
    }

    /**
     * Prepara os recursos necessários para o processamento.
     * Corresponde ao parágrafo '1000-BOJ'.
     * @throws IOException se houver um erro ao abrir o arquivo.
     */
    private void initializeProcessing() throws IOException {
        employeeRepository.open();
        // A leitura inicial do COBOL é tratada pelo loop no método processAllEmployees.
    }

    /**
     * Processa todos os funcionários do repositório, um por um, até o fim do arquivo.
     * Corresponde ao loop 'PERFORM 2000-PROCESS UNTIL WS-EOF = 'Y''.
     * @throws IOException Se ocorrer um erro de I/O durante a leitura.
     */
    private void processAllEmployees() throws IOException {
        Optional<Employee> employeeOpt;
        // O loop continua enquanto 'readNext' retornar um funcionário.
        // Isso substitui a verificação da flag 'WS-EOF'.
        while ((employeeOpt = employeeRepository.readNext()).isPresent()) {
            Employee employee = employeeOpt.get();
            // Lógica do parágrafo '2000-PROCESS'
            employeeReportService.displayEmployeeSummary(employee);
        }
    }

    /**
     * Libera os recursos utilizados durante o processamento.
     * Corresponde ao parágrafo '3000-EOJ'.
     */
    private void finalizeProcessing() {
        employeeRepository.close();
        // Corresponde a 'STOP RUN'. O método simplesmente termina.
    }

    /**
     * Método auxiliar para criar um arquivo de dados de exemplo para que o programa possa ser executado.
     */
    private static void createSampleInputFile() {
        Path path = Paths.get(EMPLOYEE_FILE_PATH);
        if (!Files.exists(path)) {
            System.out.println("Arquivo de entrada não encontrado. Criando um arquivo de exemplo: " + EMPLOYEE_FILE_PATH);
            try {
                // Layout: SSN(9), SURNAME(15), FORENAME(10), YOB(4), MOB(2), DOB(2), GENDER(1) = 43 chars
                String line1 = "123456789DOE            JOHN      19800515M";
                String line2 = "987654321SMITH          JANE      19921122F";
                String line3 = "555001111BROWN          CHARLIE   20010130M";
                Files.write(path, (line1 + "\n" + line2 + "\n" + line3).getBytes());
            } catch (IOException e) {
                System.err.println("Falha ao criar o arquivo de exemplo: " + e.getMessage());
            }
        }
    }
}

// --- Domain Entity ---

/**
 * Representa a entidade Funcionário (Employee).
 * Corresponde à estrutura de registro '01 EMPDETAILS' na FILE SECTION.
 * Usado como um 'record' Java 21 para imutabilidade e concisão.
 *
 * @param ssn         Número de Segurança Social (EMPSSN).
 * @param surname     Sobrenome (EMPSURNAME).
 * @param forename    Nome (EMPFORENAME).
 * @param dateOfBirth Data de nascimento (EMPDATEOFBIRTH).
 * @param gender      Gênero (EMPGENDER).
 */
record Employee(
    String ssn,
    String surname,
    String forename,
    LocalDate dateOfBirth,
    char gender
) {}

// --- Infrastructure: Repository / File Handler ---

/**
 * Responsável pelo acesso e manipulação do arquivo de funcionários (EMPFILE).
 * Encapsula os detalhes de I/O, como abrir, ler, parsear e fechar o arquivo.
 */
class EmployeeRepository {

    private final String filePath;
    private BufferedReader reader;

    /**
     * Constrói o repositório com o caminho para o arquivo de dados.
     * @param filePath O caminho do arquivo a ser lido.
     */
    public EmployeeRepository(String filePath) {
        this.filePath = filePath;
    }

    /**
     * Abre o arquivo de funcionários para leitura.
     * Corresponde a 'OPEN INPUT EMPFILE' do parágrafo 1000-BOJ.
     * @throws IOException Se o arquivo não puder ser aberto.
     */
    public void open() throws IOException {
        this.reader = new BufferedReader(new FileReader(filePath));
    }

    /**
     * Lê o próximo registro do arquivo e o converte em um objeto Employee.
     * Corresponde a 'READ EMPFILE AT END...'.
     *
     * @return um {@link Optional} contendo o próximo {@link Employee} se houver,
     *         ou um {@link Optional#empty()} se o fim do arquivo for alcançado (AT END).
     * @throws IOException Se ocorrer um erro de I/O.
     */
    public Optional<Employee> readNext() throws IOException {
        String line = reader.readLine();
        if (line == null) {
            return Optional.empty(); // Fim do arquivo (AT END), equivalente a mover 'Y' para WS-EOF.
        }
        return Optional.of(parseRecord(line));
    }

    /**
     * Fecha o leitor de arquivo.
     * Corresponde a 'CLOSE EMPFILE' do parágrafo 3000-EOJ.
     */
    public void close() {
        if (reader != null) {
            try {
                reader.close();
            } catch (IOException e) {
                System.err.println("Aviso: Erro ao fechar o arquivo: " + e.getMessage());
            }
        }
    }

    /**
     * Analisa uma linha de texto de tamanho fixo e a converte em um objeto Employee.
     * Esta é a lógica de mapeamento do layout do registro COBOL para o objeto Java.
     *
     * @param line A linha de 43 caracteres do arquivo.
     * @return Um objeto Employee preenchido.
     */
    private Employee parseRecord(String line) {
        // Garante que a linha tenha o comprimento esperado para evitar exceções.
        if (line.length() < 43) {
            line = String.format("%-43s", line);
        }

        // Extrai os campos com base no layout do COBOL
        // 01  EMPDETAILS.
        //     02 EMPSSN              PIC 9(9).      -> Posições 1-9
        //     02 EMPNAME.
        //        03 EMPSURNAME       PIC X(15).     -> Posições 10-24
        //        03 EMPFORENAME      PIC X(10).     -> Posições 25-34
        //     02 EMPDATEOFBIRTH.
        //        03 EMPYOB           PIC 9(4).      -> Posições 35-38
        //        03 EMPMOB           PIC 99.        -> Posições 39-40
        //        03 EMPDOB           PIC 99.        -> Posições 41-42
        //     02 EMPGENDER           PIC X.         -> Posição 43
        String ssn = line.substring(0, 9);
        String surname = line.substring(9, 24).trim();
        String forename = line.substring(24, 34).trim();
        int year = Integer.parseInt(line.substring(34, 38));
        int month = Integer.parseInt(line.substring(38, 40));
        int day = Integer.parseInt(line.substring(40, 42));
        LocalDate dateOfBirth = LocalDate.of(year, month, day);
        char gender = line.charAt(42);

        return new Employee(ssn, surname, forename, dateOfBirth, gender);
    }
}

// --- Domain/Application Service ---

/**
 * Serviço responsável por tarefas relacionadas a relatórios de funcionários.
 * Neste caso, ele encapsula a lógica de formatação e exibição dos detalhes
 * de um funcionário, correspondendo à instrução 'DISPLAY' no COBOL.
 */
class EmployeeReportService {

    /**
     * Formata e exibe um resumo dos detalhes de um funcionário no console.
     * Corresponde a: 'DISPLAY EMPFORENAME SPACE EMPSURNAME SPACE '- '
     *                EMPMOB '/' EMPDOB '/' EMPYOB.'
     *
     * @param employee O funcionário cujos detalhes serão exibidos.
     */
    public void displayEmployeeSummary(Employee employee) {
        // Formata a data para replicar o formato MM/DD/YYYY do COBOL
        String formattedDate = String.format("%02d/%02d/%04d",
            employee.dateOfBirth().getMonthValue(),
            employee.dateOfBirth().getDayOfMonth(),
            employee.dateOfBirth().getYear()
        );

        String output = String.format("%s %s - %s",
            employee.forename(),
            employee.surname(),
            formattedDate
        );
        System.out.println(output);
    }
}