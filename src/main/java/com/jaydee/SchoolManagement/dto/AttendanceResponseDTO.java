package com.jaydee.SchoolManagement.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.jaydee.SchoolManagement.entity.AttendanceStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AttendanceResponseDTO {
    private Long attendanceId;
    private LocalDateTime attendanceDate;
    private String remarks;
    private boolean isSubmitted;
    private TimeTableDTO timeTable;
    private TeacherDTO recordBy;
    private ClassDTO classEntity;
    private List<AttendanceRecordDTO> attendanceRecords;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TimeTableDTO {
        private Long id;
        private String subject;
        private String startTime;
        private String endTime;
        private String dayOfWeek;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TeacherDTO {
        private Long id;
        private String name;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ClassDTO {
        private Long id;
        private String name;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StudentDTO {
        private Long id;
        private String name;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AttendanceRecordDTO {
        private Long id;
        private StudentDTO student;
        private AttendanceStatus status;
        private String remarks;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }
	
}
