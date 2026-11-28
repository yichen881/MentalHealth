package com.example.mentalhealth.job;

import com.example.mentalhealth.entity.Appointment;
import com.example.mentalhealth.entity.Schedule;
import com.example.mentalhealth.repository.AppointmentRepository;
import com.example.mentalhealth.repository.ScheduleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Component
@EnableScheduling
public class ExpireJob {

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private ScheduleRepository scheduleRepository;

    /**
     * 每天凌晨1点执行，标记过期的预约
     */
    @Scheduled(cron = "0 0 1 * * ?")
    @Transactional
    public void markExpiredAppointments() {
        LocalDate today = LocalDate.now();

        // 查询所有未完成的预约（PENDING或APPROVED）
        List<Appointment> appointments = appointmentRepository.findByStatusIn(List.of("PENDING", "APPROVED"));

        int count = 0;
        for (Appointment a : appointments) {
            Schedule s = scheduleRepository.findById(a.getScheduleId()).orElse(null);
            if (s != null && s.getDate().isBefore(today)) {
                a.setStatus("TIMEOUT");
                a.setUpdateTime(LocalDateTime.now());
                appointmentRepository.save(a);

                // 释放过期档期，避免长期停留在 BOOKED
                if ("BOOKED".equals(s.getStatus())) {
                    s.setStatus("EXPIRED");
                    scheduleRepository.save(s);
                }
                count++;
            }
        }

        System.out.println("【定时任务】已标记 " + count + " 条过期预约");
    }
}