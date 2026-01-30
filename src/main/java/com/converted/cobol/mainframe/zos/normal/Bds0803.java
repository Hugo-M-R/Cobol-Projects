package com.converted.cobol.mainframe.zos.normal;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.DecimalFormat;

/**
 * Convertido de: BDS0803
 * Este programa lê um arquivo de membros e gera um relatório de associação formatado.
 */
public class Bds0803 {

    // --- FILE SECTION ---

    /**
     * Representa o registro no Member-File (MEMBERS).
     * 01  MemberRec.
     *     12 MemberId      PIC X(5).
     *     12 MemberName    PIC X(20).
     *     12 MemberType    PIC 9.
     *     12 Gender        PIC X.
     */
    static class MemberRec {
        String memberId;
        String memberName;
        int memberType;
        String gender;

        /**
         * Analisa uma linha de texto de largura fixa e a converte em um objeto MemberRec.
         * @param line A linha do arquivo de entrada.
         * @return Um objeto MemberRec preenchido.
         */
        public static MemberRec parse(String line) {
            MemberRec rec = new MemberRec();
            rec.memberId = line.substring(0, 5);
            rec.memberName = line.substring(5, 25);
            rec.memberType = Integer.parseInt(line.substring(25, 26));
            rec.gender = line.substring(26, 27);
            return rec;
        }
    }

    // --- WORKING-STORAGE SECTION ---

    // 01 WS-FILE-STATUS.
    // COPY wsfst REPLACING ==:tag:== BY ==Memb-File==.
    // Simplificado para um booleano para o status de fim de arquivo.
    private boolean wsMembFileEof = false;

    // 01  Page-Heading.
    private static final String PAGE_HEADING = "Rolling Greens Golf Club - Membership Report";

    // 01  Column-Headings
    private static final String COLUMN_HEADINGS = "MemberID  Member Name         Type Gender";

    // 01  Report-Footing
    private static final String REPORT_FOOTING = "**** End of Membership Report ****";

    // 01  Line-Count        PIC 99 VALUE ZEROS.
    private int lineCount = 0;

    // 01  Page-Count        PIC 99 VALUE ZEROS.
    private int pageCount = 0;

    // Variáveis para manter o estado entre os métodos
    private MemberRec currentMemberRec;
    private BufferedReader memberFile;
    private BufferedWriter membershipReport;

