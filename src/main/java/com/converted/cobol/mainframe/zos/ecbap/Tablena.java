package com.converted.cobol.mainframe.zos.ecbap;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * Serviço de aplicação principal que orquestra a conversão e execução
 * da lógica do programa COBOL TABLENA.
 * <p>
 * Este serviço é o ponto de entrada e coordena o carregamento de dados,
 * a execução de cálculos, relatórios e pesquisas, seguindo um fluxo
 * semelhante ao `PROCEDURE DIVISION` do programa original.
 */
public class TablenaApplicationService {

    private final DataLoaderService dataLoaderService;
    private final CalculationService calculationService;
    private final ReportingService reportingService;
    private final StudentSearchService studentSearchService;
    private final StateSearchService stateSearchService;

    /**
     * Construtor que inicializa todos os serviços de domínio necessários.
     */
    public TablenaApplicationService() {
        this.dataLoaderService = new DataLoaderService();
        this.calculationService = new CalculationService();
        this.reportingService = new ReportingService();
        this.studentSearchService = new StudentSearchService();
        this.stateSearchService = new StateSearchService();
    }

    /**
     * Ponto de entrada principal da aplicação Java.
     * Cria uma instância do serviço de aplicação e executa o processo.
     *
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        new TablenaApplicationService().run();
    }

    /**
     * Orquestra o fluxo de alto nível da aplicação, espelhando o `0000-Mainline` do COBOL.
     */
    public void run() {
        // 1000-Begin-Job: Carrega os dados em estruturas de objetos.
        LoadedData data = initializeData();

        // 2000-Process: Executa a lógica de negócio principal.
        processData(data);

        // 3000-End-Job: Finaliza a execução.
        shutdown();
    }

    /**
     * Corresponde ao parágrafo `1000-Begin-Job` e `1100-Load-WS-Tables`.
     * Utiliza o DataLoaderService para carregar todos os dados definidos estaticamente
     * no programa COBOL em objetos de domínio Java.
     *
     * @return Um contêiner com todos os dados carregados.
     */
    private LoadedData initializeData() {
        System.out.println("1000-Begin-Job: Initializing and loading data...");
        List<Integer> numeric1DTable = dataLoaderService.loadNumeric1DTable();
        List<Student> students = dataLoaderService.loadStudentCourseData();
        CompanySalesData companySales = dataLoaderService.loadCompanySalesData();
        List<State> states = dataLoaderService.loadStateData();
        System.out.println("Data loading complete.");
        System.out.println("--------------------------------------------------");
        return new LoadedData(numeric1DTable, students, companySales, states);
    }

    /**
     * Corresponde ao parágrafo `2000-Process`.
     * Invoca os serviços de domínio para realizar cálculos, gerar relatórios e executar pesquisas.
     *
     * @param data Os dados de domínio carregados.
     */
    private void processData(LoadedData data) {
        System.out.println("2000-Process: Starting main business logic...");

        // Corresponde a 2100-Do-Some-Calculating
        calculationService.perform1DTableCalculations(data.numeric1DTable());
        reportingService.generateStudentCourseReport(data.students());
        reportingService.generateCompanySalesReport(data.companySales());

        // Corresponde a 2200-Do-Some-Searching
        studentSearchService.performAllSearches(data.students());

        // Corresponde a 2300-Do-Some-Searching-All
        stateSearchService.performBinarySearch(data.states());

        System.out.println("--------------------------------------------------");
    }

    /**
     * Corresponde ao parágrafo `3000-End-Job`.
     * Exibe uma mensagem de finalização.
     */
    private void shutdown() {
        System.out.println("3000-EOJ: End of Job.");
        System.out.println("Normally, I would have something to do here");
    }

    /**
     * Contêiner para todos os dados carregados, para facilitar a passagem entre métodos.
     */
    private record LoadedData(
        List<Integer> numeric1DTable,
        List<Student> students,
        CompanySalesData companySales,
        List<State> states
    ) {}
}

