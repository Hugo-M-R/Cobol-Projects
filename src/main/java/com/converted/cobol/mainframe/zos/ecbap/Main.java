package com.converted.cobol.mainframe.zos.ecbap;

import java.util.StringJoiner;

/**
 * Serviço de aplicação principal que orquestra o fluxo de chamadas de subprogramas,
 * mimetizando o comportamento do programa COBOL `MAIN`.
 * Este serviço é o ponto de entrada e coordena a inicialização dos dados,
 * a execução dos serviços de domínio e a apresentação dos resultados.
 */
public class MainApplicationService {

    private final Sub01Service sub01Service;
    private final Sub02Service sub02Service;
    private final ConsoleReporter reporter;

    /**
     * Constrói o serviço de aplicação, injetando as dependências necessárias
     * (serviços de domínio e utilitário de relatório).
     */
    public MainApplicationService() {
        this.sub01Service = new Sub01Service();
        this.sub02Service = new Sub02Service();
        this.reporter = new ConsoleReporter();
    }

    /**
     * Ponto de entrada para a execução da lógica de negócio.
     * Este método corresponde à PROCEDURE DIVISION do programa COBOL.
     */
    public void run() {
        // Corresponde a '01 CALLING-FLDS' na WORKING-STORAGE SECTION.
        // Os dados foram divididos em dois objetos de valor para representar
        // os "tracks" lógicos do programa original.
        var sub01TrackData = new Sub01TrackData();
        var sub02TrackData = new Sub02TrackData();

        // Corresponde a 'MOVE 'MAIN' TO CF-A, CF-B, ...'
        initializeData(sub01TrackData, sub02TrackData);

        reporter.displayFullState("Before calling all programs: ", sub01TrackData, sub02TrackData);

        processSub01Track(sub01TrackData);
        processSub02Track(sub02TrackData);

        reporter.displayFullState("After calling all programs: ", sub01TrackData, sub02TrackData);
    }

    /**
     * Inicializa os objetos de dados com o valor padrão "MAIN".
     * @param data1 Dados para o fluxo SUB01.
     * @param data2 Dados para o fluxo SUB02.
     */
    private void initializeData(Sub01TrackData data1, Sub02TrackData data2) {
        final String initialValue = "MAIN";
        data1.setCfA(initialValue);
        data1.setCfB(initialValue);
        data1.setCfC(initialValue);
        data1.setCfD(initialValue);
        data1.setCfE(initialValue);
        data1.setCfF(initialValue);
        data1.setCfG(initialValue);

        data2.setCfH(initialValue);
        data2.setCfI(initialValue);
        data2.setCfJ(initialValue);
        data2.setCfK(initialValue);
        data2.setCfL(initialValue);
        data2.setCfM(initialValue);
    }

    /**
     * Orquestra a execução do fluxo de negócio relacionado ao SUB01.
     * @param data Os dados a serem processados pelo serviço SUB01.
     */
    private void processSub01Track(Sub01TrackData data) {
        reporter.displayTrackState("Before calling SUB01: ", data);

        // Corresponde a 'CALL "SUB01" USING CF-A, CF-B, ...'
        sub01Service.process(data);

        reporter.displayTrackState("After calling SUB01: ", data);
    }

    /**
     * Orquestra a execução do fluxo de negócio relacionado ao SUB02.
     * @param data Os dados a serem processados pelo serviço SUB02.
     */
    private void processSub02Track(Sub02TrackData data) {
        reporter.displayTrackState("Before calling SUB02: ", data);

        // Corresponde a 'CALL WS-SUB02 USING CF-H, CF-I, CF-J.'
        // A natureza dinâmica da chamada é abstraída pela injeção de dependência.
        // O serviço só opera nos campos relevantes, conforme a assinatura da chamada COBOL.
        sub02Service.process(data);

        reporter.displayTrackState("After calling SUB02: ", data);
    }

