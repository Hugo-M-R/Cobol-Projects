package com.converted.cobol.mainframe.zos.internal_sort;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Serviço de aplicação principal que orquestra a conversão do programa COBOL SORT1T.
 * <p>
 * Esta classe é responsável pelo fluxo de alto nível da aplicação,
 * correspondendo ao parágrafo 0000-Mainline no COBOL.
 * Ela delega a carga de dados e a lógica de negócio para classes de serviço e repositório especializadas.
 */
public class Sort1tApplicationService {

    private final StateRepository stateRepository;
    private final StateService stateService;

    /**
     * Construtor que inicializa os serviços e repositórios necessários.
     * Em uma aplicação maior, isso seria gerenciado por um framework de injeção de dependência.
     */
    public Sort1tApplicationService() {
        this.stateRepository = new StateRepository();
        this.stateService = new StateService();
    }

    /**
     * Ponto de entrada principal para a execução da aplicação.
     * Este método segue as regras de negócio definidas no programa COBOL original.
     * Corresponde a 0000-Mainline.
     */
    public void run() {
        // Corresponde a PERFORM 1000-Begin-Job
        List<State> states = initializeData();

        // Corresponde a PERFORM 2000-Process
        processStates(states);

        // Corresponde a PERFORM 3000-End-Job
        finalizeJob();
    }

    /**
     * Carrega os dados iniciais da tabela de estados.
     * Corresponde aos parágrafos 1000-Begin-Job e 1100-Load-WS-Tables.
     *
     * @return Uma lista de objetos State.
     */
    private List<State> initializeData() {
        return stateRepository.loadInitialStates();
    }

    /**
     * Executa a lógica de negócio principal: ordenar e pesquisar os estados.
     * Corresponde aos parágrafos 2000-Process e 2300-Do-Some-Searching-All.
     *
     * @param states A lista de estados a ser processada.
     */
    private void processStates(List<State> states) {
        stateService.sortAndSearchForState(states, "N.J.");
    }

    /**
     * Exibe a mensagem de fim de job.
     * Corresponde ao parágrafo 3000-End-Job.
     */
    private void finalizeJob() {
        System.out.println("3000-EOJ: ");
        System.out.println("Normally, I would have something to do here");
    }

    /**
     * O método main que inicia a aplicação.
     * A única responsabilidade deste método é instanciar o serviço de aplicação e invocar o método run().
     *
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        new Sort1tApplicationService().run();
    }
}

/**
 * Value Object que representa um Estado dos EUA.
 * <p>
 * Esta classe é um {@link java.lang.Record} imutável, modelando a estrutura de dados
 * definida em `WS-State-Table` no programa COBOL.
 *
 * @param fullName        Nome completo do estado (corresponde a WS-State-Full-Name).
 * @param abbreviatedName Nome abreviado do estado (corresponde a WS-State-Abbrev-Name).
 * @param abbreviation    Sigla de duas letras do estado (corresponde a WS-State-Abbrev).
 */
record State(String fullName, String abbreviatedName, String abbreviation) {}

/**
 * Serviço de domínio responsável pela lógica de negócio relacionada aos estados.
 * <p>
 * Encapsula as operações de ordenação e busca que eram realizadas no parágrafo
 * 2300-Do-Some-Searching-All do programa COBOL.
 */
class StateService {

    /**
     * Ordena uma lista de estados e busca por um estado específico pelo seu nome abreviado.
     * <p>
     * Esta implementação replica a lógica do `SORT` e `SEARCH ALL` do COBOL.
     * 1. `SORT`: A lista é ordenada usando um {@link Comparator} que corresponde às chaves
     *    `WS-State-Abbrev-Name` e `WS-State-Full-Name`.
     * 2. `SEARCH ALL`: Uma busca é realizada na lista ordenada. O `SEARCH ALL` do COBOL é uma
     *    busca binária, mas uma busca com Stream API (`findFirst`) é mais idiomática em Java moderno
     *    e funcionalmente equivalente para encontrar o primeiro resultado.
     *
     * @param states                A lista de estados a ser processada.
     * @param abbreviatedNameToFind O nome abreviado a ser encontrado.
     */
    public void sortAndSearchForState(List<State> states, String abbreviatedNameToFind) {
        System.out.println();
        System.out.println("Searching Tables using ALL");
        System.out.println();

        // COBOL: SORT WS-State-Table ASCENDING WS-State-Abbrev-Name WS-State-Full-Name.
        Comparator<State> stateComparator = Comparator
            .comparing(State::abbreviatedName)
            .thenComparing(State::fullName);
        states.sort(stateComparator);

        // COBOL: SEARCH ALL WS-State-Table ... WHEN WS-State-Abbrev-Name(WS-State-IDX) = 'N.J.'
        Optional<State> foundState = states.stream()
            .filter(s -> s.abbreviatedName().equals(abbreviatedNameToFind))
            .findFirst();

        // COBOL: AT END DISPLAY 'RECORD NOT FOUND' / WHEN ... DISPLAY ...
        if (foundState.isPresent()) {
            State state = foundState.get();
            // A formatação replica o `DISPLAY` com `FUNCTION TRIM`.
            System.out.printf("%s is also known as %s and it's full name is %s.%n",
                state.abbreviation(),
                state.abbreviatedName().trim(),
                state.fullName().trim()
            );
        } else {
            System.out.println("RECORD NOT FOUND");
        }
    }
}

/**
 * Repositório responsável por fornecer os dados dos estados.
 * <p>
 * Esta classe simula o carregamento de dados que ocorreria a partir do `COPY STATETBL`
 * para a área `WS-State-HOLD` e o subsequente `MOVE` para `WS-State-Table-Setup`.
 * Em uma aplicação real, os dados viriam de um banco de dados, arquivo ou serviço externo.
 */
class StateRepository {

