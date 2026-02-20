package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: WS-Three-Dim-Table-Storage
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-20
 */
@@Entity
@@Table(name = "ws_three_dim_table_storage")
public class WsThreeDimTableStorage {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: WS-TT-SUB1 */
    @@Column(name = "ws_tt_sub1")
    private Integer wsTtSub1;
    /** Campo convertido de COBOL: WS-TT-SUB2 */
    @@Column(name = "ws_tt_sub2")
    private Integer wsTtSub2;
    /** Campo convertido de COBOL: WS-TT-SUB3 */
    @@Column(name = "ws_tt_sub3")
    private Integer wsTtSub3;

    // ========== Construtor ==========

    public WsThreeDimTableStorage() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public Integer getWsTtSub1() {
        return this.wsTtSub1;
    }
    
    public void setWsTtSub1(Integer wsTtSub1) {
        this.wsTtSub1 = wsTtSub1;
    }

    public Integer getWsTtSub2() {
        return this.wsTtSub2;
    }
    
    public void setWsTtSub2(Integer wsTtSub2) {
        this.wsTtSub2 = wsTtSub2;
    }

    public Integer getWsTtSub3() {
        return this.wsTtSub3;
    }
    
    public void setWsTtSub3(Integer wsTtSub3) {
        this.wsTtSub3 = wsTtSub3;
    }

}