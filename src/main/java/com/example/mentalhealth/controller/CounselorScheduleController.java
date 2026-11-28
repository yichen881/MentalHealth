package com.example.mentalhealth.controller;

import com.example.mentalhealth.entity.Schedule;
import com.example.mentalhealth.entity.User;
import com.example.mentalhealth.repository.UserRepository;
import com.example.mentalhealth.service.ScheduleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/counselor")
public class CounselorScheduleController {

    @Autowired
    private ScheduleService scheduleService;

    @Autowired
    private UserRepository userRepository;

    /**
     * 档期管理页面
     */
    @GetMapping("/schedules")
    public String manageSchedules(Authentication auth, Model model) {
        User counselor = userRepository.findByUsername(auth.getName()).orElse(null);
        if (counselor == null) {
            return "redirect:/login";
        }


        var scheduleMap = scheduleService.getScheduleMap(counselor.getId());
        var timeSlots = scheduleService.getAllTimeSlots();
        var dates = scheduleService.getNext14Days();
//
//        // 调试输出
//        System.out.println("========== 档期管理调试 ==========");
//        System.out.println("scheduleMap: " + (scheduleMap != null ? scheduleMap.size() : "null"));
//        System.out.println("timeSlots: " + (timeSlots != null ? timeSlots.size() : "null"));
//        System.out.println("dates: " + (dates != null ? dates.size() : "null"));

        model.addAttribute("scheduleMap", scheduleMap);
        model.addAttribute("timeSlots", timeSlots);
        model.addAttribute("dates", dates);
        return "counselor_schedule_manage";
    }

    /**
     * 添加档期
     */
    @PostMapping("/schedules/add")
    @ResponseBody
    public Map<String, Object> addSchedule(@RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date,
                                           @RequestParam String timeSlot,
                                           Authentication auth) {
        Map<String, Object> result = new HashMap<>();
        User counselor = userRepository.findByUsername(auth.getName()).orElse(null);
        if (counselor == null) {
            result.put("success", false);
            result.put("message", "请先登录");
            return result;
        }

        boolean success = scheduleService.addSchedule(counselor.getId(), date, timeSlot);
        result.put("success", success);

        if (success) {
            // ✅ 查询刚添加的档期ID
            Schedule schedule = scheduleService.findSchedule(counselor.getId(), date, timeSlot);
            result.put("scheduleId", schedule != null ? schedule.getId() : null);
            result.put("message", "添加成功");
        } else {
            result.put("message", "添加失败，该时段已存在或日期已过期");
        }
        return result;
    }

    /**
     * 删除档期
     */
    @PostMapping("/schedules/delete/{id}")
    @ResponseBody
    public Map<String, Object> deleteSchedule(@PathVariable Long id, Authentication auth) {
        Map<String, Object> result = new HashMap<>();
        User counselor = userRepository.findByUsername(auth.getName()).orElse(null);
        if (counselor == null) {
            result.put("success", false);
            result.put("message", "请先登录");
            return result;
        }

        boolean success = scheduleService.deleteSchedule(id, counselor.getId());
        result.put("success", success);
        result.put("message", success ? "删除成功" : "删除失败，该档期可能已被预约或已过期");
        return result;
    }
}