package com.jaydee.SchoolManagement.dto;

import lombok.Data;

@Data
public class AttendanceSummaryDTO {

	private int totalPresent;
	private int totalLate;
	private int totalAbsent;
	private int totalPermission;
	private double attendancePercentage;
}
