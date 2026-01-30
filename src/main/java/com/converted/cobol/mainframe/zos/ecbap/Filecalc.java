package com.converted.cobol.mainframe.zos.ecbap;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.text.DecimalFormat;

/**
 * Convertido de: FILECALC
 * This program reads a file of input values into INVALS-WS
 * The operation read into the W-S structure drives the arithmetic
 */
public class Filecalc {

    // --- WORKING-STORAGE SECTION ---

    // 01 INVALS-EOF PIC X(01) VALUE SPACE.
    private boolean invalsEof = false;

    // 01 INVALS-WS.
    private final InvalsWs invalsWs = new InvalsWs();

    // --- FILE-CONTROL ---
    // SELECT INVALS ASSIGN TO UT-S-INVALS
    private static final String INVALS_FILENAME = "invals.dat";

    // --- Constants for formatting and precision ---
    // For PIC 99999.99+
    private static final DecimalFormat RESULT_DIS_FORMAT = new DecimalFormat("00000.00+;-00000.00");
    // For COMPUTE and DIVIDE precision
    private static final MathContext MC = new MathContext(15, RoundingMode.HALF_UP);

    /**
     * Represents the INVALS-WS structure from WORKING-STORAGE.
     */
    static class InvalsWs {
        // 05 OPERATION PIC X(01).
        char operation;
        // 05 INVALS-1 PIC S99V99.
        BigDecimal invals1;
        // 05 INVALS-2 PIC S99.
        BigDecimal invals2;
        // 05 INVALS-RESULT PIC S99999V99.
        BigDecimal invalsResult;
        // 05 INVALS-RESULT-DIS PIC 99999.99+.
        String invalsResultDis;

        /**
         * Corresponds to INITIALIZE INVALS-WS.
         */
        public void initialize() {
            operation = ' ';
            invals1 = BigDecimal.ZERO;
            invals2 = BigDecimal.ZERO;
            invalsResult = BigDecimal.ZERO;
            invalsResultDis = "00000.00+";
        }

        /**
         * Parses a fixed-width string from the input file into this record.
         * The COBOL READ...INTO handles this parsing.
         * @param line The 80-character line from the input file.
         */
        public void parse(String line) {
            if (line.length() < 7) {
                System.err.println("Warning: Input line is too short, skipping: " + line);
                initialize();
                return;
            }
            // 05 OPERATION PIC X(01).
            this.operation = line.charAt(0);
            // 05 INVALS-1 PIC S99V99. (Positions 2-5)
            this.invals1 = new BigDecimal(line.substring(1, 5)).movePointLeft(2);
            // 05 INVALS-2 PIC S99. (Positions 6-7)
            this.invals2 = new BigDecimal(line.substring(5, 7));
        }
    }

    /**
     * Default constructor.
     */
    public Filecalc() {
        // Initialization of member variables is done at declaration.
    }

    /**
     * Main execution method, equivalent to the PROCEDURE DIVISION.
     */
    public void run() {
        try (BufferedReader invalsReader = new BufferedReader(new FileReader(INVALS_FILENAME))) {
            // PERFORM 000-Housekeeping.
            housekeeping(invalsReader);
            
            // PERFORM 100-Main UNTIL INVALS-EOF = 'Y'.
            while (!invalsEof) {
                mainLogic(invalsReader);
            }
            
            // PERFORM 900-CLOSE-FILES.
            closeFiles();

        } catch (FileNotFoundException e) {
            System.err.println("Error: Input file not found: " + INVALS_FILENAME);
        } catch (IOException e) {
            System.err.println("Error reading file: " + INVALS_FILENAME);
            e.printStackTrace();
        }
        // GOBACK.
    }

    /**
     * Corresponds to the 000-Housekeeping paragraph.
     */
    private void housekeeping(BufferedReader invalsReader) throws IOException {
        // INITIALIZE INVALS-WS.
        invalsWs.initialize();
        // PERFORM 300-OPEN-FILES. (Handled by try-with-resources in run())
        openFiles();
        
        // Priming Read
        // PERFORM 400-Read-INVALS.
        readInvals(invalsReader);
    }

