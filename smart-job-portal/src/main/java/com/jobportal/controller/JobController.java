package com.jobportal.controller;

import com.jobportal.dto.JobDto;
import com.jobportal.service.JobService;
import com.jobportal.service.SmartAIService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/jobs")
@CrossOrigin(origins = "*")
public class JobController {

    private final JobService jobService;
    private final SmartAIService smartAIService;

    public JobController(JobService jobService, SmartAIService smartAIService) {
        this.jobService = jobService;
        this.smartAIService = smartAIService;
    }

    @GetMapping
    public ResponseEntity<List<JobDto>> getJobs(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String jobType,
            @RequestParam(required = false) Integer minExperience) {

        if (title != null || location != null || jobType != null || minExperience != null) {
            return ResponseEntity.ok(jobService.searchJobs(title, location, jobType, minExperience));
        }
        return ResponseEntity.ok(jobService.getAllApprovedJobs());
    }

    @GetMapping("/{id}")
    public ResponseEntity<JobDto> getJobById(@PathVariable Long id) {
        return ResponseEntity.ok(jobService.getJobById(id));
    }

    @GetMapping("/recruiter/{recruiterId}")
    public ResponseEntity<List<JobDto>> getJobsByRecruiter(@PathVariable Long recruiterId) {
        return ResponseEntity.ok(jobService.getJobsByRecruiter(recruiterId));
    }

    @GetMapping("/recommendations/{userId}")
    public ResponseEntity<List<JobDto>> getRecommendedJobs(@PathVariable Long userId) {
        return ResponseEntity.ok(smartAIService.getRecommendedJobs(userId));
    }

    @PostMapping
    public ResponseEntity<JobDto> createJob(@RequestParam Long recruiterId, @RequestBody JobDto dto) {
        return ResponseEntity.ok(jobService.createJob(recruiterId, dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<JobDto> updateJob(@PathVariable Long id, @RequestParam Long recruiterId, @RequestBody JobDto dto) {
        return ResponseEntity.ok(jobService.updateJob(id, recruiterId, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteJob(@PathVariable Long id, @RequestParam Long recruiterId) {
        jobService.deleteJob(id, recruiterId);
        return ResponseEntity.ok().build();
    }
}
