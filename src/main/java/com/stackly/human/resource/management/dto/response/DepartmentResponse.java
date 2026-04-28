package com.stackly.human.resource.management.dto.response;

public record DepartmentResponse(
        Long id,
        String name,
        String description,
        long employeeCount
) {
}
