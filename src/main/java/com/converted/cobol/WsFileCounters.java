package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: WS-File-Counters
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-20
 */
@@Entity
@@Table(name = "ws_file_counters")
public class WsFileCounters {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: FD-INFile-Record-Cnt */
    @@Column(name = "fd_infile_record_cnt")
    private String fdInfileRecordCnt;
    /** Campo convertido de COBOL: SD-SORTFile-Record-Cnt */
    @@Column(name = "sd_sortfile_record_cnt")
    private String sdSortfileRecordCnt;
    /** Campo convertido de COBOL: FD-OUTFile-Record-Cnt */
    @@Column(name = "fd_outfile_record_cnt")
    private String fdOutfileRecordCnt;

    // ========== Construtor ==========

    public WsFileCounters() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public String getFdInfileRecordCnt() {
        return this.fdInfileRecordCnt;
    }
    
    public void setFdInfileRecordCnt(String fdInfileRecordCnt) {
        this.fdInfileRecordCnt = fdInfileRecordCnt;
    }

    public String getSdSortfileRecordCnt() {
        return this.sdSortfileRecordCnt;
    }
    
    public void setSdSortfileRecordCnt(String sdSortfileRecordCnt) {
        this.sdSortfileRecordCnt = sdSortfileRecordCnt;
    }

    public String getFdOutfileRecordCnt() {
        return this.fdOutfileRecordCnt;
    }
    
    public void setFdOutfileRecordCnt(String fdOutfileRecordCnt) {
        this.fdOutfileRecordCnt = fdOutfileRecordCnt;
    }

}