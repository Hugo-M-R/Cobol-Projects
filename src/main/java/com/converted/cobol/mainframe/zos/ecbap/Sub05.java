package com.converted.cobol.mainframe.zos.ecbap;

import java.io.IOException;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.Arrays;

/**
 * Convertido de: SUB05
 */
public class Sub05 {

    /**
     * Classe interna para simular um campo COBOL PIC X de tamanho fixo na LINKAGE SECTION.
     * Isso permite a simulação da passagem de parâmetros por referência, onde o método
     * chamado (subprograma) pode modificar o valor no chamador.
     */
    static class LinkageField {
        private final char[] buffer;

        public LinkageField(int length) {
            this.buffer = new char[length];
            Arrays.fill(this.buffer, ' '); // Campos PIC X são inicializados com espaços
        }

        public String get() {
            return new String(this.buffer);
        }

        public void set(String value) {
            // Limpa o buffer com espaços antes de definir o novo valor
            Arrays.fill(this.buffer, ' ');
            // Determina o número de caracteres a serem copiados (trunca se for maior)
            int lengthToCopy = Math.min(value.length(), this.buffer.length);
            // Copia os caracteres da string de origem para o buffer (alinhado à esquerda)
            value.getChars(0, lengthToCopy, this.buffer, 0);
        }

        @Override
        public String toString() {
            return get();
        }
    }

    /**
     * Método principal que executa a lógica do programa.
     * Para um subprograma como este, o método 'run' atua como um programa
     * chamador (test harness) para demonstrar a funcionalidade.
     */
    public void run() {
        // Simulação da definição de variáveis no programa chamador
        // COBOL: 01 LF-K PIC X(05).
        LinkageField lfK = new LinkageField(5);
        // COBOL: 01 LF-L PIC X(05).
        LinkageField lfL = new LinkageField(5);
        // COBOL: 01 LF-M PIC X(05).
        LinkageField lfM = new LinkageField(5);

        System.out.println("Simulando chamada para SUB05...");
        System.out.println("Valores antes da chamada: LF-K='" + lfK + "', LF-L='" + lfL + "', LF-M='" + lfM + "'");

        // Simulação da chamada ao subprograma
        // COBOL: CALL 'SUB05' USING LF-K, LF-L, LF-M.
        procedureDivision(lfK, lfL, lfM);

        System.out.println("Retornou de SUB05.");
        System.out.println("Valores após a chamada:  LF-K='" + lfK + "', LF-L='" + lfL + "', LF-M='" + lfM + "'");
    }

    /**
     * Este método contém a lógica convertida da PROCEDURE DIVISION do programa SUB05.
     * @param lfK Equivalente a 'LINKAGE SECTION. 01 LF-K PIC X(05).'
     * @param lfL Equivalente a 'LINKAGE SECTION. 01 LF-L PIC X(05).'
     * @param lfM Equivalente a 'LINKAGE SECTION. 01 LF-M PIC X(05).'
     */
    private void procedureDivision(LinkageField lfK, LinkageField lfL, LinkageField lfM) {
        // COBOL: PROCEDURE DIVISION USING LF-K, LF-L, LF-M.

        // COBOL: MOVE 'SUB5' TO LF-K, LF-L, LF-M.
        lfK.set("SUB5");
        lfL.set("SUB5");
        lfM.set("SUB5");

        // COBOL: DISPLAY "In SUB05:After MOVE - Link fields: ", LF-K, LF-L, LF-M.
        // O DISPLAY do COBOL concatena os itens exibidos sem espaços intermediários.
        System.out.println("In SUB05:After MOVE - Link fields: " + lfK.get() + lfL.get() + lfM.get());

        // COBOL: GOBACK.
        // O fim do método em Java retorna o controle para o método chamador.
    }

    /**
     * Ponto de entrada da aplicação Java.
     * @param args Argumentos da linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        new Sub05().run();
    }
}