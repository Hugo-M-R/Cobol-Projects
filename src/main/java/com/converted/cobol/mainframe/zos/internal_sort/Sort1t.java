package com.converted.cobol.mainframe.zos.internal_sort;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Serviço de aplicação principal que orquestra a conversão do programa COBOL SORT1T.
 * Este programa carrega uma lista de estados, ordena-os e realiza uma busca binária.
 *
 * @author Especialista em Refatoração COBOL para Java
 * @version 21
 */
public class Sort1tApplicationService {

    private final StateDataProvider dataProvider;
    private final StateProcessingService processingService;

    /**
     * Construtor que inicializa os serviços necessários.
     * Em um aplicativo real, isso seria tratado por um framework de injeção de dependência.
     */
    public Sort1tApplicationService() {
        this.dataProvider = new StateDataProvider();
        this.processingService = new StateProcessingService();
    }

    /**
     * Ponto de entrada para a execução da lógica de negócio.
     * Corresponde ao parágrafo 0000-Mainline do COBOL.
     */
    public void run() {
        // Corresponde a 1000-Begin-Job
        List<State> states = initialize();

        // Corresponde a 2000-Process
        processStates(states);

        // Corresponde a 3000-End-Job
        endJob();
    }

    /**
     * Carrega os dados iniciais da aplicação.
     * Corresponde ao parágrafo 1100-Load-WS-Tables.
     * @return Uma lista de objetos State.
     */
    private List<State> initialize() {
        return dataProvider.loadStates();
    }

    /**
     * Executa a lógica principal de processamento: ordenação e busca.
     * Corresponde ao parágrafo 2300-Do-Some-Searching-All.
     * @param states A lista de estados a ser processada.
     */
    private void processStates(List<State> states) {
        System.out.println("\nSearching Tables using ALL\n");

        // A lógica de SORT e SEARCH ALL é encapsulada no serviço de domínio.
        final String searchKey = "N.J.";
        Optional<State> foundState = processingService.sortAndFindStateByAbbreviatedName(states, searchKey);

        // Exibe o resultado, espelhando a lógica do WHEN e AT END do COBOL.
        foundState.ifPresentOrElse(
            state -> System.out.printf(
                "%s is also known as %s and it's full name is %s.%n",
                state.abbreviation(),
                state.abbreviatedName(),
                state.fullName()
            ),
            () -> System.out.println("RECORD NOT FOUND")
        );
    }

    /**
     * Exibe mensagens de final de execução.
     * Corresponde ao parágrafo 3000-End-Job.
     */
    private void endJob() {
        System.out.println("\n3000-EOJ: ");
        System.out.println("Normally, I would have something to do here");
    }

    /**
     * Método principal (main) da aplicação.
     * A única responsabilidade é instanciar e executar o serviço de aplicação.
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        new Sort1tApplicationService().run();
    }
}

/**
 * Value Object que representa um estado.
 * Imutável e definido por seus atributos, modelado como um Java Record.
 * Corresponde à estrutura de registro dentro de WS-State-Table.
 *
 * @param fullName        Corresponde a WS-State-Full-Name PIC X(21).
 * @param abbreviatedName Corresponde a WS-State-Abbrev-Name PIC X(7).
 * @param abbreviation    Corresponde a WS-State-Abbrev PIC X(2).
 */
record State(String fullName, String abbreviatedName, String abbreviation) {}

/**
 * Serviço de domínio que encapsula a lógica de negócio relacionada ao processamento de estados.
 * Contém as regras de ordenação e busca que estavam no parágrafo 2300-Do-Some-Searching-All.
 */
class StateProcessingService {

    /**
     * Ordena uma lista de estados e depois realiza uma busca binária por um nome abreviado.
     * Este método replica a sequência COBOL: SORT ... SEARCH ALL.
     *
     * @param states A lista de estados para processar. A lista será modificada (ordenada).
     * @param abbreviatedNameToFind O nome abreviado a ser encontrado (ex: "N.J.").
     * @return Um Optional contendo o State encontrado, ou um Optional vazio se não for encontrado.
     */
    public Optional<State> sortAndFindStateByAbbreviatedName(List<State> states, String abbreviatedNameToFind) {
        // Define o comparador que replica a cláusula "ASCENDING WS-State-Abbrev-Name WS-State-Full-Name".
        Comparator<State> sortComparator = Comparator
            .comparing(State::abbreviatedName)
            .thenComparing(State::fullName);

        // Corresponde a: SORT WS-State-Table ASCENDING WS-State-Abbrev-Name WS-State-Full-Name.
        states.sort(sortComparator);

        // Corresponde a: SEARCH ALL WS-State-Table ... WHEN WS-State-Abbrev-Name(...) = ...
        // Collections.binarySearch é o equivalente direto do SEARCH ALL em uma tabela ordenada.
        // Criamos um "objeto chave" para a busca. O comparador usará apenas os campos relevantes.
        State searchKey = new State("", abbreviatedNameToFind, "");
        int index = Collections.binarySearch(states, searchKey, sortComparator);

        if (index >= 0) {
            return Optional.of(states.get(index));
        } else {
            // Corresponde a: AT END DISPLAY 'RECORD NOT FOUND'
            return Optional.empty();
        }
    }
}

/**
 * Classe de infraestrutura responsável por fornecer os dados brutos dos estados.
 * Simula o carregamento de dados do copybook STATETBL para a WORKING-STORAGE.
 * Corresponde ao parágrafo 1100-Load-WS-Tables e ao item WS-State-HOLD.
 */
class StateDataProvider {

