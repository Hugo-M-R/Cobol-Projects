package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: CLIENTS-PER-STATE
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-11
 */
@@Entity
@@Table(name = "clients_per_state")
public class ClientsPerState {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: FILLER_2723 */
    @@Column(name = "filler2723")
    private String filler2723;
    /** Campo convertido de COBOL: VIRGINIA-CLIENTS */
    @@Column(name = "virginia_clients")
    private Integer virginiaClients;
    /** Campo convertido de COBOL: FILLER_2724 */
    @@Column(name = "filler2724")
    private String filler2724;

    // ========== Construtor ==========

    public ClientsPerState() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public String getFiller2723() {
        return this.filler2723;
    }
    
    public void setFiller2723(String filler2723) {
        this.filler2723 = filler2723;
    }

    public Integer getVirginiaClients() {
        return this.virginiaClients;
    }
    
    public void setVirginiaClients(Integer virginiaClients) {
        this.virginiaClients = virginiaClients;
    }

    public String getFiller2724() {
        return this.filler2724;
    }
    
    public void setFiller2724(String filler2724) {
        this.filler2724 = filler2724;
    }

}