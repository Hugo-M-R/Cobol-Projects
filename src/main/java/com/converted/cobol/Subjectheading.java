package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: SubjectHeading
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-11
 */
@@Entity
@@Table(name = "subjectheading")
public class Subjectheading {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: FILLER_2668 */
    @@Column(name = "filler2668")
    private String filler2668;

    // ========== Construtor ==========

    public Subjectheading() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public String getFiller2668() {
        return this.filler2668;
    }
    
    public void setFiller2668(String filler2668) {
        this.filler2668 = filler2668;
    }

}