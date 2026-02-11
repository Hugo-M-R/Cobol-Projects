package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: StateTotalLine
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-11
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
    /** Campo convertido de COBOL: FILLER_2664 */
    @@Column(name = "filler2664")
    private String filler2664;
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

    public String getFiller2664() {
        return this.filler2664;
    }
    
    public void setFiller2664(String filler2664) {
        this.filler2664 = filler2664;
    }

    public Integer getPrnstatetotal() {
        return this.prnstatetotal;
    }
    
    public void setPrnstatetotal(Integer prnstatetotal) {
        this.prnstatetotal = prnstatetotal;
    }

}