package com.converted.cobol.mainframe.zos.ecbap;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;

/**
 * Serviço de aplicação principal que orquestra a execução do processo de cálculo
 * originado do programa COBOL FILECALC.
 * <p>
 * Este serviço coordena a leitura de dados de um arquivo, a execução dos cálculos
 * de negócio e a apresentação dos resultados, seguindo um design orientado a objetos.
 *
 * @author AI Refactoring Specialist
 * @version 21.0
 */
public class FilecalcApplicationService {

    // Simula o DD name UT-S-INVALS do JCL, apontando para um arquivo no classpath.
    private static final String INPUT_FILE_PATH = "invals.dat.txt";

    private final InstructionFileReader instructionReader;
    private final CalculationService calculationService;
    private final ResultDisplay resultDisplay;

    /**
     * Constrói o serviço de aplicação, inicializando suas dependências (serviços e handlers).
     * Em uma aplicação real, isso seria tipicamente gerenciado por um framework de injeção de dependência.
     */
    public FilecalcApplicationService() {
        InputStream fileStream = getClass().getClassLoader().getResourceAsStream(INPUT_FILE_PATH);
        if (fileStream == null) {
            throw new IllegalStateException("Arquivo de dados não encontrado no classpath: " + INPUT_FILE_PATH);
        }
        this.instructionReader = new InstructionFileReader(fileStream);
        this.calculationService = new CalculationService();
        this.resultDisplay = new ResultDisplay();
    }

