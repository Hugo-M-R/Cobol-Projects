package com.converted.cobol.mainframe.zos.normal;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Convertido de: BDS0803
 * <p>
 * Este programa Java é uma conversão do programa COBOL BDS0803.
 * Ele lê um arquivo de membros sequencial (MEMBERS.txt) e produz um
 * relatório de associação formatado (MEMRPT.txt) com cabeçalhos,
 * rodapés de página e numeração de página.
 */
public class Bds0803 {

    // --- Constantes de Arquivo ---
    private static final String MEMBER_FILE_PATH = "MEMBERS.txt";
    private static final String MEMBERSHIP_REPORT_PATH = "MEMRPT.txt";
    private static final int REPORT_LINE_WIDTH = 44;

    // --- Buffers de I/O ---
    private BufferedReader memberFile;
    private BufferedWriter membershipReport;

    // --- Estruturas de Dados (de FILE SECTION e WORKING-STORAGE) ---

    /**
     * Representa o layout do registro no Member-File (FD Member-File).
     * 01 MemberRec.
     *    12 MemberId      PIC X(5).
     *    12 MemberName    PIC X(20).
     *    12 MemberType    PIC 9.
     *    12 Gender        PIC X.
     */
    static class MemberRec {
        String memberId;
        String memberName;
        String memberType;
        String gender;
    }

    // Registro de membro atualmente em processamento
    private MemberRec currentMemberRec;

    // 01 WS-FILE-STATUS. (Apenas o flag de fim de arquivo é necessário)
    private boolean wsMembFileEof = false;

    // 01 Page-Heading.
    private static final String PAGE_HEADING = "Rolling Greens Golf Club - Membership Report";

    // 01 Column-Headings.
    private static final String COLUMN_HEADINGS = "MemberID  Member Name         Type Gender";

    // 01 Report-Footing.
    private static final String REPORT_FOOTING = "**** End of Membership Report ****";

    // 01 Line-Count PIC 99 VALUE ZEROS.
    private int lineCount = 0;
    // 88 NewPageRequired VALUE 40 THRU 99. (Será verificado com: lineCount >= 40)

    // 01 Page-Count PIC 99 VALUE ZEROS.
    private int pageCount = 0;

    /**
     * Ponto de entrada principal. Cria uma instância da classe e executa o processo.
     * @param args Argumentos da linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        // Cria um arquivo de entrada de exemplo se ele não existir, para garantir a funcionalidade.
        createDummyInputFile();
        
        try {
            new Bds0803().run();
            System.out.println("Processo concluído com sucesso. Relatório gerado em: " + MEMBERSHIP_REPORT_PATH);
        } catch (IOException e) {
            System.err.println("Ocorreu um erro durante o processamento do arquivo: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Orquestra a execução do programa, similar à PROCEDURE DIVISION principal.
     * @throws IOException se ocorrer um erro de I/O.
     */
    public void run() throws IOException {
        // O try-with-resources gerencia OPEN e CLOSE dos arquivos.
        try (BufferedReader reader = new BufferedReader(new FileReader(MEMBER_FILE_PATH, StandardCharsets.ISO_8859_1));
             BufferedWriter writer = new BufferedWriter(new FileWriter(MEMBERSHIP_REPORT_PATH, StandardCharsets.ISO_8859_1))) {
            
            this.memberFile = reader;
            this.membershipReport = writer;

            // Equivalente a: PERFORM 1000-BOJ.
            boj1000();
            // Equivalente a: PERFORM 2000-Process.
            process2000();
            // Equivalente a: PERFORM 3000-EOJ.
            eoj3000();
        }
    }

    /**
     * Equivalente ao parágrafo 1000-BOJ (Beginning of Job).
     * Inicializa o processo, imprime o primeiro cabeçalho e lê o primeiro registro.
     */
    private void boj1000() throws IOException {
        // OPEN INPUT/OUTPUT são tratados pelo try-with-resources.
        printPageHeadings6010();
        readMemberFile5000();
    }

    /**
     * Equivalente ao parágrafo 2000-Process.
     * Processa os registros até o final do arquivo.
     */
    private void process2000() throws IOException {
        // Equivalente a: PERFORM 6020-Print-Report-Body UNTIL WS-Memb-File-EOF.
        while (!wsMembFileEof) {
            printReportBody6020();
        }
    }

    /**
     * Equivalente ao parágrafo 3000-EOJ (End of Job).
     * Finaliza o relatório e fecha os arquivos.
     */
    private void eoj3000() throws IOException {
        // Equivalente a: WRITE Print-Line FROM Report-Footing AFTER ADVANCING 5 LINES.
        writeLines(REPORT_FOOTING, 5);
        // CLOSE Member-File, Membership-Report são tratados pelo try-with-resources.
    }

    /**
     * Equivalente ao parágrafo 5000-Read-Member-File.
     * Lê uma linha do arquivo de membros e a parseia no registro 'currentMemberRec'.
     * Define o flag de fim de arquivo se não houver mais linhas.
     */
    private void readMemberFile5000() throws IOException {
        String line = memberFile.readLine();
        // Equivalente a: AT END SET WS-Memb-File-EOF TO TRUE
        if (line == null) {
            wsMembFileEof = true;
        } else {
            currentMemberRec = new MemberRec();
            currentMemberRec.memberId = safeSubstring(line, 0, 5);
            currentMemberRec.memberName = safeSubstring(line, 5, 25);
            currentMemberRec.memberType = safeSubstring(line, 25, 26);
            currentMemberRec.gender = safeSubstring(line, 26, 27);
        }
    }

