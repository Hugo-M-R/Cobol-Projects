package com.converted.cobol.mainframe.zos.ecbap;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

// =====================================================================================
// APPLICATION LAYER
// =====================================================================================

/**
 * Serviço de aplicação principal que orquestra a execução do programa COBOL TABLENA.
 * Este serviço inicializa os dados, invoca os serviços de domínio para processamento
 * e gera os relatórios correspondentes, seguindo o fluxo do programa original.
 *
 * COBOL Origin: 0000-Mainline
 */
public class TablenaApplicationService {

    private final InMemoryDataRepository dataRepository;
    private final NumericCalculationService numericCalculationService;
    private final CompanyReportService companyReportService;
    private final StudentReportService studentReportService;
    private final StateSearchService stateSearchService;

    /**
     * Construtor que inicializa todos os serviços e repositórios necessários.
     */
    public TablenaApplicationService() {
        this.dataRepository = new InMemoryDataRepository();
        this.numericCalculationService = new NumericCalculationService();
        this.companyReportService = new CompanyReportService();
        this.studentReportService = new StudentReportService();
        this.stateSearchService = new StateSearchService();
    }

    /**
     * Ponto de entrada principal para a execução da lógica de negócio.
     * Orquestra o carregamento de dados e o processamento subsequente.
     *
     * COBOL Origin: 0000-Mainline -> PERFORM 1000-Begin-Job, PERFORM 2000-Process, PERFORM 3000-End-Job
     */
    public void run() {
        // 1000-Begin-Job -> 1100-Load-WS-Tables
        var numeric1DData = dataRepository.loadNumeric1DData();
        var students = dataRepository.loadStudents();
        var company = dataRepository.loadCompanyData();
        var states = dataRepository.loadStates();

        // 2000-Process
        performCalculations(numeric1DData, students, company);
        performSearches(students);
        performBinarySearch(states);

        // 3000-End-Job
        System.out.println("3000-EOJ: ");
        System.out.println("Normally, I would have something to do here");
    }

    /**
     * Executa as rotinas de cálculo e geração de relatórios.
     *
     * COBOL Origin: PERFORM 2100-Do-Some-Calculating
     */
    private void performCalculations(List<Integer> numeric1DData, List<Student> students, Company company) {
        numericCalculationService.calculateAndDisplay1DStats(numeric1DData);

        System.out.println("\nOn to 2D tables!!!\n");
        studentReportService.displayStudentCourseReport(students);

        System.out.println("\nOn to 3D tables!!!\n");
        companyReportService.generateCompanyReports(company);
    }

    /**
     * Executa as rotinas de busca sequencial nos dados dos estudantes.
     *
     * COBOL Origin: PERFORM 2200-Do-Some-Searching
     */
    private void performSearches(List<Student> students) {
        System.out.println("\nSearching Tables!!!\n");
        studentReportService.performVariousSearches(students);
        System.out.println("\nDone Searching Tables!!!\n");
    }

    /**
     * Executa a rotina de busca binária (SEARCH ALL) nos dados dos estados.
     *
     * COBOL Origin: PERFORM 2300-Do-Some-Searching-All
     */
    private void performBinarySearch(List<State> states) {
        System.out.println("\nSearching Tables using ALL\n");
        stateSearchService.findStateByAbbreviation(states, "TN");
        System.out.println("\nDone Searching Tables with ALL!!!\n");
    }

    /**
     * Método main que cria a instância do serviço de aplicação e inicia a execução.
     * Nenhuma lógica de negócio deve ser colocada aqui.
     *
     * @param args Argumentos da linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        new TablenaApplicationService().run();
    }
}


// =====================================================================================
// INFRASTRUCTURE / DATA LAYER
// =====================================================================================

/**
 * Repositório em memória responsável por carregar e parsear os dados
 * hardcoded do programa COBOL original em objetos de domínio Java.
 *
 * COBOL Origin: WORKING-STORAGE SECTION (WS-*-HOLD variables) and 1100-Load-WS-Tables
 */
class InMemoryDataRepository {

    // COBOL: WS-1DN-HOLD
    private static final String RAW_1DN_DATA = "0001000040000500002000030";

