package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: WS-St-Crs-HOLD
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-11
 */
@@Entity
@@Table(name = "ws_st_crs_hold")
public class WsStCrsHold {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: FILLER_1821 */
    @@Column(name = "filler1821")
    private String filler1821;
    /** Campo convertido de COBOL: FILLER_1822 */
    @@Column(name = "filler1822")
    private String filler1822;
    /** Campo convertido de COBOL: FILLER_1823 */
    @@Column(name = "filler1823")
    private String filler1823;
    /** Campo convertido de COBOL: FILLER_1824 */
    @@Column(name = "filler1824")
    private String filler1824;
    /** Campo convertido de COBOL: FILLER_1825 */
    @@Column(name = "filler1825")
    private String filler1825;
    /** Campo convertido de COBOL: FILLER_1826 */
    @@Column(name = "filler1826")
    private String filler1826;
    /** Campo convertido de COBOL: FILLER_1827 */
    @@Column(name = "filler1827")
    private String filler1827;
    /** Campo convertido de COBOL: FILLER_1828 */
    @@Column(name = "filler1828")
    private String filler1828;
    /** Campo convertido de COBOL: FILLER_1829 */
    @@Column(name = "filler1829")
    private String filler1829;
    /** Campo convertido de COBOL: FILLER_1830 */
    @@Column(name = "filler1830")
    private String filler1830;

    // ========== Construtor ==========

    public WsStCrsHold() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public String getFiller1821() {
        return this.filler1821;
    }
    
    public void setFiller1821(String filler1821) {
        this.filler1821 = filler1821;
    }

    public String getFiller1822() {
        return this.filler1822;
    }
    
    public void setFiller1822(String filler1822) {
        this.filler1822 = filler1822;
    }

    public String getFiller1823() {
        return this.filler1823;
    }
    
    public void setFiller1823(String filler1823) {
        this.filler1823 = filler1823;
    }

    public String getFiller1824() {
        return this.filler1824;
    }
    
    public void setFiller1824(String filler1824) {
        this.filler1824 = filler1824;
    }

    public String getFiller1825() {
        return this.filler1825;
    }
    
    public void setFiller1825(String filler1825) {
        this.filler1825 = filler1825;
    }

    public String getFiller1826() {
        return this.filler1826;
    }
    
    public void setFiller1826(String filler1826) {
        this.filler1826 = filler1826;
    }

    public String getFiller1827() {
        return this.filler1827;
    }
    
    public void setFiller1827(String filler1827) {
        this.filler1827 = filler1827;
    }

    public String getFiller1828() {
        return this.filler1828;
    }
    
    public void setFiller1828(String filler1828) {
        this.filler1828 = filler1828;
    }

    public String getFiller1829() {
        return this.filler1829;
    }
    
    public void setFiller1829(String filler1829) {
        this.filler1829 = filler1829;
    }

    public String getFiller1830() {
        return this.filler1830;
    }
    
    public void setFiller1830(String filler1830) {
        this.filler1830 = filler1830;
    }

}