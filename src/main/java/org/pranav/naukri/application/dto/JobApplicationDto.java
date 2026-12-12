package org.pranav.naukri.application.dto;

import org.pranav.naukri.application.entity.JobApplication;
import org.pranav.naukri.auth.entity.JobPortalUser;
import org.pranav.naukri.job.entity.Job;
import org.pranav.naukri.profile.dto.ApplicantProfileDto;
import org.pranav.naukri.profile.entity.JobSeekerProfile;

import java.time.Instant;

/** An application as the employer sees it: the applicant's contact details and profile, plus the employer's notes. */
public record JobApplicationDto(
        Long id,
        Long jobId,
        String jobTitle,
        Long userId,
        String userName,
        String userEmail,
        String userMobileNumber,
        String coverLetter,
        String status,
        String notes,
        Instant appliedAt,
        Instant updatedAt,
        ApplicantProfileDto userProfile
) {

    /** Call inside a transaction, or with user and job fetched: reads both. profile may be null. */
    public static JobApplicationDto from(JobApplication application, JobSeekerProfile profile) {
        JobPortalUser user = application.getUser();
        Job job = application.getJob();
        return new JobApplicationDto(
                application.getId(),
                job.getId(),
                job.getTitle(),
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getMobileNumber(),
                application.getCoverLetter(),
                application.getStatus(),
                application.getNotes(),
                application.getAppliedAt(),
                application.getUpdatedAt(),
                profile == null ? null : ApplicantProfileDto.from(profile)
        );
    }
}
