package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: WS-Two-Dim-Table-Storage
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-11
 */
@@Entity
@@Table(name = "ws_two_dim_table_storage")
public class WsTwoDimTableStorage {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: WS-DT-SUB1 */
    @@Column(name = "ws_dt_sub1")
    private Integer wsDtSub1;
    /** Campo convertido de COBOL: WS-DT-SUB2 */
    @@Column(name = "ws_dt_sub2")
    private Integer wsDtSub2;

    // ========== Construtor ==========

    public WsTwoDimTableStorage() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public Integer getWsDtSub1() {
        return this.wsDtSub1;
    }
    
    public void setWsDtSub1(Integer wsDtSub1) {
        this.wsDtSub1 = wsDtSub1;
    }

    public Integer getWsDtSub2() {
        return this.wsDtSub2;
    }
    
    public void setWsDtSub2(Integer wsDtSub2) {
        this.wsDtSub2 = wsDtSub2;
    }

}