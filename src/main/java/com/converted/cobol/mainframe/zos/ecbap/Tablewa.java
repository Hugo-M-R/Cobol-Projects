package com.converted.cobol.mainframe.zos.ecbap;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Set;
import java.util.stream.IntStream;

/**
 * Convertido de: TABLEWA
 * Description: Program to test loading and processing tables.
 */
public class Tablewa {

    //region Estruturas de Dados (Data Structures)

    // From WS-2D-Table-Storage
    static class Ws2dTableRecord {
        String ws2dA;
        String[] ws2dL2B = new String[5];
    }

    // From WS-2DN-Table-Storage
    static class Ws2dnTableRecord {
        String ws2dnA;
        BigDecimal[] ws2dnL2B = new BigDecimal[5];
    }

    // From WS-Std-Crs-Table-Storage
    static record Course(String courseName, String courseGrade) {}
    static record Student(String studentName, Course[] courses) {}

    // From WS-3DS-Table-Storage
    static class Ws3dsL2Record {
        String ws3dsL2B;
        String[] ws3dsL3C = new String[5];
    }
    static class Ws3dsTableRecord {
        String ws3dsA;
        Ws3dsL2Record[] ws3dsL2 = new Ws3dsL2Record[5];
    }

    // From WS-3DI-Table-Storage
    static class Ws3diL2Record {
        String ws3diL2B;
        int[] ws3diL3C = new int[4];
    }
    static class Ws3diTableRecord {
        String ws3diA;
        Ws3diL2Record[] ws3diL2 = new Ws3diL2Record[5];
    }

    // From WS-State-Table-Storage
    static record State(String fullName, String abbrevName, String abbrev) {}

    //endregion

    //region Constantes de Dados (Data Constants from HOLD areas)

