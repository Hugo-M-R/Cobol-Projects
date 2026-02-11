package com.converted.cobol.mainframe.zos.ecbap;

/**
 * Representa a estrutura de dados passada via LINKAGE SECTION do programa COBOL.
 * Esta classe é intencionalmente mutável para simular o comportamento do COBOL,
 * onde um parâmetro passado por referência (USING) pode ser modificado pela sub-rotina.
 * <p>
 * COBOL Equivalent:
 * <pre>
 * LINKAGE SECTION.
 * 01  LF-G     PIC X(05).
 * </pre>
 */
class LinkageDataContainer {
    private String lfG;

    /**
     * Construtor que inicializa o container de dados.
     * O valor é ajustado para 5 caracteres para corresponder à PIC X(05).
     *
     * @param initialValue O valor inicial para LF-G.
     */
    public LinkageDataContainer(String initialValue) {
        this.setLfG(initialValue);
    }

    /**
     * Obtém