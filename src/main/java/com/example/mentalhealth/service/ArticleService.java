package com.example.mentalhealth.service;

import com.example.mentalhealth.entity.Article;
import com.example.mentalhealth.entity.Favorite;
import com.example.mentalhealth.entity.Like;
import com.example.mentalhealth.repository.ArticleRepository;
import com.example.mentalhealth.repository.FavoriteRepository;
import com.example.mentalhealth.repository.LikeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class ArticleService {

    @Autowired
    private ArticleRepository articleRepository;
    @Autowired
    private FavoriteRepository favoriteRepository;

    @Autowired
    private LikeRepository likeRepository;

    // 分页查询已发布的文章
    public Page<Article> findPublishedArticles(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return articleRepository.findByIsPublishedTrueOrderByCreateTimeDesc(pageable);
    }

    // 按分类查询
    public Page<Article> findArticlesByCategory(String category, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return articleRepository.findByCategoryAndIsPublishedTrueOrderByCreateTimeDesc(category, pageable);
    }

    // 搜索文章
    public Page<Article> searchArticles(String keyword, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return articleRepository.searchByKeyword(keyword, pageable);
    }

    // 获取所有分类
    public List<String> findAllCategories() {
        return articleRepository.findAllCategories();
    }

    // 获取文章详情（并增加浏览量）
    @Transactional
    public Optional<Article> getArticleDetail(Long id) {
        Optional<Article> articleOpt = articleRepository.findById(id);
        if (articleOpt.isPresent() && articleOpt.get().getIsPublished()) {
            Article article = articleOpt.get();
            article.setViewCount(article.getViewCount() + 1);
            articleRepository.save(article);
            return Optional.of(article);
        }
        return Optional.empty();
    }

    // ========== 管理员方法 ==========
    public List<Article> findAllArticles() {
        return articleRepository.findAll();
    }

    public Optional<Article> findArticleById(Long id) {
        return articleRepository.findById(id);
    }

    public void saveArticle(Article article) {
        if (article.getId() == null) {
            article.setCreateTime(LocalDateTime.now());
            article.setViewCount(0);
        }
        article.setUpdateTime(LocalDateTime.now());
        articleRepository.save(article);
    }

    public void deleteArticle(Long id) {
        articleRepository.deleteById(id);
    }
    // ========== 收藏功能 ==========

    // 添加收藏
    public boolean addFavorite(Long userId, Long articleId) {
        if (favoriteRepository.existsByUserIdAndArticleId(userId, articleId)) {
            return false; // 已经收藏过了
        }
        Favorite favorite = new Favorite();
        favorite.setUserId(userId);
        favorite.setArticleId(articleId);
        favorite.setCreateTime(LocalDateTime.now());
        favoriteRepository.save(favorite);
        return true;
    }

    // 取消收藏
    public boolean removeFavorite(Long userId, Long articleId) {
        if (!favoriteRepository.existsByUserIdAndArticleId(userId, articleId)) {
            return false;
        }
        favoriteRepository.deleteByUserIdAndArticleId(userId, articleId);
        return true;
    }

    // 检查是否已收藏
    public boolean isFavorited(Long userId, Long articleId) {
        return favoriteRepository.existsByUserIdAndArticleId(userId, articleId);
    }

    // 获取用户收藏的文章ID列表
    public List<Long> getUserFavoriteArticleIds(Long userId) {
        return favoriteRepository.findByUserId(userId)
                .stream()
                .map(Favorite::getArticleId)
                .collect(Collectors.toList());
    }

    // ========== 点赞功能 ==========

    // 添加点赞
    public boolean addLike(Long userId, Long articleId) {
        if (likeRepository.existsByUserIdAndArticleId(userId, articleId)) {
            return false; // 已经点过赞了
        }
        Like like = new Like();
        like.setUserId(userId);
        like.setArticleId(articleId);
        like.setCreateTime(LocalDateTime.now());
        likeRepository.save(like);
        return true;
    }

    // 取消点赞
    public boolean removeLike(Long userId, Long articleId) {
        if (!likeRepository.existsByUserIdAndArticleId(userId, articleId)) {
            return false;
        }
        likeRepository.deleteByUserIdAndArticleId(userId, articleId);
        return true;
    }

    // 检查是否已点赞
    public boolean isLiked(Long userId, Long articleId) {
        return likeRepository.existsByUserIdAndArticleId(userId, articleId);
    }

    // 获取文章点赞数
    public int getLikeCount(Long articleId) {
        return likeRepository.countByArticleId(articleId);
    }
    /**
     * 根据ID列表批量查询文章
     */
    public List<Article> getArticlesByIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return new ArrayList<>();
        }
        return articleRepository.findAllById(ids);
    }
}
