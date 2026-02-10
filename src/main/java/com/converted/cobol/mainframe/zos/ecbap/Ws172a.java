package com.converted.cobol.mainframe.zos.ecbap;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

// =================================================================================================
// 1. APPLICATION SERVICE (ORCHESTRATOR)
// =================================================================================================

/**
 * Serviço de aplicação principal que orquestra a conversão do programa COBOL WS172A.
 * Responsável pelo fluxo de alto nível: inicialização, processamento de dados e finalização.
 * Corresponde ao parágrafo 0000-Mainline do COBOL.
 */
public class Ws172aApplicationService {

    // File paths are hardcoded for simplicity, mirroring the COBOL ASSIGN TO clauses.
    private static final String STUDENT_COURSE_FILE = "STCOURS";
    private static final String ERROR_FILE = "ERRFILE";
    private static final String REPORT_FILE = "RPTFILE";

    private final StudentFileReader studentFileReader;
    private final GradeReportWriter gradeReportWriter;
    private final ErrorFileWriter errorFileWriter;
    private final StudentProcessingService studentProcessingService;

    /**
     * Construtor que inicializa os serviços e handlers de infraestrutura.
     */
    public Ws172aApplicationService() {
        // In a real application, these would be injected via a DI framework.
        this.studentFileReader = new StudentFileReader(STUDENT_COURSE_FILE);
        this.gradeReportWriter = new GradeReportWriter(REPORT_FILE);
        this.errorFileWriter = new ErrorFileWriter(ERROR_FILE);
        this.studentProcessingService = new StudentProcessingService();
    }

    /**
     * Ponto de entrada para a execução da lógica de negócio.
     * Orquestra a abertura de arquivos, processamento de estudantes e geração de relatórios.
     */
    public void run() {
        try {
            initialize();
            processStudentRecords();
        } catch (IOException e) {
            System.err.println("A critical I/O error occurred: " + e.getMessage());
            e.printStackTrace();
        } finally {
            finalizeRun();
            System.out.println("*** Program WS172A - End of Run ***");
        }
    }

    /**
     * Prepara o ambiente para execução, abrindo arquivos e escrevendo o cabeçalho inicial do relatório.
     * Corresponde ao parágrafo 1000-Begin-Job.
     * @throws IOException se houver erro ao abrir arquivos ou escrever o cabeçalho.
     */
    private void initialize() throws IOException {
        studentFileReader.open();
        gradeReportWriter.open();
        errorFileWriter.open();
        gradeReportWriter.writePageHeader();
    }

    /**
     * Loop principal de processamento que lê cada estudante, processa seus cursos e atualiza as estatísticas.
     * Corresponde aos parágrafos 2000-Process e 2100-Process-STCOURS-Records.
     * @throws IOException se houver erro de leitura ou escrita durante o processamento.
     */
    private void processStudentRecords() throws IOException {
        ProcessingStats stats = new ProcessingStats();
        Optional<StudentFileRecord> recordOpt;

        while ((recordOpt = studentFileReader.readNextRecord()).isPresent()) {
            stats.incrementInputRecordsRead();
            StudentFileRecord fileRecord = recordOpt.get();
            Student student = fileRecord.student();

            gradeReportWriter.writeStudentName(student.name());

            List<CourseProcessingResult> courseResults = studentProcessingService.processCourses(student.courses());

            for (CourseProcessingResult result : courseResults) {
                if (result.isValid()) {
                    gradeReportWriter.writeValidCourse(result.course());
                } else {
                    gradeReportWriter.writeInvalidCourse(result.course());
                    errorFileWriter.logInvalidGrade(fileRecord.originalRecordData(), student.name());
                }
            }

            Qpa qpa = studentProcessingService.calculateQpaFor(student);
            gradeReportWriter.writeStudentQpa(qpa);
            studentProcessingService.updateOverallStats(stats, student, qpa);
        }
    }

