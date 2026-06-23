package org.fsegs.Gl.service;

import java.util.List;

import org.fsegs.Gl.entity.Seance;

public interface SeanceService {
	List<Seance> getSeancesDisponiblePourEnseignant(Long enseignantId);
	Seance getSeanceById(Long id);
	List<Seance> getAllSeances();
}