    /**
     * Carrega a lista inicial de estados.
     * <p>
     * Os dados são hardcoded para simular o conteúdo da copybook `STATETBL`.
     * O programa COBOL especifica 51 elementos, que correspondem aos 50 estados mais o Distrito de Colúmbia.
     * A lista é retornada como um {@link ArrayList} para permitir a ordenação in-place,
     * mimetizando o comportamento do verbo `SORT` do COBOL em uma tabela interna.
     *
     * @return Uma lista mutável de objetos {@link State}.
     */
    public List<State> loadInitialStates() {
        return new ArrayList<>(List.of(
            new State("Alabama", "Ala.", "AL"),
            new State("Alaska", "Alaska", "AK"),
            new State("Arizona", "Ariz.", "AZ"),
            new State("Arkansas", "Ark.", "AR"),
            new State("California", "Calif.", "CA"),
            new State("Colorado", "Colo.", "CO"),
            new State("Connecticut", "Conn.", "CT"),
            new State("Delaware", "Del.", "DE"),
            new State("District of Columbia", "D.C.", "DC"),
            new State("Florida", "Fla.", "FL"),
            new State("Georgia", "Ga.", "GA"),
            new State("Hawaii", "Hawaii", "HI"),
            new State("Idaho", "Idaho", "ID"),
            new State("Illinois", "Ill.", "IL"),
            new State("Indiana", "Ind.", "IN"),
            new State("Iowa", "Iowa", "IA"),
            new State("Kansas", "Kans.", "KS"),
            new State("Kentucky", "Ky.", "KY"),
            new State("Louisiana", "La.", "LA"),
            new State("Maine", "Maine", "ME"),
            new State("Maryland", "Md.", "MD"),
            new State("Massachusetts", "Mass.", "MA"),
            new State("Michigan", "Mich.", "MI"),
            new State("Minnesota", "Minn.", "MN"),
            new State("Mississippi", "Miss.", "MS"),
            new State("Missouri", "Mo.", "MO"),
            new State("Montana", "Mont.", "MT"),
            new State("Nebraska", "Nebr.", "NE"),
            new State("Nevada", "Nev.", "NV"),
            new State("New Hampshire", "N.H.", "NH"),
            new State("New Jersey", "N.J.", "NJ"),
            new State("New Mexico", "N.M.", "NM"),
            new State("New York", "N.Y.", "NY"),
            new State("North Carolina", "N.C.", "NC"),
            new State("North Dakota", "N.D.", "ND"),
            new State("Ohio", "Ohio", "OH"),
            new State("Oklahoma", "Okla.", "OK"),
            new State("Oregon", "Ore.", "OR"),
            new State("Pennsylvania", "Pa.", "PA"),
            new State("Rhode Island", "R.I.", "RI"),
            new State("South Carolina", "S.C.", "SC"),
            new State("South Dakota", "S.D.", "SD"),
            new State("Tennessee", "Tenn.", "TN"),
            new State("Texas", "Tex.", "TX"),
            new State("Utah", "Utah", "UT"),
            new State("Vermont", "Vt.", "VT"),
            new State("Virginia", "Va.", "VA"),
            new State("Washington", "Wash.", "WA"),
            new State("West Virginia", "W.Va.", "WV"),
            new State("Wisconsin", "Wis.", "WI"),
            new State("Wyoming", "Wyo.", "WY")
        ));
    }
}