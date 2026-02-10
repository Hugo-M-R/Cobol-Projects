package com.converted.cobol.mainframe.zos.ecbap;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * Serviço de aplicação principal que orquestra a conversão e execução
 * da lógica do programa COBOL TABLEWA.
 * Este serviço inicializa os dados, invoca os serviços de domínio para
 * processar a lógica de negócio e exibe os resultados.
 */
public class TablewaApplicationService {

    private final InMemoryDataRepository dataRepository;
    private final BasicTableAnalyticsService basicAnalyticsService;
    private final StudentAnalyticsService studentAnalyticsService;
    private final CompanyReportingService companyReportingService;
    private final StateSearchService stateSearchService;

    /**
     * Construtor que inicializa todos os serviços e repositórios necessários.
     */
    public TablewaApplicationService() {
        this.dataRepository = new InMemoryDataRepository();
        this.basicAnalyticsService = new BasicTableAnalyticsService();
        this.studentAnalyticsService = new StudentAnalyticsService();
        this.companyReportingService = new CompanyReportingService();
        this.stateSearchService = new StateSearchService();
    }

    /**
     * Ponto de entrada principal para a execução da lógica de negócio.
     * Orquestra o carregamento de dados, cálculos, buscas e geração de relatórios.
     * Corresponde ao parágrafo 0000-Mainline do COBOL.
     */
    public void run() {
        // 1000-Begin-Job -> 1100-Load-WS-Tables
        System.out.println("1000-Begin-Job: Initializing data...");
        List<Integer> numeric1DTable = dataRepository.load1DNumericTable();
        List<Student> students = dataRepository.loadStudentCourseTable();
        Company company = dataRepository.loadCompanyData();
        List<State> states = dataRepository.loadStateTable();
        System.out.println("Data loaded successfully.");
        System.out.println();

        // 2000-Process
        System.out.println("2000-Process: Starting main business logic...");

        // 2100-Do-Some-Calculating
        basicAnalyticsService.perform1DTableCalculations(numeric1DTable);
        studentAnalyticsService.printStudentCourseReport(students);
        companyReportingService.generateAllReports(company);

        // 2200-Do-Some-Searching
        studentAnalyticsService.performAllSearches(students);

        // 2300-Do-Some-Searching-All
        stateSearchService.performStateSearch(states, "TN");

        // 3000-End-Job
        System.out.println("3000-EOJ: ");
        System.out.println("Normally, I would have something to do here");
    }

    /**
     * Método main que serve como ponto de entrada da aplicação Java.
     * Apenas instancia e executa o serviço de aplicação.
     *
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        new TablewaApplicationService().run();
    }
}

// -----------------------------------------------------------------------------
// Camada de Domínio (Entidades, Value Objects, Enums)
// -----------------------------------------------------------------------------

/**
 * Representa um estudante. É uma entidade identificada pelo seu nome.
 *
 * @param name O nome do estudante.
 * @param enrollments A lista de cursos em que o estudante está matriculado.
 */
record Student(String name, List<CourseEnrollment> enrollments) {
}

/**
 * Representa a matrícula de um estudante em um curso, incluindo a nota.
 * É um Value Object.
 *
 * @param courseName O nome do curso.
 * @param grade A nota obtida no curso.
 */
record CourseEnrollment(String courseName, Grade grade) {
}

/**
 * Enumeração para as notas válidas, modelando o nível 88 `WS-SC-Valid-Grade`.
 */
enum Grade {
    A("A"), B("B"), C("C"), D("D"), F("F"), INVALID("?");

    private final String value;

