package com.converted.cobol.mainframe.zos.normal;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Serviço de aplicação principal que orquestra a conversão de dados meteorológicos,
 * espelhando o fluxo do programa COBOL EXE4.
 * <p>
 * Responsabilidades:
 * <ul>
 *     <li>Ponto de entrada da aplicação (main).</li>
 *     <li>Orquestrar o fluxo de alto nível: ler arquivo de entrada, processar, escrever arquivo de saída.</li>
 *     <li>Gerenciar dependências, como o {@link WeatherConversionService}.</li>
 *     <li>Lidar com exceções de I/O de forma centralizada.</li>
 * </ul>
 * Este método corresponde ao fluxo geral da PROCEDURE DIVISION do COBOL.
 */
public class Exe4ApplicationService {

    // Corresponde a 'ASSIGN to WEATIN'
    private static final String INPUT_FILE_PATH = "WEATIN";
    // Corresponde a 'ASSIGN to WEATOUT'
    private static final String OUTPUT_FILE_PATH = "WEATOUT";

    private final WeatherConversionService conversionService;

    /**
     * Construtor que inicializa os serviços de domínio necessários.
     */
    public Exe4ApplicationService() {
        this.conversionService = new WeatherConversionService();
    }

    /**
     * Ponto de entrada da aplicação Java.
     * Apenas instancia e executa o serviço de aplicação.
     *
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        new Exe4ApplicationService().run();
    }

    /**
     * Executa o fluxo principal da aplicação.
     * Este método é o equivalente moderno da sequência de parágrafos na PROCEDURE DIVISION.
     */
    public void run() {
        System.out.println("Iniciando processo de conversão de arquivo meteorológico...");

        try {
            // Corresponde ao parágrafo 'Open-Files' e ao loop em 'ReadNextRecord'
            List<String> inputLines = readInputFile();
            List<WeatherObservation> observations = conversionService.parseCsvData(inputLines);
            writeOutputFile(observations);

            System.out.println("Processo concluído com sucesso.");
            System.out.println("Arquivo de entrada: " + INPUT_FILE_PATH);
            System.out.println("Arquivo de saída: " + OUTPUT_FILE_PATH);

        } catch (IOException e) {
            System.err.println("Erro durante o processamento do arquivo: " + e.getMessage());
            // Em uma aplicação real, usaríamos um logger e talvez um código de saída diferente.
        }
        // O 'STOP RUN' é implícito ao final do método.
    }

    /**
     * Lê todas as linhas do arquivo de entrada.
     * Abstrai a lógica de 'OPEN INPUT' e 'READ'.
     *
     * @return Uma lista de strings, onde cada string é uma linha do arquivo CSV.
     * @throws IOException Se ocorrer um erro ao ler o arquivo.
     */
    private List<String> readInputFile() throws IOException {
        System.out.println("Lendo arquivo de entrada: " + INPUT_FILE_PATH);
        try (BufferedReader reader = Files.newBufferedReader(Paths.get(INPUT_FILE_PATH))) {
            return reader.lines().collect(Collectors.toList());
        }
    }

    /**
     * Escreve as observações meteorológicas formatadas no arquivo de saída.
     * Abstrai a lógica de 'OPEN OUTPUT' e 'WRITE'.
     *
     * @param observations A lista de objetos {@link WeatherObservation} a serem escritos.
     * @throws IOException Se ocorrer um erro ao escrever no arquivo.
     */
    private void writeOutputFile(List<WeatherObservation> observations) throws IOException {
        System.out.println("Escrevendo arquivo de saída: " + OUTPUT_FILE_PATH);
        try (BufferedWriter writer = Files.newBufferedWriter(Paths.get(OUTPUT_FILE_PATH))) {
            for (WeatherObservation obs : observations) {
                // Converte o objeto de domínio para o formato de string de largura fixa
                String formattedLine = conversionService.formatObservationToFixedWidth(obs);
                writer.write(formattedLine);
                writer.newLine();
            }
        }
    }
}

/**
 * Serviço de domínio responsável pelas regras de negócio de conversão de dados meteorológicos.
 * <p>
 * Esta classe encapsula a lógica que estava nos parágrafos 'Move_To_Output' do COBOL,
 * separando as regras de transformação de dados da orquestração do fluxo e do I/O.
 */
class WeatherConversionService {

