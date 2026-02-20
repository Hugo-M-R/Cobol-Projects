package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: WS-1D-HOLD
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-20
 */
@@Entity
@@Table(name = "ws1d_hold")
public class Ws1dHold {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: FILLER_4573 */
    @@Column(name = "filler4573")
    private String filler4573;

    // ========== Construtor ==========

    public Ws1dHold() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public String getFiller4573() {
        return this.filler4573;
    }
    
    public void setFiller4573(String filler4573) {
        this.filler4573 = filler4573;
    }

}