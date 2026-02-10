package com.converted.cobol.mainframe.zos.ecbap;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.Closeable;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Objects;
import java.util.Optional;

// =====================================================================================
// --- Application Layer ---
// =====================================================================================

/**
 * Serviço de aplicação principal que orquestra a conversão do programa COBOL WS182.
 * Responsável pelo fluxo de alto nível: inicialização, processamento em lote e finalização.
 * Corresponde ao parágrafo 0000-Mainline do COBOL.
 */
public class Ws182ApplicationService {

    private static final String INPUT_FILE_PATH = "ACCTREC.dat";
    private static final String OUTPUT_FILE_PATH = "pres-cb1-report.rpt";

    /**
     * Ponto de entrada da aplicação.
     * Apenas instancia e executa o serviço de aplicação, mantendo a lógica de negócio fora do main.
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        new Ws182ApplicationService().run();
    }

    /**
     * Executa o fluxo principal do processo de relatório.
     * Orquestra a leitura de dados, o processamento com quebra de controle e a geração do relatório.
     */
    public void run() {
        // Simula a criação do arquivo de entrada se ele não existir, para demonstração.
        createDummyInputFileIfNotExists();

        // Objetos que mantêm o estado do processamento
        final ReportSummary summary = new ReportSummary();
        StateSubtotal currentStateSubtotal = null;

        // Usando try-with-resources para garantir que os arquivos sejam fechados
        try (PresidentRecordReader reader = new PresidentRecordReader(INPUT_FILE_PATH);
             PresidentReportGenerator reportGenerator = new PresidentReportGenerator(OUTPUT_FILE_PATH)) {

            // Corresponde a 1000-Begin-Job
            reportGenerator.printInitialHeaders();
            Optional<PresidentRecord> recordOpt = reader.readNextRecord();

            if (recordOpt.isEmpty()) {
                System.out.println("Arquivo de entrada está vazio.");
                return;
            }

            // Corresponde a 2000-Process (loop principal)
            while (recordOpt.isPresent()) {
                PresidentRecord record = recordOpt.get();

                // Lógica de Quebra de Controle (Control Break)
                // Se o estado mudou ou é o primeiro registro
                if (currentStateSubtotal == null || !currentStateSubtotal.isForState(record.state())) {
                    // Imprime o subtotal do estado anterior, se houver
                    if (currentStateSubtotal != null) {
                        // Corresponde a 2110-Print-Main-Footer
                        reportGenerator.printStateSubtotal(currentStateSubtotal);
                    }
                    // Inicia um novo grupo para o novo estado
                    // Corresponde a 2120-Setup-CB-Fields
                    currentStateSubtotal = new StateSubtotal(record.state());
                }

                // Processa a linha de detalhe
                // Corresponde a 2900-Detail-Line
                currentStateSubtotal.accumulate(record);
                summary.accumulate(record);
                reportGenerator.printDetailLine(record);

                // Lê o próximo registro
                // Corresponde a 5000-Read-ACCTREC
                recordOpt = reader.readNextRecord();
            }

            // Finalização: imprime o último subtotal e os totais gerais
            // Corresponde a 3000-End-Job
            if (currentStateSubtotal != null) {
                // Imprime o subtotal do último grupo
                reportGenerator.printStateSubtotal(currentStateSubtotal);
            }
            reportGenerator.printGrandTotalFooter(summary);

        } catch (IOException e) {
            System.err.println("** ERRO **: Falha no processamento de arquivos: " + e.getMessage());
            e.printStackTrace();
        }

        // Corresponde a 6140-Display-EOJ-Messages
        System.out.println("*** Programa WS182 - Fim da Execução ***");
    }

