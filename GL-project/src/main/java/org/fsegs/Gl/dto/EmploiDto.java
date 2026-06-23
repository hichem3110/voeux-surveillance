package org.fsegs.Gl.dto;

import lombok.Getter;
import lombok.Setter;
import java.util.List;

@Getter
@Setter
public class EmploiDto {
    private EnseignantDto enseignant;
    private List<SeanceEmploiDto> matieres; // Sessions where teacher teaches
    private List<SeanceEmploiDto> surveillances; // Surveillance wishes
}
