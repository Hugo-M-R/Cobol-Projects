package com.converted.cobol.mainframe.zos.ecbap;

import java.util.StringJoiner;

/**
 * Representa a estrutura de dados '01 CALLING-FLDS' da WORKING-STORAGE SECTION.
 * <p>
 * Esta classe atua como um Data Transfer Object (DTO) ou um Parameter Object,
 * agrupando todos os campos que são passados entre os diferentes serviços,
 * simulando a passagem de parâmetros por referência do COBOL.
 * É uma classe mutável para permitir que os serviços alterem seu estado,
 * assim como os subprogramas COBOL modificam os dados na WORKING-STORAGE.
 */
class CallingFields {

    private String cfA;
    private String cfB;
    private String cfC;
    private String cfD;
    private String cfE;
    private String cfF;
    private String cfG;
    private String cfH;
    private String cfI;
    private String cfJ;
    private String cfK;
    private String cfL;
    private String cfM;

    // Getters e Setters para todos os campos, permitindo a mutabilidade.

    public String getCfA() { return cfA; }
    public void setCfA(String cfA) { this.cfA = cfA; }
    public String getCfB() { return cfB; }
    public void setCfB(String cfB) { this.