package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: WS-2DN-HOLD
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-11
 */
@@Entity
@@Table(name = "ws2dn_hold")
public class Ws2dnHold {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: FILLER_1836 */
    @@Column(name = "filler1836")
    private String filler1836;
    /** Campo convertido de COBOL: FILLER_1837 */
    @@Column(name = "filler1837")
    private String filler1837;
    /** Campo convertido de COBOL: FILLER_1838 */
    @@Column(name = "filler1838")
    private String filler1838;
    /** Campo convertido de COBOL: FILLER_1839 */
    @@Column(name = "filler1839")
    private String filler1839;
    /** Campo convertido de COBOL: FILLER_1840 */
    @@Column(name = "filler1840")
    private String filler1840;

    // ========== Construtor ==========

    public Ws2dnHold() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public String getFiller1836() {
        return this.filler1836;
    }
    
    public void setFiller1836(String filler1836) {
        this.filler1836 = filler1836;
    }

    public String getFiller1837() {
        return this.filler1837;
    }
    
    public void setFiller1837(String filler1837) {
        this.filler1837 = filler1837;
    }

    public String getFiller1838() {
        return this.filler1838;
    }
    
    public void setFiller1838(String filler1838) {
        this.filler1838 = filler1838;
    }

    public String getFiller1839() {
        return this.filler1839;
    }
    
    public void setFiller1839(String filler1839) {
        this.filler1839 = filler1839;
    }

    public String getFiller1840() {
        return this.filler1840;
    }
    
    public void setFiller1840(String filler1840) {
        this.filler1840 = filler1840;
    }

}