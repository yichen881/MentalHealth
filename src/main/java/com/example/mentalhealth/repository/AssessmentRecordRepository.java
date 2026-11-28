package com.example.mentalhealth.repository;

import com.example.mentalhealth.entity.AssessmentRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AssessmentRecordRepository extends JpaRepository<AssessmentRecord, Long> {
    List<AssessmentRecord> findByUserIdOrderByCreateTimeDesc(Long userId);
}