package com.stackly.human.resource.management.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PayrollResponse(
        Long id,
        Long employeeId,
        String employeeName,
        Integer payrollMonth,
        Integer payrollYear,
        Integer workingDays,
        Integer presentDays,
        Integer approvedLeaveDays,
        Integer absentDays,
        BigDecimal baseSalary,
        BigDecimal netSalary,
        LocalDate generatedOn
) {
}
