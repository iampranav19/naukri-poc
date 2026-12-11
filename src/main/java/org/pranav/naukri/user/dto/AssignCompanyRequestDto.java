package org.pranav.naukri.user.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record AssignCompanyRequestDto(
        @NotNull(message = "Company id is required")
        @Positive(message = "Company id must be a positive number")
        Long companyId
) {
}
