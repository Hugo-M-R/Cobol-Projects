package com.converted.cobol.mainframe.zos.ecbap;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.DecimalFormat;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;

/**
 * Serviço de aplicação principal que orquestra o processamento do relatório FAVRPT,
 * substituindo o programa COBOL FAVRPT.
 * Este serviço é o ponto de entrada e coordena a leitura de dados, a aplicação
 * da lógica de negócio e a geração da saída.
 */
public class FavrptApplicationService {

    // Dependências injetadas via construtor para facilitar testes e manutenção.
    private final MusicalGroupRepository musicalGroupRepository;
    private final ReportGenerationService reportGenerationService;
    private final ReportPrinter reportPrinter;

    /**
     * Construtor que inicializa os serviços e repositórios necessários.
     */
    public FavrptApplicationService() {
        // No COBOL, o nome do arquivo era fixo. Em uma aplicação real,
        // isso viria de um arquivo de configuração.
        // Path: "../../../common/data/ECBAP/favin.dat.txt"
        String inputFilePath = "favin.dat.txt";
        this.musicalGroupRepository = new MusicalGroupFileRepository(inputFilePath);
        this.reportGenerationService = new ReportGenerationService();
        this.reportPrinter = new ConsoleReportPrinter();
    }

    /**
     * Ponto de entrada da aplicação. Instancia o serviço de aplicação e executa o processo.
     * Corresponde ao início da `PROCEDURE DIVISION` no COBOL.
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        System.out.println("Iniciando a conversão do relatório FAVRPT...");
        try {
            new FavrptApplicationService().run();
        } catch (Exception e) {
            System.err.println("Ocorreu um erro crítico durante a execução: " + e.getMessage());
            e.printStackTrace();
        }
        System.out.println("Execução do relatório FAVRPT concluída.");
    }

    /**
     * Orquestra o fluxo principal da aplicação, espelhando a lógica de `0000-Mainline`.
     * 1. Inicia os recursos (abertura de arquivo).
     * 2. Processa cada registro em um loop.
     * 3. Libera os recursos (fechamento de arquivo).
     */
    public void run() {
        // O try-with-resources substitui o `OPEN` e `CLOSE` manuais do COBOL,
        // garantindo que o arquivo seja fechado mesmo em caso de erro.
        // Corresponde a `1000-Begin-Job` e `3000-End-Job`.
        try (MusicalGroupFileRepository repository = (MusicalGroupFileRepository) musicalGroupRepository) {
            processAllGroups(repository);
        } catch (UncheckedIOException e) {
            System.err.println("Erro de I/O ao processar o arquivo: " + e.getMessage());
            // Em COBOL, isso seria um FILE STATUS não '00'.
        } catch (Exception e) {
            System.err.println("Erro inesperado ao fechar o repositório de arquivos: " + e.getMessage());
        }
    }

    /**
     * Processa todos os registros do repositório.
     * Corresponde ao parágrafo `2000-Process` que executa `2010-Move-Favin-Values` em loop.
     * @param repository A fonte de dados dos grupos musicais.
     */
    private void processAllGroups(MusicalGroupRepository repository) {
        for (MusicalGroup group : repository) {
            // Lógica de `2010-Move-Favin-Values`
            GroupReportLine reportLine = reportGenerationService.generateReportLine(group);
            reportPrinter.printLine(reportLine);
        }
    }
}

// ----------------------------------------------------------------------------------
// --- CAMADA DE DOMÍNIO (ENTIDADES, VALUE OBJECTS, SERVIÇOS DE DOMÍNIO) -----------
// ----------------------------------------------------------------------------------

/**
 * Representa os custos associados a um item.
 * É um Value Object, pois seu valor é definido por seus atributos, não por uma identidade.
 * Corresponde ao grupo de dados `FI-Costs` no COBOL.
 * Usamos `record` do Java 21 para imutabilidade e concisão.
 */
record PurchaseCosts(BigDecimal cdCost, BigDecimal shippingCost, BigDecimal tax) {
    /**
     * Construtor canônico para garantir que os valores não sejam nulos.
     */
    public PurchaseCosts {
        Objects.requireNonNull(cdCost, "Custo do CD não pode ser nulo.");
        Objects.requireNonNull(shippingCost, "Custo de envio não pode ser nulo.");
        Objects.requireNonNull(tax, "Imposto não pode ser nulo.");
    }
}

/**
 * Representa a entidade principal do domínio: um Grupo Musical.
 * Corresponde ao registro `FAV-RECORD` na `FILE SECTION`.
 * Usamos `record` pois, neste contexto, os dados lidos do arquivo são imutáveis.
 */
