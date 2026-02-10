package com.converted.cobol.mainframe.zos.ecbap;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Serviço de aplicação principal que orquestra a conversão do programa COBOL FAVRFP.
 * Este serviço lê requisições de propostas (RFPs), valida-as, calcula os custos
 * e gera dois arquivos de saída: um arquivo de dados de propostas e um relatório formatado.
 */
public class FavrfpApplicationService {

    // Nomes dos arquivos de I/O. Em uma aplicação real, seriam configuráveis.
    private static final String RFPIN_FILENAME = "favrfp.dat.txt";
    private static final String PROPOSAL_FILENAME = "proposal.dat.txt";
    private static final String REPORT_FILENAME = "prop-report.rpt";

    private final RfpValidator rfpValidator;
    private final ProposalCalculationService proposalCalculationService;

    /**
     * Constrói o serviço de aplicação, inicializando os serviços de domínio necessários.
     */
    public FavrfpApplicationService() {
        this.rfpValidator = new RfpValidator();
        this.proposalCalculationService = new ProposalCalculationService();
    }

    /**
     * Ponto de entrada da aplicação. Instancia o serviço e executa o processo.
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        new FavrfpApplicationService().run();
    }

    /**
     * Orquestra o fluxo principal do programa: abrir arquivos, processar registros e fechar arquivos.
     * Corresponde ao parágrafo 0000-Mainline do COBOL.
     */
    public void run() {
        System.out.println("*** Programa FavrfpApplicationService - Início da Execução ***");

        // Usando try-with-resources para garantir que os arquivos sejam fechados automaticamente.
        try (
            BufferedReader rfpReader = Files.newBufferedReader(Paths.get(RFPIN_FILENAME));
            ProposalDataWriter proposalWriter = new ProposalDataWriter(PROPOSAL_FILENAME);
            ProposalReportWriter reportWriter = new ProposalReportWriter(REPORT_FILENAME)
        ) {
            processRfpFile(rfpReader, proposalWriter, reportWriter);

        } catch (IOException e) {
            System.err.println("** ERRO CRÍTICO DE I/O **: Não foi possível abrir ou processar os arquivos.");
            System.err.println("Detalhes: " + e.getMessage());
            // Em COBOL, isso seria um GOBACK com status de erro.
            return;
        }

        System.out.println("*** Programa FavrfpApplicationService - Fim da Execução ***");
    }

    /**
     * Processa o arquivo de entrada RFPIN linha por linha.
     * Corresponde ao parágrafo 2000-Process do COBOL.
     *
     * @param rfpReader Leitor para o arquivo de entrada.
     * @param proposalWriter Escritor para o arquivo de dados de propostas.
     * @param reportWriter Escritor para o arquivo de relatório.
     * @throws IOException Se ocorrer um erro de leitura.
     */
    private void processRfpFile(BufferedReader rfpReader, ProposalDataWriter proposalWriter, ProposalReportWriter reportWriter) throws IOException {
        String line;
        int recordsRead = 0;
        while ((line = rfpReader.readLine()) != null) {
            recordsRead++;
            // Corresponde a 5100-Read-RFPIN
            RequestForProposal rfp = RfpFileParser.parse(line);

            // Corresponde a 2180-Validate-RFP-Record
            List<String> validationErrors = rfpValidator.validate(rfp);

            if (validationErrors.isEmpty()) {
                // Corresponde a IF WS-RFP-Valid
                processValidRfp(rfp, proposalWriter, reportWriter);
            } else {
                // Corresponde ao ELSE do IF WS-RFP-Valid
                logInvalidRfp(rfp, validationErrors, line);
            }
        }
        reportWriter.printFooter();
        System.out.printf("Total de registros lidos do arquivo de entrada: %d%n", recordsRead);
        System.out.printf("Total de propostas geradas (registros válidos): %d%n", reportWriter.getProposalsWritten());
    }

