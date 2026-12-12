package org.pranav.naukri.application.service;

import lombok.RequiredArgsConstructor;
import org.pranav.naukri.application.dto.MyApplicationDto;
import org.pranav.naukri.application.entity.JobApplication;
import org.pranav.naukri.application.repository.JobApplicationRepository;
import org.pranav.naukri.auth.repository.JobPortalUserRepository;
import org.pranav.naukri.common.exception.ConflictException;
import org.pranav.naukri.common.exception.ResourceNotFoundException;
import org.pranav.naukri.job.entity.Job;
import org.pranav.naukri.job.exception.JobNotFoundException;
import org.pranav.naukri.job.repository.JobRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

/**
 * The job seeker's side of applications: apply, withdraw, and see their own applications.
 * Keeps Job.applicationsCount in step with the applications that exist.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class JobSeekerApplicationService {

    private static final String ACTIVE = "ACTIVE";

    private final JobApplicationRepository applicationRepository;
    private final JobRepository jobRepository;
    private final JobPortalUserRepository userRepository;

    /** Only ACTIVE jobs whose deadline has not passed accept applications, and only once per user. */
    @Transactional
    public MyApplicationDto apply(Long userId, Long jobId, String coverLetter) {
        Job job = jobRepository.findById(jobId).orElseThrow(() -> new JobNotFoundException(jobId));
        if (!ACTIVE.equals(job.getStatus())) {
            throw new ConflictException("This job is not accepting applications");
        }
        if (job.getApplicationDeadline() != null && job.getApplicationDeadline().isBefore(Instant.now())) {
            throw new ConflictException("The application deadline for this job has passed");
        }
        if (applicationRepository.existsByJobIdAndUserId(jobId, userId)) {
            throw alreadyApplied();
        }

        JobApplication application = new JobApplication();
        application.setJob(job);
        application.setUser(userRepository.getReferenceById(userId));
        application.setCoverLetter(coverLetter == null || coverLetter.isBlank() ? null : coverLetter.trim());
        try {
            // Flush now so a concurrent duplicate fails here, on the unique (job_id, user_id) constraint.
            applicationRepository.saveAndFlush(application);
        } catch (DataIntegrityViolationException ex) {
            throw alreadyApplied();
        }
        job.setApplicationsCount(currentCount(job) + 1);
        return MyApplicationDto.from(application);
    }

    /** By job id, as the UI withdraws from a job's page. Not once the employer has hired or rejected. */
    @Transactional
    public void withdraw(Long userId, Long jobId) {
        JobApplication application = applicationRepository.findByJobIdAndUserId(jobId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Job application", "job id", jobId));
        if (application.isDecided()) {
            throw new ConflictException("The employer has already marked this application as " + application.getStatus()
                    + ", so it can no longer be withdrawn");
        }
        Job job = application.getJob();
        applicationRepository.delete(application);
        job.setApplicationsCount(Math.max(0, currentCount(job) - 1));
    }

    /** Newest first. */
    public List<MyApplicationDto> getMyApplications(Long userId) {
        return applicationRepository.findByUserIdOrderByAppliedAtDesc(userId).stream()
                .map(MyApplicationDto::from)
                .toList();
    }

    public List<Long> getAppliedJobIds(Long userId) {
        return applicationRepository.findJobIdsByUserId(userId);
    }

    public boolean hasApplied(Long userId, Long jobId) {
        return applicationRepository.existsByJobIdAndUserId(jobId, userId);
    }

    private static int currentCount(Job job) {
        return job.getApplicationsCount() == null ? 0 : job.getApplicationsCount();
    }

    private static ConflictException alreadyApplied() {
        return new ConflictException("You have already applied for this job");
    }
}