    /**
     * Método auxiliar para criar um arquivo de entrada de exemplo.
     * Em um ambiente real, este arquivo seria fornecido externamente.
     */
    private void createDummyInputFileIfNotExists() {
        Path path = Paths.get(INPUT_FILE_PATH);
        if (Files.exists(path)) {
            return;
        }
        System.out.println("Criando arquivo de entrada de exemplo: " + INPUT_FILE_PATH);
        // Dados ordenados por estado (FD-State), que é crucial para a quebra de controle.
        // Formato: YS(4)YE(4)SAL(9)NW(9)LAST(20)FIRST(15)ADDR(25)CITY(20)STATE(20)TEXT(50)FILLER(2)
        String content =
            "1789179700025000000010000000Washington          George              Mount Vernon            Mount Vernon        Virginia            First President of the US                                 \n" +
            "17971801000250000000052500000Adams               John                Peacefield              Quincy              Massachusetts       Second President of the US                                \n" +
            "18011809000250000000215000000Jefferson           Thomas              Monticello              Charlottesville     Virginia            Third President of the US                                 \n" +
            "18091817000250000000100000000Madison             James               Montpelier              Orange              Virginia            Fourth President of the US                                \n" +
            "18171825000250000000075000000Monroe              James               Ash Lawn-Highland       Charlottesville     Virginia            Fifth President of the US                                 \n" +
            "1961196300100000000010000000Kennedy             John F.             Kennedy Compound        Hyannis Port        Massachusetts       Thirty-fifth President                                    \n" +
            "1993200100200000000001300000Clinton             Bill                Clinton House           Little Rock         Arkansas            Forty-second President                                    \n";
        try {
            Files.writeString(path, content);
        } catch (IOException e) {
            throw new RuntimeException("Não foi possível criar o arquivo de entrada de exemplo.", e);
        }
    }
}


// =====================================================================================
// --- Domain Layer ---
// =====================================================================================

/**
 * Value Object que representa um único registro do arquivo de entrada ACCTREC.
 * Imutável para garantir a integridade dos dados após a leitura.
 * Corresponde à estrutura 01 FD-Account-Record.
 *
 * @param termStartYear Ano de início do mandato.
 * @param termEndYear Ano de fim do mandato.
 * @param salary Salário anual.
 * @param netWorth Patrimônio líquido.
 * @param lastName Sobrenome.
 * @param firstName Primeiro nome.
 * @param address Endereço.
 * @param city Cidade.
 * @param state Estado de nascimento (chave da quebra de controle).
 * @param text Texto descritivo.
 */
public record PresidentRecord(
    int termStartYear,
    int termEndYear,
    BigDecimal salary,
    BigDecimal netWorth,
    String lastName,
    String firstName,
    String address,
    String city,
    String state,
    String text
) {
    /**
     * Combina o primeiro nome e o sobrenome.
     * Corresponde à lógica de STRING em 2910-Print-Detail-Line.
     * @return O nome completo formatado.
     */
    public String getFullName() {
        return String.format("%s %s", firstName.trim(), lastName.trim()).trim();
    }

    /**
     * Calcula o salário acumulado durante o mandato.
     * Corresponde ao COMPUTE em 2910-Print-Detail-Line.
     * @return O valor total do salário no período.
     */
    public BigDecimal getAccumulatedSalary() {
        int yearsInOffice = termEndYear - termStartYear;
        if (yearsInOffice < 0) {
            yearsInOffice = 0;
        }
        return salary.multiply(new BigDecimal(yearsInOffice));
    }
}

/**
 * Entidade (simplificada) que encapsula os totais e estatísticas do relatório geral.
 * Mantém o estado agregado de todo o processamento.
 * Corresponde às variáveis em WS-Program-Storage.
 */
class ReportSummary {
    private BigDecimal totalSalary = BigDecimal.ZERO;
    private BigDecimal totalNetWorth = BigDecimal.ZERO;
    private PresidentRecord presidentWithHighestSalary = null;
    private PresidentRecord presidentWithLowestSalary = null;
    private long recordCount = 0;

