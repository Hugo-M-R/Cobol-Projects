package com.converted.cobol.mainframe.zos.normal;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Serviço de aplicação principal que orquestra a conversão do programa COBOL BDS1002.
 * Este serviço coordena a leitura do arquivo de censo, o processamento dos dados
 * para encontrar o sobrenome mais popular por condado e a geração do relatório final.
 * <p>
 * Mapeia o parágrafo `0000-Mainline` do COBOL.
 */
public class Bds1002ApplicationService {

    // Nomes de arquivos hardcoded para simular a cláusula ASSIGN TO do COBOL.
    // Em uma aplicação real, seriam configuráveis.
    private static final String CENSUS_FILE_PATH = "CENSFILE.DAT";
    private static final String REPORT_FILE_PATH = "RPTFILE.TXT";

    private final CensusFileReader censusFileReader;
    private final SurnameReportWriter surnameReportWriter;
    private final PopularSurnameService popularSurnameService;

    /**
     * Construtor que inicializa os serviços e handlers necessários.
     */
    public Bds1002ApplicationService() {
        this.censusFileReader = new CensusFileReader(Paths.get(CENSUS_FILE_PATH));
        this.surnameReportWriter = new SurnameReportWriter(Paths.get(REPORT_FILE_PATH));
        this.popularSurnameService = new PopularSurnameService();
    }

    /**
     * Ponto de entrada para a execução da lógica de negócio.
     * Orquestra o fluxo: ler, processar e escrever.
     */
    public void run() {
        try {
            // 1000-BOJ: Inicialização e leitura
            List<CensusRecord> records = censusFileReader.readAllRecords();

            // 2000-Process: Processamento da lógica de negócio
            List<CountySurnameSummary> summaries = popularSurnameService.findMostPopularSurnames(records);

            // 1000-BOJ & 3000-EOJ: Geração do relatório
            surnameReportWriter.open();
            surnameReportWriter.writeHeader();
            summaries.forEach(surnameReportWriter::writeCountySummaryLine);
            surnameReportWriter.writeFooter();

        } catch (IOException e) {
            System.err.println("Erro durante o processamento dos arquivos: " + e.getMessage());
            // Em uma aplicação real, um tratamento de erro mais robusto seria implementado.
        } finally {
            // 3000-EOJ: Fechamento dos arquivos
            surnameReportWriter.close();
        }
        System.out.println("Processamento concluído. Relatório gerado em: " + REPORT_FILE_PATH);
    }

    /**
     * Método principal da aplicação. Apenas instancia e executa o serviço de aplicação.
     * @param args Argumentos da linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        // Simula a criação de um arquivo de entrada para o exemplo funcionar.
        createSampleInputFile();
        new Bds1002ApplicationService().run();
    }

    private static void createSampleInputFile() {
        List<String> lines = List.of(
            "00000001Smith     Adams     ",
            "00000002Smith     Adams     ",
            "00000003Jones     Adams     ",
            "00000004Williams  Adams     ",
            "00000005Williams  Adams     ",
            "00000006Williams  Adams     ",
            "00000007Miller    Baker     ",
            "00000008Miller    Baker     ",
            "00000009Davis     Baker     ",
            "00000010Garcia    Clark     ",
            "00000011Rodriguez Clark     ",
            "00000012Rodriguez Clark     ",
            "00000013Wilson    Clark     ",
            "00000014Wilson    Clark     ",
            "00000015Wilson    Clark     "
        );
        try {
            Files.write(Paths.get(CENSUS_FILE_PATH), lines);
        } catch (IOException e) {
            System.err.println("Falha ao criar arquivo de entrada de exemplo: " + e.getMessage());
        }
    }
}

/**
 * Serviço de domínio responsável pela lógica de negócio principal: a análise de
 * quebra de controle para encontrar o sobrenome mais popular em cada condado.
 * <p>
 * Encapsula a lógica dos parágrafos `2000-Process` e `2100-FindMostPopularSurname`.
 */
class PopularSurnameService {

