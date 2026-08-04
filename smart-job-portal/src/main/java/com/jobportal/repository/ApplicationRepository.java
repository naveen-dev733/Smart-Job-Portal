package com.jobportal.repository;

import com.jobportal.model.Application;
import com.jobportal.model.Job;
import com.jobportal.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ApplicationRepository extends JpaRepository<Application, Long> {
    List<Application> findByJobSeeker(User jobSeeker);
    List<Application> findByJobSeekerId(Long jobSeekerId);
    List<Application> findByJob(Job job);
    List<Application> findByJobId(Long jobId);
    Optional<Application> findByJobAndJobSeeker(Job job, User jobSeeker);
    boolean existsByJobIdAndJobSeekerId(Long jobId, Long jobSeekerId);
}