    Grade(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public static Grade fromString(String text) {
        return Arrays.stream(values())
                .filter(g -> g.value.equalsIgnoreCase(text))
                .findFirst()
                .orElse(INVALID);
    }
}

/**
 * Representa a empresa como um todo, contendo suas divisões.
 * É a raiz do agregado de Company.
 *
 * @param divisions A lista de divisões da empresa.
 */
record Company(List<Division> divisions) {
}

/**
 * Representa uma divisão da empresa, contendo suas regiões.
 *
 * @param name O nome da divisão.
 * @param regions A lista de regiões dentro da divisão.
 */
record Division(String name, List<Region> regions) {
}

/**
 * Representa uma região, contendo os dados de vendas trimestrais.
 *
 * @param name O nome da região.
 * @param quarterlySales A lista de vendas trimestrais.
 */
record Region(String name, List<BigDecimal> quarterlySales) {
}

/**
 * Representa um estado dos EUA. É um Value Object.
 * Implementa Comparable para permitir a busca binária (SEARCH ALL).
 *
 * @param fullName O nome completo do estado.
 * @param abbreviatedName O nome abreviado.
 * @param twoLetterCode O código de duas letras.
 */
record State(String fullName, String abbreviatedName, String twoLetterCode) implements Comparable<State> {
    @Override
    public int compareTo(State other) {
        return this.twoLetterCode.compareTo(other.twoLetterCode);
    }
}


// -----------------------------------------------------------------------------
// Camada de Domínio (Serviços de Domínio)
// -----------------------------------------------------------------------------

/**
 * Serviço de domínio para realizar cálculos analíticos básicos.
 * Corresponde à primeira parte do parágrafo 2100-Do-Some-Calculating.
 */
class BasicTableAnalyticsService {

    /**
     * Realiza e exibe os cálculos de MAX, SUM e MEAN em uma lista de números.
     *
     * @param numbers A lista de inteiros para os cálculos.
     */
    public void perform1DTableCalculations(List<Integer> numbers) {
        System.out.println("--- Performing 1D Table Calculations ---");

        // Encontrar o valor máximo
        int max = numbers.stream().mapToInt(Integer::intValue).max().orElse(0);
        System.out.println("Find the Max Number: ");
        System.out.println("Function - Max Number - 1D table is: " + max);

        // Somar os valores
        int sum = numbers.stream().mapToInt(Integer::intValue).sum();
        System.out.println("Total the values: ");
        System.out.println("Function - Total - 1D table is: " + sum);

        // Calcular a média
        double average = numbers.stream().mapToInt(Integer::intValue).average().orElse(0.0);
        System.out.println("Average(MEAN) the values: ");
        System.out.printf("Function - Average of Values - 1D table is: %.2f%n", average);

        System.out.println("----------------------------------------");
        System.out.println();
    }
}

/**
 * Serviço de domínio para análises e buscas relacionadas a estudantes.
 * Corresponde aos parágrafos 2100 (parte do relatório de estudantes) e 2200.
 */
class StudentAnalyticsService {

    /**
     * Imprime um relatório de todos os estudantes e seus cursos/notas.
     * Corresponde a uma parte de 2100-Do-Some-Calculating.
     *
     * @param students A lista de estudantes.
     */
    public void printStudentCourseReport(List<Student> students) {
        System.out.println("On to 2D tables!!!");
        System.out.println();
        System.out.println("--- Student Course and Grade Report ---");
        for (Student student : students) {
            System.out.println();
            System.out.println(student.name());
            for (CourseEnrollment enrollment : student.enrollments()) {
                System.out.printf("Course: %s  Grade: %s%n",
                        enrollment.courseName(),
                        enrollment.grade().getValue());
            }
        }
        System.out.println("---------------------------------------");
        System.out.println();
    }

