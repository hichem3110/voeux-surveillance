package org.fsegs.Gl.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.fsegs.Gl.dto.SeanceDto;
import org.fsegs.Gl.entity.Seance;
import org.fsegs.Gl.service.SeanceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/seances")
public class SeanceController {
    
    @Autowired
    private SeanceService seanceService;

    @GetMapping
    public ResponseEntity<?> getAll() {
        try {
            List<Seance> seances = seanceService.getAllSeances();
            seances.forEach(s -> System.out.println(s.getId() + " " + s.getMatieres().size()));
            return ResponseEntity.ok(seances.stream()
                .map(SeanceDto::fromEntity)
                .collect(Collectors.toList()));
        } catch (Exception e) {
            e.printStackTrace(); // <-- va te montrer l'erreur réelle
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Erreur serveur");
        }
    }

    @GetMapping("/disponible/{id}")
    public ResponseEntity<?> getAvailables(@PathVariable Long id) {
        try {
            List<Seance> seances = seanceService.getSeancesDisponiblePourEnseignant(id);
            return ResponseEntity.ok(seances.stream()
                .map(SeanceDto::fromEntity)
                .collect(Collectors.toList()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id) {
        try {
            Seance seance = seanceService.getSeanceById(id);
            return ResponseEntity.ok(SeanceDto.fromEntity(seance));
        } catch (IllegalArgumentException e) {
        	e.printStackTrace();
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("error");
        }
    }
    @GetMapping("/test")
    public String test() {
        return "Controller fonctionne !";
    }
}