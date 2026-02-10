package com.converted.cobol.mainframe.zos.ecbap;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Serviço de aplicação principal que orquestra a lógica do programa COBOL SUB01.
 * Este serviço simula a execução de um subprograma que é chamado por um programa principal (não fornecido).
 * Ele inicializa os parâmetros, chama outros subprogramas (estáticos e dinâmicos) e manipula os dados
 * de acordo com a lógica original.
 */
public class Sub01ApplicationService {

    private final SubroutineRegistry subroutineRegistry;

    /**
     * Construtor que inicializa as dependências do serviço, como o registro de subprogramas.
     */
    public Sub01ApplicationService() {
        this.subroutineRegistry = new SubroutineRegistry();
    }

    /**
     * Ponto de entrada da aplicação.
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        new Sub01ApplicationService().run();
    }

    /**
     * Orquestra o fluxo de alto nível da aplicação.
     * Simula um programa principal (MAINPGM) chamando o SUB01, fornecendo um conjunto inicial
     * de parâmetros na "Linkage Section".
     */
    public void run() {
        // Simula os dados que seriam passados pelo programa chamador (MAINPGM) para a LINKAGE SECTION.
        Sub01Linkage linkageParameters = new Sub01Linkage(
            "MAIN_A", "MAIN_B", "MAIN_C", "MAIN_D", "MAIN_E", "MAIN_F", "MAIN_G"
        );

        System.out.println("--- Simulating call to SUB01 ---");
        System.out.println("Initial state of parameters from MAINPGM: " + linkageParameters);
        System.out.println("------------------------------------");

        // Executa a lógica principal do subprograma SUB01.
        executeProcedureDivision(linkageParameters);

        System.out.println("------------------------------------");
        System.out.println("--- Returning control to MAINPGM ---");
        System.out.println("Final state of parameters: " + linkageParameters);
        System.out.println("------------------------------------");
    }

    /**
     * Contém a lógica de negócio convertida da PROCEDURE DIVISION do programa COBOL SUB01.
     * @param linkage O objeto que representa a LINKAGE SECTION, permitindo a modificação dos dados
     *                pelo subprograma, simulando a passagem por referência do COBOL.
     */
    private void executeProcedureDivision(Sub01Linkage linkage) {
        // --- WORKING-STORAGE SECTION ---
        // 01  CALLING-FLDS.
        //     05  CF-D     PIC X(05).
        //     05  CF-E     PIC X(05).
        //     05  CF-F     PIC X(05).
        LinkageField cfD = new LinkageField("");
        LinkageField cfE = new LinkageField("");
        LinkageField cfF = new LinkageField("");

        // 01 G-PROG PIC X(05).
        String gProg;
        // --- Fim da WORKING-STORAGE SECTION ---

        // MOVE 'SUB1' TO LF-A, LF-B, LF-C, LF-D, LF-E, LF-F, LF-G.
        linkage.a.setValue("SUB1");
        linkage.b.setValue("SUB1");
        linkage.c.setValue("SUB1");
        linkage.d.setValue("SUB1");
        linkage.e.setValue("SUB1");
        linkage.f.setValue("SUB1");
        linkage.g.setValue("SUB1");

        // DISPLAY "In SUB01:Before static call: " LF-A, LF-B, LF-C, LF-D, LF-E, LF-F, LF-G.
        ConsoleDisplay.display("In SUB01:Before static call: ", linkage);

        // CALL 'SUB03' USING CF-D, CF-E, CF-F.
        Subroutine sub03 = subroutineRegistry.get("SUB03");
        sub03.execute(cfD, cfE, cfF);

        // DISPLAY "In SUB01:Before static call - Link fields: " LF-A, LF-B, LF-C, LF-D, LF-E, LF-F, LF-G.
        ConsoleDisplay.display("In SUB01:Before static call - Link fields: ", linkage);

        // DISPLAY "In SUB01: After static call WS fields: " CF-D, " ", CF-E, " ", CF-F.
        ConsoleDisplay.display("In SUB01: After static call WS fields: ", cfD, " ", cfE, " ", cfF);

        // MOVE CF-D TO LF-D
        // MOVE CF-E TO LF-E
        // MOVE CF-F TO LF-F
        linkage.d.setValue(cfD.getValue());
        linkage.e.setValue(cfE.getValue());
        linkage.f.setValue(cfF.getValue());

        // DISPLAY "In SUB01:After static call - After MOVE: " LF-A, LF-B, LF-C, LF-D, LF-E, LF-F, LF-G.
        ConsoleDisplay.display("In SUB01:After static call - After MOVE: ", linkage);

        // MOVE "SUB04" to G-PROG.
        gProg = "SUB04";

        // CALL G-PROG USING LF-G.
        Subroutine sub04 = subroutineRegistry.get(gProg);
        sub04.execute(linkage.g);

        // DISPLAY "In SUB01:After dynamic call: " LF-A, LF-B, LF-C, LF-D, LF-E, LF-F, LF-G.
        ConsoleDisplay.display("In SUB01:After dynamic call: ", linkage);

        // GOBACK. *> Control returned to MAIN
    }
}

