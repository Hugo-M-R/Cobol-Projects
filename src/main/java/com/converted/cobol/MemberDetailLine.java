package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: MemberDetailLine
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-11
 */
@@Entity
@@Table(name = "memberdetailline")
public class Memberdetailline {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: FILLER_2753 */
    @@Column(name = "filler2753")
    private String filler2753;
    /** Campo convertido de COBOL: PrnMemberId */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    private String prnmemberid;
    /** Campo convertido de COBOL: FILLER_2754 */
    @@Column(name = "filler2754")
    private String filler2754;
    /** Campo convertido de COBOL: PrnMemberName */
    @@Column(name = "prnmembername")
    private String prnmembername;
    /** Campo convertido de COBOL: FILLER_2755 */
    @@Column(name = "filler2755")
    private String filler2755;
    /** Campo convertido de COBOL: PrnMemberType */
    @@Column(name = "prnmembertype")
    private String prnmembertype;
    /** Campo convertido de COBOL: FILLER_2756 */
    @@Column(name = "filler2756")
    private String filler2756;
    /** Campo convertido de COBOL: PrnMemberGender */
    @@Column(name = "prnmembergender")
    private String prnmembergender;

    // ========== Construtor ==========

    public Memberdetailline() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public String getFiller2753() {
        return this.filler2753;
    }
    
    public void setFiller2753(String filler2753) {
        this.filler2753 = filler2753;
    }

    public String getPrnmemberid() {
        return this.prnmemberid;
    }
    
    public void setPrnmemberid(String prnmemberid) {
        this.prnmemberid = prnmemberid;
    }

    public String getFiller2754() {
        return this.filler2754;
    }
    
    public void setFiller2754(String filler2754) {
        this.filler2754 = filler2754;
    }

    public String getPrnmembername() {
        return this.prnmembername;
    }
    
    public void setPrnmembername(String prnmembername) {
        this.prnmembername = prnmembername;
    }

    public String getFiller2755() {
        return this.filler2755;
    }
    
    public void setFiller2755(String filler2755) {
        this.filler2755 = filler2755;
    }

    public String getPrnmembertype() {
        return this.prnmembertype;
    }
    
    public void setPrnmembertype(String prnmembertype) {
        this.prnmembertype = prnmembertype;
    }

    public String getFiller2756() {
        return this.filler2756;
    }
    
    public void setFiller2756(String filler2756) {
        this.filler2756 = filler2756;
    }

    public String getPrnmembergender() {
        return this.prnmembergender;
    }
    
    public void setPrnmembergender(String prnmembergender) {
        this.prnmembergender = prnmembergender;
    }

}