    /**
     * Executa todas as buscas sequenciais definidas no programa COBOL.
     * Corresponde ao parágrafo 2200-Do-Some-Searching.
     *
     * @param students A lista de estudantes para buscar.
     */
    public void performAllSearches(List<Student> students) {
        System.out.println("Searching Tables!!!");
        System.out.println();

        findMusician(students, "PIAN003", Grade.B, "got an B in PIAN003.");
        System.out.println();
        System.out.println("Searching Again!");
        System.out.println();

        findMusician(students, "TUBA567", Grade.A, "got an A in TUBA567.");
        System.out.println();
        System.out.println("Searching Again!");
        System.out.println();

        findStudentTakingCourse("SALLY HARRIS", "EART164", students);
        System.out.println();
        System.out.println("Searching Again!");
        System.out.println();

        findFirstStudentInCourses(Set.of("TRIG551", "DRUM310"), students);
        System.out.println();
        System.out.println("Searching Again!");
        System.out.println();

        findAllStudentsByCoursePrefix("BIOL", students, true); // Encontra apenas a primeira ocorrência por estudante
        System.out.println();
        System.out.println("Searching Again!");
        System.out.println();

        findAllStudentsByCoursePrefix("BIOL", students, false); // Encontra todas as ocorrências
        System.out.println();
        System.out.println("Searching Again!");
        System.out.println();

        findStudentGrade("LISA CRUDUP", "PSYC23A", students);
        System.out.println();
        System.out.println("Searching Again!");
        System.out.println();

        findInvalidGrades(students);
        System.out.println();
        System.out.println("Done Searching Tables!!!");
        System.out.println();
    }

    private void findMusician(List<Student> students, String course, Grade grade, String message) {
        Optional<Student> foundStudent = students.stream()
                .filter(s -> s.enrollments().stream()
                        .anyMatch(e -> e.courseName().equals(course) && e.grade() == grade))
                .findFirst();

        foundStudent.ifPresent(student -> {
            System.out.println("*** Musician Found ***");
            System.out.println(student.name() + " " + message);
        });
    }

    private void findStudentTakingCourse(String studentName, String courseName, List<Student> students) {
        boolean found = students.stream()
                .filter(s -> s.name().trim().equals(studentName))
                .anyMatch(s -> s.enrollments().stream()
                        .anyMatch(e -> e.courseName().equals(courseName)));

        if (found) {
            System.out.println("*** Student Found ***");
            System.out.println(studentName + " has taken " + courseName + ".");
        }
    }

    private void findFirstStudentInCourses(Set<String> courseNames, List<Student> students) {
        students.stream()
                .flatMap(student -> student.enrollments().stream()
                        .filter(e -> courseNames.contains(e.courseName()))
                        .map(e -> new AbstractMap.SimpleEntry<>(student, e.courseName()))
                )
                .findFirst()
                .ifPresent(entry -> {
                    System.out.println("*** Student Found ***");
                    System.out.println(entry.getKey().name() + " has taken " + entry.getValue() + ".");
                });
    }

    private void findAllStudentsByCoursePrefix(String prefix, List<Student> students, boolean firstMatchOnly) {
        System.out.println("Find EVERYBODY who's studied " + prefix + " ogy");
        students.forEach(student -> {
            Stream<CourseEnrollment> enrollmentStream = student.enrollments().stream()
                    .filter(e -> e.courseName().startsWith(prefix));

            if (firstMatchOnly) {
                enrollmentStream = enrollmentStream.limit(1);
            }

            enrollmentStream.forEach(enrollment -> {
                System.out.println("*** Student Found ***");
                System.out.println(student.name() + " has taken " + enrollment.courseName() + ".");
            });
        });
    }

    private void findStudentGrade(String studentName, String courseName, List<Student> students) {
        Optional<CourseEnrollment> foundEnrollment = students.stream()
                .filter(s -> s.name().trim().equals(studentName))
                .flatMap(s -> s.enrollments().stream())
                .filter(e -> e.courseName().equals(courseName))
                .findFirst();

        if (foundEnrollment.isPresent()) {
            System.out.println("*** Student Found ***");
            System.out.printf("%s has taken %s and recieved a %s.%n",
                    studentName,
                    courseName,
                    foundEnrollment.get().grade().getValue());
        } else {
            System.out.println("<<< Student Not Found >>>");
        }
    }

