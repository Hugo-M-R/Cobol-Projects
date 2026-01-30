package com.converted.cobol.mainframe.zos.ecbap;

/**
 * Convertido de: MAIN
 * This class simulates the behavior of the MAIN COBOL program,
 * including its calls to subprograms SUB01 and SUB02.
 */
public class Main {

    // DATA DIVISION.
    // WORKING-STORAGE SECTION.

    /**
     * Represents the 01 CALLING-FLDS structure.
     * This is a mutable class to simulate COBOL's pass-by-reference for CALL statements.
     */
    static class CallingFlds {
        // 05 CF-A PIC X(05).
        String cfA;
        // 05 CF-B PIC X(05).
        String cfB;
        // 05 CF-C PIC X(05).
        String cfC;
        // 05 CF-D PIC X(05).
        String cfD;
        // 05 CF-E PIC X(05).
        String cfE;
        // 05 CF-F PIC X(05).
        String cfF;
        // 05 CF-G PIC X(05).
        String cfG;
        // 05 CF-H PIC X(05).
        String cfH;
        // 05 CF-I PIC X(05).
        String cfI;
        // 05 CF-J PIC X(05).
        String cfJ;
        // 05 CF-K PIC X(05).
        String cfK;
        // 05 CF-L PIC X(05).
        String cfL;
        // 05 CF-M PIC X(05).
        String cfM;
    }

    // Instance variable for the group item
    private final CallingFlds callingFlds = new CallingFlds();

    // 77 WS-SUB02 PIC X(5).
    private String wsSub02;

    /**
     * Main execution logic, equivalent to PROCEDURE DIVISION.
     */
    public void run() {
        // PROCEDURE DIVISION.
        
        // * Value the W-S variables prior to the call.
        // MOVE 'MAIN' TO 
        //    CF-A, CF-B, CF-C, CF-D, CF-E, CF-F, CF-G,
        //    CF-H, CF-I, CF-J, CF-K, CF-L, CF-M.
        initializeFields();

        // DISPLAY "Before calling all programs: ".
        System.out.println("\nBefore calling all programs: ");
        // DISPLAY "SUB01 Track: ", CF-A, CF-B, CF-C, CF-D, CF-E, CF-F, CF-G.
        System.out.println("SUB01 Track: " + callingFlds.cfA + callingFlds.cfB + callingFlds.cfC + callingFlds.cfD + callingFlds.cfE + callingFlds.cfF + callingFlds.cfG);
        // DISPLAY "SUB02 Track: ", CF-H, CF-I, CF-J, CF-K, CF-L, CF-M.
        System.out.println("SUB02 Track: " + callingFlds.cfH + callingFlds.cfI + callingFlds.cfJ + callingFlds.cfK + callingFlds.cfL + callingFlds.cfM);

        // *    For the SUB01 track, all the variables will be returned to
        // *       MAIN.
        
        // *    For the SUB02 track, only H, I and J will be returned to 
        // *       MAIN. SUB05 will send back its values to SUB02 but thats
        // *       as far as they will go. 

        // DISPLAY "Before calling SUB01: ", CF-A, CF-B, CF-C, CF-D, CF-E, CF-F, CF-G.
        System.out.println("\nBefore calling SUB01: " + callingFlds.cfA + callingFlds.cfB + callingFlds.cfC + callingFlds.cfD + callingFlds.cfE + callingFlds.cfF + callingFlds.cfG);

        // CALL "SUB01" USING CF-A, CF-B, CF-C, CF-D, CF-E, CF-F, CF-G.
        Sub01.execute(callingFlds);

        // DISPLAY "After calling SUB01: ", CF-A, CF-B, CF-C, CF-D, CF-E, CF-F, CF-G.
        System.out.println("After calling SUB01: " + callingFlds.cfA + callingFlds.cfB + callingFlds.cfC + callingFlds.cfD + callingFlds.cfE + callingFlds.cfF + callingFlds.cfG);

        // DISPLAY "Before calling SUB02: ", CF-H, CF-I, CF-J, CF-K, CF-L, CF-M.
        System.out.println("\nBefore calling SUB02: " + callingFlds.cfH + callingFlds.cfI + callingFlds.cfJ + callingFlds.cfK + callingFlds.cfL + callingFlds.cfM);

        // MOVE 'SUB02' TO WS-SUB02.
        wsSub02 = padRight("SUB02", 5);
        
        // CALL WS-SUB02 USING CF-H, CF-I, CF-J.
        // Simulating dynamic call based on wsSub02 content
        if (wsSub02.trim().equals("SUB02")) {
            Sub02.execute(callingFlds);
        }

        // DISPLAY "After calling SUB02: ", CF-H, CF-I, CF-J, CF-K, CF-L, CF-M.
        System.out.println("After calling SUB02: " + callingFlds.cfH + callingFlds.cfI + callingFlds.cfJ + callingFlds.cfK + callingFlds.cfL + callingFlds.cfM);

        // DISPLAY "After calling all programs: ".
        System.out.println("\nAfter calling all programs: ");
        // DISPLAY "SUB01 Track: ", CF-A, CF-B, CF-C, CF-D, CF-E, CF-F, CF-G.
        System.out.println("SUB01 Track: " + callingFlds.cfA + callingFlds.cfB + callingFlds.cfC + callingFlds.cfD + callingFlds.cfE + callingFlds.cfF + callingFlds.cfG);
        // DISPLAY "SUB02 Track: ", CF-H, CF-I, CF-J, CF-K, CF-L, CF-M.
        System.out.println("SUB02 Track: " + callingFlds.cfH + callingFlds.cfI + callingFlds.cfJ + callingFlds.cfK + callingFlds.cfL + callingFlds.cfM);

        // GOBACK.
    }

