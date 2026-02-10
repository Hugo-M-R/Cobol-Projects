package com.converted.cobol.mainframe.zos.normal;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Serviço de aplicação principal que orquestra a atualização de um arquivo mestre
 * de estoque com base em um arquivo de transações. Este serviço refatora a lógica
 * do programa COBOL BDS1004.
 *
 * @see #run() para o fluxo principal de execução.
 * @author COBOL to Java 21 Conversion Expert
 */
public class Bds1004ApplicationService {

    private final StockUpdateService stockUpdateService;
    private final String masterFileName;
    private final String transactionFileName;
    private final String newMasterFileName;

    /**
     * Constrói o serviço de aplicação, inicializando seus serviços de domínio e
     * configurando os nomes dos arquivos de I/O.
     */
    public Bds1004ApplicationService() {
        this.stockUpdateService = new StockUpdateService();
        // Nomes de arquivo hardcoded para corresponder ao exemplo COBOL.
        // Em uma aplicação real, seriam configuráveis.
        this.masterFileName = "c10-4master.dat.txt";
        this.transactionFileName = "c10-4trans.dat.txt";
        this.newMasterFileName = "c10-4newmast.dat.txt";
    }

    /**
     * Ponto de entrada principal da aplicação.
     * Apenas instancia e executa o serviço de aplicação.
     *
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        new Bds1004ApplicationService().run();
    }

    /**
     * Orquestra o processo de atualização de arquivos, espelhando a lógica
     * da PROCEDURE DIVISION do programa COBOL BDS1004.
     * O fluxo segue o algoritmo "balanced line" para atualização de arquivos sequenciais.
     */
    public void run() {
        System.out.println("Iniciando o processo de atualização de arquivo mestre...");

        // Corresponde a 1000-BOJ: OPEN dos arquivos.
        // try-with-resources garante o fechamento (3000-EOJ).
        try (MasterStockFileReader masterReader = new MasterStockFileReader(masterFileName);
             TransactionFileReader transactionReader = new TransactionFileReader(transactionFileName);
             NewStockFileWriter newMasterWriter = new NewStockFileWriter(newMasterFileName)) {

            // Corresponde a 5100-ReadMasterFile e 5000-ReadTransFile iniciais.
            Optional<StockItem> currentMaster = masterReader.readNext();
            Optional<Transaction> currentTransaction = transactionReader.readNext();

            // Corresponde ao loop principal em 2000-Process.
            while (currentMaster.isPresent() || currentTransaction.isPresent()) {
                // Corresponde a 2010-ChooseNextKey.
                long currentKey = chooseNextKey(currentMaster, currentTransaction);

                // Corresponde a 2020-SetInitialStatus.
                Optional<StockItem> initialMasterForKey = Optional.empty();
                if (currentMaster.isPresent() && currentMaster.get().getGadgetId() == currentKey) {
                    initialMasterForKey = currentMaster;
                    currentMaster = masterReader.readNext(); // Avança o arquivo mestre.
                }

                // Agrupa todas as transações para a chave atual.
                List<Transaction> transactionsForKey = new ArrayList<>();
                while (currentTransaction.isPresent() && currentTransaction.get().getGadgetId() == currentKey) {
                    transactionsForKey.add(currentTransaction.get());
                    currentTransaction = transactionReader.readNext(); // Avança o arquivo de transação.
                }

                // Corresponde a 2100-ProcessOneTransaction e sub-parágrafos.
                // A lógica de negócio é delegada ao serviço de domínio.
                Optional<StockItem> updatedStockItem = stockUpdateService.processGroup(currentKey, initialMasterForKey, transactionsForKey);

                // Corresponde a 6000-Write-NewStockRec, se aplicável.
                updatedStockItem.ifPresent(newMasterWriter::write);
            }

        } catch (IOException e) {
            System.err.println("Ocorreu um erro de I/O fatal: " + e.getMessage());
            e.printStackTrace();
        }

        System.out.println("Processo de atualização de arquivo concluído.");
    }

    /**
     * Determina a próxima chave a ser processada com base nos registros atuais
     * do arquivo mestre e de transação.
     * Refatora a lógica do parágrafo 2010-ChooseNextKey.
     *
     * @param master      O registro mestre atual.
     * @param transaction A transação atual.
     * @return A menor das chaves disponíveis, ou a única chave se um dos arquivos chegou ao fim.
     */
    private long chooseNextKey(Optional<StockItem> master, Optional<Transaction> transaction) {
        long masterKey = master.map(StockItem::getGadgetId).orElse(Long.MAX_VALUE);
        long transactionKey = transaction.map(Transaction::getGadgetId).orElse(Long.MAX_VALUE);
        return Math.min(masterKey, transactionKey);
    }
}

