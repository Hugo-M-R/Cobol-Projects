package com.converted.cobol.mainframe.zos.ecbap;

import java.util.Arrays;

/**
 * Convertido de: SUB05
 */
public class Sub05 {

    // Classes internas para estruturas de dados
    /**
     * Simula um campo alfanumérico COBOL (PIC X) que pode ser passado
     * por referência, permitindo que o método chamado modifique seu valor.
     * Corresponde aos itens da LINKAGE SECTION.
     */
    public static class LinkageField {
        private final char[] buffer;

        /**
         * Cria um campo com um comprimento fixo, inicializado com espaços.
         * @param length O comprimento do campo.
         */
        public LinkageField(int length) {
            this.buffer = new char[length];
            Arrays.fill(this.buffer, ' ');
        }

        /**
         * Cria um campo com um comprimento e valor inicial.
         * @param initialValue O valor inicial.
         * @param length O comprimento do campo.
         */
        public LinkageField(String initialValue, int length) {
            this(length);
            set(initialValue);
        }

        /**
         * Define o valor do campo, simulando a semântica do MOVE do COBOL.
         * O valor é truncado ou preenchido com espaços à direita para
         * corresponder ao comprimento fixo do campo.
         * @param value O novo valor a ser atribuído.
         */
        public void set(String value) {
            // Limpa o buffer com espaços primeiro
            Arrays.fill(this.buffer, ' ');
            // Copia os caracteres do novo valor, limitado pelo comprimento do buffer
            int lenToCopy = Math.min(value.length(), this.buffer.length);
            System.arraycopy(value.toCharArray(), 0, this.buffer, 0, lenToCopy);
        }

        @Override
        public String toString() {
            return new String(this.buffer);
        }
    }

    // Construtor
    public Sub05() {
        // O construtor é vazio pois o programa COBOL não tem estado inicial na WORKING-STORAGE.
    }

    /**
     * Este método representa a PROCEDURE DIVISION do programa COBOL.
     * Ele aceita parâmetros que correspondem à LINKAGE SECTION.
     *
     * @param lfK Corresponde a '01 LF-K PIC X(05).'
     * @param lfL Corresponde a '01 LF-L PIC X(05).'
     * @param lfM Corresponde a '01 LF-M PIC X(05).'
     */
    public void run(LinkageField lfK, LinkageField lfL, LinkageField lfM) {
        // COBOL: MOVE 'SUB5' TO LF-K, LF-L, LF-M.
        lfK.set("SUB5");
        lfL.set("SUB5");
        lfM.set("SUB5");

        // COBOL: DISPLAY "In SUB05:After MOVE - Link fields: ", LF-K, LF-L, LF-M.
        // Adicionamos colchetes para visualizar claramente os espaços em branco.
        System.out.println("In SUB05:After MOVE - Link fields: " +
                           "[" + lfK + "]" +
                           "[" + lfL + "]" +
                           "[" + lfM + "]");

        // COBOL: GOBACK.
        // Em Java, o retorno do método finaliza a execução do "subprograma".
    }

    /**
     * Ponto de entrada.
     * Este método simula um programa COBOL chamador que invoca SUB05
     * para demonstrar a funcionalidade.
     */
    public static void main(String[] args) {
        // Simula a declaração de variáveis no programa chamador que serão passadas para SUB05.
        LinkageField callerFieldK = new LinkageField("INITK", 5);
        LinkageField callerFieldL = new LinkageField("INITL", 5);
        LinkageField callerFieldM = new LinkageField("INITM", 5);

        System.out.println("Valores antes da chamada a Sub05:");
        System.out.println("callerFieldK: [" + callerFieldK + "]");
        System.out.println("callerFieldL: [" + callerFieldL + "]");
        System.out.println("callerFieldM: [" + callerFieldM + "]");
        System.out.println("----------------------------------------");

        // Cria uma instância do subprograma e o executa.
        // COBOL: CALL 'SUB05' USING callerFieldK, callerFieldL, callerFieldM.
        Sub05 sub05 = new Sub05();
        sub05.run(callerFieldK, callerFieldL, callerFieldM);

        System.out.println("----------------------------------------");
        System.out.println("Valores após a chamada a Sub05 (modificados pelo subprograma):");
        System.out.println("callerFieldK: [" + callerFieldK + "]");
        System.out.println("callerFieldL: [" + callerFieldL + "]");
        System.out.println("callerFieldM: [" + callerFieldM + "]");
    }
}