// TODO: O método main aparenta conter lógica de negócio ou não delegar claramente para o serviço de aplicação (Sub01ApplicationService). Considere mover regras para serviços de aplicação/domínio e manter main como apenas bootstrap.
package com.converted.cobol.mainframe.zos.ecbap;

import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Serviço de aplicação principal que orquestra a lógica convertida do programa COBOL SUB01.
 * Este serviço gerencia o fluxo de chamadas para outros subprogramas (simulados como serviços)
 * e manipula os dados passados através da Linkage Section.
 *
 * @author Especialista em Refatoração COBOL para Java
 * @version 21
 */
public class Sub01ApplicationService {

    private final Sub03Service sub03Service;
    private final Map<String, Consumer<Sub01Linkage>> subprogramRegistry;

    /**
     * Constrói o serviço de aplicação, inicializando suas dependências.
     * As dependências representam os programas que SUB01 chama.
     */
    public Sub01ApplicationService() {
        this.sub03Service = new Sub03Service();
        // Simula a capacidade de chamada dinâmica do COBOL.
        // O programa "SUB04" é registrado e pode ser invocado pelo nome.
        this.subprogramRegistry = Map.of(
            "SUB04", new Sub04Service()::execute
        );
    }

    /**
     * Ponto de entrada principal para a lógica de negócio, análogo à PROCEDURE DIVISION.
     * Orquestra a execução do fluxo do subprograma SUB01.
     *
     * @param linkageData O objeto que representa a LINKAGE SECTION, permitindo a
     *                    passagem de dados por referência (estado compartilhado).
     */
    public void run(Sub01Linkage linkageData) {
        // WORKING-STORAGE SECTION é instanciada aqui, representando o estado local do programa.
        WorkingStorage ws = new WorkingStorage();

        // PROCEDURE DIVISION USING LF-A, LF-B, LF-C, LF-D, LF-E, LF-F, LF-G.
        // MOVE 'SUB1' TO LF-A, LF-B, LF-C, LF-D, LF-E, LF-F, LF-G.
        initializeParameters(linkageData);

        // DISPLAY "In SUB01:Before static call: " LF-A, LF-B, LF-C, LF-D, LF-E, LF-F, LF-G.
        System.out.println("In SUB01:Before static call: " + linkageData);

        // CALL 'SUB03' USING CF-D, CF-E, CF-F.
        performStaticCallToSub03(ws);

        // DISPLAY "In SUB01:Before static call - Link fields: " LF-A, LF-B, LF-C, LF-D, LF-E, LF-F, LF-G.
        System.out.println("In SUB01:Before static call - Link fields: " + linkageData);

        // DISPLAY "In SUB01: After static call WS fields: " CF-D, " ", CF-E, " ", CF-F.
        System.out.printf("In SUB01: After static call WS fields: %s %s %s%n",
            ws.cfD, ws.cfE, ws.cfF);

        // MOVE CF-D TO LF-D
        // MOVE CF-E TO LF-E
        // MOVE CF-F TO LF-F
        updateLinkageFromWorkingStorage(linkageData, ws);

        // DISPLAY "In SUB01:After static call - After MOVE: " LF-A, LF-B, LF-C, LF-D, LF-E, LF-F, LF-G.
        System.out.println("In SUB01:After static call - After MOVE: " + linkageData);

        // MOVE "SUB04" to G-PROG.
        // CALL G-PROG USING LF-G.
        performDynamicCall(linkageData, ws);

        // DISPLAY "In SUB01:After dynamic call: " LF-A, LF-B, LF-C, LF-D, LF-E, LF-F, LF-G.
        System.out.println("In SUB01:After dynamic call: " + linkageData);

        // GOBACK. *> Control returned to MAIN
        // O retorno do método `run` equivale ao GOBACK.
    }

    /**
     * Simula a instrução MOVE inicial que define todos os parâmetros da Linkage.
     * @param linkageData O objeto de dados a ser modificado.
     */
    private void initializeParameters(Sub01Linkage linkageData) {
        String initialValue = "SUB1 "; // PIC X(05)
        linkageData.setLfA(initialValue);
        linkageData.setLfB(initialValue);
        linkageData.setLfC(initialValue);
        linkageData.setLfD(initialValue);
        linkageData.setLfE(initialValue);
        linkageData.setLfF(initialValue);
        linkageData.setLfG(initialValue);
    }

    /**
     * Encapsula a chamada estática para o subprograma SUB03.
     * @param ws O estado local (Working Storage) que será passado para SUB03.
     */
    private void performStaticCallToSub03(WorkingStorage ws) {
        sub03Service.execute(ws);
    }

    /**
     * Atualiza os dados da Linkage com os resultados obtidos da chamada a SUB03.
     * @param linkageData O objeto de dados da Linkage a ser atualizado.
     * @param ws O estado local (Working Storage) contendo os novos valores.
     */
    private void updateLinkageFromWorkingStorage(Sub01Linkage linkageData, WorkingStorage ws) {
        linkageData.setLfD(ws.cfD);
        linkageData.setLfE(ws.cfE);
        linkageData.setLfF(ws.cfF);
    }

    /**
     * Encapsula a chamada dinâmica a um subprograma (neste caso, SUB04).
     * @param linkageData O objeto de dados da Linkage, parte do qual será passado.
     * @param ws O estado local (Working Storage) que determina qual programa chamar.
     */
    private void performDynamicCall(Sub01Linkage linkageData, WorkingStorage ws) {
        // MOVE "SUB04" to G-PROG.
        ws.gProg = "SUB04";

        // CALL G-PROG USING LF-G.
        Consumer<Sub01Linkage> programToCall = subprogramRegistry.get(ws.gProg);
        if (programToCall != null) {
            programToCall.accept(linkageData);
        } else {
            // Em uma aplicação real, um tratamento de erro mais robusto seria necessário.
            System.err.println("ERRO: Programa dinâmico não encontrado: " + ws.gProg);
        }
    }

