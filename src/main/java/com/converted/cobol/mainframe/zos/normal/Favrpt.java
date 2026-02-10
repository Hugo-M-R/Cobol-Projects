// TODO: O método main aparenta conter lógica de negócio ou não delegar claramente para o serviço de aplicação (FavrptApplicationService). Considere mover regras para serviços de aplicação/domínio e manter main como apenas bootstrap.
package com.converted.cobol.mainframe.zos.normal;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.Closeable;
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
 * Serviço de aplicação principal que orquestra a conversão do relatório FAVRPT.
 * Responsável pelo fluxo de alto nível: ler dados de entrada, processá-los e
 * escrever a saída, delegando as responsabilidades específicas para outras classes.
 * <p>
 * Mapeia o parágrafo `0000-Mainline` do COBOL.
 */
public class FavrptApplicationService {

    // Nomes dos arquivos, equivalentes ao `ASSIGN TO` no COBOL.
    // Em uma aplicação real, seriam configuráveis.
    private static final String INPUT_FILE_NAME = "FAVIN.dat";
    private static final String OUTPUT_FILE_NAME = "FAVOUT.dat";

    /**
     * Ponto de entrada da aplicação.
     * Apenas instancia e executa o serviço de aplicação, mantendo a lógica de
     * negócio fora do método `main`.
     *
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        System.out.println("Iniciando processamento do relatório FAVRPT...");
        try {
            new FavrptApplicationService().run();
            System.out.println("Processamento concluído com sucesso.");
            System.out.println("Verifique os arquivos " + INPUT_FILE_NAME + " (entrada) e " + OUTPUT_FILE_NAME + " (saída).");
        } catch (Exception e) {
            System.err.println("Ocorreu um erro crítico durante o processamento: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Executa o fluxo principal do processo.
     * Mapeia a sequência de `PERFORM`s em `0000-Mainline`.
     */
    public void run() {
        // O uso de try-with-resources substitui `OPEN` e `CLOSE` e garante o fechamento dos arquivos.
        // Mapeia `1000-Begin-Job` e `3000-End-Job`.
        try (
            MusicalGroupFileReader reader = new MusicalGroupFileReader(INPUT_FILE_NAME);
            MusicalGroupFileWriter writer = new MusicalGroupFileWriter(OUTPUT_FILE_NAME)
        ) {
            processRecords(reader, writer);
        } catch (IOException e) {
            // Lançar uma exceção em tempo de execução encapsulando a causa.
            throw new ApplicationProcessingException("Falha ao processar arquivos.", e);
        }
    }

    /**
     * Processa todos os registros do arquivo de entrada e os escreve no arquivo de saída.
     * Mapeia o laço `PERFORM 5010-Move-Favin-Values UNTIL WS-Favin-EOF` do parágrafo `2000-Process`.
     *
     * @param reader O leitor do arquivo de entrada.
     * @param writer O escritor do arquivo de saída.
     * @throws IOException Se ocorrer um erro de I/O.
     */
    private void processRecords(MusicalGroupFileReader reader, MusicalGroupFileWriter writer) throws IOException {
        Optional<MusicalGroup> groupOptional;
        while ((groupOptional = reader.readNext()).isPresent()) {
            MusicalGroup group = groupOptional.get();
            // A lógica de cálculo do custo total está encapsulada no domínio.
            // O ato de escrever o registro no writer já formata o resultado.
            writer.write(group);
        }
    }

    /**
     * Exceção customizada para erros na camada de aplicação.
     */
    static class ApplicationProcessingException extends RuntimeException {
        public ApplicationProcessingException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}


// =====================================================================================
// 2. DOMAIN LAYER (ENTITIES AND VALUE OBJECTS)
// =====================================================================================

/**
 * Entidade de domínio que representa um grupo musical.
 * Contém os dados e as regras de negócio intrínsecas a um grupo.
 * <p>
 * Mapeia a estrutura de dados `FAV-RECORD` e `FAVOUT-RECORD`.
 */
public final class MusicalGroup {
    private final String groupName;
    private final int numberOfMusicians;
    private final String musicalGenre;
    private final Costs costs;
    private final boolean isStillTogether;

