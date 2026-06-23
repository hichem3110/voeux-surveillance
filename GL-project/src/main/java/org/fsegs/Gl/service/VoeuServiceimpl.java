package org.fsegs.Gl.service;

import java.time.LocalDate;
import java.util.List;

import org.fsegs.Gl.dto.ChangeVoeuDto;
import org.fsegs.Gl.dto.CreateVoeuDto;
import org.fsegs.Gl.entity.Enseignant;
import org.fsegs.Gl.entity.Matiere;
import org.fsegs.Gl.entity.Seance;
import org.fsegs.Gl.entity.VoeuSurveillance;
import org.fsegs.Gl.repository.EnseignantRepository;
import org.fsegs.Gl.repository.SeanceRepository;
import org.fsegs.Gl.repository.VoeuRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;

@Service
public class VoeuServiceimpl implements VoeuService {
	@Autowired
	private VoeuRepository voeuRepo;

	@Autowired
	private EnseignantRepository ensRepo;

	@Autowired
	private SeanceRepository seanceRepo;

	@Override
	public VoeuSurveillance createVoeu(CreateVoeuDto dto) {
		// 1) Charger enseignant
		Enseignant ens = ensRepo.findById(dto.getEnseignantId())
				.orElseThrow(() -> new IllegalArgumentException("Enseignant introuvable"));

		// 2) Charger séance
		Seance sc = seanceRepo.findById(dto.getSeanceId())
				.orElseThrow(() -> new IllegalArgumentException("Séance introuvable"));

		// 3) Vérifier matière (enseignant mayejemch i3ess fi matiere enseignée)
		boolean contientMatiereEnsignant = sc.getMatieres().stream()
				.map(Matiere::getNom)
				.anyMatch(nom -> ens.getMatieres().stream()
						.map(Matiere::getNom)
						.anyMatch(nom::equals));

		if (contientMatiereEnsignant) {
			throw new IllegalArgumentException("Impossible : séance contient votre matière enseignée");
		}
		// --- CALCUL DE N ---
		// long nbSeancesDeSesMatieres = seanceRepo.findAll().stream()
		// .filter(se -> se.getMatieres().stream()
		// .map(Matiere::getNom)
		// .anyMatch(nom -> ens.getMatieres().stream()
		// .map(Matiere::getNom)
		// .anyMatch(nom::equals)))
		// .count();

		// double N = ens.getGrade().getChargeSurveillance() * 1.5
		// - nbSeancesDeSesMatieres;

		// // --- CALCUL DE M ---
		// double M = sc.getMatieres().stream()
		// .mapToInt(Matiere::getNbpaquet)
		// .sum() * 1.5;

		// // Vérification
		// if (N < M) {
		// throw new IllegalArgumentException(
		// "Impossible de choisir cette séance : N < M (" + N + " < " + M + ")");
		// }

		// 4) Vérifier quota
		// 4) Vérifier quota
		long nbVoeux = voeuRepo.countByEnseignantId(ens.getId());

		// Calculate sessions containing teacher's subjects
		long nbSeancesDeSesMatieres = seanceRepo.findAll().stream()
				.filter(se -> se.getMatieres().stream()
						.map(Matiere::getNom)
						.anyMatch(nom -> ens.getMatieres().stream()
								.map(Matiere::getNom)
								.anyMatch(nom::equals)))
				.count();

		double charge = ens.getGrade().getChargeSurveillance();
		double effectiveQuota = (charge * 1.5) - nbSeancesDeSesMatieres;
		if (effectiveQuota < 0)
			effectiveQuota = 0;

		if (nbVoeux >= effectiveQuota) {
			throw new IllegalArgumentException("Quota hebdomadaire dépassé");
		}

		// 5) Créer voeu
		VoeuSurveillance v = new VoeuSurveillance();
		v.setEnseignant(ens);
		v.setSeance(sc);
		v.setValide(false);
		v.setDateVoeu(LocalDate.now());

		return (voeuRepo.save(v));

	}

	@Transactional
	@Override
	public void deleteVoeu(Long voeuId) {
		VoeuSurveillance v = voeuRepo.findById(voeuId)
				.orElseThrow(() -> new IllegalArgumentException("Voeu introuvable"));

		// Remove from parent collections to maintain consistency and prevent re-save
		if (v.getSeance() != null) {
			v.getSeance().getVoeux().remove(v);
		}
		if (v.getEnseignant() != null) {
			v.getEnseignant().getVoeux().remove(v);
		}

		voeuRepo.delete(v);
	}

