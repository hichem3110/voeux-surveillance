package org.fsegs.Gl.repository;

import java.util.Optional;

import org.fsegs.Gl.entity.Enseignant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;


public interface EnseignantRepository extends JpaRepository<Enseignant, Long> {
	Optional<Enseignant>  findByEmail(String email);
	@Query("SELECT e FROM Enseignant e " +
		       "LEFT JOIN FETCH e.grade " +
		       "LEFT JOIN FETCH e.matieres " +
		       "WHERE e.id = :id")
		Optional<Enseignant> findByIdWithRelations(@Param("id") Long id);
}
