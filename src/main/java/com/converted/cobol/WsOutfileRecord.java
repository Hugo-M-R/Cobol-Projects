package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: WS-OutFile-Record
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-20
 */
@@Entity
@@Table(name = "ws_outfile_record")
public class WsOutfileRecord {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: WS-OutFile-Patient-Num */
    @@Column(name = "ws_outfile_patient_num")
    private Integer wsOutfilePatientNum;
    /** Campo convertido de COBOL: FILLER_4815 */
    @@Column(name = "filler4815")
    private String filler4815;
    /** Campo convertido de COBOL: WS-OutFile-Patient-NAME */
    @@Column(name = "ws_outfile_patient_name")
    private String wsOutfilePatientName;
    /** Campo convertido de COBOL: WS-OutFile-Patient-Phone */
    @@Column(name = "ws_outfile_patient_phone")
    private String wsOutfilePatientPhone;
    /** Campo convertido de COBOL: FILLER_4816 */
    @@Column(name = "filler4816")
    private String filler4816;
    /** Campo convertido de COBOL: WS-OutFile-Patient-Type */
    @@Column(name = "ws_outfile_patient_type")
    private String wsOutfilePatientType;
    /** Campo convertido de COBOL: WS-OutFile-Patient-Bed-Id */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer wsOutfilePatientBedId;
    /** Campo convertido de COBOL: FILLER_4817 */
    @@Column(name = "filler4817")
    private String filler4817;
    /** Campo convertido de COBOL: WS-OutFile-Curr-Date */
    @@Column(name = "ws_outfile_curr_date")
    private String wsOutfileCurrDate;
    /** Campo convertido de COBOL: FILLER_4818 */
    @@Column(name = "filler4818")
    private String filler4818;
    /** Campo convertido de COBOL: WS-OutFile-Patient-Amt-PDay */
    @@Column(name = "ws_outfile_patient_amt_pday")
    private Integer wsOutfilePatientAmtPday;
    /** Campo convertido de COBOL: FILLER_4819 */
    @@Column(name = "filler4819")
    private String filler4819;
    /** Campo convertido de COBOL: WS-OutFile-Ins-Cov-Percent */
    @@Column(name = "ws_outfile_ins_cov_percent")
    private Integer wsOutfileInsCovPercent;
    /** Campo convertido de COBOL: FILLER_4820 */
    @@Column(name = "filler4820")
    private String filler4820;
    /** Campo convertido de COBOL: WS-OutFile-Patient-Ins-Type */
    @@Column(name = "ws_outfile_patient_ins_type")
    private String wsOutfilePatientInsType;
    /** Campo convertido de COBOL: WS-OutFile-Patient-Stay-LTH */
    @@Column(name = "ws_outfile_patient_stay_lth")
    private Integer wsOutfilePatientStayLth;
    /** Campo convertido de COBOL: FILLER_4821 */
    @@Column(name = "filler4821")
    private String filler4821;

    // ========== Construtor ==========

    public WsOutfileRecord() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public Integer getWsOutfilePatientNum() {
        return this.wsOutfilePatientNum;
    }
    
    public void setWsOutfilePatientNum(Integer wsOutfilePatientNum) {
        this.wsOutfilePatientNum = wsOutfilePatientNum;
    }

    public String getFiller4815() {
        return this.filler4815;
    }
    
    public void setFiller4815(String filler4815) {
        this.filler4815 = filler4815;
    }

    public String getWsOutfilePatientName() {
        return this.wsOutfilePatientName;
    }
    
    public void setWsOutfilePatientName(String wsOutfilePatientName) {
        this.wsOutfilePatientName = wsOutfilePatientName;
    }

    public String getWsOutfilePatientPhone() {
        return this.wsOutfilePatientPhone;
    }
    
    public void setWsOutfilePatientPhone(String wsOutfilePatientPhone) {
        this.wsOutfilePatientPhone = wsOutfilePatientPhone;
    }

    public String getFiller4816() {
        return this.filler4816;
    }
    
    public void setFiller4816(String filler4816) {
        this.filler4816 = filler4816;
    }

    public String getWsOutfilePatientType() {
        return this.wsOutfilePatientType;
    }
    
    public void setWsOutfilePatientType(String wsOutfilePatientType) {
        this.wsOutfilePatientType = wsOutfilePatientType;
    }

    public Integer getWsOutfilePatientBedId() {
        return this.wsOutfilePatientBedId;
    }
    
    public void setWsOutfilePatientBedId(Integer wsOutfilePatientBedId) {
        this.wsOutfilePatientBedId = wsOutfilePatientBedId;
    }

    public String getFiller4817() {
        return this.filler4817;
    }
    
    public void setFiller4817(String filler4817) {
        this.filler4817 = filler4817;
    }

    public String getWsOutfileCurrDate() {
        return this.wsOutfileCurrDate;
    }
    
    public void setWsOutfileCurrDate(String wsOutfileCurrDate) {
        this.wsOutfileCurrDate = wsOutfileCurrDate;
    }

    public String getFiller4818() {
        return this.filler4818;
    }
    
    public void setFiller4818(String filler4818) {
        this.filler4818 = filler4818;
    }

    public Integer getWsOutfilePatientAmtPday() {
        return this.wsOutfilePatientAmtPday;
    }
    
    public void setWsOutfilePatientAmtPday(Integer wsOutfilePatientAmtPday) {
        this.wsOutfilePatientAmtPday = wsOutfilePatientAmtPday;
    }

    public String getFiller4819() {
        return this.filler4819;
    }
    
    public void setFiller4819(String filler4819) {
        this.filler4819 = filler4819;
    }

    public Integer getWsOutfileInsCovPercent() {
        return this.wsOutfileInsCovPercent;
    }
    
    public void setWsOutfileInsCovPercent(Integer wsOutfileInsCovPercent) {
        this.wsOutfileInsCovPercent = wsOutfileInsCovPercent;
    }

    public String getFiller4820() {
        return this.filler4820;
    }
    
    public void setFiller4820(String filler4820) {
        this.filler4820 = filler4820;
    }

    public String getWsOutfilePatientInsType() {
        return this.wsOutfilePatientInsType;
    }
    
    public void setWsOutfilePatientInsType(String wsOutfilePatientInsType) {
        this.wsOutfilePatientInsType = wsOutfilePatientInsType;
    }

    public Integer getWsOutfilePatientStayLth() {
        return this.wsOutfilePatientStayLth;
    }
    
    public void setWsOutfilePatientStayLth(Integer wsOutfilePatientStayLth) {
        this.wsOutfilePatientStayLth = wsOutfilePatientStayLth;
    }

    public String getFiller4821() {
        return this.filler4821;
    }
    
    public void setFiller4821(String filler4821) {
        this.filler4821 = filler4821;
    }

}