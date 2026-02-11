package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: R1-Detail-Line3
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-11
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
    /** Campo convertido de COBOL: FILLER_2180 */
    @@Column(name = "filler2180")
    private String filler2180;
    /** Campo convertido de COBOL: FILLER_2181 */
    @@Column(name = "filler2181")
    private String filler2181;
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

    public String getFiller2180() {
        return this.filler2180;
    }
    
    public void setFiller2180(String filler2180) {
        this.filler2180 = filler2180;
    }

    public String getFiller2181() {
        return this.filler2181;
    }
    
    public void setFiller2181(String filler2181) {
        this.filler2181 = filler2181;
    }

    public Integer getR1StdtAvgQpa() {
        return this.r1StdtAvgQpa;
    }
    
    public void setR1StdtAvgQpa(Integer r1StdtAvgQpa) {
        this.r1StdtAvgQpa = r1StdtAvgQpa;
    }

}