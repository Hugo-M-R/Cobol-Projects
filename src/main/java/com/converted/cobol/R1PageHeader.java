package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: R1-Page-Header
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-11
 */
@@Entity
@@Table(name = "r1_page_header")
public class R1PageHeader {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: FILLER_2573 */
    @@Column(name = "filler2573")
    private String filler2573;
    /** Campo convertido de COBOL: FILLER_2576 */
    @@Column(name = "filler2576")
    private String filler2576;
    /** Campo convertido de COBOL: FILLER_2577 */
    @@Column(name = "filler2577")
    private String filler2577;
    /** Campo convertido de COBOL: FILLER_2578 */
    @@Column(name = "filler2578")
    private String filler2578;
    /** Campo convertido de COBOL: FILLER_2579 */
    @@Column(name = "filler2579")
    private String filler2579;
    /** Campo convertido de COBOL: FILLER_2580 */
    @@Column(name = "filler2580")
    private String filler2580;
    /** Campo convertido de COBOL: R1-HDR-Page-Count */
    @@Column(name = "r1_hdr_page_count")
    private Integer r1HdrPageCount;

    // ========== Construtor ==========

    public R1PageHeader() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public String getFiller2573() {
        return this.filler2573;
    }
    
    public void setFiller2573(String filler2573) {
        this.filler2573 = filler2573;
    }

    public String getFiller2576() {
        return this.filler2576;
    }
    
    public void setFiller2576(String filler2576) {
        this.filler2576 = filler2576;
    }

    public String getFiller2577() {
        return this.filler2577;
    }
    
    public void setFiller2577(String filler2577) {
        this.filler2577 = filler2577;
    }

    public String getFiller2578() {
        return this.filler2578;
    }
    
    public void setFiller2578(String filler2578) {
        this.filler2578 = filler2578;
    }

    public String getFiller2579() {
        return this.filler2579;
    }
    
    public void setFiller2579(String filler2579) {
        this.filler2579 = filler2579;
    }

    public String getFiller2580() {
        return this.filler2580;
    }
    
    public void setFiller2580(String filler2580) {
        this.filler2580 = filler2580;
    }

    public Integer getR1HdrPageCount() {
        return this.r1HdrPageCount;
    }
    
    public void setR1HdrPageCount(Integer r1HdrPageCount) {
        this.r1HdrPageCount = r1HdrPageCount;
    }

}