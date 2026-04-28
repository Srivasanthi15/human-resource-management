package com.stackly.human.resource.management.repository;

import com.stackly.human.resource.management.entity.Payroll;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PayrollRepository extends JpaRepository<Payroll, Long> {

    Optional<Payroll> findByEmployeeIdAndPayrollMonthAndPayrollYear(Long employeeId, Integer payrollMonth, Integer payrollYear);

    List<Payroll> findByEmployeeIdOrderByPayrollYearDescPayrollMonthDesc(Long employeeId);
}
