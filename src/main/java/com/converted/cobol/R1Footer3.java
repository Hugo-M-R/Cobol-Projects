package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: R1-Footer3
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-11
 */
@@Entity
@@Table(name = "r1_footer3")
public class R1Footer3 {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: FILLER_2642 */
    @@Column(name = "filler2642")
    private String filler2642;
    /** Campo convertido de COBOL: FILLER_2643 */
    @@Column(name = "filler2643")
    private String filler2643;
    /** Campo convertido de COBOL: R1-Total-Invalid-Records */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer r1TotalInvalidRecords;

    // ========== Construtor ==========

    public R1Footer3() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public String getFiller2642() {
        return this.filler2642;
    }
    
    public void setFiller2642(String filler2642) {
        this.filler2642 = filler2642;
    }

    public String getFiller2643() {
        return this.filler2643;
    }
    
    public void setFiller2643(String filler2643) {
        this.filler2643 = filler2643;
    }

    public Integer getR1TotalInvalidRecords() {
        return this.r1TotalInvalidRecords;
    }
    
    public void setR1TotalInvalidRecords(Integer r1TotalInvalidRecords) {
        this.r1TotalInvalidRecords = r1TotalInvalidRecords;
    }

}