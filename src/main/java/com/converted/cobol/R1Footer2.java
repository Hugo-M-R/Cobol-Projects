package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: R1-Footer2
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-20
 */
@@Entity
@@Table(name = "r1_footer2")
public class R1Footer2 {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: FILLER_5398 */
    @@Column(name = "filler5398")
    private String filler5398;
    /** Campo convertido de COBOL: FILLER_5399 */
    @@Column(name = "filler5399")
    private String filler5399;
    /** Campo convertido de COBOL: R1-Total-Valid-Records */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer r1TotalValidRecords;

    // ========== Construtor ==========

    public R1Footer2() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public String getFiller5398() {
        return this.filler5398;
    }
    
    public void setFiller5398(String filler5398) {
        this.filler5398 = filler5398;
    }

    public String getFiller5399() {
        return this.filler5399;
    }
    
    public void setFiller5399(String filler5399) {
        this.filler5399 = filler5399;
    }

    public Integer getR1TotalValidRecords() {
        return this.r1TotalValidRecords;
    }
    
    public void setR1TotalValidRecords(Integer r1TotalValidRecords) {
        this.r1TotalValidRecords = r1TotalValidRecords;
    }

}