// --- DOMAIN MODEL (ENTITIES AND VALUE OBJECTS) ---

/**
 * Entidade que representa um Estudante.
 * Contém o nome do estudante e uma lista de seus cursos e notas.
 * Corresponde a uma entrada em `WS-SC-Student-Table`.
 */
class Student {
    private final String name;
    private final List<CourseGrade> courses;

    public Student(String name, List<CourseGrade> courses) {
        this.name = name;
        this.courses = Collections.unmodifiableList(courses);
    }

    public String getName() {
        return name;
    }

    public List<CourseGrade> getCourses() {
        return courses;
    }

    @Override
    public String toString() {
        return "Student{name='" + name + "', courses=" + courses.size() + "}";
    }
}

/**
 * Value Object que representa um curso e a nota obtida.
 * Corresponde a uma entrada em `WS-SC-Course-Table`.
 * Usamos um `record` Java 21 para imutabilidade e simplicidade.
 */
record CourseGrade(String courseName, String grade) {
    private static final Set<String> VALID_GRADES = Set.of("A", "B", "C", "D", "F");

    /**
     * Verifica se a nota é válida, espelhando a condição 88 `WS-SC-Valid-Grade`.
     * @return true se a nota for A, B, C, D ou F.
     */
    public boolean hasValidGrade() {
        return VALID_GRADES.contains(grade);
    }
}

/**
 * Value Object que representa um Estado dos EUA.
 * Corresponde a uma entrada em `WS-State-Table`.
 * Usamos um `record` Java 21. Implementa `Comparable` para permitir busca binária.
 */
record State(String fullName, String abbreviatedName, String abbreviation) implements Comparable<State> {
    @Override
    public int compareTo(State other) {
        return this.abbreviation.compareTo(other.abbreviation);
    }
}

/**
 * Entidade (Aggregate Root) que representa os dados de vendas da empresa.
 * Estrutura aninhada que espelha a tabela 3D `WS-3DI-Table-Storage`.
 */
class CompanySalesData {
    private final List<Division> divisions;

    public CompanySalesData(List<Division> divisions) {
        this.divisions = Collections.unmodifiableList(divisions);
    }

    public List<Division> getDivisions() {
        return divisions;
    }
}

/**
 * Entidade que representa uma Divisão da empresa.
 * Contém um nome e uma lista de Regiões.
 */
class Division {
    private final String name;
    private final List<Region> regions;

    public Division(String name, List<Region> regions) {
        this.name = name;
        this.regions = Collections.unmodifiableList(regions);
    }

    public String getName() {
        return name;
    }

    public List<Region> getRegions() {
        return regions;
    }
}

/**
 * Entidade que representa uma Região dentro de uma Divisão.
 * Contém um nome e uma lista de vendas trimestrais.
 */
class Region {
    private final String name;
    private final List<BigDecimal> quarterlySales;

    public Region(String name, List<BigDecimal> quarterlySales) {
        this.name = name;
        this.quarterlySales = Collections.unmodifiableList(quarterlySales);
    }

    public String getName() {
        return name;
    }

    public List<BigDecimal> getQuarterlySales() {
        return quarterlySales;
    }
}


// --- DATA LOADING SERVICE ---

/**
 * Serviço responsável por carregar os dados estáticos (hardcoded) do COBOL
 * em objetos de domínio Java. Corresponde ao parágrafo `1100-Load-WS-Tables`.
 */
class DataLoaderService {

    // Origem: WS-1DN-HOLD
    private static final String DATA_1DN_HOLD = "0001000040000500002000030";

