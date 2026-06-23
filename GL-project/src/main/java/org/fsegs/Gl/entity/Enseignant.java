package org.fsegs.Gl.entity;

import java.util.HashSet;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonManagedReference;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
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
@Getter
@Setter
public class Enseignant {
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long id;
	@Column(nullable = false)
	private String nom;
	@Column(nullable = false)
	private String prenom;
	@Column(length = 8)
	private String tel;
	@Column(nullable = false, unique = true)
	private String email;
	@Column
	private String mdp;
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "id_grade")
	private Grade grade;
	@ManyToMany(fetch = FetchType.EAGER)
	@JoinTable(name = "enseignant_matiere", joinColumns = @JoinColumn(name = "enseignant_id"), inverseJoinColumns = @JoinColumn(name = "matiere_id"))
	@JsonManagedReference
	private Set<Matiere> matieres = new HashSet<>();
	@OneToMany(mappedBy = "enseignant", fetch = FetchType.EAGER)
	@com.fasterxml.jackson.annotation.JsonIgnore
	private Set<VoeuSurveillance> voeux = new HashSet<>();

}
