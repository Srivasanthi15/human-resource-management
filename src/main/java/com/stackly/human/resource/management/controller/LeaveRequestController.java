package com.stackly.human.resource.management.controller;

import com.stackly.human.resource.management.dto.request.LeaveApprovalRequest;
import com.stackly.human.resource.management.dto.request.LeaveRequestCreateRequest;
import com.stackly.human.resource.management.dto.response.LeaveRequestResponse;
import com.stackly.human.resource.management.service.LeaveRequestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/leaves")
@RequiredArgsConstructor
public class LeaveRequestController {

    private final LeaveRequestService leaveRequestService;

    @PostMapping
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'MANAGER', 'HR_ADMIN')")
    public ResponseEntity<LeaveRequestResponse> createLeaveRequest(@Valid @RequestBody LeaveRequestCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(leaveRequestService.createLeaveRequest(request));
    }

    @PutMapping("/{id}/approval")
    @PreAuthorize("hasAnyRole('MANAGER', 'HR_ADMIN')")
    public LeaveRequestResponse approveLeaveRequest(@PathVariable Long id, @Valid @RequestBody LeaveApprovalRequest request) {
        return leaveRequestService.approveLeaveRequest(id, request);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('HR_ADMIN', 'MANAGER')")
    public List<LeaveRequestResponse> getLeaveRequests() {
        return leaveRequestService.getAllLeaveRequests();
    }

    @GetMapping("/employee/{employeeId}")
    @PreAuthorize("hasAnyRole('HR_ADMIN', 'MANAGER', 'EMPLOYEE')")
    public List<LeaveRequestResponse> getLeaveRequestsByEmployee(@PathVariable Long employeeId) {
        return leaveRequestService.getLeaveRequestsByEmployee(employeeId);
    }
}
