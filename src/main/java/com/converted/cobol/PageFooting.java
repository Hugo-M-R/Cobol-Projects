package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: PageFooting
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-20
 */
@@Entity
@@Table(name = "pagefooting")
public class Pagefooting {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: FILLER_5509 */
    @@Column(name = "filler5509")
    private String filler5509;
    /** Campo convertido de COBOL: FILLER_5510 */
    @@Column(name = "filler5510")
    private String filler5510;
    /** Campo convertido de COBOL: PrnPageNum */
    @@Column(name = "prnpagenum")
    private Integer prnpagenum;

    // ========== Construtor ==========

    public Pagefooting() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public String getFiller5509() {
        return this.filler5509;
    }
    
    public void setFiller5509(String filler5509) {
        this.filler5509 = filler5509;
    }

    public String getFiller5510() {
        return this.filler5510;
    }
    
    public void setFiller5510(String filler5510) {
        this.filler5510 = filler5510;
    }

    public Integer getPrnpagenum() {
        return this.prnpagenum;
    }
    
    public void setPrnpagenum(Integer prnpagenum) {
        this.prnpagenum = prnpagenum;
    }

}