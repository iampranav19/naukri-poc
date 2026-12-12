package org.pranav.naukri.savedjob.dto;

import org.pranav.naukri.job.dto.JobWithCompanyDto;
import org.pranav.naukri.savedjob.entity.SavedJob;

import java.time.Instant;

/** A saved job: the job with its company, and when it was saved. */
public record SavedJobDto(
        Long id,
        JobWithCompanyDto job,
        Instant savedAt
) {

    /** Call inside a transaction, or with job and job.company fetched. */
    public static SavedJobDto from(SavedJob savedJob) {
        return new SavedJobDto(
                savedJob.getId(),
                JobWithCompanyDto.from(savedJob.getJob(), savedJob.getJob().getCompany()),
                savedJob.getSavedAt());
    }
}
