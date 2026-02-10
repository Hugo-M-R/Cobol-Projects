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
// 1. APPLICATION LAYER
// =====================================================================================

/**
 * Serviço de aplicação principal que orquestra a atualização do arquivo mestre de estoque.
 * Corresponde ao parágrafo '0000-Mainline' do programa COBOL BDS1003.
 * Este serviço é o ponto de entrada e coordena a leitura, processamento e escrita dos dados.
 */
public class Bds1003ApplicationService {

    // Nomes dos arquivos de entrada e saída. No COBOL, são definidos em FILE-CONTROL.
    private static final String MASTER_STOCK_FILE_IN = "MSTIN3.dat";
    private static final String TRANSACTION_FILE_IN = "TRANS3.dat";
    private static final String NEW_STOCK_FILE_OUT = "MSTOUT3.dat";

    private final StockUpdateService stockUpdateService;

    /**
     * Construtor que inicializa os serviços de domínio necessários.
     */
    public Bds1003ApplicationService() {
        this.stockUpdateService = new StockUpdateService();
    }

    /**
     * Ponto de entrada da aplicação. Instancia e executa o serviço.
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        try {
            new Bds1003ApplicationService().run();
            System.out.println("Processamento concluído com sucesso.");
        } catch (IOException e) {
            System.err.println("Ocorreu um erro de I/O durante o processamento: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("Ocorreu um erro inesperado: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Executa o fluxo principal do programa: abrir arquivos, processar e fechar arquivos.
     * Corresponde à sequência de PERFORM 1000-BOJ, 2000-Process, 3000-EOJ.
     * @throws IOException se ocorrer um erro ao ler ou escrever nos arquivos.
     */
    public void run() throws IOException {
        // O uso de try-with-resources garante que os arquivos sejam fechados automaticamente,
        // o que corresponde ao parágrafo '3000-EOJ' (CLOSE files).
        try (
            MasterStockFileReader masterReader = new MasterStockFileReader(MASTER_STOCK_FILE_IN);
            TransactionFileReader transactionReader = new TransactionFileReader(TRANSACTION_FILE_IN);
            NewStockFileWriter newStockWriter = new NewStockFileWriter(NEW_STOCK_FILE_OUT)
        ) {
            // Corresponde a '1000-BOJ' (OPEN files) e '2000-Process' (o processamento em si).
            stockUpdateService.processFiles(masterReader, transactionReader, newStockWriter);
        }
    }
}

// =====================================================================================
// 2. DOMAIN LAYER
// =====================================================================================

/**
 * Serviço de domínio responsável pela lógica de negócio principal de atualização do estoque.
 * Encapsula a lógica do parágrafo '2000-Process' e seus subparágrafos.
 */
class StockUpdateService {

