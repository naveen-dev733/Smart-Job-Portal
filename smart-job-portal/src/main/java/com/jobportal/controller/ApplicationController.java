package com.jobportal.controller;

import com.jobportal.dto.ApplicationDto;
import com.jobportal.service.ApplicationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/applications")
@CrossOrigin(origins = "*")
public class ApplicationController {

    private final ApplicationService applicationService;

    public ApplicationController(ApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    @PostMapping
    public ResponseEntity<?> applyForJob(
            @RequestParam Long userId,
            @RequestParam Long jobId,
            @RequestParam(required = false) String resumeUrl,
            @RequestParam(required = false) String coverLetter) {
        try {
            ApplicationDto dto = applicationService.applyForJob(userId, jobId, resumeUrl, coverLetter);
            return ResponseEntity.ok(dto);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<ApplicationDto>> getApplicationsByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(applicationService.getApplicationsByUser(userId));
    }

    @GetMapping("/job/{jobId}")
    public ResponseEntity<List<ApplicationDto>> getApplicationsByJob(
            @PathVariable Long jobId,
            @RequestParam Long recruiterId) {
        return ResponseEntity.ok(applicationService.getApplicationsByJob(jobId, recruiterId));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<ApplicationDto> updateStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        return ResponseEntity.ok(applicationService.updateApplicationStatus(id, status));
    }

    @PostMapping("/{id}/interview")
    public ResponseEntity<ApplicationDto> scheduleInterview(
            @PathVariable Long id,
            @RequestParam String scheduledTime,
            @RequestParam(required = false) String meetingLink,
            @RequestParam(required = false) String notes) {
        return ResponseEntity.ok(applicationService.scheduleInterview(id, scheduledTime, meetingLink, notes));
    }
}
