package com.example.mentalhealth.service;

import com.example.mentalhealth.dto.ApiDtos;
import com.example.mentalhealth.entity.Schedule;
import com.example.mentalhealth.repository.ScheduleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
@Transactional
public class ScheduleService {

    @Autowired
    private ScheduleRepository scheduleRepository;

    /**
     * 获取所有时段
     */
    public List<String> getAllTimeSlots() {
        List<String> slots = new ArrayList<>();
        slots.add("09:00-09:50");
        slots.add("10:00-10:50");
        slots.add("11:00-11:50");
        slots.add("14:00-14:50");
        slots.add("15:00-15:50");
        slots.add("16:00-16:50");
        slots.add("17:00-17:50");
        slots.add("19:00-19:50");
        slots.add("20:00-20:50");
        return slots;
    }

    /**
     * 获取未来14天日期列表
     */
    public List<Map<String, String>> getNext14Days() {
        List<Map<String, String>> dateList = new ArrayList<>();
        LocalDate today = LocalDate.now();
        String[] weekdays = {"周日", "周一", "周二", "周三", "周四", "周五", "周六"};
        for (int i = 0; i < 14; i++) {
            LocalDate date = today.plusDays(i);
            Map<String, String> map = new HashMap<>();
            map.put("date", date.toString());
            map.put("weekday", weekdays[date.getDayOfWeek().getValue() % 7]);
            map.put("day", String.valueOf(date.getDayOfMonth()));
            map.put("month", String.valueOf(date.getMonthValue()));
            dateList.add(map);
        }
        return dateList;
    }

    /**
     * 获取咨询师的档期映射（用于前端）
     */
    public Map<String, Map<String, Long>> getScheduleMap(Long counselorId) {
        LocalDate today = LocalDate.now();
        List<Schedule> schedules = scheduleRepository.findAvailableSchedules(counselorId, today);
        Map<String, Map<String, Long>> map = new HashMap<>();
        for (Schedule s : schedules) {
            String date = s.getDate().toString();
            map.computeIfAbsent(date, k -> new HashMap<>());
            map.get(date).put(s.getTimeSlot(), s.getId());
        }
        return map;
    }

    /**
     * 添加档期
     */
    public boolean addSchedule(Long counselorId, LocalDate date, String timeSlot) {
        if (date.isBefore(LocalDate.now())) {
            return false;
        }
        if (scheduleRepository.existsByCounselorIdAndDateAndTimeSlot(counselorId, date, timeSlot)) {
            return false;
        }
        Schedule schedule = new Schedule();
        schedule.setCounselorId(counselorId);
        schedule.setDate(date);
        schedule.setTimeSlot(timeSlot);
        schedule.setStatus("FREE");
        schedule.setCreateTime(LocalDateTime.now());
        scheduleRepository.save(schedule);
        return true;
    }

    /**
     * 删除档期
     */
    public boolean deleteSchedule(Long scheduleId, Long counselorId) {
        Schedule schedule = scheduleRepository.findById(scheduleId).orElse(null);
        if (schedule == null || !schedule.getCounselorId().equals(counselorId)) {
            return false;
        }
        if (schedule.getDate().isBefore(LocalDate.now())) {
            return false;
        }
        if (!"FREE".equals(schedule.getStatus())) {
            return false;
        }
        scheduleRepository.deleteById(scheduleId);
        return true;
    }
    public Schedule findSchedule(Long counselorId, LocalDate date, String timeSlot) {
        return scheduleRepository.findByCounselorIdAndDateAndTimeSlot(counselorId, date, timeSlot).orElse(null);
    }

    /**
     * 咨询师当前可预约（FREE 且未过期）的档期列表，供 REST 接口使用
     */
    public List<ApiDtos.ScheduleView> getAvailableScheduleViews(Long counselorId) {
        return scheduleRepository.findAvailableSchedules(counselorId, LocalDate.now()).stream()
                .map(s -> new ApiDtos.ScheduleView(
                        s.getId(), s.getDate().toString(), s.getTimeSlot(), s.getStatus()))
                .toList();
    }

    /**
     * 咨询师从今天起的全部档期（含已预约），供档期管理页使用
     */
    public List<ApiDtos.ScheduleView> getCounselorScheduleViews(Long counselorId) {
        return scheduleRepository.findUpcomingSchedules(counselorId, LocalDate.now()).stream()
                .map(s -> new ApiDtos.ScheduleView(
                        s.getId(), s.getDate().toString(), s.getTimeSlot(), s.getStatus()))
                .toList();
    }
}