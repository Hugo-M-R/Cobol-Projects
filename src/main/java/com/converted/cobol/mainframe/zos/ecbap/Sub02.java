package com.converted.cobol.mainframe.zos.ecbap;

/**
 * Representa os parâmetros da LINKAGE SECTION passados para o SUB02.
 * Este é um objeto mutável para imitar o comportamento do COBOL
 * `CALL ... USING`, onde os parâmetros podem ser modificados pelo subprograma.
 * Corresponde a LF-H, LF-I, LF-J.
 */
class LinkageParameters {
    private String h; // PIC X(05)
    private String i; // PIC X(05)
    private String j; // PIC X(05)

    public LinkageParameters(String h, String i, String j) {
        this.h = h;
        this.i = i;
        this.j = j;
    }

    public String getH() {
        return h;
    }

    public void setH(String h) {
        this.h = h;
    }

    public String getI() {
        return i;
    }

    public void setI(String i) {
        this.i = i;
    }

    public String getJ() {
        return j;
    }

    public void setJ(String j) {
        this.j = j;
    }

    @Override
    public String toString() {
        return String.format("LinkageParameters{h='%s', i='%s', j='%s'}", h, i, j);
    }
}

/**
 * Representa os campos da WORKING-STORAGE (CALLING-FLDS) passados para um subprograma.
 * Este é um objeto mutável passado para a chamada dinâmica, permitindo que o subprograma
 * altere seus valores.
 * Corresponde a CF-K, CF-L, CF-M.
 */
class CallParameters {
    private String k; // PIC X(05)
    private String l; // PIC X(05)
    private String m; // PIC X(05)

    public CallParameters(String k, String l, String m) {
        this.k = k;
        this.l = l;
        this.m = m;
    }

    public String getK() {
        return k;
    }

    public void setK(String k) {
        this.k = k;
    }

    public String getL() {
        return l;
    }

    public void setL(String l) {
        this.l = l;
    }

    public String getM() {
        return m;
    }

    public void setM(String m) {
        this.m = m;
    }

    @Override
    public String toString() {
        return String.format("CallParameters{k='%s', l='%s', m='%s'}", k, l, m);
    }
}

/**
 * Um Serviço de Domínio que simula a instrução de chamada dinâmica `CALL` do COBOL.
 * Ele despacha a chamada para a implementação do subprograma apropriado.
 */
class ProgramDispatcher {

    /**
     * Executa um subprograma com base em seu nome.
     * Em uma aplicação real, isso poderia usar reflexão, um service locator,
     * ou uma factory para encontrar e executar o módulo do programa correto.
     *
     * @param programName O nome do programa a ser chamado (ex: "SUB05").
     * @param params      Os parâmetros a serem passados para o subprograma (mutáveis).
     */
    public void call(String programName, CallParameters params) {
        if ("SUB05".equals(programName)) {
            executeSub05(params);
        } else {
            // Em um sistema real, poderia haver um tratamento de erro mais robusto.
            throw new IllegalArgumentException("Programa não encontrado: " + programName);
        }
    }

    /**
     * Implementação mock do programa SUB05.
     * Com base na lógica do SUB02, inferimos que o SUB05 modifica seus parâmetros.
     * Esta simulação altera os valores dos parâmetros para 'SUB5'.
     *
     * @param params Os parâmetros recebidos do programa chamador.
     */
    private void executeSub05(CallParameters params) {
        System.out.println(">>> Entrando no programa mock SUB05...");
        // Simula o SUB05 modificando os parâmetros que recebeu.
        params.setK(Sub02ApplicationService.StringUtils.padRight("SUB5", 5));
        params.setL(Sub02ApplicationService.StringUtils.padRight("SUB5", 5));
        params.setM(Sub02ApplicationService.StringUtils.padRight("SUB5", 5));
        System.out.println("<<< Saindo do programa mock SUB05...");
    }
}

/**
 * Serviço de aplicação principal para o programa COBOL SUB02.
 * Orquestra o fluxo de execução, simulando o comportamento do programa legado
 * com uma estrutura orientada a objetos e com responsabilidades bem definidas.
 */
public class Sub02ApplicationService {

    private final ProgramDispatcher programDispatcher;

    /**
     * Constrói o serviço de aplicação, injetando suas dependências.
     */
    public Sub02ApplicationService() {
        // A injeção de dependência é feita aqui para o despachante de programas.
        this.programDispatcher = new ProgramDispatcher();
    }

