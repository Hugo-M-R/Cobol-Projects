package com.converted.cobol.mainframe.zos.ecbap;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.DecimalFormat;
import java.util.Optional;

/**
 * Serviço de aplicação principal que orquestra a lógica do programa COBOL FILECALC.
 * <p>
 * Responsável por coordenar a leitura do arquivo de entrada, o processamento
 * dos cálculos e a exibição dos resultados, substituindo a PROCEDURE DIVISION.
 */
public class FilecalcApplicationService {

    // Corresponde ao arquivo associado a UT-S-INVALS no JCL/COBOL.
    private static final String INPUT_FILE_PATH = "invals.dat";

    private final CalculatorService calculatorService;
    private final ResultFormatter resultFormatter;

    /**
     * Constrói o serviço de aplicação, inicializando os serviços de domínio e de formatação.
     */
    public FilecalcApplicationService() {
        this.calculatorService = new CalculatorService();
        this.resultFormatter = new ResultFormatter();
    }

    /**
     * Ponto de entrada da aplicação. Instancia e executa o serviço.
     * @param args Argumentos da linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        new FilecalcApplicationService().run();
    }

    /**
     * Executa o fluxo principal da aplicação, análogo ao fluxo da PROCEDURE DIVISION.
     * Orquestra a leitura, processamento e exibição dos dados.
     * Corresponde à sequência: 000-Housekeeping, 100-Main (em loop), 900-CLOSE-FILES.
     */
    public void run() {
        // Corresponde a 300-OPEN-FILES e 900-CLOSE-FILES via try-with-resources
        try (InstructionFileReader reader = new InstructionFileReader(INPUT_FILE_PATH)) {
            System.out.println("Iniciando processamento do arquivo: " + INPUT_FILE_PATH);
            System.out.println("====================================");

            // Corresponde a PERFORM 100-Main UNTIL INVALS-EOF = 'Y'
            while (true) {
                // Corresponde a 400-Read-INVALS
                Optional<CalculationInstruction> instructionOpt = reader.readNextInstruction();
                if (instructionOpt.isEmpty()) {
                    // Corresponde à condição AT END
                    break;
                }
                processInstruction(instructionOpt.get());
            }
            System.out.println("====================================");
            System.out.println("Fim do processamento.");

        } catch (IOException e) {
            System.err.println("ERRO CRÍTICO: Não foi possível processar o arquivo de entrada. " + e.getMessage());
        }
    }

    /**
     * Processa uma única instrução de cálculo.
     * Corresponde à lógica dentro do parágrafo 100-Main.
     *
     * @param instruction A instrução de cálculo a ser processada.
     */
    private void processInstruction(CalculationInstruction instruction) {
        // Corresponde ao IF/ELSE IF chain em 100-Main que invoca os parágrafos 50x
        BigDecimal result = calculatorService.calculate(instruction);

        // Corresponde a 'DISPLAY INVALS-RESULT'
        System.out.println("Resultado (interno): " + result.toPlainString());

        // Corresponde a 'DISPLAY INVALS-RESULT-DIS'
        String formattedResult = resultFormatter.format(result);
        System.out.println("Resultado (formatado): " + formattedResult);
        System.out.println("------------------------------------");
    }
}

// --- DOMAIN LAYER ---

/**
 * Representa o tipo de operação a ser executada.
 * <p>
 * Converte os valores 'A', 'S', 'M', 'D', 'R' da `WORKING-STORAGE` (nível 88)
 * em um tipo seguro e explícito.
 */
enum OperationType {
    ADD("A"),
    SUBTRACT("S"),
    MULTIPLY("M"),
    DIVIDE("D"),
    SQUARE_ROOT("R");

    private final String code;

    OperationType(String code) {
        this.code = code;
    }

    /**
     * Converte um código de caractere do arquivo de entrada para o enum correspondente.
     * @param code O código de 1 caractere (ex: "A" para Adição).
     * @return O {@link OperationType} correspondente.
     * @throws IllegalArgumentException se o código for inválido.
     */
    public static OperationType fromCode(String code) {
        for (OperationType op : values()) {
            if (op.code.equalsIgnoreCase(code)) {
                return op;
            }
        }
        throw new IllegalArgumentException("Código de operação desconhecido: " + code);
    }
}

