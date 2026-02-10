package com.converted.cobol.mainframe.zos.ecbap;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

// =====================================================================================
// SERVIÇO DE APLICAÇÃO (Application Service)
// =====================================================================================

/**
 * Serviço de aplicação principal para o programa COBOL FAVRPT.
 * Orquestra a leitura de dados de um arquivo, a aplicação de regras de negócio
 * e a geração de um relatório no console, seguindo os princípios de DDD e OO.
 * Corresponde ao ponto de entrada e ao fluxo principal da PROCEDURE DIVISION.
 */
public class FavrptApplicationService {

    private final MusicalGroupRepository repository;
    private final GroupProcessingService processingService;
    private final ConsoleReportWriter reportWriter;

    /**
     * Construtor que inicializa os serviços e repositórios necessários (Injeção de Dependência manual).
     */
    public FavrptApplicationService() {
        this.repository = new MusicalGroupRepository();
        this.processingService = new GroupProcessingService();
        this.reportWriter = new ConsoleReportWriter();
    }

    /**
     * Ponto de entrada da lógica da aplicação. Executa o fluxo principal.
     * Corresponde à PROCEDURE DIVISION do programa COBOL.
     */
    public void run() {
        // 1. Carregar dados do arquivo (equivalente a OPEN e READ repetidos)
        List<MusicalGroup> groups = repository.findAll();

        // 2. Processar cada registro e gerar a saída
        // O COBOL original processava 3 registros fixos. Este design é mais
        // robusto e processa todos os registros encontrados no arquivo.
        for (MusicalGroup group : groups) {
            // Aplica a regra de negócio (COMPUTE) para criar os dados do relatório
            GroupReportData reportData = processingService.createReportData(group);

            // Exibe o resultado (DISPLAY)
            reportWriter.display(reportData);
        }

        // O fechamento do arquivo é tratado pelo try-with-resources no repositório.
        // (Equivalente a CLOSE FAVIN)
    }

    /**
     * Método principal (main) que inicia a aplicação.
     * Apenas instancia e executa o serviço de aplicação, mantendo a lógica de negócio fora.
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        new FavrptApplicationService().run();
    }
}


// =====================================================================================
// MODELO DE DOMÍNIO (Domain Model: Entities and Value Objects)
// =====================================================================================

/**
 * Entidade que representa um grupo musical, modelada a partir do registro de entrada FAV-RECORD.
 * Usamos um 'record' Java 21 para imutabilidade e concisão.
 *
 * @param groupName             Corresponde a FI-Group-Name.
 * @param numberOfMusicians     Corresponde a FI-Number-Of-Musicians.
 * @param musicalGenre          Corresponde a FI-Musical-Genre.
 * @param costs                 Agrupa os custos em um Value Object. Corresponde a FI-Costs.
 * @param groupIsStillTogether  Corresponde a FI-Group-Is-Still-Together.
 */
record MusicalGroup(
    String groupName,
    int numberOfMusicians,
    String musicalGenre,
    Costs costs,
    char groupIsStillTogether
) {}

/**
 * Value Object que encapsula os diferentes tipos de custos associados a um grupo musical.
 * Corresponde ao grupo de dados FI-Costs.
 *
 * @param cdCost        Corresponde a FI-CD-Cost (PIC 9(3)V99).
 * @param shippingCost  Corresponde a FI-Shipping-Cost (PIC 9(2)V99).
 * @param tax           Corresponde a FI-Tax (PIC 9(2)V99).
 */
record Costs(
    BigDecimal cdCost,
    BigDecimal shippingCost,
    BigDecimal tax
) {
    /**
     * Calcula o custo total somando o custo do CD, frete e imposto.
     * Esta é a implementação orientada a objetos da lógica de negócio principal.
     * <p>
     * Lógica COBOL original:
     * {@code COMPUTE FO-CD-Cost = FI-CD-Cost + FI-Shipping-Cost + FI-Tax.}
     *
     * @return O custo total como um BigDecimal.
     */
    public BigDecimal calculateTotalCost() {
        return cdCost.add(shippingCost).add(tax);
    }
}


// =====================================================================================
// SERVIÇO DE DOMÍNIO (Domain Service)
// =====================================================================================

/**
 * Serviço de domínio responsável por encapsular regras de negócio complexas
 * que não se encaixam naturalmente em uma única entidade ou value object.
 * Neste caso, ele lida com a transformação dos dados de domínio para dados de relatório.
 */
class GroupProcessingService {

