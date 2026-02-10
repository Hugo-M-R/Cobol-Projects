// TODO: O método main aparenta conter lógica de negócio ou não delegar claramente para o serviço de aplicação (Prtrpt1ApplicationService). Considere mover regras para serviços de aplicação/domínio e manter main como apenas bootstrap.
package com.converted.cobol.mainframe.zos.zowe.simple_report;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Serviço de aplicação principal que orquestra a conversão do programa COBOL PRTRPT1.
 * O serviço é responsável por coordenar a leitura de dados de membros,
 * o processamento e a geração de um relatório de membros.
 *
 * COBOL Origin: 0000-Mainline
 */
public class Prtrpt1ApplicationService {

    private static final String MEMBER_DATA_FILE = "data/members.dat";
    private static final String MEMBERSHIP_REPORT_FILE = "spool/roster.rpt";

    private final MemberRepository memberRepository;
    private final MembershipReportGenerator reportGenerator;

    /**
     * Constrói o serviço de aplicação com suas dependências.
     */
    public Prtrpt1ApplicationService() {
        // Injeção de dependência manual para simplicidade.
        // Em um framework como Spring, isso seria feito por @Autowired.
        this.memberRepository = new FileMemberRepository();
        this.reportGenerator = new MembershipReportGenerator();
    }

