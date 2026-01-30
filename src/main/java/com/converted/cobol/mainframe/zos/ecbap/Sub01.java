package com.converted.cobol.mainframe.zos.ecbap;

import java.util.Objects;

/**
 * Convertido de: SUB01
 * <p>
 * Este programa é um subprograma que recebe parâmetros, realiza chamadas
 * estáticas e dinâmicas para outros subprogramas e modifica os parâmetros.
 */
public class Sub01 {

    // WORKING-STORAGE SECTION
    private final CallingFlds callingFlds;

    /**
     * Representa a LINKAGE SECTION, contendo os parâmetros passados para o programa.
     * Esta é uma classe mutável para simular a passagem por referência do COBOL.
     */
    public static class LinkageFields {
        public String lfA;
        public String lfB;
        public String lfC;
        public String lfD;
        public String lfE;
        public String lfF;
        public String lfG;

        public LinkageFields() {
            this.lfA = " ".repeat(5);
            this.lfB = " ".repeat(5);
            this.lfC = " ".repeat(5);
            this.lfD = " ".repeat(5);
            this.lfE = " ".repeat(5);
            this.lfF = " ".repeat(5);
            this.lfG = " ".repeat(5);
        }

        @Override
        public String toString() {
            return String.join(", ", lfA, lfB, lfC, lfD, lfE, lfF, lfG);
        }
    }

    /**
     * Representa a estrutura de dados CALLING-FLDS na WORKING-STORAGE SECTION.
     */
    private static class CallingFlds {
        // 05 CF-D PIC X(05).
        public String cfD;
        // 05 CF-E PIC X(05).
        public String cfE;
        // 05 CF-F PIC X(05).
        public String cfF;
        // 05 G-PROG PIC X(05).
        public String gProg;

        public CallingFlds() {
            this.cfD = " ".repeat(5);
            this.cfE = " ".repeat(5);
            this.cfF = " ".repeat(5);
            this.gProg = " ".repeat(5);
        }
    }

    /**
     * Construtor da classe Sub01.
     * Inicializa as variáveis da Working-Storage.
     */
    public Sub01() {
        this.callingFlds = new CallingFlds();
    }

    /**
     * Ponto de entrada principal que simula a execução do programa COBOL.
     * Este método atua como o programa chamador (MAINPGM).
     */
    public void run() {
        // Simula a preparação dos parâmetros pelo programa chamador (MAINPGM)
        LinkageFields linkageParams = new LinkageFields();
        linkageParams.lfA = padRight("MAIN_A", 5);
        linkageParams.lfB = padRight("MAIN_B", 5);
        linkageParams.lfC = padRight("MAIN_C", 5);
        linkageParams.lfD = padRight("MAIN_D", 5);
        linkageParams.lfE = padRight("MAIN_E", 5);
        linkageParams.lfF = padRight("MAIN_F", 5);
        linkageParams.lfG = padRight("MAIN_G", 5);

        System.out.println("Caller: Before calling SUB01: " + linkageParams);
        System.out.println("--------------------------------------------------");

        // Chama a lógica principal do subprograma
        procedureDivision(linkageParams);

        System.out.println("--------------------------------------------------");
        System.out.println("Caller: After SUB01 returned (GOBACK): " + linkageParams);
    }

