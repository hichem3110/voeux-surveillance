// EnseignantDto.java
package org.fsegs.Gl.dto;

import lombok.Getter;
import lombok.Setter;
import java.util.Set;
import java.util.stream.Collectors;

import org.fsegs.Gl.entity.Enseignant;
import org.fsegs.Gl.entity.Matiere;

@Getter
@Setter
public class EnseignantDto {
    private Long id;
    private String nom;
    private String prenom;
    private String email;
    private String grade;
    private Set<String> matieres;
    private int quotaHebdo;

    public static EnseignantDto fromEntity(Enseignant enseignant) {
        EnseignantDto dto = new EnseignantDto();
        dto.setId(enseignant.getId());
        dto.setNom(enseignant.getNom());
        dto.setPrenom(enseignant.getPrenom());
        dto.setEmail(enseignant.getEmail());
        dto.setGrade(enseignant.getGrade() != null ? enseignant.getGrade().getGrade().name() : null);
        dto.setMatieres(enseignant.getMatieres().stream()
            .map(Matiere::getNom)
            .collect(Collectors.toSet()));
        dto.setQuotaHebdo(enseignant.getGrade() != null ? 
            enseignant.getGrade().getChargeSurveillance() : 0);
        return dto;
    }
}