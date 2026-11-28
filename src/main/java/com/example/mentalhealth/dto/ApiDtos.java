package com.example.mentalhealth.dto;

import java.time.LocalDateTime;

/**
 * 预约模块 REST API 的请求/响应模型。
 */
public final class ApiDtos {

    private ApiDtos() {
    }

    /** 登录请求 */
    public record LoginRequest(String username, String password) {
    }

    /** 登录/当前用户响应 */
    public record AuthResponse(boolean authenticated, String username, String role) {
    }

    /** 预约列表项 */
    public record AppointmentView(
            Long id,
            String counselorName,
            String reason,
            String status,
            String displayStatus,
            String rejectReason,
            String appointmentDate,
            String timeSlot,
            LocalDateTime createTime,
            boolean expired
    ) {
    }

    /** 提交预约请求 */
    public record CreateAppointmentRequest(Long scheduleId, String reason) {
    }

    /** 咨询师列表项 */
    public record CounselorView(
            Long id,
            String username,
            String title,
            String expertise,
            String bio,
            String avatar
    ) {
    }

    /** 咨询师待审核预约项 */
    public record CounselorAppointmentView(
            Long id,
            Long studentId,
            String studentName,
            String reason,
            String status,
            String appointmentDate,
            String timeSlot,
            LocalDateTime createTime
    ) {
    }

    /** 拒绝预约请求 */
    public record RejectRequest(String reason) {
    }

    /** 通用预约记录（咨询师/管理员列表使用） */
    public record AppointmentRecordView(
            Long id,
            String studentName,
            String counselorName,
            String reason,
            String status,
            String rejectReason,
            String appointmentDate,
            String timeSlot,
            LocalDateTime createTime,
            String checkinStatus,
            LocalDateTime updateTime
    ) {
    }

    /** 可预约档期 */
    public record ScheduleView(Long id, String date, String timeSlot, String status) {
    }

    /** 新增档期请求 */
    public record CreateScheduleRequest(String date, String timeSlot) {
    }
}
