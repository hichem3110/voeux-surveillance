package org.fsegs.Gl.dto;

import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;

@Getter
@Setter
public class SeanceEmploiDto {
    private Long id;
    private LocalDate date;
    private String horaire; // e.g., "08:00 - 10:00"
    private String matiere; // Subject name
    private boolean valide; // For surveillance wishes
}
