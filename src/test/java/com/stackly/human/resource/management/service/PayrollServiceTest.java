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
import com.stackly.human.resource.management.exception.DuplicateResourceException;
import com.stackly.human.resource.management.repository.AttendanceRepository;
import com.stackly.human.resource.management.repository.EmployeeRepository;
import com.stackly.human.resource.management.repository.LeaveRequestRepository;
import com.stackly.human.resource.management.repository.PayrollRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PayrollServiceTest {

    @Mock
    private PayrollRepository payrollRepository;

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private AttendanceRepository attendanceRepository;

    @Mock
    private LeaveRequestRepository leaveRequestRepository;

    @Mock
    private EmployeeHistoryService employeeHistoryService;

    @InjectMocks
    private PayrollService payrollService;

    @Test
    void generatePayrollShouldCalculateNetSalaryFromAttendanceAndApprovedLeave() {
        Employee employee = new Employee();
        employee.setId(3L);
        employee.setEmployeeCode("EMP003");
        employee.setFirstName("Neha");
        employee.setLastName("Iyer");
        employee.setBaseSalary(new BigDecimal("22000.00"));

        List<Attendance> attendanceRecords = new ArrayList<>();
        for (int i = 1; i <= 20; i++) {
            Attendance attendance = new Attendance();
            attendance.setAttendanceStatus(AttendanceStatus.PRESENT);
            attendanceRecords.add(attendance);
        }

        LeaveRequest approvedLeave = new LeaveRequest();
        approvedLeave.setStartDate(LocalDate.of(2026, 4, 10));
        approvedLeave.setEndDate(LocalDate.of(2026, 4, 10));
        approvedLeave.setLeaveStatus(LeaveStatus.APPROVED);

        when(payrollRepository.findByEmployeeIdAndPayrollMonthAndPayrollYear(3L, 4, 2026)).thenReturn(Optional.empty());
        when(employeeRepository.findById(3L)).thenReturn(Optional.of(employee));
        when(attendanceRepository.findByEmployeeIdAndAttendanceDateBetween(3L,
                LocalDate.of(2026, 4, 1), LocalDate.of(2026, 4, 30))).thenReturn(attendanceRecords);
        when(leaveRequestRepository.findByEmployeeAndStatusWithinPeriod(3L, LeaveStatus.APPROVED,
                LocalDate.of(2026, 4, 1), LocalDate.of(2026, 4, 30))).thenReturn(List.of(approvedLeave));
        when(payrollRepository.save(any(Payroll.class))).thenAnswer(invocation -> {
            Payroll payroll = invocation.getArgument(0);
            payroll.setId(1L);
            return payroll;
        });

        PayrollResponse response = payrollService.generatePayroll(new PayrollGenerationRequest(3L, 4, 2026));

        assertEquals(22, response.workingDays());
        assertEquals(20, response.presentDays());
        assertEquals(1, response.approvedLeaveDays());
        assertEquals(1, response.absentDays());
        assertEquals(0, response.netSalary().compareTo(new BigDecimal("21000.00")));
        verify(employeeHistoryService).recordEvent(ArgumentMatchers.eq(employee),
                ArgumentMatchers.eq(EmployeeHistoryType.PAYROLL_GENERATED),
                ArgumentMatchers.contains("4/2026"));
    }

    @Test
    void generatePayrollShouldRejectDuplicatePeriod() {
        when(payrollRepository.findByEmployeeIdAndPayrollMonthAndPayrollYear(3L, 4, 2026))
                .thenReturn(Optional.of(new Payroll()));

        assertThrows(DuplicateResourceException.class,
                () -> payrollService.generatePayroll(new PayrollGenerationRequest(3L, 4, 2026)));
    }
}
