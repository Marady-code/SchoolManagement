package com.jaydee.SchoolManagement.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.jaydee.SchoolManagement.dto.AttendanceReportDTO;
import com.jaydee.SchoolManagement.dto.AttendanceRequestDTO;
import com.jaydee.SchoolManagement.dto.AttendanceResponseDTO;
import com.jaydee.SchoolManagement.dto.BulkAttendanceRequestDTO;
import com.jaydee.SchoolManagement.entity.AttendanceStatus;
import com.jaydee.SchoolManagement.service.AttendanceService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/attendance")
@RequiredArgsConstructor
@Tag(name = "Attendance Management", description = "APIs for managing student attendance")
public class AttendanceController {
	
    private final AttendanceService attendanceService;

    // ==================== CORE OPERATIONS ====================
    
    @PostMapping
    @Operation(summary = "Mark attendance", description = "Mark attendance for a single student")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Attendance marked successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request data"),
            @ApiResponse(responseCode = "404", description = "Student, class, timetable, or teacher not found"),
            @ApiResponse(responseCode = "409", description = "Attendance already marked")
    })
    public ResponseEntity<AttendanceResponseDTO> markAttendance(@Valid @RequestBody AttendanceRequestDTO requestDTO) {
        log.info("Marking attendance for student: {}, class: {}", requestDTO.getStudentId(), requestDTO.getClassId());
        AttendanceResponseDTO response = attendanceService.markAttendance(requestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/bulk")
    @Operation(summary = "Mark bulk attendance", description = "Mark attendance for multiple students at once")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Bulk attendance marked successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request data")
    })
    public ResponseEntity<List<AttendanceResponseDTO>> markBulkAttendance(@Valid @RequestBody BulkAttendanceRequestDTO requestDTO) {
        log.info("Marking bulk attendance for {} students", requestDTO.getStudentAttendances().size());
        List<AttendanceResponseDTO> responses = attendanceService.markBulkAttendance(requestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(responses);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get attendance by ID", description = "Retrieve attendance record by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Attendance found"),
            @ApiResponse(responseCode = "404", description = "Attendance not found")
    })
    public ResponseEntity<AttendanceResponseDTO> getAttendanceById(@PathVariable Long id) {
        AttendanceResponseDTO response = attendanceService.getAttendanceById(id);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update attendance", description = "Update an existing attendance record")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Attendance updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request data"),
            @ApiResponse(responseCode = "404", description = "Attendance not found")
    })
    public ResponseEntity<AttendanceResponseDTO> updateAttendance(@PathVariable Long id, @Valid @RequestBody AttendanceRequestDTO requestDTO) {
        log.info("Updating attendance with ID: {}", id);
        AttendanceResponseDTO response = attendanceService.updateAttendance(id, requestDTO);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete attendance", description = "Permanently delete an attendance record")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Attendance deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Attendance not found")
    })
    public ResponseEntity<Void> deleteAttendance(@PathVariable Long id) {
        log.info("Deleting attendance with ID: {}", id);
        attendanceService.deleteAttendance(id);
        return ResponseEntity.noContent().build();
    }

    // ==================== QUERY OPERATIONS ====================
    
    @GetMapping("/student/{studentId}")
    @Operation(summary = "Get attendance by student", description = "Retrieve attendance records for a specific student")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Student attendances retrieved successfully")
    })
    public ResponseEntity<List<AttendanceResponseDTO>> getAttendanceByStudent(@PathVariable Long studentId) {
        List<AttendanceResponseDTO> response = attendanceService.getAttendanceByStudentId(studentId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/class/{classId}")
    @Operation(summary = "Get attendance by class", description = "Retrieve attendance records for a specific class")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Class attendances retrieved successfully")
    })
    public ResponseEntity<List<AttendanceResponseDTO>> getAttendanceByClass(@PathVariable Long classId) {
        List<AttendanceResponseDTO> response = attendanceService.getAttendanceByClassId(classId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/date/{date}")
    @Operation(summary = "Get attendance by date", description = "Retrieve attendance records for a specific date")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Attendances for date retrieved successfully")
    })
    public ResponseEntity<List<AttendanceResponseDTO>> getAttendanceByDate(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        List<AttendanceResponseDTO> response = attendanceService.getAttendanceByDate(date);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/status/{status}")
    @Operation(summary = "Get attendance by status", description = "Retrieve attendance records with a specific status")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Attendances with status retrieved successfully")
    })
    public ResponseEntity<List<AttendanceResponseDTO>> getAttendanceByStatus(@PathVariable AttendanceStatus status) {
        List<AttendanceResponseDTO> response = attendanceService.getAttendanceByStatus(status);
        return ResponseEntity.ok(response);
    }

    // ==================== REPORTING ====================
    
    @GetMapping("/reports/daily")
    @Operation(summary = "Generate daily attendance report", description = "Generate a daily attendance report for a specific class and date")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Daily attendance report generated successfully")
    })
    public ResponseEntity<AttendanceReportDTO> generateDailyReport(
            @RequestParam Long classId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate reportDate) {
        AttendanceReportDTO response = attendanceService.generateDailyAttendanceReport(classId, reportDate);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/reports/session")
    @Operation(summary = "Generate session attendance report", description = "Generate a session attendance report for a specific class and date range")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Session attendance report generated successfully")
    })
    public ResponseEntity<AttendanceReportDTO> generateSessionReport(
            @RequestParam Long classId,
            @RequestParam String sessionOrSemester,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo) {
        AttendanceReportDTO response = attendanceService.generateSessionAttendanceReport(classId, sessionOrSemester, dateFrom, dateTo);
        return ResponseEntity.ok(response);
    }

    // ==================== UTILITY OPERATIONS ====================
    
    @GetMapping("/validation/duplicate")
    @Operation(summary = "Check duplicate attendance", description = "Check if attendance is already marked for a student, timetable, and date")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Duplicate check completed")
    })
    public ResponseEntity<Boolean> isDuplicateAttendance(
            @RequestParam Long studentId,
            @RequestParam Long timeTableId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        Boolean isDuplicate = attendanceService.isAttendanceAlreadyMarked(studentId, timeTableId, date);
        return ResponseEntity.ok(isDuplicate);
    }

}