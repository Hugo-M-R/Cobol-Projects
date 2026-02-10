package com.converted.cobol.mainframe.zos.normal;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Objects;

/**
 * Serviço de aplicação principal que orquestra a conversão de dados meteorológicos,
 * espelhando o fluxo do programa COBOL EXE4.
 * <p>
 * O fluxo principal é ler um arquivo CSV, processar cada linha e escrever
 * os dados em um novo arquivo de formato de largura fixa.
 */
public class Exe4ApplicationService {

    private final WeatherFileProcessor weatherFileProcessor;

    /**
     * Constrói o serviço de aplicação, inicializando seus serviços dependentes.
     */
    public Exe4ApplicationService() {
        this.weatherFileProcessor = new WeatherFileProcessor();
    }

    /**
     * Ponto de entrada para a execução do programa Java.
     * Apenas instancia e executa o serviço de aplicação, mantendo a lógica de negócio
     * fora do método main.
     *
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        new Exe4ApplicationService().run();
    }

    /**
     * Executa a lógica de negócio principal.
     * Orquestra a leitura, processamento e escrita dos arquivos.
     * Corresponde à PROCEDURE DIVISION de alto nível do programa COBOL.
     */
    public void run() {
        // Nomes de arquivo definidos na cláusula ASSIGN do COBOL (WEATIN, WEATOUT).
        final String inputFileName = "WEATIN";
        final String outputFileName = "WEATOUT";

        System.out.println("Iniciando a conversão do arquivo " + inputFileName + " para " + outputFileName);

        try {
            weatherFileProcessor.convertCsvToFixedWidth(inputFileName, outputFileName);
            System.out.println("Conversão concluída com sucesso.");
        } catch (IOException e) {
            System.err.println("Ocorreu um erro durante o processamento dos arquivos: " + e.getMessage());
            // Em uma aplicação real, usaríamos um framework de logging.
        }
    }
}

/**
 * Serviço responsável pela lógica de manipulação de arquivos.
 * Encapsula a leitura do arquivo de entrada (CSV) e a escrita do arquivo de saída (largura fixa).
 * Esta classe isola os detalhes de I/O da lógica de negócio principal, seguindo o princípio
 * de separação de responsabilidades.
 */
class WeatherFileProcessor {

    /**
     * Lê um arquivo CSV, converte cada linha para um formato de largura fixa e
     * escreve o resultado em um novo arquivo.
     * <p>
     * Este método corresponde aos parágrafos Open-Files, ReadNextRecord,
     * Move_To_Output e CLOSE-STOP do COBOL.
     *
     * @param inputPath  O caminho para o arquivo de entrada CSV.
     * @param outputPath O caminho para o arquivo de saída de largura fixa.
     * @throws IOException se ocorrer um erro de I/O durante a leitura ou escrita.
     */
    public void convertCsvToFixedWidth(String inputPath, String outputPath) throws IOException {
        // Usando try-with-resources para garantir que os arquivos sejam fechados automaticamente.
        // Corresponde a OPEN e CLOSE no COBOL.
        try (BufferedReader reader = Files.newBufferedReader(Paths.get(inputPath));
             BufferedWriter writer = Files.newBufferedWriter(Paths.get(outputPath))) {

            // O loop de leitura corresponde ao PERFORM UNTIL LASTREC = 'Y'.
            String currentLine;
            while ((currentLine = reader.readLine()) != null) {
                // Corresponde ao PERFORM Move_To_Output.
                WeatherObservation observation = WeatherObservation.fromCsvLine(currentLine);
                String fixedWidthLine = observation.toFixedWidthString();

                // Corresponde ao WRITE MyDATAOutput.
                writer.write(fixedWidthLine);
                writer.newLine();
            }
        }
    }
}

