package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: WS-St-Crs-HOLD
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-20
 */
@@Entity
@@Table(name = "ws_st_crs_hold")
public class WsStCrsHold {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: FILLER_4579 */
    @@Column(name = "filler4579")
    private String filler4579;
    /** Campo convertido de COBOL: FILLER_4580 */
    @@Column(name = "filler4580")
    private String filler4580;
    /** Campo convertido de COBOL: FILLER_4581 */
    @@Column(name = "filler4581")
    private String filler4581;
    /** Campo convertido de COBOL: FILLER_4582 */
    @@Column(name = "filler4582")
    private String filler4582;
    /** Campo convertido de COBOL: FILLER_4583 */
    @@Column(name = "filler4583")
    private String filler4583;
    /** Campo convertido de COBOL: FILLER_4584 */
    @@Column(name = "filler4584")
    private String filler4584;
    /** Campo convertido de COBOL: FILLER_4585 */
    @@Column(name = "filler4585")
    private String filler4585;
    /** Campo convertido de COBOL: FILLER_4586 */
    @@Column(name = "filler4586")
    private String filler4586;
    /** Campo convertido de COBOL: FILLER_4587 */
    @@Column(name = "filler4587")
    private String filler4587;
    /** Campo convertido de COBOL: FILLER_4588 */
    @@Column(name = "filler4588")
    private String filler4588;

    // ========== Construtor ==========

    public WsStCrsHold() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public String getFiller4579() {
        return this.filler4579;
    }
    
    public void setFiller4579(String filler4579) {
        this.filler4579 = filler4579;
    }

    public String getFiller4580() {
        return this.filler4580;
    }
    
    public void setFiller4580(String filler4580) {
        this.filler4580 = filler4580;
    }

    public String getFiller4581() {
        return this.filler4581;
    }
    
    public void setFiller4581(String filler4581) {
        this.filler4581 = filler4581;
    }

    public String getFiller4582() {
        return this.filler4582;
    }
    
    public void setFiller4582(String filler4582) {
        this.filler4582 = filler4582;
    }

    public String getFiller4583() {
        return this.filler4583;
    }
    
    public void setFiller4583(String filler4583) {
        this.filler4583 = filler4583;
    }

    public String getFiller4584() {
        return this.filler4584;
    }
    
    public void setFiller4584(String filler4584) {
        this.filler4584 = filler4584;
    }

    public String getFiller4585() {
        return this.filler4585;
    }
    
    public void setFiller4585(String filler4585) {
        this.filler4585 = filler4585;
    }

    public String getFiller4586() {
        return this.filler4586;
    }
    
    public void setFiller4586(String filler4586) {
        this.filler4586 = filler4586;
    }

    public String getFiller4587() {
        return this.filler4587;
    }
    
    public void setFiller4587(String filler4587) {
        this.filler4587 = filler4587;
    }

    public String getFiller4588() {
        return this.filler4588;
    }
    
    public void setFiller4588(String filler4588) {
        this.filler4588 = filler4588;
    }

}