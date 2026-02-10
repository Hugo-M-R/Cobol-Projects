package com.converted.cobol.mainframe.zos.ecbap;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.Closeable;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Objects;
import java.util.Optional;

// =================================================================================================
// 1. APPLICATION SERVICE (ORCHESTRATOR)
// =================================================================================================

/**
 * Serviço de aplicação principal que orquestra a conversão do programa COBOL WS182.
 * Responsável pelo fluxo de alto nível: ler dados, processar com quebra de controle e gerar o relatório.
 * Corresponde ao parágrafo `0000-Mainline` do COBOL.
 */
public class Ws182ApplicationService {

    private static final String INPUT_FILE = "ACCTREC.dat";
    private static final String OUTPUT_FILE = "RPTFILE.rpt";

    /**
     * Ponto de entrada da aplicação.
     * Apenas instancia e executa o serviço de aplicação, mantendo a lógica de negócio fora do `main`.
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        new Ws182ApplicationService().run();
    }

    /**
     * Executa o fluxo principal do processo de relatório.
     * Corresponde à sequência de `PERFORM` em `0000-Mainline`.
     */
    public void run() {
        // try-with-resources garante que os arquivos sejam fechados (equivalente ao CLOSE do COBOL)
        try (
            PresidentRepository repository = new PresidentRepository(INPUT_FILE);
            PresidentReportGenerator reportGenerator = new PresidentReportGenerator(OUTPUT_FILE)
        ) {
            // Corresponde a 1000-Begin-Job (abertura de arquivos)
            ControlBreakProcessor processor = new ControlBreakProcessor(reportGenerator);

            // Corresponde a 5000-Read-ACCTREC (leitura inicial)
            Optional<PresidentRecord> recordOpt = repository.readNext();
            if (recordOpt.isEmpty()) {
                System.out.println("Arquivo de entrada está vazio. Nenhum relatório gerado.");
                return;
            }

            // Corresponde a 6101-Setup-R1 e 6110-Write-R1-Page-Header
            reportGenerator.startReport();

            PresidentRecord previousRecord = null;

            // Corresponde ao loop principal em 2000-Process
            while (recordOpt.isPresent()) {
                PresidentRecord currentRecord = recordOpt.get();

                // Lógica de quebra de controle
                if (previousRecord == null) {
                    // Corresponde a 2120-Setup-CB-Fields na primeira vez
                    processor.startNewGroup(currentRecord);
                } else if (!previousRecord.state().equals(currentRecord.state())) {
                    // Corresponde a 2100-Main-Break
                    processor.endCurrentGroup();
                    processor.startNewGroup(currentRecord);
                }

                // Corresponde a 2900-Detail-Line
                processor.processDetail(currentRecord);

                previousRecord = currentRecord;
                recordOpt = repository.readNext(); // Corresponde a 5000-Read-ACCTREC dentro do loop
            }

            // Finaliza o último grupo e imprime os totais gerais
            if (previousRecord != null) {
                // Corresponde ao PERFORM 2110-Print-Main-Footer após o loop
                processor.endCurrentGroup();
            }
            // Corresponde a 3000-End-Job
            processor.printGrandTotals(repository.getRecordsRead());

            // Corresponde a 6140-Display-EOJ-Messages
            System.out.println("*** Program WS182 - End of Run ***");

        } catch (IOException e) {
            System.err.println("** ERRO **: Falha ao processar arquivos: " + e.getMessage());
            // Equivalente ao DISPLAY de erro e GOBACK do COBOL
        }
    }
}

// =================================================================================================
// 2. DOMAIN SERVICE (LÓGICA DE NEGÓCIO)
// =================================================================================================

/**
 * Serviço de domínio que encapsula a lógica de quebra de controle e os cálculos de totais.
 * Contém a lógica dos parágrafos 2100, 2110, 2120 e 2910 do COBOL.
 */
class ControlBreakProcessor {

    private final PresidentReportGenerator reportGenerator;
    private final GrandTotals grandTotals;
    private StateSubtotal currentStateSubtotal;

    public ControlBreakProcessor(PresidentReportGenerator reportGenerator) {
        this.reportGenerator = reportGenerator;
        this.grandTotals = new GrandTotals();
        this.currentStateSubtotal = null;
    }

    /**
     * Inicia um novo grupo de quebra de controle (um novo estado).
     * Corresponde a `2120-Setup-CB-Fields`.
     * @param record O primeiro registro do novo grupo.
     */
    public void startNewGroup(PresidentRecord record) {
        this.currentStateSubtotal = new StateSubtotal(record.state());
    }

