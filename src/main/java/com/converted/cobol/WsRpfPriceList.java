package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: WS-RPF-Price-List
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-20
 */
@@Entity
@@Table(name = "ws_rpf_price_list")
public class WsRpfPriceList {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: WS-Price-Keyboards */
    @@Column(name = "ws_price_keyboards")
    private BigDecimal wsPriceKeyboards;
    /** Campo convertido de COBOL: WS-Price-Vocals */
    @@Column(name = "ws_price_vocals")
    private BigDecimal wsPriceVocals;
    /** Campo convertido de COBOL: WS-Price-Guitar */
    @@Column(name = "ws_price_guitar")
    private BigDecimal wsPriceGuitar;
    /** Campo convertido de COBOL: WS-Price-Bass */
    @@Column(name = "ws_price_bass")
    private BigDecimal wsPriceBass;
    /** Campo convertido de COBOL: WS-Price-Drums */
    @@Column(name = "ws_price_drums")
    private BigDecimal wsPriceDrums;
    /** Campo convertido de COBOL: WS-Price-Perc */
    @@Column(name = "ws_price_perc")
    private BigDecimal wsPricePerc;
    /** Campo convertido de COBOL: WS-STD-Tax-Rate */
    @@Column(name = "ws_std_tax_rate")
    private BigDecimal wsStdTaxRate;
    /** Campo convertido de COBOL: WS-Ship-Rate-In */
    @@Column(name = "ws_ship_rate_in")
    private BigDecimal wsShipRateIn;
    /** Campo convertido de COBOL: WS-Ship-Rate-Out */
    @@Column(name = "ws_ship_rate_out")
    private BigDecimal wsShipRateOut;
    /** Campo convertido de COBOL: WS-Used-Adjustment */
    @@Column(name = "ws_used_adjustment")
    private BigDecimal wsUsedAdjustment;
    /** Campo convertido de COBOL: WS-Prem-Adjustment */
    @@Column(name = "ws_prem_adjustment")
    private BigDecimal wsPremAdjustment;

    // ========== Construtor ==========

    public WsRpfPriceList() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public BigDecimal getWsPriceKeyboards() {
        return this.wsPriceKeyboards;
    }
    
    public void setWsPriceKeyboards(BigDecimal wsPriceKeyboards) {
        this.wsPriceKeyboards = wsPriceKeyboards;
    }

    public BigDecimal getWsPriceVocals() {
        return this.wsPriceVocals;
    }
    
    public void setWsPriceVocals(BigDecimal wsPriceVocals) {
        this.wsPriceVocals = wsPriceVocals;
    }

    public BigDecimal getWsPriceGuitar() {
        return this.wsPriceGuitar;
    }
    
    public void setWsPriceGuitar(BigDecimal wsPriceGuitar) {
        this.wsPriceGuitar = wsPriceGuitar;
    }

    public BigDecimal getWsPriceBass() {
        return this.wsPriceBass;
    }
    
    public void setWsPriceBass(BigDecimal wsPriceBass) {
        this.wsPriceBass = wsPriceBass;
    }

    public BigDecimal getWsPriceDrums() {
        return this.wsPriceDrums;
    }
    
    public void setWsPriceDrums(BigDecimal wsPriceDrums) {
        this.wsPriceDrums = wsPriceDrums;
    }

    public BigDecimal getWsPricePerc() {
        return this.wsPricePerc;
    }
    
    public void setWsPricePerc(BigDecimal wsPricePerc) {
        this.wsPricePerc = wsPricePerc;
    }

    public BigDecimal getWsStdTaxRate() {
        return this.wsStdTaxRate;
    }
    
    public void setWsStdTaxRate(BigDecimal wsStdTaxRate) {
        this.wsStdTaxRate = wsStdTaxRate;
    }

    public BigDecimal getWsShipRateIn() {
        return this.wsShipRateIn;
    }
    
    public void setWsShipRateIn(BigDecimal wsShipRateIn) {
        this.wsShipRateIn = wsShipRateIn;
    }

    public BigDecimal getWsShipRateOut() {
        return this.wsShipRateOut;
    }
    
    public void setWsShipRateOut(BigDecimal wsShipRateOut) {
        this.wsShipRateOut = wsShipRateOut;
    }

    public BigDecimal getWsUsedAdjustment() {
        return this.wsUsedAdjustment;
    }
    
    public void setWsUsedAdjustment(BigDecimal wsUsedAdjustment) {
        this.wsUsedAdjustment = wsUsedAdjustment;
    }

    public BigDecimal getWsPremAdjustment() {
        return this.wsPremAdjustment;
    }
    
    public void setWsPremAdjustment(BigDecimal wsPremAdjustment) {
        this.wsPremAdjustment = wsPremAdjustment;
    }

}