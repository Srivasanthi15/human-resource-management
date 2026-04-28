package com.stackly.human.resource.management.service;

import com.stackly.human.resource.management.dto.request.EmployeeRequest;
import com.stackly.human.resource.management.dto.request.EmployeeUpdateRequest;
import com.stackly.human.resource.management.dto.response.EmployeeResponse;
import com.stackly.human.resource.management.entity.Department;
import com.stackly.human.resource.management.entity.Employee;
import com.stackly.human.resource.management.enums.EmployeeHistoryType;
import com.stackly.human.resource.management.enums.EmploymentStatus;
import com.stackly.human.resource.management.exception.BadRequestException;
import com.stackly.human.resource.management.exception.DuplicateResourceException;
import com.stackly.human.resource.management.exception.ResourceNotFoundException;
import com.stackly.human.resource.management.repository.DepartmentRepository;
import com.stackly.human.resource.management.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final EmployeeHistoryService employeeHistoryService;

    @Transactional
    public EmployeeResponse createEmployee(EmployeeRequest request) {
        validateUniquenessForCreate(request.employeeCode(), request.email());

        Department department = findDepartment(request.departmentId());
        Employee manager = findManager(request.managerId(), null);

        Employee employee = new Employee();
        employee.setEmployeeCode(request.employeeCode().trim());
        employee.setFirstName(request.firstName().trim());
        employee.setLastName(request.lastName().trim());
        employee.setEmail(request.email().trim().toLowerCase());
        employee.setPhone(trimToNull(request.phone()));
        employee.setJobTitle(request.jobTitle().trim());
        employee.setHireDate(request.hireDate());
        employee.setEmploymentStatus(EmploymentStatus.ACTIVE);
        employee.setBaseSalary(request.baseSalary());
        employee.setDepartment(department);
        employee.setManager(manager);

        Employee savedEmployee = employeeRepository.save(employee);
        employeeHistoryService.recordEvent(savedEmployee, EmployeeHistoryType.ONBOARDED, "Employee onboarded into the HRMS.");
        log.info("Onboarded employee {}", savedEmployee.getEmployeeCode());
        return toResponse(savedEmployee);
    }

    @Transactional(readOnly = true)
    public List<EmployeeResponse> getAllEmployees() {
        List<Employee> employees = employeeRepository.findAll(Sort.by(Sort.Direction.ASC, "id"));
        List<EmployeeResponse> responses = new ArrayList<>();

        for (Employee employee : employees) {
            responses.add(toResponse(employee));
        }

        return responses;
    }

    @Transactional(readOnly = true)
    public EmployeeResponse getEmployee(Long id) {
        return toResponse(findEmployee(id));
    }

    @Transactional
    public EmployeeResponse updateEmployee(Long id, EmployeeUpdateRequest request) {
        Employee employee = findEmployee(id);
        validateUniquenessForUpdate(id, request.employeeCode(), request.email());

        employee.setEmployeeCode(request.employeeCode().trim());
        employee.setFirstName(request.firstName().trim());
        employee.setLastName(request.lastName().trim());
        employee.setEmail(request.email().trim().toLowerCase());
        employee.setPhone(trimToNull(request.phone()));
        employee.setJobTitle(request.jobTitle().trim());
        employee.setHireDate(request.hireDate());
        employee.setEmploymentStatus(request.employmentStatus());
        employee.setBaseSalary(request.baseSalary());
        employee.setDepartment(findDepartment(request.departmentId()));
        employee.setManager(findManager(request.managerId(), id));

        Employee updatedEmployee = employeeRepository.save(employee);
        employeeHistoryService.recordEvent(updatedEmployee, EmployeeHistoryType.UPDATED, "Employee profile updated.");
        log.info("Updated employee {}", updatedEmployee.getEmployeeCode());
        return toResponse(updatedEmployee);
    }

    @Transactional
    public void deactivateEmployee(Long id) {
        Employee employee = findEmployee(id);
        employee.setEmploymentStatus(EmploymentStatus.TERMINATED);
        employeeRepository.save(employee);
        employeeHistoryService.recordEvent(employee, EmployeeHistoryType.STATUS_CHANGED, "Employee marked as terminated.");
        log.info("Terminated employee {}", employee.getEmployeeCode());
    }

    private void validateUniquenessForCreate(String employeeCode, String email) {
        if (employeeRepository.existsByEmployeeCodeIgnoreCase(employeeCode.trim())) {
            throw new DuplicateResourceException("Employee code '" + employeeCode + "' already exists");
        }
        if (employeeRepository.existsByEmailIgnoreCase(email.trim())) {
            throw new DuplicateResourceException("Employee email '" + email + "' already exists");
        }
    }

    private void validateUniquenessForUpdate(Long employeeId, String employeeCode, String email) {
        if (employeeRepository.existsByEmployeeCodeIgnoreCaseAndIdNot(employeeCode.trim(), employeeId)) {
            throw new DuplicateResourceException("Employee code '" + employeeCode + "' already exists");
        }
        if (employeeRepository.existsByEmailIgnoreCaseAndIdNot(email.trim(), employeeId)) {
            throw new DuplicateResourceException("Employee email '" + email + "' already exists");
        }
    }

    private Department findDepartment(Long departmentId) {
        return departmentRepository.findById(departmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Department with id " + departmentId + " was not found"));
    }

    private Employee findEmployee(Long employeeId) {
        return employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee with id " + employeeId + " was not found"));
    }

    private Employee findManager(Long managerId, Long employeeId) {
        if (managerId == null) {
            return null;
        }
        if (employeeId != null && managerId.equals(employeeId)) {
            throw new BadRequestException("Employee cannot be assigned as their own manager");
        }
        return findEmployee(managerId);
    }

    private EmployeeResponse toResponse(Employee employee) {
        String managerName = null;
        Long managerId = null;

        if (employee.getManager() != null) {
            managerId = employee.getManager().getId();
            managerName = employee.getManager().getFullName();
        }

        return new EmployeeResponse(
                employee.getId(),
                employee.getEmployeeCode(),
                employee.getFirstName(),
                employee.getLastName(),
                employee.getFullName(),
                employee.getEmail(),
                employee.getPhone(),
                employee.getJobTitle(),
                employee.getHireDate(),
                employee.getEmploymentStatus(),
                employee.getBaseSalary(),
                employee.getDepartment().getId(),
                employee.getDepartment().getName(),
                managerId,
                managerName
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
