package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: WS-State-Table-Storage
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-20
 */
@@Entity
@@Table(name = "ws_state_table_storage")
public class WsStateTableStorage {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: WS-State-Element-Cnt */
    @@Column(name = "ws_state_element_cnt")
    private String wsStateElementCnt;

    // ========== Construtor ==========

    public WsStateTableStorage() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public String getWsStateElementCnt() {
        return this.wsStateElementCnt;
    }
    
    public void setWsStateElementCnt(String wsStateElementCnt) {
        this.wsStateElementCnt = wsStateElementCnt;
    }

}