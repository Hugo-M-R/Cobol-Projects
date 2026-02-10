// TODO: O método main aparenta conter lógica de negócio ou não delegar claramente para o serviço de aplicação (Sub01ApplicationService). Considere mover regras para serviços de aplicação/domínio e manter main como apenas bootstrap.
package com.converted.cobol.mainframe.zos.ecbap;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.StringJoiner;

// =================================================================================
// MAIN APPLICATION SERVICE (Orchestrator)
// =================================================================================

/**
 * Serviço de aplicação principal que refatora a lógica do programa COBOL SUB01.
 * Este serviço orquestra o fluxo de execução, simulando as chamadas a outros
 * subprogramas (SUB03 e SUB04) e gerenciando o estado que seria encontrado
 * na WORKING-STORAGE e LINKAGE SECTION.
 */
public class Sub01ApplicationService {

    private final Sub03Program sub03Program;
    private final SubprogramCallerService subprogramCallerService;
    private final Sub01WorkingStorage workingStorage;

    /**
     * Construtor que inicializa os serviços e programas dependentes.
     * Em um framework moderno, isso seria feito por injeção de dependência.
     */
    public Sub01ApplicationService() {
        this.sub03Program = new Sub03Program();
        this.subprogramCallerService = new SubprogramCallerService();
        this.workingStorage = new Sub01WorkingStorage();
    }

    /**
     * Ponto de entrada principal que executa a lógica de negócio do SUB01.
     * Este método corresponde à PROCEDURE DIVISION do programa COBOL.
     *
     * @param linkage O objeto contendo os dados da LINKAGE SECTION, que será
     *                modificado durante a execução para simular a passagem por referência.
     */
    public void run(Sub01Linkage linkage) {
        // COBOL: PROCEDURE DIVISION USING LF-A, LF-B, ...

        // COBOL: MOVE 'SUB1' TO LF-A, LF-B, LF-C, LF-D, LF-E, LF-F, LF-G.
        initializeLinkageFields(linkage);

        // COBOL: DISPLAY "In SUB01:Before static call: " ...
        displayState("In SUB01:Before static call", linkage);

        // COBOL: CALL 'SUB03' USING CF-D, CF-E, CF-F.
        performStaticCallToSub03();

        // COBOL: DISPLAY "In SUB01:Before static call - Link fields: " ...
        displayState("In SUB01:After static call - Link fields", linkage);

        // COBOL: DISPLAY "In SUB01: After static call WS fields: " ...
        displayWorkingStorageState("In SUB01: After static call WS fields");

        // COBOL: MOVE CF-D TO LF-D, MOVE CF-E TO LF-E, MOVE CF-F TO LF-F
        updateLinkageFromStaticCallResult(linkage);

        // COBOL: DISPLAY "In SUB01:After static call - After MOVE: " ...
        displayState("In SUB01:After static call - After MOVE", linkage);

        // COBOL: MOVE "SUB04" to G-PROG.
        // COBOL: CALL G-PROG USING LF-G.
        performDynamicCallToSub04(linkage);

        // COBOL: DISPLAY "In SUB01:After dynamic call: " ...
        displayState("In SUB01:After dynamic call", linkage);

        // COBOL: GOBACK. *> Control returned to MAIN
    }

    /**
     * Inicializa os campos da Linkage Section com o valor 'SUB1'.
     */
    private void initializeLinkageFields(Sub01Linkage linkage) {
        String value = "SUB1";
        linkage.setLfA(value);
        linkage.setLfB(value);
        linkage.setLfC(value);
        linkage.setLfD(value);
        linkage.setLfE(value);
        linkage.setLfF(value);
        linkage.setLfG(value);
    }

    /**
     * Executa a chamada estática para o Sub03Program, passando o estado interno
     * (Working Storage) para ser modificado.
     */
    private void performStaticCallToSub03() {
        sub03Program.execute(this.workingStorage);
    }

    /**
     * Atualiza os campos da Linkage Section com os resultados retornados da chamada ao SUB03.
     */
    private void updateLinkageFromStaticCallResult(Sub01Linkage linkage) {
        linkage.setLfD(workingStorage.getCfD());
        linkage.setLfE(workingStorage.getCfE());
        linkage.setLfF(workingStorage.getCfF());
    }

