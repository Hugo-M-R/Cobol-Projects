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
import java.util.Objects;
import java.util.stream.Collectors;

// ############################################################################
// # 1. APPLICATION LAYER
// ############################################################################

/**
 * Serviço de aplicação principal que orquestra a conversão do programa COBOL FAVRPT.
 * Responsável pelo fluxo de alto nível: ler dados de entrada, aplicar regras de negócio
 * e escrever os dados de saída.
 * <p>
 * Mapeia o parágrafo `0000-Mainline` do COBOL.
 */
public class FavrptApplicationService {

    // Nomes dos arquivos de entrada e saída, mapeados de 'ASSIGN TO DA-S-FAVIN' e 'DA-S-FAVOUT'.
    private static final String INPUT_FILE_PATH = "FAVIN.dat";
    private static final String OUTPUT_FILE_PATH = "FAVOUT.dat";

    private final MusicGroupRepository musicGroupRepository;
    private final CostCalculationService costCalculationService;

    /**
     * Constrói o serviço de aplicação com suas dependências.
     */
    public FavrptApplicationService() {
        // Injeção de dependência manual para simplicidade.
        // Em um framework como Spring, isso seria feito por @Autowired.
        this.musicGroupRepository = new FileBasedMusicGroupRepository();
        this.costCalculationService = new CostCalculationService();
    }

    /**
     * Ponto de entrada para a execução da lógica de negócio.
     * Orquestra a leitura, processamento e gravação.
     * <p>
     * Corresponde à sequência de `PERFORM` em `0000-Mainline`.
     */
    public void run() {
        try {
            // Corresponde a 1000-Begin-Job (OPEN e primeira READ) e 2000-Process (loop de READ).
            List<MusicGroup> musicGroups = musicGroupRepository.findAll(INPUT_FILE_PATH);
            System.out.println("Leitura do arquivo de entrada concluída. " + musicGroups.size() + " registros encontrados.");

            // Corresponde ao loop em 2000-Process e à lógica em 5010-Move-Favin-Values.
            List<MusicGroupReportData> reportDataList = processMusicGroups(musicGroups);
            System.out.println("Processamento dos registros concluído.");

            // Corresponde à operação WRITE em 5010-Move-Favin-Values.
            musicGroupRepository.saveAll(OUTPUT_FILE_PATH, reportDataList);
            System.out.println("Gravação do arquivo de saída concluída.");

        } catch (IOException e) {
            // Tratamento de erro similar ao 'FILE STATUS IS'.
            System.err.println("Erro de I/O durante a execução do processo: " + e.getMessage());
            e.printStackTrace();
            // Em um cenário real, poderia lançar uma exceção customizada ou ter um tratamento mais robusto.
        } finally {
            // Corresponde a 3000-End-Job (CLOSE).
            // O uso de try-with-resources no repositório garante o fechamento automático dos arquivos.
            System.out.println("Processo finalizado.");
        }
    }

    /**
     * Aplica as regras de negócio a uma lista de grupos musicais.
     *
     * @param musicGroups A lista de entidades lidas do arquivo de entrada.
     * @return Uma lista de DTOs prontos para serem escritos no arquivo de saída.
     */
    private List<MusicGroupReportData> processMusicGroups(List<MusicGroup> musicGroups) {
        return musicGroups.stream()
                .map(group -> {
                    // Lógica de negócio principal: calcular o custo total.
                    // Mapeia o 'COMPUTE FO-Total-Cost = ...' do parágrafo 5010.
                    BigDecimal totalCost = costCalculationService.calculateTotalCost(group.costs());

                    // Cria o objeto de dados para o relatório (saída).
                    // Mapeia as operações 'MOVE' do parágrafo 5010.
                    return new MusicGroupReportData(
                            group.groupName(),
                            group.numberOfMusicians(),
                            group.musicalGenre(),
                            group.costs(),
                            group.isStillTogether(),
                            totalCost
                    );
                })
                .collect(Collectors.toList());
    }

