package com.stackly.human.resource.management.repository;

import com.stackly.human.resource.management.entity.EmployeeHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EmployeeHistoryRepository extends JpaRepository<EmployeeHistory, Long> {

    List<EmployeeHistory> findByEmployeeIdOrderByCreatedAtDesc(Long employeeId);
}
