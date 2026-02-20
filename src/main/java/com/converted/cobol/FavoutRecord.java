package com.converted.cobol;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade JPA gerada a partir do grupo COBOL: FAVOUT-RECORD
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-20
 */
@@Entity
@@Table(name = "favout_record")
public class FavoutRecord {

    // ========== Campos ==========

    /** Identificador único da entidade */
    @@Id
    @@GeneratedValue(strategy = GenerationType.IDENTITY)
    @@Column(name = "id")
    private Long id;
    /** Campo convertido de COBOL: FO-Group-Name */
    @@Column(name = "fo_group_name")
    private String foGroupName;
    /** Campo convertido de COBOL: FO-Number-Of-Musicians */
    @@Column(name = "fo_number_of_musicians")
    private Integer foNumberOfMusicians;
    /** Campo convertido de COBOL: FO-Musical-Genre */
    @@Column(name = "fo_musical_genre")
    private String foMusicalGenre;
    /** Campo convertido de COBOL: FO-Group-Is-Still-Together */
    @@Column(name = "fo_group_is_still_together")
    private String foGroupIsStillTogether;

    // ========== Construtor ==========

    public FavoutRecord() {
        // Inicialização padrão
    }

    // ========== Getters e Setters ==========

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public String getFoGroupName() {
        return this.foGroupName;
    }
    
    public void setFoGroupName(String foGroupName) {
        this.foGroupName = foGroupName;
    }

    public Integer getFoNumberOfMusicians() {
        return this.foNumberOfMusicians;
    }
    
    public void setFoNumberOfMusicians(Integer foNumberOfMusicians) {
        this.foNumberOfMusicians = foNumberOfMusicians;
    }

    public String getFoMusicalGenre() {
        return this.foMusicalGenre;
    }
    
    public void setFoMusicalGenre(String foMusicalGenre) {
        this.foMusicalGenre = foMusicalGenre;
    }

    public String getFoGroupIsStillTogether() {
        return this.foGroupIsStillTogether;
    }
    
    public void setFoGroupIsStillTogether(String foGroupIsStillTogether) {
        this.foGroupIsStillTogether = foGroupIsStillTogether;
    }

}