package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: WS-Type-Table-Storage
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-11
 */
@@Entity
@@Table(name = "ws_type_table_storage")
public class WsTypeTableStorage {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: WS-Type-Max-Element-Counter */
    @@Column(name = "ws_type_max_element_counter")
    private String wsTypeMaxElementCounter;
    /** Campo convertido de COBOL: WS-Type-Occurs-Dep-Counter */
    @@Column(name = "ws_type_occurs_dep_counter")
    private String wsTypeOccursDepCounter;

    // ========== Construtor ==========

    public WsTypeTableStorage() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public String getWsTypeMaxElementCounter() {
        return this.wsTypeMaxElementCounter;
    }
    
    public void setWsTypeMaxElementCounter(String wsTypeMaxElementCounter) {
        this.wsTypeMaxElementCounter = wsTypeMaxElementCounter;
    }

    public String getWsTypeOccursDepCounter() {
        return this.wsTypeOccursDepCounter;
    }
    
    public void setWsTypeOccursDepCounter(String wsTypeOccursDepCounter) {
        this.wsTypeOccursDepCounter = wsTypeOccursDepCounter;
    }

}