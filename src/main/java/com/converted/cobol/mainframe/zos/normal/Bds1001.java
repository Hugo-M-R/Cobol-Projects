package com.converted.cobol.mainframe.zos.normal;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.Optional;

/**
 * Serviço de aplicação principal para o programa COBOL BDS1001.
 * Orquestra a leitura do arquivo de vendas, o processamento dos dados
 * com quebras de controle e a geração do relatório de vendas sumarizado.
 *
 * @author COBOL to Java 21 Converter
 * @version 1.0
 */
public class Bds1001ApplicationService {

    // Nomes de arquivos lógicos, podem ser configurados externamente.
    private static final String SALES_FILE_PATH = "sales.dat";
    private static final String SALES_REPORT_PATH = "sales_report.rpt";

    /**
     * Ponto de entrada da aplicação.
     * Instancia o serviço de aplicação e executa o processo.
     *
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        Bds1001ApplicationService app = new Bds1001ApplicationService();
        app.run();
    }

    /**
     * Orquestra o fluxo de alto nível do processo de geração de relatório.
     * Corresponde ao parágrafo '0000-Mainline' no COBOL.
     */
    public void run() {
        System.out.println("Iniciando processamento do relatório de vendas...");

        try (
            SalesFileReader salesFileReader = new SalesFileReader(SALES_FILE_PATH);
            SalesReportWriter salesReportWriter = new SalesReportWriter(SALES_REPORT_PATH)
        ) {
            // 1. BOJ (Beginning of Job) - Inicialização
            salesReportWriter.writeHeaders();

            // 2. Process - Lógica principal de negócio
            SalesProcessingService processingService = new SalesProcessingService(salesFileReader, salesReportWriter);
            processingService.processSalesData();

            // 3. EOJ (End of Job) - Finalização já tratada pelo serviço de processamento

        } catch (IOException e) {
            System.err.println("Erro fatal durante o processamento de arquivos: " + e.getMessage());
            // Em um app real, usaríamos um logger e talvez um tratamento de erro mais robusto.
        }

        System.out.println("Processamento concluído. Relatório gerado em: " + SALES_REPORT_PATH);
    }
}

/**
 * Serviço de domínio responsável pela lógica de negócio principal:
 * o processamento de quebra de controle de três níveis (Estado, Filial, Vendedor).
 */
class SalesProcessingService {

    private final SalesFileReader reader;
    private final SalesReportWriter writer;

    /**
     * Construtor que injeta as dependências de I/O.
     * @param reader O leitor do arquivo de vendas.
     * @param writer O escritor do relatório de vendas.
     */
    public SalesProcessingService(SalesFileReader reader, SalesReportWriter writer) {
        this.reader = reader;
        this.writer = writer;
    }

    /**
     * Executa o loop principal de processamento de dados.
     * Corresponde aos parágrafos '2000-Process' e seus subparágrafos.
     * @throws IOException se ocorrer um erro de I/O.
     */
    public void processSalesData() throws IOException {
        Optional<SaleRecord> currentRecordOpt = reader.readNextRecord();
        if (currentRecordOpt.isEmpty()) {
            writer.writeFinalTotalLine(BigDecimal.ZERO); // Arquivo vazio, imprime total final zerado.
            return;
        }

        SaleRecord currentRecord = currentRecordOpt.get();
        SalesTotals totals = new SalesTotals();

        // Loop principal, corresponde a 'PERFORM UNTIL WS-SaleFile-EOF'
        while (currentRecord != null) {
            currentRecord = processState(currentRecord, totals);
        }

        // Corresponde a '3000-EOJ'
        writer.writeFinalTotalLine(totals.getFinalTotal());
    }

    /**
     * Processa todos os registros para um determinado estado.
     * Corresponde ao parágrafo '2100-SumSalesForState'.
     */
    private SaleRecord processState(SaleRecord currentRecord, SalesTotals totals) throws IOException {
        String currentStateName = currentRecord.stateName();
        totals.resetForNewState();
        writer.printBlankLine();

        while (currentRecord != null && currentStateName.equals(currentRecord.stateName())) {
            currentRecord = processBranch(currentRecord, totals);
        }

        writer.writeStateTotalLine(totals.getStateTotal());
        return currentRecord;
    }

    /**
     * Processa todos os registros para uma determinada filial dentro de um estado.
     * Corresponde ao parágrafo '2200-SumSalesForBranch'.
     */
    private SaleRecord processBranch(SaleRecord currentRecord, SalesTotals totals) throws IOException {
        String currentStateName = currentRecord.stateName();
        String currentBranchId = currentRecord.branchId();
        totals.resetForNewBranch();

        while (currentRecord != null &&
               currentStateName.equals(currentRecord.stateName()) &&
               currentBranchId.equals(currentRecord.branchId())) {
            currentRecord = processSalesperson(currentRecord, totals);
        }

        writer.writeBranchTotalLine(totals.getBranchTotal());
        return currentRecord;
    }

