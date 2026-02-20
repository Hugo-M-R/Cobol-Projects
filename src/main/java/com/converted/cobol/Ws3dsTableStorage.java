package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: WS-3DS-Table-Storage
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-20
 */
@@Entity
@@Table(name = "ws3ds_table_storage")
public class Ws3dsTableStorage {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: WS-3DS-Element1-Cnt */
    @@Column(name = "ws3ds_element1_cnt")
    private Integer ws3dsElement1Cnt;
    /** Campo convertido de COBOL: WS-3DS-Element2-Cnt */
    @@Column(name = "ws3ds_element2_cnt")
    private Integer ws3dsElement2Cnt;
    /** Campo convertido de COBOL: WS-3DS-Element3-Cnt */
    @@Column(name = "ws3ds_element3_cnt")
    private Integer ws3dsElement3Cnt;
    /** Campo convertido de COBOL: WS-3DS-SUB1 */
    @@Column(name = "ws3ds_sub1")
    private Integer ws3dsSub1;
    /** Campo convertido de COBOL: WS-3DS-SUB2 */
    @@Column(name = "ws3ds_sub2")
    private Integer ws3dsSub2;
    /** Campo convertido de COBOL: WS-3DS-SUB3 */
    @@Column(name = "ws3ds_sub3")
    private Integer ws3dsSub3;

    // ========== Construtor ==========

    public Ws3dsTableStorage() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public Integer getWs3dsElement1Cnt() {
        return this.ws3dsElement1Cnt;
    }
    
    public void setWs3dsElement1Cnt(Integer ws3dsElement1Cnt) {
        this.ws3dsElement1Cnt = ws3dsElement1Cnt;
    }

    public Integer getWs3dsElement2Cnt() {
        return this.ws3dsElement2Cnt;
    }
    
    public void setWs3dsElement2Cnt(Integer ws3dsElement2Cnt) {
        this.ws3dsElement2Cnt = ws3dsElement2Cnt;
    }

    public Integer getWs3dsElement3Cnt() {
        return this.ws3dsElement3Cnt;
    }
    
    public void setWs3dsElement3Cnt(Integer ws3dsElement3Cnt) {
        this.ws3dsElement3Cnt = ws3dsElement3Cnt;
    }

    public Integer getWs3dsSub1() {
        return this.ws3dsSub1;
    }
    
    public void setWs3dsSub1(Integer ws3dsSub1) {
        this.ws3dsSub1 = ws3dsSub1;
    }

    public Integer getWs3dsSub2() {
        return this.ws3dsSub2;
    }
    
    public void setWs3dsSub2(Integer ws3dsSub2) {
        this.ws3dsSub2 = ws3dsSub2;
    }

    public Integer getWs3dsSub3() {
        return this.ws3dsSub3;
    }
    
    public void setWs3dsSub3(Integer ws3dsSub3) {
        this.ws3dsSub3 = ws3dsSub3;
    }

}