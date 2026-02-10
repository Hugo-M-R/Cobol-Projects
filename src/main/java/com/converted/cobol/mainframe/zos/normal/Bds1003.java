package com.converted.cobol.mainframe.zos.normal;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.DecimalFormat;
import java.util.Objects;
import java.util.Optional;

// ############################################################################
// # 1. APPLICATION LAYER
// ############################################################################

/**
 * Serviço de aplicação principal que orquestra a atualização do arquivo mestre de estoque.
 * Substitui a PROCEDURE DIVISION do programa COBOL BDS1003.
 * O fluxo principal é controlado pelo método {@code run()}, que coordena a leitura
 * de transações e do arquivo mestre, aplica as regras de negócio e escreve o novo
 * arquivo mestre.
 */
public class Bds1003ApplicationService {

    // Nomes de arquivos baseados nas cláusulas ASSIGN TO do COBOL
    private static final String MASTER_STOCK_FILE_IN = "MSTIN3";
    private static final String TRANSACTION_FILE_IN = "TRANS3";
    private static final String NEW_STOCK_FILE_OUT = "MSTOUT3";

    private final StockUpdateService stockUpdateService;
    private final ErrorReporter errorReporter;

    /**
     * Constrói o serviço de aplicação, injetando suas dependências.
     */
    public Bds1003ApplicationService() {
        this.errorReporter = new ErrorReporter();
        this.stockUpdateService = new StockUpdateService(this.errorReporter);
    }

    /**
     * Ponto de entrada principal da aplicação.
     * @param args Argumentos da linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        // Apenas instancia e executa o serviço de aplicação.
        // Nenhuma lógica de negócio deve estar aqui.
        new Bds1003ApplicationService().run();
    }

    /**
     * Executa o processo de atualização de ponta a ponta.
     * Corresponde ao parágrafo 0000-Mainline do COBOL.
     */
    public void run() {
        // O try-with-resources garante que os arquivos sejam fechados (similar ao 3000-EOJ).
        try (
            MasterStockFileReader masterReader = new MasterStockFileReader(MASTER_STOCK_FILE_IN);
            TransactionFileReader transactionReader = new TransactionFileReader(TRANSACTION_FILE_IN);
            NewStockFileWriter newMasterWriter = new NewStockFileWriter(NEW_STOCK_FILE_OUT)
        ) {
            // Corresponde ao 1000-BOJ (Begin Of Job)
            initialize(masterReader, transactionReader);

            // Corresponde ao 2000-Process
            processFiles(masterReader, transactionReader, newMasterWriter);

        } catch (IOException e) {
            System.err.println("Erro fatal de I/O: " + e.getMessage());
            e.printStackTrace();
        }
        // O 3000-EOJ (End Of Job) é tratado automaticamente pelo try-with-resources.
    }

    /**
     * Realiza a leitura inicial dos arquivos.
     * @param masterReader Leitor do arquivo mestre.
     * @param transactionReader Leitor do arquivo de transações.
     * @throws IOException Se ocorrer um erro de leitura.
     */
    private void initialize(MasterStockFileReader masterReader, TransactionFileReader transactionReader) throws IOException {
        masterReader.readNext();
        transactionReader.readNext();
    }



    /**
     * Loop principal que processa os registros dos arquivos mestre e de transação.
     * Implementa a lógica de comparação de chaves do parágrafo 2000-Process.
     * @param masterReader Leitor do arquivo mestre.
     * @param transactionReader Leitor do arquivo de transações.
     * @param newMasterWriter Escritor do novo arquivo mestre.
     * @throws IOException Se ocorrer um erro de I/O.
     */
    private void processFiles(MasterStockFileReader masterReader, TransactionFileReader transactionReader, NewStockFileWriter newMasterWriter) throws IOException {
        // PERFORM UNTIL EndOfMasterFile AND EndOfTransFile
        while (masterReader.hasCurrent() || transactionReader.hasCurrent()) {
            Optional<Gadget> currentMaster = masterReader.getCurrent();
            Optional<Transaction> currentTransaction = transactionReader.getCurrent();

            // Caso 1: Fim do arquivo de transações, copia o resto do mestre.
            if (currentMaster.isPresent() && currentTransaction.isEmpty()) {
                copyMasterToNewFile(currentMaster.get(), newMasterWriter, masterReader);
                continue;
            }

            // Caso 2: Fim do arquivo mestre, processa o resto das transações (devem ser inserções ou erros).
            if (currentMaster.isEmpty() && currentTransaction.isPresent()) {
                processTransactionWithoutMaster(currentTransaction.get(), newMasterWriter, transactionReader);
                continue;
            }
            
            // Caso 3: Ambos os arquivos têm registros, compara as chaves.
            if (currentMaster.isPresent() && currentTransaction.isPresent()) {
                Gadget master = currentMaster.get();
                Transaction transaction = currentTransaction.get();

                long masterId = master.getId();
                long transactionId = transaction.gadgetId();

                // WHEN GadgetId-TF > GadgetId-MF
                if (transactionId > masterId) {
                    copyMasterToNewFile(master, newMasterWriter, masterReader);
                }
                // WHEN GadgetId-TF = GadgetId-MF
                else if (transactionId == masterId) {
                    applyTransactionToMaster(master, transaction, masterReader, transactionReader);
                }
                // WHEN GadgetId-TF < GadgetId-MF
                else { // transactionId < masterId
                    processTransactionWithoutMaster(transaction, newMasterWriter, transactionReader);
                }
            }
        }
    }