    private static final String WS_1D_HOLD = "ST-A1ST-A2ST-A3ST-A4ST-A5";
    private static final String WS_1DN_HOLD = "0001000040000500002000030";
    private static final String WS_ST_CRS_HOLD =
        "ROBERT K KAHN       " + "ANTH101BCALC687ASOCS200CALGB12BAPHYS002AFLUT140C" +
        "LISA CRUDUP         " + "BIOL201ATRIG551DSHAK213APSYC23ABBIOL002CDRUM310C" +
        "RICHARD HILDEBRAND  " + "POLY555CGEOM231ARLIT560DBIOL13DBMECH002AACCO140B" +
        "LORETTA PANTOLINE   " + "TUBA567ASTAT043CSHOP980ACHEM534HASTR002BVIOL610B" +
        "SALLY HARRIS        " + "MEDC522CPIAN003BSPAN760AEART164BRUSS002BPIAN170A";
    private static final String WS_2D_HOLD =
        "DT-A1DTL11DTL12DTL13DTL14DTL15" +
        "DT-A2DTL21DTL22DTL23DTL24DTL25" +
        "DT-A3DTL31DTL32DTL33DTL34DTL35" +
        "DT-A4DTL41DTL42DTL43DTL44DTL45" +
        "DT-A5DTL51DTL52DTL53DTL54DTL55";
    private static final String WS_2DN_HOLD =
        "DT-A10100004000000000000000000" +
        "DT-A20120004000000000000000000" +
        "DT-A30150003000000000000000000" +
        "DT-A40100002000000000000000000" +
        "DT-A50120002000000000000000000";
    private static final String WS_3DS_HOLD =
        "TT-A1" + "A1LB1B1LC1B1LC2B1LC3B1LC4B1LC5" + "A1LB2B2LC1B2LC2B2LC3B2LC4B2LC5" + "A1LB3B3LC1B3LC2B3LC3B3LC4B3LC5" + "A1LB4B4LC1B4LC2B4LC3B4LC4B4LC5" + "A1LB5B5LC1B5LC2B5LC3B5LC4B5LC5" +
        "TT-A2" + "A2LB1B1LC1B1LC2B1LC3B1LC4B1LC5" + "A2LB2B2LC1B2LC2B2LC3B2LC4B2LC5" + "A2LB3B3LC1B3LC2B3LC3B3LC4B3LC5" + "A2LB4B4LC1B4LC2B4LC3B4LC4B4LC5" + "A2LB5B5LC1B5LC2B5LC3B5LC4B5LC5" +
        "TT-A3" + "A3LB1B1LC1B1LC2B1LC3B1LC4B1LC5" + "A3LB2B2LC1B2LC2B2LC3B2LC4B2LC5" + "A3LB3B3LC1B3LC2B3LC3B3LC4B3LC5" + "A3LB4B4LC1B4LC2B4LC3B4LC4B4LC5" + "A3LB5B5LC1B5LC2B5LC3B5LC4B5LC5" +
        "TT-A4" + "A4LB1B1LC1B1LC2B1LC3B1LC4B1LC5" + "A4LB2B2LC1B2LC2B2LC3B2LC4B2LC5" + "A4LB3B3LC1B3LC2B3LC3B3LC4B3LC5" + "A4LB4B4LC1B4LC2B4LC3B4LC4B4LC5" + "A4LB5B5LC1B5LC2B5LC3B5LC4B5LC5" +
        "TT-A5" + "A5LB1B1LC1B1LC2B1LC3B1LC4B1LC5" + "A5LB2B2LC1B2LC2B2LC3B2LC4B2LC5" + "A5LB3B3LC1B3LC2B3LC3B3LC4B3LC5" + "A5LB4B4LC1B4LC2B4LC3B4LC4B4LC5" + "A5LB5B5LC1B5LC2B5LC3B5LC4B5LC5";
    private static final String WS_3DI_HOLD =
        "3D-A1" + "A1LB1" + "00100001000010000100" + "A1LB2" + "00200002000020000200" + "A1LB3" + "00300003000030000300" + "A1LB4" + "00400004000040000400" + "A1LB5" + "00500005000050000500" +
        "3D-A2" + "A2LB1" + "00100001000010000100" + "A2LB2" + "00200002000020000200" + "A2LB3" + "00300003000030000300" + "A2LB4" + "00400004000040000400" + "A2LB5" + "00500005000050000500" +
        "3D-A3" + "A3LB1" + "00100001000010000100" + "A3LB2" + "00200002000020000200" + "A3LB3" + "00300003000030000300" + "A3LB4" + "00400004000040000400" + "A3LB5" + "00500005000050000500" +
        "3D-A4" + "A4LB1" + "00100001000010000100" + "A4LB2" + "00200002000020000200" + "A4LB3" + "00300003000030000300" + "A4LB4" + "00400004000040000400" + "A4LB5" + "00500005000050000500" +
        "3D-A5" + "A5LB1" + "00100001000010000100" + "A5LB2" + "00200002000020000200" + "A5LB3" + "00300003000030000300" + "A5LB4" + "00400004000040000400" + "A5LB5" + "00500005000050000500";
    private static final String WS_STATE_HOLD =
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

    //endregion

    //region Variáveis de Trabalho (Working-Storage Variables)

    // From WS-1D-Table-Storage
    private String[] ws1dTable = new String[5];

    // From WS-1DN-Table-Storage
    private int[] ws1dnTable = new int[5];

    // From WS-2D-Table-Storage
    private Ws2dTableRecord[] ws2dTable = new Ws2dTableRecord[5];

    // From WS-2DN-Table-Storage (Not used in PROCEDURE DIVISION, but loaded)
    private Ws2dnTableRecord[] ws2dnTable = new Ws2dnTableRecord[5];

    // From WS-Std-Crs-Table-Storage
    private Student[] wsScStudentTable = new Student[5];
    private static final Set<String> WS_SC_VALID_GRADES = Set.of("A", "B", "C", "D", "F");

    // From WS-3DS-Table-Storage
    private Ws3dsTableRecord[] ws3dsTable = new Ws3dsTableRecord[5];

