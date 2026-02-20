package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: HEADER-3
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-20
 */
@@Entity
@@Table(name = "header3")
public class Header3 {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: FILLER_5492 */
    @@Column(name = "filler5492")
    private String filler5492;
    /** Campo convertido de COBOL: FILLER_5493 */
    @@Column(name = "filler5493")
    private String filler5493;
    /** Campo convertido de COBOL: FILLER_5494 */
    @@Column(name = "filler5494")
    private String filler5494;
    /** Campo convertido de COBOL: FILLER_5495 */
    @@Column(name = "filler5495")
    private String filler5495;
    /** Campo convertido de COBOL: FILLER_5496 */
    @@Column(name = "filler5496")
    private String filler5496;
    /** Campo convertido de COBOL: FILLER_5497 */
    @@Column(name = "filler5497")
    private String filler5497;
    /** Campo convertido de COBOL: FILLER_5498 */
    @@Column(name = "filler5498")
    private String filler5498;
    /** Campo convertido de COBOL: FILLER_5499 */
    @@Column(name = "filler5499")
    private String filler5499;

    // ========== Construtor ==========

    public Header3() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public String getFiller5492() {
        return this.filler5492;
    }
    
    public void setFiller5492(String filler5492) {
        this.filler5492 = filler5492;
    }

    public String getFiller5493() {
        return this.filler5493;
    }
    
    public void setFiller5493(String filler5493) {
        this.filler5493 = filler5493;
    }

    public String getFiller5494() {
        return this.filler5494;
    }
    
    public void setFiller5494(String filler5494) {
        this.filler5494 = filler5494;
    }

    public String getFiller5495() {
        return this.filler5495;
    }
    
    public void setFiller5495(String filler5495) {
        this.filler5495 = filler5495;
    }

    public String getFiller5496() {
        return this.filler5496;
    }
    
    public void setFiller5496(String filler5496) {
        this.filler5496 = filler5496;
    }

    public String getFiller5497() {
        return this.filler5497;
    }
    
    public void setFiller5497(String filler5497) {
        this.filler5497 = filler5497;
    }

    public String getFiller5498() {
        return this.filler5498;
    }
    
    public void setFiller5498(String filler5498) {
        this.filler5498 = filler5498;
    }

    public String getFiller5499() {
        return this.filler5499;
    }
    
    public void setFiller5499(String filler5499) {
        this.filler5499 = filler5499;
    }

}