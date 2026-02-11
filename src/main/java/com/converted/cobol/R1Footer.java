package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: R1-Footer
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-11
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
    /** Campo convertido de COBOL: FILLER_2381 */
    @@Column(name = "filler2381")
    private String filler2381;
    /** Campo convertido de COBOL: FILLER_2382 */
    @@Column(name = "filler2382")
    private String filler2382;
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

    public String getFiller2381() {
        return this.filler2381;
    }
    
    public void setFiller2381(String filler2381) {
        this.filler2381 = filler2381;
    }

    public String getFiller2382() {
        return this.filler2382;
    }
    
    public void setFiller2382(String filler2382) {
        this.filler2382 = filler2382;
    }

    public Integer getR1TotalRecsRead() {
        return this.r1TotalRecsRead;
    }
    
    public void setR1TotalRecsRead(Integer r1TotalRecsRead) {
        this.r1TotalRecsRead = r1TotalRecsRead;
    }

}