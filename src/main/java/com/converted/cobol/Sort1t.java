package com.converted.cobol;

import java.util.Arrays;
import java.util.Comparator;

/**
 * Convertido de: SORT1T
 * Description: Program to sort tables.
 * Original author: dastagg
 */
public class Sort1t {

    // COBOL: 01 WS-State-Table-Storage.
    // Inner record for the state table structure
    // COBOL: 18 WS-State-Full-Name, 18 WS-State-Abbrev-Name, 18 WS-State-Abbrev
    private record State(String wsStateFullName, String wsStateAbbrevName, String wsStateAbbrev) {}

    // COBOL: 12 WS-State-Element-Cnt PIC S9(4) COMP VALUE +51.
    private static final int STATE_ELEMENT_COUNT = 51;
    private static final int RECORD_LENGTH = 30; // 21 (Full Name) + 7 (Abbrev Name) + 2 (Abbrev)

    // COBOL: 01 WS-State-HOLD. COPY STATETBL.
    // This is the hardcoded data that would be in the STATETBL copybook.
    // Each record is 30 bytes long.
    private static final String WS_STATE_HOLD =
            "ALABAMA              ALA.   AL" +
            "ALASKA               ALAS.  AK" +
            "ARIZONA              ARIZ.  AZ" +
            "ARKANSAS             ARK.   AR" +
            "CALIFORNIA           CALIF. CA" +
            "COLORADO             COLO.  CO" +
            "CONNECTICUT          CONN.  CT" +
            "DELAWARE             DEL.   DE" +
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
            "NEW MEXICO           N.M.   NM" +
            "NEW YORK             N.Y.   NY" +
            "NORTH CAROLINA       N.C.   NC" +
            "NORTH DAKOTA         N.D.   ND" +
            "OHIO                 OHIO   OH" +
            "OKLAHOMA             OKLA.  OK" +
            "OREGON               ORE.   OR" +
            "PENNSYLVANIA         PA.    PA" +
            "RHODE ISLAND         R.I.   RI" +
            "SOUTH CAROLINA       S.C.   SC" +
            "SOUTH DAKOTA         S.D.   SD" +
            "TENNESSEE            TENN.  TN" +
            "TEXAS                TEX.   TX" +
            "UTAH                 UTAH   UT" +
            "VERMONT              VT.    VT" +
            "VIRGINIA             VA.    VA" +
            "WASHINGTON           WASH.  WA" +
            "WEST VIRGINIA        W.VA.  WV" +
            "WISCONSIN            WIS.   WI" +
            "WYOMING              WYO.   WY" +
            "DISTRICT OF COLUMBIA D.C.   DC";

    // COBOL: 15 WS-State-Table OCCURS 51 TIMES
    private State[] wsStateTable = new State[STATE_ELEMENT_COUNT];

    /**
     * Ponto de entrada - Main method
     */
    public static void main(String[] args) {
        new Sort1t().run();
    }

    /**
     * COBOL: PROCEDURE DIVISION. 0000-Mainline.
     */
    public void run() {
        // COBOL: PERFORM 1000-Begin-Job.
        beginJob();
        // COBOL: PERFORM 2000-Process.
        process();
        // COBOL: PERFORM 3000-End-Job.
        endJob();
        // COBOL: GOBACK.
    }

    /**
     * COBOL: 1000-Begin-Job.
     */
    private void beginJob() {
        // COBOL: PERFORM 1100-Load-WS-Tables.
        loadWsTables();
    }

    /**
     * COBOL: 1100-Load-WS-Tables.
     * Parses the hardcoded string and loads it into the state table array.
     */
    private void loadWsTables() {
        // COBOL: MOVE WS-State-HOLD TO WS-State-Table-Setup.
        for (int i = 0; i < STATE_ELEMENT_COUNT; i++) {
            int offset = i * RECORD_LENGTH;
            String recordData = WS_STATE_HOLD.substring(offset, offset + RECORD_LENGTH);

            String fullName = recordData.substring(0, 21);
            String abbrevName = recordData.substring(21, 28);
            String abbrev = recordData.substring(28, 30);

            wsStateTable[i] = new State(fullName, abbrevName, abbrev);
        }
    }

    /**
     * COBOL: 2000-Process.
     */
    private void process() {
        // COBOL: PERFORM 2300-Do-Some-Searching-All.
        doSomeSearchingAll();
    }

    /**
     * COBOL: 2300-Do-Some-Searching-All.
     */
    private void doSomeSearchingAll() {
        // COBOL: DISPLAY SPACE.
        System.out.println();
        // COBOL: DISPLAY "Searching Tables using ALL"
        System.out.println("Searching Tables using ALL");
        // COBOL: DISPLAY SPACE.
        System.out.println();

        // COBOL: SORT WS-State-Table ASCENDING WS-State-Abbrev-Name WS-State-Full-Name.
        // The table must be sorted on the search key for binary search (SEARCH ALL).
        // The COBOL SORT uses a stable sort algorithm. Java's Arrays.sort for objects is stable.
        // We sort by Abbrev-Name first, then by Full-Name as a secondary key.
        Arrays.sort(wsStateTable,
                Comparator.comparing(State::wsStateAbbrevName)
                          .thenComparing(State::wsStateFullName));

        // COBOL: SEARCH ALL WS-State-Table ... WHEN WS-State-Abbrev-Name(WS-State-IDX) = 'N.J.'
        // 'SEARCH ALL' is a binary search.
        // The search key is 'N.J.'. In COBOL, this literal is padded to the field length of X(7).
        String searchKey = "N.J.   ";
        
        // We create a dummy State object for the search, containing only the key field.
        State key = new State(null, searchKey, null);

        // The comparator for the binary search must match the primary sort key's comparator.
        int index = Arrays.binarySearch(wsStateTable, key, Comparator.comparing(State::wsStateAbbrevName));

        // COBOL: AT END DISPLAY 'RECORD NOT FOUND'
        if (index < 0) {
            System.out.println("RECORD NOT FOUND");
        } else {
            // COBOL: WHEN WS-State-Abbrev-Name(WS-State-IDX) = 'N.J.' DISPLAY ...
            State foundState = wsStateTable[index];
            System.out.println(
                foundState.wsStateAbbrev().trim() +
                " is also known as " +
                // COBOL: FUNCTION TRIM(WS-State-Abbrev-Name(WS-State-IDX))
                foundState.wsStateAbbrevName().trim() +
                " and it's full name is " +
                // COBOL: FUNCTION TRIM(WS-State-Full-Name (WS-State-IDX))
                foundState.wsStateFullName().trim() +
                "."
            );
        }
    }

    /**
     * COBOL: 3000-End-Job.
     */
    private void endJob() {
        // COBOL: DISPLAY "3000-EOJ: ".
        System.out.println("3000-EOJ: ");
        // COBOL: DISPLAY "Normally, I would have something to do here".
        System.out.println("Normally, I would have something to do here");
    }
}