    /**
     * Acumula os dados de um registro nos totais gerais e atualiza as estatísticas.
     * @param record O registro a ser processado.
     */
    public void accumulate(PresidentRecord record) {
        recordCount++;
        totalSalary = totalSalary.add(record.salary());
        totalNetWorth = totalNetWorth.add(record.netWorth());

        // Corresponde ao IF FD-Salary > WS-High-Salary
        if (presidentWithHighestSalary == null || record.salary().compareTo(presidentWithHighestSalary.salary()) > 0) {
            presidentWithHighestSalary = record;
        }

        // Corresponde ao IF FD-Salary < WS-Low-Salary
        if (presidentWithLowestSalary == null || record.salary().compareTo(presidentWithLowestSalary.salary()) < 0) {
            presidentWithLowestSalary = record;
        }
    }

    public BigDecimal getTotalSalary() { return totalSalary; }
    public long getRecordCount() { return recordCount; }
    public String getHighestSalaryPresidentName() {
        return presidentWithHighestSalary != null ? presidentWithHighestSalary.getFullName() : "N/A";
    }
    public String getLowestSalaryPresidentName() {
        return presidentWithLowestSalary != null ? presidentWithLowestSalary.getFullName() : "N/A";
    }

    /**
     * Calcula o salário médio de todos os presidentes.
     * Corresponde ao COMPUTE R1-FT-Avg-Salary.
     * @return O salário médio, ou zero se não houver registros.
     */
    public BigDecimal getAverageSalary() {
        if (recordCount == 0) {
            return BigDecimal.ZERO;
        }
        return totalSalary.divide(new BigDecimal(recordCount), 2, RoundingMode.HALF_UP);
    }
}

/**
 * Value Object que encapsula os subtotais para a quebra de controle por estado.
 * Corresponde às variáveis em WS-CB-Hold-Storage.
 */
class StateSubtotal {
    private final String stateName;
    private BigDecimal totalSalary = BigDecimal.ZERO;
    private BigDecimal totalNetWorth = BigDecimal.ZERO;

    public StateSubtotal(String stateName) {
        this.stateName = Objects.requireNonNull(stateName).trim();
    }

    /**
     * Acumula os valores de um registro nos subtotais do estado.
     * @param record O registro a ser acumulado.
     */
    public void accumulate(PresidentRecord record) {
        if (!isForState(record.state())) {
            throw new IllegalArgumentException("Tentativa de acumular registro de estado incorreto.");
        }
        this.totalSalary = this.totalSalary.add(record.salary());
        this.totalNetWorth = this.totalNetWorth.add(record.netWorth());
    }

    public boolean isForState(String otherStateName) {
        return this.stateName.equals(otherStateName.trim());
    }

    public String getStateName() { return stateName; }
    public BigDecimal getTotalSalary() { return totalSalary; }
    public BigDecimal getTotalNetWorth() { return totalNetWorth; }
}


// =====================================================================================
// --- Infrastructure Layer ---
// =====================================================================================

/**
 * Classe auxiliar responsável por ler e parsear o arquivo de entrada ACCTREC.
 * Isola a lógica de acesso e interpretação do formato do arquivo.
 * Corresponde ao parágrafo 5000-Read-ACCTREC.
 */
class PresidentRecordReader implements Closeable {
    private final BufferedReader reader;

    public PresidentRecordReader(String filePath) throws IOException {
        this.reader = Files.newBufferedReader(Paths.get(filePath));
    }

    /**
     * Lê a próxima linha do arquivo e a converte em um objeto PresidentRecord.
     * @return Um Optional contendo o registro, ou um Optional vazio se o fim do arquivo for alcançado.
     * @throws IOException Se ocorrer um erro de I/O.
     */
    public Optional<PresidentRecord> readNextRecord() throws IOException {
        String line = reader.readLine();
        if (line == null) {
            return Optional.empty(); // Corresponde a AT END
        }
        return Optional.of(parseRecord(line));
    }

