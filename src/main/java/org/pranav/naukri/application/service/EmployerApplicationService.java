package org.pranav.naukri.application.service;

import lombok.RequiredArgsConstructor;
import org.pranav.naukri.application.dto.JobApplicationDto;
import org.pranav.naukri.application.entity.JobApplication;
import org.pranav.naukri.application.exception.JobApplicationNotFoundException;
import org.pranav.naukri.application.repository.JobApplicationRepository;
import org.pranav.naukri.company.entity.Company;
import org.pranav.naukri.job.exception.JobNotFoundException;
import org.pranav.naukri.job.repository.JobRepository;
import org.pranav.naukri.user.service.EmployerCompanyLookup;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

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

    /** Newest first. */
    public List<JobApplicationDto> getApplicationsForJob(Long employerId, Long jobId) {
        Company company = employerCompanyLookup.companyOf(employerId);
        if (jobRepository.findByIdAndCompanyId(jobId, company.getId()).isEmpty()) {
            throw new JobNotFoundException(jobId);
        }
        return applicationRepository.findByJobIdOrderByAppliedAtDesc(jobId).stream()
                .map(JobApplicationDto::from)
                .toList();
    }

    /** Every application to any of the company's jobs, newest first. */
    public List<JobApplicationDto> getCompanyApplications(Long employerId) {
        Company company = employerCompanyLookup.companyOf(employerId);
        return applicationRepository.findByJobCompanyIdOrderByAppliedAtDesc(company.getId()).stream()
                .map(JobApplicationDto::from)
                .toList();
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
        return JobApplicationDto.from(application);
    }
}