    /**
     * Ponto de entrada da aplicação Java.
     * Apenas instancia e executa o serviço de aplicação principal.
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        new MainApplicationService().run();
    }
}

/**
 * Value Object (ou DTO) que representa os dados para o fluxo do SUB01.
 * Corresponde aos campos CF-A até CF-G da WORKING-STORAGE.
 * É uma classe mutável para simular a passagem de parâmetros por referência (USING) do COBOL.
 */
class Sub01TrackData {
    private String cfA;
    private String cfB;
    private String cfC;
    private String cfD;
    private String cfE;
    private String cfF;
    private String cfG;

    // Getters e Setters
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

    @Override
    public String toString() {
        return new StringJoiner(", ")
                .add(cfA).add(cfB).add(cfC).add(cfD)
                .add(cfE).add(cfF).add(cfG)
                .toString();
    }
}

/**
 * Value Object (ou DTO) que representa os dados para o fluxo do SUB02.
 * Corresponde aos campos CF-H até CF-M da WORKING-STORAGE.
 * É uma classe mutável para simular a passagem de parâmetros por referência (USING) do COBOL.
 */
class Sub02TrackData {
    private String cfH;
    private String cfI;
    private String cfJ;
    private String cfK;
    private String cfL;
    private String cfM;

    // Getters e Setters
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

    @Override
    public String toString() {
        return new StringJoiner(", ")
                .add(cfH).add(cfI).add(cfJ).add(cfK)
                .add(cfL).add(cfM)
                .toString();
    }
}

/**
 * Serviço de domínio que encapsula a lógica de negócio do subprograma COBOL "SUB01".
 * Como o código-fonte de SUB01 não foi fornecido, este serviço simula seu comportamento
 * de modificar todos os parâmetros recebidos.
 */
class Sub01Service {
    /**
     * Processa os dados do fluxo SUB01, alterando seus valores.
     * @param data O objeto de dados a ser modificado, simulando a passagem por referência.
     */
    public void process(Sub01TrackData data) {
        final String processedValue = "SUB01";
        data.setCfA(processedValue);
        data.setCfB(processedValue);
        data.setCfC(processedValue);
        data.setCfD(processedValue);
        data.setCfE(processedValue);
        data.setCfF(processedValue);
        data.setCfG(processedValue);
    }
}

/**
 * Serviço de domínio que encapsula a lógica de negócio do subprograma COBOL "SUB02".
 * Simula o comportamento de "SUB02", que, conforme a chamada `CALL` e os comentários,
 * recebe e modifica apenas os três primeiros campos (H, I, J), deixando os demais (K, L, M)
 * inalterados no escopo do programa chamador.
 */
class Sub02Service {
    /**
     * Processa os dados do fluxo SUB02. A lógica interna modifica apenas os campos
     * que seriam passados na cláusula USING da chamada COBOL (CF-H, CF-I, CF-J).
     * @param data O objeto de dados a ser modificado.
     */
    public void process(Sub02TrackData data) {
        final String processedValue = "SUB02";
        data.setCfH(processedValue);
        data.setCfI(processedValue);
        data.setCfJ(processedValue);
        // Os campos cfK, cfL, e cfM não são alterados, pois não faziam parte
        // da chamada 'CALL ... USING'.
    }
}

/**
 * Classe auxiliar com a responsabilidade única de formatar e exibir
 * informações no console, substituindo os comandos `DISPLAY` do COBOL.
 * Isola as preocupações de I/O da lógica de negócio principal.
 */
class ConsoleReporter {

    /**
     * Exibe o estado completo de ambos os "tracks" de dados.
     * @param title Título da seção do relatório.
     * @param data1 Dados do fluxo SUB01.
     * @param data2 Dados do fluxo SUB02.
     */
    public void displayFullState(String title, Sub01TrackData data1, Sub02TrackData data2) {
        System.out.println("\n" + title);
        System.out.println("SUB01 Track: " + data1);
        System.out.println("SUB02 Track: " + data2);
    }

    /**
     * Exibe o estado de um "track" de dados específico.
     * @param title Título da seção do relatório.
     * @param trackData Objeto de dados a ser exibido (usa seu método toString()).
     */
    public void displayTrackState(String title, Object trackData) {
        System.out.println("\n" + title + trackData);
    }
}