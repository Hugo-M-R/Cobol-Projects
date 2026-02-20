package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: FinalTotalLine
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-20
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
    /** Campo convertido de COBOL: FILLER_5423 */
    @@Column(name = "filler5423")
    private String filler5423;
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

    public String getFiller5423() {
        return this.filler5423;
    }
    
    public void setFiller5423(String filler5423) {
        this.filler5423 = filler5423;
    }

    public Integer getPrnfinaltotal() {
        return this.prnfinaltotal;
    }
    
    public void setPrnfinaltotal(Integer prnfinaltotal) {
        this.prnfinaltotal = prnfinaltotal;
    }

}