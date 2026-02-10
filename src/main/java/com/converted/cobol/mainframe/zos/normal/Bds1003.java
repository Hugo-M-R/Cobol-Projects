package com.converted.cobol.mainframe.zos.normal;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Objects;
import java.util.Optional;

// =====================================================================================
// 1. APPLICATION SERVICE (Entry Point & Orchestrator)
// =====================================================================================

/**
 * Serviço de aplicação principal que orquestra a atualização do arquivo mestre de estoque.
 * Corresponde ao parágrafo 0000-Mainline do programa COBOL BDS1003.
 * Este serviço coordena a leitura de dados, a aplicação da lógica de negócio e a escrita dos resultados.
 */
public class Bds1003ApplicationService {

    private final StockUpdateService stockUpdateService;

    /**
     * Constrói o serviço de aplicação, inicializando os serviços de domínio necessários.
     */
    public Bds1003ApplicationService() {
        this.stockUpdateService = new StockUpdateService();
    }

    /**
     * Ponto de entrada principal para a execução do programa.
     * Instancia o serviço de aplicação e invoca o método run().
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        new Bds1003ApplicationService().run();
    }

    /**
     * Executa o fluxo principal de atualização de estoque.
     * Corresponde à lógica de controle em 2000-Process.
     * Utiliza um algoritmo de merge para processar um arquivo mestre e um arquivo de transações,
     * ambos ordenados por ID do gadget, para produzir um novo arquivo mestre.
     */
    public void run() {
        // Corresponds to 1000-BOJ (OPEN files) and 3000-EOJ (CLOSE files)
        try (
            MasterFileReader masterReader = new MasterFileReader(FilePaths.MASTER_STOCK_FILE);
            TransactionFileReader transReader = new TransactionFileReader(FilePaths.TRANSACTION_FILE);
            NewMasterFileWriter newMasterWriter = new NewMasterFileWriter(FilePaths.NEW_STOCK_FILE)
        ) {
            // Corresponds to initial PERFORM 5100-ReadMasterFile and 5000-ReadTransFile
            Optional<Gadget> currentMasterOpt = masterReader.readNext();
            Optional<Transaction> currentTransOpt = transReader.readNext();

            // Corresponds to PERFORM UNTIL EndOfMasterFile AND EndOfTransFile
            while (currentMasterOpt.isPresent() || currentTransOpt.isPresent()) {
                long masterId = currentMasterOpt.map(Gadget::id).orElse(Long.MAX_VALUE);
                long transId = currentTransOpt.map(Transaction::gadgetId).orElse(Long.MAX_VALUE);

                if (masterId < transId) {
                    // COBOL: WHEN GadgetId-TF > GadgetId-MF
                    // O registro mestre não tem transação. Copia para o novo arquivo.
                    newMasterWriter.write(currentMasterOpt.get());
                    currentMasterOpt = masterReader.readNext();
                } else if (transId < masterId) {
                    // COBOL: WHEN GadgetId-TF < GadgetId-MF
                    // A transação não tem um mestre correspondente. Tenta inserir.
                    stockUpdateService.processUnmatchedTransaction(currentTransOpt.get())
                        .ifPresent(newMasterWriter::write);
                    currentTransOpt = transReader.readNext();
                } else if (transId != Long.MAX_VALUE) { // Ids are equal
                    // COBOL: WHEN GadgetId-TF = GadgetId-MF
                    // Aplica uma ou mais transações ao registro mestre.
                    Gadget masterToProcess = currentMasterOpt.get();
                    Optional<Gadget> processedMasterOpt = Optional.of(masterToProcess);

                    // Loop to handle multiple transactions for the same master record
                    while (currentTransOpt.isPresent() && currentTransOpt.get().gadgetId() == masterId) {
                        if (processedMasterOpt.isPresent()) {
                            processedMasterOpt = stockUpdateService.processMatchingTransaction(
                                processedMasterOpt.get(), currentTransOpt.get()
                            );
                        } else {
                            // A transaction (e.g., update) came for a record that was just deleted by a previous transaction in the same batch.
                            ErrorLogger.logTransactionErrorOnDeletedRecord(currentTransOpt.get());
                        }
                        currentTransOpt = transReader.readNext();
                    }

                    // Escreve o resultado final do mestre, se não foi deletado.
                    processedMasterOpt.ifPresent(newMasterWriter::write);
                    currentMasterOpt = masterReader.readNext();
                }
            }
        } catch (IOException e) {
            System.err.println("Erro fatal de I/O durante o processamento: " + e.getMessage());
            e.printStackTrace();
        }
    }
}