    /**
     * Processa uma lista de registros do censo para gerar um sumário por condado.
     * A lógica implementa o algoritmo de quebra de controle do COBOL original.
     *
     * @param records Uma lista de {@link CensusRecord}, pré-ordenada por condado e depois por sobrenome.
     * @return Uma lista de {@link CountySurnameSummary} com os resultados.
     */
    public List<CountySurnameSummary> findMostPopularSurnames(List<CensusRecord> records) {
        if (records == null || records.isEmpty()) {
            return Collections.emptyList();
        }

        List<CountySurnameSummary> summaries = new ArrayList<>();

        // Variáveis de estado que simulam a WORKING-STORAGE para a lógica de quebra de controle.
        String prevCountyName = records.get(0).countyName();
        String prevSurname = records.get(0).surname();
        String mostPopularSurname = "";
        int mostPopularCount = 0;
        int currentSurnameCount = 0;

        for (CensusRecord currentRecord : records) {
            // Quebra de controle principal: mudança de condado (CountyName)
            if (!currentRecord.countyName().equals(prevCountyName)) {
                // Finaliza o processamento do sobrenome anterior antes de fechar o condado.
                if (currentSurnameCount > mostPopularCount) {
                    mostPopularSurname = prevSurname;
                    mostPopularCount = currentSurnameCount;
                }
                // Adiciona o sumário do condado processado à lista de resultados.
                summaries.add(new CountySurnameSummary(prevCountyName, mostPopularSurname, mostPopularCount));

                // Reinicia as variáveis de estado para o novo condado.
                prevCountyName = currentRecord.countyName();
                prevSurname = currentRecord.surname();
                mostPopularSurname = "";
                mostPopularCount = 0;
                currentSurnameCount = 1; // Começa a contagem para o primeiro sobrenome do novo condado.
                continue;
            }

            // Quebra de controle secundária: mudança de sobrenome (Surname)
            if (!currentRecord.surname().equals(prevSurname)) {
                // Compara a contagem do sobrenome recém-terminado com o mais popular até agora.
                if (currentSurnameCount > mostPopularCount) {
                    mostPopularSurname = prevSurname;
                    mostPopularCount = currentSurnameCount;
                }
                // Reinicia a contagem para o novo sobrenome.
                prevSurname = currentRecord.surname();
                currentSurnameCount = 1;
                continue;
            }

            // Nenhum quebra de controle: mesmo condado e mesmo sobrenome.
            currentSurnameCount++;
        }

        // Processamento final após o loop (equivalente ao AT END do COBOL).
        // Garante que o último grupo de sobrenomes e o último condado sejam processados.
        if (currentSurnameCount > mostPopularCount) {
            mostPopularSurname = prevSurname;
            mostPopularCount = currentSurnameCount;
        }
        summaries.add(new CountySurnameSummary(prevCountyName, mostPopularSurname, mostPopularCount));

        return summaries;
    }
}

/**
 * Value Object que representa um único registro do arquivo de censo.
 * É imutável e serve como um Data Transfer Object (DTO) entre as camadas.
 * <p>
 * Mapeia a estrutura `01 CensusRec` da `FILE SECTION`.
 *
 * @param censusNum  Número do censo (PIC 9(8)).
 * @param surname    Sobrenome (PIC X(20)).
 * @param countyName Nome do condado (PIC X(9)).
 */
record CensusRecord(long censusNum, String surname, String countyName) {
    /**
     * Construtor de fábrica para criar um CensusRecord a partir de uma linha de texto.
     * @param line A linha do arquivo de entrada.
     * @return Uma nova instância de CensusRecord.
     * @throws IllegalArgumentException se a linha for muito curta.
     */
    public static CensusRecord fromString(String line) {
        if (line.length() < 37) {
            throw new IllegalArgumentException("Linha do arquivo de censo inválida: " + line);
        }
        long num = Long.parseLong(line.substring(0, 8).trim());
        String sName = line.substring(8, 28).trim();
        String cName = line.substring(28, 37).trim();
        return new CensusRecord(num, sName, cName);
    }
}

/**
 * Value Object que representa o resultado do processamento para um único condado.
 * Contém os dados necessários para gerar uma linha no relatório de saída.
 *
 * @param countyName         Nome do condado.
 * @param mostPopularSurname O sobrenome mais comum nesse condado.
 * @param count              O número de ocorrências do sobrenome mais comum.
 */
record CountySurnameSummary(String countyName, String mostPopularSurname, int count) {}

/**
 * Classe de infraestrutura responsável por ler e analisar o arquivo de censo.
 * Abstrai os detalhes de I/O de arquivo da lógica de negócio.
 * <p>
 * Mapeia as operações `OPEN INPUT`, `READ` e `CLOSE` para `CensusFile`.
 */
class CensusFileReader {
    private final Path filePath;

