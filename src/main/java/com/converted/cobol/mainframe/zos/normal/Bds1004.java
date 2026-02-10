package com.converted.cobol.mainframe.zos.normal;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Optional;

// =====================================================================================
// APPLICATION LAYER
// =====================================================================================

/**
 * Serviço de aplicação principal para o programa COBOL BDS1004.
 * Orquestra a atualização de um arquivo mestre de estoque com base em um arquivo de transações,
 * seguindo o algoritmo "balance line".
 * <p>
 * COBOL Origin: 0000-Mainline paragraph.
 */
public class Bds1004ApplicationService {

    private static final String MASTER_FILE_IN = "MSTIN4.dat";
    private static final String TRANSACTION_FILE = "TRANS4.dat";
    private static final String MASTER_FILE_OUT = "MSTOUT4.dat";

    private final StockUpdateService stockUpdateService;

    /**
     * Constrói o serviço de aplicação, inicializando os serviços de domínio necessários.
     */
    public Bds1004ApplicationService() {
        this.stockUpdateService = new StockUpdateService();
    }

    /**
     * Ponto de entrada para a execução do processo de atualização.
     * Corresponde à lógica principal da PROCEDURE DIVISION.
     */
    public void run() {
        // COBOL Origin: 1000-BOJ (OPEN files) and 3000-EOJ (CLOSE files)
        try (
            StockItemReader masterReader = new StockItemReader(MASTER_FILE_IN);
            TransactionReader transactionReader = new TransactionReader(TRANSACTION_FILE);
            StockItemWriter newMasterWriter = new StockItemWriter(MASTER_FILE_OUT)
        ) {
            // Read the first record from each file
            Optional<StockItem> currentMaster = masterReader.readNext();
            Optional<Transaction> currentTransaction = transactionReader.readNext();

            // COBOL Origin: 2000-Process -> PERFORM UNTIL EndOfMasterFile AND EndOfTransFile
            while (currentMaster.isPresent() || currentTransaction.isPresent()) {
                long currentKey = chooseNextKey(currentMaster, currentTransaction);

                // This variable holds the state of the master record for the current key group.
                // It starts empty or with the original master record, and is modified by transactions.
                Optional<StockItem> recordForCurrentKey;

                // COBOL Origin: 2020-SetInitialStatus
                if (currentMaster.isPresent() && currentMaster.get().getGadgetId() == currentKey) {
                    recordForCurrentKey = currentMaster;
                    currentMaster = masterReader.readNext(); // Consume master record for this key
                } else {
                    recordForCurrentKey = Optional.empty(); // No master record exists for this key
                }

                // COBOL Origin: 2100-ProcessOneTransaction (performed in a loop)
                while (currentTransaction.isPresent() && currentTransaction.get().getGadgetId() == currentKey) {
                    recordForCurrentKey = stockUpdateService.applyTransaction(recordForCurrentKey, currentTransaction.get());
                    currentTransaction = transactionReader.readNext(); // Consume transaction
                }

                // COBOL Origin: CheckFinalStatus and 6000-Write-NewStockRec
                // If after all transactions a record still exists for this key, write it.
                recordForCurrentKey.ifPresent(newMasterWriter::write);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Erro ao processar arquivos.", e);
        }
    }

    /**
     * Determina a próxima chave a ser processada, escolhendo a menor entre o registro mestre
     * e a transação atuais. Simula a lógica de comparação de chaves do COBOL.
     * <p>
     * COBOL Origin: 2010-ChooseNextKey.
     *
     * @param masterOpt      O registro mestre atual.
     * @param transactionOpt A transação atual.
     * @return A menor chave a ser processada.
     */
    private long chooseNextKey(Optional<StockItem> masterOpt, Optional<Transaction> transactionOpt) {
        // Using Long.MAX_VALUE simulates COBOL's HIGH-VALUES for end-of-file condition
        long masterKey = masterOpt.map(StockItem::getGadgetId).orElse(Long.MAX_VALUE);
        long transactionKey = transactionOpt.map(Transaction::getGadgetId).orElse(Long.MAX_VALUE);
        return Math.min(masterKey, transactionKey);
    }

    /**
     * Método principal que instancia e executa o serviço de aplicação.
     *
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        System.out.println("Iniciando a conversão do processo BDS1004...");
        new Bds1004ApplicationService().run();
        System.out.println("Processo concluído. Verifique o arquivo " + MASTER_FILE_OUT);
    }
}


// =====================================================================================
// DOMAIN LAYER
// =====================================================================================

/**
 * Serviço de domínio que encapsula a lógica de negócio para aplicar transações
 * a um item de estoque.
 * <p>
 * COBOL Origin: Paragraphs 2110, 2120, 2130.
 */
class StockUpdateService {

    /**
     * Aplica uma transação a um item de estoque opcional.
     *
     * @param currentItem O item de estoque atual, ou Optional.empty() se não existir.
     * @param tx          A transação a ser aplicada.
     * @return O estado do item de estoque após a transação (pode ser empty se for deletado).
     */
    public Optional<StockItem> applyTransaction(Optional<StockItem> currentItem, Transaction tx) {
        // Using Java 21's pattern matching for switch
        return switch (tx) {
            case InsertionTransaction ins -> applyInsertion(currentItem, ins);
            case DeletionTransaction del -> applyDeletion(currentItem, del);
            case PriceUpdateTransaction upd -> applyPriceUpdate(currentItem, upd);
        };
    }

    /**
     * COBOL Origin: 2110-ApplyInsertion.
     */
    private Optional<StockItem> applyInsertion(Optional<StockItem> currentItem, InsertionTransaction tx) {
        if (currentItem.isPresent()) {
            // COBOL: SET InsertError TO TRUE, DISPLAY ErrorMessage
            System.err.printf("%06d - Insert Error - Record already exists%n", tx.getGadgetId());
            return currentItem; // O estado não muda
        } else {
            // COBOL: SET RecordInMaster TO TRUE, MOVE RecordBody-IR TO NewStockRec
            StockItem newItem = new StockItem(tx.gadgetId(), tx.gadgetName(), tx.quantityInStock(), tx.price());
            return Optional.of(newItem);
        }
    }

    /**
     * COBOL Origin: 2130-ApplyDeletion.
     */
    private Optional<StockItem> applyDeletion(Optional<StockItem> currentItem, DeletionTransaction tx) {
        if (currentItem.isEmpty()) {
            // COBOL: SET DeleteError TO TRUE, DISPLAY ErrorMessage
            System.err.printf("%06d - Delete Error - No such record in Master%n", tx.getGadgetId());
            return Optional.empty(); // Continua não existindo
        } else {
            // COBOL: SET RecordNotInMaster TO TRUE
            return Optional.empty(); // O registro é "deletado" ao se tornar vazio
        }
    }

    /**
     * COBOL Origin: 2120-ApplyPriceChange.
     */
    private Optional<StockItem> applyPriceUpdate(Optional<StockItem> currentItem, PriceUpdateTransaction tx) {
        if (currentItem.isEmpty()) {
            // COBOL: SET PriceUpdateError TO TRUE, DISPLAY ErrorMessage
            System.err.printf("%06d - Price Update Error - No such record in Master%n", tx.getGadgetId());
            return Optional.empty(); // Continua não existindo
        } else {
            // COBOL: MOVE Price-PCR TO Price-NSF
            StockItem updatedItem = currentItem.get();
            updatedItem.setPrice(tx.newPrice());
            return Optional.of(updatedItem);
        }
    }
}

/**
 * Entidade que representa um item de estoque.
 * <p>
 * COBOL Origin: 01 MasterStockRec.
 */
final class StockItem {
    private final long gadgetId;
    private final String gadgetName;
    private int quantityInStock;
    private BigDecimal price;

    public StockItem(long gadgetId, String gadgetName, int quantityInStock, BigDecimal price) {
        this.gadgetId = gadgetId;
        this.gadgetName = gadgetName;
        this.quantityInStock = quantityInStock;
        this.price = price;
    }

    public long getGadgetId() { return gadgetId; }
    public String getGadgetName() { return gadgetName; }
    public int getQuantityInStock() { return quantityInStock; }
    public BigDecimal getPrice() { return price; }

    public void setPrice(BigDecimal price) { this.price = price; }

    @Override
    public String toString() {
        return "StockItem{" +
               "gadgetId=" + gadgetId +
               ", gadgetName='" + gadgetName + '\'' +
               ", quantityInStock=" + quantityInStock +
               ", price=" + price +
               '}';
    }
}

/**
 * Interface selada representando os diferentes tipos de transações.
 * <p>
 * COBOL Origin: 01 InsertionRec, 01 DeletionRec, 01 PriceChangeRec.
 */
sealed interface Transaction {
    long getGadgetId();
}

/**
 * Value Object para uma transação de inserção.
 * COBOL Origin: TypeCode-TF = 1.
 */
record InsertionTransaction(long gadgetId, String gadgetName, int quantityInStock, BigDecimal price) implements Transaction {}

/**
 * Value Object para uma transação de deleção.
 * COBOL Origin: TypeCode-TF = 2.
 */
record DeletionTransaction(long gadgetId) implements Transaction {}

/**
 * Value Object para uma transação de atualização de preço.
 * COBOL Origin: TypeCode-TF = 3.
 */
record PriceUpdateTransaction(long gadgetId, BigDecimal newPrice) implements Transaction {}


// =====================================================================================
// INFRASTRUCTURE LAYER
// =====================================================================================

/**
 * Classe auxiliar para ler e parsear o arquivo mestre de estoque.
 * <p>
 * COBOL Origin: FD MasterStockFile and 5100-ReadMasterFile paragraph.
 */
class StockItemReader implements AutoCloseable {
    private final BufferedReader reader;

    public StockItemReader(String filePath) throws IOException {
        this.reader = Files.newBufferedReader(Paths.get(filePath));
    }

    public Optional<StockItem> readNext() throws IOException {
        String line = reader.readLine();
        if (line == null) {
            return Optional.empty();
        }
        return Optional.of(parseLine(line));
    }

    private StockItem parseLine(String line) {
        // COBOL: 02 GadgetID-MF PIC 9(6).
        long gadgetId = Long.parseLong(line.substring(0, 6));
        // COBOL: 02 GadgetName-MF PIC X(30).
        String gadgetName = line.substring(6, 36).trim();
        // COBOL: 02 QtyInStock-MF PIC 9(4).
        int qtyInStock = Integer.parseInt(line.substring(36, 40));
        // COBOL: 02 Price-MF PIC 9(4)V99. (6 chars total)
        BigDecimal price = new BigDecimal(line.substring(40, 46)).movePointLeft(2);

        return new StockItem(gadgetId, gadgetName, qtyInStock, price);
    }

    @Override
    public void close() throws IOException {
        reader.close();
    }
}

/**
 * Classe auxiliar para ler e parsear o arquivo de transações.
 * <p>
 * COBOL Origin: FD TransactionFile and 5000-ReadTransFile paragraph.
 */
class TransactionReader implements AutoCloseable {
    private final BufferedReader reader;

    public TransactionReader(String filePath) throws IOException {
        this.reader = Files.newBufferedReader(Paths.get(filePath));
    }

    public Optional<Transaction> readNext() throws IOException {
        String line = reader.readLine();
        if (line == null) {
            return Optional.empty();
        }
        return Optional.of(parseLine(line));
    }

    private Transaction parseLine(String line) {
        // COBOL: 02 TypeCode-TF PIC 9.
        char typeCode = line.charAt(0);
        // COBOL: 03 GadgetID-TF PIC 9(6).
        long gadgetId = Long.parseLong(line.substring(1, 7));

        return switch (typeCode) {
            case '1' -> { // Insertion
                String gadgetName = line.substring(7, 37).trim();
                int qtyInStock = Integer.parseInt(line.substring(37, 41));
                BigDecimal price = new BigDecimal(line.substring(41, 47)).movePointLeft(2);
                yield new InsertionTransaction(gadgetId, gadgetName, qtyInStock, price);
            }
            case '2' -> // Deletion
                new DeletionTransaction(gadgetId);
            case '3' -> { // UpdatePrice
                BigDecimal newPrice = new BigDecimal(line.substring(7, 13)).movePointLeft(2);
                yield new PriceUpdateTransaction(gadgetId, newPrice);
            }
            default -> throw new IllegalArgumentException("Tipo de transação desconhecido: " + typeCode);
        };
    }

    @Override
    public void close() throws IOException {
        reader.close();
    }
}

/**
 * Classe auxiliar para formatar e escrever itens de estoque no novo arquivo mestre.
 * <p>
 * COBOL Origin: FD NewStockFile and 6000-Write-NewStockRec paragraph.
 */
class StockItemWriter implements AutoCloseable {
    private final BufferedWriter writer;

    public StockItemWriter(String filePath) throws IOException {
        this.writer = Files.newBufferedWriter(Paths.get(filePath));
    }

    public void write(StockItem item) {
        try {
            writer.write(formatLine(item));
            writer.newLine();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private String formatLine(StockItem item) {
        // Formata o preço para 9(4)V99 (6 dígitos, sem ponto decimal)
        String priceStr = item.getPrice()
                              .movePointRight(2)
                              .toBigInteger()
                              .toString();

        return String.format("%06d%-30s%04d%06d",
            item.getGadgetId(),
            item.getGadgetName(),
            item.getQuantityInStock(),
            Long.parseLong(priceStr)
        );
    }

    @Override
    public void close() throws IOException {
        writer.close();
    }
}