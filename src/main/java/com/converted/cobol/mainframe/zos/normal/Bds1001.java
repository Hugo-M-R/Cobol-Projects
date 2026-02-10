package com.converted.cobol.mainframe.zos.normal;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.DecimalFormat;
import java.util.Optional;

/**
 * Serviço de aplicação principal que orquestra o processamento do relatório de vendas,
 * substituindo o programa COBOL BDS1001.
 * <p>
 * Este serviço gerencia o fluxo de alto nível: inicialização, leitura de dados,
 * processamento de quebra de controle em múltiplos níveis (estado, filial, vendedor)
 * e geração do relatório final.
 * </p>
 *
 * @see <a href="BDS1001.cobol">BDS1001</a>
 */
public class Bds1001ApplicationService {

    // Constantes para os nomes dos arquivos, facilitando a configuração.
    // Corresponde a 'ASSIGN TO' na FILE-CONTROL.
    private static final String SALES_FILE_PATH = "SALEFILE.dat";
    private static final String SALES_REPORT_PATH = "SALERPT.rpt";

    // Campos que mantêm o estado do processamento do lote.
    private SalesFileReader salesFileReader;
    private SalesReportWriter salesReportWriter;
    private SalesTotals totals;
    private SalesRecord currentRecord;

    /**
     * Ponto de entrada da aplicação Java.
     * Apenas instancia e executa o serviço de aplicação, mantendo a lógica de negócio
     * fora do método `main`.
     *
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        System.out.println("Iniciando a conversão do programa COBOL BDS1001...");
        try {
            new Bds1001ApplicationService().run();
            System.out.println("Processo concluído com sucesso. Relatório gerado em: " + SALES_REPORT_PATH);
        } catch (IOException e) {
            System.err.println("Ocorreu um erro durante o processamento: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Orquestra a execução do processo de relatório de vendas.
     * Este método é análogo à PROCEDURE DIVISION -> 0000-Mainline.
     *
     * @throws IOException se ocorrer um erro de I/O durante a leitura ou escrita dos arquivos.
     */
    public void run() throws IOException {
        // Usando try-with-resources para garantir que os arquivos sejam fechados automaticamente.
        // Análogo a OPEN e CLOSE no COBOL.
        try (SalesFileReader reader = new SalesFileReader(SALES_FILE_PATH);
             SalesReportWriter writer = new SalesReportWriter(SALES_REPORT_PATH)) {

            this.salesFileReader = reader;
            this.salesReportWriter = writer;
            this.totals = new SalesTotals();

            // Corresponde a 1000-BOJ (Beginning of Job)
            initializeProcessing();

            // Se o arquivo de entrada estiver vazio, finaliza com o total zerado.
            if (this.currentRecord == null) {
                finalizeProcessing();
                return;
            }

            // Corresponde a 2000-Process: O loop principal que processa o arquivo até o fim.
            while (this.currentRecord != null) {
                processStateBreak();
            }

            // Corresponde a 3000-EOJ (End of Job)
            finalizeProcessing();
        }
    }

    /**
     * Inicializa o processo, escreve os cabeçalhos do relatório e realiza a primeira leitura do arquivo.
     * Corresponde ao parágrafo 1000-BOJ.
     */
    private void initializeProcessing() throws IOException {
        salesReportWriter.writeHeaders();
        readNextRecord(); // Primeira leitura, análogo a 'PERFORM 5000-Read-Sales-File'.
    }

    /**
     * Processa todos os registros para um determinado estado (quebra de controle de nível 1).
     * Este método gerencia o loop para um estado, acumulando totais e invocando o processamento
     * para o próximo nível (filial).
     * Corresponde ao loop dentro de 2000-Process e ao parágrafo 2100-SumSalesForState.
     */
    private void processStateBreak() throws IOException {
        final String currentStateName = currentRecord.stateName();
        totals.resetStateTotal();
        salesReportWriter.writeEmptyLine();

        // Loop para processar todas as filiais dentro do estado atual.
        while (currentRecord != null && currentStateName.equals(currentRecord.stateName())) {
            processBranchBreak(currentStateName);
        }

        salesReportWriter.writeStateTotalLine(totals.getStateTotal());
    }

    /**
     * Processa todos os registros para uma determinada filial dentro de um estado (quebra de controle de nível 2).
     * Corresponde ao parágrafo 2100-SumSalesForState e 2200-SumSalesForBranch.
     *
     * @param currentStateName O nome do estado atual para a verificação da quebra de controle.
     */
    private void processBranchBreak(String currentStateName) throws IOException {
        final String currentBranchId = currentRecord.branchId();
        totals.resetBranchTotal();

        boolean isFirstRecordInBranch = true;

        // Loop para processar todos os vendedores dentro da filial atual.
        while (currentRecord != null &&
               currentStateName.equals(currentRecord.stateName()) &&
               currentBranchId.equals(currentRecord.branchId())) {
            processSalespersonBreak(currentStateName, currentBranchId, isFirstRecordInBranch);
            isFirstRecordInBranch = false; // Após o primeiro vendedor, os próximos não são mais o primeiro.
        }

        salesReportWriter.writeBranchTotalLine(totals.getBranchTotal());
    }

