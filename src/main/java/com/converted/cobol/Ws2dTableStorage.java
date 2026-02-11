package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: WS-2D-Table-Storage
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-11
 */
@@Entity
@@Table(name = "ws2d_table_storage")
public class Ws2dTableStorage {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: WS-2D-Element1-Cnt */
    @@Column(name = "ws2d_element1_cnt")
    private Integer ws2dElement1Cnt;
    /** Campo convertido de COBOL: WS-2D-Element2-Cnt */
    @@Column(name = "ws2d_element2_cnt")
    private Integer ws2dElement2Cnt;
    /** Campo convertido de COBOL: WS-2D-SUB1 */
    @@Column(name = "ws2d_sub1")
    private Integer ws2dSub1;
    /** Campo convertido de COBOL: WS-2D-SUB2 */
    @@Column(name = "ws2d_sub2")
    private Integer ws2dSub2;

    // ========== Construtor ==========

    public Ws2dTableStorage() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public Integer getWs2dElement1Cnt() {
        return this.ws2dElement1Cnt;
    }
    
    public void setWs2dElement1Cnt(Integer ws2dElement1Cnt) {
        this.ws2dElement1Cnt = ws2dElement1Cnt;
    }

    public Integer getWs2dElement2Cnt() {
        return this.ws2dElement2Cnt;
    }
    
    public void setWs2dElement2Cnt(Integer ws2dElement2Cnt) {
        this.ws2dElement2Cnt = ws2dElement2Cnt;
    }

    public Integer getWs2dSub1() {
        return this.ws2dSub1;
    }
    
    public void setWs2dSub1(Integer ws2dSub1) {
        this.ws2dSub1 = ws2dSub1;
    }

    public Integer getWs2dSub2() {
        return this.ws2dSub2;
    }
    
    public void setWs2dSub2(Integer ws2dSub2) {
        this.ws2dSub2 = ws2dSub2;
    }

}