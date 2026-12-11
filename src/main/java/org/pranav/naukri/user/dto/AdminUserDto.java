package org.pranav.naukri.user.dto;

import org.pranav.naukri.auth.entity.JobPortalUser;
import org.pranav.naukri.company.entity.Company;

import java.time.Instant;

/** A user as the admin screens show it: the role plus the assigned company, never the password hash. */
public record AdminUserDto(
        Long userId,
        String name,
        String email,
        String mobileNumber,
        String role,
        Long companyId,
        String companyName,
        Instant createdAt
) {

    /** Call inside a transaction: reading the company name loads the lazy company. */
    public static AdminUserDto from(JobPortalUser user) {
        Company company = user.getCompany();
        return new AdminUserDto(user.getId(), user.getName(), user.getEmail(), user.getMobileNumber(),
                user.getRole().getName(),
                company == null ? null : company.getId(),
                company == null ? null : company.getName(),
                user.getCreatedAt());
    }
}
