package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: R1-CB-Line1
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-20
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
    /** Campo convertido de COBOL: FILLER_4993 */
    @@Column(name = "filler4993")
    private String filler4993;
    /** Campo convertido de COBOL: FILLER_4994 */
    @@Column(name = "filler4994")
    private String filler4994;
    /** Campo convertido de COBOL: R1-CB-State */
    @@Column(name = "r1_cb_state")
    private String r1CbState;
    /** Campo convertido de COBOL: FILLER_4995 */
    @@Column(name = "filler4995")
    private String filler4995;
    /** Campo convertido de COBOL: FILLER_4996 */
    @@Column(name = "filler4996")
    private String filler4996;
    /** Campo convertido de COBOL: FILLER_4997 */
    @@Column(name = "filler4997")
    private String filler4997;
    /** Campo convertido de COBOL: R1-CB-Total-Salary */
    @@Column(name = "r1_cb_total_salary")
    private Integer r1CbTotalSalary;
    /** Campo convertido de COBOL: FILLER_4998 */
    @@Column(name = "filler4998")
    private String filler4998;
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

    public String getFiller4993() {
        return this.filler4993;
    }
    
    public void setFiller4993(String filler4993) {
        this.filler4993 = filler4993;
    }

    public String getFiller4994() {
        return this.filler4994;
    }
    
    public void setFiller4994(String filler4994) {
        this.filler4994 = filler4994;
    }

    public String getR1CbState() {
        return this.r1CbState;
    }
    
    public void setR1CbState(String r1CbState) {
        this.r1CbState = r1CbState;
    }

    public String getFiller4995() {
        return this.filler4995;
    }
    
    public void setFiller4995(String filler4995) {
        this.filler4995 = filler4995;
    }

    public String getFiller4996() {
        return this.filler4996;
    }
    
    public void setFiller4996(String filler4996) {
        this.filler4996 = filler4996;
    }

    public String getFiller4997() {
        return this.filler4997;
    }
    
    public void setFiller4997(String filler4997) {
        this.filler4997 = filler4997;
    }

    public Integer getR1CbTotalSalary() {
        return this.r1CbTotalSalary;
    }
    
    public void setR1CbTotalSalary(Integer r1CbTotalSalary) {
        this.r1CbTotalSalary = r1CbTotalSalary;
    }

    public String getFiller4998() {
        return this.filler4998;
    }
    
    public void setFiller4998(String filler4998) {
        this.filler4998 = filler4998;
    }

    public Integer getR1CbTotalNetWorth() {
        return this.r1CbTotalNetWorth;
    }
    
    public void setR1CbTotalNetWorth(Integer r1CbTotalNetWorth) {
        this.r1CbTotalNetWorth = r1CbTotalNetWorth;
    }

}