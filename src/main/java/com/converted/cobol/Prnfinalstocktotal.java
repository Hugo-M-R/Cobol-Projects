package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: PrnFinalStockTotal
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-11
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
    /** Campo convertido de COBOL: FILLER_2647 */
    @@Column(name = "filler2647")
    private String filler2647;
    /** Campo convertido de COBOL: FILLER_2648 */
    @@Column(name = "filler2648")
    private String filler2648;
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

    public String getFiller2647() {
        return this.filler2647;
    }
    
    public void setFiller2647(String filler2647) {
        this.filler2647 = filler2647;
    }

    public String getFiller2648() {
        return this.filler2648;
    }
    
    public void setFiller2648(String filler2648) {
        this.filler2648 = filler2648;
    }

    public Integer getPrnfinaltotal() {
        return this.prnfinaltotal;
    }
    
    public void setPrnfinaltotal(Integer prnfinaltotal) {
        this.prnfinaltotal = prnfinaltotal;
    }

}