    /**
     * Processa um registro de detalhe, acumulando totais e instruindo a impressão da linha.
     * Corresponde a `2910-Print-Detail-Line`.
     * @param record O registro a ser processado.
     */
    public void processDetail(PresidentRecord record) {
        // Acumula totais para o subtotal do estado e para os totais gerais
        currentStateSubtotal.accumulate(record);
        grandTotals.accumulate(record);

        // Calcula o salário acumulado para o período
        BigDecimal accumulatedSalary = record.calculateAccumulatedSalary();

        // Imprime a linha de detalhe no relatório
        reportGenerator.printDetailLine(record, accumulatedSalary);
    }

    /**
     * Finaliza o grupo de controle atual, imprimindo seus subtotais.
     * Corresponde a `2110-Print-Main-Footer`.
     */
    public void endCurrentGroup() {
        if (currentStateSubtotal != null) {
            reportGenerator.printStateSubtotal(currentStateSubtotal);
        }
    }

    /**
     * Imprime o rodapé final do relatório com os totais gerais.
     * Corresponde à lógica de cálculo e impressão em `3000-End-Job`.
     * @param totalRecords Lidos do arquivo, para cálculo da média.
     */
    public void printGrandTotals(long totalRecords) {
        reportGenerator.printGrandTotalFooter(grandTotals, totalRecords);
    }
}

// =================================================================================================
// 3. ENTITIES / VALUE OBJECTS (MODELO DE DOMÍNIO)
// =================================================================================================

/**
 * Value Object imutável que representa um único registro do arquivo de entrada `ACCTREC`.
 * Corresponde à estrutura `FD-Account-Record`.
 * Usamos um `record` Java 21 para concisão e imutabilidade.
 */
record PresidentRecord(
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
     * Combina nome e sobrenome.
     * Corresponde à lógica `STRING` em `2910-Print-Detail-Line`.
     * @return O nome completo do presidente.
     */
    public String getFullName() {
        return (firstName.trim() + " " + lastName.trim()).trim();
    }

    /**
     * Calcula o salário acumulado durante o mandato.
     * Corresponde ao `COMPUTE R1-Salary-Accum` em `2910-Print-Detail-Line`.
     * @return O valor total do salário no período.
     */
    public BigDecimal calculateAccumulatedSalary() {
        if (termEndYear <= termStartYear) {
            return salary;
        }
        long yearsInOffice = (long) termEndYear - termStartYear;
        return salary.multiply(BigDecimal.valueOf(yearsInOffice));
    }
}

/**
 * Value Object para armazenar informações de um presidente para fins de comparação de salário.
 * Usado para rastrear o maior e menor salário.
 */
record PresidentSalaryInfo(String name, BigDecimal salary) {
    public static final PresidentSalaryInfo INITIAL_HIGH = new PresidentSalaryInfo("", BigDecimal.ZERO);
    public static final PresidentSalaryInfo INITIAL_LOW = new PresidentSalaryInfo("", new BigDecimal("999999999.99"));
}

/**
 * Classe que representa os subtotais para um grupo de quebra de controle (um estado).
 * Corresponde a `WS-CB-Hold-Storage`.
 */
class StateSubtotal {
    private final String stateName;
    private BigDecimal totalSalary = BigDecimal.ZERO;
    private BigDecimal totalNetWorth = BigDecimal.ZERO;

    public StateSubtotal(String stateName) {
        this.stateName = Objects.requireNonNull(stateName).trim();
    }

    /**
     * Acumula os valores de um registro nos totais do estado.
     * Corresponde aos `ADD` em `2910-Print-Detail-Line` para `WS-CB-Total-Salary`.
     * @param record O registro a ser acumulado.
     */
    public void accumulate(PresidentRecord record) {
        this.totalSalary = this.totalSalary.add(record.salary());
        this.totalNetWorth = this.totalNetWorth.add(record.netWorth());
    }

    public String getStateName() { return stateName; }
    public BigDecimal getTotalSalary() { return totalSalary; }
    public BigDecimal getTotalNetWorth() { return totalNetWorth; }
}

/**
 * Classe que representa os totais gerais do relatório.
 * Corresponde a `WS-Program-Storage`.
 */
class GrandTotals {
    private BigDecimal totalSalary = BigDecimal.ZERO;
    private BigDecimal totalNetWorth = BigDecimal.ZERO;
    private PresidentSalaryInfo highestSalaryPresident = PresidentSalaryInfo.INITIAL_HIGH;
    private PresidentSalaryInfo lowestSalaryPresident = PresidentSalaryInfo.INITIAL_LOW;

    /**
     * Acumula os valores de um registro nos totais gerais e verifica o maior/menor salário.
     * Corresponde aos `ADD` e `IF`s de comparação em `2910-Print-Detail-Line`.
     * @param record O registro a ser acumulado.
     */
    public void accumulate(PresidentRecord record) {
        this.totalSalary = this.totalSalary.add(record.salary());
        this.totalNetWorth = this.totalNetWorth.add(record.netWorth());

        if (record.salary().compareTo(highestSalaryPresident.salary()) > 0) {
            this.highestSalaryPresident = new PresidentSalaryInfo(record.getFullName(), record.salary());
        }
        if (record.salary().compareTo(lowestSalaryPresident.salary()) < 0) {
            this.lowestSalaryPresident = new PresidentSalaryInfo(record.getFullName(), record.salary());
        }
    }

