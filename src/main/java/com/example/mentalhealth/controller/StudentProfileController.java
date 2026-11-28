package com.example.mentalhealth.controller;

import com.example.mentalhealth.entity.User;
import com.example.mentalhealth.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Controller
@RequestMapping("/student")
public class StudentProfileController {

    @Autowired
    private StudentService studentService;
    // 显示学生个人中心
    @GetMapping("/profile")
    public String showProfile(Model model) {
        model.addAttribute("user", studentService.getCurrentStudent());
        return "student_profile";
    }
    // 更新个人信息
    @PostMapping("/profile")
    public String updateProfile(@ModelAttribute User updatedUser) {
        studentService.updateProfile(updatedUser);
        return "redirect:/student/profile?updated";
    }
    // 上传头像
    @PostMapping("/upload-avatar")
    public String uploadAvatar(@RequestParam("avatarFile") MultipartFile file) throws IOException {
        studentService.uploadAvatar(file);
        return "redirect:/student/profile?avatarUploaded";
    }
    // 修改密码页面
    @GetMapping("/change-password")
    public String showChangePasswordForm(Model model) {
        model.addAttribute("user", studentService.getCurrentStudent());
        return "change-password";
    }
    // 处理修改密码
    @PostMapping("/change-password")
    public String changePassword(@RequestParam String oldPassword,
                                 @RequestParam String newPassword,
                                 @RequestParam String confirmPassword,
                                 Model model) {
        boolean success = studentService.changePassword(oldPassword, newPassword, confirmPassword);
        if (!success) {
            model.addAttribute("error", true);
            model.addAttribute("errorMsg", "旧密码错误或两次输入的新密码不一致");
            model.addAttribute("user", studentService.getCurrentStudent());
            return "change-password";
        }
        return "redirect:/student/profile?passwordChanged";
    }
}