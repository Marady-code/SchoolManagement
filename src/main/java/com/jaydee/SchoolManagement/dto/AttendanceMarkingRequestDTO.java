package com.jaydee.SchoolManagement.dto;

import com.jaydee.SchoolManagement.entity.AttendanceStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AttendanceMarkingRequestDTO {
    
    @NotNull(message = "Timetable ID is required")
    private Long timeTableId;

    @NotEmpty(message = "At least one student attendance record is required")
    @Valid
    private List<StudentAttendanceDTO> studentAttendances;

    private String remarks;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StudentAttendanceDTO {
        @NotNull(message = "Student ID is required")
        private Long studentId;
        
        @NotNull(message = "Attendance status is required")
        private AttendanceStatus status;
        
        private String remarks;
    }
}