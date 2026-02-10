package com.converted.cobol.mainframe.zos.internal_sort;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Serviço de aplicação principal que orquestra a conversão do programa COBOL SORT1T.
 * <p>
 * Este serviço coordena o carregamento de dados, o processamento (ordenação e busca)
 * e a exibição dos resultados, seguindo o fluxo do programa original.
 *
 * @see #run() O método que executa a lógica principal.
 */
public class Sort1tApplicationService {

    private final StateRepository stateRepository;
    private final StateProcessingService stateProcessingService;

    /**
     * Constrói o serviço de aplicação, inicializando suas dependências.
     * Em uma aplicação real, isso seria feito por um framework de injeção de dependência.
     */
    public Sort1tApplicationService() {
        this.stateRepository = new StateRepository();
        this.stateProcessingService = new StateProcessingService();
    }

    /**
     * Ponto de entrada para a execução da lógica de negócio.
     * Este método espelha a `PROCEDURE DIVISION` do programa COBOL.
     */
    public void run() {
        // Corresponde ao parágrafo 1000-Begin-Job
        beginJob();

        // Corresponde ao parágrafo 2000-Process
        process();

        // Corresponde ao parágrafo 3000-End-Job
        endJob();
    }

    /**
     * Etapa de inicialização do processo.
     * Carrega os dados necessários para a execução.
     * Corresponde ao parágrafo 1100-Load-WS-Tables.
     * @return Uma lista mutável de objetos State, pronta para ser processada.
     */
    private List<State> beginJob() {
        // A obtenção dos dados do repositório e a criação de uma lista mutável
        // para manipulação (ordenação) espelha o `MOVE WS-State-HOLD TO WS-State-Table-Setup`.
        return stateRepository.loadStateTable();
    }

    /**
     * Etapa principal de processamento.
     * Invoca o serviço de domínio para executar a lógica de negócio.
     * Corresponde ao parágrafo 2000-Process e 2300-Do-Some-Searching-All.
     */
    private void process() {
        List<State> statesToProcess = beginJob();
        stateProcessingService.sortAndSearchStates(statesToProcess);
    }

    /**
     * Etapa de finalização do processo.
     * Exibe mensagens de conclusão.
     * Corresponde ao parágrafo 3000-End-Job.
     */
    private void endJob() {
        System.out.println("3000-EOJ: ");
        System.out.println("Normally, I would have something to do here");
    }

    /**
     * Ponto de entrada da aplicação Java.
     * A única responsabilidade deste método é instanciar e executar o serviço de aplicação.
     *
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        new Sort1tApplicationService().run();
    }
}

/**
 * Representa um estado ou território dos EUA.
 * É um Value Object, pois sua identidade é definida por seus atributos e não por um ID único.
 * Usamos um `record` do Java 21 para uma representação imutável e concisa.
 * <p>
 * Mapeia a estrutura de um elemento da `WS-State-Table` no COBOL.
 *
 * @param fullName   Nome completo do estado (PIC X(21)).
 * @param abbrevName Nome abreviado, ex: "N.J." (PIC X(7)).
 * @param abbrev     Abreviação de 2 letras, ex: "NJ" (PIC X(2)).
 */
record State(String fullName, String abbrevName, String abbrev) {}

/**
 * Repositório responsável por fornecer os dados dos estados.
 * <p>
 * Emula o `COPY STATETBL` e o `WS-State-HOLD` do COBOL, fornecendo uma fonte de dados
 * hardcoded. Em uma aplicação real, isso se conectaria a um banco de dados ou a um arquivo.
 */
class StateRepository {

