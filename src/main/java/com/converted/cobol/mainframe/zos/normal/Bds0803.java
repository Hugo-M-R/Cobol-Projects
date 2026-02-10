package com.converted.cobol.mainframe.zos.normal;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

// =====================================================================================
// APPLICATION LAYER
// =====================================================================================

/**
 * Serviço de aplicação principal que orquestra a conversão do programa COBOL BDS0803.
 * Responsável por coordenar a leitura de dados, o processamento e a geração do relatório,
 * seguindo o fluxo do parágrafo 0000-Mainline do COBOL.
 */
public class Bds0803ApplicationService {

    private static final String MEMBER_INPUT_FILE = "MEMBERS.dat";
    private static final String REPORT_OUTPUT_FILE = "MEMRPT.txt";

    private final MemberRepository memberRepository;
    private final MembershipReportService membershipReportService;

    /**
     * Constrói o serviço de aplicação injetando suas dependências.
     */
    public Bds0803ApplicationService() {
        // In a real application, these would be injected by a framework (e.g., Spring).
        this.memberRepository = new FileMemberRepository();
        this.membershipReportService = new MembershipReportService();
    }

    /**
     * Ponto de entrada que executa a lógica de negócio principal.
     * Corresponde ao parágrafo 0000-Mainline.
     */
    public void run() {
        System.out.println("Iniciando a geração do Relatório de Membros...");
        try {
            // Corresponde a 1000-BOJ (parcialmente) e 2000-Process
            List<Member> allMembers = memberRepository.findAll(MEMBER_INPUT_FILE);
            membershipReportService.generateReport(allMembers, REPORT_OUTPUT_FILE);

            // A finalização (3000-EOJ) é tratada dentro do generateReport.
            System.out.println("Relatório '" + REPORT_OUTPUT_FILE + "' gerado com sucesso.");

        } catch (IOException e) {
            System.err.println("Erro ao processar arquivos: " + e.getMessage());
            // Em uma aplicação real, usaríamos um logger.
        }
    }

    /**
     * Método principal da aplicação. Apenas instancia e executa o serviço de aplicação.
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        // Para testar, crie um arquivo MEMBERS.dat com dados no formato:
        // 10001John Smith           1M
        // 10002Jane Doe             2F
        // ... (repetir por mais de 40 linhas para testar paginação)
        new Bds0803ApplicationService().run();
    }
}


// =====================================================================================
// DOMAIN LAYER
// =====================================================================================

/**
 * Entidade de domínio que representa um membro do clube.
 * Mapeia a estrutura de dados `MemberRec` da `FILE SECTION`.
 * Usado como um `record` Java 21 para imutabilidade e concisão.
 *
 * @param memberId   Corresponde a `MemberId PIC X(5)`.
 * @param memberName Corresponde a `MemberName PIC X(20)`.
 * @param memberType Corresponde a `MemberType PIC 9`.
 * @param gender     Corresponde a `Gender PIC X`.
 */
record Member(String memberId, String memberName, int memberType, String gender) {

    /**
     * Factory method para criar uma instância de Member a partir de uma linha
     * de texto de formato fixo, como no arquivo COBOL.
     *
     * @param fixedWidthRecord A linha do arquivo de entrada.
     * @return Uma nova instância de Member.
     * @throws IllegalArgumentException se a linha for muito curta.
     */
    public static Member fromCobolRecord(String fixedWidthRecord) {
        if (fixedWidthRecord.length() < 27) {
            throw new IllegalArgumentException("Registro de membro inválido ou incompleto.");
        }
        String id = fixedWidthRecord.substring(0, 5);
        String name = fixedWidthRecord.substring(5, 25).trim();
        int type = Integer.parseInt(fixedWidthRecord.substring(25, 26));
        String gen = fixedWidthRecord.substring(26, 27);
        return new Member(id, name, type, gen);
    }
}

/**
 * Serviço de domínio responsável pela lógica de negócio de geração do relatório de membros.
 * Encapsula as regras de paginação, formatação e escrita do relatório,
 * que estavam espalhadas pelos parágrafos 6010 e 6020 do COBOL.
 */
class MembershipReportService {

    private static final int MAX_LINES_PER_PAGE = 40;

    private int lineCount;
    private int pageCount;
    private BufferedWriter reportWriter;
    private final MembershipReportFormatter formatter;

    public MembershipReportService() {
        this.formatter = new MembershipReportFormatter();
    }

