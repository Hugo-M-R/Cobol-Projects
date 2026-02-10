// TODO: O método main aparenta conter lógica de negócio ou não delegar claramente para o serviço de aplicação (Ods000cApplicationService). Considere mover regras para serviços de aplicação/domínio e manter main como apenas bootstrap.
package com.converted.cobol.mainframe.zos.normal;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.RandomAccessFile;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Optional;

/**
 * Serviço de aplicação principal que orquestra a conversão do programa COBOL ODS000C.
 * <p>
 * Este serviço emula o fluxo principal da PROCEDURE DIVISION, lendo registros de contas,
 * convertendo-os e escrevendo-os em um novo formato.
 *
 * COBOL Origin: PROGRAM-ID. ODS000C
 */
public class Ods000cApplicationService {

    // Nomes de arquivos lógicos, conforme definido na seção FILE-CONTROL do COBOL.
    private static final String INPUT_FILE_NAME = "ACCTREC.dat";
    private static final String OUTPUT_FILE_NAME = "PRTLINE.dat";

    private final AccountRepository accountRepository;
    private final ReportWriter reportWriter;

    /**
     * Constrói o serviço de aplicação, inicializando seus colaboradores (repositório e escritor).
     *
     * @param accountRepository O repositório para ler dados de contas.
     * @param reportWriter O escritor para gerar o relatório de saída.
     */
    public Ods000cApplicationService(AccountRepository accountRepository, ReportWriter reportWriter) {
        this.accountRepository = accountRepository;
        this.reportWriter = reportWriter;
    }

    /**
     * Ponto de entrada principal da aplicação.
     * Apenas instancia e executa o serviço de aplicação.
     *
     * @param args Argumentos da linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        // Para fins de demonstração, vamos criar arquivos de exemplo se não existirem.
        createSampleInputFile();

        try (
            AccountRepository repository = new AccountRepository(INPUT_FILE_NAME);
            ReportWriter writer = new ReportWriter(OUTPUT_FILE_NAME)
        ) {
            Ods000cApplicationService app = new Ods000cApplicationService(repository, writer);
            app.run();
            System.out.println("Processamento concluído com sucesso.");
            System.out.println("Arquivo de entrada: " + INPUT_FILE_NAME);
            System.out.println("Arquivo de saída: " + OUTPUT_FILE_NAME);
        } catch (IOException e) {
            System.err.println("Erro durante o processamento dos arquivos: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Orquestra o fluxo de negócio principal.
     * Corresponde à lógica de alto nível em PROCEDURE DIVISION (READ-NEXT-RECORD).
     */
    public void run() {
        // COBOL: PERFORM READ-RECORD
        Optional<Account> accountOptional = accountRepository.readNextAccount();

        // COBOL: PERFORM UNTIL LASTREC = 'Y'
        while (accountOptional.isPresent()) {
            Account account = accountOptional.get();

            // COBOL: PERFORM WRITE-RECORD
            reportWriter.writeAccountRecord(account);

            // COBOL: PERFORM READ-RECORD (próxima iteração)
            accountOptional = accountRepository.readNextAccount();
        }
        // O fechamento dos arquivos é tratado pelo try-with-resources no método main.
        // COBOL: CLOSE-STOP
    }

