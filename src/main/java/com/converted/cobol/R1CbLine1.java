package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: R1-CB-Line1
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-11
 */
@@Entity
@@Table(name = "r1_cb_line1")
public class R1CbLine1 {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: FILLER_2235 */
    @@Column(name = "filler2235")
    private String filler2235;
    /** Campo convertido de COBOL: FILLER_2236 */
    @@Column(name = "filler2236")
    private String filler2236;
    /** Campo convertido de COBOL: R1-CB-State */
    @@Column(name = "r1_cb_state")
    private String r1CbState;
    /** Campo convertido de COBOL: FILLER_2237 */
    @@Column(name = "filler2237")
    private String filler2237;
    /** Campo convertido de COBOL: FILLER_2238 */
    @@Column(name = "filler2238")
    private String filler2238;
    /** Campo convertido de COBOL: FILLER_2239 */
    @@Column(name = "filler2239")
    private String filler2239;
    /** Campo convertido de COBOL: R1-CB-Total-Salary */
    @@Column(name = "r1_cb_total_salary")
    private Integer r1CbTotalSalary;
    /** Campo convertido de COBOL: FILLER_2240 */
    @@Column(name = "filler2240")
    private String filler2240;
    /** Campo convertido de COBOL: R1-CB-Total-Net-Worth */
    @@Column(name = "r1_cb_total_net_worth")
    private Integer r1CbTotalNetWorth;

    // ========== Construtor ==========

    public R1CbLine1() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public String getFiller2235() {
        return this.filler2235;
    }
    
    public void setFiller2235(String filler2235) {
        this.filler2235 = filler2235;
    }

    public String getFiller2236() {
        return this.filler2236;
    }
    
    public void setFiller2236(String filler2236) {
        this.filler2236 = filler2236;
    }

    public String getR1CbState() {
        return this.r1CbState;
    }
    
    public void setR1CbState(String r1CbState) {
        this.r1CbState = r1CbState;
    }

    public String getFiller2237() {
        return this.filler2237;
    }
    
    public void setFiller2237(String filler2237) {
        this.filler2237 = filler2237;
    }

    public String getFiller2238() {
        return this.filler2238;
    }
    
    public void setFiller2238(String filler2238) {
        this.filler2238 = filler2238;
    }

    public String getFiller2239() {
        return this.filler2239;
    }
    
    public void setFiller2239(String filler2239) {
        this.filler2239 = filler2239;
    }

    public Integer getR1CbTotalSalary() {
        return this.r1CbTotalSalary;
    }
    
    public void setR1CbTotalSalary(Integer r1CbTotalSalary) {
        this.r1CbTotalSalary = r1CbTotalSalary;
    }

    public String getFiller2240() {
        return this.filler2240;
    }
    
    public void setFiller2240(String filler2240) {
        this.filler2240 = filler2240;
    }

    public Integer getR1CbTotalNetWorth() {
        return this.r1CbTotalNetWorth;
    }
    
    public void setR1CbTotalNetWorth(Integer r1CbTotalNetWorth) {
        this.r1CbTotalNetWorth = r1CbTotalNetWorth;
    }

}