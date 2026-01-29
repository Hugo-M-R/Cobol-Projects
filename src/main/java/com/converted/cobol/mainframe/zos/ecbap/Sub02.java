package com.converted.cobol.mainframe.zos.ecbap;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

/**
 * Convertido de: SUB02
 * This class represents a subprogram and is designed to be called by another program.
 * The main method serves as a test driver to simulate a call.
 * For the dynamic call to work, a class named 'Sub05' must exist in this package
 * with a public method: public void run(Sub02.CallingFlds params)
 */
public class Sub02 {

    // WORKING-STORAGE SECTION
    // 01  CALLING-FLDS.
    //     05 CF-K     PIC X(05).
    //     05 CF-L     PIC X(05).
    //     05 CF-M     PIC X(05).
    private final CallingFlds callingFlds = new CallingFlds();

    // 05 G-PROG PIC X(05).
    private String gProg;

    /**
     * Represents the CALLING-FLDS structure from WORKING-STORAGE.
     * Using a mutable class to simulate pass-by-reference for CALL statements.
     */
    public static class CallingFlds {
        public String cfK;
        public String cfL;
        public String cfM;
    }

    /**
     * Represents the LINKAGE SECTION parameters.
     * Using a mutable class to simulate how COBOL passes parameters by reference.
     */
    public static class LinkageParams {
        // 01  LF-H     PIC X(05).
        public String lfH;
        // 01  LF-I     PIC X(05).
        public String lfI;
        // 01  LF-J     PIC X(05).
        public String lfJ;
    }

    /**
     * Main entry point for the program logic, equivalent to PROCEDURE DIVISION.
     * @param linkageParams The parameters passed from the calling program (LINKAGE SECTION).
     */
    public void run(LinkageParams linkageParams) {
        // PROCEDURE DIVISION USING LF-H, LF-I, LF-J.

        // MOVE 'SUB2' TO CF-K, CF-L, CF-M.
        callingFlds.cfK = padRight("SUB2", 5);
        callingFlds.cfL = padRight("SUB2", 5);
        callingFlds.cfM = padRight("SUB2", 5);

        // DISPLAY "In SUB02:Before Dynamic call - WS fields: ", CF-K, CF-L, CF-M.
        System.out.println("In SUB02:Before Dynamic call - WS fields: " +
                "[" + callingFlds.cfK + "]" +
                "[" + callingFlds.cfL + "]" +
                "[" + callingFlds.cfM + "]");

        // DISPLAY "In SUB02:Before Dynamic call - Link fields: ", LF-H, LF-I, LF-J.
        System.out.println("In SUB02:Before Dynamic call - Link fields: " +
                "[" + linkageParams.lfH + "]" +
                "[" + linkageParams.lfI + "]" +
                "[" + linkageParams.lfJ + "]");

        // MOVE 'SUB2' TO LF-H, LF-I, LF-J.
        linkageParams.lfH = padRight("SUB2", 5);
        linkageParams.lfI = padRight("SUB2", 5);
        linkageParams.lfJ = padRight("SUB2", 5);

        // DISPLAY "In SUB02:After MOVE - Link fields: ", LF-H, LF-I, LF-J.
        System.out.println("In SUB02:After MOVE - Link fields: " +
                "[" + linkageParams.lfH + "]" +
                "[" + linkageParams.lfI + "]" +
                "[" + linkageParams.lfJ + "]");

        // MOVE 'SUB05' TO G-PROG.
        this.gProg = padRight("SUB05", 5).trim(); // Trim for class name lookup

        // CALL G-PROG USING CF-K, CF-L, CF-M.
        // This is a dynamic call, implemented using Java Reflection.
        try {
            String className = this.getClass().getPackage().getName() + "." + this.gProg;
            Class<?> calledClass = Class.forName(className);
            Constructor<?> constructor = calledClass.getDeclaredConstructor();
            Object calledInstance = constructor.newInstance();
            Method runMethod = calledClass.getMethod("run", CallingFlds.class);
            runMethod.invoke(calledInstance, this.callingFlds);
        } catch (Exception e) {
            System.err.println("Error during dynamic call to " + this.gProg + ": " + e.getMessage());
            // In a real application, this would be handled more robustly.
            // For this conversion, we print the error and continue.
            e.printStackTrace();
        }

        // DISPLAY "In SUB02:After Dynamic call - WS fields: ", CF-K, CF-L, CF-M.
        System.out.println("In SUB02:After Dynamic call - WS fields: " +
                "[" + callingFlds.cfK + "]" +
                "[" + callingFlds.cfL + "]" +
                "[" + callingFlds.cfM + "]");

        // DISPLAY "In SUB02:After Dynamic call - Link fields: ", LF-H, LF-I, LF-J.
        System.out.println("In SUB02:After Dynamic call - Link fields: " +
                "[" + linkageParams.lfH + "]" +
                "[" + linkageParams.lfI + "]" +
                "[" + linkageParams.lfJ + "]");

        // GOBACK.
    }

    /**
     * Ponto de entrada - Simula um programa chamador para testar SUB02.
     */
    public static void main(String[] args) {
        System.out.println("--- Simulating call to SUB02 from a MAIN program ---");

        // Prepare parameters as if a calling program (e.g., MAIN) is passing them.
        LinkageParams params = new LinkageParams();
        params.lfH = padRight("MAIN", 5);
        params.lfI = padRight("MAIN", 5);
        params.lfJ = padRight("MAIN", 5);

        System.out.println("MAIN: Before calling SUB02, params are: " +
                "[" + params.lfH + "]" +
                "[" + params.lfI + "]" +
                "[" + params.lfJ + "]");
        System.out.println("------------------------------------------------------");

        // Create an instance of the subprogram and run it.
        Sub02 sub02 = new Sub02();
        sub02.run(params);

        System.out.println("------------------------------------------------------");
        System.out.println("MAIN: After returning from SUB02, params are: " +
                "[" + params.lfH + "]" +
                "[" + params.lfI + "]" +
                "[" + params.lfJ + "]");
        System.out.println("--- Simulation finished ---");
    }

    /**
     * Helper method to simulate COBOL's PIC X(n) by padding with spaces.
     * @param s The string to pad.
     * @param n The total length.
     * @return The right-padded string of length n.
     */
    private static String padRight(String s, int n) {
        if (s == null) {
            s = "";
        }
        // Truncate if longer, pad if shorter
        return String.format("%-" + n + "." + n + "s", s);
    }
}