record MusicalGroup(
    String groupName,
    int numberOfMusicians,
    String musicalGenre,
    PurchaseCosts costs,
    boolean isStillTogether
) {
    /**
     * Construtor canônico para validação.
     */
    public MusicalGroup {
        Objects.requireNonNull(groupName, "Nome do grupo não pode ser nulo.");
        Objects.requireNonNull(musicalGenre, "Gênero musical não pode ser nulo.");
        Objects.requireNonNull(costs, "Custos não podem ser nulos.");
    }
}

/**
 * Serviço de domínio responsável por encapsular as regras de negócio
 * para a geração de linhas do relatório.
 * A lógica aqui é a conversão de um objeto de domínio (`MusicalGroup`)
 * em um objeto de dados para o relatório (`GroupReportLine`).
 */
class ReportGenerationService {

    /**
     * Aplica a regra de negócio principal do programa COBOL: calcular o custo total.
     * Corresponde à instrução `COMPUTE FO-CD-Cost = FI-CD-Cost + FI-Shipping-Cost + FI-Tax`.
     * @param group A entidade `MusicalGroup` a ser processada.
     * @return Um `GroupReportLine` com os dados prontos para exibição.
     */
    public GroupReportLine generateReportLine(MusicalGroup group) {
        PurchaseCosts costs = group.costs();
        BigDecimal totalCost = costs.cdCost().add(costs.shippingCost()).add(costs.tax());

        // Corresponde às várias instruções `MOVE` no parágrafo `2010-Move-Favin-Values`.
        return new GroupReportLine(
            group.groupName(),
            group.numberOfMusicians(),
            group.musicalGenre(),
            totalCost,
            costs.shippingCost(), // Mantém o custo de envio original para o relatório
            costs.tax(),          // Mantém o imposto original para o relatório
            group.isStillTogether()
        );
    }
}

// ----------------------------------------------------------------------------------
// --- CAMADA DE APLICAÇÃO (DTOs) E INFRAESTRUTURA (I/O) ----------------------------
// ----------------------------------------------------------------------------------

/**
 * Representa uma única linha formatada do relatório de saída.
 * É um DTO (Data Transfer Object) ou Value Object para a camada de apresentação.
 * Corresponde à estrutura `FAVOUT-RECORD` no COBOL.
 */
record GroupReportLine(
    String groupName,
    int numberOfMusicians,
    String musicalGenre,
    BigDecimal totalCost,
    BigDecimal shippingCost,
    BigDecimal tax,
    boolean isStillTogether
) {
    // Formatos para garantir a saída alinhada, como no COBOL.
    private static final DecimalFormat COST_FORMAT = new DecimalFormat("000.00");
    private static final DecimalFormat SHIPPING_TAX_FORMAT = new DecimalFormat("00.00");

    /**
     * Formata o objeto para uma string de exibição, similar ao `DISPLAY FAVOUT-RECORD`.
     * @return Uma string formatada com largura fixa.
     */
    public String toDisplayString() {
        return String.format("%-30s%02d%-12s%s%s%s%s",
            groupName,
            numberOfMusicians,
            musicalGenre,
            COST_FORMAT.format(totalCost).replace(",", "."),
            SHIPPING_TAX_FORMAT.format(shippingCost).replace(",", "."),
            SHIPPING_TAX_FORMAT.format(tax).replace(",", "."),
            isStillTogether ? "Y" : "N"
        );
    }
}

/**
 * Interface que define o contrato para um repositório de Grupos Musicais.
 * Abstrai a origem dos dados (arquivo, banco de dados, etc.).
 */
interface MusicalGroupRepository extends Iterable<MusicalGroup> {}

/**
 * Implementação de um `MusicalGroupRepository` que lê dados de um arquivo de texto
 * com largura fixa, simulando o `FAVIN` do COBOL.
 * Implementa `AutoCloseable` para ser usado em blocos try-with-resources,
 * e `Iterator` para ser usado em loops for-each.
 * Substitui a lógica de `OPEN`, `READ AT END`, `CLOSE` e `FILE STATUS`.
 */
class MusicalGroupFileRepository implements MusicalGroupRepository, Iterator<MusicalGroup>, AutoCloseable {

    private final BufferedReader reader;
    private String nextLine;

