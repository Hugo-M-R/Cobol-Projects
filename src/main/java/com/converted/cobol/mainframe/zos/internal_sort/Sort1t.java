package com.converted.cobol.mainframe.zos.internal_sort;

import java.util.Arrays;
import java.util.Comparator;

/**
 * Convertido de: SORT1T
 * Description: Program to sort tables.
 */
public class Sort1t {

    // Classes internas para estruturas de dados (equivalente a 01 levels)

    /**
     * Represents the structure of an element in the WS-State-Table.
     * COBOL:
     * 15 WS-State-Table OCCURS 51 TIMES
     *    18 WS-State-Full-Name            PIC X(21).
     *    18 WS-State-Abbrev-Name          PIC X(7).
     *    18 WS-State-Abbrev               PIC X(2).
     */
    static record StateRecord(String fullName, String abbrevName, String abbrev) {}

    // Variáveis de Working-Storage

    /**
     * COBOL: 01 WS-State-HOLD. COPY STATETBL.
     * This constant simulates the hardcoded data loaded from the copybook.
     * Each record is 30 bytes long (21 + 7 + 2).
     */
    private static final String WS_STATE_HOLD_DATA =
            "Alabama              Ala.   AL" +
            "Alaska               Alaska AK" +
            "Arizona              Ariz.  AZ" +
            "Arkansas             Ark.   AR" +
            "California           Calif. CA" +
            "Colorado             Colo.  CO" +
            "Connecticut          Conn.  CT" +
            "Delaware             Del.   DE" +
            "Florida              Fla.   FL" +
            "Georgia              Ga.    GA" +
            "Hawaii               Hawaii HI" +
            "Idaho                Idaho  ID" +
            "Illinois             Ill.   IL" +
            "Indiana              Ind.   IN" +
            "Iowa                 Iowa   IA" +
            "Kansas               Kans.  KS" +
            "Kentucky             Ky.    KY" +
            "Louisiana            La.    LA" +
            "Maine                Maine  ME" +
            "Maryland             Md.    MD" +
            "Massachusetts        Mass.  MA" +
            "Michigan             Mich.  MI" +
            "Minnesota            Minn.  MN" +
            "Mississippi          Miss.  MS" +
            "Missouri             Mo.    MO" +
            "Montana              Mont.  MT" +
            "Nebraska             Nebr.  NE" +
            "Nevada               Nev.   NV" +
            "New Hampshire        N.H.   NH" +
            "New Jersey           N.J.   NJ" +
            "New Mexico           N.M.   NM" +
            "New York             N.Y.   NY" +
            "North Carolina       N.C.   NC" +
            "North Dakota         N.D.   ND" +
            "Ohio                 Ohio   OH" +
            "Oklahoma             Okla.  OK" +
            "Oregon               Ore.   OR" +
            "Pennsylvania         Pa.    PA" +
            "Rhode Island         R.I.   RI" +
            "South Carolina       S.C.   SC" +
            "South Dakota         S.D.   SD" +
            "Tennessee            Tenn.  TN" +
            "Texas                Tex.   TX" +
            "Utah                 Utah   UT" +
            "Vermont              Vt.    VT" +
            "Virginia             Va.    VA" +
            "Washington           Wash.  WA" +
            "West Virginia        W.Va.  WV" +
            "Wisconsin            Wis.   WI" +
            "Wyoming              Wyo.   WY" +
            "District of Columbia D.C.   DC";

    /**
     * COBOL: 12 WS-State-Element-Cnt PIC S9(4) COMP VALUE +51.
     */
    private static final int WS_STATE_ELEMENT_CNT = 51;

    /**
     * COBOL: 15 WS-State-Table OCCURS 51 TIMES
     */
    private StateRecord[] wsStateTable = new StateRecord[WS_STATE_ELEMENT_CNT];

    /**
     * Ponto de entrada principal que executa a lógica do programa.
     * COBOL: PROCEDURE DIVISION. 0000-Mainline.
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
     * COBOL: 1000-Begin-Job.
     */
    private void beginJob() {
        // PERFORM 1100-Load-WS-Tables.
        loadWsTables();
    }

    /**
     * Carrega a tabela de estados a partir dos dados fixos.
     * COBOL: 1100-Load-WS-Tables.
     */
    private void loadWsTables() {
        // MOVE WS-State-HOLD TO WS-State-Table-Setup.
        int recordLength = 30; // 21 (Full-Name) + 7 (Abbrev-Name) + 2 (Abbrev)
        for (int i = 0; i < WS_STATE_ELEMENT_CNT; i++) {
            int offset = i * recordLength;
            String fullName = WS_STATE_HOLD_DATA.substring(offset, offset + 21);
            String abbrevName = WS_STATE_HOLD_DATA.substring(offset + 21, offset + 28);
            String abbrev = WS_STATE_HOLD_DATA.substring(offset + 28, offset + 30);
            wsStateTable[i] = new StateRecord(fullName, abbrevName, abbrev);
        }
    }

    /**
     * COBOL: 2000-Process.
     */
    private void process() {
        // PERFORM 2300-Do-Some-Searching-All.
        doSomeSearchingAll();
    }

    /**
     * Ordena e pesquisa a tabela de estados.
     * COBOL: 2300-Do-Some-Searching-All.
     */
    private void doSomeSearchingAll() {
        // DISPLAY SPACE.
        System.out.println();
        // DISPLAY "Searching Tables using ALL"
        System.out.println("Searching Tables using ALL");
        // DISPLAY SPACE.
        System.out.println();

        // SORT WS-State-Table ASCENDING WS-State-Abbrev-Name WS-State-Full-Name.
        Arrays.sort(wsStateTable, Comparator
                .comparing(StateRecord::abbrevName)
                .thenComparing(StateRecord::fullName));

        // SEARCH ALL WS-State-Table ... WHEN WS-State-Abbrev-Name(WS-State-IDX) = 'N.J.'
        // A binary search requires a key object and a comparator that matches the sort order.
        // The search is on the primary sort key: abbrevName.
        StateRecord searchKey = new StateRecord(null, "N.J.   ", null);
        Comparator<StateRecord> searchComparator = Comparator.comparing(StateRecord::abbrevName);
        
        int index = Arrays.binarySearch(wsStateTable, searchKey, searchComparator);

        if (index >= 0) {
            // WHEN clause was met
            StateRecord foundRecord = wsStateTable[index];
            // DISPLAY WS-State-Abbrev (WS-State-IDX) " is also known as " ...
            System.out.println(
                foundRecord.abbrev() +
                " is also known as " +
                foundRecord.abbrevName().trim() + // FUNCTION TRIM
                " and it's full name is " +
                foundRecord.fullName().trim() +   // FUNCTION TRIM
                "."
            );
        } else {
            // AT END clause
            System.out.println("RECORD NOT FOUND");
        }
    }

    /**
     * COBOL: 3000-End-Job.
     */
    private void endJob() {
        // DISPLAY "3000-EOJ: ".
        System.out.print("3000-EOJ: ");
        // DISPLAY "Normally, I would have something to do here".
        System.out.println("Normally, I would have something to do here");
    }

    /**
     * Ponto de entrada da aplicação Java.
     * @param args Argumentos da linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        new Sort1t().run();
    }
}