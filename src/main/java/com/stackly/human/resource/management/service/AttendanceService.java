package com.stackly.human.resource.management.service;

import com.stackly.human.resource.management.dto.request.AttendanceRequest;
import com.stackly.human.resource.management.dto.response.AttendanceResponse;
import com.stackly.human.resource.management.entity.Attendance;
import com.stackly.human.resource.management.entity.Employee;
import com.stackly.human.resource.management.enums.EmployeeHistoryType;
import com.stackly.human.resource.management.exception.BadRequestException;
import com.stackly.human.resource.management.exception.DuplicateResourceException;
import com.stackly.human.resource.management.exception.ResourceNotFoundException;
import com.stackly.human.resource.management.repository.AttendanceRepository;
import com.stackly.human.resource.management.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final EmployeeRepository employeeRepository;
    private final EmployeeHistoryService employeeHistoryService;

    @Transactional
    public AttendanceResponse markAttendance(AttendanceRequest request) {
        if (attendanceRepository.findByEmployeeIdAndAttendanceDate(request.employeeId(), request.attendanceDate()).isPresent()) {
            throw new DuplicateResourceException("Attendance is already marked for this employee on the given date");
        }
        if (request.checkInTime() != null && request.checkOutTime() != null && request.checkOutTime().isBefore(request.checkInTime())) {
            throw new BadRequestException("Check-out time cannot be before check-in time");
        }

        Employee employee = findEmployee(request.employeeId());

        Attendance attendance = new Attendance();
        attendance.setEmployee(employee);
        attendance.setAttendanceDate(request.attendanceDate());
        attendance.setAttendanceStatus(request.attendanceStatus());
        attendance.setCheckInTime(request.checkInTime());
        attendance.setCheckOutTime(request.checkOutTime());
        attendance.setNotes(trimToNull(request.notes()));

        Attendance savedAttendance = attendanceRepository.save(attendance);
        employeeHistoryService.recordEvent(employee, EmployeeHistoryType.ATTENDANCE_MARKED,
                "Attendance marked as " + request.attendanceStatus() + " for " + request.attendanceDate() + ".");
        log.info("Marked attendance for employee {} on {}", employee.getEmployeeCode(), request.attendanceDate());
        return toResponse(savedAttendance);
    }

    @Transactional(readOnly = true)
    public List<AttendanceResponse> getAttendanceRecords(Long employeeId) {
        List<Attendance> records;
        if (employeeId == null) {
            records = attendanceRepository.findAll(Sort.by(Sort.Direction.DESC, "attendanceDate", "id"));
        } else {
            if (!employeeRepository.existsById(employeeId)) {
                throw new ResourceNotFoundException("Employee with id " + employeeId + " was not found");
            }
            records = attendanceRepository.findByEmployeeIdOrderByAttendanceDateDesc(employeeId);
        }

        return records.stream()
                .map(this::toResponse)
                .toList();
    }

    private Employee findEmployee(Long employeeId) {
        return employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee with id " + employeeId + " was not found"));
    }

    private AttendanceResponse toResponse(Attendance attendance) {
        return new AttendanceResponse(
                attendance.getId(),
                attendance.getEmployee().getId(),
                attendance.getEmployee().getFullName(),
                attendance.getAttendanceDate(),
                attendance.getAttendanceStatus(),
                attendance.getCheckInTime(),
                attendance.getCheckOutTime(),
                attendance.getNotes()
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
