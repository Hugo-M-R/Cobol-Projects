package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: HEADER-4
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-11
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
    /** Campo convertido de COBOL: FILLER_2742 */
    @@Column(name = "filler2742")
    private String filler2742;
    /** Campo convertido de COBOL: FILLER_2743 */
    @@Column(name = "filler2743")
    private String filler2743;
    /** Campo convertido de COBOL: FILLER_2744 */
    @@Column(name = "filler2744")
    private String filler2744;
    /** Campo convertido de COBOL: FILLER_2745 */
    @@Column(name = "filler2745")
    private String filler2745;
    /** Campo convertido de COBOL: FILLER_2746 */
    @@Column(name = "filler2746")
    private String filler2746;
    /** Campo convertido de COBOL: FILLER_2747 */
    @@Column(name = "filler2747")
    private String filler2747;
    /** Campo convertido de COBOL: FILLER_2748 */
    @@Column(name = "filler2748")
    private String filler2748;
    /** Campo convertido de COBOL: FILLER_2749 */
    @@Column(name = "filler2749")
    private String filler2749;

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

    public String getFiller2742() {
        return this.filler2742;
    }
    
    public void setFiller2742(String filler2742) {
        this.filler2742 = filler2742;
    }

    public String getFiller2743() {
        return this.filler2743;
    }
    
    public void setFiller2743(String filler2743) {
        this.filler2743 = filler2743;
    }

    public String getFiller2744() {
        return this.filler2744;
    }
    
    public void setFiller2744(String filler2744) {
        this.filler2744 = filler2744;
    }

    public String getFiller2745() {
        return this.filler2745;
    }
    
    public void setFiller2745(String filler2745) {
        this.filler2745 = filler2745;
    }

    public String getFiller2746() {
        return this.filler2746;
    }
    
    public void setFiller2746(String filler2746) {
        this.filler2746 = filler2746;
    }

    public String getFiller2747() {
        return this.filler2747;
    }
    
    public void setFiller2747(String filler2747) {
        this.filler2747 = filler2747;
    }

    public String getFiller2748() {
        return this.filler2748;
    }
    
    public void setFiller2748(String filler2748) {
        this.filler2748 = filler2748;
    }

    public String getFiller2749() {
        return this.filler2749;
    }
    
    public void setFiller2749(String filler2749) {
        this.filler2749 = filler2749;
    }

}