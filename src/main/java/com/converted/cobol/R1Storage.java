package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: R1-Storage
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-11
 */
@@Entity
@@Table(name = "r1_storage")
public class R1Storage {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: R1-Max-Lines */
    @@Column(name = "r1_max_lines")
    private String r1MaxLines;
    /** Campo convertido de COBOL: R1-Line-Count */
    @@Column(name = "r1_line_count")
    private String r1LineCount;
    /** Campo convertido de COBOL: R1-Line-Advance */
    @@Column(name = "r1_line_advance")
    private String r1LineAdvance;
    /** Campo convertido de COBOL: R1-Page-Count */
    @@Column(name = "r1_page_count")
    private String r1PageCount;
    /** Campo convertido de COBOL: R1-Lines-Written */
    @@Column(name = "r1_lines_written")
    private String r1LinesWritten;
    /** Campo convertido de COBOL: R1-Print-Line */
    @@Column(name = "r1_print_line")
    private String r1PrintLine;

    // ========== Construtor ==========

    public R1Storage() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public String getR1MaxLines() {
        return this.r1MaxLines;
    }
    
    public void setR1MaxLines(String r1MaxLines) {
        this.r1MaxLines = r1MaxLines;
    }

    public String getR1LineCount() {
        return this.r1LineCount;
    }
    
    public void setR1LineCount(String r1LineCount) {
        this.r1LineCount = r1LineCount;
    }

    public String getR1LineAdvance() {
        return this.r1LineAdvance;
    }
    
    public void setR1LineAdvance(String r1LineAdvance) {
        this.r1LineAdvance = r1LineAdvance;
    }

    public String getR1PageCount() {
        return this.r1PageCount;
    }
    
    public void setR1PageCount(String r1PageCount) {
        this.r1PageCount = r1PageCount;
    }

    public String getR1LinesWritten() {
        return this.r1LinesWritten;
    }
    
    public void setR1LinesWritten(String r1LinesWritten) {
        this.r1LinesWritten = r1LinesWritten;
    }

    public String getR1PrintLine() {
        return this.r1PrintLine;
    }
    
    public void setR1PrintLine(String r1PrintLine) {
        this.r1PrintLine = r1PrintLine;
    }

}