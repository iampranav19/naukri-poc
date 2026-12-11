package org.pranav.naukri.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Body of PATCH /job-applications/{id}/status. notes is optional; when not blank, it replaces the stored notes. */
public record ApplicationStatusRequestDto(
        @NotBlank(message = "Status is required")
        @Pattern(regexp = "Applied|In Review|Interview|Hired|Rejected",
                message = "Status must be one of: Applied, In Review, Interview, Hired, Rejected")
        String status,

        @Size(max = 2000, message = "Notes must be at most 2000 characters")
        String notes
) {
}
