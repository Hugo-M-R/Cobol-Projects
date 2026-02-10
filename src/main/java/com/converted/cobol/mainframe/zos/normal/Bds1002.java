// TODO: O método main aparenta conter lógica de negócio ou não delegar claramente para o serviço de aplicação (Bds1002ApplicationService). Considere mover regras para serviços de aplicação/domínio e manter main como apenas bootstrap.
package com.converted.cobol.mainframe.zos.normal;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

// =====================================================================================
// 1. APPLICATION SERVICE (The Orchestrator)
// Corresponds to: 0000-Mainline
// =====================================================================================

/**
 * Serviço de aplicação principal para o programa COBOL BDS1002.
 * Orquestra a leitura do arquivo de censo, o processamento dos dados para encontrar
 * o sobrenome mais popular por condado e a geração do relatório final.
 * Este é o ponto de entrada da aplicação.
 */
public class Bds1002ApplicationService {

    // File paths corresponding to the COBOL DD names.
    // In a real application, these would come from a configuration file.
    private static final Path CENSUS_FILE_PATH = Paths.get("census.dat");
    private static final Path REPORT_FILE_PATH = Paths.get("surname_report.rpt");

    private final CensusFileReader censusFileReader;
    private final PopularSurnameService popularSurnameService;
    private final SurnameReportWriter surnameReportWriter;

    /**
     * Constrói o serviço de aplicação, inicializando suas dependências.
     */
    public Bds1002ApplicationService() {
        this.censusFileReader = new CensusFileReader(CENSUS_FILE_PATH);
        this.popularSurnameService = new PopularSurnameService();
        this.surnameReportWriter = new SurnameReportWriter(REPORT_FILE_PATH);
    }

    /**
     * Ponto de entrada principal da aplicação Java.
     * Apenas instancia e executa o serviço de aplicação.
     *
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        System.out.println("Iniciando a conversão do processo BDS1002...");
        try {
            new Bds1002ApplicationService().run();
            System.out.println("Processo concluído com sucesso.");
            System.out.println("Arquivo de entrada: " + CENSUS_FILE_PATH.toAbsolutePath());
            System.out.println("Relatório de saída: " + REPORT_FILE_PATH.toAbsolutePath());
        } catch (IOException e) {
            System.err.println("Ocorreu um erro durante a execução: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Executa o fluxo de negócio principal, orquestrando as etapas.
     * Corresponde à sequência de PERFORM em 0000-Mainline.
     *
     * @throws IOException se ocorrer um erro de I/O durante a leitura ou escrita.
     */
    public void run() throws IOException {
        // 1. Carregar dados (parte de 1000-BOJ e 5000-Read-Census-File)
        List<CensusRecord> records = censusFileReader.readAllRecords();

        // 2. Processar regras de negócio (2000-Process e 2100-FindMostPopularSurname)
        List<CountySurnameSummary> summaries = popularSurnameService.generateSummaries(records);

        // 3. Gerar relatório (parte de 1000-BOJ, 2000-Process e 3000-EOJ)
        surnameReportWriter.writeReport(summaries);
    }
}

// =====================================================================================
// 2. DOMAIN SERVICES (Business Logic)
// Corresponds to: 2000-Process, 2100-FindMostPopularSurname
// =====================================================================================

/**
 * Serviço de domínio responsável pela lógica de negócio principal:
 * encontrar o sobrenome mais popular em cada condado.
 * Esta classe implementa a lógica de "control break" do programa COBOL.
 */
class PopularSurnameService {

