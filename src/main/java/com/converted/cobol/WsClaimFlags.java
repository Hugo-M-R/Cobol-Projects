package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: WS-Claim-Flags
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-20
 */
@@Entity
@@Table(name = "ws_claim_flags")
public class WsClaimFlags {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: WS-Valid-Claim-Flag */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    private String wsValidClaimFlag;

    // ========== Construtor ==========

    public WsClaimFlags() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public String getWsValidClaimFlag() {
        return this.wsValidClaimFlag;
    }
    
    public void setWsValidClaimFlag(String wsValidClaimFlag) {
        this.wsValidClaimFlag = wsValidClaimFlag;
    }

}