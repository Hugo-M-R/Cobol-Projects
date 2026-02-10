package com.converted.cobol.mainframe.zos.ecbap;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Serviço de aplicação principal para o programa COBOL SUB02.
 * Orquestra a execução, simulando um programa principal que chama a lógica de SUB02.
 */
public class Sub02ApplicationService {

    private final Sub02DomainService sub02Service;

    /**
     * Constrói o serviço de aplicação, inicializando suas dependências.
     * Em um aplicativo real, isso seria feito por um framework de injeção de dependência.
     */
    public Sub02ApplicationService() {
        SubProgramDispatcher dispatcher = new SubProgramDispatcher();
        this.sub02Service = new Sub02DomainService(dispatcher);
    }

    /**
     * Ponto de entrada que executa o fluxo de negócio.
     * Este método simula um programa COBOL "MAIN" que chama "SUB02",
     * configurando os parâmetros iniciais e exibindo o resultado final.
     */
    public void run() {
        System.out.println("--- Main program starting ---");

        // Simula os dados que o programa principal (MAIN) passaria para SUB02.
        // COBOL equivalent in a calling program:
        // 01 MAIN-LINK-FIELDS.
        //    05 MAIN-H PIC X(05) VALUE 'MAINH'.
        //    05 MAIN-I PIC X(05) VALUE 'MAINI'.
        //    05 MAIN-J PIC X(05) VALUE 'MAINJ'.
        // ...
        // CALL 'SUB02' USING MAIN-H, MAIN-I, MAIN-J.
        LinkageParameters paramsFromMain = new LinkageParameters("MAINH", "MAINI", "MAINJ");

        System.out.println("Main program: Before calling SUB02, parameters are: " + paramsFromMain);
        System.out.println("=====================================================");

        // Executa a lógica de negócio do SUB02.
        sub02Service.execute(paramsFromMain);

        System.out.println("=====================================================");
        // Após o retorno do SUB02, verifica se os parâmetros foram modificados,
        // o que simula o comportamento de "pass-by-reference" do COBOL.
        System.out.println("Main program: After returning from SUB02, parameters are now: " + paramsFromMain);
        System.out.println("--- Main program finished ---");
    }

    /**
     * O ponto de entrada da aplicação Java.
     * Apenas instancia e executa o serviço de aplicação.
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        new Sub02ApplicationService().run();
    }
}

/**
 * Representa os parâmetros da LINKAGE SECTION passados para o programa SUB02.
 * Este é um objeto mutável para mimetizar o comportamento de passagem por referência
 * do COBOL, onde o programa chamado pode modificar os dados do chamador.
 *
 * <p><b>Origem COBOL:</b></p>
 * <pre>
 * LINKAGE SECTION.
 * 01  LF-H     PIC X(05).
 * 01  LF-I     PIC X(05).
 * 01  LF-J     PIC X(05).
 * </pre>
 */
class LinkageParameters {
    private String h;
    private String i;
    private String j;

    public LinkageParameters(String h, String i, String j) {
        this.h = h;
        this.i = i;
        this.j = j;
    }

    public String getH() { return h; }
    public void setH(String h) { this.h = h; }
    public String getI() { return i; }
    public void setI(String i) { this.i = i; }
    public String getJ() { return j; }
    public void setJ(String j) { this.j = j; }

    @Override
    public String toString() {
        return String.format("H=%s, I=%s, J=%s", h, i, j);
    }
}

/**
 * Representa os campos da WORKING-STORAGE (CALLING-FLDS) passados de SUB02 para um subprograma.
 * Este também é um objeto mutável para simular a passagem por referência.
 *
 * <p><b>Origem COBOL:</b></p>
 * <pre>
 * WORKING-STORAGE SECTION.
 * 01  CALLING-FLDS.
 *     05 CF-K     PIC X(05).
 *     05 CF-L     PIC X(05).
 *     05 CF-M     PIC X(05).
 * </pre>
 */
class CallParameters {
    private String k;
    private String l;
    private String m;

    public CallParameters(String k, String l, String m) {
        this.k = k;
        this.l = l;
        this.m = m;
    }

    public String getK() { return k; }
    public void setK(String k) { this.k = k; }
    public String getL() { return l; }
    public void setL(String l) { this.l = l; }
    public String getM() { return m; }
    public void setM(String m) { this.m = m; }

    @Override
    public String toString() {
        return String.format("K=%s, L=%s, M=%s", k, l, m);
    }
}

/**
 * Um serviço de domínio que encapsula a lógica de negócio do programa COBOL SUB02.
 */
class Sub02DomainService {

