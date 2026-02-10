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
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

// =====================================================================================
// 1. APPLICATION SERVICE (MAIN ORCHESTRATOR)
// =====================================================================================

/**
 * Serviço de aplicação principal para o programa COBOL BDS1004.
 * Orquestra a atualização de um arquivo mestre de estoque com base em um arquivo de transações,
 * seguindo o algoritmo de "match/merge" do COBOL original.
 *
 * COBOL Origin: 0000-Mainline, 1000-BOJ, 2000-Process, 3000-EOJ.
 */
public class Bds1004ApplicationService {

    // Simula as atribuições de arquivo do JCL/ENVIRONMENT DIVISION
    private static final String MASTER_STOCK_FILE_IN = "MSTIN4.dat";
    private static final String TRANSACTION_FILE_IN = "TRANS4.dat";
    private static final String NEW_MASTER_STOCK_FILE_OUT = "MSTOUT4.dat";

    private final StockUpdateService stockUpdateService;

    public Bds1004ApplicationService() {
        this.stockUpdateService = new StockUpdateService();
    }

    /**
     * Ponto de entrada da aplicação. Instancia e executa o serviço.
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        // Para testar, vamos criar arquivos de exemplo.
        // Em um ambiente real, esses arquivos já existiriam.
        createSampleInputFiles();
        
        System.out.println("Iniciando a conversão do BDS1004...");
        new Bds1004ApplicationService().run();
        System.out.println("Processo concluído. Verifique o arquivo " + NEW_MASTER_STOCK_FILE_OUT);
    }

    /**
     * Executa o fluxo principal de processamento.
     * COBOL Origin: 2000-Process paragraph.
     */
    public void run() {
        try (
            MasterFileReader masterReader = new MasterFileReader(MASTER_STOCK_FILE_IN);
            TransactionFileReader transactionReader = new TransactionFileReader(TRANSACTION_FILE_IN);
            NewMasterFileWriter newMasterWriter = new NewMasterFileWriter(NEW_MASTER_STOCK_FILE_OUT)
        ) {
            // COBOL Origin: Initial READs in 1000-BOJ
            Gadget currentMasterRecord = masterReader.readNext();
            Transaction currentTransaction = transactionReader.readNext();

            // COBOL Origin: PERFORM UNTIL EndOfMasterFile AND EndOfTransFile
            while (currentMasterRecord != null || currentTransaction != null) {
                
                // COBOL Origin: 2010-ChooseNextKey
                long currentKey = chooseNextKey(currentMasterRecord, currentTransaction);

                // COBOL Origin: 2020-SetInitialStatus
                Optional<Gadget> masterRecordForGroup;
                if (currentMasterRecord != null && currentMasterRecord.id() == currentKey) {
                    masterRecordForGroup = Optional.of(currentMasterRecord);
                    currentMasterRecord = masterReader.readNext(); // Advance master file
                } else {
                    masterRecordForGroup = Optional.empty();
                }

                // Collect all transactions for the current key
                // COBOL Origin: PERFORM 2100-ProcessOneTransaction UNTIL GadgetID-TF NOT = CurrentKey
                List<Transaction> transactionsForGroup = new ArrayList<>();
                while (currentTransaction != null && currentTransaction.gadgetId() == currentKey) {
                    transactionsForGroup.add(currentTransaction);
                    currentTransaction = transactionReader.readNext(); // Advance transaction file
                }

                // Apply all transactions to the initial master state
                // COBOL Origin: 2110, 2120, 2130 paragraphs
                Optional<Gadget> finalGadget = stockUpdateService.applyTransactions(masterRecordForGroup, transactionsForGroup);

                // Write the final record if it exists (i.e., was not deleted)
                // COBOL Origin: IF RecordInMaster THEN PERFORM 6000-Write-NewStockRec
                finalGadget.ifPresent(newMasterWriter::write);
            }

        } catch (IOException e) {
            System.err.println("Erro fatal de I/O durante o processamento: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Determina a próxima chave de agrupamento a ser processada, escolhendo a menor
     * entre o registro mestre atual e a transação atual.
     * COBOL Origin: 2010-ChooseNextKey paragraph.
     * @param master O registro mestre atual (pode ser nulo).
     * @param transaction A transação atual (pode ser nula).
     * @return A menor chave de ID.
     */
    private long chooseNextKey(Gadget master, Transaction transaction) {
        long masterKey = (master != null) ? master.id() : Long.MAX_VALUE;
        long transactionKey = (transaction != null) ? transaction.gadgetId() : Long.MAX_VALUE;
        return Math.min(masterKey, transactionKey);
    }
    
    private static void createSampleInputFiles() {
        // Sample MasterStockFile (MSTIN4.dat)
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(MASTER_STOCK_FILE_IN))) {
            writer.write("000010SuperSlicer V1                  0050010000\n"); // ID, Name (30), Qty (4), Price (6,2)
            writer.write("000020RoboMower 5000                  0020085000\n");
            writer.write("000040AutoFeeder Deluxe               0100007550\n");
            writer.write("000050HydroSpanner Pro                0005120000\n");
        } catch (IOException e) { e.printStackTrace(); }

        // Sample TransactionFile (TRANS4.dat)
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(TRANSACTION_FILE_IN))) {
            writer.write("1000005SonicScrewdriver               0010009999\n"); // 1=Insert ID 5
            writer.write("3000010011000\n");                                  // 3=Update Price for ID 10
            writer.write("2000020\n");                                        // 2=Delete ID 20
            writer.write("1000025New Gadget On The Block        0001000100\n"); // 1=Insert ID 25
            writer.write("1000040This is an error               0001000100\n"); // 1=Insert Error (ID 40 exists)
            writer.write("2000045This is an error\n");                         // 2=Delete Error (ID 45 not in master)
            writer.write("30000500125000\n");                                  // 3=Update Price for ID 50
        } catch (IOException e) { e.printStackTrace(); }
    }
}

