package com.converted.cobol.mainframe.zos.ecbap;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

// ================================================================================
// APPLICATION AND DOMAIN SERVICES
// ================================================================================

/**
 * Serviço de aplicação principal que orquestra a conversão do programa COBOL WS172A.
 * Substitui o parágrafo 0000-Mainline, coordenando a leitura, processamento e
 * geração de relatórios.
 */
public class Ws172aApplicationService {

    private static final String STUDENT_COURSE_FILE = "STCOURS.dat";
    private static final String ERROR_FILE = "ERRFILE.dat";
    private static final String REPORT_FILE = "RPTFILE.rpt";

    private final StudentProcessingService studentProcessingService;

    public Ws172aApplicationService() {
        this.studentProcessingService = new StudentProcessingService();
    }

    /**
     * Ponto de entrada principal que executa o fluxo de negócio.
     * Corresponde a 0000-Mainline -> 1000-Begin-Job, 2000-Process, 3000-End-Job.
     */
    public void run() {
        System.out.println("*** Program WS172A - Start of Run ***");

        try (
            ErrorFileWriter errorFile = new ErrorFileWriter(ERROR_FILE);
            StudentFileReader studentFileReader = new StudentFileReader(STUDENT_COURSE_FILE, errorFile);
            GradeReportGenerator reportGenerator = new GradeReportGenerator(REPORT_FILE)
        ) {
            // 1000-Begin-Job (parcialmente) e 2000-Process
            List<Student> students = studentFileReader.readAllStudents();

            // 2120-Calculate-Grades e cálculos de QPA (agora dentro dos objetos de domínio)
            // e 3000-End-Job (cálculos de agregados)
            StudentStats stats = studentProcessingService.calculateOverallStats(students, studentFileReader.getRecordsReadCount());

            // 2110-Print-Stdt-Detail-Report e 6130-Write-R1-Footer
            reportGenerator.generate(students, stats);

            // 6140-Display-EOJ-Messages
            displayEojMessages(studentFileReader, errorFile, reportGenerator);

        } catch (IOException e) {
            System.err.println("** FATAL ERROR **: An I/O error occurred during processing.");
            System.err.println("Error details: " + e.getMessage());
            e.printStackTrace();
        }
        // 3000-End-Job (CLOSE files é tratado pelo try-with-resources)
        System.out.println("*** Program WS172A - End of Run ***");
    }

    private void displayEojMessages(StudentFileReader reader, ErrorFileWriter errorWriter, GradeReportGenerator reportWriter) {
        System.out.printf("Input records read: %d%n", reader.getRecordsReadCount());
        System.out.printf("Report lines written: %d%n", reportWriter.getLinesWritten());
        System.out.printf("Error records written: %d%n", errorWriter.getRecordsWrittenCount());
    }

    /**
     * Ponto de entrada da aplicação Java.
     * Apenas instancia e executa o serviço de aplicação.
     *
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        new Ws172aApplicationService().run();
    }
}

/**
 * Serviço de domínio responsável por regras de negócio que abrangem múltiplos estudantes.
 * Encapsula a lógica de encontrar os melhores/piores alunos e calcular a média geral.
 */
class StudentProcessingService {

    /**
     * Calcula as estatísticas agregadas para uma lista de estudantes.
     * Corresponde à lógica de agregação em 2110-Print-Stdt-Total-Report e 3000-End-Job.
     *
     * @param students A lista de estudantes a ser processada.
     * @param recordsReadCount O número total de registros lidos do arquivo de entrada.
     * @return Um objeto StudentStats contendo os resultados calculados.
     */
    public StudentStats calculateOverallStats(List<Student> students, long recordsReadCount) {
        if (students == null || students.isEmpty()) {
            return StudentStats.empty(recordsReadCount);
        }

        Student studentWithHighestQpa = students.stream()
            .max(Comparator.comparing(Student::getQpa))
            .orElse(null);

        Student studentWithLowestQpa = students.stream()
            .min(Comparator.comparing(Student::getQpa))
            .orElse(null);

        BigDecimal totalGradePoints = students.stream()
            .map(Student::getTotalGradePoints)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        long totalCourses = students.stream()
            .mapToLong(Student::getCourseCount)
            .sum();

        Qpa overallAverageQpa = Qpa.ZERO;
        if (totalCourses > 0) {
            overallAverageQpa = new Qpa(totalGradePoints.divide(BigDecimal.valueOf(totalCourses), 2, RoundingMode.HALF_UP));
        }

        return new StudentStats(
            studentWithHighestQpa,
            studentWithLowestQpa,
            overallAverageQpa,
            recordsReadCount
        );
    }
}


// ================================================================================
// DOMAIN ENTITIES AND VALUE OBJECTS
// ================================================================================

/**
 * Entidade que representa um estudante.
 * Contém os dados do estudante e a lógica para calcular seu próprio QPA.
 * Mapeia a estrutura FD-Student-Record e WS-Stdt-Course-Table.
 */
class Student {
    private final String name;
    private final List<Course> courses;
    private final Qpa qpa;
    private final BigDecimal totalGradePoints;
    private final long courseCount;

