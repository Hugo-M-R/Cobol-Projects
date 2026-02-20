package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: BranchTotalLine
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-20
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
    /** Campo convertido de COBOL: FILLER_5421 */
    @@Column(name = "filler5421")
    private String filler5421;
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

    public String getFiller5421() {
        return this.filler5421;
    }
    
    public void setFiller5421(String filler5421) {
        this.filler5421 = filler5421;
    }

    public Integer getPrnbranchtotal() {
        return this.prnbranchtotal;
    }
    
    public void setPrnbranchtotal(Integer prnbranchtotal) {
        this.prnbranchtotal = prnbranchtotal;
    }

}