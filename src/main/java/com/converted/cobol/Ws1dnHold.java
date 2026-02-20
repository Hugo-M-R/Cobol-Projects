package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: WS-1DN-HOLD
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-20
 */
@@Entity
@@Table(name = "ws1dn_hold")
public class Ws1dnHold {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: FILLER_4574 */
    @@Column(name = "filler4574")
    private Integer filler4574;
    /** Campo convertido de COBOL: FILLER_4575 */
    @@Column(name = "filler4575")
    private Integer filler4575;
    /** Campo convertido de COBOL: FILLER_4576 */
    @@Column(name = "filler4576")
    private Integer filler4576;
    /** Campo convertido de COBOL: FILLER_4577 */
    @@Column(name = "filler4577")
    private Integer filler4577;
    /** Campo convertido de COBOL: FILLER_4578 */
    @@Column(name = "filler4578")
    private Integer filler4578;

    // ========== Construtor ==========

    public Ws1dnHold() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public Integer getFiller4574() {
        return this.filler4574;
    }
    
    public void setFiller4574(Integer filler4574) {
        this.filler4574 = filler4574;
    }

    public Integer getFiller4575() {
        return this.filler4575;
    }
    
    public void setFiller4575(Integer filler4575) {
        this.filler4575 = filler4575;
    }

    public Integer getFiller4576() {
        return this.filler4576;
    }
    
    public void setFiller4576(Integer filler4576) {
        this.filler4576 = filler4576;
    }

    public Integer getFiller4577() {
        return this.filler4577;
    }
    
    public void setFiller4577(Integer filler4577) {
        this.filler4577 = filler4577;
    }

    public Integer getFiller4578() {
        return this.filler4578;
    }
    
    public void setFiller4578(Integer filler4578) {
        this.filler4578 = filler4578;
    }

}