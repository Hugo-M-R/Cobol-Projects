package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: R1-Detail-Line
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-11
 */
@@Entity
@@Table(name = "r1_detail_line")
public class R1DetailLine {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: R1-Artist-Acct-No */
    @@Column(name = "r1_artist_acct_no")
    private String r1ArtistAcctNo;
    /** Campo convertido de COBOL: FILLER_2629 */
    @@Column(name = "filler2629")
    private String filler2629;
    /** Campo convertido de COBOL: R1-Artist-Musical-Genre */
    @@Column(name = "r1_artist_musical_genre")
    private String r1ArtistMusicalGenre;
    /** Campo convertido de COBOL: FILLER_2630 */
    @@Column(name = "filler2630")
    private String filler2630;
    /** Campo convertido de COBOL: R1-Musician-Lname */
    @@Column(name = "r1_musician_lname")
    private String r1MusicianLname;
    /** Campo convertido de COBOL: FILLER_2631 */
    @@Column(name = "filler2631")
    private String filler2631;
    /** Campo convertido de COBOL: R1-Musician-Fname */
    @@Column(name = "r1_musician_fname")
    private String r1MusicianFname;
    /** Campo convertido de COBOL: FILLER_2632 */
    @@Column(name = "filler2632")
    private String filler2632;
    /** Campo convertido de COBOL: R1-Musician-Instrument-Type */
    @@Column(name = "r1_musician_instrument_type")
    private String r1MusicianInstrumentType;
    /** Campo convertido de COBOL: FILLER_2633 */
    @@Column(name = "filler2633")
    private String filler2633;
    /** Campo convertido de COBOL: R1-Instrument-Quality */
    @@Column(name = "r1_instrument_quality")
    private String r1InstrumentQuality;
    /** Campo convertido de COBOL: FILLER_2634 */
    @@Column(name = "filler2634")
    private String filler2634;
    /** Campo convertido de COBOL: R1-Ship-To */
    @@Column(name = "r1_ship_to")
    private String r1ShipTo;
    /** Campo convertido de COBOL: FILLER_2635 */
    @@Column(name = "filler2635")
    private String filler2635;
    /** Campo convertido de COBOL: R1-Cost-Per-Instrument */
    @@Column(name = "r1_cost_per_instrument")
    private Integer r1CostPerInstrument;
    /** Campo convertido de COBOL: FILLER_2636 */
    @@Column(name = "filler2636")
    private String filler2636;
    /** Campo convertido de COBOL: R1-Shipping-Cost */
    @@Column(name = "r1_shipping_cost")
    private Integer r1ShippingCost;
    /** Campo convertido de COBOL: FILLER_2637 */
    @@Column(name = "filler2637")
    private String filler2637;
    /** Campo convertido de COBOL: R1-Tax */
    @@Column(name = "r1_tax")
    private Integer r1Tax;

    // ========== Construtor ==========

    public R1DetailLine() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public String getR1ArtistAcctNo() {
        return this.r1ArtistAcctNo;
    }
    
    public void setR1ArtistAcctNo(String r1ArtistAcctNo) {
        this.r1ArtistAcctNo = r1ArtistAcctNo;
    }

    public String getFiller2629() {
        return this.filler2629;
    }
    
    public void setFiller2629(String filler2629) {
        this.filler2629 = filler2629;
    }

    public String getR1ArtistMusicalGenre() {
        return this.r1ArtistMusicalGenre;
    }
    
    public void setR1ArtistMusicalGenre(String r1ArtistMusicalGenre) {
        this.r1ArtistMusicalGenre = r1ArtistMusicalGenre;
    }

    public String getFiller2630() {
        return this.filler2630;
    }
    
    public void setFiller2630(String filler2630) {
        this.filler2630 = filler2630;
    }

    public String getR1MusicianLname() {
        return this.r1MusicianLname;
    }
    
    public void setR1MusicianLname(String r1MusicianLname) {
        this.r1MusicianLname = r1MusicianLname;
    }

    public String getFiller2631() {
        return this.filler2631;
    }
    
    public void setFiller2631(String filler2631) {
        this.filler2631 = filler2631;
    }

    public String getR1MusicianFname() {
        return this.r1MusicianFname;
    }
    
    public void setR1MusicianFname(String r1MusicianFname) {
        this.r1MusicianFname = r1MusicianFname;
    }

    public String getFiller2632() {
        return this.filler2632;
    }
    
    public void setFiller2632(String filler2632) {
        this.filler2632 = filler2632;
    }

    public String getR1MusicianInstrumentType() {
        return this.r1MusicianInstrumentType;
    }
    
    public void setR1MusicianInstrumentType(String r1MusicianInstrumentType) {
        this.r1MusicianInstrumentType = r1MusicianInstrumentType;
    }

    public String getFiller2633() {
        return this.filler2633;
    }
    
    public void setFiller2633(String filler2633) {
        this.filler2633 = filler2633;
    }

    public String getR1InstrumentQuality() {
        return this.r1InstrumentQuality;
    }
    
    public void setR1InstrumentQuality(String r1InstrumentQuality) {
        this.r1InstrumentQuality = r1InstrumentQuality;
    }

    public String getFiller2634() {
        return this.filler2634;
    }
    
    public void setFiller2634(String filler2634) {
        this.filler2634 = filler2634;
    }

    public String getR1ShipTo() {
        return this.r1ShipTo;
    }
    
    public void setR1ShipTo(String r1ShipTo) {
        this.r1ShipTo = r1ShipTo;
    }

    public String getFiller2635() {
        return this.filler2635;
    }
    
    public void setFiller2635(String filler2635) {
        this.filler2635 = filler2635;
    }

    public Integer getR1CostPerInstrument() {
        return this.r1CostPerInstrument;
    }
    
    public void setR1CostPerInstrument(Integer r1CostPerInstrument) {
        this.r1CostPerInstrument = r1CostPerInstrument;
    }

    public String getFiller2636() {
        return this.filler2636;
    }
    
    public void setFiller2636(String filler2636) {
        this.filler2636 = filler2636;
    }

    public Integer getR1ShippingCost() {
        return this.r1ShippingCost;
    }
    
    public void setR1ShippingCost(Integer r1ShippingCost) {
        this.r1ShippingCost = r1ShippingCost;
    }

    public String getFiller2637() {
        return this.filler2637;
    }
    
    public void setFiller2637(String filler2637) {
        this.filler2637 = filler2637;
    }

    public Integer getR1Tax() {
        return this.r1Tax;
    }
    
    public void setR1Tax(Integer r1Tax) {
        this.r1Tax = r1Tax;
    }

}