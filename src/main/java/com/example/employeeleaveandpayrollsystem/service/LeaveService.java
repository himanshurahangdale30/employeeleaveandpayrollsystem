package com.example.employeeleaveandpayrollsystem.service;

import com.example.employeeleaveandpayrollsystem.model.*;
import com.example.employeeleaveandpayrollsystem.model.LeaveRequest.*;
import com.example.employeeleaveandpayrollsystem.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LeaveService {

    private final LeaveRequestRepository leaveRequestRepository;
    private final EmployeeRepository employeeRepository;

    public LeaveRequest applyLeave(Long employeeId, LeaveRequest request) {
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        int days = (int) request.getNumberOfDays();
        validateLeaveBalance(employee, request.getLeaveType(), days);

        request.setEmployee(employee);
        request.setStatus(LeaveStatus.PENDING);
        request.setAppliedAt(LocalDateTime.now());
        return leaveRequestRepository.save(request);
    }

    public LeaveRequest approveLeave(Long leaveId, String approvedBy) {
        LeaveRequest leave = getLeaveById(leaveId);
        Employee employee = leave.getEmployee();

        int days = (int) leave.getNumberOfDays();
        deductLeaveBalance(employee, leave.getLeaveType(), days);
        employeeRepository.save(employee);

        leave.setStatus(LeaveStatus.APPROVED);
        leave.setReviewedBy(approvedBy);
        leave.setReviewedAt(LocalDateTime.now());
        return leaveRequestRepository.save(leave);
    }

    public LeaveRequest rejectLeave(Long leaveId, String rejectedBy,
                                    String reason) {
        LeaveRequest leave = getLeaveById(leaveId);
        leave.setStatus(LeaveStatus.REJECTED);
        leave.setReviewedBy(rejectedBy);
        leave.setRejectionReason(reason);
        leave.setReviewedAt(LocalDateTime.now());
        return leaveRequestRepository.save(leave);
    }

    public List<LeaveRequest> getPendingLeaves() {
        return leaveRequestRepository.findByStatus(LeaveStatus.PENDING);
    }

    public List<LeaveRequest> getLeavesByEmployee(Long employeeId) {
        return leaveRequestRepository.findByEmployeeId(employeeId);
    }

    public List<LeaveRequest> getAllLeaves() {
        return leaveRequestRepository.findAll();
    }

    public LeaveRequest getLeaveById(Long id) {
        return leaveRequestRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Leave not found"));
    }

    public long getPendingLeaveCount() {
        return leaveRequestRepository
                .findByStatus(LeaveStatus.PENDING).size();
    }

    private void validateLeaveBalance(Employee emp,
                                      LeaveType type, int days) {
        switch (type) {
            case CASUAL -> {
                if (emp.getCasualLeaveBalance() < days)
                    throw new RuntimeException(
                            "Insufficient casual leave balance!");
            }
            case SICK -> {
                if (emp.getSickLeaveBalance() < days)
                    throw new RuntimeException(
                            "Insufficient sick leave balance!");
            }
            case EARNED -> {
                if (emp.getEarnedLeaveBalance() < days)
                    throw new RuntimeException(
                            "Insufficient earned leave balance!");
            }
            case UNPAID -> {}
        }
    }

    private void deductLeaveBalance(Employee emp,
                                    LeaveType type, int days) {
        switch (type) {
            case CASUAL -> emp.setCasualLeaveBalance(
                    emp.getCasualLeaveBalance() - days);
            case SICK -> emp.setSickLeaveBalance(
                    emp.getSickLeaveBalance() - days);
            case EARNED -> emp.setEarnedLeaveBalance(
                    emp.getEarnedLeaveBalance() - days);
            case UNPAID -> {}
        }
    }
}