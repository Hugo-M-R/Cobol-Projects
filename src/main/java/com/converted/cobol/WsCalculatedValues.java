package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: WS-Calculated-Values
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-11
 */
@@Entity
@@Table(name = "ws_calculated_values")
public class WsCalculatedValues {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: WS-Total-CD-Cost */
    @@Column(name = "ws_total_cd_cost")
    private BigDecimal wsTotalCdCost;

    // ========== Construtor ==========

    public WsCalculatedValues() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public BigDecimal getWsTotalCdCost() {
        return this.wsTotalCdCost;
    }
    
    public void setWsTotalCdCost(BigDecimal wsTotalCdCost) {
        this.wsTotalCdCost = wsTotalCdCost;
    }

}