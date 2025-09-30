package com.jaydee.SchoolManagement.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Entity
@Table(name = "teachers")
public class Teacher {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "teacher_id")
	private Long teacherId;
	
	private String firstName;
	
	private String lastName;
	
	@OneToOne
	@JoinColumn(name = "user_id")
	private User user;
	
	@Enumerated(EnumType.STRING)
	private GenderEnum gender;
	
	@Size(min = 9, max = 10, message = "phone number must be between from 9 to 10 numbers")
	private String phone_number;
	
	private LocalDate date_of_birth;
	
	private String place_of_birth;
	
	private String current_place;
	
	private String specialization;
	
	private LocalDate hire_date;
	
	private long salary;

	@ManyToMany
	@JoinTable(
			name = "teacher_subjects",
			joinColumns = @JoinColumn(name = "teacher_id"),
			inverseJoinColumns = @JoinColumn(name = "subject_id"))
	private Set<Subject> subjects;
	
	@OneToMany(mappedBy = "teacher")
	private List<TimeTable> timeTables;
 	
	private LocalDateTime createAt = LocalDateTime.now();
	
	@ManyToMany
	@JoinTable(
			name = "teacher_classes",
			joinColumns = @JoinColumn(name = "teacher_id"),
			inverseJoinColumns = @JoinColumn(name = "class_id"))
	private List<ClassEntity> teachingClasses;
	
	@OneToMany(mappedBy = "recordedBy")
	private List<Attendance> recordedAttendances;
}
