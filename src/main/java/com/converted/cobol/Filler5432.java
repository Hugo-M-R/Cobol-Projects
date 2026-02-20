package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: FILLER_5432
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-20
 */
@@Entity
@@Table(name = "filler5432")
public class Filler5432 {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;

    // ========== Construtor ==========

    public Filler5432() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

}