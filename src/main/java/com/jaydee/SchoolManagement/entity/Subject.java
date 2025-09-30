package com.jaydee.SchoolManagement.entity;

import java.time.LocalDateTime;
import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name = "subjects")
public class Subject {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "subject_id")
	private Long subjectId;

	@Column(name = "subject_name")
	private String subjectName;

	@Column(name = "subject_code")
	private String code;

	@ManyToMany(mappedBy = "subjects")
	private Set<Teacher> teachers;

	@ManyToMany(mappedBy = "subjects")
	private Set<ClassEntity> classes;
	
	@OneToMany(mappedBy = "subject")
	private Set<TimeTable> timeTables;

	private LocalDateTime createAt = LocalDateTime.now();

}
