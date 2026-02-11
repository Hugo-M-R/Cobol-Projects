package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: WS-Claim-Counters
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-11
 */
@@Entity
@@Table(name = "ws_claim_counters")
public class WsClaimCounters {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: WS-Claim-Deductible-Amt */
    @@Column(name = "ws_claim_deductible_amt")
    private BigDecimal wsClaimDeductibleAmt;
    /** Campo convertido de COBOL: WS-Claim-CoPay-Amt */
    @@Column(name = "ws_claim_copay_amt")
    private BigDecimal wsClaimCopayAmt;
    /** Campo convertido de COBOL: WS-Claim-Paid-Amt */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    private BigDecimal wsClaimPaidAmt;
    /** Campo convertido de COBOL: WS-Claim-Valid-Claims */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    private String wsClaimValidClaims;
    /** Campo convertido de COBOL: WS-Claim-InValid-Claims */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    private String wsClaimInvalidClaims;

    // ========== Construtor ==========

    public WsClaimCounters() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public BigDecimal getWsClaimDeductibleAmt() {
        return this.wsClaimDeductibleAmt;
    }
    
    public void setWsClaimDeductibleAmt(BigDecimal wsClaimDeductibleAmt) {
        this.wsClaimDeductibleAmt = wsClaimDeductibleAmt;
    }

    public BigDecimal getWsClaimCopayAmt() {
        return this.wsClaimCopayAmt;
    }
    
    public void setWsClaimCopayAmt(BigDecimal wsClaimCopayAmt) {
        this.wsClaimCopayAmt = wsClaimCopayAmt;
    }

    public BigDecimal getWsClaimPaidAmt() {
        return this.wsClaimPaidAmt;
    }
    
    public void setWsClaimPaidAmt(BigDecimal wsClaimPaidAmt) {
        this.wsClaimPaidAmt = wsClaimPaidAmt;
    }

    public String getWsClaimValidClaims() {
        return this.wsClaimValidClaims;
    }
    
    public void setWsClaimValidClaims(String wsClaimValidClaims) {
        this.wsClaimValidClaims = wsClaimValidClaims;
    }

    public String getWsClaimInvalidClaims() {
        return this.wsClaimInvalidClaims;
    }
    
    public void setWsClaimInvalidClaims(String wsClaimInvalidClaims) {
        this.wsClaimInvalidClaims = wsClaimInvalidClaims;
    }

}