package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: WS-2D-HOLD
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-11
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
    /** Campo convertido de COBOL: FILLER_1831 */
    @@Column(name = "filler1831")
    private String filler1831;
    /** Campo convertido de COBOL: FILLER_1832 */
    @@Column(name = "filler1832")
    private String filler1832;
    /** Campo convertido de COBOL: FILLER_1833 */
    @@Column(name = "filler1833")
    private String filler1833;
    /** Campo convertido de COBOL: FILLER_1834 */
    @@Column(name = "filler1834")
    private String filler1834;
    /** Campo convertido de COBOL: FILLER_1835 */
    @@Column(name = "filler1835")
    private String filler1835;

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

    public String getFiller1831() {
        return this.filler1831;
    }
    
    public void setFiller1831(String filler1831) {
        this.filler1831 = filler1831;
    }

    public String getFiller1832() {
        return this.filler1832;
    }
    
    public void setFiller1832(String filler1832) {
        this.filler1832 = filler1832;
    }

    public String getFiller1833() {
        return this.filler1833;
    }
    
    public void setFiller1833(String filler1833) {
        this.filler1833 = filler1833;
    }

    public String getFiller1834() {
        return this.filler1834;
    }
    
    public void setFiller1834(String filler1834) {
        this.filler1834 = filler1834;
    }

    public String getFiller1835() {
        return this.filler1835;
    }
    
    public void setFiller1835(String filler1835) {
        this.filler1835 = filler1835;
    }

}