// =====================================================================================
// 2. DOMAIN SERVICE (Business Logic)
// =====================================================================================

/**
 * Serviço de domínio responsável por encapsular a lógica de negócio de atualização de estoque.
 * Contém as regras para aplicar transações a registros de gadgets.
 */
class StockUpdateService {

    /**
     * Processa uma transação que corresponde a um registro mestre existente.
     * Corresponde à lógica em 2200-TryToApplyToMaster.
     * @param master O gadget mestre atual.
     * @param tx A transação a ser aplicada.
     * @return Um Optional contendo o gadget atualizado, ou Optional.empty() se o gadget foi deletado.
     */
    public Optional<Gadget> processMatchingTransaction(Gadget master, Transaction tx) {
        return switch (tx) {
            case Transaction.PriceUpdate update -> Optional.of(master.withPrice(update.newPrice()));
            case Transaction.Deletion __ -> Optional.empty(); // Deletion is handled by returning empty
            case Transaction.Insertion __ -> {
                ErrorLogger.logInsertError(tx.gadgetId());
                yield Optional.of(master); // The original master is kept, error is logged
            }
        };
    }

    /**
     * Processa uma transação que NÃO corresponde a um registro mestre existente.
     * Corresponde à lógica em 2300-TryToInsert.
     * @param tx A transação a ser processada.
     * @return Um Optional contendo um novo gadget se a transação for uma inserção válida,
     *         caso contrário, Optional.empty().
     */
    public Optional<Gadget> processUnmatchedTransaction(Transaction tx) {
        return switch (tx) {
            case Transaction.Insertion insert -> Optional.of(
                new Gadget(insert.gadgetId(), insert.gadgetName(), insert.quantity(), insert.price())
            );
            case Transaction.Deletion delete -> {
                ErrorLogger.logDeleteError(delete.gadgetId());
                yield Optional.empty();
            }
            case Transaction.PriceUpdate update -> {
                ErrorLogger.logPriceUpdateError(update.gadgetId());
                yield Optional.empty();
            }
        };
    }
}

// =====================================================================================
// 3. DOMAIN MODEL (Entities & Value Objects)
// =====================================================================================

/**
 * Representa a entidade Gadget, o item de estoque principal.
 * É um 'record' para imutabilidade e clareza.
 * Corresponde à estrutura de MasterStockRec e NewStockRec.
 *
 * @param id           ID do gadget (GadgetId-MF).
 * @param name         Nome do gadget (GadgetName-MF).
 * @param quantityInStock Quantidade em estoque (QtyInStock-MF).
 * @param price        Preço unitário (Price-MF).
 */
record Gadget(long id, String name, int quantityInStock, BigDecimal price) {
    /**
     * Cria uma nova instância de Gadget com um preço atualizado.
     * @param newPrice O novo preço para o gadget.
     * @return Uma nova instância de Gadget com o preço modificado.
     */
    public Gadget withPrice(BigDecimal newPrice) {
        return new Gadget(this.id, this.name, this.quantityInStock, newPrice);
    }
}

/**
 * Uma interface selada que representa os diferentes tipos de transações.
 * Modela a estrutura variável do TransactionFile baseada no TypeCode-TF.
 */
sealed interface Transaction {
    long gadgetId();

    /**
     * Representa uma transação de inserção (TypeCode-TF = 1).
     */
    record Insertion(long gadgetId, String gadgetName, int quantity, BigDecimal price) implements Transaction {}

