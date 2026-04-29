package com.example.employeeleaveandpayrollsystem.service;

import com.example.employeeleaveandpayrollsystem.model.*;
import com.example.employeeleaveandpayrollsystem.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final UserService userService;

    public List<Employee> getAllActiveEmployees() {
        return employeeRepository.findByActive(true);
    }

    public Employee getEmployeeById(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Employee not found"));
    }

    public Employee getEmployeeByUserId(Long userId) {
        return employeeRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Employee not found"));
    }

    public Employee createEmployee(Employee employee, String username,
                                   String password, String email) {
        User user = userService.createUser(
                username, password, email, Role.ROLE_EMPLOYEE);
        employee.setUser(user);
        employee.setEmail(email);
        return employeeRepository.save(employee);
    }

    public Employee updateEmployee(Employee employee) {
        return employeeRepository.save(employee);
    }

    public void deactivateEmployee(Long id) {
        Employee employee = getEmployeeById(id);
        employee.setActive(false);
        employeeRepository.save(employee);
    }

    public List<Employee> getEmployeesByDepartment(String department) {
        return employeeRepository.findByDepartment(department);
    }

    public long getTotalEmployeeCount() {
        return employeeRepository.findByActive(true).size();
    }
}