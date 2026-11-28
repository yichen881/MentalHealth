package com.example.mentalhealth.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "assessment_records")
public class AssessmentRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;
    private String type;           // SDS, SAS
    private Integer rawScore;      // 粗分
    private Integer standardScore; // 标准分
    private String resultLevel;    // 正常/轻度/中度/重度
    private String suggestion;     // 建议
    private LocalDateTime createTime;
}