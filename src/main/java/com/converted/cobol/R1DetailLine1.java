package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: R1-Detail-Line1
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-20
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
    /** Campo convertido de COBOL: FILLER_4986 */
    @@Column(name = "filler4986")
    private String filler4986;
    /** Campo convertido de COBOL: R1-Name-Combined */
    @@Column(name = "r1_name_combined")
    private String r1NameCombined;
    /** Campo convertido de COBOL: FILLER_4987 */
    @@Column(name = "filler4987")
    private String filler4987;
    /** Campo convertido de COBOL: R1-Year-Term-Start */
    @@Column(name = "r1_year_term_start")
    private String r1YearTermStart;
    /** Campo convertido de COBOL: FILLER_4988 */
    @@Column(name = "filler4988")
    private String filler4988;
    /** Campo convertido de COBOL: R1-Year-Term-End */
    @@Column(name = "r1_year_term_end")
    private String r1YearTermEnd;
    /** Campo convertido de COBOL: FILLER_4989 */
    @@Column(name = "filler4989")
    private String filler4989;
    /** Campo convertido de COBOL: R1-Salary */
    @@Column(name = "r1_salary")
    private Integer r1Salary;
    /** Campo convertido de COBOL: FILLER_4990 */
    @@Column(name = "filler4990")
    private String filler4990;
    /** Campo convertido de COBOL: R1-Net-Worth */
    @@Column(name = "r1_net_worth")
    private Integer r1NetWorth;
    /** Campo convertido de COBOL: FILLER_4991 */
    @@Column(name = "filler4991")
    private String filler4991;
    /** Campo convertido de COBOL: R1-Salary-Accum */
    @@Column(name = "r1_salary_accum")
    private Integer r1SalaryAccum;
    /** Campo convertido de COBOL: FILLER_4992 */
    @@Column(name = "filler4992")
    private String filler4992;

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

    public String getFiller4986() {
        return this.filler4986;
    }
    
    public void setFiller4986(String filler4986) {
        this.filler4986 = filler4986;
    }

    public String getR1NameCombined() {
        return this.r1NameCombined;
    }
    
    public void setR1NameCombined(String r1NameCombined) {
        this.r1NameCombined = r1NameCombined;
    }

    public String getFiller4987() {
        return this.filler4987;
    }
    
    public void setFiller4987(String filler4987) {
        this.filler4987 = filler4987;
    }

    public String getR1YearTermStart() {
        return this.r1YearTermStart;
    }
    
    public void setR1YearTermStart(String r1YearTermStart) {
        this.r1YearTermStart = r1YearTermStart;
    }

    public String getFiller4988() {
        return this.filler4988;
    }
    
    public void setFiller4988(String filler4988) {
        this.filler4988 = filler4988;
    }

    public String getR1YearTermEnd() {
        return this.r1YearTermEnd;
    }
    
    public void setR1YearTermEnd(String r1YearTermEnd) {
        this.r1YearTermEnd = r1YearTermEnd;
    }

    public String getFiller4989() {
        return this.filler4989;
    }
    
    public void setFiller4989(String filler4989) {
        this.filler4989 = filler4989;
    }

    public Integer getR1Salary() {
        return this.r1Salary;
    }
    
    public void setR1Salary(Integer r1Salary) {
        this.r1Salary = r1Salary;
    }

    public String getFiller4990() {
        return this.filler4990;
    }
    
    public void setFiller4990(String filler4990) {
        this.filler4990 = filler4990;
    }

    public Integer getR1NetWorth() {
        return this.r1NetWorth;
    }
    
    public void setR1NetWorth(Integer r1NetWorth) {
        this.r1NetWorth = r1NetWorth;
    }

    public String getFiller4991() {
        return this.filler4991;
    }
    
    public void setFiller4991(String filler4991) {
        this.filler4991 = filler4991;
    }

    public Integer getR1SalaryAccum() {
        return this.r1SalaryAccum;
    }
    
    public void setR1SalaryAccum(Integer r1SalaryAccum) {
        this.r1SalaryAccum = r1SalaryAccum;
    }

    public String getFiller4992() {
        return this.filler4992;
    }
    
    public void setFiller4992(String filler4992) {
        this.filler4992 = filler4992;
    }

}