// =====================================================================================
// 2. DOMAIN SERVICE
// =====================================================================================

/**
 * Serviço de domínio responsável por encapsular a lógica de negócio de atualização de estoque.
 * Aplica uma lista de transações a um único registro mestre.
 *
 * COBOL Origin: Lógica contida nos parágrafos 2110, 2120, 2130.
 */
class StockUpdateService {

    /**
     * Aplica uma lista de transações (para a mesma chave) a um estado inicial de um Gadget.
     *
     * @param initialGadget O estado do Gadget lido do arquivo mestre (vazio se não existia).
     * @param transactions A lista de transações para este Gadget.
     * @return O estado final do Gadget após as transações, ou vazio se foi deletado.
     */
    public Optional<Gadget> applyTransactions(Optional<Gadget> initialGadget, List<Transaction> transactions) {
        // COBOL Origin: A flag 'RecordInMaster' é representada pela presença/ausência do objeto 'currentState'.
        Gadget currentState = initialGadget.orElse(null);
        boolean recordExists = initialGadget.isPresent();

        for (Transaction tx : transactions) {
            switch (tx) {
                case InsertionTransaction ins -> {
                    // COBOL Origin: 2110-ApplyInsertion
                    if (recordExists) {
                        logError(ins.gadgetId(), "Insert Error - Record already exists");
                    } else {
                        currentState = new Gadget(ins.gadgetId(), ins.name(), ins.quantity(), ins.price());
                        recordExists = true;
                    }
                }
                case PriceChangeTransaction upd -> {
                    // COBOL Origin: 2120-ApplyPriceChange
                    if (!recordExists) {
                        logError(upd.gadgetId(), "Price Update Error - No such record in Master");
                    } else {
                        currentState = currentState.withPrice(upd.newPrice());
                    }
                }
                case DeletionTransaction del -> {
                    // COBOL Origin: 2130-ApplyDeletion
                    if (!recordExists) {
                        logError(del.gadgetId(), "Delete Error - No such record in Master");
                    } else {
                        currentState = null;
                        recordExists = false;
                    }
                }
            }
        }
        return Optional.ofNullable(currentState);
    }

