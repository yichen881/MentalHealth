package com.example.mentalhealth.repository;

import com.example.mentalhealth.entity.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
//    根据学生ID查询所有预约记录
//    学生查看自己的预约记录（我的预约页面）
//    学生取消自己的预约
    List<Appointment> findByStudentId(Long studentId);
    //根据咨询师ID查询所有预约记录
    //咨询师查看所有预约（包括待审核、已通过、已拒绝）
    //咨询师查看历史预约记录
    List<Appointment> findByCounselorId(Long counselorId);
//    根据咨询师ID和预约状态查询预约记录
//    咨询师查看待处理的预约（status = 'PENDING'）
//    咨询师查看已通过的预约（status = 'APPROVED'）
//    咨询师查看已拒绝的预约（status = 'REJECTED'）
    List<Appointment> findByCounselorIdAndStatus(Long counselorId, String status);
    /**
     * 查询超时预约：状态为APPROVED，预约日期小于今天，且未签到
     */
    @Query("SELECT a FROM Appointment a WHERE a.status = 'APPROVED' AND a.scheduleId IN " +
            "(SELECT s.id FROM Schedule s WHERE s.date < :today) AND (a.checkinStatus IS NULL OR a.checkinStatus = '')")
    List<Appointment> findTimeoutAppointments(@Param("today") LocalDate today);
    List<Appointment> findByStatusIn(List<String> statuses);
}