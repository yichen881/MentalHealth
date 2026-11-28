package com.example.mentalhealth.controller;

import com.example.mentalhealth.entity.Article;
import com.example.mentalhealth.entity.User;
import com.example.mentalhealth.repository.UserRepository;
import com.example.mentalhealth.service.ArticleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/articles")
public class ArticleController {

    @Autowired
    private ArticleService articleService;

    @Autowired
    private UserRepository userRepository;

    // 文章列表页
    @GetMapping
    public String listArticles(@RequestParam(defaultValue = "0") int page,
                               @RequestParam(required = false) String category,
                               @RequestParam(required = false) String keyword,
                               Model model) {
        int pageSize = 9;
        var articlePage = articleService.findPublishedArticles(page, pageSize);
        var categories = articleService.findAllCategories();

        if (keyword != null && !keyword.isEmpty()) {
            articlePage = articleService.searchArticles(keyword, page, pageSize);
            model.addAttribute("keyword", keyword);
        } else if (category != null && !category.isEmpty()) {
            articlePage = articleService.findArticlesByCategory(category, page, pageSize);
            model.addAttribute("currentCategory", category);
        }

        model.addAttribute("articles", articlePage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", articlePage.getTotalPages());
        model.addAttribute("categories", categories);

        return "article_list";
    }

    // 文章详情页
    @GetMapping("/{id}")
    public String articleDetail(@PathVariable Long id, Model model, Authentication authentication) {
        var articleOpt = articleService.getArticleDetail(id);
        if (articleOpt.isEmpty()) {
            return "redirect:/articles";
        }

        Article article = articleOpt.get();
        model.addAttribute("article", article);

        // 如果用户已登录，获取收藏和点赞状态
        if (authentication != null && authentication.isAuthenticated()) {
            String username = authentication.getName();
            User user = userRepository.findByUsername(username).orElse(null);
            if (user != null) {
                model.addAttribute("isFavorited", articleService.isFavorited(user.getId(), id));
                model.addAttribute("isLiked", articleService.isLiked(user.getId(), id));
            }
        }

        // 获取点赞数
        model.addAttribute("likeCount", articleService.getLikeCount(id));

        return "article_detail";
    }

    // 收藏/取消收藏
    @PostMapping("/favorite/{id}")
    @ResponseBody
    public Map<String, Object> toggleFavorite(@PathVariable Long id, Authentication authentication) {
        Map<String, Object> result = new HashMap<>();

        if (authentication == null || !authentication.isAuthenticated()) {
            result.put("success", false);
            result.put("message", "请先登录");
            return result;
        }

        String username = authentication.getName();
        User user = userRepository.findByUsername(username).orElse(null);
        if (user == null) {
            result.put("success", false);
            result.put("message", "用户不存在");
            return result;
        }

        boolean isFavorited = articleService.isFavorited(user.getId(), id);
        if (isFavorited) {
            articleService.removeFavorite(user.getId(), id);
            result.put("success", true);
            result.put("action", "unfavorited");
            result.put("message", "已取消收藏");
        } else {
            articleService.addFavorite(user.getId(), id);
            result.put("success", true);
            result.put("action", "favorited");
            result.put("message", "收藏成功");
        }
        return result;
    }

    // 点赞/取消点赞
    @PostMapping("/like/{id}")
    @ResponseBody
    public Map<String, Object> toggleLike(@PathVariable Long id, Authentication authentication) {
        Map<String, Object> result = new HashMap<>();

        if (authentication == null || !authentication.isAuthenticated()) {
            result.put("success", false);
            result.put("message", "请先登录");
            return result;
        }

        String username = authentication.getName();
        User user = userRepository.findByUsername(username).orElse(null);
        if (user == null) {
            result.put("success", false);
            result.put("message", "用户不存在");
            return result;
        }

        boolean isLiked = articleService.isLiked(user.getId(), id);
        if (isLiked) {
            articleService.removeLike(user.getId(), id);
            result.put("success", true);
            result.put("action", "unliked");
            result.put("message", "已取消点赞");
        } else {
            articleService.addLike(user.getId(), id);
            result.put("success", true);
            result.put("action", "liked");
            result.put("message", "点赞成功");
        }

        // 返回最新点赞数
        result.put("likeCount", articleService.getLikeCount(id));
        return result;
    }

    // 我的收藏页面
    @GetMapping("/my-favorites")
    public String myFavorites(Authentication authentication, Model model) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }

        String username = authentication.getName();
        User user = userRepository.findByUsername(username).orElse(null);
        if (user == null) {
            return "redirect:/login";
        }

        List<Long> favoriteArticleIds = articleService.getUserFavoriteArticleIds(user.getId());
        List<Article> favoriteArticles = articleService.getArticlesByIds(favoriteArticleIds);

        model.addAttribute("user", user);  // 添加用户信息供侧边栏使用
        model.addAttribute("articles", favoriteArticles);
        return "my_favorites";
    }
    // 在收藏页面取消收藏
    @PostMapping("/unfavorite/{id}")
    public String unfavoriteFromPage(@PathVariable Long id, Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }

        String username = authentication.getName();
        User user = userRepository.findByUsername(username).orElse(null);
        if (user != null) {
            articleService.removeFavorite(user.getId(), id);
        }
        return "redirect:/articles/my-favorites?unfavorited";
    }
}