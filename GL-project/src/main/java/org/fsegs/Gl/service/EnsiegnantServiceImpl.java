package org.fsegs.Gl.service;

import java.util.List;
import java.util.Optional;

import org.fsegs.Gl.entity.Enseignant;
import org.fsegs.Gl.entity.Matiere;
import org.fsegs.Gl.repository.EnseignantRepository;
import org.fsegs.Gl.repository.SeanceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class EnsiegnantServiceImpl implements EnseignantService {
	@Autowired
	private EnseignantRepository enseignantRepo;
	private SeanceRepository senanceRepo;

	@Override
	public Optional<Enseignant> login(String email, String mdp) {
		System.out.println("Login attempt for: " + email + " with pass: " + mdp);
		Optional<Enseignant> e = enseignantRepo.findByEmail(email);

		if (e.isEmpty()) {
			System.out.println("Email not found in DB");
			throw new IllegalArgumentException("Email introuvable");
		}

		System.out.println("User found: " + e.get().getEmail() + ", Pass in DB: " + e.get().getMdp());

		if (!e.get().getMdp().equals(mdp)) {
			System.out.println("Password mismatch. Input: '" + mdp + "', DB: '" + e.get().getMdp() + "'");
			throw new IllegalArgumentException("Mot de passe incorrect");
		}

		return e;
	}

	@Override
	public Enseignant getById(Long id) {
		return enseignantRepo.findByIdWithRelations(id)
				.orElseThrow(() -> new IllegalArgumentException("Enseignant introuvable"));
	}

	@Override
	public List<Matiere> getMatieres(Long enseignantId) {
		Enseignant e = enseignantRepo.findById(enseignantId)
				.orElseThrow(() -> new IllegalArgumentException("Enseignant introuvable"));

		return e.getMatieres().stream().toList();
	}

	@Override
	public double calculerChargeSurveillance(Long enseignantId) {
		Enseignant e = enseignantRepo.findById(enseignantId)
				.orElseThrow(() -> new IllegalArgumentException("Enseignant introuvable"));

		// Récupérer la charge d'enseignement depuis le grade
		int chargeEnseignement = e.getGrade().getChargeSurveillance();

		// Compter le nombre de matières avec séances planifiées
		long nbMatieresAvecSeances = e.getMatieres().stream()
				.filter(matiere -> matiere.getSeance() != null)
				.count();

		// Formule : (Charge * 1.5) - NbMatièresAvecSéances
		return (chargeEnseignement * 1.5) - nbMatieresAvecSeances;
	}

	public int getChargeSurveillance(Long enseignantId) {

		Enseignant ens = enseignantRepo.findById(enseignantId)

				.orElseThrow(() -> new IllegalArgumentException("Enseignant introuvable"));

		long nbSeancesDeSesMatieres = senanceRepo.findAll().stream()

				.filter(se -> se.getMatieres().stream()

						.map(Matiere::getNom)

						.anyMatch(nom -> ens.getMatieres().stream()

								.map(Matiere::getNom)

								.anyMatch(nom::equals)))

				.count();

		double charge = ens.getGrade().getChargeSurveillance();

		double effectiveQuota = (charge * 1.5) - nbSeancesDeSesMatieres;

		return (int) Math.round(effectiveQuota);

	}

}
