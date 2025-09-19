package com.jaydee.SchoolManagement.mapper;

import java.util.List;

import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

import com.jaydee.SchoolManagement.dto.AttendanceMarkingRequestDTO;
import com.jaydee.SchoolManagement.dto.AttendanceResponseDTO;
import com.jaydee.SchoolManagement.entity.Attendance;
import com.jaydee.SchoolManagement.entity.AttendanceRecord;
import com.jaydee.SchoolManagement.entity.ClassEntity;
import com.jaydee.SchoolManagement.entity.Student;
import com.jaydee.SchoolManagement.entity.Teacher;
import com.jaydee.SchoolManagement.entity.TimeTable;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE, uses = {TimeTableMapper.class, TeacherMapper.class, StudentMapper.class, ClassMapper.class})
public interface AttendanceMapper {

    @Mapping(target = "timeTable", source = "timeTable")
    @Mapping(target = "recordBy", source = "recordBy")
    @Mapping(target = "classEntity", source = "classEntity")
    @Mapping(target = "attendanceRecords", source = "attendanceRecords")
    AttendanceResponseDTO toResponseDTO(Attendance attendance);

    @Mapping(target = "attendanceId", ignore = true)
    @Mapping(target = "attendanceRecords", source = "studentAttendances")
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Attendance toEntity(AttendanceMarkingRequestDTO dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "attendance", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    AttendanceRecord toAttendanceRecordEntity(AttendanceMarkingRequestDTO.StudentAttendanceDTO dto);

    List<AttendanceRecord> toAttendanceRecordEntities(List<AttendanceMarkingRequestDTO.StudentAttendanceDTO> dtos);
    
    List<AttendanceResponseDTO> toDtoList(List<Attendance> attendances);

    @Mapping(target = "subject", expression = "java(timeTable.getSubject().getSubjectName())")
    @Mapping(target = "startTime", source = "timeTable.startTime")
    @Mapping(target = "endTime", source = "timeTable.endTime")
    @Mapping(target = "dayOfWeek", source = "timeTable.dayOfWeek")
    AttendanceResponseDTO.TimeTableDTO toTimeTableDTO(TimeTable timeTable);

    @Mapping(target = "name", expression = "java(teacher.getLastName() + \" \" + teacher.getFirstName())")
    AttendanceResponseDTO.TeacherDTO toTeacherDTO(Teacher teacher);

    @Mapping(target = "name", source = "classEntity.className")
    AttendanceResponseDTO.ClassDTO toClassDTO(ClassEntity classEntity);

    @Mapping(target = "name", expression = "java(student.getLastName() + \" \" + student.getFirstName())")
    AttendanceResponseDTO.StudentDTO toStudentDTO(Student student);

    @AfterMapping
    default void linkAttendanceRecords(@MappingTarget Attendance attendance) {
        if (attendance.getAttendanceRecords() != null) {
            attendance.getAttendanceRecords().forEach(record -> record.setAttendance(attendance));
        }
    }
}