    /**
     * Processa um registro de RFP válido, calculando a proposta e escrevendo nos arquivos de saída.
     * Corresponde à lógica dentro do IF WS-RFP-Valid no parágrafo 2100-Create-RFP.
     *
     * @param rfp O registro de RFP válido.
     * @param proposalWriter O escritor do arquivo de dados.
     * @param reportWriter O escritor do arquivo de relatório.
     * @throws IOException Se ocorrer um erro de escrita.
     */
    private void processValidRfp(RequestForProposal rfp, ProposalDataWriter proposalWriter, ProposalReportWriter reportWriter) throws IOException {
        // Corresponde a 2120, 2130, 2140 e COMPUTE
        Proposal proposal = proposalCalculationService.calculateProposal(rfp);

        // Corresponde a 6000-Write-Proposal
        proposalWriter.write(proposal);

        // Corresponde a 6100-Write-R1
        reportWriter.printDetailLine(proposal);
    }

    /**
     * Exibe no console as informações sobre um registro de RFP inválido.
     *
     * @param rfp O RFP que falhou na validação.
     * @param errors A lista de erros de validação.
     * @param rawLine A linha original do arquivo.
     */
    private void logInvalidRfp(RequestForProposal rfp, List<String> errors, String rawLine) {
        System.out.println("-------------------------------------------------");
        System.out.println("*** Aviso *** Registro de RFP inválido encontrado.");
        System.out.println("* Este registro não foi processado. *");
        System.out.println("Linha original: " + rawLine);
        errors.forEach(error -> System.out.println("  - Motivo: " + error));
        System.out.println("-------------------------------------------------");
    }
}

// --- DOMAIN MODEL ---

/**
 * Representa um músico com nome e sobrenome.
 * É um Value Object, pois sua identidade é definida por seus atributos.
 *
 * @param lastName Sobrenome do músico.
 * @param firstName Primeiro nome do músico.
 */
record Musician(String lastName, String firstName) {}

/**
 * Representa uma "Request for Proposal" (RFP) lida do arquivo de entrada.
 * É uma Entidade, pois representa uma solicitação de negócio única que será processada.
 *
 * @param artistAcctNo Número da conta do artista.
 * @param musicalGenre Gênero musical.
 * @param musician Objeto Musician com os dados do músico.
 * @param instrumentType Tipo de instrumento solicitado.
 * @param instrumentQuality Qualidade do instrumento (Novo, Usado, Premium).
 * @param maxBudget Orçamento máximo do músico.
 * @param shipTo Destino do envio (Dentro ou fora do país).
 */
record RequestForProposal(
    String artistAcctNo,
    MusicalGenre musicalGenre,
    Musician musician,
    InstrumentType instrumentType,
    InstrumentQuality instrumentQuality,
    BigDecimal maxBudget,
    ShippingDestination shipTo
) {}

/**
 * Representa uma Proposta calculada a partir de um RFP válido.
 * É uma Entidade, pois é o principal artefato de negócio gerado pelo sistema.
 *
 * @param rfp O RFP original que deu origem a esta proposta.
 * @param totalCost Custo total do instrumento (preço base + frete + imposto).
 * @param shippingCost Custo do frete.
 * @param tax Custo do imposto.
 */
record Proposal(
    RequestForProposal rfp,
    BigDecimal totalCost,
    BigDecimal shippingCost,
    BigDecimal tax
) {}

/**
 * Enum para os tipos de instrumento musical.
 * Mapeia os códigos de 6 caracteres do COBOL.
 */
enum InstrumentType {
    KEYS("KEYS"),
    VOCALS("VOCALS"),
    GUITAR("GUITAR"),
    BASS("BASS"),
    DRUMS("DRUMS"),
    PERCUSSION("PERC");

    private final String code;
    InstrumentType(String code) { this.code = code; }
    public String getCode() { return code; }

    public static Optional<InstrumentType> fromCode(String code) {
        for (InstrumentType type : values()) {
            if (type.code.equals(code.trim())) {
                return Optional.of(type);
            }
        }
        return Optional.empty();
    }
}

