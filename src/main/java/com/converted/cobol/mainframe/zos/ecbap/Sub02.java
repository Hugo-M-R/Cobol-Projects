package com.converted.cobol.mainframe.zos.ecbap;

/**
 * Convertido de: SUB02
 * Este programa Java simula o comportamento do subprograma COBOL SUB02.
 * Ele demonstra o manuseio de variáveis de trabalho (Working-Storage),
 * parâmetros de ligação (Linkage Section) e uma chamada de programa dinâmica.
 */
public class Sub02 {

    // --- WORKING-STORAGE SECTION ---

    /**
     * Representa a estrutura de dados 01 CALLING-FLDS.
     * Usada para passar parâmetros para o programa chamado dinamicamente.
     * É uma classe para permitir a mutabilidade (passagem por referência).
     */
    static class CallingFlds {
        // 05 CF-K PIC X(05).
        String cfK = " ".repeat(5);
        // 05 CF-L PIC X(05).
        String cfL = " ".repeat(5);
        // 05 CF-M PIC X(05).
        String cfM = " ".repeat(5);
    }

    private final CallingFlds callingFlds = new CallingFlds();

    // 05 G-PROG PIC X(05).
    private String gProg = " ".repeat(5);


    // --- LINKAGE SECTION ---

    /**
     * Representa os parâmetros recebidos pelo subprograma (Linkage Section).
     * É uma classe para simular a passagem por referência do COBOL,
     * permitindo que o método chamado modifique os valores originais.
     */
    static class LinkageFlds {
        // 01 LF-H PIC X(05).
        String lfH;
        // 01 LF-I PIC X(05).
        String lfI;
        // 01 LF-J PIC X(05).
        String lfJ;

        public LinkageFlds(String lfH, String lfI, String lfJ) {
            this.lfH = lfH;
            this.lfI = lfI;
            this.lfJ = lfJ;
        }
    }

    /**
     * Método principal que encapsula a lógica da PROCEDURE DIVISION.
     * @param linkageFlds Os parâmetros passados para este subprograma.
     */
    public void run(LinkageFlds linkageFlds) {
        // PROCEDURE DIVISION USING LF-H, LF-I, LF-J.

        // MOVE 'SUB2' TO CF-K, CF-L, CF-M.
        this.callingFlds.cfK = padRight("SUB2", 5);
        this.callingFlds.cfL = padRight("SUB2", 5);
        this.callingFlds.cfM = padRight("SUB2", 5);

        // DISPLAY "In SUB02:Before Dynamic call - WS fields: ", CF-K, CF-L, CF-M.
        System.out.println("In SUB02:Before Dynamic call - WS fields: " +
            this.callingFlds.cfK + this.callingFlds.cfL + this.callingFlds.cfM);

        // DISPLAY "In SUB02:Before Dynamic call - Link fields: ", LF-H, LF-I, LF-J.
        System.out.println("In SUB02:Before Dynamic call - Link fields: " +
            linkageFlds.lfH + linkageFlds.lfI + linkageFlds.lfJ);

        // MOVE 'SUB2' TO LF-H, LF-I, LF-J.
        linkageFlds.lfH = padRight("SUB2", 5);
        linkageFlds.lfI = padRight("SUB2", 5);
        linkageFlds.lfJ = padRight("SUB2", 5);

        // DISPLAY "In SUB02:After MOVE - Link fields: ", LF-H, LF-I, LF-J.
        System.out.println("In SUB02:After MOVE - Link fields: " +
            linkageFlds.lfH + linkageFlds.lfI + linkageFlds.lfJ);

        // MOVE 'SUB05' TO G-PROG.
        this.gProg = padRight("SUB05", 5);

        // CALL G-PROG USING CF-K, CF-L, CF-M.
        // Simulação da chamada dinâmica baseada no valor de gProg.
        if (this.gProg.trim().equals("SUB05")) {
            Sub05.execute(this.callingFlds);
        } else {
            System.err.println("Error: Program to be called not found: " + this.gProg);
        }

        // DISPLAY "In SUB02:After Dynamic call - WS fields: ", CF-K, CF-L, CF-M.
        System.out.println("In SUB02:After Dynamic call - WS fields: " +
            this.callingFlds.cfK + this.callingFlds.cfL + this.callingFlds.cfM);

        // DISPLAY "In SUB02:After Dynamic call - Link fields: ", LF-H, LF-I, LF-J.
        System.out.println("In SUB02:After Dynamic call - Link fields: " +
            linkageFlds.lfH + linkageFlds.lfI + linkageFlds.lfJ);

        // GOBACK.
    }

    /**
     * Ponto de entrada para executar o programa.
     * Simula um programa principal COBOL que chama SUB02.
     */
    public static void main(String[] args) {
        Sub02 sub02 = new Sub02();

        // Simula a preparação dos parâmetros pelo programa chamador (MAIN).
        LinkageFlds paramsFromMain = new LinkageFlds(
            padRight("MAIN1", 5),
            padRight("MAIN2", 5),
            padRight("MAIN3", 5)
        );

        System.out.println("--- Calling SUB02 from Main ---");
        // Executa a lógica principal do subprograma.
        sub02.run(paramsFromMain);
        System.out.println("--- Returned from SUB02 to Main ---");

        // Exibe o estado final dos parâmetros no "chamador" para verificar as modificações.
        System.out.println("Final state of Linkage Fields in caller: " +
            paramsFromMain.lfH + paramsFromMain.lfI + paramsFromMain.lfJ);
    }

    /**
     * Utilitário para simular o comportamento de PIC X(n) com preenchimento de espaços.
     * @param s A string de entrada.
     * @param n O tamanho desejado.
     * @return A string com preenchimento de espaços à direita.
     */
    private static String padRight(String s, int n) {
        if (s.length() >= n) {
            return s.substring(0, n);
        }
        return String.format("%-" + n + "s", s);
    }
}

/**
 * Classe de simulação para o programa SUB05, que é chamado dinamicamente por SUB02.
 * Esta classe deve estar acessível para que a chamada dinâmica funcione.
 */
class Sub05 {
    /**
     * Simula a PROCEDURE DIVISION de SUB05.
     * @param params Os parâmetros recebidos de SUB02.
     */
    public static void execute(Sub02.CallingFlds params) {
        System.out.println("  >> In SUB05: Received params: " +
            params.cfK + params.cfL + params.cfM);

        // Simula SUB05 modificando os parâmetros (passados por referência).
        params.cfK = String.format("%-5s", "SUB5");
        params.cfL = String.format("%-5s", "SUB5");
        params.cfM = String.format("%-5s", "SUB5");

        System.out.println("  >> In SUB05: Modified params: " +
            params.cfK + params.cfL + params.cfM);
        // GOBACK.
    }
}