    // COBOL: WS-St-Crs-HOLD
    private static final String RAW_STUDENT_COURSE_DATA =
        "ROBERT K KAHN       " + "ANTH101BCALC687ASOCS200CALGB12BAPHYS002AFLUT140C" +
        "LISA CRUDUP         " + "BIOL201ATRIG551DSHAK213APSYC23ABBIOL002CDRUM310C" +
        "RICHARD HILDEBRAND  " + "POLY555CGEOM231ARLIT560DBIOL13DBMECH002AACCO140B" +
        "LORETTA PANTOLINE   " + "TUBA567ASTAT043CSHOP980ACHEM534HASTR002BVIOL610B" +
        "SALLY HARRIS        " + "MEDC522CPIAN003BSPAN760AEART164BRUSS002BPIAN170A";

    // COBOL: WS-3DI-HOLD
    private static final String RAW_3DI_DATA =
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
        "A4LB3" + "00300003000030000300" + "A4LB4" + "00400004000040000400" + "A4LB5" + "00500005000050000500" +
        // Division 5
        "3D-A5" + "A5LB1" + "00100001000010000100" + "A5LB2" + "00200002000020000200" +
        "A5LB3" + "00300003000030000300" + "A5LB4" + "00400004000040000400" + "A5LB5" + "00500005000050000500";

    // COBOL: WS-State-HOLD
    private static final String[] RAW_STATE_DATA = {
        "Alaska               Alaska AK", "Alabama              Ala.   AL", "Arkansas             Ark.   AR",
        "Arizona              Ariz.  AZ", "California           Calif. CA", "Colorado             Colo.  CO",
        "Connecticut          Conn.  CT", "District of Columbia D.C.   DC", "Delaware             Del.   DE",
        "Florida              Fla.   FL", "Georgia              Ga.    GA", "Hawaii               Hawaii HI",
        "Iowa                 Iowa   IA", "Idaho                Idaho  ID", "Illinois             Ill.   IL",
        "Indiana              Ind.   IN", "Kansas               Kans.  KS", "Kentucky             Ky.    KY",
        "Louisiana            La.    LA", "Massachusetts        Mass.  MA", "Maryland             Md.    MD",
        "Maine                Maine  ME", "Michigan             Mich.  MI", "Minnesota            Minn.  MN",
        "Missouri             Mo.    MO", "Mississippi          Miss.  MS", "Montana              Mont.  MT",
        "North Carolina       N.C.   NC", "North Dakota         N.D.   ND", "Nebraska             Nebr.  NE",
        "New Hampshire        N.H.   NH", "New Jersey           N.J.   NJ", "New Mexico           N.M.   NM",
        "Nevada               Nev.   NV", "New York             N.Y.   NY", "Ohio                 Ohio   OH",
        "Oklahoma             Okla.  OK", "Oregon               Ore.   OR", "Pennsylvania         Pa.    PA",
        "Rhode Island         R.I.   RI", "South Carolina       S.C.   SC", "South Dakota         S.D.   SD",
        "Tennessee            Tenn.  TN", "Texas                Tex.   TX", "Utah                 Utah   UT",
        "Virginia             Va.    VA", "Vermont              Vt.    VT", "Washington           Wash.  WA",
        "Wisconsin            Wis.   WI", "West Virginia        W.Va.  WV", "Wyoming              Wyo.   WY"
    };

    /**
     * Carrega os dados numéricos da tabela 1D.
     * COBOL Origin: MOVE WS-1DN-HOLD TO WS-1DN-Table-Setup.
     */
    public List<Integer> loadNumeric1DData() {
        List<Integer> data = new ArrayList<>();
        for (int i = 0; i < RAW_1DN_DATA.length(); i += 5) {
            data.add(Integer.parseInt(RAW_1DN_DATA.substring(i, i + 5)));
        }
        return Collections.unmodifiableList(data);
    }

