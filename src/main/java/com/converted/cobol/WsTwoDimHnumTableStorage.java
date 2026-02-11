package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: WS-Two-Dim-HNum-Table-Storage
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-11
 */
@@Entity
@@Table(name = "ws_two_dim_hnum_table_storage")
public class WsTwoDimHnumTableStorage {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: WS-DTHN-SUB1 */
    @@Column(name = "ws_dthn_sub1")
    private Integer wsDthnSub1;
    /** Campo convertido de COBOL: WS-DTHN-SUB2 */
    @@Column(name = "ws_dthn_sub2")
    private Integer wsDthnSub2;

    // ========== Construtor ==========

    public WsTwoDimHnumTableStorage() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public Integer getWsDthnSub1() {
        return this.wsDthnSub1;
    }
    
    public void setWsDthnSub1(Integer wsDthnSub1) {
        this.wsDthnSub1 = wsDthnSub1;
    }

    public Integer getWsDthnSub2() {
        return this.wsDthnSub2;
    }
    
    public void setWsDthnSub2(Integer wsDthnSub2) {
        this.wsDthnSub2 = wsDthnSub2;
    }

}