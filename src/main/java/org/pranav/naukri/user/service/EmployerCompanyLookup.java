package org.pranav.naukri.user.service;

import lombok.RequiredArgsConstructor;
import org.pranav.naukri.auth.entity.JobPortalUser;
import org.pranav.naukri.auth.repository.JobPortalUserRepository;
import org.pranav.naukri.common.exception.ConflictException;
import org.pranav.naukri.company.entity.Company;
import org.pranav.naukri.user.exception.UserNotFoundException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** The company a logged-in employer works for: the scope of everything they can see and change. */
@Component
@RequiredArgsConstructor
public class EmployerCompanyLookup {

    private final JobPortalUserRepository userRepository;

    /** Call inside the caller's transaction: the returned company is a lazy proxy. */
    @Transactional(readOnly = true)
    public Company companyOf(Long employerId) {
        JobPortalUser employer = userRepository.findById(employerId)
                .orElseThrow(() -> new UserNotFoundException("id", employerId));
        if (employer.getCompany() == null) {
            throw new ConflictException("Your account is not linked to a company yet; ask an admin to assign one");
        }
        return employer.getCompany();
    }
}
