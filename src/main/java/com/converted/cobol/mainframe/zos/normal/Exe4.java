package com.converted.cobol.mainframe.zos.normal;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.stream.Stream;

/**
 * Serviço de aplicação principal que orquestra a conversão do arquivo de dados meteorológicos,
 * replicando o fluxo do programa COBOL EXE4.
 * <p>
 * Este serviço é o ponto de entrada e coordena a leitura, processamento e escrita dos dados.
 * Corresponde ao fluxo geral definido na PROCEDURE DIVISION do programa COBOL.
 */
public class Exe4ApplicationService {

    // Nomes dos arquivos de entrada e saída, conforme definido no JCL/ASSIGN.
    private static final String INPUT_FILE_NAME = "WEATIN";
    private static final String OUTPUT_FILE_NAME = "WEATOUT";

    private final WeatherProcessingService weatherProcessingService;

    /**
     * Constrói o serviço de aplicação, inicializando os serviços de domínio necessários.
     */
    public Exe4ApplicationService() {
        this.weatherProcessingService = new WeatherProcessingService();
    }

    /**
     * Ponto de entrada da aplicação Java.
     * Apenas instancia e executa o serviço de aplicação, mantendo a lógica de negócio fora do main.
     *
     * @param args Argumentos da linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        System.out.println("Iniciando a execução da conversão do programa EXE4...");
        new Exe4ApplicationService().run();
        System.out.println("Execução concluída com sucesso.");
    }

    /**
     * Orquestra o fluxo principal da aplicação: abrir arquivos, processar registros e fechar arquivos.
     * Este método substitui a lógica procedural contida nos parágrafos Open-Files, ReadNextRecord e CLOSE-STOP.
     */
    public void run() {
        // O bloco try-with-resources garante que os arquivos sejam fechados automaticamente,
        // substituindo a necessidade de um parágrafo CLOSE-STOP explícito.
        try (WeatherFileHandler fileHandler = new WeatherFileHandler(INPUT_FILE_NAME, OUTPUT_FILE_NAME)) {

            // O processamento em stream substitui o loop PERFORM UNTIL.
            // Para cada linha lida (READ-RECORD), aplicamos a transformação (Move_To_Output)
            // e escrevemos o resultado.
            fileHandler.streamLines()
                    .map(weatherProcessingService::parseCsvLine)
                    .forEach(fileHandler::writeFormattedRecord);

        } catch (IOException e) {
            // Tratamento de erro de I/O, equivalente a uma verificação de FILE-STATUS no COBOL.
            System.err.println("Erro durante o processamento dos arquivos: " + e.getMessage());
            // Em uma aplicação real, um logging mais robusto seria utilizado.
        }
    }
}

/**
 * Representa um registro de observação meteorológica.
 * É um Value Object (usando record do Java) que agrupa os dados de uma linha do arquivo de entrada.
 * <p>
 * Corresponde à estrutura de dados implicitamente definida pela operação UNSTRING
 * e explicitamente pela FD de MyWaether (MyDATAOutput).
 *
 * @param stationNumber Corresponde a StationNumber PIC X(10).
 * @param month         Corresponde a Month PIC X(10).
 * @param day           Corresponde a ADay PIC X(10).
 * @param year          Corresponde a Year PIC X(10).
 * @param meanTemp      Corresponde a MeanTemp PIC X(10).
 * @param fog           Corresponde a Fog PIC X(10).
 * @param rain          Corresponde a Rian PIC X(10).
 * @param snow          Corresponde a Snow PIC X(10).
 * @param hail          Corresponde a Hail PIC X(10).
 * @param thunder       Corresponde a Thunder PIC X(10).
 * @param tornado       Corresponde a Tornado PIC X(10).
 */
record WeatherObservation(
        String stationNumber,
        String month,
        String day,
        String year,
        String meanTemp,
        String fog,
        String rain, // Nome corrigido de "Rian" para "rain" para melhor semântica
        String snow,
        String hail,
        String thunder,
        String tornado
) {
}

/**
 * Serviço de domínio responsável pela lógica de negócio de processamento de dados meteorológicos.
 * <p>
 * Encapsula a lógica do parágrafo `Move_To_Output`, especificamente a operação `UNSTRING`.
 */
class WeatherProcessingService {

    private static final int EXPECTED_FIELD_COUNT = 11;