    /**
     * Representa uma transação de exclusão (TypeCode-TF = 2).
     */
    record Deletion(long gadgetId) implements Transaction {}

    /**
     * Representa uma transação de atualização de preço (TypeCode-TF = 3).
     */
    record PriceUpdate(long gadgetId, BigDecimal newPrice) implements Transaction {}
}

// =====================================================================================
// 4. INFRASTRUCTURE (File I/O & Utilities)
// =====================================================================================

/**
 * Constantes para os nomes dos arquivos, para fácil configuração.
 * Corresponde às cláusulas ASSIGN TO no FILE-CONTROL.
 */
final class FilePaths {
    private FilePaths() {}
    // TODO: Ajuste os caminhos dos arquivos conforme necessário para o seu ambiente.
    static final String MASTER_STOCK_FILE = "c10-3master.dat.txt";
    static final String TRANSACTION_FILE = "c10-3trans.dat.txt";
    static final String NEW_STOCK_FILE = "c10-bdsnewmast.dat.txt";
}

/**
 * Classe utilitária para logar erros de forma consistente com o programa COBOL.
 * Corresponde à WORKING-STORAGE SECTION 01 ErrorMessage.
 */
final class ErrorLogger {
    private ErrorLogger() {}

    public static void logInsertError(long gadgetId) {
        System.err.printf("%06d - Insert Error - Record already exists%n", gadgetId);
    }

    public static void logDeleteError(long gadgetId) {
        System.err.printf("%06d - Delete Error - No such record in Master%n", gadgetId);
    }

    public static void logPriceUpdateError(long gadgetId) {
        System.err.printf("%06d - Price Update Error - No such record in Master%n", gadgetId);
    }

    public static void logTransactionErrorOnDeletedRecord(Transaction tx) {
        System.err.printf("%06d - Transaction Error - Record was deleted by a prior transaction in this batch%n", tx.gadgetId());
    }
}

/**
 * Leitor para o arquivo mestre de estoque (MasterStockFile).
 * Implementa AutoCloseable para gerenciamento de recursos.
 * Corresponde ao parágrafo 5100-ReadMasterFile.
 */
class MasterFileReader implements AutoCloseable {
    private final BufferedReader reader;

    public MasterFileReader(String filePath) throws IOException {
        this.reader = Files.newBufferedReader(Paths.get(filePath));
    }

    /**
     * Lê o próximo registro do arquivo e o converte em um objeto Gadget.
     * @return Um Optional contendo o Gadget, ou Optional.empty() se o fim do arquivo for alcançado.
     * @throws IOException Se ocorrer um erro de I/O.
     */
    public Optional<Gadget> readNext() throws IOException {
        String line = reader.readLine();
        if (line == null) {
            return Optional.empty();
        }
        return Optional.of(parse(line));
    }

    private Gadget parse(String line) {
        // Based on FD MasterStockRec
        // 02 GadgetId-MF          PIC 9(6).
        // 02 GadgetName-MF        PIC X(30).
        // 02 QtyInStock-MF        PIC 9(4).
        // 02 Price-MF             PIC 9(4)V99.
        long id = RecordParser.parseLong(line, 0, 6);
        String name = RecordParser.parseString(line, 6, 30);
        int quantity = RecordParser.parseInt(line, 36, 4);
        BigDecimal price = RecordParser.parseBigDecimal(line, 40, 6, 2);
        return new Gadget(id, name, quantity, price);
    }

    @Override
    public void close() throws IOException {
        if (reader != null) {
            reader.close();
        }
    }
}

/**
 * Leitor para o arquivo de transações (TransactionFile).
 * Lida com os diferentes formatos de registro baseados no TypeCode.
 * Corresponde ao parágrafo 5000-ReadTransFile.
 */
class TransactionFileReader implements AutoCloseable {
    private final BufferedReader reader;

    public TransactionFileReader(String filePath) throws IOException {
        this.reader = Files.newBufferedReader(Paths.get(filePath));
    }