    /**
     * Carrega os dados de estudantes e seus cursos.
     * COBOL Origin: MOVE WS-St-Crs-HOLD TO WS-SC-Table-Setup.
     */
    public List<Student> loadStudents() {
        List<Student> students = new ArrayList<>();
        int recordLength = 20 + 48; // Student Name + 6 courses
        for (int i = 0; i < RAW_STUDENT_COURSE_DATA.length(); i += recordLength) {
            String studentData = RAW_STUDENT_COURSE_DATA.substring(i, i + recordLength);
            String name = studentData.substring(0, 20).stripTrailing();
            String coursesData = studentData.substring(20);

            List<CourseGrade> courses = new ArrayList<>();
            for (int j = 0; j < coursesData.length(); j += 8) {
                String courseName = coursesData.substring(j, j + 7);
                String grade = coursesData.substring(j + 7, j + 8);
                courses.add(new CourseGrade(courseName, grade));
            }
            students.add(new Student(name, courses));
        }
        return Collections.unmodifiableList(students);
    }

    /**
     * Carrega os dados da empresa (divisões, regiões, vendas).
     * COBOL Origin: MOVE WS-3DI-HOLD TO WS-3DI-Table-Setup.
     */
    public Company loadCompanyData() {
        List<Division> divisions = new ArrayList<>();
        int divisionRecordLength = 5 + 5 * (5 + 20); // DivName + 5 * (RegName + 4*Sales)
        int regionRecordLength = 5 + 20; // RegName + 4*Sales

        for (int i = 0; i < RAW_3DI_DATA.length(); i += divisionRecordLength) {
            String divisionData = RAW_3DI_DATA.substring(i, i + divisionRecordLength);
            String divisionName = divisionData.substring(0, 5);
            List<Region> regions = new ArrayList<>();
            
            int regionOffset = 5;
            for (int j = 0; j < 5; j++) {
                String regionData = divisionData.substring(regionOffset, regionOffset + regionRecordLength);
                String regionName = regionData.substring(0, 5);
                String salesData = regionData.substring(5);
                
                List<BigDecimal> quarterlySales = new ArrayList<>();
                for (int k = 0; k < salesData.length(); k += 5) {
                    int saleValue = Integer.parseInt(salesData.substring(k, k + 5));
                    quarterlySales.add(BigDecimal.valueOf(saleValue));
                }
                regions.add(new Region(regionName, quarterlySales));
                regionOffset += regionRecordLength;
            }
            divisions.add(new Division(divisionName, regions));
        }
        return new Company(divisions);
    }

    /**
     * Carrega os dados dos estados.
     * COBOL Origin: MOVE WS-State-HOLD TO WS-State-Table-Setup.
     */
    public List<State> loadStates() {
        return Arrays.stream(RAW_STATE_DATA)
            .map(line -> new State(
                line.substring(0, 21).stripTrailing(),
                line.substring(21, 28).stripTrailing(),
                line.substring(28, 30)
            ))
            .sorted(Comparator.comparing(State::abbreviation)) // ASCENDING KEY WS-State-Abbrev
            .collect(Collectors.toList());
    }
}


// =====================================================================================
// DOMAIN MODEL (ENTITIES AND VALUE OBJECTS)
// =====================================================================================

/**
 * Value Object que representa um curso e a nota obtida.
 * COBOL Origin: WS-SC-Course-Table OCCURS
 */
record CourseGrade(String courseName, String grade) {
    private static final Set<String> VALID_GRADES = Set.of("A", "B", "C", "D", "F");

