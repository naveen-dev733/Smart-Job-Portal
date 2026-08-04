package com.jobportal.controller;

import com.jobportal.dto.MatchScoreResponse;
import com.jobportal.dto.SkillExtractionResponse;
import com.jobportal.service.SmartAIService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/ai")
@CrossOrigin(origins = "*")
public class SmartAIController {

    private final SmartAIService smartAIService;

    public SmartAIController(SmartAIService smartAIService) {
        this.smartAIService = smartAIService;
    }

    @PostMapping("/extract-skills")
    public ResponseEntity<SkillExtractionResponse> extractSkills(@RequestBody Map<String, String> payload) {
        String resumeText = payload.get("resumeText");
        return ResponseEntity.ok(smartAIService.extractSkillsFromResume(resumeText));
    }

    @PostMapping("/match-score")
    public ResponseEntity<MatchScoreResponse> calculateMatchScore(@RequestBody Map<String, Long> payload) {
        Long userId = payload.get("userId");
        Long jobId = payload.get("jobId");
        return ResponseEntity.ok(smartAIService.calculateMatchScore(userId, jobId));
    }
}
