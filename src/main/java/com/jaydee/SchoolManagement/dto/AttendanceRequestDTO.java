package com.jaydee.SchoolManagement.dto;

import java.time.LocalDate;
import java.util.List;

import lombok.Data;

@Data
public class AttendanceRequestDTO {
	
	private Long timetableId;
	private LocalDate attendanceDate;
	private List<StudentAttendanceDTO> studentAttendances;
}
