package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: RPT-Shop-Sales-Total
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-11
 */
@@Entity
@@Table(name = "rpt_shop_sales_total")
public class RptShopSalesTotal {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: FILLER_2650 */
    @@Column(name = "filler2650")
    private String filler2650;
    /** Campo convertido de COBOL: RPT-Shop-Id */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    private String rptShopId;
    /** Campo convertido de COBOL: RPT-Shop-Total */
    @@Column(name = "rpt_shop_total")
    private Integer rptShopTotal;

    // ========== Construtor ==========

    public RptShopSalesTotal() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public String getFiller2650() {
        return this.filler2650;
    }
    
    public void setFiller2650(String filler2650) {
        this.filler2650 = filler2650;
    }

    public String getRptShopId() {
        return this.rptShopId;
    }
    
    public void setRptShopId(String rptShopId) {
        this.rptShopId = rptShopId;
    }

    public Integer getRptShopTotal() {
        return this.rptShopTotal;
    }
    
    public void setRptShopTotal(Integer rptShopTotal) {
        this.rptShopTotal = rptShopTotal;
    }

}