    /**
     * Transforma uma entidade {@link MusicalGroup} em um objeto de dados para relatório {@link GroupReportData}.
     * A lógica principal aqui é aplicar a regra de cálculo de custo total.
     *
     * @param group A entidade de domínio a ser processada.
     * @return Um objeto DTO pronto para ser exibido no relatório.
     */
    public GroupReportData createReportData(MusicalGroup group) {
        return new GroupReportData(
            group.groupName(),
            group.numberOfMusicians(),
            group.musicalGenre(),
            group.costs().calculateTotalCost(), // A regra de negócio principal é aplicada aqui
            group.costs().shippingCost(),
            group.costs().tax(),
            group.groupIsStillTogether()
        );
    }
}


// =====================================================================================
// CAMADA DE DADOS E INFRAESTRUTURA (Data & Infrastructure Layer)
// =====================================================================================

/**
 * Repositório responsável por ler os dados de {@link MusicalGroup} de uma fonte externa (arquivo).
 * Encapsula toda a lógica de I/O e parsing do arquivo de entrada FAVIN.
 */
class MusicalGroupRepository {

    // Em uma aplicação real, o caminho do arquivo viria de um arquivo de configuração.
    private static final String FILE_PATH = "favin.dat.txt";

    /**
     * Carrega todos os registros de grupos musicais do arquivo de origem.
     * Este método cria um arquivo de dados de exemplo se ele não existir,
     * para que o programa seja executável sem configuração prévia.
     *
     * @return Uma lista de objetos {@link MusicalGroup}.
     */
    public List<MusicalGroup> findAll() {
        createDummyFileIfNotExists();
        Path path = Paths.get(FILE_PATH);
        try (Stream<String> lines = Files.lines(path)) {
            return lines.map(this::parseLine).toList();
        } catch (IOException e) {
            System.err.println("Erro ao ler o arquivo " + FILE_PATH + ": " + e.getMessage());
            // Em uma aplicação real, uma exceção customizada seria lançada.
            return Collections.emptyList();
        }
    }

    /**
     * Analisa (parse) uma única linha de texto do arquivo FAVIN e a converte em um objeto {@link MusicalGroup}.
     * A lógica de substring é baseada no layout do FAV-RECORD do COBOL.
     *
     * @param line A string de 58 caracteres lida do arquivo.
     * @return Um objeto {@link MusicalGroup} populado.
     */
    private MusicalGroup parseLine(String line) {
        String paddedLine = String.format("%-58s", line); // Garante o tamanho para evitar exceções

        String groupName = paddedLine.substring(0, 30).trim();
        int numberOfMusicians = Integer.parseInt(paddedLine.substring(30, 32));
        String musicalGenre = paddedLine.substring(32, 44).trim();

        // FI-Costs
        BigDecimal cdCost = parseCobolDecimal(paddedLine.substring(44, 49), 2);       // PIC 9(3)V99
        BigDecimal shippingCost = parseCobolDecimal(paddedLine.substring(49, 53), 2); // PIC 9(2)V99
        BigDecimal tax = parseCobolDecimal(paddedLine.substring(53, 57), 2);          // PIC 9(2)V99
        Costs costs = new Costs(cdCost, shippingCost, tax);

        char stillTogether = paddedLine.charAt(57); // PIC X

        return new MusicalGroup(groupName, numberOfMusicians, musicalGenre, costs, stillTogether);
    }

    /**
     * Converte uma string numérica no formato COBOL (sem ponto decimal) para um {@link BigDecimal}.
     *
     * @param value A string de dígitos (ex: "01234" para 12.34).
     * @param scale O número de casas decimais (o 'V99' significa scale 2).
     * @return O valor {@link BigDecimal} correspondente.
     */
    private BigDecimal parseCobolDecimal(String value, int scale) {
        return new BigDecimal(value).movePointLeft(scale);
    }

