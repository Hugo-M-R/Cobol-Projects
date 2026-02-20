package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: ErrorMessage
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-20
 */
@@Entity
@@Table(name = "errormessage")
public class Errormessage {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: PrnGadgetId */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer prngadgetid;
    /** Campo convertido de COBOL: FILLER_5430 */
    @@Column(name = "filler5430")
    private String filler5430;
    /** Campo convertido de COBOL: FILLER_5431 */
    @@Column(name = "filler5431")
    private String filler5431;

    // ========== Construtor ==========

    public Errormessage() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public Integer getPrngadgetid() {
        return this.prngadgetid;
    }
    
    public void setPrngadgetid(Integer prngadgetid) {
        this.prngadgetid = prngadgetid;
    }

    public String getFiller5430() {
        return this.filler5430;
    }
    
    public void setFiller5430(String filler5430) {
        this.filler5430 = filler5430;
    }

    public String getFiller5431() {
        return this.filler5431;
    }
    
    public void setFiller5431(String filler5431) {
        this.filler5431 = filler5431;
    }

}