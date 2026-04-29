package com.example.employeeleaveandpayrollsystem.controller;

import com.example.employeeleaveandpayrollsystem.model.*;
import com.example.employeeleaveandpayrollsystem.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/employee")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;
    private final LeaveService leaveService;
    private final AttendanceService attendanceService;
    private final PayrollService payrollService;
    private final UserService userService;

    @GetMapping("/dashboard")
    public String dashboard(Authentication auth, Model model) {
        Employee employee = getEmployee(auth);
        model.addAttribute("employee", employee);
        model.addAttribute("leaves",
                leaveService.getLeavesByEmployee(employee.getId()));
        model.addAttribute("attendance",
                attendanceService.getEmployeeAttendance(employee.getId()));
        return "employee/dashboard";
    }

    @GetMapping("/leave/apply")
    public String applyLeaveForm(Authentication auth, Model model) {
        model.addAttribute("employee", getEmployee(auth));
        model.addAttribute("leaveRequest", new LeaveRequest());
        return "employee/apply-leave";
    }

    @PostMapping("/leave/apply")
    public String submitLeave(
            @ModelAttribute LeaveRequest leaveRequest,
            Authentication auth,
            RedirectAttributes ra) {
        try {
            Employee employee = getEmployee(auth);
            leaveService.applyLeave(employee.getId(), leaveRequest);
            ra.addFlashAttribute("success",
                    "Leave applied successfully!");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/employee/leave/status";
    }

    @GetMapping("/leave/status")
    public String leaveStatus(Authentication auth, Model model) {
        Employee employee = getEmployee(auth);
        model.addAttribute("leaves",
                leaveService.getLeavesByEmployee(employee.getId()));
        model.addAttribute("employee", employee);
        return "employee/leave-status";
    }

    @GetMapping("/payslip")
    public String viewPayslips(Authentication auth, Model model) {
        Employee employee = getEmployee(auth);
        model.addAttribute("payrolls",
                payrollService.getEmployeePayrolls(employee.getId()));
        return "employee/payslip";
    }

    @GetMapping("/profile")
    public String viewProfile(Authentication auth, Model model) {
        model.addAttribute("employee", getEmployee(auth));
        return "employee/profile";
    }

    private Employee getEmployee(Authentication auth) {
        return employeeService.getEmployeeByUserId(
                userService.findByUsername(auth.getName()).getId()
        );
    }
}