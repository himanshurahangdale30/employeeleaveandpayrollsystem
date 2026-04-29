package com.example.employeeleaveandpayrollsystem.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "employees")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String firstName;

    @Column(nullable = false)
    private String lastName;

    @Column(nullable = false, unique = true)
    private String email;

    private String phone;
    private String designation;
    private String department;
    private LocalDate joiningDate;

    @Builder.Default
    private Double basicSalary = 0.0;
    @Builder.Default
    private Double hra = 0.0;
    @Builder.Default
    private Double da = 0.0;
    @Builder.Default
    private Double ta = 0.0;
    @Builder.Default
    private Double pfDeduction = 0.0;
    @Builder.Default
    private Double taxDeduction = 0.0;

    @Builder.Default
    private Integer casualLeaveBalance = 12;
    @Builder.Default
    private Integer sickLeaveBalance = 12;
    @Builder.Default
    private Integer earnedLeaveBalance = 15;

    @Builder.Default
    private boolean active = true;

    @OneToOne
    @JoinColumn(name = "user_id")
    private User user;

    @OneToMany(mappedBy = "employee", cascade = CascadeType.ALL)
    private List<LeaveRequest> leaveRequests;

    @OneToMany(mappedBy = "employee", cascade = CascadeType.ALL)
    private List<Attendance> attendances;

    @OneToMany(mappedBy = "employee", cascade = CascadeType.ALL)
    private List<Payroll> payrolls;

    public String getFullName() {
        return firstName + " " + lastName;
    }
}
