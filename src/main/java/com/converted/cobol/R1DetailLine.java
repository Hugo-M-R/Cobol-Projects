package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: R1-Detail-Line
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-20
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
    /** Campo convertido de COBOL: FILLER_5387 */
    @@Column(name = "filler5387")
    private String filler5387;
    /** Campo convertido de COBOL: R1-Artist-Musical-Genre */
    @@Column(name = "r1_artist_musical_genre")
    private String r1ArtistMusicalGenre;
    /** Campo convertido de COBOL: FILLER_5388 */
    @@Column(name = "filler5388")
    private String filler5388;
    /** Campo convertido de COBOL: R1-Musician-Lname */
    @@Column(name = "r1_musician_lname")
    private String r1MusicianLname;
    /** Campo convertido de COBOL: FILLER_5389 */
    @@Column(name = "filler5389")
    private String filler5389;
    /** Campo convertido de COBOL: R1-Musician-Fname */
    @@Column(name = "r1_musician_fname")
    private String r1MusicianFname;
    /** Campo convertido de COBOL: FILLER_5390 */
    @@Column(name = "filler5390")
    private String filler5390;
    /** Campo convertido de COBOL: R1-Musician-Instrument-Type */
    @@Column(name = "r1_musician_instrument_type")
    private String r1MusicianInstrumentType;
    /** Campo convertido de COBOL: FILLER_5391 */
    @@Column(name = "filler5391")
    private String filler5391;
    /** Campo convertido de COBOL: R1-Instrument-Quality */
    @@Column(name = "r1_instrument_quality")
    private String r1InstrumentQuality;
    /** Campo convertido de COBOL: FILLER_5392 */
    @@Column(name = "filler5392")
    private String filler5392;
    /** Campo convertido de COBOL: R1-Ship-To */
    @@Column(name = "r1_ship_to")
    private String r1ShipTo;
    /** Campo convertido de COBOL: FILLER_5393 */
    @@Column(name = "filler5393")
    private String filler5393;
    /** Campo convertido de COBOL: R1-Cost-Per-Instrument */
    @@Column(name = "r1_cost_per_instrument")
    private Integer r1CostPerInstrument;
    /** Campo convertido de COBOL: FILLER_5394 */
    @@Column(name = "filler5394")
    private String filler5394;
    /** Campo convertido de COBOL: R1-Shipping-Cost */
    @@Column(name = "r1_shipping_cost")
    private Integer r1ShippingCost;
    /** Campo convertido de COBOL: FILLER_5395 */
    @@Column(name = "filler5395")
    private String filler5395;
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

    public String getFiller5387() {
        return this.filler5387;
    }
    
    public void setFiller5387(String filler5387) {
        this.filler5387 = filler5387;
    }

    public String getR1ArtistMusicalGenre() {
        return this.r1ArtistMusicalGenre;
    }
    
    public void setR1ArtistMusicalGenre(String r1ArtistMusicalGenre) {
        this.r1ArtistMusicalGenre = r1ArtistMusicalGenre;
    }

    public String getFiller5388() {
        return this.filler5388;
    }
    
    public void setFiller5388(String filler5388) {
        this.filler5388 = filler5388;
    }

    public String getR1MusicianLname() {
        return this.r1MusicianLname;
    }
    
    public void setR1MusicianLname(String r1MusicianLname) {
        this.r1MusicianLname = r1MusicianLname;
    }

    public String getFiller5389() {
        return this.filler5389;
    }
    
    public void setFiller5389(String filler5389) {
        this.filler5389 = filler5389;
    }

    public String getR1MusicianFname() {
        return this.r1MusicianFname;
    }
    
    public void setR1MusicianFname(String r1MusicianFname) {
        this.r1MusicianFname = r1MusicianFname;
    }

    public String getFiller5390() {
        return this.filler5390;
    }
    
    public void setFiller5390(String filler5390) {
        this.filler5390 = filler5390;
    }

    public String getR1MusicianInstrumentType() {
        return this.r1MusicianInstrumentType;
    }
    
    public void setR1MusicianInstrumentType(String r1MusicianInstrumentType) {
        this.r1MusicianInstrumentType = r1MusicianInstrumentType;
    }

    public String getFiller5391() {
        return this.filler5391;
    }
    
    public void setFiller5391(String filler5391) {
        this.filler5391 = filler5391;
    }

    public String getR1InstrumentQuality() {
        return this.r1InstrumentQuality;
    }
    
    public void setR1InstrumentQuality(String r1InstrumentQuality) {
        this.r1InstrumentQuality = r1InstrumentQuality;
    }

    public String getFiller5392() {
        return this.filler5392;
    }
    
    public void setFiller5392(String filler5392) {
        this.filler5392 = filler5392;
    }

    public String getR1ShipTo() {
        return this.r1ShipTo;
    }
    
    public void setR1ShipTo(String r1ShipTo) {
        this.r1ShipTo = r1ShipTo;
    }

    public String getFiller5393() {
        return this.filler5393;
    }
    
    public void setFiller5393(String filler5393) {
        this.filler5393 = filler5393;
    }

    public Integer getR1CostPerInstrument() {
        return this.r1CostPerInstrument;
    }
    
    public void setR1CostPerInstrument(Integer r1CostPerInstrument) {
        this.r1CostPerInstrument = r1CostPerInstrument;
    }

    public String getFiller5394() {
        return this.filler5394;
    }
    
    public void setFiller5394(String filler5394) {
        this.filler5394 = filler5394;
    }

    public Integer getR1ShippingCost() {
        return this.r1ShippingCost;
    }
    
    public void setR1ShippingCost(Integer r1ShippingCost) {
        this.r1ShippingCost = r1ShippingCost;
    }

    public String getFiller5395() {
        return this.filler5395;
    }
    
    public void setFiller5395(String filler5395) {
        this.filler5395 = filler5395;
    }

    public Integer getR1Tax() {
        return this.r1Tax;
    }
    
    public void setR1Tax(Integer r1Tax) {
        this.r1Tax = r1Tax;
    }

}