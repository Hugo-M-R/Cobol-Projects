package com.converted.cobol.mainframe.zos.ecbap;

/**
 * Convertido de: SUB04
 * This class simulates the COBOL subroutine SUB04, which modifies a
 * parameter passed to it from a calling program.
 */
public class Sub04 {

    // COBOL: WORKING-STORAGE SECTION.
    // Esta seção está vazia no programa COBOL.

    /**
     * Construtor da classe Sub04.
     */
    public Sub04() {
        // A lógica de inicialização, se necessária, iria aqui.
    }

    /**
     * Este método simula o ambiente de execução do programa chamador (ex: SUB01)
     * para demonstrar a funcionalidade da lógica convertida de SUB04.
     * Em um cenário real, o método procedureDivision seria chamado por outra classe Java.
     */
    public void run() {
        // COBOL: LINKAGE SECTION. 01 LF-G PIC X(05).
        // Simula o parâmetro LF-G. Em COBOL, esta seria uma área de memória de 5 bytes
        // passada pelo programa chamador. Usamos StringBuilder para simular a passagem
        // por referência de uma string, permitindo sua modificação.
        StringBuilder lfG = new StringBuilder("START"); // Valor inicial do programa chamador

        System.out.println("Valor de LF-G antes da chamada a SUB04: '" + lfG + "'");

        // A chamada a seguir é o equivalente a `CALL 'SUB04' USING LF-G.` em COBOL.
        procedureDivision(lfG);

        System.out.println("Valor de LF-G depois da chamada a SUB04: '" + lfG + "'");
    }

    /**
     * Este método contém a lógica direta da PROCEDURE DIVISION de SUB04.
     * Ele modifica o parâmetro que lhe é passado.
     *
     * CÓDIGO COBOL ORIGINAL:
     * PROCEDURE DIVISION USING LF-G.
     *     MOVE 'SUB4' TO LF-G.
     *     GOBACK.
     *
     * @param lfG Um StringBuilder mutável representando o parâmetro LF-G PIC X(05).
     */
    private void procedureDivision(StringBuilder lfG) {
        // COBOL: MOVE 'SUB4' TO LF-G.
        // A instrução MOVE para campos alfanuméricos justifica à esquerda e preenche
        // com espaços à direita. 'SUB4' movido para um campo PIC X(05) torna-se 'SUB4 '.
        String valueToMove = "SUB4 ";

        // Limpa o conteúdo existente e define o novo valor.
        lfG.setLength(0);
        lfG.append(valueToMove);

        // COBOL: GOBACK.
        // Em Java, isso é equivalente a retornar do método.
    }

    /**
     * Ponto de entrada da aplicação Java.
     * Cria uma instância da classe e chama o método run.
     * @param args Argumentos da linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        new Sub04().run();
    }
}