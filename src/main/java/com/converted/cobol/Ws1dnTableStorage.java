package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: WS-1DN-Table-Storage
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-11
 */
@@Entity
@@Table(name = "ws1dn_table_storage")
public class Ws1dnTableStorage {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: WS-1DN-Element-Cnt */
    @@Column(name = "ws1dn_element_cnt")
    private Integer ws1dnElementCnt;
    /** Campo convertido de COBOL: WS-1DN-SUB */
    @@Column(name = "ws1dn_sub")
    private Integer ws1dnSub;

    // ========== Construtor ==========

    public Ws1dnTableStorage() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public Integer getWs1dnElementCnt() {
        return this.ws1dnElementCnt;
    }
    
    public void setWs1dnElementCnt(Integer ws1dnElementCnt) {
        this.ws1dnElementCnt = ws1dnElementCnt;
    }

    public Integer getWs1dnSub() {
        return this.ws1dnSub;
    }
    
    public void setWs1dnSub(Integer ws1dnSub) {
        this.ws1dnSub = ws1dnSub;
    }

}