    // From WS-3DI-Table-Storage
    private Ws3diTableRecord[] ws3diTable = new Ws3diTableRecord[5];

    // From WS-State-Table-Storage
    private State[] wsStateTable = new State[51];

    // From WS-Student-Course-Storage
    private boolean wsStudentFound;

    // From WS-Company-Storage
    private long wsRegionTotal;
    private long wsDivisionTotal;
    private long wsCompanyTotal;

    // From WS-Function-Storage
    private BigDecimal wsShowNumber;

    // Constantes de Formatação
    private static final DecimalFormat AVERAGE_DISPLAY_FORMAT = new DecimalFormat("#####0.00");
    private static final DecimalFormat SHOW_NUMBER_FORMAT = new DecimalFormat("######0.00");

    // Flag de depuração para emular linhas 'D' do COBOL
    private static final boolean DEBUG_MODE = false;

    //endregion

    /**
     * Ponto de entrada principal do programa.
     * @param args Argumentos da linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        new Tablewa().run();
    }

    /**
     * Orquestra a execução do programa, similar ao 0000-Mainline do COBOL.
     */
    public void run() {
        beginJob();
        process();
        endJob();
    }

    /**
     * Corresponde ao parágrafo 1000-Begin-Job.
     */
    private void beginJob() {
        loadWsTables();
    }

    /**
     * Corresponde ao parágrafo 1100-Load-WS-Tables.
     * Carrega os dados das constantes de string para as estruturas de dados em memória.
     */
    private void loadWsTables() {
        // MOVE WS-1D-HOLD TO WS-1D-Table-Setup
        for (int i = 0; i < 5; i++) {
            ws1dTable[i] = WS_1D_HOLD.substring(i * 5, (i + 1) * 5);
        }

        // MOVE WS-1DN-HOLD TO WS-1DN-Table-Setup
        for (int i = 0; i < 5; i++) {
            ws1dnTable[i] = Integer.parseInt(WS_1DN_HOLD.substring(i * 5, (i + 1) * 5));
        }

        // MOVE WS-2D-HOLD TO WS-2D-Table-Setup
        int cursor2d = 0;
        for (int i = 0; i < 5; i++) {
            ws2dTable[i] = new Ws2dTableRecord();
            ws2dTable[i].ws2dA = WS_2D_HOLD.substring(cursor2d, cursor2d + 5);
            for (int j = 0; j < 5; j++) {
                ws2dTable[i].ws2dL2B[j] = WS_2D_HOLD.substring(cursor2d + 5 + (j * 5), cursor2d + 5 + ((j + 1) * 5));
            }
            cursor2d += 30;
        }

        // MOVE WS-St-Crs-HOLD TO WS-SC-Table-Setup
        int cursorStCrs = 0;
        for (int i = 0; i < 5; i++) {
            String studentName = WS_ST_CRS_HOLD.substring(cursorStCrs, cursorStCrs + 20);
            cursorStCrs += 20;
            Course[] courses = new Course[6];
            for (int j = 0; j < 6; j++) {
                String courseName = WS_ST_CRS_HOLD.substring(cursorStCrs, cursorStCrs + 7);
                String courseGrade = WS_ST_CRS_HOLD.substring(cursorStCrs + 7, cursorStCrs + 8);
                courses[j] = new Course(courseName, courseGrade);
                cursorStCrs += 8;
            }
            wsScStudentTable[i] = new Student(studentName, courses);
        }

        // MOVE WS-3DS-HOLD TO WS-3DS-Table-Setup
        int cursor3ds = 0;
        for (int i = 0; i < 5; i++) {
            ws3dsTable[i] = new Ws3dsTableRecord();
            ws3dsTable[i].ws3dsA = WS_3DS_HOLD.substring(cursor3ds, cursor3ds + 5);
            cursor3ds += 5;
            for (int j = 0; j < 5; j++) {
                ws3dsTable[i].ws3dsL2[j] = new Ws3dsL2Record();
                String l2Line = WS_3DS_HOLD.substring(cursor3ds, cursor3ds + 30);
                ws3dsTable[i].ws3dsL2[j].ws3dsL2B = l2Line.substring(0, 5);
                for (int k = 0; k < 5; k++) {
                    ws3dsTable[i].ws3dsL2[j].ws3dsL3C[k] = l2Line.substring(5 + k * 5, 5 + (k + 1) * 5);
                }
                cursor3ds += 30;
            }
        }

        // MOVE WS-3DI-HOLD TO WS-3DI-Table-Setup
        int cursor3di = 0;
        for (int i = 0; i < 5; i++) {
            ws3diTable[i] = new Ws3diTableRecord();
            ws3diTable[i].ws3diA = WS_3DI_HOLD.substring(cursor3di, cursor3di + 5);
            cursor3di += 5;
            for (int j = 0; j < 5; j++) {
                ws3diTable[i].ws3diL2[j] = new Ws3diL2Record();
                ws3diTable[i].ws3diL2[j].ws3diL2B = WS_3DI_HOLD.substring(cursor3di, cursor3di + 5);
                cursor3di += 5;
                String salesData = WS_3DI_HOLD.substring(cursor3di, cursor3di + 20);
                for (int k = 0; k < 4; k++) {
                    ws3diTable[i].ws3diL2[j].ws3diL3C[k] = Integer.parseInt(salesData.substring(k * 5, (k + 1) * 5));
                }
                cursor3di += 20;
            }
        }

        // MOVE WS-State-HOLD TO WS-State-Table-Setup
        int cursorState = 0;
        for (int i = 0; i < 51; i++) {
            String line = WS_STATE_HOLD.substring(cursorState, cursorState + 30);
            String fullName = line.substring(0, 21);
            String abbrevName = line.substring(21, 28);
            String abbrev = line.substring(28, 30);
            wsStateTable[i] = new State(fullName, abbrevName, abbrev);
            cursorState += 30;
        }
        // ASCENDING KEY WS-State-Abbrev implies sorting for SEARCH ALL
        Arrays.sort(wsStateTable, Comparator.comparing(State::abbrev));
    }