	@Override
	public VoeuSurveillance changeVoeu(ChangeVoeuDto dto) {
		// 1) Charger ancien voeu
		VoeuSurveillance oldVoeu = voeuRepo.findById(dto.getVoeuId())
				.orElseThrow(() -> new IllegalArgumentException("Voeu introuvable"));

		Enseignant ens = oldVoeu.getEnseignant();

		// 2) Charger nouvelle séance
		Seance newSc = seanceRepo.findById(dto.getNewSeanceId())
				.orElseThrow(() -> new IllegalArgumentException("Nouvelle séance introuvable"));

		// 3) Vérifier si nouvelle séance contient matière enseignée par le prof
		boolean contientMatiere = newSc.getMatieres().stream()
				.map(Matiere::getNom)
				.anyMatch(n -> ens.getMatieres().stream()
						.map(Matiere::getNom)
						.anyMatch(n::equals));

		if (contientMatiere) {
			throw new IllegalArgumentException(
					"Impossible : la nouvelle séance contient votre matière enseignée");
		}

		// // 4) Condition N & M (même logique que createVoeu)
		// long nbSeancesDeSesMatieres = seanceRepo.findAll().stream()
		// .filter(se -> se.getMatieres().stream()
		// .map(Matiere::getNom)
		// .anyMatch(nom -> ens.getMatieres().stream()
		// .map(Matiere::getNom)
		// .anyMatch(nom::equals)))
		// .count();

		// double N = ens.getGrade().getChargeSurveillance() * 1.5
		// - nbSeancesDeSesMatieres;

		// double M = newSc.getMatieres().stream()
		// .mapToInt(Matiere::getNbpaquet)
		// .sum() * 1.5;

		// if (N < M) {
		// throw new IllegalArgumentException(
		// "Impossible de changer : N < M (" + N + " < " + M + ")");
		// }

		// 5) Optionnel : vérification quota
		// (5alinha si tu veux, sinon nfaskhekha)
		// 5) Vérifier quota (Effective Quota)
		long nbVoeux = voeuRepo.countByEnseignantId(ens.getId());

		// Calculate sessions containing teacher's subjects
		long nbSeancesDeSesMatieres = seanceRepo.findAll().stream()
				.filter(se -> se.getMatieres().stream()
						.map(Matiere::getNom)
						.anyMatch(nom -> ens.getMatieres().stream()
								.map(Matiere::getNom)
								.anyMatch(nom::equals)))
				.count();

		double charge = ens.getGrade().getChargeSurveillance();
		double effectiveQuota = (charge * 1.5) - nbSeancesDeSesMatieres;
		if (effectiveQuota < 0)
			effectiveQuota = 0;

		if (nbVoeux > effectiveQuota) {
			throw new IllegalArgumentException("Quota dépassé");
		}

		// 6) Mise à jour du voeu
		oldVoeu.setSeance(newSc);
		oldVoeu.setValide(false);
		oldVoeu.setDateVoeu(LocalDate.now());

		return (voeuRepo.save(oldVoeu));

	}

	@Override
	public void validateAll(Long enseignantId) {
		Enseignant ens = ensRepo.findById(enseignantId)
				.orElseThrow(() -> new IllegalArgumentException("Enseignant introuvable"));

		List<VoeuSurveillance> voeux = voeuRepo.findByEnseignantId(enseignantId);
		if (voeux.isEmpty()) {
			throw new IllegalArgumentException("Aucun voeu trouvé");
		}

		// 1. Calculate sessions containing teacher's subjects
		long nbSeancesDeSesMatieres = seanceRepo.findAll().stream()
				.filter(se -> se.getMatieres().stream()
						.map(Matiere::getNom)
						.anyMatch(nom -> ens.getMatieres().stream()
								.map(Matiere::getNom)
								.anyMatch(nom::equals)))
				.count();

		// 2. Calculate effective quota
		double charge = ens.getGrade().getChargeSurveillance();
		double effectiveQuota = (charge * 1.5) - nbSeancesDeSesMatieres;

		// Ensure quota is not negative
		if (effectiveQuota < 0)
			effectiveQuota = 0;

		// 3. Validate count
		if (voeux.size() != (int) effectiveQuota) {
			throw new IllegalArgumentException(
					"Validation impossible : Vous devez choisir exactement " + (int) effectiveQuota
							+ " séances (Quota calculé). Actuellement : " + voeux.size());
		}

		for (VoeuSurveillance v : voeux) {
			Seance sc = v.getSeance();
			boolean contientMatiere = sc.getMatieres().stream()
					.map(Matiere::getNom)
					.anyMatch(n -> ens.getMatieres().stream()
							.map(Matiere::getNom)
							.anyMatch(n::equals));

			if (contientMatiere) {
				throw new IllegalArgumentException(
						"Impossible : séance incompatible pour validation : " + sc.getId());
			}
			v.setValide(true);
		}

		voeuRepo.saveAll(voeux);
	}

	@Override
	public List<VoeuSurveillance> getVoeuxByEnseignant(Long enseignantId) {
		return voeuRepo.findByEnseignantId(enseignantId);
	}

	@Override
	public VoeuSurveillance getVoeuById(Long id) {
		return voeuRepo.findById(id)
				.orElseThrow(() -> new IllegalArgumentException("Voeu non trouvé"));
	}

}
