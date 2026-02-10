package com.converted.cobol.mainframe.zos.ecbap;

/**
 * Serviço de aplicação principal que orquestra o fluxo do programa COBOL MAIN.
 * Este serviço inicializa os parâmetros, chama os subprogramas (serviços)
 * e exibe os resultados, espelhando a lógica da PROCEDURE DIVISION.
 */
public class MainApplicationService {

    private final Sub01Service sub01Service;
    private final Sub02Service sub02Service;

    /**
     * Construtor que inicializa os serviços dependentes.
     * Em um cenário com injeção de dependência, estes seriam injetados por um framework.
     */
    public MainApplicationService() {
        this.sub01Service = new Sub01Service();
        this.sub02Service = new Sub02Service();
    }

    /**
     * Ponto de entrada da aplicação Java.
     * Apenas instancia e executa o serviço de aplicação, mantendo a lógica de negócio fora do 'main'.
     * @param args Argumentos da linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        new MainApplicationService().run();
    }

    /**
     * Orquestra a execução principal do programa.
     * Corresponde ao fluxo principal da PROCEDURE DIVISION do programa MAIN.
     */
    public void run() {
        // Corresponde a '01 CALLING-FLDS' na WORKING-STORAGE.
        CallParameters params = initializeParameters();

        System.out.println("Before calling all programs: ");
        displayCallParametersState(params);

        executeSub01Track(params);
        executeSub02Track(params);

        System.out.println("\nAfter calling all programs: ");
        displayCallParametersState(params);
    }

    /**
     * Inicializa a estrutura de dados com valores padrão.
     * Corresponde a: MOVE 'MAIN' TO CF-A, CF-B, ...
     * @return Um objeto CallParameters inicializado.
     */
    private CallParameters initializeParameters() {
        CallParameters params = new CallParameters();
        String initialValue = "MAIN "; // PIC X(05)
        params.setCfA(initialValue);
        params.setCfB(initialValue);
        params.setCfC(initialValue);
        params.setCfD(initialValue);
        params.setCfE(initialValue);
        params.setCfF(initialValue);
        params.setCfG(initialValue);
        params.setCfH(initialValue);
        params.setCfI(initialValue);
        params.setCfJ(initialValue);
        params.setCfK(initialValue);
        params.setCfL(initialValue);
        params.setCfM(initialValue);
        return params;
    }

    /**
     * Gerencia a chamada e o logging para o serviço que simula o SUB01.
     * @param params O objeto de parâmetros a ser modificado.
     */
    private void executeSub01Track(CallParameters params) {
        System.out.println("\nBefore calling SUB01: ");
        displaySub01Track(params);

        // Corresponde a: CALL "SUB01" USING CF-A, CF-B, CF-C, CF-D, CF-E, CF-F, CF-G.
        // O objeto 'params' é passado, e o serviço pode modificar seu estado,
        // simulando a passagem por referência do COBOL para uma estrutura de dados.
        sub01Service.execute(params);

        System.out.println("After calling SUB01: ");
        displaySub01Track(params);
    }

    /**
     * Gerencia a chamada e o logging para o serviço que simula o SUB02.
     * @param params O objeto de parâmetros a ser modificado.
     */
    private void executeSub02Track(CallParameters params) {
        System.out.println("\nBefore calling SUB02: ");
        displaySub02Track(params);

        // Corresponde a: CALL WS-SUB02 USING CF-H, CF-I, CF-J.
        // Apenas os campos relevantes são modificados pelo serviço,
        // conforme a assinatura do método no serviço.
        sub02Service.execute(params);

        System.out.println("After calling SUB02: ");
        displaySub02Track(params);
    }

    /**
     * Exibe o estado completo dos parâmetros, agrupados por "track".
     * @param params O objeto de parâmetros a ser exibido.
     */
    private void displayCallParametersState(CallParameters params) {
        displaySub01Track(params);
        displaySub02Track(params);
    }

    /**
     * Exibe os campos relacionados ao "SUB01 Track".
     * @param params O objeto de parâmetros a ser exibido.
     */
    private void displaySub01Track(CallParameters params) {
        // Corresponde a: DISPLAY "SUB01 Track: ", CF-A, CF-B, ...
        System.out.printf("SUB01 Track: %s, %s, %s, %s, %s, %s, %s%n",
            params.getCfA(), params.getCfB(), params.getCfC(), params.getCfD(),
            params.getCfE(), params.getCfF(), params.getCfG());
    }

