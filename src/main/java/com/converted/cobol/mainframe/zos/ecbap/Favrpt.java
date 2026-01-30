package com.converted.cobol.mainframe.zos.ecbap;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.time.LocalDate;

/**
 * Convertido de: FAVRPT
 * Este programa lê um arquivo de dados de artistas favoritos e gera um relatório formatado.
 */
public class Favrpt {

    // --- FILE SECTION ---

    /**
     * Representa o layout do registro do arquivo de entrada FAVIN.
     * COBOL: 01 FAV-RECORD.
     */
    private static class FavinRecord {
        String groupName;              // PIC X(30)
        int numberOfMusicians;         // PIC 9(02)
        String musicalGenre;           // PIC X(12)
        BigDecimal cdCost;             // PIC 9(3)V99
        BigDecimal shippingCost;       // PIC 9(2)V99
        BigDecimal tax;                // PIC 9(2)V99
        String groupIsStillTogether;   // PIC X
    }

    /**
     * Representa o layout do registro de trabalho FAVOUT.
     * COBOL: 01 FAVOUT-RECORD.
     */
    private static class FavoutRecord {
        String groupName;              // PIC X(30)
        int numberOfMusicians;         // PIC 9(02)
        String musicalGenre;           // PIC X(12)
        BigDecimal cdCost;             // PIC 9(3)V99
        BigDecimal shippingCost;       // PIC 9(2)V99
        BigDecimal tax;                // PIC 9(2)V99
        String groupIsStillTogether;   // PIC X
    }

    // --- WORKING-STORAGE SECTION ---

    // WS-FILE-STATUS
    private boolean wsFavinEof = false;

    // WS-Counters
    private int wsFiRecordCnt = 0;

    // R1-Counters
    private static final int R1_MAX_LINES = 60;
    private int r1LineCount = 0;
    private int r1LineAdvance = 0;
    private int r1PageCount = 0;

    // Data holders for records and report lines
    private final FavinRecord favinRecord = new FavinRecord();
    private final FavoutRecord favoutRecord = new FavoutRecord();

    // Fields for R1-Detail-Line
    private String r1GroupName;
    private int r1NoOfMusicians;
    private String r1MusicalGenre;
    private BigDecimal r1CdCost;
    private BigDecimal r1ShippingCost;
    private BigDecimal r1Tax;
    private BigDecimal r1TotalCost;

    // Fields for R1-Page-Header
    private int r1HdrYy;
    private int r1HdrMm;
    private int r1HdrDd;

    // File I/O
    private static final String FAVIN_DEFAULT_FILENAME = "favin.dat.txt";
    private static final String FAVOUT_DEFAULT_FILENAME = "fav-report.rpt";
    private BufferedReader favinReader;
    private BufferedWriter favReportWriter;

    // Formatting constants
    private static final DecimalFormat CURRENCY_FORMAT = new DecimalFormat("$#,##0.00");

    /**
     * Ponto de entrada principal.
     */
    public static void main(String[] args) {
        // Permite sobrescrever os nomes dos arquivos via propriedades do sistema,
        // similar ao uso de DDs no JCL.
        String favinPath = System.getProperty("FAVIN", FAVIN_DEFAULT_FILENAME);
        String favoutPath = System.getProperty("FAVOUT", FAVOUT_DEFAULT_FILENAME);
        new Favrpt().run(favinPath, favoutPath);
    }

    /**
     * Executa a lógica principal do programa.
     * Equivalente a 0000-Mainline.
     */
    public void run(String favinPath, String favoutPath) {
        try (
            BufferedReader reader = new BufferedReader(new FileReader(favinPath));
            BufferedWriter writer = new BufferedWriter(new FileWriter(favoutPath))
        ) {
            this.favinReader = reader;
            this.favReportWriter = writer;

            // PERFORM 1000-Begin-Job
            beginJob();
            // PERFORM 2000-Process
            processRecords();
            // PERFORM 3000-End-Job
            endJob();

        } catch (IOException e) {
            System.err.println("Erro de I/O: " + e.getMessage());
            e.printStackTrace(System.err);
        }
        // GOBACK é implícito quando o método termina.
    }

    /**
     * COBOL: 1000-Begin-Job.
     * Inicializa o processo, abre arquivos e imprime o primeiro cabeçalho.
     */
    private void beginJob() throws IOException {
        // OPEN INPUT/OUTPUT são tratados pelo try-with-resources.
        // PERFORM 6101-Setup-R1
        setupR1();
        // PERFORM 6110-Write-R1-Page-Header
        writeR1PageHeader();
        // PERFORM 5100-Read-FAVIN
        readFavin();
    }

    /**
     * COBOL: 2000-Process.
     * Processa os registros do arquivo de entrada até o final.
     */
    private void processRecords() throws IOException {
        // PERFORM 2010-Move-Favin-Values UNTIL WS-Favin-EOF
        while (!wsFavinEof) {
            moveFavinValues();
        }
    }