    /**
     * Verifica se a nota é válida.
     * COBOL Origin: 88 WS-SC-Valid-Grade
     */
    public boolean hasValidGrade() {
        return VALID_GRADES.contains(grade);
    }
}

/**
 * Entidade que representa um estudante e sua lista de cursos.
 * COBOL Origin: WS-SC-Student-Table OCCURS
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
}

/**
 * Value Object que representa um estado dos EUA.
 * COBOL Origin: WS-State-Table OCCURS
 */
record State(String fullName, String abbreviatedName, String abbreviation) {}

/**
 * Entidade que representa uma região de vendas com suas vendas trimestrais.
 * COBOL Origin: WS-3DI-L2 OCCURS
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

    public BigDecimal getTotalSales() {
        return quarterlySales.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    
    public BigDecimal getAverageSales() {
        if (quarterlySales.isEmpty()) {
            return BigDecimal.ZERO;
        }
        return getTotalSales().divide(BigDecimal.valueOf(quarterlySales.size()), 2, RoundingMode.HALF_UP);
    }
}

/**
 * Entidade que representa uma divisão da empresa, contendo múltiplas regiões.
 * COBOL Origin: WS-3DI-Table OCCURS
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

    public BigDecimal getTotalSales() {
        return regions.stream()
            .map(Region::getTotalSales)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    
    public long getTotalQuarters() {
        return regions.stream().mapToLong(r -> r.getQuarterlySales().size()).sum();
    }
    
    public BigDecimal getAverageSales() {
        long totalQuarters = getTotalQuarters();
        if (totalQuarters == 0) {
            return BigDecimal.ZERO;
        }
        return getTotalSales().divide(BigDecimal.valueOf(totalQuarters), 2, RoundingMode.HALF_UP);
    }
}

/**
 * Aggregate Root que representa a empresa como um todo, contendo as divisões.
 */
class Company {
    private final List<Division> divisions;

    public Company(List<Division> divisions) {
        this.divisions = Collections.unmodifiableList(divisions);
    }

    public List<Division> getDivisions() {
        return divisions;
    }

    public BigDecimal getTotalSales() {
        return divisions.stream()
            .map(Division::getTotalSales)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    
    public long getTotalQuarters() {
        return divisions.stream().mapToLong(Division::getTotalQuarters).sum();
    }
    
    public BigDecimal getAverageSales() {
        long totalQuarters = getTotalQuarters();
        if (totalQuarters == 0) {
            return BigDecimal.ZERO;
        }
        return getTotalSales().divide(BigDecimal.valueOf(totalQuarters), 2, RoundingMode.HALF_UP);
    }
}


// =====================================================================================
// DOMAIN SERVICES
// =====================================================================================

/**
 * Serviço de domínio para realizar cálculos em dados numéricos simples.
 * COBOL Origin: Part of 2100-Do-Some-Calculating
 */
class NumericCalculationService {

    public void calculateAndDisplay1DStats(List<Integer> data) {
        // Usando FUNCTION MAX
        System.out.println("Find the Max Number: ");
        int maxFunction = data.stream().max(Integer::compareTo).orElse(0);
        System.out.println("Function - Max Number - 1D table is: " + formatNumber(maxFunction));

        // Usando PERFORM VARYING
        int maxPerform = Integer.MIN_VALUE;
        for (int value : data) {
            if (value > maxPerform) {
                maxPerform = value;
            }
        }
        System.out.println(" Perform - Max Number - 1D table is: " + formatNumber(maxPerform));

        // Usando FUNCTION SUM
        System.out.println("Total the values: ");
        int sumFunction = data.stream().mapToInt(Integer::intValue).sum();
        System.out.println("Function - Total - 1D table is: " + formatNumber(sumFunction));

        // Usando PERFORM VARYING
        int sumPerform = 0;
        for (int value : data) {
            sumPerform += value;
        }
        System.out.println(" Perform - Total - 1D table is: " + formatNumber(sumPerform));

        // Usando FUNCTION MEAN
        System.out.println("Average(MEAN) the values: ");
        double avgFunction = data.stream().mapToInt(Integer::intValue).average().orElse(0.0);
        System.out.println("Function - Average of Values - 1D table is: " + formatNumber(avgFunction));

        // Usando PERFORM VARYING
        if (!data.isEmpty()) {
            double avgPerform = (double) sumPerform / data.size();
            System.out.println(" Perform - Average of Values - 1D table is: " + formatNumber(avgPerform));
        }
    }

    private String formatNumber(Number number) {
        DecimalFormat df = new DecimalFormat("######0.00");
        return df.format(number);
    }
}

/**
 * Serviço de domínio para gerar relatórios da empresa.
 * COBOL Origin: Part of 2100-Do-Some-Calculating (3D table processing)
 */
class CompanyReportService {
    
    private final DecimalFormat averageFormat = new DecimalFormat("#####0.00");

    public void generateCompanyReports(Company company) {
        calculateAndDisplayCompanyTotal(company);
        generateSubtotalReport(company);
        generateFourthQuarterReport(company);
        generateAverageReport(company);
    }

