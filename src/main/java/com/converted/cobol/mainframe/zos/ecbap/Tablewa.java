package com.converted.cobol.mainframe.zos.ecbap;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * Serviço de aplicação principal que orquestra a conversão e execução
 * da lógica do programa COBOL TABLEWA.
 * Este serviço inicializa os dados, invoca os serviços de domínio para
 * processar cálculos, buscas e relatórios, e apresenta os resultados.
 */
public class TablewaApplicationService {

    private final CalculationService calculationService;
    private final StudentService studentService;
    private final CompanyReportingService companyReportingService;
    private final StateLookupService stateLookupService;
    private final CobolDataParser dataParser;

    /**
     * Construtor que inicializa todos os serviços necessários.
     */
    public TablewaApplicationService() {
        this.calculationService = new CalculationService();
        this.studentService = new StudentService();
        this.companyReportingService = new CompanyReportingService();
        this.stateLookupService = new StateLookupService();
        this.dataParser = new CobolDataParser();
    }

    /**
     * Ponto de entrada da aplicação. Orquestra o fluxo de alto nível:
     * 1. Carrega os dados em memória a partir de fontes estáticas.
     * 2. Executa os cálculos e gera os relatórios.
     * 3. Executa as rotinas de busca.
     * 4. Finaliza a execução.
     */
    public void run() {
        // 1000-Begin-Job -> 1100-Load-WS-Tables
        var numeric1DTable = dataParser.parseNumeric1DTable();
        var students = dataParser.parseStudentCourseData();
        var company = dataParser.parseCompanySalesData();
        var states = dataParser.parseStates();

        // 2000-Process
        performCalculationsAndReporting(numeric1DTable, students, company);
        performSearches(students, states);

        // 3000-End-Job
        System.out.println("3000-EOJ: ");
        System.out.println("Normally, I would have something to do here");
    }

    /**
     * Corresponde ao parágrafo 2100-Do-Some-Calculating.
     * Executa cálculos em tabelas numéricas e gera relatórios.
     * @param numeric1DTable Lista de números para cálculos básicos.
     * @param students Lista de estudantes para relatório de cursos.
     * @param company Objeto empresa para relatórios de vendas.
     */
    private void performCalculationsAndReporting(List<Integer> numeric1DTable, List<Student> students, Company company) {
        System.out.println("--- Executing Calculations (2100-Do-Some-Calculating) ---");
        calculationService.analyze1DNumericTable(numeric1DTable);
        
        System.out.println("\nOn to 2D tables!!!\n");
        studentService.printStudentCourseReport(students);

        System.out.println("\nOn to 3D tables!!!\n");
        companyReportingService.generateCompanyReports(company);
        System.out.println("--- End of Calculations ---");
    }

    /**
     * Corresponde aos parágrafos 2200-Do-Some-Searching e 2300-Do-Some-Searching-All.
     * Executa várias lógicas de busca nos dados de estudantes e estados.
     * @param students Lista de estudantes para buscar.
     * @param states Lista de estados para buscar.
     */
    private void performSearches(List<Student> students, List<State> states) {
        System.out.println("\n--- Executing Searches (2200-Do-Some-Searching) ---");
        studentService.performAllSearches(students);
        System.out.println("Done Searching Tables!!!\n");

        System.out.println("\n--- Executing Binary Search (2300-Do-Some-Searching-All) ---");
        stateLookupService.initialize(states);
        stateLookupService.findStateByAbbreviation("TN");
        System.out.println("\nDone Searching Tables with ALL!!!\n");
    }

    /**
     * Ponto de entrada principal do programa Java.
     * Apenas instancia e executa o serviço de aplicação.
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        new TablewaApplicationService().run();
    }
}

// --- ENTIDADES E VALUE OBJECTS (MODELO DE DOMÍNIO) ---

/**
 * Representa um estado dos EUA. É um Value Object, pois seus valores o definem.
 * Corresponde a uma entrada em WS-State-Table.
 * @param fullName Nome completo do estado (ex: "Tennessee").
 * @param abbreviatedName Nome abreviado (ex: "Tenn.").
 * @param abbreviation Sigla de 2 letras (ex: "TN").
 */
record State(String fullName, String abbreviatedName, String abbreviation) {}

/**
 * Representa a nota de um estudante em um curso. É um Value Object.
 * Corresponde a uma entrada em WS-SC-Course-Table.
 * @param courseName Nome do curso (ex: "ANTH101B").
 * @param grade Nota obtida (ex: "A").
 */
record CourseGrade(String courseName, String grade) {
    private static final Set<String> VALID_GRADES = Set.of("A", "B", "C", "D", "F");

