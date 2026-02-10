package com.converted.cobol.mainframe.zos.ecbap;

/**
 * Representa os parâmetros passados para o subprograma SUB03,
 * definidos na LINKAGE SECTION.
 * <p>
 * Esta classe é mutável para simular o comportamento do COBOL, onde o
 * subprograma chamado modifica diretamente as áreas de memória passadas
 * pelo programa chamador.
 *
 * COBOL Original:
 * <pre>
 * LINKAGE SECTION.
 * 01  LF-D     PIC X(05).
 * 01  LF-E     PIC X(05).
 * 01  LF-F     PIC X(05).
 * </pre>
 */
class SubroutineParameters {
    private String lfD;
    private String lfE;
    private String lfF;

    /**
     * Construtor para inicializar os parâmetros.
     * @param lfD Valor inicial para LF-D.
     * @param lfE Valor inicial para LF-E.
     * @param lfF Valor inicial para LF-F.
     */
    public SubroutineParameters(String lfD, String lfE, String lfF) {
        this.lfD = lfD;
        this.lfE = lfE;
        this.lfF = lfF;
    }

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
 * que estava na PROCEDURE DIVISION.
 */
class Sub03DomainService {

    /**
     * Valor constante a ser atribuído aos parâmetros, conforme a lógica COBOL.
     * O valor é preenchido com espaços à direita para simular o PIC X(05).
     */
    private static final String NEW_VALUE = "SUB3 ";

    /**
     * Executa a lógica principal do subprograma SUB03.
     * <p>
     * Corresponde ao parágrafo principal da PROCEDURE DIVISION.
     * <pre>
     * PROCEDURE DIVISION USING LF-D, LF-E, LF-F.
     *     MOVE 'SUB3' TO LF-D, LF-E, LF-F.
     *     GOBACK.
     * </pre>
     *
     * @param params O objeto de parâmetros que será modificado, simulando a passagem
     *               de dados da LINKAGE SECTION.
     */
    public void execute(SubroutineParameters params) {
        // MOVE 'SUB3' TO LF-D, LF-E, LF-F.
        params.setLfD(NEW_VALUE);
        params.setLfE(NEW_VALUE);
        params.setLfF(NEW_VALUE);
        // O 'GOBACK' é implícito com o retorno do método.
    }
}

/**
 * Serviço de aplicação principal para o programa COBOL SUB03.
 * <p>
 * Esta classe orquestra o fluxo de execução, simulando um programa chamador
 * (como SUB01) que invoca a lógica de negócio de SUB03.
 */
public class Sub03ApplicationService {

    private final Sub03DomainService sub03DomainService;

    /**
     * Construtor que inicializa os serviços de domínio necessários.
     */
    public Sub03ApplicationService() {
        this.sub03DomainService = new Sub03DomainService();
    }

    /**
     * Ponto de entrada que orquestra a execução do programa.
     * Este método simula o fluxo de um programa COBOL (ex: SUB01) que chama SUB03.
     */
    public void run() {
        // 1. Simula a preparação dos dados pelo programa chamador (SUB01).
        //    Os valores iniciais são arbitrários para demonstrar a modificação.
        SubroutineParameters params = new SubroutineParameters("AAAAA", "BBBBB", "CCCCC");

        System.out.println("Estado ANTES da chamada a SUB03:");
        System.out.println(params);
        System.out.println("------------------------------------");

        // 2. Executa a lógica de negócio de SUB03.
        //    Isto é o equivalente a 'CALL "SUB03" USING LF-D, LF-E, LF-F.'
        sub03DomainService.execute(params);

        // 3. Exibe o resultado após a execução.
        //    Os parâmetros foram modificados pela lógica de negócio.
        System.out.println("Estado DEPOIS da chamada a SUB03:");
        System.out.println(params);
    }

    /**
     * Método principal da aplicação Java.
     * A única responsabilidade é instanciar e iniciar o serviço de aplicação.
     *
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        Sub03ApplicationService app = new Sub03ApplicationService();
        app.run();
    }
}