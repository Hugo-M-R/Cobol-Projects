package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: HEADER-1
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-11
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
    /** Campo convertido de COBOL: FILLER_2726 */
    @@Column(name = "filler2726")
    private String filler2726;
    /** Campo convertido de COBOL: FILLER_2727 */
    @@Column(name = "filler2727")
    private String filler2727;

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

    public String getFiller2726() {
        return this.filler2726;
    }
    
    public void setFiller2726(String filler2726) {
        this.filler2726 = filler2726;
    }

    public String getFiller2727() {
        return this.filler2727;
    }
    
    public void setFiller2727(String filler2727) {
        this.filler2727 = filler2727;
    }

}