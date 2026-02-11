package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: R1-Footer2
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-11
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
    /** Campo convertido de COBOL: FILLER_2640 */
    @@Column(name = "filler2640")
    private String filler2640;
    /** Campo convertido de COBOL: FILLER_2641 */
    @@Column(name = "filler2641")
    private String filler2641;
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

    public String getFiller2640() {
        return this.filler2640;
    }
    
    public void setFiller2640(String filler2640) {
        this.filler2640 = filler2640;
    }

    public String getFiller2641() {
        return this.filler2641;
    }
    
    public void setFiller2641(String filler2641) {
        this.filler2641 = filler2641;
    }

    public Integer getR1TotalValidRecords() {
        return this.r1TotalValidRecords;
    }
    
    public void setR1TotalValidRecords(Integer r1TotalValidRecords) {
        this.r1TotalValidRecords = r1TotalValidRecords;
    }

}