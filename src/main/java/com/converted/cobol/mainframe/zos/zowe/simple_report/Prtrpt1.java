package com.converted.cobol.mainframe.zos.zowe.simple_report;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Arrays;
import java.util.Optional;

/**
 * Serviço de aplicação principal para o programa COBOL PRTRPT1.
 * Orquestra o fluxo de leitura de dados de membros, processamento e
 * geração de um relatório de membros.
 * Corresponde ao parágrafo 0000-Mainline do COBOL.
 */
public class Prtrpt1ApplicationService {

    private final MemberRepository memberRepository;
    private final MembershipReportService reportService;

    /**
     * Construtor que inicializa os serviços e repositórios necessários.
     */
    public Prtrpt1ApplicationService() {
        this.memberRepository = new MemberRepository();
        this.reportService = new MembershipReportService();
    }

    /**
     * Ponto de entrada principal para a execução da lógica de negócio.
     * Este método orquestra a abertura de arquivos, o processamento em lote
     * e o fechamento de arquivos, tratando exceções de forma centralizada.
     * Corresponde à sequência de PERFORM em 0000-Mainline.
     */
    public void run() {
        // Usando try-with-resources para garantir que os arquivos sejam fechados
        // Corresponde a 3000-End-Job (CLOSE) e 9000-Abnormal-End (CLOSE)
        try (memberRepository; reportService) {
            // Corresponde a 1000-Begin-Job
            initialize();

            // Corresponde a 2000-Process
            processMembers();

            // Corresponde à parte de escrita de 3000-End-Job
            finalizeReport();

        } catch (CobolFileException e) {
            // Corresponde a 9000-Abnormal-End
            handleAbnormalEnd(e);
        } catch (Exception e) {
            // Tratamento para erros inesperados não relacionados a I/O de arquivo
            System.err.println("An unexpected error occurred: " + e.getMessage());
            e.printStackTrace();
            handleAbnormalEnd(new CobolFileException(e.getMessage(), e, "UNKN", "99"));
        }
    }

    /**
     * Etapa de inicialização: abre os arquivos de entrada e saída e imprime o cabeçalho inicial.
     * Corresponde a 1000-Begin-Job.
     */
    private void initialize() {
        reportService.open();
        memberRepository.open();
        reportService.printInitialPageHeader();
    }

    /**
     * Processa todos os membros do arquivo de entrada, um por um, até o final do arquivo.
     * Corresponde a 2000-Process e ao loop UNTIL WS-Member-EOF.
     */
    private void processMembers() {
        // O primeiro read (PERFORM 5000-Read-Member-File) é feito antes do loop no COBOL.
        // Aqui, o read é a condição do loop, o que é mais idiomático em Java.
        Optional<Member> memberOpt;
        while ((memberOpt = memberRepository.readNext()).isPresent()) {
            reportService.processMember(memberOpt.get());
        }
    }

    /**
     * Finaliza o relatório imprimindo o rodapé final.
     * O fechamento dos arquivos é tratado pelo try-with-resources.
     * Corresponde à parte de escrita de 3000-End-Job.
     */
    private void finalizeReport() {
        reportService.printReportFooter();
    }

    /**
     * Lida com um término anormal do programa, imprimindo uma mensagem de erro.
     * Corresponde a 9000-Abnormal-End.
     * @param e A exceção que causou o término.
     */
    private void handleAbnormalEnd(CobolFileException e) {
        System.err.printf("Abnormal End in paragraph %s. File Status: %s. Reason: %s%n",
                e.getCobolParagraph(), e.getFileStatus(), e.getMessage());
        // Tenta escrever no relatório, mesmo em caso de erro.
        reportService.printAbnormalEnd(e.getCobolParagraph(), e.getFileStatus());
    }

    /**
     * Método main da aplicação. Apenas instancia e executa o serviço de aplicação.
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        new Prtrpt1ApplicationService().run();
    }
}

/**
 * Entidade de domínio que representa um membro do clube.
 * Mapeia a estrutura de `MemberRec` do `FILE SECTION`.
 * Usar um `record` Java 21 promove imutabilidade e clareza.
 *
 * COBOL Layout:
 * 01  MemberRec.
 *     02 MemberId      PIC X(5).
 *     02 MemberName    PIC X(20).
 *     02 MemberType    PIC 9.
 *     02 MemberGender  PIC X.
 */
record Member(String id, String name, MemberType type, Gender gender) {
}

/**
 * Value Object que representa o tipo de membro.
 * Converte o `MemberType PIC 9` em um tipo enumerado seguro.
 */
enum MemberType {
    // Valores assumidos para o tipo de membro de um dígito
    FULL(1),
    ASSOCIATE(2),
    JUNIOR(3),
    SENIOR(4),
    UNKNOWN(0);

    private final int code;

    MemberType(int code) {
        this.code = code;
    }

