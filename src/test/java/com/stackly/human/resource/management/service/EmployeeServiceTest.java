package com.stackly.human.resource.management.service;

import com.stackly.human.resource.management.dto.request.EmployeeRequest;
import com.stackly.human.resource.management.dto.response.EmployeeResponse;
import com.stackly.human.resource.management.entity.Department;
import com.stackly.human.resource.management.entity.Employee;
import com.stackly.human.resource.management.enums.EmployeeHistoryType;
import com.stackly.human.resource.management.exception.DuplicateResourceException;
import com.stackly.human.resource.management.repository.DepartmentRepository;
import com.stackly.human.resource.management.repository.EmployeeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private DepartmentRepository departmentRepository;

    @Mock
    private EmployeeHistoryService employeeHistoryService;

    @InjectMocks
    private EmployeeService employeeService;

    @Test
    void createEmployeeShouldPersistEmployeeAndWriteHistory() {
        Department department = new Department();
        department.setId(1L);
        department.setName("Engineering");

        when(employeeRepository.existsByEmployeeCodeIgnoreCase("EMP100")).thenReturn(false);
        when(employeeRepository.existsByEmailIgnoreCase("anita@stackly.com")).thenReturn(false);
        when(departmentRepository.findById(1L)).thenReturn(Optional.of(department));
        when(employeeRepository.save(any(Employee.class))).thenAnswer(invocation -> {
            Employee employee = invocation.getArgument(0);
            employee.setId(10L);
            return employee;
        });

        EmployeeRequest request = new EmployeeRequest(
                "EMP100",
                "Anita",
                "Krishnan",
                "anita@stackly.com",
                "9999999999",
                "QA Engineer",
                LocalDate.of(2026, 4, 20),
                new BigDecimal("70000.00"),
                1L,
                null
        );

        EmployeeResponse response = employeeService.createEmployee(request);

        assertEquals("EMP100", response.employeeCode());
        assertEquals("Engineering", response.departmentName());
        assertEquals("ACTIVE", response.employmentStatus().name());
        verify(employeeHistoryService).recordEvent(ArgumentMatchers.any(Employee.class),
                ArgumentMatchers.eq(EmployeeHistoryType.ONBOARDED),
                ArgumentMatchers.eq("Employee onboarded into the HRMS."));
    }

    @Test
    void createEmployeeShouldRejectDuplicateEmail() {
        when(employeeRepository.existsByEmployeeCodeIgnoreCase("EMP101")).thenReturn(false);
        when(employeeRepository.existsByEmailIgnoreCase("duplicate@stackly.com")).thenReturn(true);

        EmployeeRequest request = new EmployeeRequest(
                "EMP101",
                "Riya",
                "Nair",
                "duplicate@stackly.com",
                "9999999998",
                "Analyst",
                LocalDate.of(2026, 4, 20),
                new BigDecimal("55000.00"),
                1L,
                null
        );

        assertThrows(DuplicateResourceException.class, () -> employeeService.createEmployee(request));
    }
}