    // Origem: WS-St-Crs-HOLD
    private static final String DATA_STUDENT_COURSE_HOLD =
        "ROBERT K KAHN       " + "ANTH101BCALC687ASOCS200CALGB12BAPHYS002AFLUT140C" +
        "LISA CRUDUP         " + "BIOL201ATRIG551DSHAK213APSYC23ABBIOL002CDRUM310C" +
        "RICHARD HILDEBRAND  " + "POLY555CGEOM231ARLIT560DBIOL13DBMECH002AACCO140B" +
        "LORETTA PANTOLINE   " + "TUBA567ASTAT043CSHOP980ACHEM534HASTR002BVIOL610B" +
        "SALLY HARRIS        " + "MEDC522CPIAN003BSPAN760AEART164BRUSS002BPIAN170A";

    // Origem: WS-3DI-HOLD
    private static final String DATA_3DI_HOLD =
        // Division 1
        "3D-A1" + "A1LB1" + "00100001000010000100" + "A1LB2" + "00200002000020000200" +
        "A1LB3" + "00300003000030000300" + "A1LB4" + "00400004000040000400" + "A1LB5" + "00500005000050000500" +
        // Division 2
        "3D-A2" + "A2LB1" + "00100001000010000100" + "A2LB2" + "00200002000020000200" +
        "A2LB3" + "00300003000030000300" + "A2LB4" + "00400004000040000400" + "A2LB5" + "00500005000050000500" +
        // Division 3
        "3D-A3" + "A3LB1" + "00100001000010000100" + "A3LB2" + "00200002000020000200" +
        "A3LB3" + "00300003000030000300" + "A3LB4" + "00400004000040000400" + "A3LB5" + "00500005000050000500" +
        // Division 4
        "3D-A4" + "A4LB1" + "00100001000010000100" + "A4LB2" + "00200002000020000200" +
        "A4LB3" + "00300003000030000300" + "A4LB4" + "00400004000040000400" +
        "A4LB5" + "00500005000050000500" +
        // Division 5
        "3D-A5" + "A5LB1" + "00100001000010000100" + "A5LB2" + "00200002000020000200" +
        "A5LB3" + "00300003000030000300" + "A5LB4" + "00400004000040000400" + "A5LB5" + "00500005000050000500";

    // Origem: WS-State-HOLD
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
     * Carrega os dados da tabela numérica 1D.
     * @return Uma lista de inteiros.
     */
    public List<Integer> loadNumeric1DTable() {
        List<Integer> table = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            String value = DATA_1DN_HOLD.substring(i * 5, (i + 1) * 5);
            table.add(Integer.parseInt(value));
        }
        return table;
    }

    /**
     * Carrega os dados de estudantes e seus cursos.
     * @return Uma lista de entidades Student.
     */
    public List<Student> loadStudentCourseData() {
        List<Student> students = new ArrayList<>();
        int studentRecordLength = 20 + 48; // Name + 6 courses * 8 chars
        for (int i = 0; i < 5; i++) {
            int offset = i * studentRecordLength;
            String name = DATA_STUDENT_COURSE_HOLD.substring(offset, offset + 20).stripTrailing();
            String coursesData = DATA_STUDENT_COURSE_HOLD.substring(offset + 20, offset + studentRecordLength);

            List<CourseGrade> courses = new ArrayList<>();
            int courseRecordLength = 8; // CourseName(7) + Grade(1)
            for (int j = 0; j < 6; j++) {
                int courseOffset = j * courseRecordLength;
                String courseName = coursesData.substring(courseOffset, courseOffset + 7);
                String grade = coursesData.substring(courseOffset + 7, courseOffset + 8);
                courses.add(new CourseGrade(courseName, grade));
            }
            students.add(new Student(name, courses));
        }
        return students;
    }

    /**
     * Carrega os dados de vendas da empresa (estrutura 3D).
     * @return A entidade raiz CompanySalesData.
     */
    public CompanySalesData loadCompanySalesData() {
        List<Division> divisions = new ArrayList<>();
        int divisionRecordLength = 5 + (5 * (5 + 20)); // DivName + 5 * (RegName + 4*Sales)
        for (int i = 0; i < 5; i++) {
            int divOffset = i * divisionRecordLength;
            String divName = DATA_3DI_HOLD.substring(divOffset, divOffset + 5);

            List<Region> regions = new ArrayList<>();
            int regionRecordLength = 5 + 20; // RegName + 4*Sales
            for (int j = 0; j < 5; j++) {
                int regOffset = divOffset + 5 + (j * regionRecordLength);
                String regName = DATA_3DI_HOLD.substring(regOffset, regOffset + 5);
                String salesData = DATA_3DI_HOLD.substring(regOffset + 5, regOffset + regionRecordLength);

                List<BigDecimal> quarterlySales = new ArrayList<>();
                for (int k = 0; k < 4; k++) {
                    String saleValue = salesData.substring(k * 5, (k + 1) * 5);
                    quarterlySales.add(new BigDecimal(saleValue));
                }
                regions.add(new Region(regName, quarterlySales));
            }
            divisions.add(new Division(divName, regions));
        }
        return new CompanySalesData(divisions);
    }

    /**
     * Carrega os dados dos estados.
     * @return Uma lista de Value Objects State.
     */
    public List<State> loadStateData() {
        List<State> states = new ArrayList<>();
        int stateRecordLength = 30;
        int numStates = DATA_STATE_HOLD.length() / stateRecordLength;
        for (int i = 0; i < numStates; i++) {
            int offset = i * stateRecordLength;
            String record = DATA_STATE_HOLD.substring(offset, offset + stateRecordLength);
            String fullName = record.substring(0, 21).stripTrailing();
            String abbrevName = record.substring(21, 28).stripTrailing();
            String abbrev = record.substring(28, 30);
            states.add(new State(fullName, abbrevName, abbrev));
        }
        return states;
    }
}

