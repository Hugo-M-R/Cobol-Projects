package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: ErrorMessage
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-11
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
    /** Campo convertido de COBOL: FILLER_2672 */
    @@Column(name = "filler2672")
    private String filler2672;
    /** Campo convertido de COBOL: FILLER_2673 */
    @@Column(name = "filler2673")
    private String filler2673;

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

    public String getFiller2672() {
        return this.filler2672;
    }
    
    public void setFiller2672(String filler2672) {
        this.filler2672 = filler2672;
    }

    public String getFiller2673() {
        return this.filler2673;
    }
    
    public void setFiller2673(String filler2673) {
        this.filler2673 = filler2673;
    }

}