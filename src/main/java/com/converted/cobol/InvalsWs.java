package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: INVALS-WS
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-20
 */
@@Entity
@@Table(name = "invals_ws")
public class InvalsWs {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: OPERATION */
    @@Column(name = "operation")
    private String operation;
    /** Campo convertido de COBOL: INVALS-1 */
    @@Column(name = "invals1")
    private BigDecimal invals1;
    /** Campo convertido de COBOL: INVALS-2 */
    @@Column(name = "invals2")
    private String invals2;
    /** Campo convertido de COBOL: INVALS-RESULT */
    @@Column(name = "invals_result")
    private BigDecimal invalsResult;
    /** Campo convertido de COBOL: INVALS-RESULT-DIS */
    @@Column(name = "invals_result_dis")
    private Integer invalsResultDis;

    // ========== Construtor ==========

    public InvalsWs() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public String getOperation() {
        return this.operation;
    }
    
    public void setOperation(String operation) {
        this.operation = operation;
    }

    public BigDecimal getInvals1() {
        return this.invals1;
    }
    
    public void setInvals1(BigDecimal invals1) {
        this.invals1 = invals1;
    }

    public String getInvals2() {
        return this.invals2;
    }
    
    public void setInvals2(String invals2) {
        this.invals2 = invals2;
    }

    public BigDecimal getInvalsResult() {
        return this.invalsResult;
    }
    
    public void setInvalsResult(BigDecimal invalsResult) {
        this.invalsResult = invalsResult;
    }

    public Integer getInvalsResultDis() {
        return this.invalsResultDis;
    }
    
    public void setInvalsResultDis(Integer invalsResultDis) {
        this.invalsResultDis = invalsResultDis;
    }

}