    /**
     * Verifica se a nota é válida. Corresponde a 88 WS-SC-Valid-Grade.
     * @return true se a nota for A, B, C, D ou F.
     */
    public boolean hasValidGrade() {
        return VALID_GRADES.contains(grade);
    }
}

/**
 * Representa um estudante. É uma Entidade, com identidade (nome) e uma coleção de cursos.
 * Corresponde a uma entrada em WS-SC-Student-Table.
 */
class Student {
    private final String name;
    private final List<CourseGrade> courses;

    public Student(String name, List<CourseGrade> courses) {
        this.name = name;
        this.courses = List.copyOf(courses);
    }

    public String getName() {
        return name;
    }

    public List<CourseGrade> getCourses() {
        return courses;
    }
}

/**
 * Representa os dados de vendas de uma região. É uma Entidade.
 * Corresponde a uma entrada em WS-3DI-L2.
 */
class Region {
    private final String name;
    private final List<BigDecimal> quarterlySales;

    public Region(String name, List<BigDecimal> quarterlySales) {
        this.name = name;
        this.quarterlySales = List.copyOf(quarterlySales);
    }

    public String getName() {
        return name;
    }

    public List<BigDecimal> getQuarterlySales() {
        return quarterlySales;
    }
}

/**
 * Representa uma divisão da empresa, contendo várias regiões. É uma Entidade.
 * Corresponde a uma entrada em WS-3DI-Table.
 */
class Division {
    private final String name;
    private final List<Region> regions;

    public Division(String name, List<Region> regions) {
        this.name = name;
        this.regions = List.copyOf(regions);
    }

    public String getName() {
        return name;
    }

    public List<Region> getRegions() {
        return regions;
    }
}

/**
 * Representa a empresa como um todo, o agregado raiz. Contém as divisões.
 * Corresponde a WS-3DI-Table-Storage.
 */
class Company {
    private final List<Division> divisions;

    public Company(List<Division> divisions) {
        this.divisions = List.copyOf(divisions);
    }

    public List<Division> getDivisions() {
        return divisions;
    }
}


// --- SERVIÇOS DE DOMÍNIO ---

/**
 * Serviço responsável pelos cálculos numéricos simples.
 * Corresponde à primeira parte de 2100-Do-Some-Calculating.
 */
class CalculationService {
    /**
     * Calcula e exibe MAX, SUM e MEAN de uma lista de inteiros.
     * @param numbers A lista de números a ser analisada.
     */
    public void analyze1DNumericTable(List<Integer> numbers) {
        // Corresponde a FUNCTION MAX(WS-1DN-A(ALL))
        int max = numbers.stream().mapToInt(Integer::intValue).max().orElse(0);
        System.out.println("Find the Max Number: ");
        System.out.println("Function - Max Number - 1D table is: " + max);

        // Corresponde a FUNCTION SUM(WS-1DN-A(ALL))
        int sum = numbers.stream().mapToInt(Integer::intValue).sum();
        System.out.println("Total the values: ");
        System.out.println("Function - Total - 1D table is: " + sum);

        // Corresponde a FUNCTION MEAN(WS-1DN-A(ALL))
        double mean = numbers.stream().mapToInt(Integer::intValue).average().orElse(0.0);
        System.out.println("Average(MEAN) the values: ");
        System.out.printf("Function - Average of Values - 1D table is: %.2f%n", mean);
    }
}

/**
 * Serviço para gerar relatórios e realizar buscas relacionadas a estudantes.
 * Corresponde à segunda parte de 2100-Do-Some-Calculating e todo o 2200-Do-Some-Searching.
 */
class StudentService {

    /**
     * Imprime um relatório com o nome de cada estudante e sua lista de cursos e notas.
     * @param students A lista de estudantes.
     */
    public void printStudentCourseReport(List<Student> students) {
        for (Student student : students) {
            System.out.println();
            System.out.println(student.getName());
            for (CourseGrade cg : student.getCourses()) {
                System.out.printf("Course: %s  Grade: %s%n", cg.getCourseName(), cg.getGrade());
            }
        }
    }

