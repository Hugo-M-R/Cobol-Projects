package com.converted.cobol.mainframe.zos.ecbap;

/**
 * Serviço de aplicação principal que orquestra a execução da lógica
 * portada do programa COBOL SUB03.
 * <p>
 * Este serviço simula o cenário onde um programa chamador (como SUB01)
 * passaria uma área de dados (Linkage Section) para ser modificada.
 */
public class Sub03ApplicationService {

    private final DataUpdateService dataUpdateService;

    /**
     * Construtor que inicializa os serviços de domínio necessários.
     */
    public Sub03ApplicationService() {
        this.dataUpdateService = new DataUpdateService();
    }

    /**
     * Ponto de entrada para a execução da lógica de negócio.
     * Orquestra as etapas:
     * 1. Simula a recepção de dados de um programa chamador.
     * 2. Invoca o serviço de domínio para executar a regra de negócio.
     * 3. Exibe o resultado da modificação.
     */
    public void run() {
        // Simula a área de dados (LINKAGE SECTION) passada por um programa chamador.
        // Inicializamos com valores para demonstrar a alteração.
        LinkageData linkageData = new LinkageData("INIT1", "INIT2", "INIT3");

        System.out.println("Dados ANTES da execução da lógica (SUB03): " + linkageData);

        // Executa a lógica de negócio principal do SUB03.
        // Corresponde a: PROCEDURE DIVISION USING LF-D, LF-E, LF-F.
        dataUpdateService.updateFields(linkageData);

        System.out.println("Dados DEPOIS da execução da lógica (SUB03): " + linkageData);
    }

    /**
     * Método main, o ponto de entrada da aplicação Java.
     * Sua única responsabilidade é instanciar e executar o serviço de aplicação.
     *
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        new Sub03ApplicationService().run();
    }
}

/**
 * Representa a estrutura de dados da LINKAGE SECTION do programa COBOL.
 * <p>
 * Esta classe atua como um DTO (Data Transfer Object) ou um objeto de parâmetro,
 * encapsulando os dados que seriam passados por referência de um programa
 * chamador para o SUB03.
 */
class LinkageData {

    // Corresponde a: 01 LF-D PIC X(05).
    private String lfD;

    // Corresponde a: 01 LF-E PIC X(05).
    private String lfE;

    // Corresponde a: 01 LF-F PIC X(05).
    private String lfF;

    /**
     * Construtor para inicializar a área de dados.
     * @param lfD Valor inicial para LF-D.
     * @param lfE Valor inicial para LF-E.
     * @param lfF Valor inicial para LF-F.
     */
    public LinkageData(String lfD, String lfE, String lfF) {
        this.lfD = lfD;
        this.lfE = lfE;
        this.lfF = lfF;
    }

    // Getters e Setters para permitir a modificação dos dados,
    // simulando a passagem por referência do COBOL.

    public String getLfD() {
        return lfD;
    }

    public void setLfD(String lfD) {
        this.lfD = lfD;
    }

    public String getLfE() {
        return lfE;
    }

    public void setLfE(String lfE) {
        this.lfE = lfE;
    }

    public String getLfF() {
        return lfF;
    }

    public void setLfF(String lfF) {
        this.lfF = lfF;
    }

    @Override
    public String toString() {
        return "LinkageData{" +
               "lfD='" + lfD + '\'' +
               ", lfE='" + lfE + '\'' +
               ", lfF='" + lfF + '\'' +
               '}';
    }
}

/**
 * Serviço de domínio que encapsula a lógica de negócio principal do SUB03.
 * <p>
 * A responsabilidade desta classe é conter as regras de negócio puras,
 * independentes de I/O ou orquestração de fluxo.
 */
class DataUpdateService {

    /**
     * O valor constante a ser atribuído aos campos.
     * Em COBOL, 'SUB3' em um campo PIC X(05) se torna 'SUB3 '.
     */
    private static final String UPDATE_VALUE = "SUB3 ";

    /**
     * Executa a principal regra de negócio do programa SUB03.
     * <p>
     * Corresponde ao parágrafo:
     * <pre>
     *     MOVE 'SUB3' TO LF-D, LF-E, LF-F.
     * </pre>
     *
     * @param data O objeto contendo os dados da Linkage Section a serem modificados.
     */
    public void updateFields(LinkageData data) {
        if (data == null) {
            // Em um cenário real, poderíamos lançar uma exceção.
            System.err.println("Erro: objeto de dados nulo.");
            return;
        }
        data.setLfD(UPDATE_VALUE);
        data.setLfE(UPDATE_VALUE);
        data.setLfF(UPDATE_VALUE);
    }
}