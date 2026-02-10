package com.converted.cobol.mainframe.zos.ecbap;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

// =================================================================================
// 1. APPLICATION AND DOMAIN SERVICES
// =================================================================================

/**
 * Serviço de aplicação principal que orquestra a execução da lógica do programa COBOL SUB02.
 * Este serviço simula o ambiente de execução onde SUB02 é chamado por outro programa (MAIN).
 */
public class Sub02ApplicationService {

    private final SubprogramRegistry subprogramRegistry;

    /**
     * Construtor que inicializa os serviços de dependência, como o registro de subprogramas.
     */
    public Sub02ApplicationService() {
        // Injeção de dependência para o serviço que resolve chamadas dinâmicas
        this.subprogramRegistry = new SubprogramRegistry();
        // Em uma aplicação real, um framework de DI (Spring, Guice) faria isso.
    }

    /**
     * Ponto de entrada principal para a aplicação.
     * Simula um programa "MAIN" que chama o subprograma SUB02.
     */
    public void run() {
        // Simula os dados que seriam passados pelo programa chamador (MAIN) na LINKAGE SECTION.
        LinkageParameters initialParams = new LinkageParameters("MAINH", "MAINI", "MAINJ");

        System.out.println("MAIN: Chamando SUB02 com parâmetros: " + initialParams);
        System.out.println("-----------------------------------------------------");

        // Executa a lógica principal do SUB02, passando os parâmetros.
        processSub02Logic(initialParams);

        System.out.println("-----------------------------------------------------");
        System.out.println("MAIN: Retornou de SUB02. Parâmetros da Linkage agora são: " + initialParams);
    }

    /**
     * Encapsula a lógica de negócio portada da PROCEDURE DIVISION do SUB02.
     * Este método representa a execução do subprograma.
     *
     * @param linkageParams Os parâmetros recebidos da LINKAGE SECTION.
     */
    private void processSub02Logic(LinkageParameters linkageParams) {
        // --- Início da emulação da WORKING-STORAGE SECTION ---
        CallingFields callingFields = new CallingFields();
        String programToCall;
        // --- Fim da emulação da WORKING-STORAGE SECTION ---


        // --- Início da emulação da PROCEDURE DIVISION ---

        // MOVE 'SUB2' TO CF-K, CF-L, CF-M.
        initializeWorkingStorage(callingFields);

        // DISPLAY "In SUB02:Before Dynamic call - WS fields: ", CF-K, CF-L, CF-M.
        // DISPLAY "In SUB02:Before Dynamic call - Link fields: ", LF-H, LF-I, LF-J.
        displayState("Before Dynamic call", callingFields, linkageParams);

        // MOVE 'SUB2' TO LF-H, LF-I, LF-J.
        updateLinkageParameters(linkageParams);

        // DISPLAY "In SUB02:After MOVE - Link fields: ", LF-H, LF-I, LF-J.
        System.out.println("In SUB02:After MOVE - Link fields: " + linkageParams);

        // MOVE 'SUB05' TO G-PROG.
        programToCall = "SUB05";

        // CALL G-PROG USING CF-K, CF-L, CF-M.
        executeDynamicCall(programToCall, callingFields);

        // DISPLAY "In SUB02:After Dynamic call - WS fields: ", CF-K, CF-L, CF-M.
        // DISPLAY "In SUB02:After Dynamic call - Link fields: ", LF-H, LF-I, LF-J.
        displayState("After Dynamic call", callingFields, linkageParams);

        // GOBACK.
        // (O retorno do método simboliza o GOBACK)
    }

    /**
     * Inicializa as variáveis da área de trabalho (Working-Storage).
     * Corresponde a: MOVE 'SUB2' TO CF-K, CF-L, CF-M.
     * @param fields O objeto que representa os campos a serem inicializados.
     */
    private void initializeWorkingStorage(CallingFields fields) {
        fields.setK("SUB2");
        fields.setL("SUB2");
        fields.setM("SUB2");
    }

    /**
     * Modifica os parâmetros recebidos na Linkage Section.
     * Corresponde a: MOVE 'SUB2' TO LF-H, LF-I, LF-J.
     * @param params O objeto que representa os parâmetros da Linkage.
     */
    private void updateLinkageParameters(LinkageParameters params) {
        params.setH("SUB2");
        params.setI("SUB2");
        params.setJ("SUB2");
    }

    /**
     * Executa a chamada dinâmica a um subprograma.
     * Corresponde a: CALL G-PROG USING CF-K, CF-L, CF-M.
     * @param programName O nome do programa a ser chamado.
     * @param params Os parâmetros a serem passados para o subprograma.
     */
    private void executeDynamicCall(String programName, CallingFields params) {
        System.out.println("\nIn SUB02: Preparando para chamar dinamicamente o programa: " + programName + "\n");
        Subprogram subprogram = subprogramRegistry.get(programName);
        subprogram.execute(params);
        System.out.println("\nIn SUB02: Retornou da chamada dinâmica a " + programName + "\n");
    }

    /**
     * Exibe o estado atual das variáveis de Working-Storage e Linkage.
     * @param phase Descrição do momento da execução (ex: "Before call").
     * @param wsFields Os campos da Working-Storage.
     * @param linkFields Os campos da Linkage Section.
     */
    private void displayState(String phase, CallingFields wsFields, LinkageParameters linkFields) {
        System.out.println("In SUB02:" + phase + " - WS fields: " + wsFields);
        System.out.println("In SUB02:" + phase + " - Link fields: " + linkFields);
    }