/**
 * Entidade de domínio que representa um item de estoque (Gadget).
 * Corresponde à estrutura de registro `MasterStockRec`.
 */
class StockItem {
    private final long gadgetId;
    private final String gadgetName;
    private final int quantityInStock;
    private BigDecimal price; // Mutável para permitir atualizações de preço.

    public StockItem(long gadgetId, String gadgetName, int quantityInStock, BigDecimal price) {
        this.gadgetId = gadgetId;
        this.gadgetName = gadgetName;
        this.quantityInStock = quantityInStock;
        this.price = price;
    }

    /**
     * Atualiza o preço do item de estoque.
     * Corresponde a `MOVE Price-PCR TO Price-NSF`.
     * @param newPrice O novo preço.
     */
    public void updatePrice(BigDecimal newPrice) {
        this.price = newPrice;
    }

    // Getters
    public long getGadgetId() { return gadgetId; }
    public String getGadgetName() { return gadgetName; }
    public int getQuantityInStock() { return quantityInStock; }
    public BigDecimal getPrice() { return price; }
}

/**
 * Interface selada (sealed interface) que representa uma transação a ser aplicada.
 * Modela os diferentes tipos de registro do `TransactionFile`.
 * O uso de uma interface selada com `records` é uma abordagem moderna e segura em Java.
 */
sealed interface Transaction {
    long getGadgetId();
}

/**
 * Representa uma transação de inserção (TypeCode 1).
 */
record InsertionTransaction(long gadgetId, String gadgetName, int quantity, BigDecimal price) implements Transaction {}

/**
 * Representa uma transação de exclusão (TypeCode 2).
 */
record DeletionTransaction(long gadgetId) implements Transaction {}

/**
 * Representa uma transação de atualização de preço (TypeCode 3).
 */
record PriceUpdateTransaction(long gadgetId, BigDecimal newPrice) implements Transaction {}


/**
 * Serviço de domínio responsável por encapsular a lógica de negócio principal
 * de aplicar um conjunto de transações a um item de estoque.
 */
class StockUpdateService {

    /**
     * Processa um grupo de transações para uma chave específica.
     * Refatora a lógica dos parágrafos 2110, 2120 e 2130.
     *
     * @param key A chave (GadgetID) sendo processada.
     * @param initialMaster O estado inicial do item do arquivo mestre (se existir).
     * @param transactions A lista de transações para esta chave.
     * @return O estado final do StockItem após aplicar as transações, ou Optional.empty() se foi deletado.
     */
    public Optional<StockItem> processGroup(long key, Optional<StockItem> initialMaster, List<Transaction> transactions) {
        // O estado `recordExists` espelha a flag `RecordInMaster` do COBOL.
        boolean recordExists = initialMaster.isPresent();
        Optional<StockItem> currentItemState = initialMaster;

        for (Transaction tx : transactions) {
            switch (tx) {
                case InsertionTransaction ins -> {
                    // Lógica de 2110-ApplyInsertion
                    if (recordExists) {
                        reportError(key, "Insert Error - Record already exists");
                    } else {
                        recordExists = true;
                        currentItemState = Optional.of(new StockItem(ins.gadgetId(), ins.gadgetName(), ins.quantity(), ins.price()));
                    }
                }
                case PriceUpdateTransaction upd -> {
                    // Lógica de 2120-ApplyPriceChange
                    if (!recordExists) {
                        reportError(key, "Price Update Error - No such record in Master");
                    } else {
                        currentItemState.ifPresent(item -> item.updatePrice(upd.newPrice()));
                    }
                }
                case DeletionTransaction del -> {
                    // Lógica de 2130-ApplyDeletion
                    if (!recordExists) {
                        reportError(key, "Delete Error - No such record in Master");
                    } else {
                        recordExists = false;
                        currentItemState = Optional.empty();
                    }
                }
            }
        }
        return currentItemState;
    }

    /**
     * Exibe uma mensagem de erro no console.
     * Corresponde a `DISPLAY ErrorMessage`.
     * @param gadgetId O ID do gadget relacionado ao erro.
     * @param message A mensagem de erro.
     */
    private void reportError(long gadgetId, String message) {
        System.err.printf("%06d - %s%n", gadgetId, message);
    }
}

/**
 * Classe de infraestrutura para ler e parsear o arquivo mestre de estoque.
 * Encapsula a lógica de I/O do parágrafo 5100-ReadMasterFile.
 */
