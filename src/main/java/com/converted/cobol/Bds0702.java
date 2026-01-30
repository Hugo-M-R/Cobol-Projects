package com.converted.cobol;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.DecimalFormat;

/**
 * Convertido de: BDS0702
 * Este programa lê um arquivo de registros de funcionários e exibe
 * informações formatadas de cada registro na saída padrão.
 */
public class Bds0702 {

    // --- FILE SECTION ---

    /**
     * Representa o registro EMPDETAILS do arquivo EMPFILE.
     * Corresponde a:
     * 01  EMPDETAILS.
     *     02 EMPSSN              PIC 9(9).
     *     02 EMPNAME.
     *        03 EMPSURNAME       PIC X(15).
     *        03 EMPFORENAME      PIC X(10).
     *     02 EMPDATEOFBIRTH.
     *        03 EMPYOB           PIC 9(4).
     *        03 EMPMOB           PIC 99.
     *        03 EMPDOB           PIC 99.
     *     02 EMPGENDER           PIC X.
     */
    public record EmpDetails(
        String empssn,
        String empsurname,
        String empforename,
        String empyob,
        String empmob,
        String empdob,
        String empgender
    ) {
        /**
         * Analisa uma linha de 43 caracteres do arquivo e a converte em um objeto EmpDetails.
         * @param line A linha lida do arquivo.
         * @return Um objeto EmpDetails preenchido.
         */
        public static EmpDetails parse(String line) {
            if (line == null || line.length() < 43) {
                // Garante que a linha tenha o comprimento esperado para evitar exceções,
                // preenchendo com espaços se for mais curta.
                line = String.format("%-43s", line == null ? "" : line);
            }
            return new EmpDetails(
                line.substring(0, 9),   // EMPSSN
                line.substring(9, 24),  // EMPSURNAME
                line.substring(24, 34), // EMPFORENAME
                line.substring(34, 38), // EMPYOB
                line.substring(38, 40), // EMPMOB
                line.substring(40, 42), // EMPDOB
                line.substring(42, 43)  // EMPGENDER
            );
        }
    }

    // --- WORKING-STORAGE SECTION ---

    // 01 FILE-STATUS.
    //    15 WS-EOF              PIC X(1) VALUE 'N'.
    private boolean wsEof = false;

    // Variável para armazenar o registro atual lido do arquivo.
    private EmpDetails empDetails;

    // Nome do arquivo de entrada, correspondente a 'ASSIGN TO DA-S-EMPFILE'.
    private static final String EMPFILE_FILENAME = "EMPFILE.dat";

    /**
     * Método principal de execução, correspondente a 0000-MAINLINE.
     */
    public void run() {
        // O bloco try-with-resources gerencia a abertura (OPEN) e o fechamento (CLOSE) do arquivo.
        try (BufferedReader empFileReader = new BufferedReader(new FileReader(EMPFILE_FILENAME))) {
            
            // PERFORM 1000-BOJ.
            perform1000Boj(empFileReader);

            // PERFORM 2000-PROCESS UNTIL WS-EOF = 'Y'.
            while (!wsEof) {
                perform2000Process(empFileReader);
            }

            // PERFORM 3000-EOJ.
            perform3000Eoj();

        } catch (FileNotFoundException e) {
            System.err.println("Erro: Arquivo de entrada não encontrado: " + EMPFILE_FILENAME);
        } catch (IOException e) {
            System.err.println("Ocorreu um erro de I/O: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Corresponde ao parágrafo 1000-BOJ (Begin-Of-Job).
     * Realiza a leitura inicial (priming read) do arquivo.
     * @param reader O leitor de arquivo.
     * @throws IOException Se ocorrer um erro de leitura.
     */
    private void perform1000Boj(BufferedReader reader) throws IOException {
        // OPEN INPUT EMPFILE é tratado pelo try-with-resources no método run().
        
        // READ EMPFILE AT END MOVE 'Y' TO WS-EOF.
        readEmpfile(reader);
    }

    /**
     * Corresponde ao parágrafo 2000-PROCESS.
     * Processa o registro atual e lê o próximo.
     * @param reader O leitor de arquivo.
     * @throws IOException Se ocorrer um erro de leitura.
     */
    private void perform2000Process(BufferedReader reader) throws IOException {
        // DISPLAY EMPFORENAME SPACE EMPSURNAME SPACE '- ' EMPMOB '/' EMPDOB '/' EMPYOB.
        System.out.printf("%s %s - %s/%s/%s%n",
            empDetails.empforename().trim(),
            empDetails.empsurname().trim(),
            empDetails.empmob(),
            empDetails.empdob(),
            empDetails.empyob());

        // READ EMPFILE AT END MOVE 'Y' TO WS-EOF.
        readEmpfile(reader);
    }

    /**
     * Corresponde ao parágrafo 3000-EOJ (End-Of-Job).
     * Finaliza a execução.
     */
    private void perform3000Eoj() {
        // CLOSE EMPFILE é tratado pelo try-with-resources no método run().
        // STOP RUN é o final implícito do método run().
    }

    /**
     * Método auxiliar que encapsula a lógica de leitura do arquivo (READ EMPFILE).
     * @param reader O leitor de arquivo.
     * @throws IOException Se ocorrer um erro de leitura.
     */
    private void readEmpfile(BufferedReader reader) throws IOException {
        String line = reader.readLine();
        if (line == null) {
            // AT END MOVE 'Y' TO WS-EOF.
            this.wsEof = true;
        } else {
            this.empDetails = EmpDetails.parse(line);
        }
    }

    /**
     * Ponto de entrada da aplicação.
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        // Para executar, crie um arquivo chamado EMPFILE.dat com registros de 43 caracteres.
        // Exemplo de registro:
        // 123456789DOE            JOHN      19850321M
        // 987654321SMITH          JANE      19921110F
        new Bds0702().run();
    }
}