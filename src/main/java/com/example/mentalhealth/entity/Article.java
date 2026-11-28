package com.example.mentalhealth.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "articles")
public class Article {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;           // 标题

    @Column(nullable = false)
    private String category;        // 分类：心理调节、压力缓解、人际关系等

    @Column(columnDefinition = "TEXT", nullable = false)
    private String content;         // 正文内容

    private String summary;         // 摘要（列表页显示）

    private String coverImage;      // 封面图路径

    private String author;          // 作者

    @Column(nullable = false)
    private Integer viewCount = 0;  // 浏览量

    // 去掉微秒精度
    @Column(columnDefinition = "DATETIME")
    private LocalDateTime createTime; //创建时间

    @Column(columnDefinition = "DATETIME") //修改时间
    private LocalDateTime updateTime;

    private Boolean isPublished = true; // 是否发布
}