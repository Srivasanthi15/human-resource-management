package com.stackly.human.resource.management.dto.request;

import com.stackly.human.resource.management.enums.AttendanceStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalTime;

public record AttendanceRequest(
        @NotNull(message = "Employee id is required")
        Long employeeId,
        @NotNull(message = "Attendance date is required")
        LocalDate attendanceDate,
        @NotNull(message = "Attendance status is required")
        AttendanceStatus attendanceStatus,
        LocalTime checkInTime,
        LocalTime checkOutTime,
        @Size(max = 500, message = "Notes must be at most 500 characters")
        String notes
) {
}