    /**
     * Simula a cláusula DISPLAY do COBOL para mensagens de erro.
     * COBOL Origin: DISPLAY ErrorMessage.
     * @param gadgetId O ID do gadget que causou o erro.
     * @param message A mensagem de erro.
     */
    private void logError(long gadgetId, String message) {
        System.err.printf("%06d - %s%n", gadgetId, message);
    }
}

// =====================================================================================
// 3. DOMAIN MODEL (ENTITIES AND VALUE OBJECTS)
// =====================================================================================

/**
 * Entidade de domínio que representa um item de estoque (Gadget).
 * Usamos um record Java 21 para imutabilidade e concisão. Os métodos 'with*'
 * permitem criar novas instâncias com valores modificados, seguindo padrões funcionais.
 *
 * COBOL Origin: MasterStockRec / NewStockRec.
 *
 * @param id           COBOL: GadgetID-MF
 * @param name         COBOL: GadgetName-MF
 * @param quantity     COBOL: QtyInStock-MF
 * @param price        COBOL: Price-MF
 */
record Gadget(long id, String name, int quantity, BigDecimal price) {
    public Gadget {
        Objects.requireNonNull(name, "Name cannot be null");
        Objects.requireNonNull(price, "Price cannot be null");
        if (id <= 0 || quantity < 0 || price.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Invalid arguments for Gadget");
        }
    }

    /**
     * Cria uma nova instância de Gadget com um preço atualizado.
     * @param newPrice O novo preço.
     * @return Uma nova instância de Gadget.
     */
    public Gadget withPrice(BigDecimal newPrice) {
        return new Gadget(this.id, this.name, this.quantity, newPrice);
    }
}

/**
 * Representa o tipo de uma transação.
 * COBOL Origin: 88 levels no campo TypeCode-TF (Insertion, Deletion, UpdatePrice).
 */
enum TransactionType {
    INSERTION(1),
    DELETION(2),
    PRICE_UPDATE(3);

    public final int code;

    TransactionType(int code) {
        this.code = code;
    }

    public static TransactionType fromCode(int code) {
        for (TransactionType type : values()) {
            if (type.code == code) {
                return type;
            }
        }
        throw new IllegalArgumentException("Invalid transaction type code: " + code);
    }
}

/**
 * Interface selada que representa o conceito de uma transação.
 * Permite tratar os diferentes tipos de transação de forma polimórfica.
 * COBOL Origin: TransactionFile record definitions.
 */
sealed interface Transaction permits InsertionTransaction, DeletionTransaction, PriceChangeTransaction {
    long gadgetId();
}

/**
 * Value Object para uma transação de inserção.
 * COBOL Origin: InsertionRec.
 */
record InsertionTransaction(long gadgetId, String name, int quantity, BigDecimal price) implements Transaction {}

/**
 * Value Object para uma transação de deleção.
 * COBOL Origin: DeletionRec.
 */
record DeletionTransaction(long gadgetId) implements Transaction {}

/**
 * Value Object para uma transação de atualização de preço.
 * COBOL Origin: PriceChangeRec.
 */
record PriceChangeTransaction(long gadgetId, BigDecimal newPrice) implements Transaction {}


// =====================================================================================
// 4. INFRASTRUCTURE (FILE HANDLERS)
// =====================================================================================

/**
 * Classe auxiliar para ler e parsear o arquivo mestre de estoque.
 * COBOL Origin: INPUT MasterStockFile, 5100-ReadMasterFile.
 */
class MasterFileReader implements Closeable {
    private final BufferedReader reader;

    public MasterFileReader(String filePath) throws IOException {
        this.reader = new BufferedReader(new FileReader(filePath));
    }

