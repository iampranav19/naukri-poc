package org.pranav.naukri.application.repository;

import org.pranav.naukri.application.entity.JobApplication;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {

    /** Applicant and job loaded in the same query: the DTO shows both. */
    @EntityGraph(attributePaths = {"user", "job"})
    List<JobApplication> findByJobIdOrderByAppliedAtDesc(Long jobId);

    @EntityGraph(attributePaths = {"user", "job"})
    List<JobApplication> findByJobCompanyIdOrderByAppliedAtDesc(Long companyId);

    @EntityGraph(attributePaths = {"user", "job"})
    Optional<JobApplication> findByIdAndJobCompanyId(Long id, Long companyId);
}