    /**
     * Método auxiliar para criar um arquivo de entrada de exemplo para demonstração.
     */
    private static void createSampleInputFile() {
        try (RandomAccessFile raf = new RandomAccessFile(INPUT_FILE_NAME, "rw")) {
            raf.setLength(0); // Limpa o arquivo se já existir

            // Registro 1: Valores positivos
            // ACCT-NO: "1000-A01"
            raf.write("1000-A01".getBytes(StandardCharsets.ISO_8859_1));
            // ACCT-LIMIT: +50000.00 (S9(7)V99 COMP-3) -> 05 00 00 00 0C
            raf.write(new byte[]{0x05, 0x00, 0x00, 0x00, 0x0C});
            // ACCT-BALANCE: +1234.56 (S9(7)V99 COMP-3) -> 00 01 23 45 6C
            raf.write(new byte[]{0x00, 0x01, 0x23, 0x45, 0x6C});
            // LAST-NAME, FIRST-NAME, etc.
            raf.write(String.format("%-20s", "WAYNE").getBytes(StandardCharsets.ISO_8859_1));
            raf.write(String.format("%-15s", "BRUCE").getBytes(StandardCharsets.ISO_8859_1));
            raf.write(String.format("%-25s", "1007 MOUNTAIN DRIVE").getBytes(StandardCharsets.ISO_8859_1));
            raf.write(String.format("%-20s", "GOTHAM").getBytes(StandardCharsets.ISO_8859_1));
            raf.write(String.format("%-15s", "NEW JERSEY").getBytes(StandardCharsets.ISO_8859_1));
            raf.write(String.format("%-7s", "RESV01").getBytes(StandardCharsets.ISO_8859_1));
            raf.write(String.format("%-50s", "CLIENTE VIP").getBytes(StandardCharsets.ISO_8859_1));

            // Registro 2: Valores negativos
            // ACCT-NO: "2000-B02"
            raf.write("2000-B02".getBytes(StandardCharsets.ISO_8859_1));
            // ACCT-LIMIT: +1000.00 (S9(7)V99 COMP-3) -> 00 10 00 00 0C
            raf.write(new byte[]{0x00, 0x10, 0x00, 0x00, 0x0C});
            // ACCT-BALANCE: -250.75 (S9(7)V99 COMP-3) -> 00 00 25 07 5D
            raf.write(new byte[]{0x00, 0x00, 0x25, 0x07, 0x5D});
            // LAST-NAME, FIRST-NAME, etc.
            raf.write(String.format("%-20s", "KENT").getBytes(StandardCharsets.ISO_8859_1));
            raf.write(String.format("%-15s", "CLARK").getBytes(StandardCharsets.ISO_8859_1));
            raf.write(String.format("%-25s", "344 CLINTON ST, APT 3B").getBytes(StandardCharsets.ISO_8859_1));
            raf.write(String.format("%-20s", "METROPOLIS").getBytes(StandardCharsets.ISO_8859_1));
            raf.write(String.format("%-15s", "NEW YORK").getBytes(StandardCharsets.ISO_8859_1));
            raf.write(String.format("%-7s", "RESV02").getBytes(StandardCharsets.ISO_8859_1));
            raf.write(String.format("%-50s", "CONTA EM DÉBITO").getBytes(StandardCharsets.ISO_8859_1));

        } catch (IOException e) {
            System.err.println("Falha ao criar arquivo de entrada de exemplo: " + e.getMessage());
        }
    }
}

/**
 * Entidade de domínio que representa uma conta de cliente.
 * Mapeia a estrutura de dados de ACCT-REC e PRINT-REC.
 * Usar um `record` Java 21 garante imutabilidade e simplifica o código.
 *
 * @param accountNumber Número da conta (PIC X(8)).
 * @param accountLimit Limite da conta (PIC S9(7)V99 COMP-3).
 * @param accountBalance Saldo da conta (PIC S9(7)V99 COMP-3).
 * @param lastName Sobrenome do cliente (PIC X(20)).
 * @param firstName Nome do cliente (PIC X(15)).
 * @param address Endereço do cliente (CLIENT-ADDR).
 * @param reserved Campo reservado (PIC X(7)).
 * @param comments Comentários (PIC X(50)).
 */
record Account(
    String accountNumber,
    BigDecimal accountLimit,
    BigDecimal accountBalance,
    String lastName,
    String firstName,
    Address address,
    String reserved,
    String comments
) {}

/**
 * Value Object que representa o endereço de um cliente.
 * Mapeia o grupo de dados CLIENT-ADDR.
 * Sendo um `record`, é imutável por padrão, o que é ideal para Value Objects.
 *
 * @param streetAddress Endereço (PIC X(25)).
 * @param cityCounty Cidade/Condado (PIC X(20)).
 * @param usaState Estado (PIC X(15)).
 */
record Address(
    String streetAddress,
    String cityCounty,
    String usaState
) {}

/**
 * Classe de infraestrutura responsável pela leitura e parsing do arquivo de entrada ACCT-REC.
 * Encapsula a complexidade do acesso a arquivos de formato fixo e a conversão de dados
 * como COMP-3 (packed decimal).
 *
 * COBOL Origin: FD ACCT-REC, OPEN INPUT ACCT-REC, READ ACCT-REC.
 */
