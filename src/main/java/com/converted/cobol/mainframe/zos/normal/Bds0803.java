package com.converted.cobol.mainframe.zos.normal;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

/**
 * Serviço de aplicação principal que orquestra a conversão do programa COBOL BDS0803.
 * Responsável pelo fluxo de alto nível: ler dados de membros, processá-los e gerar um relatório.
 * Corresponde ao parágrafo 0000-Mainline do COBOL.
 */
public class Bds0803ApplicationService {

    private final MemberRepository memberRepository;
    private final MembershipReportService reportService;
    private final String outputFilePath;

    /**
     * Constrói o serviço de aplicação com suas dependências.
     * @param memberRepository Repositório para acessar os dados dos membros.
     * @param reportService Serviço para gerar o relatório de membros.
     * @param outputFilePath Caminho do arquivo de saída do relatório.
     */
    public Bds0803ApplicationService(MemberRepository memberRepository, MembershipReportService reportService, String outputFilePath) {
        this.memberRepository = memberRepository;
        this.reportService = reportService;
        this.outputFilePath = outputFilePath;
    }

    /**
     * Ponto de entrada principal que executa a lógica de negócio.
     * Orquestra a leitura, processamento e escrita, similar ao fluxo principal do COBOL.
     */
    public void run() {
        try {
            // Corresponde a 1000-BOJ (parcialmente) e 5000-Read-Member-File
            List<Member> members = memberRepository.findAll();

            // Corresponde a 2000-Process e 6020-Print-Report-Body
            reportService.generateReport(members, outputFilePath);

            // Corresponde a 3000-EOJ (fechamento de arquivos é gerenciado pelo reportService)
            System.out.println("Relatório '" + outputFilePath + "' gerado com sucesso.");

        } catch (IOException e) {
            System.err.println("Erro durante a execução do processo: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Método main, ponto de entrada da aplicação Java.
     * Apenas instancia e executa o serviço de aplicação.
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        // Nomes dos arquivos definidos no COBOL (ASSIGN TO)
        final String inputFilePath = "MEMBERS";
        final String outputFilePath = "MEMRPT";

        // Cria um arquivo de entrada de exemplo para que o programa possa ser executado
        createDummyInputFile(inputFilePath);

        // Injeção de dependências manual
        MemberRepository repository = new SequentialMemberFileRepository(inputFilePath);
        MembershipReportService reportSvc = new MembershipReportService();
        
        Bds0803ApplicationService app = new Bds0803ApplicationService(repository, reportSvc, outputFilePath);
        app.run();
    }

    /**
     * Método auxiliar para criar um arquivo de entrada fictício para demonstração.
     * @param filePath O caminho do arquivo a ser criado.
     */
    private static void createDummyInputFile(String filePath) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
            writer.println("10001John Smith           1M");
            writer.println("10002Jane Doe             2F");
            writer.println("10003Peter Jones          1M");
            writer.println("10004Susan Williams       3F");
            // Adicionar dados suficientes para testar a paginação
            for (int i = 1; i <= 45; i++) {
                writer.printf("2%04dMember Name %-10d1M%n", i, i);
            }
            writer.println("30001Last Member          2F");
        } catch (IOException e) {
            System.err.println("Não foi possível criar o arquivo de entrada de exemplo: " + e.getMessage());
        }
    }
}

/**
 * Entidade de domínio que representa um membro do clube.
 * Corresponde à estrutura 'MemberRec' na FILE SECTION do COBOL.
 * Usamos um 'record' do Java 16+ para imutabilidade e concisão.
 *
 * @param memberId   Corresponde a 'MemberId PIC X(5)'.
 * @param memberName Corresponde a 'MemberName PIC X(20)'.
 * @param memberType Corresponde a 'MemberType PIC 9'.
 * @param gender     Corresponde a 'Gender PIC X'.
 */
record Member(String memberId, String memberName, int memberType, char gender) {}

/**
 * Interface que define o contrato para obter dados de membros.
 * Abstrai a fonte de dados (neste caso, um arquivo sequencial).
 */
interface MemberRepository {
    /**
     * Encontra e retorna todos os membros da fonte de dados.
     * @return Uma lista de objetos Member.
     * @throws IOException Se ocorrer um erro de I/O durante a leitura.
     */
    List<Member> findAll() throws IOException;
}

/**
 * Implementação de MemberRepository que lê de um arquivo sequencial de largura fixa.
 * Corresponde à lógica de leitura do arquivo 'Member-File'.
 */
class SequentialMemberFileRepository implements MemberRepository {
    private final String filePath;

    public SequentialMemberFileRepository(String filePath) {
        this.filePath = filePath;
    }

