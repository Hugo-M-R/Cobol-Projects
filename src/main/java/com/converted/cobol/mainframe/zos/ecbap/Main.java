package com.converted.cobol.mainframe.zos.ecbap;

/**
 * Convertido de: MAIN
 * Este programa demonstra chamadas de subprogramas estáticos e dinâmicos,
 * e como os parâmetros são passados e modificados.
 */
public class Main {

    // Helper para simular o comportamento de PIC X(n)
    private static String padRight(String s, int n) {
        if (s == null) {
            return " ".repeat(n);
        }
        if (s.length() >= n) {
            return s.substring(0, n);
        }
        return s + " ".repeat(n - s.length());
    }

    // --- Estruturas de Dados (WORKING-STORAGE SECTION) ---

    /**
     * Representa a estrutura 01 CALLING-FLDS.
     */
    static class CallingFields {
        String cfA = padRight("", 5);
        String cfB = padRight("", 5);
        String cfC = padRight("", 5);
        String cfD = padRight("", 5);
        String cfE = padRight("", 5);
        String cfF = padRight("", 5);
        String cfG = padRight("", 5);
        String cfH = padRight("", 5);
        String cfI = padRight("", 5);
        String cfJ = padRight("", 5);
        String cfK = padRight("", 5);
        String cfL = padRight("", 5);
        String cfM = padRight("", 5);
    }

    // --- Simulação de Subprogramas (CALL "SUB...") ---

    /**
     * Simulação do subprograma SUB01.
     * Modifica os campos passados por referência.
     */
    static class Sub01 {
        public static void call(CallingFields fields) {
            // A lógica de SUB01 estaria aqui.
            // Para este exemplo, simulamos a modificação dos campos.
            System.out.println("\n--- Entrando em SUB01 ---");
            fields.cfA = padRight("SUB01", 5);
            fields.cfB = padRight("SUB01", 5);
            fields.cfC = padRight("SUB01", 5);
            fields.cfD = padRight("SUB01", 5);
            fields.cfE = padRight("SUB01", 5);
            fields.cfF = padRight("SUB01", 5);
            fields.cfG = padRight("SUB01", 5);
            System.out.println("--- Saindo de SUB01 ---\n");
        }
    }

    /**
     * Simulação do subprograma SUB02.
     * Modifica apenas os campos especificados na cláusula USING (H, I, J).
     */
    static class Sub02 {
        public static void call(CallingFields fields) {
            // A lógica de SUB02 estaria aqui.
            // Modifica apenas os campos que foram passados na chamada.
            System.out.println("\n--- Entrando em SUB02 ---");
            fields.cfH = padRight("SUB02", 5);
            fields.cfI = padRight("SUB02", 5);
            fields.cfJ = padRight("SUB02", 5);
            // Note que cfK, cfL, cfM não são modificados, pois não foram
            // passados na cláusula USING da chamada original.
            System.out.println("--- Saindo de SUB02 ---\n");
        }
    }

    // --- Variáveis de Trabalho ---

    // COBOL: 01 CALLING-FLDS.
    private final CallingFields callingFlds = new CallingFields();

    // COBOL: 77 WS-SUB02 PIC X(5).
    private String wsSub02 = padRight("", 5);

