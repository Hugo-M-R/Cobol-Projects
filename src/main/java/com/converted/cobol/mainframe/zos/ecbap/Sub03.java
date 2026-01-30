package com.converted.cobol.mainframe.zos.ecbap;

import java.io.IOException;

/**
 * Convertido de: SUB03
 * Este programa é um subprograma que modifica os parâmetros recebidos.
 */
public class Sub03 {

    /**
     * Classe interna para representar a LINKAGE SECTION, contendo os dados
     * passados do programa chamador (ex: SUB01).
     * Usamos StringBuilder para simular a mutabilidade dos parâmetros COBOL.
     */
    public static class LinkageSection {
        // 01 LF-D PIC X(05).
        public StringBuilder lfD;
        // 01 LF-E PIC X(05).
        public StringBuilder lfE;
        // 01 LF-F PIC X(05).
        public StringBuilder lfF;

        public LinkageSection(String d, String e, String f) {
            this.lfD = new StringBuilder(padRight(d, 5));
            this.lfE = new StringBuilder(padRight(e, 5));
            this.lfF = new StringBuilder(padRight(f, 5));
        }

        @Override
        public String toString() {
            return "LinkageSection{" +
                   "lfD='" + lfD + '\'' +
                   ", lfE='" + lfE + '\'' +
                   ", lfF='" + lfF + '\'' +
                   '}';
        }
    }

    /**
     * O método run atua como um programa chamador (driver) para demonstrar
     * a funcionalidade do subprograma convertido.
     */
    public void run() {
        // Simula os dados no programa chamador (ex: SUB01) antes da chamada.
        LinkageSection params = new LinkageSection("INITD", "INITE", "INITF");

        System.out.println("Valores antes da chamada ao subprograma: " + params);

        // Simula a instrução: CALL 'SUB03' USING LF-D, LF-E, LF-F.
        procedureDivision(params);

        System.out.println("Valores após a chamada ao subprograma:  " + params);
    }

    /**
     * Este método representa a PROCEDURE DIVISION do programa COBOL SUB03.
     * @param linkage Contém as referências aos dados da Linkage Section.
     */
    private void procedureDivision(LinkageSection linkage) {
        // COBOL: ** Addressability to data from SUB01
        // COBOL: MOVE 'SUB3' TO LF-D, LF-E, LF-F.
        String valueToMove = padRight("SUB3", 5);

        linkage.lfD.setLength(0);
        linkage.lfD.append(valueToMove);

        linkage.lfE.setLength(0);
        linkage.lfE.append(valueToMove);

        linkage.lfF.setLength(0);
        linkage.lfF.append(valueToMove);

        // COBOL: GOBACK. *> Control returned to SUB01
        // O retorno do método Java equivale ao GOBACK.
    }

    /**
     * Preenche uma string com espaços à direita até atingir um comprimento específico.
     * Simula o comportamento do MOVE do COBOL para campos alfanuméricos.
     * @param s A string de entrada.
     * @param n O comprimento desejado.
     * @return A string formatada.
     */
    private static String padRight(String s, int n) {
        if (s.length() >= n) {
            return s.substring(0, n);
        }
        return String.format("%-" + n + "s", s);
    }

    /**
     * Ponto de entrada para a execução.
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        try {
            new Sub03().run();
        } catch (Exception e) {
            System.err.println("Ocorreu um erro durante a execução: " + e.getMessage());
            e.printStackTrace();
        }
    }
}