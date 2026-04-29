package com.example.employeeleaveandpayrollsystem.service;

import com.example.employeeleaveandpayrollsystem.model.*;
import com.example.employeeleaveandpayrollsystem.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PayrollService {

    private final PayrollRepository payrollRepository;
    private final EmployeeRepository employeeRepository;
    private final AttendanceRepository attendanceRepository;

    public Payroll generatePayroll(Long employeeId, int month,
                                   int year, String generatedBy) {
        Employee emp = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        Attendance attendance = attendanceRepository
                .findByEmployeeIdAndMonthAndYear(employeeId, month, year)
                .orElseThrow(() -> new RuntimeException(
                        "Attendance not found for this month"));

        double perDaySalary = emp.getBasicSalary()
                / attendance.getTotalWorkingDays();
        double lop = perDaySalary * attendance.getAbsentDays();

        Payroll payroll = payrollRepository
                .findByEmployeeIdAndMonthAndYear(employeeId, month, year)
                .orElse(new Payroll());

        payroll.setEmployee(emp);
        payroll.setMonth(month);
        payroll.setYear(year);
        payroll.setBasicSalary(emp.getBasicSalary());
        payroll.setHra(emp.getHra());
        payroll.setDa(emp.getDa());
        payroll.setTa(emp.getTa());
        payroll.setPfDeduction(emp.getPfDeduction());
        payroll.setTaxDeduction(emp.getTaxDeduction());
        payroll.setLossOfPayDeduction(
                Math.round(lop * 100.0) / 100.0);
        payroll.setTotalWorkingDays(attendance.getTotalWorkingDays());
        payroll.setPresentDays(attendance.getPresentDays());
        payroll.setAbsentDays(attendance.getAbsentDays());
        payroll.setGeneratedBy(generatedBy);
        payroll.setGeneratedAt(LocalDateTime.now());
        payroll.setStatus(Payroll.PayrollStatus.GENERATED);
        payroll.calculateSalary();

        attendance.setPayrollGenerated(true);
        attendanceRepository.save(attendance);

        return payrollRepository.save(payroll);
    }

    public void generatePayrollForAll(int month, int year,
                                      String generatedBy) {
        List<Employee> employees = employeeRepository.findByActive(true);
        for (Employee emp : employees) {
            try {
                generatePayroll(emp.getId(), month, year, generatedBy);
            } catch (Exception e) {
                System.out.println("Skipping " + emp.getFullName()
                        + ": " + e.getMessage());
            }
        }
    }

    public List<Payroll> getPayrollByMonthYear(int month, int year) {
        return payrollRepository.findByMonthAndYear(month, year);
    }

    public List<Payroll> getEmployeePayrolls(Long employeeId) {
        return payrollRepository.findByEmployeeId(employeeId);
    }

    public Payroll getPayroll(Long employeeId, int month, int year) {
        return payrollRepository
                .findByEmployeeIdAndMonthAndYear(employeeId, month, year)
                .orElseThrow(() -> new RuntimeException("Payroll not found"));
    }
}