    /**
     * Analisa (parse) uma única linha do arquivo CSV de entrada e a converte em um objeto WeatherObservation.
     * <p>
     * Esta é a implementação orientada a objetos da lógica `UNSTRING MyDATA DELIMITED BY ','`.
     *
     * @param csvLine A linha de 80 caracteres lida do arquivo de entrada (MyDATA).
     * @return Um objeto {@link WeatherObservation} preenchido com os dados da linha.
     */
    public WeatherObservation parseCsvLine(String csvLine) {
        // O parâmetro -1 em split garante que campos vazios no final da linha sejam preservados.
        String[] parts = csvLine.split(",", -1);

        // Garante que temos um array com o número esperado de campos para evitar IndexOutOfBoundsException,
        // replicando a forma como UNSTRING preencheria os campos disponíveis.
        String[] safeParts = Arrays.copyOf(parts, EXPECTED_FIELD_COUNT);
        for (int i = 0; i < safeParts.length; i++) {
            if (safeParts[i] == null) {
                safeParts[i] = ""; // Garante que não haja nulos, similar ao MOVE SPACES
            }
        }

        return new WeatherObservation(
                safeParts[0],
                safeParts[1],
                safeParts[2],
                safeParts[3],
                safeParts[4],
                safeParts[5],
                safeParts[6],
                safeParts[7],
                safeParts[8],
                safeParts[9],
                safeParts[10]
        );
    }
}

/**
 * Classe de infraestrutura responsável por todo o acesso a arquivos (I/O).
 * Isola a lógica de negócio dos detalhes de leitura e escrita em disco.
 * <p>
 * Corresponde às operações `OPEN`, `READ`, `WRITE`, e `CLOSE` da `PROCEDURE DIVISION`.
 * Implementa {@link AutoCloseable} para garantir o fechamento correto dos recursos.
 */
class WeatherFileHandler implements AutoCloseable {

    private final BufferedReader reader;
    private final BufferedWriter writer;

    /**
     * Construtor que abre os arquivos de entrada e saída.
     * Corresponde ao parágrafo `Open-Files`.
     *
     * @param inputPath  Caminho para o arquivo de entrada (WEATIN).
     * @param outputPath Caminho para o arquivo de saída (WEATOUT).
     * @throws IOException Se ocorrer um erro ao abrir os arquivos.
     */
    public WeatherFileHandler(String inputPath, String outputPath) throws IOException {
        this.reader = Files.newBufferedReader(Paths.get(inputPath));
        this.writer = Files.newBufferedWriter(Paths.get(outputPath));
    }

    /**
     * Retorna um Stream de linhas do arquivo de entrada.
     * Permite um processamento funcional e moderno dos registros.
     * Corresponde à operação `READ MyWaetherCSV` dentro de um loop.
     *
     * @return Um {@link Stream} onde cada elemento é uma linha do arquivo.
     */
    public Stream<String> streamLines() {
        return reader.lines();
    }

    /**
     * Formata e escreve um registro {@link WeatherObservation} no arquivo de saída.
     * A formatação segue o layout de registro de largura fixa definido em `FD MyWaether`.
     * <p>
     * Corresponde à operação `WRITE MyDATAOutput`.
     *
     * @param observation O objeto de domínio a ser escrito.
     */
    public void writeFormattedRecord(WeatherObservation observation) {
        try {
            String formattedLine = String.format("%-10.10s%-10.10s%-10.10s%-10.10s%-10.10s%-10.10s%-10.10s%-10.10s%-10.10s%-10.10s%-10.10s",
                    observation.stationNumber(),
                    observation.month(),
                    observation.day(),
                    observation.year(),
                    observation.meanTemp(),
                    observation.fog(),
                    observation.rain(),
                    observation.snow(),
                    observation.hail(),
                    observation.thunder(),
                    observation.tornado()
            );
            writer.write(formattedLine);
            writer.newLine();
        } catch (IOException e) {
            // Lançar uma exceção não verificada para interromper o processamento do stream em caso de erro.
            throw new RuntimeException("Falha ao escrever registro no arquivo de saída", e);
        }
    }

    /**
     * Fecha os arquivos de entrada e saída.
     * Este método é chamado automaticamente pelo bloco try-with-resources.
     * Corresponde ao parágrafo `CLOSE-STOP`.
     *
     * @throws IOException Se ocorrer um erro ao fechar os arquivos.
     */
    @Override
    public void close() throws IOException {
        if (reader != null) {
            reader.close();
        }
        if (writer != null) {
            writer.close();
        }
    }
}