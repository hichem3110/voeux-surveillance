package org.fsegs.Gl.entity;

import java.time.LocalTime;
import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = { "id" })
@Setter
@Getter
public class Horaire {
	@Id
	@GeneratedValue
	private long id;
	private LocalTime hDebut;
	private LocalTime hFin;
	@OneToMany(mappedBy = "horaire")
	@com.fasterxml.jackson.annotation.JsonIgnore
	private Set<Seance> seances = new HashSet<>();

}