    private void findInvalidGrades(List<Student> students) {
        System.out.println("Are there any records with invalid grades?");
        boolean badGradesFound = false;
        for (Student student : students) {
            for (CourseEnrollment enrollment : student.enrollments()) {
                if (enrollment.grade() == Grade.INVALID) {
                    badGradesFound = true;
                    System.out.println("*** Bad Grade Found ***");
                    System.out.printf("%s has taken %s and recieved a %s.%n",
                            student.name(),
                            enrollment.courseName(),
                            enrollment.grade().getValue());
                }
            }
        }
        if (!badGradesFound) {
            System.out.println("<<< No Bad Grades were found. >>>");
        }
    }
}

/**
 * Serviço de domínio para gerar relatórios de vendas da empresa.
 * Corresponde à parte de 3D tables do parágrafo 2100-Do-Some-Calculating.
 */
class CompanyReportingService {
    private final DecimalFormat currencyFormat = new DecimalFormat("###,##0");
    private final DecimalFormat averageFormat = new DecimalFormat("ZZZZZ9.99");

    /**
     * Gera todos os relatórios de vendas da empresa.
     *
     * @param company O objeto Company contendo todos os dados de vendas.
     */
    public void generateAllReports(Company company) {
        System.out.println("On to 3D tables!!!");
        System.out.println();

        BigDecimal totalCompanySales = calculateTotalCompanySales(company);
        System.out.println("Company Total: " + currencyFormat.format(totalCompanySales));
        System.out.println();

        generateTotalSalesReport(company);
        generateFourthQuarterReport(company);
        generateAverageSalesReport(company);
    }

    private void generateTotalSalesReport(Company company) {
        System.out.println("<<< Using SUM ALL >>>");
        System.out.println("Company Totals Report - By Region");
        System.out.println();

        for (Division division : company.divisions()) {
            for (Region region : division.regions()) {
                BigDecimal regionTotal = region.quarterlySales().stream().reduce(BigDecimal.ZERO, BigDecimal::add);
                System.out.printf("Total for Region: %s is %s%n", region.name(), currencyFormat.format(regionTotal));
            }
            BigDecimal divisionTotal = division.regions().stream()
                    .flatMap(r -> r.quarterlySales().stream())
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            System.out.printf("     Total for Division: %s is %s%n", division.name(), currencyFormat.format(divisionTotal));
            System.out.println();
        }
        BigDecimal companyTotal = calculateTotalCompanySales(company);
        System.out.println("          Total for Company is: " + currencyFormat.format(companyTotal));
        System.out.println();
    }

    private void generateFourthQuarterReport(Company company) {
        System.out.println("<<< Using SUM ALL >>>");
        System.out.println();
        System.out.println("Company Totals Report");
        System.out.println("By Region - 4th Quarter Only");
        System.out.println();

        for (Division division : company.divisions()) {
            for (Region region : division.regions()) {
                BigDecimal regionQ4Total = region.quarterlySales().get(3); // Index 3 is 4th quarter
                System.out.printf("Total for Region: %s is %s%n", region.name(), currencyFormat.format(regionQ4Total));
            }
            BigDecimal divisionQ4Total = division.regions().stream()
                    .map(r -> r.quarterlySales().get(3))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            System.out.printf("     Total for Division: %s is %s%n", division.name(), currencyFormat.format(divisionQ4Total));
            System.out.println();
        }
        BigDecimal companyQ4Total = company.divisions().stream()
                .flatMap(d -> d.regions().stream())
                .map(r -> r.quarterlySales().get(3))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        System.out.println("          Total for Company is: " + currencyFormat.format(companyQ4Total));
        System.out.println();
    }

