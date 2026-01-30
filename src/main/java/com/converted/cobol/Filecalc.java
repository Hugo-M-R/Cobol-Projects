package com.converted.cobol;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.text.DecimalFormat;

/**
 * Convertido de: FILECALC
 * This program reads a file of input values into a record structure.
 * The operation read into the structure drives the arithmetic.
 */
public class Filecalc {

    // --- Constantes e Formatação ---
    private static final String INVALS_FILE_NAME = "invals.dat.txt";
    private static final int RECORD_LENGTH = 80;

    // --- Estruturas de Dados (WORKING-STORAGE SECTION) ---

    /**
     * Representa a estrutura 01 INVALS-WS.
     */
    static class InvalsWs {
        // 05 OPERATION PIC X(01).
        char operation;
        //    88 DO-ADD ... DO-SQR
        // 05 INVALS-1 PIC S99V99.
        BigDecimal invals1;
        // 05 INVALS-2 PIC S99.
        BigDecimal invals2;
        // 05 INVALS-RESULT PIC S99999V99.
        BigDecimal invalsResult;
        // 05 INVALS-RESULT-DIS PIC 99999.99+. (Gerado dinamicamente)

        /**
         * Simula a instrução INITIALIZE INVALS-WS.
         */
        public void initialize() {
            operation = ' ';
            invals1 = BigDecimal.ZERO;
            invals2 = BigDecimal.ZERO;
            invalsResult = BigDecimal.ZERO;
        }
    }

    // --- Variáveis de Trabalho ---

    // 01 INVALS-EOF PIC X(01) VALUE SPACE.
    private boolean invalsEof = false;

    private InvalsWs invalsWs;

