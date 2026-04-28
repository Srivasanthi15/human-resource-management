package com.stackly.human.resource.management.service;

import com.stackly.human.resource.management.dto.request.PayrollGenerationRequest;
import com.stackly.human.resource.management.dto.response.PayrollResponse;
import com.stackly.human.resource.management.entity.Attendance;
import com.stackly.human.resource.management.entity.Employee;
import com.stackly.human.resource.management.entity.LeaveRequest;
import com.stackly.human.resource.management.entity.Payroll;
import com.stackly.human.resource.management.enums.AttendanceStatus;
import com.stackly.human.resource.management.enums.EmployeeHistoryType;
import com.stackly.human.resource.management.enums.LeaveStatus;
import com.stackly.human.resource.management.exception.BadRequestException;
import com.stackly.human.resource.management.exception.DuplicateResourceException;
import com.stackly.human.resource.management.exception.ResourceNotFoundException;
import com.stackly.human.resource.management.repository.AttendanceRepository;
import com.stackly.human.resource.management.repository.EmployeeRepository;
import com.stackly.human.resource.management.repository.LeaveRequestRepository;
import com.stackly.human.resource.management.repository.PayrollRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PayrollService {

    private final PayrollRepository payrollRepository;
    private final EmployeeRepository employeeRepository;
    private final AttendanceRepository attendanceRepository;
    private final LeaveRequestRepository leaveRequestRepository;
    private final EmployeeHistoryService employeeHistoryService;

    @Transactional
    public PayrollResponse generatePayroll(PayrollGenerationRequest request) {
        if (payrollRepository.findByEmployeeIdAndPayrollMonthAndPayrollYear(
                request.employeeId(), request.month(), request.year()).isPresent()) {
            throw new DuplicateResourceException("Payroll is already generated for this employee and period");
        }

        Employee employee = employeeRepository.findById(request.employeeId())
                .orElseThrow(() -> new ResourceNotFoundException("Employee with id " + request.employeeId() + " was not found"));

        LocalDate startDate = LocalDate.of(request.year(), request.month(), 1);
        LocalDate endDate = startDate.withDayOfMonth(startDate.lengthOfMonth());

        int workingDays = countWeekdays(startDate, endDate);
        if (workingDays <= 0) {
            throw new BadRequestException("Payroll cannot be generated for a period with zero working days");
        }

        List<Attendance> attendanceRecords = attendanceRepository.findByEmployeeIdAndAttendanceDateBetween(employee.getId(), startDate, endDate);
        int presentDays = countPresentDays(attendanceRecords);

        List<LeaveRequest> approvedLeaves = leaveRequestRepository.findByEmployeeAndStatusWithinPeriod(
                employee.getId(), LeaveStatus.APPROVED, startDate, endDate);
        int approvedLeaveDays = countApprovedLeaveDays(approvedLeaves, startDate, endDate);

        int payableDays = Math.min(workingDays, presentDays + approvedLeaveDays);
        int absentDays = Math.max(workingDays - payableDays, 0);

        // Salary is calculated based on how many payable days the employee has in the month.
        BigDecimal dailyRate = employee.getBaseSalary().divide(BigDecimal.valueOf(workingDays), 2, RoundingMode.HALF_UP);
        BigDecimal netSalary = dailyRate.multiply(BigDecimal.valueOf(payableDays)).setScale(2, RoundingMode.HALF_UP);

        Payroll payroll = new Payroll();
        payroll.setEmployee(employee);
        payroll.setPayrollMonth(request.month());
        payroll.setPayrollYear(request.year());
        payroll.setWorkingDays(workingDays);
        payroll.setPresentDays(presentDays);
        payroll.setApprovedLeaveDays(approvedLeaveDays);
        payroll.setAbsentDays(absentDays);
        payroll.setBaseSalary(employee.getBaseSalary());
        payroll.setNetSalary(netSalary);
        payroll.setGeneratedOn(LocalDate.now());

        Payroll savedPayroll = payrollRepository.save(payroll);
        employeeHistoryService.recordEvent(employee, EmployeeHistoryType.PAYROLL_GENERATED,
                "Payroll generated for " + request.month() + "/" + request.year() + ".");
        log.info("Generated payroll for employee {} for {}/{}", employee.getEmployeeCode(), request.month(), request.year());
        return toResponse(savedPayroll);
    }

    @Transactional(readOnly = true)
    public List<PayrollResponse> getPayrolls(Long employeeId) {
        List<Payroll> payrolls;
        if (employeeId == null) {
            payrolls = payrollRepository.findAll(Sort.by(Sort.Direction.DESC, "payrollYear", "payrollMonth"));
        } else {
            if (!employeeRepository.existsById(employeeId)) {
                throw new ResourceNotFoundException("Employee with id " + employeeId + " was not found");
            }
            payrolls = payrollRepository.findByEmployeeIdOrderByPayrollYearDescPayrollMonthDesc(employeeId);
        }

        List<PayrollResponse> responses = new ArrayList<>();
        for (Payroll payroll : payrolls) {
            responses.add(toResponse(payroll));
        }
        return responses;
    }

    private PayrollResponse toResponse(Payroll payroll) {
        return new PayrollResponse(
                payroll.getId(),
                payroll.getEmployee().getId(),
                payroll.getEmployee().getFullName(),
                payroll.getPayrollMonth(),
                payroll.getPayrollYear(),
                payroll.getWorkingDays(),
                payroll.getPresentDays(),
                payroll.getApprovedLeaveDays(),
                payroll.getAbsentDays(),
                payroll.getBaseSalary(),
                payroll.getNetSalary(),
                payroll.getGeneratedOn()
        );
    }

    private int countWeekdays(LocalDate startDate, LocalDate endDate) {
        int weekdays = 0;
        LocalDate current = startDate;
        while (!current.isAfter(endDate)) {
            if (current.getDayOfWeek() != DayOfWeek.SATURDAY && current.getDayOfWeek() != DayOfWeek.SUNDAY) {
                weekdays++;
            }
            current = current.plusDays(1);
        }
        return weekdays;
    }

    private int countPresentDays(List<Attendance> attendanceRecords) {
        int presentDays = 0;

        for (Attendance attendance : attendanceRecords) {
            if (attendance.getAttendanceStatus() == AttendanceStatus.PRESENT) {
                presentDays++;
            }
        }

        return presentDays;
    }

    private int countApprovedLeaveDays(List<LeaveRequest> approvedLeaves, LocalDate startDate, LocalDate endDate) {
        int approvedLeaveDays = 0;

        for (LeaveRequest leaveRequest : approvedLeaves) {
            LocalDate leaveStartDate = leaveRequest.getStartDate();
            LocalDate leaveEndDate = leaveRequest.getEndDate();

            if (leaveStartDate.isBefore(startDate)) {
                leaveStartDate = startDate;
            }
            if (leaveEndDate.isAfter(endDate)) {
                leaveEndDate = endDate;
            }

            approvedLeaveDays = approvedLeaveDays + countWeekdays(leaveStartDate, leaveEndDate);
        }

        return approvedLeaveDays;
    }
}
