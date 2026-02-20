package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: CLIENTS-PER-STATE
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-20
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
    /** Campo convertido de COBOL: FILLER_5481 */
    @@Column(name = "filler5481")
    private String filler5481;
    /** Campo convertido de COBOL: VIRGINIA-CLIENTS */
    @@Column(name = "virginia_clients")
    private Integer virginiaClients;
    /** Campo convertido de COBOL: FILLER_5482 */
    @@Column(name = "filler5482")
    private String filler5482;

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

    public String getFiller5481() {
        return this.filler5481;
    }
    
    public void setFiller5481(String filler5481) {
        this.filler5481 = filler5481;
    }

    public Integer getVirginiaClients() {
        return this.virginiaClients;
    }
    
    public void setVirginiaClients(Integer virginiaClients) {
        this.virginiaClients = virginiaClients;
    }

    public String getFiller5482() {
        return this.filler5482;
    }
    
    public void setFiller5482(String filler5482) {
        this.filler5482 = filler5482;
    }

}