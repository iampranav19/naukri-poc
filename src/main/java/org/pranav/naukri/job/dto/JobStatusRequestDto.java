package org.pranav.naukri.job.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record JobStatusRequestDto(
        @NotBlank(message = "Status is required")
        @Pattern(regexp = "ACTIVE|CLOSED|DRAFT", message = "Status must be one of: ACTIVE, CLOSED, DRAFT")
        String status
) {
}
