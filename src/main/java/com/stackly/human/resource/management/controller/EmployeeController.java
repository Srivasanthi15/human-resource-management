package com.stackly.human.resource.management.controller;

import com.stackly.human.resource.management.common.MessageResponse;
import com.stackly.human.resource.management.dto.request.EmployeeRequest;
import com.stackly.human.resource.management.dto.request.EmployeeUpdateRequest;
import com.stackly.human.resource.management.dto.response.EmployeeHistoryResponse;
import com.stackly.human.resource.management.dto.response.EmployeeResponse;
import com.stackly.human.resource.management.service.EmployeeHistoryService;
import com.stackly.human.resource.management.service.EmployeeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/employees")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;
    private final EmployeeHistoryService employeeHistoryService;

    @PostMapping
    @PreAuthorize("hasRole('HR_ADMIN')")
    public ResponseEntity<EmployeeResponse> createEmployee(@Valid @RequestBody EmployeeRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(employeeService.createEmployee(request));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('HR_ADMIN', 'MANAGER')")
    public List<EmployeeResponse> getEmployees() {
        return employeeService.getAllEmployees();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('HR_ADMIN', 'MANAGER')")
    public EmployeeResponse getEmployee(@PathVariable Long id) {
        return employeeService.getEmployee(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('HR_ADMIN')")
    public EmployeeResponse updateEmployee(@PathVariable Long id, @Valid @RequestBody EmployeeUpdateRequest request) {
        return employeeService.updateEmployee(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('HR_ADMIN')")
    public MessageResponse deactivateEmployee(@PathVariable Long id) {
        employeeService.deactivateEmployee(id);
        return new MessageResponse("Employee marked as terminated");
    }

    @GetMapping("/{id}/history")
    @PreAuthorize("hasAnyRole('HR_ADMIN', 'MANAGER')")
    public List<EmployeeHistoryResponse> getEmployeeHistory(@PathVariable Long id) {
        return employeeHistoryService.getEmployeeHistory(id);
    }
}
