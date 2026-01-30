package com.converted.cobol.mainframe.zos.normal;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.DecimalFormat;

/**
 * Convertido de: BDS0702
 */
public class Bds0702 {

    // FILE SECTION: Classes para representar os records de arquivo
    /**
     * Representa o record EMPDETAILS do arquivo EMPFILE.
     * Corresponde a '01 EMPDETAILS'.
     * RECORD CONTAINS 43 CHARACTERS.
     */
    public record EmpDetails(
        // 02 EMPSSN              PIC 9(9).
        String empssn,
        // 02 EMPNAME.
        //    03 EMPSURNAME       PIC X(15).
        String empsurname,
        //    03 EMPFORENAME      PIC X(10).
        String empforename,
        // 02 EMPDATEOFBIRTH.
        //    03 EMPYOB           PIC 9(4).
        String empyob,
        //    03 EMPMOB           PIC 99.
        String empmob,
        //    03 EMPDOB           PIC 99.
        String empdob,
        // 02 EMPGENDER           PIC X.
        String empgender
    ) {
        /**
         * Cria um record EmpDetails a partir de uma linha de texto de largura fixa.
         * @param line A linha de 43 caracteres do arquivo.
         * @return Uma nova instância de EmpDetails.
         */
        public static EmpDetails fromString(String line) {
            // Garante que a linha tenha o comprimento esperado para evitar exceções
            String paddedLine = String.format("%-43s", line);
            
            String empssn = paddedLine.substring(0, 9);
            String empsurname = paddedLine.substring(9, 24);
            String empforename = paddedLine.substring(24, 34);
            String empyob = paddedLine.substring(34, 38);
            String empmob = paddedLine.substring(38, 40);
            String empdob = paddedLine.substring(40, 42);
            String empgender = paddedLine.substring(42, 43);
            
            return new EmpDetails(empssn, empsurname, empforename, empyob, empmob, empdob, empgender);
        }
    }

    // WORKING-STORAGE SECTION
    // 01 FILE-STATUS.
    //    15 WS-EOF              PIC X(1) VALUE 'N'.
    // Em Java, o fim do arquivo (EOF) é detectado por BufferedReader.readLine() retornando null.
    // Uma flag explícita como WS-EOF não é necessária.

    /**
     * Método principal que executa a lógica do programa COBOL.
     * Corresponde a 0000-MAINLINE.
     */
    public void run() {
        // O nome do arquivo "EMPFILE.dat" é uma suposição baseada em "ASSIGN TO DA-S-EMPFILE".
        // A estrutura try-with-resources lida com OPEN e CLOSE (de 1000-BOJ e 3000-EOJ).
        try (BufferedReader empFile = new BufferedReader(new FileReader("EMPFILE.dat"))) {
            
            // PERFORM 1000-BOJ.
            String currentLine = boj(empFile);

            // PERFORM 2000-PROCESS UNTIL WS-EOF = 'Y'.
            while (currentLine != null) {
                currentLine = processRecords(currentLine, empFile);
            }

            // PERFORM 3000-EOJ.
            eoj();

        } catch (IOException e) {
            System.err.println("Ocorreu um erro de I/O: " + e.getMessage());
        }
    }

    /**
     * Corresponde ao parágrafo 1000-BOJ (Begin Of Job).
     * No COBOL original, faz OPEN e o primeiro READ.
     * O OPEN é gerenciado pelo try-with-resources em run().
     * Este método realiza a primeira leitura (priming read).
     * @param reader O BufferedReader para o arquivo de entrada.
     * @return A primeira linha do arquivo, ou null se o arquivo estiver vazio.
     * @throws IOException Se ocorrer um erro de leitura.
     */
    private String boj(BufferedReader reader) throws IOException {
        // READ EMPFILE AT END MOVE 'Y' TO WS-EOF.
        return reader.readLine();
    }

    /**
     * Corresponde ao parágrafo 2000-PROCESS.
     * Exibe os detalhes do registro atual e lê o próximo registro do arquivo.
     * @param line A linha atual do arquivo a ser processada.
     * @param reader O BufferedReader para ler o próximo registro.
     * @return A próxima linha do arquivo, ou null se o fim do arquivo for atingido.
     * @throws IOException Se ocorrer um erro de leitura.
     */
    private String processRecords(String line, BufferedReader reader) throws IOException {
        EmpDetails empDetails = EmpDetails.fromString(line);

        // DISPLAY EMPFORENAME SPACE EMPSURNAME SPACE '- '
        // -    EMPMOB '/' EMPDOB '/' EMPYOB.
        System.out.printf("%s %s - %s/%s/%s%n",
                empDetails.empforename().trim(),
                empDetails.empsurname().trim(),
                empDetails.empmob(),
                empDetails.empdob(),
                empDetails.empyob());

        // READ EMPFILE AT END MOVE 'Y' TO WS-EOF.
        return reader.readLine();
    }

    /**
     * Corresponde ao parágrafo 3000-EOJ (End Of Job).
     * No COBOL original, faz CLOSE e STOP RUN.
     * O CLOSE é gerenciado automaticamente pelo try-with-resources.
     * O STOP RUN é o fim natural da execução do método run().
     */
    private void eoj() {
        // Nenhuma ação explícita é necessária aqui para fechar o arquivo ou parar o programa.
    }

    /**
     * Ponto de entrada da aplicação Java.
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        new Bds0702().run();
    }
}