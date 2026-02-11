package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: R1-Footer4
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-11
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
    /** Campo convertido de COBOL: FILLER_2644 */
    @@Column(name = "filler2644")
    private String filler2644;
    /** Campo convertido de COBOL: FILLER_2645 */
    @@Column(name = "filler2645")
    private String filler2645;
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

    public String getFiller2644() {
        return this.filler2644;
    }
    
    public void setFiller2644(String filler2644) {
        this.filler2644 = filler2644;
    }

    public String getFiller2645() {
        return this.filler2645;
    }
    
    public void setFiller2645(String filler2645) {
        this.filler2645 = filler2645;
    }

    public Integer getR1TotalValueProposals() {
        return this.r1TotalValueProposals;
    }
    
    public void setR1TotalValueProposals(Integer r1TotalValueProposals) {
        this.r1TotalValueProposals = r1TotalValueProposals;
    }

}