    public int getCode() {
        return code;
    }

    /**
     * Converte um código numérico do arquivo para o enum correspondente.
     * @param code O código lido do arquivo.
     * @return O enum MemberType correspondente.
     */
    public static MemberType fromCode(int code) {
        return Arrays.stream(values())
                .filter(mt -> mt.code == code)
                .findFirst()
                .orElse(UNKNOWN);
    }
}

/**
 * Value Object que representa o gênero do membro.
 * Converte o `MemberGender PIC X` em um tipo enumerado seguro.
 */
enum Gender {
    MALE('M'),
    FEMALE('F'),
    UNKNOWN(' ');

    private final char code;

    Gender(char code) {
        this.code = code;
    }

    public char getCode() {
        return code;
    }

    /**
     * Converte um código de caractere do arquivo para o enum correspondente.
     * @param code O caractere lido do arquivo.
     * @return O enum Gender correspondente.
     */
    public static Gender fromCode(char code) {
        return Arrays.stream(values())
                .filter(g -> g.code == Character.toUpperCase(code))
                .findFirst()
                .orElse(UNKNOWN);
    }
}

/**
 * Classe de repositório que lida com o acesso aos dados do `MemberFile`.
 * Encapsula a lógica de I/O de arquivo, incluindo abertura, leitura, parsing e fechamento.
 */
class MemberRepository implements AutoCloseable {

    private static final String FILE_PATH = "../data/members.dat";
    private BufferedReader reader;
    private boolean eof = false;

    /**
     * Abre o arquivo de dados de membros.
     * Corresponde ao parágrafo COBOL 1020-Open-Member-File.
     * @throws CobolFileException se o arquivo não puder ser aberto.
     */
    public void open() {
        try {
            reader = new BufferedReader(new FileReader(FILE_PATH));
        } catch (IOException e) {
            // Simula a verificação de status de arquivo em 1020
            throw new CobolFileException(e.getMessage(), e, "1020", "35"); // '35' é um código comum para arquivo não encontrado
        }
    }

    /**
     * Lê o próximo registro de membro do arquivo.
     * Corresponde ao parágrafo COBOL 5000-Read-Member-File.
     * @return um Optional contendo o próximo Membro, ou vazio se o fim do arquivo for alcançado.
     * @throws CobolFileException se ocorrer um erro de leitura.
     */
    public Optional<Member> readNext() {
        if (eof) {
            return Optional.empty();
        }
        try {
            String line = reader.readLine();
            if (line == null) {
                eof = true; // Simula SET WS-Member-EOF TO TRUE
                return Optional.empty();
            }
            // Simula a verificação de status de arquivo em 5000 (WS-Member-Okay)
            return Optional.of(parseLine(line));
        } catch (IOException e) {
            throw new CobolFileException(e.getMessage(), e, "5000", "30"); // '30' é um erro genérico de I/O
        }
    }

    /**
     * Analisa uma única linha do arquivo em um objeto Member.
     * @param line A string bruta da linha do arquivo de dados.
     * @return Um registro Member preenchido.
     */
    private Member parseLine(String line) {
        // Garante que a linha seja preenchida para evitar StringIndexOutOfBoundsException
        String paddedLine = String.format("%-27s", line);

        String id = paddedLine.substring(0, 5);
        String name = paddedLine.substring(5, 25).trim();
        
        String typeStr = paddedLine.substring(25, 26).trim();
        int typeCode = typeStr.isEmpty() ? 0 : Integer.parseInt(typeStr);
        
        char genderCode = paddedLine.charAt(26);

        return new Member(id, name, MemberType.fromCode(typeCode), Gender.fromCode(genderCode));
    }

    /**
     * Fecha o arquivo de dados de membros.
     * A implementação de AutoCloseable permite o uso em blocos try-with-resources.
     */
    @Override
    public void close() {
        try {
            if (reader != null) {
                reader.close();
            }
        } catch (IOException e) {
            // Em uma aplicação real, isso seria logado.
            System.err.println("Aviso: Falha ao fechar o arquivo de membros: " + e.getMessage());
        }
    }
}

/**
 * Serviço de domínio responsável por gerar o relatório de membros.
 * Encapsula toda a lógica relacionada à formatação do relatório, paginação e I/O de arquivo de saída.
 */
class MembershipReportService implements AutoCloseable {

    private static final String FILE_PATH = "../spool/roster.rpt";
    private static final int MAX_LINES_PER_PAGE = 40; // Corresponde a `88 NewPageRequired VALUE 40 THRU 99`

    // Constantes de layout do relatório da WORKING-STORAGE
    private static final String PAGE_HEADING = "Rolling Greens Golf Club - Membership Report";
    private static final String COLUMN_HEADINGS = "MemberID  Member Name         Type Gender";
    private static final String REPORT_FOOTING = "**** End - Rolling Greens Member Report ****";

