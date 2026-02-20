package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: MemberDetailLine
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-20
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
    /** Campo convertido de COBOL: FILLER_5511 */
    @@Column(name = "filler5511")
    private String filler5511;
    /** Campo convertido de COBOL: PrnMemberId */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    private String prnmemberid;
    /** Campo convertido de COBOL: FILLER_5512 */
    @@Column(name = "filler5512")
    private String filler5512;
    /** Campo convertido de COBOL: PrnMemberName */
    @@Column(name = "prnmembername")
    private String prnmembername;
    /** Campo convertido de COBOL: FILLER_5513 */
    @@Column(name = "filler5513")
    private String filler5513;
    /** Campo convertido de COBOL: PrnMemberType */
    @@Column(name = "prnmembertype")
    private String prnmembertype;
    /** Campo convertido de COBOL: FILLER_5514 */
    @@Column(name = "filler5514")
    private String filler5514;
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

    public String getFiller5511() {
        return this.filler5511;
    }
    
    public void setFiller5511(String filler5511) {
        this.filler5511 = filler5511;
    }

    public String getPrnmemberid() {
        return this.prnmemberid;
    }
    
    public void setPrnmemberid(String prnmemberid) {
        this.prnmemberid = prnmemberid;
    }

    public String getFiller5512() {
        return this.filler5512;
    }
    
    public void setFiller5512(String filler5512) {
        this.filler5512 = filler5512;
    }

    public String getPrnmembername() {
        return this.prnmembername;
    }
    
    public void setPrnmembername(String prnmembername) {
        this.prnmembername = prnmembername;
    }

    public String getFiller5513() {
        return this.filler5513;
    }
    
    public void setFiller5513(String filler5513) {
        this.filler5513 = filler5513;
    }

    public String getPrnmembertype() {
        return this.prnmembertype;
    }
    
    public void setPrnmembertype(String prnmembertype) {
        this.prnmembertype = prnmembertype;
    }

    public String getFiller5514() {
        return this.filler5514;
    }
    
    public void setFiller5514(String filler5514) {
        this.filler5514 = filler5514;
    }

    public String getPrnmembergender() {
        return this.prnmembergender;
    }
    
    public void setPrnmembergender(String prnmembergender) {
        this.prnmembergender = prnmembergender;
    }

}