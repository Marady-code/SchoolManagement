package com.jaydee.SchoolManagement.dto;

import java.time.LocalDate;
import java.util.List;

import lombok.Data;

@Data
public class AttendanceReportDTO {
	
	// Header Information
	private String reportTitle; // e.g., "Session Attendance Report" or "Daily Attendance Report"
	private String sessionOrSemester;
	private String className;
	private String subjectName;
	private String teacherName;
	private LocalDate reportDate; // For daily reports
	private LocalDate dateFrom; // For session reports
	private LocalDate dateTo; // For session reports
	
	// Student Attendance Summary
	private List<StudentAttendanceSummaryDTO> studentSummaries;
	
	@Data
	public static class StudentAttendanceSummaryDTO {
		private Long studentId;
		private String studentName;
		private String className;
		private Long totalDays; // Total days in report period
		private Long presentCount;
		private Long absentCount;
		private Long lateCount;
		private Long permissionCount; // Permission count
		private Long excusedCount;
		
		// Helper method to calculate attendance percentage
		public Double getAttendancePercentage() {
			Long total = presentCount + absentCount + lateCount + excusedCount + permissionCount;
			if (total != null && total > 0) {
				return ((double) (presentCount + lateCount) / total) * 100;
			}
			return 0.0;
		}
		
		// Helper method to calculate effective absent count (including permission conversion)
		public Long getEffectiveAbsentCount() {
			Long effectiveAbsent = absentCount != null ? absentCount : 0L;
			Long permission = permissionCount != null ? permissionCount : 0L;
			// Convert every 2 permissions to 1 absent
			Long convertedAbsent = permission / 2;
			return effectiveAbsent + convertedAbsent;
		}
	}
}
