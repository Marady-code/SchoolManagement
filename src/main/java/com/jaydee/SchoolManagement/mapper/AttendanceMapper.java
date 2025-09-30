package com.jaydee.SchoolManagement.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import com.jaydee.SchoolManagement.dto.AttendanceRequestDTO;
import com.jaydee.SchoolManagement.dto.AttendanceResponseDTO;
import com.jaydee.SchoolManagement.entity.Attendance;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface AttendanceMapper {

    @Mapping(target = "studentName", expression = "java(attendance.getStudent() != null ? attendance.getStudent().getLastName() + \" \" + attendance.getStudent().getFirstName() : null)")
    //@Mapping(target = "className", expression = "java(attendance.getClassEntity() != null ? attendance.getClassEntity().getClassName() : null)")
    @Mapping(target = "teacherName", expression = "java(attendance.getRecordedBy() != null ? attendance.getRecordedBy().getLastName() + \" \" + attendance.getRecordedBy().getFirstName() : null)")
    AttendanceResponseDTO toResponseDTO(Attendance attendance);

    Attendance toEntity(AttendanceRequestDTO dto);
}