    /**
     * Orquestra a execução de todas as buscas definidas no programa COBOL.
     * @param students A lista de estudantes para realizar as buscas.
     */
    public void performAllSearches(List<Student> students) {
        System.out.println("Searching Tables!!!\n");

        findMusician(students, "PIAN003", "B", "got an B in PIAN003.");
        System.out.println("\nSearching Again!\n");

        findMusician(students, "TUBA567", "A", "got an A in TUBA567.");
        System.out.println("\nSearching Again!\n");

        findStudentTakingCourse("SALLY HARRIS", "EART164");
        System.out.println("\nSearching Again!\n");

        findFirstStudentInCourses(students, Set.of("TRIG551", "DRUM310"));
        System.out.println("\nSearching Again!\n");

        findAllStudentsByCoursePrefix(students, "BIOL", true); // Encontra apenas a primeira ocorrência por estudante
        System.out.println("\nSearching Again!\n");

        findAllStudentsByCoursePrefix(students, "BIOL", false); // Encontra todas as ocorrências
        System.out.println("\nSearching Again!\n");

        findStudentGradeInCourse(students, "LISA CRUDUP", "PSYC23A");
        System.out.println("\nSearching Again!\n");

        findStudentsWithInvalidGrades(students);
    }

    private void findMusician(List<Student> students, String course, String grade, String message) {
        Optional<Student> foundStudent = students.stream()
            .filter(s -> s.getCourses().stream().anyMatch(cg -> cg.getCourseName().equals(course) && cg.getGrade().equals(grade)))
            .findFirst();

        foundStudent.ifPresent(student -> {
            System.out.println("*** Musician Found ***");
            System.out.println(student.getName() + " " + message);
        });
    }

    private void findStudentTakingCourse(String studentName, String courseName) {
        Optional<Student> foundStudent = students.stream()
            .filter(s -> s.getName().trim().equals(studentName) && s.getCourses().stream().anyMatch(cg -> cg.getCourseName().equals(courseName)))
            .findFirst();

        foundStudent.ifPresent(student -> {
            System.out.println("*** Student Found ***");
            System.out.println(student.getName() + " has taken " + courseName + ".");
        });
    }

    private void findFirstStudentInCourses(List<Student> students, Set<String> courseNames) {
        for (Student student : students) {
            for (CourseGrade courseGrade : student.getCourses()) {
                if (courseNames.contains(courseGrade.getCourseName())) {
                    System.out.println("*** Student Found ***");
                    System.out.println(student.getName() + " has taken " + courseGrade.getCourseName() + ".");
                    return; // Encontrou o primeiro e para
                }
            }
        }
    }

    private void findAllStudentsByCoursePrefix(List<Student> students, String prefix, boolean firstMatchOnly) {
        System.out.println("Find EVERYBODY who's studied " + prefix + " ogy");
        for (Student student : students) {
            Stream<CourseGrade> courseStream = student.getCourses().stream()
                .filter(cg -> cg.getCourseName().startsWith(prefix));

            if (firstMatchOnly) {
                courseStream = courseStream.limit(1);
            }

            courseStream.forEach(cg -> {
                System.out.println("*** Student Found ***");
                System.out.println(student.getName() + " has taken " + cg.getCourseName() + ".");
            });
        }
    }

    private void findStudentGradeInCourse(List<Student> students, String studentName, String courseName) {
        boolean found = false;
        for (Student student : students) {
            if (student.getName().trim().equals(studentName)) {
                for (CourseGrade cg : student.getCourses()) {
                    if (cg.getCourseName().equals(courseName)) {
                        System.out.println("*** Student Found ***");
                        System.out.println(student.getName() + " has taken " + cg.getCourseName() + " and recieved a " + cg.getGrade() + ".");
                        found = true;
                        break; // Para a busca nos cursos
                    }
                }
            }
            if (found) break; // Para a busca nos estudantes
        }
        if (!found) {
            System.out.println("<<< Student Not Found >>>");
        }
    }