    /**
     * Prepara e executa a chamada dinâmica para o programa definido em G-PROG (SUB04).
     */
    private void performDynamicCallToSub04(Sub01Linkage linkage) {
        workingStorage.setgProg("SUB04");
        // Passamos o objeto de linkage inteiro para que o subprograma possa modificar o campo específico (LF-G).
        subprogramCallerService.call(workingStorage.getgProg(), linkage);
    }

    /**
     * Exibe o estado atual dos campos da Linkage Section, simulando a instrução DISPLAY.
     */
    private void displayState(String message, Sub01Linkage linkage) {
        System.out.println(message + ": " + linkage.toString());
    }

    /**
     * Exibe o estado atual dos campos da Working Storage, simulando a instrução DISPLAY.
     */
    private void displayWorkingStorageState(String message) {
        String wsState = new StringJoiner(", ")
            .add("CF-D=" + workingStorage.getCfD())
            .add("CF-E=" + workingStorage.getCfE())
            .add("CF-F=" + workingStorage.getCfF())
            .toString();
        System.out.println(message + ": " + wsState);
    }

    /**
     * Método main para simular um programa chamador (ex: MAINPGM).
     * Ele configura os dados de entrada (Linkage) e invoca o serviço de aplicação,
     * demonstrando como o subprograma SUB01 se comportaria em um ambiente real.
     */
    public static void main(String[] args) {
        // 1. Simula um programa principal (MAINPGM) preparando os dados para chamar SUB01.
        Sub01Linkage linkageFromMain = new Sub01Linkage();
        linkageFromMain.setLfA("MAIN-A");
        linkageFromMain.setLfB("MAIN-B");
        linkageFromMain.setLfC("MAIN-C");
        linkageFromMain.setLfD("MAIN-D");
        linkageFromMain.setLfE("MAIN-E");
        linkageFromMain.setLfF("MAIN-F");
        linkageFromMain.setLfG("MAIN-G");

        System.out.println("--- Calling SUB01 from simulated MAINPGM ---");
        System.out.println("Initial state in MAINPGM: " + linkageFromMain);
        System.out.println();

        // 2. Instancia e executa o serviço que representa SUB01.
        Sub01ApplicationService app = new Sub01ApplicationService();
        app.run(linkageFromMain);

        System.out.println();
        System.out.println("--- Returned to simulated MAINPGM from SUB01 ---");
        System.out.println("Final state in MAINPGM: " + linkageFromMain);
    }

    /**
     * Classe interna que representa a WORKING-STORAGE SECTION do programa SUB01.
     * Encapsula o estado interno do serviço.
     */
    private static class Sub01WorkingStorage {
        // COBOL: 01 CALLING-FLDS.
        // COBOL:    05 CF-D PIC X(05).
        private String cfD = CobolUtils.picX("", 5);
        // COBOL:    05 CF-E PIC X(05).
        private String cfE = CobolUtils.picX("", 5);
        // COBOL:    05 CF-F PIC X(05).
        private String cfF = CobolUtils.picX("", 5);
        // COBOL:    05 G-PROG PIC X(05).
        private String gProg = CobolUtils.picX("", 5);

        public String getCfD() { return cfD; }
        public void setCfD(String cfD) { this.cfD = CobolUtils.picX(cfD, 5); }
        public String getCfE() { return cfE; }
        public void setCfE(String cfE) { this.cfE = CobolUtils.picX(cfE, 5); }
        public String getCfF() { return cfF; }
        public void setCfF(String cfF) { this.cfF = CobolUtils.picX(cfF, 5); }
        public String getgProg() { return gProg; }
        public void setgProg(String gProg) { this.gProg = CobolUtils.picX(gProg, 5); }
    }
}

// =================================================================================
// DOMAIN AND INFRASTRUCTURE CLASSES
// =================================================================================

/**
 * Representa a LINKAGE SECTION do programa SUB01.
 * Este objeto atua como um DTO (Data Transfer Object) mutável, permitindo que
 * o serviço de aplicação modifique seus valores, simulando a passagem de
 * parâmetros por referência do COBOL.
 */
class Sub01Linkage {
    private String lfA; // COBOL: 01 LF-A PIC X(05).
    private String lfB; // COBOL: 01 LF-B PIC X(05).
    private String lfC; // COBOL: 01 LF-C PIC X(05).
    private String lfD; // COBOL: 01 LF-D PIC X(05).
    private String lfE; // COBOL: 01 LF-E PIC X(05).
    private String lfF; // COBOL: 01 LF-F PIC X(05).
    private String lfG; // COBOL: 01 LF-G PIC X(05).