    /**
     * Lê a próxima linha do arquivo e a converte em um objeto Gadget.
     * @return Um Optional contendo o Gadget, ou vazio se o fim do arquivo foi alcançado.
     * @throws IOException Se ocorrer um erro de I/O.
     */
    public Gadget readNext() throws IOException {
        String line = reader.readLine();
        if (line == null) {
            // COBOL Origin: AT END SET EndOfMasterFile TO TRUE
            return null;
        }
        return parseLine(line);
    }

    private Gadget parseLine(String line) {
        // PIC 9(6)
        long id = Long.parseLong(line.substring(0, 6));
        // PIC X(30)
        String name = line.substring(6, 36).trim();
        // PIC 9(4)
        int quantity = Integer.parseInt(line.substring(36, 40));
        // PIC 9(4)V99
        BigDecimal price = new BigDecimal(line.substring(40, 46)).divide(BigDecimal.valueOf(100));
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
 * Classe auxiliar para ler e parsear o arquivo de transações.
 * COBOL Origin: INPUT TransactionFile, 5000-ReadTransFile.
 */
class TransactionFileReader implements Closeable {
    private final BufferedReader reader;

    public TransactionFileReader(String filePath) throws IOException {
        this.reader = new BufferedReader(new FileReader(filePath));
    }

    public Transaction readNext() throws IOException {
        String line = reader.readLine();
        if (line == null) {
            // COBOL Origin: AT END SET EndOfTransFile TO TRUE
            return null;
        }
        return parseLine(line);
    }

    private Transaction parseLine(String line) {
        // PIC 9
        int typeCode = Integer.parseInt(line.substring(0, 1));
        TransactionType type = TransactionType.fromCode(typeCode);

        // PIC 9(6)
        long gadgetId = Long.parseLong(line.substring(1, 7));

        return switch (type) {
            case INSERTION -> {
                // PIC X(30)
                String name = line.substring(7, 37).trim();
                // PIC 9(4)
                int quantity = Integer.parseInt(line.substring(37, 41));
                // PIC 9(4)V99
                BigDecimal price = new BigDecimal(line.substring(41, 47)).divide(BigDecimal.valueOf(100));
                yield new InsertionTransaction(gadgetId, name, quantity, price);
            }
            case DELETION -> new DeletionTransaction(gadgetId);
            case PRICE_UPDATE -> {
                // PIC 9(4)V99
                BigDecimal newPrice = new BigDecimal(line.substring(7, 13)).divide(BigDecimal.valueOf(100));
                yield new PriceChangeTransaction(gadgetId, newPrice);
            }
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
 * Classe auxiliar para escrever objetos Gadget no novo arquivo mestre.
 * COBOL Origin: OUTPUT NewStockFile, 6000-Write-NewStockRec.
 */
class NewMasterFileWriter implements Closeable {
    private final BufferedWriter writer;
    private final DecimalFormat priceFormatter = new DecimalFormat("000000");

    public NewMasterFileWriter(String filePath) throws IOException {
        this.writer = new BufferedWriter(new FileWriter(filePath));
    }

    /**
     * Formata um objeto Gadget em uma string de largura fixa e a escreve no arquivo.
     * @param gadget O objeto a ser escrito.
     */
    public void write(Gadget gadget) {
        try {
            writer.write(formatLine(gadget));
            writer.newLine();
        } catch (IOException e) {
            throw new RuntimeException("Failed to write to new master file", e);
        }
    }

    private String formatLine(Gadget gadget) {
        // Formata o preço de volta para PIC 9(4)V99 (e.g., 123.45 -> "012345")
        String formattedPrice = priceFormatter.format(gadget.price().multiply(BigDecimal.valueOf(100)).setScale(0, RoundingMode.HALF_UP));

        return String.format("%06d%-30s%04d%s",
            gadget.id(),
            gadget.name(),
            gadget.quantity(),
            formattedPrice
        );
    }

    @Override
    public void close() throws IOException {
        if (writer != null) {
            writer.close();
        }
    }
}