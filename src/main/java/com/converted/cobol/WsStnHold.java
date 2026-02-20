package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: WS-STN-HOLD
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-20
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
    /** Campo convertido de COBOL: FILLER_4321 */
    @@Column(name = "filler4321")
    private Integer filler4321;
    /** Campo convertido de COBOL: FILLER_4322 */
    @@Column(name = "filler4322")
    private Integer filler4322;
    /** Campo convertido de COBOL: FILLER_4323 */
    @@Column(name = "filler4323")
    private Integer filler4323;
    /** Campo convertido de COBOL: FILLER_4324 */
    @@Column(name = "filler4324")
    private Integer filler4324;
    /** Campo convertido de COBOL: FILLER_4325 */
    @@Column(name = "filler4325")
    private Integer filler4325;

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

    public Integer getFiller4321() {
        return this.filler4321;
    }
    
    public void setFiller4321(Integer filler4321) {
        this.filler4321 = filler4321;
    }

    public Integer getFiller4322() {
        return this.filler4322;
    }
    
    public void setFiller4322(Integer filler4322) {
        this.filler4322 = filler4322;
    }

    public Integer getFiller4323() {
        return this.filler4323;
    }
    
    public void setFiller4323(Integer filler4323) {
        this.filler4323 = filler4323;
    }

    public Integer getFiller4324() {
        return this.filler4324;
    }
    
    public void setFiller4324(Integer filler4324) {
        this.filler4324 = filler4324;
    }

    public Integer getFiller4325() {
        return this.filler4325;
    }
    
    public void setFiller4325(Integer filler4325) {
        this.filler4325 = filler4325;
    }

}