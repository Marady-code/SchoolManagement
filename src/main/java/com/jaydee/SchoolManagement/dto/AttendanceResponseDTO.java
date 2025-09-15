package com.jaydee.SchoolManagement.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.jaydee.SchoolManagement.entity.AttendanceStatus;

import lombok.Data;

@Data
public class AttendanceResponseDTO {

	private Long attendanceId;
	private Long studentId;
	private String studentName;
	private Long classId;
	private String className;
	private Long timeTableId;
	private String subjectName;
	private String subjectCode;
	private String dayOfWeek;
	private String timeSlot;
	private Long teacherId;
	private String teacherName;
	private LocalDate date;
	private AttendanceStatus status;
	private String remark;
	private LocalDateTime markedAt;
	private LocalDateTime createdAt;
	private LocalDateTime updatedAt;
	private Boolean isPresent;
	private Boolean isLate;
	private Boolean isExcused;
	private Boolean isAbsent;
	private Boolean isPermission;
	
	// Helper methods for status display
	public String getStatusDisplay() {
		if (status == null) return null;
		return status.name().charAt(0) + status.name().substring(1).toLowerCase();
	}
	
	public String getStudentFullName() {
		if (studentName == null) return null;
		return studentName;
	}
	
	public String getTeacherFullName() {
		if (teacherName == null) return null;
		return teacherName;
	}
	
	public String getTimeTableInfo() {
		if (dayOfWeek != null && timeSlot != null && subjectName != null) {
			return dayOfWeek + " " + timeSlot + " (" + subjectName + ")";
		}
		return null;
	}
}
