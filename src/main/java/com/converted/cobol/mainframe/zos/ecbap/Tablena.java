package com.converted.cobol.mainframe.zos.ecbap;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * Serviço de aplicação principal que orquestra a conversão e execução
 * da lógica do programa COBOL TABLENA.
 * <p>
 * Este serviço é responsável por inicializar os dados, invocar os serviços
 * de domínio para realizar cálculos e buscas, e apresentar os resultados,
 * mantendo o fluxo de alto nível do programa original.
 *
 * @see #run()
 */
public class TablenaApplicationService {

    private final TableLoaderService tableLoaderService;
    private final CalculationService calculationService;
    private final SearchService searchService;

    /**
     * Constrói o serviço de aplicação, inicializando os serviços de domínio dependentes.
     */
    public TablenaApplicationService() {
        this.tableLoaderService = new TableLoaderService();
        this.calculationService = new CalculationService();
        this.searchService = new SearchService();
    }

    /**
     * Ponto de entrada principal para a execução da lógica de negócio.
     * Orquestra o carregamento de dados e a execução dos processos.
     * Corresponde ao parágrafo `0000-Mainline` do COBOL.
     */
    public void run() {
        // 1000-Begin-Job -> 1100-Load-WS-Tables
        var numeric1DTable = tableLoaderService.loadNumeric1DTable();
        var students = tableLoaderService.loadStudentCourseData();
        var companyDivisions = tableLoaderService.loadCompanySalesData();
        var states = tableLoaderService.loadStateData();

        // 2000-Process
        performProcessing(numeric1DTable, students, companyDivisions, states);

        // 3000-End-Job
        endJob();
    }

    /**
     * Executa a lógica de negócio principal do programa.
     * Corresponde ao parágrafo `2000-Process` do COBOL.
     *
     * @param numeric1DTable   Lista de números para cálculos estatísticos.
     * @param students         Lista de entidades de estudantes com seus cursos.
     * @param companyDivisions Lista de entidades de divisões da empresa com dados de vendas.
     * @param states           Lista de objetos de valor de estados.
     */
    private void performProcessing(List<Integer> numeric1DTable, List<Student> students, List<Division> companyDivisions, List<State> states) {
        // 2100-Do-Some-Calculating
        calculationService.perform1DTableCalculations(numeric1DTable);
        calculationService.generateStudentCourseReport(students);
        calculationService.generateCompanySalesReports(companyDivisions);

        // 2200-Do-Some-Searching
        searchService.performStudentSearches(students);

        // 2300-Do-Some-Searching-All
        searchService.performStateBinarySearch(states);
    }

    /**
     * Exibe a mensagem de final de job.
     * Corresponde ao parágrafo `3000-End-Job`.
     */
    private void endJob() {
        System.out.println("3000-EOJ: ");
        System.out.println("Normally, I would have something to do here");
    }

    /**
     * Método main da aplicação. Apenas instancia e executa o serviço de aplicação.
     *
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        new TablenaApplicationService().run();
    }
}

// --- DOMAIN SERVICES ---

/**
 * Serviço de domínio responsável por todos os cálculos e geração de relatórios
 * baseados nos dados carregados.
 * <p>
 * Encapsula a lógica dos parágrafos `2100-Do-Some-Calculating`.
 */
class CalculationService {

    private static final DecimalFormat MONEY_FORMAT = new DecimalFormat("######0.00");
    private static final DecimalFormat INTEGER_FORMAT = new DecimalFormat("#######0");

