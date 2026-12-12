package org.pranav.naukri.profile.dto;

import org.pranav.naukri.profile.entity.JobSeekerProfile;

import java.util.Base64;

/**
 * An applicant's profile as the employer's Applicants page reads it (application.userProfile).
 * The picture and resume are Base64 strings, which the page turns into data: URLs.
 */
public record ApplicantProfileDto(
        String jobTitle,
        String location,
        String experienceLevel,
        String professionalBio,
        String portfolioWebsite,
        String profilePicture,
        String profilePictureType,
        String resume,
        String resumeName,
        String resumeType
) {

    public static ApplicantProfileDto from(JobSeekerProfile profile) {
        return new ApplicantProfileDto(profile.getJobTitle(), profile.getLocation(), profile.getExperienceLevel(),
                profile.getProfessionalBio(), profile.getPortfolioWebsite(),
                base64(profile.getProfilePicture()), profile.getProfilePictureType(),
                base64(profile.getResume()), profile.getResumeName(), profile.getResumeType());
    }

    private static String base64(byte[] bytes) {
        return bytes == null ? null : Base64.getEncoder().encodeToString(bytes);
    }
}
