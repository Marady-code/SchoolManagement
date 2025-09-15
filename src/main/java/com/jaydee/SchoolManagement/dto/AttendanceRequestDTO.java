package com.jaydee.SchoolManagement.dto;

import java.time.LocalDate;

import com.jaydee.SchoolManagement.entity.AttendanceStatus;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class AttendanceRequestDTO {
	
	@NotNull(message = "Student ID is required")
	private Long studentId;	
	
	@NotNull(message = "Class ID is required")
	private Long classId;
	
	@NotNull(message = "TimeTable ID is required")
	private Long timeTableId;
	
	@NotNull(message = "Attendance date is required")
	private LocalDate date;
	
	@NotNull(message = "Attendance status is required")
	private AttendanceStatus status;
	
	@Size(max = 500, message = "Remark cannot exceed 500 characters")
	private String remark;
	
	@NotNull(message = "Teacher ID is required")
	private Long teacherId;
}