    /**
     * Converte uma lista de linhas CSV em uma lista de objetos de domínio {@link WeatherObservation}.
     * Corresponde à lógica de 'UNSTRING' do COBOL.
     *
     * @param csvLines As linhas lidas do arquivo de entrada.
     * @return Uma lista de objetos {@link WeatherObservation}.
     */
    public List<WeatherObservation> parseCsvData(List<String> csvLines) {
        return csvLines.stream()
                .map(WeatherObservation::fromCsvLine)
                .collect(Collectors.toList());
    }

    /**
     * Formata um objeto {@link WeatherObservation} em uma string de largura fixa para o arquivo de saída.
     * Corresponde à estrutura do registro 'MyDATAOutput' e à operação 'WRITE'.
     *
     * @param observation O objeto de domínio a ser formatado.
     * @return Uma string formatada com largura fixa.
     */
    public String formatObservationToFixedWidth(WeatherObservation observation) {
        return observation.toFixedWidthString();
    }
}

/**
 * Representa uma única observação meteorológica. É um Value Object (usando record do Java)
 * que encapsula os dados de uma linha do arquivo.
 * <p>
 * Esta classe é a representação orientada a objetos dos campos definidos na
 * FILE SECTION para 'MyWaetherCSV' (após parsing) e 'MyWaether'.
 *
 * @param stationNumber Corresponde a 'StationNumber'
 * @param month         Corresponde a 'Month'
 * @param day           Corresponde a 'ADay'
 * @param year          Corresponde a 'Year'
 * @param meanTemp      Corresponde a 'MeanTemp'
 * @param fog           Corresponde a 'Fog'
 * @param rain          Corresponde a 'Rian' (corrigido para rain)
 * @param snow          Corresponde a 'Snow'
 * @param hail          Corresponde a 'Hail'
 * @param thunder       Corresponde a 'Thunder'
 * @param tornado       Corresponde a 'Tornado'
 */
record WeatherObservation(
        String stationNumber, String month, String day, String year,
        String meanTemp, String fog, String rain, String snow,
        String hail, String thunder, String tornado
) {
    private static final int FIELD_COUNT = 11;
    private static final int FIELD_WIDTH = 10;

    /**
     * Factory method para criar uma instância de {@link WeatherObservation} a partir de uma linha CSV.
     * <p>
     * Esta é a implementação moderna da lógica 'UNSTRING MyDATA DELIMITED BY ',''.
     * Garante que, mesmo que a linha CSV tenha menos de 11 campos, o objeto será criado
     * com strings vazias para os campos ausentes, mimetizando o 'MOVE SPACES' antes do 'UNSTRING'.
     *
     * @param csvLine A linha do arquivo de entrada.
     * @return Uma nova instância de {@link WeatherObservation}.
     */
    public static WeatherObservation fromCsvLine(String csvLine) {
        // O parâmetro -1 em split garante que campos vazios no final não sejam descartados.
        String[] parts = csvLine.split(",", -1);
        String[] fields = new String[FIELD_COUNT];
        Arrays.fill(fields, ""); // Equivalente a 'MOVE SPACES' para os campos de destino

        // Copia os valores do CSV para o array de campos, evitando ArrayIndexOutOfBoundsException
        System.arraycopy(parts, 0, fields, 0, Math.min(parts.length, FIELD_COUNT));

        return new WeatherObservation(
                fields[0], fields[1], fields[2], fields[3], fields[4],
                fields[5], fields[6], fields[7], fields[8], fields[9],
                fields[10]
        );
    }

    /**
     * Converte o objeto em uma string de largura fixa para o arquivo de saída.
     * <p>
     * Esta lógica recria a estrutura do registro 'MyDATAOutput' onde cada campo
     * tem um 'PIC X(10)'. A formatação garante que cada campo seja preenchido com
     * espaços à direita até atingir 10 caracteres e truncado se for maior.
     *
     * @return A string formatada.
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
     * Helper para formatar um único campo para ter exatamente 10 caracteres.
     *
     * @param value O valor do campo.
     * @return O valor formatado.
     */
    private String formatField(String value) {
        // %-10.10s:
        // - : Alinha à esquerda
        // 10: Largura total de 10 caracteres
        // .10: Pega no máximo 10 caracteres do valor (trunca se for maior)
        return String.format("%-" + FIELD_WIDTH + "." + FIELD_WIDTH + "s", value);
    }
}