    /**
     * Finaliza a execução, escrevendo o rodapé do relatório e fechando todos os arquivos.
     * Corresponde ao parágrafo 3000-End-Job.
     */
    private void finalizeRun() {
        try {
            Qpa averageQpa = studentProcessingService.calculateAverageQpa(stats);
            gradeReportWriter.writeReportFooter(stats, averageQpa);
        } catch (IOException e) {
            System.err.println("Error writing report footer: " + e.getMessage());
        } finally {
            studentFileReader.close();
            gradeReportWriter.close();
            errorFileWriter.close();
        }
    }

    /**
     * Ponto de entrada da aplicação Java.
     * Apenas instancia e executa o serviço de aplicação.
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        new Ws172aApplicationService().run();
    }
}

// =================================================================================================
// 2. DOMAIN SERVICES (BUSINESS LOGIC)
// =================================================================================================

/**
 * Serviço de domínio que encapsula as regras de negócio para processamento de estudantes e notas.
 * Corresponde à lógica dos parágrafos 2120-Calculate-Grades e cálculos em 2110 e 3000.
 */
class StudentProcessingService {

    /**
     * Processa a lista de cursos de um estudante, validando cada nota.
     * @param courses A lista de cursos a serem processados.
     * @return Uma lista de resultados de processamento, indicando a validade de cada curso.
     */
    public List<CourseProcessingResult> processCourses(List<Course> courses) {
        List<CourseProcessingResult> results = new ArrayList<>();
        for (Course course : courses) {
            // A validação está encapsulada na criação do enum Grade.
            boolean isValid = Grade.isValid(course.gradeCode());
            results.add(new CourseProcessingResult(course, isValid));
        }
        return results;
    }

    /**
     * Calcula o QPA (Quality Point Average) para um único estudante.
     * @param student O estudante para o qual o QPA será calculado.
     * @return O QPA do estudante como um Value Object.
     */
    public Qpa calculateQpaFor(Student student) {
        int totalPoints = 0;
        int courseCount = 0;

        for (Course course : student.courses()) {
            Optional<Grade> gradeOpt = Grade.of(course.gradeCode());
            if (gradeOpt.isPresent()) {
                totalPoints += gradeOpt.get().getPoints();
                courseCount++;
            }
        }

        if (courseCount == 0) {
            return new Qpa(BigDecimal.ZERO);
        }

        BigDecimal qpaValue = BigDecimal.valueOf(totalPoints)
                .divide(BigDecimal.valueOf(courseCount), 2, RoundingMode.HALF_UP);
        return new Qpa(qpaValue);
    }

    /**
     * Atualiza as estatísticas gerais do processamento com base no resultado de um estudante.
     * @param stats O objeto de estatísticas a ser atualizado.
     * @param student O estudante que foi processado.
     * @param qpa O QPA calculado para o estudante.
     */
    public void updateOverallStats(ProcessingStats stats, Student student, Qpa qpa) {
        int validCourses = 0;
        int gradePoints = 0;

        for (Course course : student.courses()) {
            Optional<Grade> gradeOpt = Grade.of(course.gradeCode());
            if (gradeOpt.isPresent()) {
                validCourses++;
                gradePoints += gradeOpt.get().getPoints();
            }
        }
        stats.addTotalCourses(validCourses);
        stats.addTotalGradePoints(gradePoints);

        if (qpa.isGreaterThan(stats.getHighestQpa())) {
            stats.setHighestQpa(qpa, student.name());
        }
        if (qpa.isLessThan(stats.getLowestQpa())) {
            stats.setLowestQpa(qpa, student.name());
        }
    }