    /**
     * Lê o arquivo de membros linha por linha e o converte em uma lista de entidades Member.
     * Corresponde ao parágrafo 5000-Read-Member-File em um loop.
     */
    @Override
    public List<Member> findAll() throws IOException {
        List<Member> members = new ArrayList<>();
        // try-with-resources garante que o reader será fechado
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.length() >= 27) { // Garante que a linha tem o tamanho esperado
                    // Parsing da linha de largura fixa
                    String id = line.substring(0, 5);
                    String name = line.substring(5, 25).trim();
                    int type = Integer.parseInt(line.substring(25, 26));
                    char gender = line.charAt(26);
                    members.add(new Member(id, name, type, gender));
                }
            }
        }
        return members;
    }
}

/**
 * Serviço de domínio responsável pela lógica de geração do relatório de membros.
 * Encapsula as regras de formatação, paginação e escrita do relatório.
 */
class MembershipReportService {

    // Constantes de formatação do relatório, extraídas da WORKING-STORAGE
    private static final String PAGE_HEADING = "Rolling Greens Golf Club - Membership Report";
    private static final String COLUMN_HEADINGS = "MemberID  Member Name         Type Gender";
    private static final String REPORT_FOOTING = "**** End of Membership Report ****";
    private static final int MAX_LINES_PER_PAGE = 40;

    private int lineCount = 0;
    private int pageCount = 0;
    private PrintWriter writer;

    /**
     * Gera o relatório completo para uma lista de membros e o escreve em um arquivo.
     * @param members A lista de membros a ser incluída no relatório.
     * @param outputFilePath O caminho do arquivo de saída.
     * @throws IOException Se ocorrer um erro de I/O durante a escrita.
     */
    public void generateReport(List<Member> members, String outputFilePath) throws IOException {
        // try-with-resources garante que o writer será fechado (corresponde a CLOSE Membership-Report)
        try (PrintWriter printWriter = new PrintWriter(new BufferedWriter(new FileWriter(outputFilePath)))) {
            this.writer = printWriter;

            // Corresponde a parte de 1000-BOJ que imprime o primeiro cabeçalho
            printPageHeader();

            // Corresponde ao loop em 2000-Process que chama 6020-Print-Report-Body
            for (Member member : members) {
                printMemberDetail(member);
            }

            // Corresponde a parte de 3000-EOJ que imprime o rodapé final
            printReportFooter();
        }
    }

    /**
     * Imprime o detalhe de um único membro no relatório, gerenciando a paginação.
     * Corresponde à lógica principal do parágrafo 6020-Print-Report-Body.
     * @param member O membro a ser impresso.
     */
    private void printMemberDetail(Member member) {
        // IF NewPageRequired...
        if (lineCount >= MAX_LINES_PER_PAGE) {
            printPageFooter();
            printPageHeader();
        }

        // MOVEs para a linha de detalhe e WRITE
        String detailLine = String.format(" %-5s    %-20s  %d    %c",
                member.memberId(),
                member.memberName(),
                member.memberType(),
                member.gender());
        writer.println(detailLine);

        // ADD 1 TO Line-Count
        lineCount++;
    }

    /**
     * Imprime o cabeçalho da página no relatório.
     * Corresponde à lógica do parágrafo 6010-PrintPageHeadings.
     */
    private void printPageHeader() {
        // ADD 1 TO Page-Count
        pageCount++;
        
        if (pageCount > 1) {
            // O form feed (\f) simula o AFTER ADVANCING PAGE
            writer.print("\f");
        }

        writer.println(PAGE_HEADING);
        writer.println(); // AFTER ADVANCING 2 LINES (1 implícito do println + 1 explícito)
        writer.println(COLUMN_HEADINGS);
        
        // MOVE 3 TO Line-Count
        lineCount = 3; // 1 para cabeçalho, 1 para linha em branco, 1 para colunas
    }

    /**
     * Imprime o rodapé da página no relatório.
     * Corresponde à parte de paginação em 6020-Print-Report-Body.
     */
    private void printPageFooter() {
        // Simula AFTER ADVANCING 5 LINES
        writer.println();
        writer.println();
        writer.println();
        writer.println();
        
        String footerLine = String.format("               Page : %2d", pageCount);
        writer.println(footerLine);
    }

    /**
     * Imprime o rodapé final do relatório.
     * Corresponde à parte de 3000-EOJ.
     */
    private void printReportFooter() {
        // Simula AFTER ADVANCING 5 LINES
        writer.println();
        writer.println();
        writer.println();
        writer.println();
        writer.println(REPORT_FOOTING);
    }
}