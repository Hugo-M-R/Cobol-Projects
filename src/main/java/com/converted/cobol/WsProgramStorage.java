package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: WS-Program-Storage
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-20
 */
@@Entity
@@Table(name = "ws_program_storage")
public class WsProgramStorage {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: WS-Total-Salary */
    @@Column(name = "ws_total_salary")
    private BigDecimal wsTotalSalary;
    /** Campo convertido de COBOL: WS-Total-Net-Worth */
    @@Column(name = "ws_total_net_worth")
    private BigDecimal wsTotalNetWorth;
    /** Campo convertido de COBOL: WS-High-Salary */
    @@Column(name = "ws_high_salary")
    private BigDecimal wsHighSalary;
    /** Campo convertido de COBOL: WS-High-Salary-Name */
    @@Column(name = "ws_high_salary_name")
    private String wsHighSalaryName;
    /** Campo convertido de COBOL: WS-Low-Salary */
    @@Column(name = "ws_low_salary")
    private BigDecimal wsLowSalary;
    /** Campo convertido de COBOL: WS-Low-Salary-Name */
    @@Column(name = "ws_low_salary_name")
    private String wsLowSalaryName;

    // ========== Construtor ==========

    public WsProgramStorage() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public BigDecimal getWsTotalSalary() {
        return this.wsTotalSalary;
    }
    
    public void setWsTotalSalary(BigDecimal wsTotalSalary) {
        this.wsTotalSalary = wsTotalSalary;
    }

    public BigDecimal getWsTotalNetWorth() {
        return this.wsTotalNetWorth;
    }
    
    public void setWsTotalNetWorth(BigDecimal wsTotalNetWorth) {
        this.wsTotalNetWorth = wsTotalNetWorth;
    }

    public BigDecimal getWsHighSalary() {
        return this.wsHighSalary;
    }
    
    public void setWsHighSalary(BigDecimal wsHighSalary) {
        this.wsHighSalary = wsHighSalary;
    }

    public String getWsHighSalaryName() {
        return this.wsHighSalaryName;
    }
    
    public void setWsHighSalaryName(String wsHighSalaryName) {
        this.wsHighSalaryName = wsHighSalaryName;
    }

    public BigDecimal getWsLowSalary() {
        return this.wsLowSalary;
    }
    
    public void setWsLowSalary(BigDecimal wsLowSalary) {
        this.wsLowSalary = wsLowSalary;
    }

    public String getWsLowSalaryName() {
        return this.wsLowSalaryName;
    }
    
    public void setWsLowSalaryName(String wsLowSalaryName) {
        this.wsLowSalaryName = wsLowSalaryName;
    }

}