/**
 * Enum para a qualidade do instrumento.
 * Mapeia os códigos de 1 caractere do COBOL.
 */
enum InstrumentQuality {
    USED("U", "USED"),
    NEW("N", "NEW"),
    PREMIUM("P", "PREMIUM");

    private final String code;
    private final String description;
    InstrumentQuality(String code, String description) {
        this.code = code;
        this.description = description;
    }
    public String getDescription() { return description; }

    public static Optional<InstrumentQuality> fromCode(String code) {
        for (InstrumentQuality quality : values()) {
            if (quality.code.equals(code.trim())) {
                return Optional.of(quality);
            }
        }
        return Optional.empty();
    }
}

/**
 * Enum para o destino do envio.
 * Mapeia os códigos de 3 caracteres do COBOL.
 */
enum ShippingDestination {
    IN_COUNTRY("IN"),
    OUT_OF_COUNTRY("OUT");

    private final String code;
    ShippingDestination(String code) { this.code = code; }

    public static Optional<ShippingDestination> fromCode(String code) {
        for (ShippingDestination dest : values()) {
            if (dest.code.equals(code.trim())) {
                return Optional.of(dest);
            }
        }
        return Optional.empty();
    }
}

/**
 * Enum para o gênero musical.
 * Mapeia os códigos de 6 caracteres do COBOL.
 */
enum MusicalGenre {
    ROCK("ROCK"),
    JAZZ("JAZZ"),
    FUSION("FUSION"),
    // Gêneros adicionais mencionados na validação COBOL
    FOLK("FOLK"),
    CLASSICAL("CLASS"),
    COUNTRY("CNTRY");

    private final String code;
    MusicalGenre(String code) { this.code = code; }
    public String getCode() { return code; }

    public static Optional<MusicalGenre> fromCode(String code) {
        for (MusicalGenre genre : values()) {
            if (genre.code.equals(code.trim())) {
                return Optional.of(genre);
            }
        }
        return Optional.empty();
    }
}

// --- DOMAIN SERVICES ---

/**
 * Serviço de domínio responsável por calcular os custos de uma proposta.
 * Encapsula as regras de negócio de precificação, taxas e frete.
 * Corresponde aos parágrafos 1010, 2120, 2130 e 2140 do COBOL.
 */
class ProposalCalculationService {

    private static final int SCALE = 2;
    private static final RoundingMode ROUNDING_MODE = RoundingMode.HALF_UP;

    // Corresponde a WS-RPF-Price-List
    private static final Map<InstrumentType, BigDecimal> BASE_PRICES = Map.of(
        InstrumentType.KEYS, new BigDecimal("3017.89"),
        InstrumentType.VOCALS, new BigDecimal("599.05"),
        InstrumentType.GUITAR, new BigDecimal("2648.99"),
        InstrumentType.BASS, new BigDecimal("1876.10"),
        InstrumentType.DRUMS, new BigDecimal("3087.22"),
        InstrumentType.PERCUSSION, new BigDecimal("799.99")
    );
    private static final BigDecimal STANDARD_TAX_RATE = new BigDecimal("0.08");
    private static final BigDecimal SHIPPING_RATE_IN_COUNTRY = new BigDecimal("0.10");
    private static final BigDecimal SHIPPING_RATE_OUT_OF_COUNTRY = new BigDecimal("0.20");
    private static final BigDecimal USED_ADJUSTMENT_RATE = new BigDecimal("0.20"); // Desconto
    private static final BigDecimal PREMIUM_ADJUSTMENT_RATE = new BigDecimal("0.20"); // Acréscimo

