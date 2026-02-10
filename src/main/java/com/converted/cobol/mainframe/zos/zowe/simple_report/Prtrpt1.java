package com.converted.cobol.mainframe.zos.zowe.simple_report;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Objects;
import java.util.stream.Stream;

/**
 * Serviço de aplicação principal que orquestra a geração do relatório de membros,
 * convertendo a lógica do programa COBOL PRTRPT1.
 * Este é o ponto de entrada e coordena as interações entre os leitores de dados
 * e os escritores de relatórios.
 *
 * COBOL Origin: 0000-Mainline paragraph.
 */
public class Prtrpt1ApplicationService {

    private static final String MEMBER_DATA_FILE = "../data/members.dat";
    private static final String MEMBERSHIP_REPORT_FILE = "../spool/roster.rpt";

    /**
     * Ponto de entrada da aplicação Java.
     * Apenas instancia e executa o serviço de aplicação.
     *
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        new Prtrpt1ApplicationService().run();
    }

    /**
     * Executa o fluxo principal de geração de relatório.
     * Orquestra a abertura de arquivos, processamento de registros e fechamento de arquivos,
     * espelhando a lógica de alto nível do programa COBOL.
     */
    public void run() {
        // COBOL: 1000-Begin-Job, 2000-Process, 3000-End-Job
        try (
            MemberFileHandler memberReader = new MemberFileHandler(MEMBER_DATA_FILE);
            MembershipReportWriter reportWriter = new MembershipReportWriter(MEMBERSHIP_REPORT_FILE)
        ) {
            // COBOL: Part of 1000-Begin-Job -> 6100-Print-Page-Headings
            reportWriter.printInitialPageHeader();

            // COBOL: 2000-Process -> PERFORM 6200-Print-Report-Body UNTIL WS-Member-EOF
            // A leitura (5000-Read-Member-File) é tratada pelo stream.
            memberReader.stream().forEachOrdered(reportWriter::printMemberDetail);

            // COBOL: 3000-End-Job
            reportWriter.printReportFooter();

        } catch (CobolFileException e) {
            // COBOL: 9000-Abnormal-End
            System.err.printf("**ERROR: Ocorreu um erro no parágrafo %s com o status de arquivo: %s. Causa: %s%n",
                e.getParagraph(), e.getFileStatus(), e.getCause().getMessage());
            // Tenta escrever a mensagem de erro no relatório, como no COBOL original.
            // Isso pode falhar se o arquivo de relatório for a causa do problema.
            try (MembershipReportWriter errorWriter = new MembershipReportWriter(MEMBERSHIP_REPORT_FILE)) {
                errorWriter.printAbnormalEnd(e.getParagraph(), e.getFileStatus());
            } catch (IOException ioEx) {
                System.err.println("Falha ao escrever a mensagem de término anormal no arquivo de relatório: " + ioEx.getMessage());
            }
        } catch (IOException e) {
            // Erro genérico não previsto pela nossa exceção customizada.
            System.err.println("Um erro de I/O inesperado ocorreu: " + e.getMessage());
        }
    }
}

/**
 * Value Object que representa um membro do clube.
 * É imutável e seus dados são lidos do arquivo de entrada.
 *
 * COBOL Origin: FD MemberFile, 01 MemberRec.
 *
 * @param id       O ID do membro (PIC X(5)).
 * @param name     O nome do membro (PIC X(20)).
 * @param type     O tipo de membro (PIC 9).
 * @param gender   O gênero do membro (PIC X).
 */
record Member(String id, String name, int type, char gender) {
    /**
     * Cria uma instância de Member a partir de uma linha de dados de largura fixa.
     *
     * @param line A linha do arquivo de dados.
     * @return Uma nova instância de Member.
     * @throws IllegalArgumentException se a linha for muito curta ou os dados numéricos forem inválidos.
     */
    public static Member fromFixedLengthString(String line) {
        if (line.length() < 27) {
            throw new IllegalArgumentException("Linha de dados do membro é muito curta: " + line);
        }
        String id = line.substring(0, 5);
        String name = line.substring(5, 25);
        int type = Integer.parseInt(line.substring(25, 26));
        char gender = line.charAt(26);
        return new Member(id, name, type, gender);
    }
}