    /**
     * Construtor que abre o arquivo de entrada.
     * Corresponde ao `OPEN INPUT FAVIN`.
     * @param filePath O caminho para o arquivo de dados.
     * @throws UncheckedIOException se o arquivo não for encontrado ou não puder ser lido.
     */
    public MusicalGroupFileRepository(String filePath) {
        try {
            Path path = Paths.get(filePath);
            this.reader = Files.newBufferedReader(path);
            // Lê a primeira linha para inicializar o iterador.
            // Corresponde ao primeiro `PERFORM 5000-Read-FAVIN` em `1000-Begin-Job`.
            this.nextLine = reader.readLine();
        } catch (IOException e) {
            // Em Java, usamos exceções para status de arquivo, ao invés de `FILE STATUS`.
            throw new UncheckedIOException("Falha ao abrir ou ler o arquivo de entrada: " + filePath, e);
        }
    }

    /**
     * Verifica se há mais registros para ler.
     * Corresponde à verificação `UNTIL WS-Favin-EOF`.
     * @return `true` se houver mais linhas, `false` caso contrário.
     */
    @Override
    public boolean hasNext() {
        return nextLine != null;
    }

    /**
     * Lê e parseia o próximo registro do arquivo.
     * @return O próximo objeto `MusicalGroup`.
     * @throws NoSuchElementException se o fim do arquivo for alcançado.
     */
    @Override
    public MusicalGroup next() {
        if (!hasNext()) {
            throw new NoSuchElementException("Não há mais registros no arquivo.");
        }
        String currentLine = this.nextLine;
        try {
            // Lê a próxima linha para a iteração seguinte.
            // Corresponde ao `PERFORM 5000-Read-FAVIN` no final de `2010-Move-Favin-Values`.
            this.nextLine = reader.readLine();
        } catch (IOException e) {
            throw new UncheckedIOException("Falha ao ler a próxima linha do arquivo.", e);
        }
        return parseLine(currentLine);
    }

    /**
     * Converte uma linha de texto do arquivo em um objeto `MusicalGroup`.
     * Esta é a tradução direta do layout do `FAV-RECORD`.
     * @param line A linha de texto a ser parseada.
     * @return Um objeto `MusicalGroup` preenchido.
     */
    private MusicalGroup parseLine(String line) {
        // Garante que a linha tenha o comprimento esperado para evitar `StringIndexOutOfBoundsException`.
        String paddedLine = String.format("%-58s", line);

        // Extração dos campos baseada no layout COBOL.
        String groupName = paddedLine.substring(0, 30).trim();
        int numberOfMusicians = Integer.parseInt(paddedLine.substring(30, 32));
        String musicalGenre = paddedLine.substring(32, 44).trim();

        // Para campos PIC 9(n)V99, lemos como um inteiro e dividimos por 100.
        BigDecimal cdCost = parseDecimal(paddedLine.substring(44, 49), 2);
        BigDecimal shippingCost = parseDecimal(paddedLine.substring(49, 53), 2);
        BigDecimal tax = parseDecimal(paddedLine.substring(53, 57), 2);
        PurchaseCosts costs = new PurchaseCosts(cdCost, shippingCost, tax);

        boolean isStillTogether = "Y".equalsIgnoreCase(paddedLine.substring(57, 58));

        return new MusicalGroup(groupName, numberOfMusicians, musicalGenre, costs, isStillTogether);
    }

    /**
     * Helper para converter uma string numérica (sem ponto decimal) em um BigDecimal.
     * @param value A string numérica (ex: "12345").
     * @param scale O número de casas decimais (ex: 2 para V99).
     * @return O `BigDecimal` correspondente (ex: 123.45).
     */
    private BigDecimal parseDecimal(String value, int scale) {
        return new BigDecimal(new BigInteger(value.trim()), scale);
    }

    /**
     * Fecha o leitor de arquivo.
     * Corresponde ao `CLOSE FAVIN` em `3000-End-Job`.
     */
    @Override
    public void close() throws IOException {
        if (reader != null) {
            reader.close();
        }
    }

    @Override
    public Iterator<MusicalGroup> iterator() {
        return this;
    }
}

/**
 * Interface que define o contrato para a impressão de relatórios.
 */
interface ReportPrinter {
    void printLine(GroupReportLine line);
}

/**
 * Implementação de `ReportPrinter` que imprime as linhas do relatório no console.
 * Substitui o verbo `DISPLAY` do COBOL.
 */
class ConsoleReportPrinter implements ReportPrinter {
    /**
     * Imprime uma linha de relatório formatada na saída padrão.
     * Corresponde a `DISPLAY FAVOUT-RECORD`.
     * @param line O objeto `GroupReportLine` a ser impresso.
     */
    @Override
    public void printLine(GroupReportLine line) {
        System.out.println(line.toDisplayString());
    }
}