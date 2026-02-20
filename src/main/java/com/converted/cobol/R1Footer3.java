package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: R1-Footer3
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-20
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
    /** Campo convertido de COBOL: FILLER_5400 */
    @@Column(name = "filler5400")
    private String filler5400;
    /** Campo convertido de COBOL: FILLER_5401 */
    @@Column(name = "filler5401")
    private String filler5401;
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

    public String getFiller5400() {
        return this.filler5400;
    }
    
    public void setFiller5400(String filler5400) {
        this.filler5400 = filler5400;
    }

    public String getFiller5401() {
        return this.filler5401;
    }
    
    public void setFiller5401(String filler5401) {
        this.filler5401 = filler5401;
    }

    public Integer getR1TotalInvalidRecords() {
        return this.r1TotalInvalidRecords;
    }
    
    public void setR1TotalInvalidRecords(Integer r1TotalInvalidRecords) {
        this.r1TotalInvalidRecords = r1TotalInvalidRecords;
    }

}