    /**
     * Corresponde ao parágrafo 2000-Process.
     */
    private void process() {
        displayTheTables();
        doSomeCalculating();
        doSomeSearching();
        doSomeSearchingAll();
    }

    /**
     * Corresponde ao parágrafo 2100-Do-Some-Calculating.
     */
    private void doSomeCalculating() {
        // Cálculos na tabela 1D
        System.out.println("Find the Max Number: ");
        wsShowNumber = new BigDecimal(Arrays.stream(ws1dnTable).max().orElse(0));
        System.out.println("Function - Max Number - 1D table is: " + SHOW_NUMBER_FORMAT.format(wsShowNumber));
        System.out.println("Function - Max Number - 1D table is: " + SHOW_NUMBER_FORMAT.format(wsShowNumber)); // Emula a segunda chamada com (ALL)

        System.out.println("Total the values: ");
        wsShowNumber = new BigDecimal(Arrays.stream(ws1dnTable).sum());
        System.out.println("Function - Total - 1D table is: " + SHOW_NUMBER_FORMAT.format(wsShowNumber));
        System.out.println("Function - Total - 1D table is: " + SHOW_NUMBER_FORMAT.format(wsShowNumber)); // Emula a segunda chamada com (ALL)

        System.out.println("Average(MEAN) the values: ");
        wsShowNumber = BigDecimal.valueOf(Arrays.stream(ws1dnTable).average().orElse(0.0));
        System.out.println("Function - Average of Values - 1D table is: " + SHOW_NUMBER_FORMAT.format(wsShowNumber));
        System.out.println("Function - Average of Values - 1D table is: " + SHOW_NUMBER_FORMAT.format(wsShowNumber)); // Emula a segunda chamada com (ALL)

        System.out.println("\nOn to 2D tables!!!\n");

        // Relatório da tabela 2D (Student-Course-Grade)
        for (int i = 0; i < 5; i++) { // PERFORM VARYING WS-SC-St-IDX
            System.out.println();
            System.out.println(wsScStudentTable[i].studentName());
            for (int j = 0; j < 6; j++) { // PERFORM VARYING WS-SC-Crs-IDX
                System.out.println("Course: " + wsScStudentTable[i].courses()[j].courseName() +
                                   "  Grade: " + wsScStudentTable[i].courses()[j].courseGrade());
            }
        }

        System.out.println("\nOn to 3D tables!!!\n");

        // Cálculos na tabela 3D (Company Data)
        wsCompanyTotal = sum3diTable(-1, -1, -1);
        System.out.println("\nCompany Total: " + wsCompanyTotal + "\n");

        // Relatório de totais por região
        System.out.println("<<< Using SUM ALL >>>");
        System.out.println("Company Totals Report - By Region\n");
        wsRegionTotal = 0;
        wsDivisionTotal = 0;
        wsCompanyTotal = 0;
        for (int i = 1; i <= 5; i++) { // PERFORM VARYING WS-3DI1-IDX
            for (int j = 1; j <= 5; j++) { // PERFORM VARYING WS-3DI2-IDX
                wsRegionTotal = sum3diTable(i, j, -1);
                System.out.println("Total for Region: " + ws3diTable[i-1].ws3diL2[j-1].ws3diL2B + " is " + wsRegionTotal);
            }
            wsDivisionTotal = sum3diTable(i, -1, -1);
            System.out.println("     Total for Division: " + ws3diTable[i-1].ws3diA + " is " + wsDivisionTotal);
            System.out.println();
        }
        wsCompanyTotal = sum3diTable(-1, -1, -1);
        System.out.println("\n          Total for Company is: " + wsCompanyTotal);

        // Relatório de totais por região - 4º trimestre
        System.out.println("\n<<< Using SUM ALL >>>\n");
        System.out.println("Company Totals Report");
        System.out.println("By Region - 4th Quarter Only\n");
        wsRegionTotal = 0;
        wsDivisionTotal = 0;
        wsCompanyTotal = 0;
        for (int i = 1; i <= 5; i++) {
            for (int j = 1; j <= 5; j++) {
                wsRegionTotal = sum3diTable(i, j, 4);
                System.out.println("Total for Region: " + ws3diTable[i-1].ws3diL2[j-1].ws3diL2B + " is " + wsRegionTotal);
            }
            wsDivisionTotal = sum3diTable(i, -1, 4);
            System.out.println("     Total for Division: " + ws3diTable[i-1].ws3diA + " is " + wsDivisionTotal);
            System.out.println();
        }
        wsCompanyTotal = sum3diTable(-1, -1, 4);
        System.out.println("\n          Total for Company is: " + wsCompanyTotal);

        // Relatório de médias por região
        System.out.println("\n<<< Using SUM ALL >>>\n");
        System.out.println("Company Totals Report - By Region");
        System.out.println("Average per Region and Division\n");
        for (int i = 1; i <= 5; i++) {
            for (int j = 1; j <= 5; j++) {
                BigDecimal regionAvg = mean3diTable(i, j, -1);
                System.out.println("Average for Region: " + ws3diTable[i-1].ws3diL2[j-1].ws3diL2B + " is " + AVERAGE_DISPLAY_FORMAT.format(regionAvg));
            }
            BigDecimal divisionAvg = mean3diTable(i, -1, -1);
            System.out.println("     Average for Division: " + ws3diTable[i-1].ws3diA + " is " + AVERAGE_DISPLAY_FORMAT.format(divisionAvg));
            System.out.println();
        }
        BigDecimal companyAvg = mean3diTable(-1, -1, -1);
        System.out.println("\n          Average for Region/Division/Company is: " + AVERAGE_DISPLAY_FORMAT.format(companyAvg));
    }