    /**
     * Ponto de entrada da aplicação Java (JVM).
     * Simula um programa COBOL "MAINPGM" que chama o subprograma "SUB01".
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        // 1. Instanciar o serviço de aplicação.
        Sub01ApplicationService app = new Sub01ApplicationService();

        // 2. Preparar os dados que seriam passados de MAINPGM para SUB01.
        Sub01Linkage linkageFromMain = new Sub01Linkage(
            "MAIN ", "MAIN ", "MAIN ", "MAIN ", "MAIN ", "MAIN ", "MAIN "
        );

        System.out.println("--- CALLING SUB01 FROM MAINPGM ---");
        System.out.println("State before calling SUB01: " + linkageFromMain);
        System.out.println("------------------------------------");

        // 3. Chamar o método `run` que contém a lógica de SUB01.
        app.run(linkageFromMain);

        System.out.println("------------------------------------");
        System.out.println("State after returning to MAINPGM: " + linkageFromMain);
        System.out.println("--- END OF EXECUTION ---");
    }

    /**
     * Representa a WORKING-STORAGE SECTION do programa SUB01.
     * Contém as variáveis locais usadas durante a execução do programa.
     * É uma classe interna estática porque seu estado é transitório para cada execução de `run`.
     */
    private static class WorkingStorage {
        // 01  CALLING-FLDS.
        //     05  CF-D     PIC X(05).
        //     05  CF-E     PIC X(05).
        //     05  CF-F     PIC X(05).
        //     05 G-PROG    PIC X(05).
        String cfD = " ".repeat(5);
        String cfE = " ".repeat(5);
        String cfF = " ".repeat(5);
        String gProg = " ".repeat(5);
    }
}

/**
 * Representa os dados passados para/de SUB01 através da LINKAGE SECTION.
 * Esta classe é um Value Object / DTO (Data Transfer Object) mutável para simular
 * o comportamento de passagem por referência do COBOL, onde o subprograma pode
 * modificar os dados do programa chamador.
 */
class Sub01Linkage {
    // 01  LF-A     PIC X(05).
    private String lfA;
    // 01  LF-B     PIC X(05).
    private String lfB;
    // 01  LF-C     PIC X(05).
    private String lfC;
    // 01  LF-D     PIC X(05).
    private String lfD;
    // 01  LF-E     PIC X(05).
    private String lfE;
    // 01  LF-F     PIC X(05).
    private String lfF;
    // 01  LF-G     PIC X(05).
    private String lfG;

    public Sub01Linkage(String lfA, String lfB, String lfC, String lfD, String lfE, String lfF, String lfG) {
        this.lfA = lfA;
        this.lfB = lfB;
        this.lfC = lfC;
        this.lfD = lfD;
        this.lfE = lfE;
        this.lfF = lfF;
        this.lfG = lfG;
    }

    // Getters e Setters para permitir a modificação pelo serviço
    public String getLfA() { return lfA; }
    public void setLfA(String lfA) { this.lfA = lfA; }
    public String getLfB() { return lfB; }
    public void setLfB(String lfB) { this.lfB = lfB; }
    public String getLfC() { return lfC; }
    public void setLfC(String lfC) { this.lfC = lfC; }
    public String getLfD() { return lfD; }
    public void setLfD(String lfD) { this.lfD = lfD; }
    public String getLfE() { return lfE; }
    public void setLfE(String lfE) { this.lfE = lfE; }
    public String getLfF() { return lfF; }
    public void setLfF(String lfF) { this.lfF = lfF; }
    public String getLfG() { return lfG; }
    public void setLfG(String lfG) { this.lfG = lfG; }

    @Override
    public String toString() {
        return String.format("A=%s B=%s C=%s D=%s E=%s F=%s G=%s", lfA, lfB, lfC, lfD, lfE, lfF, lfG);
    }
}

/**
 * Serviço de domínio que simula o subprograma COBOL 'SUB03'.
 * A lógica de negócio que estaria em SUB03 é encapsulada aqui.
 * Este serviço modifica o estado da Working Storage que lhe é passada,
 * simulando a chamada `CALL 'SUB03' USING CF-D, CF-E, CF-F`.
 */
class Sub03Service {
    /**
     * Executa a lógica de negócio de SUB03.
     * @param ws A Working Storage do programa chamador (SUB01), que será modificada.
     */
    public void execute(Sub01ApplicationService.WorkingStorage ws) {
        // Simula a lógica de SUB03, que modifica os campos passados.
        ws.cfD = "SUB3 ";
        ws.cfE = "SUB3 ";
        ws.cfF = "SUB3 ";
    }
}

/**
 * Serviço de domínio que simula o subprograma COBOL 'SUB04'.
 * A lógica de negócio que estaria em SUB04 é encapsulada aqui.
 * Este serviço modifica o estado da Linkage Section que lhe é passada,
 * simulando a chamada `CALL G-PROG USING LF-G`.
 */
class Sub04Service {
    /**
     * Executa a lógica de negócio de SUB04.
     * @param linkageData O objeto de dados da Linkage do chamador, que será modificado.
     */
    public void execute(Sub01Linkage linkageData) {
        // Simula a lógica de SUB04, que modifica o campo LF-G.
        linkageData.setLfG("SUB4 ");
    }
}