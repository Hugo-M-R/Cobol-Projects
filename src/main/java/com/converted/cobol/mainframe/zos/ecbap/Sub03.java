package com.converted.cobol.mainframe.zos.ecbap;

/**
 * Representa os parâmetros passados para a sub-rotina SUB03.
 * <p>
 * Esta classe modela a LINKAGE SECTION do programa COBOL, que define a interface
 * de dados com o programa chamador (SUB01). Como os parâmetros em COBOL são
 * passados por referência e modificados pela sub-rotina, esta é uma classe
 * mutável (POJO) em vez de um Value Object imutável.
 *
 * @see SubroutineLogicService
 */
class SubroutineParameters {

    /**
     * Mapeia para: 01 LF-D PIC X(05).
     */
    private String lfD;

    /**
     * Mapeia para: 01 LF-E PIC X(05).
     */
    private String lfE;

    /**
     * Mapeia para: 01 LF-F PIC X(05).
     */
    private String lfF;

    /**
     * Construtor para inicializar os parâmetros.
     *
     * @param lfD Valor inicial para LF-D.
     * @param lfE Valor inicial para LF-E.
     * @param lff Valor inicial para LF-F.
     */
    public SubroutineParameters(String lfD, String lfE, String lff) {
        // Garante que os campos tenham o tamanho fixo, similar ao PIC X(05)
        this.lfD = padRight(lfD, 5);
        this.lfE = padRight(lfE, 5);
        this.lfF = padRight(lff, 5);
    }

    // Getters
    public String getLfD() {
        return lfD;
    }

    public String getLfE() {
        return lfE;
    }

    public String getLfF() {
        return lfF;
    }

    // Setters que simulam a modificação por referência
    public void setLfD(String lfD) {
        this.lfD = padRight(lfD, 5);
    }

    public void setLfE(String lfE) {
        this.lfE = padRight(lfE, 5);
    }

    public void setLfF(String lfF) {
        this.lfF = padRight(lfF, 5);
    }

    /**
     * Simula o comportamento de campos de tamanho fixo do COBOL.
     *
     * @param s     A string de entrada.
     * @param n     O tamanho desejado.
     * @return A string formatada.
     */
    private static String padRight(String s, int n) {
        if (s == null) {
            s = "";
        }
        if (s.length() > n) {
            return s.substring(0, n);
        }
        return String.format("%-" + n + "s", s);
    }

    @Override
    public String toString() {
        return "SubroutineParameters{" +
                "lfD='" + lfD + '\'' +
                ", lfE='" + lfE + '\'' +
                ", lfF='" + lfF + '\'' +
                '}';
    }
}

/**
 * Serviço de domínio que encapsula a lógica de negócio do programa SUB03.
 * <p>
 * A responsabilidade desta classe é executar a regra de negócio principal
 * encontrada na PROCEDURE DIVISION do COBOL, que é modificar os parâmetros
 * recebidos.
 */
class SubroutineLogicService {

    /**
     * Executa a lógica principal da sub-rotina SUB03.
     * <p>
     * Corresponde à instrução COBOL:
     * {@code MOVE 'SUB3' TO LF-D, LF-E, LF-F.}
     * <p>
     * Modifica o objeto de parâmetros passado, simulando a passagem por
     * referência do COBOL.
     *
     * @param params O objeto de dados que representa a LINKAGE SECTION a ser modificada.
     */
    public void execute(SubroutineParameters params) {
        final String newValue = "SUB3";
        params.setLfD(newValue);
        params.setLfE(newValue);
        params.setLfF(newValue);
    }
}

/**
 * Serviço de aplicação principal para o programa COBOL SUB03.
 * <p>
 * Esta classe orquestra o fluxo de execução, simulando o papel do programa
 * chamador (SUB01) que invoca a sub-rotina SUB03. Ela prepara os dados,
 * chama o serviço de domínio para executar a lógica e lida com o resultado.
 */
public class Sub03ApplicationService {

    private final SubroutineLogicService logicService;

    /**
     * Construtor que inicializa os serviços necessários.
     * Em uma aplicação real, isso seria feito por um framework de injeção de dependência.
     */
    public Sub03ApplicationService() {
        this.logicService = new SubroutineLogicService();
    }

    /**
     * Ponto de entrada principal que orquestra a execução do programa.
     * Este método simula o fluxo completo:
     * 1. Preparar os dados de entrada (como se viessem do programa SUB01).
     * 2. Invocar a lógica de negócio (a sub-rotina SUB03).
     * 3. Exibir o resultado (o estado dos dados após a execução).
     */
    public void run() {
        System.out.println("Iniciando a simulação da chamada para SUB03...");

        // 1. Simula a preparação dos dados pelo programa chamador (SUB0