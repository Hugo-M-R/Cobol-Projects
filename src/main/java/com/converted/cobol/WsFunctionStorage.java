package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: WS-Function-Storage
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-11
 */
@@Entity
@@Table(name = "ws_function_storage")
public class WsFunctionStorage {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: WS-Show-Number */
    @@Column(name = "ws_show_number")
    private Integer wsShowNumber;
    /** Campo convertido de COBOL: WS-Hold-Counter */
    @@Column(name = "ws_hold_counter")
    private String wsHoldCounter;
    /** Campo convertido de COBOL: WS-Hold-Value */
    @@Column(name = "ws_hold_value")
    private String wsHoldValue;
    /** Campo convertido de COBOL: WS-Hold-High-Value */
    @@Column(name = "ws_hold_high_value")
    private String wsHoldHighValue;
    /** Campo convertido de COBOL: WS-Hold-Low-Value */
    @@Column(name = "ws_hold_low_value")
    private String wsHoldLowValue;

    // ========== Construtor ==========

    public WsFunctionStorage() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public Integer getWsShowNumber() {
        return this.wsShowNumber;
    }
    
    public void setWsShowNumber(Integer wsShowNumber) {
        this.wsShowNumber = wsShowNumber;
    }

    public String getWsHoldCounter() {
        return this.wsHoldCounter;
    }
    
    public void setWsHoldCounter(String wsHoldCounter) {
        this.wsHoldCounter = wsHoldCounter;
    }

    public String getWsHoldValue() {
        return this.wsHoldValue;
    }
    
    public void setWsHoldValue(String wsHoldValue) {
        this.wsHoldValue = wsHoldValue;
    }

    public String getWsHoldHighValue() {
        return this.wsHoldHighValue;
    }
    
    public void setWsHoldHighValue(String wsHoldHighValue) {
        this.wsHoldHighValue = wsHoldHighValue;
    }

    public String getWsHoldLowValue() {
        return this.wsHoldLowValue;
    }
    
    public void setWsHoldLowValue(String wsHoldLowValue) {
        this.wsHoldLowValue = wsHoldLowValue;
    }

}