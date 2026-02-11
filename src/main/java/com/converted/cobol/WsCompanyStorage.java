package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: WS-Company-Storage
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-11
 */
@@Entity
@@Table(name = "ws_company_storage")
public class WsCompanyStorage {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: WS-Region-Total */
    @@Column(name = "ws_region_total")
    private String wsRegionTotal;
    /** Campo convertido de COBOL: WS-Division-Total */
    @@Column(name = "ws_division_total")
    private String wsDivisionTotal;
    /** Campo convertido de COBOL: WS-Company-Total */
    @@Column(name = "ws_company_total")
    private String wsCompanyTotal;
    /** Campo convertido de COBOL: WS-Region-Counter */
    @@Column(name = "ws_region_counter")
    private String wsRegionCounter;
    /** Campo convertido de COBOL: WS-Division-Counter */
    @@Column(name = "ws_division_counter")
    private String wsDivisionCounter;
    /** Campo convertido de COBOL: WS-Company-Counter */
    @@Column(name = "ws_company_counter")
    private String wsCompanyCounter;
    /** Campo convertido de COBOL: WS-Average-Display */
    @@Column(name = "ws_average_display")
    private Integer wsAverageDisplay;

    // ========== Construtor ==========

    public WsCompanyStorage() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public String getWsRegionTotal() {
        return this.wsRegionTotal;
    }
    
    public void setWsRegionTotal(String wsRegionTotal) {
        this.wsRegionTotal = wsRegionTotal;
    }

    public String getWsDivisionTotal() {
        return this.wsDivisionTotal;
    }
    
    public void setWsDivisionTotal(String wsDivisionTotal) {
        this.wsDivisionTotal = wsDivisionTotal;
    }

    public String getWsCompanyTotal() {
        return this.wsCompanyTotal;
    }
    
    public void setWsCompanyTotal(String wsCompanyTotal) {
        this.wsCompanyTotal = wsCompanyTotal;
    }

    public String getWsRegionCounter() {
        return this.wsRegionCounter;
    }
    
    public void setWsRegionCounter(String wsRegionCounter) {
        this.wsRegionCounter = wsRegionCounter;
    }

    public String getWsDivisionCounter() {
        return this.wsDivisionCounter;
    }
    
    public void setWsDivisionCounter(String wsDivisionCounter) {
        this.wsDivisionCounter = wsDivisionCounter;
    }

    public String getWsCompanyCounter() {
        return this.wsCompanyCounter;
    }
    
    public void setWsCompanyCounter(String wsCompanyCounter) {
        this.wsCompanyCounter = wsCompanyCounter;
    }

    public Integer getWsAverageDisplay() {
        return this.wsAverageDisplay;
    }
    
    public void setWsAverageDisplay(Integer wsAverageDisplay) {
        this.wsAverageDisplay = wsAverageDisplay;
    }

}