    /**
     * Exibe os campos relacionados ao "SUB02 Track".
     * @param params O objeto de parâmetros a ser exibido.
     */
    private void displaySub02Track(CallParameters params) {
        // Corresponde a: DISPLAY "SUB02 Track: ", CF-H, CF-I, ...
        System.out.printf("SUB02 Track: %s, %s, %s, %s, %s, %s%n",
            params.getCfH(), params.getCfI(), params.getCfJ(), params.getCfK(),
            params.getCfL(), params.getCfM());
    }
}

/**
 * Representa a estrutura de dados '01 CALLING-FLDS' da WORKING-STORAGE.
 * Esta classe atua como um contêiner de dados (Data Transfer Object) que é passado entre os serviços.
 * Seu estado é mutável para simular a passagem de parâmetros por referência do COBOL,
 * onde os subprogramas alteram diretamente a área de memória do chamador.
 */
class CallParameters {
    // Corresponde a: 05 CF-A PIC X(05).
    private String cfA;
    private String cfB;
    private String cfC;
    private String cfD;
    private String cfE;
    private String cfF;
    private String cfG;
    private String cfH;
    private String cfI;
    private String cfJ;
    private String cfK;
    private String cfL;
    private String cfM;

    // Getters e Setters para todos os campos
    public String getCfA() { return cfA; }
    public void setCfA(String cfA) { this.cfA = cfA; }
    public String getCfB() { return cfB; }
    public void setCfB(String cfB) { this.cfB = cfB; }
    public String getCfC() { return cfC; }
    public void setCfC(String cfC) { this.cfC = cfC; }
    public String getCfD() { return cfD; }
    public void setCfD(String cfD) { this.cfD = cfD; }
    public String getCfE() { return cfE; }
    public void setCfE(String cfE) { this.cfE = cfE; }
    public String getCfF() { return cfF; }
    public void setCfF(String cfF) { this.cfF = cfF; }
    public String getCfG() { return cfG; }
    public void setCfG(String cfG) { this.cfG = cfG; }
    public String getCfH() { return cfH; }
    public void setCfH(String cfH) { this.cfH = cfH; }
    public String getCfI() { return cfI; }
    public void setCfI(String cfI) { this.cfI = cfI; }
    public String getCfJ() { return cfJ; }
    public void setCfJ(String cfJ) { this.cfJ = cfJ; }
    public String getCfK() { return cfK; }
    public void setCfK(String cfK) { this.cfK = cfK; }
    public String getCfL() { return cfL; }
    public void setCfL(String cfL) { this.cfL = cfL; }
    public String getCfM() { return cfM; }
    public void setCfM(String cfM) { this.cfM = cfM; }
}

/**
 * Simula o subprograma COBOL "SUB01".
 * Este serviço encapsula a lógica de negócio que seria executada por SUB01.
 * Ele opera sobre o objeto CallParameters, modificando os campos relevantes.
 */
class Sub01Service {

    /**
     * Executa a lógica do subprograma SUB01.
     * Conforme o comentário no COBOL, todas as variáveis passadas (A-G)
     * são modificadas e suas alterações são refletidas no programa principal.
     * @param params O objeto de parâmetros cujo estado será modificado.
     */
    public void execute(CallParameters params) {
        // Simula a modificação dos campos pelo subprograma
        String modifiedValue = "SUB01";
        params.setCfA(modifiedValue);
        params.setCfB(modifiedValue);
        params.setCfC(modifiedValue);
        params.setCfD(modifiedValue);
        params.setCfE(modifiedValue);
        params.setCfF(modifiedValue);
        params.setCfG(modifiedValue);
    }
}

/**
 * Simula o subprograma COBOL "SUB02".
 * Este serviço encapsula a lógica de negócio que seria executada por SUB02.
 * Ele opera sobre o objeto CallParameters, modificando apenas os campos
 * que seriam passados na cláusula USING da chamada COBOL.
 */
class Sub02Service {

    /**
     * Executa a lógica do subprograma SUB02.
     * Conforme o comentário no COBOL, apenas as variáveis H, I e J
     * são passadas e, portanto, suas modificações são visíveis no
     * programa principal. As variáveis K, L e M não são passadas
     * e permanecem inalteradas no escopo do chamador.
     * @param params O objeto de parâmetros cujo estado será modificado.
     */
    public void execute(CallParameters params) {
        // Simula a modificação dos campos pelo subprograma
        String modifiedValue = "SUB02";
        params.setCfH(modifiedValue);
        params.setCfI(modifiedValue);
        params.setCfJ(modifiedValue);
        // Note que cfK, cfL, e cfM não são modificados, pois não foram
        // "passados" na chamada COBOL original. O design do serviço
        // em Java reflete essa limitação de escopo.
    }
}