package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: WS-SNF-Table-Storage
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-20
 */
@@Entity
@@Table(name = "ws_snf_table_storage")
public class WsSnfTableStorage {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: WS-STF-SUB */
    @@Column(name = "ws_stf_sub")
    private Integer wsStfSub;

    // ========== Construtor ==========

    public WsSnfTableStorage() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public Integer getWsStfSub() {
        return this.wsStfSub;
    }
    
    public void setWsStfSub(Integer wsStfSub) {
        this.wsStfSub = wsStfSub;
    }

}