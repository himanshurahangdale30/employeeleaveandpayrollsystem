package com.example.employeeleaveandpayrollsystem.controller;

import com.example.employeeleaveandpayrollsystem.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/manager")
@RequiredArgsConstructor
public class ManagerController {

    private final LeaveService leaveService;
    private final EmployeeService employeeService;
    private final AttendanceService attendanceService;

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("pendingLeaves",
                leaveService.getPendingLeaveCount());
        model.addAttribute("totalEmployees",
                employeeService.getTotalEmployeeCount());
        model.addAttribute("pendingLeaveList",
                leaveService.getPendingLeaves());
        return "manager/dashboard";
    }

    @GetMapping("/leaves")
    public String allLeaves(Model model) {
        model.addAttribute("leaves", leaveService.getAllLeaves());
        return "manager/leaves";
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
        return "redirect:/manager/leaves";
    }

    @PostMapping("/leaves/reject/{id}")
    public String rejectLeave(
            @PathVariable Long id,
            @RequestParam String reason,
            Authentication auth,
            RedirectAttributes ra) {
        leaveService.rejectLeave(id, auth.getName(), reason);
        ra.addFlashAttribute("success", "Leave rejected!");
        return "redirect:/manager/leaves";
    }

    @GetMapping("/attendance")
    public String viewAttendance(
            @RequestParam(defaultValue = "0") int month,
            @RequestParam(defaultValue = "0") int year,
            Model model) {
        int m = month == 0
                ? java.time.LocalDate.now().getMonthValue() : month;
        int y = year == 0
                ? java.time.LocalDate.now().getYear() : year;
        model.addAttribute("attendances",
                attendanceService.getAttendanceByMonthYear(m, y));
        model.addAttribute("month", m);
        model.addAttribute("year", y);
        return "manager/attendance";
    }

    @GetMapping("/employees")
    public String viewTeam(Model model) {
        model.addAttribute("employees",
                employeeService.getAllActiveEmployees());
        return "manager/employees";
    }
}