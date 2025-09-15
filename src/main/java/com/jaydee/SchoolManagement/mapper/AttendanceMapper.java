package com.jaydee.SchoolManagement.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import com.jaydee.SchoolManagement.dto.AttendanceRequestDTO;
import com.jaydee.SchoolManagement.dto.AttendanceResponseDTO;
import com.jaydee.SchoolManagement.dto.BulkAttendanceRequestDTO;
import com.jaydee.SchoolManagement.entity.Attendance;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface AttendanceMapper {

    @Mapping(target = "attendanceId", source = "attendanceId")
    @Mapping(target = "studentId", expression = "java(attendance.getStudent() != null ? attendance.getStudent().getStudentId() : null)")
    @Mapping(target = "studentName", expression = "java(attendance.getStudent() != null ? attendance.getStudent().getFirstName() + \" \" + attendance.getStudent().getLastName() : null)")
    //@Mapping(target = "studentFullName", expression = "java(attendance.getStudent() != null ? attendance.getStudent().getFirstName() + \" \" + attendance.getStudent().getLastName() : null)")
    @Mapping(target = "classId", expression = "java(attendance.getClassEntity() != null ? attendance.getClassEntity().getClassId() : null)")
    @Mapping(target = "className", expression = "java(attendance.getClassEntity() != null ? attendance.getClassEntity().getClassName() : null)")
    @Mapping(target = "timeTableId", expression = "java(attendance.getTimeTable() != null ? attendance.getTimeTable().getScheduleId() : null)")
    //@Mapping(target = "timeTableInfo", expression = "java(attendance.getTimeTable() != null ? attendance.getTimeTable().getFullScheduleInfo() : null)")
    @Mapping(target = "subjectName", expression = "java(attendance.getTimeTable() != null && attendance.getTimeTable().getSubject() != null ? attendance.getTimeTable().getSubject().getSubjectName() : null)")
    @Mapping(target = "subjectCode", expression = "java(attendance.getTimeTable() != null && attendance.getTimeTable().getSubject() != null ? attendance.getTimeTable().getSubject().getCode() : null)")
    @Mapping(target = "dayOfWeek", expression = "java(attendance.getTimeTable() != null ? attendance.getTimeTable().getDayOfWeek().name() : null)")
    @Mapping(target = "timeSlot", expression = "java(attendance.getTimeTable() != null ? attendance.getTimeTable().getFormattedTime() : null)")
    @Mapping(target = "teacherId", expression = "java(attendance.getRecordBy() != null ? attendance.getRecordBy().getTeacherId() : null)")
    @Mapping(target = "teacherName", expression = "java(attendance.getRecordBy() != null ? attendance.getRecordBy().getFirstName() + \" \" + attendance.getRecordBy().getLastName() : null)")
    //@Mapping(target = "teacherFullName", expression = "java(attendance.getRecordBy() != null ? attendance.getRecordBy().getFirstName() + \" \" + attendance.getRecordBy().getLastName() : null)")
    @Mapping(target = "date", source = "date")
    @Mapping(target = "status", source = "status")
    //@Mapping(target = "statusDisplay", expression = "java(attendance.getStatus() != null ? attendance.getStatus().name().charAt(0) + attendance.getStatus().name().substring(1).toLowerCase() : null)")
    @Mapping(target = "remark", source = "remark")
    @Mapping(target = "markedAt", source = "markedAt")
    @Mapping(target = "createdAt", source = "createdAt")
    @Mapping(target = "updatedAt", source = "updatedAt")
    @Mapping(target = "isPresent", expression = "java(attendance.isPresent())")
    @Mapping(target = "isLate", expression = "java(attendance.isLate())")
    @Mapping(target = "isExcused", expression = "java(attendance.isExcused())")
    @Mapping(target = "isAbsent", expression = "java(attendance.isAbsent())")
    @Mapping(target = "isPermission", expression = "java(attendance.isPermission())")
    AttendanceResponseDTO toResponseDTO(Attendance attendance);

    @Mapping(target = "attendanceId", ignore = true)
    @Mapping(target = "date", source = "date")
    @Mapping(target = "status", source = "status")
    @Mapping(target = "remark", source = "remark")
    @Mapping(target = "markedAt", ignore = true)
    @Mapping(target = "student", ignore = true)
    @Mapping(target = "classEntity", ignore = true)
    @Mapping(target = "timeTable", ignore = true)
    @Mapping(target = "recordBy", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "isDeleted", ignore = true)
    Attendance toEntity(AttendanceRequestDTO dto);

    List<AttendanceResponseDTO> toResponseDTOList(List<Attendance> attendances);

    // Helper method to create attendance from bulk request
    default Attendance toEntityFromBulk(BulkAttendanceRequestDTO.StudentAttendanceDTO studentAttendance, 
                                      AttendanceRequestDTO baseRequest) {
        AttendanceRequestDTO requestDTO = new AttendanceRequestDTO();
        requestDTO.setStudentId(studentAttendance.getStudentId());
        requestDTO.setClassId(baseRequest.getClassId());
        requestDTO.setTimeTableId(baseRequest.getTimeTableId());
        requestDTO.setDate(baseRequest.getDate());
        requestDTO.setStatus(studentAttendance.getStatus());
        requestDTO.setRemark(studentAttendance.getRemark());
        requestDTO.setTeacherId(baseRequest.getTeacherId());
        return toEntity(requestDTO);
    }
}
