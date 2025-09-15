package com.jaydee.SchoolManagement.entity;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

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
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Entity
@Table(name = "schedules")
public class TimeTable {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "schedule_id")
	private Long scheduleId;
	
	@Enumerated(EnumType.STRING)
	@NotNull(message = "Day of week is required")
	private DayOfWeek dayOfWeek;
	
	@Column(name = "start_time", nullable = false)
	@NotNull(message = "Start time is required")
	private LocalTime startTime;
	
	@Column(name = "end_time", nullable = false)
	@NotNull(message = "End time is required")
	private LocalTime endTime;
	
	@Column(name = "room_number")
	private String roomNumber;
	
	@Column(nullable = false)
	@NotNull(message = "Semester is required")
	private String semester;
	
	@Column(name = "is_active", nullable = false)
	private Boolean isActive = true;
	
	@ManyToOne(fetch = jakarta.persistence.FetchType.LAZY)
	@JoinColumn(name = "teacher_id", nullable = false)
	@NotNull(message = "Teacher is required")
	private Teacher teacher;
	
	@ManyToOne(fetch = jakarta.persistence.FetchType.LAZY)
	@JoinColumn(name = "subject_id", nullable = false)
	@NotNull(message = "Subject is required")
	private Subject subject;
	
	@ManyToOne(fetch = jakarta.persistence.FetchType.LAZY)
	@JoinColumn(name = "class_id", nullable = false)
	@NotNull(message = "Class is required")
	private ClassEntity classEntity;
	
	@OneToMany(mappedBy = "timeTable")
	@JsonIgnore
	private List<Attendance> attendances;
	
	@Column(name = "created_at", nullable = false, updatable = false)
	private LocalDateTime createdAt = LocalDateTime.now();
	
	@Column(name = "updated_at")
	private LocalDateTime updatedAt;
	
	@Column(name = "is_deleted", nullable = false)
	private Boolean isDeleted = false;
	
	// Helper methods
	public String getFormattedTime() {
		return startTime + " - " + endTime;
	}
	
	public String getFullScheduleInfo() {
		return dayOfWeek + " " + getFormattedTime() + " (" + subject.getSubjectName() + ")";
	}
}