    /**
     * Calcula o salário médio.
     * Corresponde ao `COMPUTE R1-FT-Avg-Salary` em `3000-End-Job`.
     * @param recordCount O número total de registros.
     * @return O salário médio, ou zero se não houver registros.
     */
    public BigDecimal calculateAverageSalary(long recordCount) {
        if (recordCount == 0) {
            return BigDecimal.ZERO;
        }
        return totalSalary.divide(BigDecimal.valueOf(recordCount), 2, RoundingMode.HALF_UP);
    }

    public BigDecimal getTotalSalary() { return totalSalary; }
    public PresidentSalaryInfo getHighestSalaryPresident() { return highestSalaryPresident; }
    public PresidentSalaryInfo getLowestSalaryPresident() { return lowestSalaryPresident; }
}

// =================================================================================================
// 4. INFRASTRUCTURE (ENTRADA E SAÍDA DE DADOS)
// =================================================================================================

/**
 * Repositório responsável por ler e parsear os registros do arquivo de entrada `ACCTREC`.
 * Encapsula a lógica de I/O do arquivo de `5000-Read-ACCTREC`.
 */
class PresidentRepository implements Closeable {
    private final BufferedReader reader;
    private long recordsRead = 0;

    public PresidentRepository(String filePath) throws IOException {
        this.reader = Files.newBufferedReader(Paths.get(filePath));
    }

    /**
     * Lê o próximo registro do arquivo e o converte em um objeto `PresidentRecord`.
     * Corresponde à lógica de `READ ACCTREC`.
     * @return Um `Optional` contendo o `PresidentRecord` se a leitura for bem-sucedida, ou vazio no final do arquivo.
     * @throws IOException Se ocorrer um erro de leitura.
     */
    public Optional<PresidentRecord> readNext() throws IOException {
        String line = reader.readLine();
        if (line == null) {
            return Optional.empty(); // AT END
        }
        recordsRead++; // ADD +1 TO FD-ACCTREC-Record-Cnt
        return Optional.of(parseRecord(line));
    }

    /**
     * Faz o parse de uma linha de texto para um objeto `PresidentRecord` com base no layout do arquivo.
     * @param line A linha lida do arquivo.
     * @return Um objeto `PresidentRecord` preenchido.
     */
    private PresidentRecord parseRecord(String line) {
        // O COBOL usa COMP-3, mas o exemplo também menciona LINE SEQUENTIAL.
        // Assumimos um arquivo de texto com layout fixo e campos numéricos como texto.
        // A conversão de `9(7)V99` é feita dividindo por 100.
        return new PresidentRecord(
            Integer.parseInt(line.substring(0, 4)),   // FD-Year-Term-Start
            Integer.parseInt(line.substring(4, 8)),   // FD-Year-Term-End
            new BigDecimal(line.substring(8, 17)).movePointLeft(2), // FD-Salary
            new BigDecimal(line.substring(17, 26)).movePointLeft(2),// FD-Net-Worth
            line.substring(26, 46), // FD-Last-Name
            line.substring(46, 61), // FD-First-Name
            line.substring(61, 86), // FD-Address
            line.substring(86, 106),// FD-City
            line.substring(106, 126),// FD-State
            line.substring(126, 176) // FD-Text
        );
    }

    public long getRecordsRead() {
        return recordsRead;
    }

    @Override
    public void close() throws IOException {
        if (reader != null) {
            reader.close();
        }
    }
}

/**
 * Gerador de relatório responsável por formatar e escrever todas as linhas no arquivo de saída.
 * Encapsula toda a lógica dos parágrafos `6xxx` do COBOL e as definições de layout `R1-*`.
 */
class PresidentReportGenerator implements Closeable {
    private static final int MAX_LINES_PER_PAGE = 60;

    private final BufferedWriter writer;
    private int lineCount = 0;
    private int pageCount = 0;

    public PresidentReportGenerator(String filePath) throws IOException {
        this.writer = Files.newBufferedWriter(Paths.get(filePath));
    }

    /**
     * Inicia o relatório, preparando a data e imprimindo o primeiro cabeçalho.
     * Corresponde a `6101-Setup-R1` e a primeira chamada a `6110-Write-R1-Page-Header`.
     */
    public void startReport() throws IOException {
        printPageHeader();
    }

