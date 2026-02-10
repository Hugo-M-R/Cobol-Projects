package com.converted.cobol.mainframe.zos.ecbap;

import java.io.BufferedReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.DecimalFormat;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * Serviço de aplicação principal que orquestra a execução do processo de cálculo
 * de arquivos, espelhando o fluxo do programa COBOL FILECALC.
 *
 * <p>Origem COBOL: PROGRAM-ID. FILECALC.</p>
 */
public class FilecalcApplicationService {

    private static final String INPUT_FILE_PATH = "invals.dat"; // Corresponde a UT-S-INVALS

    private final CalculationService calculationService;

    /**
     * Constrói o serviço de aplicação, inicializando os serviços de domínio necessários.
     */
    public FilecalcApplicationService() {
        this.calculationService = new CalculationService();
    }

    /**
     * Ponto de entrada principal para a execução da aplicação.
     * Este método deve ser chamado para iniciar o processo.
     *
     * <p>Origem COBOL: PROCEDURE DIVISION (parágrafos principais).</p>
     */
    public void run() {
        // O try-with-resources garante que o arquivo seja fechado, similar ao 'CLOSE INVALS'.
        try (CalculationRequestReader reader = new CalculationRequestReader(INPUT_FILE_PATH)) {
            // Processa cada registro do arquivo, similar ao 'PERFORM 100-Main UNTIL INVALS-EOF = 'Y''.
            reader.stream().forEach(this::processRecord);
        } catch (IOException e) {
            System.err.println("Erro ao ler o arquivo de entrada: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Ocorreu um erro inesperado durante o processamento: " + e.getMessage());
        }
    }

    /**
     * Processa um único registro (pedido de cálculo).
     *
     * <p>Origem COBOL: 100-Main paragraph.</p>
     *
     * @param request O pedido de cálculo lido do arquivo.
     */
    private void processRecord(CalculationRequest request) {
        try {
            // Executa o cálculo com base na operação do registro.
            CalculationResult result = calculationService.performCalculation(request);

            // Exibe os resultados, similar ao 'DISPLAY INVALS-RESULT' e 'DISPLAY INVALS-RESULT-DIS'.
            System.out.println("Resultado (numérico): " + result.getRawValue());
            System.out.println("Resultado (formatado): " + result.getFormattedValue());
            System.out.println("------------------------------------");

        } catch (IllegalArgumentException | ArithmeticException e) {
            System.err.println("Erro ao processar o registro " + request + ": " + e.getMessage());
        }
    }

    /**
     * Método main da aplicação Java. Apenas instancia e executa o serviço de aplicação.
     *
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        new FilecalcApplicationService().run();
    }
}

/**
 * Serviço de domínio responsável por encapsular a lógica de negócio dos cálculos.
 *
 * <p>Origem COBOL: Parágrafos 501-ADD a 505-SQRT.</p>
 */
class CalculationService {

    // Define o contexto matemático para operações que exigem precisão, como divisão e raiz quadrada.
    // A precisão de 10 é arbitrária, mas suficiente para este problema.
    private static final MathContext MATH_CONTEXT = new MathContext(10, RoundingMode.HALF_UP);

    /**
     * Executa uma operação matemática com base no pedido.
     *
     * @param request O pedido de cálculo contendo a operação e os operandos.
     * @return O resultado do cálculo.
     * @throws IllegalArgumentException se a operação for desconhecida.
     * @throws ArithmeticException se ocorrer um erro matemático (ex: divisão por zero).
     */
    public CalculationResult performCalculation(CalculationRequest request) {
        System.out.println("Processando: " + request.operation().getDisplayName());
        
        BigDecimal resultValue = switch (request.operation()) {
            // Origem COBOL: 501-ADD
            case ADD -> request.operand1().add(request.operand2());
            
            // Origem COBOL: 502-SUBTRACT
            case SUBTRACT -> request.operand1().subtract(request.operand2());
            
            // Origem COBOL: 503-MULTIPLY
            case MULTIPLY -> request.operand1().multiply(request.operand2());
            
            // Origem COBOL: 504-DIVIDE
            case DIVIDE -> {
                if (request.operand2().equals(BigDecimal.ZERO)) {
                    throw new ArithmeticException("Divisão por zero não é permitida.");
                }
                // DIVIDE INVALS-2 BY INVALS-1 GIVING... significa INVALS-1 / INVALS-2
                yield request.operand1().divide(request.operand2(), MATH_CONTEXT);
            }
            
            // Origem COBOL: 505-SQRT
            case SQUARE_ROOT -> {
                 if (request.operand1().signum() < 0) {
                    throw new ArithmeticException("Raiz quadrada de número negativo não é permitida.");
                }
                yield request.operand1().sqrt(MATH_CONTEXT);
            }
        };

        // O resultado em COBOL (INVALS-RESULT) tem 2 casas decimais (S99999V99).
        BigDecimal scaledResult = resultValue.setScale(2, RoundingMode.HALF_UP);
        return new CalculationResult(scaledResult);
    }
}

/**
 * Leitor de arquivo que abstrai o acesso e a conversão (parsing) dos dados de entrada.
 * Implementa AutoCloseable para ser usado em blocos try-with-resources.
 *
 * <p>Origem COBOL: FILE-CONTROL, FILE SECTION, e parágrafos 300-Open-Files, 400-Read-INVALS.</p>
 */
class CalculationRequestReader implements AutoCloseable {

