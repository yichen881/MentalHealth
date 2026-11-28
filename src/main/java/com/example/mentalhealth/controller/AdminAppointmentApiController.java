package com.example.mentalhealth.controller;

import com.example.mentalhealth.dto.ApiDtos;
import com.example.mentalhealth.service.AppointmentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 管理员全站预约列表 REST API。
 * GET /api/admin/appointments
 */
@RestController
@RequestMapping("/api/admin/appointments")
public class AdminAppointmentApiController {

    private final AppointmentService appointmentService;

    public AdminAppointmentApiController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @GetMapping
    public List<ApiDtos.AppointmentRecordView> list() {
        return appointmentService.getAllAppointmentViews();
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> detail(@PathVariable Long id) {
        return appointmentService.getAppointmentView(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("message", "预约不存在")));
    }
}