    /**
     * Lê o próximo registro de transação e o converte no tipo de objeto Transaction apropriado.
     * @return Um Optional contendo a Transação, ou Optional.empty() no fim do arquivo.
     * @throws IOException Se ocorrer um erro de I/O.
     */
    public Optional<Transaction> readNext() throws IOException {
        String line = reader.readLine();
        if (line == null) {
            return Optional.empty();
        }
        return Optional.of(parse(line));
    }

    private Transaction parse(String line) {
        int typeCode = RecordParser.parseInt(line, 0, 1);
        long gadgetId = RecordParser.parseLong(line, 1, 6);

        return switch (typeCode) {
            case 1 -> { // Insertion
                // 02 GadgetName-IR       PIC X(30).
                // 02 QtyInStock-IR       PIC 9(4).
                // 02 Price-IR            PIC 9(4)V99.
                String name = RecordParser.parseString(line, 7, 30);
                int quantity = RecordParser.parseInt(line, 37, 4);
                BigDecimal price = RecordParser.parseBigDecimal(line, 41, 6, 2);
                yield new Transaction.Insertion(gadgetId, name, quantity, price);
            }
            case 2 -> new Transaction.Deletion(gadgetId); // Deletion
            case 3 -> { // Price Update
                // 02 Price-PCR           PIC 9(4)V99.
                BigDecimal newPrice = RecordParser.parseBigDecimal(line, 7, 6, 2);
                yield new Transaction.PriceUpdate(gadgetId, newPrice);
            }
            default -> throw new IllegalArgumentException("Tipo de transação desconhecido: " + typeCode);
        };
    }

    @Override
    public void close() throws IOException {
        if (reader != null) {
            reader.close();
        }
    }
}

/**
 * Escritor para o novo arquivo mestre de estoque (NewStockFile).
 * Corresponde ao parágrafo 6000-Write-NewStockRec.
 */
class NewMasterFileWriter implements AutoCloseable {
    private final BufferedWriter writer;

    public NewMasterFileWriter(String filePath) throws IOException {
        this.writer = Files.newBufferedWriter(Paths.get(filePath));
    }

    /**
     * Formata e escreve um objeto Gadget no arquivo de saída.
     * @param gadget O gadget a ser escrito.
     * @throws IOException Se ocorrer um erro de I/O.
     */
    public void write(Gadget gadget) throws IOException {
        // Format matches FD NewStockRec
        // 02 GadgetId-NSF        PIC 9(6).
        // 02 GadgetName-NSF      PIC X(30).
        // 02 QtyInStock-NSF      PIC 9(4).
        // 02 Price-NSF           PIC 9(4)V99.
        String line = String.format("%06d%-30s%04d%06d",
            gadget.id(),
            gadget.name(),
            gadget.quantityInStock(),
            gadget.price().multiply(new BigDecimal("100")).intValue()
        );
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

/**
 * Classe utilitária para analisar strings de largura fixa, simulando o comportamento do COBOL.
 */
final class RecordParser {
    private RecordParser() {}

    public static String parseString(String line, int start, int length) {
        int end = Math.min(start + length, line.length());
        if (start >= line.length()) return "";
        return line.substring(start, end).trim();
    }

    public static long parseLong(String line, int start, int length) {
        String segment = getSegment(line, start, length);
        return segment.isEmpty() ? 0L : Long.parseLong(segment);
    }

    public static int parseInt(String line, int start, int length) {
        String segment = getSegment(line, start, length);
        return segment.isEmpty() ? 0 : Integer.parseInt(segment);
    }

    public static BigDecimal parseBigDecimal(String line, int start, int length, int decimalPlaces) {
        String segment = getSegment(line, start, length);
        if (segment.isEmpty()) return BigDecimal.ZERO;
        return new BigDecimal(segment).movePointLeft(decimalPlaces).setScale(decimalPlaces, RoundingMode.HALF_UP);
    }

    private static String getSegment(String line, int start, int length) {
        int end = Math.min(start + length, line.length());
        if (start >= line.length()) return "";
        return line.substring(start, end).trim();
    }
}