package org.pranav.naukri.application.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/** Body of POST /job-applications. */
public record ApplyRequestDto(
        @NotNull(message = "Job id is required")
        @Positive(message = "Job id must be a positive number")
        Long jobId,

        @Size(max = 5000, message = "Cover letter must be at most 5000 characters")
        String coverLetter
) {
}