// --- DOMAIN SERVICES ---

/**
 * Serviço de domínio para realizar cálculos diversos.
 * Corresponde a partes do parágrafo `2100-Do-Some-Calculating`.
 */
class CalculationService {

    /**
     * Realiza e exibe cálculos de MAX, SUM e MEAN em uma lista de números.
     * Demonstra a abordagem funcional (Streams) e a iterativa (loop),
     * como no programa COBOL original.
     *
     * @param data A lista de inteiros da tabela 1D numérica.
     */
    public void perform1DTableCalculations(List<Integer> data) {
        System.out.println("2100-Do-Some-Calculating: 1D Table Metrics");

        // --- MAX ---
        System.out.println("Find the Max Number: ");
        int maxStream = data.stream().mapToInt(v -> v).max().orElse(0);
        System.out.println("Function - Max Number - 1D table is: " + maxStream);

        int maxLoop = Integer.MIN_VALUE;
        for (int val : data) {
            if (val > maxLoop) {
                maxLoop = val;
            }
        }
        System.out.println(" Perform - Max Number - 1D table is: " + maxLoop);

        // --- SUM ---
        System.out.println("Total the values: ");
        int sumStream = data.stream().mapToInt(v -> v).sum();
        System.out.println("Function - Total - 1D table is: " + sumStream);

        int sumLoop = 0;
        for (int val : data) {
            sumLoop += val;
        }
        System.out.println(" Perform - Total - 1D table is: " + sumLoop);

        // --- MEAN (AVERAGE) ---
        System.out.println("Average(MEAN) the values: ");
        double avgStream = data.stream().mapToInt(v -> v).average().orElse(0.0);
        System.out.println("Function - Average of Values - 1D table is: " + avgStream);

        if (!data.isEmpty()) {
            double avgLoop = (double) sumLoop / data.size();
            System.out.println(" Perform - Average of Values - 1D table is: " + avgLoop);
        }
        System.out.println();
    }
}

/**
 * Serviço de domínio focado na geração de relatórios.
 * Encapsula a lógica de formatação e exibição de dados complexos.
 */
class ReportingService {

