package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: WS-Stdt-Course-Table-Storage
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-20
 */
@@Entity
@@Table(name = "ws_stdt_course_table_storage")
public class WsStdtCourseTableStorage {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: WS-Student-Sub */
    @@Column(name = "ws_student_sub")
    private Integer wsStudentSub;
    /** Campo convertido de COBOL: WS-Courses-Sub */
    @@Column(name = "ws_courses_sub")
    private Integer wsCoursesSub;

    // ========== Construtor ==========

    public WsStdtCourseTableStorage() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public Integer getWsStudentSub() {
        return this.wsStudentSub;
    }
    
    public void setWsStudentSub(Integer wsStudentSub) {
        this.wsStudentSub = wsStudentSub;
    }

    public Integer getWsCoursesSub() {
        return this.wsCoursesSub;
    }
    
    public void setWsCoursesSub(Integer wsCoursesSub) {
        this.wsCoursesSub = wsCoursesSub;
    }

}