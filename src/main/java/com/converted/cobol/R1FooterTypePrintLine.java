package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: R1-Footer-Type-Print-Line
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-20
 */
@@Entity
@@Table(name = "r1_footer_type_print_line")
public class R1FooterTypePrintLine {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: FILLER_5008 */
    @@Column(name = "filler5008")
    private String filler5008;
    /** Campo convertido de COBOL: R1-Footer-Print-Number */
    @@Column(name = "r1_footer_print_number")
    private Integer r1FooterPrintNumber;

    // ========== Construtor ==========

    public R1FooterTypePrintLine() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public String getFiller5008() {
        return this.filler5008;
    }
    
    public void setFiller5008(String filler5008) {
        this.filler5008 = filler5008;
    }

    public Integer getR1FooterPrintNumber() {
        return this.r1FooterPrintNumber;
    }
    
    public void setR1FooterPrintNumber(Integer r1FooterPrintNumber) {
        this.r1FooterPrintNumber = r1FooterPrintNumber;
    }

}