package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: R1-Column-Header1
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-20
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
    /** Campo convertido de COBOL: FILLER_5339 */
    @@Column(name = "filler5339")
    private String filler5339;
    /** Campo convertido de COBOL: FILLER_5340 */
    @@Column(name = "filler5340")
    private String filler5340;
    /** Campo convertido de COBOL: FILLER_5341 */
    @@Column(name = "filler5341")
    private String filler5341;
    /** Campo convertido de COBOL: FILLER_5342 */
    @@Column(name = "filler5342")
    private String filler5342;
    /** Campo convertido de COBOL: FILLER_5343 */
    @@Column(name = "filler5343")
    private String filler5343;
    /** Campo convertido de COBOL: FILLER_5344 */
    @@Column(name = "filler5344")
    private String filler5344;
    /** Campo convertido de COBOL: FILLER_5345 */
    @@Column(name = "filler5345")
    private String filler5345;
    /** Campo convertido de COBOL: FILLER_5346 */
    @@Column(name = "filler5346")
    private String filler5346;
    /** Campo convertido de COBOL: FILLER_5347 */
    @@Column(name = "filler5347")
    private String filler5347;
    /** Campo convertido de COBOL: FILLER_5348 */
    @@Column(name = "filler5348")
    private String filler5348;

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

    public String getFiller5339() {
        return this.filler5339;
    }
    
    public void setFiller5339(String filler5339) {
        this.filler5339 = filler5339;
    }

    public String getFiller5340() {
        return this.filler5340;
    }
    
    public void setFiller5340(String filler5340) {
        this.filler5340 = filler5340;
    }

    public String getFiller5341() {
        return this.filler5341;
    }
    
    public void setFiller5341(String filler5341) {
        this.filler5341 = filler5341;
    }

    public String getFiller5342() {
        return this.filler5342;
    }
    
    public void setFiller5342(String filler5342) {
        this.filler5342 = filler5342;
    }

    public String getFiller5343() {
        return this.filler5343;
    }
    
    public void setFiller5343(String filler5343) {
        this.filler5343 = filler5343;
    }

    public String getFiller5344() {
        return this.filler5344;
    }
    
    public void setFiller5344(String filler5344) {
        this.filler5344 = filler5344;
    }

    public String getFiller5345() {
        return this.filler5345;
    }
    
    public void setFiller5345(String filler5345) {
        this.filler5345 = filler5345;
    }

    public String getFiller5346() {
        return this.filler5346;
    }
    
    public void setFiller5346(String filler5346) {
        this.filler5346 = filler5346;
    }

    public String getFiller5347() {
        return this.filler5347;
    }
    
    public void setFiller5347(String filler5347) {
        this.filler5347 = filler5347;
    }

    public String getFiller5348() {
        return this.filler5348;
    }
    
    public void setFiller5348(String filler5348) {
        this.filler5348 = filler5348;
    }

}