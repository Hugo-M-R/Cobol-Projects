package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: R1-Footer5
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-20
 */
@@Entity
@@Table(name = "r1_footer5")
public class R1Footer5 {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: FILLER_4914 */
    @@Column(name = "filler4914")
    private String filler4914;
    /** Campo convertido de COBOL: FILLER_4915 */
    @@Column(name = "filler4915")
    private String filler4915;
    /** Campo convertido de COBOL: R1-Out-Patient-Cnt */
    @@Column(name = "r1_out_patient_cnt")
    private Integer r1OutPatientCnt;

    // ========== Construtor ==========

    public R1Footer5() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public String getFiller4914() {
        return this.filler4914;
    }
    
    public void setFiller4914(String filler4914) {
        this.filler4914 = filler4914;
    }

    public String getFiller4915() {
        return this.filler4915;
    }
    
    public void setFiller4915(String filler4915) {
        this.filler4915 = filler4915;
    }

    public Integer getR1OutPatientCnt() {
        return this.r1OutPatientCnt;
    }
    
    public void setR1OutPatientCnt(Integer r1OutPatientCnt) {
        this.r1OutPatientCnt = r1OutPatientCnt;
    }

}