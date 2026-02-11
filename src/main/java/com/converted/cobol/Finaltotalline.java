package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: FinalTotalLine
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-11
 */
@@Entity
@@Table(name = "finaltotalline")
public class Finaltotalline {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: FILLER_2665 */
    @@Column(name = "filler2665")
    private String filler2665;
    /** Campo convertido de COBOL: PrnFinalTotal */
    @@Column(name = "prnfinaltotal")
    private Integer prnfinaltotal;

    // ========== Construtor ==========

    public Finaltotalline() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public String getFiller2665() {
        return this.filler2665;
    }
    
    public void setFiller2665(String filler2665) {
        this.filler2665 = filler2665;
    }

    public Integer getPrnfinaltotal() {
        return this.prnfinaltotal;
    }
    
    public void setPrnfinaltotal(Integer prnfinaltotal) {
        this.prnfinaltotal = prnfinaltotal;
    }

}