package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: WS-1D-Table-Storage
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-11
 */
@@Entity
@@Table(name = "ws1d_table_storage")
public class Ws1dTableStorage {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: WS-1D-Element-Cnt */
    @@Column(name = "ws1d_element_cnt")
    private Integer ws1dElementCnt;
    /** Campo convertido de COBOL: WS-1D-SUB */
    @@Column(name = "ws1d_sub")
    private Integer ws1dSub;

    // ========== Construtor ==========

    public Ws1dTableStorage() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public Integer getWs1dElementCnt() {
        return this.ws1dElementCnt;
    }
    
    public void setWs1dElementCnt(Integer ws1dElementCnt) {
        this.ws1dElementCnt = ws1dElementCnt;
    }

    public Integer getWs1dSub() {
        return this.ws1dSub;
    }
    
    public void setWs1dSub(Integer ws1dSub) {
        this.ws1dSub = ws1dSub;
    }

}