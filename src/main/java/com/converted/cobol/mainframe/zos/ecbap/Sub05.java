package com.converted.cobol.mainframe.zos.ecbap;

/**
 * Representa os dados da LINKAGE SECTION do programa COBOL SUB05.
 * Esta classe atua como um Data Transfer Object (DTO) para passar parâmetros
 * de e para os serviços, mimetizando o comportamento de passagem de parâmetros
 * por referência do COBOL.
 */
class LinkageData {

    /**
     * Corresponde a: 01 LF-K PIC X(05).
     */
    private String k;

    /**
     * Corresponde a: 01 LF-L PIC X(05).
     */
    private String l;

    /**
     * Corresponde a: 01 LF-M PIC X(05).
     */
    private String m;

    /**
     * Construtor para inicializar os dados da Linkage Section.
     *
     * @param k Valor inicial para K.
     * @param l Valor inicial para L.
     * @param m Valor inicial para M.
     */
    public LinkageData(String k, String l, String m) {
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
        return String.format("K=%s, L=%s, M=%s", k, l, m);
    }
}

/**
 * Serviço de domínio que encapsula a lógica de negócio principal do programa SUB05.
 * A responsabilidade desta classe é isolar as regras de negócio puras,
 * tornando-as testáveis e independentes de I/O ou frameworks.
 */
class Sub05BusinessLogicService {

    /**
     * Executa a lógica de negócio central do programa SUB05.
     * Corresponde à instrução COBOL: MOVE 'SUB5' TO LF-K, LF-L, LF-M.
     * <p>
     * No COBOL, mover 'SUB5' para um campo PIC X(05) resulta em 'SUB5 '
     * (com preenchimento de espaço à direita). Este método replica esse comportamento.
     *
     * @param data O objeto contendo os dados da Linkage Section a serem modificados.
     */
    public void executeBusinessRule(LinkageData data) {
        // A constante 'SUB5' em um campo PIC X(05) é preenchida com espaços à direita.
        final String valueToMove = "SUB5 ";

        data.setK(valueToMove);
        data.setL(valueToMove);
        data.setM(valueToMove);
    }
}

/**
 * Serviço de aplicação principal para o programa COBOL SUB05.
 * Esta classe orquestra o fluxo de execução, coordenando a preparação dos dados,
 * a chamada à lógica de negócio e a apresentação dos resultados.
 * Ela atua como a camada mais externa da aplicação, análoga ao "driver" do programa COBOL.
 */
public class Sub05ApplicationService {

    private final Sub05BusinessLogicService businessLogicService;

    /**
     * Construtor que inicializa os serviços de domínio necessários.
     * Este é o local para injeção de dependência em aplicações mais complexas.
     */
    public Sub05ApplicationService() {
        this.businessLogicService = new Sub05BusinessLogicService();
    }

    /**
     * Orquestra a execução completa do fluxo de negócio do SUB05.
     * Este método é o equivalente moderno da PROCEDURE DIVISION.
     */
    public void run() {
        // 1. Preparação dos dados de entrada (simulando a chamada ao subprograma)
        // No COBOL, os campos da LINKAGE SECTION teriam valores definidos pelo programa chamador.
        // Aqui, instanciamos um objeto para representar esses dados.
        LinkageData linkageData = new LinkageData("INITK", "INITL", "INITM");

        // 2. Execução da lógica de negócio
        // Chamamos o serviço de domínio para aplicar as regras.
        businessLogicService.executeBusinessRule(linkageData);

        // 3. Apresentação do resultado
        // Corresponde à instrução COBOL: DISPLAY "In SUB05:After MOVE..."
        // A responsabilidade de I/O (saída no console) pertence ao serviço de aplicação.
        displayResults(linkageData);
    }

    /**
     * Exibe os resultados do processamento no console.
     * Isola a lógica de formatação e saída.
     *
     * @param data Os dados processados a serem exibidos.
     */
    private void displayResults(LinkageData data) {
        // Usamos System.out.printf para um controle de formatação similar ao DISPLAY do COBOL.
        // O COBOL DISPLAY concatena os campos com um espaço implícito.
        System.out.printf("In SUB05:After MOVE - Link fields: %s %s %s%n",
                data.getK(), data.getL(), data.getM());
    }

    /**
     * Ponto de entrada principal da aplicação Java.
     * A única responsabilidade do método main é instanciar o serviço de aplicação
     * e iniciar a execução, mantendo-o livre de qualquer lógica de negócio.
     *
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        Sub05ApplicationService app = new Sub05ApplicationService();
        app.run();
    }
}