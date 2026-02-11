package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: CountySurnameLine
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-11
 */
@@Entity
@@Table(name = "countysurnameline")
public class Countysurnameline {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: PrnCountyName */
    @@Column(name = "prncountyname")
    private String prncountyname;
    /** Campo convertido de COBOL: FILLER_2669 */
    @@Column(name = "filler2669")
    private String filler2669;
    /** Campo convertido de COBOL: PrnSurname */
    @@Column(name = "prnsurname")
    private String prnsurname;
    /** Campo convertido de COBOL: PrnCount */
    @@Column(name = "prncount")
    private Integer prncount;

    // ========== Construtor ==========

    public Countysurnameline() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public String getPrncountyname() {
        return this.prncountyname;
    }
    
    public void setPrncountyname(String prncountyname) {
        this.prncountyname = prncountyname;
    }

    public String getFiller2669() {
        return this.filler2669;
    }
    
    public void setFiller2669(String filler2669) {
        this.filler2669 = filler2669;
    }

    public String getPrnsurname() {
        return this.prnsurname;
    }
    
    public void setPrnsurname(String prnsurname) {
        this.prnsurname = prnsurname;
    }

    public Integer getPrncount() {
        return this.prncount;
    }
    
    public void setPrncount(Integer prncount) {
        this.prncount = prncount;
    }

}