    /**
     * Calcula o QPA médio para todos os estudantes processados.
     * @param stats As estatísticas acumuladas.
     * @return O QPA médio.
     */
    public Qpa calculateAverageQpa(ProcessingStats stats) {
        if (stats.getTotalCourses() == 0) {
            return new Qpa(BigDecimal.ZERO);
        }
        BigDecimal avg = BigDecimal.valueOf(stats.getTotalGradePoints())
                .divide(BigDecimal.valueOf(stats.getTotalCourses()), 2, RoundingMode.HALF_UP);
        return new Qpa(avg);
    }
}

// =================================================================================================
// 3. DOMAIN MODEL (ENTITIES AND VALUE OBJECTS)
// =================================================================================================

/**
 * Entidade que representa um estudante.
 * @param name O nome do estudante.
 * @param courses A lista de cursos em que o estudante está matriculado.
 */
record Student(String name, List<Course> courses) {
}

/**
 * Value Object que representa um curso e a nota obtida.
 * @param number O número/código do curso.
 * @param gradeCode O código da nota (ex: "A", "B", "X").
 */
record Course(String number, String gradeCode) {
}

/**
 * Value Object que representa o QPA (Quality Point Average).
 * Usa BigDecimal para precisão.
 * @param value O valor numérico do QPA.
 */
record Qpa(BigDecimal value) implements Comparable<Qpa> {
    public static final Qpa MAX_QPA = new Qpa(new BigDecimal("9.99"));
    public static final Qpa MIN_QPA = new Qpa(BigDecimal.ZERO);

    public boolean isGreaterThan(Qpa other) {
        return this.value.compareTo(other.value) > 0;
    }

    public boolean isLessThan(Qpa other) {
        return this.value.compareTo(other.value) < 0;
    }

    @Override
    public int compareTo(Qpa other) {
        return this.value.compareTo(other.value);
    }

    @Override
    public String toString() {
        return String.format("%.2f", value);
    }
}

/**
 * Enum que representa as notas válidas e seus valores em pontos.
 * Encapsula a validação e a lógica de conversão de nota para ponto.
 */
enum Grade {
    A("A", 4),
    B("B", 3),
    C("C", 2),
    D("D", 1),
    F("F", 0);

    private final String code;
    private final int points;

    Grade(String code, int points) {
        this.code = code;
        this.points = points;
    }

    public int getPoints() {
        return points;
    }

    /**
     * Converte um código de nota em um objeto Grade.
     * @param code O código da nota (ex: "A").
     * @return Um Optional contendo o Grade se válido, ou vazio caso contrário.
     */
    public static Optional<Grade> of(String code) {
        for (Grade g : values()) {
            if (g.code.equals(code)) {
                return Optional.of(g);
            }
        }
        return Optional.empty();
    }

    /**
     * Verifica se um código de nota é válido.
     * @param code O código da nota.
     * @return true se o código corresponde a uma nota válida, false caso contrário.
     */
    public static boolean isValid(String code) {
        return of(code).isPresent();
    }
}

/**
 * Value Object para encapsular o resultado do processamento de um curso.
 * @param course O curso processado.
 * @param isValid true se a nota do curso era válida.
 */
record CourseProcessingResult(Course course, boolean isValid) {
}

/**
 * Classe para armazenar os dados lidos do arquivo, incluindo a linha original.
 * @param student A entidade Student parseada.
 * @param originalRecordData A string original do registro do arquivo.
 */
record StudentFileRecord(Student student, String originalRecordData) {
}

/**
 * Classe mutável para acumular estatísticas durante o processamento do arquivo.
 * Corresponde a várias variáveis em WS-Program-Storage e WS-File-Counters.
 */
class ProcessingStats {
    private long inputRecordsRead = 0;
    private long totalCourses = 0;
    private long totalGradePoints = 0;
    private Qpa highestQpa = Qpa.MIN_QPA;
    private String studentWithHighestQpa = "";
    private Qpa lowestQpa = Qpa.MAX_QPA;
    private String studentWithLowestQpa = "";

    public void incrementInputRecordsRead() {
        this.inputRecordsRead++;
    }

    public void addTotalCourses(long count) {
        this.totalCourses += count;
    }

    public void addTotalGradePoints(long points) {
        this.totalGradePoints += points;
    }

    public void setHighestQpa(Qpa qpa, String studentName) {
        this.highestQpa = qpa;
        this.studentWithHighestQpa = studentName;
    }

    public void setLowestQpa(Qpa qpa, String studentName) {
        this.lowestQpa = qpa;
        this.studentWithLowestQpa = studentName;
    }

