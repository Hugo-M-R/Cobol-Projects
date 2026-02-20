package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: R1-Footer
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-20
 */
@@Entity
@@Table(name = "r1_footer")
public class R1Footer {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: FILLER_5139 */
    @@Column(name = "filler5139")
    private String filler5139;
    /** Campo convertido de COBOL: FILLER_5140 */
    @@Column(name = "filler5140")
    private String filler5140;
    /** Campo convertido de COBOL: R1-Total-Recs-Read */
    @@Column(name = "r1_total_recs_read")
    private Integer r1TotalRecsRead;

    // ========== Construtor ==========

    public R1Footer() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public String getFiller5139() {
        return this.filler5139;
    }
    
    public void setFiller5139(String filler5139) {
        this.filler5139 = filler5139;
    }

    public String getFiller5140() {
        return this.filler5140;
    }
    
    public void setFiller5140(String filler5140) {
        this.filler5140 = filler5140;
    }

    public Integer getR1TotalRecsRead() {
        return this.r1TotalRecsRead;
    }
    
    public void setR1TotalRecsRead(Integer r1TotalRecsRead) {
        this.r1TotalRecsRead = r1TotalRecsRead;
    }

}