package org.pranav.naukri.savedjob.service;

import lombok.RequiredArgsConstructor;
import org.pranav.naukri.auth.repository.JobPortalUserRepository;
import org.pranav.naukri.common.exception.ConflictException;
import org.pranav.naukri.common.exception.ResourceNotFoundException;
import org.pranav.naukri.job.entity.Job;
import org.pranav.naukri.job.exception.JobNotFoundException;
import org.pranav.naukri.job.repository.JobRepository;
import org.pranav.naukri.savedjob.dto.SavedJobDto;
import org.pranav.naukri.savedjob.entity.SavedJob;
import org.pranav.naukri.savedjob.repository.SavedJobRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** The job seeker's saved (bookmarked) jobs, always for the logged-in user. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SavedJobService {

    private final SavedJobRepository savedJobRepository;
    private final JobRepository jobRepository;
    private final JobPortalUserRepository userRepository;

    /** Any existing job can be saved, once per user. */
    @Transactional
    public SavedJobDto save(Long userId, Long jobId) {
        Job job = jobRepository.findById(jobId).orElseThrow(() -> new JobNotFoundException(jobId));
        if (savedJobRepository.existsByJobIdAndUserId(jobId, userId)) {
            throw alreadySaved();
        }
        SavedJob savedJob = new SavedJob();
        savedJob.setJob(job);
        savedJob.setUser(userRepository.getReferenceById(userId));
        try {
            // Flush now so a concurrent duplicate fails here, on the unique (job_id, user_id) constraint.
            savedJobRepository.saveAndFlush(savedJob);
        } catch (DataIntegrityViolationException ex) {
            throw alreadySaved();
        }
        return SavedJobDto.from(savedJob);
    }

    @Transactional
    public void unsave(Long userId, Long jobId) {
        SavedJob savedJob = savedJobRepository.findByJobIdAndUserId(jobId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Saved job", "job id", jobId));
        savedJobRepository.delete(savedJob);
    }

    /** Newest first. */
    public List<SavedJobDto> getSavedJobs(Long userId) {
        return savedJobRepository.findByUserIdOrderBySavedAtDesc(userId).stream()
                .map(SavedJobDto::from)
                .toList();
    }

    public List<Long> getSavedJobIds(Long userId) {
        return savedJobRepository.findJobIdsByUserId(userId);
    }

    public boolean isSaved(Long userId, Long jobId) {
        return savedJobRepository.existsByJobIdAndUserId(jobId, userId);
    }

    private static ConflictException alreadySaved() {
        return new ConflictException("You have already saved this job");
    }
}
