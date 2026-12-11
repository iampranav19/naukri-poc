package org.pranav.naukri.user.service;

import lombok.RequiredArgsConstructor;
import org.pranav.naukri.auth.entity.JobPortalUser;
import org.pranav.naukri.auth.entity.Role;
import org.pranav.naukri.auth.repository.JobPortalUserRepository;
import org.pranav.naukri.auth.repository.RoleRepository;
import org.pranav.naukri.common.exception.ConflictException;
import org.pranav.naukri.company.entity.Company;
import org.pranav.naukri.company.exception.CompanyNotFoundException;
import org.pranav.naukri.company.repository.CompanyRepository;
import org.pranav.naukri.user.dto.AdminUserDto;
import org.pranav.naukri.user.exception.UserNotFoundException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

/**
 * Employer management for admins: find a user, make a job seeker an employer, and assign the
 * employer's company. A changed role shows up in the user's JWT only after they log in again.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminUserService {

    private final JobPortalUserRepository userRepository;
    private final RoleRepository roleRepository;
    private final CompanyRepository companyRepository;

    public AdminUserDto findByEmail(String email) {
        String normalized = email.trim().toLowerCase(Locale.ROOT);
        return userRepository.findJobPortalUserByEmail(normalized)
                .map(AdminUserDto::from)
                .orElseThrow(() -> new UserNotFoundException("email", normalized));
    }

    /** Every employer with their company, by name. */
    public List<AdminUserDto> getEmployers() {
        return userRepository.findByRoleName(Role.EMPLOYER, Sort.by("name", "email")).stream()
                .map(AdminUserDto::from)
                .toList();
    }

    @Transactional
    public AdminUserDto elevateToEmployer(Long userId) {
        JobPortalUser user = findUser(userId);
        String currentRole = user.getRole().getName();
        if (Role.EMPLOYER.equals(currentRole)) {
            return AdminUserDto.from(user); // already done: repeating the request is harmless
        }
        if (!Role.JOB_SEEKER.equals(currentRole)) {
            throw new ConflictException("Only job seekers can be elevated to employer; this user is " + currentRole);
        }
        Role employer = roleRepository.findByName(Role.EMPLOYER)
                .orElseThrow(() -> new IllegalStateException("Role " + Role.EMPLOYER + " is not seeded"));
        user.setRole(employer);
        return AdminUserDto.from(user);
    }

    @Transactional
    public AdminUserDto assignCompany(Long userId, Long companyId) {
        JobPortalUser user = findUser(userId);
        if (!Role.EMPLOYER.equals(user.getRole().getName())) {
            throw new ConflictException("Only employers can be assigned a company; elevate the user to employer first");
        }
        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new CompanyNotFoundException(companyId));
        user.setCompany(company);
        return AdminUserDto.from(user);
    }

    private JobPortalUser findUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("id", userId));
    }
}
