package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: R1-Detail-Line1
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-11
 */
@@Entity
@@Table(name = "r1_detail_line1")
public class R1DetailLine1 {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: R1-State */
    @@Column(name = "r1_state")
    private String r1State;
    /** Campo convertido de COBOL: FILLER_2228 */
    @@Column(name = "filler2228")
    private String filler2228;
    /** Campo convertido de COBOL: R1-Name-Combined */
    @@Column(name = "r1_name_combined")
    private String r1NameCombined;
    /** Campo convertido de COBOL: FILLER_2229 */
    @@Column(name = "filler2229")
    private String filler2229;
    /** Campo convertido de COBOL: R1-Year-Term-Start */
    @@Column(name = "r1_year_term_start")
    private String r1YearTermStart;
    /** Campo convertido de COBOL: FILLER_2230 */
    @@Column(name = "filler2230")
    private String filler2230;
    /** Campo convertido de COBOL: R1-Year-Term-End */
    @@Column(name = "r1_year_term_end")
    private String r1YearTermEnd;
    /** Campo convertido de COBOL: FILLER_2231 */
    @@Column(name = "filler2231")
    private String filler2231;
    /** Campo convertido de COBOL: R1-Salary */
    @@Column(name = "r1_salary")
    private Integer r1Salary;
    /** Campo convertido de COBOL: FILLER_2232 */
    @@Column(name = "filler2232")
    private String filler2232;
    /** Campo convertido de COBOL: R1-Net-Worth */
    @@Column(name = "r1_net_worth")
    private Integer r1NetWorth;
    /** Campo convertido de COBOL: FILLER_2233 */
    @@Column(name = "filler2233")
    private String filler2233;
    /** Campo convertido de COBOL: R1-Salary-Accum */
    @@Column(name = "r1_salary_accum")
    private Integer r1SalaryAccum;
    /** Campo convertido de COBOL: FILLER_2234 */
    @@Column(name = "filler2234")
    private String filler2234;

    // ========== Construtor ==========

    public R1DetailLine1() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public String getR1State() {
        return this.r1State;
    }
    
    public void setR1State(String r1State) {
        this.r1State = r1State;
    }

    public String getFiller2228() {
        return this.filler2228;
    }
    
    public void setFiller2228(String filler2228) {
        this.filler2228 = filler2228;
    }

    public String getR1NameCombined() {
        return this.r1NameCombined;
    }
    
    public void setR1NameCombined(String r1NameCombined) {
        this.r1NameCombined = r1NameCombined;
    }

    public String getFiller2229() {
        return this.filler2229;
    }
    
    public void setFiller2229(String filler2229) {
        this.filler2229 = filler2229;
    }

    public String getR1YearTermStart() {
        return this.r1YearTermStart;
    }
    
    public void setR1YearTermStart(String r1YearTermStart) {
        this.r1YearTermStart = r1YearTermStart;
    }

    public String getFiller2230() {
        return this.filler2230;
    }
    
    public void setFiller2230(String filler2230) {
        this.filler2230 = filler2230;
    }

    public String getR1YearTermEnd() {
        return this.r1YearTermEnd;
    }
    
    public void setR1YearTermEnd(String r1YearTermEnd) {
        this.r1YearTermEnd = r1YearTermEnd;
    }

    public String getFiller2231() {
        return this.filler2231;
    }
    
    public void setFiller2231(String filler2231) {
        this.filler2231 = filler2231;
    }

    public Integer getR1Salary() {
        return this.r1Salary;
    }
    
    public void setR1Salary(Integer r1Salary) {
        this.r1Salary = r1Salary;
    }

    public String getFiller2232() {
        return this.filler2232;
    }
    
    public void setFiller2232(String filler2232) {
        this.filler2232 = filler2232;
    }

    public Integer getR1NetWorth() {
        return this.r1NetWorth;
    }
    
    public void setR1NetWorth(Integer r1NetWorth) {
        this.r1NetWorth = r1NetWorth;
    }

    public String getFiller2233() {
        return this.filler2233;
    }
    
    public void setFiller2233(String filler2233) {
        this.filler2233 = filler2233;
    }

    public Integer getR1SalaryAccum() {
        return this.r1SalaryAccum;
    }
    
    public void setR1SalaryAccum(Integer r1SalaryAccum) {
        this.r1SalaryAccum = r1SalaryAccum;
    }

    public String getFiller2234() {
        return this.filler2234;
    }
    
    public void setFiller2234(String filler2234) {
        this.filler2234 = filler2234;
    }

}