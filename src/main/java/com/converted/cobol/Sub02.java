package com.converted.cobol;

/**
 * Convertido de: SUB02
 * This class simulates a COBOL subprogram that receives parameters,
 * modifies them, and dynamically calls another subprogram.
 */
public class Sub02 {

    // WORKING-STORAGE SECTION
    // 01  CALLING-FLDS.
    //     05 CF-K     PIC X(05).
    //     05 CF-L     PIC X(05).
    //     05 CF-M     PIC X(05).
    static class CallingFlds {
        String cfK = " ".repeat(5);
        String cfL = " ".repeat(5);
        String cfM = " ".repeat(5);
    }

    // 05 G-PROG PIC X(05).
    private String gProg = " ".repeat(5);
    
    private final CallingFlds callingFlds = new CallingFlds();

    // LINKAGE SECTION
    // 01  LF-H     PIC X(05).
    // 01  LF-I     PIC X(05).
    // 01  LF-J     PIC X(05).
    public static class LinkageFields {
        public String lfH;
        public String lfI;
        public String lfJ;

        public LinkageFields(String lfH, String lfI, String lfJ) {
            this.lfH = padRight(lfH, 5);
            this.lfI = padRight(lfI, 5);
            this.lfJ = padRight(lfJ, 5);
        }
    }

    /**
     * Main logic of the program, equivalent to PROCEDURE DIVISION.
     * @param linkageFields The parameters passed from the calling program.
     */
    public void run(LinkageFields linkageFields) {
        // PROCEDURE DIVISION USING LF-H, LF-I, LF-J.

        // MOVE 'SUB2' TO CF-K, CF-L, CF-M.
        callingFlds.cfK = padRight("SUB2", 5);
        callingFlds.cfL = padRight("SUB2", 5);
        callingFlds.cfM = padRight("SUB2", 5);

        // DISPLAY "In SUB02:Before Dynamic call - WS fields: ", CF-K, CF-L, CF-M.
        System.out.println("In SUB02:Before Dynamic call - WS fields: " +
                "'" + callingFlds.cfK + "', " +
                "'" + callingFlds.cfL + "', " +
                "'" + callingFlds.cfM + "'");

        // DISPLAY "In SUB02:Before Dynamic call - Link fields: ", LF-H, LF-I, LF-J.
        System.out.println("In SUB02:Before Dynamic call - Link fields: " +
                "'" + linkageFields.lfH + "', " +
                "'" + linkageFields.lfI + "', " +
                "'" + linkageFields.lfJ + "'");

        // MOVE 'SUB2' TO LF-H, LF-I, LF-J.
        linkageFields.lfH = padRight("SUB2", 5);
        linkageFields.lfI = padRight("SUB2", 5);
        linkageFields.lfJ = padRight("SUB2", 5);

        // DISPLAY "In SUB02:After MOVE - Link fields: ", LF-H, LF-I, LF-J.
        System.out.println("In SUB02:After MOVE - Link fields: " +
                "'" + linkageFields.lfH + "', " +
                "'" + linkageFields.lfI + "', " +
                "'" + linkageFields.lfJ + "'");

        // MOVE 'SUB05' TO G-PROG.
        this.gProg = padRight("SUB05", 5);

        // CALL G-PROG USING CF-K, CF-L, CF-M.
        dynamicCall(this.gProg.trim(), this.callingFlds);

        // DISPLAY "In SUB02:After Dynamic call - WS fields: ", CF-K, CF-L, CF-M.
        System.out.println("In SUB02:After Dynamic call - WS fields: " +
                "'" + callingFlds.cfK + "', " +
                "'" + callingFlds.cfL + "', " +
                "'" + callingFlds.cfM + "'");

        // DISPLAY "In SUB02:After Dynamic call - Link fields: ", LF-H, LF-I, LF-J.
        System.out.println("In SUB02:After Dynamic call - Link fields: " +
                "'" + linkageFields.lfH + "', " +
                "'" + linkageFields.lfI + "', " +
                "'" + linkageFields.lfJ + "'");

        // GOBACK.
    }

    /**
     * Simulates the dynamic COBOL CALL statement.
     * @param programName The name of the program to call.
     * @param params The parameters to pass.
     */
    private void dynamicCall(String programName, CallingFlds params) {
        if ("SUB05".equals(programName)) {
            Sub05 sub05 = new Sub05();
            sub05.run(params);
        } else {
            // In a real application, this would throw an exception or
            // use a more robust dynamic loading mechanism (e.g., reflection).
            System.err.println("Error: Program not found - " + programName);
        }
    }

    /**
     * Helper method to pad a string with spaces to the right to a fixed length.
     * @param s The string to pad.
     * @param n The desired length.
     * @return The padded string.
     */
    public static String padRight(String s, int n) {
        if (s == null) {
            return " ".repeat(n);
        }
        return String.format("%-" + n + "." + n + "s", s);
    }

    /**
     * Entry point to run the program.
     * Simulates a MAIN program calling SUB02.
     */
    public static void main(String[] args) {
        // Simulate the state of LinkageFields as passed by a calling program (e.g., MAIN)
        LinkageFields linkageParams = new LinkageFields("MAINH", "MAINI", "MAINJ");

        // Create an instance of the subprogram and run it
        Sub02 sub02 = new Sub02();
        sub02.run(linkageParams);
        
        // After the call, the calling program (MAIN) would see the modified linkageParams
        System.out.println("\nBack in MAIN: Linkage fields are now: " +
                "'" + linkageParams.lfH + "', " +
                "'" + linkageParams.lfI + "', " +
                "'" + linkageParams.lfJ + "'");
    }
}

/**
 * Placeholder for the dynamically called program SUB05.
 * In a real-world conversion, this would be its own complete, converted class.
 * It modifies the passed parameters to simulate COBOL's call-by-reference.
 */
class Sub05 {
    public void run(Sub02.CallingFlds callingFlds) {
        System.out.println("\n>>> In dynamically called SUB05.");
        System.out.println(">>> SUB05 received WS fields: " +
                "'" + callingFlds.cfK + "', " +
                "'" + callingFlds.cfL + "', " +
                "'" + callingFlds.cfM + "'");

        // Simulate modification of passed parameters
        callingFlds.cfK = Sub02.padRight("SUB5", 5);
        callingFlds.cfL = Sub02.padRight("SUB5", 5);
        callingFlds.cfM = Sub02.padRight("SUB5", 5);

        System.out.println(">>> SUB05 modified WS fields to: " +
                "'" + callingFlds.cfK + "', " +
                "'" + callingFlds.cfL + "', " +
                "'" + callingFlds.cfM + "'");
        System.out.println(">>> Exiting SUB05.\n");
    }
}