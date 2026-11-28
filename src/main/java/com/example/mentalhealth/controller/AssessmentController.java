package com.example.mentalhealth.controller;

import com.example.mentalhealth.entity.AssessmentRecord;
import com.example.mentalhealth.repository.UserRepository;
import com.example.mentalhealth.service.AssessmentService;
import com.example.mentalhealth.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/assessment")
public class AssessmentController {

    @Autowired
    private StudentService studentService;
    @Autowired
    private AssessmentService assessmentService;

    @Autowired
    private UserRepository userRepository;

    @GetMapping
    public String list() {
        return "assessment_list";
    }

    @GetMapping("/sds")
    public String sds() {
        return "assessment_sds";
    }

    @GetMapping("/sas")
    public String sas() {
        return "assessment_sas";
    }

    @PostMapping("/sds/submit")
    public String submitSDS(@RequestParam int[] scores, Authentication auth, Model model) {
        Long userId = getCurrentUserId(auth);
        AssessmentRecord record = assessmentService.calculateSDS(scores, userId);

        model.addAttribute("type", "SDS");
        model.addAttribute("title", "抑郁自评量表");
        model.addAttribute("rawScore", record.getRawScore());
        model.addAttribute("standardScore", record.getStandardScore());
        model.addAttribute("level", record.getResultLevel());
        model.addAttribute("suggestion", record.getSuggestion());
        return "assessment_result";
    }

    @PostMapping("/sas/submit")
    public String submitSAS(@RequestParam int[] scores, Authentication auth, Model model) {
        Long userId = getCurrentUserId(auth);
        AssessmentRecord record = assessmentService.calculateSAS(scores, userId);

        model.addAttribute("type", "SAS");
        model.addAttribute("title", "焦虑自评量表");
        model.addAttribute("rawScore", record.getRawScore());
        model.addAttribute("standardScore", record.getStandardScore());
        model.addAttribute("level", record.getResultLevel());
        model.addAttribute("suggestion", record.getSuggestion());
        return "assessment_result";
    }


    @GetMapping("/history")
    public String history(Authentication auth, Model model) {
        Long userId = getCurrentUserId(auth);
        if (userId != null) {
            model.addAttribute("records", assessmentService.getRecordsByUser(userId));
        }
        // 关键：把当前用户对象传给页面
        model.addAttribute("user", studentService.getCurrentStudent());
        return "assessment_history";
    }

    private Long getCurrentUserId(Authentication auth) {
        if (auth == null) return null;
        return userRepository.findByUsername(auth.getName())
                .map(user -> user.getId())
                .orElse(null);
    }
}