    /**
     * Copia o registro mestre atual para o novo arquivo e lê o próximo.
     * Corresponde ao parágrafo 2100-CopyToNewMaster.
     */
    private void copyMasterToNewFile(Gadget master, NewStockFileWriter writer, MasterStockFileReader reader) throws IOException {
        writer.write(master);
        reader.readNext();
    }

    /**
     * Aplica uma transação a um registro mestre correspondente.
     * Corresponde ao parágrafo 2200-TryToApplyToMaster.
     */
    private void applyTransactionToMaster(Gadget master, Transaction transaction, MasterStockFileReader masterReader, TransactionFileReader transactionReader) throws IOException {
        Optional<Gadget> updatedMaster = stockUpdateService.applyUpdate(master, transaction);
        
        // Se a transação foi uma deleção, o serviço retorna um Optional vazio.
        // Neste caso, não escrevemos o registro e lemos o próximo mestre.
        if (updatedMaster.isEmpty()) { // Deletion
            masterReader.readNext();
        }
        // Para outros casos (update ou erro de inserção), o registro mestre (modificado ou não) é mantido
        // para ser potencialmente processado por outras transações com o mesmo ID ou escrito no próximo ciclo.
        
        // Sempre lê a próxima transação após processar a atual.
        transactionReader.readNext();
    }

    /**
     * Processa uma transação que não tem um registro mestre correspondente.
     * Deve ser uma inserção; caso contrário, é um erro.
     * Corresponde ao parágrafo 2300-TryToInsert.
     */
    private void processTransactionWithoutMaster(Transaction transaction, NewStockFileWriter writer, TransactionFileReader reader) throws IOException {
        Optional<Gadget> newGadget = stockUpdateService.applyInsert(transaction);
        
        // Se a inserção foi bem-sucedida, escreve o novo gadget.
        newGadget.ifPresent(gadget -> {
            try {
                writer.write(gadget);
            } catch (IOException e) {
                throw new RuntimeException(e); // Encapsula a exceção para o lambda
            }
        });
        
        // Lê a próxima transação.
        reader.readNext();
    }
}


// ############################################################################
// # 2. DOMAIN LAYER (ENTITIES, VALUE OBJECTS, DOMAIN SERVICES)
// ############################################################################

/**
 * Entidade de domínio que representa um Gadget no estoque.
 * Corresponde à estrutura de registro 01 MasterStockRec.
 * É uma classe mutável para permitir atualizações de preço.
 */
class Gadget {
    private final long id;
    private final String name;
    private final int quantityInStock;
    private BigDecimal price;

    public Gadget(long id, String name, int quantityInStock, BigDecimal price) {
        this.id = id;
        this.name = name;
        this.quantityInStock = quantityInStock;
        this.price = price;
    }

    public long getId() { return id; }
    public String getName() { return name; }
    public int getQuantityInStock() { return quantityInStock; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    @Override
    public String toString() {
        return "Gadget{" + "id=" + id + ", name='" + name + '\'' + ", quantityInStock=" + quantityInStock + ", price=" + price + '}';
    }
}

/**
 * Value Object que representa uma transação a ser aplicada.
 * Corresponde às estruturas 01 InsertionRec, 01 DeletionRec, 01 PriceChangeRec.
 * Usamos um record Java 21 para imutabilidade.
 */
record Transaction(
    TransactionType type,
    long gadgetId,
    String gadgetName, // Apenas para inserção
    int quantityInStock, // Apenas para inserção
    BigDecimal newPrice // Apenas para inserção ou atualização de preço
) {}

/**
 * Enum que representa os tipos de transação.
 * Corresponde aos 88-levels (Insertion, Deletion, UpdatePrice).
 */
enum TransactionType {
    INSERTION(1),
    DELETION(2),
    UPDATE_PRICE(3);