    private static final DecimalFormat AVG_FORMAT = new DecimalFormat("######0.00");

    /**
     * Gera um relatório de estudantes com seus cursos e notas.
     * Corresponde a uma parte de `2100-Do-Some-Calculating`.
     *
     * @param students A lista de estudantes.
     */
    public void generateStudentCourseReport(List<Student> students) {
        System.out.println("On to 2D tables!!!");
        System.out.println();
        System.out.println("--- Student Course and Grade Report ---");
        for (Student student : students) {
            System.out.println();
            System.out.println(student.getName());
            for (CourseGrade course : student.getCourses()) {
                System.out.printf("Course: %s  Grade: %s%n", course.courseName(), course.grade());
            }
        }
        System.out.println("---------------------------------------");
        System.out.println();
    }

    /**
     * Orquestra a geração de todos os relatórios de vendas da empresa.
     *
     * @param salesData Os dados de vendas da empresa.
     */
    public void generateCompanySalesReport(CompanySalesData salesData) {
        System.out.println("On to 3D tables!!!");
        System.out.println();

        BigDecimal totalCompanySales = calculateTotalCompanySales(salesData);
        System.out.println("Company Total: " + totalCompanySales);
        System.out.println();

        generateSubtotalReport(salesData);
        generateQ4SubtotalReport(salesData);
        generateAverageReport(salesData);
    }

    private BigDecimal calculateTotalCompanySales(CompanySalesData salesData) {
        return salesData.getDivisions().stream()
            .flatMap(div -> div.getRegions().stream())
            .flatMap(reg -> reg.getQuarterlySales().stream())
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private void generateSubtotalReport(CompanySalesData salesData) {
        System.out.println("Company Totals Report - By Region");
        System.out.println();
        BigDecimal companyTotal = BigDecimal.ZERO;

        for (Division division : salesData.getDivisions()) {
            BigDecimal divisionTotal = BigDecimal.ZERO;
            for (Region region : division.getRegions()) {
                BigDecimal regionTotal = region.getQuarterlySales().stream()
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
                System.out.printf("Total for Region: %s is %s%n", region.getName(), regionTotal);
                divisionTotal = divisionTotal.add(regionTotal);
            }
            System.out.printf("     Total for Division: %s is %s%n", division.getName(), divisionTotal);
            System.out.println();
            companyTotal = companyTotal.add(divisionTotal);
        }
        System.out.println("          Total for Company is: " + companyTotal);
        System.out.println();
    }

    private void generateQ4SubtotalReport(CompanySalesData salesData) {
        System.out.println("Company Totals Report");
        System.out.println("By Region - 4th Quarter Only");
        System.out.println();
        BigDecimal companyTotal = BigDecimal.ZERO;

        for (Division division : salesData.getDivisions()) {
            BigDecimal divisionTotal = BigDecimal.ZERO;
            for (Region region : division.getRegions()) {
                // Acessa diretamente o 4º trimestre (índice 3)
                BigDecimal regionTotal = region.getQuarterlySales().get(3);
                System.out.printf("Total for Region: %s is %s%n", region.getName(), regionTotal);
                divisionTotal = divisionTotal.add(regionTotal);
            }
            System.out.printf("     Total for Division: %s is %s%n", division.getName(), divisionTotal);
            System.out.println();
            companyTotal = companyTotal.add(divisionTotal);
        }
        System.out.println("          Total for Company is: " + companyTotal);
        System.out.println();
    }

    private void generateAverageReport(CompanySalesData salesData) {
        System.out.println("Company Totals Report - By Region");
        System.out.println("Average per Region and Division");
        System.out.println();

        BigDecimal companyTotal = BigDecimal.ZERO;
        long companyCounter = 0;

        for (Division division : salesData.getDivisions()) {
            BigDecimal divisionTotal = BigDecimal.ZERO;
            long divisionCounter = 0;

            for (Region region : division.getRegions()) {
                BigDecimal regionTotal = BigDecimal.ZERO;
                long regionCounter = 0;
                for (BigDecimal sale : region.getQuarterlySales()) {
                    regionTotal = regionTotal.add(sale);
                    regionCounter++;
                }

                if (regionCounter > 0) {
                    BigDecimal regionAvg = regionTotal.divide(BigDecimal.valueOf(regionCounter), 2, RoundingMode.HALF_UP);
                    System.out.printf("Average for Region: %s is %s%n", region.getName(), AVG_FORMAT.format(regionAvg));
                }

                divisionTotal = divisionTotal.add(regionTotal);
                divisionCounter += regionCounter;
            }

            if (divisionCounter > 0) {
                BigDecimal divisionAvg = divisionTotal.divide(BigDecimal.valueOf(divisionCounter), 2, RoundingMode.HALF_UP);
                System.out.printf("     Average for Division: %s is %s%n", division.getName(), AVG_FORMAT.format(divisionAvg));
            }
            System.out.println();

            companyTotal = companyTotal.add(divisionTotal);
            companyCounter += divisionCounter;
        }

        if (companyCounter > 0) {
            BigDecimal companyAvg = companyTotal.divide(BigDecimal.valueOf(companyCounter), 2, RoundingMode.HALF_UP);
            System.out.println("          Average for Region/Division/Company is: " + AVG_FORMAT.format(companyAvg));
        }
        System.out.println();
    }
}

/**
 * Serviço de domínio para realizar pesquisas na lista de estudantes.
 * Corresponde ao parágrafo `2200-Do-Some-Searching`.
 */
class StudentSearchService {

