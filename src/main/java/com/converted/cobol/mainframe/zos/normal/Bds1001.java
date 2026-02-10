// TODO: O método main aparenta conter lógica de negócio ou não delegar claramente para o serviço de aplicação (Bds1001ApplicationService). Considere mover regras para serviços de aplicação/domínio e manter main como apenas bootstrap.
package com.converted.cobol.mainframe.zos.normal;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.Closeable;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;

/**
 * Serviço de aplicação principal que orquestra a conversão e execução da lógica
 * do programa COBOL BDS1001.
 * <p>
 * Este serviço é responsável por inicializar os componentes de I/O e o serviço de domínio,
 * e então invocar o processo de geração de relatório.
 *
 * @see #run()
 * @see #main(String[])
 */
public class Bds1001ApplicationService {

    // Nomes dos arquivos de entrada e saída. Modifique se necessário.
    private static final String INPUT_FILE_PATH = "sales.dat";
    private static final String OUTPUT_FILE_PATH = "sales_report.txt";

    private final SalesReportService salesReportService;

    /**
     * Constrói o serviço de aplicação, inicializando os serviços de domínio necessários.
     */
    public Bds1001ApplicationService() {
        this.salesReportService = new SalesReportService();
    }

    /**
     * Ponto de entrada da aplicação.
     * Instancia e executa o serviço de aplicação.
     *
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        System.out.println("Iniciando a execução do processo BDS1001...");
        try {
            new Bds1001ApplicationService().run();
            System.out.println("Processo concluído com sucesso.");
            System.out.println("Arquivo de entrada: " + INPUT_FILE_PATH);
            System.out.println("Relatório de saída: " + OUTPUT_FILE_PATH);
        } catch (Exception e) {
            System.err.println("Ocorreu um erro durante a execução: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Orquestra o fluxo de alto nível do programa, correspondendo ao parágrafo 0000-Mainline do COBOL.
     * 1. Abre os arquivos de entrada e saída.
     * 2. Invoca o serviço de domínio para processar os dados e gerar o relatório.
     * 3. Garante que os recursos (arquivos) sejam fechados ao final.
     */
    public void run() {
        // Usando try-with-resources para garantir o fechamento automático dos arquivos.
        try (
            SalesFileReader reader = new SalesFileReader(INPUT_FILE_PATH);
            SalesReportWriter writer = new SalesReportWriter(OUTPUT_FILE_PATH)
        ) {
            // Delega a lógica de negócio para o serviço de domínio.
            salesReportService.generateReport(reader, writer);
        } catch (IOException e) {
            // Lança uma exceção de tempo de execução para sinalizar falha na operação.
            throw new ApplicationRuntimeException("Falha ao processar arquivos.", e);
        }
    }
}

/**
 * Serviço de domínio responsável pela lógica de negócio principal: o processamento
 * de quebra de controle (Control Break) e a geração do relatório de vendas.
 * <p>
 * Esta classe encapsula o estado do processamento, como os totalizadores e as
 * chaves de quebra anteriores, espelhando a lógica dos parágrafos da PROCEDURE DIVISION.
 */
class SalesReportService {

    /**
     * Método principal que executa a lógica de geração do relatório.
     * Corresponde à sequência de PERFORM em 0000-Mainline.
     *
     * @param reader O leitor do arquivo de vendas.
     * @param writer O escritor do arquivo de relatório.
     * @throws IOException Se ocorrer um erro de I/O.
     */
    public void generateReport(SalesFileReader reader, SalesReportWriter writer) throws IOException {
        // 1000-BOJ: Beginning of Job
        writer.writeReportHeader();
        writer.writeSubjectHeader();

        if (!reader.hasNext()) {
            // Arquivo de entrada vazio, finaliza o relatório com totais zerados.
            writer.writeFinalTotal(BigDecimal.ZERO);
            return;
        }

        // 2000-Process: Inicia o processamento com o primeiro registro.
        ControlBreakProcessor processor = new ControlBreakProcessor(writer);
        reader.forEachRemaining(processor::processRecord);

        // 3000-EOJ: End of Job
        processor.finalizeReport();
    }

