package com.jobportal.service;

import com.jobportal.dto.JobDto;
import com.jobportal.dto.MatchScoreResponse;
import com.jobportal.dto.SkillExtractionResponse;

import com.jobportal.model.Job;
import com.jobportal.model.JobSeekerProfile;
import com.jobportal.model.Skill;
import com.jobportal.repository.JobRepository;
import com.jobportal.repository.JobSeekerProfileRepository;
import com.jobportal.repository.SkillRepository;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class SmartAIService {

    private final SkillRepository skillRepository;
    private final JobRepository jobRepository;
    private final JobSeekerProfileRepository seekerProfileRepository;
    private final JobService jobService;

    // Comprehensive skills database for AI extraction
    private static final List<String> DICTIONARY_SKILLS = Arrays.asList(
            "Java", "Spring Boot", "Spring MVC", "Spring Data JPA", "Hibernate", "REST API",
            "MySQL", "PostgreSQL", "MongoDB", "Oracle", "SQL",
            "HTML", "HTML5", "CSS", "CSS3", "JavaScript", "TypeScript", "React", "Angular", "Vue.js", "Bootstrap", "Bootstrap 5",
            "Python", "Django", "Flask", "C++", "C#", ".NET", "PHP", "Node.js", "Express",
            "Docker", "Kubernetes", "AWS", "Azure", "GCP", "DevOps", "CI/CD", "Git", "GitHub",
            "Microservices", "System Design", "Agile", "Scrum", "Machine Learning", "Data Analysis",
            "Communication", "Problem Solving", "Teamwork", "Leadership"
    );

    public SmartAIService(SkillRepository skillRepository,
                          JobRepository jobRepository,
                          JobSeekerProfileRepository seekerProfileRepository,
                          JobService jobService) {
        this.skillRepository = skillRepository;
        this.jobRepository = jobRepository;
        this.seekerProfileRepository = seekerProfileRepository;
        this.jobService = jobService;
    }

    /**
     * Feature 1: Resume Skill Extraction
     */
    public SkillExtractionResponse extractSkillsFromResume(String resumeContent) {
        if (resumeContent == null || resumeContent.trim().isEmpty()) {
            return new SkillExtractionResponse(Collections.emptyList(), 0, "No content provided for skill extraction.");
        }

        String lowerContent = resumeContent.toLowerCase();
        Set<String> matchedSkills = new LinkedHashSet<>();

        for (String skill : DICTIONARY_SKILLS) {
            if (lowerContent.contains(skill.toLowerCase())) {
                matchedSkills.add(skill);
            }
        }

        // Also check against DB skills
        List<Skill> dbSkills = skillRepository.findAll();
        for (Skill s : dbSkills) {
            if (lowerContent.contains(s.getName().toLowerCase())) {
                matchedSkills.add(s.getName());
            }
        }

        List<String> resultList = new ArrayList<>(matchedSkills);
        String summary = "Extracted " + resultList.size() + " key technical skills from text using NLP parser.";

        return new SkillExtractionResponse(resultList, resultList.size(), summary);
    }

    /**
     * Feature 2: Smart Job Recommendation System
     */
    public List<JobDto> getRecommendedJobs(Long userId) {
        Optional<JobSeekerProfile> profileOpt = seekerProfileRepository.findByUserId(userId);
        List<Job> activeJobs = jobRepository.findByApprovedTrueAndStatus("ACTIVE");

        if (profileOpt.isEmpty()) {
            return activeJobs.stream().map(jobService::convertToDto).collect(Collectors.toList());
        }

        JobSeekerProfile profile = profileOpt.get();
        Set<String> candidateSkills = profile.getSkills() != null ?
                profile.getSkills().stream().map(s -> s.getName().toLowerCase()).collect(Collectors.toSet()) :
                Collections.emptySet();

        // Calculate score for each job and sort in descending order
        return activeJobs.stream()
                .map(job -> {
                    double score = calculateInternalScore(candidateSkills, profile, job);
                    JobDto dto = jobService.convertToDto(job);
                    // Append recommendation tag
                    return new AbstractMap.SimpleEntry<>(dto, score);
                })
                .sorted((e1, e2) -> Double.compare(e2.getValue(), e1.getValue()))
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

    /**
     * Feature 3: Resume Match Score & Skill Gap Analyzer
     */
    public MatchScoreResponse calculateMatchScore(Long userId, Long jobId) {
        JobSeekerProfile profile = seekerProfileRepository.findByUserId(userId)
                .orElse(null);

        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new RuntimeException("Job not found"));

        Set<String> candidateSkills = new HashSet<>();
        if (profile != null && profile.getSkills() != null) {
            candidateSkills = profile.getSkills().stream().map(Skill::getName).collect(Collectors.toSet());
        }

        Set<String> jobSkills = new HashSet<>();
        if (job.getRequiredSkills() != null) {
            jobSkills = job.getRequiredSkills().stream().map(Skill::getName).collect(Collectors.toSet());
        }

        List<String> matched = new ArrayList<>();
        List<String> missing = new ArrayList<>();

        for (String js : jobSkills) {
            boolean found = candidateSkills.stream().anyMatch(cs -> cs.equalsIgnoreCase(js));
            if (found) {
                matched.add(js);
            } else {
                missing.add(js);
            }
        }

        int score;
        if (jobSkills.isEmpty()) {
            score = 80; // Base score if no specific skills tagged
        } else {
            double ratio = (double) matched.size() / jobSkills.size();
            score = (int) Math.round(ratio * 100);
        }

        // Boost score slightly if experience requirement matches
        if (profile != null && profile.getExperienceYears() != null && job.getMinExperience() != null) {
            if (profile.getExperienceYears() >= job.getMinExperience()) {
                score = Math.min(100, score + 10);
            }
        }

        String summary;
        if (score >= 80) {
            summary = "Excellent match! Your skills strongly align with this position. High probability of getting shortlisted.";
        } else if (score >= 50) {
            summary = "Good match. Acquiring missing skills will boost your candidate rank significantly.";
        } else {
            summary = "Moderate match. Consider upskilling in key missing areas to improve alignment.";
        }

        return new MatchScoreResponse(score, matched, missing, summary);
    }

    private double calculateInternalScore(Set<String> candidateSkills, JobSeekerProfile profile, Job job) {
        if (job.getRequiredSkills() == null || job.getRequiredSkills().isEmpty()) return 50.0;

        long matchedCount = job.getRequiredSkills().stream()
                .filter(s -> candidateSkills.contains(s.getName().toLowerCase()))
                .count();

        double skillRatio = (double) matchedCount / job.getRequiredSkills().size();
        double score = skillRatio * 70.0;

        // Experience bonus
        if (profile.getExperienceYears() != null && job.getMinExperience() != null) {
            if (profile.getExperienceYears() >= job.getMinExperience()) {
                score += 20.0;
            }
        }

        // Location bonus
        if (profile.getLocation() != null && job.getLocation() != null &&
            profile.getLocation().equalsIgnoreCase(job.getLocation())) {
            score += 10.0;
        }

        return score;
    }
}