    public void performAllSearches(List<Student> students) {
        System.out.println("2200-Do-Some-Searching: Starting table searches...");
        System.out.println();

        findMusician(students, "PIAN003", "B");
        findMusician(students, "TUBA567", "A");
        findIfStudentTakesCourse(students, "SALLY HARRIS", "EART164");
        findFirstStudentInCourses(students, List.of("TRIG551", "DRUM310"));
        findAllStudentsInCourseByPrefix_firstMatch(students, "BIOL");
        findAllStudentsInCourseByPrefix_allMatches(students, "BIOL");
        findStudentGradeInCourse(students, "LISA CRUDUP", "PSYC23A");
        findRecordsWithInvalidGrades(students);

        System.out.println("Done Searching Tables!!!");
        System.out.println();
    }

    private void findMusician(List<Student> students, String course, String grade) {
        System.out.println("Searching for musician with " + course + " and grade " + grade + "...");
        Optional<Student> found = students.stream()
            .filter(s -> s.getCourses().stream().anyMatch(c -> c.courseName().equals(course) && c.grade().equals(grade)))
            .findFirst();

        found.ifPresent(student -> {
            System.out.println("*** Musician Found ***");
            System.out.printf("%s got a %s in %s.%n", student.getName(), grade, course);
        });
        System.out.println();
    }

    private void findIfStudentTakesCourse(List<Student> students, String studentName, String course) {
        System.out.printf("Is %s taking %s?%n", studentName, course);
        boolean found = students.stream()
            .filter(s -> s.getName().equals(studentName))
            .anyMatch(s -> s.getCourses().stream().anyMatch(c -> c.courseName().equals(course)));

        if (found) {
            System.out.println("*** Student Found ***");
            System.out.printf("%s has taken %s.%n", studentName, course);
        }
        System.out.println();
    }

    private void findFirstStudentInCourses(List<Student> students, List<String> courses) {
        System.out.printf("Find ANYONE who's studied %s%n", String.join(" or ", courses));
        for (Student student : students) {
            for (CourseGrade course : student.getCourses()) {
                if (courses.contains(course.courseName())) {
                    System.out.println("*** Student Found ***");
                    System.out.printf("%s has taken %s.%n", student.getName(), course.courseName());
                    System.out.println();
                    return; // Found the first one, stop searching
                }
            }
        }
    }

