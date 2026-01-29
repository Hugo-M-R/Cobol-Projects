package com.converted.cobol.mainframe.zos.internal_sort;

import java.util.Arrays;
import java.util.Comparator;

/**
 * Convertido de: SORT1T
 * Description: Program to sort tables.
 * Original author: dastagg
 */
public class Sort1t {

    // --- WORKING-STORAGE SECTION ---

    /**
     * Representa a estrutura de um registro na tabela de estados,
     * baseada na definição do COBOL.
     * <pre>
     * 18 WS-State-Full-Name            PIC X(21).
     * 18 WS-State-Abbrev-Name          PIC X(7).
     * 18 WS-State-Abbrev               PIC X(2).
     * </pre>
     */
    public record StateTableEntry(String stateFullName, String stateAbbrevName, String stateAbbrev) {}

    // 01 WS-State-Table-Storage.
    // 12 WS-State-Element-Cnt           PIC S9(4) COMP VALUE +51.
    private static final int STATE_ELEMENT_COUNT = 51;

    // 15 WS-State-Table OCCURS 51 TIMES
    private final StateTableEntry[] wsStateTable = new StateTableEntry[STATE_ELEMENT_COUNT];

    // 01 WS-State-HOLD. COPY STATETBL.
    // Dados brutos que seriam carregados do copybook STATETBL.
    // Formato: FullName(21) + AbbrevName(7) + Abbrev(2) = 30 caracteres
    private static final String[] STATE_HOLD_DATA = {
        formatRecord("Alabama", "Ala.", "AL"),
        formatRecord("Alaska", "Alaska", "AK"),
        formatRecord("Arizona", "Ariz.", "AZ"),
        formatRecord("Arkansas", "Ark.", "AR"),
        formatRecord("California", "Calif.", "CA"),
        formatRecord("Colorado", "Colo.", "CO"),
        formatRecord("Connecticut", "Conn.", "CT"),
        formatRecord("Delaware", "Del.", "DE"),
        formatRecord("District of Columbia", "D.C.", "DC"),
        formatRecord("Florida", "Fla.", "FL"),
        formatRecord("Georgia", "Ga.", "GA"),
        formatRecord("Hawaii", "Hawaii", "HI"),
        formatRecord("Idaho", "Idaho", "ID"),
        formatRecord("Illinois", "Ill.", "IL"),
        formatRecord("Indiana", "Ind.", "IN"),
        formatRecord("Iowa", "Iowa", "IA"),
        formatRecord("Kansas", "Kans.", "KS"),
        formatRecord("Kentucky", "Ky.", "KY"),
        formatRecord("Louisiana", "La.", "LA"),
        formatRecord("Maine", "Maine", "ME"),
        formatRecord("Maryland", "Md.", "MD"),
        formatRecord("Massachusetts", "Mass.", "MA"),
        formatRecord("Michigan", "Mich.", "MI"),
        formatRecord("Minnesota", "Minn.", "MN"),
        formatRecord("Mississippi", "Miss.", "MS"),
        formatRecord("Missouri", "Mo.", "MO"),
        formatRecord("Montana", "Mont.", "MT"),
        formatRecord("Nebraska", "Nebr.", "NE"),
        formatRecord("Nevada", "Nev.", "NV"),
        formatRecord("New Hampshire", "N.H.", "NH"),
        formatRecord("New Jersey", "N.J.", "NJ"),
        formatRecord("New Mexico", "N.M.", "NM"),
        formatRecord("New York", "N.Y.", "NY"),
        formatRecord("North Carolina", "N.C.", "NC"),
        formatRecord("North Dakota", "N.D.", "ND"),
        formatRecord("Ohio", "Ohio", "OH"),
        formatRecord("Oklahoma", "Okla.", "OK"),
        formatRecord("Oregon", "Ore.", "OR"),
        formatRecord("Pennsylvania", "Pa.", "PA"),
        formatRecord("Rhode Island", "R.I.", "RI"),
        formatRecord("South Carolina", "S.C.", "SC"),
        formatRecord("South Dakota", "S.D.", "SD"),
        formatRecord("Tennessee", "Tenn.", "TN"),
        formatRecord("Texas", "Tex.", "TX"),
        formatRecord("Utah", "Utah", "UT"),
        formatRecord("Vermont", "Vt.", "VT"),
        formatRecord("Virginia", "Va.", "VA"),
        formatRecord("Washington", "Wash.", "WA"),
        formatRecord("West Virginia", "W.Va.", "WV"),
        formatRecord("Wisconsin", "Wis.", "WI"),
        formatRecord("Wyoming", "Wyo.", "WY")
    };