    /**
     * Classe interna que gerencia o estado e a lógica da quebra de controle.
     * Isso evita que a classe SalesReportService tenha estado mutável, delegando
     * a complexidade para este processador.
     */
    private static class ControlBreakProcessor {
        private final SalesReportWriter writer;

        // Acumuladores, correspondentes às variáveis em WORKING-STORAGE
        private BigDecimal salespersonTotal = BigDecimal.ZERO;
        private BigDecimal branchTotal = BigDecimal.ZERO;
        private BigDecimal stateTotal = BigDecimal.ZERO;
        private BigDecimal finalTotal = BigDecimal.ZERO;

        // Chaves de controle anteriores para detectar quebras
        private String prevStateName = "";
        private String prevBranchId = "";
        private String prevSalespersonId = "";

        private boolean isFirstRecord = true;
        private boolean suppressStateName = false;
        private boolean suppressBranchId = false;

        public ControlBreakProcessor(SalesReportWriter writer) {
            this.writer = writer;
        }

        /**
         * Processa um único registro de venda, verificando por quebras de controle.
         *
         * @param currentRecord O registro de venda atual.
         */
        public void processRecord(SalesRecord currentRecord) {
            if (isFirstRecord) {
                initializeControlKeys(currentRecord);
                isFirstRecord = false;
            }

            // Verifica as quebras de controle, do nível mais alto para o mais baixo.
            if (!currentRecord.stateName().equals(prevStateName)) {
                performStateBreak();
            } else if (!currentRecord.branchId().equals(prevBranchId)) {
                performBranchBreak();
            } else if (!currentRecord.salespersonId().equals(prevSalespersonId)) {
                performSalespersonBreak();
            }

            // 2300-SumSalespersonSales: Acumula os totais.
            accumulateTotals(currentRecord.saleValue());
        }

        /**
         * Finaliza o relatório, processando as quebras de controle para o último grupo de registros.
         * Corresponde ao parágrafo 3000-EOJ.
         */
        public void finalizeReport() throws IOException {
            if (!isFirstRecord) { // Garante que o relatório não está vazio
                performStateBreak(); // Dispara a cascata de quebras para o último grupo
            }
            writer.writeFinalTotal(finalTotal);
        }

        /**
         * Acumula o valor da venda em todos os níveis de totalização.
         *
         * @param saleValue O valor da venda a ser adicionado.
         */
        private void accumulateTotals(BigDecimal saleValue) {
            this.salespersonTotal = this.salespersonTotal.add(saleValue);
            this.branchTotal = this.branchTotal.add(saleValue);
            this.stateTotal = this.stateTotal.add(saleValue);
            this.finalTotal = this.finalTotal.add(saleValue);
        }

        /**
         * Lógica executada quando ocorre uma quebra no vendedor.
         * Corresponde ao final do loop 2200-SumSalesForBranch.
         */
        private void performSalespersonBreak() {
            writer.writeDetailLine(
                suppressStateName ? "" : prevStateName,
                suppressBranchId ? "" : prevBranchId,
                prevSalespersonId,
                salespersonTotal
            );

            // Prepara para a próxima linha dentro do mesmo grupo de filial/estado
            suppressStateName = true;
            suppressBranchId = true;

            // Zera o totalizador do nível atual
            salespersonTotal = BigDecimal.ZERO;
        }

        /**
         * Lógica executada quando ocorre uma quebra na filial.
         * Corresponde ao final do loop 2100-SumSalesForState.
         */
        private void performBranchBreak() {
            performSalespersonBreak(); // Quebra de nível inferior sempre ocorre
            writer.writeBranchTotal(branchTotal);
            writer.writeEmptyLine(); // Adiciona linha em branco entre grupos de filiais

            // Prepara para o próximo grupo de filial
            suppressBranchId = false;

            // Zera o totalizador do nível atual
            branchTotal = BigDecimal.ZERO;
        }

