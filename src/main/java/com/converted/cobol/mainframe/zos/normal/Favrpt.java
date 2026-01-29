package com.converted.cobol.mainframe.zos.normal;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;

/**
 * Convertido de: FAVRPT
 * REMARKS: Este programa lê um arquivo de dados de bandas, calcula o custo total
 * e grava um novo arquivo com o custo calculado.
 */
public class Favrpt {

    // --- File Record Structures ---

    /**
     * Representa o registro de entrada FAV-RECORD.
     * Corresponde a: FD FAVIN
     */
    private static class FavRecord {
        private final String groupName;              // PIC X(30)
        private final int numberOfMusicians;         // PIC 9(02)
        private final String musicalGenre;           // PIC X(12)
        private final BigDecimal cdCost;             // PIC 9(3)V99
        private final BigDecimal shippingCost;       // PIC 9(2)V99
        private final BigDecimal tax;                // PIC 9(2)V99
        private final String groupIsStillTogether;   // PIC X

        public FavRecord(String line) {
            if (line.length() < 58) {
                throw new IllegalArgumentException("Input record line is too short. Expected 58, got " + line.length());
            }
            this.groupName = line.substring(0, 30);
            this.numberOfMusicians = Integer.parseInt(line.substring(30, 32));
            this.musicalGenre = line.substring(32, 44);
            this.cdCost = new BigDecimal(line.substring(44, 49)).movePointLeft(2);
            this.shippingCost = new BigDecimal(line.substring(49, 53)).movePointLeft(2);
            this.tax = new BigDecimal(line.substring(53, 57)).movePointLeft(2);
            this.groupIsStillTogether = line.substring(57, 58);
        }
    }

    /**
     * Representa o registro de saída FAVOUT-RECORD.
     * Corresponde a: FD FAVOUT
     */
    private static class FavoutRecord {
        private String groupName;              // PIC X(30)
        private int numberOfMusicians;         // PIC 9(02)
        private String musicalGenre;           // PIC X(12)
        private BigDecimal cdCost;             // PIC 9(3)V99
        private BigDecimal shippingCost;       // PIC 9(2)V99
        private BigDecimal tax;                // PIC 9(2)V99
        private String groupIsStillTogether;   // PIC X
        private BigDecimal totalCost;          // PIC 9(3)V99

        /**
         * Formata o registro para uma string de largura fixa para gravação em arquivo.
         * O registro de saída tem 63 caracteres.
         */
        public String format() {
            StringBuilder sb = new StringBuilder(63);
            sb.append(String.format("%-30.30s", groupName));
            sb.append(String.format("%02d", numberOfMusicians));
            sb.append(String.format("%-12.12s", musicalGenre));
            sb.append(formatDecimal(cdCost, 5));
            sb.append(formatDecimal(shippingCost, 4));
            sb.append(formatDecimal(tax, 4));
            sb.append(String.format("%-1.1s", groupIsStillTogether));
            sb.append(formatDecimal(totalCost, 5));
            return sb.toString();
        }

        private String formatDecimal(BigDecimal value, int length) {
            String unscaled = value.setScale(2, RoundingMode.HALF_UP).unscaledValue().toString();
            return String.format("%0" + length + "d", Long.parseLong(unscaled));
        }
    }

    // --- WORKING-STORAGE SECTION ---
    // WS-FILE-STATUS é tratado por exceções e verificação de null em readLine()
    // WS-Calculated-Values não é usado, o cálculo é direto para FO-Total-Cost

    /**
     * Método principal que executa a lógica do programa COBOL.
     * Corresponde a: 0000-Mainline
     */
    public void run() {
        try {
            perform1000BeginJob();
            perform2000Process();
        } catch (IOException e) {
            System.err.println("Erro de I/O: " + e.getMessage());
            // Em COBOL, isso seria um WS-Favin-Status ou WS-Favout-Status diferente de '00'
        } finally {
            perform3000EndJob();
        }
    }

    /**
     * Prepara os arquivos para processamento.
     * Corresponde a: 1000-Begin-Job
     * A abertura real dos arquivos é gerenciada pelo try-with-resources em perform2000Process.
     * Este método serve para manter a estrutura do programa original.
     */
    private void perform1000BeginJob() {
        System.out.println("Iniciando o trabalho...");
    }

    /**
     * Processa os registros do arquivo de entrada e grava no arquivo de saída.
     * Corresponde a: 2000-Process
     * @throws IOException se ocorrer um erro de leitura ou escrita.
     */
    private void perform2000Process() throws IOException {
        String favinFileName = "FAVIN.dat";
        String favoutFileName = "FAVOUT.dat";

        try (BufferedReader favin = new BufferedReader(new FileReader(favinFileName));
             BufferedWriter favout = new BufferedWriter(new FileWriter(favoutFileName))) {

            // A leitura inicial e o loop UNTIL WS-Favin-EOF são combinados aqui.
            String line;
            while ((line = favin.readLine()) != null) {
                perform5010MoveFavinValues(line, favout);
            }
        }
    }

    /**
     * Move dados do registro de entrada para o de saída, calcula o custo total e grava.
     * Corresponde a: 5010-Move-Favin-Values
     * @param line A linha lida do arquivo de entrada.
     * @param writer O escritor para o arquivo de saída.
     * @throws IOException se ocorrer um erro de escrita.
     */
    private void perform5010MoveFavinValues(String line, BufferedWriter writer) throws IOException {
        FavRecord favinRec = new FavRecord(line);
        FavoutRecord favoutRec = new FavoutRecord();

        // MOVE FI-Group-Name TO FO-Group-Name.
        favoutRec.groupName = favinRec.groupName;
        // MOVE FI-Number-Of-Musicians TO FO-Number-Of-Musicians.
        favoutRec.numberOfMusicians = favinRec.numberOfMusicians;
        // MOVE FI-Musical-Genre TO FO-Musical-Genre.
        favoutRec.musicalGenre = favinRec.musicalGenre;
        // MOVE FI-CD-Cost TO FO-CD-Cost.
        favoutRec.cdCost = favinRec.cdCost;
        // MOVE FI-Shipping-Cost TO FO-Shipping-Cost.
        favoutRec.shippingCost = favinRec.shippingCost;
        // MOVE FI-Tax TO FO-Tax.
        favoutRec.tax = favinRec.tax;
        // MOVE FI-Group-Is-Still-Together TO FO-Group-Is-Still-Together.
        // Nota: O COBOL original tinha um erro de digitação (movendo para si mesmo).
        // A intenção clara era mover para o registro de saída.
        favoutRec.groupIsStillTogether = favinRec.groupIsStillTogether;

        // COMPUTE FO-Total-Cost = FO-CD-Cost + FO-Shipping-Cost + FO-Tax.
        favoutRec.totalCost = favoutRec.cdCost
                .add(favoutRec.shippingCost)
                .add(favoutRec.tax);

        // WRITE FAVOUT-REC. (Corrigido para FAVOUT-RECORD)
        writer.write(favoutRec.format());
        writer.newLine();
    }

    /**
     * Finaliza o processamento.
     * Corresponde a: 3000-End-Job
     * O fechamento dos arquivos é gerenciado automaticamente pelo try-with-resources.
     */
    private void perform3000EndJob() {
        System.out.println("Trabalho finalizado.");
    }

    /**
     * Ponto de entrada da aplicação Java.
     * @param args Argumentos da linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        new Favrpt().run();
    }
}