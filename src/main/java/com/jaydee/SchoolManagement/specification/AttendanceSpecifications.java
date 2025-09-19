package com.jaydee.SchoolManagement.specification;

import org.springframework.data.jpa.domain.Specification;

import com.jaydee.SchoolManagement.entity.Attendance;
import com.jaydee.SchoolManagement.entity.AttendanceRecord;
import com.jaydee.SchoolManagement.entity.AttendanceStatus;

import java.time.LocalDateTime;

public class AttendanceSpecifications {

    public static Specification<Attendance> byTeacherId(Long teacherId) {
        return (root, query, cb) -> {
            if (teacherId == null) return null;
            return cb.equal(root.get("teacher").get("id"), teacherId);
        };
    }

    public static Specification<Attendance> byTimeTableId(Long timeTableId) {
        return (root, query, cb) -> {
            if (timeTableId == null) return null;
            return cb.equal(root.get("timeTable").get("id"), timeTableId);
        };
    }

    public static Specification<Attendance> byDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return (root, query, cb) -> {
            if (startDate == null || endDate == null) return null;
            return cb.between(root.get("attendanceDate"), startDate, endDate);
        };
    }

    public static Specification<Attendance> isSubmitted(Boolean submitted) {
        return (root, query, cb) -> {
            if (submitted == null) return null;
            return cb.equal(root.get("isSubmitted"), submitted);
        };
    }
}

class AttendanceRecordSpecifications {

    public static Specification<AttendanceRecord> byStudentId(Long studentId) {
        return (root, query, cb) -> {
            if (studentId == null) return null;
            return cb.equal(root.get("student").get("id"), studentId);
        };
    }

    public static Specification<AttendanceRecord> byStatus(AttendanceStatus status) {
        return (root, query, cb) -> {
            if (status == null) return null;
            return cb.equal(root.get("status"), status);
        };
    }

    public static Specification<AttendanceRecord> byDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return (root, query, cb) -> {
            if (startDate == null || endDate == null) return null;
            return cb.between(root.get("attendance").get("attendanceDate"), startDate, endDate);
        };
    }
}