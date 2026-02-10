package com.converted.cobol.mainframe.zos.ecbap;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

// =================================================================================================
// 1. APPLICATION SERVICE (ORCHESTRATOR)
// =================================================================================================

/**
 * Serviço de aplicação principal para o programa COBOL WS182.
 * Orquestra a leitura de registros de presidentes, o processamento com quebra de controle por estado,
 * e a geração de um relatório de resumo.
 *
 * COBOL Origin: 0000-Mainline
 */
public class Ws182ApplicationService {

    // Nomes de arquivos hardcoded para simular a cláusula ASSIGN do COBOL.
    // Em uma aplicação real, seriam configuráveis.
    private static final String INPUT_FILE_PATH = "ACCTREC.dat";
    private static final String REPORT_FILE_PATH = "RPTFILE.rpt";

    /**
     * Ponto de entrada da aplicação.
     * Instancia e executa o serviço de aplicação, mantendo a lógica de negócio fora do main.
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        System.out.println("Iniciando a conversão do programa COBOL WS182...");
        // Simula a criação de um arquivo de entrada se ele não existir.
        createDummyInputFileIfNotExists();
        new Ws182ApplicationService().run();
    }

    /**
     * Executa o fluxo principal do programa, espelhando a PROCEDURE DIVISION.
     * COBOL Origin: 0000-Mainline -> 1000-Begin-Job, 2000-Process, 3000-End-Job
     */
    public void run() {
        ReportGrandTotals grandTotals = new ReportGrandTotals();

        try (
            PresidentRecordReader reader = new PresidentRecordReader(INPUT_FILE_PATH);
            PresidentReportGenerator reportGenerator = new PresidentReportGenerator(REPORT_FILE_PATH)
        ) {
            // 1000-Begin-Job: Open files, initial read, setup report
            PresidentRecord currentRecord = reader.readNext();
            if (currentRecord == null) {
                System.out.println("Arquivo de entrada está vazio. Nenhum relatório gerado.");
                return;
            }
            reportGenerator.printPageHeader();

            // 2120-Setup-CB-Fields: Initialize first control break group
            StateSubtotals stateSubtotals = new StateSubtotals(currentRecord.state());

            // 2000-Process: Main processing loop
            while (currentRecord != null) {
                // Control Break Check: IF FD-State NOT = WS-CB-State
                if (!currentRecord.state().equals(stateSubtotals.getState())) {
                    // 2100-Main-Break: Print previous group's footer and reset for new group
                    reportGenerator.printStateSubtotalFooter(stateSubtotals);
                    stateSubtotals = new StateSubtotals(currentRecord.state());
                }

                // 2900-Detail-Line: Process the current record
                processDetailRecord(currentRecord, stateSubtotals, grandTotals, reportGenerator);

                // 5000-Read-ACCTREC: Read next record
                currentRecord = reader.readNext();
            }

            // After loop, print the footer for the very last group
            reportGenerator.printStateSubtotalFooter(stateSubtotals);

            // 3000-End-Job: Print grand totals and close files (handled by try-with-resources)
            reportGenerator.printGrandTotalFooter(grandTotals, reader.getRecordsReadCount());

        } catch (IOException e) {
            System.err.println("** ERRO **: Falha ao processar arquivos.");
            System.err.println("Detalhes: " + e.getMessage());
            // Em COBOL, isso seria um GOBACK com status de erro.
            return;
        } catch (CobolFormatException e) {
            System.err.println("** ERRO **: Formato de registro inválido no arquivo de entrada.");
            System.err.println("Detalhes: " + e.getMessage());
            return;
        }

        // 6140-Display-EOJ-Messages
        System.out.println("*** Programa WS182 - Fim da Execução ***");
    }

