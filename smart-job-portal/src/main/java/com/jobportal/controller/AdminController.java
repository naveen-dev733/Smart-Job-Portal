package com.jobportal.controller;

import com.jobportal.dto.ApplicationDto;
import com.jobportal.dto.JobDto;
import com.jobportal.model.User;
import com.jobportal.service.AdminService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        return ResponseEntity.ok(adminService.getPlatformStatistics());
    }

    @GetMapping("/users")
    public ResponseEntity<List<User>> getAllUsers() {
        return ResponseEntity.ok(adminService.getAllUsers());
    }

    @PutMapping("/users/{userId}/toggle")
    public ResponseEntity<User> toggleUserActive(@PathVariable Long userId) {
        return ResponseEntity.ok(adminService.toggleUserActive(userId));
    }

    @DeleteMapping("/users/{userId}")
    public ResponseEntity<?> deleteUser(@PathVariable Long userId) {
        try {
            adminService.deleteUser(userId);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/jobs")
    public ResponseEntity<List<JobDto>> getAllJobs() {
        return ResponseEntity.ok(adminService.getAllJobsForAdmin());
    }

    @PutMapping("/jobs/{jobId}/approve")
    public ResponseEntity<JobDto> approveJob(@PathVariable Long jobId, @RequestParam boolean approve) {
        return ResponseEntity.ok(adminService.approveJobPosting(jobId, approve));
    }

    @DeleteMapping("/jobs/{jobId}")
    public ResponseEntity<?> deleteFakeJob(@PathVariable Long jobId) {
        adminService.deleteFakeJob(jobId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/jobs")
    public ResponseEntity<JobDto> createJob(@RequestParam Long adminId, @RequestBody JobDto dto) {
        return ResponseEntity.ok(adminService.createJobAsAdmin(adminId, dto));
    }

    @PutMapping("/jobs/{jobId}")
    public ResponseEntity<JobDto> updateJob(@PathVariable Long jobId, @RequestBody JobDto dto) {
        return ResponseEntity.ok(adminService.updateJobAsAdmin(jobId, dto));
    }

    @GetMapping("/applications")
    public ResponseEntity<List<ApplicationDto>> getAllApplications() {
        return ResponseEntity.ok(adminService.getAllApplications());
    }

    @PutMapping("/applications/{applicationId}/status")
    public ResponseEntity<ApplicationDto> updateApplicationStatus(
            @PathVariable Long applicationId,
            @RequestParam String status) {
        return ResponseEntity.ok(adminService.updateApplicationStatusAsAdmin(applicationId, status));
    }
}