    public Student(String name, List<Course> courses) {
        this.name = Objects.requireNonNull(name).trim();
        this.courses = List.copyOf(courses); // Lista imutável
        
        // Pré-calcula os valores no construtor para imutabilidade
        this.totalGradePoints = calculateTotalGradePoints();
        this.courseCount = calculateCourseCount();
        this.qpa = calculateQpa();
    }

    /**
     * Corresponde à lógica de cálculo em 2120-Calculate-Grades.
     */
    private BigDecimal calculateTotalGradePoints() {
        return courses.stream()
            .filter(c -> c.grade().isValid())
            .map(c -> BigDecimal.valueOf(c.grade().getPointValue()))
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private long calculateCourseCount() {
        return courses.stream()
            .filter(c -> c.grade().isValid())
            .count();
    }

    /**
     * Corresponde à lógica de COMPUTE em 2110-Print-Stdt-Total-Report.
     */
    private Qpa calculateQpa() {
        if (courseCount == 0) {
            return Qpa.ZERO;
        }
        BigDecimal result = totalGradePoints.divide(BigDecimal.valueOf(courseCount), 2, RoundingMode.HALF_UP);
        return new Qpa(result);
    }

    public String getName() {
        return name;
    }

    public List<Course> getCourses() {
        return courses;
    }



    public Qpa getQpa() {
        return qpa;
    }

    public BigDecimal getTotalGradePoints() {
        return totalGradePoints;
    }

    public long getCourseCount() {
        return courseCount;
    }
}

/**
 * Value Object que representa um curso com sua nota.
 * Corresponde à estrutura FD-Student-Course-Table.
 * Usamos um record Java 21 para um VO imutável e conciso.
 *
 * @param courseNumber O número do curso (ex: "CIS101").
 * @param grade A nota obtida no curso.
 */
record Course(String courseNumber, Grade grade) {
    public boolean hasContent() {
        return courseNumber != null && !courseNumber.isBlank();
    }
}

/**
 * Value Object (implementado como Enum) para representar as notas e seus valores.
 * Encapsula a lógica de validação (88 WS-Valid-Grade) e o EVALUATE de 2120-Calculate-Grades.
 */
enum Grade {
    A('A', 4),
    B('B', 3),
    C('C', 2),
    D('D', 1),
    F('F', 0),
    INVALID(' ', 0); // Representa uma nota inválida

    private final char letter;
    private final int pointValue;

    Grade(char letter, int pointValue) {
        this.letter = letter;
        this.pointValue = pointValue;
    }

    public int getPointValue() {
        return pointValue;
    }

    public char getLetter() {
        return letter;
    }

    public boolean isValid() {
        return this != INVALID;
    }