    /**
     * Processa uma lista de registros do censo e gera um sumário para cada condado.
     * A lista de entrada DEVE estar pré-ordenada por condado e, em seguida, por sobrenome.
     *
     * @param records A lista de registros do censo, ordenada.
     * @return Uma lista de sumários, um para cada condado.
     */
    public List<CountySurnameSummary> generateSummaries(List<CensusRecord> records) {
        List<CountySurnameSummary> results = new ArrayList<>();
        if (records == null || records.isEmpty()) {
            return results;
        }

        Iterator<CensusRecord> iterator = records.iterator();
        CensusRecord currentRecord = iterator.next(); // Prime a leitura

        // Corresponds to the outer loop in 2000-Process
        while (currentRecord != null) {
            // --- Início de um novo grupo de condado (Control Break no CountyName) ---
            String currentCounty = currentRecord.countyName();
            String mostPopularSurnameInCounty = "";
            int mostPopularCountInCounty = 0;

            // Processa todos os registros para o condado atual
            // Corresponds to the inner PERFORM UNTIL in 2000-Process
            while (currentRecord != null && currentRecord.countyName().equals(currentCounty)) {
                // --- Início de um novo grupo de sobrenome (Control Break no Surname) ---
                String currentSurname = currentRecord.surname();
                int currentSurnameCount = 0;

                // Conta todos os registros para este sobrenome neste condado
                // Corresponds to the VARYING loop in 2100-FindMostPopularSurname
                while (currentRecord != null &&
                       currentRecord.countyName().equals(currentCounty) &&
                       currentRecord.surname().equals(currentSurname)) {
                    currentSurnameCount++;
                    currentRecord = iterator.hasNext() ? iterator.next() : null;
                }

                // Fim do grupo de sobrenome. Verifica se é o mais popular até agora.
                // Corresponds to the IF statement in 2100-FindMostPopularSurname
                if (currentSurnameCount > mostPopularCountInCounty) {
                    mostPopularCountInCounty = currentSurnameCount;
                    mostPopularSurnameInCounty = currentSurname;
                }
            }

            // Fim do grupo de condado. Adiciona o sumário final à lista de resultados.
            results.add(new CountySurnameSummary(currentCounty, mostPopularSurnameInCounty, mostPopularCountInCounty));
        }

        return results;
    }
}

// =====================================================================================
// 3. DOMAIN MODEL (Value Objects)
// Corresponds to: FD CensusFile, 01 CountySurnameLine
// =====================================================================================

/**
 * Value Object que representa um único registro do arquivo de censo.
 * É imutável e sua identidade é definida por seus valores.
 *
 * @param censusNum  Número do censo (PIC 9(8)).
 * @param surname    Sobrenome (PIC X(20)).
 * @param countyName Nome do condado (PIC X(9)).
 */
record CensusRecord(long censusNum, String surname, String countyName) {
}

/**
 * Value Object que representa o resultado do processamento para um único condado.
 * Contém os dados necessários para gerar uma linha no relatório.
 *
 * @param countyName         Nome do condado.
 * @param mostPopularSurname O sobrenome mais comum neste condado.
 * @param count              O número de ocorrências do sobrenome mais comum.
 */
record CountySurnameSummary(String countyName, String mostPopularSurname, int count) {
}

// =====================================================================================
// 4. INFRASTRUCTURE (File I/O)
// Corresponds to: FILE-CONTROL, FILE SECTION, OPEN, READ, WRITE, CLOSE
// =====================================================================================

/**
 * Classe de infraestrutura responsável por ler e parsear o arquivo de censo.
 * Isola a lógica de acesso a arquivos da lógica de negócio.
 * Corresponde a: SELECT CensusFile, FD CensusFile, OPEN INPUT, READ, CLOSE.
 */
class CensusFileReader {

    private final Path filePath;

    public CensusFileReader(Path filePath) {
        this.filePath = Objects.requireNonNull(filePath);
    }