/**
 * Representa um campo de dados da LINKAGE SECTION.
 * Esta classe é um wrapper mutável para uma String, permitindo simular a passagem
 * de parâmetros por referência do COBOL, onde o subprograma chamado pode alterar o valor
 * da variável do programa chamador.
 */
final class LinkageField {
    private String value;

    public LinkageField(String initialValue) {
        this.value = Objects.requireNonNull(initialValue);
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        // Em uma aplicação real, poderíamos adicionar validações de tamanho (PIC X(05)).
        this.value = Objects.requireNonNull(value);
    }

    @Override
    public String toString() {
        return value;
    }
}

/**
 * Value Object que agrupa todos os campos da LINKAGE SECTION do programa SUB01.
 * Funciona como um Parameter Object, facilitando a passagem de dados entre os métodos
 * e serviços.
 */
final class Sub01Linkage {
    final LinkageField a;
    final LinkageField b;
    final LinkageField c;
    final LinkageField d;
    final LinkageField e;
    final LinkageField f;
    final LinkageField g;

    public Sub01Linkage(String a, String b, String c, String d, String e, String f, String g) {
        this.a = new LinkageField(a);
        this.b = new LinkageField(b);
        this.c = new LinkageField(c);
        this.d = new LinkageField(d);
        this.e = new LinkageField(e);
        this.f = new LinkageField(f);
        this.g = new LinkageField(g);
    }

    @Override
    public String toString() {
        return Arrays.stream(new Object[]{a, b, c, d, e, f, g})
                .map(Object::toString)
                .collect(Collectors.joining(", "));
    }
}

/**
 * Interface que define o contrato para subprogramas que podem ser chamados.
 * Isso abstrai a implementação de programas como SUB03 e SUB04, facilitando
 * chamadas estáticas e dinâmicas.
 */
interface Subroutine {
    /**
     * Executa a lógica do subprograma.
     * @param params Os parâmetros (campos da Linkage Section) passados pelo chamador.
     *               O subprograma pode modificar o estado desses parâmetros.
     */
    void execute(LinkageField... params);
}

/**
 * Serviço de domínio que simula a lógica do subprograma COBOL 'SUB03'.
 * Altera os parâmetros recebidos para simular o retorno de valores.
 */
class Sub03Service implements Subroutine {
    @Override
    public void execute(LinkageField... params) {
        // Simula SUB03 modificando os campos CF-D, CF-E, CF-F
        if (params.length != 3) {
            throw new IllegalArgumentException("SUB03 expects 3 parameters.");
        }
        params[0].setValue("SUB3D"); // Corresponde a CF-D
        params[1].setValue("SUB3E"); // Corresponde a CF-E
        params[2].setValue("SUB3F"); // Corresponde a CF-F
    }
}

/**
 * Serviço de domínio que simula a lógica do subprograma COBOL 'SUB04'.
 * Altera o parâmetro recebido para simular o retorno de um valor.
 */
class Sub04Service implements Subroutine {
    @Override
    public void execute(LinkageField... params) {
        // Simula SUB04 modificando o campo LF-G
        if (params.length != 1) {
            throw new IllegalArgumentException("SUB04 expects 1 parameter.");
        }
        params[0].setValue("SUB4G"); // Corresponde a LF-G
    }
}

/**
 * Um registro de serviço que mapeia nomes de programas (Strings) para suas
 * implementações (objetos Subroutine).
 * Isso permite a simulação da chamada dinâmica `CALL G-PROG`.
 */
class SubroutineRegistry {
    private final Map<String, Subroutine> programs;

    public SubroutineRegistry() {
        programs = new HashMap<>();
        // Registra as implementações dos subprogramas conhecidos.
        programs.put("SUB03", new Sub03Service());
        programs.put("SUB04", new Sub04Service());
    }

    /**
     * Obtém uma implementação de subprograma pelo seu nome.
     * @param programName O nome do programa a ser chamado (ex: "SUB04").
     * @return A instância do serviço que implementa o subprograma.
     * @throws IllegalArgumentException se o programa não for encontrado.
     */
    public Subroutine get(String programName) {
        Subroutine program = programs.get(programName);
        if (program == null) {
            throw new IllegalArgumentException("Subroutine not found: " + programName);
        }
        return program;
    }
}

/**
 * Classe utilitária para formatar e exibir saídas no console,
 * de forma similar ao comando `DISPLAY` do COBOL.
 */
class ConsoleDisplay {
    /**
     * Exibe uma mensagem prefixada seguida por uma lista de valores.
     * @param prefix A mensagem de texto a ser exibida antes dos valores.
     * @param values Os objetos a serem exibidos, convertidos para String e separados por espaços.
     */
    public static void display(String prefix, Object... values) {
        String message = Arrays.stream(values)
                .map(Object::toString)
                .collect(Collectors.joining(""));
        System.out.println(prefix + message);
    }
}