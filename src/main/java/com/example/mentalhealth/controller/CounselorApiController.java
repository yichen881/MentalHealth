package com.example.mentalhealth.controller;

import com.example.mentalhealth.dto.ApiDtos;
import com.example.mentalhealth.repository.UserRepository;
import com.example.mentalhealth.service.ScheduleService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 咨询师与档期 REST API（供预约页使用）。
 * GET /api/counselors               咨询师列表
 * GET /api/counselors/{id}/schedules 咨询师可预约档期
 */
@RestController
@RequestMapping("/api/counselors")
public class CounselorApiController {

    private final UserRepository userRepository;
    private final ScheduleService scheduleService;

    public CounselorApiController(UserRepository userRepository, ScheduleService scheduleService) {
        this.userRepository = userRepository;
        this.scheduleService = scheduleService;
    }

    @GetMapping
    public List<ApiDtos.CounselorView> list() {
        return userRepository.findByRole("ROLE_COUNSELOR").stream()
                .map(u -> new ApiDtos.CounselorView(
                        u.getId(), u.getUsername(), u.getTitle(),
                        u.getExpertise(), u.getBio(), u.getAvatar()))
                .toList();
    }

    @GetMapping("/{id}/schedules")
    public List<ApiDtos.ScheduleView> schedules(@PathVariable Long id) {
        return scheduleService.getAvailableScheduleViews(id);
    }
}