    /**
     * Processa um único registro de detalhe, atualizando totais e imprimindo a linha no relatório.
     * COBOL Origin: 2900-Detail-Line, 2910-Print-Detail-Line
     *
     * @param record O registro a ser processado.
     * @param stateSubtotals O objeto que acumula os totais para o estado atual.
     * @param grandTotals O objeto que acumula os totais gerais do relatório.
     * @param reportGenerator O gerador de relatório para imprimir a linha de detalhe.
     * @throws IOException Se ocorrer um erro de escrita no relatório.
     */
    private void processDetailRecord(PresidentRecord record, StateSubtotals stateSubtotals, ReportGrandTotals grandTotals, PresidentReportGenerator reportGenerator) throws IOException {
        // ADD FD-Salary, FD-Net-Worth TO totals
        stateSubtotals.accumulate(record);
        grandTotals.accumulate(record);

        // COMPUTE R1-Salary-Accum
        BigDecimal accumulatedSalary = record.calculateAccumulatedSalary();

        // IF FD-Salary < WS-Low-Salary / IF FD-Salary > WS-High-Salary
        grandTotals.checkForHighestAndLowestSalary(record);

        // MOVE R1-Detail-Line1 TO R1-Print-Line, PERFORM 6100-Write-R1
        reportGenerator.printDetailLine(record, accumulatedSalary);
    }

    /**
     * Cria um arquivo de entrada de exemplo se ele não existir, para que o programa possa ser executado.
     */
    private static void createDummyInputFileIfNotExists() {
        if (Files.exists(Paths.get(INPUT_FILE_PATH))) {
            return;
        }
        System.out.println("Arquivo de entrada '" + INPUT_FILE_PATH + "' não encontrado. Criando um arquivo de exemplo.");
        String dummyData =
            // YS  YE  SALARY--- NETWORTH- LNAME               FNAME           ADDRESS                  CITY                STATE               TEXT                                              FILLER
            "178917970000250000005340000Washington          George          Mount Vernon             Mount Vernon        Virginia            First President of the United States              XX\n" +
            "179718010000250000000057500Adams               John            Quincy                   Quincy              Massachusetts       Second President of the United States             XX\n" +
            "180118090000250000002150000Jefferson           Thomas          Charlottesville          Charlottesville     Virginia            Third President of the United States              XX\n" +
            "180918170000250000001000000Madison             James           Port Conway              Port Conway         Virginia            Fourth President of the United States             XX\n" +
            "182518290000250000000215000Adams               John Quincy     Braintree                Braintree           Massachusetts       Sixth President of the United States              XX\n" +
            "193319450007500000006200000Roosevelt           Franklin D.     Hyde Park                Hyde Park           New York            Thirty-second President of the United States      XX\n" +
            "196119630010000000010000000Kennedy             John F.         Brookline                Brookline           Massachusetts       Thirty-fifth President of the United States       XX\n" +
            "198119890020000000006800000Reagan              Ronald          Tampico                  Tampico             Illinois            Fortieth President of the United States           XX\n";
        try {
            Files.writeString(Paths.get(INPUT_FILE_PATH), dummyData);
        } catch (IOException e) {
            System.err.println("Falha ao criar arquivo de entrada de exemplo: " + e.getMessage());
        }
    }
}

// =================================================================================================
// 2. DOMAIN / VALUE OBJECTS
// =================================================================================================

/**
 * Representa um registro do arquivo de entrada ACCTREC como um Value Object imutável.
 * COBOL Origin: FD-Account-Record
 *
 * @param termStartYear Ano de início do mandato.
 * @param termEndYear Ano de fim do mandato.
 * @param salary Salário anual.
 * @param netWorth Patrimônio líquido.
 * @param lastName Sobrenome.
 * @param firstName Primeiro nome.
 * @param address Endereço.
 * @param city Cidade.
 * @param state Estado.
 * @param text Texto descritivo.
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
     * Combina o primeiro nome e o sobrenome.
     * COBOL Origin: STRING FD-First-Name, " ", FD-Last-Name INTO R1-Name-Combined
     * @return O nome completo.
     */
    public String getFullName() {
        return (firstName.trim() + " " + lastName.trim()).trim();
    }

    /**
     * Calcula o salário acumulado durante o mandato.
     * COBOL Origin: COMPUTE R1-Salary-Accum ROUNDED = FD-Salary * (FD-Year-Term-End - FD-Year-Term-Start)
     * @return O valor do salário acumulado.
     */
    public BigDecimal calculateAccumulatedSalary() {
        long termLength = (long) termEndYear - termStartYear;
        if (termLength <= 0) {
            return salary; // Evita multiplicação por zero ou negativo, retorna salário de um ano.
        }
        return salary.multiply(BigDecimal.valueOf(termLength));
    }
}