    /**
     * Lê todos os registros do arquivo de censo e os converte em uma lista de objetos.
     *
     * @return Uma lista de {@link CensusRecord}.
     * @throws IOException se o arquivo não for encontrado ou não puder ser lido.
     */
    public List<CensusRecord> readAllRecords() throws IOException {
        List<CensusRecord> records = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(filePath)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.length() >= 37) { // Garante que a linha tem o tamanho esperado
                    records.add(parseRecord(line));
                }
            }
        }
        return records;
    }

    /**
     * Converte uma linha de texto em um objeto CensusRecord.
     * A lógica de substring é baseada nos PICs do COBOL.
     * 02 CensusNum    PIC 9(8).      -> pos 0, len 8
     * 02 Surname      PIC X(20).     -> pos 8, len 20
     * 02 CountyName   PIC X(9).      -> pos 28, len 9
     *
     * @param line A linha do arquivo.
     * @return O objeto {@link CensusRecord} parseado.
     */
    private CensusRecord parseRecord(String line) {
        long censusNum = Long.parseLong(line.substring(0, 8).trim());
        String surname = line.substring(8, 28).trim();
        String countyName = line.substring(28, 37).trim();
        return new CensusRecord(censusNum, surname, countyName);
    }
}

/**
 * Classe de infraestrutura responsável por escrever o relatório de sobrenomes.
 * Isola a lógica de formatação e escrita de arquivos da lógica de negócio.
 * Corresponde a: SELECT SurnameReport, FD SurnameReport, WORKING-STORAGE (layouts), WRITE, CLOSE.
 */
class SurnameReportWriter {

    private final Path filePath;

    // Corresponds to WORKING-STORAGE report layouts
    private static final String REPORT_HEADING = "             Popular Surname Report";
    private static final String SUBJECT_HEADING = "CountyName  Surname                  Count";
    private static final String REPORT_FOOTER = "************* end of report ***************";

    // Formatter for the count, mimicking PIC BBBZZZ,ZZ9
    private static final DecimalFormat COUNT_FORMATTER = new DecimalFormat("###,##0");

    public SurnameReportWriter(Path filePath) {
        this.filePath = Objects.requireNonNull(filePath);
    }

    /**
     * Escreve o relatório completo com base na lista de sumários.
     * Corresponde a: 1000-BOJ (escrita de headers), 2000-Process (escrita de linhas), 3000-EOJ.
     *
     * @param summaries A lista de {@link CountySurnameSummary} a ser escrita.
     * @throws IOException se ocorrer um erro ao escrever no arquivo.
     */
    public void writeReport(List<CountySurnameSummary> summaries) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(filePath)) {
            // Corresponds to WRITE FROM ReportHeading in 1000-BOJ
            writer.write(REPORT_HEADING);
            writer.newLine();

            // Corresponds to WRITE FROM SubjectHeading in 1000-BOJ
            writer.write(SUBJECT_HEADING);
            writer.newLine();

            // Corresponds to WRITE FROM CountySurnameLine in 2000-Process
            for (CountySurnameSummary summary : summaries) {
                writer.write(formatDetailLine(summary));
                writer.newLine();
            }

            // Corresponds to WRITE FROM ReportFooter in 3000-EOJ
            writer.newLine(); // AFTER ADVANCING 2 LINES (1 from previous newLine, 1 here)
            writer.write(REPORT_FOOTER);
            writer.newLine();
        }
    }

    /**
     * Formata uma única linha de detalhe do relatório.
     * Corresponde à estrutura de 01 CountySurnameLine.
     *
     * @param summary O sumário do condado a ser formatado.
     * @return A string da linha formatada.
     */
    private String formatDetailLine(CountySurnameSummary summary) {
        // PrnCountyName PIC X(9)
        String county = String.format("%-9s", summary.countyName());
        // FILLER PIC X(3)
        String spacer = "   ";
        // PrnSurname PIC X(20)
        String surname = String.format("%-20s", summary.mostPopularSurname());
        // PrnCount PIC BBBZZZ,ZZ9 (9 chars total)
        String count = String.format("%9s", COUNT_FORMATTER.format(summary.count()));

        return county + spacer + surname + count;
    }
}