package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: StateTotalLine
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-20
 */
@@Entity
@@Table(name = "statetotalline")
public class Statetotalline {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: FILLER_5422 */
    @@Column(name = "filler5422")
    private String filler5422;
    /** Campo convertido de COBOL: PrnStateTotal */
    @@Column(name = "prnstatetotal")
    private Integer prnstatetotal;

    // ========== Construtor ==========

    public Statetotalline() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public String getFiller5422() {
        return this.filler5422;
    }
    
    public void setFiller5422(String filler5422) {
        this.filler5422 = filler5422;
    }

    public Integer getPrnstatetotal() {
        return this.prnstatetotal;
    }
    
    public void setPrnstatetotal(Integer prnstatetotal) {
        this.prnstatetotal = prnstatetotal;
    }

}