    /**
     * Ponto de entrada da aplicação.
     * @param args Argumentos da linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        new Main().run();
    }

    /**
     * Método principal que executa a lógica da PROCEDURE DIVISION.
     */
    public void run() {
        // COBOL: PROCEDURE DIVISION.
        // COBOL: MOVE 'MAIN' TO CF-A, CF-B, ... CF-M.
        String mainValue = padRight("MAIN", 5);
        callingFlds.cfA = mainValue;
        callingFlds.cfB = mainValue;
        callingFlds.cfC = mainValue;
        callingFlds.cfD = mainValue;
        callingFlds.cfE = mainValue;
        callingFlds.cfF = mainValue;
        callingFlds.cfG = mainValue;
        callingFlds.cfH = mainValue;
        callingFlds.cfI = mainValue;
        callingFlds.cfJ = mainValue;
        callingFlds.cfK = mainValue;
        callingFlds.cfL = mainValue;
        callingFlds.cfM = mainValue;

        // COBOL: DISPLAY "Before calling all programs: ".
        System.out.println("Before calling all programs: ");
        // COBOL: DISPLAY "SUB01 Track: ", CF-A, ...
        System.out.println("SUB01 Track: " + callingFlds.cfA + " " + callingFlds.cfB + " " + callingFlds.cfC + " " + callingFlds.cfD + " " + callingFlds.cfE + " " + callingFlds.cfF + " " + callingFlds.cfG);
        // COBOL: DISPLAY "SUB02 Track: ", CF-H, ...
        System.out.println("SUB02 Track: " + callingFlds.cfH + " " + callingFlds.cfI + " " + callingFlds.cfJ + " " + callingFlds.cfK + " " + callingFlds.cfL + " " + callingFlds.cfM);

        // COBOL: DISPLAY "Before calling SUB01: ", CF-A, ...
        System.out.println("\nBefore calling SUB01: " + callingFlds.cfA + " " + callingFlds.cfB + " " + callingFlds.cfC + " " + callingFlds.cfD + " " + callingFlds.cfE + " " + callingFlds.cfF + " " + callingFlds.cfG);

        // COBOL: CALL "SUB01" USING CF-A, CF-B, CF-C, CF-D, CF-E, CF-F, CF-G.
        Sub01.call(callingFlds);

        // COBOL: DISPLAY "After calling SUB01: ", CF-A, ...
        System.out.println("After calling SUB01: " + callingFlds.cfA + " " + callingFlds.cfB + " " + callingFlds.cfC + " " + callingFlds.cfD + " " + callingFlds.cfE + " " + callingFlds.cfF + " " + callingFlds.cfG);

        // COBOL: DISPLAY "Before calling SUB02: ", CF-H, ...
        System.out.println("\nBefore calling SUB02: " + callingFlds.cfH + " " + callingFlds.cfI + " " + callingFlds.cfJ + " " + callingFlds.cfK + " " + callingFlds.cfL + " " + callingFlds.cfM);

        // COBOL: MOVE 'SUB02' TO WS-SUB02.
        wsSub02 = padRight("SUB02", 5);

        // COBOL: CALL WS-SUB02 USING CF-H, CF-I, CF-J.
        // Simulação da chamada dinâmica
        if (wsSub02.trim().equals("SUB02")) {
            Sub02.call(callingFlds);
        } else {
            System.err.println("Erro: Subprograma dinâmico não encontrado: " + wsSub02.trim());
        }

        // COBOL: DISPLAY "After calling SUB02: ", CF-H, ...
        System.out.println("After calling SUB02: " + callingFlds.cfH + " " + callingFlds.cfI + " " + callingFlds.cfJ + " " + callingFlds.cfK + " " + callingFlds.cfL + " " + callingFlds.cfM);

        // COBOL: DISPLAY "After calling all programs: ".
        System.out.println("\nAfter calling all programs: ");
        // COBOL: DISPLAY "SUB01 Track: ", CF-A, ...
        System.out.println("SUB01 Track: " + callingFlds.cfA + " " + callingFlds.cfB + " " + callingFlds.cfC + " " + callingFlds.cfD + " " + callingFlds.cfE + " " + callingFlds.cfF + " " + callingFlds.cfG);
        // COBOL: DISPLAY "SUB02 Track: ", CF-H, ...
        System.out.println("SUB02 Track: " + callingFlds.cfH + " " + callingFlds.cfI + " " + callingFlds.cfJ + " " + callingFlds.cfK + " " + callingFlds.cfL + " " + callingFlds.cfM);

        // COBOL: GOBACK.
        // Fim da execução do método run()
    }
}