    public CensusFileReader(Path filePath) {
        this.filePath = Objects.requireNonNull(filePath);
    }

    /**
     * Lê todos os registros do arquivo de censo e os converte em uma lista de objetos.
     * @return Uma lista de {@link CensusRecord}.
     * @throws IOException se ocorrer um erro de I/O.
     */
    public List<CensusRecord> readAllRecords() throws IOException {
        List<CensusRecord> records = new ArrayList<>();
        if (!Files.exists(filePath)) {
            System.err.println("Arquivo de entrada não encontrado: " + filePath);
            return records; // Retorna lista vazia, simulando arquivo vazio.
        }
        try (BufferedReader reader = Files.newBufferedReader(filePath)) {
            String line;
            while ((line = reader.readLine()) != null) {
                records.add(CensusRecord.fromString(line));
            }
        }
        return records;
    }
}

/**
 * Classe de infraestrutura responsável por gerar e escrever o relatório de sobrenomes.
 * Isola toda a lógica de formatação e escrita de arquivos.
 * <p>
 * Mapeia as operações `OPEN OUTPUT`, `WRITE` e `CLOSE` para `SurnameReport`.
 */
class SurnameReportWriter {
    private final Path filePath;
    private BufferedWriter writer;

    // Formatos que simulam as cláusulas PIC do COBOL.
    private static final String REPORT_HEADING = "             Popular Surname Report";
    private static final String SUBJECT_HEADING = "CountyName  Surname                  Count";
    private static final String REPORT_FOOTER = "************* end of report ***************";
    private static final DecimalFormat COUNT_FORMAT = new DecimalFormat("#,##0");

    public SurnameReportWriter(Path filePath) {
        this.filePath = Objects.requireNonNull(filePath);
    }

    /**
     * Abre o arquivo de relatório para escrita. Deve ser chamado antes de qualquer operação de escrita.
     * @throws IOException se ocorrer um erro ao abrir o arquivo.
     */
    public void open() throws IOException {
        this.writer = Files.newBufferedWriter(filePath);
    }

    /**
     * Escreve o cabeçalho do relatório.
     * <p>
     * Mapeia `WRITE PrintLine FROM ReportHeading` e `WRITE PrintLine FROM SubjectHeading`.
     */
    public void writeHeader() {
        writeLine(REPORT_HEADING);
        writeLine(SUBJECT_HEADING);
    }

    /**
     * Formata e escreve uma linha de sumário para um condado.
     * <p>
     * Mapeia `WRITE PrintLine FROM CountySurnameLine`.
     * @param summary O sumário do condado a ser escrito.
     */
    public void writeCountySummaryLine(CountySurnameSummary summary) {
        // Formata a contagem para corresponder a `PIC BBBZZZ,ZZ9` (9 caracteres de largura, alinhado à direita).
        String formattedCount = String.format("%9s", COUNT_FORMAT.format(summary.count()));

        // Formata a linha inteira para corresponder a `CountySurnameLine`.
        String line = String.format("%-9s   %-20s%s",
            summary.countyName(),
            summary.mostPopularSurname(),
            formattedCount
        );
        writeLine(line);
    }

    /**
     * Escreve o rodapé do relatório.
     * <p>
     * Mapeia `WRITE PrintLine FROM ReportFooter`.
     */
    public void writeFooter() {
        writeLine(""); // Linha em branco antes do rodapé
        writeLine(REPORT_FOOTER);
    }

    /**
     * Fecha o arquivo de relatório, garantindo que todos os dados sejam gravados.
     */
    public void close() {
        if (writer != null) {
            try {
                writer.close();
            } catch (IOException e) {
                System.err.println("Erro ao fechar o arquivo de relatório: " + e.getMessage());
            }
        }
    }

    /**
     * Método auxiliar para escrever uma linha no arquivo e tratar exceções.
     * @param line A linha a ser escrita.
     */
    private void writeLine(String line) {
        try {
            writer.write(line);
            writer.newLine();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /**
     * Exceção não verificada para simplificar o tratamento de erros dentro de lambdas.
     */
    private static class UncheckedIOException extends RuntimeException {
        UncheckedIOException(IOException cause) {
            super(cause);
        }
    }
}