package com.example.mentalhealth.service;

import com.example.mentalhealth.entity.AssessmentRecord;
import com.example.mentalhealth.repository.AssessmentRecordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class AssessmentService {

    @Autowired
    private AssessmentRecordRepository recordRepository;

    // 计算 SDS 结果并保存
    public AssessmentRecord calculateSDS(int[] scores, Long userId) {
        int raw = 0;
        for (int s : scores) raw += s;
        int standard = (int) Math.round(raw * 1.25);

        String level;
        String suggestion;

        if (standard < 53) {
            level = "正常";
            suggestion = "您的心理状态良好，请继续保持积极乐观的生活态度。";
        } else if (standard < 63) {
            level = "轻度抑郁";
            suggestion = "可能存在轻度抑郁倾向。建议：保持规律作息、多交流、适当运动。";
        } else if (standard < 73) {
            level = "中度抑郁";
            suggestion = "存在中度抑郁倾向。建议尽快寻求专业心理咨询。";
        } else {
            level = "重度抑郁";
            suggestion = "存在重度抑郁倾向。强烈建议立即寻求心理医生帮助！";
        }

        return saveRecord(userId, "SDS", raw, standard, level, suggestion);
    }

    // 计算 SAS 结果并保存
    public AssessmentRecord calculateSAS(int[] scores, Long userId) {
        int raw = 0;
        for (int s : scores) raw += s;
        int standard = (int) Math.round(raw * 1.25);

        String level;
        String suggestion;

        if (standard < 50) {
            level = "正常";
            suggestion = "您的心理状态良好，请继续保持。";
        } else if (standard < 60) {
            level = "轻度焦虑";
            suggestion = "可能存在轻度焦虑。建议放松、运动、保证睡眠。";
        } else if (standard < 70) {
            level = "中度焦虑";
            suggestion = "存在中度焦虑。建议寻求专业心理咨询。";
        } else {
            level = "重度焦虑";
            suggestion = "存在重度焦虑。强烈建议立即就医！";
        }

        return saveRecord(userId, "SAS", raw, standard, level, suggestion);
    }

    // 获取用户测评历史
    public List<AssessmentRecord> getRecordsByUser(Long userId) {
        return recordRepository.findByUserIdOrderByCreateTimeDesc(userId);
    }

    // 统一保存记录
    private AssessmentRecord saveRecord(Long userId, String type, int raw, int standard, String level, String suggestion) {
        AssessmentRecord record = new AssessmentRecord();
        record.setUserId(userId);
        record.setType(type);
        record.setRawScore(raw);
        record.setStandardScore(standard);
        record.setResultLevel(level);
        record.setSuggestion(suggestion);
        record.setCreateTime(LocalDateTime.now());
        return recordRepository.save(record);
    }
}