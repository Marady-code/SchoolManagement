package com.jaydee.SchoolManagement.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.jaydee.SchoolManagement.entity.Attendance;
import com.jaydee.SchoolManagement.entity.AttendanceStatus;

@Repository
public interface AttendanceRepository extends JpaRepository<Attendance, Long>, JpaSpecificationExecutor<Attendance> {
    
    // Basic finder methods
    List<Attendance> findByStudentStudentId(Long studentId);
    List<Attendance> findByClassEntityClassId(Long classId);
    List<Attendance> findByTimeTableScheduleId(Long timeTableId);
    List<Attendance> findByRecordByTeacherId(Long teacherId);
    
    // Date-based queries
    List<Attendance> findByDate(LocalDate date);
    List<Attendance> findByDateBetween(LocalDate startDate, LocalDate endDate);
    List<Attendance> findByDateAndClassEntityClassId(LocalDate date, Long classId);
    List<Attendance> findByDateAndTimeTableScheduleId(LocalDate date, Long timeTableId);
    
    // Status-based queries
    List<Attendance> findByStatus(AttendanceStatus status);
    List<Attendance> findByStatusAndClassEntityClassId(AttendanceStatus status, Long classId);
    List<Attendance> findByStatusAndDate(AttendanceStatus status, LocalDate date);
    
    // Complex queries
    @Query("SELECT a FROM Attendance a WHERE " +
           "LOWER(CONCAT(a.student.firstName, ' ', a.student.lastName)) LIKE LOWER(CONCAT('%', :fullName, '%'))")
    List<Attendance> findByStudentFullName(@Param("fullName") String fullName);
    
    @Query("SELECT a FROM Attendance a WHERE " +
           "LOWER(CONCAT(a.recordBy.firstName, ' ', a.recordBy.lastName)) LIKE LOWER(CONCAT('%', :fullName, '%'))")
    List<Attendance> findByTeacherFullName(@Param("fullName") String fullName);
    
    List<Attendance> findByClassEntityClassNameContainingIgnoreCase(String className);
    
    @Query("SELECT a FROM Attendance a WHERE a.classEntity.className = :className AND a.date = :date")
    List<Attendance> findByClassEntityClassNameAndDate(@Param("className") String className, @Param("date") LocalDate date);
    
    // Unique constraint check
    boolean existsByStudentStudentIdAndTimeTableScheduleIdAndDate(Long studentId, Long timeTableId, LocalDate date);
    
    // Bulk operations
    @Query("SELECT a FROM Attendance a WHERE a.classEntity.classId = :classId AND a.date = :date AND a.timeTable.scheduleId = :timeTableId")
    List<Attendance> findByClassAndDateAndTimeTable(@Param("classId") Long classId, @Param("date") LocalDate date, @Param("timeTableId") Long timeTableId);
    
    // Pagination support
    Page<Attendance> findByStudentStudentId(Long studentId, Pageable pageable);
    Page<Attendance> findByClassEntityClassId(Long classId, Pageable pageable);
    Page<Attendance> findByDateBetween(LocalDate startDate, LocalDate endDate, Pageable pageable);
    Page<Attendance> findByStatus(AttendanceStatus status, Pageable pageable);
    
    // Statistics queries
    @Query("SELECT COUNT(a) FROM Attendance a WHERE a.student.studentId = :studentId AND a.date BETWEEN :startDate AND :endDate")
    Long countByStudentAndDateRange(@Param("studentId") Long studentId, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
    
    @Query("SELECT COUNT(a) FROM Attendance a WHERE a.student.studentId = :studentId AND a.status = :status AND a.date BETWEEN :startDate AND :endDate")
    Long countByStudentAndStatusAndDateRange(@Param("studentId") Long studentId, @Param("status") AttendanceStatus status, 
                                           @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
    
    @Query("SELECT COUNT(a) FROM Attendance a WHERE a.classEntity.classId = :classId AND a.date BETWEEN :startDate AND :endDate")
    Long countByClassAndDateRange(@Param("classId") Long classId, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
    
    @Query("SELECT COUNT(a) FROM Attendance a WHERE a.classEntity.classId = :classId AND a.status = :status AND a.date BETWEEN :startDate AND :endDate")
    Long countByClassAndStatusAndDateRange(@Param("classId") Long classId, @Param("status") AttendanceStatus status,
                                         @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
    
    // Soft delete support
    @Query("SELECT a FROM Attendance a WHERE a.isDeleted = false")
    List<Attendance> findAllActive();
    
    @Modifying
    @Query("UPDATE Attendance a SET a.isDeleted = true, a.updatedAt = CURRENT_TIMESTAMP WHERE a.attendanceId = :id")
    void softDeleteById(@Param("id") Long id);
    
    // Find active records
    List<Attendance> findByIsDeletedFalse();
    List<Attendance> findByStudentStudentIdAndIsDeletedFalse(Long studentId);
    List<Attendance> findByClassEntityClassIdAndIsDeletedFalse(Long classId);
    
    // Custom search with multiple criteria
    @Query("SELECT a FROM Attendance a WHERE " +
           "(:studentId IS NULL OR a.student.studentId = :studentId) AND " +
           "(:classId IS NULL OR a.classEntity.classId = :classId) AND " +
           "(:timeTableId IS NULL OR a.timeTable.scheduleId = :timeTableId) AND " +
           "(:teacherId IS NULL OR a.recordBy.teacherId = :teacherId) AND " +
           "(:status IS NULL OR a.status = :status) AND " +
           "(:dateFrom IS NULL OR a.date >= :dateFrom) AND " +
           "(:dateTo IS NULL OR a.date <= :dateTo) AND " +
           "a.isDeleted = false")
    List<Attendance> findWithMultipleCriteria(@Param("studentId") Long studentId, @Param("classId") Long classId,
                                            @Param("timeTableId") Long timeTableId, @Param("teacherId") Long teacherId,
                                            @Param("status") AttendanceStatus status, @Param("dateFrom") LocalDate dateFrom,
                                            @Param("dateTo") LocalDate dateTo);
} 