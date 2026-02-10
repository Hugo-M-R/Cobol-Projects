package com.converted.cobol.mainframe.zos.normal;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

// =====================================================================================
// 1. APPLICATION LAYER
// =====================================================================================

/**
 * Serviço de aplicação principal que orquestra a conversão do relatório FAVRPT.
 * Corresponde ao parágrafo 0000-Mainline do COBOL.
 * Responsável por coordenar a leitura, processamento e escrita dos dados.
 */
public class FavrptApplicationService {

    private final MusicalGroupRepository musicalGroupRepository;
    private final MusicalGroupStatementRepository musicalGroupStatementRepository;

    /**
     * Constrói o serviço de aplicação, inicializando os repositórios (handlers de arquivo).
     */
    public FavrptApplicationService() {
        // Injeção de dependência manual para simplicidade.
        // Em um framework como Spring, isso seria feito automaticamente.
        this.musicalGroupRepository = new MusicalGroupRepository("FAVIN.dat");
        this.musicalGroupStatementRepository = new MusicalGroupStatementRepository("FAVOUT.dat");
    }

    /**
     * Ponto de entrada para a execução da lógica de negócio.
     * Orquestra o fluxo: carregar dados, processar e gerar saída.
     * Corresponde à sequência de PERFORM em 0000-Mainline.
     */
    public void run() {
        System.out.println("Iniciando processamento do relatório FAVRPT...");
        try {
            // Corresponde a 1000-Begin-Job e parte de 2000-Process (leitura)
            List<MusicalGroup> groups = musicalGroupRepository.findAll();
            System.out.printf("Foram lidos %d registros do arquivo de entrada.%n", groups.size());

            // Corresponde ao loop em 2000-Process e à lógica em 5010-Move-Favin-Values
            List<MusicalGroupStatement> statements = groups.stream()
                    .map(MusicalGroupStatement::new) // Aplica a regra de cálculo do custo total
                    .collect(Collectors.toList());

            // Corresponde à escrita em 5010-Move-Favin-Values e ao 3000-End-Job
            musicalGroupStatementRepository.saveAll(statements);
            System.out.println("Processamento concluído. Saída gerada em: " + musicalGroupStatementRepository.getOutputFileName());

        } catch (IOException e) {
            // Tratamento de erro similar ao FILE STATUS do COBOL.
            System.err.println("Erro de I/O durante o processamento: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("Ocorreu um erro inesperado: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Método principal da aplicação Java.
     * Apenas instancia e executa o serviço de aplicação, mantendo a lógica de negócio isolada.
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        FavrptApplicationService app = new FavrptApplicationService();
        app.run();
    }
}


// =====================================================================================
// 2. DOMAIN LAYER
// =====================================================================================

/**
 * Entidade de domínio que representa um grupo musical.
 * Mapeia a estrutura de dados de `FAV-RECORD` do arquivo de entrada.
 * Usamos um `record` Java para imutabilidade e concisão.
 *
 * @param groupName Nome do grupo (FI-Group-Name).
 * @param numberOfMusicians Número de músicos (FI-Number-Of-Musicians).
 * @param musicalGenre Gênero musical (FI-Musical-Genre).
 * @param costs Objeto de valor contendo os custos (FI-Costs).
 * @param isStillTogether Indica se o grupo ainda está ativo (FI-Group-Is-Still-Together).
 */
record MusicalGroup(
    String groupName,
    int numberOfMusicians,
    String musicalGenre,
    Costs costs,
    boolean isStillTogether
) {}

/**
 * Objeto de Valor (Value Object) que encapsula os diferentes componentes de custo.
 * Mapeia o grupo de dados `FI-Costs`.
 *
 * @param cdCost Custo do CD (FI-CD-Cost).
 * @param shippingCost Custo de envio (FI-Shipping-Cost).
 * @param tax Imposto (FI-Tax).
 */
record Costs(
    BigDecimal cdCost,
    BigDecimal shippingCost,
    BigDecimal tax
) {
    /**
     * Serviço de domínio (neste caso, um método no Value Object) para calcular o custo total.
     * Corresponde à lógica `COMPUTE FO-Total-Cost = FO-CD-Cost + FO-Shipping-Cost + FO-Tax`.
     * @return A soma de todos os custos.
     */
    public BigDecimal calculateTotal() {
        return cdCost.add(shippingCost).add(tax);
    }
}

/**
 * Representa o registro de saída, contendo os dados do grupo musical e o custo total calculado.
 * Mapeia a estrutura de `FAVOUT-RECORD`.
 *
 * @param musicalGroup A entidade do grupo musical original.
 * @param totalCost O custo total calculado.
 */
record MusicalGroupStatement(
    MusicalGroup musicalGroup,
    BigDecimal totalCost
) {
    /**
     * Construtor que aplica a regra de negócio de cálculo do custo total ao criar o objeto.
     * @param musicalGroup O grupo musical a ser processado.
     */
    public MusicalGroupStatement(MusicalGroup musicalGroup) {
        this(musicalGroup, musicalGroup.costs().calculateTotal());
    }
}


// =====================================================================================
// 3. INFRASTRUCTURE LAYER (FILE HANDLERS)
// =====================================================================================

/**
 * Repositório para ler entidades {@link MusicalGroup} de um arquivo de texto de largura fixa.
 * Encapsula a lógica de I/O e parsing do arquivo de entrada `FAVIN`.
 */
class MusicalGroupRepository {

    private final String inputFileName;

    public MusicalGroupRepository(String inputFileName) {
        this.inputFileName = inputFileName;
    }

    /**
     * Lê todos os registros do arquivo de entrada e os converte em uma lista de objetos {@link MusicalGroup}.
     * Corresponde à lógica de `OPEN INPUT`, `READ FAVIN` em loop e `CLOSE FAVIN`.
     * @return Uma lista de entidades {@link MusicalGroup}.
     * @throws IOException se ocorrer um erro ao ler o arquivo.
     */
    public List<MusicalGroup> findAll() throws IOException {
        List<MusicalGroup> groups = new ArrayList<>();
        // Usando try-with-resources para garantir que o arquivo seja fechado (similar ao CLOSE).
        try (BufferedReader reader = Files.newBufferedReader(Paths.get(inputFileName))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.length() >= 58) { // Garante que a linha tem o tamanho esperado
                    groups.add(parseLine(line));
                }
            }
        }
        return groups;
    }

