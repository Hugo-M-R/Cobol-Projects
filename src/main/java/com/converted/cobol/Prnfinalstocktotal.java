package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: PrnFinalStockTotal
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-20
 */
@@Entity
@@Table(name = "prnfinalstocktotal")
public class Prnfinalstocktotal {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: FILLER_5405 */
    @@Column(name = "filler5405")
    private String filler5405;
    /** Campo convertido de COBOL: FILLER_5406 */
    @@Column(name = "filler5406")
    private String filler5406;
    /** Campo convertido de COBOL: PrnFinalTotal */
    @@Column(name = "prnfinaltotal")
    private Integer prnfinaltotal;

    // ========== Construtor ==========

    public Prnfinalstocktotal() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public String getFiller5405() {
        return this.filler5405;
    }
    
    public void setFiller5405(String filler5405) {
        this.filler5405 = filler5405;
    }

    public String getFiller5406() {
        return this.filler5406;
    }
    
    public void setFiller5406(String filler5406) {
        this.filler5406 = filler5406;
    }

    public Integer getPrnfinaltotal() {
        return this.prnfinaltotal;
    }
    
    public void setPrnfinaltotal(Integer prnfinaltotal) {
        this.prnfinaltotal = prnfinaltotal;
    }

}