    private void generateAverageSalesReport(Company company) {
        System.out.println("<<< Using SUM ALL >>>");
        System.out.println();
        System.out.println("Company Totals Report - By Region");
        System.out.println("Average per Region and Division");
        System.out.println();

        for (Division division : company.divisions()) {
            for (Region region : division.regions()) {
                BigDecimal regionAvg = calculateAverage(region.quarterlySales());
                System.out.printf("Average for Region: %s is %s%n", region.name(), averageFormat.format(regionAvg));
            }
            List<BigDecimal> allDivisionSales = division.regions().stream()
                    .flatMap(r -> r.quarterlySales().stream())
                    .collect(Collectors.toList());
            BigDecimal divisionAvg = calculateAverage(allDivisionSales);
            System.out.printf("     Average for Division: %s is %s%n", division.name(), averageFormat.format(divisionAvg));
            System.out.println();
        }

        List<BigDecimal> allCompanySales = company.divisions().stream()
                .flatMap(d -> d.regions().stream())
                .flatMap(r -> r.quarterlySales().stream())
                .collect(Collectors.toList());
        BigDecimal companyAvg = calculateAverage(allCompanySales);
        System.out.println("          Average for Region/Division/Company is: " + averageFormat.format(companyAvg));
        System.out.println();
    }

    private BigDecimal calculateTotalCompanySales(Company company) {
        return company.divisions().stream()
                .flatMap(d -> d.regions().stream())
                .flatMap(r -> r.quarterlySales().stream())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal calculateAverage(List<BigDecimal> values) {
        if (values.isEmpty()) {
            return BigDecimal.ZERO;
        }
        BigDecimal sum = values.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        return sum.divide(new BigDecimal(values.size()), 2, RoundingMode.HALF_UP);
    }
}

/**
 * Serviço de domínio para realizar buscas na tabela de estados.
 * Corresponde ao parágrafo 2300-Do-Some-Searching-All.
 */
class StateSearchService {

    /**
     * Realiza uma busca binária (SEARCH ALL) na lista de estados.
     *
     * @param states A lista de estados (deve estar ordenada por twoLetterCode).
     * @param stateCode O código do estado a ser procurado.
     */
    public void performStateSearch(List<State> states, String stateCode) {
        System.out.println("Searching Tables using ALL");
        System.out.println();

        // A lista já está ordenada pelo repositório.
        // Criamos um objeto 'dummy' para a busca.
        State searchKey = new State(null, null, stateCode);
        int index = Collections.binarySearch(states, searchKey, Comparator.comparing(State::twoLetterCode));

        if (index >= 0) {
            State foundState = states.get(index);
            System.out.printf("%s is also known as %s and it's full name is %s.%n",
                    foundState.twoLetterCode(),
                    foundState.abbreviatedName().trim(),
                    foundState.fullName().trim());
        } else {
            System.out.println("RECORD NOT FOUND");
        }

        System.out.println();
        System.out.println("Done Searching Tables with ALL!!!");
        System.out.println();
    }
}


// -----------------------------------------------------------------------------
// Camada de Infraestrutura/Dados
// -----------------------------------------------------------------------------

/**
 * Repositório em memória que simula o carregamento de dados da WORKING-STORAGE.
 * Contém os dados hardcoded do programa COBOL e métodos para parseá-los
 * em objetos de domínio Java.
 * Corresponde ao parágrafo 1100-Load-WS-Tables.
 */
class InMemoryDataRepository {

    // Corresponde a WS-1DN-HOLD
    private static final String DATA_1DN_HOLD = "0001000040000500002000030";

    // Corresponde a WS-St-Crs-HOLD
    private static final String DATA_STUDENT_COURSE_HOLD =
            "ROBERT K KAHN       " + "ANTH101BCALC687ASOCS200CALGB12BAPHYS002AFLUT140C" +
            "LISA CRUDUP         " + "BIOL201ATRIG551DSHAK213APSYC23ABBIOL002CDRUM310C" +
            "RICHARD HILDEBRAND  " + "POLY555CGEOM231ARLIT560DBIOL13DBMECH002AACCO140B" +
            "LORETTA PANTOLINE   " + "TUBA567ASTAT043CSHOP980ACHEM534HASTR002BVIOL610B" +
            "SALLY HARRIS        " + "MEDC522CPIAN003BSPAN760AEART164BRUSS002BPIAN170A";

