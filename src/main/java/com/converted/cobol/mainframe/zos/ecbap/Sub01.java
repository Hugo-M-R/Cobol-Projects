package com.converted.cobol.mainframe.zos.ecbap;

import java.util.StringJoiner;

/**
 * Convertido de: SUB01
 * Este programa é um subprograma que é chamado por outro programa.
 * Ele demonstra chamadas estáticas e dinâmicas para outros subprogramas.
 */
public class Sub01 {

    // --- Estruturas de Dados (Data Division) ---

    /**
     * Representa a LINKAGE SECTION do COBOL.
     * Usado como um container mutável para simular a passagem de parâmetros BY REFERENCE.
     */
    public static class LinkageParms {
        // 01 LF-A PIC X(05).
        public String lfA;
        // 01 LF-B PIC X(05).
        public String lfB;
        // 01 LF-C PIC X(05).
        public String lfC;
        // 01 LF-D PIC X(05).
        public String lfD;
        // 01 LF-E PIC X(05).
        public String lfE;
        // 01 LF-F PIC X(05).
        public String lfF;
        // 01 LF-G PIC X(05).
        public String lfG;

        /**
         * Helper para exibir o estado dos parâmetros de ligação.
         */
        @Override
        public String toString() {
            return new StringJoiner(", ", "[", "]")
                    .add("lfA='" + lfA + "'")
                    .add("lfB='" + lfB + "'")
                    .add("lfC='" + lfC + "'")
                    .add("lfD='" + lfD + "'")
                    .add("lfE='" + lfE + "'")
                    .add("lfF='" + lfF + "'")
                    .add("lfG='" + lfG + "'")
                    .toString();
        }
    }

    /**
     * Representa o grupo CALLING-FLDS na WORKING-STORAGE SECTION.
     * Usado para passar parâmetros para SUB03.
     */
    private static class CallingFlds {
        // 05 CF-D PIC X(05).
        String cfD = space(5);
        // 05 CF-E PIC X(05).
        String cfE = space(5);
        // 05 CF-F PIC X(05).
        String cfF = space(5);
    }

    // --- Variáveis de Trabalho (Working-Storage Section) ---

    private final CallingFlds callingFlds = new CallingFlds();
    private String gProg = space(5);

    /**
     * Ponto de entrada principal da lógica do subprograma, equivalente à PROCEDURE DIVISION.
     * @param parms Os parâmetros da LINKAGE SECTION.
     */
    public void run(LinkageParms parms) {
        // MOVE 'SUB1' TO LF-A, LF-B, LF-C, LF-D, LF-E, LF-F, LF-G.
        parms.lfA = padRight("SUB1", 5);
        parms.lfB = padRight("SUB1", 5);
        parms.lfC = padRight("SUB1", 5);
        parms.lfD = padRight("SUB1", 5);
        parms.lfE = padRight("SUB1", 5);
        parms.lfF = padRight("SUB1", 5);
        parms.lfG = padRight("SUB1", 5);

        // DISPLAY "In SUB01:Before static call: " ...
        System.out.println("In SUB01:Before static call: " + parms);

        // CALL 'SUB03' USING CF-D, CF-E, CF-F.
        new Sub03().run(this.callingFlds);

        // DISPLAY "In SUB01:Before static call - Link fields: " ...
        System.out.println("In SUB01:Before static call - Link fields: " + parms);

        // DISPLAY "In SUB01: After static call WS fields: " ...
        System.out.println("In SUB01: After static call WS fields: " +
                this.callingFlds.cfD + " " + this.callingFlds.cfE + " " + this.callingFlds.cfF);

        // MOVE CF-D TO LF-D
        parms.lfD = this.callingFlds.cfD;
        // MOVE CF-E TO LF-E
        parms.lfE = this.callingFlds.cfE;
        // MOVE CF-F TO LF-F
        parms.lfF = this.callingFlds.cfF;

        // DISPLAY "In SUB01:After static call - After MOVE: " ...
        System.out.println("In SUB01:After static call - After MOVE: " + parms);

        // MOVE "SUB04" to G-PROG.
        this.gProg = padRight("SUB04", 5);

        // CALL G-PROG USING LF-G.
        callDynamic(this.gProg.trim(), parms);

        // DISPLAY "In SUB01:After dynamic call: " ...
        System.out.println("In SUB01:After dynamic call: " + parms);

        // GOBACK. *> Control returned to MAIN
    }

