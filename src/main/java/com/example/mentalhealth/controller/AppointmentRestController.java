package com.example.mentalhealth.controller;

import com.example.mentalhealth.dto.ApiDtos;
import com.example.mentalhealth.entity.User;
import com.example.mentalhealth.repository.UserRepository;
import com.example.mentalhealth.service.AppointmentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 咨询预约 REST API（学生视角）。
 * GET  /api/appointments  我的预约列表
 * POST /api/appointments  提交预约
 */
@RestController
@RequestMapping("/api/appointments")
public class AppointmentRestController {

    private final AppointmentService appointmentService;
    private final UserRepository userRepository;

    public AppointmentRestController(AppointmentService appointmentService,
                                     UserRepository userRepository) {
        this.appointmentService = appointmentService;
        this.userRepository = userRepository;
    }

    @GetMapping
    public List<ApiDtos.AppointmentView> list(Authentication authentication) {
        User student = currentStudent(authentication);
        return appointmentService.getStudentAppointmentViews(student.getId());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> detail(@PathVariable Long id, Authentication authentication) {
        User student = currentStudent(authentication);
        return appointmentService.getStudentAppointmentView(id, student.getId())
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("message", "预约不存在或无权查看")));
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<Map<String, String>> cancel(@PathVariable Long id,
                                                      Authentication authentication) {
        User student = currentStudent(authentication);
        boolean success = appointmentService.cancelAppointment(id, student.getId());
        if (!success) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("message", "取消失败，只有待审核的预约才能取消"));
        }
        return ResponseEntity.ok(Map.of("message", "预约已取消"));
    }

    @PostMapping
    public ResponseEntity<Map<String, String>> create(
            @RequestBody ApiDtos.CreateAppointmentRequest request,
            Authentication authentication) {
        if (request.scheduleId() == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "请选择预约时段"));
        }

        User student = currentStudent(authentication);
        boolean success = appointmentService.createAppointment(
                student.getId(), request.scheduleId(), request.reason());

        if (!success) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("message", "该时段已被预约或已过期，请刷新后重试"));
        }
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("message", "预约成功，请等待咨询师审核"));
    }

    private User currentStudent(Authentication authentication) {
        return userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new IllegalStateException("当前用户不存在"));
    }
}