    /**
     * Processa todos os registros para um determinado vendedor dentro de uma filial.
     * Corresponde ao parágrafo '2200-SumSalesForBranch' (parte da lógica) e '2300-SumSalespersonSales'.
     */
    private SaleRecord processSalesperson(SaleRecord currentRecord, SalesTotals totals) throws IOException {
        String currentStateName = currentRecord.stateName();
        String currentBranchId = currentRecord.branchId();
        String currentSalespersonId = currentRecord.salespersonId();
        totals.resetForNewSalesperson();

        // Loop de acumulação, corresponde a '2300-SumSalespersonSales'
        while (currentRecord != null &&
               currentStateName.equals(currentRecord.stateName()) &&
               currentBranchId.equals(currentRecord.branchId()) &&
               currentSalespersonId.equals(currentRecord.salespersonId())) {

            totals.accumulate(currentRecord.valueOfSale());
            currentRecord = reader.readNextRecord().orElse(null); // Corresponde a '5000-Read-Sales-File'
        }

        writer.writeDetailLine(currentStateName, currentBranchId, currentSalespersonId, totals.getSalespersonTotal());
        return currentRecord;
    }
}

/**
 * Value Object que representa um único registro do arquivo de vendas (SalesRecord).
 * É imutável e sua identidade é definida por seus valores.
 *
 * @param stateName      Nome do estado (PIC X(14)).
 * @param branchId       ID da filial (PIC X(5)).
 * @param salespersonId  ID do vendedor (PIC X(6)).
 * @param valueOfSale    Valor da venda (PIC 9(4)V99).
 */
record SaleRecord(String stateName, String branchId, String salespersonId, BigDecimal valueOfSale) {

    /**
     * Cria um SaleRecord a partir de uma linha de texto de largura fixa.
     * @param line A linha do arquivo de dados.
     * @return Um novo objeto SaleRecord.
     * @throws IllegalArgumentException se a linha for inválida.
     */
    public static SaleRecord parse(String line) {
        if (line == null || line.length() < 31) {
            throw new IllegalArgumentException("Linha de entrada inválida ou curta demais.");
        }
        String state = line.substring(0, 14).trim();
        String branch = line.substring(14, 19).trim();
        String salesperson = line.substring(19, 25).trim();
        // O valor 9(4)V99 tem 6 dígitos no total. Ex: 123456 -> 1234.56
        BigDecimal value = new BigDecimal(line.substring(25, 31)).movePointLeft(2);

        return new SaleRecord(state, branch, salesperson, value);
    }
}

/**
 * Entidade de domínio (ou objeto de estado) que encapsula os totais acumulados
 * durante o processamento do relatório.
 * Corresponde às variáveis de total em WORKING-STORAGE.
 */
class SalesTotals {
    private BigDecimal salespersonTotal = BigDecimal.ZERO;
    private BigDecimal branchTotal = BigDecimal.ZERO;
    private BigDecimal stateTotal = BigDecimal.ZERO;
    private BigDecimal finalTotal = BigDecimal.ZERO;

    /**
     * Acumula um valor de venda em todos os níveis de totalização.
     * Corresponde à instrução 'ADD ValueOfSale TO ...' em '2300-SumSalespersonSales'.
     * @param amount O valor a ser adicionado.
     */
    public void accumulate(BigDecimal amount) {
        this.salespersonTotal = this.salespersonTotal.add(amount);
        this.branchTotal = this.branchTotal.add(amount);
        this.stateTotal = this.stateTotal.add(amount);
        this.finalTotal = this.finalTotal.add(amount);
    }

    public void resetForNewSalesperson() {
        this.salespersonTotal = BigDecimal.ZERO;
    }

    public void resetForNewBranch() {
        resetForNewSalesperson();
        this.branchTotal = BigDecimal.ZERO;
    }

    public void resetForNewState() {
        resetForNewBranch();
        this.stateTotal = BigDecimal.ZERO;
    }

    // Getters
    public BigDecimal getSalespersonTotal() { return salespersonTotal; }
    public BigDecimal getBranchTotal() { return branchTotal; }
    public BigDecimal getStateTotal() { return stateTotal; }
    public BigDecimal getFinalTotal() { return finalTotal; }
}

/**
 * Classe de infraestrutura responsável por ler e parsear o arquivo de vendas.
 * Encapsula os detalhes de I/O do arquivo de entrada.
 */
class SalesFileReader implements AutoCloseable {
    private final BufferedReader reader;

    public SalesFileReader(String filePath) throws IOException {
        this.reader = new BufferedReader(new FileReader(filePath));
    }

