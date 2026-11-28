package com.example.mentalhealth.repository;

import com.example.mentalhealth.entity.Article;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ArticleRepository extends JpaRepository<Article, Long> {

    // 分页查询已发布的文章，按创建时间倒序
    Page<Article> findByIsPublishedTrueOrderByCreateTimeDesc(Pageable pageable);

    // 按分类查询
    Page<Article> findByCategoryAndIsPublishedTrueOrderByCreateTimeDesc(String category, Pageable pageable);

    // 搜索（标题或摘要包含关键词）
    @Query("SELECT a FROM Article a WHERE a.isPublished = true AND (a.title LIKE %:keyword% OR a.summary LIKE %:keyword% OR a.content LIKE %:keyword%) ORDER BY a.createTime DESC")
    Page<Article> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);

    // 获取所有分类（已发布的）
    @Query("SELECT DISTINCT a.category FROM Article a WHERE a.isPublished = true")
    List<String> findAllCategories();
}