// VoeuDto.java
package org.fsegs.Gl.dto;

import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;

import org.fsegs.Gl.entity.VoeuSurveillance;

@Getter
@Setter
public class VoeuDto {
    private Long id;
    private Long enseignantId;
    private Long seanceId;
    private boolean valide;
    private LocalDate dateVoeu;

    public static VoeuDto fromEntity(VoeuSurveillance voeu) {
        if (voeu == null) {
            return null;
        }
        VoeuDto dto = new VoeuDto();
        dto.setId(voeu.getId());
        dto.setEnseignantId(voeu.getEnseignant() != null ? voeu.getEnseignant().getId() : null);
        dto.setSeanceId(voeu.getSeance() != null ? voeu.getSeance().getId() : null);
        dto.setValide(voeu.isValide());
        dto.setDateVoeu(voeu.getDateVoeu());
        return dto;
    }
}