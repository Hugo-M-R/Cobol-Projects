package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: CALLING-FLDS
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-11
 */
@@Entity
@@Table(name = "calling_flds")
public class CallingFlds {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: CF-K */
    @@Column(name = "cf_k")
    private String cfK;
    /** Campo convertido de COBOL: CF-L */
    @@Column(name = "cf_l")
    private String cfL;
    /** Campo convertido de COBOL: CF-M */
    @@Column(name = "cf_m")
    private String cfM;
    /** Campo convertido de COBOL: G-PROG */
    @@Column(name = "g_prog")
    private String gProg;

    // ========== Construtor ==========

    public CallingFlds() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public String getCfK() {
        return this.cfK;
    }
    
    public void setCfK(String cfK) {
        this.cfK = cfK;
    }

    public String getCfL() {
        return this.cfL;
    }
    
    public void setCfL(String cfL) {
        this.cfL = cfL;
    }

    public String getCfM() {
        return this.cfM;
    }
    
    public void setCfM(String cfM) {
        this.cfM = cfM;
    }

    public String getGProg() {
        return this.gProg;
    }
    
    public void setGProg(String gProg) {
        this.gProg = gProg;
    }

}