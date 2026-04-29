package com.example.employeeleaveandpayrollsystem.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "attendance",
        uniqueConstraints = @UniqueConstraint(
                columnNames = {"employee_id", "month", "year"}))
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Attendance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    private Integer month;
    private Integer year;

    @Builder.Default
    private Integer totalWorkingDays = 0;
    @Builder.Default
    private Integer presentDays = 0;
    @Builder.Default
    private Integer absentDays = 0;
    @Builder.Default
    private Integer leaveDays = 0;

    @Builder.Default
    private boolean payrollGenerated = false;

    public String getMonthName() {
        return java.time.Month.of(month).getDisplayName(
                java.time.format.TextStyle.FULL,
                java.util.Locale.ENGLISH);
    }
}