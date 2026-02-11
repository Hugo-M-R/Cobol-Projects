package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: R1-Column-Header1
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-11
 */
@@Entity
@@Table(name = "r1_column_header1")
public class R1ColumnHeader1 {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: FILLER_2581 */
    @@Column(name = "filler2581")
    private String filler2581;
    /** Campo convertido de COBOL: FILLER_2582 */
    @@Column(name = "filler2582")
    private String filler2582;
    /** Campo convertido de COBOL: FILLER_2583 */
    @@Column(name = "filler2583")
    private String filler2583;
    /** Campo convertido de COBOL: FILLER_2584 */
    @@Column(name = "filler2584")
    private String filler2584;
    /** Campo convertido de COBOL: FILLER_2585 */
    @@Column(name = "filler2585")
    private String filler2585;
    /** Campo convertido de COBOL: FILLER_2586 */
    @@Column(name = "filler2586")
    private String filler2586;
    /** Campo convertido de COBOL: FILLER_2587 */
    @@Column(name = "filler2587")
    private String filler2587;
    /** Campo convertido de COBOL: FILLER_2588 */
    @@Column(name = "filler2588")
    private String filler2588;
    /** Campo convertido de COBOL: FILLER_2589 */
    @@Column(name = "filler2589")
    private String filler2589;
    /** Campo convertido de COBOL: FILLER_2590 */
    @@Column(name = "filler2590")
    private String filler2590;

    // ========== Construtor ==========

    public R1ColumnHeader1() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public String getFiller2581() {
        return this.filler2581;
    }
    
    public void setFiller2581(String filler2581) {
        this.filler2581 = filler2581;
    }

    public String getFiller2582() {
        return this.filler2582;
    }
    
    public void setFiller2582(String filler2582) {
        this.filler2582 = filler2582;
    }

    public String getFiller2583() {
        return this.filler2583;
    }
    
    public void setFiller2583(String filler2583) {
        this.filler2583 = filler2583;
    }

    public String getFiller2584() {
        return this.filler2584;
    }
    
    public void setFiller2584(String filler2584) {
        this.filler2584 = filler2584;
    }

    public String getFiller2585() {
        return this.filler2585;
    }
    
    public void setFiller2585(String filler2585) {
        this.filler2585 = filler2585;
    }

    public String getFiller2586() {
        return this.filler2586;
    }
    
    public void setFiller2586(String filler2586) {
        this.filler2586 = filler2586;
    }

    public String getFiller2587() {
        return this.filler2587;
    }
    
    public void setFiller2587(String filler2587) {
        this.filler2587 = filler2587;
    }

    public String getFiller2588() {
        return this.filler2588;
    }
    
    public void setFiller2588(String filler2588) {
        this.filler2588 = filler2588;
    }

    public String getFiller2589() {
        return this.filler2589;
    }
    
    public void setFiller2589(String filler2589) {
        this.filler2589 = filler2589;
    }

    public String getFiller2590() {
        return this.filler2590;
    }
    
    public void setFiller2590(String filler2590) {
        this.filler2590 = filler2590;
    }

}