    /**
     * Processa todos os registros para um determinado vendedor (quebra de controle de nível 3).
     * Acumula as vendas para o vendedor e, ao final, imprime a linha de detalhe.
     * Corresponde aos parágrafos 2200-SumSalesForBranch e 2300-SumSalespersonSales.
     *
     * @param currentStateName O nome do estado atual.
     * @param currentBranchId O ID da filial atual.
     * @param isFirstRecordInBranch Flag para controlar a supressão de impressão do nome do estado e filial.
     */
    private void processSalespersonBreak(String currentStateName, String currentBranchId, boolean isFirstRecordInBranch) throws IOException {
        final String currentSalespersonId = currentRecord.salespersonId();
        totals.resetSalespersonTotal();

        // Loop para acumular todas as vendas do vendedor atual.
        // Corresponde ao loop em 2200 que chama 2300.
        while (currentRecord != null &&
               currentStateName.equals(currentRecord.stateName()) &&
               currentBranchId.equals(currentRecord.branchId()) &&
               currentSalespersonId.equals(currentRecord.salespersonId())) {

            // Corresponde a 2300-SumSalespersonSales
            totals.accumulate(currentRecord.valueOfSale());
            readNextRecord();
        }

        // A supressão do estado e da filial só não ocorre no primeiro registro do grupo.
        boolean suppressState = !isFirstRecordInBranch;
        boolean suppressBranch = !isFirstRecordInBranch;

        salesReportWriter.writeDetailLine(
            currentStateName,
            currentBranchId,
            currentSalespersonId,
            totals.getSalespersonTotal(),
            suppressState,
            suppressBranch
        );
    }

    /**
     * Finaliza o processo, escrevendo a linha de total geral.
     * Corresponde ao parágrafo 3000-EOJ.
     */
    private void finalizeProcessing() throws IOException {
        salesReportWriter.writeFinalTotalLine(totals.getFinalTotal());
    }

    /**
     * Lê o próximo registro do arquivo de vendas e atualiza o estado `currentRecord`.
     * Corresponde ao parágrafo 5000-Read-Sales-File.
     */
    private void readNextRecord() throws IOException {
        this.currentRecord = salesFileReader.readNextRecord().orElse(null);
    }
}

/**
 * Value Object que representa um único registro do arquivo de vendas (SalesRecord).
 * Imutável e com semântica de valor.
 *
 * @param stateName     Nome do estado (PIC X(14)).
 * @param branchId      ID da filial (PIC X(5)).
 * @param salespersonId ID do vendedor (PIC X(6)).
 * @param valueOfSale   Valor da venda (PIC 9(4)V99).
 */
record SalesRecord(String stateName, String branchId, String salespersonId, BigDecimal valueOfSale) {
}

/**
 * Entidade (ou objeto de estado) que encapsula a lógica de acumulação de totais de vendas.
 * Corresponde às variáveis de total na WORKING-STORAGE SECTION.
 */
class SalesTotals {
    private BigDecimal salespersonTotal = BigDecimal.ZERO;
    private BigDecimal branchTotal = BigDecimal.ZERO;
    private BigDecimal stateTotal = BigDecimal.ZERO;
    private BigDecimal finalTotal = BigDecimal.ZERO;

    /**
     * Acumula um valor de venda em todos os níveis de totalização.
     * Corresponde à instrução 'ADD ValueOfSale TO ...' em 2300-SumSalespersonSales.
     *
     * @param amount O valor da venda a ser adicionado.
     */
    public void accumulate(BigDecimal amount) {
        this.salespersonTotal = this.salespersonTotal.add(amount);
        this.branchTotal = this.branchTotal.add(amount);
        this.stateTotal = this.stateTotal.add(amount);
        this.finalTotal = this.finalTotal.add(amount);
    }

    public void resetSalespersonTotal() {
        this.salespersonTotal = BigDecimal.ZERO;
    }

    public void resetBranchTotal() {
        this.branchTotal = BigDecimal.ZERO;
    }

    public void resetStateTotal() {
        this.stateTotal = BigDecimal.ZERO;
    }

    public BigDecimal getSalespersonTotal() {
        return salespersonTotal;
    }

    public BigDecimal getBranchTotal() {
        return branchTotal;
    }

    public BigDecimal getStateTotal() {
        return stateTotal;
    }

    public BigDecimal getFinalTotal() {
        return finalTotal;
    }
}

/**
 * Classe de infraestrutura responsável pela leitura e parsing do arquivo de vendas.
 * Encapsula os detalhes de I/O, separando-os da lógica de negócio.
 * Corresponde à 'FILE-CONTROL' e 'FILE SECTION' para SalesFile.
 */
class SalesFileReader implements AutoCloseable {
    private final BufferedReader reader;

    public SalesFileReader(String filePath) throws IOException {
        this.reader = Files.newBufferedReader(Paths.get(filePath));
    }

