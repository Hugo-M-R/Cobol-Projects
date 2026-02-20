package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: HEADER-2
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-20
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
    /** Campo convertido de COBOL: FILLER_5486 */
    @@Column(name = "filler5486")
    private String filler5486;
    /** Campo convertido de COBOL: HDR-YR */
    @@Column(name = "hdr_yr")
    private Integer hdrYr;
    /** Campo convertido de COBOL: FILLER_5487 */
    @@Column(name = "filler5487")
    private String filler5487;
    /** Campo convertido de COBOL: FILLER_5488 */
    @@Column(name = "filler5488")
    private String filler5488;
    /** Campo convertido de COBOL: HDR-MO */
    @@Column(name = "hdr_mo")
    private String hdrMo;
    /** Campo convertido de COBOL: FILLER_5489 */
    @@Column(name = "filler5489")
    private String filler5489;
    /** Campo convertido de COBOL: FILLER_5490 */
    @@Column(name = "filler5490")
    private String filler5490;
    /** Campo convertido de COBOL: HDR-DAY */
    @@Column(name = "hdr_day")
    private String hdrDay;
    /** Campo convertido de COBOL: FILLER_5491 */
    @@Column(name = "filler5491")
    private String filler5491;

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

    public String getFiller5486() {
        return this.filler5486;
    }
    
    public void setFiller5486(String filler5486) {
        this.filler5486 = filler5486;
    }

    public Integer getHdrYr() {
        return this.hdrYr;
    }
    
    public void setHdrYr(Integer hdrYr) {
        this.hdrYr = hdrYr;
    }

    public String getFiller5487() {
        return this.filler5487;
    }
    
    public void setFiller5487(String filler5487) {
        this.filler5487 = filler5487;
    }

    public String getFiller5488() {
        return this.filler5488;
    }
    
    public void setFiller5488(String filler5488) {
        this.filler5488 = filler5488;
    }

    public String getHdrMo() {
        return this.hdrMo;
    }
    
    public void setHdrMo(String hdrMo) {
        this.hdrMo = hdrMo;
    }

    public String getFiller5489() {
        return this.filler5489;
    }
    
    public void setFiller5489(String filler5489) {
        this.filler5489 = filler5489;
    }

    public String getFiller5490() {
        return this.filler5490;
    }
    
    public void setFiller5490(String filler5490) {
        this.filler5490 = filler5490;
    }

    public String getHdrDay() {
        return this.hdrDay;
    }
    
    public void setHdrDay(String hdrDay) {
        this.hdrDay = hdrDay;
    }

    public String getFiller5491() {
        return this.filler5491;
    }
    
    public void setFiller5491(String filler5491) {
        this.filler5491 = filler5491;
    }

}