    /**
     * Imprime uma linha de detalhe do relatório.
     * Corresponde à formatação de `R1-Detail-Line1` e chamada a `6100-Write-R1`.
     * @param record O registro do presidente.
     * @param accumulatedSalary O salário acumulado calculado.
     */
    public void printDetailLine(PresidentRecord record, BigDecimal accumulatedSalary) throws IOException {
        checkPageBreak(1);
        String line = String.format("%-17s %-36s %-6s %-6s %14s %14s %15s",
            record.state().trim(),
            record.getFullName(),
            record.termStartYear(),
            record.termEndYear(),
            ReportFormatter.formatCurrency(record.salary()),
            ReportFormatter.formatCurrency(record.netWorth()),
            ReportFormatter.formatLargeCurrency(accumulatedSalary)
        );
        writeLine(line, 1);
    }

    /**
     * Imprime a linha de subtotal para uma quebra de estado.
     * Corresponde à formatação de `R1-CB-Line1` e chamada a `6100-Write-R1`.
     * @param subtotal O objeto com os dados do subtotal.
     */
    public void printStateSubtotal(StateSubtotal subtotal) throws IOException {
        checkPageBreak(2);
        String line = String.format("Sub Totals:   %-17s     Salary | Net Worth:          %15s %15s",
            subtotal.getStateName(),
            ReportFormatter.formatLargeCurrency(subtotal.getTotalSalary()),
            ReportFormatter.formatLargeCurrency(subtotal.getTotalNetWorth())
        );
        writeLine("", 1); // Linha em branco antes
        writeLine(line, 1);
    }

    /**
     * Imprime o rodapé final do relatório com os totais gerais.
     * Corresponde a `6130-Write-R1-Footer`.
     * @param totals O objeto com os totais gerais.
     * @param recordCount O número total de registros para o cálculo da média.
     */
    public void printGrandTotalFooter(GrandTotals totals, long recordCount) throws IOException {
        checkPageBreak(5); // Espaço para todas as linhas do rodapé
        writeLine("", 2); // Espaçamento

        String totalSalaryLine = String.format("      Total of All Presidents Salaries:  %s",
            ReportFormatter.formatLargeCurrency(totals.getTotalSalary()));
        writeLine(totalSalaryLine, 1);

        String highestSalaryLine = String.format("     President with the Highest Salary:  %s",
            totals.getHighestSalaryPresident().name());
        writeLine(highestSalaryLine, 1);

        String lowestSalaryLine = String.format("      President with the Lowest Salary:  %s",
            totals.getLowestSalaryPresident().name());
        writeLine(lowestSalaryLine, 1);

        BigDecimal averageSalary = totals.calculateAverageSalary(recordCount);
        String avgSalaryLine = String.format("     Average Salary for all Presidents:  %s",
            ReportFormatter.formatLargeCurrency(averageSalary));
        writeLine(avgSalaryLine, 1);
    }

    private void printPageHeader() throws IOException {
        pageCount++;
        lineCount = 0;

        // R1-Page-Header
        String reportDate = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String header = String.format("Report: A124                                Presidents Broken Out by State of Birth              %s            Page %4d",
            reportDate, pageCount);
        writeLine(header, 0, true); // true para PAGE break

        // R1-Column-Header1
        String colHeader1 = "State             President                                Elected Thru          Salary       Net Worth      Salary-Accum";
        writeLine(colHeader1, 2);

        // R1-Column-Header2
        String colHeader2 = "================= ================================ ======= =====            ============   =============   =============";
        writeLine(colHeader2, 1);

        lineCount = 4; // 1 para header, 1 para blank, 1 para col1, 1 para col2
    }

    private void checkPageBreak(int linesToWrite) throws IOException {
        if (lineCount + linesToWrite > MAX_LINES_PER_PAGE) {
            printPageHeader();
        }
    }

    private void writeLine(String text, int linesToAdvance) throws IOException {
        writeLine(text, linesToAdvance, false);
    }

    private void writeLine(String text, int linesToAdvance, boolean newPage) throws IOException {
        if (newPage) {
            if (pageCount > 1) writer.write("\f"); // Form feed for new page
        } else {
            for (int i = 0; i < linesToAdvance -1; i++) {
                writer.newLine();
            }
        }
        writer.write(text);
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

// =================================================================================================
// 5. UTILITIES
// =================================================================================================

/**
 * Classe utilitária para formatação de números para o relatório.
 * Substitui as máscaras de formatação `PIC` do COBOL.
 */
class ReportFormatter {
    private static final DecimalFormat CURRENCY_FORMAT = new DecimalFormat("$$,$$$,$$9.99");
    private static final DecimalFormat LARGE_CURRENCY_FORMAT = new DecimalFormat("$,$$$,$$$,$$9.99");

    public static String formatCurrency(BigDecimal value) {
        return CURRENCY_FORMAT.format(value);
    }

    public static String formatLargeCurrency(BigDecimal value) {
        return LARGE_CURRENCY_FORMAT.format(value);
    }
}