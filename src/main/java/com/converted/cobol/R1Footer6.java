package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: R1-Footer6
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-11
 */
@@Entity
@@Table(name = "r1_footer6")
public class R1Footer6 {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: FILLER_2158 */
    @@Column(name = "filler2158")
    private String filler2158;
    /** Campo convertido de COBOL: FILLER_2159 */
    @@Column(name = "filler2159")
    private String filler2159;
    /** Campo convertido de COBOL: R1-Total-Gross-Total */
    @@Column(name = "r1_total_gross_total")
    private Integer r1TotalGrossTotal;

    // ========== Construtor ==========

    public R1Footer6() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public String getFiller2158() {
        return this.filler2158;
    }
    
    public void setFiller2158(String filler2158) {
        this.filler2158 = filler2158;
    }

    public String getFiller2159() {
        return this.filler2159;
    }
    
    public void setFiller2159(String filler2159) {
        this.filler2159 = filler2159;
    }

    public Integer getR1TotalGrossTotal() {
        return this.r1TotalGrossTotal;
    }
    
    public void setR1TotalGrossTotal(Integer r1TotalGrossTotal) {
        this.r1TotalGrossTotal = r1TotalGrossTotal;
    }

}