    /**
     * Realiza e exibe cálculos estatísticos (MAX, SUM, MEAN) sobre uma lista de números.
     * Demonstra a abordagem funcional (Streams) e a iterativa, como no COBOL.
     *
     * @param numbers A lista de inteiros para os cálculos.
     */
    public void perform1DTableCalculations(List<Integer> numbers) {
        // Usando a API de Streams do Java (equivalente ao FUNCTION MAX/SUM/MEAN)
        System.out.println("Find the Max Number: ");
        int maxFunction = numbers.stream().mapToInt(v -> v).max().orElse(0);
        System.out.println("Function - Max Number - 1D table is: " + maxFunction);

        // Abordagem iterativa (equivalente ao PERFORM VARYING)
        int maxPerform = 0;
        for (int number : numbers) {
            if (number > maxPerform) {
                maxPerform = number;
            }
        }
        System.out.println(" Perform - Max Number - 1D table is: " + maxPerform);

        System.out.println("Total the values: ");
        int sumFunction = numbers.stream().mapToInt(v -> v).sum();
        System.out.println("Function - Total - 1D table is: " + sumFunction);

        int sumPerform = 0;
        for (int number : numbers) {
            sumPerform += number;
        }
        System.out.println(" Perform - Total - 1D table is: " + sumPerform);

        System.out.println("Average(MEAN) the values: ");
        double avgFunction = numbers.stream().mapToInt(v -> v).average().orElse(0.0);
        System.out.println("Function - Average of Values - 1D table is: " + MONEY_FORMAT.format(avgFunction));

        int total = 0;
        int count = 0;
        for (int number : numbers) {
            total += number;
            count++;
        }
        double avgPerform = (count > 0) ? (double) total / count : 0.0;
        System.out.println(" Perform - Average of Values - 1D table is: " + MONEY_FORMAT.format(avgPerform));
    }

    /**
     * Gera um relatório simples listando cada estudante e seus respectivos cursos e notas.
     *
     * @param students A lista de estudantes.
     */
    public void generateStudentCourseReport(List<Student> students) {
        System.out.println("\nOn to 2D tables!!!\n");
        for (Student student : students) {
            System.out.println();
            System.out.println(student.name());
            for (CourseGrade courseGrade : student.courses()) {
                System.out.println("Course: " + courseGrade.courseName() + "  Grade: " + courseGrade.grade());
            }
        }
    }

    /**
     * Orquestra a geração de múltiplos relatórios de vendas da empresa.
     *
     * @param divisions A lista de divisões da empresa.
     */
    public void generateCompanySalesReports(List<Division> divisions) {
        System.out.println("\nOn to 3D tables!!!\n");
        generateTotalCompanySalesReport(divisions);
        generateFourthQuarterSalesReport(divisions);
        generateAverageSalesReport(divisions);
    }

    /**
     * Calcula e exibe o total de vendas da empresa, com subtotais por região e divisão.
     */
    private void generateTotalCompanySalesReport(List<Division> divisions) {
        BigDecimal companyTotal = divisions.stream()
            .flatMap(div -> div.regions().stream())
            .flatMap(reg -> reg.quarterlySales().stream())
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        System.out.println("Company Total: " + INTEGER_FORMAT.format(companyTotal));
        System.out.println();

        System.out.println("Company Totals Report - By Region\n");
        BigDecimal grandTotal = BigDecimal.ZERO;
        for (Division division : divisions) {
            BigDecimal divisionTotal = BigDecimal.ZERO;
            for (Region region : division.regions()) {
                BigDecimal regionTotal = region.getTotalSales();
                System.out.println("Total for Region: " + region.name() + " is " + INTEGER_FORMAT.format(regionTotal));
                divisionTotal = divisionTotal.add(regionTotal);
            }
            System.out.println("     Total for Division: " + division.name() + " is " + INTEGER_FORMAT.format(divisionTotal));
            System.out.println();
            grandTotal = grandTotal.add(divisionTotal);
        }
        System.out.println("          Total for Company is: " + INTEGER_FORMAT.format(grandTotal));
    }

    /**
     * Calcula e exibe um relatório de vendas apenas para o quarto trimestre.
     */
    private void generateFourthQuarterSalesReport(List<Division> divisions) {
        System.out.println("\nCompany Totals Report");
        System.out.println("By Region - 4th Quarter Only\n");

        BigDecimal grandTotal = BigDecimal.ZERO;
        for (Division division : divisions) {
            BigDecimal divisionTotal = BigDecimal.ZERO;
            for (Region region : division.regions()) {
                // O índice 3 representa o 4º trimestre (listas são 0-based)
                BigDecimal regionQ4Total = region.getSalesForQuarter(3);
                System.out.println("Total for Region: " + region.name() + " is " + INTEGER_FORMAT.format(regionQ4Total));
                divisionTotal = divisionTotal.add(regionQ4Total);
            }
            System.out.println("     Total for Division: " + division.name() + " is " + INTEGER_FORMAT.format(divisionTotal));
            System.out.println();
            grandTotal = grandTotal.add(divisionTotal);
        }
        System.out.println("          Total for Company is: " + INTEGER_FORMAT.format(grandTotal));
    }

