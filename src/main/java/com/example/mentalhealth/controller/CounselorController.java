package com.example.mentalhealth.controller;

import com.example.mentalhealth.entity.User;
import com.example.mentalhealth.repository.UserRepository;
import com.example.mentalhealth.service.AppointmentService;
import com.example.mentalhealth.service.ScheduleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class CounselorController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ScheduleService scheduleService;

    @Autowired
    private AppointmentService appointmentService;

    /**
     * 咨询师列表页
     */
    @GetMapping("/counselors")
    public String listCounselors(Model model) {
        List<User> counselors = userRepository.findByRole("ROLE_COUNSELOR");
        model.addAttribute("counselors", counselors);
        return "counselor_list";
    }

    /**
     * 预约页面
     */
    @GetMapping("/counselor/{id}/schedules")
    public String counselorSchedules(@PathVariable Long id, Model model) {
        User counselor = userRepository.findById(id).orElse(null);
        if (counselor == null) {
            return "redirect:/counselors";
        }

        model.addAttribute("counselor", counselor);
        model.addAttribute("scheduleMap", scheduleService.getScheduleMap(id));
        model.addAttribute("dates", scheduleService.getNext14Days());
        return "counselor_schedule";
    }

    /**
     * 提交预约
     */
    @PostMapping("/appointment/create")
    public String createAppointment(@RequestParam Long scheduleId,
                                    @RequestParam String reason,
                                    Authentication auth,
                                    RedirectAttributes redirectAttributes) {
        String username = auth.getName();
        User student = userRepository.findByUsername(username).orElse(null);

        if (student == null) {
            return "redirect:/login";
        }

        boolean success = appointmentService.createAppointment(student.getId(), scheduleId, reason);
        if (success) {
            redirectAttributes.addFlashAttribute("successMsg", "预约成功！请等待咨询师审核");
        } else {
            redirectAttributes.addFlashAttribute("errorMsg", "预约失败，该时段可能已被预约");
        }
        return "redirect:/student/appointments";
    }

    /**
     * 我的预约页面
     */
    @GetMapping("/student/appointments")
    public String studentAppointments(Authentication auth, Model model) {
        String username = auth.getName();
        User student = userRepository.findByUsername(username).orElse(null);

        if (student != null) {
            model.addAttribute("appointments", appointmentService.getStudentAppointments(student.getId()));
        }
        return "student_appointments";
    }
    /**
     * 学生取消预约
     */
    @PostMapping("/appointment/cancel/{id}")
    public String cancelAppointment(@PathVariable Long id,
                                    Authentication auth,
                                    RedirectAttributes redirectAttributes) {
        String username = auth.getName();
        User student = userRepository.findByUsername(username).orElse(null);

        if (student == null) {
            return "redirect:/login";
        }

        boolean success = appointmentService.cancelAppointment(id, student.getId());
        if (success) {
            redirectAttributes.addFlashAttribute("successMsg", "预约已取消");
        } else {
            redirectAttributes.addFlashAttribute("errorMsg", "取消失败，只有待审核的预约才能取消");
        }
        return "redirect:/student/appointments";
    }
}