package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: ReportHeading
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-20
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
    /** Campo convertido de COBOL: FILLER_5424 */
    @@Column(name = "filler5424")
    private String filler5424;
    /** Campo convertido de COBOL: FILLER_5425 */
    @@Column(name = "filler5425")
    private String filler5425;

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

    public String getFiller5424() {
        return this.filler5424;
    }
    
    public void setFiller5424(String filler5424) {
        this.filler5424 = filler5424;
    }

    public String getFiller5425() {
        return this.filler5425;
    }
    
    public void setFiller5425(String filler5425) {
        this.filler5425 = filler5425;
    }

}