package com.jobportal.repository;

import com.jobportal.model.Job;
import com.jobportal.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface JobRepository extends JpaRepository<Job, Long> {
    List<Job> findByRecruiter(User recruiter);
    List<Job> findByRecruiterId(Long recruiterId);
    List<Job> findByApprovedTrueAndStatus(String status);

    @Query("SELECT j FROM Job j WHERE j.approved = true AND j.status = 'ACTIVE' AND " +
           "(:title IS NULL OR LOWER(j.title) LIKE LOWER(CONCAT('%', :title, '%'))) AND " +
           "(:location IS NULL OR LOWER(j.location) LIKE LOWER(CONCAT('%', :location, '%'))) AND " +
           "(:jobType IS NULL OR j.jobType = :jobType) AND " +
           "(:minExp IS NULL OR j.minExperience <= :minExp)")
    List<Job> searchJobs(
        @Param("title") String title,
        @Param("location") String location,
        @Param("jobType") String jobType,
        @Param("minExp") Integer minExp
    );

    long countByApprovedTrue();
}