    /**
     * COBOL: 2010-Move-Favin-Values.
     * Move os dados do registro de entrada para as áreas de trabalho e de relatório,
     * calcula o total e escreve a linha de detalhe.
     */
    private void moveFavinValues() throws IOException {
        // MOVE FI-Group-Name TO FO-Group-Name R1-Group-Name
        favoutRecord.groupName = favinRecord.groupName;
        r1GroupName = favinRecord.groupName;

        // MOVE FI-Number-Of-Musicians TO FO-Number-Of-Musicians R1-No-Of-Musicians
        favoutRecord.numberOfMusicians = favinRecord.numberOfMusicians;
        r1NoOfMusicians = favinRecord.numberOfMusicians;

        // MOVE FI-Musical-Genre TO FO-Musical-Genre R1-Musical-Genre
        favoutRecord.musicalGenre = favinRecord.musicalGenre;
        r1MusicalGenre = favinRecord.musicalGenre;

        // MOVE FI-CD-Cost TO R1-CD-Cost
        r1CdCost = favinRecord.cdCost;

        // MOVE FI-Shipping-Cost TO FO-Shipping-Cost R1-Shipping-Cost
        favoutRecord.shippingCost = favinRecord.shippingCost;
        r1ShippingCost = favinRecord.shippingCost;

        // MOVE FI-Tax TO FO-Tax R1-Tax
        favoutRecord.tax = favinRecord.tax;
        r1Tax = favinRecord.tax;

        // MOVE FI-Group-Is-Still-Together TO FO-Group-Is-Still-Together
        favoutRecord.groupIsStillTogether = favinRecord.groupIsStillTogether;

        // COMPUTE R1-Total-Cost = FI-CD-Cost + FI-Shipping-Cost + FI-Tax
        r1TotalCost = favinRecord.cdCost.add(favinRecord.shippingCost).add(favinRecord.tax);

        // MOVE 1 TO R1-Line-Advance
        r1LineAdvance = 1;
        // PERFORM 6100-Write-R1
        writeR1();

        // PERFORM 5100-Read-FAVIN
        readFavin();
    }

    /**
     * COBOL: 3000-End-Job.
     * Finaliza o processo, escreve o rodapé e fecha os arquivos.
     */
    private void endJob() throws IOException {
        // MOVE WS-FI-Record-Cnt to R1-Total-Recs-Read (usado em writeR1Footer)
        // MOVE 2 TO R1-Line-Advance
        r1LineAdvance = 2;
        // PERFORM 6100-Write-R1
        writeR1(); // Chama writeR1Footer porque wsFavinEof é true

        // CLOSE FAVIN, FAV-Report são tratados pelo try-with-resources.
    }

    /**
     * COBOL: 5100-Read-FAVIN.
     * Lê um registro do arquivo de entrada e o parseia.
     */
    private void readFavin() throws IOException {
        String line = favinReader.readLine();

        // AT END SET WS-Favin-EOF TO TRUE
        if (line == null) {
            wsFavinEof = true;
            return;
        }

        // IF WS-Favin-Okay (i.e., not EOF)
        // Parse do registro de largura fixa
        favinRecord.groupName = line.substring(0, 30).trim();
        favinRecord.numberOfMusicians = Integer.parseInt(line.substring(30, 32));
        favinRecord.musicalGenre = line.substring(32, 44).trim();
        favinRecord.cdCost = parseDecimal(line.substring(44, 49), 2);
        favinRecord.shippingCost = parseDecimal(line.substring(49, 53), 2);
        favinRecord.tax = parseDecimal(line.substring(53, 57), 2);
        favinRecord.groupIsStillTogether = line.substring(57, 58);

        // ADD 1 TO WS-FI-Record-Cnt
        wsFiRecordCnt++;
    }

    /**
     * COBOL: 6100-Write-R1.
     * Controla a escrita do relatório, verificando quebras de página
     * e decidindo entre escrever uma linha de detalhe ou o rodapé.
     */
    private void writeR1() throws IOException {
        // IF R1-Line-Count + R1-Line-Advance > R1-Max-Lines
        if (r1LineCount + r1LineAdvance > R1_MAX_LINES) {
            // PERFORM 6110-Write-R1-Page-Header
            writeR1PageHeader();
        }

        // IF WS-Favin-Okay
        if (!wsFavinEof) {
            // PERFORM 6120-Write-R1-Detail
            writeR1Detail();
        } else {
            // PERFORM 6130-Write-R1-Footer
            writeR1Footer();
        }
    }

    /**
     * COBOL: 6101-Setup-R1.
     * Obtém a data atual para o cabeçalho do relatório.
     */
    private void setupR1() {
        // MOVE FUNCTION CURRENT-DATE TO CURRENT-DATE-AND-TIME
        LocalDate today = LocalDate.now();
        // MOVE CDT-Year TO R1-HDR-YY
        r1HdrYy = today.getYear();
        // MOVE CDT-Month TO R1-HDR-MM
        r1HdrMm = today.getMonthValue();
        // MOVE CDT-Day TO R1-HDR-DD
        r1HdrDd = today.getDayOfMonth();
    }

