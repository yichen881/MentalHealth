package com.example.mentalhealth.controller;

import com.example.mentalhealth.entity.User;
import com.example.mentalhealth.repository.UserRepository;
import com.example.mentalhealth.service.AppointmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/counselor")
public class CounselorAppointmentController {

    @Autowired
    private AppointmentService appointmentService;

    @Autowired
    private UserRepository userRepository;

    /**
     * 默认跳转到待处理预约页面
     */
    @GetMapping("/appointments")
    public String appointmentsRedirect() {
        return "redirect:/counselor/appointments/pending";
    }

    /**
     * 待处理预约页面
     */
    @GetMapping("/appointments/pending")
    public String pendingAppointments(Authentication auth, Model model) {
        User counselor = userRepository.findByUsername(auth.getName()).orElse(null);
        if (counselor == null) {
            return "redirect:/login";
        }

        model.addAttribute("appointments", appointmentService.getPendingAppointmentsWithInfo(counselor.getId()));
        return "counselor_appointments";
    }

    /**
     * 历史预约页面
     */
    @GetMapping("/appointments/history")
    public String historyAppointments(Authentication auth, Model model) {
        User counselor = userRepository.findByUsername(auth.getName()).orElse(null);
        if (counselor == null) {
            return "redirect:/login";
        }

        model.addAttribute("appointments", appointmentService.getHistoryAppointmentsWithInfo(counselor.getId()));
        return "counselor_appointments_history";
    }

    /**
     * 通过预约
     */
    @PostMapping("/appointment/approve/{id}")
    public String approveAppointment(@PathVariable Long id, Authentication auth, RedirectAttributes redirectAttributes) {
        User counselor = userRepository.findByUsername(auth.getName()).orElse(null);
        if (counselor == null) {
            return "redirect:/login";
        }

        boolean success = appointmentService.approveAppointment(id, counselor.getId());
        if (success) {
            redirectAttributes.addFlashAttribute("successMsg", "预约已通过");
        } else {
            redirectAttributes.addFlashAttribute("errorMsg", "操作失败");
        }
        return "redirect:/counselor/appointments/pending";
    }

    /**
     * 拒绝预约页面
     */
    @GetMapping("/appointment/reject/{id}")
    public String rejectAppointmentForm(@PathVariable Long id, Model model, Authentication auth) {
        User counselor = userRepository.findByUsername(auth.getName()).orElse(null);
        if (counselor == null) {
            return "redirect:/login";
        }
        model.addAttribute("appointmentId", id);
        return "counselor_appointment_reject";
    }

    /**
     * 拒绝预约提交
     */
    @PostMapping("/appointment/reject/{id}")
    public String rejectAppointment(@PathVariable Long id,
                                    @RequestParam String rejectReason,
                                    Authentication auth,
                                    RedirectAttributes redirectAttributes) {
        User counselor = userRepository.findByUsername(auth.getName()).orElse(null);
        if (counselor == null) {
            return "redirect:/login";
        }

        boolean success = appointmentService.rejectAppointment(id, counselor.getId(), rejectReason);
        if (success) {
            redirectAttributes.addFlashAttribute("successMsg", "预约已拒绝");
        } else {
            redirectAttributes.addFlashAttribute("errorMsg", "操作失败");
        }
        return "redirect:/counselor/appointments/pending";
    }
    /**
     * 标记签到
     */
    @PostMapping("/appointment/checkin/{id}")
    public String checkinAppointment(@PathVariable Long id, Authentication auth, RedirectAttributes redirectAttributes) {
        User counselor = userRepository.findByUsername(auth.getName()).orElse(null);
        if (counselor == null) {
            return "redirect:/login";
        }

        boolean success = appointmentService.markCheckin(id, counselor.getId());
        if (success) {
            redirectAttributes.addFlashAttribute("successMsg", "已标记签到");
        } else {
            redirectAttributes.addFlashAttribute("errorMsg", "签到失败，只能在预约当天操作");
        }
        return "redirect:/counselor/appointments/history";
    }

    /**
     * 标记未签到
     */
    @PostMapping("/appointment/not-checkin/{id}")
    public String notCheckinAppointment(@PathVariable Long id, Authentication auth, RedirectAttributes redirectAttributes) {
        User counselor = userRepository.findByUsername(auth.getName()).orElse(null);
        if (counselor == null) {
            return "redirect:/login";
        }

        boolean success = appointmentService.markNotCheckin(id, counselor.getId());
        if (success) {
            redirectAttributes.addFlashAttribute("successMsg", "已标记未签到");
        } else {
            redirectAttributes.addFlashAttribute("errorMsg", "操作失败，只能在预约当天操作");
        }
        return "redirect:/counselor/appointments/history";
    }
}