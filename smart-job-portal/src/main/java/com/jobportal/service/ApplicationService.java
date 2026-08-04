package com.jobportal.service;

import com.jobportal.dto.ApplicationDto;
import com.jobportal.dto.MatchScoreResponse;
import com.jobportal.model.Application;
import com.jobportal.model.Interview;
import com.jobportal.model.Job;
import com.jobportal.model.User;
import com.jobportal.repository.ApplicationRepository;
import com.jobportal.repository.InterviewRepository;
import com.jobportal.repository.JobRepository;
import com.jobportal.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final JobRepository jobRepository;
    private final UserRepository userRepository;
    private final InterviewRepository interviewRepository;
    private final SmartAIService smartAIService;

    public ApplicationService(ApplicationRepository applicationRepository,
                              JobRepository jobRepository,
                              UserRepository userRepository,
                              InterviewRepository interviewRepository,
                              SmartAIService smartAIService) {
        this.applicationRepository = applicationRepository;
        this.jobRepository = jobRepository;
        this.userRepository = userRepository;
        this.interviewRepository = interviewRepository;
        this.smartAIService = smartAIService;
    }

    @Transactional
    public ApplicationDto applyForJob(Long userId, Long jobId, String resumeUrl, String coverLetter) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new RuntimeException("Job not found with ID: " + jobId));

        User jobSeeker = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + userId));

        if (applicationRepository.existsByJobIdAndJobSeekerId(jobId, userId)) {
            throw new RuntimeException("You have already applied for this job!");
        }

        Application app = new Application();
        app.setJob(job);
        app.setJobSeeker(jobSeeker);
        app.setResumeUrl(resumeUrl != null ? resumeUrl : "resume.pdf");
        app.setCoverLetter(coverLetter);
        app.setStatus("APPLIED");

        // Calculate AI Match Score automatically during submission
        MatchScoreResponse match = smartAIService.calculateMatchScore(userId, jobId);
        app.setMatchScore((double) match.getMatchScorePercentage());

        Application saved = applicationRepository.save(app);
        return convertToDto(saved);
    }

    public List<ApplicationDto> getApplicationsByUser(Long userId) {
        return applicationRepository.findByJobSeekerId(userId).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public List<ApplicationDto> getApplicationsByJob(Long jobId, Long recruiterId) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new RuntimeException("Job not found"));

        if (!job.getRecruiter().getId().equals(recruiterId)) {
            throw new RuntimeException("Unauthorized access to applicants");
        }

        return applicationRepository.findByJobId(jobId).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public ApplicationDto updateApplicationStatus(Long applicationId, String newStatus) {
        Application app = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new RuntimeException("Application not found"));

        app.setStatus(newStatus.toUpperCase());
        Application saved = applicationRepository.save(app);
        return convertToDto(saved);
    }

    @Transactional
    public ApplicationDto scheduleInterview(Long applicationId, String scheduledTimeStr, String meetingLink, String notes) {
        Application app = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new RuntimeException("Application not found"));

        app.setStatus("INTERVIEW_SCHEDULED");
        Application savedApp = applicationRepository.save(app);

        Interview interview = interviewRepository.findByApplicationId(applicationId)
                .orElseGet(Interview::new);

        interview.setApplication(savedApp);
        try {
            interview.setScheduledTime(LocalDateTime.parse(scheduledTimeStr));
        } catch (Exception e) {
            interview.setScheduledTime(LocalDateTime.now().plusDays(3));
        }
        interview.setMeetingLink(meetingLink != null ? meetingLink : "https://meet.google.com/abc-defg-hij");
        interview.setNotes(notes);
        interview.setStatus("SCHEDULED");

        interviewRepository.save(interview);
        return convertToDto(savedApp);
    }

    public ApplicationDto convertToDto(Application app) {
        ApplicationDto dto = new ApplicationDto();
        dto.setId(app.getId());
        dto.setJobId(app.getJob().getId());
        dto.setJobTitle(app.getJob().getTitle());
        dto.setCompanyName(app.getJob().getCompanyName());
        dto.setJobSeekerId(app.getJobSeeker().getId());
        dto.setJobSeekerName(app.getJobSeeker().getFullName());
        dto.setJobSeekerEmail(app.getJobSeeker().getEmail());
        dto.setResumeUrl(app.getResumeUrl());
        dto.setCoverLetter(app.getCoverLetter());
        dto.setStatus(app.getStatus());
        dto.setMatchScore(app.getMatchScore());

        if (app.getAppliedAt() != null) {
            dto.setAppliedAt(app.getAppliedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
        }

        return dto;
    }
}
