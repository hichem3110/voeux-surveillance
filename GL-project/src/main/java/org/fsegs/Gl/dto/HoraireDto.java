// HoraireDto.java
package org.fsegs.Gl.dto;

import lombok.Getter;
import lombok.Setter;

import org.fsegs.Gl.entity.Horaire;

import com.fasterxml.jackson.annotation.JsonProperty;

@Getter
@Setter
public class HoraireDto {
    private Long id;

    @JsonProperty("hDebut")
    private String hDebut;

    @JsonProperty("hFin")
    private String hFin;

    public static HoraireDto fromEntity(Horaire horaire) {
        HoraireDto dto = new HoraireDto();
        dto.setId(horaire.getId());
        dto.setHDebut(horaire.getHDebut().toString());
        dto.setHFin(horaire.getHFin().toString());
        return dto;
    }
}