    /**
     * Gera o relatório completo para uma lista de membros.
     * Orquestra a abertura do arquivo, impressão de cabeçalhos, corpo e rodapés.
     *
     * @param members A lista de membros a ser incluída no relatório.
     * @param outputFilePath O caminho do arquivo de saída.
     * @throws IOException Se ocorrer um erro de I/O.
     */
    public void generateReport(List<Member> members, String outputFilePath) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(Paths.get(outputFilePath))) {
            this.reportWriter = writer;

            // Corresponde a 1000-BOJ (abertura e primeiro cabeçalho)
            initializeReport();

            // Corresponde a 2000-Process
            for (Member member : members) {
                processMemberRecord(member);
            }

            // Corresponde a 3000-EOJ
            finalizeReport();
        }
    }

    /**
     * Inicializa os contadores e imprime o primeiro cabeçalho da página.
     */
    private void initializeReport() throws IOException {
        this.pageCount = 0;
        this.lineCount = 0;
        printPageHeadings();
    }

    /**
     * Processa um único registro de membro, imprimindo-o no relatório.
     * Contém a lógica do parágrafo 6020-Print-Report-Body.
     *
     * @param member O membro a ser processado.
     */
    private void processMemberRecord(Member member) throws IOException {
        // Lógica de `IF NewPageRequired`
        if (lineCount >= MAX_LINES_PER_PAGE) {
            printPageFooting();
            printPageHeadings();
        }

        // Lógica de `MOVE` e `WRITE` do detalhe
        String detailLine = formatter.formatDetailLine(member);
        reportWriter.write(detailLine);
        reportWriter.newLine();

        // Lógica de `ADD 1 TO Line-Count`
        lineCount++;
    }

    /**
     * Imprime o cabeçalho da página e os títulos das colunas.
     * Corresponde ao parágrafo 6010-PrintPageHeadings.
     */
    private void printPageHeadings() throws IOException {
        pageCount++;
        if (pageCount > 1) {
            // Simula `AFTER ADVANCING PAGE` com um caractere de form-feed.
            reportWriter.write('\f');
        }

        reportWriter.write(formatter.formatHeader());
        reportWriter.newLine();
        reportWriter.newLine(); // Simula `AFTER ADVANCING 2 LINES`
        reportWriter.write(formatter.formatColumnHeaders());
        reportWriter.newLine();

        // `MOVE 3 TO Line-Count`
        lineCount = 3; // 1 para o cabeçalho, 1 para a linha em branco, 1 para as colunas
    }

    /**
     * Imprime o rodapé da página com o número da página.
     * Parte da lógica de `6020-Print-Report-Body`.
     */
    private void printPageFooting() throws IOException {
        // Simula `AFTER ADVANCING 5 LINES`
        for (int i = 0; i < 5; i++) {
            reportWriter.newLine();
        }
        reportWriter.write(formatter.formatPageFooter(pageCount));
        reportWriter.newLine();
    }

    /**
     * Imprime o rodapé final do relatório.
     * Corresponde à lógica de `3000-EOJ`.
     */
    private void finalizeReport() throws IOException {
        // Simula `AFTER ADVANCING 5 LINES`
        for (int i = 0; i < 5; i++) {
            reportWriter.newLine();
        }
        reportWriter.write(formatter.formatReportFooter());
        reportWriter.newLine();
    }
}

/**
 * Classe auxiliar (Value Object de formatação) que encapsula todos os detalhes
 * de formatação das linhas do relatório.
 * Mapeia as estruturas de `WORKING-STORAGE` como `Page-Heading`, `Column-Headings`, etc.
 */
class MembershipReportFormatter {

    private static final String PAGE_HEADING = "Rolling Greens Golf Club - Membership Report";
    private static final String COLUMN_HEADINGS = "MemberID  Member Name         Type Gender";
    private static final String REPORT_FOOTING = "**** End of Membership Report ****";

    // Formatos para replicar o layout do COBOL PICs.
    private static final String DETAIL_LINE_FORMAT = " %-5s    %-20s  %d    %s";
    private static final String PAGE_FOOTER_FORMAT = "               Page : %2d";

    /**
     * @return O cabeçalho da página formatado.
     */
    public String formatHeader() {
        return PAGE_HEADING;
    }

    /**
     * @return Os títulos das colunas formatados.
     */
    public String formatColumnHeaders() {
        return COLUMN_HEADINGS;
    }

    /**
     * Formata uma linha de detalhe para um membro.
     * Corresponde à estrutura `Member-Detail-Line`.
     *
     * @param member O membro cujos dados serão formatados.
     * @return A linha de detalhe formatada.
     */
    public String formatDetailLine(Member member) {
        return String.format(DETAIL_LINE_FORMAT,
            member.memberId(),
            member.memberName(),
            member.memberType(),
            member.gender()
        );
    }

    /**
     * Formata o rodapé da página.
     * Corresponde à estrutura `Page-Footing`.
     *
     * @param pageNumber O número da página atual.
     * @return O rodapé da página formatado.
     */
    public String formatPageFooter(int pageNumber) {
        return String.format(PAGE_FOOTER_FORMAT, pageNumber);
    }

    /**
     * @return O rodapé final do relatório.
     */
    public String formatReportFooter() {
        return REPORT_FOOTING;
    }
}


// =====================================================================================
// INFRASTRUCTURE LAYER
// =====================================================================================

/**
 * Interface do Repositório que define o contrato para obter dados de membros.
 * Abstrai a fonte de dados (neste caso, um arquivo sequencial).
 */
interface MemberRepository {
    /**
     * Encontra e retorna todos os membros da fonte de dados.
     *
     * @param source O identificador da fonte de dados (ex: caminho do arquivo).
     * @return Uma lista de todas as entidades Member.
     * @throws IOException Se houver um erro ao acessar a fonte de dados.
     */
    List<Member> findAll(String source) throws IOException;
}

/**
 * Implementação do Repositório que lê os dados de um arquivo de texto de formato fixo.
 * Encapsula a lógica de I/O do arquivo `Member-File` e o parágrafo `5000-Read-Member-File`.
 */
class FileMemberRepository implements MemberRepository {

    /**
     * Lê o arquivo de membros linha por linha, convertendo cada uma em um objeto Member.
     * A lógica de loop `UNTIL WS-Memb-File-EOF` é substituída pelo processamento de stream do Java.
     *
     * @param filePath O caminho para o arquivo `MEMBERS`.
     * @return Uma lista de todos os membros lidos do arquivo.
     * @throws IOException Se o arquivo não puder ser lido.
     */
    @Override
    public List<Member> findAll(String filePath) throws IOException {
        List<Member> members = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(Paths.get(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.isBlank()) {
                    members.add(Member.fromCobolRecord(line));
                }
            }
        }
        return members;
    }
}