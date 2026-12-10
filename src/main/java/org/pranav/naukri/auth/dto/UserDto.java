package org.pranav.naukri.auth.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import org.pranav.naukri.auth.entity.JobPortalUser;

import java.time.Instant;

/** A user as the API shows it: never includes the password hash. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record UserDto(
        Long userId,
        String name,
        String email,
        String mobileNumber,
        String role,
        Long companyId,
        Instant createdAt
) {

    public static UserDto from(JobPortalUser user) {
        // getCompany().getId() reads the foreign key from the lazy proxy without a query.
        Long companyId = user.getCompany() == null ? null : user.getCompany().getId();
        return new UserDto(user.getId(), user.getName(), user.getEmail(), user.getMobileNumber(),
                user.getRole().getName(), companyId, user.getCreatedAt());
    }
}