    /**
     * Ponto de entrada da aplicação Java.
     * Apenas instancia e executa o serviço de aplicação.
     *
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        // Cria a infraestrutura necessária (diretórios) para a execução.
        try {
            Files.createDirectories(Paths.get("data"));
            Files.createDirectories(Paths.get("spool"));
            // Cria um arquivo de exemplo se não existir.
            if (!Files.exists(Paths.get(MEMBER_DATA_FILE))) {
                List<String> sampleData = List.of(
                    "10001John Smith           1M",
                    "10002Jane Doe             2F",
                    "10003Peter Jones          1M",
                    "10004Susan Williams       3F"
                );
                Files.write(Paths.get(MEMBER_DATA_FILE), sampleData);
            }
        } catch (IOException e) {
            System.err.println("Falha ao criar arquivos/diretórios de exemplo: " + e.getMessage());
            return;
        }
        
        new Prtrpt1ApplicationService().run();
    }

    /**
     * Executa o fluxo principal da aplicação, orquestrando a leitura,
     * processamento e geração do relatório.
     * COBOL Origin: 0000-Mainline -> 1000-Begin-Job, 2000-Process, 3000-End-Job
     */
    public void run() {
        try {
            System.out.println("Iniciando a geração do relatório de membros...");

            // 1. Carregar dados (COBOL: 1020-Open-Member-File, 5000-Read-Member-File)
            List<Member> members = memberRepository.findAll(MEMBER_DATA_FILE);

            // 2. Processar e gerar relatório (COBOL: 2000-Process, 6100, 6200)
            reportGenerator.generate(members, MEMBERSHIP_REPORT_FILE);

            System.out.println("Relatório gerado com sucesso em: " + MEMBERSHIP_REPORT_FILE);

        } catch (FileProcessingException e) {
            // 3. Tratamento de erro (COBOL: 9000-Abnormal-End)
            handleAbnormalEnd(e);
        } catch (Exception e) {
            // Captura de exceções inesperadas
            System.err.println("**ERRO INESPERADO: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Lida com o término anormal da aplicação, similar ao parágrafo 9000-Abnormal-End.
     * @param e A exceção que causou o erro.
     */
    private void handleAbnormalEnd(FileProcessingException e) {
        // COBOL: Abnormal-Line
        String errorMessage = String.format("**ERROR: %s File Status Code is: %s (%s)",
                e.getCobolParagraph(),
                e.getFileStatusCode(),
                e.getMessage()
        );
        System.err.println(errorMessage);
        // Em uma aplicação real, poderia escrever isso em um arquivo de log.
    }
}

/**
 * Entidade de domínio que representa um membro do clube.
 * Implementado como um record Java 21 para imutabilidade e concisão.
 *
 * COBOL Origin: FD MemberFile -> 01 MemberRec
 */
record Member(String id, String name, String type, Gender gender) {
    /**
     * Construtor canônico para validação e normalização.
     */
    public Member {
        // Garante que os campos não sejam nulos e remove espaços em branco desnecessários.
        if (id == null || name == null || type == null || gender == null) {
            throw new IllegalArgumentException("Campos do membro não podem ser nulos.");
        }
        name = name.trim();
    }
}

/**
 * Value Object que representa o gênero de um membro.
 * Usar um enum aumenta a segurança de tipo e a clareza do código.
 *
 * COBOL Origin: 02 MemberGender PIC X
 */
enum Gender {
    MALE('M'),
    FEMALE('F'),
    UNKNOWN(' ');

    private final char code;

    Gender(char code) {
        this.code = code;
    }

    /**
     * Converte um caractere do arquivo de dados para o enum correspondente.
     * @param code O caractere lido do arquivo.
     * @return O enum Gender correspondente.
     */
    public static Gender fromCode(char code) {
        for (Gender g : values()) {
            if (g.code == Character.toUpperCase(code)) {
                return g;
            }
        }
        return UNKNOWN;
    }

    @Override
    public String toString() {
        return String.valueOf(code);
    }
}

/**
 * Interface do Repositório para abstrair o acesso aos dados dos membros.
 * Define o contrato para obter todos os membros, independentemente da fonte de dados.
 */
interface MemberRepository {
    /**
     * Encontra e retorna todos os membros da fonte de dados.
     * @param sourcePath O caminho para a fonte de dados (ex: nome do arquivo).
     * @return Uma lista de entidades Member.
     * @throws FileProcessingException se ocorrer um erro ao acessar os dados.
     */
    List<Member> findAll(String sourcePath) throws FileProcessingException;
}

/**
 * Implementação do repositório que lê os dados de um arquivo de texto com layout fixo.
 * Encapsula os detalhes de I/O e parsing do arquivo.
 *
 * COBOL Origin: FILE-CONTROL SELECT MemberFile, 5000-Read-Member-File
 */
class FileMemberRepository implements MemberRepository {

    @Override
    public List<Member> findAll(String filePath) throws FileProcessingException {
        try (Stream<String> lines = Files.lines(Paths.get(filePath))) {
            return lines.map(this::parseLine).collect(Collectors.toList());
        } catch (IOException e) {
            // COBOL: MOVE "5000" TO Abn-Paragraph, MOVE WS-Member-Status TO Abn-Code
            throw new FileProcessingException("5000", "35", "Erro ao ler o arquivo de membros: " + filePath, e);
        } catch (Exception e) {
            throw new FileProcessingException("5000", "99", "Erro ao parsear linha no arquivo de membros.", e);
        }
    }

    /**
     * Converte uma única linha do arquivo de dados em um objeto Member.
     * @param line A linha de texto a ser parseada.
     * @return Um objeto Member.
     */
    private Member parseLine(String line) {
        // COBOL: 01 MemberRec
        // 02 MemberId      PIC X(5).
        // 02 MemberName    PIC X(20).
        // 02 MemberType    PIC 9.
        // 02 MemberGender  PIC X.
        String id = line.substring(0, 5);
        String name = line.substring(5, 25);
        String type = line.substring(25, 26);
        Gender gender = Gender.fromCode(line.charAt(26));

        return new Member(id, name, type, gender);
    }
}

/**
 * Serviço de domínio responsável pela lógica de geração do relatório de membros.
 * Encapsula todas as regras de formatação, paginação e escrita do arquivo de saída.
 *
 * COBOL Origin: Parágrafos 6100-Print-Page-Headings, 6200-Print-Report-Body
 */
class MembershipReportGenerator {

    private static final int LINES_PER_PAGE = 40;
    private static final String PAGE_HEADING = "Rolling Greens Golf Club - Membership Report";
    private static final String COLUMN_HEADINGS = "MemberID  Member Name         Type Gender";
    private static final String REPORT_FOOTING = "**** End - Rolling Greens Member Report ****";

    private int lineCount;
    private int pageCount;

    /**
     * Gera o relatório completo a partir de uma lista de membros.
     * @param members A lista de membros a ser incluída no relatório.
     * @param outputPath O caminho do arquivo de saída.
     * @throws FileProcessingException se ocorrer um erro ao escrever o arquivo.
     */
    public void generate(List<Member> members, String outputPath) throws FileProcessingException {
        // COBOL: 1010-Open-Report
        try (PrintWriter writer = new PrintWriter(new FileWriter(outputPath))) {
            this.lineCount = 0;
            this.pageCount = 0;

            printPageHeader(writer);

            // COBOL: 2000-Process -> PERFORM 6200-Print-Report-Body UNTIL WS-Member-EOF
            for (Member member : members) {
                // COBOL: IF NewPageRequired
                if (lineCount >= LINES_PER_PAGE) {
                    printPageFooter(writer);
                    printPageHeader(writer);
                }
                printDetailLine(writer, member);
            }

            // COBOL: 3000-End-Job
            printReportFooter(writer);

        } catch (IOException e) {
            // COBOL: MOVE "1010" TO Abn-Paragraph, MOVE WS-Report-Status TO Abn-Code
            throw new FileProcessingException("1010", "35", "Erro ao criar ou escrever no arquivo de relatório.", e);
        }
    }

    /**
     * Imprime o cabeçalho da página.
     * COBOL Origin: 6100-Print-Page-Headings
     */
    private void printPageHeader(PrintWriter writer) {
        pageCount++;
        // COBOL: WRITE PrintLine FROM PageHeading AFTER ADVANCING PAGE
        // A primeira página não precisa de quebra de página explícita.
        if (pageCount > 1) {
            writer.print("\f"); // Form feed for new page
        }
        writer.println(PAGE_HEADING);
        writer.println(); // Blank line
        writer.println(COLUMN_HEADINGS);
        
        // COBOL: MOVE 3 TO LineCount
        lineCount = 3; // 3 lines written for the header
    }

    /**
     * Imprime o rodapé da página.
     * COBOL Origin: Lógica dentro de 6200-Print-Report-Body
     */
    private void printPageFooter(PrintWriter writer) {
        // COBOL: WRITE PrintLine FROM PageFooting AFTER ADVANCING 5 LINES
        writer.println();
        writer.println();
        writer.println();
        writer.println();
        writer.println();
        // COBOL: 01 PageFooting
        String footer = String.format("%15s%s%2d", " ", "Page : ", pageCount);
        writer.println(footer);
    }

    /**
     * Formata e imprime uma linha de detalhe para um membro.
     * COBOL Origin: Lógica dentro de 6200-Print-Report-Body
     */
    private void printDetailLine(PrintWriter writer, Member member) {
        // COBOL: 01 MemberDetailLine
        String detailLine = String.format(" %-5s    %-20s  %s    %s",
                member.id(),
                member.name(),
                member.type(),
                member.gender()
        );
        writer.println(detailLine);
        lineCount++;
    }

    /**
     * Imprime o rodapé final do relatório.
     * COBOL Origin: 3000-End-Job
     */
    private void printReportFooter(PrintWriter writer) {
        // COBOL: WRITE PrintLine FROM ReportFooting AFTER ADVANCING 5 LINES
        writer.println();
        writer.println();
        writer.println();
        writer.println();
        writer.println();
        writer.println(REPORT_FOOTING);
    }
}

/**
 * Exceção customizada para representar erros de processamento de arquivo,
 * mantendo uma referência ao parágrafo COBOL original e ao código de status do arquivo.
 *
 * COBOL Origin: WS-File-Status e 9000-Abnormal-End
 */
class FileProcessingException extends RuntimeException {
    private final String cobolParagraph;
    private final String fileStatusCode;

    public FileProcessingException(String cobolParagraph, String fileStatusCode, String message, Throwable cause) {
        super(message, cause);
        this.cobolParagraph = cobolParagraph;
        this.fileStatusCode = fileStatusCode;
    }

    public String getCobolParagraph() {
        return cobolParagraph;
    }

    public String getFileStatusCode() {
        return fileStatusCode;
    }
}