/**
 * Entidade de domínio que encapsula os acumuladores para a quebra de controle por estado.
 * COBOL Origin: WS-CB-Hold-Storage
 */
class StateSubtotals {
    private final String state;
    private BigDecimal totalSalary = BigDecimal.ZERO;
    private BigDecimal totalNetWorth = BigDecimal.ZERO;

    public StateSubtotals(String state) {
        this.state = Objects.requireNonNull(state, "State cannot be null");
    }

    /**
     * Acumula os valores de um registro nos totais do estado.
     * COBOL Origin: ADD FD-Salary TO WS-CB-Total-Salary, ADD FD-Net-Worth TO WS-CB-Total-Net-Worth
     * @param record O registro a ser acumulado.
     */
    public void accumulate(PresidentRecord record) {
        this.totalSalary = this.totalSalary.add(record.salary());
        this.totalNetWorth = this.totalNetWorth.add(record.netWorth());
    }

    public String getState() {
        return state;
    }

    public BigDecimal getTotalSalary() {
        return totalSalary;
    }

    public BigDecimal getTotalNetWorth() {
        return totalNetWorth;
    }
}

/**
 * Entidade de domínio que encapsula os acumuladores e estatísticas gerais do relatório.
 * COBOL Origin: WS-Program-Storage, WS-File-Counters
 */
class ReportGrandTotals {
    private BigDecimal totalSalary = BigDecimal.ZERO;
    private BigDecimal totalNetWorth = BigDecimal.ZERO;
    private BigDecimal highestSalary = BigDecimal.ZERO;
    private String highestSalaryName = "";
    private BigDecimal lowestSalary = new BigDecimal("999999999.99");
    private String lowestSalaryName = "";

    /**
     * Acumula os valores de um registro nos totais gerais.
     * COBOL Origin: ADD FD-Salary TO WS-Total-Salary, ADD FD-Net-Worth TO WS-Total-Net-Worth
     * @param record O registro a ser acumulado.
     */
    public void accumulate(PresidentRecord record) {
        this.totalSalary = this.totalSalary.add(record.salary());
        this.totalNetWorth = this.totalNetWorth.add(record.netWorth());
    }

    /**
     * Verifica se o salário do registro atual é o maior ou menor já encontrado.
     * COBOL Origin: IF FD-Salary < WS-Low-Salary, IF FD-Salary > WS-High-Salary
     * @param record O registro a ser verificado.
     */
    public void checkForHighestAndLowestSalary(PresidentRecord record) {
        if (record.salary().compareTo(lowestSalary) < 0) {
            this.lowestSalary = record.salary();
            this.lowestSalaryName = record.getFullName();
        }
        if (record.salary().compareTo(highestSalary) > 0) {
            this.highestSalary = record.salary();
            this.highestSalaryName = record.getFullName();
        }
    }

    /**
     * Calcula o salário médio de todos os presidentes.
     * COBOL Origin: COMPUTE R1-FT-Avg-Salary = WS-Total-Salary / FD-ACCTREC-Record-Cnt
     * @param recordCount O número total de registros lidos.
     * @return O salário médio, ou zero se não houver registros.
     */
    public BigDecimal getAverageSalary(long recordCount) {
        if (recordCount == 0) {
            return BigDecimal.ZERO;
        }
        return totalSalary.divide(BigDecimal.valueOf(recordCount), 2, RoundingMode.HALF_UP);
    }

    // Getters
    public BigDecimal getTotalSalary() { return totalSalary; }
    public String getHighestSalaryName() { return highestSalaryName; }
    public String getLowestSalaryName() { return lowestSalaryName; }
}


// =================================================================================================
// 3. INFRASTRUCTURE (FILE HANDLERS)
// =================================================================================================