    private void findStudentsWithInvalidGrades(List<Student> students) {
        System.out.println("Are there any records with invalid grades?");
        boolean badGradeFound = false;
        for (Student student : students) {
            for (CourseGrade cg : student.getCourses()) {
                if (!cg.hasValidGrade()) {
                    System.out.println("*** Bad Grade Found ***");
                    System.out.println(student.getName() + " has taken " + cg.getCourseName() + " and recieved a " + cg.getGrade() + ".");
                    badGradeFound = true;
                }
            }
        }
        if (!badGradeFound) {
            System.out.println("<<< No Bad Grades were found. >>>");
        }
    }
}

/**
 * Serviço para gerar relatórios de vendas da empresa.
 * Corresponde à lógica de relatórios em 2100-Do-Some-Calculating.
 */
class CompanyReportingService {
    private final DecimalFormat formatter = new DecimalFormat("######0.00");

    /**
     * Orquestra a geração de todos os relatórios de vendas.
     * @param company O objeto raiz da empresa.
     */
    public void generateCompanyReports(Company company) {
        BigDecimal companyTotal = company.getDivisions().stream()
            .flatMap(div -> div.getRegions().stream())
            .flatMap(reg -> reg.getQuarterlySales().stream())
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        System.out.println("\nCompany Total: " + companyTotal + "\n");

        generateTotalSalesReport(company);
        generateFourthQuarterReport(company);
        generateAverageSalesReport(company);
    }

    private void generateTotalSalesReport(Company company) {
        System.out.println("<<< Using SUM ALL >>>");
        System.out.println("Company Totals Report - By Region\n");

        for (Division division : company.getDivisions()) {
            for (Region region : division.getRegions()) {
                BigDecimal regionTotal = region.getQuarterlySales().stream().reduce(BigDecimal.ZERO, BigDecimal::add);
                System.out.println("Total for Region: " + region.getName() + " is " + regionTotal);
            }
            BigDecimal divisionTotal = division.getRegions().stream()
                .flatMap(reg -> reg.getQuarterlySales().stream())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            System.out.println("     Total for Division: " + division.getName() + " is " + divisionTotal);
            System.out.println();
        }
        BigDecimal companyTotal = company.getDivisions().stream()
            .flatMap(div -> div.getRegions().stream())
            .flatMap(reg -> reg.getQuarterlySales().stream())
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        System.out.println("          Total for Company is: " + companyTotal);
    }

    private void generateFourthQuarterReport(Company company) {
        System.out.println("\n<<< Using SUM ALL >>>\n");
        System.out.println("Company Totals Report");
        System.out.println("By Region - 4th Quarter Only\n");

        for (Division division : company.getDivisions()) {
            for (Region region : division.getRegions()) {
                BigDecimal regionQ4Total = region.getQuarterlySales().get(3); // index 3 is 4th quarter
                System.out.println("Total for Region: " + region.getName() + " is " + regionQ4Total);
            }
            BigDecimal divisionQ4Total = division.getRegions().stream()
                .map(reg -> reg.getQuarterlySales().get(3))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            System.out.println("     Total for Division: " + division.getName() + " is " + divisionQ4Total);
            System.out.println();
        }
        BigDecimal companyQ4Total = company.getDivisions().stream()
            .flatMap(div -> div.getRegions().stream())
            .map(reg -> reg.getQuarterlySales().get(3))
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        System.out.println("          Total for Company is: " + companyQ4Total);
    }