class MasterStockFileReader implements AutoCloseable {
    private final BufferedReader reader;

    public MasterStockFileReader(String fileName) throws IOException {
        this.reader = new BufferedReader(new FileReader(fileName));
    }

    /**
     * Lê a próxima linha do arquivo e a converte em um objeto StockItem.
     * @return Um Optional contendo o StockItem, ou Optional.empty() se o fim do arquivo for alcançado.
     * @throws IOException Se ocorrer um erro de I/O.
     */
    public Optional<StockItem> readNext() throws IOException {
        String line = reader.readLine();
        if (line == null) {
            return Optional.empty(); // Fim do arquivo (AT END)
        }

        // Parse do registro de formato fixo baseado nas cláusulas PIC.
        long gadgetId = Long.parseLong(line.substring(0, 6));
        String gadgetName = line.substring(6, 36).trim();
        int qty = Integer.parseInt(line.substring(36, 40));
        BigDecimal price = new BigDecimal(line.substring(40, 46)).movePointLeft(2);

        return Optional.of(new StockItem(gadgetId, gadgetName, qty, price));
    }

    @Override
    public void close() throws IOException {
        reader.close();
    }
}

/**
 * Classe de infraestrutura para ler e parsear o arquivo de transações.
 * Encapsula a lógica de I/O do parágrafo 5000-ReadTransFile.
 */
class TransactionFileReader implements AutoCloseable {
    private final BufferedReader reader;

    public TransactionFileReader(String fileName) throws IOException {
        this.reader = new BufferedReader(new FileReader(fileName));
    }

    /**
     * Lê a próxima linha do arquivo e a converte em um objeto Transaction apropriado.
     * @return Um Optional contendo a Transaction, ou Optional.empty() se o fim do arquivo for alcançado.
     * @throws IOException Se ocorrer um erro de I/O.
     */
    public Optional<Transaction> readNext() throws IOException {
        String line = reader.readLine();
        if (line == null) {
            return Optional.empty(); // Fim do arquivo (AT END)
        }

        // Parse do tipo e ID, comuns a todas as transações.
        int typeCode = Integer.parseInt(line.substring(0, 1));
        long gadgetId = Long.parseLong(line.substring(1, 7));

        return switch (typeCode) {
            case 1 -> parseInsertion(line, gadgetId);
            case 2 -> Optional.of(new DeletionTransaction(gadgetId));
            case 3 -> parsePriceUpdate(line, gadgetId);
            default -> {
                System.err.println("Aviso: Código de transação desconhecido encontrado: " + typeCode);
                yield Optional.empty(); // Ignora transações inválidas
            }
        };
    }

    private Optional<Transaction> parseInsertion(String line, long gadgetId) {
        String gadgetName = line.substring(7, 37).trim();
        int qty = Integer.parseInt(line.substring(37, 41));
        BigDecimal price = new BigDecimal(line.substring(41, 47)).movePointLeft(2);
        return Optional.of(new InsertionTransaction(gadgetId, gadgetName, qty, price));
    }

    private Optional<Transaction> parsePriceUpdate(String line, long gadgetId) {
        BigDecimal newPrice = new BigDecimal(line.substring(7, 13)).movePointLeft(2);
        return Optional.of(new PriceUpdateTransaction(gadgetId, newPrice));
    }

    @Override
    public void close() throws IOException {
        reader.close();
    }
}

/**
 * Classe de infraestrutura para escrever objetos StockItem no novo arquivo mestre.
 * Encapsula a lógica de I/O do parágrafo 6000-Write-NewStockRec.
 */
class NewStockFileWriter implements AutoCloseable {
    private final BufferedWriter writer;

    public NewStockFileWriter(String fileName) throws IOException {
        this.writer = new BufferedWriter(new FileWriter(fileName));
    }

    /**
     * Formata e escreve um StockItem no arquivo de saída.
     * @param item O item de estoque a ser escrito.
     */
    public void write(StockItem item) {
        try {
            // Formata o objeto de volta para uma string de formato fixo.
            String line = String.format("%06d%-30s%04d%06d",
                item.getGadgetId(),
                item.getGadgetName(),
                item.getQuantityInStock(),
                item.getPrice().movePointRight(2).longValueExact());
            writer.write(line);
            writer.newLine();
        } catch (IOException e) {
            System.err.println("Erro ao escrever no novo arquivo mestre: " + e.getMessage());
            // Em uma aplicação real, uma exceção mais específica poderia ser lançada.
        }
    }

    @Override
    public void close() throws IOException {
        writer.close();
    }
}