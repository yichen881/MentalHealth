package com.example.mentalhealth.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Data
@Entity
@Table(name = "schedules")
public class Schedule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long counselorId;      // 咨询师ID

    @Column(nullable = false)
    private LocalDate date;         // 日期

    @Column(nullable = false)
    private String timeSlot;        // 时间段（如 "09:00-10:00"）

    private String status; // FREE（空闲）, BOOKED（已预约）, COMPLETED（完成）, EXPIRED（过期）

    private LocalDateTime createTime;

}