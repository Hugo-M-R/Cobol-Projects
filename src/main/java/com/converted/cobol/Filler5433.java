package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: FILLER_5433
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-20
 */
@@Entity
@@Table(name = "filler5433")
public class Filler5433 {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: LASTREC */
    @@Column(name = "lastrec")
    private String lastrec;
    /** Campo convertido de COBOL: DISP-SUB1 */
    @@Column(name = "disp_sub1")
    private Integer dispSub1;
    /** Campo convertido de COBOL: SUB1 */
    @@Column(name = "sub1")
    private Integer sub1;

    // ========== Construtor ==========

    public Filler5433() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public String getLastrec() {
        return this.lastrec;
    }
    
    public void setLastrec(String lastrec) {
        this.lastrec = lastrec;
    }

    public Integer getDispSub1() {
        return this.dispSub1;
    }
    
    public void setDispSub1(Integer dispSub1) {
        this.dispSub1 = dispSub1;
    }

    public Integer getSub1() {
        return this.sub1;
    }
    
    public void setSub1(Integer sub1) {
        this.sub1 = sub1;
    }

}