package com.converted.cobol.mainframe.zos.ecbap;

/**
 * Convertido de: SUB04
 * Esta classe representa um subprograma que modifica um parâmetro passado a ele.
 */
public class Sub04 {

    /**
     * Representa os dados da LINKAGE SECTION passados de um programa chamador.
     * Este é um contêiner mutável para os dados compartilhados entre programas.
     */
    public static class LinkageData {
        // COBOL: 01 LF-G PIC X(05).
        private String lfG;

        /**
         * Inicializa os dados de ligação com valores padrão COBOL (espaços).
         */
        public LinkageData() {
            this.lfG = " ".repeat(5);
        }

        public String getLfG() {
            return lfG;
        }

        /**
         * Define o valor de lfG, imitando a semântica MOVE do COBOL para PIC X.
         * O valor é truncado ou preenchido com espaços para um comprimento de 5.
         * @param value O valor da string a ser definida.
         */
        public void setLfG(String value) {
            if (value == null) {
                this.lfG = " ".repeat(5);
            } else if (value.length() > 5) {
                this.lfG = value.substring(0, 5);
            } else {
                // Alinha à esquerda e preenche com espaços
                this.lfG = String.format("%-5s", value);
            }
        }
    }

    /**
     * Construtor padrão.
     */
    public Sub04() {
        // Nenhuma inicialização necessária no construtor para este programa.
    }

    /**
     * O ponto de entrada principal para a lógica, simulando a PROCEDURE DIVISION.
     * Este método é chamado por um "programa chamador".
     *
     * COBOL: PROCEDURE DIVISION USING LF-G.
     *
     * @param linkageData A estrutura de dados passada do programa chamador.
     */
    public void procedureDivision(LinkageData linkageData) {
        // COBOL: ** Addressability to data from SUB01
        // COBOL: MOVE 'SUB4' TO LF-G.
        linkageData.setLfG("SUB4");

        // COBOL: GOBACK. *> Control returned to SUB01
        return;
    }

    /**
     * Um método de simulação para demonstrar um programa chamador (como SUB01)
     * executando este subprograma (SUB04).
     */
    public void run() {
        // Cria a estrutura de dados que seria passada pelo programa chamador.
        LinkageData sharedData = new LinkageData();

        // Define um valor inicial para demonstrar que ele é alterado.
        sharedData.setLfG("START");
        System.out.println("Valor de LF-G antes da chamada: '" + sharedData.getLfG() + "'");

        // Isto é o equivalente a: CALL 'SUB04' USING LF-G.
        procedureDivision(sharedData);

        // O programa chamador agora vê o valor modificado.
        System.out.println("Valor de LF-G após a chamada:  '" + sharedData.getLfG() + "'");
    }

    /**
     * Ponto de entrada para a execução do programa de teste.
     * @param args Argumentos da linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        new Sub04().run();
    }
}