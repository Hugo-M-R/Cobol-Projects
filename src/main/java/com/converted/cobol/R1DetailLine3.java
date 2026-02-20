package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: R1-Detail-Line3
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-20
 */
@@Entity
@@Table(name = "r1_detail_line3")
public class R1DetailLine3 {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: FILLER_4938 */
    @@Column(name = "filler4938")
    private String filler4938;
    /** Campo convertido de COBOL: FILLER_4939 */
    @@Column(name = "filler4939")
    private String filler4939;
    /** Campo convertido de COBOL: R1-Stdt-Avg-QPA */
    @@Column(name = "r1_stdt_avg_qpa")
    private Integer r1StdtAvgQpa;

    // ========== Construtor ==========

    public R1DetailLine3() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public String getFiller4938() {
        return this.filler4938;
    }
    
    public void setFiller4938(String filler4938) {
        this.filler4938 = filler4938;
    }

    public String getFiller4939() {
        return this.filler4939;
    }
    
    public void setFiller4939(String filler4939) {
        this.filler4939 = filler4939;
    }

    public Integer getR1StdtAvgQpa() {
        return this.r1StdtAvgQpa;
    }
    
    public void setR1StdtAvgQpa(Integer r1StdtAvgQpa) {
        this.r1StdtAvgQpa = r1StdtAvgQpa;
    }

}