    private final BufferedReader reader;
    private final String filePath;

    /**
     * Abre o arquivo de entrada para leitura.
     *
     * @param filePath O caminho para o arquivo de dados.
     * @throws IOException Se ocorrer um erro ao abrir o arquivo.
     */
    public CalculationRequestReader(String filePath) throws IOException {
        this.filePath = filePath;
        // Origem COBOL: 300-Open-Files
        this.reader = Files.newBufferedReader(Paths.get(filePath));
        System.out.println("Arquivo " + filePath + " aberto para leitura.");
    }

    /**
     * Retorna um Stream de {@link CalculationRequest} lidos do arquivo.
     * O processamento é feito de forma preguiçosa (lazy).
     *
     * @return Um Stream de pedidos de cálculo.
     */
    public Stream<CalculationRequest> stream() {
        return reader.lines().map(this::parseLine);
    }

    /**
     * Converte uma linha de 80 caracteres do arquivo em um objeto {@link CalculationRequest}.
     *
     * <p>Origem COBOL: Mapeamento de INVALS-REC para INVALS-WS na instrução READ.</p>
     *
     * @param line A linha lida do arquivo.
     * @return O objeto de pedido de cálculo.
     * @throws IllegalArgumentException se a linha for malformada.
     */
    private CalculationRequest parseLine(String line) {
        if (line == null || line.length() < 7) {
            throw new IllegalArgumentException("Registro inválido ou incompleto: " + line);
        }

        // 05 OPERATION PIC X(01).
        char operationCode = line.charAt(0);
        OperationType operation = OperationType.fromCode(operationCode)
            .orElseThrow(() -> new IllegalArgumentException("Código de operação inválido: " + operationCode));

        // 05 INVALS-1 PIC S99V99. (4 caracteres)
        String operand1Str = line.substring(1, 5);
        BigDecimal operand1 = new BigDecimal(operand1Str).movePointLeft(2);

        // 05 INVALS-2 PIC S99. (2 caracteres)
        String operand2Str = line.substring(5, 7);
        BigDecimal operand2 = new BigDecimal(operand2Str);

        return new CalculationRequest(operation, operand1, operand2);
    }

    /**
     * Fecha o leitor de arquivo.
     *
     * <p>Origem COBOL: 900-CLOSE-FILES.</p>
     *
     * @throws IOException Se ocorrer um erro ao fechar o arquivo.
     */
    @Override
    public void close() throws IOException {
        if (reader != null) {
            reader.close();
            System.out.println("Arquivo " + filePath + " fechado.");
        }
    }
}

/**
 * Enum que representa as operações matemáticas possíveis.
 *
 * <p>Origem COBOL: 88 levels (DO-ADD, DO-SUB, etc.) sob a variável OPERATION.</p>
 */
enum OperationType {
    ADD('A', "Adição"),
    SUBTRACT('S', "Subtração"),
    MULTIPLY('M', "Multiplicação"),
    DIVIDE('D', "Divisão"),
    SQUARE_ROOT('R', "Raiz Quadrada");

    private final char code;
    private final String displayName;

    OperationType(char code, String displayName) {
        this.code = code;
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    /**
     * Converte um código de caractere em um tipo de operação.
     *
     * @param code O caractere lido do arquivo.
     * @return Um Optional contendo o OperationType correspondente, ou vazio se não encontrado.
     */
    public static Optional<OperationType> fromCode(char code) {
        for (OperationType op : values()) {
            if (op.code == Character.toUpperCase(code)) {
                return Optional.of(op);
            }
        }
        return Optional.empty();
    }
}

/**
 * Value Object que representa um pedido de cálculo lido do arquivo.
 * É imutável.
 *
 * <p>Origem COBOL: Estrutura de dados 01 INVALS-WS.</p>
 *
 * @param operation A operação a ser executada.
 * @param operand1  O primeiro operando (INVALS-1).
 * @param operand2  O segundo operando (INVALS-2).
 */
record CalculationRequest(OperationType operation, BigDecimal operand1, BigDecimal operand2) {
}

/**
 * Value Object que representa o resultado de um cálculo.
 * É imutável e encapsula a lógica de formatação.
 *
 * <p>Origem COBOL: Campos INVALS-RESULT e INVALS-RESULT-DIS.</p>
 *
 * @param value O valor numérico do resultado.
 */
record CalculationResult(BigDecimal value) {

    private static final DecimalFormat DISPLAY_FORMATTER = new DecimalFormat("00000.00");

    /**
     * Retorna o valor bruto do resultado.
     *
     * <p>Origem COBOL: INVALS-RESULT PIC S99999V99.</p>
     *
     * @return O valor como BigDecimal.
     */
    public BigDecimal getRawValue() {
        return value;
    }

    /**
     * Retorna o valor formatado para exibição, com sinal no final.
     *
     * <p>Origem COBOL: INVALS-RESULT-DIS PIC 99999.99+.</p>
     *
     * @return O valor formatado como String.
     */
    public String getFormattedValue() {
        String formattedNumber = DISPLAY_FORMATTER.format(value.abs());
        char sign = (value.signum() < 0) ? '-' : '+';
        return formattedNumber + sign;
    }
}