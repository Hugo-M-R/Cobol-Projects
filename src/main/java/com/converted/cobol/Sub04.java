package com.converted.cobol;

/**
 * Convertido de: SUB04
 * Este programa atua como um subprograma que modifica um valor
 * passado a ele na LINKAGE SECTION.
 */
public class Sub04 {

    /**
     * Classe interna para representar a LINKAGE SECTION.
     * Objetos desta classe são passados por referência, simulando o
     * comportamento do USING na PROCEDURE DIVISION.
     */
    public static class LinkageData {
        // 01  LF-G     PIC X(05).
        public String lfG;
    }

    /**
     * Ponto de entrada principal para a lógica do programa COBOL.
     * Este método simula um programa principal (ex: SUB01) chamando este subprograma.
     */
    public void run() {
        // Simula o programa chamador (SUB01)
        System.out.println("Simulando chamada de SUB04 por um programa principal...");

        // 1. O programa chamador prepara os dados a serem passados.
        LinkageData linkage = new LinkageData();
        linkage.lfG = "INIT "; // Valor inicial com 5 caracteres
        System.out.println("Valor de LF-G antes da chamada: '" + linkage.lfG + "'");

        // 2. O programa chamador chama SUB04, passando os dados.
        procedureDivision(linkage);

        // 3. O controle retorna e o programa chamador verifica os dados modificados.
        System.out.println("Valor de LF-G após a chamada: '" + linkage.lfG + "'");
        System.out.println("Simulação concluída.");
    }

    /**
     * Corresponde à PROCEDURE DIVISION do programa COBOL.
     * Este método contém a lógica de negócio principal do subprograma.
     *
     * @param linkage Contém os dados da LINKAGE SECTION (LF-G).
     */
    public void procedureDivision(LinkageData linkage) {
        // PROCEDURE DIVISION USING LF-G.

        // ** Addressability to data from SUB01
        // MOVE 'SUB4 ' TO LF-G.
        // O literal 'SUB4 ' tem 5 caracteres, correspondendo a PIC X(05).
        linkage.lfG = "SUB4 ";

        // GOBACK. *> Control returned to SUB01
        // O retorno do método Java é equivalente ao GOBACK.
    }

    /**
     * Ponto de entrada da aplicação Java.
     * Cria uma instância da classe e executa a lógica principal.
     *
     * @param args Argumentos da linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        new Sub04().run();
    }
}