        /**
         * Lógica executada quando ocorre uma quebra no estado.
         * Corresponde ao final do loop 2000-Process.
         */
        private void performStateBreak() {
            performBranchBreak(); // Quebra de nível inferior sempre ocorre
            writer.writeStateTotal(stateTotal);

            // Prepara para o próximo grupo de estado
            suppressStateName = false;

            // Zera o totalizador do nível atual
            stateTotal = BigDecimal.ZERO;
        }

        /**
         * Inicializa ou atualiza as chaves de controle com os valores do registro atual.
         *
         * @param record O registro de venda atual.
         */
        private void initializeControlKeys(SalesRecord record) {
            this.prevStateName = record.stateName();
            this.prevBranchId = record.branchId();
            this.prevSalespersonId = record.salespersonId();
        }
    }
}

/**
 * Value Object que representa um único registro do arquivo de vendas (SalesFile).
 * É imutável, garantindo a integridade dos dados após a leitura.
 *
 * @param stateName     Nome do estado (PIC X(14)).
 * @param branchId      ID da filial (PIC X(5)).
 * @param salespersonId ID do vendedor (PIC X(6)).
 * @param saleValue     Valor da venda (PIC 9(4)V99).
 */
record SalesRecord(String stateName, String branchId, String salespersonId, BigDecimal saleValue) {
    /**
     * Cria um SalesRecord a partir de uma linha de texto do arquivo de entrada.
     *
     * @param line A linha de 27 caracteres do arquivo.
     * @return Uma nova instância de SalesRecord.
     * @throws CobolFormatException se a linha for inválida.
     */
    public static SalesRecord fromString(String line) {
        if (line == null || line.length() < 27) {
            throw new CobolFormatException("Linha de entrada inválida ou curta demais: " + line);
        }
        try {
            String state = line.substring(0, 14).trim();
            String branch = line.substring(14, 19).trim();
            String salesperson = line.substring(19, 25).trim();
            // PIC 9(4)V99 significa 6 dígitos, com 2 casas decimais.
            String valueStr = line.substring(25, 31);
            BigDecimal value = new BigDecimal(valueStr).movePointLeft(2);

            return new SalesRecord(state, branch, salesperson, value);
        } catch (NumberFormatException | StringIndexOutOfBoundsException e) {
            throw new CobolFormatException("Erro ao parsear a linha: '" + line + "'", e);
        }
    }
}

/**
 * Classe auxiliar para leitura e parsing do arquivo de vendas (SalesFile).
 * Implementa um Iterator para facilitar o processamento em stream.
 * Abstrai os detalhes de I/O do arquivo de entrada.
 */
class SalesFileReader implements Iterator<SalesRecord>, Closeable {
    private final BufferedReader reader;
    private String nextLine;

    /**
     * Constrói o leitor de arquivo.
     *
     * @param filePath O caminho para o arquivo de vendas.
     * @throws IOException Se o arquivo não puder ser aberto.
     */
    public SalesFileReader(String filePath) throws IOException {
        this.reader = new BufferedReader(new FileReader(filePath));
        // 5000-Read-Sales-File: Realiza a leitura inicial (priming read).
        this.nextLine = this.reader.readLine();
    }

    @Override
    public boolean hasNext() {
        return this.nextLine != null;
    }

    @Override
    public SalesRecord next() {
        if (!hasNext()) {
            throw new NoSuchElementException("Não há mais registros no arquivo de vendas.");
        }
        String lineToProcess = this.nextLine;
        try {
            // 5000-Read-Sales-File: Lê a próxima linha para a iteração seguinte.
            this.nextLine = this.reader.readLine();
        } catch (IOException e) {
            throw new ApplicationRuntimeException("Falha ao ler o arquivo de vendas.", e);
        }
        return SalesRecord.fromString(lineToProcess);
    }

