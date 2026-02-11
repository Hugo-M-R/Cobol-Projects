package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: CURRENT-DATE-AND-TIME
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-11
 */
@@Entity
@@Table(name = "current_date_and_time")
public class CurrentDateAndTime {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: CDT-Year */
    @@Column(name = "cdt_year")
    private Integer cdtYear;
    /** Campo convertido de COBOL: CDT-Month */
    @@Column(name = "cdt_month")
    private Integer cdtMonth;
    /** Campo convertido de COBOL: CDT-Day */
    @@Column(name = "cdt_day")
    private Integer cdtDay;
    /** Campo convertido de COBOL: CDT-Hour */
    @@Column(name = "cdt_hour")
    private Integer cdtHour;
    /** Campo convertido de COBOL: CDT-Minutes */
    @@Column(name = "cdt_minutes")
    private Integer cdtMinutes;
    /** Campo convertido de COBOL: CDT-Seconds */
    @@Column(name = "cdt_seconds")
    private Integer cdtSeconds;
    /** Campo convertido de COBOL: CDT-Hundredths-Of-Secs */
    @@Column(name = "cdt_hundredths_of_secs")
    private Integer cdtHundredthsOfSecs;
    /** Campo convertido de COBOL: CDT-GMT-Diff-Hours */
    @@Column(name = "cdt_gmt_diff_hours")
    private String cdtGmtDiffHours;
    /** Campo convertido de COBOL: CDT-GMT-Diff-Minutes */
    @@Column(name = "cdt_gmt_diff_minutes")
    private Integer cdtGmtDiffMinutes;

    // ========== Construtor ==========

    public CurrentDateAndTime() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public Integer getCdtYear() {
        return this.cdtYear;
    }
    
    public void setCdtYear(Integer cdtYear) {
        this.cdtYear = cdtYear;
    }

    public Integer getCdtMonth() {
        return this.cdtMonth;
    }
    
    public void setCdtMonth(Integer cdtMonth) {
        this.cdtMonth = cdtMonth;
    }

    public Integer getCdtDay() {
        return this.cdtDay;
    }
    
    public void setCdtDay(Integer cdtDay) {
        this.cdtDay = cdtDay;
    }

    public Integer getCdtHour() {
        return this.cdtHour;
    }
    
    public void setCdtHour(Integer cdtHour) {
        this.cdtHour = cdtHour;
    }

    public Integer getCdtMinutes() {
        return this.cdtMinutes;
    }
    
    public void setCdtMinutes(Integer cdtMinutes) {
        this.cdtMinutes = cdtMinutes;
    }

    public Integer getCdtSeconds() {
        return this.cdtSeconds;
    }
    
    public void setCdtSeconds(Integer cdtSeconds) {
        this.cdtSeconds = cdtSeconds;
    }

    public Integer getCdtHundredthsOfSecs() {
        return this.cdtHundredthsOfSecs;
    }
    
    public void setCdtHundredthsOfSecs(Integer cdtHundredthsOfSecs) {
        this.cdtHundredthsOfSecs = cdtHundredthsOfSecs;
    }

    public String getCdtGmtDiffHours() {
        return this.cdtGmtDiffHours;
    }
    
    public void setCdtGmtDiffHours(String cdtGmtDiffHours) {
        this.cdtGmtDiffHours = cdtGmtDiffHours;
    }

    public Integer getCdtGmtDiffMinutes() {
        return this.cdtGmtDiffMinutes;
    }
    
    public void setCdtGmtDiffMinutes(Integer cdtGmtDiffMinutes) {
        this.cdtGmtDiffMinutes = cdtGmtDiffMinutes;
    }

}