    // Getters
    public long getInputRecordsRead() { return inputRecordsRead; }
    public long getTotalCourses() { return totalCourses; }
    public long getTotalGradePoints() { return totalGradePoints; }
    public Qpa getHighestQpa() { return highestQpa; }
    public String getStudentWithHighestQpa() { return studentWithHighestQpa; }
    public Qpa getLowestQpa() { return lowestQpa; }
    public String getStudentWithLowestQpa() { return studentWithLowestQpa; }
}


// =================================================================================================
// 4. INFRASTRUCTURE (FILE HANDLERS)
// =================================================================================================

/**
 * Responsável pela leitura e parsing do arquivo de entrada STCOURS.
 * Encapsula a lógica de I/O e a conversão de registros de formato fixo para objetos de domínio.
 * Corresponde à FD STCOURS e ao parágrafo 5000-Read-STCOURS.
 */
class StudentFileReader {
    private final String filePath;
    private BufferedReader reader;

    public StudentFileReader(String filePath) {
        this.filePath = filePath;
    }

    public void open() throws IOException {
        this.reader = new BufferedReader(new FileReader(filePath));
    }

    /**
     * Lê o próximo registro do arquivo e o converte em um objeto StudentFileRecord.
     * @return Um Optional contendo o registro do estudante se a leitura for bem-sucedida, ou vazio se for fim de arquivo.
     * @throws IOException se ocorrer um erro de I/O.
     */
    public Optional<StudentFileRecord> readNextRecord() throws IOException {
        String line = reader.readLine();
        if (line == null) {
            return Optional.empty();
        }
        return Optional.of(parseRecord(line));
    }

    /**
     * Faz o parsing de uma linha de texto (registro) para um objeto Student.
     * @param record A linha lida do arquivo.
     * @return O objeto StudentFileRecord correspondente.
     */
    private StudentFileRecord parseRecord(String record) {
        // Garante que a string tenha o tamanho esperado para evitar IndexOutOfBoundsException
        String paddedRecord = String.format("%-80s", record);

        String studentName = paddedRecord.substring(0, 20).trim();
        List<Course> courses = new ArrayList<>();

        // FD-Student-Course-Table OCCURS 6 TIMES
        // Each course is 8 bytes (7 for number, 1 for grade)
        int courseOffset = 20;
        for (int i = 0; i < 6; i++) {
            int start = courseOffset + (i * 8);
            String courseNumber = paddedRecord.substring(start, start + 7).trim();
            String courseGrade = paddedRecord.substring(start + 7, start + 8);

            if (!courseNumber.isEmpty()) {
                courses.add(new Course(courseNumber, courseGrade));
            }
        }
        return new StudentFileRecord(new Student(studentName, courses), record);
    }

    public void close() {
        try {
            if (reader != null) {
                reader.close();
            }
        } catch (IOException e) {
            System.err.println("Error closing student file reader: " + e.getMessage());
        }
    }
}

/**
 * Responsável por escrever o relatório formatado (RPTFILE).
 * Gerencia a contagem de linhas, quebras de página, cabeçalhos e rodapés.
 * Corresponde à FD RPTFILE e aos parágrafos 61xx.
 */
class GradeReportWriter {
    private static final int MAX_LINES_PER_PAGE = 60;
    private final String filePath;
    private PrintWriter writer;
    private int lineCount = 0;
    private int pageCount = 0;

    public GradeReportWriter(String filePath) {
        this.filePath = filePath;
    }

    public void open() throws IOException {
        this.writer = new PrintWriter(new BufferedWriter(new FileWriter(filePath)));
    }

