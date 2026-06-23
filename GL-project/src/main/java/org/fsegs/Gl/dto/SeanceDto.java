package org.fsegs.Gl.dto;

import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;
import java.util.Collections;
import java.util.Set;
import java.util.stream.Collectors;

import org.fsegs.Gl.entity.Seance;

@Getter
@Setter
public class SeanceDto {
    private Long id;
    private LocalDate date;
    private HoraireDto horaire;
    private Set<MatiereDto> matieres;
    private boolean isChosen;
    private int nbVoeux;

    public static SeanceDto fromEntity(Seance seance) {
        if (seance == null) {
            return null;
        }

        SeanceDto dto = new SeanceDto();
        dto.setId(seance.getId());
        dto.setDate(seance.getDate());
        dto.setNbVoeux(seance.getNbVoeux());

        if (seance.getHoraire() != null) {
            dto.setHoraire(HoraireDto.fromEntity(seance.getHoraire()));
        }

        if (seance.getMatieres() != null) {
            dto.setMatieres(seance.getMatieres().stream()
                    .map(MatiereDto::fromEntity)
                    .collect(Collectors.toSet()));
        } else {
            dto.setMatieres(Collections.emptySet());
        }

        return dto;
    }
}