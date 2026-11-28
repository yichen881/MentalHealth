package com.example.mentalhealth.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "appointments")
public class Appointment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long studentId;         // 学生ID

    @Column(nullable = false)
    private Long counselorId;       // 咨询师ID

    @Column(nullable = false)
    private Long scheduleId;        // 档期ID

    @Column(columnDefinition = "TEXT")
    private String reason;          // 咨询事由

    private String status;    // PENDING, APPROVED, REJECTED, CANCELLED, COMPLETED，TIMEOUT
    private String checkinStatus;   // 签到状态：CHECKED_IN, NOT_CHECKED
    private String rejectReason;    // 拒绝理由

    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}