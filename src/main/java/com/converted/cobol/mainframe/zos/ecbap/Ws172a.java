package com.converted.cobol.mainframe.zos.ecbap;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

// ================================================================================
// 1. APPLICATION SERVICE (MAIN ORCHESTRATOR)
// ================================================================================

/**
 * Serviço de aplicação principal para o programa COBOL WS172A.
 * Orquestra a leitura de registros de estudantes, o cálculo de notas e a
 * geração de um relatório de desempenho.
 * Corresponde ao parágrafo 0000-Mainline do COBOL.
 */
public class Ws172aApplicationService {

    // Nomes de arquivos simulados. Em uma aplicação real, viriam de configuração.
    private static final String STUDENT_COURSE_FILE = "STCOURS.dat";
    private static final String ERROR_FILE = "ERRFILE.dat";
    private static final String REPORT_FILE = "RPTFILE.rpt";

    private final StudentFileReader studentFileReader;
    private final GradeReportWriter gradeReportWriter;
    private final ErrorFileWriter errorFileWriter;
    private final GradeCalculationService gradeCalculationService;

    /**
     * Construtor que inicializa os serviços e handlers de arquivos.
     * @throws IOException se houver um erro ao abrir os arquivos.
     */
    public Ws172aApplicationService() throws IOException {
        // Em uma aplicação real, a injeção de dependência seria usada aqui.
        this.studentFileReader = new StudentFileReader(STUDENT_COURSE_FILE);
        this.gradeReportWriter = new GradeReportWriter(REPORT_FILE);
        this.errorFileWriter = new ErrorFileWriter(ERROR_FILE);
        this.gradeCalculationService = new GradeCalculationService();
    }

    /**
     * Ponto de entrada da aplicação. Executa o fluxo principal do programa.
     * Corresponde à lógica de alto nível em 0000-Mainline -> 1000, 2000, 3000.
     */
    public void run() {
        try (studentFileReader; gradeReportWriter; errorFileWriter) {
            initializeReport();
            processStudentRecords();
            finalizeReport();
            displayEndOfJobMessages();
        } catch (IOException e) {
            System.err.println("Erro fatal de I/O durante a execução: " + e.getMessage());
            // Corresponde ao GOBACK em caso de erro de arquivo no COBOL.
        }
    }

    /**
     * Prepara e escreve o cabeçalho inicial do relatório.
     * Corresponde a partes de 1000-Begin-Job.
     */
    private void initializeReport() throws IOException {
        gradeReportWriter.writePageHeader();
    }

    /**
     * Processa todos os registros de estudantes do arquivo de entrada.
     * Corresponde ao parágrafo 2000-Process e seus subparágrafos.
     */
    private void processStudentRecords() throws IOException {
        ReportStatistics stats = new ReportStatistics();

        while (studentFileReader.hasNext()) {
            Student student = studentFileReader.next();
            stats.incrementRecordsRead();

            // Processa um único estudante
            processSingleStudent(student, stats);
        }
        
        // Armazena as estatísticas finais para uso no rodapé.
        gradeReportWriter.setFinalStatistics(stats);
    }

    /**
     * Processa um único estudante, calcula seu QPA, lida com notas inválidas e
     * atualiza as estatísticas gerais.
     * @param student O estudante a ser processado.
     * @param stats O objeto de estatísticas a ser atualizado.
     * @throws IOException se houver erro de escrita.
     */
    private void processSingleStudent(Student student, ReportStatistics stats) throws IOException {
        Qpa studentQpa = gradeCalculationService.calculateStudentQpa(student);
        stats.updateOverallStatistics(student, studentQpa);

        // Lida com notas inválidas
        for (Course course : student.courses()) {
            if (course.getValidatedGrade().isEmpty()) {
                handleInvalidGrade(studentFileReader.getLastRawRecord(), student, course);
            }
        }

        // Escreve os detalhes do estudante no relatório
        gradeReportWriter.writeStudentDetail(student, studentQpa);
    }

    /**
     * Lida com uma nota inválida, exibindo mensagens no console e escrevendo no arquivo de erro.
     * @param rawRecord O registro original do arquivo de entrada.
     * @param student O estudante com a nota inválida.
     * @param course O curso com a nota inválida.
     * @throws IOException se houver erro de escrita.
     */
    private void handleInvalidGrade(String rawRecord, Student student, Course course) throws IOException {
        System.out.println("There was an incorrect grade assigned.");
        System.out.println("Please check the report for the *.");
        System.out.println("And the ERRFILE for the actual record.");
        errorFileWriter.writeError("INVALID GRADE", rawRecord);
    }

    /**
     * Escreve o rodapé do relatório.
     * Corresponde ao parágrafo 3000-End-Job.
     */
    private void finalizeReport() throws IOException {
        gradeReportWriter.writeReportFooter();
    }

