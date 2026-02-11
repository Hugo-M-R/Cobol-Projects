package com.converted.cobol.mainframe.zos.ecbap;

/**
 * Classe convertida do programa COBOL: SUB02
 * 
 * Arquivo original: SUB02.cbl
 * 
 * ⚠️ Conversão via regras - revisar manualmente
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-11
 */
public class Sub02 {

    // ========== Campos ==========

    /** Origem COBOL: CALLING-FLDS */
    private Object callingFlds;
    /** Origem COBOL: CF-K
    PIC: X(05) */
    private String cfK;
    /** Origem COBOL: CF-L
    PIC: X(05) */
    private String cfL;
    /** Origem COBOL: CF-M
    PIC: X(05) */
    private String cfM;
    /** Origem COBOL: G-PROG
    PIC: X(05) */
    private String gProg;

    // ========== Construtor ==========

    public Sub02() {
        // Inicialização padrão
    }

    // ========== Métodos ==========

    /**
     * Origem COBOL: GOBACK
     */
    public void goback() {
        // Parágrafo vazio
    }

    /**
     * Ponto de entrada do programa
     */
    public static void main(String[] args) {
        new Sub02().goback();
    }

    // ========== Getters e Setters ==========

    public Object getCallingFlds() {
        return this.callingFlds;
    }
    
    public void setCallingFlds(Object callingFlds) {
        this.callingFlds = callingFlds;
    }

    public String getCfK() {
        return this.cfK;
    }
    
    public void setCfK(String cfK) {
        this.cfK = cfK;
    }

    public String getCfL() {
        return this.cfL;
    }
    
    public void setCfL(String cfL) {
        this.cfL = cfL;
    }

    public String getCfM() {
        return this.cfM;
    }
    
    public void setCfM(String cfM) {
        this.cfM = cfM;
    }

    public String getGProg() {
        return this.gProg;
    }
    
    public void setGProg(String gProg) {
        this.gProg = gProg;
    }

}