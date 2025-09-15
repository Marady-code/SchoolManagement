package com.jaydee.SchoolManagement.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Pageable;

import com.jaydee.SchoolManagement.dto.AttendanceReportDTO;
import com.jaydee.SchoolManagement.dto.AttendanceRequestDTO;
import com.jaydee.SchoolManagement.dto.AttendanceResponseDTO;
import com.jaydee.SchoolManagement.dto.BulkAttendanceRequestDTO;
import com.jaydee.SchoolManagement.entity.AttendanceStatus;
import com.jaydee.SchoolManagement.specification.AttendanceFilter;
import com.jaydee.SchoolManagement.util.PageResponse;

public interface AttendanceService {
    
    // Basic CRUD Operations
    AttendanceResponseDTO markAttendance(AttendanceRequestDTO requestDTO);
    AttendanceResponseDTO getAttendanceById(Long id);
    AttendanceResponseDTO updateAttendance(Long id, AttendanceRequestDTO requestDTO);
    void deleteAttendance(Long id);
    void softDeleteAttendance(Long id);
    
    // Bulk Operations
    List<AttendanceResponseDTO> markBulkAttendance(BulkAttendanceRequestDTO requestDTO);
    List<AttendanceResponseDTO> markWholeClassAttendance(Long classId, Long timeTableId, LocalDate date, Long teacherId, AttendanceStatus defaultStatus);
    
    // Query Operations
    List<AttendanceResponseDTO> getAllAttendances();
    PageResponse<AttendanceResponseDTO> getAllAttendancesPaginated(Pageable pageable);
    
    // Student-based queries
    List<AttendanceResponseDTO> getAttendanceByStudentId(Long studentId);
    PageResponse<AttendanceResponseDTO> getAttendanceByStudentIdPaginated(Long studentId, Pageable pageable);
    List<AttendanceResponseDTO> getAttendanceByStudentFullName(String fullName);
    
    // Class-based queries
    List<AttendanceResponseDTO> getAttendanceByClassId(Long classId);
    List<AttendanceResponseDTO> getAttendanceByClassName(String className);
    List<AttendanceResponseDTO> getAttendanceByClassNameAndDate(String className, LocalDate date);
    PageResponse<AttendanceResponseDTO> getAttendanceByClassIdPaginated(Long classId, Pageable pageable);
    
    // TimeTable-based queries
    List<AttendanceResponseDTO> getAttendanceByTimeTableId(Long timeTableId);
    List<AttendanceResponseDTO> getAttendanceByTimeTableAndDate(Long timeTableId, LocalDate date);
    
    // Teacher-based queries
    List<AttendanceResponseDTO> getAttendanceByTeacherId(Long teacherId);
    List<AttendanceResponseDTO> getAttendanceByTeacherFullName(String fullName);
    PageResponse<AttendanceResponseDTO> getAttendanceByTeacherIdPaginated(Long teacherId, Pageable pageable);
    
    // Date-based queries
    List<AttendanceResponseDTO> getAttendanceByDate(LocalDate date);
    List<AttendanceResponseDTO> getAttendanceByDateRange(LocalDate dateFrom, LocalDate dateTo);
    PageResponse<AttendanceResponseDTO> getAttendanceByDateRangePaginated(LocalDate dateFrom, LocalDate dateTo, Pageable pageable);
    
    // Status-based queries
    List<AttendanceResponseDTO> getAttendanceByStatus(AttendanceStatus status);
    List<AttendanceResponseDTO> getPresentAttendances();
    List<AttendanceResponseDTO> getAbsentAttendances();
    List<AttendanceResponseDTO> getLateAttendances();
    List<AttendanceResponseDTO> getExcusedAttendances();
    PageResponse<AttendanceResponseDTO> getAttendanceByStatusPaginated(AttendanceStatus status, Pageable pageable);
    
    // Advanced filtering with JPA Specifications
    List<AttendanceResponseDTO> findAttendancesByFilter(AttendanceFilter filter);
    PageResponse<AttendanceResponseDTO> findAttendancesByFilterPaginated(AttendanceFilter filter, Pageable pageable);
    
    // Simple Reporting
    AttendanceReportDTO generateClassAttendanceReport(Long classId, LocalDate reportDate);
    AttendanceReportDTO generateSessionAttendanceReport(Long classId, String sessionOrSemester, LocalDate dateFrom, LocalDate dateTo);
    AttendanceReportDTO generateDailyAttendanceReport(Long classId, LocalDate reportDate);
    
    // Statistics methods
    Long getTotalAttendanceCount();
    Long getAttendanceCountByStudent(Long studentId, LocalDate dateFrom, LocalDate dateTo);
    Long getAttendanceCountByClass(Long classId, LocalDate dateFrom, LocalDate dateTo);
    Long getAttendanceCountByStatus(AttendanceStatus status, LocalDate dateFrom, LocalDate dateTo);
    Long getAttendanceCountByStudentAndStatus(Long studentId, AttendanceStatus status, LocalDate dateFrom, LocalDate dateTo);
    Long getAttendanceCountByClassAndStatus(Long classId, AttendanceStatus status, LocalDate dateFrom, LocalDate dateTo);
    
    // Percentage calculations
    Double getAttendancePercentage(Long studentId, LocalDate dateFrom, LocalDate dateTo);
    Double getClassAttendancePercentage(Long classId, LocalDate dateFrom, LocalDate dateTo);
    Double getPresentPercentage(Long studentId, LocalDate dateFrom, LocalDate dateTo);
    Double getAbsentPercentage(Long studentId, LocalDate dateFrom, LocalDate dateTo);
    
    // Validation and business logic
    boolean isAttendanceAlreadyMarked(Long studentId, Long timeTableId, LocalDate date);
    boolean canMarkAttendance(Long studentId, Long timeTableId, LocalDate date);
    void validateAttendanceRequest(AttendanceRequestDTO requestDTO);
    void validateBulkAttendanceRequest(BulkAttendanceRequestDTO requestDTO);
    
    // Export functionality
    List<AttendanceResponseDTO> exportAttendanceData(AttendanceFilter filter);
} 