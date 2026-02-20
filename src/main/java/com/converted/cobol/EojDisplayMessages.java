package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: EOJ-Display-Messages
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-20
 */
@@Entity
@@Table(name = "eoj_display_messages")
public class EojDisplayMessages {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: EOJ-End-Message */
    @@Column(name = "eoj_end_message")
    private String eojEndMessage;
    /** Campo convertido de COBOL: EOJ-Print-Message */
    @@Column(name = "eoj_print_message")
    private String eojPrintMessage;
    /** Campo convertido de COBOL: EOJ-Print-Number */
    @@Column(name = "eoj_print_number")
    private Integer eojPrintNumber;
    /** Campo convertido de COBOL: EOJ-Print-Money */
    @@Column(name = "eoj_print_money")
    private Integer eojPrintMoney;

    // ========== Construtor ==========

    public EojDisplayMessages() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public String getEojEndMessage() {
        return this.eojEndMessage;
    }
    
    public void setEojEndMessage(String eojEndMessage) {
        this.eojEndMessage = eojEndMessage;
    }

    public String getEojPrintMessage() {
        return this.eojPrintMessage;
    }
    
    public void setEojPrintMessage(String eojPrintMessage) {
        this.eojPrintMessage = eojPrintMessage;
    }

    public Integer getEojPrintNumber() {
        return this.eojPrintNumber;
    }
    
    public void setEojPrintNumber(Integer eojPrintNumber) {
        this.eojPrintNumber = eojPrintNumber;
    }

    public Integer getEojPrintMoney() {
        return this.eojPrintMoney;
    }
    
    public void setEojPrintMoney(Integer eojPrintMoney) {
        this.eojPrintMoney = eojPrintMoney;
    }

}