    /**
     * Calcula e exibe um relatório com a média de vendas por região, divisão e para a empresa toda.
     */
    private void generateAverageSalesReport(List<Division> divisions) {
        System.out.println("\nCompany Totals Report - By Region");
        System.out.println("Average per Region and Division\n");

        BigDecimal companyTotal = BigDecimal.ZERO;
        long companyCounter = 0;

        for (Division division : divisions) {
            BigDecimal divisionTotal = BigDecimal.ZERO;
            long divisionCounter = 0;
            for (Region region : division.regions()) {
                BigDecimal regionTotal = region.getTotalSales();
                long regionCounter = region.quarterlySales().size();

                if (regionCounter > 0) {
                    BigDecimal regionAverage = regionTotal.divide(BigDecimal.valueOf(regionCounter), 2, RoundingMode.HALF_UP);
                    System.out.println("Average for Region: " + region.name() + " is " + MONEY_FORMAT.format(regionAverage));
                } else {
                    System.out.println("There was a problem with divide.");
                }

                divisionTotal = divisionTotal.add(regionTotal);
                divisionCounter += regionCounter;
            }

            if (divisionCounter > 0) {
                BigDecimal divisionAverage = divisionTotal.divide(BigDecimal.valueOf(divisionCounter), 2, RoundingMode.HALF_UP);
                System.out.println("     Average for Division: " + division.name() + " is " + MONEY_FORMAT.format(divisionAverage));
            }
            System.out.println();

            companyTotal = companyTotal.add(divisionTotal);
            companyCounter += divisionCounter;
        }

        System.out.println();
        if (companyCounter > 0) {
            BigDecimal companyAverage = companyTotal.divide(BigDecimal.valueOf(companyCounter), 2, RoundingMode.HALF_UP);
            System.out.println("          Average for Region/Division/Company is: " + MONEY_FORMAT.format(companyAverage));
        } else {
            System.out.println("There was a problem with divide.");
        }
    }
}

/**
 * Serviço de domínio responsável por realizar buscas nos dados.
 * <p>
 * Encapsula a lógica dos parágrafos `2200-Do-Some-Searching` e `2300-Do-Some-Searching-All`.
 */
class SearchService {

    /**
     * Orquestra a execução de várias buscas na lista de estudantes.
     *
     * @param students A lista de estudantes para pesquisar.
     */
    public void performStudentSearches(List<Student> students) {
        System.out.println("\nSearching Tables!!!\n");

        findMusician(students, "PIAN003", "B", " got an B in PIAN003.");
        System.out.println("\nSearching Again!\n");
        findMusician(students, "TUBA567", "A", " got an A in TUBA567.");
        System.out.println("\nSearching Again!\n");
        findStudentTakingCourse(students, "SALLY HARRIS", "EART164");
        System.out.println("\nSearching Again!\n");
        findFirstStudentInCourses(students, Set.of("TRIG551", "DRUM310"));
        System.out.println("\nSearching Again!\n");
        findAllStudentsByCoursePrefixOnce(students, "BIOL");
        System.out.println("\nSearching Again!\n");
        findAllStudentsByCoursePrefixMultiple(students, "BIOL");
        System.out.println("\nSearching Again!\n");
        findStudentGrade(students, "LISA CRUDUP", "PSYC23A");
        System.out.println("\nSearching Again!\n");
        findInvalidGrades(students);

        System.out.println("\nDone Searching Tables!!!\n");
    }

    private void findMusician(List<Student> students, String courseName, String grade, String message) {
        Optional<Student> foundStudent = students.stream()
            .filter(s -> s.hasCourseWithGrade(courseName, grade))
            .findFirst();

        foundStudent.ifPresent(student -> {
            System.out.println("*** Musician Found ***");
            System.out.println(student.name() + message);
        });
    }

