package com.converted.cobol;

import java.util.Objects;

/**
 * Convertido de: SUB03
 * Este programa é um subprograma que modifica os parâmetros passados a ele.
 * A classe LinkageField é usada para simular a passagem de parâmetros por referência do COBOL.
 */
public class Sub03 {

    /**
     * Classe interna para simular um campo da LINKAGE SECTION.
     * Permite a modificação do valor, simulando a passagem por referência do COBOL.
     */
    static class LinkageField {
        private String value;
        private final int length;

        /**
         * Construtor para um campo da Linkage Section.
         * @param length O tamanho do campo (PIC X(n)).
         * @param initialValue O valor inicial do campo.
         */
        public LinkageField(int length, String initialValue) {
            this.length = length;
            this.setValue(initialValue);
        }

        public String getValue() {
            return value;
        }

        /**
         * Define o valor do campo, aplicando truncamento ou preenchimento com espaços
         * para emular o comportamento do COBOL (MOVE).
         * @param newValue O novo valor a ser atribuído.
         */
        public void setValue(String newValue) {
            String valueToSet = Objects.toString(newValue, "");
            if (valueToSet.length() > length) {
                this.value = valueToSet.substring(0, length);
            } else {
                this.value = String.format("%-" + length + "s", valueToSet);
            }
        }

        @Override
        public String toString() {
            return getValue();
        }
    }

    /**
     * Método principal que executa a lógica do programa COBOL.
     * Simula o ambiente de um programa chamador (ex: SUB01) que invoca este subprograma.
     */
    public void run() {
        // Simulação da chamada a partir de um programa principal (ex: SUB01)
        System.out.println("Simulando chamada para SUB03...");

        // *> LINKAGE SECTION.
        // *> 01  LF-D     PIC X(05).  *> passed from SUB01
        // *> 01  LF-E     PIC X(05).  *> passed from SUB01
        // *> 01  LF-F     PIC X(05).  *> passed from SUB01
        LinkageField lfD = new LinkageField(5, "INITD");
        LinkageField lfE = new LinkageField(5, "INITE");
        LinkageField lfF = new LinkageField(5, "INITF");

        System.out.println("Valores ANTES da chamada:");
        System.out.println("LF-D: [" + lfD.getValue() + "]");
        System.out.println("LF-E: [" + lfE.getValue() + "]");
        System.out.println("LF-F: [" + lfF.getValue() + "]");
        System.out.println("---------------------------------");

        // Executa a lógica do subprograma
        execute(lfD, lfE, lfF);

        System.out.println("Valores DEPOIS da chamada (retorno para o programa principal):");
        System.out.println("LF-D: [" + lfD.getValue() + "]");
        System.out.println("LF-E: [" + lfE.getValue() + "]");
        System.out.println("LF-F: [" + lfF.getValue() + "]");
    }

    /**
     * Este método contém a lógica da PROCEDURE DIVISION do programa COBOL SUB03.
     * @param lfD Representa o parâmetro LF-D da LINKAGE SECTION.
     * @param lfE Representa o parâmetro LF-E da LINKAGE SECTION.
     * @param lfF Representa o parâmetro LF-F da LINKAGE SECTION.
     */
    // PROCEDURE DIVISION USING LF-D, LF-E, LF-F.
    public void execute(LinkageField lfD, LinkageField lfE, LinkageField lfF) {
        // ** Addressability to data from SUB01
        //    MOVE 'SUB3' TO LF-D, LF-E, LF-F.
        lfD.setValue("SUB3");
        lfE.setValue("SUB3");
        lfF.setValue("SUB3");

        //    GOBACK. *> Control returned to SUB01
        // Em Java, o retorno do método devolve o controle ao chamador.
    }

    /**
     * Ponto de entrada para a execução do programa.
     * @param args Argumentos da linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        new Sub03().run();
    }
}