/**
 * Classe auxiliar responsável por ler e analisar o arquivo de membros.
 * Encapsula os detalhes de I/O do arquivo de entrada.
 *
 * COBOL Origin: FILE-CONTROL para MemberFile, parágrafos 1020-Open-Member-File e 5000-Read-Member-File.
 */
class MemberFileHandler implements AutoCloseable {
    private final BufferedReader reader;

    /**
     * Constrói o handler e abre o arquivo de membros para leitura.
     *
     * @param filePath O caminho para o arquivo de dados dos membros.
     * @throws CobolFileException se o arquivo não puder ser aberto.
     */
    public MemberFileHandler(String filePath) throws CobolFileException {
        try {
            // COBOL: 1020-Open-Member-File
            this.reader = new BufferedReader(new FileReader(filePath));
        } catch (IOException e) {
            // COBOL: EVALUATE TRUE WHEN OTHER... PERFORM 9000-Abnormal-End
            throw new CobolFileException("1020", "IO_OPEN_ERR", e);
        }
    }

    /**
     * Retorna um Stream de objetos Member, lendo o arquivo linha por linha.
     * A lógica de leitura e parsing é encapsulada aqui.
     *
     * @return Um Stream de Members.
     */
    public Stream<Member> stream() {
        // COBOL: 5000-Read-Member-File
        return reader.lines()
            .map(line -> {
                try {
                    return Member.fromFixedLengthString(line);
                } catch (Exception e) {
                    // COBOL: EVALUATE TRUE WHEN OTHER... (on READ status)
                    throw new CobolFileException("5000", "PARSE_ERR", e);
                }
            });
    }

    @Override
    public void close() throws IOException {
        // COBOL: CLOSE MemberFile
        if (reader != null) {
            reader.close();
        }
    }
}

/**
 * Serviço de domínio responsável por gerar e escrever o arquivo de relatório.
 * Encapsula toda a lógica de formatação, paginação e escrita no arquivo de saída.
 *
 * COBOL Origin: FILE-CONTROL para MembershipReport, parágrafos 1010, 6100, 6200, 3000.
 */
class MembershipReportWriter implements AutoCloseable {

    private static final int MAX_LINES_PER_PAGE = 40;
    private static final String PAGE_HEADING = "Rolling Greens Golf Club - Membership Report";
    private static final String COLUMN_HEADINGS = "MemberID  Member Name         Type Gender";
    private static final String REPORT_FOOTING = "**** End - Rolling Greens Member Report ****";

    private final BufferedWriter writer;
    private int lineCount = 0;
    private int pageCount = 0;

    /**
     * Constrói o escritor e abre o arquivo de relatório para escrita.
     *
     * @param filePath O caminho para o arquivo de relatório de saída.
     * @throws CobolFileException se o arquivo não puder ser criado/aberto.
     */
    public MembershipReportWriter(String filePath) throws CobolFileException {
        try {
            // COBOL: 1010-Open-Report
            this.writer = new BufferedWriter(new FileWriter(filePath));
        } catch (IOException e) {
            // COBOL: EVALUATE TRUE WHEN OTHER... PERFORM 9000-Abnormal-End
            throw new CobolFileException("1010", "IO_OPEN_ERR", e);
        }
    }

    /**
     * Imprime o cabeçalho inicial da página no relatório.
     *
     * COBOL Origin: 6100-Print-Page-Headings.
     */
    public void printInitialPageHeader() {
        try {
            if (pageCount > 0) {
                // Form feed character for a new page, or just spacing
                writer.write("\f");
            }
            pageCount++;
            writeLine(PAGE_HEADING, 1);
            writeLine(COLUMN_HEADINGS, 2);
            lineCount = 3; // 1 for heading + 2 for columns
        } catch (IOException e) {
            throw new CobolFileException("6100", "IO_WRITE_ERR", e);
        }
    }

