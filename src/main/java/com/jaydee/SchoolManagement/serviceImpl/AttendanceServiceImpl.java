package com.jaydee.SchoolManagement.serviceImpl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jaydee.SchoolManagement.dto.AttendanceRequestDTO;
import com.jaydee.SchoolManagement.dto.AttendanceReportDTO;
import com.jaydee.SchoolManagement.dto.AttendanceResponseDTO;
import com.jaydee.SchoolManagement.dto.BulkAttendanceRequestDTO;
import com.jaydee.SchoolManagement.entity.Attendance;
import com.jaydee.SchoolManagement.entity.AttendanceStatus;
import com.jaydee.SchoolManagement.entity.ClassEntity;
import com.jaydee.SchoolManagement.entity.Student;
import com.jaydee.SchoolManagement.entity.Teacher;
import com.jaydee.SchoolManagement.entity.TimeTable;
import com.jaydee.SchoolManagement.exception.ResourceNotFound;
import com.jaydee.SchoolManagement.mapper.AttendanceMapper;
import com.jaydee.SchoolManagement.repository.AttendanceRepository;
import com.jaydee.SchoolManagement.repository.ClassRepository;
import com.jaydee.SchoolManagement.repository.StudentRepository;
import com.jaydee.SchoolManagement.repository.TeacherRepository;
import com.jaydee.SchoolManagement.repository.TimeTableRepository;
import com.jaydee.SchoolManagement.service.AttendanceService;
import com.jaydee.SchoolManagement.specification.AttendanceFilter;
import com.jaydee.SchoolManagement.specification.AttendanceSpec;
import com.jaydee.SchoolManagement.util.PageResponse;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class AttendanceServiceImpl implements AttendanceService {
    
    private final AttendanceRepository attendanceRepository;
    private final AttendanceMapper attendanceMapper;
    private final StudentRepository studentRepository;
    private final ClassRepository classRepository;
    private final TeacherRepository teacherRepository;
    private final TimeTableRepository timeTableRepository;

    @Override
    @Transactional
    public AttendanceResponseDTO markAttendance(AttendanceRequestDTO requestDTO) {
        log.info("Marking attendance for student: {}, class: {}, timeTable: {}, date: {}", 
                requestDTO.getStudentId(), requestDTO.getClassId(), requestDTO.getTimeTableId(), requestDTO.getDate());
        
        validateAttendanceRequest(requestDTO);
        
        // Check for duplicate attendance
        if (isAttendanceAlreadyMarked(requestDTO.getStudentId(), requestDTO.getTimeTableId(), requestDTO.getDate())) {
            throw new IllegalArgumentException("Attendance already marked for this student, timetable, and date.");
        }

        // Load entities
        Student student = studentRepository.findById(requestDTO.getStudentId())
                .orElseThrow(() -> new ResourceNotFound("Student not found with ID: " + requestDTO.getStudentId()));
        
        ClassEntity classEntity = classRepository.findById(requestDTO.getClassId())
                .orElseThrow(() -> new ResourceNotFound("Class not found with ID: " + requestDTO.getClassId()));
        
        TimeTable timeTable = timeTableRepository.findById(requestDTO.getTimeTableId())
                .orElseThrow(() -> new ResourceNotFound("TimeTable not found with ID: " + requestDTO.getTimeTableId()));
        
        Teacher teacher = teacherRepository.findById(requestDTO.getTeacherId())
                .orElseThrow(() -> new ResourceNotFound("Teacher not found with ID: " + requestDTO.getTeacherId()));

        // Create attendance entity
        Attendance attendance = attendanceMapper.toEntity(requestDTO);
        attendance.setStudent(student);
        attendance.setClassEntity(classEntity);
        attendance.setTimeTable(timeTable);
        attendance.setRecordBy(teacher);
        attendance.setMarkedAt(LocalDateTime.now());
        attendance.setCreatedAt(LocalDateTime.now());

        Attendance saved = attendanceRepository.save(attendance);
        log.info("Attendance marked successfully with ID: {}", saved.getAttendanceId());
        
        return attendanceMapper.toResponseDTO(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public AttendanceResponseDTO getAttendanceById(Long id) {
        Attendance attendance = attendanceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFound("Attendance not found with ID: " + id));
        
        if (attendance.getIsDeleted()) {
            throw new ResourceNotFound("Attendance not found with ID: " + id);
        }
        
        return attendanceMapper.toResponseDTO(attendance);
    }

    @Override
    @Transactional
    public AttendanceResponseDTO updateAttendance(Long id, AttendanceRequestDTO requestDTO) {
        log.info("Updating attendance with ID: {}", id);
        
        Attendance attendance = attendanceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFound("Attendance not found with ID: " + id));
        
        if (attendance.getIsDeleted()) {
            throw new ResourceNotFound("Attendance not found with ID: " + id);
        }
        
        validateAttendanceRequest(requestDTO);
        
        // Check for duplicate attendance (excluding current record)
        if (isAttendanceAlreadyMarked(requestDTO.getStudentId(), requestDTO.getTimeTableId(), requestDTO.getDate()) &&
            !attendance.getStudent().getStudentId().equals(requestDTO.getStudentId())) {
            throw new IllegalArgumentException("Attendance already marked for this student, timetable, and date.");
        }

        // Load entities
        Student student = studentRepository.findById(requestDTO.getStudentId())
                .orElseThrow(() -> new ResourceNotFound("Student not found with ID: " + requestDTO.getStudentId()));
        
        ClassEntity classEntity = classRepository.findById(requestDTO.getClassId())
                .orElseThrow(() -> new ResourceNotFound("Class not found with ID: " + requestDTO.getClassId()));
        
        TimeTable timeTable = timeTableRepository.findById(requestDTO.getTimeTableId())
                .orElseThrow(() -> new ResourceNotFound("TimeTable not found with ID: " + requestDTO.getTimeTableId()));
        
        Teacher teacher = teacherRepository.findById(requestDTO.getTeacherId())
                .orElseThrow(() -> new ResourceNotFound("Teacher not found with ID: " + requestDTO.getTeacherId()));

        // Update attendance
        attendance.setStudent(student);
        attendance.setClassEntity(classEntity);
        attendance.setTimeTable(timeTable);
        attendance.setRecordBy(teacher);
        attendance.setDate(requestDTO.getDate());
        attendance.setStatus(requestDTO.getStatus());
        attendance.setRemark(requestDTO.getRemark());
        attendance.setUpdatedAt(LocalDateTime.now());

        Attendance updated = attendanceRepository.save(attendance);
        log.info("Attendance updated successfully with ID: {}", updated.getAttendanceId());
        
        return attendanceMapper.toResponseDTO(updated);
    }

    @Override
    @Transactional
    public void deleteAttendance(Long id) {
        log.info("Deleting attendance with ID: {}", id);
        
        Attendance attendance = attendanceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFound("Attendance not found with ID: " + id));
        
        attendanceRepository.delete(attendance);
        log.info("Attendance deleted successfully with ID: {}", id);
    }

    @Override
    @Transactional
    public void softDeleteAttendance(Long id) {
        log.info("Soft deleting attendance with ID: {}", id);
        
        if (!attendanceRepository.existsById(id)) {
            throw new ResourceNotFound("Attendance not found with ID: " + id);
        }
        
        attendanceRepository.softDeleteById(id);
        log.info("Attendance soft deleted successfully with ID: {}", id);
    }

    @Override
    @Transactional
    public List<AttendanceResponseDTO> markBulkAttendance(BulkAttendanceRequestDTO requestDTO) {
        log.info("Marking bulk attendance for class: {}, timeTable: {}, date: {}, students: {}", 
                requestDTO.getClassId(), requestDTO.getTimeTableId(), requestDTO.getDate(), requestDTO.getStudentAttendances().size());
        
        validateBulkAttendanceRequest(requestDTO);
        
        List<AttendanceResponseDTO> results = new ArrayList<>();
        
        // Load entities once
        ClassEntity classEntity = classRepository.findById(requestDTO.getClassId())
                .orElseThrow(() -> new ResourceNotFound("Class not found with ID: " + requestDTO.getClassId()));
        
        TimeTable timeTable = timeTableRepository.findById(requestDTO.getTimeTableId())
                .orElseThrow(() -> new ResourceNotFound("TimeTable not found with ID: " + requestDTO.getTimeTableId()));
        
        Teacher teacher = teacherRepository.findById(requestDTO.getTeacherId())
                .orElseThrow(() -> new ResourceNotFound("Teacher not found with ID: " + requestDTO.getTeacherId()));

        for (BulkAttendanceRequestDTO.StudentAttendanceDTO studentAttendance : requestDTO.getStudentAttendances()) {
            try {
                // Check for duplicate attendance
                if (isAttendanceAlreadyMarked(studentAttendance.getStudentId(), requestDTO.getTimeTableId(), requestDTO.getDate())) {
                    log.warn("Attendance already marked for student: {}, skipping", studentAttendance.getStudentId());
                    continue;
                }

                Student student = studentRepository.findById(studentAttendance.getStudentId())
                        .orElseThrow(() -> new ResourceNotFound("Student not found with ID: " + studentAttendance.getStudentId()));

                Attendance attendance = new Attendance();
                attendance.setStudent(student);
                attendance.setClassEntity(classEntity);
                attendance.setTimeTable(timeTable);
                attendance.setRecordBy(teacher);
                attendance.setDate(requestDTO.getDate());
                attendance.setStatus(studentAttendance.getStatus());
                attendance.setRemark(studentAttendance.getRemark());
                attendance.setMarkedAt(LocalDateTime.now());
                attendance.setCreatedAt(LocalDateTime.now());
                attendance.setIsDeleted(false);

                Attendance saved = attendanceRepository.save(attendance);
                results.add(attendanceMapper.toResponseDTO(saved));
                
            } catch (Exception e) {
                log.error("Error marking attendance for student: {}", studentAttendance.getStudentId(), e);
                // Continue with other students
            }
        }
        
        log.info("Bulk attendance marked successfully. Processed: {}, Successful: {}", 
                requestDTO.getStudentAttendances().size(), results.size());
        
        return results;
    }

    @Override
    @Transactional
    public List<AttendanceResponseDTO> markWholeClassAttendance(Long classId, Long timeTableId, LocalDate date, Long teacherId, AttendanceStatus defaultStatus) {
        log.info("Marking whole class attendance for class: {}, timeTable: {}, date: {}, defaultStatus: {}", 
                classId, timeTableId, date, defaultStatus);
        
        // Load class and get all students
        ClassEntity classEntity = classRepository.findById(classId)
                .orElseThrow(() -> new ResourceNotFound("Class not found with ID: " + classId));
        
        List<Student> students = classEntity.getStudents();
        if (students == null || students.isEmpty()) {
            log.warn("No students found in class: {}", classId);
            return new ArrayList<>();
        }

        // Create bulk request
        BulkAttendanceRequestDTO bulkRequest = new BulkAttendanceRequestDTO();
        bulkRequest.setClassId(classId);
        bulkRequest.setTimeTableId(timeTableId);
        bulkRequest.setDate(date);
        bulkRequest.setTeacherId(teacherId);
        
        List<BulkAttendanceRequestDTO.StudentAttendanceDTO> studentAttendances = students.stream()
                .map(student -> {
                    BulkAttendanceRequestDTO.StudentAttendanceDTO studentAttendance = new BulkAttendanceRequestDTO.StudentAttendanceDTO();
                    studentAttendance.setStudentId(student.getStudentId());
                    studentAttendance.setStatus(defaultStatus);
                    return studentAttendance;
                })
                .collect(Collectors.toList());
        
        bulkRequest.setStudentAttendances(studentAttendances);
        
        return markBulkAttendance(bulkRequest);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AttendanceResponseDTO> getAllAttendances() {
        return attendanceRepository.findByIsDeletedFalse()
                .stream()
                .map(attendanceMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<AttendanceResponseDTO> getAllAttendancesPaginated(Pageable pageable) {
        Page<Attendance> page = attendanceRepository.findAll(pageable);
        List<AttendanceResponseDTO> content = page.getContent()
                .stream()
                .filter(attendance -> !attendance.getIsDeleted())
                .map(attendanceMapper::toResponseDTO)
                .collect(Collectors.toList());
        
        return PageResponse.<AttendanceResponseDTO>builder()
                .content(content)
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .first(page.isFirst())
                .last(page.isLast())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AttendanceResponseDTO> getAttendanceByStudentId(Long studentId) {
        return attendanceRepository.findByStudentStudentIdAndIsDeletedFalse(studentId)
                .stream()
                .map(attendanceMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<AttendanceResponseDTO> getAttendanceByStudentIdPaginated(Long studentId, Pageable pageable) {
        Page<Attendance> page = attendanceRepository.findByStudentStudentId(studentId, pageable);
        List<AttendanceResponseDTO> content = page.getContent()
                .stream()
                .filter(attendance -> !attendance.getIsDeleted())
                .map(attendanceMapper::toResponseDTO)
                .collect(Collectors.toList());
        
        return PageResponse.<AttendanceResponseDTO>builder()
                .content(content)
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .first(page.isFirst())
                .last(page.isLast())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AttendanceResponseDTO> getAttendanceByStudentFullName(String fullName) {
        return attendanceRepository.findByStudentFullName(fullName)
                .stream()
                .filter(attendance -> !attendance.getIsDeleted())
                .map(attendanceMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AttendanceResponseDTO> getAttendanceByClassId(Long classId) {
        return attendanceRepository.findByClassEntityClassIdAndIsDeletedFalse(classId)
                .stream()
                .map(attendanceMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AttendanceResponseDTO> getAttendanceByClassName(String className) {
        return attendanceRepository.findByClassEntityClassNameContainingIgnoreCase(className)
                .stream()
                .filter(attendance -> !attendance.getIsDeleted())
                .map(attendanceMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AttendanceResponseDTO> getAttendanceByClassNameAndDate(String className, LocalDate date) {
        return attendanceRepository.findByClassEntityClassNameAndDate(className, date)
                .stream()
                .filter(attendance -> !attendance.getIsDeleted())
                .map(attendanceMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<AttendanceResponseDTO> getAttendanceByClassIdPaginated(Long classId, Pageable pageable) {
        Page<Attendance> page = attendanceRepository.findByClassEntityClassId(classId, pageable);
        List<AttendanceResponseDTO> content = page.getContent()
                .stream()
                .filter(attendance -> !attendance.getIsDeleted())
                .map(attendanceMapper::toResponseDTO)
                .collect(Collectors.toList());
        
        return PageResponse.<AttendanceResponseDTO>builder()
                .content(content)
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .first(page.isFirst())
                .last(page.isLast())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AttendanceResponseDTO> getAttendanceByTimeTableId(Long timeTableId) {
        return attendanceRepository.findByTimeTableScheduleId(timeTableId)
                .stream()
                .filter(attendance -> !attendance.getIsDeleted())
                .map(attendanceMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AttendanceResponseDTO> getAttendanceByTimeTableAndDate(Long timeTableId, LocalDate date) {
        return attendanceRepository.findByDateAndTimeTableScheduleId(date, timeTableId)
                .stream()
                .filter(attendance -> !attendance.getIsDeleted())
                .map(attendanceMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AttendanceResponseDTO> getAttendanceByTeacherId(Long teacherId) {
        return attendanceRepository.findByRecordByTeacherId(teacherId)
                .stream()
                .filter(attendance -> !attendance.getIsDeleted())
                .map(attendanceMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AttendanceResponseDTO> getAttendanceByTeacherFullName(String fullName) {
        return attendanceRepository.findByTeacherFullName(fullName)
                .stream()
                .filter(attendance -> !attendance.getIsDeleted())
                .map(attendanceMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<AttendanceResponseDTO> getAttendanceByTeacherIdPaginated(Long teacherId, Pageable pageable) {
        // Note: This would need a custom repository method with pagination
        List<AttendanceResponseDTO> content = getAttendanceByTeacherId(teacherId);
        return PageResponse.<AttendanceResponseDTO>builder()
                .content(content)
                .page(0)
                .size(content.size())
                .totalElements((long) content.size())
                .totalPages(1)
                .first(true)
                .last(true)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AttendanceResponseDTO> getAttendanceByDate(LocalDate date) {
        return attendanceRepository.findByDate(date)
                .stream()
                .filter(attendance -> !attendance.getIsDeleted())
                .map(attendanceMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AttendanceResponseDTO> getAttendanceByDateRange(LocalDate dateFrom, LocalDate dateTo) {
        return attendanceRepository.findByDateBetween(dateFrom, dateTo)
                .stream()
                .filter(attendance -> !attendance.getIsDeleted())
                .map(attendanceMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<AttendanceResponseDTO> getAttendanceByDateRangePaginated(LocalDate dateFrom, LocalDate dateTo, Pageable pageable) {
        Page<Attendance> page = attendanceRepository.findByDateBetween(dateFrom, dateTo, pageable);
        List<AttendanceResponseDTO> content = page.getContent()
                .stream()
                .filter(attendance -> !attendance.getIsDeleted())
                .map(attendanceMapper::toResponseDTO)
                .collect(Collectors.toList());
        
        return PageResponse.<AttendanceResponseDTO>builder()
                .content(content)
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .first(page.isFirst())
                .last(page.isLast())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AttendanceResponseDTO> getAttendanceByStatus(AttendanceStatus status) {
        return attendanceRepository.findByStatus(status)
                .stream()
                .filter(attendance -> !attendance.getIsDeleted())
                .map(attendanceMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AttendanceResponseDTO> getPresentAttendances() {
        return getAttendanceByStatus(AttendanceStatus.PRESENT);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AttendanceResponseDTO> getAbsentAttendances() {
        return getAttendanceByStatus(AttendanceStatus.ABSENT);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AttendanceResponseDTO> getLateAttendances() {
        return getAttendanceByStatus(AttendanceStatus.LATE);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AttendanceResponseDTO> getExcusedAttendances() {
        return getAttendanceByStatus(AttendanceStatus.EXCUSED);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<AttendanceResponseDTO> getAttendanceByStatusPaginated(AttendanceStatus status, Pageable pageable) {
        Page<Attendance> page = attendanceRepository.findByStatus(status, pageable);
        List<AttendanceResponseDTO> content = page.getContent()
                .stream()
                .filter(attendance -> !attendance.getIsDeleted())
                .map(attendanceMapper::toResponseDTO)
                .collect(Collectors.toList());
        
        return PageResponse.<AttendanceResponseDTO>builder()
                .content(content)
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .first(page.isFirst())
                .last(page.isLast())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AttendanceResponseDTO> findAttendancesByFilter(AttendanceFilter filter) {
        AttendanceSpec spec = new AttendanceSpec(filter);
        return attendanceRepository.findAll(spec)
                .stream()
                .filter(attendance -> !attendance.getIsDeleted())
                .map(attendanceMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<AttendanceResponseDTO> findAttendancesByFilterPaginated(AttendanceFilter filter, Pageable pageable) {
        AttendanceSpec spec = new AttendanceSpec(filter);
        Page<Attendance> page = attendanceRepository.findAll(spec, pageable);
        List<AttendanceResponseDTO> content = page.getContent()
                .stream()
                .filter(attendance -> !attendance.getIsDeleted())
                .map(attendanceMapper::toResponseDTO)
                .collect(Collectors.toList());
        
        return PageResponse.<AttendanceResponseDTO>builder()
                .content(content)
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .first(page.isFirst())
                .last(page.isLast())
                .build();
    }

    // Reporting methods
    @Override
    @Transactional(readOnly = true)
    public AttendanceReportDTO generateClassAttendanceReport(Long classId, LocalDate reportDate) {
        return generateDailyAttendanceReport(classId, reportDate);
    }

    @Override
    @Transactional(readOnly = true)
    public AttendanceReportDTO generateDailyAttendanceReport(Long classId, LocalDate reportDate) {
        log.info("Generating daily attendance report for class: {}, date: {}", classId, reportDate);
        
        List<AttendanceResponseDTO> attendances = getAttendanceByClassId(classId)
                .stream()
                .filter(attendance -> attendance.getDate().equals(reportDate))
                .collect(Collectors.toList());
        
        return generateSimpleReport("Daily Attendance Report", null, reportDate, null, null, attendances);
    }

    @Override
    @Transactional(readOnly = true)
    public AttendanceReportDTO generateSessionAttendanceReport(Long classId, String sessionOrSemester, LocalDate dateFrom, LocalDate dateTo) {
        log.info("Generating session attendance report for class: {}, session: {}, dateFrom: {}, dateTo: {}", classId, sessionOrSemester, dateFrom, dateTo);
        
        List<AttendanceResponseDTO> attendances = getAttendanceByClassId(classId)
                .stream()
                .filter(attendance -> !attendance.getDate().isBefore(dateFrom) && !attendance.getDate().isAfter(dateTo))
                .collect(Collectors.toList());
        
        return generateSimpleReport("Session Attendance Report", sessionOrSemester, null, dateFrom, dateTo, attendances);
    }

    private AttendanceReportDTO generateSimpleReport(String reportTitle, String sessionOrSemester, LocalDate reportDate, 
                                                   LocalDate dateFrom, LocalDate dateTo, List<AttendanceResponseDTO> attendances) {
        AttendanceReportDTO report = new AttendanceReportDTO();
        report.setReportTitle(reportTitle);
        report.setSessionOrSemester(sessionOrSemester);
        report.setReportDate(reportDate);
        report.setDateFrom(dateFrom);
        report.setDateTo(dateTo);
        
        // Set header information from first attendance record if available
        if (!attendances.isEmpty()) {
            AttendanceResponseDTO firstAttendance = attendances.get(0);
            report.setClassName(firstAttendance.getClassName());
            report.setSubjectName(firstAttendance.getSubjectName());
            report.setTeacherName(firstAttendance.getTeacherName());
        }
        
        // Group attendances by student and create summaries
        Map<Long, AttendanceReportDTO.StudentAttendanceSummaryDTO> studentMap = new HashMap<>();
        
        for (AttendanceResponseDTO attendance : attendances) {
            Long studentId = attendance.getStudentId();
            
            if (!studentMap.containsKey(studentId)) {
                AttendanceReportDTO.StudentAttendanceSummaryDTO summary = new AttendanceReportDTO.StudentAttendanceSummaryDTO();
                summary.setStudentId(studentId);
                summary.setStudentName(attendance.getStudentName());
                summary.setClassName(attendance.getClassName());
                summary.setTotalDays(0L);
                summary.setPresentCount(0L);
                summary.setAbsentCount(0L);
                summary.setLateCount(0L);
                summary.setPermissionCount(0L);
                summary.setExcusedCount(0L);
                studentMap.put(studentId, summary);
            }
            
            AttendanceReportDTO.StudentAttendanceSummaryDTO summary = studentMap.get(studentId);
            summary.setTotalDays(summary.getTotalDays() + 1);
            
            switch (attendance.getStatus()) {
                case PRESENT:
                    summary.setPresentCount(summary.getPresentCount() + 1);
                    break;
                case ABSENT:
                    summary.setAbsentCount(summary.getAbsentCount() + 1);
                    break;
                case LATE:
                    summary.setLateCount(summary.getLateCount() + 1);
                    break;
                case EXCUSED:
                    summary.setExcusedCount(summary.getExcusedCount() + 1);
                    break;
                case PERMISSION:
                    summary.setPermissionCount(summary.getPermissionCount() + 1);
                    break;
            }
        }
        
        report.setStudentSummaries(new ArrayList<>(studentMap.values()));
        return report;
    }

    // Statistics methods
    @Override
    @Transactional(readOnly = true)
    public Long getTotalAttendanceCount() {
        return attendanceRepository.count();
    }

    @Override
    @Transactional(readOnly = true)
    public Long getAttendanceCountByStudent(Long studentId, LocalDate dateFrom, LocalDate dateTo) {
        return attendanceRepository.countByStudentAndDateRange(studentId, dateFrom, dateTo);
    }

    @Override
    @Transactional(readOnly = true)
    public Long getAttendanceCountByClass(Long classId, LocalDate dateFrom, LocalDate dateTo) {
        return attendanceRepository.countByClassAndDateRange(classId, dateFrom, dateTo);
    }

    @Override
    @Transactional(readOnly = true)
    public Long getAttendanceCountByStatus(AttendanceStatus status, LocalDate dateFrom, LocalDate dateTo) {
        // This would need a custom repository method
        return getAttendanceByStatus(status)
                .stream()
                .filter(attendance -> attendance.getDate().isAfter(dateFrom.minusDays(1)) && 
                                    attendance.getDate().isBefore(dateTo.plusDays(1)))
                .count();
    }

    @Override
    @Transactional(readOnly = true)
    public Long getAttendanceCountByStudentAndStatus(Long studentId, AttendanceStatus status, LocalDate dateFrom, LocalDate dateTo) {
        return attendanceRepository.countByStudentAndStatusAndDateRange(studentId, status, dateFrom, dateTo);
    }

    @Override
    @Transactional(readOnly = true)
    public Long getAttendanceCountByClassAndStatus(Long classId, AttendanceStatus status, LocalDate dateFrom, LocalDate dateTo) {
        return attendanceRepository.countByClassAndStatusAndDateRange(classId, status, dateFrom, dateTo);
    }

    @Override
    @Transactional(readOnly = true)
    public Double getAttendancePercentage(Long studentId, LocalDate dateFrom, LocalDate dateTo) {
        Long total = getAttendanceCountByStudent(studentId, dateFrom, dateTo);
        Long present = getAttendanceCountByStudentAndStatus(studentId, AttendanceStatus.PRESENT, dateFrom, dateTo);
        Long late = getAttendanceCountByStudentAndStatus(studentId, AttendanceStatus.LATE, dateFrom, dateTo);
        
        if (total == 0) return 0.0;
        return ((double) (present + late) / total) * 100;
    }

    @Override
    @Transactional(readOnly = true)
    public Double getClassAttendancePercentage(Long classId, LocalDate dateFrom, LocalDate dateTo) {
        Long total = getAttendanceCountByClass(classId, dateFrom, dateTo);
        Long present = getAttendanceCountByClassAndStatus(classId, AttendanceStatus.PRESENT, dateFrom, dateTo);
        Long late = getAttendanceCountByClassAndStatus(classId, AttendanceStatus.LATE, dateFrom, dateTo);
        
        if (total == 0) return 0.0;
        return ((double) (present + late) / total) * 100;
    }

    @Override
    @Transactional(readOnly = true)
    public Double getPresentPercentage(Long studentId, LocalDate dateFrom, LocalDate dateTo) {
        Long total = getAttendanceCountByStudent(studentId, dateFrom, dateTo);
        Long present = getAttendanceCountByStudentAndStatus(studentId, AttendanceStatus.PRESENT, dateFrom, dateTo);
        
        if (total == 0) return 0.0;
        return ((double) present / total) * 100;
    }

    @Override
    @Transactional(readOnly = true)
    public Double getAbsentPercentage(Long studentId, LocalDate dateFrom, LocalDate dateTo) {
        Long total = getAttendanceCountByStudent(studentId, dateFrom, dateTo);
        Long absent = getAttendanceCountByStudentAndStatus(studentId, AttendanceStatus.ABSENT, dateFrom, dateTo);
        
        if (total == 0) return 0.0;
        return ((double) absent / total) * 100;
    }

    // Validation methods
    @Override
    @Transactional(readOnly = true)
    public boolean isAttendanceAlreadyMarked(Long studentId, Long timeTableId, LocalDate date) {
        return attendanceRepository.existsByStudentStudentIdAndTimeTableScheduleIdAndDate(studentId, timeTableId, date);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean canMarkAttendance(Long studentId, Long timeTableId, LocalDate date) {
        // Check if student exists and is active
        if (!studentRepository.existsById(studentId)) {
            return false;
        }
        
        // Check if timetable exists and is active
        Optional<TimeTable> timeTable = timeTableRepository.findById(timeTableId);
        if (timeTable.isEmpty() || !timeTable.get().getIsActive()) {
            return false;
        }
        
        // Check if attendance is not already marked
        return !isAttendanceAlreadyMarked(studentId, timeTableId, date);
    }

    @Override
    public void validateAttendanceRequest(AttendanceRequestDTO requestDTO) {
        if (requestDTO == null) {
            throw new IllegalArgumentException("Attendance request cannot be null");
        }
        
        if (requestDTO.getStudentId() == null) {
            throw new IllegalArgumentException("Student ID is required");
        }
        
        if (requestDTO.getClassId() == null) {
            throw new IllegalArgumentException("Class ID is required");
        }
        
        if (requestDTO.getTimeTableId() == null) {
            throw new IllegalArgumentException("TimeTable ID is required");
        }
        
        if (requestDTO.getDate() == null) {
            throw new IllegalArgumentException("Attendance date is required");
        }
        
        if (requestDTO.getStatus() == null) {
            throw new IllegalArgumentException("Attendance status is required");
        }
        
        if (requestDTO.getTeacherId() == null) {
            throw new IllegalArgumentException("Teacher ID is required");
        }
    }

    @Override
    public void validateBulkAttendanceRequest(BulkAttendanceRequestDTO requestDTO) {
        if (requestDTO == null) {
            throw new IllegalArgumentException("Bulk attendance request cannot be null");
        }
        
        if (requestDTO.getClassId() == null) {
            throw new IllegalArgumentException("Class ID is required");
        }
        
        if (requestDTO.getTimeTableId() == null) {
            throw new IllegalArgumentException("TimeTable ID is required");
        }
        
        if (requestDTO.getDate() == null) {
            throw new IllegalArgumentException("Attendance date is required");
        }
        
        if (requestDTO.getTeacherId() == null) {
            throw new IllegalArgumentException("Teacher ID is required");
        }
        
        if (requestDTO.getStudentAttendances() == null || requestDTO.getStudentAttendances().isEmpty()) {
            throw new IllegalArgumentException("At least one student attendance is required");
        }
        
        if (requestDTO.getStudentAttendances().size() > 100) {
            throw new IllegalArgumentException("Cannot process more than 100 students at once");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<AttendanceResponseDTO> exportAttendanceData(AttendanceFilter filter) {
        return findAttendancesByFilter(filter);
    }

}