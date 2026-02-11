package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: OVERLIMIT-STATUS
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-11
 */
@@Entity
@@Table(name = "overlimit_status")
public class OverlimitStatus {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: OLS-STATUS */
    @@Column(name = "ols_status")
    private String olsStatus;
    /** Campo convertido de COBOL: OLS-ACCTNUM */
    @@Column(name = "ols_acctnum")
    private String olsAcctnum;
    /** Campo convertido de COBOL: FILLER_2725 */
    @@Column(name = "filler2725")
    private String filler2725;

    // ========== Construtor ==========

    public OverlimitStatus() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public String getOlsStatus() {
        return this.olsStatus;
    }
    
    public void setOlsStatus(String olsStatus) {
        this.olsStatus = olsStatus;
    }

    public String getOlsAcctnum() {
        return this.olsAcctnum;
    }
    
    public void setOlsAcctnum(String olsAcctnum) {
        this.olsAcctnum = olsAcctnum;
    }

    public String getFiller2725() {
        return this.filler2725;
    }
    
    public void setFiller2725(String filler2725) {
        this.filler2725 = filler2725;
    }

}