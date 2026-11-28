package com.example.mentalhealth.service;

import com.example.mentalhealth.dto.ApiDtos;
import com.example.mentalhealth.entity.Appointment;
import com.example.mentalhealth.entity.Schedule;
import com.example.mentalhealth.entity.User;
import com.example.mentalhealth.repository.AppointmentRepository;
import com.example.mentalhealth.repository.ScheduleRepository;
import com.example.mentalhealth.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.time.LocalDate;

@Service
@Transactional
public class AppointmentService {

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private ScheduleRepository scheduleRepository;

    @Autowired
    private UserRepository userRepository;

    /**
     * 学生创建预约
     */
    public boolean createAppointment(Long studentId, Long scheduleId, String reason) {
        // 1. 查询档期
        Schedule schedule = scheduleRepository.findById(scheduleId).orElse(null);
        if (schedule == null) {
            return false;
        }
        // 2. 验证档期
        if (schedule.getDate().isBefore(java.time.LocalDate.now())) {
            return false;
        }
        if (!"FREE".equals(schedule.getStatus())) {
            return false;
        }
        Long counselorId = schedule.getCounselorId();

        // 3. 原子占位：并发下只有第一个请求能把 FREE 改为 BOOKED
        if (scheduleRepository.bookIfFree(scheduleId) == 0) {
            return false;
        }

        // 4. 创建预约记录
        Appointment appointment = new Appointment();
        appointment.setStudentId(studentId);
        appointment.setCounselorId(counselorId);
        appointment.setScheduleId(scheduleId);
        appointment.setReason(reason);
        appointment.setStatus("PENDING");
        appointment.setCreateTime(LocalDateTime.now());
        appointmentRepository.save(appointment);

        return true;
    }

    /**
     * 获取学生的预约记录（含过期判断）
     */
    public List<Map<String, Object>> getStudentAppointments(Long studentId) {
        List<Appointment> appointments = appointmentRepository.findByStudentId(studentId);
        List<Map<String, Object>> result = new ArrayList<>();
        LocalDate today = LocalDate.now();

        for (Appointment a : appointments) {
            Schedule s = scheduleRepository.findById(a.getScheduleId()).orElse(null);
            User counselor = userRepository.findById(a.getCounselorId()).orElse(null);

            Map<String, Object> map = new HashMap<>();
            map.put("id", a.getId());
            map.put("counselorName", counselor != null ? counselor.getUsername() : "未知咨询师");
            map.put("reason", a.getReason());
            map.put("status", a.getStatus());
            map.put("rejectReason", a.getRejectReason());
            map.put("createTime", a.getCreateTime());

            if (s != null) {
                map.put("appointmentDate", s.getDate().toString());
                map.put("timeSlot", s.getTimeSlot());
                map.put("appointmentTime", s.getDate().toString() + " " + s.getTimeSlot());

                // 判断是否过期
                boolean isExpired = s.getDate().isBefore(today);
                map.put("isExpired", isExpired);

                // 如果预约日期已过且状态还是PENDING或APPROVED，自动标记为过期
                if (isExpired && ("PENDING".equals(a.getStatus()) || "APPROVED".equals(a.getStatus()))) {
                    map.put("displayStatus", "EXPIRED");
                } else {
                    map.put("displayStatus", a.getStatus());
                }
            }
            result.add(map);
        }
        return result;
    }
    /**
     * 学生取消预约（只能取消待审核状态的预约）
     */
    public boolean cancelAppointment(Long appointmentId, Long studentId) {
        Appointment appointment = appointmentRepository.findById(appointmentId).orElse(null);
        if (appointment == null) {
            return false;
        }
        // 验证是否是当前学生的预约
        if (!appointment.getStudentId().equals(studentId)) {
            return false;
        }
        // 只有待审核状态才能取消
        if (!"PENDING".equals(appointment.getStatus())) {
            return false;
        }

        // 更新预约状态
        appointment.setStatus("CANCELLED");
        appointment.setUpdateTime(LocalDateTime.now());
        appointmentRepository.save(appointment);

        // 释放档期
        releaseSchedule(appointment.getScheduleId());

        return true;
    }
    /**
     * 获取咨询师的待处理预约（排除过期的）
     */
    public List<Map<String, Object>> getPendingAppointmentsWithInfo(Long counselorId) {
        List<Appointment> appointments = appointmentRepository.findByCounselorIdAndStatus(counselorId, "PENDING");
        List<Map<String, Object>> result = new ArrayList<>();
        LocalDate today = LocalDate.now();

        for (Appointment a : appointments) {
            Schedule s = scheduleRepository.findById(a.getScheduleId()).orElse(null);
            User student = userRepository.findById(a.getStudentId()).orElse(null);

            // 跳过过期的预约
            if (s != null && s.getDate().isBefore(today)) {
                continue;
            }

            Map<String, Object> map = new HashMap<>();
            map.put("id", a.getId());
            map.put("studentName", student != null ? student.getUsername() : "未知学生");
            map.put("studentId", a.getStudentId());
            map.put("reason", a.getReason());
            map.put("status", a.getStatus());
            map.put("createTime", a.getCreateTime());

            if (s != null) {
                map.put("appointmentDate", s.getDate().toString());
                map.put("timeSlot", s.getTimeSlot());
                map.put("appointmentTime", s.getDate().toString() + " " + s.getTimeSlot());
            }
            result.add(map);
        }
        return result;
    }

