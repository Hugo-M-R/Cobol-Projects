package com.converted.cobol.mainframe.zos.ecbap;

/**
 * Convertido de: SUB03
 * Este programa COBOL é um subprograma que modifica os parâmetros
 * passados a ele. A conversão para Java simula esse comportamento.
 */
public class Sub03 {

    /**
     * Helper class to simulate pass-by-reference for String parameters
     * from the LINKAGE SECTION. In COBOL, parameters are often passed by
     * reference, meaning the subroutine can modify the original data.
     * This class wraps a String to achieve a similar effect in Java.
     */
    public static class MutableString {
        public String value;

        public MutableString(String value) {
            this.value = value;
        }

        @Override
        public String toString() {
            return value;
        }
    }

    /**
     * Construtor da classe.
     */
    public Sub03() {
        // Nenhuma inicialização necessária para este programa.
    }

    /**
     * Método de execução que simula um programa chamador (como SUB01)
     * para demonstrar a funcionalidade do subprograma convertido.
     */
    public void run() {
        // Simulação das variáveis do programa chamador (SUB01)
        // LINKAGE SECTION.
        // 01 LF-D PIC X(05).
        MutableString lfD = new MutableString("INITD");
        // 01 LF-E PIC X(05).
        MutableString lfE = new MutableString("INITE");
        // 01 LF-F PIC X(05).
        MutableString lfF = new MutableString("INITF");

        System.out.println("Valores antes da chamada a procedureDivision:");
        System.out.printf("LF-D: '%s'%n", lfD.value);
        System.out.printf("LF-E: '%s'%n", lfE.value);
        System.out.printf("LF-F: '%s'%n", lfF.value);
        System.out.println("------------------------------------");

        // Chamada ao subprograma, passando as variáveis por "referência"
        procedureDivision(lfD, lfE, lfF);

        System.out.println("Valores após o retorno de procedureDivision:");
        System.out.printf("LF-D: '%s'%n", lfD.value);
        System.out.printf("LF-E: '%s'%n", lfE.value);
        System.out.printf("LF-F: '%s'%n", lfF.value);
    }

    /**
     * Corresponde à PROCEDURE DIVISION do programa COBOL SUB03.
     * Este método recebe os parâmetros definidos na LINKAGE SECTION.
     *
     * @param lfD Corresponde a 'LINKAGE SECTION. 01 LF-D PIC X(05).'
     * @param lfE Corresponde a 'LINKAGE SECTION. 01 LF-E PIC X(05).'
     * @param lfF Corresponde a 'LINKAGE SECTION. 01 LF-F PIC X(05).'
     */
    public void procedureDivision(MutableString lfD, MutableString lfE, MutableString lfF) {
        // ** Addressability to data from SUB01
        
        // MOVE 'SUB3' TO LF-D, LF-E, LF-F.
        // Em COBOL, mover um literal menor para um campo alfanumérico maior
        // resulta em preenchimento com espaços à direita. 'SUB3' em um
        // PIC X(05) se torna 'SUB3 '.
        String newValue = String.format("%-5s", "SUB3");
        lfD.value = newValue;
        lfE.value = newValue;
        lfF.value = newValue;

        // GOBACK. *> Control returned to SUB01
        // Em Java, o retorno do método finaliza a execução.
    }

    /**
     * Ponto de entrada da aplicação.
     * Cria uma instância da classe e executa o método run().
     */
    public static void main(String[] args) {
        new Sub03().run();
    }
}