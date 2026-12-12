package org.pranav.naukri.profile.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** The "profile" part of POST /profile, sent by the UI as a JSON string inside multipart/form-data. */
public record ProfileRequestDto(

        @NotBlank(message = "Job title is required")
        @Size(max = 100, message = "Job title must be at most 100 characters")
        String jobTitle,

        @NotBlank(message = "Location is required")
        @Size(max = 100, message = "Location must be at most 100 characters")
        String location,

        @NotBlank(message = "Experience level is required")
        @Pattern(regexp = "Entry Level|Mid Level|Senior Level|Lead Level",
                message = "Experience level must be one of: Entry Level, Mid Level, Senior Level, Lead Level")
        String experienceLevel,

        @NotBlank(message = "Professional bio is required")
        @Size(max = 5000, message = "Professional bio must be at most 5000 characters")
        String professionalBio,

        @Size(max = 500, message = "Portfolio website must be at most 500 characters")
        @Pattern(regexp = "^$|^https?://\\S+$", message = "Portfolio website must start with http:// or https://")
        String portfolioWebsite
) {
}
