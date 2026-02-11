package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: R1-Detail-Line2
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-11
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
    /** Campo convertido de COBOL: FILLER_2174 */
    @@Column(name = "filler2174")
    private String filler2174;
    /** Campo convertido de COBOL: FILLER_2175 */
    @@Column(name = "filler2175")
    private String filler2175;
    /** Campo convertido de COBOL: FILLER_2176 */
    @@Column(name = "filler2176")
    private String filler2176;
    /** Campo convertido de COBOL: R1-Course-Name */
    @@Column(name = "r1_course_name")
    private String r1CourseName;
    /** Campo convertido de COBOL: FILLER_2177 */
    @@Column(name = "filler2177")
    private String filler2177;
    /** Campo convertido de COBOL: FILLER_2178 */
    @@Column(name = "filler2178")
    private String filler2178;
    /** Campo convertido de COBOL: FILLER_2179 */
    @@Column(name = "filler2179")
    private String filler2179;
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

    public String getFiller2174() {
        return this.filler2174;
    }
    
    public void setFiller2174(String filler2174) {
        this.filler2174 = filler2174;
    }

    public String getFiller2175() {
        return this.filler2175;
    }
    
    public void setFiller2175(String filler2175) {
        this.filler2175 = filler2175;
    }

    public String getFiller2176() {
        return this.filler2176;
    }
    
    public void setFiller2176(String filler2176) {
        this.filler2176 = filler2176;
    }

    public String getR1CourseName() {
        return this.r1CourseName;
    }
    
    public void setR1CourseName(String r1CourseName) {
        this.r1CourseName = r1CourseName;
    }

    public String getFiller2177() {
        return this.filler2177;
    }
    
    public void setFiller2177(String filler2177) {
        this.filler2177 = filler2177;
    }

    public String getFiller2178() {
        return this.filler2178;
    }
    
    public void setFiller2178(String filler2178) {
        this.filler2178 = filler2178;
    }

    public String getFiller2179() {
        return this.filler2179;
    }
    
    public void setFiller2179(String filler2179) {
        this.filler2179 = filler2179;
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