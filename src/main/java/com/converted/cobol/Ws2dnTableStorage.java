package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: WS-2DN-Table-Storage
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-20
 */
@@Entity
@@Table(name = "ws2dn_table_storage")
public class Ws2dnTableStorage {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: WS-2DN-Element1-Cnt */
    @@Column(name = "ws2dn_element1_cnt")
    private Integer ws2dnElement1Cnt;
    /** Campo convertido de COBOL: WS-2DN-Element2-Cnt */
    @@Column(name = "ws2dn_element2_cnt")
    private Integer ws2dnElement2Cnt;
    /** Campo convertido de COBOL: WS-2DN-SUB1 */
    @@Column(name = "ws2dn_sub1")
    private Integer ws2dnSub1;
    /** Campo convertido de COBOL: WS-2DN-SUB2 */
    @@Column(name = "ws2dn_sub2")
    private Integer ws2dnSub2;

    // ========== Construtor ==========

    public Ws2dnTableStorage() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public Integer getWs2dnElement1Cnt() {
        return this.ws2dnElement1Cnt;
    }
    
    public void setWs2dnElement1Cnt(Integer ws2dnElement1Cnt) {
        this.ws2dnElement1Cnt = ws2dnElement1Cnt;
    }

    public Integer getWs2dnElement2Cnt() {
        return this.ws2dnElement2Cnt;
    }
    
    public void setWs2dnElement2Cnt(Integer ws2dnElement2Cnt) {
        this.ws2dnElement2Cnt = ws2dnElement2Cnt;
    }

    public Integer getWs2dnSub1() {
        return this.ws2dnSub1;
    }
    
    public void setWs2dnSub1(Integer ws2dnSub1) {
        this.ws2dnSub1 = ws2dnSub1;
    }

    public Integer getWs2dnSub2() {
        return this.ws2dnSub2;
    }
    
    public void setWs2dnSub2(Integer ws2dnSub2) {
        this.ws2dnSub2 = ws2dnSub2;
    }

}