/**
 * Representa um registro de observação meteorológica.
 * É um Value Object, pois seu valor é definido por seus atributos, não por uma identidade.
 * <p>
 * Esta classe modela a estrutura de dados definida em `MyDATAOutput` na FILE SECTION do COBOL.
 * Usamos um `record` do Java 21 para imutabilidade e concisão.
 *
 * @param stationNumber Número da estação
 * @param month         Mês
 * @param day           Dia (ADay no COBOL)
 * @param year          Ano
 * @param meanTemp      Temperatura média
 * @param fog           Presença de névoa
 * @param rain          Presença de chuva (Rian no COBOL)
 * @param snow          Presença de neve
 * @param hail          Presença de granizo
 * @param thunder       Presença de trovão
 * @param tornado       Presença de tornado
 */
record WeatherObservation(
    String stationNumber,
    String month,
    String day,
    String year,
    String meanTemp,
    String fog,
    String rain,
    String snow,
    String hail,
    String thunder,
    String tornado
) {
    private static final int FIELD_COUNT = 11;
    private static final int FIXED_WIDTH = 10;

    /**
     * Factory method para criar uma instância de {@link WeatherObservation} a partir de uma linha CSV.
     * <p>
     * Este método replica a lógica do comando `UNSTRING MyDATA DELIMITED BY ','`.
     * Se a linha CSV tiver menos campos que o esperado, os campos restantes ficam em branco,
     * mimetizando o `MOVE SPACES` inicial seguido pelo `UNSTRING` parcial do COBOL.
     *
     * @param csvLine A linha de dados do arquivo de entrada.
     * @return Uma nova instância de {@link WeatherObservation}.
     */
    public static WeatherObservation fromCsvLine(String csvLine) {
        // O parâmetro -1 em split() garante que campos vazios no final da linha sejam preservados.
        String[] parts = csvLine.split(",", -1);

        // Preenche um array com os dados do CSV, garantindo que tenha o tamanho esperado.
        // Se o CSV tiver menos colunas, as restantes serão nulas, similar ao UNSTRING
        // não preenchendo os campos de destino restantes.
        String[] fields = Arrays.copyOf(parts, FIELD_COUNT);

        // Converte nulos para strings vazias para evitar NullPointerException.
        for (int i = 0; i < fields.length; i++) {
            if (fields[i] == null) {
                fields[i] = "";
            }
        }

        // Mapeia os campos para os atributos do record.
        // Os nomes dos parâmetros correspondem aos campos do COBOL:
        // StationNumber, Month, ADay, Year, MeanTemp, Fog, Rian, Snow, Hail, Thunder, Tornado
        return new WeatherObservation(
            fields[0], fields[1], fields[2], fields[3], fields[4],
            fields[5], fields[6], fields[7], fields[8], fields[9],
            fields[10]
        );
    }

    /**
     * Formata o objeto de observação em uma string de largura fixa.
     * <p>
     * Este método replica a estrutura do registro `MyDATAOutput`, onde cada campo
     * tem um tamanho fixo de 10 caracteres (`PIC X(10)`).
     *
     * @return Uma string formatada para ser escrita no arquivo de saída.
     */
    public String toFixedWidthString() {
        return new StringBuilder()
            .append(formatField(this.stationNumber))
            .append(formatField(this.month))
            .append(formatField(this.day))
            .append(formatField(this.year))
            .append(formatField(this.meanTemp))
            .append(formatField(this.fog))
            .append(formatField(this.rain))
            .append(formatField(this.snow))
            .append(formatField(this.hail))
            .append(formatField(this.thunder))
            .append(formatField(this.tornado))
            .toString();
    }

    /**
     * Método auxiliar para formatar um único campo para a largura fixa.
     * Garante que o campo seja preenchido com espaços à direita ou truncado
     * para ter exatamente o tamanho definido, mimetizando `PIC X(10)`.
     *
     * @param value O valor do campo a ser formatado.
     * @return O valor formatado com largura fixa.
     */
    private String formatField(String value) {
        // Garante que o valor não seja nulo antes de formatar.
        String nonNullValue = Objects.toString(value, "");
        // %-10s: alinha à esquerda, preenche com espaços até 10 caracteres.
        // %.10s: trunca a string se ela tiver mais de 10 caracteres.
        return String.format("%-10.10s", nonNullValue);
    }
}