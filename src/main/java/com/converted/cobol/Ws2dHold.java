package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: WS-2D-HOLD
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-20
 */
@@Entity
@@Table(name = "ws2d_hold")
public class Ws2dHold {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: FILLER_4589 */
    @@Column(name = "filler4589")
    private String filler4589;
    /** Campo convertido de COBOL: FILLER_4590 */
    @@Column(name = "filler4590")
    private String filler4590;
    /** Campo convertido de COBOL: FILLER_4591 */
    @@Column(name = "filler4591")
    private String filler4591;
    /** Campo convertido de COBOL: FILLER_4592 */
    @@Column(name = "filler4592")
    private String filler4592;
    /** Campo convertido de COBOL: FILLER_4593 */
    @@Column(name = "filler4593")
    private String filler4593;

    // ========== Construtor ==========

    public Ws2dHold() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public String getFiller4589() {
        return this.filler4589;
    }
    
    public void setFiller4589(String filler4589) {
        this.filler4589 = filler4589;
    }

    public String getFiller4590() {
        return this.filler4590;
    }
    
    public void setFiller4590(String filler4590) {
        this.filler4590 = filler4590;
    }

    public String getFiller4591() {
        return this.filler4591;
    }
    
    public void setFiller4591(String filler4591) {
        this.filler4591 = filler4591;
    }

    public String getFiller4592() {
        return this.filler4592;
    }
    
    public void setFiller4592(String filler4592) {
        this.filler4592 = filler4592;
    }

    public String getFiller4593() {
        return this.filler4593;
    }
    
    public void setFiller4593(String filler4593) {
        this.filler4593 = filler4593;
    }

}