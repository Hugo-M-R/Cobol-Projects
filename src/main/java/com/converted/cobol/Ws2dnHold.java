package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: WS-2DN-HOLD
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-20
 */
@@Entity
@@Table(name = "ws2dn_hold")
public class Ws2dnHold {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: FILLER_4594 */
    @@Column(name = "filler4594")
    private String filler4594;
    /** Campo convertido de COBOL: FILLER_4595 */
    @@Column(name = "filler4595")
    private String filler4595;
    /** Campo convertido de COBOL: FILLER_4596 */
    @@Column(name = "filler4596")
    private String filler4596;
    /** Campo convertido de COBOL: FILLER_4597 */
    @@Column(name = "filler4597")
    private String filler4597;
    /** Campo convertido de COBOL: FILLER_4598 */
    @@Column(name = "filler4598")
    private String filler4598;

    // ========== Construtor ==========

    public Ws2dnHold() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public String getFiller4594() {
        return this.filler4594;
    }
    
    public void setFiller4594(String filler4594) {
        this.filler4594 = filler4594;
    }

    public String getFiller4595() {
        return this.filler4595;
    }
    
    public void setFiller4595(String filler4595) {
        this.filler4595 = filler4595;
    }

    public String getFiller4596() {
        return this.filler4596;
    }
    
    public void setFiller4596(String filler4596) {
        this.filler4596 = filler4596;
    }

    public String getFiller4597() {
        return this.filler4597;
    }
    
    public void setFiller4597(String filler4597) {
        this.filler4597 = filler4597;
    }

    public String getFiller4598() {
        return this.filler4598;
    }
    
    public void setFiller4598(String filler4598) {
        this.filler4598 = filler4598;
    }

}