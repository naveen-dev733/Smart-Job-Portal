package com.jobportal.service;

import com.jobportal.config.JwtUtils;
import com.jobportal.dto.AuthRequest;
import com.jobportal.dto.AuthResponse;
import com.jobportal.dto.RegisterRequest;
import com.jobportal.model.JobSeekerProfile;
import com.jobportal.model.RecruiterProfile;
import com.jobportal.model.Role;
import com.jobportal.model.User;
import com.jobportal.repository.JobSeekerProfileRepository;
import com.jobportal.repository.RecruiterProfileRepository;
import com.jobportal.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final JobSeekerProfileRepository seekerProfileRepository;
    private final RecruiterProfileRepository recruiterProfileRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;

    public AuthService(UserRepository userRepository,
                       JobSeekerProfileRepository seekerProfileRepository,
                       RecruiterProfileRepository recruiterProfileRepository,
                       PasswordEncoder passwordEncoder,
                       JwtUtils jwtUtils) {
        this.userRepository = userRepository;
        this.seekerProfileRepository = seekerProfileRepository;
        this.recruiterProfileRepository = recruiterProfileRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtils = jwtUtils;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Error: Email is already registered!");
        }

        Role role = Role.ROLE_JOB_SEEKER;
        if (request.getRole() != null) {
            if (request.getRole().equalsIgnoreCase("RECRUITER") || request.getRole().equalsIgnoreCase("ROLE_RECRUITER")) {
                role = Role.ROLE_RECRUITER;
            } else if (request.getRole().equalsIgnoreCase("ADMIN") || request.getRole().equalsIgnoreCase("ROLE_ADMIN")) {
                role = Role.ROLE_ADMIN;
            }
        }

        User user = new User(
                request.getEmail(),
                passwordEncoder.encode(request.getPassword()),
                request.getFullName(),
                request.getPhone(),
                role
        );

        User savedUser = userRepository.save(user);

        // Initialize user profiles according to role
        if (role == Role.ROLE_JOB_SEEKER) {
            JobSeekerProfile profile = new JobSeekerProfile(savedUser);
            profile.setSummary("Passionate professional looking for new career opportunities.");
            seekerProfileRepository.save(profile);
        } else if (role == Role.ROLE_RECRUITER) {
            String company = request.getCompanyName() != null ? request.getCompanyName() : "Tech Solutions Inc.";
            RecruiterProfile profile = new RecruiterProfile(savedUser, company);
            recruiterProfileRepository.save(profile);
        }

        String token = jwtUtils.generateToken(savedUser.getEmail(), savedUser.getRole().name(), savedUser.getId());
        return new AuthResponse(token, savedUser.getId(), savedUser.getEmail(), savedUser.getFullName(), savedUser.getRole().name());
    }

    public AuthResponse login(AuthRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Invalid email or password!"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid email or password!");
        }

        if (!user.isActive()) {
            throw new RuntimeException("Account is disabled. Please contact administrator.");
        }

        String token = jwtUtils.generateToken(user.getEmail(), user.getRole().name(), user.getId());
        return new AuthResponse(token, user.getId(), user.getEmail(), user.getFullName(), user.getRole().name());
    }
}
