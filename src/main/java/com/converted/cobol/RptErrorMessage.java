package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: RPT-Error-Message
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-11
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
    /** Campo convertido de COBOL: FILLER_2651 */
    @@Column(name = "filler2651")
    private String filler2651;
    /** Campo convertido de COBOL: RPT-ERR-Shop-Id */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    private String rptErrShopId;
    /** Campo convertido de COBOL: FILLER_2652 */
    @@Column(name = "filler2652")
    private String filler2652;
    /** Campo convertido de COBOL: RPT-ERR-Rec-Count */
    @@Column(name = "rpt_err_rec_count")
    private Integer rptErrRecCount;
    /** Campo convertido de COBOL: FILLER_2653 */
    @@Column(name = "filler2653")
    private String filler2653;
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

    public String getFiller2651() {
        return this.filler2651;
    }
    
    public void setFiller2651(String filler2651) {
        this.filler2651 = filler2651;
    }

    public String getRptErrShopId() {
        return this.rptErrShopId;
    }
    
    public void setRptErrShopId(String rptErrShopId) {
        this.rptErrShopId = rptErrShopId;
    }

    public String getFiller2652() {
        return this.filler2652;
    }
    
    public void setFiller2652(String filler2652) {
        this.filler2652 = filler2652;
    }

    public Integer getRptErrRecCount() {
        return this.rptErrRecCount;
    }
    
    public void setRptErrRecCount(Integer rptErrRecCount) {
        this.rptErrRecCount = rptErrRecCount;
    }

    public String getFiller2653() {
        return this.filler2653;
    }
    
    public void setFiller2653(String filler2653) {
        this.filler2653 = filler2653;
    }

    public Integer getRptErrActualCount() {
        return this.rptErrActualCount;
    }
    
    public void setRptErrActualCount(Integer rptErrActualCount) {
        this.rptErrActualCount = rptErrActualCount;
    }

}