    private final int code;

    TransactionType(int code) {
        this.code = code;
    }

    public static TransactionType fromCode(int code) {
        for (TransactionType type : values()) {
            if (type.code == code) {
                return type;
            }
        }
        throw new IllegalArgumentException("Código de transação inválido: " + code);
    }
}

/**
 * Serviço de domínio que encapsula a lógica de negócio para aplicar transações.
 * Contém a lógica dos parágrafos 2200-TryToApplyToMaster e 2300-TryToInsert.
 */
class StockUpdateService {
    private final ErrorReporter errorReporter;

    public StockUpdateService(ErrorReporter errorReporter) {
        this.errorReporter = errorReporter;
    }

    /**
     * Aplica uma transação a um registro mestre existente (quando os IDs coincidem).
     * @param master O gadget do arquivo mestre.
     * @param transaction A transação a ser aplicada.
     * @return Um Optional contendo o gadget atualizado, ou um Optional vazio se o gadget foi deletado.
     */
    public Optional<Gadget> applyUpdate(Gadget master, Transaction transaction) {
        switch (transaction.type()) {
            case UPDATE_PRICE:
                // MOVE Price-PCR TO Price-MF
                master.setPrice(transaction.newPrice());
                return Optional.of(master);
            case DELETION:
                // PERFORM 5100-ReadMasterFile (a lógica de pular a escrita é tratada no serviço de aplicação)
                return Optional.empty(); // Sinaliza que o registro foi deletado
            case INSERTION:
                // SET InsertError TO TRUE, DISPLAY ErrorMessage
                errorReporter.logInsertError(transaction.gadgetId());
                return Optional.of(master); // Retorna o mestre original, pois a inserção falhou
            default:
                return Optional.of(master); // Caso inesperado, não faz nada
        }
    }

    /**
     * Tenta aplicar uma transação que não tem um mestre correspondente (deve ser uma inserção).
     * @param transaction A transação a ser aplicada.
     * @return Um Optional contendo o novo Gadget se a inserção for válida, caso contrário, um Optional vazio.
     */
    public Optional<Gadget> applyInsert(Transaction transaction) {
        if (transaction.type() == TransactionType.INSERTION) {
            // MOVE ... TO ...-NSF
            Gadget newGadget = new Gadget(
                transaction.gadgetId(),
                transaction.gadgetName(),
                transaction.quantityInStock(),
                transaction.newPrice()
            );
            return Optional.of(newGadget);
        } else {
            // IF UpdatePrice SET PriceUpdateError...
            // IF Deletion SET DeleteError...
            // DISPLAY ErrorMessage
            if (transaction.type() == TransactionType.UPDATE_PRICE) {
                errorReporter.logPriceUpdateError(transaction.gadgetId());
            } else if (transaction.type() == TransactionType.DELETION) {
                errorReporter.logDeleteError(transaction.gadgetId());
            }
            return Optional.empty();
        }
    }
}


// ############################################################################
// # 3. INFRASTRUCTURE LAYER (FILE HANDLERS, ERROR REPORTING)
// ############################################################################

/**
 * Classe auxiliar para reportar erros, similar ao DISPLAY ErrorMessage do COBOL.
 */
class ErrorReporter {
    public void logInsertError(long gadgetId) {
        System.out.printf("%06d - Insert Error - Record already exists%n", gadgetId);
    }

    public void logDeleteError(long gadgetId) {
        System.out.printf("%06d - Delete Error - No such record in Master%n", gadgetId);
    }

    public void logPriceUpdateError(long gadgetId) {
        System.out.printf("%06d - Price Update Error - No such record in Master%n", gadgetId);
    }
}

/**
 * Classe utilitária para conversão de formatos entre COBOL e Java.
 */
class CobolFormatter {
    private static final DecimalFormat PRICE_FORMAT_OUT = new DecimalFormat("000000");

    /**
     * Converte uma string de preço COBOL (PIC 9(4)V99) para BigDecimal.
     * @param priceString A string de 6 dígitos (ex: "012345").
     * @return O BigDecimal correspondente (ex: 123.45).
     */
    public static BigDecimal parsePrice(String priceString) {
        return new BigDecimal(priceString).divide(new BigDecimal("100"), 2, RoundingMode.UNNECESSARY);
    }

    /**
     * Formata um BigDecimal para uma string de preço COBOL (PIC 9(4)V99).
     * @param price O BigDecimal a ser formatado.
     * @return A string de 6 dígitos.
     */
    public static String formatPrice(BigDecimal price) {
        BigDecimal scaledPrice = price.multiply(new BigDecimal("100")).setScale(0, RoundingMode.HALF_UP);
        return PRICE_FORMAT_OUT.format(scaledPrice);
    }