    private void generateAverageSalesReport(Company company) {
        System.out.println("\n<<< Using SUM ALL >>>\n");
        System.out.println("Company Totals Report - By Region");
        System.out.println("Average per Region and Division\n");

        for (Division division : company.getDivisions()) {
            for (Region region : division.getRegions()) {
                BigDecimal regionAvg = calculateAverage(region.getQuarterlySales());
                System.out.println("Average for Region: " + region.getName() + " is " + formatter.format(regionAvg));
            }
            List<BigDecimal> allDivisionSales = division.getRegions().stream()
                .flatMap(reg -> reg.getQuarterlySales().stream())
                .collect(Collectors.toList());
            BigDecimal divisionAvg = calculateAverage(allDivisionSales);
            System.out.println("     Average for Division: " + division.getName() + " is " + formatter.format(divisionAvg));
            System.out.println();
        }

        List<BigDecimal> allCompanySales = company.getDivisions().stream()
            .flatMap(div -> div.getRegions().stream())
            .flatMap(reg -> reg.getQuarterlySales().stream())
            .collect(Collectors.toList());
        BigDecimal companyAvg = calculateAverage(allCompanySales);
        System.out.println("          Average for Region/Division/Company is: " + formatter.format(companyAvg));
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
 * Serviço para busca de estados.
 * Corresponde a 2300-Do-Some-Searching-All.
 * Usa um Map para uma busca O(1), que é mais eficiente que a busca binária (SEARCH ALL) do COBOL.
 */
class StateLookupService {
    private Map<String, State> stateMap;

    /**
     * Inicializa o serviço com a lista de estados, criando um mapa para busca rápida.
     * @param states A lista de estados.
     */
    public void initialize(List<State> states) {
        this.stateMap = states.stream()
            .collect(Collectors.toMap(State::abbreviation, Function.identity()));
    }

    /**
     * Busca um estado pela sua sigla.
     * @param abbreviation A sigla de 2 letras do estado.
     */
    public void findStateByAbbreviation(String abbreviation) {
        State foundState = stateMap.get(abbreviation);
        if (foundState != null) {
            System.out.printf("%s is also known as %s and it's full name is %s.%n",
                foundState.abbreviation(),
                foundState.abbreviatedName().trim(),
                foundState.fullName().trim());
        } else {
            System.out.println("RECORD NOT FOUND");
        }
    }
}


// --- CAMADA DE DADOS (PARSER) ---

/**
 * Classe auxiliar responsável por parsear os dados estáticos do COBOL
 * para o modelo de objetos Java. Substitui a leitura de arquivos ou
 * a seção WORKING-STORAGE com valores hardcoded.
 */
class CobolDataParser {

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
    private static final List<String> DATA_STATE_HOLD = Arrays.asList(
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
    );

    public List<Integer> parseNumeric1DTable() {
        List<Integer> table = new ArrayList<>();
        for (int i = 0; i < DATA_1DN_HOLD.length(); i += 5) {
            table.add(Integer.parseInt(DATA_1DN_HOLD.substring(i, i + 5)));
        }
        return table;
    }

    public List<Student> parseStudentCourseData() {
        List<Student> students = new ArrayList<>();
        int recordLength = 20 + 48; // name + courses
        for (int i = 0; i < DATA_STUDENT_COURSE_HOLD.length(); i += recordLength) {
            String record = DATA_STUDENT_COURSE_HOLD.substring(i, i + recordLength);
            String studentName = record.substring(0, 20);
            String coursesData = record.substring(20);

            List<CourseGrade> courses = new ArrayList<>();
            int courseRecordLength = 8; // course name + grade
            for (int j = 0; j < coursesData.length(); j += courseRecordLength) {
                String courseName = coursesData.substring(j, j + 7);
                String grade = coursesData.substring(j + 7, j + 8);
                courses.add(new CourseGrade(courseName, grade));
            }
            students.add(new Student(studentName, courses));
        }
        return students;
    }

    public Company parseCompanySalesData() {
        List<Division> divisions = new ArrayList<>();
        int divisionRecordLength = 5 + (5 * (5 + 20)); // div_name + 5 * (reg_name + 4*sales)
        for (int i = 0; i < 5; i++) {
            int start = i * divisionRecordLength;
            String divisionData = DATA_3DI_HOLD.substring(start, start + divisionRecordLength);
            
            String divisionName = divisionData.substring(0, 5);
            List<Region> regions = new ArrayList<>();
            int regionDataOffset = 5;
            int regionRecordLength = 5 + 20;

            for (int j = 0; j < 5; j++) {
                int regionStart = regionDataOffset + (j * regionRecordLength);
                String regionName = divisionData.substring(regionStart, regionStart + 5);
                String salesData = divisionData.substring(regionStart + 5, regionStart + 5 + 20);
                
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

    public List<State> parseStates() {
        return DATA_STATE_HOLD.stream()
            .map(line -> new State(
                line.substring(0, 21),
                line.substring(21, 28),
                line.substring(28, 30)
            ))
            .sorted(Comparator.comparing(State::abbreviation)) // Garante a ordem para busca binária, como no COBOL
            .collect(Collectors.toList());
    }
}