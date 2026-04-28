package com.stackly.human.resource.management.service;

import com.stackly.human.resource.management.common.SecurityUtils;
import com.stackly.human.resource.management.dto.request.LeaveApprovalRequest;
import com.stackly.human.resource.management.dto.request.LeaveRequestCreateRequest;
import com.stackly.human.resource.management.dto.response.LeaveRequestResponse;
import com.stackly.human.resource.management.entity.Employee;
import com.stackly.human.resource.management.entity.LeaveRequest;
import com.stackly.human.resource.management.enums.EmployeeHistoryType;
import com.stackly.human.resource.management.enums.EmploymentStatus;
import com.stackly.human.resource.management.enums.LeaveStatus;
import com.stackly.human.resource.management.exception.BadRequestException;
import com.stackly.human.resource.management.exception.ResourceNotFoundException;
import com.stackly.human.resource.management.repository.EmployeeRepository;
import com.stackly.human.resource.management.repository.LeaveRequestRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class LeaveRequestService {

    private final LeaveRequestRepository leaveRequestRepository;
    private final EmployeeRepository employeeRepository;
    private final EmployeeHistoryService employeeHistoryService;

    @Transactional
    public LeaveRequestResponse createLeaveRequest(LeaveRequestCreateRequest request) {
        if (request.endDate().isBefore(request.startDate())) {
            throw new BadRequestException("End date cannot be before start date");
        }

        Employee employee = findEmployee(request.employeeId());
        if (employee.getEmploymentStatus() == EmploymentStatus.TERMINATED) {
            throw new BadRequestException("Leave cannot be applied for a terminated employee");
        }

        LeaveRequest leaveRequest = new LeaveRequest();
        leaveRequest.setEmployee(employee);
        leaveRequest.setStartDate(request.startDate());
        leaveRequest.setEndDate(request.endDate());
        leaveRequest.setLeaveType(request.leaveType());
        leaveRequest.setReason(trimToNull(request.reason()));
        leaveRequest.setLeaveStatus(LeaveStatus.PENDING);
        leaveRequest.setAppliedOn(LocalDate.now());

        LeaveRequest savedLeaveRequest = leaveRequestRepository.save(leaveRequest);
        employeeHistoryService.recordEvent(employee, EmployeeHistoryType.LEAVE_REQUESTED,
                "Leave request submitted from " + request.startDate() + " to " + request.endDate() + ".");
        log.info("Created leave request {} for employee {}", savedLeaveRequest.getId(), employee.getEmployeeCode());
        return toResponse(savedLeaveRequest);
    }

    @Transactional
    public LeaveRequestResponse approveLeaveRequest(Long leaveId, LeaveApprovalRequest request) {
        LeaveRequest leaveRequest = findLeaveRequest(leaveId);
        if (leaveRequest.getLeaveStatus() != LeaveStatus.PENDING) {
            throw new BadRequestException("Only pending leave requests can be reviewed");
        }
        if (request.status() == LeaveStatus.PENDING) {
            throw new BadRequestException("Leave approval status must be APPROVED or REJECTED");
        }

        leaveRequest.setLeaveStatus(request.status());
        leaveRequest.setApprovedOn(LocalDate.now());
        leaveRequest.setApprovedBy(SecurityUtils.getCurrentUsername());
        leaveRequest.setComments(trimToNull(request.comments()));

        LeaveRequest updatedLeaveRequest = leaveRequestRepository.save(leaveRequest);
        EmployeeHistoryType historyType = request.status() == LeaveStatus.APPROVED
                ? EmployeeHistoryType.LEAVE_APPROVED
                : EmployeeHistoryType.LEAVE_REJECTED;
        employeeHistoryService.recordEvent(updatedLeaveRequest.getEmployee(), historyType,
                "Leave request " + request.status().name().toLowerCase() + " by " + updatedLeaveRequest.getApprovedBy() + ".");
        log.info("Updated leave request {} to status {}", leaveId, request.status());
        return toResponse(updatedLeaveRequest);
    }

    @Transactional(readOnly = true)
    public List<LeaveRequestResponse> getAllLeaveRequests() {
        List<LeaveRequest> leaveRequests = leaveRequestRepository.findAll(Sort.by(Sort.Direction.DESC, "appliedOn", "id"));
        List<LeaveRequestResponse> responses = new ArrayList<>();

        for (LeaveRequest leaveRequest : leaveRequests) {
            responses.add(toResponse(leaveRequest));
        }

        return responses;
    }

    @Transactional(readOnly = true)
    public List<LeaveRequestResponse> getLeaveRequestsByEmployee(Long employeeId) {
        if (!employeeRepository.existsById(employeeId)) {
            throw new ResourceNotFoundException("Employee with id " + employeeId + " was not found");
        }

        List<LeaveRequest> leaveRequests = leaveRequestRepository.findByEmployeeIdOrderByAppliedOnDesc(employeeId);
        List<LeaveRequestResponse> responses = new ArrayList<>();

        for (LeaveRequest leaveRequest : leaveRequests) {
            responses.add(toResponse(leaveRequest));
        }

        return responses;
    }

    private Employee findEmployee(Long employeeId) {
        return employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee with id " + employeeId + " was not found"));
    }

    private LeaveRequest findLeaveRequest(Long leaveId) {
        return leaveRequestRepository.findById(leaveId)
                .orElseThrow(() -> new ResourceNotFoundException("Leave request with id " + leaveId + " was not found"));
    }

    private LeaveRequestResponse toResponse(LeaveRequest leaveRequest) {
        Employee employee = leaveRequest.getEmployee();

        return new LeaveRequestResponse(
                leaveRequest.getId(),
                employee.getId(),
                employee.getFullName(),
                leaveRequest.getStartDate(),
                leaveRequest.getEndDate(),
                leaveRequest.getLeaveType(),
                leaveRequest.getReason(),
                leaveRequest.getLeaveStatus(),
                leaveRequest.getAppliedOn(),
                leaveRequest.getApprovedOn(),
                leaveRequest.getApprovedBy(),
                leaveRequest.getComments()
        );
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
