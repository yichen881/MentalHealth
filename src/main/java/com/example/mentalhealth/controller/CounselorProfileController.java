package com.example.mentalhealth.controller;

import com.example.mentalhealth.entity.Appointment;
import com.example.mentalhealth.entity.User;
import com.example.mentalhealth.repository.AppointmentRepository;
import com.example.mentalhealth.service.CounselorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Controller
@RequestMapping("/counselor")
public class CounselorProfileController {

    @Autowired
    private CounselorService counselorService;

    @Autowired
    private AppointmentRepository appointmentRepository;

    // ========== 咨询师首页（工作台） ==========
    @GetMapping("/dashboard")
    public String dashboard(Authentication auth, Model model) {
        User counselor = counselorService.getCurrentCounselor();

        // 统计数据
        long pendingCount = appointmentRepository.findByCounselorIdAndStatus(counselor.getId(), "PENDING").size();
        long todayCount = counselorService.getCounselorAppointments(counselor.getId()).stream()
                .filter(a -> "APPROVED".equals(a.getStatus()))
                .count();

        // 待处理预约列表
        List<Appointment> pendingAppointments = counselorService.getPendingAppointments(counselor.getId());

        model.addAttribute("counselor", counselor);
        model.addAttribute("pendingCount", pendingCount);
        model.addAttribute("todayCount", todayCount);
        model.addAttribute("pendingAppointments", pendingAppointments);
        model.addAttribute("counselorName", counselor.getUsername());

        return "counselor_index";
    }

    // ========== 个人中心 ==========
    @GetMapping("/profile")
    public String showProfile(Model model) {
        User user = counselorService.getCurrentCounselor();
        model.addAttribute("user", user);
        return "counselor_profile";
    }

    @PostMapping("/profile")
    public String updateProfile(@ModelAttribute User updatedUser) {
        counselorService.updateProfile(updatedUser);
        return "redirect:/counselor/profile?updated";
    }

    @PostMapping("/upload-avatar")
    public String uploadAvatar(@RequestParam("avatarFile") MultipartFile file) throws IOException {
        counselorService.uploadAvatar(file);
        return "redirect:/counselor/profile?avatarUploaded";
    }

    @GetMapping("/change-password")
    public String showChangePasswordForm(Model model) {
        model.addAttribute("user", counselorService.getCurrentCounselor());
        return "counselor_change_password";
    }

    @PostMapping("/change-password")
    public String changePassword(@RequestParam String oldPassword,
                                 @RequestParam String newPassword,
                                 @RequestParam String confirmPassword,
                                 Model model) {
        boolean success = counselorService.changePassword(oldPassword, newPassword, confirmPassword);
        if (!success) {
            model.addAttribute("error", true);
            model.addAttribute("errorMsg", "旧密码错误或两次输入的新密码不一致");
            model.addAttribute("user", counselorService.getCurrentCounselor());
            return "counselor_change_password";
        }
        return "redirect:/counselor/profile?passwordChanged";
    }
}