    /**
     * Exibe as mensagens de fim de job no console.
     * Corresponde ao parágrafo 6140-Display-EOJ-Messages.
     */
    private void displayEndOfJobMessages() {
        System.out.println("*** Program WS172A - End of Run ***");
        System.out.printf("Input Records Read: %d%n", studentFileReader.getRecordsRead());
        System.out.printf("Report Records Written: %d%n", gradeReportWriter.getLinesWritten());
        System.out.printf("Error Records Written: %d%n", errorFileWriter.getRecordsWritten());
    }

    /**
     * Método main, ponto de entrada padrão do Java.
     * Apenas instancia e executa o serviço de aplicação.
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        try {
            new Ws172aApplicationService().run();
        } catch (IOException e) {
            System.err.println("Falha ao inicializar a aplicação: " + e.getMessage());
            e.printStackTrace();
        }
    }
}

// ================================================================================
// 2. DOMAIN MODEL (ENTITIES, VALUE OBJECTS)
// ================================================================================

/**
 * Entidade que representa um estudante.
 * Contém o nome do estudante e uma lista de seus cursos.
 * Corresponde à estrutura FD-Student-Record e WS-Stdt-Course-Table.
 * @param name O nome do estudante.
 * @param courses A lista de cursos do estudante.
 */
record Student(String name, List<Course> courses) {
    public Student {
        Objects.requireNonNull(name);
        courses = Collections.unmodifiableList(new ArrayList<>(courses));
    }
}

/**
 * Value Object que representa um curso.
 * Contém o número do curso e a nota bruta (como string).
 * @param courseNumber O identificador do curso (ex: "CIS101").
 * @param rawGrade A nota em formato de letra (ex: "A", "B", "X").
 */
record Course(String courseNumber, String rawGrade) {
    /**
     * Valida a nota bruta e a converte para o enum Grade, se possível.
     * @return Um Optional contendo o enum Grade se a nota for válida, ou um Optional vazio caso contrário.
     */
    public Optional<Grade> getValidatedGrade() {
        return Grade.fromString(this.rawGrade);
    }
}

/**
 * Enum que representa as notas válidas e seus valores numéricos para cálculo do QPA.
 * Corresponde à condição 88 WS-Valid-Grade e à lógica em 2120-Calculate-Grades.
 */
enum Grade {
    A(4), B(3), C(2), D(1), F(0);

    private final int points;

    Grade(int points) {
        this.points = points;
    }

    public int getPoints() {
        return points;
    }

    /**
     * Converte uma string de nota para o enum correspondente.
     * @param letter A nota em formato de string.
     * @return Um Optional contendo o enum Grade se a conversão for bem-sucedida.
     */
    public static Optional<Grade> fromString(String letter) {
        for (Grade g : Grade.values()) {
            if (g.name().equals(letter)) {
                return Optional.of(g);
            }
        }
        return Optional.empty();
    }
}

/**
 * Value Object que representa o Quality Point Average (QPA).
 * Encapsula um BigDecimal para garantir a precisão dos cálculos.
 * @param value O valor do QPA.
 */
record Qpa(BigDecimal value) {
    public static final Qpa ZERO = new Qpa(BigDecimal.ZERO);

    /**
     * Formata o valor do QPA para exibição no relatório (ex: 3.75).
     * @return O QPA formatado como string.
     */
    public String formatted() {
        return new DecimalFormat("0.00").format(value);
    }
}

// ================================================================================
// 3. DOMAIN SERVICE
// ================================================================================

/**
 * Serviço de domínio responsável pelas regras de negócio de cálculo de notas.
 * Encapsula a lógica do parágrafo 2120-Calculate-Grades e o cálculo de QPA.
 */
class GradeCalculationService {

    /**
     * Calcula o QPA para um único estudante.
     * @param student O estudante para o qual o QPA será calculado.
     * @return Um objeto Qpa com o resultado. Retorna QPA zero se não houver cursos válidos.
     */
    public Qpa calculateStudentQpa(Student student) {
        int totalPoints = 0;
        int courseCount = 0;

        for (Course course : student.courses()) {
            Optional<Grade> validGrade = course.getValidatedGrade();
            if (validGrade.isPresent()) {
                totalPoints += validGrade.get().getPoints();
                courseCount++;
            }
        }

        if (courseCount == 0) {
            return Qpa.ZERO;
        }

        BigDecimal result = new BigDecimal(totalPoints)
                .divide(new BigDecimal(courseCount), 2, RoundingMode.HALF_UP);
        return new Qpa(result);
    }
}

// ================================================================================
// 4. INFRASTRUCTURE / HELPERS
// ================================================================================

/**
 * Classe auxiliar para ler e parsear o arquivo de entrada de estudantes (STCOURS).
 * Corresponde ao parágrafo 5000-Read-STCOURS.
 */
class StudentFileReader implements AutoCloseable, java.util.Iterator<Student> {
    private final BufferedReader reader;
    private String nextLine;
    private String lastRawRecord;
    private int recordsRead = 0;

