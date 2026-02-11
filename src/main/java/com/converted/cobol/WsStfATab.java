package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: WS-STF-A-TAB
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-11
 */
@@Entity
@@Table(name = "ws_stf_a_tab")
public class WsStfATab {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: WS-STF-A */
    @@Column(name = "ws_stf_a")
    private Integer wsStfA;

    // ========== Construtor ==========

    public WsStfATab() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public Integer getWsStfA() {
        return this.wsStfA;
    }
    
    public void setWsStfA(Integer wsStfA) {
        this.wsStfA = wsStfA;
    }

}