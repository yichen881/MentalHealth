package com.example.mentalhealth.controller;

import com.example.mentalhealth.entity.Article;
import com.example.mentalhealth.entity.User;
import com.example.mentalhealth.service.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private AdminService adminService;

    // ========== 仪表盘 ==========
    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("stats", adminService.getStatistics());
        return "admin/admin_dashboard";
    }

    // ========== 用户管理 ==========
    @GetMapping("/users")
    public String listUsers(Model model) {
        model.addAttribute("users", adminService.findAllUsers());
        return "admin/admin_users";
    }

    @GetMapping("/users/edit/{id}")
    public String editUser(@PathVariable Long id, Model model) {
        User user = adminService.findUserById(id);
        model.addAttribute("user", user);
        return "admin/admin_user_form";
    }

    @PostMapping("/users/save")
    public String saveUser(@ModelAttribute User user) {
        adminService.updateUser(user);
        return "redirect:/admin/users";
    }

    @GetMapping("/users/reset-password/{id}")
    public String resetPassword(@PathVariable Long id) {
        adminService.resetPassword(id);
        return "redirect:/admin/users";
    }

    @GetMapping("/users/delete/{id}")
    public String deleteUser(@PathVariable Long id) {
        adminService.deleteUser(id);
        return "redirect:/admin/users";
    }

    @GetMapping("/users/create-counselor")
    public String createCounselorForm(Model model) {
        model.addAttribute("user", new User());
        return "admin/admin_create_counselor";
    }

    @PostMapping("/users/create-counselor")
    public String createCounselor(@ModelAttribute User user) {
        adminService.createCounselor(user);
        return "redirect:/admin/users";
    }

    // ========== 文章管理 ==========
    @GetMapping("/articles")
    public String listArticles(Model model) {
        model.addAttribute("articles", adminService.findAllArticles());
        return "admin/admin_article_list";
    }

    @GetMapping("/articles/form")
    public String articleForm(@RequestParam(required = false) Long id, Model model) {
        Article article = (id != null) ? adminService.findArticleById(id) : new Article();
        model.addAttribute("article", article);
        return "admin/admin_article_form";
    }

    @PostMapping("/articles/save")
    public String saveArticle(@ModelAttribute Article article, RedirectAttributes redirectAttributes) {
        adminService.saveArticle(article);
        redirectAttributes.addFlashAttribute("success", true);
        redirectAttributes.addFlashAttribute("message", "文章保存成功！");
        return "redirect:/admin/articles";
    }

    @GetMapping("/articles/delete/{id}")
    public String deleteArticle(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        adminService.deleteArticle(id);
        redirectAttributes.addFlashAttribute("success", true);
        redirectAttributes.addFlashAttribute("message", "文章删除成功！");
        return "redirect:/admin/articles";
    }

    @GetMapping("/articles/toggle/{id}")
    public String togglePublish(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        adminService.togglePublish(id);
        redirectAttributes.addFlashAttribute("success", true);
        redirectAttributes.addFlashAttribute("message", "文章状态已更新！");
        return "redirect:/admin/articles";
    }
}