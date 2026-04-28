package com.stackly.human.resource.management.dto.response;

import com.stackly.human.resource.management.enums.EmployeeHistoryType;

import java.time.LocalDateTime;

public record EmployeeHistoryResponse(
        Long id,
        EmployeeHistoryType eventType,
        String description,
        String changedBy,
        LocalDateTime createdAt
) {
}
