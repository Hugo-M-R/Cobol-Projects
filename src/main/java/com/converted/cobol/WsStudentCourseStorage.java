package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: WS-Student-Course-Storage
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-11
 */
@@Entity
@@Table(name = "ws_student_course_storage")
public class WsStudentCourseStorage {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: WS-Student-Found-Flag */
    @@Column(name = "ws_student_found_flag")
    private String wsStudentFoundFlag;

    // ========== Construtor ==========

    public WsStudentCourseStorage() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public String getWsStudentFoundFlag() {
        return this.wsStudentFoundFlag;
    }
    
    public void setWsStudentFoundFlag(String wsStudentFoundFlag) {
        this.wsStudentFoundFlag = wsStudentFoundFlag;
    }

}