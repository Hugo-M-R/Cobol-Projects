package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: HEADER-4
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-20
 */
@@Entity
@@Table(name = "header4")
public class Header4 {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: FILLER_5500 */
    @@Column(name = "filler5500")
    private String filler5500;
    /** Campo convertido de COBOL: FILLER_5501 */
    @@Column(name = "filler5501")
    private String filler5501;
    /** Campo convertido de COBOL: FILLER_5502 */
    @@Column(name = "filler5502")
    private String filler5502;
    /** Campo convertido de COBOL: FILLER_5503 */
    @@Column(name = "filler5503")
    private String filler5503;
    /** Campo convertido de COBOL: FILLER_5504 */
    @@Column(name = "filler5504")
    private String filler5504;
    /** Campo convertido de COBOL: FILLER_5505 */
    @@Column(name = "filler5505")
    private String filler5505;
    /** Campo convertido de COBOL: FILLER_5506 */
    @@Column(name = "filler5506")
    private String filler5506;
    /** Campo convertido de COBOL: FILLER_5507 */
    @@Column(name = "filler5507")
    private String filler5507;

    // ========== Construtor ==========

    public Header4() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public String getFiller5500() {
        return this.filler5500;
    }
    
    public void setFiller5500(String filler5500) {
        this.filler5500 = filler5500;
    }

    public String getFiller5501() {
        return this.filler5501;
    }
    
    public void setFiller5501(String filler5501) {
        this.filler5501 = filler5501;
    }

    public String getFiller5502() {
        return this.filler5502;
    }
    
    public void setFiller5502(String filler5502) {
        this.filler5502 = filler5502;
    }

    public String getFiller5503() {
        return this.filler5503;
    }
    
    public void setFiller5503(String filler5503) {
        this.filler5503 = filler5503;
    }

    public String getFiller5504() {
        return this.filler5504;
    }
    
    public void setFiller5504(String filler5504) {
        this.filler5504 = filler5504;
    }

    public String getFiller5505() {
        return this.filler5505;
    }
    
    public void setFiller5505(String filler5505) {
        this.filler5505 = filler5505;
    }

    public String getFiller5506() {
        return this.filler5506;
    }
    
    public void setFiller5506(String filler5506) {
        this.filler5506 = filler5506;
    }

    public String getFiller5507() {
        return this.filler5507;
    }
    
    public void setFiller5507(String filler5507) {
        this.filler5507 = filler5507;
    }

}