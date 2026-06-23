package org.fsegs.Gl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;

import java.util.*;

import org.fsegs.Gl.entity.Enseignant;
import org.fsegs.Gl.entity.Grade;
import org.fsegs.Gl.entity.Matiere;
import org.fsegs.Gl.entity.Seance;
import org.fsegs.Gl.repository.EnseignantRepository;
import org.fsegs.Gl.repository.SeanceRepository;
import org.fsegs.Gl.service.EnsiegnantServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class EnseignantServiceTest {

    @Mock
    private EnseignantRepository enseignantRepo;
    
    @Mock
    private SeanceRepository seanceRepo;

    @InjectMocks
    private EnsiegnantServiceImpl enseignantService;

    // ----------------------------------------------------------
    // TEST 1 : Cas normal
    // ----------------------------------------------------------
    @Test
    @DisplayName("Calcul charge surveillance — Cas normal avec matières + séances")
    public void testGetChargeSurveillance() {

        Long id = 1L;

        Enseignant enseignant = new Enseignant();

        enseignant.setId(id);



        Grade grade = new Grade();
        grade.setChargeSurveillance(10);

        enseignant.setGrade(grade);
        Matiere matiere = new Matiere();
        matiere.setNom("Math");
        enseignant.setMatieres(Set.of(matiere));
        // Mock seance that contains the matiere

        Seance seance = new Seance();

        Matiere seanceMatiere = new Matiere();

        seanceMatiere.setNom("Math");

        seance.setMatieres(Set.of(seanceMatiere));



        when(enseignantRepo.findById(id)).thenReturn(Optional.of(enseignant));

        when(seanceRepo.findAll()).thenReturn(List.of(seance));



        // Calculation: (10 * 1.5) - 1 = 15 - 1 = 14

        int charge = enseignantService.getChargeSurveillance(id);

        assertEquals(14, charge);

    }
}