    /**
     * Lê a próxima linha do arquivo e a converte em um SaleRecord.
     * Corresponde ao parágrafo '5000-Read-Sales-File'.
     * @return Um Optional contendo o SaleRecord, ou vazio se o fim do arquivo for alcançado.
     * @throws IOException se ocorrer um erro de leitura.
     */
    public Optional<SaleRecord> readNextRecord() throws IOException {
        String line = reader.readLine();
        if (line == null) {
            return Optional.empty(); // AT END
        }
        return Optional.of(SaleRecord.parse(line));
    }

    @Override
    public void close() throws IOException {
        if (reader != null) {
            reader.close();
        }
    }
}

/**
 * Classe de infraestrutura responsável por escrever e formatar o relatório de vendas.
 * Encapsula os detalhes de I/O e a lógica de formatação do arquivo de saída.
 */
class SalesReportWriter implements AutoCloseable {
    private final BufferedWriter writer;
    private final ReportFormatter formatter = new ReportFormatter();

    // Controla a supressão de campos no relatório
    private boolean isFirstDetailInState = true;
    private boolean isFirstDetailInBranch = true;

    public SalesReportWriter(String filePath) throws IOException {
        this.writer = new BufferedWriter(new FileWriter(filePath));
    }

    /**
     * Escreve os cabeçalhos fixos do relatório.
     * Corresponde à parte de escrita do parágrafo '1000-BOJ'.
     */
    public void writeHeaders() throws IOException {
        writer.write(formatter.formatReportHeader());
        writer.newLine();
        writer.newLine();
        writer.write(formatter.formatSubjectHeader());
        writer.newLine();
    }

    /**
     * Escreve uma linha de detalhe (total por vendedor).
     * Gerencia a lógica de supressão para nome do estado e ID da filial.
     */
    public void writeDetailLine(String state, String branch, String salesperson, BigDecimal total) throws IOException {
        String stateToPrint = isFirstDetailInState ? state : "";
        String branchToPrint = isFirstDetailInBranch ? branch : "";

        writer.write(formatter.formatDetailLine(stateToPrint, branchToPrint, salesperson, total));
        writer.newLine();

        isFirstDetailInState = false;
        isFirstDetailInBranch = false;
    }

    /**
     * Escreve a linha de total da filial.
     */
    public void writeBranchTotalLine(BigDecimal total) throws IOException {
        writer.write(formatter.formatBranchTotalLine(total));
        writer.newLine();
        isFirstDetailInBranch = true; // Reseta para a próxima filial
    }

    /**
     * Escreve a linha de total do estado.
     */
    public void writeStateTotalLine(BigDecimal total) throws IOException {
        writer.write(formatter.formatStateTotalLine(total));
        writer.newLine();
        isFirstDetailInState = true; // Reseta para o próximo estado
    }

    /**
     * Escreve a linha de total final do relatório.
     */
    public void writeFinalTotalLine(BigDecimal total) throws IOException {
        writer.write(formatter.formatFinalTotalLine(total));
        writer.newLine();
    }

    /**
     * Escreve uma linha em branco, usada entre os grupos de estado.
     */
    public void printBlankLine() throws IOException {
        writer.newLine();
    }

    @Override
    public void close() throws IOException {
        if (writer != null) {
            writer.close();
        }
    }

    /**
     * Classe auxiliar interna para centralizar toda a lógica de formatação de strings do relatório.
     */
    private static class ReportFormatter {
        private final DecimalFormat salespersonBranchFormat = new DecimalFormat("$##,##0.00");
        private final DecimalFormat stateFormat = new DecimalFormat("$$#,###,##0.00");
        private final DecimalFormat finalFormat = new DecimalFormat("$$$#,###,##0.00");

        public String formatReportHeader() {
            return "        Electronics2Go Sales Report";
        }

        public String formatSubjectHeader() {
            return "State Name      Branch  SalesId  SalesTotal";
        }

        public String formatDetailLine(String state, String branch, String salesperson, BigDecimal total) {
            // Formato: State(14) BB Branch(5) BBBB Salesperson(6) BB Total(10)
            return String.format("%-14s  %-5s    %-6s  %10s",
                state,
                branch,
                salesperson,
                salespersonBranchFormat.format(total));
        }

        public String formatBranchTotalLine(BigDecimal total) {
            return String.format("%43s%12s",
                "                         Branch Total:    ",
                salespersonBranchFormat.format(total));
        }

        public String formatStateTotalLine(BigDecimal total) {
            return String.format("%40s%15s",
                "                         State Total :  ",
                stateFormat.format(total));
        }

        public String formatFinalTotalLine(BigDecimal total) {
            return String.format("%39s%16s",
                "                         Final Total :",
                finalFormat.format(total));
        }
    }
}