    public MusicalGroup(String groupName, int numberOfMusicians, String musicalGenre, Costs costs, boolean isStillTogether) {
        // Validações poderiam ser adicionadas aqui (ex: groupName não pode ser nulo).
        this.groupName = Objects.requireNonNull(groupName);
        this.musicalGenre = Objects.requireNonNull(musicalGenre);
        this.costs = Objects.requireNonNull(costs);
        this.numberOfMusicians = numberOfMusicians;
        this.isStillTogether = isStillTogether;
    }

    // --- Getters ---
    public String getGroupName() { return groupName; }
    public int getNumberOfMusicians() { return numberOfMusicians; }
    public String getMusicalGenre() { return musicalGenre; }
    public Costs getCosts() { return costs; }
    public boolean isStillTogether() { return isStillTogether; }

    /**
     * Calcula o custo total, delegando para o Value Object `Costs`.
     * Mapeia a lógica `COMPUTE FO-Total-Cost = FO-CD-Cost + FO-Shipping-Cost + FO-Tax`.
     *
     * @return O custo total como BigDecimal.
     */
    public BigDecimal getTotalCost() {
        return costs.calculateTotal();
    }
}

/**
 * Value Object que representa os custos associados a um grupo musical.
 * Sendo um record, é imutável e sua igualdade é baseada em seus valores.
 * <p>
 * Mapeia o grupo de dados `FI-Costs` e `FO-Costs`.
 *
 * @param cdCost       Custo do CD (`PIC 9(3)V99`).
 * @param shippingCost Custo de envio (`PIC 9(2)V99`).
 * @param tax          Imposto (`PIC 9(2)V99`).
 */
public record Costs(BigDecimal cdCost, BigDecimal shippingCost, BigDecimal tax) {

    /**
     * Construtor canônico que garante que os valores não são nulos.
     */
    public Costs {
        Objects.requireNonNull(cdCost);
        Objects.requireNonNull(shippingCost);
        Objects.requireNonNull(tax);
    }

    /**
     * Encapsula a regra de negócio para calcular o custo total.
     *
     * @return A soma de todos os custos.
     */
    public BigDecimal calculateTotal() {
        return cdCost.add(shippingCost).add(tax);
    }
}


// =====================================================================================
// 3. INFRASTRUCTURE LAYER (FILE HANDLERS)
// =====================================================================================

/**
 * Classe auxiliar responsável por ler e parsear o arquivo de entrada `FAVIN`.
 * Encapsula os detalhes de I/O e a lógica de parsing de formato fixo.
 * Implementa `Closeable` para ser usado em blocos try-with-resources.
 */
class MusicalGroupFileReader implements Closeable {
    private final BufferedReader reader;

    /**
     * Construtor que abre o arquivo de entrada.
     * Mapeia `OPEN INPUT FAVIN`.
     *
     * @param filePath O caminho para o arquivo de entrada.
     * @throws IOException Se o arquivo não puder ser aberto.
     */
    public MusicalGroupFileReader(String filePath) throws IOException {
        this.reader = Files.newBufferedReader(Paths.get(filePath));
    }

    /**
     * Lê a próxima linha do arquivo e a converte em um objeto `MusicalGroup`.
     * Mapeia `READ FAVIN`.
     *
     * @return Um `Optional` contendo o `MusicalGroup` se a leitura for bem-sucedida,
     * ou um `Optional` vazio se o fim do arquivo for alcançado (`AT END`).
     * @throws IOException Se ocorrer um erro de leitura.
     */
    public Optional<MusicalGroup> readNext() throws IOException {
        String line = reader.readLine();
        if (line == null) {
            // Mapeia a condição `AT END SET WS-Favin-EOF TO TRUE`.
            return Optional.empty();
        }
        return Optional.of(parseLine(line));
    }

    /**
     * Converte uma linha de texto de formato fixo em um objeto `MusicalGroup`.
     *
     * @param line A linha lida do arquivo.
     * @return Um objeto `MusicalGroup` populado.
     */
    private MusicalGroup parseLine(String line) {
        // Extrai os campos baseados no layout do `FAV-RECORD`.
        String groupName = line.substring(0, 30).stripTrailing();
        int numberOfMusicians = Integer.parseInt(line.substring(30, 32));
        String musicalGenre = line.substring(32, 44).stripTrailing();

        // Converte valores PIC 9(n)V99 para BigDecimal.
        BigDecimal cdCost = parsePicToBigDecimal(line.substring(44, 49), 2);
        BigDecimal shippingCost = parsePicToBigDecimal(line.substring(49, 53), 2);
        BigDecimal tax = parsePicToBigDecimal(line.substring(53, 57), 2);

        boolean isStillTogether = "Y".equalsIgnoreCase(line.substring(57, 58));

        Costs costs = new Costs(cdCost, shippingCost, tax);
        return new MusicalGroup(groupName, numberOfMusicians, musicalGenre, costs, isStillTogether);
    }

