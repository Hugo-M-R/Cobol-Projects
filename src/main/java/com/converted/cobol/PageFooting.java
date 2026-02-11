package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: PageFooting
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-11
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
    /** Campo convertido de COBOL: FILLER_2751 */
    @@Column(name = "filler2751")
    private String filler2751;
    /** Campo convertido de COBOL: FILLER_2752 */
    @@Column(name = "filler2752")
    private String filler2752;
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

    public String getFiller2751() {
        return this.filler2751;
    }
    
    public void setFiller2751(String filler2751) {
        this.filler2751 = filler2751;
    }

    public String getFiller2752() {
        return this.filler2752;
    }
    
    public void setFiller2752(String filler2752) {
        this.filler2752 = filler2752;
    }

    public Integer getPrnpagenum() {
        return this.prnpagenum;
    }
    
    public void setPrnpagenum(Integer prnpagenum) {
        this.prnpagenum = prnpagenum;
    }

}