    /**
     * Ponto de entrada principal para a lógica de negócio, análogo à PROCEDURE DIVISION.
     * Executa a sequência de operações definida no programa COBOL original.
     *
     * @param linkageParams Os parâmetros de entrada/saída, análogos à LINKAGE SECTION.
     */
    public void run(LinkageParameters linkageParams) {
        // COBOL: WORKING-STORAGE SECTION.
        // 01  CALLING-FLDS.
        //     05 CF-K     PIC X(05).
        //     05 CF-L     PIC X(05).
        //     05 CF-M     PIC X(05).
        //     05 G-PROG PIC X(05).
        var callParams = new CallParameters("", "", "");
        String programToCall;

        // COBOL: MOVE 'SUB2' TO CF-K, CF-L, CF-M.
        callParams.setK(StringUtils.padRight("SUB2", 5));
        callParams.setL(StringUtils.padRight("SUB2", 5));
        callParams.setM(StringUtils.padRight("SUB2", 5));

        // COBOL: DISPLAY "In SUB02:Before Dynamic call - WS fields: ", CF-K, CF-L, CF-M.
        System.out.printf("In SUB02:Before Dynamic call - WS fields: [%s] [%s] [%s]%n",
            callParams.getK(), callParams.getL(), callParams.getM());

        // COBOL: DISPLAY "In SUB02:Before Dynamic call - Link fields: ", LF-H, LF-I, LF-J.
        System.out.printf("In SUB02:Before Dynamic call - Link fields: [%s] [%s] [%s]%n",
            linkageParams.getH(), linkageParams.getI(), linkageParams.getJ());

        // COBOL: MOVE 'SUB2' TO LF-H, LF-I, LF-J.
        linkageParams.setH(StringUtils.padRight("SUB2", 5));
        linkageParams.setI(StringUtils.padRight("SUB2", 5));
        linkageParams.setJ(StringUtils.padRight("SUB2", 5));

        // COBOL: DISPLAY "In SUB02:After MOVE - Link fields: ", LF-H, LF-I, LF-J.
        System.out.printf("In SUB02:After MOVE - Link fields: [%s] [%s] [%s]%n",
            linkageParams.getH(), linkageParams.getI(), linkageParams.getJ());

        // COBOL: MOVE 'SUB05' TO G-PROG.
        programToCall = "SUB05";

        // COBOL: CALL G-PROG USING CF-K, CF-L, CF-M.
        programDispatcher.call(programToCall, callParams);

        // COBOL: DISPLAY "In SUB02:After Dynamic call - WS fields: ", CF-K, CF-L, CF-M.
        System.out.printf("In SUB02:After Dynamic call - WS fields: [%s] [%s] [%s]%n",
            callParams.getK(), callParams.getL(), callParams.getM());

        // COBOL: DISPLAY "In SUB02:After Dynamic call - Link fields: ", LF-H, LF-I, LF-J.
        System.out.printf("In SUB02:After Dynamic call - Link fields: [%s] [%s] [%s]%n",
            linkageParams.getH(), linkageParams.getI(), linkageParams.getJ());

        // COBOL: GOBACK.
    }

    /**
     * Ponto de entrada da aplicação Java (o "caller" do SUB02).
     * Configura o ambiente, instancia o serviço de aplicação e o executa.
     *
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        // Simula um programa principal (MAIN) chamando o SUB02
        // e passando os parâmetros iniciais da LINKAGE SECTION.
        var initialLinkageParams = new LinkageParameters(
            StringUtils.padRight("MAINH", 5),
            StringUtils.padRight("MAINI", 5),
            StringUtils.padRight("MAINJ", 5)
        );

        Sub02ApplicationService app = new Sub02ApplicationService();
        app.run(initialLinkageParams);
    }

    /**
     * Classe utilitária interna para manipulação de strings, como o preenchimento
     * para simular o comportamento de campos PIC X(n) do COBOL.
     */
    static class StringUtils {
        /**
         * Preenche uma string com espaços à direita até um tamanho específico.
         * Se a string for maior, ela é truncada.
         *
         * @param s A string de entrada.
         * @param n O tamanho final desejado.
         * @return A string formatada.
         */
        public static String padRight(String s, int n) {
            if (s == null) {
                s = "";
            }
            // Garante que a string não exceda o comprimento e preenche com espaços se for menor.
            return String.format("%-" + n + "s", s).substring(0, n);
        }
    }
}