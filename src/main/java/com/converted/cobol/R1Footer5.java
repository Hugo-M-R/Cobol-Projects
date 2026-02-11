package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: R1-Footer5
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-11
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
    /** Campo convertido de COBOL: FILLER_2156 */
    @@Column(name = "filler2156")
    private String filler2156;
    /** Campo convertido de COBOL: FILLER_2157 */
    @@Column(name = "filler2157")
    private String filler2157;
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

    public String getFiller2156() {
        return this.filler2156;
    }
    
    public void setFiller2156(String filler2156) {
        this.filler2156 = filler2156;
    }

    public String getFiller2157() {
        return this.filler2157;
    }
    
    public void setFiller2157(String filler2157) {
        this.filler2157 = filler2157;
    }

    public Integer getR1OutPatientCnt() {
        return this.r1OutPatientCnt;
    }
    
    public void setR1OutPatientCnt(Integer r1OutPatientCnt) {
        this.r1OutPatientCnt = r1OutPatientCnt;
    }

}