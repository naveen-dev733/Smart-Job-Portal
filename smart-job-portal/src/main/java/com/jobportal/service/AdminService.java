package com.jobportal.service;

import com.jobportal.dto.ApplicationDto;
import com.jobportal.dto.JobDto;
import com.jobportal.model.Job;
import com.jobportal.model.Role;
import com.jobportal.model.User;
import com.jobportal.repository.ApplicationRepository;
import com.jobportal.repository.InterviewRepository;
import com.jobportal.repository.JobRepository;
import com.jobportal.repository.JobSeekerProfileRepository;
import com.jobportal.repository.NotificationRepository;
import com.jobportal.repository.RecruiterProfileRepository;
import com.jobportal.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AdminService {

    private final UserRepository userRepository;
    private final JobRepository jobRepository;
    private final ApplicationRepository applicationRepository;
    private final JobSeekerProfileRepository jobSeekerProfileRepository;
    private final RecruiterProfileRepository recruiterProfileRepository;
    private final NotificationRepository notificationRepository;
    private final InterviewRepository interviewRepository;
    private final JobService jobService;
    private final ApplicationService applicationService;

    public AdminService(UserRepository userRepository,
                        JobRepository jobRepository,
                        ApplicationRepository applicationRepository,
                        JobSeekerProfileRepository jobSeekerProfileRepository,
                        RecruiterProfileRepository recruiterProfileRepository,
                        NotificationRepository notificationRepository,
                        InterviewRepository interviewRepository,
                        JobService jobService,
                        ApplicationService applicationService) {
        this.userRepository = userRepository;
        this.jobRepository = jobRepository;
        this.applicationRepository = applicationRepository;
        this.jobSeekerProfileRepository = jobSeekerProfileRepository;
        this.recruiterProfileRepository = recruiterProfileRepository;
        this.notificationRepository = notificationRepository;
        this.interviewRepository = interviewRepository;
        this.jobService = jobService;
        this.applicationService = applicationService;
    }

    public Map<String, Object> getPlatformStatistics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalUsers", userRepository.count());
        stats.put("jobSeekersCount", userRepository.countByRole(Role.ROLE_JOB_SEEKER));
        stats.put("activeRecruiters", userRepository.countByRole(Role.ROLE_RECRUITER));
        stats.put("totalJobs", jobRepository.count());
        stats.put("approvedJobs", jobRepository.countByApprovedTrue());
        stats.put("totalApplications", applicationRepository.count());
        return stats;
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Transactional
    public User toggleUserActive(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setActive(!user.isActive());
        return userRepository.save(user);
    }

    public List<JobDto> getAllJobsForAdmin() {
        return jobRepository.findAll().stream()
                .map(jobService::convertToDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public JobDto approveJobPosting(Long jobId, boolean approve) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new RuntimeException("Job not found"));
        job.setApproved(approve);
        Job saved = jobRepository.save(job);
        return jobService.convertToDto(saved);
    }

    @Transactional
    public void deleteFakeJob(Long jobId) {
        jobRepository.deleteById(jobId);
    }

    /**
     * Lets an admin create a job posting directly from the Admin Dashboard.
     * The job is attributed to the admin's own account as the posting user.
     */
    @Transactional
    public JobDto createJobAsAdmin(Long adminId, JobDto dto) {
        return jobService.createJob(adminId, dto);
    }

    /**
     * Lets an admin edit ANY job posting on the platform (not just their own),
     * used by the "Manage Jobs" screen.
     */
    @Transactional
    public JobDto updateJobAsAdmin(Long jobId, JobDto dto) {
        return jobService.updateJobAdmin(jobId, dto);
    }

    public List<ApplicationDto> getAllApplications() {
        return applicationRepository.findAll().stream()
                .sorted(Comparator.comparing(a -> a.getId(), Comparator.reverseOrder()))
                .map(applicationService::convertToDto)
                .collect(Collectors.toList());
    }

    /**
     * Lets an admin change the status of any application on the platform
     * (Applied / Under Review / Shortlisted / Selected / Rejected), used by the
     * Applications tab on the Admin Dashboard.
     */
    @Transactional
    public ApplicationDto updateApplicationStatusAsAdmin(Long applicationId, String status) {
        return applicationService.updateApplicationStatus(applicationId, status);
    }

    /**
     * Permanently deletes a user account and all data linked to it.
     * Admin accounts can never be deleted this way (safety guard).
     */
    @Transactional
    public void deleteUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getRole() == Role.ROLE_ADMIN) {
            throw new RuntimeException("Admin accounts cannot be deleted");
        }

        // Remove any notifications tied to this user
        notificationRepository.deleteAll(notificationRepository.findByUserIdOrderByCreatedAtDesc(userId));

        if (user.getRole() == Role.ROLE_JOB_SEEKER) {
            // Remove interviews + applications submitted by this job seeker
            List<com.jobportal.model.Application> apps = applicationRepository.findByJobSeekerId(userId);
            for (com.jobportal.model.Application app : apps) {
                interviewRepository.findByApplicationId(app.getId()).ifPresent(interviewRepository::delete);
            }
            applicationRepository.deleteAll(apps);
            jobSeekerProfileRepository.findByUserId(userId).ifPresent(jobSeekerProfileRepository::delete);

        } else if (user.getRole() == Role.ROLE_RECRUITER) {
            // Remove every job posted by this recruiter, along with its applications/interviews
            List<Job> jobs = jobRepository.findByRecruiterId(userId);
            for (Job job : jobs) {
                List<com.jobportal.model.Application> apps = applicationRepository.findByJobId(job.getId());
                for (com.jobportal.model.Application app : apps) {
                    interviewRepository.findByApplicationId(app.getId()).ifPresent(interviewRepository::delete);
                }
                applicationRepository.deleteAll(apps);
            }
            jobRepository.deleteAll(jobs);
            recruiterProfileRepository.findByUserId(userId).ifPresent(recruiterProfileRepository::delete);
        }

        userRepository.delete(user);
    }
}