    /**
     * Converte uma única linha do arquivo de entrada em um objeto {@link MusicalGroup}.
     * @param line A linha de texto a ser parseada.
     * @return O objeto {@link MusicalGroup} correspondente.
     */
    private MusicalGroup parseLine(String line) {
        // Extração de campos baseada no layout do `FAV-RECORD`
        String groupName = line.substring(0, 30).trim();
        int numberOfMusicians = Integer.parseInt(line.substring(30, 32));
        String musicalGenre = line.substring(32, 44).trim();
        
        // Parsing de valores monetários com casas decimais implícitas
        BigDecimal cdCost = parseDecimal(line.substring(44, 49), 2); // PIC 9(3)V99
        BigDecimal shippingCost = parseDecimal(line.substring(49, 53), 2); // PIC 9(2)V99
        BigDecimal tax = parseDecimal(line.substring(53, 57), 2); // PIC 9(2)V99
        
        Costs costs = new Costs(cdCost, shippingCost, tax);
        
        boolean isStillTogether = "Y".equalsIgnoreCase(line.substring(57, 58));

        return new MusicalGroup(groupName, numberOfMusicians, musicalGenre, costs, isStillTogether);
    }

    /**
     * Utilitário para converter uma string numérica (com ponto decimal implícito) em BigDecimal.
     * @param value A string numérica (ex: "01234" para 12.34).
     * @param scale O número de casas decimais.
     * @return O valor como BigDecimal.
     */
    private BigDecimal parseDecimal(String value, int scale) {
        return new BigDecimal(value).scaleByPowerOfTen(-scale);
    }
}

/**
 * Repositório para escrever objetos {@link MusicalGroupStatement} em um arquivo de texto de largura fixa.
 * Encapsula a lógica de I/O e formatação para o arquivo de saída `FAVOUT`.
 */
class MusicalGroupStatementRepository {

    private final String outputFileName;

    public MusicalGroupStatementRepository(String outputFileName) {
        this.outputFileName = outputFileName;
    }

    public String getOutputFileName() {
        return outputFileName;
    }

    /**
     * Escreve uma lista de objetos {@link MusicalGroupStatement} no arquivo de saída.
     * Corresponde à lógica de `OPEN OUTPUT`, `WRITE FAVOUT-REC` em loop e `CLOSE FAVOUT`.
     * @param statements A lista de objetos a serem escritos.
     * @throws IOException se ocorrer um erro ao escrever no arquivo.
     */
    public void saveAll(List<MusicalGroupStatement> statements) throws IOException {
        // Usando try-with-resources para garantir que o arquivo seja fechado.
        try (BufferedWriter writer = Files.newBufferedWriter(Paths.get(outputFileName))) {
            for (MusicalGroupStatement statement : statements) {
                String line = formatLine(statement);
                writer.write(line);
                writer.newLine();
            }
        }
    }

    /**
     * Formata um objeto {@link MusicalGroupStatement} em uma string de largura fixa para o arquivo de saída.
     * @param statement O objeto a ser formatado.
     * @return A linha de texto formatada.
     */
    private String formatLine(MusicalGroupStatement statement) {
        MusicalGroup group = statement.musicalGroup();
        Costs costs = group.costs();

        // Formatação de campos baseada no layout do `FAVOUT-RECORD`
        return String.format("%-30s", group.groupName()) + // FO-Group-Name
               String.format("%02d", group.numberOfMusicians()) + // FO-Number-Of-Musicians
               String.format("%-12s", group.musicalGenre()) + // FO-Musical-Genre
               formatDecimal(costs.cdCost(), 5, 2) + // FO-CD-Cost (PIC 9(3)V99)
               formatDecimal(costs.shippingCost(), 4, 2) + // FO-Shipping-Cost (PIC 9(2)V99)
               formatDecimal(costs.tax(), 4, 2) + // FO-Tax (PIC 9(2)V99)
               (group.isStillTogether() ? "Y" : "N") + // FO-Group-Is-Still-Together
               formatDecimal(statement.totalCost(), 5, 2); // FO-Total-Cost (PIC 9(3)V99)
    }

    /**
     * Utilitário para formatar um BigDecimal em uma string numérica sem ponto decimal.
     * @param value O valor BigDecimal.
     * @param totalLength O comprimento total da string (ex: 5 para 9(3)V99).
     * @param scale O número de casas decimais.
     * @return A string formatada com zeros à esquerda.
     */
    private String formatDecimal(BigDecimal value, int totalLength, int scale) {
        // Multiplica para remover o ponto decimal e arredonda
        long longValue = value.setScale(scale, RoundingMode.HALF_UP)
                              .movePointRight(scale)
                              .longValue();
        // Formata com zeros à esquerda para atingir o comprimento total
        return String.format("%0" + totalLength + "d", longValue);
    }
}