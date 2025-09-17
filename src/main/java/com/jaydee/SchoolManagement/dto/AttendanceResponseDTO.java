package com.jaydee.SchoolManagement.dto;

import java.time.LocalDate;

import com.jaydee.SchoolManagement.entity.AttendanceStatus;

import lombok.Data;

@Data
public class AttendanceResponseDTO {

	private AttendanceStatus status;
	private LocalDate attendanceDate;
	private Long studentId;
	private String studentName;
	private String className;
	private String subjectName;
	private Long timetableId;
	private String remarks;
	
//	private String teacherName;
}
