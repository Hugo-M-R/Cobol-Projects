package com.converted.cobol.mainframe.zos.normal;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.DecimalFormat;
import java.util.List;
import java.util.stream.Collectors;

// =====================================================================================
// 1. APPLICATION LAYER
// =====================================================================================

/**
 * Serviço de aplicação principal que orquestra o fluxo do programa COBOL ODS0001.
 * Responsável por coordenar a leitura, processamento e escrita dos dados,
 * substituindo o parágrafo '0000-Mainline' do COBOL.
 */
public class Ods0001ApplicationService {

    // Nomes de arquivos hardcoded como no JCL/ASSIGN original.
    private static final String INPUT_FILE_PATH = "acctrec.dat.txt";
    private static final String OUTPUT_FILE_PATH = "AccRpt.rpt";

    private final AccountReportMapper accountReportMapper;

    /**
     * Constrói o serviço de aplicação, injetando suas dependências.
     */
    public Ods0001ApplicationService() {
        // Em um framework real (ex: Spring), isso seria injetado.
        this.accountReportMapper = new AccountReportMapper();
    }

    /**
     * Ponto de entrada para a execução do processo.
     * Orquestra as etapas de inicialização, processamento e finalização.
     */
    public void run() {
        // O bloco try-with-resources substitui '1000-Begin-Job' (OPEN) e '3000-End-Job' (CLOSE).
        try (
            AccountRecordReader reader = new AccountRecordReader(INPUT_FILE_PATH);
            AccountReportWriter writer = new AccountReportWriter(OUTPUT_FILE_PATH)
        ) {
            System.out.println("Processamento iniciado...");
            processRecords(reader, writer);
            System.out.println("Processamento concluído com sucesso. Relatório gerado em: " + OUTPUT_FILE_PATH);

        } catch (IOException e) {
            // Substitui a lógica de verificação de FILE STATUS e 'DISPLAY ERROR'.
            System.err.println("** ERRO CRÍTICO **: Falha na operação de arquivo.");
            System.err.println("Detalhes: " + e.getMessage());
            // Em uma aplicação real, usaríamos um logger e talvez um código de saída diferente.
            System.exit(1);
        }
    }

    /**
     * Executa o loop principal de processamento, lendo, transformando e escrevendo cada registro.
     * Corresponde ao parágrafo '2000-Process' do COBOL.
     *
     * @param reader O leitor do arquivo de entrada.
     * @param writer O escritor do arquivo de saída.
     */
    private void processRecords(AccountRecordReader reader, AccountReportWriter writer) throws IOException {
        // A leitura inicial é tratada pelo stream. O loop 'PERFORM UNTIL WS-AcctRec-EOF'
        // é substituído por um processamento de stream, que é mais idiomático em Java.
        List<AccountRecord> records = reader.readAllRecords();

        for (AccountRecord record : records) {
            // '2100-Move-Fields' é encapsulado pelo mapper.
            AccountReportLine reportLine = accountReportMapper.mapToReportLine(record);
            // 'WRITE-RECORD' é encapsulado pelo writer.
            writer.writeLine(reportLine);
        }
    }



    /**
     * Ponto de entrada principal da aplicação Java.
     * Apenas instancia e executa o serviço de aplicação.
     *
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        Ods0001ApplicationService app = new Ods0001ApplicationService();
        app.run();
    }
}


// =====================================================================================
// 2. DOMAIN LAYER (ENTITIES, VALUE OBJECTS, DOMAIN SERVICES)
// =====================================================================================

/**
 * Value Object que representa o endereço de um cliente.
 * Extraído do grupo de dados 'CLIENT-ADDR' no COBOL.
 * Usar 'record' garante imutabilidade, uma característica desejável para Value Objects.
 */
record Address(
    String street,
    String cityCounty,
    String usaState
) {}

/**
 * Entidade (ou Value Object rico) que representa um registro de conta do arquivo de entrada.
 * Modela a estrutura 'ACCT-FIELDS' da 'FILE SECTION'.
 */
record AccountRecord(
    String accountNumber,
    BigDecimal accountLimit,
    BigDecimal accountBalance,
    String lastName,
    String firstName,
    Address address,
    String comments
) {}

/**
 * Serviço de Domínio (neste caso, um Mapper) responsável por converter
 * a entidade de domínio {@link AccountRecord} em um objeto de dados para o relatório.
 * Encapsula a lógica do parágrafo '2100-Move-Fields', mas de forma orientada a objetos.
 */
class AccountReportMapper {

    // Formatter para os campos monetários, replicando a PIC '$$$,$$$,$$9.99'.
    private final DecimalFormat currencyFormatter = new DecimalFormat("$###,###,##0.00");

