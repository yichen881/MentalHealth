package com.example.mentalhealth.service;

import com.example.mentalhealth.entity.Article;
import com.example.mentalhealth.entity.User;
import com.example.mentalhealth.repository.ArticleRepository;
import com.example.mentalhealth.repository.AdminRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class AdminService {

    @Autowired
    private AdminRepository adminRepository;

    @Autowired
    private ArticleRepository articleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // ========== 统计数据 ==========
    public Map<String, Long> getStatistics() {
        long userCount = adminRepository.count();
        long studentCount = adminRepository.findByRole("ROLE_STUDENT").size();
        long counselorCount = adminRepository.findByRole("ROLE_COUNSELOR").size();
        long adminCount = adminRepository.findByRole("ROLE_ADMIN").size();
        long articleCount = articleRepository.count();

        return Map.of(
                "userCount", userCount,
                "studentCount", studentCount,
                "counselorCount", counselorCount,
                "adminCount", adminCount,
                "articleCount", articleCount
        );
    }

    // ========== 用户管理 ==========
    public List<User> findAllUsers() {
        return adminRepository.findAll();
    }

    public User findUserById(Long id) {
        return adminRepository.findById(id).orElse(null);
    }

    public void updateUser(User user) {
        User existingUser = findUserById(user.getId());
        if (existingUser != null) {
            existingUser.setRole(user.getRole());
            existingUser.setPhone(user.getPhone());
            existingUser.setEmail(user.getEmail());
            adminRepository.save(existingUser);
        }
    }

    public void resetPassword(Long userId) {
        User user = findUserById(userId);
        if (user != null) {
            user.setPassword(passwordEncoder.encode("123456"));
            adminRepository.save(user);
        }
    }

    public void deleteUser(Long userId) {
        adminRepository.deleteById(userId);
    }

    public void createCounselor(User counselor) {
        counselor.setPassword(passwordEncoder.encode("123456"));
        counselor.setRole("ROLE_COUNSELOR");
        adminRepository.save(counselor);
    }

    // ========== 文章管理 ==========
    public List<Article> findAllArticles() {
        return articleRepository.findAll();
    }

    public Article findArticleById(Long id) {
        return articleRepository.findById(id).orElse(null);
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

    public void togglePublish(Long id) {
        Article article = findArticleById(id);
        if (article != null) {
            article.setIsPublished(!article.getIsPublished());
            articleRepository.save(article);
        }
    }
}