/**
 * Value Object que representa uma única instrução de cálculo lida do arquivo.
 * <p>
 * Encapsula os dados da `WORKING-STORAGE SECTION` `INVALS-WS`, tratando-os
 * como um registro de dados imutável. O uso de `record` em Java 21 é ideal para isso.
 *
 * @param operation Tipo da operação (de `PIC X(01)`).
 * @param operand1  Primeiro operando (de `PIC S99V99`).
 * @param operand2  Segundo operando (de `PIC S99`).
 */
record CalculationInstruction(
    OperationType operation,
    BigDecimal operand1,
    BigDecimal operand2
) {}

/**
 * Serviço de domínio responsável por executar as regras de negócio de cálculo.
 * <p>
 * Encapsula a lógica contida nos parágrafos 501-ADD, 502-SUBTRACT, etc.,
 * de forma coesa e separada das preocupações de I/O e orquestração.
 */
class CalculatorService {

    // Define a precisão e o arredondamento para corresponder ao PIC S99999V99 do COBOL.
    private static final int RESULT_SCALE = 2;
    private static final RoundingMode ROUNDING_MODE = RoundingMode.HALF_UP;
    private static final MathContext MATH_CONTEXT = new MathContext(10, ROUNDING_MODE);

    /**
     * Executa o cálculo com base na instrução fornecida.
     *
     * @param instruction O {@link CalculationInstruction} contendo a operação e os operandos.
     * @return O resultado do cálculo como um {@link BigDecimal}.
     */
    public BigDecimal calculate(CalculationInstruction instruction) {
        System.out.println("Operação: " + instruction.operation().name());
        return switch (instruction.operation()) {
            // Corresponde a 501-ADD
            case ADD -> add(instruction.operand1(), instruction.operand2());
            // Corresponde a 502-SUBTRACT
            case SUBTRACT -> subtract(instruction.operand1(), instruction.operand2());
            // Corresponde a 503-MULTIPLY
            case MULTIPLY -> multiply(instruction.operand1(), instruction.operand2());
            // Corresponde a 504-DIVIDE
            case DIVIDE -> divide(instruction.operand1(), instruction.operand2());
            // Corresponde a 505-SQRT
            case SQUARE_ROOT -> sqrt(instruction.operand1());
        };
    }

    private BigDecimal add(BigDecimal val1, BigDecimal val2) {
        return val1.add(val2).setScale(RESULT_SCALE, ROUNDING_MODE);
    }

    private BigDecimal subtract(BigDecimal val1, BigDecimal val2) {
        return val1.subtract(val2).setScale(RESULT_SCALE, ROUNDING_MODE);
    }

    private BigDecimal multiply(BigDecimal val1, BigDecimal val2) {
        return val1.multiply(val2).setScale(RESULT_SCALE, ROUNDING_MODE);
    }

    private BigDecimal divide(BigDecimal dividend, BigDecimal divisor) {
        // COBOL: DIVIDE INVALS-2 BY INVALS-1 GIVING... -> result = INVALS-1 / INVALS-2
        if (divisor.compareTo(BigDecimal.ZERO) == 0) {
            System.err.println("Aviso: Tentativa de divisão por zero. Retornando zero.");
            return BigDecimal.ZERO.setScale(RESULT_SCALE, ROUNDING_MODE);
        }
        return dividend.divide(divisor, RESULT_SCALE, ROUNDING_MODE);
    }

    private BigDecimal sqrt(BigDecimal val) {
        // COBOL: FUNCTION SQRT(INVALS-1)
        if (val.compareTo(BigDecimal.ZERO) < 0) {
            System.err.println("Aviso: Tentativa de calcular raiz quadrada de número negativo. Retornando zero.");
            return BigDecimal.ZERO.setScale(RESULT_SCALE, ROUNDING_MODE);
        }
        return val.sqrt(MATH_CONTEXT).setScale(RESULT_SCALE, ROUNDING_MODE);
    }
}


// --- INFRASTRUCTURE / UI LAYER ---

/**
 * Classe auxiliar responsável pela leitura e parsing do arquivo de entrada.
 * <p>
 * Abstrai os detalhes de I/O de arquivo, correspondendo aos parágrafos
 * 300-OPEN-FILES, 400-READ-INVALS e 900-CLOSE-FILES.
 * Implementa {@link AutoCloseable} para garantir o fechamento do arquivo.
 */
