package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: WS-1DN-HOLD
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-11
 */
@@Entity
@@Table(name = "ws1dn_hold")
public class Ws1dnHold {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: FILLER_1816 */
    @@Column(name = "filler1816")
    private Integer filler1816;
    /** Campo convertido de COBOL: FILLER_1817 */
    @@Column(name = "filler1817")
    private Integer filler1817;
    /** Campo convertido de COBOL: FILLER_1818 */
    @@Column(name = "filler1818")
    private Integer filler1818;
    /** Campo convertido de COBOL: FILLER_1819 */
    @@Column(name = "filler1819")
    private Integer filler1819;
    /** Campo convertido de COBOL: FILLER_1820 */
    @@Column(name = "filler1820")
    private Integer filler1820;

    // ========== Construtor ==========

    public Ws1dnHold() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public Integer getFiller1816() {
        return this.filler1816;
    }
    
    public void setFiller1816(Integer filler1816) {
        this.filler1816 = filler1816;
    }

    public Integer getFiller1817() {
        return this.filler1817;
    }
    
    public void setFiller1817(Integer filler1817) {
        this.filler1817 = filler1817;
    }

    public Integer getFiller1818() {
        return this.filler1818;
    }
    
    public void setFiller1818(Integer filler1818) {
        this.filler1818 = filler1818;
    }

    public Integer getFiller1819() {
        return this.filler1819;
    }
    
    public void setFiller1819(Integer filler1819) {
        this.filler1819 = filler1819;
    }

    public Integer getFiller1820() {
        return this.filler1820;
    }
    
    public void setFiller1820(Integer filler1820) {
        this.filler1820 = filler1820;
    }

}