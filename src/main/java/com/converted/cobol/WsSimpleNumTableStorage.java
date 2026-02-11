package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: WS-Simple-Num-Table-Storage
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-11
 */
@@Entity
@@Table(name = "ws_simple_num_table_storage")
public class WsSimpleNumTableStorage {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: WS-STN-SUB */
    @@Column(name = "ws_stn_sub")
    private Integer wsStnSub;

    // ========== Construtor ==========

    public WsSimpleNumTableStorage() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public Integer getWsStnSub() {
        return this.wsStnSub;
    }
    
    public void setWsStnSub(Integer wsStnSub) {
        this.wsStnSub = wsStnSub;
    }

}