package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: R1-Footer6
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-20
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
    /** Campo convertido de COBOL: FILLER_4916 */
    @@Column(name = "filler4916")
    private String filler4916;
    /** Campo convertido de COBOL: FILLER_4917 */
    @@Column(name = "filler4917")
    private String filler4917;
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

    public String getFiller4916() {
        return this.filler4916;
    }
    
    public void setFiller4916(String filler4916) {
        this.filler4916 = filler4916;
    }

    public String getFiller4917() {
        return this.filler4917;
    }
    
    public void setFiller4917(String filler4917) {
        this.filler4917 = filler4917;
    }

    public Integer getR1TotalGrossTotal() {
        return this.r1TotalGrossTotal;
    }
    
    public void setR1TotalGrossTotal(Integer r1TotalGrossTotal) {
        this.r1TotalGrossTotal = r1TotalGrossTotal;
    }

}