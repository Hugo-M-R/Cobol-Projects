package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: WS-Std-Crs-Table-Storage
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-20
 */
@@Entity
@@Table(name = "ws_std_crs_table_storage")
public class WsStdCrsTableStorage {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: WS-SC-Element1-Cnt */
    @@Column(name = "ws_sc_element1_cnt")
    private Integer wsScElement1Cnt;
    /** Campo convertido de COBOL: WS-SC-Element2-Cnt */
    @@Column(name = "ws_sc_element2_cnt")
    private Integer wsScElement2Cnt;

    // ========== Construtor ==========

    public WsStdCrsTableStorage() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public Integer getWsScElement1Cnt() {
        return this.wsScElement1Cnt;
    }
    
    public void setWsScElement1Cnt(Integer wsScElement1Cnt) {
        this.wsScElement1Cnt = wsScElement1Cnt;
    }

    public Integer getWsScElement2Cnt() {
        return this.wsScElement2Cnt;
    }
    
    public void setWsScElement2Cnt(Integer wsScElement2Cnt) {
        this.wsScElement2Cnt = wsScElement2Cnt;
    }

}