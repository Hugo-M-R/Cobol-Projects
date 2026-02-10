package com.converted.cobol.mainframe.zos.ecbap;

/**
 * Represents the data structure passed to the SUB05 program via the LINKAGE SECTION.
 * <p>
 * This class is mutable by design to simulate the behavior of COBOL's `USING` clause,
 * where parameters are passed by reference and can be modified by the called subprogram.
 * In a pure DDD model, this might be an immutable object returned by a function, but
 * this approach more closely mirrors the original program's side-effect-based contract.
 *
 * <p>COBOL Definition:</p>
 * <pre>
 * LINKAGE SECTION.
 * 01 LF-K     PIC X(05).
 * 01 LF-L     PIC X(05).
 * 01 LF-M     PIC X(05).
 * </pre>
 */
class LinkageData {
    private String k;
    private String l;
    private String m;

    /**
     * Constructs a LinkageData object with initial values.
     *
     * @param k Initial value for the K field.
     * @param l Initial value for the L field.
     * @param m Initial value for the M field.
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
        return "LinkageData{" +
               "k='" + k + '\'' +
               ", l='" + l + '\'' +
               ", m='" + m + '\'' +
               '}';
    }
}

/**
 * A domain service responsible for encapsulating the core business logic of the SUB05 program.
 * <p>
 * This service contains the logic originally found in the PROCEDURE DIVISION,
 * isolating the business rule from the application's orchestration and I/O.
 */
class Sub05DomainService {

    /**
     * Executes the primary business rule of the SUB05 program.
     * <p>
     * This method corresponds to the COBOL statement:
     * {@code MOVE 'SUB5' TO LF-K, LF-L, LF-M.}
     * <p>
     * It updates the fields of the provided {@link LinkageData} object with a fixed value,
     * respecting the COBOL {@code PIC X(05)} format by padding the string with spaces to a length of 5.
     *
     * @param data The LinkageData object to be modified.
     */
    public void updateLinkageFields(LinkageData data) {
        // The value 'SUB5' is moved to a PIC X(05) field, which means it will be
        // left-aligned and padded with spaces on the right to a total length of 5.
        String valueToMove = padRight("SUB5", 5);

        data.setK(valueToMove);
        data.setL(valueToMove);
        data.setM(valueToMove);
    }

    /**
     * Utility method to simulate COBOL's string padding behavior.
     *
     * @param s     The string to pad.
     * @param n     The target length.
     * @return The padded string.
     */
    private String padRight(String s, int n) {
        if (s.length() >= n) {
            return s.substring(0, n);
        }
        return String.format("%-" + n + "s", s);
    }
}

/**
 * Serviço de aplicação principal para o programa COBOL SUB05.
 * <p>
 * Esta classe orquestra o fluxo de execução, seguindo os princípios de design orientado a objetos.
 * Ela é responsável por:
 * 1. Preparar os dados de entrada (simulando um programa chamador).
 * 2. Invocar o serviço de domínio para executar a lógica de negócio.
 * 3. Lidar com a saída (exibindo os resultados no console).
 */
public class Sub05ApplicationService {

    private final Sub05DomainService domainService;

    /**
     * Construtor que inicializa os serviços necessários.
     */
    public Sub05ApplicationService() {
        this.domainService = new Sub05DomainService();
    }

    /**
     * Ponto de entrada para a execução da lógica de negócio.
     * Este método orquestra o fluxo que antes estava contido na PROCEDURE DIVISION.
     */
    public void run() {
        // 1. Simula a preparação de dados por um programa chamador.
        //    Inicializamos LinkageData com valores arbitrários para demonstrar
        //    que eles serão sobrescritos, como no COBOL.
        LinkageData linkageData = new LinkageData("INITK", "INITL", "INITM");

        // 2. Invoca o serviço de domínio para aplicar a regra de negócio.
        //    Corresponde a 'CALL "SUB05" USING LF-K, LF-L, LF-M.'
        domainService.updateLinkageFields(linkageData);

        // 3. Lida com a saída, exibindo o resultado da operação.
        //    Corresponde a 'DISPLAY "In SUB05:After MOVE - Link fields: ", LF-K, LF-L, LF-M.'
        //    Usamos printf para um formato mais controlado, mas o resultado é o mesmo.
        //    Note que os valores são concatenados na saída, imitando o comportamento do DISPLAY.
        System.out.printf("In SUB05:After MOVE - Link fields: %s%s%s%n",
                linkageData.getK(),
                linkageData.getL(),
                linkageData.getM());
    }

    /**
     * O ponto de entrada principal (main) para a aplicação Java.
     * Sua única responsabilidade é instanciar e executar o serviço de aplicação.
     * Nenhuma lógica de negócio deve ser colocada aqui.
     *
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        Sub05ApplicationService app = new Sub05ApplicationService();
        app.run();
    }
}