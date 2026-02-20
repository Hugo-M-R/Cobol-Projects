package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: Abnormal-Line
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-20
 */
@@Entity
@@Table(name = "abnormal_line")
public class AbnormalLine {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: FILLER_5515 */
    @@Column(name = "filler5515")
    private String filler5515;
    /** Campo convertido de COBOL: Abn-Paragraph */
    @@Column(name = "abn_paragraph")
    private String abnParagraph;
    /** Campo convertido de COBOL: FILLER_5516 */
    @@Column(name = "filler5516")
    private String filler5516;
    /** Campo convertido de COBOL: Abn-Code */
    @@Column(name = "abn_code")
    private String abnCode;

    // ========== Construtor ==========

    public AbnormalLine() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public String getFiller5515() {
        return this.filler5515;
    }
    
    public void setFiller5515(String filler5515) {
        this.filler5515 = filler5515;
    }

    public String getAbnParagraph() {
        return this.abnParagraph;
    }
    
    public void setAbnParagraph(String abnParagraph) {
        this.abnParagraph = abnParagraph;
    }

    public String getFiller5516() {
        return this.filler5516;
    }
    
    public void setFiller5516(String filler5516) {
        this.filler5516 = filler5516;
    }

    public String getAbnCode() {
        return this.abnCode;
    }
    
    public void setAbnCode(String abnCode) {
        this.abnCode = abnCode;
    }

}