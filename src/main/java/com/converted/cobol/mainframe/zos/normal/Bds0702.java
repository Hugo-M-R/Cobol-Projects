package com.converted.cobol.mainframe.zos.normal;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Serviço de aplicação principal que orquestra o processo do programa COBOL BDS0702.
 * <p>
 * Esta classe é o ponto de entrada e coordena a leitura de dados de funcionários,
 * o processamento e a exibição dos resultados, seguindo o fluxo do COBOL original.
 * <p>
 * COBOL Equivalent: 0000-MAINLINE paragraph.
 */
public class Bds0702ApplicationService {

    /**
     * Simula a atribuição de arquivo `ASSIGN TO DA-S-EMPFILE`.
     * Em um ambiente real, isso viria de uma configuração.
     * Para executar, crie um arquivo chamado "EMPFILE.DAT" no diretório de execução.
     */
    private static final String EMPLOYEE_FILE_PATH = "EMPFILE.DAT";

    private final EmployeeFileRepository employeeRepository;
    private final EmployeeDisplayService employeeDisplayService;

    /**
     * Constrói o serviço de aplicação, inicializando suas dependências.
     */
    public Bds0702ApplicationService() {
        this.employeeRepository = new EmployeeFileRepository();
        this.employeeDisplayService = new EmployeeDisplayService();
    }

    /**
     * Ponto de entrada da aplicação Java.
     * Apenas instancia e executa o serviço de aplicação.
     * Nenhuma lógica de negócio deve residir aqui.
     *
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        // Para testar, você pode criar um arquivo EMPFILE.DAT com o seguinte conteúdo:
        // 123456789DOE            JOHN      19800515M
        // 987654321SMITH          JANE      19921123F
        // 555444333PUBLIC         JOE       20010101M
        new Bds0702ApplicationService().run();
    }

    /**
     * Executa o fluxo principal do processo.
     * Equivalente à sequência de PERFORM em 0000-MAINLINE.
     */
    public void run() {
        try {
            // Corresponde a 1000-BOJ (OPEN e primeira READ)
            List<Employee> employees = employeeRepository.loadAllEmployees(EMPLOYEE_FILE_PATH);

            // Corresponde a 2000-PROCESS (loop de processamento e READ subsequentes)
            for (Employee employee : employees) {
                String displayLine = employeeDisplayService.formatForDisplay(employee);
                System.out.println(displayLine);
            }

            // Corresponde a 3000-EOJ (CLOSE é tratado pelo try-with-resources no repositório,
            // e STOP RUN é o fim deste método).
            System.out.println("Processamento concluído.");

        } catch (IOException e) {
            System.err.println("ERRO DE I/O: Não foi possível ler o arquivo de funcionários '" + EMPLOYEE_FILE_PATH + "'. Causa: " + e.getMessage());
        } catch (ParsingException e) {
            System.err.println("ERRO DE PARSING: O arquivo de funcionários contém dados inválidos. Causa: " + e.getMessage());
        }
    }
}

/**
 * Serviço de domínio responsável por regras de negócio relacionadas a funcionários.
 * Neste caso, encapsula a lógica de formatação de dados para exibição.
 */
class EmployeeDisplayService {

    /**
     * Formata os dados de um funcionário para exibição, conforme a lógica do COBOL.
     * <p>
     * COBOL Equivalent: A lógica dentro do parágrafo 2000-PROCESS.
     * {@code DISPLAY EMPFORENAME SPACE EMPSURNAME SPACE '- ' EMPMOB '/' EMPDOB '/' EMPYOB.}
     *
     * @param employee O objeto funcionário a ser formatado.
     * @return Uma string formatada para exibição no console.
     */
    public String formatForDisplay(Employee employee) {
        LocalDate dob = employee.dateOfBirth();
        return String.format("%s %s - %02d/%02d/%d",
                employee.name().forename(),
                employee.name().surname(),
                dob.getMonthValue(),
                dob.getDayOfMonth(),
                dob.getYear()
        );
    }
}