    /**
     * Processa os arquivos de mestre e transação para gerar um novo arquivo mestre.
     * Implementa a lógica de "match/merge" sequencial do COBOL.
     *
     * @param masterReader      Leitor do arquivo mestre original.
     * @param transactionReader Leitor do arquivo de transações.
     * @param newStockWriter    Escritor do novo arquivo mestre.
     * @throws IOException se ocorrer um erro de I/O.
     */
    public void processFiles(MasterStockFileReader masterReader, TransactionFileReader transactionReader, NewStockFileWriter newStockWriter) throws IOException {
        // Corresponde a 'PERFORM 5100-ReadMasterFile' e 'PERFORM 5000-ReadTransFile' em 1000-BOJ.
        Optional<Gadget> currentMasterOpt = masterReader.readNext();
        Optional<Transaction> currentTransactionOpt = transactionReader.readNext();

        // Corresponde a 'PERFORM UNTIL EndOfMasterFile AND EndOfTransFile'.
        // O loop continua enquanto houver registros em pelo menos um dos arquivos.
        while (currentMasterOpt.isPresent() || currentTransactionOpt.isPresent()) {
            // Simula a lógica de HIGH-VALUES do COBOL para comparação quando um arquivo termina.
            long masterId = currentMasterOpt.map(Gadget::id).orElse(Long.MAX_VALUE);
            long transactionId = currentTransactionOpt.map(Transaction::gadgetId).orElse(Long.MAX_VALUE);

            // Corresponde a 'EVALUATE TRUE' em '2000-Process'.
            if (transactionId > masterId) {
                // Caso 1: O registro mestre não tem transação. Copia-o para o novo arquivo.
                // Corresponde ao parágrafo '2100-CopyToNewMaster'.
                Gadget master = currentMasterOpt.get();
                newStockWriter.write(master);
                currentMasterOpt = masterReader.readNext();
            } else if (transactionId == masterId) {
                // Caso 2: Encontrou uma transação para o registro mestre atual.
                // Corresponde ao parágrafo '2200-TryToApplyToMaster'.
                Gadget master = currentMasterOpt.get();
                Transaction transaction = currentTransactionOpt.get();

                boolean wasDeleted = applyTransactionToMaster(master, transaction);

                if (wasDeleted) {
                    // Se foi uma deleção, o registro mestre é descartado e lemos o próximo.
                    currentMasterOpt = masterReader.readNext();
                }
                // Se foi uma atualização, o registro mestre (agora modificado) é mantido na memória
                // para ser escrito quando a próxima transação for para um ID diferente, ou para ser
                // processado por outra transação com o mesmo ID.

                // Sempre lemos a próxima transação após processar a atual.
                currentTransactionOpt = transactionReader.readNext();
            } else { // transactionId < masterId
                // Caso 3: A transação não tem um registro mestre correspondente.
                // Corresponde ao parágrafo '2300-TryToInsert'.
                Transaction transaction = currentTransactionOpt.get();
                handleOrphanTransaction(transaction, newStockWriter);
                currentTransactionOpt = transactionReader.readNext();
            }
        }
    }

    /**
     * Aplica uma transação a um registro mestre correspondente.
     * Lógica extraída de '2200-TryToApplyToMaster'.
     *
     * @param master      O registro mestre a ser modificado.
     * @param transaction A transação a ser aplicada.
     * @return true se a transação foi uma deleção, false caso contrário.
     */
    private boolean applyTransactionToMaster(Gadget master, Transaction transaction) {
        // Usando pattern matching do Java 21 para tratar os tipos de transação.
        switch (transaction) {
            case Transaction.PriceUpdate update -> master.updatePrice(update.newPrice());
            case Transaction.Deletion ignored -> {
                return true; // Sinaliza que o mestre deve ser descartado.
            }
            case Transaction.Insertion ignored -> ErrorReporter.logInsertError(master.id());
        }
        return false;
    }

    /**
     * Lida com uma transação que não possui um registro mestre correspondente.
     * Lógica extraída de '2300-TryToInsert'.
     *
     * @param transaction    A transação "órfã".
     * @param newStockWriter O escritor para o novo arquivo mestre.
     * @throws IOException se ocorrer um erro de escrita.
     */
    private void handleOrphanTransaction(Transaction transaction, NewStockFileWriter newStockWriter) throws IOException {
        switch (transaction) {
            case Transaction.Insertion insertion -> {
                Gadget newGadget = new Gadget(
                    insertion.gadgetId(),
                    insertion.gadgetName(),
                    insertion.quantity(),
                    insertion.price()
                );
                newStockWriter.write(newGadget);
            }
            case Transaction.PriceUpdate update -> ErrorReporter.logPriceUpdateError(update.gadgetId());
            case Transaction.Deletion deletion -> ErrorReporter.logDeleteError(deletion.gadgetId());
        }
    }
}