    /**
     * Converte uma string de formato fixo em um objeto PresidentRecord.
     * Simula a estrutura do registro COBOL.
     * @param line A linha lida do arquivo.
     * @return O objeto PresidentRecord parseado.
     */
    private PresidentRecord parseRecord(String line) {
        // Mapeamento de posições baseado no layout COBOL (1-based)
        // FD-Year-Term-Start              PIC 9(04).      -> 1-4
        // FD-Year-Term-End                PIC 9(04).      -> 5-8
        // FD-Salary                       PIC 9(7)V99.    -> 9-17 (9 chars)
        // FD-Net-Worth                    PIC 9(7)V99.    -> 18-26 (9 chars)
        // FD-Last-Name                    PIC X(20).      -> 27-46
        // FD-First-Name                   PIC X(15).      -> 47-61
        // FD-Address                      PIC X(25).      -> 62-86
        // FD-City                         PIC X(20).      -> 87-106
        // FD-State                        PIC X(20).      -> 107-126
        // FD-Text                         PIC X(50).      -> 127-176
        return new PresidentRecord(
            Integer.parseInt(substring(line, 1, 4)),
            Integer.parseInt(substring(line, 5, 8)),
            parsePackedDecimal(substring(line, 9, 17)),
            parsePackedDecimal(substring(line, 18, 26)),
            substring(line, 27, 46).trim(),
            substring(line, 47, 61).trim(),
            substring(line, 62, 86).trim(),
            substring(line, 87, 106).trim(),
            substring(line, 107, 126).trim(),
            substring(line, 127, 176).trim()
        );
    }

    private String substring(String s, int start, int end) {
        return s.substring(start - 1, end);
    }

    private BigDecimal parsePackedDecimal(String s) {
        // O COBOL PIC 9(7)V99 é representado como uma string de 9 dígitos.
        // Ex: "000250000" -> 2500.00
        return new BigDecimal(s).movePointLeft(2);
    }

    @Override
    public void close() throws IOException {
        if (reader != null) {
            reader.close();
        }
    }
}

/**
 * Classe auxiliar responsável por formatar e escrever o relatório de saída.
 * Encapsula toda a lógica de layout, paginação e escrita no arquivo RPTFILE.
 * Corresponde a todos os parágrafos 6xxx- do COBOL.
 */
class PresidentReportGenerator implements Closeable {
    private static final int MAX_LINES_PER_PAGE = 60;

    private final BufferedWriter writer;
    private int lineCount = 0;
    private int pageCount = 0;

    // Formatadores para valores monetários, replicando a máscara COBOL
    private final DecimalFormat salaryFormat = new DecimalFormat("$##,###,##0.00");
    private final DecimalFormat netWorthFormat = new DecimalFormat("$##,###,##0.00");
    private final DecimalFormat accumulatedSalaryFormat = new DecimalFormat("$#,###,###,##0");
    private final DecimalFormat totalFormat = new DecimalFormat("$$$,$$$,$$0.00");

    public PresidentReportGenerator(String filePath) throws IOException {
        this.writer = Files.newBufferedWriter(Paths.get(filePath));
    }

    /**
     * Imprime os cabeçalhos iniciais do relatório.
     * Corresponde a 6101-Setup-R1 e 6110-Write-R1-Page-Header.
     */
    public void printInitialHeaders() throws IOException {
        printPageHeader();
    }

    /**
     * Imprime uma linha de detalhe para um presidente.
     * Corresponde a 2910-Print-Detail-Line e 6100-Write-R1.
     * @param record O registro do presidente a ser impresso.
     */
    public void printDetailLine(PresidentRecord record) throws IOException {
        // R1-Detail-Line1
        String line = String.format("%-17s %-35s %-4s  %-4s  %12s  %12s  %14s ",
            record.state(),
            record.getFullName(),
            record.termStartYear(),
            record.termEndYear(),
            salaryFormat.format(record.salary()),
            netWorthFormat.format(record.netWorth()),
            accumulatedSalaryFormat.format(record.getAccumulatedSalary())
        );
        writeLine(line, 1);
    }