    /**
     * Método principal da aplicação Java.
     * Apenas instancia e executa o serviço de aplicação.
     *
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        new FavrptApplicationService().run();
    }
}


// ############################################################################
// # 2. DOMAIN LAYER
// ############################################################################

/**
 * Entidade de domínio que representa um grupo musical.
 * Mapeia a estrutura de dados principal encontrada em `FAV-RECORD`.
 * Uma entidade possui identidade (neste caso, o nome do grupo).
 *
 * @param groupName           Mapeia `FI-Group-Name`.
 * @param numberOfMusicians   Mapeia `FI-Number-Of-Musicians`.
 * @param musicalGenre        Mapeia `FI-Musical-Genre`.
 * @param costs               Agrega os custos em um Value Object `PurchaseCosts`.
 * @param isStillTogether     Mapeia `FI-Group-Is-Still-Together`.
 */
record MusicGroup(
        String groupName,
        int numberOfMusicians,
        String musicalGenre,
        PurchaseCosts costs,
        char isStillTogether
) {
    // Usar um record é ideal aqui, pois a entidade é primariamente um contêiner de dados imutável.
}

/**
 * Value Object que representa os custos associados a um produto musical.
 * Não possui identidade própria e é definido apenas por seus atributos. É imutável.
 * Mapeia o grupo de dados `FI-Costs`.
 *
 * @param cdCost        Mapeia `FI-CD-Cost`.
 * @param shippingCost  Mapeia `FI-Shipping-Cost`.
 * @param tax           Mapeia `FI-Tax`.
 */
record PurchaseCosts(
        BigDecimal cdCost,
        BigDecimal shippingCost,
        BigDecimal tax
) {
    // A imutabilidade e a igualdade baseada em valor de um record são perfeitas para Value Objects.
}

/**
 * Serviço de domínio responsável por encapsular regras de negócio complexas.
 * Neste caso, a regra é simples (cálculo de custo total), mas a classe demonstra
 * o padrão de design.
 */
class CostCalculationService {

    /**
     * Calcula o custo total somando os custos individuais.
     * Mapeia a lógica `COMPUTE FO-Total-Cost = FO-CD-Cost + FO-Shipping-Cost + FO-Tax`.
     *
     * @param costs O Value Object contendo os custos parciais.
     * @return O custo total como um BigDecimal.
     */
    public BigDecimal calculateTotalCost(PurchaseCosts costs) {
        Objects.requireNonNull(costs, "PurchaseCosts não pode ser nulo.");
        return costs.cdCost().add(costs.shippingCost()).add(costs.tax());
    }
}


// ############################################################################
// # 3. APPLICATION DTO (Data Transfer Object)
// ############################################################################

/**
 * DTO que representa a estrutura de dados do registro de saída.
 * Mapeia a estrutura de `FAVOUT-RECORD`.
 *
 * @param groupName           Mapeia `FO-Group-Name`.
 * @param numberOfMusicians   Mapeia `FO-Number-Of-Musicians`.
 * @param musicalGenre        Mapeia `FO-Musical-Genre`.
 * @param costs               Mapeia o grupo `FO-Costs`.
 * @param isStillTogether     Mapeia `FO-Group-Is-Still-Together`.
 * @param totalCost           Mapeia `FO-Total-Cost`.
 */
record MusicGroupReportData(
        String groupName,
        int numberOfMusicians,
        String musicalGenre,
        PurchaseCosts costs,
        char isStillTogether,
        BigDecimal totalCost
) {
}


// ############################################################################
// # 4. INFRASTRUCTURE LAYER
// ############################################################################

/**
 * Interface (contrato) para o repositório de MusicGroup.
 * Abstrai a forma como os dados são persistidos (neste caso, arquivos sequenciais).
 */
interface MusicGroupRepository {
    /**
     * Lê todos os registros do arquivo de entrada e os converte em uma lista de entidades.
     *
     * @param inputFilePath O caminho para o arquivo de entrada.
     * @return Uma lista de entidades `MusicGroup`.
     * @throws IOException Se ocorrer um erro de leitura.
     */
    List<MusicGroup> findAll(String inputFilePath) throws IOException;

    /**
     * Grava uma lista de DTOs de relatório em um arquivo de saída.
     *
     * @param outputFilePath O caminho para o arquivo de saída.
     * @param reportData     A lista de DTOs `MusicGroupReportData` a serem gravados.
     * @throws IOException Se ocorrer um erro de escrita.
     */
    void saveAll(String outputFilePath, List<MusicGroupReportData> reportData) throws IOException;
}

/**
 * Implementação do repositório que lida com arquivos de texto de largura fixa,
 * simulando os arquivos sequenciais do COBOL.
 */
class FileBasedMusicGroupRepository implements MusicGroupRepository {