    private void findStudentTakingCourse(List<Student> students, String studentName, String courseName) {
        boolean found = students.stream()
            .filter(s -> s.name().trim().equals(studentName))
            .anyMatch(s -> s.hasCourse(courseName));

        if (found) {
            System.out.println("*** Student Found ***");
            System.out.println(studentName + " has taken " + courseName + ".");
        }
    }

    private void findFirstStudentInCourses(List<Student> students, Set<String> courseNames) {
        students.stream()
            .flatMap(s -> s.courses().stream()
                .filter(cg -> courseNames.contains(cg.courseName()))
                .map(cg -> new StudentCourseResult(s.name(), cg.courseName()))
            )
            .findFirst()
            .ifPresent(result -> {
                System.out.println("*** Student Found ***");
                System.out.println(result.studentName() + " has taken " + result.courseName() + ".");
            });
    }

    private void findAllStudentsByCoursePrefixOnce(List<Student> students, String prefix) {
        System.out.println("Finding each student only once for course prefix '" + prefix + "':");
        students.stream()
            .filter(s -> s.courses().stream().anyMatch(cg -> cg.courseName().startsWith(prefix)))
            .forEach(s -> {
                CourseGrade firstMatch = s.courses().stream()
                    .filter(cg -> cg.courseName().startsWith(prefix))
                    .findFirst().get(); // Safe because of the outer filter
                System.out.println("*** Student Found ***");
                System.out.println(s.name() + " has taken " + firstMatch.courseName() + ".");
            });
    }

    private void findAllStudentsByCoursePrefixMultiple(List<Student> students, String prefix) {
        System.out.println("Finding all occurrences for course prefix '" + prefix + "':");
        students.forEach(student ->
            student.courses().stream()
                .filter(cg -> cg.courseName().startsWith(prefix))
                .forEach(cg -> {
                    System.out.println("*** Student Found ***");
                    System.out.println(student.name() + " has taken " + cg.courseName() + ".");
                })
        );
    }

    private void findStudentGrade(List<Student> students, String studentName, String courseName) {
        Optional<CourseGrade> foundGrade = students.stream()
            .filter(s -> s.name().trim().equals(studentName))
            .flatMap(s -> s.courses().stream())
            .filter(cg -> cg.courseName().equals(courseName))
            .findFirst();

        if (foundGrade.isPresent()) {
            System.out.println("*** Student Found ***");
            System.out.println(studentName + " has taken " + courseName + " and recieved a " + foundGrade.get().grade() + ".");
        } else {
            System.out.println("<<< Student Not Found >>>");
        }
    }

    private void findInvalidGrades(List<Student> students) {
        boolean badGradesFound = false;
        for (Student student : students) {
            for (CourseGrade courseGrade : student.courses()) {
                if (!Grade.isValid(courseGrade.grade())) {
                    System.out.println("*** Bad Grade Found ***");
                    System.out.println(student.name() + " has taken " + courseGrade.courseName() + " and recieved a " + courseGrade.grade() + ".");
                    badGradesFound = true;
                }
            }
        }
        if (!badGradesFound) {
            System.out.println("<<< No Bad Grades were found. >>>");
        }
    }

    /**
     * Realiza uma busca binária (SEARCH ALL) na lista de estados.
     * A lista é primeiro ordenada pela chave de busca (código postal).
     *
     * @param states A lista de estados para pesquisar.
     */
    public void performStateBinarySearch(List<State> states) {
        System.out.println("Searching Tables using ALL\n");

        // Em Java, para uma busca binária, a coleção deve estar ordenada.
        // O COBOL `SEARCH ALL` requer que a tabela seja declarada com `ASCENDING KEY`.
        List<State> sortedStates = new ArrayList<>(states);
        sortedStates.sort(Comparator.comparing(State::postalCode));

        int index = Collections.binarySearch(sortedStates, new State(null, null, "TN"), Comparator.comparing(State::postalCode));

        if (index >= 0) {
            State foundState = sortedStates.get(index);
            System.out.println(foundState.postalCode() +
                " is also known as " + foundState.abbreviatedName() +
                " and it's full name is " + foundState.fullName() + ".");
        } else {
            System.out.println("RECORD NOT FOUND");
        }

        System.out.println("\nDone Searching Tables with ALL!!!\n");
    }

