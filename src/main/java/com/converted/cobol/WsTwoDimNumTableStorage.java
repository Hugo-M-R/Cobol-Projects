package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: WS-Two-Dim-Num-Table-Storage
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-20
 */
@@Entity
@@Table(name = "ws_two_dim_num_table_storage")
public class WsTwoDimNumTableStorage {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: WS-DTN-SUB1 */
    @@Column(name = "ws_dtn_sub1")
    private Integer wsDtnSub1;
    /** Campo convertido de COBOL: WS-DTN-SUB2 */
    @@Column(name = "ws_dtn_sub2")
    private Integer wsDtnSub2;

    // ========== Construtor ==========

    public WsTwoDimNumTableStorage() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public Integer getWsDtnSub1() {
        return this.wsDtnSub1;
    }
    
    public void setWsDtnSub1(Integer wsDtnSub1) {
        this.wsDtnSub1 = wsDtnSub1;
    }

    public Integer getWsDtnSub2() {
        return this.wsDtnSub2;
    }
    
    public void setWsDtnSub2(Integer wsDtnSub2) {
        this.wsDtnSub2 = wsDtnSub2;
    }

}