    /**
     * Ponto de entrada principal para executar a lógica do programa COBOL.
     * Equivalente a 0000-Mainline.
     */
    public void run() {
        // Os arquivos são abertos aqui para usar try-with-resources,
        // garantindo que sejam fechados automaticamente.
        try (BufferedReader reader = new BufferedReader(new FileReader("MEMBERS"));
             BufferedWriter writer = new BufferedWriter(new FileWriter("MEMRPT"))) {

            this.memberFile = reader;
            this.membershipReport = writer;

            // PERFORM 1000-BOJ.
            boj();
            // PERFORM 2000-Process.
            process();
            // PERFORM 3000-EOJ.
            eoj();

        } catch (IOException e) {
            System.err.println("Erro durante o processamento do arquivo: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Lógica de início de trabalho.
     * Equivalente a 1000-BOJ.
     */
    private void boj() throws IOException {
        // OPEN INPUT Member-File.
        // OPEN OUTPUT Membership-Report.
        // (Feito no método run com try-with-resources)

        // PERFORM 6010-PrintPageHeadings.
        printPageHeadings();
        // PERFORM 5000-Read-Member-File.
        readMemberFile();
    }

    /**
     * Processa os registros até o final do arquivo.
     * Equivalente a 2000-Process.
     */
    private void process() throws IOException {
        // PERFORM 6020-Print-Report-Body UNTIL WS-Memb-File-EOF.
        while (!wsMembFileEof) {
            printReportBody();
        }
    }

    /**
     * Lógica de fim de trabalho.
     * Equivalente a 3000-EOJ.
     */
    private void eoj() throws IOException {
        // WRITE Print-Line FROM Report-Footing AFTER ADVANCING 5 LINES.
        writeAdvancingLines(5);
        membershipReport.write(REPORT_FOOTING);
        membershipReport.newLine();

        // CLOSE Member-File, Membership-Report.
        // (Feito automaticamente pelo try-with-resources no método run)
    }

    /**
     * Lê o próximo registro do arquivo de membros.
     * Equivalente a 5000-Read-Member-File.
     */
    private void readMemberFile() throws IOException {
        // READ Member-File AT END SET WS-Memb-File-EOF TO TRUE.
        String line = memberFile.readLine();
        if (line == null) {
            wsMembFileEof = true;
        } else {
            currentMemberRec = MemberRec.parse(line);
        }
    }

    /**
     * Imprime os cabeçalhos da página no relatório.
     * Equivalente a 6010-PrintPageHeadings.
     */
    private void printPageHeadings() throws IOException {
        // WRITE Print-Line FROM Page-Heading AFTER ADVANCING PAGE
        // O caractere '\f' (form feed) simula o avanço de página.
        if (pageCount > 0) {
            membershipReport.write('\f');
        }
        membershipReport.write(PAGE_HEADING);
        membershipReport.newLine();

        // WRITE Print-Line FROM Column-Headings AFTER ADVANCING 2 LINES
        writeAdvancingLines(2);
        membershipReport.write(COLUMN_HEADINGS);
        membershipReport.newLine();

        // MOVE 3 TO Line-Count
        lineCount = 3;
        // ADD 1 TO Page-Count
        pageCount++;
    }

    /**
     * Imprime o corpo do relatório, uma linha de detalhe por vez.
     * Equivalente a 6020-Print-Report-Body.
     */
    private void printReportBody() throws IOException {
        // IF NewPageRequired (VALUE 40 THRU 99)
        if (lineCount >= 40) {
            // MOVE Page-Count TO PrnPageNum
            // WRITE Print-Line FROM Page-Footing AFTER ADVANCING 5 LINES
            writeAdvancingLines(5);
            membershipReport.write(formatPageFooting());
            membershipReport.newLine();

            // PERFORM 6010-PrintPageHeadings
            printPageHeadings();
        }

        // MOVE MemberId TO PrnMemberId
        // MOVE MemberName TO PrnMemberName
        // MOVE MemberType TO PrnMemberType
        // MOVE Gender TO PrnGender
        // WRITE Print-Line FROM Member-Detail-Line AFTER ADVANCING 1 LINE
        membershipReport.write(formatMemberDetailLine());
        membershipReport.newLine();

        // ADD 1 TO Line-Count
        lineCount++;

        // PERFORM 5000-Read-Member-File.
        readMemberFile();
    }

    // --- Métodos de Formatação e Utilitários ---

    /**
     * Formata a linha de rodapé da página.
     * 01  Page-Footing.
     *     12 FILLER        PIC X(15) VALUE SPACES.
     *     12 FILLER        PIC X(7)  VALUE "Page : ".
     *     12 PrnPageNum    PIC Z9.
     * @return A string de rodapé formatada.
     */
    private String formatPageFooting() {
        // PIC Z9 é formatado para ter um espaço à esquerda para números de um dígito.
        return String.format("%15s%7s%2d", "", "Page : ", pageCount);
    }

    /**
     * Formata a linha de detalhe do membro.
     * 01  Member-Detail-Line.
     *     12 FILLER        PIC X  VALUE SPACES.
     *     12 PrnMemberId   PIC X(5).
     *     12 FILLER        PIC X(4) VALUE SPACES.
     *     12 PrnMemberName PIC X(20).
     *     12 FILLER        PIC XX VALUE SPACES.
     *     12 PrnMemberType PIC X.
     *     12 FILLER        PIC X(4) VALUE SPACES.
     *     12 PrnGender     PIC X.
     * @return A string de detalhe formatada.
     */
    private String formatMemberDetailLine() {
        return String.format(" %-5s    %-20s  %d    %s",
                currentMemberRec.memberId,
                currentMemberRec.memberName,
                currentMemberRec.memberType,
                currentMemberRec.gender);
    }

    /**
     * Escreve linhas em branco para simular AFTER ADVANCING n LINES.
     * @param lines O número total de linhas a avançar.
     */
    private void writeAdvancingLines(int lines) throws IOException {
        for (int i = 0; i < lines - 1; i++) {
            membershipReport.newLine();
        }
    }

    /**
     * Ponto de entrada da aplicação Java.
     * @param args Argumentos da linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        System.out.println("Iniciando a conversão de BDS0803...");
        new Bds0803().run();
        System.out.println("Processamento concluído. Verifique o arquivo MEMRPT.");
    }
}