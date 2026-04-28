package com.stackly.human.resource.management.service;

import com.stackly.human.resource.management.dto.request.LeaveApprovalRequest;
import com.stackly.human.resource.management.dto.request.LeaveRequestCreateRequest;
import com.stackly.human.resource.management.dto.response.LeaveRequestResponse;
import com.stackly.human.resource.management.entity.Employee;
import com.stackly.human.resource.management.entity.LeaveRequest;
import com.stackly.human.resource.management.enums.EmployeeHistoryType;
import com.stackly.human.resource.management.enums.EmploymentStatus;
import com.stackly.human.resource.management.enums.LeaveStatus;
import com.stackly.human.resource.management.enums.LeaveType;
import com.stackly.human.resource.management.exception.BadRequestException;
import com.stackly.human.resource.management.repository.EmployeeRepository;
import com.stackly.human.resource.management.repository.LeaveRequestRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LeaveRequestServiceTest {

    @Mock
    private LeaveRequestRepository leaveRequestRepository;

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private EmployeeHistoryService employeeHistoryService;

    @InjectMocks
    private LeaveRequestService leaveRequestService;

    @Test
    void approveLeaveRequestShouldUpdateStatusAndAuditHistory() {
        Employee employee = new Employee();
        employee.setId(3L);
        employee.setEmployeeCode("EMP003");
        employee.setFirstName("Neha");
        employee.setLastName("Iyer");
        employee.setEmploymentStatus(EmploymentStatus.ACTIVE);

        LeaveRequest leaveRequest = new LeaveRequest();
        leaveRequest.setId(1L);
        leaveRequest.setEmployee(employee);
        leaveRequest.setLeaveStatus(LeaveStatus.PENDING);
        leaveRequest.setLeaveType(LeaveType.ANNUAL);
        leaveRequest.setStartDate(LocalDate.of(2026, 4, 25));
        leaveRequest.setEndDate(LocalDate.of(2026, 4, 26));

        when(leaveRequestRepository.findById(1L)).thenReturn(Optional.of(leaveRequest));
        when(leaveRequestRepository.save(any(LeaveRequest.class))).thenAnswer(invocation -> invocation.getArgument(0));

        LeaveRequestResponse response = leaveRequestService.approveLeaveRequest(
                1L,
                new LeaveApprovalRequest(LeaveStatus.APPROVED, "Approved")
        );

        assertEquals(LeaveStatus.APPROVED, response.status());
        assertEquals("system", response.approvedBy());
        verify(employeeHistoryService).recordEvent(ArgumentMatchers.eq(employee),
                ArgumentMatchers.eq(EmployeeHistoryType.LEAVE_APPROVED),
                ArgumentMatchers.contains("approved"));
    }

    @Test
    void createLeaveRequestShouldRejectInvalidDateRange() {
        LeaveRequestCreateRequest request = new LeaveRequestCreateRequest(
                3L,
                LocalDate.of(2026, 4, 28),
                LocalDate.of(2026, 4, 25),
                LeaveType.ANNUAL,
                "Trip"
        );

        assertThrows(BadRequestException.class, () -> leaveRequestService.createLeaveRequest(request));
    }
}