    // Helper record for search results
    private record StudentCourseResult(String studentName, String courseName) {}
}


// --- DATA LOADING ---

/**
 * Serviço responsável por carregar e parsear os dados "hardcoded" do COBOL
 * para as estruturas de objetos de domínio Java.
 * <p>
 * Corresponde à lógica de `1100-Load-WS-Tables` e à definição dos `HOLD` areas.
 */
class TableLoaderService {

    /**
     * Carrega a tabela numérica 1D a partir da string de dados brutos.
     *
     * @return Uma lista de inteiros.
     */
    public List<Integer> loadNumeric1DTable() {
        String data = CobolDataSources.WS_1DN_HOLD;
        List<Integer> table = new ArrayList<>();
        for (int i = 0; i < data.length(); i += 5) {
            table.add(Integer.parseInt(data.substring(i, i + 5)));
        }
        return table;
    }

    /**
     * Carrega os dados de estudantes e cursos.
     *
     * @return Uma lista de entidades {@link Student}.
     */
    public List<Student> loadStudentCourseData() {
        String data = CobolDataSources.WS_ST_CRS_HOLD;
        List<Student> students = new ArrayList<>();
        int recordLength = 20 + 48; // Nome (20) + Cursos (6 * 8 = 48)

        for (int i = 0; i < data.length(); i += recordLength) {
            String studentName = data.substring(i, i + 20);
            String coursesData = data.substring(i + 20, i + recordLength);
            List<CourseGrade> courses = new ArrayList<>();
            for (int j = 0; j < coursesData.length(); j += 8) {
                String courseName = coursesData.substring(j, j + 7);
                String grade = coursesData.substring(j + 7, j + 8);
                courses.add(new CourseGrade(courseName, grade));
            }
            students.add(new Student(studentName, courses));
        }
        return students;
    }

    /**
     * Carrega os dados de vendas da empresa (Divisão -> Região -> Vendas Trimestrais).
     *
     * @return Uma lista de entidades {@link Division}.
     */
    public List<Division> loadCompanySalesData() {
        String data = CobolDataSources.WS_3DI_HOLD;
        List<Division> divisions = new ArrayList<>();
        int divisionRecordLength = 5 + 5 * (5 + 20); // DivName + 5 * (RegName + Sales)

        for (int i = 0; i < data.length(); i += divisionRecordLength) {
            String divisionData = data.substring(i, i + divisionRecordLength);
            String divisionName = divisionData.substring(0, 5);
            List<Region> regions = new ArrayList<>();
            int regionOffset = 5;
            int regionRecordLength = 5 + 20;

            for (int j = 0; j < 5; j++) {
                String regionName = divisionData.substring(regionOffset, regionOffset + 5);
                String salesData = divisionData.substring(regionOffset + 5, regionOffset + regionRecordLength);
                List<BigDecimal> sales = new ArrayList<>();
                for (int k = 0; k < salesData.length(); k += 5) {
                    int saleValue = Integer.parseInt(salesData.substring(k, k + 5));
                    sales.add(BigDecimal.valueOf(saleValue));
                }
                regions.add(new Region(regionName, sales));
                regionOffset += regionRecordLength;
            }
            divisions.add(new Division(divisionName, regions));
        }
        return divisions;
    }

    /**
     * Carrega a tabela de estados dos EUA.
     *
     * @return Uma lista de objetos de valor {@link State}.
     */
    public List<State> loadStateData() {
        return Arrays.stream(CobolDataSources.WS_STATE_HOLD.split("(?<=\\G.{30})"))
            .map(line -> new State(
                line.substring(0, 21).trim(),
                line.substring(21, 28).trim(),
                line.substring(28, 30).trim()
            ))
            .collect(Collectors.toList());
    }
}

/**
 * Contém os dados brutos "hardcoded" do programa COBOL.
 * Esta classe isola os dados da lógica de processamento.
 */
final class CobolDataSources {
    private CobolDataSources() {}

    public static final String WS_1DN_HOLD = "0001000040000500002000030";