    /**
     * Corresponde ao parágrafo 2200-Do-Some-Searching.
     */
    private void doSomeSearching() {
        System.out.println("\nSearching Tables!!!\n");

        // Pesquisa por PIAN003 com nota B
        wsStudentFound = false;
        outerLoop1:
        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 6; j++) {
                Course currentCourse = wsScStudentTable[i].courses()[j];
                if (currentCourse.courseName().equals("PIAN003") && currentCourse.courseGrade().equals("B")) {
                    System.out.println("*** Musician Found ***");
                    System.out.println(wsScStudentTable[i].studentName() + " got an B in PIAN003.");
                    wsStudentFound = true;
                    break outerLoop1;
                }
            }
        }

        System.out.println("\nSearching Again!\n");

        // Pesquisa por TUBA567 com nota A
        wsStudentFound = false;
        outerLoop2:
        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 6; j++) {
                Course currentCourse = wsScStudentTable[i].courses()[j];
                if (currentCourse.courseName().equals("TUBA567") && currentCourse.courseGrade().equals("A")) {
                    System.out.println("*** Musician Found ***");
                    System.out.println(wsScStudentTable[i].studentName() + " got an A in TUBA567.");
                    wsStudentFound = true;
                    break outerLoop2;
                }
            }
        }

        System.out.println("\nSearching Again!\n");

        // SALLY HARRIS fez EART164?
        wsStudentFound = false;
        outerLoop3:
        for (int i = 0; i < 5; i++) {
            if (wsScStudentTable[i].studentName().trim().equals("SALLY HARRIS")) {
                for (int j = 0; j < 6; j++) {
                    if (wsScStudentTable[i].courses()[j].courseName().equals("EART164")) {
                        System.out.println("*** Student Found ***");
                        System.out.println(wsScStudentTable[i].studentName() + " has taken EART164.");
                        wsStudentFound = true;
                        break outerLoop3;
                    }
                }
            }
        }

        System.out.println("\nSearching Again!\n");

        // Alguém fez TRIG551 ou DRUM310?
        wsStudentFound = false;
        outerLoop4:
        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 6; j++) {
                String courseName = wsScStudentTable[i].courses()[j].courseName();
                if (courseName.equals("TRIG551") || courseName.equals("DRUM310")) {
                    System.out.println("*** Student Found ***");
                    System.out.println(wsScStudentTable[i].studentName() + " has taken " + courseName + ".");
                    wsStudentFound = true;
                    break outerLoop4;
                }
            }
        }

        System.out.println("\nSearching Again!\n");

        // Todos que fizeram BIOL (primeira ocorrência por aluno)
        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 6; j++) {
                Course currentCourse = wsScStudentTable[i].courses()[j];
                if (currentCourse.courseName().startsWith("BIOL")) {
                    System.out.println("*** Student Found ***");
                    System.out.println(wsScStudentTable[i].studentName() + " has taken " + currentCourse.courseName() + ".");
                    break; // Sai do loop interno para encontrar apenas a primeira ocorrência
                }
            }
        }

        System.out.println("\nSearching Again!\n");

        // Todos que fizeram BIOL (todas as ocorrências)
        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 6; j++) {
                Course currentCourse = wsScStudentTable[i].courses()[j];
                if (currentCourse.courseName().startsWith("BIOL")) {
                    System.out.println("*** Student Found ***");
                    System.out.println(wsScStudentTable[i].studentName() + " has taken " + currentCourse.courseName() + ".");
                }
            }
        }

        System.out.println("\nSearching Again!\n");

        // Qual a nota de LISA CRUDUP em PSYC23A?
        wsStudentFound = false;
        outerLoop5:
        for (int i = 0; i < 5; i++) {
            if (wsScStudentTable[i].studentName().trim().equals("LISA CRUDUP")) {
                for (int j = 0; j < 6; j++) {
                    Course currentCourse = wsScStudentTable[i].courses()[j];
                    if (currentCourse.courseName().equals("PSYC23A")) {
                        System.out.println("*** Student Found ***");
                        System.out.println(wsScStudentTable[i].studentName() + " has taken " + currentCourse.courseName() + " and recieved a " + currentCourse.courseGrade() + ".");
                        wsStudentFound = true;
                        break outerLoop5;
                    }
                }
            }
        }
        if (!wsStudentFound) {
            System.out.println("<<< Student Not Found >>>");
        }

        System.out.println("\nSearching Again!\n");

        // Existem notas inválidas?
        boolean badGradeFound = false;
        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 6; j++) {
                Course currentCourse = wsScStudentTable[i].courses()[j];
                if (!WS_SC_VALID_GRADES.contains(currentCourse.courseGrade())) {
                    System.out.println("*** Bad Grade Found ***");
                    System.out.println(wsScStudentTable[i].studentName() + " has taken " + currentCourse.courseName() + " and recieved a " + currentCourse.courseGrade() + ".");
                    badGradeFound = true;
                }
            }
        }
        if (!badGradeFound) {
            System.out.println("<<< No Bad Grades were found. >>>");
        }

        System.out.println("\nDone Searching Tables!!!\n");
    }

    /**
     * Corresponde ao parágrafo 2300-Do-Some-Searching-All.
     */
    private void doSomeSearchingAll() {
        System.out.println("\nSearching Tables using ALL\n");

        // SEARCH ALL WS-State-Table ... WHEN WS-State-Abbrev(WS-State-IDX) = 'TN'
        State key = new State(null, null, "TN");
        int index = Arrays.binarySearch(wsStateTable, key, Comparator.comparing(State::abbrev));

        if (index >= 0) {
            State foundState = wsStateTable[index];
            System.out.println(foundState.abbrev() +
                " is also known as " + foundState.abbrevName() +
                " and it's full name is " + foundState.fullName() +
                ".");
        } else {
            // AT END
            System.out.println("RECORD NOT FOUND");
        }

        System.out.println("\nDone Searching Tables with ALL!!!\n");
    }

    /**
     * Corresponde ao parágrafo 2900-Display-The-Tables.
     * Exibe o conteúdo bruto das tabelas se DEBUG_MODE for true.
     */
    private void displayTheTables() {
        System.out.println("If DEBUG MODE is on, A bunch of tables will show.");
        if (!DEBUG_MODE) {
            return;
        }

        // Exibição da tabela 1D
        System.out.println("This is the Simple 1D Table:");
        System.out.println("Using numbers as subscripts:");
        for (int i = 0; i < 5; i++) {
            System.out.println("WS-1D-Table - " + (i + 1) + ": " + ws1dTable[i]);
        }
        System.out.println();

        System.out.println("This is the Simple 1D Table:");
        System.out.println("Using subscript varying:");
        for (int i = 0; i < 5; i++) {
            System.out.println("WS-1D-Table Entry: " + ws1dTable[i]);
        }
        System.out.println();

        // Exibição da tabela 1D numérica
        System.out.println("This is the Simple 1D Number Table:");
        System.out.println("Using numbers as subscripts:");
        for (int i = 0; i < 5; i++) {
            System.out.println("WS-1DN-Table - " + (i + 1) + ": " + ws1dnTable[i]);
        }
        System.out.println();

        System.out.println("This is the Simple 1D Number Table:");
        System.out.println("Using subscript varying:");
        for (int i = 0; i < 5; i++) {
            System.out.println("WS-1DN-Table Entry: " + ws1dnTable[i]);
        }
        System.out.println();

        // Exibição da tabela 2D
        System.out.println("This is the 2D Table:");
        System.out.println("Using subscript varying:");
        for (int i = 0; i < 5; i++) {
            System.out.println("WS-2D-Table Entry: " + ws2dTable[i].ws2dA);
            for (int j = 0; j < 5; j++) {
                System.out.println("      WS-2D-SUB Entry: " + ws2dTable[i].ws2dL2B[j]);
            }
        }
        System.out.println();

        // Exibição da tabela 3DS
        System.out.println("This is the 3DS Subscripted Table:");
        System.out.println("Using subscript varying:");
        for (int i = 0; i < 5; i++) {
            System.out.println("WS-3DS-Table Entry: " + ws3dsTable[i].ws3dsA);
            for (int j = 0; j < 5; j++) {
                System.out.println("      WS-3DS-SUB Entry: " + ws3dsTable[i].ws3dsL2[j].ws3dsL2B);
                for (int k = 0; k < 5; k++) {
                    System.out.println("           WS-3DS-SUB-SUB Entry: " + ws3dsTable[i].ws3dsL2[j].ws3dsL3C[k]);
                }
            }
        }
        System.out.println();

        // Exibição da tabela 3DI
        System.out.println("This is the Indexed Table:");
        System.out.println("Using index varying:");
        for (int i = 0; i < 5; i++) {
            System.out.println("WS-3DI-Table Entry: " + ws3diTable[i].ws3diA);
            for (int j = 0; j < 5; j++) {
                System.out.println("      WS-3DI-SUB Entry: " + ws3diTable[i].ws3diL2[j].ws3diL2B);
                for (int k = 0; k < 4; k++) {
                    System.out.println("           WS-3DI-SUB-SUB Entry: " + ws3diTable[i].ws3diL2[j].ws3diL3C[k]);
                }
            }
        }
        System.out.println();

        // Exibição da tabela de estados
        System.out.println("This is the State 1D Table:");
        System.out.println("Using index varying:");
        for (State state : wsStateTable) {
            System.out.println("State: " + state.abbrev() + " " + state.abbrevName() + " " + state.fullName());
        }
        System.out.println();
    }

    /**
     * Corresponde ao parágrafo 3000-End-Job.
     */
    private void endJob() {
        System.out.println("3000-EOJ: ");
        System.out.println("Normally, I would have something to do here");
    }

    //region Métodos Auxiliares (Helper Methods)

    /**
     * Calcula a soma dos elementos na tabela 3D.
     * Um valor de -1 para um índice significa "todos os elementos" nessa dimensão.
     */
    private long sum3diTable(int d1, int d2, int d3) {
        long total = 0;
        int d1Start = (d1 == -1) ? 0 : d1 - 1;
        int d1End = (d1 == -1) ? 5 : d1;
        int d2Start = (d2 == -1) ? 0 : d2 - 1;
        int d2End = (d2 == -1) ? 5 : d2;
        int d3Start = (d3 == -1) ? 0 : d3 - 1;
        int d3End = (d3 == -1) ? 4 : d3;

        for (int i = d1Start; i < d1End; i++) {
            for (int j = d2Start; j < d2End; j++) {
                for (int k = d3Start; k < d3End; k++) {
                    total += ws3diTable[i].ws3diL2[j].ws3diL3C[k];
                }
            }
        }
        return total;
    }

    /**
     * Calcula a média dos elementos na tabela 3D.
     * Um valor de -1 para um índice significa "todos os elementos" nessa dimensão.
     */
    private BigDecimal mean3diTable(int d1, int d2, int d3) {
        long total = 0;
        long count = 0;
        int d1Start = (d1 == -1) ? 0 : d1 - 1;
        int d1End = (d1 == -1) ? 5 : d1;
        int d2Start = (d2 == -1) ? 0 : d2 - 1;
        int d2End = (d2 == -1) ? 5 : d2;
        int d3Start = (d3 == -1) ? 0 : d3 - 1;
        int d3End = (d3 == -1) ? 4 : d3;

        for (int i = d1Start; i < d1End; i++) {
            for (int j = d2Start; j < d2End; j++) {
                for (int k = d3Start; k < d3End; k++) {
                    total += ws3diTable[i].ws3diL2[j].ws3diL3C[k];
                    count++;
                }
            }
        }
        if (count == 0) {
            return BigDecimal.ZERO;
        }
        return BigDecimal.valueOf(total).divide(BigDecimal.valueOf(count), 2, RoundingMode.HALF_UP);
    }

    //endregion
}