    /**
     * {@inheritDoc}
     * Mapeia as operações `OPEN INPUT FAVIN` e o loop de `READ FAVIN`.
     */
    @Override
    public List<MusicGroup> findAll(String inputFilePath) throws IOException {
        List<MusicGroup> groups = new ArrayList<>();
        // try-with-resources garante que o reader será fechado, similar ao 'CLOSE FAVIN'.
        try (BufferedReader reader = Files.newBufferedReader(Paths.get(inputFilePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                // A condição 'AT END' do COBOL é tratada pelo `while` loop.
                if (line.length() >= 58) { // Garante que a linha tem o tamanho esperado
                    groups.add(parseLineToMusicGroup(line));
                }
            }
        }
        return groups;
    }

    /**
     * {@inheritDoc}
     * Mapeia as operações `OPEN OUTPUT FAVOUT` e `WRITE FAVOUT-REC`.
     */
    @Override
    public void saveAll(String outputFilePath, List<MusicGroupReportData> reportData) throws IOException {
        // try-with-resources garante que o writer será fechado, similar ao 'CLOSE FAVOUT'.
        try (BufferedWriter writer = Files.newBufferedWriter(Paths.get(outputFilePath))) {
            for (MusicGroupReportData data : reportData) {
                String line = formatReportDataToLine(data);
                writer.write(line);
                writer.newLine();
            }
        }
    }

    /**
     * Converte uma linha de texto do arquivo de entrada em uma entidade MusicGroup.
     *
     * @param line A linha de 58 caracteres do arquivo FAVIN.
     * @return A entidade MusicGroup populada.
     */
    private MusicGroup parseLineToMusicGroup(String line) {
        // Extração de campos baseada em posições fixas, como no layout do COBOL.
        String groupName = CobolDataMapper.parseText(line, 0, 30);
        int numberOfMusicians = CobolDataMapper.parseInteger(line, 30, 2);
        String musicalGenre = CobolDataMapper.parseText(line, 32, 12);

        // Mapeamento do grupo FI-Costs
        BigDecimal cdCost = CobolDataMapper.parsePackedDecimal(line, 44, 5, 2); // PIC 9(3)V99
        BigDecimal shippingCost = CobolDataMapper.parsePackedDecimal(line, 49, 4, 2); // PIC 9(2)V99
        BigDecimal tax = CobolDataMapper.parsePackedDecimal(line, 53, 4, 2); // PIC 9(2)V99
        PurchaseCosts costs = new PurchaseCosts(cdCost, shippingCost, tax);

        char isStillTogether = CobolDataMapper.parseChar(line, 57);

        return new MusicGroup(groupName, numberOfMusicians, musicalGenre, costs, isStillTogether);
    }

    /**
     * Formata um DTO MusicGroupReportData em uma linha de texto para o arquivo de saída.
     *
     * @param data O DTO a ser formatado.
     * @return Uma string de 63 caracteres formatada para o arquivo FAVOUT.
     */
    private String formatReportDataToLine(MusicGroupReportData data) {
        // O layout do registro de saída (FAVOUT-RECORD) tem 63 bytes, não 58 como declarado no FD.
        // 30+2+12+5+4+4+1+5 = 63. A implementação segue a definição dos campos.
        StringBuilder sb = new StringBuilder();
        sb.append(CobolDataMapper.formatText(data.groupName(), 30));
        sb.append(CobolDataMapper.formatNumber(data.numberOfMusicians(), 2));
        sb.append(CobolDataMapper.formatText(data.musicalGenre(), 12));
        sb.append(CobolDataMapper.formatPackedDecimal(data.costs().cdCost(), 5, 2));
        sb.append(CobolDataMapper.formatPackedDecimal(data.costs().shippingCost(), 4, 2));
        sb.append(CobolDataMapper.formatPackedDecimal(data.costs().tax(), 4, 2));
        sb.append(CobolDataMapper.formatChar(data.isStillTogether()));
        sb.append(CobolDataMapper.formatPackedDecimal(data.totalCost(), 5, 2));
        return sb.toString();
    }
}

/**
 * Classe utilitária para conversão de formatos de dados entre COBOL e Java.
 * Encapsula a lógica de parsing e formatação de campos de largura fixa.
 */
final class CobolDataMapper {

    private CobolDataMapper() {
        // Classe utilitária não deve ser instanciada.
    }

    // --- MÉTODOS DE PARSING (Leitura do arquivo) ---

    public static String parseText(String line, int start, int length) {
        return line.substring(start, start + length).trim();
    }

    public static int parseInteger(String line, int start, int length) {
        return Integer.parseInt(line.substring(start, start + length));
    }

    public static char parseChar(String line, int start) {
        return line.charAt(start);
    }

    public static BigDecimal parsePackedDecimal(String line, int start, int length, int scale) {
        String numericStr = line.substring(start, start + length);
        return new BigDecimal(numericStr).movePointLeft(scale);
    }

    // --- MÉTODOS DE FORMATAÇÃO (Escrita no arquivo) ---

    public static String formatText(String text, int length) {
        return String.format("%-" + length + "s", text == null ? "" : text);
    }

    public static String formatNumber(int number, int length) {
        return String.format("%0" + length + "d", number);
    }

    public static String formatChar(char c) {
        return String.valueOf(c);
    }

    public static String formatPackedDecimal(BigDecimal value, int length, int scale) {
        BigDecimal scaledValue = value.setScale(scale, RoundingMode.HALF_UP).movePointRight(scale);
        return String.format("%0" + length + "d", scaledValue.toBigInteger());
    }
}