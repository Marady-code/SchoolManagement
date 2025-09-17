package com.jaydee.SchoolManagement.specification;

import java.time.LocalDate;

import org.springframework.data.jpa.domain.Specification;

import com.jaydee.SchoolManagement.entity.Attendance;

public class AttSpec {
	public static Specification<Attendance> hasStudentId(Long studentId) {
		return (root, query, criteriaBuilder) -> studentId == null ? null
				: criteriaBuilder.equal(root.get("student").get("id"), studentId);
	}

	public static Specification<Attendance> hasDateBetween(LocalDate startDate, LocalDate endDate) {
		return (root, query, criteriaBuilder) -> {
			if (startDate == null && endDate == null)
				return null;
			if (startDate == null)
				return criteriaBuilder.lessThanOrEqualTo(root.get("attendanceDate"), endDate);
			if (endDate == null)
				return criteriaBuilder.greaterThanOrEqualTo(root.get("attendanceDate"), startDate);
			return criteriaBuilder.between(root.get("attendanceDate"), startDate, endDate);
		};
	}

	public static Specification<Attendance> hasClassId(Long classId) {
		return (root, query, criteriaBuilder) -> classId == null ? null
				: criteriaBuilder.equal(root.get("timeTable").get("classEntity").get("id"), classId);
	}
}
