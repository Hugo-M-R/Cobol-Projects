package com.converted.cobol.mainframe.zos.ecbap;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

/**
 * Serviço de aplicação principal para o programa COBOL FAVRPT.
 * Orquestra a leitura de dados de artistas, o processamento e a geração de um relatório formatado.
 * Corresponde ao parágrafo 0000-Mainline do COBOL.
 */
public class FavrptApplicationService {

    private final String inputFile;
    private final String outputFile;

    /**
     * Construtor do serviço de aplicação.
     * @param inputFile O caminho para o arquivo de entrada de dados dos artistas.
     * @param outputFile O caminho para o arquivo de relatório de saída.
     */
    public FavrptApplicationService(String inputFile, String outputFile) {
        // Em um sistema real, esses nomes de arquivo viriam de configuração.
        // Assumindo nomes padrão baseados nos nomes DD do COBOL (DA-S-FAVIN, DA-S-FAVOUT).
        this.inputFile = inputFile;
        this.outputFile = outputFile;
    }

    /**
     * Ponto de entrada principal da aplicação.
     * Instancia o serviço de aplicação e executa o processo.
     * @param args Argumentos da linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        // O método main apenas instancia e executa o serviço de aplicação,
        // mantendo a lógica de negócio fora do ponto de entrada estático.
        FavrptApplicationService app = new FavrptApplicationService("favin.dat", "fav-report.rpt");
        app.run();
    }

    /**
     * Executa o fluxo principal do programa: inicializa, processa os dados em lote e finaliza.
     * Corresponde à sequência de PERFORM em 0000-Mainline.
     */
    public void run() {
        long artistCount = 0; // Corresponde a WS-FI-Record-Cnt

        // O bloco try-with-resources gerencia a abertura e o fechamento dos arquivos,
        // correspondendo a OPEN e CLOSE no COBOL.
        try (ArtistFileReader reader = new ArtistFileReader(inputFile);
             FavoriteArtistReportService reportService = new FavoriteArtistReportService(outputFile)) {

            // 1. Inicialização (corresponde a 1000-Begin-Job)
            reportService.writePageHeader();

            // 2. Processamento em lote (corresponde a 2000-Process)
            Optional<Artist> artistOpt;
            while ((artistOpt = reader.readNextArtist()).isPresent()) {
                artistCount++; // Lógica de 5100-Read-FAVIN: ADD 1 TO WS-FI-Record-Cnt
                Artist artist = artistOpt.get();

                // Processa e escreve um registro (corresponde a 2010-Move-Favin-Values)
                reportService.writeArtistDetail(artist);
            }

            // 3. Finalização (corresponde a 3000-End-Job)
            reportService.writeReportFooter(artistCount);

        } catch (IOException e) {
            System.err.println("Erro de I/O durante a execução do relatório: " + e.getMessage());
            e.printStackTrace();
        }
    }
}

/**
 * Entidade de domínio que representa um artista musical.
 * Mapeia a estrutura do registro FAV-RECORD na FILE SECTION.
 */
class Artist {
    private final String groupName;
    private final int numberOfMusicians;
    private final String musicalGenre;
    private final ArtistCosts costs;
    private final boolean isStillTogether;

    public Artist(String groupName, int numberOfMusicians, String musicalGenre, ArtistCosts costs, boolean isStillTogether) {
        this.groupName = groupName;
        this.numberOfMusicians = numberOfMusicians;
        this.musicalGenre = musicalGenre;
        this.costs = costs;
        this.isStillTogether = isStillTogether;
    }

    public String getGroupName() {
        return groupName;
    }

    public int getNumberOfMusicians() {
        return numberOfMusicians;
    }

    public String getMusicalGenre() {
        return musicalGenre;
    }

    public ArtistCosts getCosts() {
        return costs;
    }

    public boolean isStillTogether() {
        return isStillTogether;
    }
}

/**
 * Value Object que representa os custos associados a um artista.
 * Usar um 'record' Java 21 garante imutabilidade e concisão.
 * Mapeia o grupo de dados FI-Costs.
 */
record ArtistCosts(BigDecimal cdCost, BigDecimal shippingCost, BigDecimal tax) {
    /**
     * Calcula o custo total somando os custos individuais.
     * Corresponde à lógica: COMPUTE R1-Total-Cost = FI-CD-Cost + FI-Shipping-Cost + FI-Tax.
     * @return O custo total como um BigDecimal.
     */
    public BigDecimal getTotalCost() {
        return cdCost.add(shippingCost).add(tax);
    }
}

/**
 * Classe de infraestrutura responsável por ler e parsear o arquivo de entrada de artistas.
 * Encapsula a lógica de I/O e o parsing de formato fixo do arquivo FAVIN.
 * Corresponde à FD FAVIN e ao parágrafo 5100-Read-FAVIN.
 */
class ArtistFileReader implements AutoCloseable {
    private final BufferedReader reader;

    public ArtistFileReader(String filePath) throws IOException {
        this.reader = new BufferedReader(new FileReader(filePath));
    }

    /**
     * Lê a próxima linha do arquivo e a converte em um objeto Artist.
     * Corresponde a: READ FAVIN AT END...
     * @return Um Optional contendo o Artist se a leitura for bem-sucedida, ou um Optional vazio no final do arquivo.
     * @throws IOException Se ocorrer um erro de I/O.
     */
    public Optional<Artist> readNextArtist() throws IOException {
        String line = reader.readLine();
        if (line == null) {
            return Optional.empty(); // Condição AT END (WS-Favin-EOF)
        }
        return Optional.of(parseRecord(line));
    }

