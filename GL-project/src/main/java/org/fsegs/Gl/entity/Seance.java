package org.fsegs.Gl.entity;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonManagedReference;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
public class Seance {
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	@Column(nullable = false)
	private long id;
	@Column(nullable = false)
	private LocalDate date;

	@OneToMany(mappedBy = "seance", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
	@JsonManagedReference
	private Set<Matiere> matieres = new HashSet<>();

	@OneToMany(mappedBy = "seance", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
	private Set<VoeuSurveillance> voeux = new HashSet<>();
	@ManyToOne
	@JoinColumn(name = "horaire_id")
	private Horaire horaire;

	public int getNbVoeux() {
		return voeux != null ? voeux.size() : 0;
	}

}