    /**
     * Calcula uma Proposta completa a partir de um RFP.
     *
     * @param rfp A requisição de proposta.
     * @return Um objeto Proposal com todos os custos calculados.
     */
    public Proposal calculateProposal(RequestForProposal rfp) {
        // Corresponde a 2120-Calculate-Inst-Price
        BigDecimal basePriceWithQuality = calculateBasePriceWithQuality(rfp.instrumentType(), rfp.instrumentQuality());

        // Corresponde a 2130-Calculate-Shipping
        BigDecimal shippingCost = calculateShipping(basePriceWithQuality, rfp.shipTo());

        // Corresponde a 2140-Calculate-Tax
        BigDecimal tax = calculateTax(basePriceWithQuality);

        // Corresponde ao COMPUTE PRP-Cost-Per-Instrument
        BigDecimal totalCost = basePriceWithQuality.add(shippingCost).add(tax);

        return new Proposal(rfp, totalCost, shippingCost, tax);
    }

    private BigDecimal calculateBasePriceWithQuality(InstrumentType type, InstrumentQuality quality) {
        BigDecimal basePrice = BASE_PRICES.getOrDefault(type, BigDecimal.ZERO);
        BigDecimal adjustedPrice = switch (quality) {
            case USED -> basePrice.subtract(basePrice.multiply(USED_ADJUSTMENT_RATE));
            case PREMIUM -> basePrice.add(basePrice.multiply(PREMIUM_ADJUSTMENT_RATE));
            case NEW -> basePrice;
        };
        return adjustedPrice.setScale(SCALE, ROUNDING_MODE);
    }

    private BigDecimal calculateShipping(BigDecimal basePrice, ShippingDestination destination) {
        BigDecimal rate = switch (destination) {
            case IN_COUNTRY -> SHIPPING_RATE_IN_COUNTRY;
            case OUT_OF_COUNTRY -> SHIPPING_RATE_OUT_OF_COUNTRY;
        };
        return basePrice.multiply(rate).setScale(SCALE, ROUNDING_MODE);
    }

    private BigDecimal calculateTax(BigDecimal basePrice) {
        return basePrice.multiply(STANDARD_TAX_RATE).setScale(SCALE, ROUNDING_MODE);
    }
}

/**
 * Serviço de domínio responsável por validar um registro de RFP.
 * Encapsula as regras de validação dos parágrafos 2181 a 2187 do COBOL.
 */
class RfpValidator {

    private static final Set<String> VALID_GENRES = Set.of("ROCK", "JAZZ", "FUSION", "FOLK", "CLASS", "CNTRY");
    private static final Set<String> VALID_INSTRUMENTS = Set.of("DRUMS", "GUITAR", "BASS", "VOCALS", "KEYS", "PERC");
    private static final Set<String> VALID_QUALITIES = Set.of("U", "N", "P");
    private static final Set<String> VALID_SHIP_TO = Set.of("IN", "OUT");
    private static final BigDecimal MIN_BUDGET = new BigDecimal("1000.00");
    private static final BigDecimal MAX_BUDGET = new BigDecimal("9999.99");

    /**
     * Valida um objeto RequestForProposal e retorna uma lista de mensagens de erro.
     *
     * @param rfp O RFP a ser validado.
     * @return Uma lista de strings contendo as mensagens de erro. A lista estará vazia se o RFP for válido.
     */
    public List<String> validate(RequestForProposal rfp) {
        List<String> errors = new ArrayList<>();

        // 2181-Validate-Account-Number
        if (!rfp.artistAcctNo().matches("\\d+")) {
            errors.add("Número da conta inválido (não é numérico): " + rfp.artistAcctNo());
        }

        // 2182-Validate-Genre
        if (rfp.musicalGenre() == null || !VALID_GENRES.contains(rfp.musicalGenre().getCode())) {
            errors.add("Gênero musical inválido.");
        }

        // 2183-Validate-Names
        if (rfp.musician().lastName().isBlank() || rfp.musician().firstName().isBlank()) {
            errors.add("Nome ou sobrenome do músico está em branco.");
        }

        // 2184-Validate-Instrument-Type
        if (rfp.instrumentType() == null || !VALID_INSTRUMENTS.contains(rfp.instrumentType().getCode())) {
            errors.add("Tipo de instrumento inválido.");
        }

        // 2185-Validate-Quality
        if (rfp.instrumentQuality() == null) {
            errors.add("Qualidade do instrumento inválida.");
        }

        // 2186-Validate-Budget
        if (rfp.maxBudget().compareTo(MIN_BUDGET) < 0 || rfp.maxBudget().compareTo(MAX_BUDGET) > 0) {
            errors.add("Orçamento fora da faixa permitida ($1000.00 - $9999.99): " + rfp.maxBudget());
        }

        // 2187-Validate-Ship-To
        if (rfp.shipTo() == null) {
            errors.add("Local de envio inválido.");
        }

        return errors;
    }
}

