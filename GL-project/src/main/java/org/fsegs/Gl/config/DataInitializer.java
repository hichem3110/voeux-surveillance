package org.fsegs.Gl.config;

import org.fsegs.Gl.entity.*;
import org.fsegs.Gl.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initData(
            EnseignantRepository enseignantRepository,
            GradeRepository gradeRepository,
            MatiereRepository matiereRepository,
            HoraireRepository horaireRepository,
            SeanceRepository seanceRepository,
            VoeuRepository voeuRepository) {

        return args -> {
            // Only initialize if no data exists
            if (gradeRepository.count() == 0) {
                // Create grades
                Grade assistant = new Grade();
                assistant.setGrade(EmployeGrade.Assistant);
                assistant.setChargeSurveillance(4);
                assistant = gradeRepository.save(assistant);

                Grade maitreAssistant = new Grade();
                maitreAssistant.setGrade(EmployeGrade.MaitreAssistant);
                maitreAssistant.setChargeSurveillance(6);
                maitreAssistant = gradeRepository.save(maitreAssistant);

                Grade prof = new Grade();
                prof.setGrade(EmployeGrade.Prof);
                prof.setChargeSurveillance(8);
                prof = gradeRepository.save(prof);

                Grade maitreConference = new Grade();
                maitreConference.setGrade(EmployeGrade.MaitreConference);
                maitreConference.setChargeSurveillance(6);
                maitreConference = gradeRepository.save(maitreConference);

                // Create teachers
                Enseignant enseignant1 = new Enseignant();
                enseignant1.setNom("ali");
                enseignant1.setPrenom("ali");
                enseignant1.setEmail("ali.ali@gmail.com");
                enseignant1.setMdp("aaa");
                enseignant1.setTel("12345678");
                enseignant1.setGrade(prof);
                enseignant1 = enseignantRepository.save(enseignant1);

                Enseignant enseignant2 = new Enseignant();
                enseignant2.setNom("mohamed");
                enseignant2.setPrenom("Mohamed");
                enseignant2.setEmail("mohamed.mohamed@gmail.com");
                enseignant2.setMdp("aaa");
                enseignant2.setTel("87654321");
                enseignant2.setGrade(maitreConference);
                enseignant2 = enseignantRepository.save(enseignant2);

                Enseignant enseignant3 = new Enseignant();
                enseignant3.setNom("ahmed");
                enseignant3.setPrenom("Ahmed");
                enseignant3.setEmail("ahmed.ahmed@gmail.com");
                enseignant3.setMdp("aaa");
                enseignant3.setTel("11223344");
                enseignant3.setGrade(assistant);
                enseignant3 = enseignantRepository.save(enseignant3);

                Enseignant enseignant4 = new Enseignant();
                enseignant4.setNom("bennani");
                enseignant4.setPrenom("Fatima");
                enseignant4.setEmail("fatima.bennani@gmail.com");
                enseignant4.setMdp("aaa");
                enseignant4.setTel("22334455");
                enseignant4.setGrade(maitreAssistant);
                enseignant4 = enseignantRepository.save(enseignant4);

                Enseignant enseignant5 = new Enseignant();
                enseignant5.setNom("alami");
                enseignant5.setPrenom("Youssef");
                enseignant5.setEmail("youssef.alami@gmail.com");
                enseignant5.setMdp("aaa");
                enseignant5.setTel("33445566");
                enseignant5.setGrade(prof);
                enseignant5 = enseignantRepository.save(enseignant5);

                Enseignant enseignant6 = new Enseignant();
                enseignant6.setNom("idrissi");
                enseignant6.setPrenom("Sara");
                enseignant6.setEmail("sara.idrissi@gmail.com");
                enseignant6.setMdp("aaa");
                enseignant6.setTel("44556677");
                enseignant6.setGrade(maitreConference);
                enseignant6 = enseignantRepository.save(enseignant6);

                Enseignant enseignant7 = new Enseignant();
                enseignant7.setNom("tazi");
                enseignant7.setPrenom("Hassan");
                enseignant7.setEmail("hassan.tazi@gmail.com");
                enseignant7.setMdp("aaa");
                enseignant7.setTel("55667788");
                enseignant7.setGrade(assistant);
                enseignant7 = enseignantRepository.save(enseignant7);

                Enseignant enseignant8 = new Enseignant();
                enseignant8.setNom("elidrissi");
                enseignant8.setPrenom("Nadia");
                enseignant8.setEmail("nadia.elidrissi@gmail.com");
                enseignant8.setMdp("aaa");
                enseignant8.setTel("66778899");
                enseignant8.setGrade(maitreAssistant);
                enseignant8 = enseignantRepository.save(enseignant8);

                // Create schedules
                Horaire matin = new Horaire();
                matin.setHDebut(LocalTime.of(8, 0));
                matin.setHFin(LocalTime.of(10, 0));
                matin = horaireRepository.save(matin);

                Horaire midi = new Horaire();
                midi.setHDebut(LocalTime.of(11, 0));
                midi.setHFin(LocalTime.of(13, 0));
                midi = horaireRepository.save(midi);

                Horaire apresMidi = new Horaire();
                apresMidi.setHDebut(LocalTime.of(14, 0));
                apresMidi.setHFin(LocalTime.of(16, 0));
                apresMidi = horaireRepository.save(apresMidi);

                // Generate sessions for the week (Monday to Saturday)
                LocalDate monday = LocalDate.now().with(java.time.DayOfWeek.MONDAY);
                LocalDate tuesday = monday.plusDays(1);
                LocalDate wednesday = monday.plusDays(2);
                LocalDate thursday = monday.plusDays(3);
                LocalDate friday = monday.plusDays(4);
                LocalDate saturday = monday.plusDays(5);

                // Monday sessions
                Seance mondayMatin = seanceRepository.save(createSeance(monday, matin));
                Seance mondayMidi = seanceRepository.save(createSeance(monday, midi));
                Seance mondayApresMidi = seanceRepository.save(createSeance(monday, apresMidi));

                // Tuesday sessions
                Seance tuesdayMatin = seanceRepository.save(createSeance(tuesday, matin));
                Seance tuesdayMidi = seanceRepository.save(createSeance(tuesday, midi));
                Seance tuesdayApresMidi = seanceRepository.save(createSeance(tuesday, apresMidi));

                // Wednesday sessions
                Seance wednesdayMatin = seanceRepository.save(createSeance(wednesday, matin));
                Seance wednesdayMidi = seanceRepository.save(createSeance(wednesday, midi));
                Seance wednesdayApresMidi = seanceRepository.save(createSeance(wednesday, apresMidi));

                // Thursday sessions
                Seance thursdayMatin = seanceRepository.save(createSeance(thursday, matin));
                Seance thursdayMidi = seanceRepository.save(createSeance(thursday, midi));
                Seance thursdayApresMidi = seanceRepository.save(createSeance(thursday, apresMidi));

                // Friday sessions
                Seance fridayMatin = seanceRepository.save(createSeance(friday, matin));
                Seance fridayMidi = seanceRepository.save(createSeance(friday, midi));
                Seance fridayApresMidi = seanceRepository.save(createSeance(friday, apresMidi));

                // Saturday sessions
                Seance saturdayMatin = seanceRepository.save(createSeance(saturday, matin));
                Seance saturdayMidi = seanceRepository.save(createSeance(saturday, midi));
                Seance saturdayApresMidi = seanceRepository.save(createSeance(saturday, apresMidi));

                // Create subjects and link to sessions
                Matiere matiere1 = matiereRepository.save(createMatiere("ISI", 10, mondayMatin));
                Matiere matiere2 = matiereRepository.save(createMatiere("Laravel", 10, mondayMidi));
                Matiere matiere3 = matiereRepository.save(createMatiere("Genie Logiciel", 10, tuesdayMatin));
                Matiere matiere4 = matiereRepository.save(createMatiere("Conception", 8, tuesdayMidi));
                Matiere matiere5 = matiereRepository.save(createMatiere("Base de Données", 12, wednesdayMatin));
                Matiere matiere6 = matiereRepository.save(createMatiere("Réseaux", 10, wednesdayMidi));
                Matiere matiere7 = matiereRepository.save(createMatiere("Algorithmes", 15, thursdayMatin));
                Matiere matiere8 = matiereRepository
                        .save(createMatiere("Systèmes d'Exploitation", 10, thursdayApresMidi));
                Matiere matiere9 = matiereRepository.save(createMatiere("Intelligence Artificielle", 12, fridayMatin));
                Matiere matiere10 = matiereRepository.save(createMatiere("Sécurité Informatique", 3, fridayMidi));
                Matiere matiere11 = matiereRepository.save(createMatiere("Programmation Web", 8, wednesdayApresMidi));
                Matiere matiere12 = matiereRepository.save(createMatiere("Mathématiques", 15, thursdayMidi));
                Matiere matiere13 = matiereRepository
                        .save(createMatiere("Architecture des Ordinateurs", 10, fridayApresMidi));
                Matiere matiere14 = matiereRepository.save(createMatiere("Machine Learning", 8, saturdayMidi));
                Matiere matiere15 = matiereRepository.save(createMatiere("Projet Fin d'Études", 6, saturdayApresMidi));

                // Link subjects to sessions
                linkMatiereToSeance(mondayMatin, matiere1, seanceRepository);
                linkMatiereToSeance(mondayMidi, matiere2, seanceRepository);
                linkMatiereToSeance(tuesdayMatin, matiere3, seanceRepository);
                linkMatiereToSeance(tuesdayMidi, matiere4, seanceRepository);
                linkMatiereToSeance(wednesdayMatin, matiere5, seanceRepository);
                linkMatiereToSeance(wednesdayMidi, matiere6, seanceRepository);
                linkMatiereToSeance(thursdayMatin, matiere7, seanceRepository);
                linkMatiereToSeance(thursdayApresMidi, matiere8, seanceRepository);
                linkMatiereToSeance(fridayMatin, matiere9, seanceRepository);
                linkMatiereToSeance(fridayMidi, matiere10, seanceRepository);
                linkMatiereToSeance(wednesdayApresMidi, matiere11, seanceRepository);
                linkMatiereToSeance(thursdayMidi, matiere12, seanceRepository);
                linkMatiereToSeance(fridayApresMidi, matiere13, seanceRepository);
                linkMatiereToSeance(saturdayMidi, matiere14, seanceRepository);
                linkMatiereToSeance(saturdayApresMidi, matiere15, seanceRepository);

                // Assign subjects to teachers
                Set<Matiere> aliMatieres = new HashSet<>();
                aliMatieres.add(matiere1); // ISI
                aliMatieres.add(matiere2); // Laravel
                aliMatieres.add(matiere5); // Base de Données
                enseignant1.setMatieres(aliMatieres);
                enseignantRepository.save(enseignant1);

                Set<Matiere> mohamedMatieres = new HashSet<>();
                mohamedMatieres.add(matiere3); // Genie Logiciel
                mohamedMatieres.add(matiere4); // Conception
                mohamedMatieres.add(matiere7); // Algorithmes
                enseignant2.setMatieres(mohamedMatieres);
                enseignantRepository.save(enseignant2);

                Set<Matiere> fatimaMatieres = new HashSet<>();
                fatimaMatieres.add(matiere6); // Réseaux
                fatimaMatieres.add(matiere10); // Sécurité Informatique
                fatimaMatieres.add(matiere1); // ISI
                enseignant4.setMatieres(fatimaMatieres);
                enseignantRepository.save(enseignant4);

                Set<Matiere> youssefMatieres = new HashSet<>();
                youssefMatieres.add(matiere8); // Systèmes d'Exploitation
                youssefMatieres.add(matiere9); // Intelligence Artificielle
                enseignant5.setMatieres(youssefMatieres);
                enseignantRepository.save(enseignant5);

                Set<Matiere> saraMatieres = new HashSet<>();
                saraMatieres.add(matiere4); // Conception
                saraMatieres.add(matiere5); // Base de Données
                enseignant6.setMatieres(saraMatieres);
                enseignantRepository.save(enseignant6);

                Set<Matiere> nadiaMatieres = new HashSet<>();
                nadiaMatieres.add(matiere3); // Genie Logiciel
                nadiaMatieres.add(matiere2); // Laravel
                enseignant8.setMatieres(nadiaMatieres);
                enseignantRepository.save(enseignant8);

                // Add surveillance wishes for ahmed
                voeuRepository.save(createVoeu(enseignant3, wednesdayMidi, false));
                voeuRepository.save(createVoeu(enseignant3, thursdayApresMidi, true));
                voeuRepository.save(createVoeu(enseignant3, fridayMidi, false));
                voeuRepository.save(createVoeu(enseignant3, mondayApresMidi, false));
            }
        };
    }

    private Seance createSeance(LocalDate date, Horaire horaire) {
        Seance seance = new Seance();
        seance.setDate(date);
        seance.setHoraire(horaire);
        return seance;
    }

    private Matiere createMatiere(String nom, int nbpaquet, Seance seance) {
        Matiere matiere = new Matiere();
        matiere.setNom(nom);
        matiere.setNbpaquet(nbpaquet);
        matiere.setSeance(seance);
        return matiere;
    }

    private void linkMatiereToSeance(Seance seance, Matiere matiere, SeanceRepository seanceRepository) {
        seance.setMatieres(new HashSet<>(Arrays.asList(matiere)));
        seanceRepository.save(seance);
    }

    private VoeuSurveillance createVoeu(Enseignant enseignant, Seance seance, boolean valide) {
        VoeuSurveillance voeu = new VoeuSurveillance();
        voeu.setEnseignant(enseignant);
        voeu.setSeance(seance);
        voeu.setValide(valide);
        voeu.setDateVoeu(LocalDate.now());
        return voeu;
    }
}