    public static Grade fromChar(char gradeChar) {
        for (Grade g : values()) {
            if (g.letter == Character.toUpperCase(gradeChar)) {
                return g;
            }
        }
        return INVALID;
    }
}

/**
 * Value Object para representar o Quality Point Average (QPA).
 * Usa BigDecimal para precisão, substituindo PIC S9V99 COMP-3.
 *
 * @param value O valor numérico do QPA.
 */
record Qpa(BigDecimal value) implements Comparable<Qpa> {
    public static final Qpa ZERO = new Qpa(BigDecimal.ZERO.setScale(2));
    public static final Qpa MAX_QPA = new Qpa(new BigDecimal("9.99"));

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
 * Value Object (ou DTO) para agrupar as estatísticas gerais do processamento.
 * Armazena os resultados que serão exibidos no rodapé do relatório.
 *
 * @param studentWithHighestQpa O estudante com o maior QPA.
 * @param studentWithLowestQpa  O estudante com o menor QPA.
 * @param overallAverageQpa     O QPA médio de todos os estudantes.
 * @param totalRecordsRead      O número total de registros lidos do arquivo de entrada.
 */
record StudentStats(
    Student studentWithHighestQpa,
    Student studentWithLowestQpa,
    Qpa overallAverageQpa,
    long totalRecordsRead
) {
    public static StudentStats empty(long recordsRead) {
        return new StudentStats(null, null, Qpa.ZERO, recordsRead);
    }
}


// ================================================================================
// INFRASTRUCTURE / IO CLASSES
// ================================================================================

/**
 * Classe responsável por ler e parsear o arquivo de entrada de estudantes (STCOURS).
 * Isola completamente a lógica de I/O do domínio.
 * Corresponde ao parágrafo 5000-Read-STCOURS.
 */
class StudentFileReader implements AutoCloseable {
    private final BufferedReader reader;
    private final ErrorFileWriter errorFile;
    private long recordsReadCount = 0;

    public StudentFileReader(String filePath, ErrorFileWriter errorFile) throws IOException {
        this.reader = Files.newBufferedReader(Paths.get(filePath));
        this.errorFile = errorFile;
    }

    public List<Student> readAllStudents() throws IOException {
        List<Student> students = new ArrayList<>();
        String line;
        while ((line = reader.readLine()) != null) {
            recordsReadCount++;
            // Garante que a linha tenha o tamanho esperado para evitar StringIndexOutOfBoundsException
            if (line.length() >= 80) {
                students.add(parseStudentRecord(line));
            }
        }
        return students;
    }

    /**
     * Converte uma linha do arquivo de entrada em um objeto Student.
     *
     * @param record A linha de 80 caracteres do arquivo STCOURS.
     * @return Um objeto Student populado.
     */
    private Student parseStudentRecord(String record) throws IOException {
        // 12 FD-Student-Name             PIC X(20).
        String studentName = record.substring(0, 20);
        List<Course> courses = new ArrayList<>();

        // 15 FD-Student-Course-Table OCCURS 6 TIMES.
        //    18  FD-Course-Nbr        PIC X(7).
        //    18  FD-Course-Grade      PIC X(1).
        int offset = 20;
        for (int i = 0; i < 6; i++) {
            String courseNbr = record.substring(offset, offset + 7);
            char gradeChar = record.charAt(offset + 7);
            offset += 8;

            if (courseNbr.isBlank()) {
                break; // Para de processar cursos se o número do curso estiver em branco
            }

            Grade grade = Grade.fromChar(gradeChar);
            if (!grade.isValid()) {
                // Lógica de erro de 2110-Print-Stdt-Detail-Report
                System.out.println("There was an incorrect grade assigned.");
                System.out.println("Please check the report for the *.");
                System.out.println("And the ERRFILE for the actual record.");
                errorFile.logInvalidGradeRecord(record);
            }
            courses.add(new Course(courseNbr, grade));
        }
        return new Student(studentName, courses);
    }

    public long getRecordsReadCount() {
        return recordsReadCount;
    }

    @Override
    public void close() throws IOException {
        if (reader != null) {
            reader.close();
        }
    }
}

/**
 * Classe responsável por gerar o relatório formatado (RPTFILE).
 * Encapsula toda a lógica de formatação, paginação e escrita no arquivo de saída.
 * Corresponde aos parágrafos 61xx.
 */
class GradeReportGenerator implements AutoCloseable {
    private final BufferedWriter writer;
    private int lineCount = 0;
    private int pageCount = 0;
    private long linesWritten = 0;
    private static final int MAX_LINES_PER_PAGE = 60;

    public GradeReportGenerator(String filePath) throws IOException {
        this.writer = Files.newBufferedWriter(Paths.get(filePath));
    }

    public void generate(List<Student> students, StudentStats stats) throws IOException {
        // 6101-Setup-R1 e 6110-Write-R1-Page-Header
        writePageHeader();

        // 2110-Print-Stdt-Detail-Report
        for (Student student : students) {
            printStudentDetails(student);
        }

        // 6130-Write-R1-Footer
        writeReportFooter(stats);
    }

