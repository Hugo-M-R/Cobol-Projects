package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: R1-Page-Header
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-20
 */
@@Entity
@@Table(name = "r1_page_header")
public class R1PageHeader {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: FILLER_5331 */
    @@Column(name = "filler5331")
    private String filler5331;
    /** Campo convertido de COBOL: FILLER_5334 */
    @@Column(name = "filler5334")
    private String filler5334;
    /** Campo convertido de COBOL: FILLER_5335 */
    @@Column(name = "filler5335")
    private String filler5335;
    /** Campo convertido de COBOL: FILLER_5336 */
    @@Column(name = "filler5336")
    private String filler5336;
    /** Campo convertido de COBOL: FILLER_5337 */
    @@Column(name = "filler5337")
    private String filler5337;
    /** Campo convertido de COBOL: FILLER_5338 */
    @@Column(name = "filler5338")
    private String filler5338;
    /** Campo convertido de COBOL: R1-HDR-Page-Count */
    @@Column(name = "r1_hdr_page_count")
    private Integer r1HdrPageCount;

    // ========== Construtor ==========

    public R1PageHeader() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public String getFiller5331() {
        return this.filler5331;
    }
    
    public void setFiller5331(String filler5331) {
        this.filler5331 = filler5331;
    }

    public String getFiller5334() {
        return this.filler5334;
    }
    
    public void setFiller5334(String filler5334) {
        this.filler5334 = filler5334;
    }

    public String getFiller5335() {
        return this.filler5335;
    }
    
    public void setFiller5335(String filler5335) {
        this.filler5335 = filler5335;
    }

    public String getFiller5336() {
        return this.filler5336;
    }
    
    public void setFiller5336(String filler5336) {
        this.filler5336 = filler5336;
    }

    public String getFiller5337() {
        return this.filler5337;
    }
    
    public void setFiller5337(String filler5337) {
        this.filler5337 = filler5337;
    }

    public String getFiller5338() {
        return this.filler5338;
    }
    
    public void setFiller5338(String filler5338) {
        this.filler5338 = filler5338;
    }

    public Integer getR1HdrPageCount() {
        return this.r1HdrPageCount;
    }
    
    public void setR1HdrPageCount(Integer r1HdrPageCount) {
        this.r1HdrPageCount = r1HdrPageCount;
    }

}