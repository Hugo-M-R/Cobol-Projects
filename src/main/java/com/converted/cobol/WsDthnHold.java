package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: WS-DTHN-HOLD
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-11
 */
@@Entity
@@Table(name = "ws_dthn_hold")
public class WsDthnHold {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: WS-HOLD-DT-1 */
    @@Column(name = "ws_hold_dt1")
    private String wsHoldDt1;
    /** Campo convertido de COBOL: WS-HOLD-DT-2 */
    @@Column(name = "ws_hold_dt2")
    private String wsHoldDt2;
    /** Campo convertido de COBOL: WS-HOLD-DT-3 */
    @@Column(name = "ws_hold_dt3")
    private String wsHoldDt3;
    /** Campo convertido de COBOL: WS-HOLD-DT-4 */
    @@Column(name = "ws_hold_dt4")
    private String wsHoldDt4;
    /** Campo convertido de COBOL: WS-HOLD-DT-5 */
    @@Column(name = "ws_hold_dt5")
    private String wsHoldDt5;

    // ========== Construtor ==========

    public WsDthnHold() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public String getWsHoldDt1() {
        return this.wsHoldDt1;
    }
    
    public void setWsHoldDt1(String wsHoldDt1) {
        this.wsHoldDt1 = wsHoldDt1;
    }

    public String getWsHoldDt2() {
        return this.wsHoldDt2;
    }
    
    public void setWsHoldDt2(String wsHoldDt2) {
        this.wsHoldDt2 = wsHoldDt2;
    }

    public String getWsHoldDt3() {
        return this.wsHoldDt3;
    }
    
    public void setWsHoldDt3(String wsHoldDt3) {
        this.wsHoldDt3 = wsHoldDt3;
    }

    public String getWsHoldDt4() {
        return this.wsHoldDt4;
    }
    
    public void setWsHoldDt4(String wsHoldDt4) {
        this.wsHoldDt4 = wsHoldDt4;
    }

    public String getWsHoldDt5() {
        return this.wsHoldDt5;
    }
    
    public void setWsHoldDt5(String wsHoldDt5) {
        this.wsHoldDt5 = wsHoldDt5;
    }

}