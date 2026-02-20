package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: WS-RPF-Storage
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-20
 */
@@Entity
@@Table(name = "ws_rpf_storage")
public class WsRpfStorage {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: WS-RFP-Total-Prop */
    @@Column(name = "ws_rfp_total_prop")
    private BigDecimal wsRfpTotalProp;
    /** Campo convertido de COBOL: WS-RFP-P1 */
    @@Column(name = "ws_rfp_p1")
    private BigDecimal wsRfpP1;
    /** Campo convertido de COBOL: WS-RFP-P2 */
    @@Column(name = "ws_rfp_p2")
    private BigDecimal wsRfpP2;
    /** Campo convertido de COBOL: WS-RFP-P3 */
    @@Column(name = "ws_rfp_p3")
    private BigDecimal wsRfpP3;
    /** Campo convertido de COBOL: WS-RFP-Valid-Flag */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    private String wsRfpValidFlag;

    // ========== Construtor ==========

    public WsRpfStorage() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public BigDecimal getWsRfpTotalProp() {
        return this.wsRfpTotalProp;
    }
    
    public void setWsRfpTotalProp(BigDecimal wsRfpTotalProp) {
        this.wsRfpTotalProp = wsRfpTotalProp;
    }

    public BigDecimal getWsRfpP1() {
        return this.wsRfpP1;
    }
    
    public void setWsRfpP1(BigDecimal wsRfpP1) {
        this.wsRfpP1 = wsRfpP1;
    }

    public BigDecimal getWsRfpP2() {
        return this.wsRfpP2;
    }
    
    public void setWsRfpP2(BigDecimal wsRfpP2) {
        this.wsRfpP2 = wsRfpP2;
    }

    public BigDecimal getWsRfpP3() {
        return this.wsRfpP3;
    }
    
    public void setWsRfpP3(BigDecimal wsRfpP3) {
        this.wsRfpP3 = wsRfpP3;
    }

    public String getWsRfpValidFlag() {
        return this.wsRfpValidFlag;
    }
    
    public void setWsRfpValidFlag(String wsRfpValidFlag) {
        this.wsRfpValidFlag = wsRfpValidFlag;
    }

}