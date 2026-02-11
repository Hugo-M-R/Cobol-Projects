package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: WS-CB-Hold-Storage
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-11
 */
@@Entity
@@Table(name = "ws_cb_hold_storage")
public class WsCbHoldStorage {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: WS-CB-State */
    @@Column(name = "ws_cb_state")
    private String wsCbState;
    /** Campo convertido de COBOL: WS-CB-Total-Salary */
    @@Column(name = "ws_cb_total_salary")
    private BigDecimal wsCbTotalSalary;
    /** Campo convertido de COBOL: WS-CB-Total-Net-Worth */
    @@Column(name = "ws_cb_total_net_worth")
    private BigDecimal wsCbTotalNetWorth;

    // ========== Construtor ==========

    public WsCbHoldStorage() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public String getWsCbState() {
        return this.wsCbState;
    }
    
    public void setWsCbState(String wsCbState) {
        this.wsCbState = wsCbState;
    }

    public BigDecimal getWsCbTotalSalary() {
        return this.wsCbTotalSalary;
    }
    
    public void setWsCbTotalSalary(BigDecimal wsCbTotalSalary) {
        this.wsCbTotalSalary = wsCbTotalSalary;
    }

    public BigDecimal getWsCbTotalNetWorth() {
        return this.wsCbTotalNetWorth;
    }
    
    public void setWsCbTotalNetWorth(BigDecimal wsCbTotalNetWorth) {
        this.wsCbTotalNetWorth = wsCbTotalNetWorth;
    }

}