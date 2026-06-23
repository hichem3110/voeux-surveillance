package org.fsegs.Gl.entity;

import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of= {"id"})
public class Grade {
	@Id
	@GeneratedValue
	private long id;
	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private EmployeGrade grade;
	@Column(nullable = false)
	private int chargeSurveillance;
	@OneToMany(mappedBy = "grade",fetch =FetchType.EAGER)
	@JsonIgnore
	private Set<Enseignant> lesEnseignant;
	
	
	
}