    /**
     * Initializes the fields in the CallingFlds structure.
     * Equivalent to the initial MOVE statement in COBOL.
     */
    private void initializeFields() {
        String initialValue = padRight("MAIN", 5);
        callingFlds.cfA = initialValue;
        callingFlds.cfB = initialValue;
        callingFlds.cfC = initialValue;
        callingFlds.cfD = initialValue;
        callingFlds.cfE = initialValue;
        callingFlds.cfF = initialValue;
        callingFlds.cfG = initialValue;
        callingFlds.cfH = initialValue;
        callingFlds.cfI = initialValue;
        callingFlds.cfJ = initialValue;
        callingFlds.cfK = initialValue;
        callingFlds.cfL = initialValue;
        callingFlds.cfM = initialValue;
    }

    /**
     * Helper method to simulate COBOL's PIC X(n) by padding with spaces.
     * @param s The string to pad.
     * @param n The total length.
     * @return The padded string.
     */
    private static String padRight(String s, int n) {
        if (s.length() > n) {
            return s.substring(0, n);
        }
        return String.format("%-" + n + "s", s);
    }

    /**
     * Ponto de entrada da aplicação.
     * @param args Argumentos da linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        new Main().run();
    }

    /**
     * Simulation of the external COBOL program SUB01.
     * Based on the comments, it modifies all parameters passed to it.
     */
    static class Sub01 {
        public static void execute(CallingFlds fields) {
            String subValue = padRight("SUB01", 5);
            fields.cfA = subValue;
            fields.cfB = subValue;
            fields.cfC = subValue;
            fields.cfD = subValue;
            fields.cfE = subValue;
            fields.cfF = subValue;
            fields.cfG = subValue;
        }
    }

    /**
     * Simulation of the external COBOL program SUB02.
     * Based on the comments, it only returns values for H, I, and J to the caller (MAIN).
     * The simulation reflects this by only modifying the fields that would be returned.
     */
    static class Sub02 {
        public static void execute(CallingFlds fields) {
            String subValue = padRight("SUB02", 5);
            fields.cfH = subValue;
            fields.cfI = subValue;
            fields.cfJ = subValue;
            // fields.cfK, cfL, and cfM are intentionally not modified,
            // simulating that they were not passed BY REFERENCE in the call from MAIN.
        }
    }
}