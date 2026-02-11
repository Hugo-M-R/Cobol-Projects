package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: WS-STN-HOLD
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-11
 */
@@Entity
@@Table(name = "ws_stn_hold")
public class WsStnHold {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: FILLER_1563 */
    @@Column(name = "filler1563")
    private Integer filler1563;
    /** Campo convertido de COBOL: FILLER_1564 */
    @@Column(name = "filler1564")
    private Integer filler1564;
    /** Campo convertido de COBOL: FILLER_1565 */
    @@Column(name = "filler1565")
    private Integer filler1565;
    /** Campo convertido de COBOL: FILLER_1566 */
    @@Column(name = "filler1566")
    private Integer filler1566;
    /** Campo convertido de COBOL: FILLER_1567 */
    @@Column(name = "filler1567")
    private Integer filler1567;

    // ========== Construtor ==========

    public WsStnHold() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public Integer getFiller1563() {
        return this.filler1563;
    }
    
    public void setFiller1563(Integer filler1563) {
        this.filler1563 = filler1563;
    }

    public Integer getFiller1564() {
        return this.filler1564;
    }
    
    public void setFiller1564(Integer filler1564) {
        this.filler1564 = filler1564;
    }

    public Integer getFiller1565() {
        return this.filler1565;
    }
    
    public void setFiller1565(Integer filler1565) {
        this.filler1565 = filler1565;
    }

    public Integer getFiller1566() {
        return this.filler1566;
    }
    
    public void setFiller1566(Integer filler1566) {
        this.filler1566 = filler1566;
    }

    public Integer getFiller1567() {
        return this.filler1567;
    }
    
    public void setFiller1567(Integer filler1567) {
        this.filler1567 = filler1567;
    }

}