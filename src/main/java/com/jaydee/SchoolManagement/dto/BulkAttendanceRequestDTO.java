package com.jaydee.SchoolManagement.dto;

import java.time.LocalDate;
import java.util.List;

import com.jaydee.SchoolManagement.entity.AttendanceStatus;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class BulkAttendanceRequestDTO {
	
	@NotNull(message = "Class ID is required")
	private Long classId;
	
	@NotNull(message = "TimeTable ID is required")
	private Long timeTableId;
	
	@NotNull(message = "Attendance date is required")
	private LocalDate date;
	
	@NotNull(message = "Teacher ID is required")
	private Long teacherId;
	
	@NotEmpty(message = "At least one student attendance is required")
	@Size(max = 100, message = "Cannot process more than 100 students at once")
	@Valid
	private List<StudentAttendanceDTO> studentAttendances;
	
	@Data
	public static class StudentAttendanceDTO {
		
		@NotNull(message = "Student ID is required")
		private Long studentId;
		
		@NotNull(message = "Attendance status is required")
		private AttendanceStatus status;
		
		@Size(max = 500, message = "Remark cannot exceed 500 characters")
		private String remark;
	}
}
