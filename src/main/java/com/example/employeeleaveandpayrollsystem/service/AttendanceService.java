package com.example.employeeleaveandpayrollsystem.service;

import com.example.employeeleaveandpayrollsystem.model.*;
import com.example.employeeleaveandpayrollsystem.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final EmployeeRepository employeeRepository;

    public Attendance saveAttendance(Long employeeId, int month,
                                     int year, int totalDays,
                                     int presentDays, int leaveDays) {
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        Optional<Attendance> existing =
                attendanceRepository
                        .findByEmployeeIdAndMonthAndYear(employeeId, month, year);

        Attendance attendance = existing.orElse(new Attendance());
        attendance.setEmployee(employee);
        attendance.setMonth(month);
        attendance.setYear(year);
        attendance.setTotalWorkingDays(totalDays);
        attendance.setPresentDays(presentDays);
        attendance.setLeaveDays(leaveDays);
        attendance.setAbsentDays(totalDays - presentDays - leaveDays);
        return attendanceRepository.save(attendance);
    }

    public List<Attendance> getAttendanceByMonthYear(int month, int year) {
        return attendanceRepository.findByMonthAndYear(month, year);
    }

    public Optional<Attendance> getAttendance(Long employeeId,
                                              int month, int year) {
        return attendanceRepository
                .findByEmployeeIdAndMonthAndYear(employeeId, month, year);
    }

    public List<Attendance> getEmployeeAttendance(Long employeeId) {
        return attendanceRepository.findByEmployeeId(employeeId);
    }
}