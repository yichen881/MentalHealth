package com.example.mentalhealth.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = 190)
    private String username;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private String role;          // ROLE_STUDENT, ROLE_COUNSELOR, ROLE_ADMIN

    // 个人信息字段（咨询师用）
    private String title;         // 职称
    private String expertise;     // 擅长领域
    private String bio;           // 简介
    private String avatar;        // 头像路径

    // 联系方式
    private String phone;
    private String email;
    // ========== 学生字段 ==========
    private String gender;          // 性别
    private Integer age;            // 年龄 ⬅️ 新增
    private String major;           // 专业
    @Column(name = "student_class") // 避免关键字冲突
    private String studentClass;    // 班级
    @Column(name = "student_id")
    private String studentId;           // 学号
    private String grade;               // 年级
    private String dormitory;           // 宿舍
    @Column(name = "emergency_contact")
    private String emergencyContact;    // 紧急联系人
    @Column(name = "emergency_phone")
    private String emergencyPhone;      // 紧急联系电话
    private LocalDateTime createTime;
}