    public StudentFileReader(String filePath) throws IOException {
        this.reader = new BufferedReader(new FileReader(filePath));
        this.nextLine = reader.readLine(); // Prime a primeira linha
    }

    public int getRecordsRead() {
        return recordsRead;
    }

    public String getLastRawRecord() {
        return lastRawRecord;
    }

    @Override
    public boolean hasNext() {
        return nextLine != null;
    }

    @Override
    public Student next() {
        if (!hasNext()) {
            throw new java.util.NoSuchElementException("Não há mais registros de estudantes para ler.");
        }
        
        this.lastRawRecord = this.nextLine;
        Student student = parseRecord(this.nextLine);
        recordsRead++;
        
        try {
            this.nextLine = reader.readLine();
        } catch (IOException e) {
            throw new RuntimeException("Erro ao ler o próximo registro do estudante.", e);
        }
        
        return student;
    }

    /**
     * Faz o parse de uma linha do arquivo para um objeto Student.
     * @param line A linha de 80 caracteres do arquivo.
     * @return Um objeto Student.
     */
    private Student parseRecord(String line) {
        // Garante que a linha tenha 80 caracteres para evitar IndexOutOfBoundsException
        String paddedLine = String.format("%-80s", line);

        String studentName = paddedLine.substring(0, 20).trim();
        List<Course> courses = new ArrayList<>();

        int offset = 20;
        for (int i = 0; i < 6; i++) {
            String courseNumber = paddedLine.substring(offset, offset + 7).trim();
            String grade = paddedLine.substring(offset + 7, offset + 8);
            offset += 8;

            if (!courseNumber.isEmpty()) {
                courses.add(new Course(courseNumber, grade));
            }
        }
        return new Student(studentName, courses);
    }

    @Override
    public void close() throws IOException {
        if (reader != null) {
            reader.close();
        }
    }
}

/**
 * Classe auxiliar para escrever o relatório formatado (RPTFILE).
 * Encapsula toda a lógica de formatação, paginação e escrita do relatório.
 * Corresponde aos parágrafos 61xx.
 */
class GradeReportWriter implements AutoCloseable {
    private static final int MAX_LINES_PER_PAGE = 60;
    private final PrintWriter writer;
    private int lineCount = 0;
    private int pageCount = 0;
    private int linesWritten = 0;
    private ReportStatistics finalStatistics;

    public GradeReportWriter(String filePath) throws IOException {
        this.writer = new PrintWriter(new BufferedWriter(new FileWriter(filePath)));
    }

    public int getLinesWritten() {
        return linesWritten;
    }
    
    public void setFinalStatistics(ReportStatistics stats) {
        this.finalStatistics = stats;
    }

    /**
     * Escreve o cabeçalho da página, incluindo data e número da página.
     * Corresponde a 6110-Write-R1-Page-Header.
     */
    public void writePageHeader() {
        pageCount++;
        String currentDate = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        String header = String.format("Date: %-10s              Student Courses Breakout              Page: %3d",
                currentDate, pageCount);
        
        // Avanço de página é simulado com uma linha em branco e o cabeçalho
        if (pageCount > 1) {
            writer.println("\f"); 
        }
        writeLine(header, 1);
        writeLine("", 1); // Linha em branco para os títulos das colunas
        lineCount = 2;
    }

    /**
     * Escreve a seção de detalhes de um estudante no relatório.
     * @param student O estudante a ser impresso.
     * @param qpa O QPA calculado para o estudante.
     */
    public void writeStudentDetail(Student student, Qpa qpa) {
        // R1-Detail-Line1
        String studentNameLine = String.format("Student Name: %-20s", student.name());
        writeLineWithPaginationCheck(studentNameLine, 1);

        // R1-Detail-Line2 (loop)
        for (Course course : student.courses()) {
            String invalidMark = course.getValidatedGrade().isPresent() ? " " : "*";
            String courseLine = String.format("      Course: %-7s     Grade: %s%s",
                    course.courseNumber(), course.rawGrade(), invalidMark);
            writeLineWithPaginationCheck(courseLine, 1);
        }

        // R1-Detail-Line3
        String qpaLine = String.format("                Student's QPA:  %s", qpa.formatted());
        writeLineWithPaginationCheck(qpaLine, 1);

        // Linha em branco após cada estudante
        writeLineWithPaginationCheck("", 1);
    }