    /**
     * COBOL: 6110-Write-R1-Page-Header.
     * Escreve o cabeçalho da página no relatório.
     */
    private void writeR1PageHeader() throws IOException {
        // ADD +1 TO R1-Page-Count
        r1PageCount++;

        // WRITE Print-Line FROM R1-Page-Header AFTER ADVANCING PAGE
        if (r1PageCount > 1) {
            favReportWriter.write("\f"); // Form feed para nova página
        }
        String pageHeader = String.format("Date: %04d-%02d-%02d%20s%s",
            r1HdrYy, r1HdrMm, r1HdrDd, "", "Favorite Artists Report");
        favReportWriter.write(padRight(pageHeader, 132));
        favReportWriter.newLine();

        // WRITE Print-Line FROM R1-Column-Header1 AFTER ADVANCING 2
        writeLines(1); // Avançar 2 = 1 linha em branco
        String colHeader1 = "Artist" + " ".repeat(27) +
                            "   " + "Number of" + "  " + "Musical" + "     " + "CD" + "    " +
                            "SHIP" + "   " + "Tax" + "   " + "Total" + "   ";
        favReportWriter.write(padRight(colHeader1, 132));
        favReportWriter.newLine();

        // WRITE Print-Line FROM R1-Column-Header2 AFTER ADVANCING 1
        String colHeader2 = "Name" + " ".repeat(28) +
                            "   " + "Musicians" + "  " + "Genre" + "      " + "Cost" + "    " +
                            "Cost" + " ".repeat(14) + "Cost" + "   ";
        favReportWriter.write(padRight(colHeader2, 132));
        favReportWriter.newLine();

        // WRITE Print-Line FROM R1-Column-Header3 AFTER ADVANCING 1
        String colHeader3 = "=".repeat(30) + "   " + "=".repeat(9) + "   " + "=".repeat(9) + "   " +
                            "=".repeat(8) + "  " + "=".repeat(8) + "  " + "=".repeat(9) + "  " +
                            "=".repeat(10);
        favReportWriter.write(padRight(colHeader3, 132));
        favReportWriter.newLine();

        // MOVE 5 TO R1-Line-Count (1 cabeçalho + 1 em branco + 3 colunas)
        r1LineCount = 5;
    }

    /**
     * COBOL: 6120-Write-R1-Detail.
     * Formata e escreve uma linha de detalhe no relatório.
     */
    private void writeR1Detail() throws IOException {
        // Formata a linha de detalhe
        String detailLine = String.format("%-30s      %2d       %-10s  %8s  %8s   %8s   %10s",
            r1GroupName,
            r1NoOfMusicians,
            r1MusicalGenre.substring(0, Math.min(r1MusicalGenre.length(), 10)), // Trunca para 10
            formatCurrency(r1CdCost),
            formatCurrency(r1ShippingCost),
            formatCurrency(r1Tax),
            formatCurrency(r1TotalCost)
        );

        // WRITE Print-Line AFTER ADVANCING R1-Line-Advance LINES
        writeLines(r1LineAdvance - 1);
        favReportWriter.write(padRight(detailLine, 132));
        favReportWriter.newLine();

        // ADD R1-Line-Advance TO R1-Line-Count
        r1LineCount += r1LineAdvance;
    }

    /**
     * COBOL: 6130-Write-R1-Footer.
     * Formata e escreve a linha de rodapé no relatório.
     */
    private void writeR1Footer() throws IOException {
        // Formata a linha de rodapé
        String footerLine = String.format("Number of Artists in this Report:  %3d", wsFiRecordCnt);

        // WRITE Print-Line AFTER ADVANCING R1-Line-Advance LINES
        writeLines(r1LineAdvance - 1);
        favReportWriter.write(padRight(footerLine, 132));
        favReportWriter.newLine();
    }

    // --- Métodos Auxiliares ---

    /**
     * Converte uma string numérica com ponto decimal implícito em um BigDecimal.
     * @param value A string numérica (ex: "12345" para 123.45).
     * @param scale O número de casas decimais.
     * @return O BigDecimal correspondente.
     */
    private BigDecimal parseDecimal(String value, int scale) {
        return new BigDecimal(value).movePointLeft(scale);
    }

    /**
     * Formata um valor BigDecimal como moeda.
     * @param value O valor a ser formatado.
     * @return A string formatada.
     */
    private String formatCurrency(BigDecimal value) {
        return CURRENCY_FORMAT.format(value);
    }

    /**
     * Escreve um número especificado de linhas em branco no arquivo de saída.
     * @param count O número de linhas em branco a escrever.
     */
    private void writeLines(int count) throws IOException {
        for (int i = 0; i < count; i++) {
            favReportWriter.newLine();
        }
    }

    /**
     * Preenche uma string com espaços à direita até atingir um comprimento específico.
     * @param s A string original.
     * @param length O comprimento desejado.
     * @return A string preenchida.
     */
    private String padRight(String s, int length) {
        return String.format("%-" + length + "s", s);
    }
}