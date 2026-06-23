package org.fsegs.Gl.repository;

import java.time.LocalDate;
import java.util.List;

import org.fsegs.Gl.entity.Seance;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SeanceRepository extends JpaRepository<Seance, Long> {
	List<Seance> findByDateBetween(LocalDate start, LocalDate end);

}