    private void calculateAndDisplayCompanyTotal(Company company) {
        System.out.println("\nCompany Total: " + company.getTotalSales().intValue());
    }

    private void generateSubtotalReport(Company company) {
        System.out.println("\nCompany Totals Report - By Region\n");
        BigDecimal companyTotal = BigDecimal.ZERO;

        for (Division division : company.getDivisions()) {
            for (Region region : division.getRegions()) {
                System.out.println("Total for Region: " + region.getName() + " is " + region.getTotalSales().intValue());
            }
            System.out.println("     Total for Division: " + division.getName() + " is " + division.getTotalSales().intValue());
            System.out.println();
            companyTotal = companyTotal.add(division.getTotalSales());
        }
        System.out.println("\n          Total for Company is: " + companyTotal.intValue());
    }

    private void generateFourthQuarterReport(Company company) {
        System.out.println("\nCompany Totals Report");
        System.out.println("By Region - 4th Quarter Only\n");
        BigDecimal companyTotal = BigDecimal.ZERO;

        for (Division division : company.getDivisions()) {
            BigDecimal divisionTotal = BigDecimal.ZERO;
            for (Region region : division.getRegions()) {
                // COBOL index is 1-based, Java is 0-based. Quarter 4 is at index 3.
                BigDecimal fourthQuarterSale = region.getQuarterlySales().get(3);
                System.out.println("Total for Region: " + region.getName() + " is " + fourthQuarterSale.intValue());
                divisionTotal = divisionTotal.add(fourthQuarterSale);
            }
            System.out.println("     Total for Division: " + division.getName() + " is " + divisionTotal.intValue());
            System.out.println();
            companyTotal = companyTotal.add(divisionTotal);
        }
        System.out.println("\n          Total for Company is: " + companyTotal.intValue());
    }

    private void generateAverageReport(Company company) {
        System.out.println("\nCompany Totals Report - By Region");
        System.out.println("Average per Region and Division\n");

        for (Division division : company.getDivisions()) {
            for (Region region : division.getRegions()) {
                System.out.println("Average for Region: " + region.getName() + " is " + averageFormat.format(region.getAverageSales()));
            }
            System.out.println("     Average for Division: " + division.getName() + " is " + averageFormat.format(division.getAverageSales()));
            System.out.println();
        }
        System.out.println("\n          Average for Region/Division/Company is: " + averageFormat.format(company.getAverageSales()));
    }
}

/**
 * Serviço de domínio para gerar relatórios e realizar buscas sobre estudantes.
 * COBOL Origin: 2100-Do-Some-Calculating (2D table part) and 2200-Do-Some-Searching
 */
class StudentReportService {

    public void displayStudentCourseReport(List<Student> students) {
        for (Student student : students) {
            System.out.println();
            System.out.println(student.getName());
            for (CourseGrade cg : student.getCourses()) {
                System.out.println("Course: " + cg.courseName() + "  Grade: " + cg.grade());
            }
        }
    }

    public void performVariousSearches(List<Student> students) {
        findFirstStudentByCourseAndGrade(students, "PIAN003", "B", " got an B in PIAN003.");
        
        System.out.println("\nSearching Again!\n");
        findFirstStudentByCourseAndGrade(students, "TUBA567", "A", " got an A in TUBA567.");

        System.out.println("\nSearching Again!\n");
        findFirstStudentByCourseAndName(students, "EART164", "SALLY HARRIS", " has taken EART164.");

        System.out.println("\nSearching Again!\n");
        findFirstStudentByCourseIn(students, Set.of("TRIG551", "DRUM310"));

        System.out.println("\nSearching Again!\n");
        findFirstStudentPerCoursePrefix(students, "BIOL");

        System.out.println("\nSearching Again!\n");
        findAllStudentsByCoursePrefix(students, "BIOL");

        System.out.println("\nSearching Again!\n");
        findGradeForStudentCourse(students, "LISA CRUDUP", "PSYC23A");

        System.out.println("\nSearching Again!\n");
        findAllStudentsWithInvalidGrades(students);
    }

