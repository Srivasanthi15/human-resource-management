package com.stackly.human.resource.management.dto.request;

import com.stackly.human.resource.management.enums.LeaveStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record LeaveApprovalRequest(
        @NotNull(message = "Leave status is required")
        LeaveStatus status,
        @Size(max = 500, message = "Comments must be at most 500 characters")
        String comments
) {
}