    /**
     * Equivalente ao parágrafo 6010-PrintPageHeadings.
     * Imprime o cabeçalho da página e os títulos das colunas.
     */
    private void printPageHeadings6010() throws IOException {
        // Equivalente a: WRITE Print-Line FROM Page-Heading AFTER ADVANCING PAGE
        membershipReport.write('\f'); // Form-feed para nova página
        writeLines(PAGE_HEADING, 0); // 0 para não avançar linhas extras

        // Equivalente a: WRITE Print-Line FROM Column-Headings AFTER ADVANCING 2 LINES
        writeLines(COLUMN_HEADINGS, 2);

        // Equivalente a: MOVE 3 TO Line-Count
        lineCount = 3;
        // Equivalente a: ADD 1 TO Page-Count
        pageCount++;
    }

    /**
     * Equivalente ao parágrafo 6020-Print-Report-Body.
     * Verifica a necessidade de uma nova página, formata e imprime a linha de detalhe,
     * e lê o próximo registro.
     */
    private void printReportBody6020() throws IOException {
        // Equivalente a: IF NewPageRequired
        if (lineCount >= 40) {
            String pageFooting = formatPageFooting();
            // Equivalente a: WRITE Print-Line FROM Page-Footing AFTER ADVANCING 5 LINES
            writeLines(pageFooting, 5);
            // Equivalente a: PERFORM 6010-PrintPageHeadings
            printPageHeadings6010();
        }

        // Equivalente a: MOVEs para a linha de detalhe
        String detailLine = formatMemberDetailLine();
        // Equivalente a: WRITE Print-Line FROM Member-Detail-Line AFTER ADVANCING 1 LINE
        writeLines(detailLine, 1);

        // Equivalente a: ADD 1 TO Line-Count
        lineCount++;
        // Equivalente a: PERFORM 5000-Read-Member-File
        readMemberFile5000();
    }

    // --- Métodos Utilitários ---

    /**
     * Formata a linha de detalhe do membro (01 Member-Detail-Line).
     * @return A string formatada da linha de detalhe.
     */
    private String formatMemberDetailLine() {
        // 12 FILLER        PIC X  VALUE SPACES.
        // 12 PrnMemberId   PIC X(5).
        // 12 FILLER        PIC X(4) VALUE SPACES.
        // 12 PrnMemberName PIC X(20).
        // 12 FILLER        PIC XX VALUE SPACES.
        // 12 PrnMemberType PIC X.
        // 12 FILLER        PIC X(4) VALUE SPACES.
        // 12 PrnGender     PIC X.
        return String.format(" %-5s    %-20s  %s    %s",
                currentMemberRec.memberId,
                currentMemberRec.memberName,
                currentMemberRec.memberType,
                currentMemberRec.gender);
    }

    /**
     * Formata a linha de rodapé da página (01 Page-Footing).
     * @return A string formatada do rodapé.
     */
    private String formatPageFooting() {
        // 12 FILLER        PIC X(15) VALUE SPACES.
        // 12 FILLER        PIC X(7)  VALUE "Page : ".
        // 12 PrnPageNum    PIC Z9.
        String prnPageNum = String.format("%2d", pageCount).stripLeading();
        return String.format("%15s%s%s", " ", "Page : ", prnPageNum);
    }

    /**
     * Escreve uma linha no arquivo de relatório, avançando um número especificado de linhas.
     * @param content A string a ser escrita.
     * @param linesToAdvance O número de linhas a avançar (1 = próxima linha, 2 = pular uma linha, etc.).
     */
    private void writeLines(String content, int linesToAdvance) throws IOException {
        if (linesToAdvance > 0) {
            for (int i = 0; i < linesToAdvance - 1; i++) {
                membershipReport.newLine();
            }
        }
        membershipReport.write(padRight(content, REPORT_LINE_WIDTH));
        membershipReport.newLine();
    }

    /**
     * Garante que uma string tenha um comprimento fixo, preenchendo com espaços à direita.
     * @param s A string de entrada.
     * @param n O comprimento desejado.
     * @return A string preenchida.
     */
    private String padRight(String s, int n) {
        return String.format("%-" + n + "s", s);
    }

    /**
     * Extrai uma substring de forma segura, evitando IndexOutOfBoundsException.
     * @param s A string de origem.
     * @param begin O índice inicial.
     * @param end O índice final.
     * @return A substring ou uma string vazia se os índices estiverem fora dos limites.
     */
    private String safeSubstring(String s, int begin, int end) {
        int len = s.length();
        if (begin >= len) return "";
        return s.substring(begin, Math.min(end, len));
    }

    /**
     * Cria um arquivo de entrada de exemplo (MEMBERS.txt) se ele não existir.
     * Isso torna o programa Java executável e testável imediatamente.
     */
    private static void createDummyInputFile() {
        File file = new File(MEMBER_FILE_PATH);
        if (!file.exists()) {
            System.out.println("Arquivo de entrada não encontrado. Criando arquivo de exemplo: " + MEMBER_FILE_PATH);
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(file, StandardCharsets.ISO_8859_1))) {
                // Layout do MemberRec: X(5) X(20) 9 X
                writer.write(padRight("10001John Smith          1M", 27)); writer.newLine();
                writer.write(padRight("10002Jane Doe            2F", 27)); writer.newLine();
                writer.write(padRight("10003Peter Jones         1M", 27)); writer.newLine();
                // Adiciona registros suficientes para testar a paginação
                for (int i = 4; i <= 50; i++) {
                    String record = String.format("%-5s%-20s%1d%1s",
                        "20" + String.format("%03d", i),
                        "Member Name " + i,
                        (i % 3) + 1,
                        (i % 2 == 0) ? "F" : "M");
                    writer.write(padRight(record, 27));
                    writer.newLine();
                }
            } catch (IOException e) {
                System.err.println("Não foi possível criar o arquivo de entrada de exemplo: " + e.getMessage());
            }
        }
    }
}