    private void printStudentDetails(Student student) throws IOException {
        // R1-Detail-Line1
        String studentNameLine = String.format("Student Name: %-20s", student.getName());
        writeLine(studentNameLine, 1);

        // Loop de cursos em 2110-Print-Stdt-Detail-Report
        for (Course course : student.getCourses()) {
            if (course.hasContent()) {
                String gradeValidityMarker = course.grade().isValid() ? " " : "*";
                // R1-Detail-Line2
                String courseLine = String.format("      Course: %-7s     Grade: %c%s",
                    course.courseNumber(), course.grade().getLetter(), gradeValidityMarker);
                writeLine(courseLine, 1);
            }
        }

        // R1-Detail-Line3
        String qpaLine = String.format("                Student's QPA: %s", student.getQpa());
        writeLine(qpaLine, 1);
        writeLine("", 1); // Linha em branco para espaçamento
    }

    private void writePageHeader() throws IOException {
        pageCount++;
        // R1-Page-Header
        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        String header = String.format("Date: %-10s              Student Courses Breakout                Page: %3d",
            date, pageCount);
        
        // WRITE ... AFTER ADVANCING PAGE
        if (pageCount > 1) {
            writer.write("\f");
        }
        writer.write(header);
        writer.newLine();
        linesWritten++;

        // R1-Column-Header1 (linha em branco)
        writer.newLine();
        linesWritten++;
        
        lineCount = 2; // Reset da contagem de linhas da página
    }

    private void writeReportFooter(StudentStats stats) throws IOException {
        // Checagem de espaço na página
        if (lineCount + 5 > MAX_LINES_PER_PAGE) {
            writePageHeader();
        }

        // R1-Footer1
        String footer1 = String.format(" Number of Input Records Read:  %3d", stats.totalRecordsRead());
        writeLine(footer1, 2);

        // R1-Footer2
        String highQpaStudentName = Optional.ofNullable(stats.studentWithHighestQpa())
                                            .map(Student::getName)
                                            .orElse("N/A");
        String footer2 = String.format("     Student with highest QPA:  %-20s", highQpaStudentName);
        writeLine(footer2, 1);

        // R1-Footer3
        String lowQpaStudentName = Optional.ofNullable(stats.studentWithLowestQpa())
                                           .map(Student::getName)
                                           .orElse("N/A");
        String footer3 = String.format("      Student with lowest QPA:  %-20s", lowQpaStudentName);
        writeLine(footer3, 1);

        // R1-Footer4
        String footer4 = String.format(" Average QPA for all students:  %s", stats.overallAverageQpa());
        writeLine(footer4, 1);
    }

    /**
     * Escreve uma linha no relatório, controlando a paginação.
     * Corresponde a 6100-Write-R1 e 6120-Write-R1-Detail.
     */
    private void writeLine(String line, int linesToAdvance) throws IOException {
        if (lineCount + linesToAdvance > MAX_LINES_PER_PAGE) {
            writePageHeader();
        }

        for (int i = 1; i < linesToAdvance; i++) {
            writer.newLine();
        }
        writer.write(String.format("%-80s", line));
        writer.newLine();

        lineCount += linesToAdvance;
        linesWritten++;
    }

    public long getLinesWritten() {
        return linesWritten;
    }

    @Override
    public void close() throws IOException {
        if (writer != null) {
            writer.close();
        }
    }
}

/**
 * Classe responsável por escrever no arquivo de erro (ERRFILE).
 * Corresponde ao parágrafo 6200-Write-ERRFILE.
 */
class ErrorFileWriter implements AutoCloseable {
    private final BufferedWriter writer;
    private long recordsWrittenCount = 0;

    public ErrorFileWriter(String filePath) throws IOException {
        this.writer = Files.newBufferedWriter(Paths.get(filePath));
    }

    public void logInvalidGradeRecord(String originalRecord) throws IOException {
        writer.write(String.format("%-80s", "INVALID GRADE"));
        writer.newLine();
        recordsWrittenCount++;

        writer.write(String.format("%-80s", originalRecord));
        writer.newLine();
        recordsWrittenCount++;
    }

    public long getRecordsWrittenCount() {
        return recordsWrittenCount;
    }

    @Override
    public void close() throws IOException {
        if (writer != null) {
            writer.close();
        }
    }
}