    /**
     * Converte uma linha de texto de formato fixo em um objeto Artist.
     * @param line A linha lida do arquivo.
     * @return Um objeto Artist populado.
     */
    private Artist parseRecord(String line) {
        // Garante que a linha tenha o comprimento esperado para evitar exceções
        String paddedLine = String.format("%-58s", line);

        String groupName = paddedLine.substring(0, 30).trim();
        int numberOfMusicians = Integer.parseInt(paddedLine.substring(30, 32));
        String musicalGenre = paddedLine.substring(32, 44).trim();

        // Converte valores monetários COBOL (com V implícito) para BigDecimal
        BigDecimal cdCost = parseCobolDecimal(paddedLine.substring(44, 49), 2);
        BigDecimal shippingCost = parseCobolDecimal(paddedLine.substring(49, 53), 2);
        BigDecimal tax = parseCobolDecimal(paddedLine.substring(53, 57), 2);
        ArtistCosts costs = new ArtistCosts(cdCost, shippingCost, tax);

        boolean isStillTogether = "Y".equalsIgnoreCase(paddedLine.substring(57, 58));

        return new Artist(groupName, numberOfMusicians, musicalGenre, costs, isStillTogether);
    }

    /**
     * Helper para converter uma string numérica COBOL com ponto decimal implícito.
     * @param value A string numérica (ex: "12345" para 123.45).
     * @param scale O número de casas decimais.
     * @return O valor como BigDecimal.
     */
    private BigDecimal parseCobolDecimal(String value, int scale) {
        return new BigDecimal(value).setScale(scale, RoundingMode.UNNECESSARY);
    }

    @Override
    public void close() throws IOException {
        if (reader != null) {
            reader.close();
        }
    }
}

/**
 * Serviço de domínio responsável pela geração do relatório formatado.
 * Encapsula toda a lógica de formatação, paginação, cabeçalhos e rodapés.
 * Corresponde à FD FAV-Report e aos parágrafos 6xxx.
 */
class FavoriteArtistReportService implements AutoCloseable {
    private static final int MAX_LINES_PER_PAGE = 60; // R1-Max-Lines

    private final PrintWriter writer;
    private int lineCount = 0; // R1-Line-Count
    private int pageCount = 0; // R1-Page-Count

    private final DecimalFormat costFormat = new DecimalFormat("'$',##0.00");
    private final DecimalFormat totalCostFormat = new DecimalFormat("'$$',##0.00");

    public FavoriteArtistReportService(String filePath) throws IOException {
        this.writer = new PrintWriter(new FileWriter(filePath));
    }

    /**
     * Escreve o cabeçalho completo da página, incluindo data e títulos de coluna.
     * Corresponde aos parágrafos 6101-Setup-R1 e 6110-Write-R1-Page-Header.
     */
    public void writePageHeader() {
        pageCount++;

        if (pageCount > 1) {
            writer.print("\f"); // Form feed para nova página, exceto na primeira
        }

        // R1-Page-Header
        LocalDate today = LocalDate.now();
        String header = String.format("Date: %-10s%20s%s",
            today.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")),
            "",
            "Favorite Artists Report");
        writer.println(header);

        // R1-Column-Headers
        writer.println(); // AFTER ADVANCING 2
        writer.println("Artist                         Number of  Musical       CD Cost   Ship Cost  Tax Cost   Total Cost");
        writer.println("Name                           Musicians  Genre                                                  ");
        writer.println("==============================   =========  ============  =========  =========  =========  ==========");

        lineCount = 5; // MOVE 5 TO R1-Line-Count
    }

    /**
     * Formata e escreve uma linha de detalhe para um artista, gerenciando a paginação.
     * Corresponde aos parágrafos 6100-Write-R1 e 6120-Write-R1-Detail.
     * @param artist O objeto Artist a ser impresso.
     */
    public void writeArtistDetail(Artist artist) {
        final int lineAdvance = 1;
        if (lineCount + lineAdvance > MAX_LINES_PER_PAGE) {
            writePageHeader();
        }

        ArtistCosts costs = artist.getCosts();
        String genre = artist.getMusicalGenre();
        // Trunca o gênero se for maior que o campo do relatório (X(12) -> X(12))
        String truncatedGenre = genre.length() > 12 ? genre.substring(0, 12) : genre;

        // R1-Detail-Line
        String detailLine = String.format("%-30s   %9d  %-12s  %9s  %9s  %9s  %10s",
            artist.getGroupName(),
            artist.getNumberOfMusicians(),
            truncatedGenre,
            costFormat.format(costs.cdCost()),
            costFormat.format(costs.shippingCost()),
            costFormat.format(costs.tax()),
            totalCostFormat.format(costs.getTotalCost())
        );

        writer.println(detailLine);
        lineCount += lineAdvance;
    }

    /**
     * Escreve o rodapé do relatório com o total de artistas.
     * Corresponde ao parágrafo 6130-Write-R1-Footer.
     * @param totalArtists O número total de registros de artistas lidos.
     */
    public void writeReportFooter(long totalArtists) {
        final int lineAdvance = 2; // MOVE 2 TO R1-Line-Advance
        for (int i = 0; i < lineAdvance; i++) {
            writer.println();
        }

        // R1-Footer
        String footerLine = String.format("Number of Artists in this Report:  %3d", totalArtists);
        writer.println(footerLine);
    }

    @Override
    public void close() {
        if (writer != null) {
            writer.flush();
            writer.close();
        }
    }
}