package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: WS-OutFile-Record
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-11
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
    /** Campo convertido de COBOL: FILLER_2057 */
    @@Column(name = "filler2057")
    private String filler2057;
    /** Campo convertido de COBOL: WS-OutFile-Patient-NAME */
    @@Column(name = "ws_outfile_patient_name")
    private String wsOutfilePatientName;
    /** Campo convertido de COBOL: WS-OutFile-Patient-Phone */
    @@Column(name = "ws_outfile_patient_phone")
    private String wsOutfilePatientPhone;
    /** Campo convertido de COBOL: FILLER_2058 */
    @@Column(name = "filler2058")
    private String filler2058;
    /** Campo convertido de COBOL: WS-OutFile-Patient-Type */
    @@Column(name = "ws_outfile_patient_type")
    private String wsOutfilePatientType;
    /** Campo convertido de COBOL: WS-OutFile-Patient-Bed-Id */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer wsOutfilePatientBedId;
    /** Campo convertido de COBOL: FILLER_2059 */
    @@Column(name = "filler2059")
    private String filler2059;
    /** Campo convertido de COBOL: WS-OutFile-Curr-Date */
    @@Column(name = "ws_outfile_curr_date")
    private String wsOutfileCurrDate;
    /** Campo convertido de COBOL: FILLER_2060 */
    @@Column(name = "filler2060")
    private String filler2060;
    /** Campo convertido de COBOL: WS-OutFile-Patient-Amt-PDay */
    @@Column(name = "ws_outfile_patient_amt_pday")
    private Integer wsOutfilePatientAmtPday;
    /** Campo convertido de COBOL: FILLER_2061 */
    @@Column(name = "filler2061")
    private String filler2061;
    /** Campo convertido de COBOL: WS-OutFile-Ins-Cov-Percent */
    @@Column(name = "ws_outfile_ins_cov_percent")
    private Integer wsOutfileInsCovPercent;
    /** Campo convertido de COBOL: FILLER_2062 */
    @@Column(name = "filler2062")
    private String filler2062;
    /** Campo convertido de COBOL: WS-OutFile-Patient-Ins-Type */
    @@Column(name = "ws_outfile_patient_ins_type")
    private String wsOutfilePatientInsType;
    /** Campo convertido de COBOL: WS-OutFile-Patient-Stay-LTH */
    @@Column(name = "ws_outfile_patient_stay_lth")
    private Integer wsOutfilePatientStayLth;
    /** Campo convertido de COBOL: FILLER_2063 */
    @@Column(name = "filler2063")
    private String filler2063;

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

    public String getFiller2057() {
        return this.filler2057;
    }
    
    public void setFiller2057(String filler2057) {
        this.filler2057 = filler2057;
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

    public String getFiller2058() {
        return this.filler2058;
    }
    
    public void setFiller2058(String filler2058) {
        this.filler2058 = filler2058;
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

    public String getFiller2059() {
        return this.filler2059;
    }
    
    public void setFiller2059(String filler2059) {
        this.filler2059 = filler2059;
    }

    public String getWsOutfileCurrDate() {
        return this.wsOutfileCurrDate;
    }
    
    public void setWsOutfileCurrDate(String wsOutfileCurrDate) {
        this.wsOutfileCurrDate = wsOutfileCurrDate;
    }

    public String getFiller2060() {
        return this.filler2060;
    }
    
    public void setFiller2060(String filler2060) {
        this.filler2060 = filler2060;
    }

    public Integer getWsOutfilePatientAmtPday() {
        return this.wsOutfilePatientAmtPday;
    }
    
    public void setWsOutfilePatientAmtPday(Integer wsOutfilePatientAmtPday) {
        this.wsOutfilePatientAmtPday = wsOutfilePatientAmtPday;
    }

    public String getFiller2061() {
        return this.filler2061;
    }
    
    public void setFiller2061(String filler2061) {
        this.filler2061 = filler2061;
    }

    public Integer getWsOutfileInsCovPercent() {
        return this.wsOutfileInsCovPercent;
    }
    
    public void setWsOutfileInsCovPercent(Integer wsOutfileInsCovPercent) {
        this.wsOutfileInsCovPercent = wsOutfileInsCovPercent;
    }

    public String getFiller2062() {
        return this.filler2062;
    }
    
    public void setFiller2062(String filler2062) {
        this.filler2062 = filler2062;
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

    public String getFiller2063() {
        return this.filler2063;
    }
    
    public void setFiller2063(String filler2063) {
        this.filler2063 = filler2063;
    }

}