package com.jaydee.SchoolManagement.repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.jaydee.SchoolManagement.entity.Attendance;

@Repository
public interface AttendanceRepository extends JpaRepository<Attendance, Long>, JpaSpecificationExecutor<Attendance> {
    List<Attendance> findByTimeTableTeacherId(Long teacherId);
    
    @Query("SELECT a FROM Attendance a WHERE a.timeTable.classEntity.id = :classId AND a.date BETWEEN :startDate AND :endDate")
    List<Attendance> findByClassAndDateRange(
        @Param("classId") Long classId,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate);

    @Query("SELECT a FROM Attendance a WHERE a.timeTable.id = :timeTableId AND DATE(a.date) = DATE(:date)")
    List<Attendance> findByTimeTableAndDate(
        @Param("timeTableId") Long timeTableId,
        @Param("date") LocalDateTime date);

    @Query("SELECT CASE WHEN COUNT(a) > 0 THEN true ELSE false END FROM Attendance a " +
           "WHERE a.timeTable.id = :timeTableId AND DATE(a.date) = DATE(:date)")
    boolean existsByTimeTableAndDate(
        @Param("timeTableId") Long timeTableId,
        @Param("date") LocalDateTime date);
        
    @Query("SELECT a FROM Attendance a WHERE a.timeTable.classEntity.id = :classId " +
           "AND a.timeTable.subject.id = :subjectId AND a.date BETWEEN :startDate AND :endDate")
    List<Attendance> findByClassAndSubjectAndDateRange(
        @Param("classId") Long classId,
        @Param("subjectId") Long subjectId,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate);

    @Query("SELECT CASE WHEN COUNT(a) > 0 THEN true ELSE false END FROM Attendance a " +
           "WHERE a.student.id = :studentId AND a.timeTable.classEntity.id = :classId " +
           "AND DATE(a.date) = DATE(:date)")
    boolean existsByStudentStudentIdAndClassEntityClassIdAndDate(
        @Param("studentId") Long studentId,
        @Param("classId") Long classId,
        @Param("date") LocalDateTime date);

    @Query("SELECT a FROM Attendance a WHERE CONCAT(a.student.firstName, ' ', a.student.lastName) LIKE %:fullName%")
    List<Attendance> findByStudentFullName(@Param("fullName") String fullName);

    @Query("SELECT a FROM Attendance a WHERE a.student.id = :studentId")
    List<Attendance> findByStudentStudentId(@Param("studentId") Long studentId);

    @Query("SELECT a FROM Attendance a WHERE LOWER(a.timeTable.classEntity.className) LIKE LOWER(CONCAT('%', :className, '%'))")
    List<Attendance> findByClassEntityClassNameContainingIgnoreCase(@Param("className") String className);

    @Query("SELECT a FROM Attendance a WHERE LOWER(a.timeTable.classEntity.className) = LOWER(:className) " +
           "AND DATE(a.date) = :date")
    List<Attendance> findByClassEntityClassNameAndDate(
        @Param("className") String className,
        @Param("date") LocalDate date);

} 