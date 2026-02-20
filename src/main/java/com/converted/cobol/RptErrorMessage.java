package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: RPT-Error-Message
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-20
 */
@@Entity
@@Table(name = "rpt_error_message")
public class RptErrorMessage {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: FILLER_5409 */
    @@Column(name = "filler5409")
    private String filler5409;
    /** Campo convertido de COBOL: RPT-ERR-Shop-Id */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    private String rptErrShopId;
    /** Campo convertido de COBOL: FILLER_5410 */
    @@Column(name = "filler5410")
    private String filler5410;
    /** Campo convertido de COBOL: RPT-ERR-Rec-Count */
    @@Column(name = "rpt_err_rec_count")
    private Integer rptErrRecCount;
    /** Campo convertido de COBOL: FILLER_5411 */
    @@Column(name = "filler5411")
    private String filler5411;
    /** Campo convertido de COBOL: RPT-ERR-Actual-Count */
    @@Column(name = "rpt_err_actual_count")
    private Integer rptErrActualCount;

    // ========== Construtor ==========

    public RptErrorMessage() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public String getFiller5409() {
        return this.filler5409;
    }
    
    public void setFiller5409(String filler5409) {
        this.filler5409 = filler5409;
    }

    public String getRptErrShopId() {
        return this.rptErrShopId;
    }
    
    public void setRptErrShopId(String rptErrShopId) {
        this.rptErrShopId = rptErrShopId;
    }

    public String getFiller5410() {
        return this.filler5410;
    }
    
    public void setFiller5410(String filler5410) {
        this.filler5410 = filler5410;
    }

    public Integer getRptErrRecCount() {
        return this.rptErrRecCount;
    }
    
    public void setRptErrRecCount(Integer rptErrRecCount) {
        this.rptErrRecCount = rptErrRecCount;
    }

    public String getFiller5411() {
        return this.filler5411;
    }
    
    public void setFiller5411(String filler5411) {
        this.filler5411 = filler5411;
    }

    public Integer getRptErrActualCount() {
        return this.rptErrActualCount;
    }
    
    public void setRptErrActualCount(Integer rptErrActualCount) {
        this.rptErrActualCount = rptErrActualCount;
    }

}