class AccountRepository implements AutoCloseable {

    private static final int RECORD_LENGTH = 170; // Comprimento total do registro em bytes.
    private final RandomAccessFile file;

    /**
     * Constrói o repositório, abrindo o arquivo de entrada.
     * @param filename O caminho para o arquivo ACCT-REC.
     * @throws IOException Se ocorrer um erro ao abrir o arquivo.
     */
    public AccountRepository(String filename) throws IOException {
        this.file = new RandomAccessFile(filename, "r");
    }

    /**
     * Lê o próximo registro do arquivo e o converte em um objeto Account.
     * Corresponde ao parágrafo READ-RECORD do COBOL.
     *
     * @return Um `Optional<Account>` contendo a conta se a leitura for bem-sucedida,
     *         ou um `Optional.empty()` se o fim do arquivo for alcançado (AT END).
     */
    public Optional<Account> readNextAccount() {
        try {
            byte[] recordBytes = new byte[RECORD_LENGTH];
            int bytesRead = file.read(recordBytes);

            if (bytesRead < RECORD_LENGTH) {
                // COBOL: AT END MOVE 'Y' TO LASTREC
                return Optional.empty();
            }
            return Optional.of(parseRecord(recordBytes));
        } catch (IOException e) {
            // Em uma aplicação real, um tratamento de erro mais robusto seria necessário.
            throw new RuntimeException("Erro ao ler o registro da conta", e);
        }
    }

    /**
     * Realiza o parsing de um array de bytes (um registro) para um objeto Account.
     * @param recordBytes O array de bytes lido do arquivo.
     * @return Um objeto Account preenchido.
     */
    private Account parseRecord(byte[] recordBytes) {
        int offset = 0;

        String accountNumber = CobolDataConverter.readString(recordBytes, offset, 8);
        offset += 8;

        BigDecimal accountLimit = CobolDataConverter.fromComp3(recordBytes, offset, 5, 2);
        offset += 5;

        BigDecimal accountBalance = CobolDataConverter.fromComp3(recordBytes, offset, 5, 2);
        offset += 5;

        String lastName = CobolDataConverter.readString(recordBytes, offset, 20);
        offset += 20;

        String firstName = CobolDataConverter.readString(recordBytes, offset, 15);
        offset += 15;

        // Parsing do Value Object Address
        String streetAddress = CobolDataConverter.readString(recordBytes, offset, 25);
        offset += 25;
        String cityCounty = CobolDataConverter.readString(recordBytes, offset, 20);
        offset += 20;
        String usaState = CobolDataConverter.readString(recordBytes, offset, 15);
        offset += 15;
        Address address = new Address(streetAddress, cityCounty, usaState);

        String reserved = CobolDataConverter.readString(recordBytes, offset, 7);
        offset += 7;

        String comments = CobolDataConverter.readString(recordBytes, offset, 50);

        return new Account(accountNumber, accountLimit, accountBalance, lastName, firstName, address, reserved, comments);
    }

    @Override
    public void close() throws IOException {
        if (file != null) {
            file.close();
        }
    }
}

/**
 * Classe de infraestrutura responsável por escrever os dados da conta no arquivo de saída PRTLINE.
 * Encapsula a formatação dos dados para um layout de arquivo de texto de formato fixo.
 *
 * COBOL Origin: FD PRINT-LINE, OPEN OUTPUT PRINT-LINE, WRITE PRINT-REC.
 */
class ReportWriter implements AutoCloseable {

    private final BufferedWriter writer;

    /**
     * Constrói o escritor, abrindo o arquivo de saída.
     * @param filename O caminho para o arquivo PRTLINE.
     * @throws IOException Se ocorrer um erro ao abrir o arquivo.
     */
    public ReportWriter(String filename) throws IOException {
        this.writer = Files.newBufferedWriter(Paths.get(filename), StandardCharsets.ISO_8859_1);
    }