    public static final String WS_ST_CRS_HOLD =
        "ROBERT K KAHN       " + "ANTH101BCALC687ASOCS200CALGB12BAPHYS002AFLUT140C" +
        "LISA CRUDUP         " + "BIOL201ATRIG551DSHAK213APSYC23ABBIOL002CDRUM310C" +
        "RICHARD HILDEBRAND  " + "POLY555CGEOM231ARLIT560DBIOL13DBMECH002AACCO140B" +
        "LORETTA PANTOLINE   " + "TUBA567ASTAT043CSHOP980ACHEM534HASTR002BVIOL610B" +
        "SALLY HARRIS        " + "MEDC522CPIAN003BSPAN760AEART164BRUSS002BPIAN170A";

    public static final String WS_3DI_HOLD =
        "3D-A1A1LB100100001000010000100A1LB200200002000020000200A1LB300300003000030000300A1LB400400004000040000400A1LB500500005000050000500" +
        "3D-A2A2LB100100001000010000100A2LB200200002000020000200A2LB300300003000030000300A2LB400400004000040000400A2LB500500005000050000500" +
        "3D-A3A3LB100100001000010000100A3LB200200002000020000200A3LB300300003000030000300A3LB400400004000040000400A3LB500500005000050000500" +
        "3D-A4A4LB100100001000010000100A4LB200200002000020000200A4LB300300003000030000300A4LB400400004000040000400A4LB500500005000050000500" +
        "3D-A5A5LB100100001000010000100A5LB200200002000020000200A5LB300300003000030000300A5LB400400004000040000400A5LB500500005000050000500";

    public static final String WS_STATE_HOLD =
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
}


// --- DOMAIN ENTITIES AND VALUE OBJECTS ---

/**
 * Entidade que representa um estudante. Possui uma identidade (nome) e uma
 * coleção de cursos.
 *
 * @param name    O nome do estudante.
 * @param courses A lista de cursos e notas do estudante.
 */
record Student(String name, List<CourseGrade> courses) {
    public boolean hasCourseWithGrade(String courseName, String grade) {
        return courses.stream().anyMatch(c -> c.courseName().equals(courseName) && c.grade().equals(grade));
    }

    public boolean hasCourse(String courseName) {
        return courses.stream().anyMatch(c -> c.courseName().equals(courseName));
    }
}

/**
 * Objeto de Valor que representa um curso com sua respectiva nota.
 * Não possui identidade própria, seu valor é definido por seus atributos.
 *
 * @param courseName O nome/código do curso.
 * @param grade      A nota obtida no curso.
 */
record CourseGrade(String courseName, String grade) {}

/**
 * Enumeração que representa as notas válidas, correspondendo à condição 88
 * `WS-SC-Valid-Grade` do COBOL.
 */
enum Grade {
    A, B, C, D, F;

    private static final Set<String> VALID_GRADES = Arrays.stream(values())
        .map(Grade::name)
        .collect(Collectors.toSet());

    public static boolean isValid(String grade) {
        return VALID_GRADES.contains(grade);
    }
}

/**
 * Entidade que representa uma divisão da empresa. Contém uma coleção de regiões.
 *
 * @param name    O nome da divisão.
 * @param regions A lista de regiões pertencentes a esta divisão.
 */
record Division(String name, List<Region> regions) {}

/**
 * Entidade que representa uma região de vendas. Contém os dados de vendas trimestrais.
 *
 * @param name           O nome da região.
 * @param quarterlySales A lista de vendas para cada trimestre.
 */
record Region(String name, List<BigDecimal> quarterlySales) {
    /**
     * Calcula o total de vendas para a região.
     *
     * @return O total de vendas como BigDecimal.
     */
    public BigDecimal getTotalSales() {
        return quarterlySales.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Retorna o valor de vendas para um trimestre específico.
     *
     * @param quarterIndex O índice do trimestre (0 a 3).
     * @return O valor das vendas para o trimestre.
     */
    public BigDecimal getSalesForQuarter(int quarterIndex) {
        if (quarterIndex >= 0 && quarterIndex < quarterlySales.size()) {
            return quarterlySales.get(quarterIndex);
        }
        return BigDecimal.ZERO;
    }
}

/**
 * Objeto de Valor que representa um estado dos EUA.
 *
 * @param fullName        O nome completo do estado.
 * @param abbreviatedName O nome abreviado.
 * @param postalCode      O código postal de duas letras.
 */
record State(String fullName, String abbreviatedName, String postalCode) {}