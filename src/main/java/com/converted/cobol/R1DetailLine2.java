package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: R1-Detail-Line2
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-20
 */
@@Entity
@@Table(name = "r1_detail_line2")
public class R1DetailLine2 {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: FILLER_4932 */
    @@Column(name = "filler4932")
    private String filler4932;
    /** Campo convertido de COBOL: FILLER_4933 */
    @@Column(name = "filler4933")
    private String filler4933;
    /** Campo convertido de COBOL: FILLER_4934 */
    @@Column(name = "filler4934")
    private String filler4934;
    /** Campo convertido de COBOL: R1-Course-Name */
    @@Column(name = "r1_course_name")
    private String r1CourseName;
    /** Campo convertido de COBOL: FILLER_4935 */
    @@Column(name = "filler4935")
    private String filler4935;
    /** Campo convertido de COBOL: FILLER_4936 */
    @@Column(name = "filler4936")
    private String filler4936;
    /** Campo convertido de COBOL: FILLER_4937 */
    @@Column(name = "filler4937")
    private String filler4937;
    /** Campo convertido de COBOL: R1-Grade */
    @@Column(name = "r1_grade")
    private String r1Grade;
    /** Campo convertido de COBOL: R1-Grade-Valid */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    private String r1GradeValid;

    // ========== Construtor ==========

    public R1DetailLine2() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public String getFiller4932() {
        return this.filler4932;
    }
    
    public void setFiller4932(String filler4932) {
        this.filler4932 = filler4932;
    }

    public String getFiller4933() {
        return this.filler4933;
    }
    
    public void setFiller4933(String filler4933) {
        this.filler4933 = filler4933;
    }

    public String getFiller4934() {
        return this.filler4934;
    }
    
    public void setFiller4934(String filler4934) {
        this.filler4934 = filler4934;
    }

    public String getR1CourseName() {
        return this.r1CourseName;
    }
    
    public void setR1CourseName(String r1CourseName) {
        this.r1CourseName = r1CourseName;
    }

    public String getFiller4935() {
        return this.filler4935;
    }
    
    public void setFiller4935(String filler4935) {
        this.filler4935 = filler4935;
    }

    public String getFiller4936() {
        return this.filler4936;
    }
    
    public void setFiller4936(String filler4936) {
        this.filler4936 = filler4936;
    }

    public String getFiller4937() {
        return this.filler4937;
    }
    
    public void setFiller4937(String filler4937) {
        this.filler4937 = filler4937;
    }

    public String getR1Grade() {
        return this.r1Grade;
    }
    
    public void setR1Grade(String r1Grade) {
        this.r1Grade = r1Grade;
    }

    public String getR1GradeValid() {
        return this.r1GradeValid;
    }
    
    public void setR1GradeValid(String r1GradeValid) {
        this.r1GradeValid = r1GradeValid;
    }

}