    /**
     * Mapeia um AccountRecord para um AccountReportLine, aplicando a formatação necessária.
     *
     * @param record O registro de conta a ser mapeado.
     * @return Um objeto pronto para ser escrito no relatório.
     */
    public AccountReportLine mapToReportLine(AccountRecord record) {
        return new AccountReportLine(
            record.accountNumber(),
            currencyFormatter.format(record.accountLimit()),
            currencyFormatter.format(record.accountBalance()),
            record.lastName(),
            record.firstName(),
            record.comments()
        );
    }
}


// =====================================================================================
// 3. PRESENTATION/DTO LAYER
// =====================================================================================

/**
 * Data Transfer Object (DTO) ou Value Object que representa uma única linha formatada do relatório de saída.
 * Corresponde à estrutura 'FD-PRINT-REC' do COBOL.
 */
record AccountReportLine(
    String accountNumber,
    String formattedAccountLimit,
    String formattedAccountBalance,
    String lastName,
    String firstName,
    String comments
) {
    /**
     * Converte os dados da linha em uma string de largura fixa para gravação no arquivo.
     *
     * @return A linha formatada como uma string.
     */
    public String toFixedWidthString() {
        return String.format("%-8s%-15s%-15s%-20s%-15s%-50s",
            accountNumber,
            formattedAccountLimit,
            formattedAccountBalance,
            lastName,
            firstName,
            comments
        );
    }
}


// =====================================================================================
// 4. INFRASTRUCTURE LAYER
// =====================================================================================

/**
 * Classe de exceção customizada para erros de processamento de arquivo.
 * Usada para sinalizar problemas que no COBOL causariam um 'GOBACK' após um 'DISPLAY'.
 */
class FileProcessingException extends RuntimeException {
    public FileProcessingException(String message, Throwable cause) {
        super(message, cause);
    }
     public FileProcessingException(String message) {
        super(message);
    }
}

/**
 * Responsável pela leitura e parsing do arquivo de entrada 'ACCT-REC'.
 * Encapsula a lógica de I/O e a verificação de status do arquivo,
 * substituindo o parágrafo 'READ-ACCT-REC'.
 * Implementa {@link AutoCloseable} para garantir o fechamento do arquivo.
 */
class AccountRecordReader implements AutoCloseable {

    private final BufferedReader reader;

    /**
     * Abre o arquivo de entrada. Corresponde a 'OPEN INPUT ACCT-REC'.
     *
     * @param filePath O caminho para o arquivo de entrada.
     * @throws IOException Se ocorrer um erro ao abrir o arquivo.
     */
    public AccountRecordReader(String filePath) throws IOException {
        try {
            this.reader = Files.newBufferedReader(Paths.get(filePath));
        } catch (IOException e) {
            // Corresponde à verificação de status após o OPEN.
            throw new FileProcessingException("Falha ao abrir o arquivo de entrada: " + filePath, e);
        }
    }

    /**
     * Lê todos os registros do arquivo e os converte em uma lista de objetos {@link AccountRecord}.
     *
     * @return Uma lista de todos os registros da conta.
     * @throws IOException Se ocorrer um erro durante a leitura.
     */
    public List<AccountRecord> readAllRecords() throws IOException {
        try {
            return reader.lines()
                         .map(this::parseLine)
                         .collect(Collectors.toList());
        } catch (Exception e) {
            // Corresponde à verificação de status em 'READ-ACCT-REC'.
            throw new FileProcessingException("Erro ao ler ou parsear o arquivo de entrada.", e);
        }
    }

    /**
     * Faz o parse de uma única linha de texto do arquivo para um objeto {@link AccountRecord}.
     * A lógica de substring é baseada nas cláusulas PIC do layout 'ACCT-FIELDS'.
     *
     * @param line A linha de texto a ser parseada.
     * @return O objeto {@link AccountRecord} correspondente.
     */
    private AccountRecord parseLine(String line) {
        // NOTA: A conversão de COMP-3 (packed decimal) para texto é assumida como já tendo
        // sido feita. Este parser lê um arquivo de texto de largura fixa.
        // O layout é inferido a partir das cláusulas PIC.
        try {
            String accountNumber = line.substring(0, 8).trim();
            // Para 9(7)V99, assumimos um formato de texto com 10 caracteres (ex: 0012345.67)
            BigDecimal accountLimit = new BigDecimal(line.substring(8, 18).trim());
            BigDecimal accountBalance = new BigDecimal(line.substring(18, 28).trim());
            String lastName = line.substring(28, 48).trim();
            String firstName = line.substring(48, 63).trim();
            
            Address address = new Address(
                line.substring(63, 88).trim(),  // STREET-ADDR
                line.substring(88, 108).trim(), // CITY-COUNTY
                line.substring(108, 123).trim() // USA-STATE
            );
            
            // Pula os 7 bytes de RESERVED (123 a 130)
            String comments = line.substring(130, 180).trim();

            return new AccountRecord(accountNumber, accountLimit, accountBalance, lastName, firstName, address, comments);
        } catch (Exception e) {
            throw new FileProcessingException("Formato de linha inválido: '" + line + "'", e);
        }
    }

    @Override
    public void close() throws IOException {
        if (reader != null) {
            reader.close();
        }
    }
}

/**
 * Responsável por escrever as linhas formatadas no arquivo de relatório 'PRINT-LINE'.
 * Encapsula a lógica de I/O e a verificação de status da escrita,
 * substituindo o parágrafo 'WRITE-RECORD'.
 * Implementa {@link AutoCloseable} para garantir o fechamento do arquivo.
 */
class AccountReportWriter implements AutoCloseable {

    private final BufferedWriter writer;

    /**
     * Abre o arquivo de saída. Corresponde a 'OPEN OUTPUT PRINT-LINE'.
     *
     * @param filePath O caminho para o arquivo de saída.
     * @throws IOException Se ocorrer um erro ao criar/abrir o arquivo.
     */
    public AccountReportWriter(String filePath) throws IOException {
        try {
            this.writer = Files.newBufferedWriter(Paths.get(filePath));
        } catch (IOException e) {
            // Corresponde à verificação de status após o OPEN.
            throw new FileProcessingException("Falha ao abrir o arquivo de saída: " + filePath, e);
        }
    }

    /**
     * Escreve um objeto {@link AccountReportLine} no arquivo.
     *
     * @param line O objeto contendo os dados da linha do relatório.
     */
    public void writeLine(AccountReportLine line) {
        try {
            writer.write(line.toFixedWidthString());
            writer.newLine();
        } catch (IOException e) {
            // Corresponde à verificação de status em 'WRITE-RECORD'.
            throw new FileProcessingException("Falha ao escrever no arquivo de relatório.", e);
        }
    }

    @Override
    public void close() throws IOException {
        if (writer != null) {
            writer.close();
        }
    }
}