/**
 * Entidade de domínio que representa um item de estoque (Gadget).
 * Corresponde à estrutura 'MasterStockRec' na FILE SECTION.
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

    public long id() {
        return id;
    }

    public String name() {
        return name;
    }

    public int quantityInStock() {
        return quantityInStock;
    }

    public BigDecimal price() {
        return price;
    }

    /**
     * Atualiza o preço do gadget. Corresponde a 'MOVE Price-PCR TO Price-MF'.
     * @param newPrice O novo preço.
     */
    public void updatePrice(BigDecimal newPrice) {
        this.price = newPrice;
    }

    @Override
    public String toString() {
        return "Gadget{" +
               "id=" + id +
               ", name='" + name + '\'' +
               ", quantityInStock=" + quantityInStock +
               ", price=" + price +
               '}';
    }
}

/**
 * Representa uma transação a ser aplicada ao arquivo mestre.
 * Usa uma interface selada (sealed interface) para modelar os diferentes tipos de transação
 * definidos em 'TransactionFile' (Insertion, Deletion, UpdatePrice).
 */
sealed interface Transaction {
    long gadgetId();

    /**
     * Value Object para uma transação de inserção.
     * Corresponde a 'InsertionRec' com TypeCode-TF = 1.
     */
    record Insertion(long gadgetId, String gadgetName, int quantity, BigDecimal price) implements Transaction {}

    /**
     * Value Object para uma transação de deleção.
     * Corresponde a 'DeletionRec' com TypeCode-TF = 2.
     */
    record Deletion(long gadgetId) implements Transaction {}

    /**
     * Value Object para uma transação de atualização de preço.
     * Corresponde a 'PriceChangeRec' com TypeCode-TF = 3.
     */
    record PriceUpdate(long gadgetId, BigDecimal newPrice) implements Transaction {}
}

// =====================================================================================
// 3. INFRASTRUCTURE LAYER
// =====================================================================================

/**
 * Classe auxiliar para ler e parsear o arquivo mestre de estoque (MasterStockFile).
 * Encapsula a lógica de I/O e a conversão de formato de arquivo para objetos de domínio.
 * Corresponde ao parágrafo '5100-ReadMasterFile'.
 */
class MasterStockFileReader implements AutoCloseable {
    private final BufferedReader reader;

    public MasterStockFileReader(String filePath) throws IOException {
        this.reader = Files.newBufferedReader(Paths.get(filePath));
    }

    /**
     * Lê a próxima linha do arquivo e a converte em um objeto Gadget.
     * @return um Optional contendo o Gadget, ou Optional.empty() se o fim do arquivo for alcançado.
     * @throws IOException se ocorrer um erro de leitura.
     */
    public Optional<Gadget> readNext() throws IOException {
        String line = reader.readLine();
        if (line == null) {
            return Optional.empty(); // Corresponde a 'AT END SET EndOfMasterFile TO TRUE'.
        }
        return Optional.of(parseLine(line));
    }