    /**
     * Preenche uma string com espaços à direita até o comprimento desejado.
     * @param text O texto original.
     * @param length O comprimento final.
     * @return A string preenchida.
     */
    public static String padRight(String text, int length) {
        return String.format("%-" + length + "s", text);
    }
}

/**
 * Leitor para o arquivo mestre de estoque (MasterStockFile).
 * Encapsula a lógica de I/O e parsing de registros.
 * Corresponde ao parágrafo 5100-ReadMasterFile.
 */
class MasterStockFileReader implements AutoCloseable {
    private final BufferedReader reader;
    private Optional<Gadget> currentRecord = Optional.empty();

    public MasterStockFileReader(String filePath) throws IOException {
        this.reader = Files.newBufferedReader(Paths.get(filePath));
    }

    public void readNext() throws IOException {
        String line = reader.readLine();
        if (line == null) {
            // AT END SET EndOfMasterFile TO TRUE
            this.currentRecord = Optional.empty();
        } else {
            this.currentRecord = Optional.of(parseLine(line));
        }
    }

    public Optional<Gadget> getCurrent() {
        return currentRecord;
    }

    public boolean hasCurrent() {
        return currentRecord.isPresent();
    }

    private Gadget parseLine(String line) {
        // Mapeia o layout do MasterStockRec
        long id = Long.parseLong(line.substring(0, 6));
        String name = line.substring(6, 36).trim();
        int qty = Integer.parseInt(line.substring(36, 40));
        BigDecimal price = CobolFormatter.parsePrice(line.substring(40, 46));
        return new Gadget(id, name, qty, price);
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
 * Encapsula a lógica de I/O e parsing dos diferentes tipos de registro.
 * Corresponde ao parágrafo 5000-ReadTransFile.
 */
class TransactionFileReader implements AutoCloseable {
    private final BufferedReader reader;
    private Optional<Transaction> currentRecord = Optional.empty();

    public TransactionFileReader(String filePath) throws IOException {
        this.reader = Files.newBufferedReader(Paths.get(filePath));
    }



    public void readNext() throws IOException {
        String line = reader.readLine();
        if (line == null) {
            // AT END SET EndOfTransFile TO TRUE
            this.currentRecord = Optional.empty();
        } else {
            this.currentRecord = Optional.of(parseLine(line));
        }
    }

    public Optional<Transaction> getCurrent() {
        return currentRecord;
    }

    public boolean hasCurrent() {
        return currentRecord.isPresent();
    }

    private Transaction parseLine(String line) {
        // Mapeia os diferentes layouts do TransactionFile
        int typeCode = Integer.parseInt(line.substring(0, 1));
        TransactionType type = TransactionType.fromCode(typeCode);
        long gadgetId = Long.parseLong(line.substring(1, 7));

        String gadgetName = null;
        int qty = 0;
        BigDecimal price = null;

        switch (type) {
            case INSERTION:
                // Layout do InsertionRec
                gadgetName = line.substring(7, 37).trim();
                qty = Integer.parseInt(line.substring(37, 41));
                price = CobolFormatter.parsePrice(line.substring(41, 47));
                break;
            case UPDATE_PRICE:
                // Layout do PriceChangeRec
                price = CobolFormatter.parsePrice(line.substring(7, 13));
                break;
            case DELETION:
                // Layout do DeletionRec (não tem mais campos relevantes)
                break;
        }
        return new Transaction(type, gadgetId, gadgetName, qty, price);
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
 * Encapsula a lógica de formatação e escrita dos registros.
 * Corresponde ao parágrafo 6000-Write-NewStockRec.
 */
class NewStockFileWriter implements AutoCloseable {
    private final BufferedWriter writer;

    public NewStockFileWriter(String filePath) throws IOException {
        this.writer = Files.newBufferedWriter(Paths.get(filePath));
    }

    public void write(Gadget gadget) throws IOException {
        // WRITE NewStockRec
        String line = formatLine(gadget);
        writer.write(line);
        writer.newLine();
    }

    private String formatLine(Gadget gadget) {
        // Formata o Gadget de volta para o layout do NewStockRec
        String id = String.format("%06d", gadget.getId());
        String name = CobolFormatter.padRight(gadget.getName(), 30);
        String qty = String.format("%04d", gadget.getQuantityInStock());
        String price = CobolFormatter.formatPrice(gadget.getPrice());
        return id + name + qty + price;
    }

    @Override
    public void close() throws IOException {
        if (writer != null) {
            writer.close();
        }
    }
}