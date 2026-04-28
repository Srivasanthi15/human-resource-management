package com.stackly.human.resource.management.dto.response;

import com.stackly.human.resource.management.enums.AttendanceStatus;

import java.time.LocalDate;
import java.time.LocalTime;

public record AttendanceResponse(
        Long id,
        Long employeeId,
        String employeeName,
        LocalDate attendanceDate,
        AttendanceStatus attendanceStatus,
        LocalTime checkInTime,
        LocalTime checkOutTime,
        String notes
) {
}