    /**
     * Equivalente à PROCEDURE DIVISION do programa COBOL.
     * @param lf Os parâmetros da Linkage Section.
     */
    public void procedureDivision(LinkageFields lf) {
        // COBOL: PROCEDURE DIVISION USING LF-A, LF-B, LF-C, LF-D, LF-E, LF-F, LF-G.

        // COBOL: MOVE 'SUB1' TO LF-A, LF-B, LF-C, LF-D, LF-E, LF-F, LF-G.
        String sub1Value = padRight("SUB1", 5);
        lf.lfA = sub1Value;
        lf.lfB = sub1Value;
        lf.lfC = sub1Value;
        lf.lfD = sub1Value;
        lf.lfE = sub1Value;
        lf.lfF = sub1Value;
        lf.lfG = sub1Value;

        // COBOL: DISPLAY "In SUB01:Before static call: " LF-A, LF-B, LF-C, LF-D, LF-E, LF-F, LF-G.
        System.out.println("In SUB01:Before static call: " + lf);

        // COBOL: CALL 'SUB03' USING CF-D, CF-E, CF-F.
        Sub03.execute(this.callingFlds);

        // COBOL: DISPLAY "In SUB01:Before static call - Link fields: " LF-A, LF-B, LF-C, LF-D, LF-E, LF-F, LF-G.
        System.out.println("In SUB01:After static call - Link fields: " + lf);

        // COBOL: DISPLAY "In SUB01: After static call WS fields: " CF-D, " ", CF-E, " ", CF-F.
        System.out.println("In SUB01: After static call WS fields: " +
                callingFlds.cfD + " " + callingFlds.cfE + " " + callingFlds.cfF);

        // COBOL: MOVE CF-D TO LF-D
        lf.lfD = callingFlds.cfD;
        // COBOL: MOVE CF-E TO LF-E
        lf.lfE = callingFlds.cfE;
        // COBOL: MOVE CF-F TO LF-F
        lf.lfF = callingFlds.cfF;

        // COBOL: DISPLAY "In SUB01:After static call - After MOVE: " LF-A, LF-B, LF-C, LF-D, LF-E, LF-F, LF-G.
        System.out.println("In SUB01:After static call - After MOVE: " + lf);

        // COBOL: MOVE "SUB04" to G-PROG.
        callingFlds.gProg = padRight("SUB04", 5);

        // COBOL: CALL G-PROG USING LF-G.
        // Simulação da chamada dinâmica
        String programToCall = callingFlds.gProg.trim();
        if (Objects.equals(programToCall, "SUB04")) {
            Sub04.execute(lf);
        } else {
            System.err.println("Dynamic call to unknown program: " + programToCall);
        }

        // COBOL: DISPLAY "In SUB01:After dynamic call: " LF-A, LF-B, LF-C, LF-D, LF-E, LF-F, LF-G.
        System.out.println("In SUB01:After dynamic call: " + lf);

        // COBOL: GOBACK. *> Control returned to MAIN
        // O retorno do método Java é equivalente ao GOBACK.
    }

    /**
     * Ponto de entrada da aplicação Java.
     * @param args Argumentos da linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        new Sub01().run();
    }

    /**
     * Utilitário para simular o comportamento do PIC X(n) do COBOL,
     * preenchendo com espaços à direita se a string for menor que o tamanho.
     * @param s A string de entrada.
     * @param n O tamanho final desejado.
     * @return A string formatada.
     */
    private static String padRight(String s, int n) {
        if (s == null) {
            return " ".repeat(n);
        }
        if (s.length() >= n) {
            return s.substring(0, n);
        }
        return s + " ".repeat(n - s.length());
    }
}

/**
 * Classe de simulação (placeholder) para o programa COBOL 'SUB03'.
 * Esta classe é chamada estaticamente por Sub01.
 */
class Sub03 {
    public static void execute(Sub01.CallingFlds cf) {
        System.out.println(">>> In placeholder SUB03");
        // Simula a modificação dos campos passados por referência
        cf.cfD = "SUB3D";
        cf.cfE = "SUB3E";
        cf.cfF = "SUB3F";
        System.out.println(">>> Exiting placeholder SUB03");
    }
}

/**
 * Classe de simulação (placeholder) para o programa COBOL 'SUB04'.
 * Esta classe é chamada dinamicamente por Sub01.
 */
class Sub04 {
    public static void execute(Sub01.LinkageFields lf) {
        System.out.println(">>> In placeholder SUB04");
        // Simula a modificação do campo LF-G passado por referência
        lf.lfG = "SUB4G";
        System.out.println(">>> Exiting placeholder SUB04");
    }
}