    private void findFirstStudentByCourseAndGrade(List<Student> students, String courseName, String grade, String message) {
        students.stream()
            .filter(s -> s.getCourses().stream().anyMatch(c -> c.courseName().equals(courseName) && c.grade().equals(grade)))
            .findFirst()
            .ifPresent(s -> {
                System.out.println("*** Musician Found ***");
                System.out.println(s.getName() + message);
            });
    }

    private void findFirstStudentByCourseAndName(List<Student> students, String courseName, String studentName, String message) {
        students.stream()
            .filter(s -> s.getName().equals(studentName))
            .filter(s -> s.getCourses().stream().anyMatch(c -> c.courseName().equals(courseName)))
            .findFirst()
            .ifPresent(s -> {
                System.out.println("*** Student Found ***");
                System.out.println(s.getName() + message);
            });
    }

    private void findFirstStudentByCourseIn(List<Student> students, Set<String> courseNames) {
        students.stream()
            .flatMap(s -> s.getCourses().stream()
                .filter(c -> courseNames.contains(c.courseName()))
                .map(c -> new AbstractMap.SimpleEntry<>(s, c)))
            .findFirst()
            .ifPresent(entry -> {
                System.out.println("*** Student Found ***");
                System.out.println(entry.getKey().getName() + " has taken " + entry.getValue().courseName() + ".");
            });
    }

    private void findFirstStudentPerCoursePrefix(List<Student> students, String prefix) {
        students.forEach(student -> student.getCourses().stream()
            .filter(course -> course.courseName().startsWith(prefix))
            .findFirst()
            .ifPresent(course -> {
                System.out.println("*** Student Found ***");
                System.out.println(student.getName() + " has taken " + course.courseName() + ".");
            }));
    }

    private void findAllStudentsByCoursePrefix(List<Student> students, String prefix) {
        students.forEach(student -> student.getCourses().stream()
            .filter(course -> course.courseName().startsWith(prefix))
            .forEach(course -> {
                System.out.println("*** Student Found ***");
                System.out.println(student.getName() + " has taken " + course.courseName() + ".");
            }));
    }

    private void findGradeForStudentCourse(List<Student> students, String studentName, String courseName) {
        Optional<CourseGrade> foundCourse = students.stream()
            .filter(s -> s.getName().equals(studentName))
            .flatMap(s -> s.getCourses().stream())
            .filter(c -> c.courseName().equals(courseName))
            .findFirst();

        if (foundCourse.isPresent()) {
            System.out.println("*** Student Found ***");
            System.out.println(studentName + " has taken " + courseName + " and recieved a " + foundCourse.get().grade() + ".");
        } else {
            System.out.println("<<< Student Not Found >>>");
        }
    }

    private void findAllStudentsWithInvalidGrades(List<Student> students) {
        long badGradesCount = students.stream()
            .flatMap(s -> s.getCourses().stream()
                .filter(c -> !c.hasValidGrade())
                .peek(c -> {
                    System.out.println("*** Bad Grade Found ***");
                    System.out.println(s.getName() + " has taken " + c.courseName() + " and recieved a " + c.grade() + ".");
                }))
            .count();

        if (badGradesCount == 0) {
            System.out.println("<<< No Bad Grades were found. >>>");
        }
    }
}

/**
 * Serviço de domínio para realizar buscas em dados de estados.
 * COBOL Origin: 2300-Do-Some-Searching-All
 */
class StateSearchService {

    /**
     * Realiza uma busca binária na lista de estados (que deve estar pré-ordenada).
     * @param states Lista ordenada de estados.
     * @param abbreviation A abreviação a ser encontrada.
     */
    public void findStateByAbbreviation(List<State> states, String abbreviation) {
        // Collections.binarySearch é o equivalente direto do SEARCH ALL do COBOL
        // para uma lista pré-ordenada.
        int index = Collections.binarySearch(states, new State(null, null, abbreviation), Comparator.comparing(State::abbreviation));

        if (index >= 0) {
            State foundState = states.get(index);
            System.out.println(foundState.abbreviation() +
                " is also known as " + foundState.abbreviatedName() +
                " and it's full name is " + foundState.fullName() + ".");
        } else {
            System.out.println("RECORD NOT FOUND");
        }
    }
}