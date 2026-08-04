package com.jobportal.service;

import com.jobportal.dto.JobSeekerProfileDto;
import com.jobportal.dto.RecruiterProfileDto;
import com.jobportal.model.*;
import com.jobportal.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ProfileService {

    private final JobSeekerProfileRepository seekerRepository;
    private final RecruiterProfileRepository recruiterRepository;
    private final UserRepository userRepository;
    private final SkillRepository skillRepository;

    public ProfileService(JobSeekerProfileRepository seekerRepository,
                          RecruiterProfileRepository recruiterRepository,
                          UserRepository userRepository,
                          SkillRepository skillRepository) {
        this.seekerRepository = seekerRepository;
        this.recruiterRepository = recruiterRepository;
        this.userRepository = userRepository;
        this.skillRepository = skillRepository;
    }

    public JobSeekerProfileDto getJobSeekerProfile(Long userId) {
        JobSeekerProfile profile = seekerRepository.findByUserId(userId)
                .orElseGet(() -> {
                    User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));
                    JobSeekerProfile p = new JobSeekerProfile(user);
                    return seekerRepository.save(p);
                });

        JobSeekerProfileDto dto = new JobSeekerProfileDto();
        dto.setUserId(profile.getUser().getId());
        dto.setFullName(profile.getUser().getFullName());
        dto.setEmail(profile.getUser().getEmail());
        dto.setPhone(profile.getUser().getPhone());
        dto.setDateOfBirth(profile.getDateOfBirth());
        dto.setGender(profile.getGender());
        dto.setLocation(profile.getLocation());
        dto.setProfilePicture(profile.getProfilePicture());
        dto.setResumeUrl(profile.getResumeUrl());
        dto.setExperienceYears(profile.getExperienceYears());
        dto.setEducation(profile.getEducation());
        dto.setSummary(profile.getSummary());
        dto.setCertifications(profile.getCertifications());
        dto.setLinkedIn(profile.getLinkedIn());
        dto.setGitHub(profile.getGitHub());

        if (profile.getSkills() != null) {
            dto.setSkills(profile.getSkills().stream().map(Skill::getName).collect(Collectors.toSet()));
        } else {
            dto.setSkills(new HashSet<>());
        }

        return dto;
    }

    @Transactional
    public JobSeekerProfileDto updateJobSeekerProfile(Long userId, JobSeekerProfileDto dto) {
        JobSeekerProfile profile = seekerRepository.findByUserId(userId)
                .orElseGet(() -> {
                    User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));
                    return new JobSeekerProfile(user);
                });

        User user = profile.getUser();
        if (dto.getFullName() != null) user.setFullName(dto.getFullName());
        if (dto.getPhone() != null) user.setPhone(dto.getPhone());
        userRepository.save(user);

        profile.setDateOfBirth(dto.getDateOfBirth());
        profile.setGender(dto.getGender());
        profile.setLocation(dto.getLocation());
        if (dto.getProfilePicture() != null) profile.setProfilePicture(dto.getProfilePicture());
        if (dto.getResumeUrl() != null) profile.setResumeUrl(dto.getResumeUrl());
        profile.setExperienceYears(dto.getExperienceYears());
        profile.setEducation(dto.getEducation());
        profile.setSummary(dto.getSummary());
        profile.setCertifications(dto.getCertifications());
        profile.setLinkedIn(dto.getLinkedIn());
        profile.setGitHub(dto.getGitHub());

        if (dto.getSkills() != null) {
            Set<Skill> skillEntities = new HashSet<>();
            for (String skillName : dto.getSkills()) {
                if (skillName == null || skillName.trim().isEmpty()) continue;
                String trimmed = skillName.trim();
                Skill skill = skillRepository.findByNameIgnoreCase(trimmed)
                        .orElseGet(() -> skillRepository.save(new Skill(trimmed, "General")));
                skillEntities.add(skill);
            }
            profile.setSkills(skillEntities);
        }

        seekerRepository.save(profile);
        return getJobSeekerProfile(userId);
    }

    public RecruiterProfileDto getRecruiterProfile(Long userId) {
        RecruiterProfile profile = recruiterRepository.findByUserId(userId)
                .orElseGet(() -> {
                    User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));
                    RecruiterProfile p = new RecruiterProfile(user, "Tech Company");
                    return recruiterRepository.save(p);
                });

        RecruiterProfileDto dto = new RecruiterProfileDto();
        dto.setUserId(profile.getUser().getId());
        dto.setFullName(profile.getUser().getFullName());
        dto.setEmail(profile.getUser().getEmail());
        dto.setPhone(profile.getUser().getPhone());
        dto.setCompanyName(profile.getCompanyName());
        dto.setCompanyLogo(profile.getCompanyLogo());
        dto.setWebsite(profile.getWebsite());
        dto.setIndustry(profile.getIndustry());
        dto.setLocation(profile.getLocation());
        dto.setDescription(profile.getDescription());
        dto.setContactDetails(profile.getContactDetails());

        return dto;
    }

    @Transactional
    public RecruiterProfileDto updateRecruiterProfile(Long userId, RecruiterProfileDto dto) {
        RecruiterProfile profile = recruiterRepository.findByUserId(userId)
                .orElseGet(() -> {
                    User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));
                    return new RecruiterProfile(user, dto.getCompanyName());
                });

        User user = profile.getUser();
        if (dto.getFullName() != null) user.setFullName(dto.getFullName());
        if (dto.getPhone() != null) user.setPhone(dto.getPhone());
        userRepository.save(user);

        if (dto.getCompanyName() != null) profile.setCompanyName(dto.getCompanyName());
        profile.setCompanyLogo(dto.getCompanyLogo());
        profile.setWebsite(dto.getWebsite());
        profile.setIndustry(dto.getIndustry());
        profile.setLocation(dto.getLocation());
        profile.setDescription(dto.getDescription());
        profile.setContactDetails(dto.getContactDetails());

        recruiterRepository.save(profile);
        return getRecruiterProfile(userId);
    }
}
