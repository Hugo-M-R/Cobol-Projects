package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: HEADER-2
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-11
 */
@@Entity
@@Table(name = "header2")
public class Header2 {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: FILLER_2728 */
    @@Column(name = "filler2728")
    private String filler2728;
    /** Campo convertido de COBOL: HDR-YR */
    @@Column(name = "hdr_yr")
    private Integer hdrYr;
    /** Campo convertido de COBOL: FILLER_2729 */
    @@Column(name = "filler2729")
    private String filler2729;
    /** Campo convertido de COBOL: FILLER_2730 */
    @@Column(name = "filler2730")
    private String filler2730;
    /** Campo convertido de COBOL: HDR-MO */
    @@Column(name = "hdr_mo")
    private String hdrMo;
    /** Campo convertido de COBOL: FILLER_2731 */
    @@Column(name = "filler2731")
    private String filler2731;
    /** Campo convertido de COBOL: FILLER_2732 */
    @@Column(name = "filler2732")
    private String filler2732;
    /** Campo convertido de COBOL: HDR-DAY */
    @@Column(name = "hdr_day")
    private String hdrDay;
    /** Campo convertido de COBOL: FILLER_2733 */
    @@Column(name = "filler2733")
    private String filler2733;

    // ========== Construtor ==========

    public Header2() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public String getFiller2728() {
        return this.filler2728;
    }
    
    public void setFiller2728(String filler2728) {
        this.filler2728 = filler2728;
    }

    public Integer getHdrYr() {
        return this.hdrYr;
    }
    
    public void setHdrYr(Integer hdrYr) {
        this.hdrYr = hdrYr;
    }

    public String getFiller2729() {
        return this.filler2729;
    }
    
    public void setFiller2729(String filler2729) {
        this.filler2729 = filler2729;
    }

    public String getFiller2730() {
        return this.filler2730;
    }
    
    public void setFiller2730(String filler2730) {
        this.filler2730 = filler2730;
    }

    public String getHdrMo() {
        return this.hdrMo;
    }
    
    public void setHdrMo(String hdrMo) {
        this.hdrMo = hdrMo;
    }

    public String getFiller2731() {
        return this.filler2731;
    }
    
    public void setFiller2731(String filler2731) {
        this.filler2731 = filler2731;
    }

    public String getFiller2732() {
        return this.filler2732;
    }
    
    public void setFiller2732(String filler2732) {
        this.filler2732 = filler2732;
    }

    public String getHdrDay() {
        return this.hdrDay;
    }
    
    public void setHdrDay(String hdrDay) {
        this.hdrDay = hdrDay;
    }

    public String getFiller2733() {
        return this.filler2733;
    }
    
    public void setFiller2733(String filler2733) {
        this.filler2733 = filler2733;
    }

}