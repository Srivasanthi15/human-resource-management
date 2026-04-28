package com.stackly.human.resource.management.service;

import com.stackly.human.resource.management.common.SecurityUtils;
import com.stackly.human.resource.management.dto.response.EmployeeHistoryResponse;
import com.stackly.human.resource.management.entity.Employee;
import com.stackly.human.resource.management.entity.EmployeeHistory;
import com.stackly.human.resource.management.enums.EmployeeHistoryType;
import com.stackly.human.resource.management.exception.ResourceNotFoundException;
import com.stackly.human.resource.management.repository.EmployeeHistoryRepository;
import com.stackly.human.resource.management.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmployeeHistoryService {

    private final EmployeeHistoryRepository employeeHistoryRepository;
    private final EmployeeRepository employeeRepository;

    @Transactional
    public void recordEvent(Employee employee, EmployeeHistoryType eventType, String description) {
        EmployeeHistory history = new EmployeeHistory();
        history.setEmployee(employee);
        history.setEventType(eventType);
        history.setDescription(description);
        history.setChangedBy(SecurityUtils.getCurrentUsername());
        history.setCreatedAt(LocalDateTime.now());
        employeeHistoryRepository.save(history);
        log.debug("Recorded {} history event for employee {}", eventType, employee.getEmployeeCode());
    }

    @Transactional(readOnly = true)
    public List<EmployeeHistoryResponse> getEmployeeHistory(Long employeeId) {
        if (!employeeRepository.existsById(employeeId)) {
            throw new ResourceNotFoundException("Employee with id " + employeeId + " was not found");
        }

        return employeeHistoryRepository.findByEmployeeIdOrderByCreatedAtDesc(employeeId)
                .stream()
                .map(history -> new EmployeeHistoryResponse(
                        history.getId(),
                        history.getEventType(),
                        history.getDescription(),
                        history.getChangedBy(),
                        history.getCreatedAt()
                ))
                .toList();
    }
}
