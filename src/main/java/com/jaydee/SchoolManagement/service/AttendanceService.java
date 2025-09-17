package com.jaydee.SchoolManagement.service;

import java.time.LocalDate;
import java.util.List;

import com.jaydee.SchoolManagement.dto.AttendanceRequestDTO;
import com.jaydee.SchoolManagement.dto.AttendanceResponseDTO;
import com.jaydee.SchoolManagement.dto.AttendanceSummaryDTO;
import com.jaydee.SchoolManagement.dto.StudentAttendanceViewDTO;

public interface AttendanceService {
    List<AttendanceResponseDTO> markAttendance(AttendanceRequestDTO request);
    List<AttendanceResponseDTO> getAttendanceByTimeTableAndDate(Long schedule_id, LocalDate date);
    List<StudentAttendanceViewDTO> getStudentAttendance(Long studentId, LocalDate startDate, LocalDate endDate);
    AttendanceSummaryDTO getStudedntAttendanceSummary(Long studentId, LocalDate startDate, LocalDate endDate);
    boolean isAttendanceMarkedForTimeTable(Long schedule_id, LocalDate date);
    
    // New methods using JPA Specifications
//    List<AttendanceResponseDTO> findAttendancesByFilter(AttendanceFilter filter);
//    List<AttendanceResponseDTO> findAttendancesByStudentName(String studentName);
//    List<AttendanceResponseDTO> findAttendancesByDateRange(LocalDate dateFrom, LocalDate dateTo);
//    List<AttendanceResponseDTO> findAttendancesByStatus(String status);
//    List<AttendanceResponseDTO> findPresentAttendances();
//    List<AttendanceResponseDTO> findAbsentAttendances();
//    List<AttendanceResponseDTO> findAttendancesByTeacherName(String teacherName);
//    List<AttendanceResponseDTO> findAttendancesByClassAndDateRange(String className, LocalDate dateFrom, LocalDate dateTo);
} 