    /**
     * Método utilitário para criar um arquivo de entrada de exemplo.
     */
    private void createDummyFileIfNotExists() {
        Path path = Paths.get(FILE_PATH);
        if (!Files.exists(path)) {
            System.out.println("Arquivo de entrada não encontrado. Criando arquivo de exemplo: " + FILE_PATH);
            try {
                // Layout: Nome(30) Músicos(2) Gênero(12) CustoCD(5) Frete(4) Imposto(4) Ativo(1) = 58 chars
                List<String> lines = List.of(
                    "The Beatles                   04Rock        1234509990150Y",
                    "Led Zeppelin                  04Hard Rock   0995012500200N",
                    "Daft Punk                     02Electronic  2500005000075Y"
                );
                Files.write(path, lines);
            } catch (IOException e) {
                System.err.println("Falha ao criar arquivo de exemplo: " + e.getMessage());
            }
        }
    }
}

/**
 * DTO (Data Transfer Object) que representa os dados formatados para o relatório de saída.
 * Corresponde à estrutura do FAVOUT-RECORD.
 *
 * @param groupName             Corresponde a FO-Group-Name.
 * @param numberOfMusicians     Corresponde a FO-Number-Of-Musicians.
 * @param musicalGenre          Corresponde a FO-Musical-Genre.
 * @param totalCdCost           Corresponde a FO-CD-Cost, que armazena o custo total calculado.
 * @param originalShippingCost  Corresponde a FO-Shipping-Cost.
 * @param originalTax           Corresponde a FO-Tax.
 * @param groupIsStillTogether  Corresponde a FO-Group-Is-Still-Together.
 */
record GroupReportData(
    String groupName,
    int numberOfMusicians,
    String musicalGenre,
    BigDecimal totalCdCost,
    BigDecimal originalShippingCost,
    BigDecimal originalTax,
    char groupIsStillTogether
) {}

/**
 * Responsável por escrever os dados do relatório no console.
 * Encapsula a lógica de formatação de saída, correspondendo ao verbo `DISPLAY` do COBOL.
 */
class ConsoleReportWriter {

    /**
     * Exibe um único registro de relatório formatado no console (saída padrão).
     *
     * @param data O objeto {@link GroupReportData} a ser exibido.
     */
    public void display(GroupReportData data) {
        String formattedRecord = formatRecord(data);
        System.out.println(formattedRecord);
    }

    /**
     * Formata o objeto {@link GroupReportData} em uma string de largura fixa,
     * espelhando o layout do FAVOUT-RECORD.
     */
    private String formatRecord(GroupReportData data) {
        return String.format("%-30s", data.groupName()) +
               String.format("%02d", data.numberOfMusicians()) +
               String.format("%-12s", data.musicalGenre()) +
               formatCobolDecimal(data.totalCdCost(), 5, 2) +        // FO-CD-Cost: PIC 9(3)V99
               formatCobolDecimal(data.originalShippingCost(), 4, 2) + // FO-Shipping-Cost: PIC 9(2)V99
               formatCobolDecimal(data.originalTax(), 4, 2) +          // FO-Tax: PIC 9(2)V99
               data.groupIsStillTogether();                            // FO-Group-Is-Still-Together: PIC X
    }

    /**
     * Formata um {@link BigDecimal} de volta para uma string numérica no estilo COBOL (sem ponto decimal).
     *
     * @param value       O valor BigDecimal.
     * @param totalLength O comprimento total da string de saída (ex: 5 para 999V99).
     * @param scale       O número de casas decimais.
     * @return A string formatada com preenchimento de zeros à esquerda.
     */
    private String formatCobolDecimal(BigDecimal value, int totalLength, int scale) {
        long longValue = value.setScale(scale, RoundingMode.HALF_UP)
                              .movePointRight(scale)
                              .longValue();
        return String.format("%0" + totalLength + "d", longValue);
    }
}