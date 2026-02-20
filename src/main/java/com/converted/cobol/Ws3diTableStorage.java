package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: WS-3DI-Table-Storage
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-20
 */
@@Entity
@@Table(name = "ws3di_table_storage")
public class Ws3diTableStorage {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: WS-3DI-Element1-Cnt */
    @@Column(name = "ws3di_element1_cnt")
    private Integer ws3diElement1Cnt;
    /** Campo convertido de COBOL: WS-3DI-Element2-Cnt */
    @@Column(name = "ws3di_element2_cnt")
    private Integer ws3diElement2Cnt;
    /** Campo convertido de COBOL: WS-3DI-Element3-Cnt */
    @@Column(name = "ws3di_element3_cnt")
    private Integer ws3diElement3Cnt;

    // ========== Construtor ==========

    public Ws3diTableStorage() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public Integer getWs3diElement1Cnt() {
        return this.ws3diElement1Cnt;
    }
    
    public void setWs3diElement1Cnt(Integer ws3diElement1Cnt) {
        this.ws3diElement1Cnt = ws3diElement1Cnt;
    }

    public Integer getWs3diElement2Cnt() {
        return this.ws3diElement2Cnt;
    }
    
    public void setWs3diElement2Cnt(Integer ws3diElement2Cnt) {
        this.ws3diElement2Cnt = ws3diElement2Cnt;
    }

    public Integer getWs3diElement3Cnt() {
        return this.ws3diElement3Cnt;
    }
    
    public void setWs3diElement3Cnt(Integer ws3diElement3Cnt) {
        this.ws3diElement3Cnt = ws3diElement3Cnt;
    }

}