    /**
     * Escreve o cabeçalho da página, atualizando a data e o número da página.
     * Corresponde a 6110-Write-R1-Page-Header.
     */
    public void writePageHeader() {
        pageCount++;
        String currentDate = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        
        // R1-Page-Header
        String header = String.format("Date: %-10s              Student Courses Breakout              Page: %3d",
                currentDate, pageCount);
        
        // No COBOL, a escrita do cabeçalho avança para uma nova página.
        // Em texto simples, podemos usar um form feed ou apenas linhas em branco para separar.
        if (pageCount > 1) {
            writer.println("\f"); // Form feed character for new page
        }
        writer.println(header);
        writer.println(); // Blank line for R1-Column-Header1
        lineCount = 2;
    }

    private void writeLine(String line, int linesToAdvance) throws IOException {
        if (lineCount + linesToAdvance > MAX_LINES_PER_PAGE) {
            writePageHeader();
        }
        for (int i = 0; i < linesToAdvance - 1; i++) {
            writer.println();
        }
        writer.println(line);
        lineCount += linesToAdvance;
    }

    public void writeStudentName(String name) throws IOException {
        // R1-Detail-Line1
        String line = String.format("Student Name: %-20s", name);
        writeLine(line, 1);
    }

    public void writeValidCourse(Course course) throws IOException {
        // R1-Detail-Line2 with valid grade
        String line = String.format("      Course: %-7s     Grade: %s", course.number(), course.gradeCode());
        writeLine(line, 1);
    }

    public void writeInvalidCourse(Course course) throws IOException {
        // R1-Detail-Line2 with invalid grade indicator
        String line = String.format("      Course: %-7s     Grade: %s*", course.number(), course.gradeCode());
        writeLine(line, 1);
    }

    public void writeStudentQpa(Qpa qpa) throws IOException {
        // R1-Detail-Line3
        String line = String.format("                Student's QPA:  %s", qpa.toString());
        writeLine(line, 1);
        writeLine("", 1); // Blank line after each student
    }

    /**
     * Escreve o rodapé final do relatório com todas as estatísticas.
     * Corresponde a 6130-Write-R1-Footer.
     * @param stats As estatísticas finais do processamento.
     * @param averageQpa O QPA médio de todos os estudantes.
     * @throws IOException se houver erro de escrita.
     */
    public void writeReportFooter(ProcessingStats stats, Qpa averageQpa) throws IOException {
        // R1-Footer1
        String footer1 = String.format(" Number of Input Records Read:  %3d", stats.getInputRecordsRead());
        writeLine(footer1, 2);

        // R1-Footer2
        String footer2 = String.format("     Student with highest QPA:  %-20s", stats.getStudentWithHighestQpa());
        writeLine(footer2, 1);

        // R1-Footer3
        String footer3 = String.format("      Student with lowest QPA:  %-20s", stats.getStudentWithLowestQpa());
        writeLine(footer3, 1);

        // R1-Footer4
        String footer4 = String.format(" Average QPA for all students:  %s", averageQpa.toString());
        writeLine(footer4, 1);
    }

    public void close() {
        if (writer != null) {
            writer.close();
        }
    }
}

/**
 * Responsável por escrever no arquivo de erro (ERRFILE).
 * Encapsula a lógica de I/O para o log de erros.
 * Corresponde à FD ERRFILE e ao parágrafo 6200-Write-ERRFILE.
 */
class ErrorFileWriter {
    private final String filePath;
    private PrintWriter writer;

    public ErrorFileWriter(String filePath) {
        this.filePath = filePath;
    }

    public void open() throws IOException {
        this.writer = new PrintWriter(new BufferedWriter(new FileWriter(filePath)));
    }

    /**
     * Escreve uma mensagem de erro e o registro original no arquivo de log.
     * @param originalRecord A linha do arquivo de entrada que continha o erro.
     * @param studentName O nome do estudante associado ao erro.
     */
    public void logInvalidGrade(String originalRecord, String studentName) {
        writer.println("INVALID GRADE found for student: " + studentName);
        writer.println("Original Record: " + originalRecord);
        writer.println("-".repeat(80));
        System.out.println("There was an incorrect grade assigned.");
        System.out.println("Please check the report for the *.");
        System.out.println("And the ERRFILE for the actual record.");
    }

    public void close() {
        if (writer != null) {
            writer.close();
        }
    }
}