    private Gadget parseLine(String line) {
        // PIC 9(6) -> 6 chars
        long id = Long.parseLong(line.substring(0, 6));
        // PIC X(30) -> 30 chars
        String name = line.substring(6, 36).trim();
        // PIC 9(4) -> 4 chars
        int quantity = Integer.parseInt(line.substring(36, 40));
        // PIC 9(4)V99 -> 6 chars
        BigDecimal price = new BigDecimal(line.substring(40, 46)).divide(new BigDecimal("100"));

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
 * Classe auxiliar para ler e parsear o arquivo de transações (TransactionFile).
 * Lida com os diferentes formatos de registro baseados no código de tipo.
 * Corresponde ao parágrafo '5000-ReadTransFile'.
 */
class TransactionFileReader implements AutoCloseable {
    private final BufferedReader reader;

    public TransactionFileReader(String filePath) throws IOException {
        this.reader = Files.newBufferedReader(Paths.get(filePath));
    }

    /**
     * Lê a próxima linha do arquivo e a converte no tipo de Transação apropriado.
     * @return um Optional contendo a Transação, ou Optional.empty() no fim do arquivo.
     * @throws IOException se ocorrer um erro de leitura.
     */
    public Optional<Transaction> readNext() throws IOException {
        String line = reader.readLine();
        if (line == null) {
            return Optional.empty(); // Corresponde a 'AT END SET EndOfTransFile TO TRUE'.
        }
        return Optional.of(parseLine(line));
    }

    private Transaction parseLine(String line) {
        // PIC 9 -> 1 char
        int typeCode = Integer.parseInt(line.substring(0, 1));
        // PIC 9(6) -> 6 chars
        long gadgetId = Long.parseLong(line.substring(1, 7));

        return switch (typeCode) {
            case 1 -> parseInsertion(gadgetId, line); // 88 Insertion
            case 2 -> new Transaction.Deletion(gadgetId); // 88 Deletion
            case 3 -> parsePriceUpdate(gadgetId, line); // 88 UpdatePrice
            default -> throw new IllegalArgumentException("Código de transação inválido: " + typeCode);
        };
    }

    private Transaction.Insertion parseInsertion(long gadgetId, String line) {
        // PIC X(30)
        String name = line.substring(7, 37).trim();
        // PIC 9(4)
        int quantity = Integer.parseInt(line.substring(37, 41));
        // PIC 9(4)V99
        BigDecimal price = new BigDecimal(line.substring(41, 47)).divide(new BigDecimal("100"));
        return new Transaction.Insertion(gadgetId, name, quantity, price);
    }

    private Transaction.PriceUpdate parsePriceUpdate(long gadgetId, String line) {
        // PIC 9(4)V99
        BigDecimal newPrice = new BigDecimal(line.substring(7, 13)).divide(new BigDecimal("100"));
        return new Transaction.PriceUpdate(gadgetId, newPrice);
    }



    @Override
    public void close() throws IOException {
        if (reader != null) {
            reader.close();
        }
    }
}

/**
 * Classe auxiliar para escrever objetos Gadget no novo arquivo mestre (NewStockFile).
 * Encapsula a formatação dos dados para o formato de arquivo de largura fixa.
 * Corresponde ao parágrafo '6000-Write-NewStockRec'.
 */
class NewStockFileWriter implements AutoCloseable {
    private final BufferedWriter writer;

    public NewStockFileWriter(String filePath) throws IOException {
        this.writer = Files.newBufferedWriter(Paths.get(filePath));
    }

    /**
     * Formata e escreve um objeto Gadget no arquivo.
     * @param gadget O objeto a ser escrito.
     * @throws IOException se ocorrer um erro de escrita.
     */
    public void write(Gadget gadget) throws IOException {
        String line = String.format("%06d%-30s%04d%06d",
            gadget.id(),
            gadget.name(),
            gadget.quantityInStock(),
            gadget.price().multiply(new BigDecimal("100")).setScale(0, RoundingMode.HALF_UP).longValue()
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
 * Classe utilitária para reportar erros, similar à 'ErrorMessage' na WORKING-STORAGE.
 * Centraliza a formatação e exibição de mensagens de erro.
 */
class ErrorReporter {
    private static final String INSERT_ERROR_MSG = "Insert Error - Record already exists";
    private static final String DELETE_ERROR_MSG = "Delete Error - No such record in Master";
    private static final String PRICE_UPDATE_ERROR_MSG = "Price Update Error - No such record in Master";

    public static void logInsertError(long gadgetId) {
        logError(gadgetId, INSERT_ERROR_MSG);
    }

    public static void logDeleteError(long gadgetId) {
        logError(gadgetId, DELETE_ERROR_MSG);
    }

    public static void logPriceUpdateError(long gadgetId) {
        logError(gadgetId, PRICE_UPDATE_ERROR_MSG);
    }

    private static void logError(long gadgetId, String message) {
        // Corresponde a 'DISPLAY ErrorMessage'.
        System.err.printf("%06d - %s%n", gadgetId, message);
    }
}