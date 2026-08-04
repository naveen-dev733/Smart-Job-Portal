package com.jobportal.service;

import com.jobportal.dto.JobDto;
import com.jobportal.model.Job;
import com.jobportal.model.Skill;
import com.jobportal.model.User;
import com.jobportal.repository.JobRepository;
import com.jobportal.repository.SkillRepository;
import com.jobportal.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class JobService {

    private final JobRepository jobRepository;
    private final UserRepository userRepository;
    private final SkillRepository skillRepository;

    public JobService(JobRepository jobRepository, UserRepository userRepository, SkillRepository skillRepository) {
        this.jobRepository = jobRepository;
        this.userRepository = userRepository;
        this.skillRepository = skillRepository;
    }

    public List<JobDto> getAllApprovedJobs() {
        return jobRepository.findByApprovedTrueAndStatus("ACTIVE").stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public List<JobDto> searchJobs(String title, String location, String jobType, Integer minExp) {
        return jobRepository.searchJobs(
                (title != null && !title.isBlank()) ? title : null,
                (location != null && !location.isBlank()) ? location : null,
                (jobType != null && !jobType.isBlank()) ? jobType : null,
                minExp
        ).stream().map(this::convertToDto).collect(Collectors.toList());
    }

    public JobDto getJobById(Long id) {
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Job posting not found with ID: " + id));
        return convertToDto(job);
    }

    public List<JobDto> getJobsByRecruiter(Long recruiterId) {
        return jobRepository.findByRecruiterId(recruiterId).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public JobDto createJob(Long recruiterId, JobDto dto) {
        User recruiter = userRepository.findById(recruiterId)
                .orElseThrow(() -> new RuntimeException("Recruiter user not found"));

        Job job = new Job();
        job.setRecruiter(recruiter);
        job.setTitle(dto.getTitle());
        job.setDescription(dto.getDescription());
        job.setCompanyName(dto.getCompanyName() != null ? dto.getCompanyName() : "Tech Hiring");
        job.setLocation(dto.getLocation());
        job.setSalaryRange(dto.getSalaryRange());
        job.setMinExperience(dto.getMinExperience() != null ? dto.getMinExperience() : 0);
        job.setJobType(dto.getJobType() != null ? dto.getJobType() : "Full-time");
        job.setOpenings(dto.getOpenings() != null ? dto.getOpenings() : 1);
        job.setDeadline(dto.getDeadline());
        job.setApproved(true); // Default active/approved for seamless testing
        job.setStatus("ACTIVE");

        if (dto.getRequiredSkills() != null) {
            Set<Skill> skills = new HashSet<>();
            for (String sName : dto.getRequiredSkills()) {
                if (sName == null || sName.trim().isEmpty()) continue;
                String trimmed = sName.trim();
                Skill skill = skillRepository.findByNameIgnoreCase(trimmed)
                        .orElseGet(() -> skillRepository.save(new Skill(trimmed, "Technical")));
                skills.add(skill);
            }
            job.setRequiredSkills(skills);
        }

        Job savedJob = jobRepository.save(job);
        return convertToDto(savedJob);
    }

    @Transactional
    public JobDto updateJob(Long jobId, Long recruiterId, JobDto dto) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new RuntimeException("Job not found"));

        if (!job.getRecruiter().getId().equals(recruiterId)) {
            throw new RuntimeException("Unauthorized: You do not own this job posting!");
        }

        job.setTitle(dto.getTitle());
        job.setDescription(dto.getDescription());
        if (dto.getCompanyName() != null) job.setCompanyName(dto.getCompanyName());
        job.setLocation(dto.getLocation());
        job.setSalaryRange(dto.getSalaryRange());
        job.setMinExperience(dto.getMinExperience());
        job.setJobType(dto.getJobType());
        if (dto.getOpenings() != null) job.setOpenings(dto.getOpenings());
        job.setDeadline(dto.getDeadline());

        if (dto.getRequiredSkills() != null) {
            Set<Skill> skills = new HashSet<>();
            for (String sName : dto.getRequiredSkills()) {
                if (sName == null || sName.trim().isEmpty()) continue;
                String trimmed = sName.trim();
                Skill skill = skillRepository.findByNameIgnoreCase(trimmed)
                        .orElseGet(() -> skillRepository.save(new Skill(trimmed, "Technical")));
                skills.add(skill);
            }
            job.setRequiredSkills(skills);
        }

        Job updated = jobRepository.save(job);
        return convertToDto(updated);
    }

    /**
     * Admin variant of updateJob — bypasses the "recruiter owns this job" check
     * so an admin can edit/manage any job posting on the platform.
     */
    @Transactional
    public JobDto updateJobAdmin(Long jobId, JobDto dto) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new RuntimeException("Job not found"));

        if (dto.getTitle() != null) job.setTitle(dto.getTitle());
        if (dto.getDescription() != null) job.setDescription(dto.getDescription());
        if (dto.getCompanyName() != null) job.setCompanyName(dto.getCompanyName());
        if (dto.getLocation() != null) job.setLocation(dto.getLocation());
        if (dto.getSalaryRange() != null) job.setSalaryRange(dto.getSalaryRange());
        if (dto.getMinExperience() != null) job.setMinExperience(dto.getMinExperience());
        if (dto.getJobType() != null) job.setJobType(dto.getJobType());
        if (dto.getOpenings() != null) job.setOpenings(dto.getOpenings());
        if (dto.getDeadline() != null) job.setDeadline(dto.getDeadline());
        if (dto.getStatus() != null) job.setStatus(dto.getStatus());

        if (dto.getRequiredSkills() != null) {
            Set<Skill> skills = new HashSet<>();
            for (String sName : dto.getRequiredSkills()) {
                if (sName == null || sName.trim().isEmpty()) continue;
                String trimmed = sName.trim();
                Skill skill = skillRepository.findByNameIgnoreCase(trimmed)
                        .orElseGet(() -> skillRepository.save(new Skill(trimmed, "Technical")));
                skills.add(skill);
            }
            job.setRequiredSkills(skills);
        }

        Job updated = jobRepository.save(job);
        return convertToDto(updated);
    }

    @Transactional
    public void deleteJob(Long jobId, Long recruiterId) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new RuntimeException("Job not found"));

        if (!job.getRecruiter().getId().equals(recruiterId)) {
            throw new RuntimeException("Unauthorized: You do not own this job posting!");
        }

        jobRepository.delete(job);
    }

    public JobDto convertToDto(Job job) {
        JobDto dto = new JobDto();
        dto.setId(job.getId());
        dto.setRecruiterId(job.getRecruiter().getId());
        dto.setTitle(job.getTitle());
        dto.setDescription(job.getDescription());
        dto.setCompanyName(job.getCompanyName());
        dto.setLocation(job.getLocation());
        dto.setSalaryRange(job.getSalaryRange());
        dto.setMinExperience(job.getMinExperience());
        dto.setJobType(job.getJobType());
        dto.setOpenings(job.getOpenings());
        dto.setDeadline(job.getDeadline());
        dto.setApproved(job.isApproved());
        dto.setStatus(job.getStatus());

        if (job.getPostedDate() != null) {
            dto.setPostedDate(job.getPostedDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
        }

        if (job.getRequiredSkills() != null) {
            dto.setRequiredSkills(job.getRequiredSkills().stream().map(Skill::getName).collect(Collectors.toSet()));
        } else {
            dto.setRequiredSkills(new HashSet<>());
        }

        return dto;
    }
}
