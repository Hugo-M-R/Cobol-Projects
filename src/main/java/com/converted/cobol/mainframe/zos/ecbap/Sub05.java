package com.converted.cobol.mainframe.zos.ecbap;

import java.util.StringJoiner;

/**
 * Serviço de aplicação principal que orquestra a execução da lógica
 * portada do programa COBOL SUB05.
 * <p>
 * Este serviço simula um programa chamador que prepara os parâmetros,
 * invoca a lógica de negócio e exibe o resultado.
 */
public class Sub05ApplicationService {

    private final ParameterUpdateService parameterUpdateService;

    /**
     * Constrói o serviço de aplicação, inicializando os serviços de domínio necessários.
     */
    public Sub05ApplicationService() {
        this.parameterUpdateService = new ParameterUpdateService();
    }

    /**
     * Ponto de entrada para a execução da lógica de negócio.
     * Orquestra as etapas de preparação de dados, execução da regra de negócio
     * e exibição do resultado, espelhando o fluxo de uma chamada ao subprograma COBOL.
     */
    public void run() {
        // Simula os dados que seriam passados pelo programa chamador para a LINKAGE SECTION.
        LinkageParameters params = new LinkageParameters("AAAAA", "BBBBB", "CCCCC");
        System.out.println("In Java caller: Before call - Link fields: " + params);

        // Invoca o serviço de domínio que contém a lógica de negócio do SUB05.
        // Corresponde a 'CALL 'SUB05' USING LF-K, LF-L, LF-M.'
        parameterUpdateService.updateParameters(params);

        // A lógica dentro do serviço modificou o objeto 'params', simulando a passagem
        // por referência do COBOL.
        // Corresponde a 'DISPLAY "In SUB05:After MOVE..."'
        System.out.println("In SUB05:After MOVE - Link fields: " + params);
    }

    /**
     * Método principal da aplicação.
     * Apenas instancia e executa o serviço de aplicação, mantendo-se livre de
     * qualquer lógica de negócio.
     *
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        new Sub05ApplicationService().run();
    }
}

/**
 * Serviço de domínio que encapsula a lógica de negócio principal do programa COBOL SUB05.
 * <p>
 * A responsabilidade desta classe é aplicar a regra de negócio específica
 * (modificar os parâmetros de entrada) de forma isolada.
 */
class ParameterUpdateService {

    /**
     * Aplica a lógica de negócio do programa SUB05 aos parâmetros fornecidos.
     * <p>
     * Corresponde diretamente à PROCEDURE DIVISION do programa COBOL.
     * A lógica é: MOVE 'SUB5' TO LF-K, LF-L, LF-M.
     *
     * @param params O objeto contendo os dados da LINKAGE SECTION a serem modificados.
     */
    public void updateParameters(LinkageParameters params) {
        // O literal 'SUB5' em um campo PIC X(05) é preenchido com um espaço à direita.
        final String valueToMove = String.format("%-5s", "SUB5");

        params.setLfK(valueToMove);
        params.setLfL(valueToMove);
        params.setLfM(valueToMove);
    }
}

/**
 * Representa a estrutura de dados da LINKAGE SECTION do programa COBOL SUB05.
 * <p>
 * Esta classe atua como um Data Transfer Object (DTO) ou um Value