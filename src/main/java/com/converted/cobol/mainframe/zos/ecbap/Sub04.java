package com.converted.cobol.mainframe.zos.ecbap;

import java.util.Objects;

/**
 * Serviço de aplicação principal que simula a execução do programa COBOL SUB04.
 * <p>
 * O programa COBOL original é uma sub-rotina que recebe um campo de 5 caracteres
 * e o modifica com o valor 'SUB4'. Este serviço de aplicação orquestra essa
 * simulação, demonstrando a separação de responsabilidades conforme as boas
 * práticas de Orientação a Objetos e DDD Light.
 */
public class Sub04ApplicationService {

    private final SubroutineLogicService subroutineLogicService;

    /**
     * Construtor que inicializa os serviços de domínio necessários.
     * A injeção de dependência seria usada em um framework real.
     */
    public Sub04ApplicationService() {
        this.subroutineLogicService = new SubroutineLogicService();
    }

    /**
     * Orquestra o fluxo de alto nível, simulando a chamada da sub-rotina COBOL.
     * Este método corresponde ao ponto de entrada do programa que chamaria SUB04.
     */
    public void run() {
        // 1. Simula a preparação dos dados no programa chamador (ex: SUB01)
        // Corresponde a ter '01 LF-G PIC X(05).' na WORKING-STORAGE do chamador.
        LinkageData lfG = new LinkageData(5, "INIT ");
        System.out.println("Iniciando simulação do SUB04...");
        System.out.println("Valor de LF-G antes da chamada: [" + lfG.getValue() + "]");

        // 2. Simula a chamada 'CALL 'SUB04' USING LF-G.'
        // A lógica de negócio é delegada a um serviço de domínio.
        subroutineLogicService.execute(lfG);

        // 3. Simula o retorno do controle (GOBACK) para o programa chamador.
        // O programa chamador agora vê o valor modificado em LF-G.
        System.out.println("Valor de LF-G após a chamada:  [" + lfG.getValue() + "]");
        System.out.println("Simulação concluída.");
    }

    /**
     * Ponto de entrada da aplicação Java.
     * Apenas instancia e executa o serviço de aplicação.
     * Nenhuma lógica de negócio deve ser colocada aqui.
     *
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        new Sub04ApplicationService().run();
    }
}

/**
 * Representa os dados da LINKAGE SECTION, passados entre programas.
 * <p>
 * Esta classe encapsula um campo de tamanho fixo, simulando o comportamento
 * de um campo COBOL 'PIC X'. É intencionalmente mutável para refletir como
 * as sub-rotinas COBOL modificam os dados passados "por referência".
 * Corresponde a: {@code 01 LF-G PIC X(05).}
 */
class LinkageData {
    private final int length;
    private String value;

    /**
     * Cria uma nova instância de LinkageData com um valor inicial.
     *
     * @param length O tamanho fixo do campo.
     * @param initialValue O valor inicial (será ajustado para o tamanho fixo).
     */
    public LinkageData(int length, String initialValue) {
        if (length <= 0) {
            throw new IllegalArgumentException("O tamanho deve ser positivo.");
        }
        this.length = length;
        this.setValue(initialValue);
    }

    /**
     * Obtém o valor atual do campo.
     *
     * @return O valor atual, sempre com o tamanho fixo definido.
     */
    public String getValue() {
        return value;
    }

    /**
     * Define um novo valor para o campo, aplicando as regras de preenchimento
     * e truncamento do COBOL para campos 'PIC X'.
     * <p>
     * Corresponde à semântica da instrução 'MOVE'.
     *
     * @param newValue O novo valor a ser definido.
     */
    public void setValue(String newValue) {
        String safeValue = Objects.requireNonNullElse(newValue, "");
        if (safeValue.length() > this.length) {
            // Trunca se o novo valor for maior
            this.value = safeValue.substring(0, this.length);
        } else {
            // Preenche com espaços à direita se for menor
            this.value = String.format("%-" + this.length + "s", safeValue);
        }
    }

    @Override
    public String toString() {
        return "LinkageData{" +
               "length=" + length +
               ", value='" + value + '\'' +
               '}';
    }
}

/**
 * Serviço de domínio que encapsula a lógica de negócio da PROCEDURE DIVISION.
 * <p>
 * Neste caso, a lógica é extremamente simples, mas a separação em um serviço
 * de domínio promove um design limpo e testável, isolando as regras de negócio
 * da orquestração do fluxo.
 */
class SubroutineLogicService {

    /**
     * Executa a lógica principal da sub-rotina SUB04.
     * <p>
     * Corresponde ao parágrafo: {@code PROCEDURE DIVISION USING LF-G.}
     *
     * @param dataToModify O objeto de dados da Linkage Section a ser modificado.
     */
    public void execute(LinkageData dataToModify) {
        // Corresponde a: MOVE 'SUB4' TO LF-G.
        dataToModify.setValue("SUB4");
    }
}