package org.pranav.naukri.application.dto;

import org.pranav.naukri.application.entity.JobApplication;
import org.pranav.naukri.job.dto.JobWithCompanyDto;

import java.time.Instant;

/** An application as the applicant sees it: the job and its company, never the employer's notes. */
public record MyApplicationDto(
        Long id,
        JobWithCompanyDto job,
        String status,
        String coverLetter,
        Instant appliedAt
) {

    /** Call inside a transaction, or with job and job.company fetched. */
    public static MyApplicationDto from(JobApplication application) {
        return new MyApplicationDto(
                application.getId(),
                JobWithCompanyDto.from(application.getJob(), application.getJob().getCompany()),
                application.getStatus(),
                application.getCoverLetter(),
                application.getAppliedAt());
    }
}
