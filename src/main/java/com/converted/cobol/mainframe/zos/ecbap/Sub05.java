package com.converted.cobol.mainframe.zos.ecbap;

import java.util.Objects;

/**
 * Serviço de aplicação principal que orquestra a execução da lógica
 * portada do programa COBOL SUB05.
 * <p>
 * Este serviço simula o ambiente de um programa chamador, preparando os dados
 * de entrada (parâmetros da LINKAGE SECTION), invocando o serviço de domínio
 * que contém a lógica de negócio e, por fim, exibindo o resultado.
 */
public class Sub05ApplicationService {

    private final SubprogramLogicService subprogramLogicService;

    /**
     * Construtor que inicializa os serviços de domínio necessários.
     * A injeção de dependência seria usada em um framework moderno.
     */
    public Sub05ApplicationService() {
        this.subprogramLogicService = new SubprogramLogicService();
    }

    /**
     * Ponto de entrada para a execução da lógica de negócio.
     * Orquestra o fluxo:
     * 1. Prepara os dados de entrada (simulando um programa chamador).
     * 2. Executa a lógica de negócio do subprograma.
     * 3. Exibe os resultados.
     */
    public void run() {
        // 1. Simula a preparação dos dados que seriam passados via LINKAGE SECTION.
        // Inicializamos com valores para demonstrar que eles são modificados.
        LinkageParameters params = new LinkageParameters("AAAAA", "BBBBB", "CCCCC");
        System.out.println("In Java: Before call - Link fields: " + params);

        // 2. Invoca o serviço que contém a lógica do subprograma.
        subprogramLogicService.execute(params);

        // 3. Exibe o resultado, simulando a instrução DISPLAY do COBOL.
        // A lógica de exibição permanece no serviço de aplicação, separada da regra de negócio.
        System.out.println(params.getDisplayMessage());
    }

    /**
     * Método main, o ponto de entrada da aplicação Java.
     * Sua única responsabilidade é instanciar e iniciar o serviço de aplicação.
     *
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        new Sub05ApplicationService().run();
    }
}

/**
 * Representa a estrutura de dados da LINKAGE SECTION do programa COBOL SUB05.
 * <p>
 * Esta classe atua como um Data Transfer Object (DTO) ou um objeto de parâmetro,
 * agrupando os campos que são passados para o subprograma. É uma classe mutável,

 * pois o propósito do programa COBOL original é modificar esses campos.
 */
class LinkageParameters {

    /**
     * Mapeia para: 01 LF-K PIC X(05).
     */
    private String lfK;

    /**
     * Mapeia para: 01 LF-L PIC X(05).
     */
    private String lfL;

    /**
     * Mapeia para: 01 LF-M PIC X(05).
     */
    private String lfM;

    /**
     * Construtor para inicializar os parâmetros.
     *
     * @param lfK Valor inicial para LF-K.
     * @param lfL Valor inicial para LF-L.
     * @param lfM Valor inicial para LF-M.
     */
    public LinkageParameters(String lfK, String lfL, String lfM) {
        this.lfK = lfK;
        this.lfL = lfL;
        this.lfM = lfM;
    }

    // Getters e Setters para permitir a modificação pelo serviço de domínio.

    public String getLfK() {
        return lfK;
    }

    public void setLfK(String lfK) {
        this.lfK = lfK;
    }

    public String getLfL() {
        return lfL;
    }

    public void setLfL(String lfL) {
        this.lfL = lfL;
    }

    public String getLfM() {
        return lfM;
    }

    public void setLfM(String lfM) {
        this.lfM = lfM;
    }

    /**
     * Gera a mensagem de display formatada, similar à saída do COBOL.
     * Corresponde a: DISPLAY "