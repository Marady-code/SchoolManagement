package com.jaydee.SchoolManagement.specification;

import com.jaydee.SchoolManagement.entity.AttendanceStatus;
import lombok.Data;
import java.time.LocalDate;

@Data
public class AttendanceFilter {
    private Long studentId;
    private Long classId;
    private Long schedule_id;
    private LocalDate startDate;
    private LocalDate endDate;
    private AttendanceStatus status;
} 