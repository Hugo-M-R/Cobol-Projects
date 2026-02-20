package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: R1-Footer4
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-20
 */
@@Entity
@@Table(name = "r1_footer4")
public class R1Footer4 {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: FILLER_5402 */
    @@Column(name = "filler5402")
    private String filler5402;
    /** Campo convertido de COBOL: FILLER_5403 */
    @@Column(name = "filler5403")
    private String filler5403;
    /** Campo convertido de COBOL: R1-Total-Value-Proposals */
    @@Column(name = "r1_total_value_proposals")
    private Integer r1TotalValueProposals;

    // ========== Construtor ==========

    public R1Footer4() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public String getFiller5402() {
        return this.filler5402;
    }
    
    public void setFiller5402(String filler5402) {
        this.filler5402 = filler5402;
    }

    public String getFiller5403() {
        return this.filler5403;
    }
    
    public void setFiller5403(String filler5403) {
        this.filler5403 = filler5403;
    }

    public Integer getR1TotalValueProposals() {
        return this.r1TotalValueProposals;
    }
    
    public void setR1TotalValueProposals(Integer r1TotalValueProposals) {
        this.r1TotalValueProposals = r1TotalValueProposals;
    }

}