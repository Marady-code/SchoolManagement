package com.jaydee.SchoolManagement.serviceImpl;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jaydee.SchoolManagement.dto.AttendanceRequestDTO;
import com.jaydee.SchoolManagement.dto.AttendanceResponseDTO;
import com.jaydee.SchoolManagement.dto.AttendanceSummaryDTO;
import com.jaydee.SchoolManagement.dto.StudentAttendanceDTO;
import com.jaydee.SchoolManagement.dto.StudentAttendanceViewDTO;
import com.jaydee.SchoolManagement.entity.Attendance;
import com.jaydee.SchoolManagement.entity.Student;
import com.jaydee.SchoolManagement.entity.TimeTable;
import com.jaydee.SchoolManagement.exception.ResourceNotFound;
import com.jaydee.SchoolManagement.mapper.AttendanceMapper;
import com.jaydee.SchoolManagement.repository.AttendanceRepository;
import com.jaydee.SchoolManagement.repository.StudentRepository;
import com.jaydee.SchoolManagement.repository.TeacherRepository;
import com.jaydee.SchoolManagement.repository.TimeTableRepository;
import com.jaydee.SchoolManagement.service.AttendanceService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class AttendanceServiceImpl implements AttendanceService {
    private final AttendanceRepository attendanceRepository;
    private final AttendanceMapper attendanceMapper;
    private final StudentRepository studentRepository;
    //private final ClassRepository classRepository;
    private final TimeTableRepository timeTableRepository;
    private final TeacherRepository teacherRepository;
    
	@Override
	public List<AttendanceResponseDTO> markAttendance(AttendanceRequestDTO request) {
		TimeTable timeTable = timeTableRepository.findById(request.getTimetableId())
				.orElseThrow(() -> new ResourceNotFound("Schedule not found"));
		
//		Teacher teacher = teacherRepository.findById(teacherId)
//				.orElseThrow(() -> new ResourceNotFound("Teacher not found"));
		
		if(attendanceRepository.existsByTimeTableIdAndAttendanceDate(request.getTimetableId(), request.getAttendanceDate())) {
			throw new RuntimeException("Attendance already marked for this schedule and date");
		}
		
		List<Attendance> attendances = new ArrayList<>();
		
		for(StudentAttendanceDTO studentAttendance : request.getStudentAttendances()) {
			Student student = studentRepository.findById(studentAttendance.getStudentId())
					.orElseThrow(() -> new ResourceNotFound("Student", studentAttendance.getStudentId()));
			
			Attendance attendance = new Attendance();
			attendance.setStatus(studentAttendance.getStatus());
			attendance.setRemark(studentAttendance.getRemark());
			attendance.setAttendanceDate(request.getAttendanceDate());
			attendance.setStudent(student);
			attendance.setTimeTable(timeTable);
			//attendance.setRecordBy(teacher);
			
			attendances.add(attendance);
		}
		
		List<Attendance> savedAttendances = attendanceRepository.saveAll(attendances);
		return attendanceMapper.toDtoList(savedAttendances);
	}
	
	
	@Override
	public List<AttendanceResponseDTO> getAttendanceByTimeTableAndDate(Long schedule_id, LocalDate date) {
		// TODO Auto-generated method stub
		return null;
	}
	@Override
	public List<StudentAttendanceViewDTO> getStudentAttendance(Long studentId, LocalDate startDate, LocalDate endDate) {
		// TODO Auto-generated method stub
		return null;
	}
	@Override
	public AttendanceSummaryDTO getStudedntAttendanceSummary(Long studentId, LocalDate startDate, LocalDate endDate) {
		// TODO Auto-generated method stub
		return null;
	}
	@Override
	public boolean isAttendanceMarkedForTimeTable(Long schedule_id, LocalDate date) {
		// TODO Auto-generated method stub
		return false;
	}
    
    
    

//    @Override
//    public AttendanceResponseDTO markAttendance(AttendanceRequestDTO requestDTO) {
//    	
//    	Student student = studentRepository.findById(requestDTO.getStudentId())
//                .orElseThrow(() -> new ResourceNotFound("Student not found"));
//    	
//    	ClassEntity classEntity = classRepository.findById(requestDTO.getClassId())
//                .orElseThrow(() -> new ResourceNotFound("Class not found"));
//    	
//    	Teacher teacher = classEntity.getTeacher();
//    	
//    	// Prevent duplicate attendance
//        boolean exists = attendanceRepository.existsByStudentStudentIdAndClassEntityClassIdAndDate(
//            requestDTO.getStudentId(), requestDTO.getClassId(), requestDTO.getDate()
//        );
//        if (exists) {
//            throw new IllegalArgumentException("Attendance already marked for this student, class, and date.");
//        }
//
//    	Attendance attendance = attendanceMapper.toEntity(requestDTO);
//    	attendance.setStudent(student);
//    	attendance.setClassEntity(classEntity);
//    	attendance.setRecordBy(teacher);
//    	
//    	Attendance saved = attendanceRepository.save(attendance);
//        return attendanceMapper.toResponseDTO(saved);
//    }
//
//    @Override
//    public AttendanceResponseDTO updateAttendance(Long id, AttendanceRequestDTO requestDTO) {
//        Attendance attendance = attendanceRepository.findById(id)
//                .orElseThrow(() -> new ResourceNotFound("Attendance not found"));
//        attendance.setStudent(studentRepository.findById(requestDTO.getStudentId())
//                .orElseThrow(() -> new ResourceNotFound("Student not found")));
//        attendance.setClassEntity(classRepository.findById(requestDTO.getClassId())
//                .orElseThrow(() -> new ResourceNotFound("Class not found")));
//        attendance.setDate(requestDTO.getDate());
//        attendance.setStatus(requestDTO.getStatus());
//        attendance.setRemark(requestDTO.getRemark());
//        // For recordBy, you may want to get the teacher from context or request
//        //attendance.setRecordBy(null);
//        Attendance updated = attendanceRepository.save(attendance);
//        return attendanceMapper.toResponseDTO(updated);
//    }
//
//    @Override
//    public void deleteAttendance(Long id) {
//        Attendance attendance = attendanceRepository.findById(id)
//                .orElseThrow(() -> new ResourceNotFound("Attendance not found"));
//        attendanceRepository.delete(attendance);
//    }
//
//    @Override
//    public List<AttendanceResponseDTO> getAttendanceByStudentFullName(String fullName) {
//        return attendanceRepository.findByStudentFullName(fullName)
//                .stream()
//                .map(attendanceMapper::toResponseDTO)
//                .collect(Collectors.toList());
//    }
//
//    @Override
//    public List<AttendanceResponseDTO> getAttendanceByStudentId(Long studentId) {
//        // Check if the student exists
//        if (!studentRepository.existsById(studentId)) {
//            throw new ResourceNotFound("Student not found");
//        }
//        // Fetch attendance records for the student
//        return attendanceRepository.findByStudentStudentId(studentId)
//                .stream()
//                .map(attendanceMapper::toResponseDTO)
//                .collect(Collectors.toList());
//    }
//
//    @Override
//    public List<AttendanceResponseDTO> getAttendanceByClassName(String className) {
//        return attendanceRepository.findByClassEntityClassNameContainingIgnoreCase(className)
//                .stream()
//                .map(attendanceMapper::toResponseDTO)
//                .collect(Collectors.toList());
//    }
//
//    @Override
//    public List<AttendanceResponseDTO> getAttendanceByClassNameAndDate(String className, java.time.LocalDate date) {
//        return attendanceRepository.findByClassEntityClassNameAndDate(className, date)
//                .stream()
//                .map(attendanceMapper::toResponseDTO)
//                .collect(Collectors.toList());
//    }
//
//    // New JPA Specification methods
//    @Override
//    public List<AttendanceResponseDTO> findAttendancesByFilter(AttendanceFilter filter) {
//        AttendanceSpec spec = new AttendanceSpec(filter);
//        return attendanceRepository.findAll(spec)
//                .stream()
//                .map(attendanceMapper::toResponseDTO)
//                .collect(Collectors.toList());
//    }
//
//    @Override
//    public List<AttendanceResponseDTO> findAttendancesByStudentName(String studentName) {
//        AttendanceFilter filter = new AttendanceFilter();
//        filter.setStudentName(studentName);
//        return findAttendancesByFilter(filter);
//    }
//
//    @Override
//    public List<AttendanceResponseDTO> findAttendancesByDateRange(LocalDate dateFrom, LocalDate dateTo) {
//        AttendanceFilter filter = new AttendanceFilter();
//        filter.setDateFrom(dateFrom);
//        filter.setDateTo(dateTo);
//        return findAttendancesByFilter(filter);
//    }
//
//    @Override
//    public List<AttendanceResponseDTO> findAttendancesByStatus(String status) {
//        AttendanceFilter filter = new AttendanceFilter();
//        filter.setStatus(AttendanceStatus.valueOf(status.toUpperCase()));
//        return findAttendancesByFilter(filter);
//    }
//
//    @Override
//    public List<AttendanceResponseDTO> findPresentAttendances() {
//        AttendanceFilter filter = new AttendanceFilter();
//        filter.setIsPresent(true);
//        return findAttendancesByFilter(filter);
//    }
//
//    @Override
//    public List<AttendanceResponseDTO> findAbsentAttendances() {
//        AttendanceFilter filter = new AttendanceFilter();
//        filter.setIsPresent(false);
//        return findAttendancesByFilter(filter);
//    }
//
//    @Override
//    public List<AttendanceResponseDTO> findAttendancesByTeacherName(String teacherName) {
//        AttendanceFilter filter = new AttendanceFilter();
//        filter.setTeacherName(teacherName);
//        return findAttendancesByFilter(filter);
//    }
//
//    @Override
//    public List<AttendanceResponseDTO> findAttendancesByClassAndDateRange(String className, LocalDate dateFrom, LocalDate dateTo) {
//        AttendanceFilter filter = new AttendanceFilter();
//        filter.setClassName(className);
//        filter.setDateFrom(dateFrom);
//        filter.setDateTo(dateTo);
//        return findAttendancesByFilter(filter);
//    }
} 