package com.converted.cobol.mainframe.zos.ecbap;

/**
 * Serviço de aplicação principal que orquestra a execução do fluxo
 * equivalente ao programa COBOL SUB03.
 * Este serviço simula a chamada do SUB03 por outro programa (ex: SUB01),
 * demonstrando como os dados passados são modificados.
 *
 * @author Especialista em Refatoração COBOL para Java
 * @version 21
 */
public class Sub03ApplicationService {

    private final ParameterUpdateService parameterUpdateService;

    /**
     * Construtor que inicializa os serviços de domínio necessários.
     * Em um cenário real com um framework como Spring, isso seria feito
     * por injeção de dependência.
     */
    public Sub03ApplicationService() {
        this.parameterUpdateService = new ParameterUpdateService();
    }

    /**
     * Ponto de entrada para a execução da lógica de negócio.
     * Orquestra as etapas do processo, simulando a chamada e o retorno do subprograma.
     */
    public void run() {
        // 1. Simular a preparação dos dados pelo programa chamador (ex: SUB01)
        // Os campos são inicializados com valores em branco para demonstrar a alteração.
        // Corresponde à alocação de memória para LF-D, LF-E, LF-F em SUB01.
        SubroutineParameters params = new SubroutineParameters("     ", "     ", "     ");

        System.out.println("Estado ANTES da execução da lógica (simulando dados de SUB01):");
        System.out.println(params);

        // 2. Executar a lógica de negócio principal (equivalente a chamar SUB03)
        // A lógica está encapsulada no serviço de domínio, mantendo o serviço de
        // aplicação limpo e focado na orquestração.
        parameterUpdateService.updateParameters(params);

        // 3. Exibir o resultado após a execução
        // Os valores no objeto 'params' agora estão modificados, simulando o comportamento
        // do COBOL onde o subprograma altera a memória do programa chamador.
        System.out.println("\nEstado DEPOIS da execução da lógica (dados modificados por SUB03):");
        System.out.println(params);
    }

    /**
     * Método main, o ponto de entrada da aplicação Java.
     * Sua única responsabilidade é instanciar e iniciar o serviço de aplicação.
     * Nenhuma regra de negócio deve ser colocada aqui.
     *
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        Sub03ApplicationService app = new Sub03ApplicationService();
        app.run();
    }
}

/**
 * Serviço de domínio que encapsula a lógica de negócio principal do programa SUB03.
 * A responsabilidade desta classe é modificar os parâmetros recebidos conforme a regra
 * específica do COBOL, isolando a lógica do fluxo de execução.
 */
class ParameterUpdateService {

    private static final String VALUE_TO_MOVE = "SUB3";
    private static final int FIELD_LENGTH = 5;

    /**
     * Executa a lógica principal do programa SUB03.
     * Corresponde à instrução COBOL: MOVE 'SUB3' TO LF-D, LF-E, LF-F.
     *
     * @param params O objeto contendo os dados da LINKAGE SECTION a serem modificados.
     */
    public void updateParameters(SubroutineParameters params) {
        // Em COBOL, MOVE 'SUB3' para um campo PIC X(05) resulta em 'SUB3 '
        // (com padding de espaço à direita). O método String.format com o especificador
        // de alinhamento à esquerda ("-") replica este comportamento fielmente.
        String formattedValue = String.format("%-" + FIELD_LENGTH + "s", VALUE_TO_MOVE);

        params.setLfD(formattedValue);
        params.setLfE(formattedValue);
        params.setLfF(formattedValue);
    }
}

/**
 * Representa a estrutura de dados passada via LINKAGE SECTION de um programa chamador.
 * Esta classe é um "Parameter Object" ou "Data Transfer Object" (DTO).
 * É intencionalmente mutável para simular o comportamento de passagem de parâmetros
 * por referência do COBOL, onde o subprograma (SUB03) pode modificar os dados
 * do programa que o chamou (SUB01).
 */
class SubroutineParameters {

    /**
     * Corresponde a: 01 LF-D PIC X(05).
     */
    private String lfD;

    /**
     * Corresponde a: 01 LF-E PIC X(05).
     */
    private String lfE;

    /**
     * Corresponde a: 01 LF-F PIC X(05).
     */
    private String lfF;

    /**
     * Construtor para inicializar o objeto de parâmetros.
     * @param lfD Valor inicial para o campo LF-D.
     * @param lfE Valor inicial para o campo LF-E.
     * @param lfF Valor inicial para o campo LF-F.
     */
    public SubroutineParameters(String lfD, String lfE, String lfF) {
        this.lfD = lfD;
        this.lfE = lfE;
        this.lfF = lfF;
    }

    // Getters
    public String getLfD() { return lfD; }
    public String getLfE() { return lfE; }
    public String getLfF() { return lfF; }

    // Setters para permitir a modificação pelo serviço de domínio
    public void setLfD(String lfD) { this.lfD = lfD; }
    public void setLfE(String lfE) { this.lfE = lfE; }
    public void setLfF(String lfF) { this.lfF = lfF; }

    /**
     * Representação em String do objeto para facilitar a depuração e visualização.
     * @return Uma string formatada mostrando os valores atuais dos campos.
     */
    @Override
    public String toString() {
        return "SubroutineParameters{" +
               "lfD='" + lfD + '\'' +
               ", lfE='" + lfE + '\'' +
               ", lfF='" + lfF + '\'' +
               '}';
    }
}