/**
 * Classe responsável por ler e parsear registros do arquivo de entrada ACCTREC.
 * Encapsula os detalhes de I/O e o parsing de formato fixo.
 * COBOL Origin: FILE-CONTROL, FILE SECTION FD ACCTREC, 5000-Read-ACCTREC
 */
class PresidentRecordReader implements AutoCloseable {
    private final BufferedReader reader;
    private long recordsReadCount = 0;

    public PresidentRecordReader(String filePath) throws IOException {
        this.reader = Files.newBufferedReader(Paths.get(filePath));
    }

    /**
     * Lê a próxima linha do arquivo e a converte em um objeto PresidentRecord.
     * @return Um objeto PresidentRecord, ou null se o fim do arquivo for alcançado.
     * @throws IOException Se ocorrer um erro de leitura.
     * @throws CobolFormatException Se a linha tiver um formato inválido.
     */
    public PresidentRecord readNext() throws IOException, CobolFormatException {
        String line = reader.readLine();
        if (line == null) {
            return null; // AT END
        }

        if (line.length() < 178) {
            throw new CobolFormatException("Linha de registro incompleta. Esperado 178 caracteres, encontrado " + line.length());
        }

        try {
            PresidentRecord record = new PresidentRecord(
                // FD-Year-Term-Start              PIC 9(04).
                Integer.parseInt(line.substring(0, 4)),
                // FD-Year-Term-End                PIC 9(04).
                Integer.parseInt(line.substring(4, 8)),
                // FD-Salary                       PIC 9(7)V99 COMP-3. (assumindo formato texto 9 chars)
                parseAmount(line.substring(8, 17), 2),
                // FD-Net-Worth                    PIC 9(7)V99 COMP-3. (assumindo formato texto 9 chars)
                parseAmount(line.substring(17, 26), 2),
                // FD-Last-Name                    PIC X(20).
                line.substring(26, 46).trim(),
                // FD-First-Name                   PIC X(15).
                line.substring(46, 61).trim(),
                // FD-Address                      PIC X(25).
                line.substring(61, 86).trim(),
                // FD-City                         PIC X(20).
                line.substring(86, 106).trim(),
                // FD-State                        PIC X(20).
                line.substring(106, 126).trim(),
                // FD-Text                         PIC X(50).
                line.substring(126, 176).trim()
            );
            recordsReadCount++; // ADD +1 TO FD-ACCTREC-Record-Cnt
            return record;
        } catch (NumberFormatException e) {
            throw new CobolFormatException("Erro ao parsear campo numérico na linha: " + line, e);
        }
    }

    /**
     * Converte uma string de dígitos em um BigDecimal com a escala especificada.
     * Ex: "000025000" com escala 2 se torna 250.00.
     */
    private BigDecimal parseAmount(String text, int scale) {
        return new BigDecimal(text).movePointLeft(scale);
    }

    public long getRecordsReadCount() {
        return recordsReadCount;
    }

    @Override
    public void close() throws IOException {
        if (reader != null) {
            reader.close();
        }
    }
}

/**
 * Classe responsável por gerar o arquivo de relatório RPTFILE.
 * Encapsula toda a lógica de formatação, paginação e escrita.
 * COBOL Origin: FILE-CONTROL, FILE SECTION FD RPTFILE, toda a seção 6000
 */
class PresidentReportGenerator implements AutoCloseable {
    private static final int MAX_LINES_PER_PAGE = 60;
    private static final String REPORT_ID = "A124";

    private final BufferedWriter writer;
    private int lineCount = 0;
    private int pageCount = 0;

    // Formatadores para valores monetários, reutilizáveis
    private final DecimalFormat salaryFormat = new DecimalFormat("$$,$$$,$$9.99");
    private final DecimalFormat largeAmountFormat = new DecimalFormat("$,$$$,$$$,999");
    private final DecimalFormat subtotalFormat = new DecimalFormat("$$$,$$$,$$9.99");

    public PresidentReportGenerator(String filePath) throws IOException {
        this.writer = Files.newBufferedWriter(Paths.get(filePath));
    }