    /**
     * Escreve o rodapé final do relatório com as estatísticas gerais.
     * Corresponde a 6130-Write-R1-Footer.
     */
    public void writeReportFooter() {
        if (finalStatistics == null) return;

        // Checa se o rodapé cabe na página atual
        if (lineCount + 5 > MAX_LINES_PER_PAGE) {
            writePageHeader();
        }

        String footer1 = String.format(" Number of Input Records Read:  %3d", finalStatistics.getRecordsRead());
        writeLine(footer1, 2);

        String footer2 = String.format("     Student with highest QPA:  %-20s", finalStatistics.getStudentWithHighestQpa());
        writeLine(footer2, 1);

        String footer3 = String.format("      Student with lowest QPA:  %-20s", finalStatistics.getStudentWithLowestQpa());
        writeLine(footer3, 1);

        String footer4 = String.format(" Average QPA for all students:  %s", finalStatistics.getOverallAverageQpa().formatted());
        writeLine(footer4, 1);
    }

    private void writeLineWithPaginationCheck(String text, int linesToAdvance) {
        if (lineCount + linesToAdvance > MAX_LINES_PER_PAGE) {
            writePageHeader();
        }
        writeLine(text, linesToAdvance);
    }

    private void writeLine(String text, int linesToAdvance) {
        for (int i = 1; i < linesToAdvance; i++) {
            writer.println();
        }
        writer.println(text);
        lineCount += linesToAdvance;
        linesWritten++;
    }

    @Override
    public void close() throws IOException {
        if (writer != null) {
            writer.close();
        }
    }
}

/**
 * Classe auxiliar para escrever no arquivo de erros (ERRFILE).
 * Corresponde ao parágrafo 6200-Write-ERRFILE.
 */
class ErrorFileWriter implements AutoCloseable {
    private final PrintWriter writer;
    private int recordsWritten = 0;

    public ErrorFileWriter(String filePath) throws IOException {
        this.writer = new PrintWriter(new BufferedWriter(new FileWriter(filePath)));
    }

    public int getRecordsWritten() {
        return recordsWritten;
    }

    /**
     * Escreve uma mensagem de erro seguida pelo registro de dados original.
     * @param message A mensagem de erro (ex: "INVALID GRADE").
     * @param dataRecord O registro de 80 caracteres que causou o erro.
     */
    public void writeError(String message, String dataRecord) {
        writer.println(message);
        recordsWritten++;
        writer.println(dataRecord);
        recordsWritten++;
    }

    @Override
    public void close() throws IOException {
        if (writer != null) {
            writer.close();
        }
    }
}

/**
 * Classe para armazenar e calcular as estatísticas globais do relatório.
 * Substitui as variáveis de WS-Program-Storage e os contadores de totais.
 */
class ReportStatistics {
    private int recordsRead = 0;
    private int totalCourses = 0;
    private int totalGradePoints = 0;
    private Qpa highestQpa = new Qpa(BigDecimal.valueOf(-1.00)); // Inicia baixo para garantir a primeira atribuição
    private String studentWithHighestQpa = "";
    private Qpa lowestQpa = new Qpa(BigDecimal.valueOf(10.00)); // Inicia alto para garantir a primeira atribuição
    private String studentWithLowestQpa = "";

    public void incrementRecordsRead() {
        this.recordsRead++;
    }

    /**
     * Atualiza as estatísticas gerais com base nos dados de um estudante processado.
     * @param student O estudante processado.
     * @param qpa O QPA calculado para o estudante.
     */
    public void updateOverallStatistics(Student student, Qpa qpa) {
        // Atualiza totais para média geral
        for (Course course : student.courses()) {
            course.getValidatedGrade().ifPresent(grade -> {
                totalCourses++;
                totalGradePoints += grade.getPoints();
            });
        }

        // Atualiza maior QPA
        if (qpa.value().compareTo(highestQpa.value()) > 0) {
            highestQpa = qpa;
            studentWithHighestQpa = student.name();
        }

        // Atualiza menor QPA
        if (qpa.value().compareTo(lowestQpa.value()) < 0) {
            lowestQpa = qpa;
            studentWithLowestQpa = student.name();
        }
    }

    public int getRecordsRead() {
        return recordsRead;
    }

    public String getStudentWithHighestQpa() {
        return studentWithHighestQpa;
    }

    public String getStudentWithLowestQpa() {
        return studentWithLowestQpa;
    }

    /**
     * Calcula o QPA médio de todos os estudantes.
     * @return O QPA médio geral.
     */
    public Qpa getOverallAverageQpa() {
        if (totalCourses == 0) {
            return Qpa.ZERO;
        }
        BigDecimal avg = new BigDecimal(totalGradePoints)
                .divide(new BigDecimal(totalCourses), 2, RoundingMode.HALF_UP);
        return new Qpa(avg);
    }
}