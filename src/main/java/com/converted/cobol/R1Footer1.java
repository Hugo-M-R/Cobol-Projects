package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: R1-Footer1
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-20
 */
@@Entity
@@Table(name = "r1_footer1")
public class R1Footer1 {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: FILLER_5396 */
    @@Column(name = "filler5396")
    private String filler5396;
    /** Campo convertido de COBOL: FILLER_5397 */
    @@Column(name = "filler5397")
    private String filler5397;
    /** Campo convertido de COBOL: R1-Total-Recs-Read */
    @@Column(name = "r1_total_recs_read")
    private Integer r1TotalRecsRead;

    // ========== Construtor ==========

    public R1Footer1() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public String getFiller5396() {
        return this.filler5396;
    }
    
    public void setFiller5396(String filler5396) {
        this.filler5396 = filler5396;
    }

    public String getFiller5397() {
        return this.filler5397;
    }
    
    public void setFiller5397(String filler5397) {
        this.filler5397 = filler5397;
    }

    public Integer getR1TotalRecsRead() {
        return this.r1TotalRecsRead;
    }
    
    public void setR1TotalRecsRead(Integer r1TotalRecsRead) {
        this.r1TotalRecsRead = r1TotalRecsRead;
    }

}