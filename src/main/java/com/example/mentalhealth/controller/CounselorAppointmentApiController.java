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
 * 咨询师预约审核 REST API。
 * GET  /api/counselor/appointments/pending        待审核预约列表
 * POST /api/counselor/appointments/{id}/approve   通过预约
 * POST /api/counselor/appointments/{id}/reject    拒绝预约（需填写理由）
 */
@RestController
@RequestMapping("/api/counselor/appointments")
public class CounselorAppointmentApiController {

    private final AppointmentService appointmentService;
    private final UserRepository userRepository;

    public CounselorAppointmentApiController(AppointmentService appointmentService,
                                             UserRepository userRepository) {
        this.appointmentService = appointmentService;
        this.userRepository = userRepository;
    }

    @GetMapping
    public List<ApiDtos.AppointmentRecordView> all(Authentication authentication) {
        User counselor = currentCounselor(authentication);
        return appointmentService.getCounselorAppointmentViews(counselor.getId());
    }

    @GetMapping("/pending")
    public List<ApiDtos.CounselorAppointmentView> pending(Authentication authentication) {
        User counselor = currentCounselor(authentication);
        return appointmentService.getPendingAppointmentViews(counselor.getId());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> detail(@PathVariable Long id, Authentication authentication) {
        User counselor = currentCounselor(authentication);
        return appointmentService.getCounselorAppointmentView(id, counselor.getId())
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("message", "预约不存在或无权查看")));
    }

    @PostMapping("/{id}/approve")
    public ResponseEntity<Map<String, String>> approve(@PathVariable Long id,
                                                       Authentication authentication) {
        boolean success = appointmentService.approveAppointment(id, currentCounselor(authentication).getId());
        if (!success) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("message", "操作失败，预约不存在、不属于当前咨询师或状态已变更"));
        }
        return ResponseEntity.ok(Map.of("message", "预约已通过"));
    }

    @PostMapping("/{id}/reject")
    public ResponseEntity<Map<String, String>> reject(@PathVariable Long id,
                                                      @RequestBody ApiDtos.RejectRequest request,
                                                      Authentication authentication) {
        String reason = request.reason() == null ? "" : request.reason().trim();
        if (reason.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("message", "请填写拒绝理由"));
        }

        boolean success = appointmentService.rejectAppointment(id, currentCounselor(authentication).getId(), reason);
        if (!success) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("message", "操作失败，预约不存在、不属于当前咨询师或状态已变更"));
        }
        return ResponseEntity.ok(Map.of("message", "预约已拒绝"));
    }

    @PostMapping("/{id}/checkin")
    public ResponseEntity<Map<String, String>> checkin(@PathVariable Long id,
                                                       Authentication authentication) {
        boolean success = appointmentService.markCheckin(id, currentCounselor(authentication).getId());
        if (!success) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("message", "签到失败：仅可对当天已通过的预约签到"));
        }
        return ResponseEntity.ok(Map.of("message", "签到成功"));
    }

    @PostMapping("/{id}/no-show")
    public ResponseEntity<Map<String, String>> noShow(@PathVariable Long id,
                                                      Authentication authentication) {
        boolean success = appointmentService.markNotCheckin(id, currentCounselor(authentication).getId());
        if (!success) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("message", "标记失败：仅可对当天已通过的预约标记未到"));
        }
        return ResponseEntity.ok(Map.of("message", "已标记为未到"));
    }

    private User currentCounselor(Authentication authentication) {
        return userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new IllegalStateException("当前用户不存在"));
    }
}
