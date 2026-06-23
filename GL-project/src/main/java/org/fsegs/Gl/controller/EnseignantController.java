package org.fsegs.Gl.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.fsegs.Gl.dto.EnseignantDto;
import org.fsegs.Gl.dto.EmploiDto;
import org.fsegs.Gl.dto.LoginRequest;
import org.fsegs.Gl.dto.MatiereDto;
import org.fsegs.Gl.dto.SeanceEmploiDto;
import org.fsegs.Gl.entity.Enseignant;
import org.fsegs.Gl.entity.Matiere;
import org.fsegs.Gl.service.EnseignantService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/enseignants")

public class EnseignantController {

    @Autowired
    private EnseignantService enseignantService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        try {
            Enseignant enseignant = enseignantService
                    .login(request.email, request.mdp)
                    .orElseThrow(() -> new IllegalArgumentException("Email ou mot de passe incorrect"));

            return ResponseEntity.ok(EnseignantDto.fromEntity(enseignant));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id) {
        try {
            Enseignant enseignant = enseignantService.getById(id);
            return ResponseEntity.ok(EnseignantDto.fromEntity(enseignant));
        } catch (IllegalArgumentException e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("error server");
        }
    }

    @GetMapping("/{id}/matieres")
    public ResponseEntity<?> getMatieres(@PathVariable Long id) {
        try {
            List<Matiere> matieres = enseignantService.getMatieres(id);
            return ResponseEntity.ok(matieres.stream()
                    .map(MatiereDto::fromEntity)
                    .collect(Collectors.toList()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @GetMapping("/{id}/emploi")
    public ResponseEntity<?> getEmploi(@PathVariable Long id) {
        try {
            Enseignant enseignant = enseignantService.getById(id);
            EnseignantDto enseignantDto = EnseignantDto.fromEntity(enseignant);

            // Get sessions where teacher teaches (based on their subjects)
            List<SeanceEmploiDto> matieres = enseignant.getMatieres().stream()
                    .map(matiere -> {
                        SeanceEmploiDto dto = new SeanceEmploiDto();
                        dto.setId(matiere.getSeance().getId());
                        dto.setDate(matiere.getSeance().getDate());
                        dto.setHoraire(matiere.getSeance().getHoraire().getHDebut().toString().substring(0, 5) +
                                " - " + matiere.getSeance().getHoraire().getHFin().toString().substring(0, 5));
                        dto.setMatiere(matiere.getNom());
                        dto.setValide(false);
                        return dto;
                    })
                    .collect(Collectors.toList());

            // Get surveillance wishes
            List<SeanceEmploiDto> surveillances = enseignant.getVoeux().stream()
                    .map(voeu -> {
                        SeanceEmploiDto dto = new SeanceEmploiDto();
                        dto.setId(voeu.getSeance().getId());
                        dto.setDate(voeu.getSeance().getDate());
                        dto.setHoraire(voeu.getSeance().getHoraire().getHDebut().toString().substring(0, 5) +
                                " - " + voeu.getSeance().getHoraire().getHFin().toString().substring(0, 5));
                        // Get first matiere name from the session
                        dto.setMatiere(voeu.getSeance().getMatieres().stream()
                                .findFirst()
                                .map(Matiere::getNom)
                                .orElse("N/A"));
                        dto.setValide(voeu.isValide());
                        return dto;
                    })
                    .collect(Collectors.toList());

            EmploiDto emploi = new EmploiDto();
            emploi.setEnseignant(enseignantDto);
            emploi.setMatieres(matieres);
            emploi.setSurveillances(surveillances);

            return ResponseEntity.ok(emploi);
        } catch (IllegalArgumentException e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("error server");
        }
    }

    @GetMapping("/test")
    public String test() {
        return "Controller fonctionne !";
    }
}