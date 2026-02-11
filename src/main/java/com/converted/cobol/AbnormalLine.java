package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: Abnormal-Line
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-11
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
    /** Campo convertido de COBOL: FILLER_2757 */
    @@Column(name = "filler2757")
    private String filler2757;
    /** Campo convertido de COBOL: Abn-Paragraph */
    @@Column(name = "abn_paragraph")
    private String abnParagraph;
    /** Campo convertido de COBOL: FILLER_2758 */
    @@Column(name = "filler2758")
    private String filler2758;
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

    public String getFiller2757() {
        return this.filler2757;
    }
    
    public void setFiller2757(String filler2757) {
        this.filler2757 = filler2757;
    }

    public String getAbnParagraph() {
        return this.abnParagraph;
    }
    
    public void setAbnParagraph(String abnParagraph) {
        this.abnParagraph = abnParagraph;
    }

    public String getFiller2758() {
        return this.filler2758;
    }
    
    public void setFiller2758(String filler2758) {
        this.filler2758 = filler2758;
    }

    public String getAbnCode() {
        return this.abnCode;
    }
    
    public void setAbnCode(String abnCode) {
        this.abnCode = abnCode;
    }

}