    // Corresponde a WS-3DI-HOLD
    private static final String DATA_3DI_HOLD =
            "3D-A1A1LB100100001000010000100A1LB200200002000020000200A1LB300300003000030000300A1LB400400004000040000400A1LB500500005000050000500" +
            "3D-A2A2LB100100001000010000100A2LB200200002000020000200A2LB300300003000030000300A2LB400400004000040000400A2LB500500005000050000500" +
            "3D-A3A3LB100100001000010000100A3LB200200002000020000200A3LB300300003000030000300A3LB400400004000040000400A3LB500500005000050000500" +
            "3D-A4A4LB100100001000010000100A4LB200200002000020000200A4LB300300003000030000300A4LB400400004000040000400A4LB500500005000050000500" +
            "3D-A5A5LB100100001000010000100A5LB200200002000020000200A5LB300300003000030000300A5LB400400004000040000400A5LB500500005000050000500";

    // Corresponde a WS-State-HOLD
    private static final String DATA_STATE_HOLD =
            "Alaska               Alaska AK" + "Alabama              Ala.   AL" + "Arkansas             Ark.   AR" +
            "Arizona              Ariz.  AZ" + "California           Calif. CA" + "Colorado             Colo.  CO" +
            "Connecticut          Conn.  CT" + "District of Columbia D.C.   DC" + "Delaware             Del.   DE" +
            "Florida              Fla.   FL" + "Georgia              Ga.    GA" + "Hawaii               Hawaii HI" +
            "Iowa                 Iowa   IA" + "Idaho                Idaho  ID" + "Illinois             Ill.   IL" +
            "Indiana              Ind.   IN" + "Kansas               Kans.  KS" + "Kentucky             Ky.    KY" +
            "Louisiana            La.    LA" + "Massachusetts        Mass.  MA" + "Maryland             Md.    MD" +
            "Maine                Maine  ME" + "Michigan             Mich.  MI" + "Minnesota            Minn.  MN" +
            "Missouri             Mo.    MO" + "Mississippi          Miss.  MS" + "Montana              Mont.  MT" +
            "North Carolina       N.C.   NC" + "North Dakota         N.D.   ND" + "Nebraska             Nebr.  NE" +
            "New Hampshire        N.H.   NH" + "New Jersey           N.J.   NJ" + "New Mexico           N.M.   NM" +
            "Nevada               Nev.   NV" + "New York             N.Y.   NY" + "Ohio                 Ohio   OH" +
            "Oklahoma             Okla.  OK" + "Oregon               Ore.   OR" + "Pennsylvania         Pa.    PA" +
            "Rhode Island         R.I.   RI" + "South Carolina       S.C.   SC" + "South Dakota         S.D.   SD" +
            "Tennessee            Tenn.  TN" + "Texas                Tex.   TX" + "Utah                 Utah   UT" +
            "Virginia             Va.    VA" + "Vermont              Vt.    VT" + "Washington           Wash.  WA" +
            "Wisconsin            Wis.   WI" + "West Virginia        W.Va.  WV" + "Wyoming              Wyo.   WY";

    /**
     * Carrega a tabela numérica 1D.
     *
     * @return Uma lista de inteiros.
     */
    public List<Integer> load1DNumericTable() {
        List<Integer> table = new ArrayList<>();
        for (int i = 0; i < DATA_1DN_HOLD.length(); i += 5) {
            table.add(Integer.parseInt(DATA_1DN_HOLD.substring(i, i + 5)));
        }
        return table;
    }

