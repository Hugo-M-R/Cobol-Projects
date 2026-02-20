package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: WS-Counters
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-20
 */
@@Entity
@@Table(name = "ws_counters")
public class WsCounters {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: WS-RFPIN-Record-Cnt */
    @@Column(name = "ws_rfpin_record_cnt")
    private Integer wsRfpinRecordCnt;
    /** Campo convertido de COBOL: WS-Proposal-Record-Cnt */
    @@Column(name = "ws_proposal_record_cnt")
    private Integer wsProposalRecordCnt;
    /** Campo convertido de COBOL: WS-BadRFP-Record-Cnt */
    @@Column(name = "ws_badrfp_record_cnt")
    private Integer wsBadrfpRecordCnt;

    // ========== Construtor ==========

    public WsCounters() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public Integer getWsRfpinRecordCnt() {
        return this.wsRfpinRecordCnt;
    }
    
    public void setWsRfpinRecordCnt(Integer wsRfpinRecordCnt) {
        this.wsRfpinRecordCnt = wsRfpinRecordCnt;
    }

    public Integer getWsProposalRecordCnt() {
        return this.wsProposalRecordCnt;
    }
    
    public void setWsProposalRecordCnt(Integer wsProposalRecordCnt) {
        this.wsProposalRecordCnt = wsProposalRecordCnt;
    }

    public Integer getWsBadrfpRecordCnt() {
        return this.wsBadrfpRecordCnt;
    }
    
    public void setWsBadrfpRecordCnt(Integer wsBadrfpRecordCnt) {
        this.wsBadrfpRecordCnt = wsBadrfpRecordCnt;
    }

}