    /**
     * 获取咨询师的历史预约记录（已处理，含过期判断）
     */
    public List<Map<String, Object>> getHistoryAppointmentsWithInfo(Long counselorId) {
        List<Appointment> appointments = appointmentRepository.findByCounselorId(counselorId);
        List<Map<String, Object>> result = new ArrayList<>();
        LocalDate today = LocalDate.now();

        for (Appointment a : appointments) {
            // 排除待审核的
            if ("PENDING".equals(a.getStatus())) {
                continue;
            }
            Schedule s = scheduleRepository.findById(a.getScheduleId()).orElse(null);
            User student = userRepository.findById(a.getStudentId()).orElse(null);

            Map<String, Object> map = new HashMap<>();
            map.put("id", a.getId());
            map.put("studentName", student != null ? student.getUsername() : "未知学生");
            map.put("reason", a.getReason());
            map.put("status", a.getStatus());
            map.put("rejectReason", a.getRejectReason());
            map.put("checkinStatus", a.getCheckinStatus());
            map.put("createTime", a.getCreateTime());

            if (s != null) {
                map.put("appointmentDate", s.getDate().toString());
                map.put("timeSlot", s.getTimeSlot());
                map.put("appointmentTime", s.getDate().toString() + " " + s.getTimeSlot());

                boolean isExpired = s.getDate().isBefore(today);
                // 可签到条件：已通过、未过期、是当天
                map.put("canCheckin", "APPROVED".equals(a.getStatus()) && !isExpired && s.getDate().equals(today));
                map.put("isExpired", isExpired);
            }
            result.add(map);
        }
        return result;
    }

    /**
     * 通过预约
     */
    public boolean approveAppointment(Long appointmentId, Long counselorId) {
        Appointment appointment = appointmentRepository.findById(appointmentId).orElse(null);
        if (appointment == null || !appointment.getCounselorId().equals(counselorId)) {
            return false;
        }
        if (!"PENDING".equals(appointment.getStatus())) {
            return false;
        }
        appointment.setStatus("APPROVED");
        appointment.setUpdateTime(LocalDateTime.now());
        appointmentRepository.save(appointment);
        return true;
    }

