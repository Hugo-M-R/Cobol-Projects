package com.converted.cobol;

import java.io.*;
import java.math.BigDecimal;
import java.text.DecimalFormat;

/**
 * Convertido de: SUB05
 * This class simulates a COBOL subprogram that modifies its parameters.
 */
public class Sub05 {

    // No WORKING-STORAGE SECTION in the original COBOL program.
    // No FILE SECTION in the original COBOL program.

    /**
     * Corresponds to the PROCEDURE DIVISION.
     * This method accepts mutable StringBuilders to simulate the pass-by-reference
     * behavior of COBOL's LINKAGE SECTION parameters.
     *
     * @param lfK Corresponds to "01 LF-K PIC X(05)."
     * @param lfL Corresponds to "01 LF-L PIC X(05)."
     * @param lfM Corresponds to "01 LF-M PIC X(05)."
     */
    public void procedureDivision(StringBuilder lfK, StringBuilder lfL, StringBuilder lfM) {
        // COBOL: MOVE 'SUB5' TO LF-K, LF-L, LF-M.
        // The literal 'SUB5' is moved to a 5-character field, which results
        // in 'SUB5 ' (left-justified and space-padded).
        String valueToMove = String.format("%-5s", "SUB5");

        lfK.setLength(0);
        lfK.append(valueToMove);

        lfL.setLength(0);
        lfL.append(valueToMove);

        lfM.setLength(0);
        lfM.append(valueToMove);

        // COBOL: DISPLAY "In SUB05:After MOVE - Link fields: ", LF-K, LF-L, LF-M.
        System.out.println("In SUB05:After MOVE - Link fields: " + lfK + lfL + lfM);

        // COBOL: GOBACK.
        // This is an implicit return at the end of the Java method.
    }

    /**
     * Ponto de entrada.
     * This main method acts as a "calling program" to demonstrate the functionality
     * of the converted COBOL subprogram. It sets up parameters, calls the
     * subprogram's logic, and shows the result.
     */
    public static void main(String[] args) {
        // Create an instance of the converted program
        Sub05 sub05 = new Sub05();

        // Define and initialize the parameters (Linkage Section fields)
        // Using StringBuilder to simulate COBOL's pass-by-reference for data items.
        StringBuilder lfK = new StringBuilder("AAAAA"); // from LF-K PIC X(05)
        StringBuilder lfL = new StringBuilder("BBBBB"); // from LF-L PIC X(05)
        StringBuilder lfM = new StringBuilder("CCCCC"); // from LF-M PIC X(05)

        // Display values before calling the subprogram
        System.out.println("In Main: Before CALL - Link fields: " + lfK + lfL + lfM);

        // Call the subprogram logic, passing the parameters
        // This is equivalent to a COBOL CALL 'SUB05' USING ...
        sub05.procedureDivision(lfK, lfL, lfM);

        // Display values after the subprogram has modified them
        System.out.println("In Main: After CALL - Link fields:  " + lfK + lfL + lfM);
    }
}