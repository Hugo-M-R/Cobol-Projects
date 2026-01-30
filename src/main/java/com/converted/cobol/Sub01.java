package com.converted.cobol;

import java.util.Objects;

/**
 * Convertido de: SUB01
 * Este programa demonstra a conversão de chamadas de subprogramas estáticas e dinâmicas.
 */
public class Sub01 {

    // --- Estruturas de Dados (Data Division) ---

    /**
     * Representa a LINKAGE SECTION.
     * Usado como uma classe mutável para simular a passagem por referência do COBOL.
     */
    public static class LinkageFields {
        String lfA = padRight("", 5);
        String lfB = padRight("", 5);
        String lfC = padRight("", 5);
        String lfD = padRight("", 5);
        String lfE = padRight("", 5);
        String lfF = padRight("", 5);
        String lfG = padRight("", 5);

        @Override
        public String toString() {
            return String.join(", ", lfA, lfB, lfC, lfD, lfE, lfF, lfG);
        }
    }

    /**
     * Representa o grupo CALLING-FLDS da WORKING-STORAGE SECTION.
     */
    private static class CallingFlds {
        String cfD = padRight("", 5);
        String cfE = padRight("", 5);
        String cfF = padRight("", 5);

        @Override
        public String toString() {
            return String.join(" ", cfD, cfE, cfF);
        }
    }

    // --- Placeholder para subprogramas chamados ---

    /**
     * Simula o subprograma estático SUB03.
     */
    private static class Sub03 {
        public static void call(CallingFlds cf) {
            // Simula a lógica de SUB03, que modifica os campos passados
            cf.cfD = padRight("SUB3D", 5);
            cf.cfE = padRight("SUB3E", 5);
            cf.cfF = padRight("SUB3F", 5);
        }
    }

    /**
     * Simula o subprograma dinâmico SUB04.
     */
    private static class Sub04 {
        public static void call(LinkageFields lf) {
            // Simula a lógica de SUB04, que modifica o campo passado
            lf.lfG = padRight("SUB4G", 5);
        }
    }

    // --- Variáveis da Working-Storage Section ---

    private final CallingFlds callingFlds;
    private String gProg;

    // --- Construtor ---

    public Sub01() {
        // Inicializa as variáveis da Working-Storage
        this.callingFlds = new CallingFlds();
        this.gProg = padRight("", 5);
    }

    /**
     * Método principal que executa a lógica da PROCEDURE DIVISION.
     * @param lf Objeto contendo os campos da Linkage Section.
     */
    public void run(LinkageFields lf) {
        // PROCEDURE DIVISION USING LF-A, LF-B, LF-C, LF-D, LF-E, LF-F, LF-G.

        // MOVE 'SUB1' TO LF-A, LF-B, LF-C, LF-D, LF-E, LF-F, LF-G.
        lf.lfA = padRight("SUB1", 5);
        lf.lfB = padRight("SUB1", 5);
        lf.lfC = padRight("SUB1", 5);
        lf.lfD = padRight("SUB1", 5);
        lf.lfE = padRight("SUB1", 5);
        lf.lfF = padRight("SUB1", 5);
        lf.lfG = padRight("SUB1", 5);

        // DISPLAY "In SUB01:Before static call: " LF-A, LF-B, LF-C, LF-D, LF-E, LF-F, LF-G.
        System.out.println("In SUB01:Before static call: " + lf);

        // CALL 'SUB03' USING CF-D, CF-E, CF-F.
        Sub03.call(this.callingFlds);

        // DISPLAY "In SUB01:Before static call - Link fields: " LF-A, LF-B, LF-C, LF-D, LF-E, LF-F, LF-G.
        System.out.println("In SUB01:Before static call - Link fields: " + lf);

        // DISPLAY "In SUB01: After static call WS fields: " CF-D, " ", CF-E, " ", CF-F.
        System.out.println("In SUB01: After static call WS fields: " + this.callingFlds);

        // MOVE CF-D TO LF-D
        lf.lfD = this.callingFlds.cfD;
        // MOVE CF-E TO LF-E
        lf.lfE = this.callingFlds.cfE;
        // MOVE CF-F TO LF-F
        lf.lfF = this.callingFlds.cfF;

        // DISPLAY "In SUB01:After static call - After MOVE: " LF-A, LF-B, LF-C, LF-D, LF-E, LF-F, LF-G.
        System.out.println("In SUB01:After static call - After MOVE: " + lf);

        // MOVE "SUB04" to G-PROG.
        this.gProg = padRight("SUB04", 5);

        // CALL G-PROG USING LF-G.
        dynamicCall(this.gProg.trim(), lf);

        // DISPLAY "In SUB01:After dynamic call: " LF-A, LF-B, LF-C, LF-D, LF-E, LF-F, LF-G.
        System.out.println("In SUB01:After dynamic call: " + lf);

        // GOBACK. *> Control returned to MAIN
    }

    /**
     * Simula a chamada dinâmica de um subprograma COBOL.
     * @param programName O nome do programa a ser chamado.
     * @param lf Os parâmetros da Linkage Section.
     */
    private void dynamicCall(String programName, LinkageFields lf) {
        switch (programName) {
            case "SUB04":
                Sub04.call(lf);
                break;
            default:
                // Em um sistema real, isso poderia lançar uma exceção ou logar um erro.
                System.err.println("ERRO: Programa dinâmico não encontrado: " + programName);
                break;
        }
    }

    /**
     * Utilitário para simular PIC X(n) - preenche com espaços à direita ou trunca.
     * @param s A string de entrada.
     * @param n O tamanho fixo desejado.
     * @return A string formatada.
     */
    private static String padRight(String s, int n) {
        s = Objects.toString(s, ""); // Garante que não seja nulo
        if (s.length() > n) {
            return s.substring(0, n);
        }
        return String.format("%-" + n + "s", s);
    }

    /**
     * Ponto de entrada para a execução do programa.
     * Simula um programa principal (MAINPGM) chamando SUB01.
     */
    public static void main(String[] args) {
        // Cria uma instância do programa convertido
        Sub01 sub01 = new Sub01();

        // Prepara os dados da Linkage Section, como se fossem passados pelo MAINPGM
        LinkageFields linkageData = new LinkageFields();
        linkageData.lfA = padRight("MAIN", 5);
        linkageData.lfB = padRight("MAIN", 5);
        linkageData.lfC = padRight("MAIN", 5);
        linkageData.lfD = padRight("MAIN", 5);
        linkageData.lfE = padRight("MAIN", 5);
        linkageData.lfF = padRight("MAIN", 5);
        linkageData.lfG = padRight("MAIN", 5);

        System.out.println("--- Chamando SUB01 a partir do Main (simulado) ---");
        System.out.println("Valores iniciais passados para SUB01: " + linkageData);
        System.out.println("-------------------------------------------------");

        // Executa a lógica principal do programa
        sub01.run(linkageData);

        System.out.println("-------------------------------------------------");
        System.out.println("--- Retornou para o Main (simulado) ---");
        System.out.println("Valores finais após a execução de SUB01: " + linkageData);
    }
}