    /**
     * Ponto de entrada principal para a execução da lógica de negócio.
     * Orquestra o fluxo: ler instrução, processar, exibir resultado, e repetir até o fim do arquivo.
     * Corresponde ao fluxo principal da PROCEDURE DIVISION do programa COBOL.
     */
    public void run() {
        // O bloco try-with-resources garante que o arquivo seja fechado automaticamente,
        // substituindo a necessidade de um 'PERFORM 900-CLOSE-FILES'.
        try (instructionReader) {
            // O loop 'for-each' sobre o leitor substitui o 'PERFORM 100-Main UNTIL INVALS-EOF = 'Y''.
            for (CalculationInstruction instruction : instructionReader) {
                try {
                    // Delega o cálculo para o serviço de domínio, mantendo a aplicação agnóstica às regras.
                    BigDecimal result = calculationService.calculate(instruction);

                    // Delega a formatação e exibição para a classe de apresentação.
                    resultDisplay.display(instruction, result);
                } catch (ArithmeticException e) {
                    System.err.println("ERRO DE CÁLCULO para a instrução " + instruction + ": " + e.getMessage());
                } catch (IllegalArgumentException e) {
                    System.err.println("ERRO DE DADOS na instrução " + instruction + ": " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.err.println("ERRO FATAL ao processar o arquivo de entrada: " + e.getMessage());
        }
        // O 'GOBACK' do COBOL é implícito ao final do método em Java.
    }

    /**
     * Ponto de entrada da aplicação Java (o "main" do programa).
     * Sua única responsabilidade é instanciar e executar o serviço de aplicação.
     *
     * @param args Argumentos da linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        /*
         * Para executar este programa:
         * 1. Crie um diretório 'resources' na raiz do seu projeto (ex: src/main/resources).
         * 2. Dentro de 'resources', crie um arquivo chamado 'invals.dat.txt'.
         * 3. Adicione o seguinte conteúdo de exemplo ao arquivo:
         * A0123405
         * S1000002
         * M0050010
         * D0025050
         * R0009000
         */
        new FilecalcApplicationService().run();
    }
}

/**
 * Serviço de domínio responsável pela lógica de cálculo pura.
 * Encapsula as regras de negócio aritméticas do programa COBOL, isolando-as
 * de preocupações de I/O ou apresentação.
 * Corresponde aos parágrafos 501-ADD a 505-SQRT.
 */
class CalculationService {

    // Define o contexto matemático para operações como divisão e raiz quadrada,
    // para evitar erros de precisão infinita e definir o arredondamento.
    // O COBOL tem precisão fixa, então definimos uma aqui para garantir consistência.
    private static final MathContext MATH_CONTEXT = new MathContext(10, RoundingMode.HALF_UP);

    /**
     * Executa um cálculo com base na instrução fornecida.
     *
     * @param instruction O Value Object contendo a operação e os operandos.
     * @return O resultado do cálculo como um BigDecimal.
     * @throws IllegalArgumentException se a operação for desconhecida.
     * @throws ArithmeticException se ocorrer um erro de cálculo (ex: divisão por zero).
     */
    public BigDecimal calculate(CalculationInstruction instruction) {
        // A expressão 'switch' do Java moderno substitui a cadeia 'IF/ELSE IF' do COBOL
        // de forma mais segura e legível.
        return switch (instruction.operation()) {
            case ADD -> // Lógica de 501-ADD
                instruction.operand1().add(instruction.operand2());
            case SUBTRACT -> // Lógica de 502-SUBTRACT
                instruction.operand1().subtract(instruction.operand2());
            case MULTIPLY -> // Lógica de 503-MULTIPLY
                instruction.operand1().multiply(instruction.operand2());
            case DIVIDE -> { // Lógica de 504-DIVIDE
                // COBOL: DIVIDE INVALS-2 BY INVALS-1 -> INVALS-2 / INVALS-1
                if (instruction.operand1().signum() == 0) {
                    throw new ArithmeticException("Divisão por zero.");
                }
                yield instruction.operand2().divide(instruction.operand1(), MATH_CONTEXT);
            }
            case SQUARE_ROOT -> { // Lógica de 505-SQRT
                if (instruction.operand1().signum() < 0) {
                    throw new ArithmeticException("Raiz quadrada de número negativo.");
                }
                yield instruction.operand1().sqrt(MATH_CONTEXT);
            }
        };
    }
}

/**
 * Representa uma única instrução de cálculo lida do arquivo.
 * É um Value Object (usando 'record' do Java para imutabilidade e concisão)
 * que agrupa os dados de uma linha do arquivo.
 * Corresponde à estrutura '01 INVALS-WS' na WORKING-STORAGE.
 *
 * @param operation O tipo de operação a ser executada (de 'OPERATION').
 * @param operand1  O primeiro operando (de 'INVALS-1').
 * @param operand2  O segundo operando (de 'INVALS-2').
 */
record CalculationInstruction(OperationType operation, BigDecimal operand1, BigDecimal operand2) {}

/**
 * Enumeração que representa os tipos de operação possíveis.
 * Substitui os '88 levels' (DO-ADD, DO-SUB, etc.) do COBOL de forma
 * mais segura (type-safe) e expressiva.
 */
enum OperationType {
    ADD('A', "Add"),
    SUBTRACT('S', "Subtract"),
    MULTIPLY('M', "Multiply"),
    DIVIDE('D', "Divide"),
    SQUARE_ROOT('R', "Square Root");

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
     * Converte um código de caractere do arquivo para o tipo de operação correspondente.
     *
     * @param code O caractere lido do arquivo.
     * @return O OperationType correspondente.
     * @throws IllegalArgumentException se o código for inválido.
     */
    public static OperationType fromCode(char code) {
        for (OperationType op : values()) {
            if (op.code == code) {
                return op;
            }
        }
        throw new IllegalArgumentException("Código de operação desconhecido: '" + code + "'");
    }
}

/**
 * Classe responsável por ler e interpretar (parse) o arquivo de entrada.
 * Isola completamente a lógica de I/O, substituindo 'OPEN', 'READ AT END' e 'CLOSE' do COBOL.
 * Implementa Iterator e AutoCloseable para fácil utilização em loops 'for-each' e
 * gerenciamento automático de recursos em blocos 'try-with-resources'.
 */
class InstructionFileReader implements Iterable<CalculationInstruction>, Iterator<CalculationInstruction>, AutoCloseable {

    private final BufferedReader reader;
    private String nextLine;

    /**
     * Construtor que abre o arquivo para leitura.
     * Corresponde ao parágrafo '300-Open-Files'.
     *
     * @param inputStream O stream do arquivo a ser lido.
     */
    public InstructionFileReader(InputStream inputStream) {
        this.reader = new BufferedReader(new InputStreamReader(Objects.requireNonNull(inputStream)));
        // "Priming Read": lê a primeira linha para inicializar o iterador.
        // Corresponde ao 'PERFORM 400-Read-INVALS' em '000-Housekeeping'.
        readNextLine();
    }

    @Override
    public Iterator<CalculationInstruction> iterator() {
        return this;
    }

    /**
     * Verifica se há mais linhas para ler no arquivo.
     * Corresponde à verificação da flag 'INVALS-EOF = 'Y''.
     */
    @Override
    public boolean hasNext() {
        return nextLine != null;
    }

    /**
     * Lê a próxima linha, faz o parse e a retorna como um objeto CalculationInstruction.
     * Corresponde à lógica do parágrafo '400-Read-INVALS'.
     */
    @Override
    public CalculationInstruction next() {
        if (!hasNext()) {
            throw new NoSuchElementException("Não há mais instruções no arquivo.");
        }
        String currentLine = this.nextLine;
        readNextLine(); // Prepara a próxima linha para a chamada seguinte de hasNext()/next()
        return parseLine(currentLine);
    }

    private void readNextLine() {
        try {
            this.nextLine = reader.readLine();
        } catch (IOException e) {
            throw new RuntimeException("Falha ao ler a próxima linha do arquivo.", e);
        }
    }

    /**
     * Interpreta uma única linha do arquivo para um objeto CalculationInstruction.
     *
     * @param line A linha de 80 caracteres lida do arquivo.
     * @return Um objeto CalculationInstruction preenchido.
     */
    private CalculationInstruction parseLine(String line) {
        if (line.length() < 7) {
            throw new IllegalArgumentException("Linha de instrução inválida, muito curta: \"" + line + "\"");
        }

        // OPERATION PIC X(01) -> Posição 0, 1 caractere
        char opCode = line.charAt(0);
        OperationType operation = OperationType.fromCode(opCode);

        // INVALS-1 PIC S99V99 -> Posição 1, 4 caracteres
        String operand1Str = line.substring(1, 5);
        BigDecimal operand1 = new BigDecimal(operand1Str).movePointLeft(2);

        // INVALS-2 PIC S99 -> Posição 5, 2 caracteres
        String operand2Str = line.substring(5, 7);
        BigDecimal operand2 = new BigDecimal(operand2Str);

        return new CalculationInstruction(operation, operand1, operand2);
    }

    /**
     * Fecha o leitor de arquivo, liberando os recursos.
     * Corresponde ao parágrafo '900-CLOSE-FILES'.
     */
    @Override
    public void close() throws IOException {
        if (reader != null) {
            reader.close();
        }
    }
}

/**
 * Classe responsável pela apresentação (exibição) dos resultados.
 * Isola a lógica de 'DISPLAY' do COBOL, separando a apresentação da lógica de negócio.
 */
class ResultDisplay {

    // Formato para o resultado, similar ao 'PIC 99999.99+'.
    // O padrão "positivo;negativo" permite tratar o sinal de forma customizada.
    private final DecimalFormat resultFormat = new DecimalFormat("00000.00;00000.00-");

    /**
     * Exibe o nome da operação e o resultado formatado no console.
     *
     * @param instruction A instrução original que foi processada.
     * @param result      O resultado numérico do cálculo.
     */
    public void display(CalculationInstruction instruction, BigDecimal result) {
        // Corresponde ao DISPLAY "Add", "Subtract", etc.
        System.out.println(instruction.operation().getDisplayName());

        // Corresponde ao 'DISPLAY INVALS-RESULT' (valor numérico bruto).
        // BigDecimal.toPlainString() evita notação científica.
        System.out.println(result.toPlainString());

        // Corresponde ao 'DISPLAY INVALS-RESULT-DIS' (valor formatado).
        System.out.println(resultFormat.format(result));
        System.out.println("--------------------");
    }
}