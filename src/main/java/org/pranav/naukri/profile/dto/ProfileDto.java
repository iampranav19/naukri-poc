package org.pranav.naukri.profile.dto;

import org.pranav.naukri.profile.entity.JobSeekerProfile;

import java.time.Instant;

/** The profile without the file bytes: those are served by GET /profile/picture and /profile/resume. */
public record ProfileDto(
        Long id,
        String jobTitle,
        String location,
        String experienceLevel,
        String professionalBio,
        String portfolioWebsite,
        String profilePictureName,
        String profilePictureType,
        String resumeName,
        String resumeType,
        boolean complete,
        Instant updatedAt
) {

    public static ProfileDto from(JobSeekerProfile profile) {
        return new ProfileDto(profile.getId(), profile.getJobTitle(), profile.getLocation(),
                profile.getExperienceLevel(), profile.getProfessionalBio(), profile.getPortfolioWebsite(),
                profile.getProfilePictureName(), profile.getProfilePictureType(),
                profile.getResumeName(), profile.getResumeType(), profile.isComplete(),
                profile.getUpdatedAt() != null ? profile.getUpdatedAt() : profile.getCreatedAt());
    }
}