    /**
     * Imprime a linha de subtotal para uma quebra de controle de estado.
     * Corresponde a 2110-Print-Main-Footer.
     * @param subtotal O objeto com os subtotais do estado.
     */
    public void printStateSubtotal(StateSubtotal subtotal) throws IOException {
        // R1-CB-Line1
        String line = String.format("Sub Totals:   %-17s     Salary | Net Worth:          %15s %15s",
            subtotal.getStateName(),
            totalFormat.format(subtotal.getTotalSalary()),
            totalFormat.format(subtotal.getTotalNetWorth())
        );
        writeLine(line, 2);
    }

    /**
     * Imprime o rodapé final do relatório com os totais gerais.
     * Corresponde a 6130-Write-R1-Footer.
     * @param summary O objeto com os totais e estatísticas do relatório.
     */
    public void printGrandTotalFooter(ReportSummary summary) throws IOException {
        // Garante espaço para o rodapé
        if (lineCount + 5 > MAX_LINES_PER_PAGE) {
            printPageHeader();
        }

        // R1-Footer1
        String footer1 = String.format("%-41s%15s",
            "      Total of All Presidents Salaries: ", totalFormat.format(summary.getTotalSalary()));
        writeLine(footer1, 2, false);

        // R1-Footer2
        String footer2 = String.format("%-41s%s",
            "     President with the Highest Salary: ", summary.getHighestSalaryPresidentName());
        writeLine(footer2, 1, false);

        // R1-Footer3
        String footer3 = String.format("%-41s%s",
            "      President with the Lowest Salary: ", summary.getLowestSalaryPresidentName());
        writeLine(footer3, 1, false);

        // R1-Footer4
        String footer4 = String.format("%-41s%15s",
            "     Average Salary for all Presidents: ", totalFormat.format(summary.getAverageSalary()));
        writeLine(footer4, 1, false);
    }

    /**
     * Imprime o cabeçalho da página, incluindo paginação e data.
     * Corresponde a 6110-Write-R1-Page-Header.
     */
    private void printPageHeader() throws IOException {
        pageCount++;
        if (pageCount > 1) {
            writer.write("\f"); // Form feed for new page
        }

        // R1-Page-Header
        String reportDate = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String header = String.format("Report: A124                               Presidents Broken Out by State of Birth              %s            Page %4d",
            reportDate, pageCount);
        writer.write(header);
        writer.newLine();
        writer.newLine();

        // R1-Column-Header1
        writer.write("State              President                                  Elected Thru          Salary       Net Worth      Salary-Accum");
        writer.newLine();

        // R1-Column-Header2
        writer.write("================= ================================ ======= =====            ============  =============  =============");
        writer.newLine();

        lineCount = 4; // Linhas já escritas no cabeçalho
    }

    /**
     * Escreve uma linha no relatório, controlando a paginação.
     * Corresponde a 6100-Write-R1 e 6120-Write-R1-Detail.
     * @param line Conteúdo a ser escrito.
     * @param linesToAdvance Número de linhas a avançar antes de escrever.
     */
    private void writeLine(String line, int linesToAdvance) throws IOException {
        writeLine(line, linesToAdvance, true);
    }

    private void writeLine(String line, int linesToAdvance, boolean checkPagination) throws IOException {
        if (checkPagination && lineCount + linesToAdvance > MAX_LINES_PER_PAGE) {
            printPageHeader();
        }

        for (int i = 1; i < linesToAdvance; i++) {
            writer.newLine();
        }
        writer.write(line);
        writer.newLine();
        lineCount += linesToAdvance;
    }



    @Override
    public void close() throws IOException {
        if (writer != null) {
            writer.close();
        }
    }
}