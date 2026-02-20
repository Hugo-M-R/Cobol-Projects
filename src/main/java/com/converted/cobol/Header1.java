package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: HEADER-1
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-20
 */
@@Entity
@@Table(name = "header1")
public class Header1 {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: FILLER_5484 */
    @@Column(name = "filler5484")
    private String filler5484;
    /** Campo convertido de COBOL: FILLER_5485 */
    @@Column(name = "filler5485")
    private String filler5485;

    // ========== Construtor ==========

    public Header1() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public String getFiller5484() {
        return this.filler5484;
    }
    
    public void setFiller5484(String filler5484) {
        this.filler5484 = filler5484;
    }

    public String getFiller5485() {
        return this.filler5485;
    }
    
    public void setFiller5485(String filler5485) {
        this.filler5485 = filler5485;
    }

}