    /**
     * Lê a próxima linha do arquivo e a converte em um objeto SalesRecord.
     * Retorna um Optional vazio no final do arquivo (AT END).
     *
     * @return Um Optional contendo o próximo SalesRecord, ou vazio se o arquivo terminou.
     * @throws IOException se ocorrer um erro de leitura.
     */
    public Optional<SalesRecord> readNextRecord() throws IOException {
        String line = reader.readLine();
        if (line == null) {
            return Optional.empty(); // Fim do arquivo (EOF)
        }
        return Optional.of(parseLine(line));
    }

    /**
     * Converte uma linha de texto do arquivo em um objeto SalesRecord.
     * A lógica de substring é baseada nos tamanhos dos campos (PIC) do COBOL.
     *
     * @param line A linha lida do arquivo.
     * @return O objeto SalesRecord populado.
     */
    private SalesRecord parseLine(String line) {
        // Garante que a linha tenha o tamanho esperado para evitar exceções.
        String paddedLine = String.format("%-31s", line);

        String stateName = paddedLine.substring(0, 14).trim();
        String branchId = paddedLine.substring(14, 19).trim();
        String salespersonId = paddedLine.substring(19, 25).trim();

        // PIC 9(4)V99 significa 6 dígitos no total, com 2 casas decimais implícitas.
        String saleValueStr = paddedLine.substring(25, 31);
        BigDecimal valueOfSale = new BigDecimal(saleValueStr).divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);

        return new SalesRecord(stateName, branchId, salespersonId, valueOfSale);
    }

    @Override
    public void close() throws IOException {
        if (reader != null) {
            reader.close();
        }
    }
}

/**
 * Classe de infraestrutura responsável pela escrita e formatação do relatório de vendas.
 * Encapsula os detalhes de I/O e formatação, correspondendo às definições de linhas de impressão
 * na WORKING-STORAGE e às instruções WRITE na PROCEDURE DIVISION.
 */
class SalesReportWriter implements AutoCloseable {
    private final BufferedWriter writer;

    // Formatadores para os valores monetários, replicando as máscaras PIC do COBOL.
    private final DecimalFormat salespersonTotalFormat = new DecimalFormat("$##,##0.00");
    private final DecimalFormat branchTotalFormat = new DecimalFormat("$##,##0.00");
    private final DecimalFormat stateTotalFormat = new DecimalFormat("$#,###,##0.00");
    private final DecimalFormat finalTotalFormat = new DecimalFormat("$##,###,##0.00");

    public SalesReportWriter(String filePath) throws IOException {
        this.writer = Files.newBufferedWriter(Paths.get(filePath));
    }

    /**
     * Escreve os cabeçalhos fixos do relatório.
     * Corresponde a 'WRITE PrintLine FROM ReportHeading' e 'SubjectHeading'.
     */
    public void writeHeaders() throws IOException {
        writeLine("        Electronics2Go Sales Report");
        writeLine(""); // Linha em branco
        writeLine("State Name      Branch  SalesId  SalesTotal");
    }

    /**
     * Escreve uma linha de detalhe para o total de um vendedor.
     * Implementa a lógica de supressão de campos (análogo a '88 Suppress...').
     *
     * @param stateName      Nome do estado.
     * @param branchId       ID da filial.
     * @param salespersonId  ID do vendedor.
     * @param total          Total de vendas do vendedor.
     * @param suppressState  Se true, imprime espaços no lugar do nome do estado.
     * @param suppressBranch Se true, imprime espaços no lugar do ID da filial.
     */
    public void writeDetailLine(String stateName, String branchId, String salespersonId, BigDecimal total, boolean suppressState, boolean suppressBranch) throws IOException {
        String stateToPrint = suppressState ? "" : stateName;
        String branchToPrint = suppressBranch ? "" : branchId;

        String formattedLine = String.format("%-14s  %-5s    %-6s      %10s",
            stateToPrint,
            branchToPrint,
            salespersonId,
            salespersonTotalFormat.format(total)
        );
        writeLine(formattedLine);
    }

    /**
     * Escreve a linha de total para uma filial.
     */
    public void writeBranchTotalLine(BigDecimal total) throws IOException {
        String formattedLine = String.format("%43s%12s",
            "                         Branch Total:    ",
            branchTotalFormat.format(total)
        );
        writeLine(formattedLine);
    }

    /**
     * Escreve a linha de total para um estado.
     */
    public void writeStateTotalLine(BigDecimal total) throws IOException {
        String formattedLine = String.format("%40s%15s",
            "                         State Total :  ",
            stateTotalFormat.format(total)
        );
        writeLine(formattedLine);
    }

    /**
     * Escreve a linha de total geral.
     */
    public void writeFinalTotalLine(BigDecimal total) throws IOException {
        String formattedLine = String.format("%39s%16s",
            "                         Final Total :",
            finalTotalFormat.format(total)
        );
        writeLine(formattedLine);
    }

    /**
     * Escreve uma linha em branco no relatório, usada para espaçamento.
     */
    public void writeEmptyLine() throws IOException {
        writeLine("");
    }

    private void writeLine(String line) throws IOException {
        writer.write(line);
        writer.newLine();
    }

    @Override
    public void close() throws IOException {
        if (writer != null) {
            writer.close();
        }
    }
}