    @Override
    public void close() throws IOException {
        if (reader != null) {
            reader.close();
        }
    }
}

/**
 * Classe auxiliar para escrever o relatório de vendas formatado (SalesReport).
 * Encapsula a lógica de formatação de linhas e a escrita no arquivo de saída.
 */
class SalesReportWriter implements Closeable {
    private final BufferedWriter writer;

    // Formatadores para valores monetários, espelhando as PICTURES do COBOL.
    private final DecimalFormat salespersonTotalFormat = new DecimalFormat("$##,##0.00");
    private final DecimalFormat branchTotalFormat = new DecimalFormat("$###,##0.00");
    private final DecimalFormat stateTotalFormat = new DecimalFormat("$$#,###,##0.00");
    private final DecimalFormat finalTotalFormat = new DecimalFormat("$$$#,###,##0.00");

    public SalesReportWriter(String filePath) throws IOException {
        this.writer = new BufferedWriter(new FileWriter(filePath));
    }

    // Corresponde a 'WRITE PrintLine FROM ReportHeading'
    public void writeReportHeader() throws IOException {
        writer.write("        Electronics2Go Sales Report");
        writer.newLine();
    }

    // Corresponde a 'WRITE PrintLine FROM SubjectHeading'
    public void writeSubjectHeader() throws IOException {
        writer.newLine(); // AFTER ADVANCING 2 LINES (1 from header, 1 here)
        writer.write("State Name      Branch  SalesId  SalesTotal");
        writer.newLine();
    }

    // Corresponde a 'WRITE PrintLine FROM DetailLine'
    public void writeDetailLine(String state, String branch, String salesperson, BigDecimal total) {
        // Formatação para alinhar colunas, similar ao layout do COBOL.
        String formattedTotal = String.format("%12s", salespersonTotalFormat.format(total));
        String line = String.format("%-14s  %-5s   %-6s   %s",
            state,
            branch,
            salesperson,
            formattedTotal
        );
        writeLine(line);
    }

    // Corresponde a 'WRITE PrintLine FROM BranchTotalLine'
    public void writeBranchTotal(BigDecimal total) {
        String formattedTotal = branchTotalFormat.format(total);
        String line = String.format("%43s%s", "                         Branch Total:    ", formattedTotal);
        writeLine(line);
    }

    // Corresponde a 'WRITE PrintLine FROM StateTotalLine'
    public void writeStateTotal(BigDecimal total) {
        String formattedTotal = stateTotalFormat.format(total);
        String line = String.format("%40s%s", "                         State Total :  ", formattedTotal);
        writeLine(line);
    }

    // Corresponde a 'WRITE PrintLine FROM FinalTotalLine'
    public void writeFinalTotal(BigDecimal total) throws IOException {
        String formattedTotal = finalTotalFormat.format(total);
        String line = String.format("%39s%s", "                         Final Total :", formattedTotal);
        writeLine(line);
    }

    public void writeEmptyLine() {
        writeLine("");
    }

    private void writeLine(String line) {
        try {
            writer.write(line);
            writer.newLine();
        } catch (IOException e) {
            throw new ApplicationRuntimeException("Falha ao escrever no relatório.", e);
        }
    }

    @Override
    public void close() throws IOException {
        if (writer != null) {
            writer.close();
        }
    }
}

/**
 * Exceção personalizada para erros de parsing de formato de arquivo.
 */
class CobolFormatException extends RuntimeException {
    public CobolFormatException(String message) {
        super(message);
    }

    public CobolFormatException(String message, Throwable cause) {
        super(message, cause);
    }
}

/**
 * Exceção de tempo de execução genérica para a aplicação.
 */
class ApplicationRuntimeException extends RuntimeException {
    public ApplicationRuntimeException(String message, Throwable cause) {
        super(message, cause);
    }
}