package org.fsegs.Gl.repository;

import java.util.List;

import org.fsegs.Gl.entity.VoeuSurveillance;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VoeuRepository extends JpaRepository<VoeuSurveillance, Long> {
	List<VoeuSurveillance> findByEnseignantId(Long enseignantId);
    long countByEnseignantId(Long enseignantId);

}