    /**
     * Carrega a tabela de estudantes e cursos.
     *
     * @return Uma lista de objetos Student.
     */
    public List<Student> loadStudentCourseTable() {
        List<Student> students = new ArrayList<>();
        final int studentRecordSize = 68; // 20 (name) + 48 (courses)
        final int studentCount = 5;

        for (int i = 0; i < studentCount; i++) {
            int offset = i * studentRecordSize;
            String studentName = DATA_STUDENT_COURSE_HOLD.substring(offset, offset + 20);
            String coursesData = DATA_STUDENT_COURSE_HOLD.substring(offset + 20, offset + studentRecordSize);

            List<CourseEnrollment> enrollments = new ArrayList<>();
            final int courseRecordSize = 8; // 7 (name) + 1 (grade)
            final int courseCount = 6;

            for (int j = 0; j < courseCount; j++) {
                int courseOffset = j * courseRecordSize;
                String courseName = coursesData.substring(courseOffset, courseOffset + 7);
                Grade grade = Grade.fromString(coursesData.substring(courseOffset + 7, courseOffset + 8));
                enrollments.add(new CourseEnrollment(courseName, grade));
            }
            students.add(new Student(studentName, enrollments));
        }
        return students;
    }

    /**
     * Carrega os dados da empresa (divisões, regiões, vendas).
     *
     * @return Um objeto Company.
     */
    public Company loadCompanyData() {
        List<Division> divisions = new ArrayList<>();
        final int divisionRecordSize = 155; // 5 + 5*(5+20)
        final int divisionCount = 5;

        for (int i = 0; i < divisionCount; i++) {
            int divOffset = i * divisionRecordSize;
            String divisionName = DATA_3DI_HOLD.substring(divOffset, divOffset + 5);
            List<Region> regions = new ArrayList<>();
            final int regionRecordSize = 25; // 5 (name) + 20 (sales)
            final int regionCount = 5;

            for (int j = 0; j < regionCount; j++) {
                int regOffset = divOffset + 5 + (j * regionRecordSize);
                String regionName = DATA_3DI_HOLD.substring(regOffset, regOffset + 5);
                String salesData = DATA_3DI_HOLD.substring(regOffset + 5, regOffset + 25);
                List<BigDecimal> sales = new ArrayList<>();
                for (int k = 0; k < salesData.length(); k += 5) {
                    sales.add(new BigDecimal(salesData.substring(k, k + 5)));
                }
                regions.add(new Region(regionName, sales));
            }
            divisions.add(new Division(divisionName, regions));
        }
        return new Company(divisions);
    }

    /**
     * Carrega a tabela de estados.
     *
     * @return Uma lista de objetos State, ordenada por código de duas letras.
     */
    public List<State> loadStateTable() {
        List<State> states = new ArrayList<>();
        final int stateRecordSize = 30;
        final int stateCount = 51;

        for (int i = 0; i < stateCount; i++) {
            int offset = i * stateRecordSize;
            String fullName = DATA_STATE_HOLD.substring(offset, offset + 21);
            String abbrevName = DATA_STATE_HOLD.substring(offset + 21, offset + 28);
            String twoLetterCode = DATA_STATE_HOLD.substring(offset + 28, offset + 30);
            states.add(new State(fullName, abbrevName, twoLetterCode));
        }
        // O COBOL 'ASCENDING KEY' garante que os dados já estão ordenados.
        // Apenas para garantir, vamos ordenar em Java também.
        Collections.sort(states);
        return states;
    }
}

// Helper class from StudentAnalyticsService to return a pair of values
// This is needed because Java records cannot be local to a method before Java 16
// and for compatibility, it's better to define it here.
final class AbstractMap {
    private AbstractMap() {}
    public static class SimpleEntry<K, V> {
        private final K key;
        private V value;
        public SimpleEntry(K key, V value) {
            this.key = key;
            this.value = value;
        }
        public K getKey() { return key; }
        public V getValue() { return value; }
        public V setValue(V value) {
            V oldValue = this.value;
            this.value = value;
            return oldValue;
        }
        @Override
        public boolean equals(Object o) {
            if (!(o instanceof SimpleEntry)) return false;
            SimpleEntry<?,?> e = (SimpleEntry<?,?>)o;
            return Objects.equals(key, e.getKey()) && Objects.equals(value, e.getValue());
        }
        @Override
        public int hashCode() {
            return Objects.hashCode(key) ^ Objects.hashCode(value);
        }
        @Override
        public String toString() {
            return key + "=" + value;
        }
    }
}