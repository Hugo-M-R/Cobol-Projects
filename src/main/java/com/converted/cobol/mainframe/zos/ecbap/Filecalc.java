package com.converted.cobol.mainframe.zos.ecbap;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.text.DecimalFormat;

/**
 * Convertido de: FILECALC
 * This program reads a file of input values into a working storage structure.
 * The operation read into the structure drives the arithmetic.
 */
public class Filecalc {

    // --- WORKING-STORAGE SECTION ---

    /**
     * Represents the INVALS-WS structure.
     * 01 INVALS-WS.
     *     05 OPERATION             PIC X(01).
     *        88 DO-ADD                      VALUE "A".
     *        88 DO-SUB                      VALUE "S".
     *        88 DO-MUL                      VALUE "M".
     *        88 DO-DIV                      VALUE "D".
     *        88 DO-SQR                      VALUE "R".
     *     05  INVALS-1             PIC S99V99.
     *     05  INVALS-2             PIC S99.
     *     05  INVALS-RESULT        PIC S99999V99.
     */
    static class InvalsWs {
        char operation;
        BigDecimal invals1 = BigDecimal.ZERO;
        BigDecimal invals2 = BigDecimal.ZERO;
        BigDecimal invalsResult = BigDecimal.ZERO;
    }

    // End of File switch for INVALS file
    // 01 INVALS-EOF PIC X(01) VALUE SPACE.
    private boolean invalsEof = false;

    // Working storage record structure
    private InvalsWs invalsWs;

    // File reader for INVALS file
    private BufferedReader invalsReader;
    private static final String INVALS_FILE_PATH = "invals.dat";