    private void findAllStudentsInCourseByPrefix_firstMatch(List<Student> students, String prefix) {
        System.out.printf("Find EVERYBODY who's studied %s (first match per student)%n", prefix);
        for (Student student : students) {
            Optional<CourseGrade> foundCourse = student.getCourses().stream()
                .filter(c -> c.courseName().startsWith(prefix))
                .findFirst();

            foundCourse.ifPresent(course -> {
                System.out.println("*** Student Found ***");
                System.out.printf("%s has taken %s.%n", student.getName(), course.courseName());
            });
        }
        System.out.println();
    }

    private void findAllStudentsInCourseByPrefix_allMatches(List<Student> students, String prefix) {
        System.out.printf("Find EVERYBODY who's studied %s (all matches per student)%n", prefix);
        for (Student student : students) {
            for (CourseGrade course : student.getCourses()) {
                if (course.courseName().startsWith(prefix)) {
                    System.out.println("*** Student Found ***");
                    System.out.printf("%s has taken %s.%n", student.getName(), course.courseName());
                }
            }
        }
        System.out.println();
    }

    private void findStudentGradeInCourse(List<Student> students, String studentName, String courseName) {
        System.out.printf("What did %s get in %s?%n", studentName, courseName);
        Optional<CourseGrade> foundGrade = students.stream()
            .filter(s -> s.getName().equals(studentName))
            .flatMap(s -> s.getCourses().stream())
            .filter(c -> c.courseName().equals(courseName))
            .findFirst();

        if (foundGrade.isPresent()) {
            System.out.println("*** Student Found ***");
            System.out.printf("%s has taken %s and received a %s.%n", studentName, courseName, foundGrade.get().grade());
        } else {
            System.out.println("<<< Student Not Found >>>");
        }
        System.out.println();
    }

    private void findRecordsWithInvalidGrades(List<Student> students) {
        System.out.println("Are there any records with invalid grades?");
        boolean badGradeFound = false;
        for (Student student : students) {
            for (CourseGrade course : student.getCourses()) {
                if (!course.hasValidGrade()) {
                    System.out.println("*** Bad Grade Found ***");
                    System.out.printf("%s has taken %s and received a %s.%n", student.getName(), course.courseName(), course.grade());
                    badGradeFound = true;
                }
            }
        }
        if (!badGradeFound) {
            System.out.println("<<< No Bad Grades were found. >>>");
        }
        System.out.println();
    }
}

/**
 * Serviço de domínio para realizar buscas na tabela de Estados.
 * Corresponde ao parágrafo `2300-Do-Some-Searching-All`.
 */
class StateSearchService {

    /**
     * Realiza uma busca binária (equivalente a `SEARCH ALL`) na lista de estados.
     * A lista de estados deve estar pré-ordenada pela chave de busca.
     *
     * @param states A lista de estados.
     */
    public void performBinarySearch(List<State> states) {
        System.out.println("2300-Do-Some-Searching-All: Searching Tables using ALL (Binary Search)");
        System.out.println();

        // Garante que a lista está ordenada, como exigido por SEARCH ALL.
        // O DataLoader já os carrega em ordem, mas é uma boa prática garantir.
        List<State> sortedStates = new ArrayList<>(states);
        Collections.sort(sortedStates);

        String keyToSearch = "TN";
        State searchKey = new State(null, null, keyToSearch); // Dummy object for search

        int index = Collections.binarySearch(sortedStates, searchKey);

        if (index >= 0) {
            State foundState = sortedStates.get(index);
            System.out.printf("%s is also known as %s and it's full name is %s.%n",
                foundState.abbreviation(),
                foundState.abbreviatedName(),
                foundState.fullName());
        } else {
            System.out.println("RECORD NOT FOUND");
        }

        System.out.println();
        System.out.println("Done Searching Tables with ALL!!!");
        System.out.println();
    }
}