    /**
     * 拒绝预约
     */
    public boolean rejectAppointment(Long appointmentId, Long counselorId, String reason) {
        Appointment appointment = appointmentRepository.findById(appointmentId).orElse(null);
        if (appointment == null || !appointment.getCounselorId().equals(counselorId)) {
            return false;
        }
        if (!"PENDING".equals(appointment.getStatus())) {
            return false;
        }
        appointment.setStatus("REJECTED");
        appointment.setRejectReason(reason);
        appointment.setUpdateTime(LocalDateTime.now());
        appointmentRepository.save(appointment);

        // 拒绝后释放档期，避免时段被永久占用
        releaseSchedule(appointment.getScheduleId());

        return true;
    }

    /**
     * 标记签到（增加过期检查）
     */
    public boolean markCheckin(Long appointmentId, Long counselorId) {
        Appointment appointment = appointmentRepository.findById(appointmentId).orElse(null);
        if (appointment == null || !appointment.getCounselorId().equals(counselorId)) {
            return false;
        }
        // 只有已通过的预约才能签到
        if (!"APPROVED".equals(appointment.getStatus())) {
            return false;
        }

        Schedule schedule = scheduleRepository.findById(appointment.getScheduleId()).orElse(null);
        if (schedule == null) {
            return false;
        }

        // 检查是否过期
        if (schedule.getDate().isBefore(LocalDate.now())) {
            return false;
        }

        // 只能在预约当天签到
        if (!schedule.getDate().equals(LocalDate.now())) {
            return false;
        }

        appointment.setCheckinStatus("CHECKED_IN");
        appointment.setStatus("COMPLETED");
        appointment.setUpdateTime(LocalDateTime.now());
        appointmentRepository.save(appointment);
        return true;
    }

    /**
     * 标记未签到（只能在预约当天进行）
     */
    public boolean markNotCheckin(Long appointmentId, Long counselorId) {
        Appointment appointment = appointmentRepository.findById(appointmentId).orElse(null);
        if (appointment == null || !appointment.getCounselorId().equals(counselorId)) {
            return false;
        }
        // 只有已通过的预约才能标记
        if (!"APPROVED".equals(appointment.getStatus())) {
            return false;
        }

        Schedule schedule = scheduleRepository.findById(appointment.getScheduleId()).orElse(null);
        if (schedule == null) {
            return false;
        }

        // 只能在预约当天标记
        if (!schedule.getDate().equals(java.time.LocalDate.now())) {
            return false;
        }

        appointment.setCheckinStatus("NOT_CHECKED");
        appointment.setUpdateTime(LocalDateTime.now());
        appointmentRepository.save(appointment);
        return true;
    }

    /**
     * 咨询师待审核预约列表（REST 视图对象，自动跳过已过期档期）
     */
    public List<ApiDtos.CounselorAppointmentView> getPendingAppointmentViews(Long counselorId) {
        List<Appointment> appointments = appointmentRepository.findByCounselorIdAndStatus(counselorId, "PENDING");
        List<ApiDtos.CounselorAppointmentView> result = new ArrayList<>();
        LocalDate today = LocalDate.now();

        for (Appointment a : appointments) {
            Schedule s = scheduleRepository.findById(a.getScheduleId()).orElse(null);
            if (s != null && s.getDate().isBefore(today)) {
                continue;
            }
            User student = userRepository.findById(a.getStudentId()).orElse(null);

            result.add(new ApiDtos.CounselorAppointmentView(
                    a.getId(),
                    a.getStudentId(),
                    student != null ? student.getUsername() : "未知学生",
                    a.getReason(),
                    a.getStatus(),
                    s != null ? s.getDate().toString() : null,
                    s != null ? s.getTimeSlot() : null,
                    a.getCreateTime()
            ));
        }
        return result;
    }