    /**
     * Simula a chamada dinâmica de um programa COBOL (CALL variable).
     * @param programName O nome do programa a ser chamado.
     * @param parms Os parâmetros a serem passados para o programa chamado.
     */
    private void callDynamic(String programName, LinkageParms parms) {
        switch (programName) {
            case "SUB04":
                new Sub04().run(parms);
                break;
            default:
                throw new IllegalArgumentException("Programa dinâmico desconhecido para chamar: " + programName);
        }
    }

    // --- Métodos Utilitários ---

    /**
     * Preenche uma string com espaços à direita até um comprimento específico.
     * Simula o comportamento de PIC X(n).
     * @param s A string de entrada.
     * @param n O comprimento desejado.
     * @return A string preenchida.
     */
    private static String padRight(String s, int n) {
        if (s == null) {
            return space(n);
        }
        return String.format("%-" + n + "s", s);
    }

    /**
     * Cria uma string de espaços de um determinado comprimento.
     * Simula a figurative constant SPACE do COBOL.
     * @param n O número de espaços.
     * @return Uma string contendo n espaços.
     */
    private static String space(int n) {
        return " ".repeat(Math.max(0, n));
    }

    // --- Stubs para Programas Chamados ---

    /**
     * Stub para o programa chamado estaticamente SUB03.
     * Em um projeto real, esta seria sua própria classe compilada.
     */
    static class Sub03 {
        public void run(CallingFlds parms) {
            System.out.println(">>> Entrou em SUB03 (chamada estática)");
            parms.cfD = padRight("SUB3", 5);
            parms.cfE = padRight("SUB3", 5);
            parms.cfF = padRight("SUB3", 5);
            System.out.println("<<< Saindo de SUB03");
        }
    }

    /**
     * Stub para o programa chamado dinamicamente SUB04.
     * Em um projeto real, esta seria sua própria classe compilada.
     */
    static class Sub04 {
        public void run(LinkageParms parms) {
            System.out.println(">>> Entrou em SUB04 (chamada dinâmica)");
            parms.lfG = padRight("SUB4", 5);
            System.out.println("<<< Saindo de SUB04");
        }
    }

    // --- Ponto de Entrada (Main) ---

    /**
     * Ponto de entrada para testar o subprograma Sub01 de forma isolada.
     * Simula um programa principal (MAINPGM) chamando Sub01.
     */
    public static void main(String[] args) {
        System.out.println("Simulando chamada para SUB01 a partir de um programa principal.");

        // Inicializa os parâmetros de ligação como o programa chamador faria
        LinkageParms parms = new LinkageParms();
        parms.lfA = padRight("MAIN", 5);
        parms.lfB = padRight("MAIN", 5);
        parms.lfC = padRight("MAIN", 5);
        parms.lfD = padRight("MAIN", 5);
        parms.lfE = padRight("MAIN", 5);
        parms.lfF = padRight("MAIN", 5);
        parms.lfG = padRight("MAIN", 5);

        System.out.println("Estado inicial dos LinkageParms: " + parms);
        System.out.println("----------------------------------------");

        // Cria uma instância do subprograma e o executa
        Sub01 sub01 = new Sub01();
        sub01.run(parms);

        System.out.println("----------------------------------------");
        System.out.println("Retornou ao programa principal.");
        System.out.println("Estado final dos LinkageParms: " + parms);
    }
}