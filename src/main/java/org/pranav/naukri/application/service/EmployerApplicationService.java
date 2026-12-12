package org.pranav.naukri.application.service;

import lombok.RequiredArgsConstructor;
import org.pranav.naukri.application.dto.JobApplicationDto;
import org.pranav.naukri.application.entity.JobApplication;
import org.pranav.naukri.application.exception.JobApplicationNotFoundException;
import org.pranav.naukri.application.repository.JobApplicationRepository;
import org.pranav.naukri.company.entity.Company;
import org.pranav.naukri.job.exception.JobNotFoundException;
import org.pranav.naukri.job.repository.JobRepository;
import org.pranav.naukri.profile.entity.JobSeekerProfile;
import org.pranav.naukri.profile.repository.JobSeekerProfileRepository;
import org.pranav.naukri.user.service.EmployerCompanyLookup;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Applications to the logged-in employer's company's jobs. Another company's job or application
 * is reported as not found, so ids from other companies reveal nothing.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EmployerApplicationService {

    private final JobApplicationRepository applicationRepository;
    private final JobRepository jobRepository;
    private final EmployerCompanyLookup employerCompanyLookup;
    private final JobSeekerProfileRepository profileRepository;

    /** Newest first. */
    public List<JobApplicationDto> getApplicationsForJob(Long employerId, Long jobId) {
        Company company = employerCompanyLookup.companyOf(employerId);
        if (jobRepository.findByIdAndCompanyId(jobId, company.getId()).isEmpty()) {
            throw new JobNotFoundException(jobId);
        }
        return withProfiles(applicationRepository.findByJobIdOrderByAppliedAtDesc(jobId));
    }

    /** Every application to any of the company's jobs, newest first. */
    public List<JobApplicationDto> getCompanyApplications(Long employerId) {
        Company company = employerCompanyLookup.companyOf(employerId);
        return withProfiles(applicationRepository.findByJobCompanyIdOrderByAppliedAtDesc(company.getId()));
    }

    /** Blank or missing notes keep the current notes: the Applicants page always sends notes: "". */
    @Transactional
    public JobApplicationDto updateStatus(Long employerId, Long applicationId, String status, String notes) {
        Company company = employerCompanyLookup.companyOf(employerId);
        JobApplication application = applicationRepository.findByIdAndJobCompanyId(applicationId, company.getId())
                .orElseThrow(() -> new JobApplicationNotFoundException(applicationId));
        application.setStatus(status);
        if (notes != null && !notes.isBlank()) {
            application.setNotes(notes.trim());
        }
        return JobApplicationDto.from(application,
                profileRepository.findByUserId(application.getUser().getId()).orElse(null));
    }

    /** Loads every applicant's profile in one query. */
    private List<JobApplicationDto> withProfiles(List<JobApplication> applications) {
        Set<Long> userIds = applications.stream().map(a -> a.getUser().getId()).collect(Collectors.toSet());
        Map<Long, JobSeekerProfile> profiles = profileRepository.findByUserIdIn(userIds).stream()
                .collect(Collectors.toMap(p -> p.getUser().getId(), Function.identity()));
        return applications.stream()
                .map(a -> JobApplicationDto.from(a, profiles.get(a.getUser().getId())))
                .toList();
    }
}
