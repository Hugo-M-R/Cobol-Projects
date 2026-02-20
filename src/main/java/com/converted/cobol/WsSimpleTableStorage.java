package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: WS-Simple-Table-Storage
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-20
 */
@@Entity
@@Table(name = "ws_simple_table_storage")
public class WsSimpleTableStorage {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: WS-ST-SUB */
    @@Column(name = "ws_st_sub")
    private Integer wsStSub;

    // ========== Construtor ==========

    public WsSimpleTableStorage() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public Integer getWsStSub() {
        return this.wsStSub;
    }
    
    public void setWsStSub(Integer wsStSub) {
        this.wsStSub = wsStSub;
    }

}