// --- INFRASTRUCTURE (I/O) ---

/**
 * Classe utilitária para fazer o parse de uma linha do arquivo RFPIN.
 * É uma classe sem estado com um método estático.
 */
class RfpFileParser {

    /**
     * Converte uma linha de 80 caracteres do arquivo de entrada em um objeto RequestForProposal.
     *
     * @param line A linha do arquivo.
     * @return Um objeto RequestForProposal.
     */
    public static RequestForProposal parse(String line) {
        // Garante que a linha tenha o comprimento esperado para evitar StringIndexOutOfBoundsException
        String paddedLine = String.format("%-80s", line);

        String artistAcctNo = paddedLine.substring(0, 8).trim();
        String musicalGenreCode = paddedLine.substring(8, 14).trim();
        String lastName = paddedLine.substring(14, 29).trim();
        String firstName = paddedLine.substring(29, 44).trim();
        String instrumentTypeCode = paddedLine.substring(44, 50).trim();
        String instrumentQualityCode = paddedLine.substring(50, 51).trim();
        String budgetStr = paddedLine.substring(51, 58).trim();
        String shipToCode = paddedLine.substring(58, 61).trim();

        return new RequestForProposal(
            artistAcctNo,
            MusicalGenre.fromCode(musicalGenreCode).orElse(null),
            new Musician(lastName, firstName),
            InstrumentType.fromCode(instrumentTypeCode).orElse(null),
            InstrumentQuality.fromCode(instrumentQualityCode).orElse(null),
            new BigDecimal(budgetStr).movePointLeft(2),
            ShippingDestination.fromCode(shipToCode).orElse(null)
        );
    }
}

/**
 * Responsável por escrever os dados da proposta no arquivo de saída formatado (PROPOSAL).
 * Corresponde ao FD PROPOSAL e ao parágrafo 6000-Write-Proposal.
 */
class ProposalDataWriter implements AutoCloseable {
    private final BufferedWriter writer;

    public ProposalDataWriter(String filename) throws IOException {
        this.writer = Files.newBufferedWriter(Paths.get(filename));
    }

    /**
     * Formata e escreve um objeto Proposal no arquivo.
     *
     * @param proposal A proposta a ser escrita.
     * @throws IOException Se ocorrer um erro de escrita.
     */
    public void write(Proposal proposal) throws IOException {
        RequestForProposal rfp = proposal.rfp();
        String line = String.format("%-8s%-6s%-15s%-15s%-12s%-12s%-3s%09.2f%06.2f%05.2f",
            rfp.artistAcctNo(),
            rfp.musicalGenre().getCode(),
            rfp.musician().lastName(),
            rfp.musician().firstName(),
            rfp.instrumentType().getCode(),
            rfp.instrumentQuality().getDescription(),
            rfp.shipTo() == ShippingDestination.IN_COUNTRY ? "In" : "Out",
            proposal.totalCost(),
            proposal.shippingCost(),
            proposal.tax()
        ).replace(',', '.'); // Formatação para o padrão do arquivo
        writer.write(line);
        writer.newLine();
    }

    @Override
    public void close() throws IOException {
        if (writer != null) {
            writer.close();
        }
    }
}

