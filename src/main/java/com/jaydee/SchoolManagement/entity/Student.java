package com.jaydee.SchoolManagement.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Entity
@Table(name = "students")
//@JsonIgnoreProperties("studentAttendance")
public class Student {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "student_id")
	private Long studentId;
	
	@OneToOne
	@JoinColumn(name = "user_id")
	private User user;

	private String firstName;

	private String lastName;

	@Enumerated(EnumType.STRING)
	private GenderEnum gender;

	@Size(min = 9, max = 10, message = "phone number must be between from 9 to 10 numbers")
	private String phone_number;

	private LocalDate date_of_birth;

	private String place_of_birth;

	private String current_place;

	@Size(min = 9, max = 10, message = "phone number must be between from 9 to 10 numbers")
	private String emergencyPhone;
	
	private LocalDate enrollmentDate;

	@ManyToOne
	@JoinColumn(name = "class_id")
	private ClassEntity studentClass;

	@OneToMany(mappedBy = "student")
	private List<Attendance> studentAttendances;
	
//	@OneToMany
//	private List<TimeTable> timeTables;

	private LocalDateTime createAt = LocalDateTime.now();
}
