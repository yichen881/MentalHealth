package com.example.mentalhealth.controller;

import com.example.mentalhealth.dto.ApiDtos;
import com.example.mentalhealth.entity.User;
import com.example.mentalhealth.repository.UserRepository;
import com.example.mentalhealth.service.ScheduleService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;

/**
 * 咨询师档期管理 REST API。
 * GET    /api/counselor/schedules        我的档期列表
 * GET    /api/counselor/schedules/slots  可选时段
 * POST   /api/counselor/schedules        新增档期
 * DELETE /api/counselor/schedules/{id}   删除空闲档期
 */
@RestController
@RequestMapping("/api/counselor/schedules")
public class CounselorScheduleApiController {

    private final ScheduleService scheduleService;
    private final UserRepository userRepository;

    public CounselorScheduleApiController(ScheduleService scheduleService, UserRepository userRepository) {
        this.scheduleService = scheduleService;
        this.userRepository = userRepository;
    }

    @GetMapping
    public List<ApiDtos.ScheduleView> list(Authentication authentication) {
        return scheduleService.getCounselorScheduleViews(currentCounselor(authentication).getId());
    }

    @GetMapping("/slots")
    public List<String> slots() {
        return scheduleService.getAllTimeSlots();
    }

    @PostMapping
    public ResponseEntity<Map<String, String>> create(@RequestBody ApiDtos.CreateScheduleRequest request,
                                                      Authentication authentication) {
        LocalDate date;
        try {
            date = LocalDate.parse(request.date() == null ? "" : request.date().trim());
        } catch (DateTimeParseException e) {
            return ResponseEntity.badRequest().body(Map.of("message", "日期格式不正确"));
        }
        String timeSlot = request.timeSlot() == null ? "" : request.timeSlot().trim();
        if (!scheduleService.getAllTimeSlots().contains(timeSlot)) {
            return ResponseEntity.badRequest().body(Map.of("message", "请选择有效时段"));
        }

        boolean success = scheduleService.addSchedule(currentCounselor(authentication).getId(), date, timeSlot);
        if (!success) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("message", "新增失败：日期已过期或该时段已存在"));
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("message", "档期已添加"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> delete(@PathVariable Long id, Authentication authentication) {
        boolean success = scheduleService.deleteSchedule(id, currentCounselor(authentication).getId());
        if (!success) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("message", "删除失败：仅可删除未过期且空闲的档期"));
        }
        return ResponseEntity.ok(Map.of("message", "档期已删除"));
    }

    private User currentCounselor(Authentication authentication) {
        return userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new IllegalStateException("当前用户不存在"));
    }
}