    private static final int RECORD_LENGTH = 30;
    private static final int FULL_NAME_LEN = 21;
    private static final int ABBREV_NAME_LEN = 7;
    private static final int ABBREV_LEN = 2;

    // Simula o conteúdo do copybook STATETBL, que estaria em WS-State-HOLD.
    // Formato: FullName(21) | AbbrevName(7) | Abbrev(2)
    private static final String STATE_DATA_RAW =
        "ALABAMA              ALA.   AL" +
        "ALASKA               ALAS.  AK" +
        "ARIZONA              ARIZ.  AZ" +
        "ARKANSAS             ARK.   AR" +
        "CALIFORNIA           CALIF. CA" +
        "COLORADO             COLO.  CO" +
        "CONNECTICUT          CONN.  CT" +
        "DELAWARE             DEL.   DE" +
        "DIST OF COLUMBIA     D.C.   DC" +
        "FLORIDA              FLA.   FL" +
        "GEORGIA              GA.    GA" +
        "HAWAII               HAWAII HI" +
        "IDAHO                IDAHO  ID" +
        "ILLINOIS             ILL.   IL" +
        "INDIANA              IND.   IN" +
        "IOWA                 IOWA   IA" +
        "KANSAS               KANS.  KS" +
        "KENTUCKY             KY.    KY" +
        "LOUISIANA            LA.    LA" +
        "MAINE                MAINE  ME" +
        "MARYLAND             MD.    MD" +
        "MASSACHUSETTS        MASS.  MA" +
        "MICHIGAN             MICH.  MI" +
        "MINNESOTA            MINN.  MN" +
        "MISSISSIPPI          MISS.  MS" +
        "MISSOURI             MO.    MO" +
        "MONTANA              MONT.  MT" +
        "NEBRASKA             NEB.   NE" +
        "NEVADA               NEV.   NV" +
        "NEW HAMPSHIRE        N.H.   NH" +
        "NEW JERSEY           N.J.   NJ" +
        "NEW MEXICO           N.MEX. NM" +
        "NEW YORK             N.Y.   NY" +
        "NORTH CAROLINA       N.C.   NC" +
        "NORTH DAKOTA         N.DAK. ND" +
        "OHIO                 OHIO   OH" +
        "OKLAHOMA             OKLA.  OK" +
        "OREGON               ORE.   OR" +
        "PENNSYLVANIA         PA.    PA" +
        "RHODE ISLAND         R.I.   RI" +
        "SOUTH CAROLINA       S.C.   SC" +
        "SOUTH DAKOTA         S.DAK. SD" +
        "TENNESSEE            TENN.  TN" +
        "TEXAS                TEX.   TX" +
        "UTAH                 UTAH   UT" +
        "VERMONT              VT.    VT" +
        "VIRGINIA             VA.    VA" +
        "WASHINGTON           WASH.  WA" +
        "WEST VIRGINIA        W.VA.  WV" +
        "WISCONSIN            WIS.   WI" +
        "WYOMING              WYO.   WY";

    /**
     * Carrega os dados dos estados a partir de uma string de formato fixo.
     * Corresponde a: MOVE WS-State-HOLD TO WS-State-Table-Setup.
     *
     * @return Uma lista de objetos State.
     */
    public List<State> loadStates() {
        List<State> states = new ArrayList<>();
        for (int i = 0; i < STATE_DATA_RAW.length(); i += RECORD_LENGTH) {
            String record = STATE_DATA_RAW.substring(i, i + RECORD_LENGTH);

            int currentPos = 0;
            // FUNCTION TRIM é replicado pelo método .trim() do Java.
            String fullName = record.substring(currentPos, currentPos + FULL_NAME_LEN).trim();
            currentPos += FULL_NAME_LEN;

            String abbrevName = record.substring(currentPos, currentPos + ABBREV_NAME_LEN).trim();
            currentPos += ABBREV_NAME_LEN;

            String abbrev = record.substring(currentPos, currentPos + ABBREV_LEN).trim();

            states.add(new State(fullName, abbrevName, abbrev));
        }
        return states;
    }
}