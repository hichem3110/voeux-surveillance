// MatiereDto.java
package org.fsegs.Gl.dto;

import org.fsegs.Gl.entity.Matiere;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MatiereDto {
    private Long id;
    private String nom;
    private int nbpaquet;

    public static MatiereDto fromEntity(Matiere matiere) {
        MatiereDto dto = new MatiereDto();
        dto.setId(matiere.getId());
        dto.setNom(matiere.getNom());
        dto.setNbpaquet(matiere.getNbpaquet());
        return dto;
    }
}