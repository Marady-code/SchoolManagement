package com.jaydee.SchoolManagement.dto;

import java.time.LocalDate;

import com.jaydee.SchoolManagement.entity.AttendanceStatus;

import lombok.Data;

@Data
public class StudentAttendanceViewDTO {

	private LocalDate attendanceDate;
	private AttendanceStatus status;
	private String subjectName;
	private String className;
	private String teacherName;
	private String remarks;
}
