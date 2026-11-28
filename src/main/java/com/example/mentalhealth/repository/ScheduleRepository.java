package com.example.mentalhealth.repository;

import com.example.mentalhealth.entity.Schedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ScheduleRepository extends JpaRepository<Schedule, Long> {

    // 查询咨询师的空闲档期（当天及未来）
    @Query("SELECT s FROM Schedule s WHERE s.counselorId = ?1 AND s.date >= ?2 AND s.status = 'FREE' ORDER BY s.date ASC, s.timeSlot ASC")
    List<Schedule> findAvailableSchedules(Long counselorId, LocalDate startDate);

    // 查询咨询师的所有档期（按日期排序）
    List<Schedule> findByCounselorIdOrderByDateAscTimeSlotAsc(Long counselorId);

    // 检查档期是否已存在
    boolean existsByCounselorIdAndDateAndTimeSlot(Long counselorId, LocalDate date, String timeSlot);
    Optional<Schedule> findByCounselorIdAndDateAndTimeSlot(Long counselorId, LocalDate date, String timeSlot);

    // 原子占位：仅当档期仍为 FREE 时更新为 BOOKED，返回受影响行数（0 表示已被占用）
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE Schedule s SET s.status = 'BOOKED' WHERE s.id = :id AND s.status = 'FREE'")
    int bookIfFree(@Param("id") Long id);

    // 咨询师从今天起的全部档期（含已预约），用于档期管理
    @Query("SELECT s FROM Schedule s WHERE s.counselorId = ?1 AND s.date >= ?2 ORDER BY s.date ASC, s.timeSlot ASC")
    List<Schedule> findUpcomingSchedules(Long counselorId, LocalDate date);
}