package com.example.employeeleaveandpayrollsystem.repository;

import com.example.employeeleaveandpayrollsystem.model.Attendance;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {
    Optional<Attendance> findByEmployeeIdAndMonthAndYear(Long employeeId, int month, int year);
    List<Attendance> findByMonthAndYear(int month, int year);
    List<Attendance> findByEmployeeId(Long employeeId);
}