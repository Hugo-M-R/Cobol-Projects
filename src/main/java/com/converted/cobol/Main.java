package com.converted.cobol;

/**
 * Convertido de: MAIN
 */
public class Main {

    // WORKING-STORAGE SECTION
    private final CallingFlds callingFlds = new CallingFlds();

    /**
     * Represents the 01 CALLING-FLDS structure.
     * Using a class with mutable fields to simulate COBOL's memory layout and
     * pass-by-reference behavior for subprogram calls.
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

    /**
     * Mock implementation of the called program SUB01.
     * In a real-world conversion, this would be its own fully converted class.
     */
    static class Sub01 {
        // Simulates: CALL "SUB01" USING CF-A, CF-B, CF-C, CF-D, CF-E, CF-F, CF-G.
        public static void call(CallingFlds flds) {
            // Simulate modification of passed fields.
            flds.cfA = "SUB01";
            flds.cfB = "SUB01";
            flds.cfC = "SUB01";
            flds.cfD = "SUB01";
            flds.cfE = "SUB01";
            flds.cfF = "SUB01";
            flds.cfG = "SUB01";
        }
    }

    /**
     * Mock implementation of the called program SUB02.
     * In a real-world conversion, this would be its own fully converted class.
     */
    static class Sub02 {
        // Simulates: CALL ... USING CF-H, CF-I, CF-J.
        public static void call(CallingFlds flds) {
            // Simulate modification of passed fields H, I, J as per COBOL comments.
            // K, L, M are not passed and thus not modified by this subprogram.
            flds.cfH = "SUB02";
            flds.cfI = "SUB02";
            flds.cfJ = "SUB02";
        }
    }

    /**
     * Ponto de entrada da aplicação Java.
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        new Main().run();
    }

    /**
     * Corresponde à PROCEDURE DIVISION do programa COBOL.
     */
    public void run() {
        // PROCEDURE DIVISION.
        
        // * Value the W-S variables prior to the call.
        // MOVE 'MAIN' TO CF-A, CF-B, ..., CF-M.
        // PIC X(05) is a 5-byte field. 'MAIN' is 4 bytes, so it's padded with a space.
        final String mainValue = "MAIN ";
        callingFlds.cfA = mainValue;
        callingFlds.cfB = mainValue;
        callingFlds.cfC = mainValue;
        callingFlds.cfD = mainValue;
        callingFlds.cfE = mainValue;
        callingFlds.cfF = mainValue;
        callingFlds.cfG = mainValue;
        callingFlds.cfH = mainValue;
        callingFlds.cfI = mainValue;
        callingFlds.cfJ = mainValue;
        callingFlds.cfK = mainValue;
        callingFlds.cfL = mainValue;
        callingFlds.cfM = mainValue;

        // DISPLAY "Before calling all programs: ".
        System.out.println("Before calling all programs: ");
        // DISPLAY "SUB01 Track: ", CF-A, CF-B, CF-C, CF-D, CF-E, CF-F, CF-G.
        System.out.println("SUB01 Track: " + callingFlds.cfA + callingFlds.cfB + callingFlds.cfC + callingFlds.cfD + callingFlds.cfE + callingFlds.cfF + callingFlds.cfG);
        // DISPLAY "SUB02 Track: ", CF-H, CF-I, CF-J, CF-K, CF-L, CF-M.
        System.out.println("SUB02 Track: " + callingFlds.cfH + callingFlds.cfI + callingFlds.cfJ + callingFlds.cfK + callingFlds.cfL + callingFlds.cfM);
        System.out.println();

        // DISPLAY "Before calling SUB01: ", CF-A, CF-B, CF-C, CF-D, CF-E, CF-F, CF-G.
        System.out.println("Before calling SUB01: " + callingFlds.cfA + callingFlds.cfB + callingFlds.cfC + callingFlds.cfD + callingFlds.cfE + callingFlds.cfF + callingFlds.cfG);

        // CALL "SUB01" USING CF-A, CF-B, CF-C, CF-D, CF-E, CF-F, CF-G.
        Sub01.call(callingFlds);

        // DISPLAY "After calling SUB01: ", CF-A, CF-B, CF-C, CF-D, CF-E, CF-F, CF-G.
        System.out.println("After calling SUB01: " + callingFlds.cfA + callingFlds.cfB + callingFlds.cfC + callingFlds.cfD + callingFlds.cfE + callingFlds.cfF + callingFlds.cfG);
        System.out.println();

        // DISPLAY "Before calling SUB02: ", CF-H, CF-I, CF-J, CF-K, CF-L, CF-M.
        System.out.println("Before calling SUB02: " + callingFlds.cfH + callingFlds.cfI + callingFlds.cfJ + callingFlds.cfK + callingFlds.cfL + callingFlds.cfM);

        // MOVE 'SUB02' TO WS-SUB02.
        // 77 WS-SUB02 PIC X(5).
        String wsSub02 = "SUB02";
        
        // CALL WS-SUB02 USING CF-H, CF-I, CF-J.
        // This is a dynamic call in COBOL. Since the value is known here,
        // we translate it to a direct method call.
        if ("SUB02".equals(wsSub02)) {
            Sub02.call(callingFlds);
        }

        // DISPLAY "After calling SUB02: ", CF-H, CF-I, CF-J, CF-K, CF-L, CF-M.
        System.out.println("After calling SUB02: " + callingFlds.cfH + callingFlds.cfI + callingFlds.cfJ + callingFlds.cfK + callingFlds.cfL + callingFlds.cfM);
        System.out.println();

        // DISPLAY "After calling all programs: ".
        System.out.println("After calling all programs: ");
        // DISPLAY "SUB01 Track: ", CF-A, CF-B, CF-C, CF-D, CF-E, CF-F, CF-G.
        System.out.println("SUB01 Track: " + callingFlds.cfA + callingFlds.cfB + callingFlds.cfC + callingFlds.cfD + callingFlds.cfE + callingFlds.cfF + callingFlds.cfG);
        // DISPLAY "SUB02 Track: ", CF-H, CF-I, CF-J, CF-K, CF-L, CF-M.
        System.out.println("SUB02 Track: " + callingFlds.cfH + callingFlds.cfI + callingFlds.cfJ + callingFlds.cfK + callingFlds.cfL + callingFlds.cfM);

        // GOBACK.
    }
}