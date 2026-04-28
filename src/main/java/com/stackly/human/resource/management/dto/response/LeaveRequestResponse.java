package com.stackly.human.resource.management.dto.response;

import com.stackly.human.resource.management.enums.LeaveStatus;
import com.stackly.human.resource.management.enums.LeaveType;

import java.time.LocalDate;

public record LeaveRequestResponse(
        Long id,
        Long employeeId,
        String employeeName,
        LocalDate startDate,
        LocalDate endDate,
        LeaveType leaveType,
        String reason,
        LeaveStatus status,
        LocalDate appliedOn,
        LocalDate approvedOn,
        String approvedBy,
        String comments
) {
}