    /**
     * 学生预约列表（REST 视图对象）
     */
    public List<ApiDtos.AppointmentView> getStudentAppointmentViews(Long studentId) {
        List<Appointment> appointments = appointmentRepository.findByStudentId(studentId);
        List<ApiDtos.AppointmentView> result = new ArrayList<>();
        LocalDate today = LocalDate.now();

        for (Appointment a : appointments) {
            Schedule s = scheduleRepository.findById(a.getScheduleId()).orElse(null);
            User counselor = userRepository.findById(a.getCounselorId()).orElse(null);

            boolean expired = s != null && s.getDate().isBefore(today);
            String displayStatus = a.getStatus();
            if (expired && ("PENDING".equals(a.getStatus()) || "APPROVED".equals(a.getStatus()))) {
                displayStatus = "EXPIRED";
            }

            result.add(new ApiDtos.AppointmentView(
                    a.getId(),
                    counselor != null ? counselor.getUsername() : "未知咨询师",
                    a.getReason(),
                    a.getStatus(),
                    displayStatus,
                    a.getRejectReason(),
                    s != null ? s.getDate().toString() : null,
                    s != null ? s.getTimeSlot() : null,
                    a.getCreateTime(),
                    expired
            ));
        }
        return result;
    }

    /**
     * 咨询师全部预约（REST 视图对象，按创建时间倒序）
     */
    public List<ApiDtos.AppointmentRecordView> getCounselorAppointmentViews(Long counselorId) {
        return toRecordViews(appointmentRepository.findByCounselorId(counselorId));
    }

    /**
     * 全站预约列表（管理员，按创建时间倒序）
     */
    public List<ApiDtos.AppointmentRecordView> getAllAppointmentViews() {
        return toRecordViews(appointmentRepository.findAll());
    }

    /**
     * 学生查看自己的预约详情
     */
    public Optional<ApiDtos.AppointmentRecordView> getStudentAppointmentView(Long id, Long studentId) {
        return appointmentRepository.findById(id)
                .filter(a -> a.getStudentId().equals(studentId))
                .map(a -> toRecordViews(List.of(a)).get(0));
    }

    /**
     * 咨询师查看分配给自己的预约详情
     */
    public Optional<ApiDtos.AppointmentRecordView> getCounselorAppointmentView(Long id, Long counselorId) {
        return appointmentRepository.findById(id)
                .filter(a -> a.getCounselorId().equals(counselorId))
                .map(a -> toRecordViews(List.of(a)).get(0));
    }

    /**
     * 管理员查看任意预约详情
     */
    public Optional<ApiDtos.AppointmentRecordView> getAppointmentView(Long id) {
        return appointmentRepository.findById(id)
                .map(a -> toRecordViews(List.of(a)).get(0));
    }

    private List<ApiDtos.AppointmentRecordView> toRecordViews(List<Appointment> appointments) {
        List<ApiDtos.AppointmentRecordView> result = new ArrayList<>();
        for (Appointment a : appointments) {
            Schedule s = scheduleRepository.findById(a.getScheduleId()).orElse(null);
            User student = userRepository.findById(a.getStudentId()).orElse(null);
            User counselor = userRepository.findById(a.getCounselorId()).orElse(null);

            result.add(new ApiDtos.AppointmentRecordView(
                    a.getId(),
                    student != null ? student.getUsername() : "未知学生",
                    counselor != null ? counselor.getUsername() : "未知咨询师",
                    a.getReason(),
                    a.getStatus(),
                    a.getRejectReason(),
                    s != null ? s.getDate().toString() : null,
                    s != null ? s.getTimeSlot() : null,
                    a.getCreateTime(),
                    a.getCheckinStatus(),
                    a.getUpdateTime()
            ));
        }
        result.sort((x, y) -> {
            if (x.createTime() == null) {
                return 1;
            }
            if (y.createTime() == null) {
                return -1;
            }
            return y.createTime().compareTo(x.createTime());
        });
        return result;
    }

    /**
     * 释放档期：BOOKED -> FREE（取消/拒绝复用）
     */
    private void releaseSchedule(Long scheduleId) {
        Schedule schedule = scheduleRepository.findById(scheduleId).orElse(null);
        if (schedule != null && "BOOKED".equals(schedule.getStatus())) {
            schedule.setStatus("FREE");
            scheduleRepository.save(schedule);
        }
    }

}