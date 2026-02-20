package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: DetailLine
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-20
 */
@@Entity
@@Table(name = "detailline")
public class Detailline {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: PrnStateName */
    @@Column(name = "prnstatename")
    private String prnstatename;
    /** Campo convertido de COBOL: PrnBranchId */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    private String prnbranchid;
    /** Campo convertido de COBOL: PrnSalespersonId */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    private String prnsalespersonid;
    /** Campo convertido de COBOL: PrnSalespersonTotal */
    @@Column(name = "prnsalespersontotal")
    private Integer prnsalespersontotal;

    // ========== Construtor ==========

    public Detailline() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public String getPrnstatename() {
        return this.prnstatename;
    }
    
    public void setPrnstatename(String prnstatename) {
        this.prnstatename = prnstatename;
    }

    public String getPrnbranchid() {
        return this.prnbranchid;
    }
    
    public void setPrnbranchid(String prnbranchid) {
        this.prnbranchid = prnbranchid;
    }

    public String getPrnsalespersonid() {
        return this.prnsalespersonid;
    }
    
    public void setPrnsalespersonid(String prnsalespersonid) {
        this.prnsalespersonid = prnsalespersonid;
    }

    public Integer getPrnsalespersontotal() {
        return this.prnsalespersontotal;
    }
    
    public void setPrnsalespersontotal(Integer prnsalespersontotal) {
        this.prnsalespersontotal = prnsalespersontotal;
    }

}