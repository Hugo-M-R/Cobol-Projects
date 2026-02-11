package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: R1-Footer1
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-11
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
    /** Campo convertido de COBOL: FILLER_2638 */
    @@Column(name = "filler2638")
    private String filler2638;
    /** Campo convertido de COBOL: FILLER_2639 */
    @@Column(name = "filler2639")
    private String filler2639;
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

    public String getFiller2638() {
        return this.filler2638;
    }
    
    public void setFiller2638(String filler2638) {
        this.filler2638 = filler2638;
    }

    public String getFiller2639() {
        return this.filler2639;
    }
    
    public void setFiller2639(String filler2639) {
        this.filler2639 = filler2639;
    }

    public Integer getR1TotalRecsRead() {
        return this.r1TotalRecsRead;
    }
    
    public void setR1TotalRecsRead(Integer r1TotalRecsRead) {
        this.r1TotalRecsRead = r1TotalRecsRead;
    }

}