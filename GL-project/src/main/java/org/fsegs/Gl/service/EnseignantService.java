package org.fsegs.Gl.service;

import java.util.List;
import java.util.Optional;

import org.fsegs.Gl.entity.Enseignant;
import org.fsegs.Gl.entity.Matiere;

public interface EnseignantService {
    Optional<Enseignant> login(String email, String mdp);

    Enseignant getById(Long id);

    List<Matiere> getMatieres(Long enseignantId);

    double calculerChargeSurveillance(Long enseignantId);

}
