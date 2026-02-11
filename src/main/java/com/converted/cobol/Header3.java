package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: HEADER-3
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-11
 */
@@Entity
@@Table(name = "header3")
public class Header3 {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: FILLER_2734 */
    @@Column(name = "filler2734")
    private String filler2734;
    /** Campo convertido de COBOL: FILLER_2735 */
    @@Column(name = "filler2735")
    private String filler2735;
    /** Campo convertido de COBOL: FILLER_2736 */
    @@Column(name = "filler2736")
    private String filler2736;
    /** Campo convertido de COBOL: FILLER_2737 */
    @@Column(name = "filler2737")
    private String filler2737;
    /** Campo convertido de COBOL: FILLER_2738 */
    @@Column(name = "filler2738")
    private String filler2738;
    /** Campo convertido de COBOL: FILLER_2739 */
    @@Column(name = "filler2739")
    private String filler2739;
    /** Campo convertido de COBOL: FILLER_2740 */
    @@Column(name = "filler2740")
    private String filler2740;
    /** Campo convertido de COBOL: FILLER_2741 */
    @@Column(name = "filler2741")
    private String filler2741;

    // ========== Construtor ==========

    public Header3() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public String getFiller2734() {
        return this.filler2734;
    }
    
    public void setFiller2734(String filler2734) {
        this.filler2734 = filler2734;
    }

    public String getFiller2735() {
        return this.filler2735;
    }
    
    public void setFiller2735(String filler2735) {
        this.filler2735 = filler2735;
    }

    public String getFiller2736() {
        return this.filler2736;
    }
    
    public void setFiller2736(String filler2736) {
        this.filler2736 = filler2736;
    }

    public String getFiller2737() {
        return this.filler2737;
    }
    
    public void setFiller2737(String filler2737) {
        this.filler2737 = filler2737;
    }

    public String getFiller2738() {
        return this.filler2738;
    }
    
    public void setFiller2738(String filler2738) {
        this.filler2738 = filler2738;
    }

    public String getFiller2739() {
        return this.filler2739;
    }
    
    public void setFiller2739(String filler2739) {
        this.filler2739 = filler2739;
    }

    public String getFiller2740() {
        return this.filler2740;
    }
    
    public void setFiller2740(String filler2740) {
        this.filler2740 = filler2740;
    }

    public String getFiller2741() {
        return this.filler2741;
    }
    
    public void setFiller2741(String filler2741) {
        this.filler2741 = filler2741;
    }

}