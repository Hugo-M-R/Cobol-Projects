package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: BranchTotalLine
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-11
 */
@@Entity
@@Table(name = "branchtotalline")
public class Branchtotalline {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: FILLER_2663 */
    @@Column(name = "filler2663")
    private String filler2663;
    /** Campo convertido de COBOL: PrnBranchTotal */
    @@Column(name = "prnbranchtotal")
    private Integer prnbranchtotal;

    // ========== Construtor ==========

    public Branchtotalline() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public String getFiller2663() {
        return this.filler2663;
    }
    
    public void setFiller2663(String filler2663) {
        this.filler2663 = filler2663;
    }

    public Integer getPrnbranchtotal() {
        return this.prnbranchtotal;
    }
    
    public void setPrnbranchtotal(Integer prnbranchtotal) {
        this.prnbranchtotal = prnbranchtotal;
    }

}