    /**
     * Ponto de entrada principal para a execução do programa.
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        new Sort1t().run();
    }

    /**
     * Equivalente ao parágrafo 0000-Mainline do COBOL.
     */
    public void run() {
        // PERFORM 1000-Begin-Job.
        beginJob();
        // PERFORM 2000-Process.
        process();
        // PERFORM 3000-End-Job.
        endJob();
        // GOBACK.
    }

    /**
     * Equivalente ao parágrafo 1000-Begin-Job.
     */
    private void beginJob() {
        // PERFORM 1100-Load-WS-Tables.
        loadWsTables();
    }

    /**
     * Equivalente ao parágrafo 1100-Load-WS-Tables.
     * Carrega os dados estáticos na tabela de trabalho.
     */
    private void loadWsTables() {
        // MOVE WS-State-HOLD TO WS-State-Table-Setup.
        for (int i = 0; i < STATE_ELEMENT_COUNT; i++) {
            String record = STATE_HOLD_DATA[i];
            String fullName = record.substring(0, 21);
            String abbrevName = record.substring(21, 28);
            String abbrev = record.substring(28, 30);
            wsStateTable[i] = new StateTableEntry(fullName, abbrevName, abbrev);
        }
    }

    /**
     * Equivalente ao parágrafo 2000-Process.
     */
    private void process() {
        // PERFORM 2300-Do-Some-Searching-All.
        doSomeSearchingAll();
    }

    /**
     * Equivalente ao parágrafo 2300-Do-Some-Searching-All.
     * Ordena e busca na tabela de estados.
     */
    private void doSomeSearchingAll() {
        // DISPLAY SPACE.
        System.out.println();
        // DISPLAY "Searching Tables using ALL"
        System.out.println("Searching Tables using ALL");
        // DISPLAY SPACE.
        System.out.println();

        // SORT WS-State-Table ASCENDING
        // WS-State-Abbrev-Name
        // WS-State-Full-Name.
        Arrays.sort(wsStateTable,
            Comparator.comparing(StateTableEntry::stateAbbrevName)
                      .thenComparing(StateTableEntry::stateFullName)
        );

        // SEARCH ALL WS-State-Table
        //    AT END DISPLAY 'RECORD NOT FOUND'
        //    WHEN WS-State-Abbrev-Name(WS-State-IDX) = 'N.J.'
        //       ...
        // END-SEARCH.

        // O comparador para a busca binária deve corresponder à chave primária da ordenação.
        Comparator<StateTableEntry> searchComparator = Comparator.comparing(StateTableEntry::stateAbbrevName);
        
        // Em COBOL, a comparação de 'N.J.' (4 chars) com um PIC X(7)
        // preenche o literal com espaços à direita.
        String searchValue = "N.J.   ";

        // Criamos um objeto "chave" para a busca. Apenas o campo de busca precisa ser preenchido.
        StateTableEntry searchKey = new StateTableEntry(null, searchValue, null);

        int index = Arrays.binarySearch(wsStateTable, searchKey, searchComparator);

        if (index >= 0) {
            // Registro encontrado
            StateTableEntry foundEntry = wsStateTable[index];
            // DISPLAY WS-State-Abbrev (WS-State-IDX)
            //    " is also known as "
            //    FUNCTION TRIM(WS-State-Abbrev-Name(WS-State-IDX))
            //    " and it's full name is "
            //    FUNCTION TRIM(WS-State-Full-Name (WS-State-IDX))
            //    "."
            System.out.println(
                foundEntry.stateAbbrev() +
                " is also known as " +
                foundEntry.stateAbbrevName().trim() +
                " and it's full name is " +
                foundEntry.stateFullName().trim() +
                "."
            );
        } else {
            // AT END DISPLAY 'RECORD NOT FOUND'
            System.out.println("RECORD NOT FOUND");
        }
    }

    /**
     * Equivalente ao parágrafo 3000-End-Job.
     */
    private void endJob() {
        // DISPLAY "3000-EOJ: ".
        System.out.println("3000-EOJ: ");
        // DISPLAY "Normally, I would have something to do here".
        System.out.println("Normally, I would have something to do here");
    }

    /**
     * Método utilitário para formatar os dados estáticos, garantindo o preenchimento
     * correto para simular os campos PIC X do COBOL.
     * @param fullName Nome completo (até 21 caracteres).
     * @param abbrevName Nome abreviado (até 7 caracteres).
     * @param abbrev Abreviação (2 caracteres).
     * @return Uma string formatada com 30 caracteres.
     */
    private static String formatRecord(String fullName, String abbrevName, String abbrev) {
        return String.format("%-21s%-7s%s", fullName, abbrevName, abbrev);
    }
}