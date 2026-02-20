package com.converted.cobol.mainframe.zos.normal;

import java.math.BigDecimal;

/**
 * Classe convertida do programa COBOL: BDS0802
 * 
 * Arquivo original: BDS0802.cbl
 * 
 * ⚠️ Conversão via regras - revisar manualmente
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-20
 */
public class Bds0802 {

    // ========== Campos ==========

    /** Origem COBOL: WS-FILE-STATUS */
    private Object wsFileStatus;
    /** Origem COBOL: RPT-Shop-Sales-Total */
    private Object rptShopSalesTotal;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(21) */
    private String filler4029;
    /** Origem COBOL: RPT-Shop-Id
    PIC: X(5) */
    private String rptShopId;
    /** Origem COBOL: RPT-Shop-Total
    PIC: $$$$,$$9 */
    private String rptShopTotal;
    /** Origem COBOL: RPT-Error-Message */
    private Object rptErrorMessage;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(15) */
    private String filler4030;
    /** Origem COBOL: RPT-ERR-Shop-Id
    PIC: X(5) */
    private String rptErrShopId;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(10) */
    private String filler4031;
    /** Origem COBOL: RPT-ERR-Rec-Count
    PIC: 9(5) */
    private int rptErrRecCount;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(10) */
    private String filler4032;
    /** Origem COBOL: RPT-ERR-Actual-Count
    PIC: 9(5) */
    private int rptErrActualCount;
    /** Origem COBOL: WS-Shop-Total
    PIC: 9(5)V99 */
    private BigDecimal wsShopTotal;
    /** Origem COBOL: WS-Actual-Count
    PIC: 9(5) */
    private int wsActualCount;

    // ========== Construtor ==========

    public Bds0802() {
        // Inicialização padrão
        this.filler4029 = "Total";
        this.filler4030 = "Error";
    }

    // ========== Métodos ==========

    /**
     * Origem COBOL: END-READ
     */
    public void endRead() {
        // Parágrafo vazio
    }

    /**
     * Ponto de entrada do programa
     */
    public static void main(String[] args) {
        new Bds0802().endRead();
    }

    // ========== Getters e Setters ==========

    public Object getWsFileStatus() {
        return this.wsFileStatus;
    }
    
    public void setWsFileStatus(Object wsFileStatus) {
        this.wsFileStatus = wsFileStatus;
    }

    public Object getRptShopSalesTotal() {
        return this.rptShopSalesTotal;
    }
    
    public void setRptShopSalesTotal(Object rptShopSalesTotal) {
        this.rptShopSalesTotal = rptShopSalesTotal;
    }

    public String getFiller4029() {
        return this.filler4029;
    }
    
    public void setFiller4029(String filler4029) {
        this.filler4029 = filler4029;
    }

    public String getRptShopId() {
        return this.rptShopId;
    }
    
    public void setRptShopId(String rptShopId) {
        this.rptShopId = rptShopId;
    }

    public String getRptShopTotal() {
        return this.rptShopTotal;
    }
    
    public void setRptShopTotal(String rptShopTotal) {
        this.rptShopTotal = rptShopTotal;
    }

    public Object getRptErrorMessage() {
        return this.rptErrorMessage;
    }
    
    public void setRptErrorMessage(Object rptErrorMessage) {
        this.rptErrorMessage = rptErrorMessage;
    }

    public String getFiller4030() {
        return this.filler4030;
    }
    
    public void setFiller4030(String filler4030) {
        this.filler4030 = filler4030;
    }

    public String getRptErrShopId() {
        return this.rptErrShopId;
    }
    
    public void setRptErrShopId(String rptErrShopId) {
        this.rptErrShopId = rptErrShopId;
    }

    public String getFiller4031() {
        return this.filler4031;
    }
    
    public void setFiller4031(String filler4031) {
        this.filler4031 = filler4031;
    }

    public int getRptErrRecCount() {
        return this.rptErrRecCount;
    }
    
    public void setRptErrRecCount(int rptErrRecCount) {
        this.rptErrRecCount = rptErrRecCount;
    }

    public String getFiller4032() {
        return this.filler4032;
    }
    
    public void setFiller4032(String filler4032) {
        this.filler4032 = filler4032;
    }

    public int getRptErrActualCount() {
        return this.rptErrActualCount;
    }
    
    public void setRptErrActualCount(int rptErrActualCount) {
        this.rptErrActualCount = rptErrActualCount;
    }

    public BigDecimal getWsShopTotal() {
        return this.wsShopTotal;
    }
    
    public void setWsShopTotal(BigDecimal wsShopTotal) {
        this.wsShopTotal = wsShopTotal;
    }

    public int getWsActualCount() {
        return this.wsActualCount;
    }
    
    public void setWsActualCount(int wsActualCount) {
        this.wsActualCount = wsActualCount;
    }

}