    /**
     * Ponto de entrada da aplicação Java.
     * Apenas instancia e executa o serviço de aplicação, mantendo a lógica de negócio fora do main.
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        new Sub02ApplicationService().run();
    }
}

/**
 * Serviço de domínio que simula um registro de subprogramas disponíveis para chamada dinâmica.
 * Em uma aplicação real, isso poderia ser gerenciado por um container de injeção de dependência.
 */
class SubprogramRegistry {
    private final Map<String, Subprogram> programs = new HashMap<>();

    /**
     * Construtor que "registra" os subprogramas conhecidos.
     */
    public SubprogramRegistry() {
        // Mapeia o nome do programa (como em COBOL) para sua implementação Java.
        programs.put("SUB05", new Sub05Service());
    }

    /**
     * Obtém uma instância de um subprograma pelo nome.
     * @param programName O nome do programa (ex: "SUB05").
     * @return A instância do subprograma correspondente.
     * @throws IllegalArgumentException se o programa não for encontrado.
     */
    public Subprogram get(String programName) {
        Subprogram program = programs.get(programName.trim().toUpperCase());
        if (program == null) {
            // Emula um erro de programa não encontrado que ocorreria no COBOL.
            throw new IllegalArgumentException("Subprogram not found: " + programName);
        }
        return program;
    }
}

/**
 * Implementação mock do subprograma SUB05 para demonstrar a chamada dinâmica.
 * Este serviço simula a lógica de SUB05, que recebe parâmetros e os modifica.
 */
class Sub05Service implements Subprogram {

    /**
     * Executa a lógica simulada de SUB05.
     * @param params Os parâmetros recebidos do programa chamador (SUB02).
     */
    @Override
    public void execute(CallingFields params) {
        System.out.println(">>> In SUB05: Recebeu parâmetros: " + params);
        // Simula a modificação dos parâmetros, como ocorreria com "BY REFERENCE" em COBOL.
        params.setK("SUB5K");
        params.setL("SUB5L");
        params.setM("SUB5M");
        System.out.println(">>> In SUB05: Modificou parâmetros para: " + params);
    }
}


// =================================================================================
// 2. DOMAIN MODEL (ENTITIES, VALUE OBJECTS, DTOs)
// =================================================================================

/**
 * Interface que define o contrato para qualquer subprograma que possa ser chamado dinamicamente.
 * Isso desacopla o chamador (SUB02) das implementações concretas (SUB05).
 */
interface Subprogram {
    /**
     * Ponto de entrada para a execução do subprograma.
     * @param params Os parâmetros passados pelo chamador.
     */
    void execute(CallingFields params);
}

/**
 * Representa os dados da LINKAGE SECTION (LF-H, LF-I, LF-J).
 * É uma classe mutável para simular a passagem de parâmetros "BY REFERENCE" do COBOL,
 * onde o subprograma (SUB02) pode alterar os dados do programa chamador (MAIN).
 */
class LinkageParameters {
    // COBOL: 01 LF-H PIC X(05).
    private String h;
    // COBOL: 01 LF-I PIC X(05).
    private String i;
    // COBOL: 01 LF-J PIC X(05).
    private String j;

    public LinkageParameters(String h, String i, String j) {
        this.h = formatToPicX(h, 5);
        this.i = formatToPicX(i, 5);
        this.j = formatToPicX(j, 5);
    }

    // Getters
    public String getH() { return h; }
    public String getI() { return i; }
    public String getJ() { return j; }

    // Setters
    public void setH(String h) { this.h = formatToPicX(h, 5); }
    public void setI(String i) { this.i = formatToPicX(i, 5); }
    public void setJ(String j) { this.j = formatToPicX(j, 5); }

    @Override
    public String toString() {
        return String.format("H='%s', I='%s', J='%s'", h, i, j);
    }

    /**
     * Simula o comportamento de PIC X(N) com preenchimento de espaços.
     */
    private static String formatToPicX(String value, int length) {
        if (value == null) {
            value = "";
        }
        if (value.length() > length) {
            return value.substring(0, length);
        }
        return String.format("%-" + length + "s", value);
    }
}

/**
 * Representa o grupo de dados CALLING-FLDS da WORKING-STORAGE SECTION (CF-K, CF-L, CF-M).
 * Também é mutável para simular a passagem "BY REFERENCE" para o subprograma chamado (SUB05).
 */
class CallingFields {
    // COBOL: 05 CF-K PIC X(05).
    private String k;
    // COBOL: 05 CF-L PIC X(05).
    private String l;
    // COBOL: 05 CF-M PIC X(05).
    private String m;

    public CallingFields() {
        this.k = formatToPicX("", 5);
        this.l = formatToPicX("", 5);
        this.m = formatToPicX("", 5);
    }

    // Getters
    public String getK() { return k; }
    public String getL() { return l; }
    public String getM() { return m; }

    // Setters
    public void setK(String k) { this.k = formatToPicX(k, 5); }
    public void setL(String l) { this.l = formatToPicX(l, 5); }
    public void setM(String m) { this.m = formatToPicX(m, 5); }

    @Override
    public String toString() {
        return String.format("K='%s', L='%s', M='%s'", k, l, m);
    }

    /**
     * Simula o comportamento de PIC X(N) com preenchimento de espaços.
     */
    private static String formatToPicX(String value, int length) {
        if (value == null) {
            value = "";
        }
        if (value.length() > length) {
            return value.substring(0, length);
        }
        return String.format("%-" + length + "s", value);
    }
}