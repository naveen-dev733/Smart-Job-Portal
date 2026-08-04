package com.jobportal.controller;

import com.jobportal.dto.JobSeekerProfileDto;
import com.jobportal.dto.RecruiterProfileDto;
import com.jobportal.service.ProfileService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/profile")
@CrossOrigin(origins = "*")
public class ProfileController {

    private final ProfileService profileService;

    public ProfileController(ProfileService profileService) {
        this.profileService = profileService;
    }

    @GetMapping("/seeker/{userId}")
    public ResponseEntity<JobSeekerProfileDto> getSeekerProfile(@PathVariable Long userId) {
        return ResponseEntity.ok(profileService.getJobSeekerProfile(userId));
    }

    @PutMapping("/seeker/{userId}")
    public ResponseEntity<JobSeekerProfileDto> updateSeekerProfile(
            @PathVariable Long userId,
            @RequestBody JobSeekerProfileDto dto) {
        return ResponseEntity.ok(profileService.updateJobSeekerProfile(userId, dto));
    }

    @GetMapping("/recruiter/{userId}")
    public ResponseEntity<RecruiterProfileDto> getRecruiterProfile(@PathVariable Long userId) {
        return ResponseEntity.ok(profileService.getRecruiterProfile(userId));
    }

    @PutMapping("/recruiter/{userId}")
    public ResponseEntity<RecruiterProfileDto> updateRecruiterProfile(
            @PathVariable Long userId,
            @RequestBody RecruiterProfileDto dto) {
        return ResponseEntity.ok(profileService.updateRecruiterProfile(userId, dto));
    }
}
