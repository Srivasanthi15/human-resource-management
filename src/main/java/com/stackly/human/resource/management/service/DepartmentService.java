package com.stackly.human.resource.management.service;

import com.stackly.human.resource.management.dto.request.DepartmentRequest;
import com.stackly.human.resource.management.dto.response.DepartmentResponse;
import com.stackly.human.resource.management.entity.Department;
import com.stackly.human.resource.management.exception.BadRequestException;
import com.stackly.human.resource.management.exception.DuplicateResourceException;
import com.stackly.human.resource.management.exception.ResourceNotFoundException;
import com.stackly.human.resource.management.repository.DepartmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class DepartmentService {

    private final DepartmentRepository departmentRepository;

    @Transactional
    public DepartmentResponse createDepartment(DepartmentRequest request) {
        String normalizedName = request.name().trim();
        if (departmentRepository.existsByNameIgnoreCase(normalizedName)) {
            throw new DuplicateResourceException("Department with name '" + normalizedName + "' already exists");
        }

        Department department = new Department();
        department.setName(normalizedName);
        department.setDescription(trimToNull(request.description()));

        Department savedDepartment = departmentRepository.save(department);
        log.info("Created department {}", savedDepartment.getName());
        return toResponse(savedDepartment);
    }

    @Transactional(readOnly = true)
    public List<DepartmentResponse> getAllDepartments() {
        return departmentRepository.findAll(Sort.by(Sort.Direction.ASC, "name"))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public DepartmentResponse getDepartment(Long id) {
        return toResponse(findDepartment(id));
    }

    @Transactional
    public DepartmentResponse updateDepartment(Long id, DepartmentRequest request) {
        Department department = findDepartment(id);
        String normalizedName = request.name().trim();

        departmentRepository.findByNameIgnoreCase(normalizedName)
                .filter(existingDepartment -> !existingDepartment.getId().equals(id))
                .ifPresent(existingDepartment -> {
                    throw new DuplicateResourceException("Department with name '" + normalizedName + "' already exists");
                });

        department.setName(normalizedName);
        department.setDescription(trimToNull(request.description()));

        Department updatedDepartment = departmentRepository.save(department);
        log.info("Updated department {}", updatedDepartment.getName());
        return toResponse(updatedDepartment);
    }

    @Transactional
    public void deleteDepartment(Long id) {
        Department department = findDepartment(id);
        if (!department.getEmployees().isEmpty()) {
            throw new BadRequestException("Department cannot be deleted while employees are assigned to it");
        }
        departmentRepository.delete(department);
        log.info("Deleted department {}", department.getName());
    }

    private Department findDepartment(Long id) {
        return departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department with id " + id + " was not found"));
    }

    private DepartmentResponse toResponse(Department department) {
        return new DepartmentResponse(
                department.getId(),
                department.getName(),
                department.getDescription(),
                department.getEmployees().size()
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
