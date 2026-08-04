package com.jobportal.repository;

import com.jobportal.model.Application;
import com.jobportal.model.Interview;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface InterviewRepository extends JpaRepository<Interview, Long> {
    Optional<Interview> findByApplication(Application application);
    Optional<Interview> findByApplicationId(Long applicationId);
}
