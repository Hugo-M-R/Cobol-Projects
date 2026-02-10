package com.converted.cobol.mainframe.zos.ecbap;

import java.util.StringJoiner;

/**
 * Serviço de aplicação principal que orquestra o fluxo do programa COBOL MAIN.
 * Este serviço inicializa os dados, chama os serviços de sub-rotina simulados
 * e exibe os resultados, espelhando o fluxo de controle do programa original.
 *
 * @author COBOL to Java 21 Converter
 * @version 1.0
 */
public class MainApplicationService {

    private final Sub01Service sub01Service;
    private final Sub02Service sub02Service;

    /**
     * Construtor que inicializa os serviços de domínio necessários.
     * Na injeção de dependência, estes seriam injetados por um framework.
     */
    public MainApplicationService() {
        this.sub01Service = new Sub01Service();
        this.sub02Service = new Sub02Service();
    }

    /**
     * Ponto de entrada para a execução da lógica de negócio.
     * Orquestra as chamadas para os subprogramas simulados.
     * Corresponde à PROCEDURE DIVISION do programa MAIN.
     */
    public void run() {
        // Corresponde a '01 CALLING-FLDS' em WORKING-STORAGE.
        CallingFields fields = initializeFields();

        // Corresponde ao primeiro bloco de DISPLAY.
        displayState("Before calling all programs: ", fields);

        // --- Processamento da trilha SUB01 ---
        System.out.println();
        displaySub01Track("Before calling SUB01: ", fields);

        // Corresponde a 'CALL "SUB01" USING ...'
        sub01Service.execute(fields);

        displaySub01Track("After calling SUB01: ", fields);

        // --- Processamento da trilha SUB02 ---
        System.out.println();
        displaySub02Track("Before calling SUB02: ", fields);

        // Corresponde a 'CALL WS-SUB02 USING ...'
        // A variável WS-SUB02 continha "SUB02", então chamamos o serviço correspondente.
        sub02Service.execute(fields);

        displaySub02Track("After calling SUB02: ", fields);

        // Corresponde ao último bloco de DISPLAY.
        System.out.println();
        displayState("After calling all programs: ", fields);
    }

    /**
     * Inicializa o objeto de dados com os valores iniciais.
     * Corresponde a 'MOVE 'MAIN' TO CF-A, CF-B, ...'.
     *
     * @return Um objeto CallingFields preenchido.
     */
    private CallingFields initializeFields() {
        CallingFields fields = new CallingFields();
        // Em COBOL, 'MAIN' em um PIC X(05) se torna 'MAIN '.
        String initialValue = "MAIN ";
        fields.setCfA(initialValue);
        fields.setCfB(initialValue);
        fields.setCfC(initialValue);
        fields.setCfD(initialValue);
        fields.setCfE(initialValue);
        fields.setCfF(initialValue);
        fields.setCfG(initialValue);
        fields.setCfH(initialValue);
        fields.setCfI(initialValue);
        fields.setCfJ(initialValue);
        fields.setCfK(initialValue);
        fields.setCfL(initialValue);
        fields.setCfM(initialValue);
        return fields;
    }

    /**
     * Exibe o estado completo do objeto de dados.
     *
     * @param message Mensagem de cabeçalho a ser exibida.
     * @param fields  O objeto de dados a ser exibido.
     */
    private void displayState(String message, CallingFields fields) {
        System.out.println(message);
        displaySub01Track("SUB01 Track: ", fields);
        displaySub02Track("SUB02 Track: ", fields);
    }

    /**
     * Exibe os campos relevantes para a trilha de SUB01.
     *
     * @param message Mensagem de cabeçalho.
     * @param fields  O objeto de dados.
     */
    private void displaySub01Track(String message, CallingFields fields) {
        StringJoiner joiner = new StringJoiner(", ", message, "");
        joiner.add(fields.getCfA())
              .add(fields.getCfB())
              .add(fields.getCfC())
              .add(fields.getCfD())
              .add(fields.getCfE())
              .add(fields.getCfF())
              .add(fields.getCfG());
        System.out.println(joiner);
    }

    /**
     * Exibe os campos relevantes para a trilha de SUB02.
     *
     * @param message Mensagem de cabeçalho.
     * @param fields  O objeto de dados.
     */
    private void displaySub02Track(String message, CallingFields fields) {
        StringJoiner joiner = new StringJoiner(", ", message, "");
        joiner.add(fields.getCfH())
              .add(fields.getCfI())
              .add(fields.getCfJ())
              .add(fields.getCfK())
              .add(fields.getCfL())
              .add(fields.getCfM());
        System.out.println(joiner);
    }

    /**
     * Ponto de entrada da aplicação Java.
     * Apenas instancia e executa o serviço de aplicação principal.
     *
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        new MainApplicationService().run();
    }
}

/**
 * Representa a estrutura de dados '01 CALLING-FLDS' da WORKING-STORAGE.
 * Esta classe é um DTO (Data Transfer Object) mutável para simular a passagem
 * de parâmetros BY REFERENCE do COBOL, onde o subprograma chamado pode alterar
 * os dados do chamador.
 */
class CallingFields {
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
 * Simula o comportamento do subprograma COBOL "SUB01".
 * Este serviço encapsula a lógica que seria executada dentro de SUB01.
 * De acordo com a cláusula USING, ele tem acesso e pode modificar
 * os campos de CF-A a CF-G.
 */
class Sub01Service {

    /**
     * Executa a lógica de negócio do SUB01.
     * Altera os valores dos campos passados para simular o processamento.
     *
     * @param fields O objeto de dados compartilhado, passado por referência.
     */
    public void execute(CallingFields fields) {
        // Simula a modificação dos dados pelo subprograma.
        String processedValue = "SUB01";
        fields.setCfA(processedValue);
        fields.setCfB(processedValue);
        fields.setCfC(processedValue);
        fields.setCfD(processedValue);
        fields.setCfE(processedValue);
        fields.setCfF(processedValue);
        fields.setCfG(processedValue);
    }
}

/**
 * Simula o comportamento do subprograma COBOL "SUB02".
 * Este serviço encapsula a lógica que seria executada dentro de SUB02.
 * De acordo com a cláusula USING, ele tem acesso e pode modificar
 * apenas os campos CF-H, CF-I e CF-J. Os campos CF-K, CF-L e CF-M
 * não são afetados, espelhando o escopo limitado da chamada COBOL.
 */
class Sub02Service {

    /**
     * Executa a lógica de negócio do SUB02.
     * Altera os valores de um subconjunto dos campos para simular o processamento.
     *
     * @param fields O objeto de dados compartilhado, passado por referência.
     */
    public void execute(CallingFields fields) {
        // Simula a modificação dos dados pelo subprograma.
        String processedValue = "SUB02";
        fields.setCfH(processedValue);
        fields.setCfI(processedValue);
        fields.setCfJ(processedValue);
        // Note que cfK, cfL e cfM não são alterados, conforme a chamada COBOL.
    }
}