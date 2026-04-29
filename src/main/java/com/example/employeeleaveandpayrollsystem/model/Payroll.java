package com.example.employeeleaveandpayrollsystem.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "payroll",
        uniqueConstraints = @UniqueConstraint(
                columnNames = {"employee_id", "month", "year"}))
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Payroll {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    private Integer month;
    private Integer year;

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
    private Double lossOfPayDeduction = 0.0;
    @Builder.Default
    private Double grossSalary = 0.0;
    @Builder.Default
    private Double totalDeductions = 0.0;
    @Builder.Default
    private Double netSalary = 0.0;

    @Builder.Default
    private Integer totalWorkingDays = 0;
    @Builder.Default
    private Integer presentDays = 0;
    @Builder.Default
    private Integer absentDays = 0;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    private PayrollStatus status = PayrollStatus.GENERATED;

    @Builder.Default
    private LocalDateTime generatedAt = LocalDateTime.now();
    private String generatedBy;

    public void calculateSalary() {
        this.grossSalary = basicSalary + hra + da + ta;
        this.totalDeductions = pfDeduction + taxDeduction + lossOfPayDeduction;
        this.netSalary = grossSalary - totalDeductions;
        if (this.netSalary < 0) this.netSalary = 0.0;
    }

    public String getMonthName() {
        return java.time.Month.of(month).getDisplayName(
                java.time.format.TextStyle.FULL,
                java.util.Locale.ENGLISH);
    }

    public enum PayrollStatus {
        GENERATED, PAID, HELD
    }
}