package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: ReportHeading
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-11
 */
@@Entity
@@Table(name = "reportheading")
public class Reportheading {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: FILLER_2666 */
    @@Column(name = "filler2666")
    private String filler2666;
    /** Campo convertido de COBOL: FILLER_2667 */
    @@Column(name = "filler2667")
    private String filler2667;

    // ========== Construtor ==========

    public Reportheading() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public String getFiller2666() {
        return this.filler2666;
    }
    
    public void setFiller2666(String filler2666) {
        this.filler2666 = filler2666;
    }

    public String getFiller2667() {
        return this.filler2667;
    }
    
    public void setFiller2667(String filler2667) {
        this.filler2667 = filler2667;
    }

}