package com.example.employeeleaveandpayrollsystem.repository;

import com.example.employeeleaveandpayrollsystem.model.LeaveRequest;
import com.example.employeeleaveandpayrollsystem.model.LeaveRequest.LeaveStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, Long> {
    List<LeaveRequest> findByEmployeeId(Long employeeId);
    List<LeaveRequest> findByStatus(LeaveStatus status);
    List<LeaveRequest> findByEmployeeIdAndStatus(Long employeeId, LeaveStatus status);
    long countByEmployeeIdAndStatus(Long employeeId, LeaveStatus status);
}