    public String getLfA() { return lfA; }
    public void setLfA(String lfA) { this.lfA = CobolUtils.picX(lfA, 5); }
    public String getLfB() { return lfB; }
    public void setLfB(String lfB) { this.lfB = CobolUtils.picX(lfB, 5); }
    public String getLfC() { return lfC; }
    public void setLfC(String lfC) { this.lfC = CobolUtils.picX(lfC, 5); }
    public String getLfD() { return lfD; }
    public void setLfD(String lfD) { this.lfD = CobolUtils.picX(lfD, 5); }
    public String getLfE() { return lfE; }
    public void setLfE(String lfE) { this.lfE = CobolUtils.picX(lfE, 5); }
    public String getLfF() { return lfF; }
    public void setLfF(String lfF) { this.lfF = CobolUtils.picX(lfF, 5); }
    public String getLfG() { return lfG; }
    public void setLfG(String lfG) { this.lfG = CobolUtils.picX(lfG, 5); }

    @Override
    public String toString() {
        return String.join(", ", lfA, lfB, lfC, lfD, lfE, lfF, lfG);
    }
}

/**
 * Simulação do subprograma SUB03, que é chamado estaticamente.
 * Este é um serviço de domínio que encapsula a lógica de negócio de SUB03.
 */
class Sub03Program {
    /**
     * Simula a execução de SUB03, que recebe campos da Working-Storage de SUB01
     * e os modifica.
     * @param workingStorage O objeto de estado interno de SUB01.
     */
    public void execute(Sub01ApplicationService.Sub01WorkingStorage workingStorage) {
        workingStorage.setCfD("SUB3D");
        workingStorage.setCfE("SUB3E");
        workingStorage.setCfF("SUB3F");
    }
}

/**
 * Interface que representa um subprograma COBOL que pode ser chamado dinamicamente.
 */
interface CobolProgram {
    /**
     * Executa a lógica do subprograma.
     * @param params Os parâmetros da LINKAGE SECTION passados pelo chamador.
     */
    void execute(Object... params);
}

/**
 * Simulação do subprograma SUB04, que implementa a interface de programa dinâmico.
 */
class Sub04Program implements CobolProgram {
    @Override
    public void execute(Object... params) {
        // COBOL: CALL G-PROG USING LF-G.
        // O subprograma espera receber o objeto de linkage para modificar o campo LF-G.
        if (params.length > 0 && params[0] instanceof Sub01Linkage) {
            Sub01Linkage linkage = (Sub01Linkage) params[0];
            linkage.setLfG("SUB4");
        } else {
            throw new IllegalArgumentException("SUB04 foi chamado com parâmetros inválidos.");
        }
    }
}

/**
 * Serviço de domínio (ou infraestrutura) que simula a instrução de chamada dinâmica (CALL variable).
 * Ele mantém um registro de programas que podem ser chamados por nome.
 */
class SubprogramCallerService {
    private final Map<String, CobolProgram> programRegistry = new HashMap<>();

    public SubprogramCallerService() {
        // Registra os programas dinamicamente chamáveis conhecidos.
        programRegistry.put("SUB04", new Sub04Program());
    }

    /**
     * Localiza e executa um programa pelo seu nome.
     * @param programName O nome do programa a ser chamado (ex: "SUB04").
     * @param params Os parâmetros a serem passados para a LINKAGE SECTION do programa chamado.
     */
    public void call(String programName, Object... params) {
        CobolProgram program = programRegistry.get(programName.trim());
        if (program != null) {
            program.execute(params);
        } else {
            throw new IllegalStateException("Programa dinâmico não encontrado: " + programName);
        }
    }
}

/**
 * Classe utilitária para operações comuns que mimetizam o comportamento do COBOL.
 */
final class CobolUtils {
    private CobolUtils() {} // Previne instanciação

    /**
     * Formata uma string para um comprimento fixo, preenchendo com espaços à direita
     * ou truncando, para simular o comportamento de um campo COBOL PIC X(n).
     * @param input A string de entrada.
     * @param length O comprimento desejado.
     * @return A string formatada.
     */
    public static String picX(String input, int length) {
        if (input == null) {
            input = "";
        }
        if (input.length() == length) {
            return input;
        }
        if (input.length() > length) {
            return input.substring(0, length);
        }
        char[] padding = new char[length - input.length()];
        Arrays.fill(padding, ' ');
        return input + new String(padding);
    }
}