    /**
     * Formata e imprime uma linha de detalhe para um membro.
     * Também gerencia a paginação, imprimindo rodapés e novos cabeçalhos quando necessário.
     *
     * COBOL Origin: 6200-Print-Report-Body.
     *
     * @param member O membro a ser impresso.
     */
    public void printMemberDetail(Member member) {
        // COBOL: IF NewPageRequired
        if (lineCount >= MAX_LINES_PER_PAGE) {
            printPageFooter();
            printInitialPageHeader();
        }

        // COBOL: MOVE fields TO Prn-fields
        String detailLine = String.format(" %-5s    %-20s  %d    %c",
            member.id(),
            member.name(),
            member.type(),
            member.gender()
        );

        // COBOL: WRITE PrintLine FROM MemberDetailLine
        writeLine(detailLine, 1);
        lineCount++;
    }

    /**
     * Imprime o rodapé final do relatório.
     *
     * COBOL Origin: 3000-End-Job.
     */
    public void printReportFooter() {
        writeLine(REPORT_FOOTING, 5);
    }

    /**
     * Imprime a mensagem de erro em caso de término anormal.
     *
     * COBOL Origin: 9000-Abnormal-End.
     *
     * @param paragraph O nome do parágrafo COBOL onde o erro ocorreu.
     * @param code O código de status do arquivo.
     */
    public void printAbnormalEnd(String paragraph, String code) {
        try {
            // Form feed para garantir que a mensagem de erro apareça em uma nova página.
            writer.write("\f");
            String errorLine = String.format("**ERROR: %-4s File Status Code is: %s", paragraph, code);
            writeLine(errorLine, 1);
        } catch (IOException e) {
            // Se falhar aqui, não há muito o que fazer além de lançar uma exceção não verificada.
            throw new RuntimeException("Falha crítica ao escrever a mensagem de erro.", e);
        }
    }

    /**
     * Imprime o rodapé da página atual, incluindo o número da página.
     */
    private void printPageFooter() {
        // COBOL: Part of 6200-Print-Report-Body logic
        String footerLine = String.format("%15sPage : %2d", " ", pageCount);
        writeLine(footerLine, 5);
    }

    /**
     * Escreve uma linha no arquivo e avança o número especificado de linhas.
     *
     * @param text A linha de texto a ser escrita.
     * @param linesToAdvance O número total de novas linhas a serem adicionadas (1 para a própria linha).
     */
    private void writeLine(String text, int linesToAdvance) {
        try {
            writer.write(text);
            for (int i = 0; i < linesToAdvance; i++) {
                writer.newLine();
            }
        } catch (IOException e) {
            throw new CobolFileException("WRITE", "IO_WRITE_ERR", e);
        }
    }

    @Override
    public void close() throws IOException {
        // COBOL: CLOSE MembershipReport
        if (writer != null) {
            writer.flush();
            writer.close();
        }
    }
}

/**
 * Exceção customizada para representar erros de arquivo que, em COBOL,
 * seriam tratados verificando o FILE STATUS.
 *
 * COBOL Origin: WS-File-Status checks and 9000-Abnormal-End paragraph.
 */
class CobolFileException extends RuntimeException {
    private final String paragraph;
    private final String fileStatus;

    public CobolFileException(String paragraph, String fileStatus, Throwable cause) {
        super(String.format("Erro no parágrafo '%s' com status '%s'", paragraph, fileStatus), cause);
        this.paragraph = Objects.requireNonNull(paragraph);
        this.fileStatus = Objects.requireNonNull(fileStatus);
    }

    /**
     * @return O identificador do "parágrafo" COBOL onde o erro ocorreu.
     */
    public String getParagraph() {
        return paragraph;
    }

    /**
     * @return Um código simbólico que representa o status do arquivo COBOL.
     */
    public String getFileStatus() {
        return fileStatus;
    }
}