package com.example.employeeleaveandpayrollsystem.controller;

import com.example.employeeleaveandpayrollsystem.model.*;
import com.example.employeeleaveandpayrollsystem.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.time.LocalDate;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final EmployeeService employeeService;
    private final LeaveService leaveService;
    private final AttendanceService attendanceService;
    private final PayrollService payrollService;

    // ─── DASHBOARD ───────────────────────────
    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("totalEmployees",
                employeeService.getTotalEmployeeCount());
        model.addAttribute("pendingLeaves",
                leaveService.getPendingLeaveCount());
        model.addAttribute("employees",
                employeeService.getAllActiveEmployees());
        model.addAttribute("pendingLeaveList",
                leaveService.getPendingLeaves());
        return "admin/dashboard";
    }

    // ─── EMPLOYEES ───────────────────────────
    @GetMapping("/employees")
    public String listEmployees(Model model) {
        model.addAttribute("employees",
                employeeService.getAllActiveEmployees());
        return "admin/employees";
    }

    @GetMapping("/employees/add")
    public String addEmployeeForm(Model model) {
        model.addAttribute("employee", new Employee());
        return "admin/employee-form";
    }

    @PostMapping("/employees/save")
    public String saveEmployee(
            @ModelAttribute Employee employee,
            @RequestParam String username,
            @RequestParam String password,
            @RequestParam String email,
            RedirectAttributes ra) {
        try {
            employeeService.createEmployee(
                    employee, username, password, email);
            ra.addFlashAttribute("success",
                    "Employee added successfully!");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/employees";
    }

    @GetMapping("/employees/edit/{id}")
    public String editEmployeeForm(
            @PathVariable Long id, Model model) {
        model.addAttribute("employee",
                employeeService.getEmployeeById(id));
        return "admin/employee-form";
    }

    @PostMapping("/employees/update")
    public String updateEmployee(
            @ModelAttribute Employee employee,
            RedirectAttributes ra) {
        try {
            employeeService.updateEmployee(employee);
            ra.addFlashAttribute("success",
                    "Employee updated successfully!");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/employees";
    }

    @GetMapping("/employees/delete/{id}")
    public String deleteEmployee(
            @PathVariable Long id, RedirectAttributes ra) {
        employeeService.deactivateEmployee(id);
        ra.addFlashAttribute("success",
                "Employee deactivated successfully!");
        return "redirect:/admin/employees";
    }

    // ─── LEAVES ──────────────────────────────
    @GetMapping("/leaves")
    public String allLeaves(Model model) {
        model.addAttribute("leaves", leaveService.getAllLeaves());
        return "admin/leaves";
    }

    @GetMapping("/leaves/approve/{id}")
    public String approveLeave(
            @PathVariable Long id,
            Authentication auth,
            RedirectAttributes ra) {
        try {
            leaveService.approveLeave(id, auth.getName());
            ra.addFlashAttribute("success", "Leave approved!");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/leaves";
    }

    @PostMapping("/leaves/reject/{id}")
    public String rejectLeave(
            @PathVariable Long id,
            @RequestParam String reason,
            Authentication auth,
            RedirectAttributes ra) {
        leaveService.rejectLeave(id, auth.getName(), reason);
        ra.addFlashAttribute("success", "Leave rejected!");
        return "redirect:/admin/leaves";
    }

    // ─── ATTENDANCE ──────────────────────────
    @GetMapping("/attendance")
    public String attendancePage(Model model) {
        model.addAttribute("employees",
                employeeService.getAllActiveEmployees());
        model.addAttribute("currentMonth",
                LocalDate.now().getMonthValue());
        model.addAttribute("currentYear",
                LocalDate.now().getYear());
        return "admin/attendance";
    }

    @PostMapping("/attendance/save")
    public String saveAttendance(
            @RequestParam Long employeeId,
            @RequestParam int month,
            @RequestParam int year,
            @RequestParam int totalDays,
            @RequestParam int presentDays,
            @RequestParam int leaveDays,
            RedirectAttributes ra) {
        try {
            attendanceService.saveAttendance(
                    employeeId, month, year,
                    totalDays, presentDays, leaveDays);
            ra.addFlashAttribute("success", "Attendance saved!");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/attendance";
    }

    // ─── PAYROLL ─────────────────────────────
    @GetMapping("/payroll")
    public String payrollPage(Model model) {
        model.addAttribute("employees",
                employeeService.getAllActiveEmployees());
        model.addAttribute("currentMonth",
                LocalDate.now().getMonthValue());
        model.addAttribute("currentYear",
                LocalDate.now().getYear());
        return "admin/payroll";
    }

    @PostMapping("/payroll/generate")
    public String generatePayroll(
            @RequestParam int month,
            @RequestParam int year,
            Authentication auth,
            RedirectAttributes ra) {
        try {
            payrollService.generatePayrollForAll(
                    month, year, auth.getName());
            ra.addFlashAttribute("success",
                    "Payroll generated for all employees!");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/payroll";
    }

    @GetMapping("/payroll/view")
    public String viewPayroll(
            @RequestParam int month,
            @RequestParam int year,
            Model model) {
        model.addAttribute("payrolls",
                payrollService.getPayrollByMonthYear(month, year));
        model.addAttribute("month", month);
        model.addAttribute("year", year);
        return "admin/payroll-list";
    }
}