    /**
     * Ponto de entrada do programa.
     * Cria uma instância da classe e executa o método run().
     */
    public static void main(String[] args) {
        try {
            new Filecalc().run();
        } catch (IOException e) {
            System.err.println("Erro ao processar o arquivo: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Método principal que executa a lógica do programa COBOL.
     * Equivalente à PROCEDURE DIVISION.
     */
    public void run() throws IOException {
        // O bloco try-with-resources lida com OPEN e CLOSE de arquivos.
        try (BufferedReader reader = new BufferedReader(new FileReader(INVALS_FILE_PATH))) {
            this.invalsReader = reader;

            // PERFORM 000-Housekeeping.
            housekeeping();

            // PERFORM 100-Main UNTIL INVALS-EOF = 'Y'.
            while (!invalsEof) {
                mainLogic();
            }

            // PERFORM 900-CLOSE-FILES. (Implícito pelo try-with-resources)
        }
        // GOBACK. (Fim do método)
    }

    /**
     * Equivalente ao parágrafo 000-Housekeeping.
     * Inicializa variáveis e realiza a primeira leitura do arquivo.
     */
    private void housekeeping() throws IOException {
        // INITIALIZE INVALS-WS.
        this.invalsWs = new InvalsWs();

        // PERFORM 300-OPEN-FILES. (Realizado pelo try-with-resources)

        // Priming Read
        // PERFORM 400-Read-INVALS.
        readInvals();
    }

    /**
     * Equivalente ao parágrafo 100-Main.
     * Processa um registro lido do arquivo.
     */
    private void mainLogic() throws IOException {
        // IF DO-ADD PERFORM 501-ADD
        // ELSE IF DO-SUB PERFORM 502-SUBTRACT
        // ...
        switch (invalsWs.operation) {
            case 'A': // 88 DO-ADD
                add();
                break;
            case 'S': // 88 DO-SUB
                subtract();
                break;
            case 'M': // 88 DO-MUL
                multiply();
                break;
            case 'D': // 88 DO-DIV
                divide();
                break;
            case 'R': // 88 DO-SQR
                sqrt();
                break;
            default:
                System.err.println("Operação inválida: " + invalsWs.operation);
                break;
        }

        // DISPLAY INVALS-RESULT.
        System.out.println(invalsWs.invalsResult.toPlainString());

        // DISPLAY INVALS-RESULT-DIS.
        System.out.println(formatResultDisplay(invalsWs.invalsResult));

        // PERFORM 400-Read-INVALS.
        readInvals();
    }

    /**
     * Equivalente ao parágrafo 400-Read-INVALS.
     * Lê uma linha do arquivo de entrada e a parseia para a estrutura InvalsWs.
     */
    private void readInvals() throws IOException {
        // READ INVALS INTO INVALS-WS
        String line = invalsReader.readLine();

        if (line == null) {
            // AT END MOVE "Y" TO INVALS-EOF
            this.invalsEof = true;
        } else {
            if (line.length() >= 7) {
                // Parse OPERATION PIC X(01)
                invalsWs.operation = line.charAt(0);
                // Parse INVALS-1 PIC S99V99 (4 chars)
                invalsWs.invals1 = parsePicS9(line.substring(1, 5), 2);
                // Parse INVALS-2 PIC S99 (2 chars)
                invalsWs.invals2 = parsePicS9(line.substring(5, 7), 0);
            } else {
                System.err.println("Registro inválido, muito curto: " + line);
                // Trata como fim de arquivo para evitar loop infinito
                this.invalsEof = true;
            }
        }
        // END-READ.
    }

    /**
     * Equivalente ao parágrafo 501-ADD.
     */
    private void add() {
        // DISPLAY "Add".
        System.out.println("Add");
        // ADD INVALS-1, INVALS-2 GIVING INVALS-RESULT
        invalsWs.invalsResult = invalsWs.invals1.add(invalsWs.invals2);
    }

    /**
     * Equivalente ao parágrafo 502-SUBTRACT.
     */
    private void subtract() {
        // DISPLAY "Subtract".
        System.out.println("Subtract");
        // SUBTRACT INVALS-2 FROM INVALS-1 GIVING INVALS-RESULT
        invalsWs.invalsResult = invalsWs.invals1.subtract(invalsWs.invals2);
    }

    /**
     * Equivalente ao parágrafo 503-MULTIPLY.
     */
    private void multiply() {
        // DISPLAY "Mulitply".
        System.out.println("Multiply");
        // MULTIPLY INVALS-1 BY INVALS-2 GIVING INVALS-RESULT
        invalsWs.invalsResult = invalsWs.invals1.multiply(invalsWs.invals2);
    }

    /**
     * Equivalente ao parágrafo 504-DIVIDE.
     */
    private void divide() {
        // DISPLAY "Divide".
        System.out.println("Divide");
        if (invalsWs.invals1.signum() == 0) {
            System.err.println("Erro: Divisão por zero.");
            invalsWs.invalsResult = BigDecimal.ZERO;
        } else {
            // DIVIDE INVALS-2 BY INVALS-1 GIVING INVALS-RESULT
            // O resultado PIC S99999V99 tem 2 casas decimais.
            invalsWs.invalsResult = invalsWs.invals2.divide(invalsWs.invals1, 2, RoundingMode.HALF_UP);
        }
    }

    /**
     * Equivalente ao parágrafo 505-SQRT.
     */
    private void sqrt() {
        // DISPLAY "Square Root".
        System.out.println("Square Root");
        if (invalsWs.invals1.signum() < 0) {
            System.err.println("Erro: Raiz quadrada de número negativo.");
            invalsWs.invalsResult = BigDecimal.ZERO;
        } else {
            // COMPUTE INVALS-RESULT = FUNCTION SQRT(INVALS-1).
            // MathContext define a precisão para o cálculo intermediário.
            // setScale ajusta o resultado final para 2 casas decimais.
            invalsWs.invalsResult = invalsWs.invals1.sqrt(new MathContext(15))
                                                    .setScale(2, RoundingMode.HALF_UP);
        }
    }

    // --- Métodos Utilitários ---

    /**
     * Faz o parsing de uma string numérica (sem sinal explícito) para BigDecimal,
     * aplicando a escala apropriada (casas decimais).
     * @param text A string contendo apenas dígitos.
     * @param scale O número de casas decimais (posição do 'V' na PIC).
     * @return O valor BigDecimal correspondente.
     */
    private BigDecimal parsePicS9(String text, int scale) {
        try {
            long longValue = Long.parseLong(text.trim());
            return BigDecimal.valueOf(longValue).movePointLeft(scale);
        } catch (NumberFormatException e) {
            System.err.println("Erro de formatação numérica ao parsear: " + text);
            return BigDecimal.ZERO;
        }
    }

    /**
     * Formata um valor BigDecimal de acordo com a máscara COBOL PIC 99999.99+.
     * O sinal '+' ou '-' é exibido no final.
     * @param value O valor a ser formatado.
     * @return A string formatada.
     */
    private String formatResultDisplay(BigDecimal value) {
        // Formato para 5 dígitos inteiros e 2 decimais, preenchido com zeros.
        DecimalFormat df = new DecimalFormat("00000.00");
        String formattedNumber = df.format(value.abs());
        String sign = (value.signum() < 0) ? "-" : "+";
        return formattedNumber + sign;
    }
}