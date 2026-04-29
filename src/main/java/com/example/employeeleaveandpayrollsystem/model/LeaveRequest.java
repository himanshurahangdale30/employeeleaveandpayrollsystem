package com.example.employeeleaveandpayrollsystem.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Entity
@Table(name = "leave_requests")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LeaveRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    @Enumerated(EnumType.STRING)
    private LeaveType leaveType;

    private LocalDate fromDate;
    private LocalDate toDate;

    @Column(length = 500)
    private String reason;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    private LeaveStatus status = LeaveStatus.PENDING;

    private String rejectionReason;
    private String reviewedBy;

    @Builder.Default
    private LocalDateTime appliedAt = LocalDateTime.now();
    private LocalDateTime reviewedAt;

    public long getNumberOfDays() {
        if (fromDate != null && toDate != null)
            return ChronoUnit.DAYS.between(fromDate, toDate) + 1;
        return 0;
    }

    public enum LeaveType {
        CASUAL, SICK, EARNED, UNPAID
    }

    public enum LeaveStatus {
        PENDING, APPROVED, REJECTED
    }
}