/**
 * Responsável por gerar o relatório formatado (PROPRPT).
 * Gerencia o estado do relatório, como contagem de linhas e páginas.
 * Corresponde aos parágrafos 61xx do COBOL.
 */
class ProposalReportWriter implements AutoCloseable {
    private final BufferedWriter writer;
    private final int maxLinesPerPage = 60;
    private int lineCount = 0;
    private int pageCount = 0;
    private int proposalsWritten = 0;

    public ProposalReportWriter(String filename) throws IOException {
        this.writer = Files.newBufferedWriter(Paths.get(filename));
        printPageHeader(); // Imprime o cabeçalho da primeira página
    }

    public int getProposalsWritten() {
        return proposalsWritten;
    }

    /**
     * Imprime uma linha de detalhe no relatório. Controla a paginação.
     * Corresponde a 6100-Write-R1 e 6120-Write-R1-Detail.
     *
     * @param proposal A proposta a ser impressa.
     * @throws IOException Se ocorrer um erro de escrita.
     */
    public void printDetailLine(Proposal proposal) throws IOException {
        if (lineCount >= maxLinesPerPage) {
            printPageHeader();
        }

        RequestForProposal rfp = proposal.rfp();
        
        // Formatação dos valores monetários
        DecimalFormat totalCostFormat = new DecimalFormat("$$$,$$$,$$9.99");
        DecimalFormat shippingCostFormat = new DecimalFormat("$$$,$$9.99");
        DecimalFormat taxFormat = new DecimalFormat("$$$9.99");

        String detailLine = String.format("%-8s %-6s %-15s %-15s %-12s %-12s %-3s   %-12s %-10s %-7s",
            rfp.artistAcctNo(),
            rfp.musicalGenre().getCode(),
            rfp.musician().lastName(),
            rfp.musician().firstName(),
            rfp.instrumentType().getCode(),
            rfp.instrumentQuality().getDescription(),
            rfp.shipTo() == ShippingDestination.IN_COUNTRY ? "In" : "Out",
            totalCostFormat.format(proposal.totalCost()),
            shippingCostFormat.format(proposal.shippingCost()),
            taxFormat.format(proposal.tax())
        );

        writer.write(detailLine);
        writer.newLine();
        lineCount++;
        proposalsWritten++;
    }

    /**
     * Imprime o rodapé final do relatório.
     * Corresponde a 6130-Write-R1-Footer.
     * @throws IOException Se ocorrer um erro de escrita.
     */
    public void printFooter() throws IOException {
        if (lineCount + 3 > maxLinesPerPage) {
            printPageHeader();
        }
        writer.newLine();
        writer.write(String.format("Number of Proposals in this Report:  %3d", proposalsWritten));
        writer.newLine();
    }

    /**
     * Imprime o cabeçalho da página, incluindo data, título e colunas.
     * Corresponde a 6110-Write-R1-Page-Header.
     * @throws IOException Se ocorrer um erro de escrita.
     */
    private void printPageHeader() throws IOException {
        pageCount++;
        if (pageCount > 1) {
            writer.write("\f"); // Form feed para nova página
        }

        String currentDate = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        String pageHeader = String.format("Date: %-10s %21s Artist Request for Proposal Report %49s Page: %3d",
            currentDate, "", "", pageCount);

        writer.write(pageHeader);
        writer.newLine();
        writer.newLine();
        writer.write("Account  Music  Musician's                 Music                 In/Out   ");
        writer.newLine();
        writer.write("Number   Genre  Last Name       First Name    Instrument   Quality    Country   Total Price  Shipping     Tax");
        writer.newLine();
        writer.write("======== ====== =============== =============== ============ ========== =======   ============ ========= ========");
        writer.newLine();
        lineCount = 5; // Linhas consumidas pelo cabeçalho
    }

    @Override
    public void close() throws IOException {
        if (writer != null) {
            writer.close();
        }
    }
}