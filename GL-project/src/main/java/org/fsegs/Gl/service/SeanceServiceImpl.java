package org.fsegs.Gl.service;

import java.util.List;
import java.util.stream.Collectors;

import org.fsegs.Gl.entity.Enseignant;
import org.fsegs.Gl.entity.Matiere;
import org.fsegs.Gl.entity.Seance;
import org.fsegs.Gl.repository.EnseignantRepository;
import org.fsegs.Gl.repository.SeanceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
@Service
public class SeanceServiceImpl implements SeanceService {
	@Autowired
    private SeanceRepository seanceRepo;

    @Autowired
    private EnseignantRepository enseignantRepo;

	@Override
	public List<Seance> getSeancesDisponiblePourEnseignant(Long enseignantId) {
		Enseignant enseignant = enseignantRepo.findById(enseignantId)
                .orElseThrow(() -> new IllegalArgumentException("Enseignant introuvable"));

        // les matières qu'il enseigne
        var matieresEnseignees = enseignant.getMatieres()
                .stream()
                .map(Matiere::getNom)
                .collect(Collectors.toSet());

        // toutes les séances
        List<Seance> toutes = seanceRepo.findAll();

        // filtrer : séance qui n'a PAS ses matières
        return toutes.stream()
                .filter(seance -> seance.getMatieres()
                        .stream()
                        .map(Matiere::getNom)
                        .noneMatch(matieresEnseignees::contains)
                )
                .collect(Collectors.toList());
	}

	@Override
	public Seance getSeanceById(Long id) {
		return seanceRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Séance introuvable"));
	}
	@Override
	public List<Seance> getAllSeances() {
	    return seanceRepo.findAll();
	}

}
