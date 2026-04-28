package com.stackly.human.resource.management.dto.response;

import com.stackly.human.resource.management.enums.EmploymentStatus;

import java.math.BigDecimal;
import java.time.LocalDate;

public record EmployeeResponse(
        Long id,
        String employeeCode,
        String firstName,
        String lastName,
        String fullName,
        String email,
        String phone,
        String jobTitle,
        LocalDate hireDate,
        EmploymentStatus employmentStatus,
        BigDecimal baseSalary,
        Long departmentId,
        String departmentName,
        Long managerId,
        String managerName
) {
}
