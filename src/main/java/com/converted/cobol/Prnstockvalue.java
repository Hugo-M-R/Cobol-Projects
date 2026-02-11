package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: PrnStockValue
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-11
 */
@@Entity
@@Table(name = "prnstockvalue")
public class Prnstockvalue {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: PrnGadgetName */
    @@Column(name = "prngadgetname")
    private String prngadgetname;
    /** Campo convertido de COBOL: FILLER_2646 */
    @@Column(name = "filler2646")
    private String filler2646;
    /** Campo convertido de COBOL: PrnValue */
    @@Column(name = "prnvalue")
    private Integer prnvalue;

    // ========== Construtor ==========

    public Prnstockvalue() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public String getPrngadgetname() {
        return this.prngadgetname;
    }
    
    public void setPrngadgetname(String prngadgetname) {
        this.prngadgetname = prngadgetname;
    }

    public String getFiller2646() {
        return this.filler2646;
    }
    
    public void setFiller2646(String filler2646) {
        this.filler2646 = filler2646;
    }

    public Integer getPrnvalue() {
        return this.prnvalue;
    }
    
    public void setPrnvalue(Integer prnvalue) {
        this.prnvalue = prnvalue;
    }

}