class InstructionFileReader implements AutoCloseable {

    private final BufferedReader reader;

    /**
     * Abre o arquivo de entrada para leitura.
     * @param filePath O caminho para o arquivo de dados.
     * @throws IOException se ocorrer um erro ao abrir o arquivo.
     */
    public InstructionFileReader(String filePath) throws IOException {
        // Corresponde a 300-OPEN-FILES
        try {
            this.reader = Files.newBufferedReader(Paths.get(filePath));
        } catch (IOException e) {
            System.err.printf("ERRO: Arquivo de entrada '%s' não encontrado ou não pode ser lido.%n", filePath);
            System.err.println("Por favor, crie um arquivo 'invals.dat' no diretório de execução com o seguinte formato por linha:");
            System.err.println(" C±NNNN±NN (C=Operação, ±NNNN=Valor1 S99V99, ±NN=Valor2 S99)");
            System.err.println("Exemplo: A+1234+56 (Adicionar 12.34 + 56)");
            throw e;
        }
    }

    /**
     * Lê a próxima linha do arquivo e a converte em uma {@link CalculationInstruction}.
     * <p>
     * Corresponde à lógica de `READ INVALS INTO INVALS-WS AT END...`
     * @return Um {@link Optional} contendo a instrução, ou vazio se o fim do arquivo for alcançado.
     */
    public Optional<CalculationInstruction> readNextInstruction() {
        try {
            String line;
            while ((line = reader.readLine()) != null) {
                // Garante que a linha tenha o tamanho mínimo para evitar exceções de substring
                if (line.length() < 9) {
                    System.err.println("Aviso: Linha ignorada por ser muito curta: \"" + line + "\"");
                    continue; // Tenta ler a próxima linha
                }
                try {
                    return Optional.of(parseLine(line));
                } catch (NumberFormatException | IllegalArgumentException e) {
                    System.err.println("Aviso: Linha ignorada por erro de formatação: \"" + line + "\". Causa: " + e.getMessage());
                    // Continua para a próxima linha
                }
            }
            // Fim do arquivo
            return Optional.empty();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /**
     * Realiza o parsing de uma linha de texto para um objeto {@link CalculationInstruction}.
     * <p>
     * Mapeia a estrutura de layout fixo do registro COBOL para os campos do objeto Java.
     * @param line A linha de 80 caracteres lida do arquivo.
     * @return A instrução de cálculo parseada.
     */
    private CalculationInstruction parseLine(String line) {
        // OPERATION PIC X(01) -> Posição 0
        String opCode = line.substring(0, 1);
        OperationType operation = OperationType.fromCode(opCode);

        // INVALS-1 PIC S99V99 -> 5 caracteres, ex: "+1234" para 12.34. Posições 1-5
        String operand1Str = line.substring(1, 6).trim();
        BigDecimal operand1 = new BigDecimal(operand1Str).movePointLeft(2);

        // INVALS-2 PIC S99 -> 3 caracteres, ex: "-45" para -45. Posições 6-8
        String operand2Str = line.substring(6, 9).trim();
        BigDecimal operand2 = new BigDecimal(operand2Str);

        return new CalculationInstruction(operation, operand1, operand2);
    }

    @Override
    public void close() throws IOException {
        // Corresponde a 900-CLOSE-FILES
        if (reader != null) {
            reader.close();
        }
    }
}

/**
 * Classe auxiliar responsável pela formatação do resultado para exibição.
 * <p>
 * Converte um {@link BigDecimal} para uma String formatada, seguindo a
 * máscara de edição `PIC 99999.99+` do COBOL (`INVALS-RESULT-DIS`).
 */
class ResultFormatter {

    private final DecimalFormat formatter;

    /**
     * Constrói o formatador com o padrão COBOL.
     */
    public ResultFormatter() {
        // O padrão "00000.00+" para positivo e "00000.00-" para negativo
        // simula o comportamento do PIC 99999.99+
        this.formatter = new DecimalFormat("00000.00+;00000.00-");
    }

    /**
     * Formata o valor BigDecimal para a string de exibição.
     * @param result O valor a ser formatado.
     * @return A string formatada.
     */
    public String format(BigDecimal result) {
        return formatter.format(result);
    }
}