package com.stackly.human.resource.management.repository;

import com.stackly.human.resource.management.entity.LeaveRequest;
import com.stackly.human.resource.management.enums.LeaveStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, Long> {

    List<LeaveRequest> findByEmployeeIdOrderByAppliedOnDesc(Long employeeId);

    @Query("""
            select lr from LeaveRequest lr
            where lr.employee.id = :employeeId
              and lr.leaveStatus = :status
              and lr.startDate <= :endDate
              and lr.endDate >= :startDate
            """)
    List<LeaveRequest> findByEmployeeAndStatusWithinPeriod(
            @Param("employeeId") Long employeeId,
            @Param("status") LeaveStatus status,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );
}