/**
 * Repositório responsável pelo acesso e parsing do arquivo de funcionários (EMPFILE).
 * Abstrai os detalhes de I/O de baixo nível do resto da aplicação.
 * <p>
 * COBOL Equivalent: FILE-CONTROL, FILE SECTION (FD EMPFILE), e as operações OPEN, READ, CLOSE.
 */
class EmployeeFileRepository {

    /**
     * Carrega todos os registros de funcionários do arquivo de dados.
     *
     * @param filePath O caminho para o arquivo de dados.
     * @return Uma lista de objetos {@link Employee}.
     * @throws IOException      Se ocorrer um erro ao ler o arquivo.
     * @throws ParsingException Se um registro no arquivo estiver mal formatado.
     */
    public List<Employee> loadAllEmployees(String filePath) throws IOException {
        Path path = Paths.get(filePath);
        if (!Files.exists(path)) {
            throw new IOException("Arquivo não encontrado: " + filePath);
        }

        try (Stream<String> lines = Files.lines(path)) {
            return lines
                    .filter(line -> !line.trim().isEmpty()) // Ignora linhas em branco
                    .map(this::parseRecord)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            // Encapsula qualquer exceção de parsing em nossa exceção de domínio
            if (e instanceof ParsingException) {
                throw e;
            }
            throw new ParsingException("Falha ao processar o arquivo de funcionários.", e);
        }
    }

    /**
     * Converte uma única linha de texto (um registro de largura fixa) em um objeto Employee.
     *
     * @param line A linha de 43 caracteres do arquivo.
     * @return Um objeto {@link Employee} populado.
     * @throws ParsingException se a linha for inválida.
     */
    private Employee parseRecord(String line) {
        if (line.length() < 43) {
            throw new ParsingException("Registro incompleto encontrado. Esperado 43 caracteres, mas obteve " + line.length() + ". Linha: '" + line + "'", null);
        }

        try {
            // COBOL: 02 EMPSSN              PIC 9(9).
            String ssn = line.substring(0, 9);

            // COBOL: 02 EMPNAME.
            //           03 EMPSURNAME       PIC X(15).
            //           03 EMPFORENAME      PIC X(10).
            String surname = line.substring(9, 24).trim();
            String forename = line.substring(24, 34).trim();
            EmployeeName name = new EmployeeName(forename, surname);

            // COBOL: 02 EMPDATEOFBIRTH.
            //           03 EMPYOB           PIC 9(4).
            //           03 EMPMOB           PIC 99.
            //           03 EMPDOB           PIC 99.
            int year = Integer.parseInt(line.substring(34, 38));
            int month = Integer.parseInt(line.substring(38, 40));
            int day = Integer.parseInt(line.substring(40, 42));
            LocalDate dob = LocalDate.of(year, month, day);

            // COBOL: 02 EMPGENDER           PIC X.
            char gender = line.charAt(42);

            return new Employee(ssn, name, dob, gender);

        } catch (NumberFormatException | DateTimeParseException | StringIndexOutOfBoundsException e) {
            throw new ParsingException("Formato de dados inválido na linha: '" + line + "'", e);
        }
    }
}

/**
 * Representa um funcionário. É um Value Object (ou Entidade simples) imutável.
 * <p>
 * COBOL Equivalent: 01 EMPDETAILS record.
 *
 * @param socialSecurityNumber Corresponde a EMPSSN.
 * @param name                 Corresponde ao grupo EMPNAME.
 * @param dateOfBirth          Corresponde ao grupo EMPDATEOFBIRTH.
 * @param gender               Corresponde a EMPGENDER.
 */
record Employee(
        String socialSecurityNumber,
        EmployeeName name,
        LocalDate dateOfBirth,
        char gender
) {
}

/**
 * Representa o nome de um funcionário como um Value Object imutável.
 * <p>
 * COBOL Equivalent: 02 EMPNAME group item.
 *
 * @param forename Corresponde a EMPFORENAME.
 * @param surname  Corresponde a EMPSURNAME.
 */
record EmployeeName(String forename, String surname) {
}

/**
 * Exceção customizada para erros que ocorrem durante o parsing do arquivo de dados.
 */
class ParsingException extends RuntimeException {
    public ParsingException(String message, Throwable cause) {
        super(message, cause);
    }
}