    /**
     * Carrega e retorna a tabela de estados.
     * O método cria uma nova lista mutável a cada chamada, espelhando o comportamento
     * do `MOVE` do COBOL que copia os dados para uma área de trabalho.
     *
     * @return Uma lista mutável (`ArrayList`) de objetos `State`.
     */
    public List<State> loadStateTable() {
        // Corresponde ao conteúdo de WS-State-HOLD (definido em STATETBL.CPY)
        return new ArrayList<>(List.of(
            new State("ALABAMA              ", "ALA.   ", "AL"),
            new State("ALASKA               ", "ALASKA ", "AK"),
            new State("ARIZONA              ", "ARIZ.  ", "AZ"),
            new State("ARKANSAS             ", "ARK.   ", "AR"),
            new State("CALIFORNIA           ", "CALIF. ", "CA"),
            new State("COLORADO             ", "COLO.  ", "CO"),
            new State("CONNECTICUT          ", "CONN.  ", "CT"),
            new State("DELAWARE             ", "DEL.   ", "DE"),
            new State("FLORIDA              ", "FLA.   ", "FL"),
            new State("GEORGIA              ", "GA.    ", "GA"),
            new State("HAWAII               ", "HAWAII ", "HI"),
            new State("IDAHO                ", "IDAHO  ", "ID"),
            new State("ILLINOIS             ", "ILL.   ", "IL"),
            new State("INDIANA              ", "IND.   ", "IN"),
            new State("IOWA                 ", "IOWA   ", "IA"),
            new State("KANSAS               ", "KANS.  ", "KS"),
            new State("KENTUCKY             ", "KY.    ", "KY"),
            new State("LOUISIANA            ", "LA.    ", "LA"),
            new State("MAINE                ", "MAINE  ", "ME"),
            new State("MARYLAND             ", "MD.    ", "MD"),
            new State("MASSACHUSETTS        ", "MASS.  ", "MA"),
            new State("MICHIGAN             ", "MICH.  ", "MI"),
            new State("MINNESOTA            ", "MINN.  ", "MN"),
            new State("MISSISSIPPI          ", "MISS.  ", "MS"),
            new State("MISSOURI             ", "MO.    ", "MO"),
            new State("MONTANA              ", "MONT.  ", "MT"),
            new State("NEBRASKA             ", "NEBR.  ", "NE"),
            new State("NEVADA               ", "NEV.   ", "NV"),
            new State("NEW HAMPSHIRE        ", "N.H.   ", "NH"),
            new State("NEW JERSEY           ", "N.J.   ", "NJ"),
            new State("NEW MEXICO           ", "N.MEX. ", "NM"),
            new State("NEW YORK             ", "N.Y.   ", "NY"),
            new State("NORTH CAROLINA       ", "N.C.   ", "NC"),
            new State("NORTH DAKOTA         ", "N.DAK. ", "ND"),
            new State("OHIO                 ", "OHIO   ", "OH"),
            new State("OKLAHOMA             ", "OKLA.  ", "OK"),
            new State("OREGON               ", "ORE.   ", "OR"),
            new State("PENNSYLVANIA         ", "PA.    ", "PA"),
            new State("RHODE ISLAND         ", "R.I.   ", "RI"),
            new State("SOUTH CAROLINA       ", "S.C.   ", "SC"),
            new State("SOUTH DAKOTA         ", "S.DAK. ", "SD"),
            new State("TENNESSEE            ", "TENN.  ", "TN"),
            new State("TEXAS                ", "TEX.   ", "TX"),
            new State("UTAH                 ", "UTAH   ", "UT"),
            new State("VERMONT              ", "VT.    ", "VT"),
            new State("VIRGINIA             ", "VA.    ", "VA"),
            new State("WASHINGTON           ", "WASH.  ", "WA"),
            new State("WEST VIRGINIA        ", "W.VA.  ", "WV"),
            new State("WISCONSIN            ", "WIS.   ", "WI"),
            new State("WYOMING              ", "WYO.   ", "WY"),
            new State("DISTRICT OF COLUMBIA ", "D.C.   ", "DC")
        ));
    }
}

/**
 * Serviço de domínio que encapsula a lógica de negócio relacionada ao processamento de estados.
 * <p>
 * Contém as regras de ordenação e busca que estavam no parágrafo `2300-Do-Some-Searching-All`.
 */
class StateProcessingService {

    /**
     * Ordena uma lista de estados e busca por um estado específico ("N.J."),
     * exibindo o resultado na console.
     * <p>
     * Este método implementa a lógica do parágrafo `2300-Do-Some-Searching-All`.
     *
     * @param states A lista de estados a ser processada.
     */
    public void sortAndSearchStates(List<State> states) {
        System.out.println("\nSearching Tables using ALL\n");

        // Corresponde a: SORT WS-State-Table ASCENDING WS-State-Abbrev-Name WS-State-Full-Name.
        // A ordenação é feita na lista antes da busca, como no COBOL.
        Comparator<State> stateComparator = Comparator
            .comparing(State::abbrevName)
            .thenComparing(State::fullName);
        
        states.sort(stateComparator);

        // Corresponde a: SEARCH ALL WS-State-Table ... WHEN WS-State-Abbrev-Name(WS-State-IDX) = 'N.J.'
        // O `SEARCH ALL` do COBOL é uma busca binária em uma tabela ordenada.
        // Em Java, um stream com filter().findFirst() é mais idiomático e legível para este caso.
        // O desempenho é excelente para uma lista pequena como esta.
        Optional<State> foundState = states.stream()
            .filter(state -> "N.J.   ".equals(state.abbrevName())) // Busca pelo valor exato, incluindo padding
            .findFirst();

        // Corresponde às cláusulas AT END e WHEN do SEARCH.
        // O uso de ifPresentOrElse é uma forma moderna de tratar a presença ou ausência de um valor.
        foundState.ifPresentOrElse(
            state -> System.out.printf(
                "%s is also known as %s and it's full name is %s.%n",
                state.abbrev(),
                state.abbrevName().trim(), // Equivalente a FUNCTION TRIM
                state.fullName().trim()    // Equivalente a FUNCTION TRIM
            ),
            () -> System.out.println("RECORD NOT FOUND") // Cláusula AT END
        );
    }
}