    /**
     * Corresponds to the 100-Main paragraph.
     */
    private void mainLogic(BufferedReader invalsReader) throws IOException {
        // IF DO-ADD... ELSE IF...
        switch (invalsWs.operation) {
            case 'A': // 88 DO-ADD
                add();
                break;
            case 'S': // 88 DO-SUB
                subtract();
                break;
            case 'M': // 88 DO-MUL
                multiply();
                break;
            case 'D': // 88 DO-DIV
                divide();
                break;
            case 'R': // 88 DO-SQR
                sqrt();
                break;
            default:
                System.err.println("Unknown operation: " + invalsWs.operation);
                break;
        }

        // DISPLAY INVALS-RESULT.
        System.out.println(invalsWs.invalsResult.setScale(2, RoundingMode.HALF_UP));
        
        // DISPLAY INVALS-RESULT-DIS.
        System.out.println(invalsWs.invalsResultDis);

        // PERFORM 400-Read-INVALS.
        readInvals(invalsReader);
    }

    /**
     * Corresponds to the 300-Open-Files paragraph.
     */
    private void openFiles() {
        // OPEN INPUT INVALS.
        // This logic is handled by the try-with-resources block in the run() method.
    }

    /**
     * Corresponds to the 400-Read-INVALS paragraph.
     */
    private void readInvals(BufferedReader reader) throws IOException {
        // READ INVALS INTO INVALS-WS
        String line = reader.readLine();
        
        // AT END MOVE "Y" TO INVALS-EOF
        if (line == null) {
            invalsEof = true;
        } else {
            invalsWs.parse(line);
        }
    }

    /**
     * Corresponds to the 501-ADD paragraph.
     */
    private void add() {
        // DISPLAY "Add".
        System.out.println("Add");
        // ADD INVALS-1, INVALS-2 GIVING INVALS-RESULT INVALS-RESULT-DIS.
        invalsWs.invalsResult = invalsWs.invals1.add(invalsWs.invals2);
        invalsWs.invalsResultDis = RESULT_DIS_FORMAT.format(invalsWs.invalsResult);
    }

    /**
     * Corresponds to the 502-SUBTRACT paragraph.
     */
    private void subtract() {
        // DISPLAY "Subtract".
        System.out.println("Subtract");
        // SUBTRACT INVALS-2 FROM INVALS-1 GIVING INVALS-RESULT INVALS-RESULT-DIS.
        invalsWs.invalsResult = invalsWs.invals1.subtract(invalsWs.invals2);
        invalsWs.invalsResultDis = RESULT_DIS_FORMAT.format(invalsWs.invalsResult);
    }

    /**
     * Corresponds to the 503-MULTIPLY paragraph.
     */
    private void multiply() {
        // DISPLAY "Mulitply".
        System.out.println("Mulitply");
        // MULTIPLY INVALS-1 BY INVALS-2 GIVING INVALS-RESULT INVALS-RESULT-DIS.
        invalsWs.invalsResult = invalsWs.invals1.multiply(invalsWs.invals2);
        invalsWs.invalsResultDis = RESULT_DIS_FORMAT.format(invalsWs.invalsResult);
    }

    /**
     * Corresponds to the 504-DIVIDE paragraph.
     */
    private void divide() {
        // DISPLAY "Divide".
        System.out.println("Divide");
        // DIVIDE INVALS-2 BY INVALS-1 GIVING INVALS-RESULT INVALS-RESULT-DIS.
        // Java equivalent: invalsResult = invals2 / invals1
        if (invalsWs.invals1.compareTo(BigDecimal.ZERO) == 0) {
            System.err.println("Error: Division by zero. Result set to 0.");
            invalsWs.invalsResult = BigDecimal.ZERO;
        } else {
            // COBOL: DIVIDE A BY B -> A / B
            invalsWs.invalsResult = invalsWs.invals2.divide(invalsWs.invals1, MC);
        }
        invalsWs.invalsResultDis = RESULT_DIS_FORMAT.format(invalsWs.invalsResult);
    }

    /**
     * Corresponds to the 505-SQRT paragraph.
     */
    private void sqrt() {
        // DISPLAY "Square Root".
        System.out.println("Square Root");
        // COMPUTE INVALS-RESULT ... = FUNCTION SQRT(INVALS-1).
        if (invalsWs.invals1.signum() < 0) {
            System.err.println("Error: Square root of a negative number. Result set to 0.");
            invalsWs.invalsResult = BigDecimal.ZERO;
        } else {
            invalsWs.invalsResult = invalsWs.invals1.sqrt(MC);
        }
        invalsWs.invalsResultDis = RESULT_DIS_FORMAT.format(invalsWs.invalsResult);
    }

    /**
     * Corresponds to the 900-CLOSE-FILES paragraph.
     */
    private void closeFiles() {
        // CLOSE INVALS.
        // This logic is handled automatically by the run() method's try-with-resources block.
    }

    /**
     * Entry point for the application.
     * @param args Command line arguments (not used).
     */
    public static void main(String[] args) {
        new Filecalc().run();
    }
}