    /**
     * Formata e escreve um objeto Account como um registro no arquivo de saída.
     * Corresponde ao parágrafo WRITE-RECORD do COBOL.
     *
     * @param account O objeto Account a ser escrito.
     */
    public void writeAccountRecord(Account account) {
        try {
            // COBOL: MOVE CORRESPONDING ACCT-FIELDS TO PRINT-REC.
            StringBuilder sb = new StringBuilder(170);

            sb.append(CobolDataConverter.formatString(account.accountNumber(), 8));
            // Converte BigDecimal para PIC 9(7)V99 (9 dígitos no total)
            sb.append(CobolDataConverter.formatPic9(account.accountLimit(), 9, 2));
            sb.append(CobolDataConverter.formatPic9(account.accountBalance(), 9, 2));
            sb.append(CobolDataConverter.formatString(account.lastName(), 20));
            sb.append(CobolDataConverter.formatString(account.firstName(), 15));
            sb.append(CobolDataConverter.formatString(account.address().streetAddress(), 25));
            sb.append(CobolDataConverter.formatString(account.address().cityCounty(), 20));
            sb.append(CobolDataConverter.formatString(account.address().usaState(), 15));
            sb.append(CobolDataConverter.formatString(account.reserved(), 7));
            sb.append(CobolDataConverter.formatString(account.comments(), 50));

            // COBOL: WRITE PRINT-REC.
            writer.write(sb.toString());
            writer.newLine();
        } catch (IOException e) {
            throw new RuntimeException("Erro ao escrever registro no relatório", e);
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
 * Classe utilitária para conversões de tipos de dados entre o formato COBOL e Java.
 * Contém métodos estáticos para lidar com COMP-3 (packed decimal) e formatação de strings.
 */
final class CobolDataConverter {

    private CobolDataConverter() {} // Previne instanciação

    /**
     * Converte um campo COMP-3 (packed decimal) de um array de bytes para BigDecimal.
     *
     * @param data O array de bytes contendo o registro completo.
     * @param offset A posição inicial do campo COMP-3.
     * @param length O número de bytes do campo.
     * @param scale O número de casas decimais (e.g., 2 para V99).
     * @return O valor como BigDecimal.
     */
    public static BigDecimal fromComp3(byte[] data, int offset, int length, int scale) {
        StringBuilder digits = new StringBuilder(length * 2);
        byte lastByte = data[offset + length - 1];

        for (int i = 0; i < length - 1; i++) {
            byte currentByte = data[offset + i];
            digits.append((currentByte >> 4) & 0x0F);
            digits.append(currentByte & 0x0F);
        }

        digits.append((lastByte >> 4) & 0x0F);
        int signNibble = lastByte & 0x0F;

        BigInteger unscaledValue = new BigInteger(digits.toString());

        if (signNibble == 0x0D) { // 'D' é o nibble para sinal negativo
            unscaledValue = unscaledValue.negate();
        }
        // 'C' (positivo) e 'F' (sem sinal) são tratados como positivos.

        return new BigDecimal(unscaledValue, scale);
    }

    /**
     * Extrai uma string de um array de bytes.
     *
     * @param data O array de bytes do registro.
     * @param offset A posição inicial da string.
     * @param length O comprimento da string.
     * @return A string extraída.
     */
    public static String readString(byte[] data, int offset, int length) {
        return new String(data, offset, length, StandardCharsets.ISO_8859_1).trim();
    }

    /**
     * Formata uma string para um comprimento fixo, preenchendo com espaços à direita.
     *
     * @param value A string a ser formatada.
     * @param length O comprimento final desejado.
     * @return A string formatada.
     */
    public static String formatString(String value, int length) {
        if (value == null) {
            value = "";
        }
        return String.format("%-" + length + "." + length + "s", value);
    }

    /**
     * Formata um BigDecimal para uma string no formato PIC 9, sem sinal ou ponto decimal.
     * Ex: 123.45 com (9, 2) se torna "000012345".
     *
     * @param value O valor BigDecimal.
     * @param totalDigits O número total de dígitos na string de saída.
     * @param scale O número de casas decimais.
     * @return A string formatada.
     */
    public static String formatPic9(BigDecimal value, int totalDigits, int scale) {
        // Remove o sinal para o formato PIC 9 (não S9)
        BigDecimal absValue = value.abs();
        BigInteger intValue = absValue.movePointRight(scale).toBigInteger();
        String format = "%0" + totalDigits + "d";
        return String.format(format, intValue);
    }
}