    /**
     * Ponto de entrada principal que executa a lógica do programa COBOL.
     * Equivalente à PROCEDURE DIVISION principal.
     */
    public void run() {
        try (BufferedReader invalsReader = new BufferedReader(new FileReader(INVALS_FILE_NAME))) {
            // PERFORM 000-Housekeeping.
            perform000Housekeeping(invalsReader);

            // PERFORM 100-Main UNTIL INVALS-EOF = 'Y'.
            while (!invalsEof) {
                perform100Main();
                // A leitura para o próximo ciclo ocorre dentro de 100-Main no COBOL original
                // mas é mais comum em Java colocá-la no final do loop.
                // O COBOL original faz a leitura no final do parágrafo 100-Main.
            }

            // PERFORM 900-CLOSE-FILES.
            perform900CloseFiles();

        } catch (IOException e) {
            System.err.println("Erro ao processar o arquivo: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Parágrafo 000-Housekeeping.
     * Inicializa variáveis e realiza a primeira leitura do arquivo.
     */
    private void perform000Housekeeping(BufferedReader invalsReader) {
        // INITIALIZE INVALS-WS.
        invalsWs = new InvalsWs();
        invalsWs.initialize();

        // PERFORM 300-OPEN-FILES. (Tratado pelo try-with-resources)

        // Priming Read
        // PERFORM 400-Read-INVALS.
        perform400ReadInvals(invalsReader);
    }

    /**
     * Parágrafo 100-Main.
     * Processa um registro lido do arquivo.
     */
    private void perform100Main() {
        // IF DO-ADD PERFORM 501-ADD
        // ELSE IF DO-SUB PERFORM 502-SUBTRACT
        // ...
        switch (invalsWs.operation) {
            case 'A': // 88 DO-ADD
                perform501Add();
                break;
            case 'S': // 88 DO-SUB
                perform502Subtract();
                break;
            case 'M': // 88 DO-MUL
                perform503Multiply();
                break;
            case 'D': // 88 DO-DIV
                perform504Divide();
                break;
            case 'R': // 88 DO-SQR
                perform505Sqrt();
                break;
            default:
                System.out.println("Operação desconhecida: " + invalsWs.operation);
                break;
        }

        // DISPLAY INVALS-RESULT.
        System.out.println("Resultado (computacional): " + invalsWs.invalsResult);

        // DISPLAY INVALS-RESULT-DIS.
        System.out.println("Resultado (display)      : " + formatResultDis(invalsWs.invalsResult));
        System.out.println("----------------------------------------");
    }

    /**
     * Parágrafo 400-Read-INVALS.
     * Lê um registro do arquivo INVALS e o carrega na estrutura de trabalho.
     */
    private void perform400ReadInvals(BufferedReader invalsReader) {
        try {
            // READ INVALS INTO INVALS-WS
            String line = invalsReader.readLine();

            // AT END MOVE "Y" TO INVALS-EOF
            if (line == null) {
                invalsEof = true;
                return;
            }

            // Garante que a linha tenha o comprimento esperado para evitar exceções
            if (line.length() < RECORD_LENGTH) {
                line = String.format("%-" + RECORD_LENGTH + "s", line);
            }

            // Mapeia a string lida para a classe InvalsWs
            // 05 OPERATION PIC X(01).
            invalsWs.operation = line.charAt(0);

            // 05 INVALS-1 PIC S99V99. (4 posições)
            String s1 = line.substring(1, 5);
            invalsWs.invals1 = new BigDecimal(s1).scaleByPowerOfTen(-2);

            // 05 INVALS-2 PIC S99. (2 posições)
            String s2 = line.substring(5, 7);
            invalsWs.invals2 = new BigDecimal(s2);

        } catch (IOException e) {
            System.err.println("Erro durante a leitura do arquivo: " + e.getMessage());
            invalsEof = true; // Termina o processamento em caso de erro de leitura
        } catch (NumberFormatException | StringIndexOutOfBoundsException e) {
            System.err.println("Erro de formatação no registro do arquivo: " + e.getMessage());
            // Pula para o próximo registro ou termina, dependendo da regra de negócio.
            // Aqui, vamos continuar para o próximo ciclo, que tentará ler a próxima linha.
        }
    }

    /**
     * Parágrafo 501-ADD.
     */
    private void perform501Add() {
        // DISPLAY "Add".
        System.out.println("Operação: Adição");
        // ADD INVALS-1, INVALS-2 GIVING INVALS-RESULT
        invalsWs.invalsResult = invalsWs.invals1.add(invalsWs.invals2);
    }

    /**
     * Parágrafo 502-SUBTRACT.
     */
    private void perform502Subtract() {
        // DISPLAY "Subtract".
        System.out.println("Operação: Subtração");
        // SUBTRACT INVALS-2 FROM INVALS-1 GIVING INVALS-RESULT
        invalsWs.invalsResult = invalsWs.invals1.subtract(invalsWs.invals2);
    }

    /**
     * Parágrafo 503-MULTIPLY.
     */
    private void perform503Multiply() {
        // DISPLAY "Mulitply".
        System.out.println("Operação: Multiplicação");
        // MULTIPLY INVALS-1 BY INVALS-2 GIVING INVALS-RESULT
        invalsWs.invalsResult = invalsWs.invals1.multiply(invalsWs.invals2);
    }

    /**
     * Parágrafo 504-DIVIDE.
     */
    private void perform504Divide() {
        // DISPLAY "Divide".
        System.out.println("Operação: Divisão");
        if (invalsWs.invals2.compareTo(BigDecimal.ZERO) == 0) {
            System.out.println("Erro: Divisão por zero.");
            invalsWs.invalsResult = BigDecimal.ZERO;
        } else {
            // DIVIDE INVALS-1 BY INVALS-2 GIVING INVALS-RESULT
            // O resultado PIC S99999V99 tem 2 casas decimais.
            invalsWs.invalsResult = invalsWs.invals1.divide(invalsWs.invals2, 2, RoundingMode.HALF_UP);
        }
    }

    /**
     * Parágrafo 505-SQRT.
     */
    private void perform505Sqrt() {
        // DISPLAY "Square Root".
        System.out.println("Operação: Raiz Quadrada");
        if (invalsWs.invals1.signum() < 0) {
            System.out.println("Erro: Raiz quadrada de número negativo.");
            invalsWs.invalsResult = BigDecimal.ZERO;
        } else {
            // COMPUTE INVALS-RESULT = FUNCTION SQRT(INVALS-1).
            // A precisão de MathContext deve ser suficiente para o resultado final.
            // O resultado é então ajustado para a escala do campo de destino (2 casas decimais).
            invalsWs.invalsResult = invalsWs.invals1.sqrt(new MathContext(15))
                                                    .setScale(2, RoundingMode.HALF_UP);
        }
    }

    /**
     * Parágrafo 900-CLOSE-FILES.
     * O fechamento de arquivos é tratado automaticamente pelo try-with-resources.
     */
    private void perform900CloseFiles() {
        // CLOSE INVALS.
        // Nenhuma ação necessária aqui.
        System.out.println("Processamento de arquivo concluído.");
    }

    /**
     * Formata um BigDecimal de acordo com a PIC 99999.99+.
     * Exibe '+' para positivo, '-' para negativo e ' ' (espaço) para zero.
     * @param value O valor a ser formatado.
     * @return A string formatada.
     */
    private String formatResultDis(BigDecimal value) {
        if (value == null) {
            return " 00000.00";
        }

        // Trata o caso de zero, que deve ter um espaço no lugar do sinal
        if (value.signum() == 0) {
            return " 00000.00";
        }

        // Formato para valores positivos (com sinal +) e negativos (com sinal -)
        DecimalFormat df = new DecimalFormat("00000.00+;-00000.00");
        return df.format(value);
    }

    /**
     * Ponto de entrada da aplicação Java.
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        new Filecalc().run();
    }
}