    /**
     * Imprime o cabeçalho da página, avançando para uma nova página.
     * COBOL Origin: 6110-Write-R1-Page-Header
     */
    public void printPageHeader() throws IOException {
        pageCount++;
        if (pageCount > 1) {
            writer.write("\f"); // Form feed para nova página
        }

        // R1-Page-Header
        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String header = String.format("Report: %-4s %33s Presidents Broken Out by State of Birth %14s %-10s %12s Page %4d",
            REPORT_ID, "", "", date, "", pageCount);
        writer.write(header);
        writer.newLine();
        writer.newLine();

        // R1-Column-Header1
        writer.write("State             President                                  Elected Thru          Salary        Net Worth     Salary-Accum");
        writer.newLine();

        // R1-Column-Header2
        writer.write("================= ================================ ======= ===== ============  ============= ===============");
        writer.newLine();

        lineCount = 4; // Linhas já escritas no cabeçalho
    }

    /**
     * Imprime uma linha de detalhe do relatório.
     * COBOL Origin: 2910-Print-Detail-Line -> 6100-Write-R1
     */
    public void printDetailLine(PresidentRecord record, BigDecimal accumulatedSalary) throws IOException {
        // R1-Detail-Line1
        String line = String.format("%-17s %-35s %-4d  %-4d  %14s  %14s  %15s",
            record.state(),
            record.getFullName(),
            record.termStartYear(),
            record.termEndYear(),
            salaryFormat.format(record.salary()),
            salaryFormat.format(record.netWorth()),
            largeAmountFormat.format(accumulatedSalary)
        );
        writeLine(line, 1);
    }

    /**
     * Imprime o rodapé de subtotal para uma quebra de controle de estado.
     * COBOL Origin: 2110-Print-Main-Footer -> 6100-Write-R1
     */
    public void printStateSubtotalFooter(StateSubtotals subtotals) throws IOException {
        // R1-CB-Line1
        String line = String.format("Sub Totals:   %-17s %5s Salary | Net Worth: %10s %15s %15s",
            subtotals.getState(), "", "",
            subtotalFormat.format(subtotals.getTotalSalary()),
            subtotalFormat.format(subtotals.getTotalNetWorth())
        );
        writeLine(line, 2);
    }

    /**
     * Imprime o rodapé final com os totais gerais do relatório.
     * COBOL Origin: 6130-Write-R1-Footer
     */
    public void printGrandTotalFooter(ReportGrandTotals totals, long recordCount) throws IOException {
        // Verifica se precisa de uma nova página para o rodapé
        if (lineCount + 5 > MAX_LINES_PER_PAGE) {
            printPageHeader();
        }

        // R1-Footer1
        String footer1 = String.format("%40s %s", "      Total of All Presidents Salaries: ", subtotalFormat.format(totals.getTotalSalary()));
        writeLine(footer1, 2);

        // R1-Footer2
        String footer2 = String.format("%40s %s", "     President with the Highest Salary: ", totals.getHighestSalaryName());
        writeLine(footer2, 1);

        // R1-Footer3
        String footer3 = String.format("%40s %s", "      President with the Lowest Salary: ", totals.getLowestSalaryName());
        writeLine(footer3, 1);

        // R1-Footer4
        String footer4 = String.format("%40s %s", "     Average Salary for all Presidents: ", subtotalFormat.format(totals.getAverageSalary(recordCount)));
        writeLine(footer4, 1);
    }

    /**
     * Escreve uma linha no arquivo, gerenciando a paginação.
     * COBOL Origin: 6100-Write-R1, 6120-Write-R1-Detail
     */
    private void writeLine(String line, int linesToAdvance) throws IOException {
        if (lineCount + linesToAdvance > MAX_LINES_PER_PAGE) {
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

// =================================================================================================
// 4. CUSTOM EXCEPTIONS
// =================================================================================================

/**
 * Exceção customizada para erros de parsing de dados do arquivo de entrada,
 * similar a um erro de I/O com file status ruim em COBOL.
 */
class CobolFormatException extends Exception {
    public CobolFormatException(String message) {
        super(message);
    }

    public CobolFormatException(String message, Throwable cause) {
        super(message, cause);
    }
}