    private BufferedWriter writer;
    private int lineCount = 0;
    private int pageCount = 0;

    /**
     * Abre o arquivo de saída do relatório.
     * Corresponde ao parágrafo COBOL 1010-Open-Report.
     * @throws CobolFileException se o arquivo não puder ser aberto.
     */
    public void open() {
        try {
            writer = new BufferedWriter(new FileWriter(FILE_PATH));
        } catch (IOException e) {
            throw new CobolFileException(e.getMessage(), e, "1010", "35");
        }
    }

    /**
     * Imprime o cabeçalho da página inicial do relatório.
     * Corresponde à primeira chamada a 6100-Print-Page-Headings.
     */
    public void printInitialPageHeader() {
        printPageHeader();
    }

    /**
     * Processa um único membro, imprimindo seus detalhes no relatório e lidando com a paginação.
     * Corresponde ao parágrafo COBOL 6200-Print-Report-Body.
     * @param member O membro a ser impresso.
     */
    public void processMember(Member member) {
        // IF NewPageRequired
        if (lineCount >= MAX_LINES_PER_PAGE) {
            printPageFooter();
            printPageHeader();
        }
        printMemberDetail(member);
    }

    /**
     * Imprime o rodapé final no final do relatório.
     * Corresponde à instrução WRITE em 3000-End-Job.
     */
    public void printReportFooter() {
        writeLine(REPORT_FOOTING, 5, false);
    }

    /**
     * Imprime uma mensagem de término anormal.
     * Corresponde ao parágrafo COBOL 9000-Abnormal-End.
     * @param paragraph O parágrafo COBOL onde o erro ocorreu.
     * @param fileStatus O código de status do arquivo associado ao erro.
     */
    public void printAbnormalEnd(String paragraph, String fileStatus) {
        // Layout de Abnormal-Line
        String errorLine = String.format("**ERROR: %-4s File Status Code is: %-2s", paragraph, fileStatus);
        try {
            if (writer == null) {
                System.err.println(errorLine);
            } else {
                // Usa um caractere de avanço de página para simular ADVANCING PAGE
                writer.write('\f');
                writer.write(errorLine);
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Falha ao escrever a mensagem de término anormal: " + errorLine);
        }
    }

    /**
     * Fecha o arquivo do relatório.
     */
    @Override
    public void close() {
        try {
            if (writer != null) {
                writer.flush();
                writer.close();
            }
        } catch (IOException e) {
            System.err.println("Aviso: Falha ao fechar o arquivo de relatório: " + e.getMessage());
        }
    }

    private void printPageHeader() {
        pageCount++; // ADD 1 TO PageCount
        writeLine(PAGE_HEADING, 0, true); // WRITE ... AFTER ADVANCING PAGE
        writeLine(COLUMN_HEADINGS, 2, false); // WRITE ... AFTER ADVANCING 2 LINES
        lineCount = 3; // MOVE 3 TO LineCount
    }

    private void printPageFooter() {
        // Layout de PageFooting
        String footerLine = String.format("%15sPage : %2d", " ", pageCount);
        writeLine(footerLine, 5, false); // WRITE ... AFTER ADVANCING 5 LINES
    }

    private void printMemberDetail(Member member) {
        // Layout de MemberDetailLine
        String detailLine = String.format(" %-5s    %-20s  %d    %c",
                member.id(),
                member.name(),
                member.type().getCode(),
                member.gender().getCode());
        writeLine(detailLine, 1, false); // WRITE ... AFTER ADVANCING 1 LINE
        lineCount++; // ADD 1 TO LineCount
    }

    private void writeLine(String line, int linesToAdvance, boolean useFormFeed) {
        try {
            if (useFormFeed) {
                writer.write('\f');
            } else {
                // AFTER ADVANCING N -> imprime N-1 linhas em branco antes da linha de conteúdo
                for (int i = 1; i < linesToAdvance; i++) {
                    writer.newLine();
                }
            }
            writer.write(line);
            writer.newLine();
        } catch (IOException e) {
            throw new CobolFileException(e.getMessage(), e, "WRITE", "IO-ERR");
        }
    }
}

/**
 * Exceção personalizada para simular o término anormal do COBOL devido a erros de status de arquivo.
 * Carrega informações de contexto, como o parágrafo COBOL e o código de status do arquivo.
 */
class CobolFileException extends RuntimeException {
    private final String cobolParagraph;
    private final String fileStatus;

    public CobolFileException(String message, Throwable cause, String cobolParagraph, String fileStatus) {
        super(message, cause);
        this.cobolParagraph = cobolParagraph;
        this.fileStatus = fileStatus;
    }

    public String getCobolParagraph() {
        return cobolParagraph;
    }

    public String getFileStatus() {
        return fileStatus;
    }
}