    /**
     * Utilitário para converter uma string numérica (sem ponto decimal) em BigDecimal.
     *
     * @param picValue A string numérica (ex: "12345").
     * @param scale    O número de casas decimais (ex: 2 para V99).
     * @return O `BigDecimal` correspondente (ex: 123.45).
     */
    private BigDecimal parsePicToBigDecimal(String picValue, int scale) {
        return new BigDecimal(picValue).movePointLeft(scale);
    }

    @Override
    public void close() throws IOException {
        if (reader != null) {
            reader.close();
        }
    }
}

/**
 * Classe auxiliar responsável por formatar e escrever objetos `MusicalGroup` no arquivo de saída `FAVOUT`.
 * Encapsula os detalhes de I/O e a lógica de formatação de formato fixo.
 * Implementa `Closeable` para ser usado em blocos try-with-resources.
 */
class MusicalGroupFileWriter implements Closeable {
    private final BufferedWriter writer;

    /**
     * Construtor que cria ou sobrescreve o arquivo de saída.
     * Mapeia `OPEN OUTPUT FAVOUT`.
     *
     * @param filePath O caminho para o arquivo de saída.
     * @throws IOException Se o arquivo não puder ser criado/aberto.
     */
    public MusicalGroupFileWriter(String filePath) throws IOException {
        this.writer = Files.newBufferedWriter(Paths.get(filePath));
    }

    /**
     * Formata um objeto `MusicalGroup` em uma string de formato fixo e a escreve no arquivo.
     * Mapeia `WRITE FAVOUT-REC`.
     *
     * @param group O objeto `MusicalGroup` a ser escrito.
     * @throws IOException Se ocorrer um erro de escrita.
     */
    public void write(MusicalGroup group) throws IOException {
        String line = formatLine(group);
        writer.write(line);
        writer.newLine();
    }

    /**
     * Converte um objeto `MusicalGroup` em uma linha de texto de formato fixo.
     *
     * @param group O objeto a ser formatado.
     * @return Uma string formatada de acordo com o layout `FAVOUT-RECORD`.
     */
    private String formatLine(MusicalGroup group) {
        StringBuilder sb = new StringBuilder();

        // Formata os campos baseados no layout do `FAVOUT-RECORD`.
        sb.append(String.format("%-30s", group.getGroupName()));
        sb.append(String.format("%02d", group.getNumberOfMusicians()));
        sb.append(String.format("%-12s", group.getMusicalGenre()));

        Costs costs = group.getCosts();
        sb.append(formatBigDecimalToPic(costs.cdCost(), 5, 2));       // PIC 9(3)V99
        sb.append(formatBigDecimalToPic(costs.shippingCost(), 4, 2)); // PIC 9(2)V99
        sb.append(formatBigDecimalToPic(costs.tax(), 4, 2));          // PIC 9(2)V99

        sb.append(group.isStillTogether() ? "Y" : "N");

        sb.append(formatBigDecimalToPic(group.getTotalCost(), 5, 2)); // FO-Total-Cost PIC 9(3)V99

        return sb.toString();
    }

    /**
     * Utilitário para converter um BigDecimal em uma string numérica de formato fixo.
     *
     * @param value      O valor BigDecimal.
     * @param totalWidth A largura total do campo na string (ex: 5 para 9(3)V99).
     * @param scale      O número de casas decimais.
     * @return A string formatada (ex: "00123" para 1.23).
     */
    private String formatBigDecimalToPic(BigDecimal value, int totalWidth, int scale) {
        long unscaledValue = value.setScale(scale, RoundingMode.HALF_UP).movePointRight(scale).longValue();
        String format = "%0" + totalWidth + "d";
        return String.format(format, unscaledValue);
    }

    @Override
    public void close() throws IOException {
        if (writer != null) {
            writer.close();
        }
    }
}