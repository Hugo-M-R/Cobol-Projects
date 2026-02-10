package com.converted.cobol.mainframe.zos.ecbap;

/**
 * Serviço de aplicação principal que orquestra a execução da lógica
 * portada do programa COBOL SUB04.
 * <p>
 * Este serviço simula o ambiente de um programa chamador (como SUB01)
 * que passa um campo de dados (Linkage Field) para o SUB04, que por sua vez
 * o modifica.
 */
public class Sub04ApplicationService {

    private final SubroutineLogicService logicService;

    /**
     * Construtor que inicializa os serviços de domínio necessários.
     */
    public Sub04ApplicationService() {
        this.logicService = new SubroutineLogicService();
    }

    /**
     * Ponto de entrada para a execução da aplicação.
     * Este método deve ser chamado para iniciar o processo.
     *
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        // Apenas instancia e executa o serviço de aplicação,
        // mantendo o main livre de regras de negócio.
        new Sub04ApplicationService().run();
    }

    /**
     * Orquestra o fluxo de alto nível da aplicação, simulando a chamada
     * e o retorno do subprograma COBOL.
     */
    public void run() {
        System.out.println("--- Iniciando simulação do programa SUB04 ---");

        // 1. Simula o estado do campo na LINKAGE SECTION antes da chamada.
        // No COBOL, SUB01 passaria uma área de memória para LF-G.
        // Aqui, criamos um Value Object para representar esse dado.
        LinkageField linkageFieldBefore = new LinkageField("START"); // Valor inicial hipotético
        System.out.println("Valor de LF-G ANTES da chamada a SUB04: [" + linkageFieldBefore.value() + "]");

        // 2. Executa a lógica de negócio do subprograma.
        // O serviço de domínio é responsável por aplicar a regra.
        LinkageField linkageFieldAfter = logicService.executeSubroutineLogic();

        // 3. Exibe o resultado.
        // No COBOL, o controle retornaria para SUB01, que veria o valor de LF-G modificado.
        System.out.println("Valor de LF-G APÓS o retorno de SUB04:  [" + linkageFieldAfter.value() + "]");

        System.out.println("--- Simulação do programa SUB04 finalizada ---");
    }
}

/**
 * Serviço de domínio que encapsula a lógica de negócio pura do subprograma SUB04.
 * <p>
 * A responsabilidade desta classe é executar a regra de negócio central,
 * isolada de qualquer orquestração ou detalhes de I/O.
 */
class SubroutineLogicService {

    /**
     * Executa a lógica principal do SUB04.
     * <p>
     * <b>Origem COBOL:</b>
     * <pre>
     * PROCEDURE DIVISION USING LF-G.
     *     MOVE 'SUB4' TO LF-G.
     *     GOBACK.
     * </pre>
     *
     * @return Um novo {@link LinkageField} contendo o valor resultante da operação.
     */
    public LinkageField executeSubroutineLogic() {
        // A lógica é simplesmente atribuir o valor 'SUB4' ao campo.
        return new LinkageField("SUB4");
    }
}

/**
 * Value Object que representa o campo de dados da LINKAGE SECTION.
 * <p>
 * <b>Origem COBOL:</b>
 * <pre>
 * LINKAGE SECTION.
 * 01  LF-G     PIC X(05).
 * </pre>
 * <p>
 * Usamos um {@code record} do Java para criar um objeto de valor imutável,
 * garantindo que o estado não possa ser alterado acidentalmente.
 * O construtor canônico garante que o valor sempre terá 5 caracteres,
 * preenchendo com espaços ou truncando, conforme o comportamento do COBOL.
 *
 * @param value O conteúdo do campo.
 */
record LinkageField(String value) {

    private static final int FIELD_LENGTH = 5;

    /**
     * Construtor canônico que normaliza o valor para sempre ter 5 caracteres,
     * simulando o comportamento de um campo {@code PIC X(05)}.
     *
     * @param value O valor a ser atribuído.
     */
    public LinkageField {
        if (value == null) {
            // Atribui espaços em branco se o valor for nulo, comportamento comum em COBOL.
            value = " ".repeat(FIELD_LENGTH);
        }

        if (value.length() > FIELD_LENGTH) {
            // Trunca o valor se for maior que o tamanho definido.
            value = value.substring(0, FIELD_LENGTH);
        } else {
            // Preenche com espaços à direita se for menor.
            value = String.format("%-" + FIELD_LENGTH + "s", value);
        }
    }
}