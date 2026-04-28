package com.stackly.human.resource.management.dto.request;

import com.stackly.human.resource.management.enums.LeaveType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record LeaveRequestCreateRequest(
        @NotNull(message = "Employee id is required")
        Long employeeId,
        @NotNull(message = "Start date is required")
        LocalDate startDate,
        @NotNull(message = "End date is required")
        LocalDate endDate,
        @NotNull(message = "Leave type is required")
        LeaveType leaveType,
        @Size(max = 500, message = "Reason must be at most 500 characters")
        String reason
) {
}