    private final SubProgramDispatcher dispatcher;

    public Sub02DomainService(SubProgramDispatcher dispatcher) {
        this.dispatcher = Objects.requireNonNull(dispatcher);
    }

    /**
     * Executa a lógica principal do SUB02, correspondente à PROCEDURE DIVISION.
     * @param linkageParams Os parâmetros recebidos do programa chamador. Este objeto será modificado.
     */
    public void execute(LinkageParameters linkageParams) {
        // WORKING-STORAGE SECTION.
        CallParameters workingStorageParams = new CallParameters(null, null, null);
        String programToCall;

        // PROCEDURE DIVISION.
        // MOVE 'SUB2' TO CF-K, CF-L, CF-M.
        workingStorageParams.setK("SUB2");
        workingStorageParams.setL("SUB2");
        workingStorageParams.setM("SUB2");

        // DISPLAY "In SUB02:Before Dynamic call - WS fields: ", CF-K, CF-L, CF-M.
        System.out.println("In SUB02: Before Dynamic call - WS fields: " + workingStorageParams);

        // DISPLAY "In SUB02:Before Dynamic call - Link fields: ", LF-H, LF-I, LF-J.
        System.out.println("In SUB02: Before Dynamic call - Link fields: " + linkageParams);

        // MOVE 'SUB2' TO LF-H, LF-I, LF-J.
        linkageParams.setH("SUB2");
        linkageParams.setI("SUB2");
        linkageParams.setJ("SUB2");

        // DISPLAY "In SUB02:After MOVE - Link fields: ", LF-H, LF-I, LF-J.
        System.out.println("In SUB02: After MOVE - Link fields: " + linkageParams);

        // MOVE 'SUB05' TO G-PROG.
        programToCall = "SUB05";

        // CALL G-PROG USING CF-K, CF-L, CF-M.
        System.out.println("\n--- Calling " + programToCall + " dynamically ---");
        dispatcher.call(programToCall, workingStorageParams);
        System.out.println("--- Returned from " + programToCall + " ---\n");

        // DISPLAY "In SUB02:After Dynamic call - WS fields: ", CF-K, CF-L, CF-M.
        System.out.println("In SUB02: After Dynamic call - WS fields: " + workingStorageParams);

        // DISPLAY "In SUB02:After Dynamic call - Link fields: ", LF-H, LF-I, LF-J.
        System.out.println("In SUB02: After Dynamic call - Link fields: " + linkageParams);

        // GOBACK.
    }
}

/**
 * Um serviço que simula a instrução `CALL` dinâmica do COBOL.
 * Ele despacha a chamada para a implementação apropriada do SubProgram com base em um ID de programa.
 */
class SubProgramDispatcher {
    private final Map<String, SubProgram> programs;

    public SubProgramDispatcher() {
        this.programs = new HashMap<>();
        // Em uma aplicação real, isso usaria injeção de dependência ou descoberta de serviços.
        // Para este exemplo, registramos os programas disponíveis manualmente.
        programs.put("SUB05", new Sub05Service());
    }

    /**
     * Chama dinamicamente um subprograma.
     * @param programId O ID do programa a ser chamado (ex: "SUB05").
     * @param params Os parâmetros a serem passados para o subprograma.
     * @throws IllegalArgumentException se o programId não for encontrado.
     */
    public void call(String programId, CallParameters params) {
        SubProgram program = programs.get(programId);
        if (program == null) {
            throw new IllegalArgumentException("Program not found: " + programId);
        }
        program.execute(params);
    }
}

/**
 * Representa o contrato para um subprograma que pode ser chamado dinamicamente.
 */
interface SubProgram {
    /**
     * Executa a lógica do subprograma.
     * @param params Os parâmetros passados do programa chamador, que podem ser modificados.
     */
    void execute(CallParameters params);
}

/**
 * Uma implementação concreta de um subprograma, representando o programa COBOL SUB05.
 * Este serviço modifica os parâmetros que recebe para demonstrar o efeito da passagem por referência.
 */
class Sub05Service implements SubProgram {
    @Override
    public void execute(CallParameters params) {
        System.out.println("==> In SUB05: Received parameters: " + params);
        // COBOL equivalent: MOVE 'SUB5' TO CF-K, CF-L, CF-M.
        params.setK("SUB5");
        params.setL("SUB5");
        params.setM("SUB5");
        System.out.println("==> In SUB05: Modified parameters to: " + params);
        // COBOL equivalent: GOBACK.
    }
}